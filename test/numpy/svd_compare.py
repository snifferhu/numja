#!/usr/bin/env python3
"""SVD Python-Java comparison: numpy/scipy reference vs numja routes A/B/C.

For deterministic matrices (seeded), compare:
  - singular values S (element-wise vs numpy)
  - reconstruction ||A - U diag(S) Vt||
  - orthogonality ||U^T U - I||, ||Vt Vt^T - I||
  - performance: numpy.linalg.svd vs Java routes A (Jacobi), B (LAPACK), C (hybrid)

Results: test/results/svd-compare.{md,json}.
"""

from __future__ import annotations

import argparse
import json
import subprocess
import sys
import time
from pathlib import Path

import numpy as np

sys.path.insert(0, str(Path(__file__).resolve().parent))
import env as env_mod  # noqa: E402

ATOL = 1e-10
SEED = 20261216


def write_bin(path: Path, values: np.ndarray) -> None:
    np.ascontiguousarray(values, dtype="<f8").tofile(path)


def read_bin(path: Path) -> np.ndarray:
    return np.fromfile(path, dtype="<f8")


def run_java(repo_root: Path, java_home: str | None, openblas_lib: str | None, data_dir: Path) -> None:
    java = str(Path(java_home) / "bin" / "java") if java_home else "java"
    separator = ";" if sys.platform.startswith("win") else ":"
    classpath = (
        str(repo_root / "target" / "classes")
        + separator
        + str(repo_root / "target" / "test-classes")
    )
    command = [java]
    if openblas_lib:
        command.append("-Dnumja.openblas.lib=" + openblas_lib)
    command += [
        "--add-modules",
        "jdk.incubator.vector",
        "-cp",
        classpath,
        "io.github.snifferhu.numja.compare.SvdCompare",
        str(data_dir),
    ]
    result = subprocess.run(command, capture_output=True, text=True, check=False)
    if result.returncode != 0:
        raise SystemExit("SvdCompare failed: " + result.stderr)


def max_abs(x: np.ndarray) -> float:
    return float(np.max(np.abs(x))) if x.size else 0.0


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--repo-root", type=Path, default=Path(__file__).resolve().parents[2])
    parser.add_argument("--java-home", default=None)
    parser.add_argument("--openblas-lib", default=None)
    parser.add_argument("--sizes", default="50,100,200")
    parser.add_argument("--data-dir", type=Path, default=None)
    parser.add_argument("--results-dir", type=Path, default=None)
    args = parser.parse_args()

    repo_root = args.repo_root.resolve()
    data_dir = (args.data_dir or repo_root / "test" / "data" / "svd-compare").resolve()
    results_dir = (args.results_dir or repo_root / "test" / "results").resolve()
    data_dir.mkdir(parents=True, exist_ok=True)
    sizes = [int(s) for s in args.sizes.split(",") if s.strip()]

    rows = []
    for n in sizes:
        rng = np.random.default_rng(SEED + n)
        a = rng.normal(0.0, 1.0, (n, n))
        write_bin(data_dir / "svd_in.bin", a.ravel())
        (data_dir / "svd_meta.txt").write_text(f"{n} {n}", encoding="utf-8")

        run_java(repo_root, args.java_home, args.openblas_lib, data_dir)

        timing = {}
        for line in (data_dir / "out_svd_timing.txt").read_text().splitlines():
            key, value = line.split()
            timing[key] = value
        lapack_available = timing.get("lapack") == "true"

        # numpy reference timing
        np.linalg.svd(a, full_matrices=False)  # warmup
        reps = 5
        t0 = time.perf_counter()
        for _ in range(reps):
            u_np, s_np, vt_np = np.linalg.svd(a, full_matrices=False)
        np_ms = (time.perf_counter() - t0) / reps * 1000.0

        route_entries = []
        for route in ["A", "B", "C"]:
            s_path = data_dir / f"out_svd_{route}_s.bin"
            if not s_path.exists():
                continue
            s = read_bin(s_path)
            u = read_bin(data_dir / f"out_svd_{route}_u.bin").reshape(n, n)
            vt = read_bin(data_dir / f"out_svd_{route}_vt.bin").reshape(n, n)
            s_err = max_abs(s - s_np)
            recon = u @ np.diag(s) @ vt
            recon_err = max_abs(recon - a)
            ortho_u = max_abs(u.T @ u - np.eye(n))
            ortho_v = max_abs(vt @ vt.T - np.eye(n))
            ok = s_err < ATOL and recon_err < ATOL and ortho_u < ATOL and ortho_v < ATOL
            java_ms = int(timing.get(route + "_ns", -1)) / 1e6
            route_entries.append({
                "route": route,
                "s_err": s_err,
                "recon_err": recon_err,
                "ortho_u": ortho_u,
                "ortho_v": ortho_v,
                "java_ms": java_ms,
                "numpy_ms": np_ms,
                "ratio_vs_numpy": (java_ms / np_ms) if np_ms > 0 else None,
                "pass": ok,
            })
        rows.append({
            "size": n,
            "lapack_available": lapack_available,
            "routes": route_entries,
        })

    report = {"atol": ATOL, "seed": SEED, "sizes": sizes, "rows": rows}
    env_mod.write_json(results_dir / "svd-compare.json", report)

    lines = [
        "# SVD Python-Java 对比（numpy vs numja A/B/C 路线）",
        "",
        f"- 容差：ATOL={ATOL}",
        f"- 种子：{SEED}",
        "- 路线：A=纯 Java Jacobi，B=FFM LAPACK dgesdd，C=混合（阈值 64）",
        "",
        "| 尺寸 | 路线 | S 误差 | 重建误差 | U 正交 | Vt 正交 | Java ms | numpy ms | 比 numpy | 结果 |",
        "|---|---|---|---|---|---|---|---|---|---|",
    ]
    for row in rows:
        for e in row["routes"]:
            lines.append(
                "| {n} | {r} | {se:.2e} | {re:.2e} | {ou:.2e} | {ov:.2e} | {jm:.2f} | {nm:.2f} | {ra:.2f}x | {res} |".format(
                    n=row["size"], r=e["route"], se=e["s_err"], re=e["recon_err"],
                    ou=e["ortho_u"], ov=e["ortho_v"], jm=e["java_ms"], nm=e["numpy_ms"],
                    ra=e["ratio_vs_numpy"] if e["ratio_vs_numpy"] is not None else float("nan"),
                    res="✅" if e["pass"] else "❌",
                )
            )
    lines.append("")
    lines.append("说明：S 为与 numpy 奇异值的逐元素最大差；重建误差为 ‖A − U·diag(S)·Vt‖∞；正交为 ‖UᵀU−I‖∞ / ‖VtVtᵀ−I‖∞。")
    (results_dir / "svd-compare.md").write_text("\n".join(lines) + "\n", encoding="utf-8")

    ok = all(e["pass"] for row in rows for e in row["routes"])
    print("svd compare ok" if ok else "svd compare FAILED")
    return 0 if ok else 1


if __name__ == "__main__":
    raise SystemExit(main())
