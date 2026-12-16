# linalg numpy 对照施工证据（T-NUMJA-20261216-02）

**任务**: T-NUMJA-20261216-02 复核遗留：LU 尺寸 100×100＋numpy 对照 Java 集成  
**日期**: 2026-12-16  
**会话**: 20261216-lead  
**上游**: 复核 V-NUMJA-20261216-01 附录；用户 2026-12-16 裁 B

---

## 1 LU 测试尺寸 50→100

- `NumjaLinalgTest.testLUReconstruction`：`n = 50` → `n = 100`（对齐 R-NUMJA-20261215-01 §3 信号 1）
- 回归：`Tests run: 11, Failures: 0`，BUILD SUCCESS

## 2 numpy 对照 Java 侧集成

沿用既有 `correctness.py`＋`CompareMain` 二进制互操作模式：

1. `test/numpy/linalg_compare.py`（重写）：生成确定性输入（种子 20261216）→ 调 CompareMain → 对照 numpy/scipy → 落 `test/results/linalg-numpy-compare.{md,json}`
2. `CompareMain.java`：新增 linalg 段（条件执行，不影响既有 element-wise 路径）——读 `linalg_in.bin`/`linalg_meta.txt`/`linalg_spd_in.bin`/`linalg_qr_in.bin`/`linalg_qr_meta.txt`，写 `out_lu.bin`/`out_lu_perm.bin`/`out_qr.bin`/`out_chol.bin`

**对照口径**（约定差异如实记录）：

| 检查 | 尺寸 | 口径 | Java 最大误差 | numpy 参照误差 | 结果 |
|---|---|---|---|---|---|
| Cholesky | 100×100 | 唯一分解，逐元素直接对照 | 7.105e-15 | — | 通过 |
| LU | 100×100 | P×L×U 重建对照（约定不同，不逐元素比 L/U 本体） | 6.550e-15 | 7.327e-15 | 通过 |
| QR | 40×30 | Q×R 重建对照＋Q 正交性 | 3.497e-15 | 1.776e-15 | 通过 |

容差 ATOL=1e-10。**3/3 通过**。

## 3 回归

- `correctness.py`：36/36 通过（CompareMain element-wise 路径未破坏）
- `NumjaLinalgTest`：11/11 通过

## 4 验收对照（T-NUMJA-20261216-02 §6.1）

| 完成定义 | 状态 |
|---|---|
| ①LU 测试 100×100 重建 < 1e-10 | 通过 |
| ②numpy 对照 Java 侧跑通并落证据 | 通过（3/3） |

**任务判定**: 2/2 完成。

---

*证据文件: test/results/linalg-numpy-compare-evidence.md | 会话 20261216-lead | 2026-12-16*