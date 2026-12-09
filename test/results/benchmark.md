# Benchmark: numja vs NumPy

- Generated: 2026-12-09T17:17:22+08:00
- Git commit: f97b702
- Java: java version "25.0.1" 2025-10-21 LTS
- Python: 3.11.6 / NumPy 2.4.6
- CPU: Intel(R) Core(TM) i7-7700HQ CPU @ 2.80GHz (8 cores)
- Java: JMH average time (ms/op), 1 fork, reduced iteration time
- NumPy: median of repeated runs (ms/op), separate process

## Java public API (double[]) vs NumPy

Speedup is NumPy / numja ( > 1 means numja is faster ).

| Op | n | NumPy (ms) | doubleApi (ms) | Speedup |
|---|---:|---:|---:|---:|
| add | 10,000 | 0.007 | 0.132 | 0.05x |
| add | 100,000 | 0.085 | 1.020 | 0.08x |
| add | 1,000,000 | 1.300 | 22.097 | 0.06x |
| add | 10,000,000 | 15.991 | 117.547 | 0.14x |
| add | 100,000,000 | 393.426 | 1063.372 | 0.37x |
| mul | 10,000 | 0.006 | 0.140 | 0.04x |
| mul | 100,000 | 0.063 | 0.826 | 0.08x |
| mul | 1,000,000 | 1.285 | 17.280 | 0.07x |
| mul | 10,000,000 | 16.077 | 90.072 | 0.18x |
| mul | 100,000,000 | 526.939 | 884.193 | 0.60x |
| sqrt | 10,000 | 0.011 | 0.037 | 0.30x |
| sqrt | 100,000 | 0.091 | 0.522 | 0.17x |
| sqrt | 1,000,000 | 1.061 | 15.362 | 0.07x |
| sqrt | 10,000,000 | 14.432 | 123.899 | 0.12x |
| sqrt | 100,000,000 | 663.625 | 1464.363 | 0.45x |
| exp | 10,000 | 0.130 | 0.228 | 0.57x |
| exp | 100,000 | 1.373 | 6.663 | 0.21x |
| exp | 1,000,000 | 8.260 | 20.484 | 0.40x |
| exp | 10,000,000 | 95.498 | 202.792 | 0.47x |
| exp | 100,000,000 | 1621.497 | 2304.839 | 0.70x |
| mean | 10,000 | 0.016 | 0.016 | 0.98x |
| mean | 100,000 | 0.063 | 0.342 | 0.18x |
| mean | 1,000,000 | 0.432 | 1.663 | 0.26x |
| mean | 10,000,000 | 4.956 | 25.929 | 0.19x |
| mean | 100,000,000 | 235.404 | 268.239 | 0.88x |
| var | 10,000 | 0.045 | 0.031 | 1.43x |
| var | 100,000 | 0.205 | 0.308 | 0.67x |
| var | 1,000,000 | 2.636 | 3.324 | 0.79x |
| var | 10,000,000 | 28.507 | 137.111 | 0.21x |
| var | 100,000,000 | 690.103 | 734.959 | 0.94x |

## Representation comparison (allocation vs representation)

All three use the same arithmetic loops; doubleApi allocates a new output
array per call; doublePrealloc is the public preallocated-output API; offHeap
writes into a preallocated MemorySegment buffer.
Ratio prealloc/offHeap > 1 means off-heap is faster.

| Op | n | doublePrealloc API (ms) | offHeap (ms) | prealloc/offHeap | doubleApi/prealloc |
|---|---:|---:|---:|---:|---:|
| add | 10,000 | 0.006 | 0.010 | 0.63x | 21.72x |
| add | 100,000 | 0.256 | 0.154 | 1.67x | 3.98x |
| add | 1,000,000 | 6.365 | 5.790 | 1.10x | 3.47x |
| add | 10,000,000 | 24.518 | 37.723 | 0.65x | 4.79x |
| add | 100,000,000 | 297.114 | 530.317 | 0.56x | 3.58x |
| mul | 10,000 | 0.005 | 0.009 | 0.61x | 26.32x |
| mul | 100,000 | 0.136 | 0.224 | 0.60x | 6.09x |
| mul | 1,000,000 | 3.215 | 3.997 | 0.80x | 5.38x |
| mul | 10,000,000 | 25.899 | 39.544 | 0.65x | 3.48x |
| mul | 100,000,000 | 245.019 | 378.473 | 0.65x | 3.61x |
| sqrt | 10,000 | 0.010 | 0.018 | 0.55x | 3.60x |
| sqrt | 100,000 | 0.135 | 0.184 | 0.73x | 3.88x |
| sqrt | 1,000,000 | 1.580 | 3.190 | 0.50x | 9.72x |
| sqrt | 10,000,000 | 40.591 | 54.829 | 0.74x | 3.05x |
| sqrt | 100,000,000 | 537.954 | 338.027 | 1.59x | 2.72x |
| exp | 10,000 | 0.133 | 0.289 | 0.46x | 1.71x |
| exp | 100,000 | 1.542 | 1.519 | 1.01x | 4.32x |
| exp | 1,000,000 | 12.970 | 10.150 | 1.28x | 1.58x |
| exp | 10,000,000 | 302.364 | 123.405 | 2.45x | 0.67x |
| exp | 100,000,000 | 1595.359 | 1643.723 | 0.97x | 1.44x |
| mean | 10,000 | 0.022 | 0.027 | 0.81x | 0.75x |
| mean | 100,000 | 0.330 | 0.275 | 1.20x | 1.04x |
| mean | 1,000,000 | 4.071 | 2.826 | 1.44x | 0.41x |
| mean | 10,000,000 | 40.806 | 21.894 | 1.86x | 0.64x |
| mean | 100,000,000 | 334.588 | 262.289 | 1.28x | 0.80x |
| var | 10,000 | 0.044 | 0.088 | 0.50x | 0.71x |
| var | 100,000 | 0.330 | 1.017 | 0.32x | 0.93x |
| var | 1,000,000 | 3.743 | 6.198 | 0.60x | 0.89x |
| var | 10,000,000 | 62.586 | 68.056 | 0.92x | 2.19x |
| var | 100,000,000 | 351.234 | 778.229 | 0.45x | 2.09x |

## Crossover (first tier where Java beats NumPy, n >= 1e6, speedup >= 1.05)

- **doubleApi** - add: not reached; mul: not reached; sqrt: not reached; exp: not reached; mean: not reached; var: not reached
- **doublePrealloc** - add: 100,000,000; mul: 100,000,000; sqrt: 100,000,000; exp: not reached; mean: not reached; var: 100,000,000
- **offHeap** - add: not reached; mul: 100,000,000; sqrt: 100,000,000; exp: not reached; mean: not reached; var: not reached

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
