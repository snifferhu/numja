# Benchmark: numja vs NumPy

- Generated: 2026-12-08T18:32:39+08:00
- Git commit: e523b4f
- Java: java version "25.0.1" 2025-10-21 LTS
- Python: 3.11.6 / NumPy 2.4.6
- CPU: Intel(R) Core(TM) i7-7700HQ CPU @ 2.80GHz (8 cores)
- Java: JMH average time (ms/op), 1 fork, reduced iteration time
- NumPy: median of repeated runs (ms/op), separate process

## Java public API (double[]) vs NumPy

Speedup is NumPy / numja ( > 1 means numja is faster ).

| Op | n | NumPy (ms) | doubleApi (ms) | Speedup |
|---|---:|---:|---:|---:|
| add | 10,000 | 0.006 | 0.032 | 0.18x |
| add | 100,000 | 0.066 | 0.297 | 0.22x |
| add | 1,000,000 | 1.301 | 4.166 | 0.31x |
| add | 10,000,000 | 15.773 | 20.696 | 0.76x |
| add | 100,000,000 | 155.419 | 552.059 | 0.28x |
| mul | 10,000 | 0.008 | 0.031 | 0.25x |
| mul | 100,000 | 0.066 | 0.244 | 0.27x |
| mul | 1,000,000 | 1.208 | 3.470 | 0.35x |
| mul | 10,000,000 | 15.330 | 20.699 | 0.74x |
| mul | 100,000,000 | 152.985 | 549.482 | 0.28x |
| sqrt | 10,000 | 0.009 | 0.033 | 0.27x |
| sqrt | 100,000 | 0.086 | 0.329 | 0.26x |
| sqrt | 1,000,000 | 1.009 | 3.206 | 0.31x |
| sqrt | 10,000,000 | 14.374 | 15.217 | 0.94x |
| sqrt | 100,000,000 | 139.178 | 527.893 | 0.26x |
| exp | 10,000 | 0.057 | 0.114 | 0.50x |
| exp | 100,000 | 0.620 | 1.118 | 0.55x |
| exp | 1,000,000 | 6.146 | 11.373 | 0.54x |
| exp | 10,000,000 | 67.446 | 110.914 | 0.61x |
| exp | 100,000,000 | 670.228 | 1166.578 | 0.57x |
| mean | 10,000 | 0.010 | 0.014 | 0.69x |
| mean | 100,000 | 0.038 | 0.143 | 0.27x |
| mean | 1,000,000 | 0.435 | 1.575 | 0.28x |
| mean | 10,000,000 | 4.544 | 16.140 | 0.28x |
| mean | 100,000,000 | 43.962 | 157.609 | 0.28x |
| var | 10,000 | 0.026 | 0.029 | 0.90x |
| var | 100,000 | 0.124 | 0.288 | 0.43x |
| var | 1,000,000 | 2.173 | 3.151 | 0.69x |
| var | 10,000,000 | 25.739 | 31.737 | 0.81x |
| var | 100,000,000 | 252.383 | 327.144 | 0.77x |

## Representation comparison (preallocated kernels)

All three use the same arithmetic loops; doubleApi allocates a new output
array per call, doublePrealloc and offHeap write into a preallocated buffer.
Ratio prealloc/offHeap > 1 means off-heap is faster.

| Op | n | doublePrealloc (ms) | offHeap (ms) | prealloc/offHeap | doubleApi/prealloc |
|---|---:|---:|---:|---:|---:|
| add | 10,000 | 0.003 | 0.005 | 0.51x | 11.59x |
| add | 100,000 | 0.046 | 0.061 | 0.75x | 6.51x |
| add | 1,000,000 | 1.135 | 1.296 | 0.88x | 3.67x |
| add | 10,000,000 | 12.583 | 13.817 | 0.91x | 1.64x |
| add | 100,000,000 | 125.861 | 138.487 | 0.91x | 4.39x |
| mul | 10,000 | 0.003 | 0.006 | 0.61x | 9.24x |
| mul | 100,000 | 0.046 | 0.061 | 0.75x | 5.35x |
| mul | 1,000,000 | 1.129 | 1.382 | 0.82x | 3.07x |
| mul | 10,000,000 | 12.371 | 13.980 | 0.88x | 1.67x |
| mul | 100,000,000 | 125.727 | 150.463 | 0.84x | 4.37x |
| sqrt | 10,000 | 0.009 | 0.018 | 0.50x | 3.76x |
| sqrt | 100,000 | 0.087 | 0.178 | 0.49x | 3.76x |
| sqrt | 1,000,000 | 0.946 | 1.879 | 0.50x | 3.39x |
| sqrt | 10,000,000 | 9.995 | 18.831 | 0.53x | 1.52x |
| sqrt | 100,000,000 | 100.968 | 188.650 | 0.54x | 5.23x |
| exp | 10,000 | 0.073 | 0.076 | 0.97x | 1.55x |
| exp | 100,000 | 0.715 | 0.756 | 0.95x | 1.56x |
| exp | 1,000,000 | 7.365 | 7.691 | 0.96x | 1.54x |
| exp | 10,000,000 | 73.812 | 75.236 | 0.98x | 1.50x |
| exp | 100,000,000 | 767.220 | 879.397 | 0.87x | 1.52x |
| mean | 10,000 | 0.014 | 0.014 | 1.00x | 1.00x |
| mean | 100,000 | 0.145 | 0.146 | 0.99x | 0.99x |
| mean | 1,000,000 | 1.604 | 1.584 | 1.01x | 0.98x |
| mean | 10,000,000 | 15.851 | 15.953 | 0.99x | 1.02x |
| mean | 100,000,000 | 159.194 | 158.848 | 1.00x | 0.99x |
| var | 10,000 | 0.029 | 0.030 | 0.98x | 1.00x |
| var | 100,000 | 0.296 | 0.294 | 1.01x | 0.97x |
| var | 1,000,000 | 3.247 | 3.246 | 1.00x | 0.97x |
| var | 10,000,000 | 31.961 | 32.321 | 0.99x | 0.99x |
| var | 100,000,000 | 328.100 | 348.486 | 0.94x | 1.00x |

## Crossover (first tier where Java beats NumPy, n >= 1e6, speedup >= 1.05)

- **doubleApi** - add: not reached; mul: not reached; sqrt: not reached; exp: not reached; mean: not reached; var: not reached
- **doublePrealloc** - add: 1,000,000; mul: 1,000,000; sqrt: 1,000,000; exp: not reached; mean: not reached; var: not reached
- **offHeap** - add: 10,000,000; mul: 10,000,000; sqrt: not reached; exp: not reached; mean: not reached; var: not reached

## Caveats

- JMH numbers come from one fork with a single warm-up and two short
  measurement iterations per benchmark (quick mode uses one iteration of
  100 ms), so treat small differences as noise.
- NumPy runs in a separate process and is timed with wall-clock medians;
  cross-language ratios are indicative, not a controlled A/B experiment.
- Tier 1e8 allocates multiple GB (heap + off-heap); smaller machines may
  not reproduce it.
- doubleApi includes output allocation; the preallocated comparison isolates
  representation cost. The public API remains double[]-only by design.
