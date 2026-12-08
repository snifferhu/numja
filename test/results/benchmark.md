# Benchmark: numja vs NumPy

- Generated: 2026-12-08T18:27:28+08:00
- Git commit: 3a1a3c2
- Java: java version "25.0.1" 2025-10-21 LTS
- Python: 3.11.6 / NumPy 2.4.6
- CPU: Intel(R) Core(TM) i7-7700HQ CPU @ 2.80GHz (8 cores)
- Java: JMH average time (ms/op), 1 fork, reduced iteration time
- NumPy: median of repeated runs (ms/op), separate process

## Java public API (double[]) vs NumPy

Speedup is NumPy / numja ( > 1 means numja is faster ).

| Op | n | NumPy (ms) | doubleApi (ms) | Speedup |
|---|---:|---:|---:|---:|
| add | 10,000 | 0.006 | 0.032 | 0.19x |
| add | 100,000 | 0.044 | 0.348 | 0.13x |
| add | 1,000,000 | 1.146 | 4.428 | 0.26x |
| add | 10,000,000 | 15.026 | 24.670 | 0.61x |
| add | 100,000,000 | 151.061 | 597.867 | 0.25x |
| mul | 10,000 | 0.006 | 0.033 | 0.18x |
| mul | 100,000 | 0.044 | 0.306 | 0.14x |
| mul | 1,000,000 | 1.017 | 4.499 | 0.23x |
| mul | 10,000,000 | 14.580 | 23.280 | 0.63x |
| mul | 100,000,000 | 151.327 | 569.918 | 0.27x |
| sqrt | 10,000 | 0.009 | 0.037 | 0.25x |
| sqrt | 100,000 | 0.085 | 0.341 | 0.25x |
| sqrt | 1,000,000 | 0.935 | 3.744 | 0.25x |
| sqrt | 10,000,000 | 13.774 | 19.479 | 0.71x |
| sqrt | 100,000,000 | 137.212 | 547.428 | 0.25x |
| exp | 10,000 | 0.057 | 0.141 | 0.40x |
| exp | 100,000 | 0.671 | 1.310 | 0.51x |
| exp | 1,000,000 | 6.316 | 12.217 | 0.52x |
| exp | 10,000,000 | 67.778 | 124.038 | 0.55x |
| exp | 100,000,000 | 668.764 | 1200.584 | 0.56x |
| mean | 10,000 | 0.020 | 0.015 | 1.30x |
| mean | 100,000 | 0.031 | 0.154 | 0.20x |
| mean | 1,000,000 | 0.513 | 1.756 | 0.29x |
| mean | 10,000,000 | 4.676 | 16.536 | 0.28x |
| mean | 100,000,000 | 43.526 | 166.959 | 0.26x |
| var | 10,000 | 0.026 | 0.030 | 0.86x |
| var | 100,000 | 0.122 | 0.305 | 0.40x |
| var | 1,000,000 | 2.134 | 3.399 | 0.63x |
| var | 10,000,000 | 26.117 | 32.077 | 0.81x |
| var | 100,000,000 | 250.961 | 324.951 | 0.77x |

## Representation comparison (preallocated kernels)

All three use the same arithmetic loops; doubleApi allocates a new output
array per call, doublePrealloc and offHeap write into a preallocated buffer.
Ratio prealloc/offHeap > 1 means off-heap is faster.

| Op | n | doublePrealloc (ms) | offHeap (ms) | prealloc/offHeap | doubleApi/prealloc |
|---|---:|---:|---:|---:|---:|
| add | 10,000 | 0.003 | 0.005 | 0.56x | 10.49x |
| add | 100,000 | 0.046 | 0.062 | 0.73x | 7.60x |
| add | 1,000,000 | 1.152 | 1.261 | 0.91x | 3.84x |
| add | 10,000,000 | 12.552 | 13.699 | 0.92x | 1.97x |
| add | 100,000,000 | 125.904 | 137.815 | 0.91x | 4.75x |
| mul | 10,000 | 0.003 | 0.006 | 0.58x | 9.90x |
| mul | 100,000 | 0.047 | 0.061 | 0.77x | 6.49x |
| mul | 1,000,000 | 1.155 | 1.252 | 0.92x | 3.89x |
| mul | 10,000,000 | 12.492 | 13.650 | 0.92x | 1.86x |
| mul | 100,000,000 | 124.709 | 137.481 | 0.91x | 4.57x |
| sqrt | 10,000 | 0.009 | 0.017 | 0.51x | 4.12x |
| sqrt | 100,000 | 0.089 | 0.176 | 0.51x | 3.82x |
| sqrt | 1,000,000 | 0.965 | 1.837 | 0.53x | 3.88x |
| sqrt | 10,000,000 | 10.001 | 18.844 | 0.53x | 1.95x |
| sqrt | 100,000,000 | 100.300 | 187.469 | 0.54x | 5.46x |
| exp | 10,000 | 0.072 | 0.076 | 0.95x | 1.97x |
| exp | 100,000 | 0.713 | 0.765 | 0.93x | 1.84x |
| exp | 1,000,000 | 7.344 | 7.651 | 0.96x | 1.66x |
| exp | 10,000,000 | 76.166 | 75.654 | 1.01x | 1.63x |
| exp | 100,000,000 | 764.643 | 898.088 | 0.85x | 1.57x |
| mean | 10,000 | 0.015 | 0.014 | 1.03x | 1.04x |
| mean | 100,000 | 0.146 | 0.147 | 1.00x | 1.05x |
| mean | 1,000,000 | 1.600 | 1.587 | 1.01x | 1.10x |
| mean | 10,000,000 | 16.217 | 15.766 | 1.03x | 1.02x |
| mean | 100,000,000 | 161.320 | 160.220 | 1.01x | 1.03x |
| var | 10,000 | 0.029 | 0.029 | 1.00x | 1.06x |
| var | 100,000 | 0.288 | 0.286 | 1.01x | 1.06x |
| var | 1,000,000 | 3.211 | 3.193 | 1.01x | 1.06x |
| var | 10,000,000 | 32.072 | 34.370 | 0.93x | 1.00x |
| var | 100,000,000 | 326.476 | 342.669 | 0.95x | 1.00x |

## Crossover (first tier where Java beats NumPy, n >= 1e6, speedup >= 1.05)

- **doubleApi** - add: not reached; mul: not reached; sqrt: not reached; exp: not reached; mean: not reached; var: not reached
- **doublePrealloc** - add: 10,000,000; mul: 10,000,000; sqrt: 10,000,000; exp: not reached; mean: not reached; var: not reached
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
