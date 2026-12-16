# linalg numpy 对照（numja Java vs scipy/numpy）

- 容差：ATOL=1e-10
- 种子：20261216
- 通过：3/3

| 检查 | 尺寸 | Java 最大误差 | numpy 参照误差 | 结果 |
|---|---|---|---|---|
| cholesky | 100 | 7.105e-15 | — | ✅ |
| lu_reconstruction | 100 | 6.550e-15 | 7.327e-15 | ✅ |
| qr_reconstruction | 30×40 | 3.497e-15 | 1.776e-15 | ✅ |

说明：LU/QR 约定与 numpy 不同，对照口径为重建误差＋正交性；Cholesky 为唯一分解直接逐元素对照。
