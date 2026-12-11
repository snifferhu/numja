# Java + FFM + GPU 战略分析（2026-12-11）

## 用户洞察

> 等下其实还值得拉入 java + FFM 的能力覆盖，本身与 numpy 拼，还在于能方便的用 ffm 去利用底层 GPU 的深度优化能力。

## NumPy 的 GPU 路径

| 库 | GPU 支持 | 路径 |
|---|---|---|
| NumPy | ❌ 无 | 需借助 CuPy/JAX/PyTorch/TensorFlow |
| CuPy | ✅ | CUDA/cuBLAS/cuDNN |
| JAX | ✅ | XLA → CUDA |
| PyTorch | ✅ | CUDA/cuDNN/cuBLAS |
| TensorFlow | ✅ | CUDA/cuDNN/cuBLAS |

**结论**：NumPy 本身不支持 GPU；需额外库。

## numja 的 GPU 路径（FFM）

| 项 | 说明 |
|---|---|
| FFM | Project Panama, JEP 454, JDK 22+ |
| 能力 | 直接调 native 库（CUDA/cuBLAS/cuDNN/cuFFT/cuSPARSE） |
| 优势 | 无需 JNI（复杂易错）；FFM 更简洁安全 |
| 内存 | Java GC 管堆内存；FFM Arena 管 native 内存 |

## FFM + GPU 优势

1. **Java 可直接调 CUDA/cuBLAS/cuDNN**，无需中间层（对比：Python 需 CuPy 等额外库）。
2. **内存安全**：Java GC + FFM Arena 管理 native 内存。
3. **GPU massive parallelism**：可利用 GPU 做数值计算加速。
4. **竞争力**：numja 可 GPU 加速，NumPy 需额外库（CuPy/JAX/PyTorch）。

## FFM + GPU 挑战

1. **GPU 内存管理**：需 cudaMalloc/cudaFree（或 FFM Arena 封装）。
2. **GPU 数据传输**：需 cudaMemcpy（host↔device）。
3. **GPU kernel launch**：需封装 CUDA kernel 调用。
4. **GPU 同步**：需处理异步执行与同步。

## numja 用 FFM + GPU 能做什么

| 算子 | GPU 库 | 说明 |
|---|---|---|
| exp | cuBLAS/cuDNN | GPU 加速指数 |
| matmul | cuBLAS | GPU 加速矩阵乘法 |
| conv2d | cuDNN | GPU 加速卷积 |
| fft | cuFFT | GPU 加速傅里叶变换 |
| sparse | cuSPARSE | GPU 加速稀疏运算 |

## 战略意义

**numja 的竞争力不仅是 CPU 计算，而是能方便地用 FFM 利用 GPU 深度优化。**

这是 NumPy 本身做不到的（NumPy 需额外库如 CuPy）。numja 可通过 FFM 直接调 CUDA/cuBLAS/cuDNN，实现 GPU 加速，且无需中间层。

## 对设计的影响

| 选项 | 说明 | 代价 | 收益 |
|---|---|---|---|
| **A 更新当前设计** | D-NUMJA-20261211-01 加入 FFM + GPU | 设计变广 | 单一设计覆盖 CPU+GPU |
| **B 起新设计件** | Phase 2 E FFM + GPU 集成 | 独立设计 | 聚焦 FFM + GPU |
| **C 新增正交轴** | 表示轴：scalar/vector/ffm-cpu/ffm-gpu | 集成到现有框架 | GPU 成为正交维度 |

## 建议

1. **先裁方向**：A/B/C 三选一。
2. **若选 A**：更新 D-NUMJA-20261211-01，加入 FFM + GPU 章节。
3. **若选 B**：起新设计件 D-NUMJA-20261211-02（Phase 2 E FFM + GPU 集成）。
4. **若选 C**：在正交分解中新增「表示」轴（scalar/vector/ffm-cpu/ffm-gpu）。

## 下一步

- 用户裁方向（A/B/C）。
- 若裁 A 或 C，更新当前设计。
- 若裁 B，起新设计件。

## 裁决落地（2026-12-11 13:21）

用户裁「改」，采纳 **A 方案**：FFM 直接写入现有设计件 D-NUMJA-20261211-01（不起新件）。已落地：

| 落点 | 内容 |
|---|---|
| 标题/来源 | 加「＋FFM/GPU 杠杆」；source 记追加裁决 |
| §7/§13.2 变化表 | FFM 从实验轨道升格为一等能力（libm→cuBLAS/cuDNN/cuFFT；CPU 侧 OpenBLAS/MKL/oneDNN） |
| §10 可划面 | 新增 E（C＋FFM/CPU 库）、F（E＋FFM/GPU）两选项 |
| §13.4 否决轨迹 | 第 4 轮：「FFM 只当实验轨道」被否（第 2 次被否：T3 实验→本次战略杠杆），修正＝升格一等能力 |
| §13.5 审 | 新增 FFM/GPU 专项反例：跨设备比 wall 必错（cudaMemcpy 吞收益）；正确比法＝同设备同数据；8GB 级先上 GPU 必错（PCIe 秒级传输），应先 1e6–1e8 找交叉点 |
| §13.6 立 | 再肯定条件：FFM-OpenBLAS matmul 正确→ffm-cpu 可行；FFM-cuBLAS 跑通且大尺寸显著快→ffm-gpu 可行；宿主无 GPU 标注「未验证」而非判死 |
| §13.8 待划项 | 新增 5（FFM 目标库优先级）、6（native 库分发策略）、7（GPU 验证环境——本机无 NVIDIA GPU） |
| §13.9 最小行动 | FFM 链路三级递进：libm（已验证）→OpenBLAS（CPU）→cuBLAS（GPU，视环境） |
| §14.2 | 追加裁决记录 |

待划项 1–7 仍待用户裁。检查器：模板 99/99、profiles 33/33、check_all 10/10、词法 OK。


## 事实更正（2026-12-11，用户质询触发；二次核查后定稿）

用户问「本机不是 1050 的显卡么」。核查（两轮）：

| 项 | 实测 |
|---|---|
| GPU 硬件 | **有**：GTX 1050（GP107M，**4096MiB VRAM**）＋Intel HD 630 核显 |
| 内核驱动 | 已加载：nvidia/nvidia_uvm/nvidia_drm 580.196.07；PCI 已绑定 |
| 用户态库 | libcuda.so.580、libnvidia-ml.so.580 在位 |
| agent 默认沙箱 | 不可见：cuInit(0)=100、/dev/nvidia* 不可见（沙箱设备策略） |
| agent 完整权限（danger-full-access 审批后） | **完全可用**：nvidia-smi 正常（CUDA 13.0）；cuInit=0、device count=1；/dev/nvidia* crw-rw-rw- 全开放；显存 4096MiB（已用 5MiB） |

此前「宿主无 NVIDIA GPU」断言错误（只扫 VGA 行漏看 3D controller 行）；「agent 环境不可用」也需修正为「默认沙箱不可见，完整权限下完全可用」。设计件 D-NUMJA-20261211-01 已更正（§10 F 风险降为低-中、§13.5 反例 GPU 轴尺寸上限 ≤2e8 double/数组（4GB VRAM）、§13.6、§13.8 项 7）。
### GPU/BLAS 库探针实测（2026-12-11，完整权限下）

| 探针 | 实测 | 含义 |
|---|---|---|
| 计算能力 | **6.1**（Pascal GP107） | FP64=1/32 FP32（消费 Pascal 通病）——GPU 轴主战场是 FP32 |
| libcublas | /usr/lib 下**未找到** | ffm-gpu 施工前需解决供给：pip nvidia-cublas-cu12／系统包／FFM 直调 driver API＋预编译 kernel（最轻路线） |
| libopenblas | 系统级未找到；scipy-openblas 静态库在位（/opt/_internal/cpython-3.11.14/.../scipy_openblas64/lib） | ffm-cpu 轴可先用它打通链路 |
| /usr/local/cuda* | 不存在 | 无 CUDA Toolkit；FFM 走 driver API（libcuda.so.1，cuInit=0 已验证）不需要 toolkit |

**结论**：GPU 轴「硬件在、驱动在、toolkit 缺、cuBLAS 缺」——FFM driver API 路线恰好绕开 toolkit 依赖，比 JNI/CuPy 更轻；cuBLAS 级库需先解决供给。
