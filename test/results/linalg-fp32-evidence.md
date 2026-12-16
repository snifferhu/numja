# 线性代数分解 fp32 施工证据

**任务**: T-NUMJA-20261216-01 LU/QR/Cholesky fp32（float[]）支持  
**日期**: 2026-12-16  
**会话**: 20261216-lead  
**上游**: 复核 V-NUMJA-20261216-01（fp32 缺位）；用户 2026-12-16 裁 A：fp32 在范围内

---

## 1 正确性验证（fp32，容差 1e-5）

| 分解 | 测试 | 结果 | 容差 |
|---|---|---|---|
| LU | A = P×L×U 重建（50×50 float） | 通过 | < 1e-5 |
| QR | A = Q×R 重建（40×30 float） | 通过 | < 1e-5 |
| QR | Q 正交性 Q^TQ = I（40×40 float） | 通过 | < 1e-5 |
| Cholesky | A = L×L^T 重建（40×40 SPD float） | 通过 | < 1e-5 |
| Cholesky | 非正定矩阵抛异常 | 通过 | — |
| LU | 奇异矩阵抛异常 | 通过 | — |

**测试数**: 11/11 通过（fp64 6 ＋ fp32 5）

> 注：fp32 Cholesky 测试矩阵按最大绝对值归一化到 O(1)，因 fp32 仅 ~7 位十进制精度，绝对容差 1e-5 只对 O(1) 量级矩阵有意义；归一化不改变 SPD 性质。

---

## 2 实现落点

| 文件 | 变更 |
|---|---|
| `src/main/java/io/github/snifferhu/numja/NumjaLinalg.java` | 新增 float[] 重载 lu/qr/cholesky ＋ LUResultF/QRResultF |
| `test/java/io/github/snifferhu/numja/NumjaLinalgTest.java` | 新增 5 个 fp32 测试 ＋ float 辅助方法 |

**fp32 API**：
- `NumjaLinalg.lu(float[] a, int m, int n)` → `LUResultF`
- `NumjaLinalg.qr(float[] a, int m, int n)` → `QRResultF`
- `NumjaLinalg.cholesky(float[] a, int n)` → `float[]`

**阈值**：fp32 LU 奇异判定 `1e-6f`；QR 反射跳过 `norm<1e-6f`／`vNorm<1e-12f`；Cholesky 非正定 `sum<=0`。

---

## 3 验收对照（T-NUMJA-20261216-01 §6.1）

| 完成定义 | 状态 |
|---|---|
| ①fp32 LU 重建 < 1e-5 | 通过 |
| ②fp32 QR 重建 < 1e-5 且 Q 正交 < 1e-5 | 通过 |
| ③fp32 Cholesky 重建 < 1e-5（SPD） | 通过 |
| ④fp32 奇异/非正定抛异常 | 通过 |
| ⑤证据落 test/results/ | 本文件 |

**任务判定**: 5/5 完成。

---

*证据文件: test/results/linalg-fp32-evidence.md | 会话 20261216-lead | 2026-12-16*