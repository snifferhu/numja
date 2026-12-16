# 第4层 SVD A/B/C 三路线施工证据（T-NUMJA-20261216-05）

**任务**: T-NUMJA-20261216-05 第4层 SVD：A/B/C 三路线实现＋Python-Java 对比实验  
**日期**: 2026-12-16  
**会话**: 20261216-lead  
**上游**: D-NUMJA-20261216-01 已划（用户 2026-12-16 裁 A＋B＋C 三路对比实验）

---

## 1 路线实现

| 路线 | 实现 | 文件 |
|---|---|---|
| A 纯 Java 标量 | 单边 Jacobi SVD（fp64/fp32） | NumjaLinalg.svdJacobi |
| B FFM LAPACK | dgesdd/sgesdd FFM 绑定（scipy_dgesdd_，回退 dgesdd_） | FfmOpenBlas + NumjaLinalg.svdLapack |
| C 混合 | min(m,n)≥64 且 LAPACK 可用 → B，否则 A | NumjaLinalg.svdHybrid |

**关键发现（更正）**：scipy_openblas 实际含 scipy_ 前缀 LAPACK 符号（scipy_dgesdd_/scipy_sgesdd_/scipy_dgesvd_/scipy_dsyev_），系统 liblapack.so.3 也有 dgesdd_/sgesdd_。第 3 层「scipy_openblas 无 LAPACK 符号」的结论需更正——当时未查 scipy_ 前缀。路线 B 可行。

## 2 单测

`JAVA_HOME=/opt/java25 mvn -Dmaven.repo.local=.m2-repo -Dtest=NumjaLinalgSvdTest -Dnumja.openblas.lib=<libscipy_openblas.so> test`
→ **8/8 通过**（Jacobi 方形/矩形/full；LAPACK；Hybrid；S 一致性；fp32）。

## 3 Python-Java 对比（numpy vs A/B/C）

脚本：`test/numpy/svd_compare.py`（调 `SvdCompare`）；结果：`test/results/svd-compare.{md,json}`。

| 尺寸 | 路线 | S 误差 | 重建误差 | U 正交 | Vt 正交 | Java ms | numpy ms | 比 numpy | 结果 |
|---|---|---|---|---|---|---|---|---|---|
| 50 | A | 9.41e-14 | 2.80e-14 | 1.01e-15 | 1.20e-14 | 18.74 | 17.94 | 1.04x | ✅ |
| 50 | B | 0.00e+00 | 7.33e-15 | 2.66e-15 | 2.00e-15 | 14.70 | 17.94 | 0.82x | ✅ |
| 50 | C | 9.41e-14 | 2.80e-14 | 1.01e-15 | 1.20e-14 | 12.34 | 17.94 | 0.69x | ✅ |
| 100 | A | 2.13e-13 | 6.79e-14 | 1.11e-15 | 2.38e-14 | 58.50 | 4.13 | 14.15x | ✅ |
| 100 | B | 0.00e+00 | 8.88e-15 | 2.66e-15 | 3.11e-15 | 34.28 | 4.13 | 8.29x | ✅ |
| 100 | C | 0.00e+00 | 8.88e-15 | 2.66e-15 | 3.11e-15 | 23.80 | 4.13 | 5.76x | ✅ |
| 200 | A | 8.42e-13 | 1.79e-13 | 1.44e-15 | 6.13e-14 | 335.47 | 13.01 | 25.78x | ✅ |
| 200 | B | 0.00e+00 | 1.24e-14 | 2.44e-15 | 3.11e-15 | 172.76 | 13.01 | 13.28x | ✅ |
| 200 | C | 0.00e+00 | 1.24e-14 | 2.44e-15 | 3.11e-15 | 103.89 | 13.01 | 7.98x | ✅ |

**观察**：
- 正确性：三路线 S 误差 ≤ 1e-12，重建误差 ≤ 2e-13，正交性 ≤ 6e-14（均远低于 1e-10）
- 性能：Java 三路线均慢于 numpy（numpy 走多线程 LAPACK；Java 为单线程 FFM 直调）
- 路线间：C（混合）最快于 A；B（LAPACK）优于 A（Jacobi）；numpy 仍最快

## 4 验收对照（T-NUMJA-20261216-05 §6.1）

| 完成定义 | 状态 |
|---|---|
| ①A 纯 Java Jacobi SVD（fp64/fp32）正确 | 通过 |
| ②B FFM LAPACK dgesdd/sgesdd 正确 | 通过 |
| ③C 混合路线正确 | 通过 |
| ④Python-Java 对比（S/重建/正交＋性能） | 通过 |
| ⑤证据落 test/results/ | 本文件 |

**任务判定**: 5/5 完成。

---

*证据文件: test/results/svd-route-evidence.md | 会话 20261216-lead | 2026-12-16*