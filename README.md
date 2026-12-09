# numja

**Java-native numerical arrays — starting from cloud-model workloads, growing toward NumPy API compatibility.**

![Status](https://img.shields.io/badge/status-phase%201%20%C2%B7%20reference%20implementation-blue)
![CI](https://github.com/snifferhu/numja/actions/workflows/ci.yml/badge.svg)
![License](https://img.shields.io/badge/license-MIT-green)

**English** · [简体中文](README.zh-CN.md)

---

## What is numja?

numja (**Num**Py + **Ja**va) is an independent, MIT-licensed Java library for numerical computing.
It is built in four explicit phases, each with its own scope and exit criterion — no phase starts
before the previous one is measured.

Phase 1 is deliberately small: implement the handful of numerical primitives that cloud-model
generators need, prove behavioural parity with Python NumPy, and publish a reproducible CPU
benchmark. Later phases grow the same foundation into partial NumPy coverage, then full NumPy API
compatibility, and finally a PyTorch-style framework for cloud-model workloads.

> **Status: Phase 1 · Reference implementation.** The CPU primitives, cloud generators,
> and the NumPy comparison harness are available. The API is early and may change before
> 1.0; see [Tests and results](#tests-and-results) for the current evidence.

---

## Why numja?

- **The JVM lacks a NumPy-compatible array library with a benchmark-driven path from CPU to GPU.**
  Existing options are deep-learning stacks (ND4J, DJL), thin native wrappers, or focused math
  libraries — none claims full NumPy API compatibility today.
- **Start from a real workload, not from a feature checklist.** Cloud-model forward/backward
  generators (Ex/En/He — a fuzzy-uncertainty formalism) are embarrassingly parallel, numerically
  simple, and currently served almost exclusively by Python + NumPy.
- **CPU first, GPU only when it pays.** A benchmark-driven crossover point decides when a kernel
  is worth moving to the GPU — not a marketing claim.
- **Compatibility is earned, not claimed.** "NumPy-compatible" is only used after a conformance
  suite passes.

---

## Roadmap

| Phase | Goal | Scope | Backend | Exit criterion |
|---|---|---|---|---|
| **1 · Foundations** | Measure where Java stops losing to NumPy on cloud-model primitives | 10 functions, CPU only, NumPy parity + benchmark | CPU (plain Java) | Max abs error < 1e-6; 5 size tiers (10⁴–10⁸); reproducible crossover point; benchmark report |
| **2 · Partial arrays + GPU** | Move hot kernels to the GPU, add the array container and vendor-library bindings | A-layer ndarray (create/slice/reshape/broadcast/cast), common ufuncs, C-layer `matmul`/`fft`/`randn` | CPU (Vector API) + GPU (TornadoVM kernels, Hybrid cuBLAS/cuFFT/cuRAND) | Correctness vs NumPy; end-to-end speedup including transfers and sync; crossover documented |
| **3 · Full NumPy API compatibility** | Cover the public NumPy API semantically, on both CPU and GPU | A-layer semantics (strides, broadcasting, dtype promotion, view vs copy, NaN rules), all ufuncs, C layer fully delegated | Dual backend, one API | Conformance suite passes; all functions correct; CPU/GPU agree within tolerance |
| **4 · Cloud-model framework** | A PyTorch-style framework for cloud models | L0 numerical base (from phases 1–3) → L1 autograd → L2 operator library → L3 train/infer framework → L4 host-system integration layer | Reuses phases 1–3 | End-to-end cloud-model train/infer loop runs |

Phase 2–4 are directional. They are not scoped in detail until the preceding phase is measured.

---

## Phase 1 in detail

**Goal.** Implement the minimal set of numerical primitives required by forward and backward
cloud generators, and compare them against Python NumPy on identical inputs.

**Functions (whitelist, ≤ 10).**
`randn`, `sqrt`, `exp`, `mean`, `var`, `add`, `sub`, `mul`, `div`, `pow`.

**Semantics.**
- Forward cloud generator: `(Ex, En, He, N) → N samples`
- Backward cloud generator: `N samples → (Ex, En, He)`

**Benchmark protocol.**
- Same machine, same inputs, same random seed as the Python baseline.
- Size tiers: 10⁴, 10⁵, 10⁶, 10⁷, 10⁸.
- CPU-only; no external numerical library may be called by the implementation (otherwise the
  comparison is meaningless).
- Record JDK version, hardware, and measurement conditions; publish the harness so results are
  reproducible.

**Acceptance criteria.**

1. All 10 functions implemented in plain Java, compiling and running on CPU.
2. Max absolute error < 1e-6 versus NumPy, per function and per size tier.
3. Five-tier benchmark reproduces with one command, producing a latency/throughput table.
4. A crossover point is reported — the size at which Java stops losing to NumPy — with
   measurement conditions and error sources explained.

**Non-goals for Phase 1.** Full NumPy API compatibility, GPU support, autograd, JVM changes,
and any external numerical library in the implementation path.

**Representation comparison.** The public API stays `double[]`-only, but now includes
preallocated-output overloads (`add(a, b, out)`, `sqrt(a, out)`, …). An experimental off-heap
`MemorySegment` kernel set is compared with both the allocating and the preallocated API in unit
tests and JMH benchmarks.

---

## Requirements

- **JDK 22+** for building and running (Panama FFM, used by the off-heap comparison kernels, became final in JDK 22).
- **Maven 3.9+** to build from source.
- **Python 3.10+ with NumPy** — only for the cross-language tests and benchmark.

## Install

Build from source and install into your local Maven repository:

```bash
git clone https://github.com/snifferhu/numja.git
cd numja
./install.sh
```

Then depend on it:

```xml
<dependency>
  <groupId>io.github.snifferhu</groupId>
  <artifactId>numja</artifactId>
  <version>0.1.0</version>
</dependency>
```

`./install.sh --with-tests` runs the unit tests; `--prefix DIR` also copies the jar to
`DIR/lib`. numja is not on Maven Central yet.

## Quick start

```java
import io.github.snifferhu.numja.CloudModel;
import io.github.snifferhu.numja.NumjaMath;

double[] samples = CloudModel.forward(10.0, 2.0, 0.5, 1_000_000, 42L);
CloudModel.Parameters recovered = CloudModel.backward(samples);

double[] a = {1.0, 2.0, 3.0};
double[] b = {4.0, 5.0, 6.0};
double[] sum = NumjaMath.add(a, b);
double mean = NumjaMath.mean(sum);

// No allocation: write into a caller-provided array.
double[] out = new double[a.length];
NumjaMath.add(a, b, out);
```

The Phase 1 API is small and may change before 1.0.

## Tests and results

```bash
./test/run-all.sh          # unit tests, NumPy correctness, full benchmark (1e4 .. 1e8)
./test/run-all.sh --quick  # shorter benchmark
```

Recorded evidence (committed with the code):

- [test/results/correctness.md](test/results/correctness.md) — element-wise parity with NumPy; 36/36 checks pass, max absolute error 4.7e-10, combined tolerance `|delta| <= 1e-6 + 1e-12 * |ref|`.
- [test/results/benchmark.md](test/results/benchmark.md) — JMH (Java) and median timing (NumPy) at five tiers; compares the allocating `double[]` API, the preallocated-output API, and off-heap `MemorySegment` kernels.
- [test/results/unit-tests.md](test/results/unit-tests.md) — 21 JUnit tests, including bit-identical checks across the three representations.
- [test/results/environment.json](test/results/environment.json) — machine, JDK, and NumPy versions.
- [design/phase-1-decisions-20261208.md](design/phase-1-decisions-20261208.md) — ratified Phase 1 design decisions.

See [test/README.md](test/README.md) for how the harness works.

## Release

```bash
./release.sh 0.1.0
```

Runs the full build (unit tests included) and writes `dist/numja-0.1.0/`,
`dist/numja-0.1.0.tar.gz`, `dist/numja-0.1.0.zip`, and `dist/SHA256SUMS`.
The version must match `pom.xml`; update the POM before releasing a new version.

## Design principles

1. **Three layers, three policies.**
   - **A · ndarray container** (create/slice/reshape/broadcast/cast): built in Java.
   - **B · elementwise ufuncs** (`add`, `mul`, `sqrt`, …): built in Java; Vector API on CPU,
     parallel kernels on GPU.
   - **C · linear algebra / FFT / random** (`matmul`, `eig`, `svd`, `fft`, `randn`): delegated to
     vendor libraries — LAPACK/MKL/OpenBLAS on CPU, cuBLAS/cuFFT/cuRAND on GPU.
     Writing our own GEMM/FFT would reproduce decades of vendor tuning and lose by a wide margin.
2. **CPU first.** Phase 1 does not touch the GPU at all. Small arrays stay on the CPU even in
   later phases.
3. **No JVM forks.** We do not modify HotSpot, GraalVM, or any JVM. GPU access goes through
   stable boundaries: Panama FFM as the base, TornadoVM behind an adapter. If TornadoVM changes
   or disappears, only the adapter changes.
4. **Reproducible benchmarks.** Every performance claim ships with the harness, inputs, seeds,
   and measurement conditions.
5. **Earn compatibility.** The "NumPy-compatible" label is gated by a conformance suite, not by
   an announcement.

---

## How the pieces fit

```
numja public API (arrays · ufuncs · linalg)
│
├── A · ndarray container     →  Java
│       create · slice · reshape · broadcast · cast
├── B · elementwise ufuncs    →  Java
│       Vector API on CPU, parallel kernels on GPU
└── C · linalg / FFT / random →  delegated
        ├── CPU: LAPACK / MKL / OpenBLAS
        └── GPU: cuBLAS / cuFFT / cuRAND

GPU access: TornadoVM behind an adapter, with Panama FFM as the stable base
```

---

## How numja relates to existing projects

numja is an independent project, not a fork. It builds on lessons from:

- **ND4J / DL4J** — mature JVM array and deep-learning stacks. numja targets NumPy API
  familiarity and an explicit GPU phase, rather than a full DL stack from day one.
- **Deep Java Library (DJL)** — a high-level DL framework; numja is a lower-level numerical
  library, complementary to it.
- **TornadoVM** — the preferred GPU path for phased adoption, isolated behind an adapter.
- **Panama FFM (JEP 454)** — the stable foundation for native/GPU calls; a fallback when a
  higher-level runtime is not desired.
- **EJML / Apache Commons Math** — focused Java math libraries; numja's target is array-level
  NumPy parity, then GPU offload.

NumPy and PyTorch are projects and trademarks of their respective owners. numja is not
affiliated with or endorsed by them.

---

## Status

| Item | State |
|---|---|
| Phase | 1 · Reference implementation |
| Public API | Available (small, may change before 1.0) |
| Code | Java 22, CPU-only, no external numerical libraries |
| Tests | 21 unit tests, 36 cross-language checks, JMH benchmark in test/results |
| License | MIT |

Watch the repository or open a discussion if you want to follow Phase 1 progress.

---

## Contributing

Phase 1 is design-first. Useful contributions at this stage:

- **Benchmark design review** — inputs, seeds, measurement conditions, crossover methodology.
- **Prior art** — JVM numerical libraries and GPU runtimes we should learn from.
- **Cloud-model workloads** — real forward/backward cloud-generator usage that should inform
  the Phase 1 function whitelist.

Please open an issue before sending large changes, and run `./test/run-all.sh` before
opening a pull request. Benchmarks and correctness evidence are more valuable than feature
volume.

---

## License

[MIT](LICENSE) © 2026 snifferhu
