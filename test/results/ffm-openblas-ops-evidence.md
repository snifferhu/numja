# FfmOpenBlas 扩展 dgemm/saxpy/sdot/sscal 证据（T-NUMJA-20261216-04）

**任务**: T-NUMJA-20261216-04（补建任务件）
**日期**: 2026-12-16
**会话**: 20261216-lead
**上游**: 代码提交 0766fe2；用户 2026-12-16 裁 B 流程债

---

## 1 代码落点

| 文件 | 变更 | 提交 |
|---|---|---|
| `src/main/java/io/github/snifferhu/numja/internal/FfmOpenBlas.java` | 新增 `dgemm`/`saxpy`/`sdot`/`sscal` FFM 绑定 | 0766fe2 |
| `test/java/io/github/snifferhu/numja/FfmOpenBlasTest.java` | 新增 4 个测试（库不可用时跳过） | 本次 |

## 2 测试

| 测试 | 断言 | 结果 |
|---|---|---|
| testSaxpy | y += 2*x | 通过 |
| testSdot | 点积 = 10 | 通过 |
| testSscal | x *= 2 | 通过 |
| testDgemm | 2×2 × 2×2 = [[19,22],[43,50]] | 通过 |

命令（带库路径实跑）：

```
JAVA_HOME=/opt/java25 mvn -Dmaven.repo.local=.m2-repo -Dtest=FfmOpenBlasTest \
  -Dnumja.openblas.lib=/home/huyong/.pyenv/versions/3.11.6/lib/python3.11/site-packages/scipy.libs/libscipy_openblas-6cdc3b4a.so test
```

结果：`Tests run: 4, Failures: 0, Errors: 0`，BUILD SUCCESS。

库不可用（默认 mvn 环境）时：4 个测试打印 “OpenBLAS not available, skipping” 并直接返回（不失败）。

## 3 验收对照

| 完成定义 | 状态 |
|---|---|
| ①dgemm 与参考一致 | 通过 |
| ②saxpy 正确 | 通过 |
| ③sdot 正确 | 通过 |
| ④sscal 正确 | 通过 |
| ⑤库不可用优雅处理 | 通过（跳过） |
| ⑥测试与证据落 test/results/ | 本文件 |

**任务判定**: 6/6 完成。

---

*证据文件: test/results/ffm-openblas-ops-evidence.md | 会话 20261216-lead | 2026-12-16*