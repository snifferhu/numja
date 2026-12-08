# Correctness: numja vs NumPy

- Generated: 2026-12-08T18:09:37+08:00
- Git commit: ae3958c
- Java: java version "21.0.9" 2025-10-21 LTS
- Python: 3.11.6 / NumPy 2.4.6
- CPU: Intel(R) Core(TM) i7-7700HQ CPU @ 2.80GHz (8 cores)
- Tolerance: max absolute error < 1e-06

## Results

| Op | Kind | n | Metric | Pass |
|---|---|---:|---|---|
| sqrt | elementwise | 1,000 | max abs err = 0.000e+00 | PASS |
| exp | elementwise | 1,000 | max abs err = 4.657e-10 | PASS |
| add | elementwise | 1,000 | max abs err = 0.000e+00 | PASS |
| sub | elementwise | 1,000 | max abs err = 0.000e+00 | PASS |
| mul | elementwise | 1,000 | max abs err = 0.000e+00 | PASS |
| div | elementwise | 1,000 | max abs err = 0.000e+00 | PASS |
| pow | elementwise | 1,000 | max abs err = 1.776e-15 | PASS |
| mean | elementwise | 1,000 | max abs err = 0.000e+00 | PASS |
| var | elementwise | 1,000 | max abs err = 4.547e-13 | PASS |
| randn | statistical | 1,000,000 | mean d=2.34e-04, std d=-8.22e-04 | PASS |
| forward_cloud | statistical | 1,000,000 | mean d=-9.86e-05, var rel d=1.27e-03 | PASS |
| backward_cloud | elementwise | 1,000,000 | max abs err = 3.442e-14 | PASS |
| sqrt | elementwise | 10,000 | max abs err = 0.000e+00 | PASS |
| exp | elementwise | 10,000 | max abs err = 2.328e-10 | PASS |
| add | elementwise | 10,000 | max abs err = 0.000e+00 | PASS |
| sub | elementwise | 10,000 | max abs err = 0.000e+00 | PASS |
| mul | elementwise | 10,000 | max abs err = 0.000e+00 | PASS |
| div | elementwise | 10,000 | max abs err = 0.000e+00 | PASS |
| pow | elementwise | 10,000 | max abs err = 7.105e-15 | PASS |
| mean | elementwise | 10,000 | max abs err = 7.633e-17 | PASS |
| var | elementwise | 10,000 | max abs err = 0.000e+00 | PASS |
| randn | statistical | 1,000,000 | mean d=2.34e-04, std d=-8.22e-04 | PASS |
| forward_cloud | statistical | 1,000,000 | mean d=-9.86e-05, var rel d=1.27e-03 | PASS |
| backward_cloud | elementwise | 1,000,000 | max abs err = 2.169e-12 | PASS |
| sqrt | elementwise | 100,000 | max abs err = 0.000e+00 | PASS |
| exp | elementwise | 100,000 | max abs err = 4.657e-10 | PASS |
| add | elementwise | 100,000 | max abs err = 0.000e+00 | PASS |
| sub | elementwise | 100,000 | max abs err = 0.000e+00 | PASS |
| mul | elementwise | 100,000 | max abs err = 0.000e+00 | PASS |
| div | elementwise | 100,000 | max abs err = 0.000e+00 | PASS |
| pow | elementwise | 100,000 | max abs err = 1.137e-13 | PASS |
| mean | elementwise | 100,000 | max abs err = 2.776e-17 | PASS |
| var | elementwise | 100,000 | max abs err = 0.000e+00 | PASS |
| randn | statistical | 1,000,000 | mean d=2.34e-04, std d=-8.22e-04 | PASS |
| forward_cloud | statistical | 1,000,000 | mean d=-9.86e-05, var rel d=1.27e-03 | PASS |
| backward_cloud | elementwise | 1,000,000 | max abs err = 2.137e-12 | PASS |

**36/36 checks passed.**

Element-wise checks compare the same deterministic inputs. Random generators
(randn, forward cloud) are checked statistically because NumPy and numja use
different RNG algorithms.
