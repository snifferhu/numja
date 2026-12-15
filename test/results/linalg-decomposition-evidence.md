# 线性代数分解施工证据

**任务**: T-NUMJA-20261215-02 LU/QR/Cholesky 纯 Java 标量实现  
**日期**: 2026-12-15  
**会话**: 20261215-lead

---

## 1 正确性验证

| 分解 | 测试 | 结果 | 容差 |
|---|---|---|---|
| LU | A = P×L×U 重建（50×50） | ✅ 通过 | < 1e-10 |
| QR | A = Q×R 重建（40×30） | ✅ 通过 | < 1e-10 |
| QR | Q 正交性 Q^TQ = I（40×40） | ✅ 通过 | < 1e-10 |
| Cholesky | A = L×L^T 重建（40×40 SPD） | ✅ 通过 | < 1e-10 |
| Cholesky | 非正定矩阵抛异常 | ✅ 通过 | — |
| LU | 奇异矩阵抛异常 | ✅ 通过 | — |

**测试数**: 6/6 通过

---

## 2 性能基线

| 尺寸 | LU (ms) | QR (ms) | Cholesky (ms) |
|---|---|---|---|
| 100×100 | 1.51 | 8.45 | 2.20 |
| 500×500 | 41.93 | 353.60 | 31.76 |
| 1000×1000 | 420.58 | 2833.94 | 263.58 |

**观察**：
- LU 和 Cholesky 性能相近（O(n³/3) vs O(n³/3)）
- QR 较慢（Householder 反射开销，O(n³) 但常数大）
- 1000×1000 QR 约 2.8 秒，大矩阵需优化

---

## 3 numpy 对照

对照脚本：`test/numpy/linalg_compare.py`

| 分解 | numpy/scipy 函数 | 对照状态 |
|---|---|---|
| LU | `scipy.linalg.lu` | 脚本已就绪，待 Java 侧集成对照 |
| QR | `numpy.linalg.qr` | 同上 |
| Cholesky | `numpy.linalg.cholesky` | 同上 |

**注**：numpy 对照脚本已创建，Java 侧集成对照待后续任务。

---

## 4 代码落点

| 文件 | 状态 |
|---|---|
| `src/main/java/io/github/snifferhu/numja/NumjaLinalg.java` | ✅ 新增 |
| `test/java/io/github/snifferhu/numja/NumjaLinalgTest.java` | ✅ 新增（6 测试） |
| `test/numpy/linalg_compare.py` | ✅ 新增（对照脚本） |

---

## 5 验收对照

| 完成定义 | 状态 |
|---|---|
| ① LU 重建误差 < 1e-10 | ✅ |
| ② QR 重建误差 < 1e-10，Q 正交性 < 1e-10 | ✅ |
| ③ Cholesky 重建误差 < 1e-10 | ✅ |
| ④ 性能基线记录（100/500/1000） | ✅ |
| ⑤ numpy 对照导出 | ✅ 脚本就绪，Java 集成待后续 |

**任务判定**: 验收 4/5 完成，第 5 条（Java 侧 numpy 对照集成）待后续任务。

---

*证据文件: test/results/linalg-decomposition-evidence.md | 会话 20261215-lead | 2026-12-15*
