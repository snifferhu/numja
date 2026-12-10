# FFM 实验说明（T-NUMJA-20261210-01 T2）

## 目的

验证 Java Panama FFM（java.lang.foreign，JDK 22+）替代 TornadoVM 的可行性与代价。
不是公开 API，不改默认行为。

## 运行

```bash
/opt/java25/bin/javac --release 22 -d test/data/ffm-classes \
  test/experiment-ffm/io/github/snifferhu/numja/experiment/FfmExperiment.java
/opt/java25/bin/java --enable-native-access=ALL-UNNAMED \
  -cp test/data/ffm-classes io.github.snifferhu.numja.experiment.FfmExperiment 10000000
```

## 结果（2026-12-10，n=1e7，sqrt 逐元素 downcall）

| 指标 | 值 |
|---|---:|
| resolve+link 一次性 | 67.0 ms |
| FFM sqrt 总耗时 | 248.6 ms（24.86 ns/call） |
| Math.sqrt 总耗时 | 20.5 ms |
| FFM/Math 比值 | **12.14×** |
| 正确性 | bit-identical（max abs = 0） |

## 结论（证据指向，不代裁）

- FFM 逐元素 downcall 代价高（12×），不适合替代热点数值内核。
- FFM 适合**批量/粗粒度** native 调用（一次调用处理整块），或调用 cuBLAS 这类已经批量的库。
- 去留建议：FFM 保留为**批量 native 接入**实验轨；逐元素热点内核仍走 Java/Vector。
