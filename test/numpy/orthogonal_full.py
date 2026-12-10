#!/usr/bin/env python3
"""Heavy orthogonal experiment: scalar/vector x modes x sizes vs NumPy."""

from __future__ import annotations

import argparse
import csv
import os
import statistics
import subprocess
import sys
import time
from pathlib import Path

import numpy as np

sys.path.insert(0, str(Path(__file__).resolve().parent))
import env as env_mod  # noqa: E402

MODES = ["SERIAL", "PLATFORM8", "VIRTUAL8"]
OPS = ["mean", "var", "exp", "add", "mul", "sqrt"]
SCALAR_VARIANTS = {
    "mean": ["compensated", "pairwise", "blocked8"],
    "var": ["compensated", "pairwise", "pairwise_blocked8", "welford"],
    "exp": ["kernel"],
    "add": ["kernel"],
    "mul": ["kernel"],
    "sqrt": ["kernel"],
}
SERIAL_BASELINE = {"mean": "compensated", "var": "compensated",
                   "exp": "kernel", "add": "kernel", "mul": "kernel", "sqrt": "kernel"}
DEFAULT_SIZES = [1_000_000, 10_000_000, 100_000_000, 1_000_000_000]


def load_average() -> str:
    try:
        return Path("/proc/loadavg").read_text(encoding="utf-8").split()[0]
    except OSError:
        return "unknown"


def governor() -> tuple[str, str]:
    try:
        gov = Path("/sys/devices/system/cpu/cpu0/cpufreq/scaling_governor").read_text().strip()
        freq = Path("/sys/devices/system/cpu/cpu0/cpufreq/scaling_cur_freq").read_text().strip()
        return gov, freq
    except OSError:
        return "unknown", "unknown"


def run_java(repo_root: Path, java_home: str | None, main: str, csv_path: Path,
             mode: str, sizes: list[int], vector: bool) -> None:
    java = str(Path(java_home) / "bin" / "java") if java_home else "java"
    if vector:
        classpath = f"{repo_root / 'target' / 'classes'}{os.pathsep}{repo_root / 'test' / 'data' / 'vector-classes'}"
        command = [java, "--add-modules", "jdk.incubator.vector"]
    else:
        classpath = f"{repo_root / 'target' / 'classes'}{os.pathsep}{repo_root / 'target' / 'test-classes'}"
        command = [java]
    command += ["-Xms4g", "-Xmx24g", "-XX:+UseZGC", "-cp", classpath, main, str(csv_path), mode,
                *[str(size) for size in sizes]]
    result = subprocess.run(command, capture_output=True, text=True)
    if result.returncode != 0:
        raise RuntimeError(result.stdout + result.stderr)
    print(result.stdout.strip())


def compile_vector(repo_root: Path, java_home: str | None) -> None:
    javac = str(Path(java_home) / "bin" / "javac") if java_home else "javac"
    out = repo_root / "test" / "data" / "vector-classes"
    out.mkdir(parents=True, exist_ok=True)
    source = repo_root / "test" / "experiment-vector" / "io" / "github" / "snifferhu" / "numja" / "experiment" / "VectorExperiment.java"
    ffm_source = repo_root / "test" / "experiment-vector" / "io" / "github" / "snifferhu" / "numja" / "experiment" / "FfmKernels.java"
    command = [javac, "--add-modules", "jdk.incubator.vector",
               "-cp", str(repo_root / "target" / "classes"), "-d", str(out), str(source), str(ffm_source)]
    result = subprocess.run(command, capture_output=True, text=True)
    if result.returncode != 0:
        raise RuntimeError(result.stdout + result.stderr)


def read_java(path: Path, family: str) -> list[dict]:
    rows = []
    with path.open(encoding="utf-8") as handle:
        for row in csv.DictReader(handle):
            rows.append({
                "family": family,
                "op": row["op"],
                "variant": row["variant"],
                "mode": row["mode"],
                "n": int(row["n"]),
                "wall_median_ms": float(row["wall_median_ms"]),
                "wall_min_ms": float(row["wall_min_ms"]),
                "cpu_median_ms": float(row["cpu_median_ms"]),
                "max_abs_vs_reference": float(row["max_abs_vs_reference"]),
            })
    return rows


def benchmark_numpy(tiers: list[int], reps: int) -> list[dict]:
    rows = []
    rng = np.random.default_rng(20261209)
    for n in tiers:
        a = rng.random(n)
        b = rng.random(n)
        for op in OPS:
            apply(op, a, b)
            wall, cpu = [], []
            for _ in range(reps):
                w0 = time.perf_counter()
                c0 = time.process_time()
                apply(op, a, b)
                wall.append((time.perf_counter() - w0) * 1000.0)
                cpu.append((time.process_time() - c0) * 1000.0)
            rows.append({
                "family": "numpy",
                "op": op,
                "variant": "numpy",
                "mode": "NUM",
                "n": n,
                "wall_median_ms": round(statistics.median(wall), 4),
                "wall_min_ms": round(min(wall), 4),
                "cpu_median_ms": round(statistics.median(cpu), 4),
                "max_abs_vs_reference": 0.0,
            })
        print("numpy tier", format(n, ","), "done")
    return rows


def apply(op: str, a: np.ndarray, b: np.ndarray):
    if op == "mean":
        return a.mean()
    if op == "var":
        return a.var(ddof=1)
    if op == "exp":
        return np.exp(a)
    if op == "add":
        return a + b
    if op == "mul":
        return a * b
    if op == "sqrt":
        return np.sqrt(a)
    raise ValueError(op)


def render(rows: list[dict], environment: dict, load_start: str, load_end: str,
           gov: str, freq: str, out: Path) -> None:
    by_key = {(r["family"], r["op"], r["variant"], r["mode"], r["n"]): r for r in rows}
    tiers = sorted({r["n"] for r in rows})
    lines = [
        "# Heavy orthogonal experiment: Java scalar/vector x parallel modes vs NumPy",
        "",
        "- Generated: " + environment["generated_at"],
        "- Git commit: " + (environment.get("git_commit") or "(none)"),
        "- Java: " + environment["java"],
        "- NumPy: " + environment["numpy"],
        "- CPU: " + environment["cpu"] + " (" + str(environment["cpu_count"]) + " cores)",
        "- Host load: " + load_start + " -> " + load_end + "; governor " + gov + ", freq " + freq,
        "- wall = elapsed; cpu = process CPU (sums all threads for parallel modes).",
        "- Modes: SERIAL; PLATFORM8 (8 platform threads, 64 chunks); VIRTUAL8 (virtual threads, 64 chunks).",
        "- Vector = JDK Vector API (incubator); vector exp not run.",
        "",
    ]
    for op in OPS:
        lines += ["## " + op, "",
                  "| Family | Variant | Mode | n | wall ms | cpu ms | wall/NumPy | cpu/NumPy | cpu/scalar-serial | max abs |",
                  "|---|---|---|---:|---:|---:|---:|---:|---:|---:|"]
        for n in tiers:
            numpy = by_key.get(("numpy", op, "numpy", "NUM", n))
            if not numpy:
                continue
            base = by_key.get(("scalar", op, SERIAL_BASELINE[op], "SERIAL", n))
            for family in ["scalar", "vector"]:
                if family == "scalar":
                    variants = SCALAR_VARIANTS[op]
                elif op == "exp":
                    variants = ["vector", "ffm"]
                else:
                    variants = ["vector"]
                for variant in variants:
                    for mode in MODES:
                        row = by_key.get((family, op, variant, mode, n))
                        if not row:
                            continue
                        wall_ratio = numpy["wall_median_ms"] / row["wall_median_ms"] if row["wall_median_ms"] > 0 else 0.0
                        cpu_ratio = numpy["cpu_median_ms"] / row["cpu_median_ms"] if row["cpu_median_ms"] > 0 else 0.0
                        base_ratio = (base["cpu_median_ms"] / row["cpu_median_ms"]
                                      if base and row["cpu_median_ms"] > 0 else 0.0)
                        lines.append(
                            "| " + family + " | " + variant + " | " + mode + " | " + format(n, ",")
                            + " | " + format(row["wall_median_ms"], ".2f")
                            + " | " + format(row["cpu_median_ms"], ".2f")
                            + " | " + format(wall_ratio, ".2f") + "x"
                            + " | " + format(cpu_ratio, ".2f") + "x"
                            + " | " + format(base_ratio, ".2f") + "x"
                            + " | " + format(row["max_abs_vs_reference"], ".2e") + " |"
                        )
            lines.append(
                "| numpy | numpy | NUM | " + format(n, ",")
                + " | " + format(numpy["wall_median_ms"], ".2f")
                + " | " + format(numpy["cpu_median_ms"], ".2f")
                + " | 1.00x | 1.00x | - | 0.00e+00 |"
            )
        lines += [""]
    lines += [
        "## Caveats",
        "",
        "- Host load is recorded; wall medians are unreliable on a shared host.",
        "- CPU time is process CPU: parallel modes sum all threads, so it measures total work, not per-core speedup.",
        "- NumPy is single-threaded; parallel wall comparisons are not like-for-like.",
        "- Vector API is incubating; compile/run with --add-modules jdk.incubator.vector.",
        "",
    ]
    out.write_text("\n".join(lines), encoding="utf-8")


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--repo-root", type=Path, default=Path(__file__).resolve().parents[2])
    parser.add_argument("--java-home", default=None)
    parser.add_argument("--quick", action="store_true")
    parser.add_argument("--results-dir", type=Path, default=None)
    args = parser.parse_args()

    repo_root = args.repo_root.resolve()
    results_dir = args.results_dir or (repo_root / "test" / "results")
    data_dir = repo_root / "test" / "data"
    results_dir.mkdir(parents=True, exist_ok=True)
    data_dir.mkdir(parents=True, exist_ok=True)

    sizes = [1_000_000, 10_000_000] if args.quick else DEFAULT_SIZES
    reps = 3 if args.quick else 5
    load_start = load_average()
    gov, freq = governor()

    compile_vector(repo_root, args.java_home)
    rows: list[dict] = []
    for mode in MODES:
        scalar_csv = data_dir / ("heavy-scalar-" + mode + ".csv")
        run_java(repo_root, args.java_home,
                 "io.github.snifferhu.numja.experiment.FullExperiment",
                 scalar_csv, mode, sizes, False)
        rows += read_java(scalar_csv, "scalar")
        vector_csv = data_dir / ("heavy-vector-" + mode + ".csv")
        run_java(repo_root, args.java_home,
                 "io.github.snifferhu.numja.experiment.VectorExperiment",
                 vector_csv, mode, sizes, True)
        rows += read_java(vector_csv, "vector")
    rows += benchmark_numpy(sizes, reps)

    with (results_dir / "orthogonal-full.csv").open("w", encoding="utf-8", newline="") as handle:
        writer = csv.DictWriter(handle, fieldnames=["family", "op", "variant", "mode", "n",
                                                    "wall_median_ms", "wall_min_ms",
                                                    "cpu_median_ms", "max_abs_vs_reference"])
        writer.writeheader()
        writer.writerows(rows)

    environment = env_mod.collect(repo_root, args.java_home)
    env_mod.write_json(results_dir / "orthogonal-full-environment.json", environment)
    render(rows, environment, load_start, load_average(), gov, freq,
           results_dir / "orthogonal-full.md")
    print("wrote", results_dir / "orthogonal-full.csv", "and orthogonal-full.md")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
