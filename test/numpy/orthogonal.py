#!/usr/bin/env python3
"""Round-1 orthogonal experiment: Java algorithm/parallelism variants vs NumPy.

Java side is produced by test/java/.../experiment/OrthogonalExperiment.java;
NumPy side is measured here. Outputs test/results/orthogonal-round1.{csv,md}.
"""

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

OPS = ["mean", "var", "exp", "add", "mul", "sqrt"]
JAVA_BASELINE = {
    "mean": "compensated",
    "var": "compensated",
    "exp": "sequential",
    "add": "sequential",
    "mul": "sequential",
    "sqrt": "sequential",
}
DEFAULT_SIZES = [1_000_000, 10_000_000, 100_000_000]


def run_java(repo_root: Path, java_home: str | None, out_csv: Path, sizes: list[int]) -> None:
    java = str(Path(java_home) / "bin" / "java") if java_home else "java"
    classpath = f"{repo_root / 'target' / 'classes'}{os.pathsep}{repo_root / 'target' / 'test-classes'}"
    command = [
        java,
        "-Xms2g",
        "-Xmx8g",
        "-cp",
        classpath,
        "io.github.snifferhu.numja.experiment.OrthogonalExperiment",
        str(out_csv),
        *[str(size) for size in sizes],
    ]
    result = subprocess.run(command, capture_output=True, text=True)
    if result.returncode != 0:
        raise RuntimeError(result.stdout + result.stderr)
    print(result.stdout.strip())


def benchmark_numpy(tiers: list[int], reps: int) -> list[dict]:
    rows: list[dict] = []
    rng = np.random.default_rng(20261209)
    for n in tiers:
        a = rng.random(n)
        b = rng.random(n)
        for op in OPS:
            apply(op, a, b)
            wall = []
            cpu = []
            for _ in range(reps):
                wall_start = time.perf_counter()
                cpu_start = time.process_time()
                apply(op, a, b)
                wall.append((time.perf_counter() - wall_start) * 1000.0)
                cpu.append((time.process_time() - cpu_start) * 1000.0)
            rows.append({"op": op, "variant": "numpy", "n": n,
                         "wall_median_ms": round(statistics.median(wall), 4),
                         "wall_min_ms": round(min(wall), 4),
                         "cpu_median_ms": round(statistics.median(cpu), 4),
                         "max_abs_vs_reference": 0.0})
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


def read_java(path: Path) -> list[dict]:
    rows = []
    with path.open(encoding="utf-8") as handle:
        for row in csv.DictReader(handle):
            rows.append({
                "op": row["op"],
                "variant": row["variant"],
                "n": int(row["n"]),
                "wall_median_ms": float(row["wall_median_ms"]),
                "wall_min_ms": float(row["wall_min_ms"]),
                "cpu_median_ms": float(row["cpu_median_ms"]),
                "max_abs_vs_reference": float(row["max_abs_vs_reference"]),
            })
    return rows


def render(rows: list[dict], environment: dict, out: Path) -> None:
    by_key = {(r["op"], r["variant"], r["n"]): r for r in rows}
    tiers = sorted({r["n"] for r in rows})
    commit = environment.get("git_commit") or "(none)"
    lines = [
        "# Orthogonal round 1: Java algorithm/parallelism vs NumPy",
        "",
        "- Generated: " + environment["generated_at"],
        "- Git commit: " + commit,
        "- Java: " + environment["java"],
        "- NumPy: " + environment["numpy"],
        "- CPU: " + environment["cpu"] + " (" + str(environment["cpu_count"]) + " cores)",
        "- Java parallel variants use 8 threads; NumPy runs single-threaded ufuncs.",
        "- wall = elapsed; cpu = process CPU time (sums all threads for parallel variants).",
        "- Under host load, prefer cpu for algorithmic work; wall is user-visible.",
        "- Median of repeated runs; inputs uniform [0, 1).",
        "",
    ]
    for op in OPS:
        lines += ["## " + op, "",
                  "| Variant | n | wall ms | cpu ms | wall vs Java | wall vs NumPy | cpu vs NumPy | max abs |",
                  "|---|---:|---:|---:|---:|---:|---:|---:|"]
        base_name = JAVA_BASELINE[op]
        for n in tiers:
            java = by_key.get((op, base_name, n))
            numpy = by_key.get((op, "numpy", n))
            if not java or not numpy:
                continue
            variants = [base_name] + sorted({r["variant"] for r in rows
                                             if r["op"] == op and r["n"] == n
                                             and r["variant"] not in (base_name, "numpy")})
            for variant in variants:
                row = by_key.get((op, variant, n))
                if not row:
                    continue
                vs_java = java["wall_median_ms"] / row["wall_median_ms"] if row["wall_median_ms"] > 0 else 0.0
                vs_numpy_wall = numpy["wall_median_ms"] / row["wall_median_ms"] if row["wall_median_ms"] > 0 else 0.0
                vs_numpy_cpu = numpy["cpu_median_ms"] / row["cpu_median_ms"] if row["cpu_median_ms"] > 0 else 0.0
                lines.append(
                    "| " + variant + " | " + format(n, ",") + " | "
                    + format(row["wall_median_ms"], ".3f") + " | "
                    + format(row["cpu_median_ms"], ".3f") + " | "
                    + format(vs_java, ".2f") + "x | "
                    + format(vs_numpy_wall, ".2f") + "x | "
                    + format(vs_numpy_cpu, ".2f") + "x | "
                    + format(row["max_abs_vs_reference"], ".2e") + " |"
                )
        lines += [""]
    lines += [
        "## Caveats",
        "",
        "- NumPy ufuncs are single-threaded; Java parallel8 uses 8 threads, so",
        "  that comparison is wall-clock, not per-core efficiency.",
        "- Vector API and off-heap representation are not in this round; they are",
        "  the next factor set.",
        "- Timings include loop/JIT effects; rerun before drawing strong conclusions.",
        "",
    ]
    out.write_text("\n".join(lines), encoding="utf-8")


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--repo-root", type=Path, default=Path(__file__).resolve().parents[2])
    parser.add_argument("--java-home", default=None)
    parser.add_argument("--quick", action="store_true")
    parser.add_argument("--reps", type=int, default=5)
    parser.add_argument("--results-dir", type=Path, default=None)
    args = parser.parse_args()

    repo_root = args.repo_root.resolve()
    results_dir = args.results_dir or (repo_root / "test" / "results")
    data_dir = repo_root / "test" / "data"
    results_dir.mkdir(parents=True, exist_ok=True)
    data_dir.mkdir(parents=True, exist_ok=True)

    sizes = [1_000_000, 10_000_000] if args.quick else DEFAULT_SIZES
    reps = 3 if args.quick else args.reps

    java_csv = data_dir / "orthogonal-java.csv"
    run_java(repo_root, args.java_home, java_csv, sizes)
    rows = read_java(java_csv) + benchmark_numpy(sizes, reps)

    with (results_dir / "orthogonal-round1.csv").open("w", encoding="utf-8", newline="") as handle:
        writer = csv.DictWriter(handle, fieldnames=["op", "variant", "n", "wall_median_ms",
                                                    "wall_min_ms", "cpu_median_ms",
                                                    "max_abs_vs_reference"])
        writer.writeheader()
        writer.writerows(rows)

    environment = env_mod.collect(repo_root, args.java_home)
    env_mod.write_json(results_dir / "orthogonal-environment.json", environment)
    render(rows, environment, results_dir / "orthogonal-round1.md")
    print("wrote", results_dir / "orthogonal-round1.csv", "and orthogonal-round1.md")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
