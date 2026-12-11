# NumPy 主战场分析（2026-12-11）

## 用户关切

> 当前的案例都是在cpu层面的对比，numpy的主战场是哪，好像这块优劣势的场景没有。

## NumPy 主战场（当前未覆盖）

| # | 维度 | NumPy | Java/numja 现状 | 差距 |
|---|---|---|---|---|
| 1 | **N 维数组** | 任意维度（ndarray） | 只有一维数组 | 大（需新数据结构） |
| 2 | **Broadcasting** | 自动扩展维度 | 无内置支持 | 大（需新语义） |
| 3 | **Strided views** | 视图（a[::2]、a.T） | 无数组视图 | 中（需 view 抽象） |
| 4 | **dtype 灵活性** | int8/16/32/64、float16/32/64、complex64/128 | 只有 primitive（byte/short/int/long/float/double） | 中（需类型系统） |
| 5 | **内存布局** | C-order/F-order | 数组固定 C-order | 小（可模拟） |
| 6 | **内存映射** | np.memmap 支持大数据集 | MappedByteBuffer 集成度低 | 中（需封装） |
| 7 | **生态** | scipy/pandas/matplotlib/sklearn | 无数值计算生态 | 大（需社区） |

## 当前 numja 对比维度（正交分解）

| 维度 | 覆盖 |
|---|---|
| 算法 | ✅ compensated/pairwise/blocked8/vector/ffm |
| 并行 | ✅ SERIAL/PLATFORM8/VIRTUAL8 |
| 尺寸 | ✅ 1e6/1e7/1e8/1e9 |
| 表示 | ✅ scalar/vector/ffm |

**结论**：当前对比只覆盖 CPU 计算层面，未覆盖 NumPy 真正的竞争优势（N 维/Broadcasting/views/dtype/生态）。

## numja 定位待裁

| 选项 | 定位 | 代价 | 收益 | 风险 |
|---|---|---|---|---|
| **A NumPy 替代** | 成为 NumPy 的 Java 替代 | 需 N 维数组、Broadcasting、views、dtype 系统 | 真正替代 NumPy | 工作量巨大；Java 类型系统限制 |
| **B Java 优势** | 聚焦 Java 强项（CPU 计算、内存安全、Java 生态） | 现有框架已覆盖 | 发挥 Java 优势 | 不是 NumPy 替代；市场有限 |
| **C 混合** | CPU 计算＋部分 NumPy 特性（N 维、Broadcasting） | 中等工作量 | 部分兼容 NumPy | 定位模糊 |

## 建议

1. **先裁定位**：A/B/C 三选一。
2. **若选 A**：需新设计件（N 维数组、Broadcasting、views、dtype）。
3. **若选 B**：当前框架已足够，继续深化 CPU 计算对比。
4. **若选 C**：在 B 基础上加 N 维数组＋Broadcasting。

## 下一步

- 用户裁定位（A/B/C）。
- 若裁 A 或 C，起新设计件。
- 若裁 B，继续当前框架。
