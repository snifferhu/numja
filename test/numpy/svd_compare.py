#!/usr/bin/env python3
"""SVD Python-Java comparison: numpy vs numja routes A/B/C.

Sections:
  1. single-matrix sweep: sizes 100/500/1000/10000 (10000 = stress; route A omitted)
  2. OpenBLAS thread-count effect (n=1000, route B vs numpy): 1 / 4 / unset
  3. Java multithread scenarios (batch k matrices, OPENBLAS_NUM_THREADS=1):
     single thread / platform threads / virtual threads, vs numpy sequential

Set OPENBLAS_NUM_THREADS (default 4) before running for the sweep numerics.
Results: test/results/svd-compare.{md,json}.
"""

from __future__ import annotations

import argparse
import json
import os
import statistics
import subprocess
import sys
import time
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import env as env_mod  # noqa: E402

ATOL = 1e-10
SEED = 20261216

THREADS = os.environ.get("OPENBLAS_NUM_THREADS", "4")
os.environ.setdefault("OPENBLAS_NUM_THREADS", THREADS)
import numpy as np  # noqa: E402


def write_bin(path: Path, values: np.ndarray) -> None:
    np.ascontiguousarray(values, dtype="<f8").tofile(path)


def read_bin(path: Path) -> np.ndarray:
    return np.fromfile(path, dtype="<f8")


def java_cmd(repo_root: Path, java_home: str | None, openblas_lib: str | None, extra: list[str]) -> list[str]:
    java = str(Path(java_home) / "bin" / "java") if java_home else "java"
    separator = ";" if sys.platform.startswith("win") else ":"
    classpath = (
        str(repo_root / "target" / "classes")
        + separator
        + str(repo_root / "target" / "test-classes")
    )
    cmd = [java, "-Xmx12g"]
    if openblas_lib:
        cmd.append("-Dnumja.openblas.lib=" + openblas_lib)
    cmd += ["--add-modules", "jdk.incubator.vector", "-cp", classpath] + extra
    return cmd


def run_java(repo_root, java_home, openblas_lib, extra, threads: str | None) -> subprocess.CompletedProcess:
    env = dict(os.environ)
    if threads is None:
        env.pop("OPENBLAS_NUM_THREADS", None)
    else:
        env["OPENBLAS_NUM_THREADS"] = threads
    return subprocess.run(java_cmd(repo_root, java_home, openblas_lib, extra),
                          env=env, capture_output=True, text=True, check=False)


def max_abs(x) -> float:
    return float(np.max(np.abs(x))) if np.size(x) else 0.0


def median_ms(vals) -> float:
    return float(statistics.median(vals))


def time_numpy_once(a: np.ndarray, reps: int) -> tuple[float, np.ndarray]:
    """Returns (ms, s) where ms is the median of reps timed svd calls."""
    times = []
    s = None
    for _ in range(reps):
        t0 = time.perf_counter()
        _u, s, _vt = np.linalg.svd(a, full_matrices=False)
        times.append((time.perf_counter() - t0) * 1000.0)
    return median_ms(times), s


def numpy_subprocess_ms(matrix_path: Path, n: int, threads, reps: int, batch_k: int = 1) -> dict:
    code = (
        "import json, time, numpy as np\n"
        f"raw = np.fromfile(r'{matrix_path}', dtype='<f8')\n"
        f"n = {n}\n"
        f"k = {batch_k}\n"
        "mats = [raw.reshape(n, n)] if k == 1 else [raw.reshape(k, n, n)[i] for i in range(k)]\n"
        "np.linalg.svd(mats[0], full_matrices=False)\n"
        "ts = []\n"
        f"for _ in range({reps}):\n"
        "    t0 = time.perf_counter()\n"
        "    for m in mats:\n"
        "        np.linalg.svd(m, full_matrices=False)\n"
        "    ts.append((time.perf_counter() - t0) * 1000.0)\n"
        "print(json.dumps({'ms': ts}))\n"
    )
    env = dict(os.environ)
    if threads is None:
        env.pop("OPENBLAS_NUM_THREADS", None)
    else:
        env["OPENBLAS_NUM_THREADS"] = threads
    out = subprocess.run([sys.executable, "-c", code], env=env, capture_output=True, text=True)
    if out.returncode != 0:
        raise SystemExit("numpy subprocess failed: " + out.stderr[-500:])
    return json.loads(out.stdout.strip())


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--repo-root", type=Path, default=Path(__file__).resolve().parents[2])
    parser.add_argument("--java-home", default=None)
    parser.add_argument("--openblas-lib", default=None)
    parser.add_argument("--sizes", default="100,500,1000,10000")
    parser.add_argument("--threads", default=THREADS)
    parser.add_argument("--mt-size", type=int, default=500)
    parser.add_argument("--mt-k", type=int, default=8)
    parser.add_argument("--mt-reps", type=int, default=3)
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

        if n >= 10000:
            routes, iters, write_factors, warmup = "B", 1, "false", "false"
        else:
            routes, iters, write_factors, warmup = "ABC", (5 if n <= 100 else 1), "true", "true"

        proc = run_java(repo_root, args.java_home, args.openblas_lib,
                        ["io.github.snifferhu.numja.compare.SvdCompare", str(data_dir),
                         str(iters), routes, write_factors, warmup], args.threads)
        if proc.returncode != 0:
            raise SystemExit("SvdCompare failed: " + proc.stderr[-800:])
        timing = dict(line.split() for line in (data_dir / "out_svd_timing.txt").read_text().splitlines())
        lapack_available = timing.get("lapack") == "true"

        if n >= 10000:
            np_ms, s_np = time_numpy_once(a, 1)
        else:
            np_ms, s_np = time_numpy_once(a, 5)

        route_entries = []
        for route in "ABC":
            if route == "A" and n >= 10000:
                route_entries.append({"route": "A", "skipped": "infeasible (Jacobi too slow at 10000)"})
                continue
            if route not in routes:
                route_entries.append({"route": route, "skipped": ("等价 B（未单跑）" if route == "C" and n >= 10000 else "未跑")})
                continue
            if route in ("B", "C") and not lapack_available:
                route_entries.append({"route": route, "skipped": "LAPACK unavailable"})
                continue
            s_path = data_dir / f"out_svd_{route}_s.bin"
            if not s_path.exists():
                route_entries.append({"route": route, "skipped": "no output"})
                continue
            s = read_bin(s_path)
            s_err = max_abs(s - s_np)
            entry = {"route": route, "s_err": s_err, "java_ms": int(timing[route + "_ns"]) / 1e6,
                     "numpy_ms": np_ms,
                     "ratio": (int(timing[route + "_ns"]) / 1e6 / np_ms) if np_ms > 0 else None}
            if write_factors == "true":
                u = read_bin(data_dir / f"out_svd_{route}_u.bin").reshape(n, n)
                vt = read_bin(data_dir / f"out_svd_{route}_vt.bin").reshape(n, n)
                recon = u @ np.diag(s) @ vt
                entry["recon_err"] = max_abs(recon - a)
                entry["ortho_u"] = max_abs(u.T @ u - np.eye(n))
                entry["ortho_v"] = max_abs(vt @ vt.T - np.eye(n))
                entry["pass"] = (s_err < ATOL and entry["recon_err"] < ATOL
                                 and entry["ortho_u"] < ATOL and entry["ortho_v"] < ATOL)
            else:
                entry["pass"] = s_err < ATOL
            route_entries.append(entry)
        rows.append({"size": n, "lapack": lapack_available, "routes": route_entries})

    # ---- OpenBLAS thread-count effect (n=1000) ----
    thread_rows = []
    n = 1000 if 1000 not in sizes else 1000
    rng = np.random.default_rng(SEED + 1000)
    a1000 = rng.normal(0.0, 1.0, (n, n))
    write_bin(data_dir / "svd_in.bin", a1000.ravel())
    (data_dir / "svd_meta.txt").write_text(f"{n} {n}", encoding="utf-8")
    for th in ["1", "4", "unset"]:
        proc = run_java(repo_root, args.java_home, args.openblas_lib,
                        ["io.github.snifferhu.numja.compare.SvdCompare", str(data_dir),
                         "1", "B", "false", "true"], None if th == "unset" else th)
        if proc.returncode == 0:
            timing = dict(line.split() for line in (data_dir / "out_svd_timing.txt").read_text().splitlines())
            jms = int(timing["B_ns"]) / 1e6
        else:
            jms = None
        npm = numpy_subprocess_ms(data_dir / "svd_in.bin", n, None if th == "unset" else th, 3)
        thread_rows.append({"threads": th, "java_ms": jms, "numpy_ms": median_ms(npm["ms"])})

    # ---- multithread batch scenario (k matrices, n=mt_size) ----
    mt_n = args.mt_size
    mt_k = args.mt_k
    rng = np.random.default_rng(SEED + mt_n + 7)
    batch = rng.normal(0.0, 1.0, (mt_k, mt_n, mt_n))
    write_bin(data_dir / "svdmt_in.bin", batch.ravel())
    (data_dir / "svdmt_meta.txt").write_text(f"{mt_n} {mt_k}", encoding="utf-8")
    mt = {"n": mt_n, "k": mt_k, "java": {}, "numpy_ms": None}
    proc = run_java(repo_root, args.java_home, args.openblas_lib,
                    ["io.github.snifferhu.numja.compare.SvdThreadCompare", str(data_dir), str(args.mt_reps)],
                    "1")
    if proc.returncode == 0:
        lines = (data_dir / "out_svdmt_timing.txt").read_text().splitlines()
        for line in lines:
            if line.startswith("single_ms "):
                mt["java"]["single"] = [float(x) for x in line.split()[1].split(",")]
            elif line.startswith("platform_ms "):
                mt["java"]["platform"] = [float(x) for x in line.split()[1].split(",")]
            elif line.startswith("virtual_ms "):
                mt["java"]["virtual"] = [float(x) for x in line.split()[1].split(",")]
    npr = numpy_subprocess_ms(data_dir / "svdmt_in.bin", mt_n, "1", args.mt_reps, batch_k=mt_k)
    mt["numpy_ms"] = npr["ms"]

    report = {"atol": ATOL, "seed": SEED, "threads": args.threads, "sizes": sizes,
              "rows": rows, "thread_rows": thread_rows, "multithread": mt}
    env_mod.write_json(results_dir / "svd-compare.json", report)

    lines = [
        "# SVD Python-Java 对比（numpy vs numja A/B/C 路线）",
        "",
        f"- 容差：ATOL={ATOL}；种子：{SEED}；OPENBLAS_NUM_THREADS={args.threads}",
        "- 路线：A=纯 Java Jacobi，B=FFM LAPACK dgesdd，C=混合（阈值 64）",
        "",
        "## 1 单矩阵尺寸扫描",
        "",
        "| 尺寸 | 路线 | S 误差 | 重建误差 | U 正交 | Vt 正交 | Java ms | numpy ms | 比 numpy | 结果 |",
        "|---|---|---|---|---|---|---|---|---|---|",
    ]
    for row in rows:
        for e in row["routes"]:
            if "skipped" in e:
                lines.append(f"| {row['size']} | {e['route']} | — | — | — | — | — | — | — | {e['skipped']} |")
            else:
                lines.append(
                    "| {n} | {r} | {se:.2e} | {re} | {ou} | {ov} | {jm:.2f} | {nm:.2f} | {ra:.2f}x | {res} |".format(
                        n=row["size"], r=e["route"], se=e["s_err"],
                        re="{:.2e}".format(e["recon_err"]) if "recon_err" in e else "—",
                        ou="{:.2e}".format(e["ortho_u"]) if "ortho_u" in e else "—",
                        ov="{:.2e}".format(e["ortho_v"]) if "ortho_v" in e else "—",
                        jm=e["java_ms"], nm=e["numpy_ms"],
                        ra=e["ratio"] if e["ratio"] is not None else float("nan"),
                        res="✅" if e["pass"] else "❌",
                    )
                )
    lines += [
        "",
        "## 2 OpenBLAS 线程数影响（n=1000，路线 B vs numpy）",
        "",
        "| OPENBLAS_NUM_THREADS | Java B ms | numpy ms |",
        "|---|---|---|",
    ]
    for row in thread_rows:
        lines.append(f"| {row['threads']} | {row['java_ms'] if row['java_ms'] is not None else '—'} | {row['numpy_ms']:.1f} |")
    lines += [
        "",
        "## 3 Java 多线程场景（批 k={k} 个 {n}×{n}，OPENBLAS_NUM_THREADS=1）".format(k=mt["k"], n=mt["n"]),
        "",
        "| 场景 | 逐次 ms | 中位 ms | 相对单线程 |",
        "|---|---|---|---|",
    ]
    if mt["java"]:
        single_med = median_ms(mt["java"].get("single", [float("nan")]))
        for key, label in [("single", "Java 单线程顺序"), ("platform", "Java 平台线程"), ("virtual", "Java 虚线程")]:
            vals = mt["java"].get(key)
            if vals:
                lines.append(f"| {label} | {', '.join(f'{v:.1f}' for v in vals)} | {median_ms(vals):.1f} | {median_ms(vals)/single_med:.2f}x |")
        if mt["numpy_ms"]:
            lines.append(f"| numpy 顺序（1 线程） | {', '.join(f'{v:.1f}' for v in mt['numpy_ms'])} | {median_ms(mt['numpy_ms']):.1f} | {median_ms(mt['numpy_ms'])/single_med:.2f}x |")
    lines += [
        "",
        "说明：S 误差为与 numpy 奇异值的逐元素最大差；重建误差 ‖A − U·diag(S)·Vt‖∞；正交 ‖UᵀU−I‖∞ / ‖VtVtᵀ−I‖∞。",
        "10000 尺寸：路线 A（Jacobi）不可行（估计约 25 小时），仅跑 B 与 numpy；C 在 10000 等价于 B。",
    ]
    (results_dir / "svd-compare.md").write_text("\n".join(lines) + "\n", encoding="utf-8")
    print("svd compare done")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
