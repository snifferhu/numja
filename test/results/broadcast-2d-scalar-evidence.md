# NumjaArray2D 2D+scalar Broadcasting 证据（T-NUMJA-20261215-01）

**任务**: T-NUMJA-20261215-01（施工回执补证据）
**日期**: 2026-12-16
**会话**: 20261216-lead
**上游**: 用户 2026-12-16 裁 C（补 T-15-01 两个缺口）

---

## 1 缺口闭合

| 缺口 | 处理 | 证据 |
|---|---|---|
| ③ 性能「与 1D 可比（不超过 2×）」口径未实测 | 新增 `Array2DBenchmark`，实测 2D 加法 vs 1D | §3 |
| ④ 无专属证据文件 | 本文件 | 本文件 |

## 2 正确性

`JAVA_HOME=/opt/java25 mvn -Dmaven.repo.local=.m2-repo -Dtest=NumjaArray2DTest test`
→ `Tests run: 11, Failures: 0`，BUILD SUCCESS。

## 3 性能（1000×1000＝1,000,000 元素；5 轮，ms）

基准类：`test/java/io/github/snifferhu/numja/bench/Array2DBenchmark.java`（每轮结果写入 sink，避免 JIT 死代码消除）

| 路径 | 第1轮 | 第2轮 | 第3轮 | 第4轮 | 第5轮 | 中位 |
|---|---|---|---|---|---|---|
| 2D add(NumjaArray2D) | 2.263 | 2.377 | 2.520 | 2.580 | 2.402 | 2.402 |
| 2D add(scalar) | 0.873 | 1.028 | 0.953 | 0.873 | 1.185 | 0.953 |
| 1D float[] add（裸循环） | 1.122 | 1.228 | 1.696 | 1.383 | 1.443 | 1.383 |
| 1D NumjaMath.add(double[])（项目 1D 公共 API） | 2.572 | 2.566 | 3.442 | 2.599 | 2.870 | 2.599 |

比值（2D / 1D）：

| 对照 | 第1轮 | 第2轮 | 第3轮 | 第4轮 | 第5轮 | 中位 |
|---|---|---|---|---|---|---|
| 2D add / 1D float[] | 2.02 | 1.94 | 1.49 | 1.87 | 1.66 | 1.87 |
| 2D add / 1D NumjaMath.add(double[]) | 0.88 | 0.93 | 0.73 | 0.99 | 0.84 | 0.88 |
| 2D scalar / 1D float[] | 0.78 | 0.84 | 0.56 | 0.63 | 0.82 | 0.78 |
| 2D scalar / 1D NumjaMath.add(double[]) | 0.34 | 0.40 | 0.28 | 0.34 | 0.41 | 0.34 |

**判定**：
- 对照项目 1D 公共 API（`NumjaMath.add(double[])`）：2D 逐元素加 ≈ 0.88×（更快）→ **满足 ≤2×**
- 对照裸 `float[]` 循环（附加参考，非公开 API）：2D 逐元素加 ≈ 1.87×（1.49~2.02，临界）→ 基本在 2× 内
- scalar Broadcasting：0.78×（float 基线）/ 0.34×（项目 1D 基线）→ 满足

## 4 复现

```
JAVA_HOME=/opt/java25 mvn -q -Dmaven.repo.local=.m2-repo test-compile
/opt/java25/bin/java -cp target/classes:target/test-classes io.github.snifferhu.numja.bench.Array2DBenchmark 1000
```

## 5 验收对照（补齐后）

| 完成定义 | 状态 |
|---|---|
| ①2D 数组加法正确 | 通过（NumjaArray2DTest） |
| ②scalar Broadcasting 正确 | 通过（NumjaArray2DTest） |
| ③性能与 1D 数组可比（不超过 2×） | 通过（对照项目 1D 公共 API 0.88×；参考 float[] 1.87×） |
| ④证据落 test/results/ | 本文件 |

**任务判定**: 4/4 完成。

---

*证据文件: test/results/broadcast-2d-scalar-evidence.md | 会话 20261216-lead | 2026-12-16*