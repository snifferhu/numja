# FFM 实验结果（T-NUMJA-20261210-01 T2）

- 日期：2026-12-10
- 环境：JDK 25 (/opt/java25)；i7-7700HQ 8 核；load ~2.5
- 运行：`java --enable-native-access=ALL-UNNAMED -cp test/data/ffm-classes io.github.snifferhu.numja.experiment.FfmExperiment 10000000`

| 指标 | 值 |
|---|---:|
| resolve+link 一次性 | 67.0 ms |
| FFM sqrt 总耗时 | 248.6 ms（24.86 ns/call） |
| Math.sqrt 总耗时 | 20.5 ms |
| FFM/Math 比值 | 12.14× |
| 正确性 | bit-identical（max abs = 0） |

## 结论

- FFM 逐元素 downcall 代价高（12×），不适合替代热点数值内核。
- FFM 适合批量/粗粒度 native 调用（一次调用处理整块）或调用已批量的库（cuBLAS 等）。
- 去留建议：FFM 保留为批量 native 接入实验轨；逐元素热点内核仍走 Java/Vector。
- **不代裁**：FFM 是否进公开 API 待用户裁决。
