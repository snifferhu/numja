# NumjaArray2D 1D+2D Broadcasting 证据（T-NUMJA-20261216-03）

**任务**: T-NUMJA-20261216-03（补建任务件）
**日期**: 2026-12-16
**会话**: 20261216-lead
**上游**: 代码提交 cb99c8d；用户 2026-12-16 裁 B 流程债

---

## 1 代码落点

| 文件 | 变更 | 提交 |
|---|---|---|
| `src/main/java/io/github/snifferhu/numja/NumjaArray2D.java` | 新增 `add(float[])`（行广播）、`addCol(float[])`（列广播）、`mul(float[])`（行广播） | cb99c8d |
| `test/java/io/github/snifferhu/numja/NumjaArray2DTest.java` | 新增 4 个测试 | 本次 |

## 2 测试

| 测试 | 覆盖 | 结果 |
|---|---|---|
| testAddRowVectorBroadcast | 2D + 1D 行向量 add，逐元素手算期望 | 通过 |
| testAddColVectorBroadcast | 2D + 1D 列向量 addCol | 通过 |
| testMulRowVectorBroadcast | 2D * 1D 行向量 mul | 通过 |
| testVectorBroadcastShapeMismatchThrows | 行/列/乘长度不匹配抛 IllegalArgumentException | 通过 |

命令：`JAVA_HOME=/opt/java25 mvn -Dmaven.repo.local=.m2-repo -Dtest=NumjaArray2DTest test`

结果：`Tests run: 11, Failures: 0, Errors: 0`（既有 7 ＋ 新增 4），BUILD SUCCESS。

## 3 与 numpy 语义对照

手算期望值与 numpy 广播语义一致：
- `a.add(vec)`：`result[i][j] = a[i][j] + vec[j]`（numpy `a + vec`）
- `a.addCol(vec)`：`result[i][j] = a[i][j] + vec[i]`（numpy `a + vec[:, None]`）
- `a.mul(vec)`：`result[i][j] = a[i][j] * vec[j]`（numpy `a * vec`）

## 4 验收对照

| 完成定义 | 状态 |
|---|---|
| ①行广播 add 正确 | 通过 |
| ②行广播 mul 正确 | 通过 |
| ③列广播 addCol 正确 | 通过 |
| ④形状不匹配抛异常 | 通过 |
| ⑤测试与证据落 test/results/ | 本文件 |

**任务判定**: 5/5 完成。

---

*证据文件: test/results/broadcast-1d2d-evidence.md | 会话 20261216-lead | 2026-12-16*