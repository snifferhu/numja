#!/usr/bin/env python3
"""linalg numpy 对照：numja (Java) vs scipy/numpy。

沿用 test/numpy/correctness.py 的互操作模式：
1. 本脚本生成确定性输入（linalg_in.bin / linalg_spd_in.bin / linalg_meta.txt）；
2. 调 CompareMain 跑 Java 分解（out_lu/out_qr/out_chol.bin）；
3. numpy/scipy 为参照，逐元素对照：
   - Cholesky：唯一分解，直接逐元素比对；
   - LU：P×L×U 重建比对（约定不同，比对重建而非 L/U 本体）；
   - QR：Q×R 重建比对＋Q 正交性。

结果落 test/results/linalg-numpy-compare.{md,json}。
"""

from __future__ import annotations

import argparse
import subprocess
import sys
from pathlib import Path

import numpy as np
from scipy.linalg import lu as scipy_lu

sys.path.insert(0, str(Path(__file__).resolve().parent))
import env as env_mod  # noqa: E402

ATOL = 1e-10
RTOL = 1e-12
N = 100  # square matrix size
M, K = 40, 30  # QR rectangular size
SEED = 20261216


def write_bin(path: Path, values: np.ndarray) -> None:
    values.astype("<f8").tofile(path)


def read_bin(path: Path) -> np.ndarray:
    return np.fromfile(path, dtype="<f8")


def make_inputs(data_dir: Path) -> None:
    data_dir.mkdir(parents=True, exist_ok=True)
    rng = np.random.default_rng(SEED)

    # square matrix for LU + Cholesky (SPD built separately)
    a = rng.normal(0.0, 1.0, (N, N))
    write_bin(data_dir / "linalg_in.bin", a.ravel())
    (data_dir / "linalg_meta.txt").write_text(f"{N} {N}", encoding="utf-8")

    # SPD matrix for Cholesky: B B^T + N I
    b = rng.normal(0.0, 1.0, (N, N))
    spd = b @ b.T + N * np.eye(N)
    write_bin(data_dir / "linalg_spd_in.bin", spd.ravel())

    # rectangular matrix for QR
    a_rect = np.random.default_rng(SEED + 1).normal(0.0, 1.0, (M, K))
    write_bin(data_dir / "linalg_qr_in.bin", a_rect.ravel())
    (data_dir / "linalg_qr_meta.txt").write_text(f"{M} {K}", encoding="utf-8")


def run_java(repo_root: Path, java_home: str | None, data_dir: Path) -> None:
    java = str(Path(java_home) / "bin" / "java") if java_home else "java"
    separator = ";" if sys.platform.startswith("win") else ":"
    classpath = (
        str(repo_root / "target" / "classes")
        + separator
        + str(repo_root / "target" / "test-classes")
    )
    command = [
        java,
        "--add-modules",
        "jdk.incubator.vector",
        "-cp",
        classpath,
        "io.github.snifferhu.numja.compare.CompareMain",
        str(data_dir),
    ]
    result = subprocess.run(command, capture_output=True, text=True, check=False)
    if result.returncode != 0:
        raise SystemExit("CompareMain failed: " + result.stderr)


def max_abs(a: np.ndarray, b: np.ndarray) -> float:
    return float(np.max(np.abs(a - b)))


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--repo-root", type=Path, default=Path(__file__).resolve().parents[2])
    parser.add_argument("--java-home", default=None)
    parser.add_argument("--data-dir", type=Path, default=None)
    parser.add_argument("--results-dir", type=Path, default=None)
    args = parser.parse_args()

    repo_root: Path = args.repo_root.resolve()
    data_dir = (args.data_dir or repo_root / "test" / "data" / "linalg-compare").resolve()
    results_dir = (args.results_dir or repo_root / "test" / "results").resolve()

    make_inputs(data_dir)
    run_java(repo_root, args.java_home, data_dir)

    rng = np.random.default_rng(SEED)
    a = rng.normal(0.0, 1.0, (N, N))
    b = rng.normal(0.0, 1.0, (N, N))
    spd = b @ b.T + N * np.eye(N)
    a_rect = np.random.default_rng(SEED + 1).normal(0.0, 1.0, (M, K))

    checks = []

    # ---- Cholesky: unique decomposition, element-wise ----
    l_numpy = np.linalg.cholesky(spd)
    l_java = read_bin(data_dir / "out_chol.bin").reshape(N, N)
    chol_err = max_abs(l_java, l_numpy)
    checks.append({
        "op": "cholesky",
        "n": N,
        "max_abs_err": chol_err,
        "tol": ATOL,
        "pass": chol_err < ATOL,
    })

    # ---- LU: reconstruction A = P L U ----
    p_numpy, l_n, u_n = scipy_lu(a)
    lu_flat = read_bin(data_dir / "out_lu.bin")
    l_java = lu_flat[: N * N].reshape(N, N)
    u_java = lu_flat[N * N:].reshape(N, N)
    perm_java = np.fromfile(data_dir / "out_lu_perm.bin", dtype="<i4").astype(int)
    # Java convention: A[perm[i], j] = (L U)[i, j]  =>  A = P^{-1} (L U) with P[i, perm[i]]=1
    lu_recon_java = np.zeros((N, N))
    for i in range(N):
        lu_recon_java[perm_java[i], :] = (l_java @ u_java)[i, :]
    lu_err = max_abs(lu_recon_java, a)
    # numpy reference reconstruction
    lu_recon_numpy = p_numpy @ (l_n @ u_n)
    lu_err_numpy = max_abs(lu_recon_numpy, a)
    checks.append({
        "op": "lu_reconstruction",
        "n": N,
        "max_abs_err": lu_err,
        "numpy_ref_err": lu_err_numpy,
        "tol": ATOL,
        "pass": lu_err < ATOL and lu_err_numpy < ATOL,
    })

    # ---- QR: reconstruction A = Q R + orthogonality ----
    q_numpy, r_numpy = np.linalg.qr(a_rect)
    qr_flat = read_bin(data_dir / "out_qr.bin")
    q_java = qr_flat[: M * M].reshape(M, M)
    r_java = qr_flat[M * M:].reshape(M, K)
    qr_recon = q_java @ r_java
    qr_err = max_abs(qr_recon, a_rect)
    qtq = q_java.T @ q_java
    ortho_err = max_abs(qtq, np.eye(M))
    qr_recon_numpy_err = max_abs(q_numpy @ r_numpy, a_rect)
    checks.append({
        "op": "qr_reconstruction",
        "m": M,
        "n": K,
        "max_abs_err": qr_err,
        "ortho_err": ortho_err,
        "numpy_ref_err": qr_recon_numpy_err,
        "tol": ATOL,
        "pass": qr_err < ATOL and ortho_err < ATOL,
    })

    passed = sum(1 for row in checks if row["pass"])
    report = {
        "atol": ATOL,
        "rtol": RTOL,
        "seed": SEED,
        "passed": passed,
        "total": len(checks),
        "checks": checks,
    }
    env_mod.write_json(results_dir / "linalg-numpy-compare.json", report)

    lines = [
        "# linalg numpy 对照（numja Java vs scipy/numpy）",
        "",
        f"- 容差：ATOL={ATOL}",
        f"- 种子：{SEED}",
        f"- 通过：{passed}/{len(checks)}",
        "",
        "| 检查 | 尺寸 | Java 最大误差 | numpy 参照误差 | 结果 |",
        "|---|---|---|---|---|",
    ]
    for row in checks:
        size = str(row.get("n", "")) + ("×" + str(row.get("m", "")) if "m" in row else "")
        ref = row.get("numpy_ref_err", row.get("ortho_err", "—"))
        lines.append(
            f"| {row['op']} | {size} | {row['max_abs_err']:.3e} | {ref if isinstance(ref, str) else f'{ref:.3e}'} | {'✅' if row['pass'] else '❌'} |"
        )
    lines.append("")
    lines.append("说明：LU/QR 约定与 numpy 不同，对照口径为重建误差＋正交性；Cholesky 为唯一分解直接逐元素对照。")
    (results_dir / "linalg-numpy-compare.md").write_text("\n".join(lines) + "\n", encoding="utf-8")

    for row in checks:
        if not row["pass"]:
            print("FAIL " + str(row))
    print(f"{passed}/{len(checks)} linalg numpy comparisons passed")
    return 0 if passed == len(checks) else 1


if __name__ == "__main__":
    raise SystemExit(main())
