# Orthogonal round 1: Java algorithm/parallelism vs NumPy

- Generated: 2026-12-09T17:49:27+08:00
- Git commit: 3586cb2
- Java: java version "25.0.1" 2025-10-21 LTS
- NumPy: 2.4.6
- CPU: Intel(R) Core(TM) i7-7700HQ CPU @ 2.80GHz (8 cores)
- Java parallel variants use 8 threads; NumPy runs single-threaded ufuncs.
- wall = elapsed; cpu = process CPU time (sums all threads for parallel variants).
- Under host load, prefer cpu for algorithmic work; wall is user-visible.
- Median of repeated runs; inputs uniform [0, 1).

## mean

| Variant | n | wall ms | cpu ms | wall vs Java | wall vs NumPy | cpu vs NumPy | max abs |
|---|---:|---:|---:|---:|---:|---:|---:|
| compensated | 1,000,000 | 2.653 | 2.511 | 1.00x | 1.25x | 1.12x | 0.00e+00 |
| blocked8 | 1,000,000 | 1.859 | 1.147 | 1.43x | 1.78x | 2.45x | 3.11e-15 |
| pairwise | 1,000,000 | 7.824 | 2.484 | 0.34x | 0.42x | 1.13x | 0.00e+00 |
| parallel8 | 1,000,000 | 2.753 | 1.301 | 0.96x | 1.21x | 2.16x | 2.22e-16 |
| compensated | 10,000,000 | 54.695 | 34.151 | 1.00x | 0.44x | 0.28x | 0.00e+00 |
| blocked8 | 10,000,000 | 15.033 | 14.975 | 3.64x | 1.61x | 0.65x | 3.33e-15 |
| pairwise | 10,000,000 | 17.535 | 14.401 | 3.12x | 1.38x | 0.67x | 1.11e-16 |
| parallel8 | 10,000,000 | 15.266 | 16.834 | 3.58x | 1.58x | 0.58x | 1.11e-15 |
| compensated | 100,000,000 | 654.914 | 261.200 | 1.00x | 0.34x | 0.46x | 0.00e+00 |
| blocked8 | 100,000,000 | 101.456 | 101.413 | 6.46x | 2.22x | 1.17x | 1.53e-14 |
| pairwise | 100,000,000 | 346.316 | 204.374 | 1.89x | 0.65x | 0.58x | 0.00e+00 |
| parallel8 | 100,000,000 | 50.897 | 162.204 | 12.87x | 4.43x | 0.73x | 8.88e-16 |

## var

| Variant | n | wall ms | cpu ms | wall vs Java | wall vs NumPy | cpu vs NumPy | max abs |
|---|---:|---:|---:|---:|---:|---:|---:|
| compensated | 1,000,000 | 20.559 | 4.531 | 1.00x | 0.62x | 2.25x | 0.00e+00 |
| pairwise | 1,000,000 | 20.024 | 6.771 | 1.03x | 0.64x | 1.51x | 0.00e+00 |
| parallel8 | 1,000,000 | 12.125 | 8.680 | 1.70x | 1.05x | 1.18x | 4.44e-16 |
| welford | 1,000,000 | 20.409 | 7.681 | 1.01x | 0.63x | 1.33x | 1.67e-15 |
| compensated | 10,000,000 | 107.771 | 55.283 | 1.00x | 1.61x | 1.61x | 0.00e+00 |
| pairwise | 10,000,000 | 47.720 | 39.473 | 2.26x | 3.63x | 2.26x | 1.39e-17 |
| parallel8 | 10,000,000 | 68.871 | 75.138 | 1.56x | 2.51x | 1.19x | 1.80e-15 |
| welford | 10,000,000 | 137.771 | 75.826 | 0.78x | 1.26x | 1.18x | 3.19e-15 |
| compensated | 100,000,000 | 988.065 | 533.304 | 1.00x | 0.99x | 1.18x | 0.00e+00 |
| pairwise | 100,000,000 | 544.089 | 462.133 | 1.82x | 1.80x | 1.37x | 1.39e-17 |
| parallel8 | 100,000,000 | 445.288 | 738.154 | 2.22x | 2.19x | 0.86x | 1.54e-15 |
| welford | 100,000,000 | 1165.293 | 785.085 | 0.85x | 0.84x | 0.80x | 1.78e-14 |

## exp

| Variant | n | wall ms | cpu ms | wall vs Java | wall vs NumPy | cpu vs NumPy | max abs |
|---|---:|---:|---:|---:|---:|---:|---:|
| sequential | 1,000,000 | 18.820 | 14.196 | 1.00x | 0.97x | 0.95x | 0.00e+00 |
| parallel8 | 1,000,000 | 17.780 | 17.053 | 1.06x | 1.03x | 0.79x | 0.00e+00 |
| sequential | 10,000,000 | 159.668 | 143.899 | 1.00x | 0.97x | 1.06x | 0.00e+00 |
| parallel8 | 10,000,000 | 116.761 | 151.184 | 1.37x | 1.33x | 1.01x | 0.00e+00 |
| sequential | 100,000,000 | 2114.517 | 1486.372 | 1.00x | 0.72x | 0.95x | 0.00e+00 |
| parallel8 | 100,000,000 | 518.043 | 1508.255 | 4.08x | 2.94x | 0.94x | 0.00e+00 |

## add

| Variant | n | wall ms | cpu ms | wall vs Java | wall vs NumPy | cpu vs NumPy | max abs |
|---|---:|---:|---:|---:|---:|---:|---:|
| sequential | 1,000,000 | 4.734 | 3.423 | 1.00x | 1.02x | 1.32x | 0.00e+00 |
| parallel8 | 1,000,000 | 13.198 | 8.127 | 0.36x | 0.37x | 0.55x | 0.00e+00 |
| sequential | 10,000,000 | 33.487 | 29.822 | 1.00x | 1.75x | 1.91x | 0.00e+00 |
| parallel8 | 10,000,000 | 27.355 | 26.127 | 1.22x | 2.14x | 2.18x | 0.00e+00 |
| sequential | 100,000,000 | 329.410 | 314.720 | 1.00x | 1.08x | 1.12x | 0.00e+00 |
| parallel8 | 100,000,000 | 182.745 | 399.937 | 1.80x | 1.94x | 0.88x | 0.00e+00 |

## mul

| Variant | n | wall ms | cpu ms | wall vs Java | wall vs NumPy | cpu vs NumPy | max abs |
|---|---:|---:|---:|---:|---:|---:|---:|
| sequential | 1,000,000 | 3.792 | 3.300 | 1.00x | 1.06x | 1.22x | 0.00e+00 |
| parallel8 | 1,000,000 | 8.572 | 4.510 | 0.44x | 0.47x | 0.89x | 0.00e+00 |
| sequential | 10,000,000 | 38.908 | 25.390 | 1.00x | 1.42x | 2.12x | 0.00e+00 |
| parallel8 | 10,000,000 | 44.130 | 33.960 | 0.88x | 1.25x | 1.58x | 0.00e+00 |
| sequential | 100,000,000 | 469.508 | 299.274 | 1.00x | 1.05x | 1.17x | 0.00e+00 |
| parallel8 | 100,000,000 | 221.810 | 355.094 | 2.12x | 2.21x | 0.98x | 0.00e+00 |

## sqrt

| Variant | n | wall ms | cpu ms | wall vs Java | wall vs NumPy | cpu vs NumPy | max abs |
|---|---:|---:|---:|---:|---:|---:|---:|
| sequential | 1,000,000 | 5.393 | 3.258 | 1.00x | 0.95x | 1.08x | 0.00e+00 |
| parallel8 | 1,000,000 | 3.025 | 2.967 | 1.78x | 1.70x | 1.19x | 0.00e+00 |
| sequential | 10,000,000 | 81.302 | 21.771 | 1.00x | 0.76x | 1.45x | 0.00e+00 |
| parallel8 | 10,000,000 | 28.907 | 18.921 | 2.81x | 2.13x | 1.67x | 0.00e+00 |
| sequential | 100,000,000 | 248.043 | 202.727 | 1.00x | 1.38x | 1.67x | 0.00e+00 |
| parallel8 | 100,000,000 | 157.264 | 329.727 | 1.58x | 2.17x | 1.02x | 0.00e+00 |

## Caveats

- NumPy ufuncs are single-threaded; Java parallel8 uses 8 threads, so
  that comparison is wall-clock, not per-core efficiency.
- Vector API and off-heap representation are not in this round; they are
  the next factor set.
- Timings include loop/JIT effects; rerun before drawing strong conclusions.
