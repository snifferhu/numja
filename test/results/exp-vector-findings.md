# exp 向量化实验发现（2026-12-10）

## 关键发现：JDK 25 已有 VectorOperators.EXP

此前以为「Vector API 无 exp」是错误的。JDK 25 的 `jdk.incubator.vector` 已提供
`VectorOperators.EXP`（还有 SIN/COS/TAN/LOG/SQRT 等），可直接 `lanewise(VectorOperators.EXP)`。

## 原型结果（n=1e7，均匀 [-10,10]）

| 实现 | 耗时 | 相对 NumPy | 最大绝对误差 | 最大相对误差 |
|---|---:|---:|---:|---:|
| **Vector EXP（lanewise）** | **42.5 ms** | **2.2×（快）** | 3.6e-12 | 2.2e-16 |
| Math.exp（标量） | 106.2 ms | 0.88× | 0 | 0 |
| NumPy exp | 93.8 ms | 1.00× | — | — |
| 多项式近似（标量，range reduction） | 558 ms | 0.17× | 1.5e-11 | 9.4e-16 |
| FFM 逐元素 downcall | ~200 ms | 0.50× | 0 | 0 |

## 结论

- **Vector EXP 直接可用且比 NumPy 快 2.2×**，无需多项式近似。
- 多项式近似（range reduction + Taylor）反而慢（5.2× Math.exp），不推荐。
- FFM 逐元素 downcall 慢 2×，不可行。
- T3 应改为：**用 `VectorOperators.EXP` 实现 exp 向量化**，而非多项式。

## 精度

- Vector EXP 最大相对误差 2.2e-16（≈1 ULP），满足项目阈值（1e-6 + 1e-12*|ref|）。
