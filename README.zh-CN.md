# numja

**Java 原生数值数组库——从云模型负载起步，逐步走向 NumPy API 兼容。**

![Status](https://img.shields.io/badge/status-phase%201%20%C2%B7%20reference%20implementation-blue)
![CI](https://github.com/snifferhu/numja/actions/workflows/ci.yml/badge.svg)
![License](https://img.shields.io/badge/license-MIT-green)

[English](README.md) · **简体中文**

---

## numja 是什么？

numja（**Num**Py + **Ja**va）是一个独立、MIT 许可的 Java 数值计算库。
它按四个明确阶段推进，每个阶段都有自己的范围与退出判据——**上一阶段没有测出结果，不进入下一阶段**。

第一阶段刻意做小：只实现云模型发生器需要的那几个数值原语，证明与 Python NumPy 的行为一致，
并发布可复现的 CPU 基准。后续阶段在同一个底座上，先做部分 NumPy 覆盖，再做**全量 NumPy API 兼容**，
最后做面向云模型负载的 PyTorch 式框架。

> **当前状态：第一阶段 · 参考实现。** CPU 原语、云发生器以及与 NumPy 对照的测试框架已可用。
> API 仍属早期、1.0 前可能变化；当前证据见[测试与结果](#测试与结果)。

---

## 为什么做 numja？

- **JVM 上缺少“NumPy 兼容 + 有明确 CPU→GPU 基准路径”的数组库。** 现有方案要么是深度学习栈
  （ND4J、DJL），要么是薄原生封装，要么是专注的数学库；目前没有一家宣称完整的 NumPy API 兼容。
- **从真实负载出发，而不是从功能清单出发。** 云模型（Ex/En/He，一种不确定性形式化方法）的
  正向/逆向云发生器天然数据并行、数值简单，目前几乎只由 Python + NumPy 承担。
- **先 CPU，GPU 只在划算时才上。** 由基准测出的拐点决定什么时候把一个内核搬到 GPU，
  而不是靠宣传口径。
- **兼容性靠验收，不靠宣称。** 只有一致性测试套件通过之后，才会使用"NumPy 兼容"这个说法。

---

## 路线图

| 阶段 | 目标 | 范围 | 后端 | 退出判据 |
|---|---|---|---|---|
| **1 · 打地基** | 测出 Java 在云模型原语上"从哪里开始不输 NumPy" | 10 个函数、纯 CPU、NumPy 对照 + 基准 | CPU（纯 Java） | 最大绝对误差 < 1e-6；五档规模（10⁴–10⁸）；可复现拐点；基准报告 |
| **2 · 部分数组 + GPU** | 热点内核上 GPU，补齐数组容器与厂商库绑定 | A 层 ndarray（创建/切片/变形/广播/类型转换）、常用 ufunc、C 层 `matmul`/`fft`/`randn` | CPU（Vector API）+ GPU（TornadoVM kernel，Hybrid 调 cuBLAS/cuFFT/cuRAND） | 对 NumPy 正确性；端到端加速比（含搬运与同步）；拐点成文 |
| **3 · 全量 NumPy API 兼容** | 在 CPU/GPU 双后端上语义覆盖 NumPy 公共 API | A 层完整语义（strides、广播、dtype 提升、view vs copy、NaN 规则）、全部 ufunc、C 层全部委托 | 一套 API、双后端 | 一致性测试套件通过；全函数正确；CPU/GPU 在容差内一致 |
| **4 · 云模型框架** | 面向云模型的 PyTorch 式框架 | L0 数值底座（复用 1–3 期）→ L1 autograd → L2 算子库 → L3 训练/推理框架 → L4 宿主系统集成层 | 复用 1–3 期 | 端到端云模型训练/推理闭环跑通 |

第 2–4 期是方向性的。**前一阶段没有测出结果之前，不展开详细范围。**

---

## 一期详解

**目标。** 实现正向云与逆向云发生器所需的最小数值原语，并在相同输入下与 Python NumPy 对照。

**函数白名单（≤ 10 个）。**
`randn`、`sqrt`、`exp`、`mean`、`var`、`add`、`sub`、`mul`、`div`、`pow`。

**语义。**
- 正向云发生器：`(Ex, En, He, N) → N 个样本`
- 逆向云发生器：`N 个样本 → (Ex, En, He)`

**基准协议。**
- 与 Python 基线同机、同输入、同随机种子。
- 规模档位：10⁴、10⁵、10⁶、10⁷、10⁸。
- 只跑 CPU；实现不得调用外部数值库（否则对照没有意义）。
- 记录 JDK 版本、硬件与测量条件；基准脚手架公开，结果可复现。

**验收标准。**

1. 10 个函数均以纯 Java 实现，能在 CPU 上编译运行。
2. 与 NumPy 相比，逐函数、逐档位的最大绝对误差 < 1e-6。
3. 五档基准可一条命令复现，产出耗时/吞吐对照表。
4. 给出拐点——Java 从哪个规模开始不输 NumPy——并说明测量条件与误差来源。

**一期非目标。** 全量 NumPy API 兼容、GPU、自动微分、修改 JVM，以及实现路径中引入任何外部数值库。

**表示对照。** 公开 API 保持 `double[]`，但新增预分配输出重载（`add(a, b, out)`、`sqrt(a, out)` 等）；另外实现一版离堆 `MemorySegment` kernel，在单元测试与 JMH 基准中与分配版、预分配版对照。

---

## 环境要求

- **JDK 22+**，构建与运行都要求（离堆对照用的 Panama FFM 在 JDK 22 转正）。
- **Maven 3.9+**，从源码构建。
- **Python 3.10+ 与 NumPy** —— 仅跨语言测试与基准需要。

## 安装

从源码构建并安装到本地 Maven 仓库：

```bash
git clone https://github.com/snifferhu/numja.git
cd numja
./install.sh
```

然后依赖它：

```xml
<dependency>
  <groupId>io.github.snifferhu</groupId>
  <artifactId>numja</artifactId>
  <version>0.1.0</version>
</dependency>
```

`./install.sh --with-tests` 会先跑单元测试；`--prefix DIR` 会额外把 jar 复制到
`DIR/lib`。numja 目前尚未发布到 Maven Central。

## 快速开始

```java
import io.github.snifferhu.numja.CloudModel;
import io.github.snifferhu.numja.NumjaMath;

double[] samples = CloudModel.forward(10.0, 2.0, 0.5, 1_000_000, 42L);
CloudModel.Parameters recovered = CloudModel.backward(samples);

double[] a = {1.0, 2.0, 3.0};
double[] b = {4.0, 5.0, 6.0};
double[] sum = NumjaMath.add(a, b);
double mean = NumjaMath.mean(sum);

// 不分配：写入调用方提供的数组。
double[] out = new double[a.length];
NumjaMath.add(a, b, out);
```

一期 API 很小，1.0 之前可能变化。

## 测试与结果

```bash
./test/run-all.sh          # 单元测试 + NumPy 正确性 + 完整基准（1e4 .. 1e8）
./test/run-all.sh --quick  # 缩短版基准
```

随代码提交的证据：

- [test/results/correctness.md](test/results/correctness.md) —— 与 NumPy 的逐元素一致性；36/36 通过，最大绝对误差 4.7e-10，组合阈值 `|delta| <= 1e-6 + 1e-12 * |ref|`。
- [test/results/benchmark.md](test/results/benchmark.md) —— JMH（Java）+ 中位数计时（NumPy），五档；对照分配版 `double[]` API、预分配输出 API、离堆 `MemorySegment` kernel。
- [test/results/unit-tests.md](test/results/unit-tests.md) —— 21 个 JUnit 测试，含三种表示的逐位一致检查。
- [test/results/environment.json](test/results/environment.json) —— 机器、JDK 与 NumPy 版本。
- [design/phase-1-decisions-20261208.md](design/phase-1-decisions-20261208.md) —— 一期设计裁决记录。

测试框架说明见 [test/README.md](test/README.md)。

## 发布

```bash
./release.sh 0.1.0
```

会跑完整构建（含单元测试），并写出 `dist/numja-0.1.0/`、
`dist/numja-0.1.0.tar.gz`、`dist/numja-0.1.0.zip` 和 `dist/SHA256SUMS`。
版本号必须与 `pom.xml` 一致；发新版本前先改 POM。

## 设计原则

1. **三层三策。**
   - **A · ndarray 容器**（创建/切片/变形/广播/类型转换）：用 Java 自写。
   - **B · 逐元素 ufunc**（`add`、`mul`、`sqrt`…）：用 Java 自写；CPU 走 Vector API，GPU 走并行 kernel。
   - **C · 线性代数 / FFT / 随机数**（`matmul`、`eig`、`svd`、`fft`、`randn`）：**直接调厂商库**——
     CPU 用 LAPACK/MKL/OpenBLAS，GPU 用 cuBLAS/cuFFT/cuRAND。自己写 GEMM/FFT 等于重造厂商
     几十年的调优，而且会输很多。
2. **先 CPU。** 一期完全不碰 GPU。后续阶段里，小数组也仍然留在 CPU。
3. **不 fork JVM。** 不修改 HotSpot、GraalVM 或任何 JVM。GPU 访问只走稳定边界：
   Panama FFM 做地基，TornadoVM 放在 Adapter 后面。TornadoVM 变了或没了，只换 Adapter。
4. **基准可复现。** 每一条性能结论都带脚手架、输入、种子与测量条件。
5. **兼容性是挣来的。** "NumPy 兼容"这个标签只由一致性测试套件放行，不由公告放行。

---

## 结构关系

```
numja 公共 API（数组 · ufunc · 线性代数）
│
├── A · ndarray 容器          →  Java 自写
│       创建 · 切片 · 变形 · 广播 · 类型转换
├── B · 逐元素 ufunc          →  Java 自写
│       CPU 走 Vector API，GPU 走并行 kernel
└── C · 线代 / FFT / 随机数   →  直接委托
        ├── CPU：LAPACK / MKL / OpenBLAS
        └── GPU：cuBLAS / cuFFT / cuRAND

GPU 接入：TornadoVM 放在 Adapter 之后，Panama FFM 做稳定地基
```

---

## 与现有项目的关系

numja 是独立项目，不是任何项目的 fork。它从下面这些项目中学习：

- **ND4J / DL4J** —— 成熟的 JVM 数组与深度学习栈。numja 更强调 NumPy API 的熟悉度与明确的
  GPU 阶段，而不是一上来就做完整深度学习栈。
- **Deep Java Library (DJL)** —— 高层深度学习框架；numja 是更底层的数值库，与它互补。
- **TornadoVM** —— 分阶段引入 GPU 的首选路径，隔离在 Adapter 之后。
- **Panama FFM（JEP 454）** —— 原生/GPU 调用的稳定地基；不想引更高层运行时的退路。
- **EJML / Apache Commons Math** —— 专注的 Java 数学库；numja 的目标是数组层面的 NumPy 对齐，
  再做 GPU 卸载。

NumPy 与 PyTorch 是各自所有者的项目与商标。numja 与它们没有隶属或背书关系。

---

## 状态

| 项 | 状态 |
|---|---|
| 阶段 | 1 · 参考实现 |
| 公开 API | 可用（很小，1.0 前可能变化） |
| 代码 | Java 22，纯 CPU，无外部数值库 |
| 测试 | 21 个单元测试、36 项跨语言检查、JMH 基准结果在 test/results |
| 许可 | MIT |

想跟进一期进展，可以 watch 仓库或开 discussion。

---

## 参与

一期是设计先行。这个阶段有用的贡献：

- **基准设计评审** —— 输入、种子、测量条件、拐点方法。
- **先行资料** —— 值得学习的 JVM 数值库与 GPU 运行时。
- **云模型负载** —— 真实的正向/逆向云发生器用法，用来校准一期函数白名单。

大改动请先开 issue，并在提 PR 前跑 `./test/run-all.sh`。基准与正确性证据比功能数量更有价值。

---

## 许可

[MIT](LICENSE) © 2026 snifferhu
