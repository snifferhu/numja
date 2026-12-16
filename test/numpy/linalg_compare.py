#!/usr/bin/env python3
"""linalg numpy 对照：numja (Java) vs scipy/numpy。

沿用 test/numpy/correctness.py 的互操作模式：
1. 本脚本生成确定性输入（linalg_in.bin / linalg_spd_in.bin / linalg_qr_in.bin + meta）；
2. 调 CompareMain 跑 Java 分解（out_lu/out_qr/out_chol.bin）；
3. numpy/scipy 为参照，逐元素对照：
   - Cholesky：唯一分解，L 直接逐元素比对；
   - LU：Java perm 转置换矩阵 P 后，P/L/U 直接逐元素比对；
   - QR：mode='complete' 下 Q/R 直接逐元素比对，另验 Q 正交性。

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

    # square matrix for LU (+ separate SPD for Cholesky)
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


def size_label(row: dict) -> str:
    if "m" in row:
        return str(row["m"]) + "×" + str(row["n"])
    return str(row["n"]) + "×" + str(row["n"])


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

    # ---- reference data (same seed as make_inputs) ----
    rng = np.random.default_rng(SEED)
    a = rng.normal(0.0, 1.0, (N, N))
    b = rng.normal(0.0, 1.0, (N, N))
    spd = b @ b.T + N * np.eye(N)
    a_rect = np.random.default_rng(SEED + 1).normal(0.0, 1.0, (M, K))

    checks = []

    # ---- Cholesky: unique decomposition, element-wise L ----
    l_numpy = np.linalg.cholesky(spd)
    l_java = read_bin(data_dir / "out_chol.bin").reshape(N, N)
    chol_err = max_abs(l_java, l_numpy)
    checks.append({
        "op": "cholesky_L",
        "n": N,
        "max_abs_err": chol_err,
        "tol": ATOL,
        "pass": chol_err < ATOL,
    })

    # ---- LU: element-wise P / L / U (Java perm -> permutation matrix) ----
    p_numpy, l_numpy, u_numpy = scipy_lu(a)
    lu_flat = read_bin(data_dir / "out_lu.bin")
    l_java = lu_flat[: N * N].reshape(N, N)
    u_java = lu_flat[N * N:].reshape(N, N)
    perm_java = np.fromfile(data_dir / "out_lu_perm.bin", dtype="<i4").astype(int)
    p_java = np.zeros((N, N))
    for i in range(N):
        p_java[perm_java[i], i] = 1.0

    p_err = max_abs(p_java, p_numpy)
    l_err = max_abs(l_java, l_numpy)
    u_err = max_abs(u_java, u_numpy)
    checks.append({"op": "lu_P", "n": N, "max_abs_err": p_err, "tol": ATOL, "pass": p_err < ATOL})
    checks.append({"op": "lu_L", "n": N, "max_abs_err": l_err, "tol": ATOL, "pass": l_err < ATOL})
    checks.append({"op": "lu_U", "n": N, "max_abs_err": u_err, "tol": ATOL, "pass": u_err < ATOL})

    # ---- QR: element-wise Q / R (complete) + orthogonality ----
    q_numpy, r_numpy = np.linalg.qr(a_rect, mode="complete")
    qr_flat = read_bin(data_dir / "out_qr.bin")
    q_java = qr_flat[: M * M].reshape(M, M)
    r_java = qr_flat[M * M:].reshape(M, K)

    q_err = max_abs(q_java, q_numpy)
    r_err = max_abs(r_java, r_numpy)
    ortho_err = max_abs(q_java.T @ q_java, np.eye(M))
    checks.append({"op": "qr_Q", "m": M, "n": K, "max_abs_err": q_err, "tol": ATOL, "pass": q_err < ATOL})
    checks.append({"op": "qr_R", "m": M, "n": K, "max_abs_err": r_err, "tol": ATOL, "pass": r_err < ATOL})
    checks.append({
        "op": "qr_orthogonality",
        "m": M,
        "n": K,
        "max_abs_err": ortho_err,
        "tol": ATOL,
        "pass": ortho_err < ATOL,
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
        "| 检查 | 尺寸 | Java 最大误差 | 结果 |",
        "|---|---|---|---|",
    ]
    for row in checks:
        lines.append(
            f"| {row['op']} | {size_label(row)} | {row['max_abs_err']:.3e} | {'✅' if row['pass'] else '❌'} |"
        )
    lines.append("")
    lines.append("口径：逐元素对照。LU 由 Java perm 构造置换矩阵 P，与 scipy 的 P/L/U 直接比对；QR 用 numpy mode='complete' 取完整 Q(40×40)、R(40×30) 直接比对，另验 Q 正交性；Cholesky 为唯一分解，L 直接比对。")
    (results_dir / "linalg-numpy-compare.md").write_text("\n".join(lines) + "\n", encoding="utf-8")

    for row in checks:
        if not row["pass"]:
            print("FAIL " + str(row))
    print(f"{passed}/{len(checks)} linalg numpy comparisons passed")
    return 0 if passed == len(checks) else 1


if __name__ == "__main__":
    raise SystemExit(main())
