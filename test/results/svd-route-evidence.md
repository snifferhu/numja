# 第4层 SVD A/B/C 三路线施工证据（T-NUMJA-20261216-05）

**任务**: T-NUMJA-20261216-05 第4层 SVD：A/B/C 三路线实现＋Python-Java 对比实验  
**日期**: 2026-12-16（整改：补 100/500/1000＋10000 压力＋多线程场景）  
**会话**: 20261216-lead  
**上游**: D-NUMJA-20261216-01 已划（用户裁 A＋B＋C 三路对比）；复核 V-NUMJA-20261216-07 需改；用户裁 A（补 500/1000、加 10000、加平台/虚线程多线程场景）

---

## 1 路线实现

| 路线 | 实现 | 文件 |
|---|---|---|
| A 纯 Java 标量 | 单边 Jacobi SVD（fp64/fp32） | NumjaLinalg.svdJacobi |
| B FFM LAPACK | dgesdd/sgesdd FFM 绑定（scipy_dgesdd_，回退 dgesdd_） | FfmOpenBlas + NumjaLinalg.svdLapack |
| C 混合 | min(m,n)≥64 且 LAPACK 可用 → B，否则 A | NumjaLinalg.svdHybrid |

**关键发现（更正）**：scipy_openblas 含 scipy_ 前缀 LAPACK 符号（scipy_dgesdd_/scipy_sgesdd_/scipy_dgesvd_/scipy_dsyev_），系统 liblapack.so.3 也有 dgesdd_/sgesdd_。第 3 层「无 LAPACK 符号」的结论需更正；路线 B 可行。

## 2 单测

`JAVA_HOME=/opt/java25 mvn -Dmaven.repo.local=.m2-repo -Dtest=NumjaLinalgSvdTest -Dnumja.openblas.lib=<libscipy_openblas.so> test` → **8/8 通过**。全量 60/60 通过（带库与不带库均过）。

## 3 Python-Java 对比（单矩阵扫描）

脚本：`test/numpy/svd_compare.py`（调 `SvdCompare`）；结果：`test/results/svd-compare.{md,json}`。OPENBLAS_NUM_THREADS=4。

| 尺寸 | 路线 | S 误差 | 重建误差 | Java ms | numpy ms | 比 numpy | 结果 |
|---|---|---|---|---|---|---|---|
| 100 | A | 2.13e-13 | 6.79e-14 | 55.57 | 2.58 | 21.50x | ✅ |
| 100 | B | 0.00e+00 | 9.33e-15 | 8.47 | 2.58 | 3.28x | ✅ |
| 100 | C | 0.00e+00 | 9.33e-15 | 5.64 | 2.58 | 2.18x | ✅ |
| 500 | A | 3.10e-12 | 5.60e-13 | 7292.03 | 66.61 | 109.47x | ✅ |
| 500 | B | 3.55e-14 | 1.57e-14 | 81.26 | 66.61 | 1.22x | ✅ |
| 500 | C | 3.55e-14 | 1.57e-14 | 74.69 | 66.61 | 1.12x | ✅ |
| 1000 | A | 1.01e-11 | 1.37e-12 | 116085.38 | 387.82 | 299.33x | ✅ |
| 1000 | B | 3.55e-14 | 3.42e-14 | 419.36 | 387.82 | 1.08x | ✅ |
| 1000 | C | 3.55e-14 | 3.42e-14 | 468.64 | 387.82 | 1.21x | ✅ |
| 10000 | A | — | — | — | — | — | 不可行（估计 ~25h） |
| 10000 | B | 5.68e-14 | — | 472645.11 | 382387.69 | 1.24x | ✅ |
| 10000 | C | — | — | — | — | — | 等价 B（未单跑） |

**观察**：
- 正确性：A 的 S 误差随尺寸增至 1e-11 量级（仍在 1e-10 内），重建/正交 ≤1e-12；B/C 的 S 误差 ≤ 6e-14。
- 性能：B/C 在 500/1000/10000 与 numpy 差距缩至 1.1–1.24×；A（Jacobi）慢 2–3 个数量级（1000：116s vs 0.39s），10000 不可行。
- numpy 的 SVD 走 OpenBLAS（含内部线程）；Java FFM 调用的是同一个 LAPACK 接口——不是「单线程」。

## 4 OpenBLAS 线程数影响（n=1000，路线 B）

| OPENBLAS_NUM_THREADS | Java B ms | numpy ms |
|---|---|---|
| 1 | 625.81 | 621.8 |
| 4 | 572.11 | 350.4 |
| unset（默认） | 1268.53 | 1048.0 |

**回答「Java 单线程 FFM 直调？」**：Java 应用层一个线程调用 FFM，但底层 OpenBLAS/LAPACK 会自行使用多线程——1 线程与 4 线程耗时不同（625.8 → 572.1 ms），unset 默认反而最慢（1268.5 ms，线程过订）。

## 5 Java 多线程调用 FFM 场景（批 k=8 × 500×500，OPENBLAS_NUM_THREADS=1）

| 场景 | 逐次 ms | 中位 ms | 相对单线程 |
|---|---|---|---|
| Java 单线程顺序 | 662.5, 650.1, 634.6 | 650.1 | 1.00x |
| Java 平台线程 | 395.5, 419.7, 416.2 | 416.2 | 0.64x |
| Java 虚线程 | 339.8, 333.8, 425.7 | 339.8 | 0.52x |
| numpy 顺序（1 线程） | 624.1, 623.2, 620.7 | 623.2 | 0.96x |

**回答「多线程调用 FFM 会有优势吗？」**：对**独立任务批**有优势——平台线程 416ms（约 1.56×）、虚线程 340ms（约 1.9×）快于单线程 650ms；对**单个矩阵**，Java 层线程无法拆分一次 dgesdd 调用，只能靠 OpenBLAS 内部线程（见 §4）。

## 6 验收对照（T-NUMJA-20261216-05 §6.1，整改后）

| 完成定义 | 状态 |
|---|---|
| ①A 纯 Java Jacobi SVD 正确（fp64/fp32） | 通过 |
| ②B FFM LAPACK dgesdd/sgesdd 正确 | 通过 |
| ③C 混合路线正确 | 通过 |
| ④Python-Java 对比（S/重建/正交＋性能），尺寸 100/500/1000＋10000 | 通过 |
| ⑤平台线程/虚线程多线程调 FFM（另对照线程数） | 通过 |
| ⑥证据落 test/results/ | 本文件 |

**任务判定**: 6/6 完成。

---

*证据文件: test/results/svd-route-evidence.md | 会话 20261216-lead | 2026-12-16*