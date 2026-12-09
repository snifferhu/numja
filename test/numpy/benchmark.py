#!/usr/bin/env python3
"""JMH benchmark: Java representations vs NumPy.

Java side: JMH benchmarks three representations of the same kernels:
  doubleApi      - public allocating double[] API
  doublePrealloc - public preallocated-output API (double[])
  offHeap        - preallocated MemorySegment kernels (Panama FFM)

NumPy side: median wall-clock time of the same operations and sizes.
"""

from __future__ import annotations

import argparse
import csv
import os
import re
import statistics
import subprocess
import sys
import time
from pathlib import Path

import numpy as np

sys.path.insert(0, str(Path(__file__).resolve().parent))
import env as env_mod  # noqa: E402

OPS = ["add", "mul", "sqrt", "exp", "mean", "var"]
IMPLS = ["doubleApi", "doublePrealloc", "offHeap"]
DEFAULT_TIERS = [10_000, 100_000, 1_000_000, 10_000_000, 100_000_000]
QUICK_TIERS = [10_000, 100_000, 1_000_000]
SUFFIX_TO_OP = {
    "Add": "add",
    "Mul": "mul",
    "Sqrt": "sqrt",
    "Exp": "exp",
    "Mean": "mean",
    "Var": "var",
}
BENCHMARK_RE = re.compile(r"^(doubleApi|doublePrealloc|offHeap)(Add|Mul|Sqrt|Exp|Mean|Var)$")
BENCHMARK_CLASS = "io.github.snifferhu.numja.bench.RepresentationBenchmark"


def apply_numpy(op: str, a: np.ndarray, b: np.ndarray):
    if op == "add":
        return a + b
    if op == "mul":
        return a * b
    if op == "sqrt":
        return np.sqrt(a)
    if op == "exp":
        return np.exp(a)
    if op == "mean":
        return a.mean()
    if op == "var":
        return a.var(ddof=1)
    raise ValueError(op)


def read_classpath(path: Path) -> list[str]:
    if not path.is_file():
        raise SystemExit(
            "missing JMH classpath file: "
            + str(path)
            + "\nrun: mvn -B test-compile dependency:build-classpath "
              "-Dmdep.outputFile=target/bench-classpath.txt -Dmdep.includeScope=test"
        )
    return [entry for entry in path.read_text(encoding="utf-8").strip().split(os.pathsep) if entry]


def run_jmh(
    repo_root: Path,
    java_home: str | None,
    classpath_file: Path,
    out_csv: Path,
    tiers: list[int],
    quick: bool,
) -> None:
    java = str(Path(java_home) / "bin" / "java") if java_home else "java"
    entries = [
        str(repo_root / "target" / "classes"),
        str(repo_root / "target" / "test-classes"),
        *read_classpath(classpath_file),
    ]
    command = [
        java,
        "-cp",
        os.pathsep.join(entries),
        "org.openjdk.jmh.Main",
        BENCHMARK_CLASS,
        "-p",
        "n=" + ",".join(str(tier) for tier in tiers),
        "-rf",
        "csv",
        "-rff",
        str(out_csv),
    ]
    if quick:
        command += ["-f", "1", "-wi", "1", "-i", "1", "-w", "100ms", "-r", "100ms"]
    print("running JMH:", " ".join(command))
    subprocess.run(command, check=True)


def read_jmh(path: Path) -> list[dict]:
    rows = []
    with path.open(encoding="utf-8", newline="") as handle:
        for row in csv.DictReader(handle):
            method = row["Benchmark"].rsplit(".", 1)[-1]
            match = BENCHMARK_RE.match(method)
            if not match:
                continue
            impl, suffix = match.groups()
            rows.append({
                "impl": impl,
                "op": SUFFIX_TO_OP[suffix],
                "n": int(row["Param: n"]),
                "ms": float(row["Score"]),
            })
    return rows


def benchmark_numpy(tiers: list[int], reps: int) -> list[dict]:
    rows: list[dict] = []
    rng = np.random.default_rng(20261208)
    for n in tiers:
        a = rng.random(n)
        b = rng.random(n)
        for op in OPS:
            apply_numpy(op, a, b)
            times = []
            for _ in range(reps):
                start = time.perf_counter()
                apply_numpy(op, a, b)
                times.append((time.perf_counter() - start) * 1000.0)
            rows.append({
                "impl": "numpy",
                "op": op,
                "n": n,
                "ms": round(statistics.median(times), 3),
            })
        print("numpy tier n=" + format(n, ",") + " done")
    return rows


def write_csv(path: Path, rows: list[dict]) -> None:
    with path.open("w", encoding="utf-8", newline="") as handle:
        writer = csv.DictWriter(handle, fieldnames=["impl", "op", "n", "ms"])
        writer.writeheader()
        writer.writerows(rows)


def read_results_csv(path: Path) -> list[dict]:
    rows = []
    with path.open(encoding="utf-8") as handle:
        for row in csv.DictReader(handle):
            rows.append({
                "impl": row["impl"],
                "op": row["op"],
                "n": int(row["n"]),
                "ms": float(row["ms"]),
            })
    return rows


def render_markdown(rows: list[dict], environment: dict, out: Path) -> None:
    by_key = {(row["impl"], row["op"], row["n"]): row["ms"] for row in rows}
    tiers = sorted({row["n"] for row in rows})
    commit = environment.get("git_commit") or "(none)"

    lines = [
        "# Benchmark: numja vs NumPy",
        "",
        "- Generated: " + environment["generated_at"],
        "- Git commit: " + commit,
        "- Java: " + environment["java"],
        "- Python: " + environment["python"] + " / NumPy " + environment["numpy"],
        "- CPU: " + environment["cpu"] + " (" + str(environment["cpu_count"]) + " cores)",
        "- Java: JMH average time (ms/op), 1 fork, reduced iteration time",
        "- NumPy: median of repeated runs (ms/op), separate process",
        "",
        "## Java public API (double[]) vs NumPy",
        "",
        "Speedup is NumPy / numja ( > 1 means numja is faster ).",
        "",
        "| Op | n | NumPy (ms) | doubleApi (ms) | Speedup |",
        "|---|---:|---:|---:|---:|",
    ]
    for op in OPS:
        for n in tiers:
            numpy = by_key.get(("numpy", op, n))
            java = by_key.get(("doubleApi", op, n))
            if numpy is None or java is None or java <= 0:
                continue
            lines.append(
                "| " + op + " | " + format(n, ",") + " | " + format(numpy, ".3f")
                + " | " + format(java, ".3f") + " | " + format(numpy / java, ".2f") + "x |"
            )

    lines += [
        "",
        "## Representation comparison (allocation vs representation)",
        "",
        "All three use the same arithmetic loops; doubleApi allocates a new output",
        "array per call; doublePrealloc is the public preallocated-output API; offHeap",
        "writes into a preallocated MemorySegment buffer.",
        "Ratio prealloc/offHeap > 1 means off-heap is faster.",
        "",
        "| Op | n | doublePrealloc API (ms) | offHeap (ms) | prealloc/offHeap | doubleApi/prealloc |",
        "|---|---:|---:|---:|---:|---:|",
    ]
    for op in OPS:
        for n in tiers:
            prealloc = by_key.get(("doublePrealloc", op, n))
            offheap = by_key.get(("offHeap", op, n))
            api = by_key.get(("doubleApi", op, n))
            if prealloc is None or offheap is None or prealloc <= 0 or offheap <= 0:
                continue
            allocation = (api / prealloc) if api and prealloc else float("nan")
            lines.append(
                "| " + op + " | " + format(n, ",") + " | " + format(prealloc, ".3f")
                + " | " + format(offheap, ".3f") + " | " + format(prealloc / offheap, ".2f")
                + "x | " + format(allocation, ".2f") + "x |"
            )

    lines += ["", "## Crossover (first tier where Java beats NumPy, n >= 1e6, speedup >= 1.05)", ""]
    for impl in IMPLS:
        entries = []
        for op in OPS:
            first = None
            for n in tiers:
                if n < 1_000_000:
                    continue
                numpy = by_key.get(("numpy", op, n))
                java = by_key.get((impl, op, n))
                if numpy is None or java is None or java <= 0:
                    continue
                if numpy / java >= 1.05:
                    first = n
                    break
            entries.append(op + ": " + (format(first, ",") if first else "not reached"))
        lines.append("- **" + impl + "** - " + "; ".join(entries))

    lines += [
        "",
        "## Caveats",
        "",
        "- JMH numbers come from one fork with a single warm-up and two short",
        "  measurement iterations per benchmark (quick mode uses one iteration of",
        "  100 ms), so treat small differences as noise.",
        "- NumPy runs in a separate process and is timed with wall-clock medians;",
        "  cross-language ratios are indicative, not a controlled A/B experiment.",
        "- Tier 1e8 allocates multiple GB (heap + off-heap); smaller machines may",
        "  not reproduce it.",
        "- doubleApi includes output allocation; doublePrealloc is the same public API",
        "  writing into a caller-provided array. The off-heap comparison isolates",
        "  representation cost. The public API remains double[]-only by design.",
        "",
    ]
    out.write_text("\n".join(lines), encoding="utf-8")


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--repo-root", type=Path, default=Path(__file__).resolve().parents[2])
    parser.add_argument("--java-home", default=None)
    parser.add_argument("--classpath-file", type=Path, default=None)
    parser.add_argument("--reps", type=int, default=5)
    parser.add_argument("--quick", action="store_true")
    parser.add_argument("--render-only", action="store_true")
    parser.add_argument("--results-dir", type=Path, default=None)
    args = parser.parse_args()

    repo_root = args.repo_root.resolve()
    results_dir = args.results_dir or (repo_root / "test" / "results")
    data_dir = repo_root / "test" / "data"
    classpath_file = args.classpath_file or (repo_root / "target" / "bench-classpath.txt")
    results_dir.mkdir(parents=True, exist_ok=True)
    data_dir.mkdir(parents=True, exist_ok=True)

    if args.render_only:
        rows = read_results_csv(results_dir / "benchmark.csv")
        environment = env_mod.collect(repo_root, args.java_home)
        env_mod.write_json(results_dir / "environment.json", environment)
        render_markdown(rows, environment, results_dir / "benchmark.md")
        print("re-rendered benchmark.md from existing benchmark.csv")
        return 0

    tiers = QUICK_TIERS if args.quick else DEFAULT_TIERS
    reps = 1 if args.quick else args.reps
    if args.quick:
        print("quick mode: tiers " + str(tiers) + " reps " + str(reps))

    jmh_csv = data_dir / "benchmark_jmh.csv"
    run_jmh(repo_root, args.java_home, classpath_file, jmh_csv, tiers, args.quick)
    java_rows = read_jmh(jmh_csv)
    numpy_rows = benchmark_numpy(tiers, reps)
    rows = java_rows + numpy_rows
    write_csv(results_dir / "benchmark.csv", rows)

    environment = env_mod.collect(repo_root, args.java_home)
    env_mod.write_json(results_dir / "environment.json", environment)
    render_markdown(rows, environment, results_dir / "benchmark.md")
    print("wrote " + str(results_dir / "benchmark.csv") + " and benchmark.md")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
