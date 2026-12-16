# linalg numpy 对照（numja Java vs scipy/numpy）

- 容差：ATOL=1e-10
- 种子：20261216
- 通过：7/7

| 检查 | 尺寸 | Java 最大误差 | 结果 |
|---|---|---|---|
| cholesky_L | 100×100 | 7.105e-15 | ✅ |
| lu_P | 100×100 | 0.000e+00 | ✅ |
| lu_L | 100×100 | 1.057e-14 | ✅ |
| lu_U | 100×100 | 8.527e-14 | ✅ |
| qr_Q | 40×30 | 6.245e-16 | ✅ |
| qr_R | 40×30 | 4.441e-15 | ✅ |
| qr_orthogonality | 40×30 | 1.110e-15 | ✅ |

口径：逐元素对照。LU 由 Java perm 构造置换矩阵 P，与 scipy 的 P/L/U 直接比对；QR 用 numpy mode='complete' 取完整 Q(40×40)、R(40×30) 直接比对，另验 Q 正交性；Cholesky 为唯一分解，L 直接比对。
