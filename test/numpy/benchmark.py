#!/usr/bin/env python3
"""Latency benchmark: numja (Java, scalar) vs NumPy (Python, vectorised).

Inputs are uniform [0, 1). Each measurement is the median of --reps runs,
including output allocation, mirroring what a caller of either library sees.
"""

from __future__ import annotations

import argparse
import csv
import statistics
import subprocess
import sys
import time
from pathlib import Path

import numpy as np

sys.path.insert(0, str(Path(__file__).resolve().parent))
import env as env_mod  # noqa: E402

OPS = ["add", "mul", "sqrt", "exp", "mean", "var"]
DEFAULT_TIERS = [10_000, 100_000, 1_000_000, 10_000_000, 100_000_000]
QUICK_TIERS = [10_000, 100_000, 1_000_000]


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


def run_java(repo_root: Path, java_home: str | None, out_csv: Path, tiers: list[int], reps: int) -> None:
    java = str(Path(java_home) / "bin" / "java") if java_home else "java"
    separator = ";" if sys.platform.startswith("win") else ":"
    classpath = (
        str(repo_root / "target" / "classes")
        + separator
        + str(repo_root / "target" / "test-classes")
    )
    command = [
        java,
        "-Dnumja.reps=" + str(reps),
        "-cp",
        classpath,
        "io.github.snifferhu.numja.compare.BenchmarkMain",
        str(out_csv),
        *[str(tier) for tier in tiers],
    ]
    result = subprocess.run(command, capture_output=True, text=True)
    if result.returncode != 0:
        raise RuntimeError(
            "BenchmarkMain failed (run 'mvn test-compile' first):\n"
            + result.stdout
            + result.stderr
        )
    print(result.stdout.strip())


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
                "lang": "numpy",
                "op": op,
                "n": n,
                "reps": reps,
                "median_ms": round(statistics.median(times), 3),
                "min_ms": round(min(times), 3),
            })
        print("numpy tier n=" + format(n, ",") + " done")
    return rows


def read_java(path: Path) -> list[dict]:
    rows = []
    with path.open(encoding="utf-8") as handle:
        reader = csv.DictReader(handle)
        for row in reader:
            rows.append({
                "lang": "numja",
                "op": row["op"],
                "n": int(row["n"]),
                "reps": int(row["reps"]),
                "median_ms": float(row["median_ms"]),
                "min_ms": float(row["min_ms"]),
            })
    return rows


def write_csv(path: Path, rows: list[dict]) -> None:
    fields = ["lang", "op", "n", "reps", "median_ms", "min_ms"]
    with path.open("w", encoding="utf-8", newline="") as handle:
        writer = csv.DictWriter(handle, fieldnames=fields)
        writer.writeheader()
        writer.writerows(rows)


def read_csv(path: Path) -> list[dict]:
    rows = []
    with path.open(encoding="utf-8") as handle:
        for row in csv.DictReader(handle):
            rows.append({
                "lang": row["lang"],
                "op": row["op"],
                "n": int(row["n"]),
                "reps": int(row["reps"]),
                "median_ms": float(row["median_ms"]),
                "min_ms": float(row["min_ms"]),
            })
    return rows


def render_markdown(rows: list[dict], environment: dict, out: Path) -> None:
    by_key = {(row["lang"], row["op"], row["n"]): row for row in rows}
    tiers = sorted({row["n"] for row in rows})
    commit = environment.get("git_commit") or "(none)"
    reps = rows[0]["reps"] if rows else "n/a"
    lines = [
        "# Benchmark: numja (Java, scalar) vs NumPy (vectorised)",
        "",
        "- Generated: " + environment["generated_at"],
        "- Git commit: " + commit,
        "- Java: " + environment["java"],
        "- Python: " + environment["python"] + " / NumPy " + environment["numpy"],
        "- CPU: " + environment["cpu"] + " (" + str(environment["cpu_count"]) + " cores)",
        "- Repetitions: " + str(reps) + " (median reported); inputs uniform [0, 1)",
        "",
        "Speedup is NumPy median / numja median. **> 1 means numja is faster.**",
        "Phase 1 is deliberately unoptimised scalar Java; these numbers are the",
        "baseline that later phases (Vector API, GPU) must beat.",
        "",
        "| Op | n | numja median (ms) | NumPy median (ms) | Speedup |",
        "|---|---:|---:|---:|---:|",
    ]
    crossover: dict[str, int | None] = {}
    for op in OPS:
        for n in tiers:
            java = by_key.get(("numja", op, n))
            numpy = by_key.get(("numpy", op, n))
            if not java or not numpy or java["median_ms"] <= 0:
                continue
            speedup = numpy["median_ms"] / java["median_ms"]
            lines.append(
                "| " + op + " | " + format(n, ",") + " | " + format(java["median_ms"], ".3f")
                + " | " + format(numpy["median_ms"], ".3f") + " | " + format(speedup, ".2f") + "x |"
            )
            if n >= 1_000_000 and speedup >= 1.05 and crossover.get(op) is None:
                crossover[op] = n
    lines += ["", "## Crossover (first tier where numja beats NumPy)", ""]
    for op in OPS:
        value = crossover.get(op)
        lines.append(
            "- **" + op + "**: "
            + ("n = " + format(value, ",") if value else "not reached in measured tiers")
        )
    lines += [
        "",
        "Crossover is only considered at n >= 1e6 and speedup >= 1.05; smaller",
        "tiers are dominated by call overhead and timer noise. Measurements are",
        "single-machine and show run-to-run variance from JIT, GC and CPU frequency",
        "scaling. The 1e6 tier is visibly affected by JVM allocation/GC behaviour,",
        "so do not read a monotonic trend across tiers; benchmark.csv contains",
        "min_ms as a less noise-sensitive view. Java and Python generate inputs",
        "independently from the same uniform distribution; this compares asymptotic",
        "behaviour, not identical work.",
        "",
    ]
    out.write_text("\n".join(lines), encoding="utf-8")


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--repo-root", type=Path, default=Path(__file__).resolve().parents[2])
    parser.add_argument("--java-home", default=None)
    parser.add_argument("--reps", type=int, default=5)
    parser.add_argument("--quick", action="store_true")
    parser.add_argument("--results-dir", type=Path, default=None)
    parser.add_argument("--render-only", action="store_true")
    args = parser.parse_args()

    repo_root = args.repo_root.resolve()
    results_dir = args.results_dir or (repo_root / "test" / "results")
    data_dir = repo_root / "test" / "data"
    results_dir.mkdir(parents=True, exist_ok=True)
    data_dir.mkdir(parents=True, exist_ok=True)

    if args.render_only:
        rows = read_csv(results_dir / "benchmark.csv")
        environment = env_mod.collect(repo_root, args.java_home)
        env_mod.write_json(results_dir / "environment.json", environment)
        render_markdown(rows, environment, results_dir / "benchmark.md")
        print("re-rendered benchmark.md from existing benchmark.csv")
        return 0

    tiers = QUICK_TIERS if args.quick else DEFAULT_TIERS
    reps = 1 if args.quick else args.reps
    if args.quick:
        print("quick mode: tiers " + str(tiers) + " reps " + str(reps))

    java_csv = data_dir / "benchmark_java.csv"
    run_java(repo_root, args.java_home, java_csv, tiers, reps)
    java_rows = read_java(java_csv)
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
