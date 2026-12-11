# 下一步推进建议＋cuBLAS/Toolkit 可得性实测（2026-12-11）

## 一、cuBLAS / CUDA Toolkit 能搞到吗？——已实测：能

| 问题 | 实测答案 | 证据 |
|---|---|---|
| cuBLAS 能搞到吗 | **能，零成本** | pip 有 nvidia-cublas-cu12（21 个版本，最新 12.9.3.13）；已下载 12.6.4.1 wheel（375MB），解出 libcublas.so.12（103MB）＋libcublasLt.so.12（468MB），**dlopen 成功，cublasCreate_v2/cublasSgemm_v2/cublasDgemm_v2 符号全在** |
| 需要 CUDA Toolkit 吗 | **不需要** | FFM 走 driver API（libcuda.so.1，cuInit=0 已验证）；cuBLAS 是独立 .so，pip wheel 自带；Toolkit（nvcc 等）只有「手写/编译 CUDA kernel」才需要 |
| 用得上吗 | **用得上，且正好是 FFM 的主场** | 整条链路已验证：libcuda（驱动）→ libcublas（pip wheel）→ FFM downcall。Java 侧只需 Linker.downcallHandle 绑 cublasSgemm_v2/Dgemm_v2，无需 JNI、无需 Toolkit |
| 有什么限制 | 1050 是 CC 6.1（Pascal） | cuBLAS 12.x 官方支持 CC 3.5+，6.1 在列；但 FP64 吞吐=1/32 FP32（消费 Pascal），**GPU 轴主战场是 FP32（sgemm）**；4GB VRAM 限制尺寸上限 ≤2e8 double/数组 |

**结论**：「没有 cuBLAS、没有 Toolkit」不是障碍——pip wheel 路线 10 分钟搞到且已验证可加载；FFM driver API 路线天然绕开 Toolkit 依赖。这反而坐实了用户的判断：FFM 是 numja 调底层深度优化库的最轻路径（Python 系要装 CuPy 整包，Java 系只要一个 .so＋几行 downcall）。

## 二、接下来值得推进什么（按优先级）

| # | 推进项 | 为什么是现在 | 前置 |
|---|---|---|---|
| 1 | **FFM matmul 链路打通（最小闭环）**：Java FFM 调 cublasSgemm_v2 做 2D 矩阵乘，对照 NumPy dot 验证正确性＋计时 | 这是「FFM 杠杆」叙事的第一块实证；链路已验证到 dlopen 级，差最后一步 downcall＋数值验证；也是设计件 §13.9 最小行动②的 ffm-gpu 段 | 待划项 5 裁决（建议直接裁「cuBLAS 先行」——既然 10 分钟能搞到且已验证，OpenBLAS 先行反而绕路） |
| 2 | **N 维数组＋简单 Broadcasting 试跑**（设计件 §13.9 行动①） | 与 #1 并行不悖：#1 验 FFM 杠杆，#2 验 N 维语义；两者合起来才构成「混合定位」的完整证据 | 待划项 1/2 裁决 |
| 3 | **fp32 轴扩展**：现有 double 框架加 float[] 平行实现，GPU 轴直接受益（1050 FP32 是 FP64 的 32 倍吞吐） | 1050 的现实约束（CC 6.1 FP64 弱）决定了 GPU 轴必须打 FP32 牌；早做早受益 | 随 #1 一起裁 |
| 4 | **cuDNN/cuFFT 第二供给源验证**（pip nvidia-cudnn-cu12 等） | matmul 闭环成功后，conv/fft 是同一模式的复制；先验证 wheel 可得性再承诺 | #1 成功 |
| 5 | **基准矩阵扩轴**：orthogonal 框架加 ffm-gpu 轴（同设备同数据原则：GPU vs CuPy 或 GPU vs 理论峰值） | 有 #1 的实证数据后才值得扩框架 | #1 |

## 三、建议的最小行动（待裁项收敛后）

- 裁「5=cuBLAS 先行、6=运行时探测、7=完整权限跑」后：
- 行动：Java FFM 绑 cublasSgemm_v2，1e6×1e6 fp32 矩阵乘，对照 numpy.dot 验正确性（rtol 1e-4 fp32 级）＋计时；同步跑 CPU 版（scipy-openblas 静态库已在位）做同机对比。
- 成功信号：正确性过；GPU/CPU 时间比记录在案（1050 fp32 理论 1.8 TFLOPS 量级，预期大尺寸显著快）。
- 到期：随任务件定。

## 附：实测记录

- pip index nvidia-cublas-cu12：21 版本可用（12.0.1.189 → 12.9.3.13）。
- wheel 12.6.4.1（375MB）→ libcublas.so.12 103MB＋libcublasLt.so.12 468MB；dlopen OK；符号 cublasCreate_v2/Sgemm_v2/Dgemm_v2 全在。
- 依赖：libcublas.so.12 需要 libcublasLt.so.12 同目录（LD_LIBRARY_PATH 或 rpath）；wheel 解包后天然满足。
- driver：libcuda.so.1 cuInit=0（完整权限下）；默认沙箱下 cuInit=100（设备节点不可见）——FFM-GPU 运行需完整权限审批或用户侧执行。
