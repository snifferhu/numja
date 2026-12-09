# Benchmark: numja vs NumPy

- Generated: 2026-12-09T11:38:43+08:00
- Git commit: 9b9a1e5
- Java: java version "25.0.1" 2025-10-21 LTS
- Python: 3.11.6 / NumPy 2.4.6
- CPU: Intel(R) Core(TM) i7-7700HQ CPU @ 2.80GHz (8 cores)
- Java: JMH average time (ms/op), 1 fork, reduced iteration time
- NumPy: median of repeated runs (ms/op), separate process

## Java public API (double[]) vs NumPy

Speedup is NumPy / numja ( > 1 means numja is faster ).

| Op | n | NumPy (ms) | doubleApi (ms) | Speedup |
|---|---:|---:|---:|---:|
| add | 10,000 | 0.005 | 0.037 | 0.14x |
| add | 100,000 | 0.092 | 0.399 | 0.23x |
| add | 1,000,000 | 1.538 | 7.096 | 0.22x |
| add | 10,000,000 | 18.036 | 39.189 | 0.46x |
| add | 100,000,000 | 180.235 | 596.178 | 0.30x |
| mul | 10,000 | 0.005 | 0.034 | 0.15x |
| mul | 100,000 | 0.067 | 0.341 | 0.20x |
| mul | 1,000,000 | 1.394 | 4.932 | 0.28x |
| mul | 10,000,000 | 17.707 | 34.182 | 0.52x |
| mul | 100,000,000 | 171.801 | 618.677 | 0.28x |
| sqrt | 10,000 | 0.010 | 0.038 | 0.26x |
| sqrt | 100,000 | 0.093 | 0.375 | 0.25x |
| sqrt | 1,000,000 | 1.263 | 4.025 | 0.31x |
| sqrt | 10,000,000 | 16.449 | 20.172 | 0.82x |
| sqrt | 100,000,000 | 151.961 | 588.370 | 0.26x |
| exp | 10,000 | 0.059 | 0.133 | 0.45x |
| exp | 100,000 | 0.629 | 1.510 | 0.42x |
| exp | 1,000,000 | 8.380 | 12.744 | 0.66x |
| exp | 10,000,000 | 119.353 | 129.875 | 0.92x |
| exp | 100,000,000 | 923.569 | 1423.760 | 0.65x |
| mean | 10,000 | 0.010 | 0.016 | 0.63x |
| mean | 100,000 | 0.051 | 0.156 | 0.33x |
| mean | 1,000,000 | 0.460 | 1.714 | 0.27x |
| mean | 10,000,000 | 5.798 | 17.200 | 0.34x |
| mean | 100,000,000 | 55.796 | 171.070 | 0.33x |
| var | 10,000 | 0.062 | 0.031 | 1.97x |
| var | 100,000 | 0.148 | 0.327 | 0.45x |
| var | 1,000,000 | 2.924 | 3.595 | 0.81x |
| var | 10,000,000 | 33.774 | 37.133 | 0.91x |
| var | 100,000,000 | 310.104 | 360.020 | 0.86x |

## Representation comparison (allocation vs representation)

All three use the same arithmetic loops; doubleApi allocates a new output
array per call; doublePrealloc is the public preallocated-output API; offHeap
writes into a preallocated MemorySegment buffer.
Ratio prealloc/offHeap > 1 means off-heap is faster.

| Op | n | doublePrealloc API (ms) | offHeap (ms) | prealloc/offHeap | doubleApi/prealloc |
|---|---:|---:|---:|---:|---:|
| add | 10,000 | 0.003 | 0.006 | 0.55x | 10.65x |
| add | 100,000 | 0.051 | 0.075 | 0.68x | 7.80x |
| add | 1,000,000 | 1.359 | 1.532 | 0.89x | 5.22x |
| add | 10,000,000 | 16.948 | 16.707 | 1.01x | 2.31x |
| add | 100,000,000 | 151.404 | 163.193 | 0.93x | 3.94x |
| mul | 10,000 | 0.003 | 0.006 | 0.54x | 9.71x |
| mul | 100,000 | 0.056 | 0.137 | 0.41x | 6.13x |
| mul | 1,000,000 | 1.327 | 1.814 | 0.73x | 3.72x |
| mul | 10,000,000 | 16.118 | 18.670 | 0.86x | 2.12x |
| mul | 100,000,000 | 148.415 | 188.616 | 0.79x | 4.17x |
| sqrt | 10,000 | 0.010 | 0.019 | 0.51x | 3.95x |
| sqrt | 100,000 | 0.096 | 0.196 | 0.49x | 3.92x |
| sqrt | 1,000,000 | 1.087 | 2.050 | 0.53x | 3.70x |
| sqrt | 10,000,000 | 10.932 | 20.666 | 0.53x | 1.85x |
| sqrt | 100,000,000 | 112.048 | 201.886 | 0.56x | 5.25x |
| exp | 10,000 | 0.092 | 0.114 | 0.81x | 1.44x |
| exp | 100,000 | 0.925 | 1.059 | 0.87x | 1.63x |
| exp | 1,000,000 | 8.702 | 10.552 | 0.82x | 1.46x |
| exp | 10,000,000 | 83.923 | 97.136 | 0.86x | 1.55x |
| exp | 100,000,000 | 936.208 | 1147.839 | 0.82x | 1.52x |
| mean | 10,000 | 0.016 | 0.016 | 1.02x | 0.97x |
| mean | 100,000 | 0.160 | 0.159 | 1.00x | 0.98x |
| mean | 1,000,000 | 1.731 | 1.754 | 0.99x | 0.99x |
| mean | 10,000,000 | 17.784 | 17.418 | 1.02x | 0.97x |
| mean | 100,000,000 | 173.047 | 168.776 | 1.03x | 0.99x |
| var | 10,000 | 0.031 | 0.031 | 1.00x | 1.01x |
| var | 100,000 | 0.314 | 0.314 | 1.00x | 1.04x |
| var | 1,000,000 | 3.464 | 3.467 | 1.00x | 1.04x |
| var | 10,000,000 | 34.455 | 36.553 | 0.94x | 1.08x |
| var | 100,000,000 | 349.081 | 389.963 | 0.90x | 1.03x |

## Crossover (first tier where Java beats NumPy, n >= 1e6, speedup >= 1.05)

- **doubleApi** - add: not reached; mul: not reached; sqrt: not reached; exp: not reached; mean: not reached; var: not reached
- **doublePrealloc** - add: 1,000,000; mul: 1,000,000; sqrt: 1,000,000; exp: 10,000,000; mean: not reached; var: not reached
- **offHeap** - add: 10,000,000; mul: not reached; sqrt: not reached; exp: 10,000,000; mean: not reached; var: not reached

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
