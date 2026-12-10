# Correctness: numja vs NumPy

- Generated: 2026-12-10T12:33:17+08:00
- Git commit: 57dad30
- Java: java version "25.0.1" 2025-10-21 LTS
- Python: 3.11.6 / NumPy 2.4.6
- CPU: Intel(R) Core(TM) i7-7700HQ CPU @ 2.80GHz (8 cores)
- Tolerance: |delta| <= 1e-06 + 1e-12 * |reference| (np.allclose)

## Element-wise (deterministic inputs)

| Op | n | max abs | max rel | Pass |
|---|---:|---:|---:|---|
| sqrt | 1,000 | 0.000e+00 | 0.000e+00 | PASS |
| exp | 1,000 | 4.657e-10 | 1.646e-16 | PASS |
| add | 1,000 | 0.000e+00 | 0.000e+00 | PASS |
| sub | 1,000 | 0.000e+00 | 0.000e+00 | PASS |
| mul | 1,000 | 0.000e+00 | 0.000e+00 | PASS |
| div | 1,000 | 0.000e+00 | 0.000e+00 | PASS |
| pow | 1,000 | 1.776e-15 | 1.995e-16 | PASS |
| mean | 1,000 | 0.000e+00 | 0.000e+00 | PASS |
| var | 1,000 | 4.547e-13 | 1.390e-16 | PASS |
| backward_cloud | 1,000,000 | 3.642e-14 | 1.822e-14 | PASS |
| sqrt | 10,000 | 0.000e+00 | 0.000e+00 | PASS |
| exp | 10,000 | 2.328e-10 | 2.208e-16 | PASS |
| add | 10,000 | 0.000e+00 | 0.000e+00 | PASS |
| sub | 10,000 | 0.000e+00 | 0.000e+00 | PASS |
| mul | 10,000 | 0.000e+00 | 0.000e+00 | PASS |
| div | 10,000 | 0.000e+00 | 0.000e+00 | PASS |
| pow | 10,000 | 7.105e-15 | 2.214e-16 | PASS |
| mean | 10,000 | 2.082e-16 | 3.566e-15 | PASS |
| var | 10,000 | 0.000e+00 | 0.000e+00 | PASS |
| backward_cloud | 1,000,000 | 2.261e-12 | 1.175e-10 | PASS |
| sqrt | 100,000 | 0.000e+00 | 0.000e+00 | PASS |
| exp | 100,000 | 4.657e-10 | 2.208e-16 | PASS |
| add | 100,000 | 0.000e+00 | 0.000e+00 | PASS |
| sub | 100,000 | 0.000e+00 | 0.000e+00 | PASS |
| mul | 100,000 | 0.000e+00 | 0.000e+00 | PASS |
| div | 100,000 | 0.000e+00 | 0.000e+00 | PASS |
| pow | 100,000 | 1.137e-13 | 2.215e-16 | PASS |
| mean | 100,000 | 8.743e-16 | 1.348e-14 | PASS |
| var | 100,000 | 0.000e+00 | 0.000e+00 | PASS |
| backward_cloud | 1,000,000 | 2.116e-12 | 4.991e-11 | PASS |

## Statistical (RNG-based; moments compared with NumPy)

| Op | n | metric | Pass |
|---|---:|---|---|
| randn | 1,000,000 | mean d=2.34e-04, std d=-8.22e-04 | PASS |
| forward_cloud | 1,000,000 | mean d=-9.86e-05, var rel d=1.27e-03 | PASS |
| randn | 1,000,000 | mean d=2.34e-04, std d=-8.22e-04 | PASS |
| forward_cloud | 1,000,000 | mean d=-9.86e-05, var rel d=1.27e-03 | PASS |
| randn | 1,000,000 | mean d=2.34e-04, std d=-8.22e-04 | PASS |
| forward_cloud | 1,000,000 | mean d=-9.86e-05, var rel d=1.27e-03 | PASS |

**36/36 checks passed.**

Element-wise checks compare the same deterministic inputs. Random generators
(randn, forward cloud) are compared by their first two moments because NumPy
and numja use different RNG algorithms.
