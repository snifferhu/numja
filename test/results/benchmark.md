# Benchmark: numja vs NumPy

- Generated: 2026-12-09T17:26:44+08:00
- Git commit: 8f078b6
- Java: java version "25.0.1" 2025-10-21 LTS
- Python: 3.11.6 / NumPy 2.4.6
- CPU: Intel(R) Core(TM) i7-7700HQ CPU @ 2.80GHz (8 cores)
- Java: JMH average time (ms/op), 1 fork, reduced iteration time
- NumPy: median of repeated runs (ms/op), separate process

## Java public API (double[]) vs NumPy

Speedup is NumPy / numja ( > 1 means numja is faster ).

| Op | n | NumPy (ms) | doubleApi (ms) | Speedup |
|---|---:|---:|---:|---:|
| add | 10,000 | 0.008 | 0.080 | 0.10x |
| add | 100,000 | 0.072 | 1.386 | 0.05x |
| add | 1,000,000 | 1.475 | 32.591 | 0.05x |
| add | 10,000,000 | 19.962 | 100.052 | 0.20x |
| add | 100,000,000 | 418.290 | 952.794 | 0.44x |
| mul | 10,000 | 0.006 | 0.058 | 0.10x |
| mul | 100,000 | 0.074 | 0.329 | 0.22x |
| mul | 1,000,000 | 1.596 | 4.071 | 0.39x |
| mul | 10,000,000 | 19.832 | 21.750 | 0.91x |
| mul | 100,000,000 | 396.551 | 861.407 | 0.46x |
| sqrt | 10,000 | 0.011 | 0.036 | 0.30x |
| sqrt | 100,000 | 0.102 | 0.547 | 0.19x |
| sqrt | 1,000,000 | 1.259 | 7.569 | 0.17x |
| sqrt | 10,000,000 | 16.964 | 60.694 | 0.28x |
| sqrt | 100,000,000 | 395.972 | 1253.263 | 0.32x |
| exp | 10,000 | 0.115 | 0.158 | 0.73x |
| exp | 100,000 | 1.169 | 1.961 | 0.60x |
| exp | 1,000,000 | 13.355 | 21.020 | 0.64x |
| exp | 10,000,000 | 191.415 | 250.772 | 0.76x |
| exp | 100,000,000 | 2017.075 | 4276.242 | 0.47x |
| mean | 10,000 | 0.018 | 0.026 | 0.68x |
| mean | 100,000 | 0.054 | 0.429 | 0.13x |
| mean | 1,000,000 | 0.613 | 6.381 | 0.10x |
| mean | 10,000,000 | 11.831 | 41.038 | 0.29x |
| mean | 100,000,000 | 117.906 | 177.483 | 0.66x |
| var | 10,000 | 0.041 | 0.041 | 1.00x |
| var | 100,000 | 0.213 | 0.909 | 0.23x |
| var | 1,000,000 | 3.389 | 12.416 | 0.27x |
| var | 10,000,000 | 65.157 | 63.126 | 1.03x |
| var | 100,000,000 | 1000.380 | 735.571 | 1.36x |

## Representation comparison (allocation vs representation)

All three use the same arithmetic loops; doubleApi allocates a new output
array per call; doublePrealloc is the public preallocated-output API; offHeap
writes into a preallocated MemorySegment buffer.
Ratio prealloc/offHeap > 1 means off-heap is faster.

| Op | n | doublePrealloc API (ms) | offHeap (ms) | prealloc/offHeap | doubleApi/prealloc |
|---|---:|---:|---:|---:|---:|
| add | 10,000 | 0.006 | 0.009 | 0.62x | 13.92x |
| add | 100,000 | 0.335 | 0.218 | 1.54x | 4.13x |
| add | 1,000,000 | 3.132 | 7.093 | 0.44x | 10.41x |
| add | 10,000,000 | 33.882 | 62.442 | 0.54x | 2.95x |
| add | 100,000,000 | 479.128 | 437.834 | 1.09x | 1.99x |
| mul | 10,000 | 0.005 | 0.011 | 0.51x | 10.79x |
| mul | 100,000 | 0.410 | 0.282 | 1.45x | 0.80x |
| mul | 1,000,000 | 2.568 | 3.692 | 0.70x | 1.59x |
| mul | 10,000,000 | 34.495 | 39.463 | 0.87x | 0.63x |
| mul | 100,000,000 | 322.262 | 875.879 | 0.37x | 2.67x |
| sqrt | 10,000 | 0.020 | 0.022 | 0.89x | 1.82x |
| sqrt | 100,000 | 0.248 | 0.299 | 0.83x | 2.21x |
| sqrt | 1,000,000 | 6.065 | 7.302 | 0.83x | 1.25x |
| sqrt | 10,000,000 | 25.013 | 56.755 | 0.44x | 2.43x |
| sqrt | 100,000,000 | 234.919 | 294.157 | 0.80x | 5.33x |
| exp | 10,000 | 0.285 | 0.131 | 2.18x | 0.55x |
| exp | 100,000 | 4.398 | 1.600 | 2.75x | 0.45x |
| exp | 1,000,000 | 9.841 | 15.077 | 0.65x | 2.14x |
| exp | 10,000,000 | 314.841 | 187.327 | 1.68x | 0.80x |
| exp | 100,000,000 | 2409.687 | 1612.094 | 1.49x | 1.77x |
| mean | 10,000 | 0.015 | 0.032 | 0.47x | 1.72x |
| mean | 100,000 | 0.222 | 0.273 | 0.81x | 1.93x |
| mean | 1,000,000 | 5.005 | 3.221 | 1.55x | 1.27x |
| mean | 10,000,000 | 40.784 | 27.174 | 1.50x | 1.01x |
| mean | 100,000,000 | 305.167 | 408.545 | 0.75x | 0.58x |
| var | 10,000 | 0.045 | 0.094 | 0.48x | 0.90x |
| var | 100,000 | 0.988 | 1.155 | 0.86x | 0.92x |
| var | 1,000,000 | 5.310 | 14.634 | 0.36x | 2.34x |
| var | 10,000,000 | 126.375 | 63.451 | 1.99x | 0.50x |
| var | 100,000,000 | 740.362 | 1308.480 | 0.57x | 0.99x |

## Crossover (first tier where Java beats NumPy, n >= 1e6, speedup >= 1.05)

- **doubleApi** - add: not reached; mul: not reached; sqrt: not reached; exp: not reached; mean: not reached; var: 100,000,000
- **doublePrealloc** - add: not reached; mul: 100,000,000; sqrt: 100,000,000; exp: 1,000,000; mean: not reached; var: 100,000,000
- **offHeap** - add: not reached; mul: not reached; sqrt: 100,000,000; exp: 100,000,000; mean: not reached; var: not reached

## Caveats

- JMH numbers come from one fork with a single warm-up and two short
  measurement iterations per benchmark (quick mode uses one iteration of
  100 ms), so treat small differences as noise.
- NumPy runs in a separate process and is timed with wall-clock medians;
  cross-language ratios are indicative, not a controlled A/B experiment.
- Tier 1e8 allocates multiple GB (heap + off-heap); smaller machines may
  not reproduce it.
- doubleApi includes output allocation; doublePrealloc is the same public API
  writing into a caller-provided array. The off-heap comparison isolates
  representation cost. The public API remains double[]-only by design.
