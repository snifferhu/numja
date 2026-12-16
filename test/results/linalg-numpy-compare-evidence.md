# linalg numpy 对照施工证据（T-NUMJA-20261216-02）

**任务**: T-NUMJA-20261216-02 复核遗留：LU 尺寸 100×100＋numpy 对照 Java 集成  
**日期**: 2026-12-16  
**会话**: 20261216-lead  
**上游**: 复核 V-NUMJA-20261216-01 附录；用户 2026-12-16 裁 B；复核 V-NUMJA-20261216-03 需改，用户裁 A（驳回修改）

---

## 1 LU 测试尺寸 50→100

- `NumjaLinalgTest.testLUReconstruction`：`n = 50` → `n = 100`（对齐 R-NUMJA-20261215-01 §3 信号 1）
- 回归：`Tests run: 11, Failures: 0`，BUILD SUCCESS

## 2 numpy 对照 Java 侧集成

沿用既有 `correctness.py`＋`CompareMain` 二进制互操作模式：

1. `test/numpy/linalg_compare.py`：生成确定性输入（种子 20261216）→ 调 CompareMain → 对照 numpy/scipy → 落 `test/results/linalg-numpy-compare.{md,json}`
2. `CompareMain.java`：新增 linalg 段（条件执行，不影响既有 element-wise 路径）

**对照口径：逐元素**（复核 V-03 整改后）：

- Cholesky：唯一分解，L 与 `np.linalg.cholesky` 直接比对
- LU：Java perm 构造置换矩阵 P，与 `scipy.linalg.lu` 的 P/L/U 直接比对
- QR：`np.linalg.qr(mode='complete')` 取完整 Q(40×40)、R(40×30) 直接比对，另验 Q 正交性

| 检查 | 尺寸 | Java 最大误差 | 结果 |
|---|---|---|---|
| cholesky_L | 100×100 | 7.105e-15 | ✅ |
| lu_P | 100×100 | 0.000e+00 | ✅ |
| lu_L | 100×100 | 1.057e-14 | ✅ |
| lu_U | 100×100 | 8.527e-14 | ✅ |
| qr_Q | 40×30 | 6.245e-16 | ✅ |
| qr_R | 40×30 | 4.441e-15 | ✅ |
| qr_orthogonality | 40×30 | 1.110e-15 | ✅ |

容差 ATOL=1e-10。**7/7 通过**。

## 3 回归

- `correctness.py`：36/36 通过（CompareMain element-wise 路径未破坏）
- `NumjaLinalgTest`：11/11 通过

## 4 验收对照（T-NUMJA-20261216-02 §6.1）

| 完成定义 | 状态 |
|---|---|
| ①LU 测试 100×100 重建 < 1e-10 | 通过 |
| ②numpy 对照 Java 侧逐元素跑通并落证据 | 通过（7/7） |

**任务判定**: 2/2 完成。

---

*证据文件: test/results/linalg-numpy-compare-evidence.md | 会话 20261216-lead | 2026-12-16*