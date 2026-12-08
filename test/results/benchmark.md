# Benchmark: numja (Java, scalar) vs NumPy (vectorised)

- Generated: 2026-12-08T18:10:52+08:00
- Git commit: ae3958c
- Java: java version "21.0.9" 2025-10-21 LTS
- Python: 3.11.6 / NumPy 2.4.6
- CPU: Intel(R) Core(TM) i7-7700HQ CPU @ 2.80GHz (8 cores)
- Repetitions: 5 (median reported); inputs uniform [0, 1)

Speedup is NumPy median / numja median. **> 1 means numja is faster.**
Phase 1 is deliberately unoptimised scalar Java; these numbers are the
baseline that later phases (Vector API, GPU) must beat.

| Op | n | numja median (ms) | NumPy median (ms) | Speedup |
|---|---:|---:|---:|---:|
| add | 10,000 | 0.042 | 0.009 | 0.21x |
| add | 100,000 | 0.115 | 0.102 | 0.89x |
| add | 1,000,000 | 6.039 | 1.731 | 0.29x |
| add | 10,000,000 | 17.743 | 19.324 | 1.09x |
| add | 100,000,000 | 564.137 | 231.161 | 0.41x |
| mul | 10,000 | 0.008 | 0.005 | 0.62x |
| mul | 100,000 | 0.144 | 0.062 | 0.43x |
| mul | 1,000,000 | 5.516 | 1.388 | 0.25x |
| mul | 10,000,000 | 18.433 | 20.562 | 1.12x |
| mul | 100,000,000 | 222.876 | 293.493 | 1.32x |
| sqrt | 10,000 | 0.013 | 0.010 | 0.77x |
| sqrt | 100,000 | 0.662 | 0.090 | 0.14x |
| sqrt | 1,000,000 | 5.199 | 1.232 | 0.24x |
| sqrt | 10,000,000 | 15.127 | 18.577 | 1.23x |
| sqrt | 100,000,000 | 181.946 | 215.024 | 1.18x |
| exp | 10,000 | 0.072 | 0.059 | 0.82x |
| exp | 100,000 | 1.163 | 0.684 | 0.59x |
| exp | 1,000,000 | 11.692 | 6.648 | 0.57x |
| exp | 10,000,000 | 78.668 | 99.419 | 1.26x |
| exp | 100,000,000 | 1153.603 | 1140.096 | 0.99x |
| mean | 10,000 | 0.014 | 0.019 | 1.36x |
| mean | 100,000 | 0.137 | 0.033 | 0.24x |
| mean | 1,000,000 | 1.651 | 0.437 | 0.26x |
| mean | 10,000,000 | 15.949 | 6.176 | 0.39x |
| mean | 100,000,000 | 186.433 | 97.135 | 0.52x |
| var | 10,000 | 0.028 | 0.046 | 1.64x |
| var | 100,000 | 0.280 | 0.129 | 0.46x |
| var | 1,000,000 | 3.274 | 2.672 | 0.82x |
| var | 10,000,000 | 31.830 | 40.599 | 1.28x |
| var | 100,000,000 | 402.634 | 396.191 | 0.98x |

## Crossover (first tier where numja beats NumPy)

- **add**: n = 10,000,000
- **mul**: n = 10,000,000
- **sqrt**: n = 10,000,000
- **exp**: n = 10,000,000
- **mean**: not reached in measured tiers
- **var**: n = 10,000,000

Crossover is only considered at n >= 1e6 and speedup >= 1.05; smaller
tiers are dominated by call overhead and timer noise. Measurements are
single-machine and show run-to-run variance from JIT, GC and CPU frequency
scaling. The 1e6 tier is visibly affected by JVM allocation/GC behaviour,
so do not read a monotonic trend across tiers; benchmark.csv contains
min_ms as a less noise-sensitive view. Java and Python generate inputs
independently from the same uniform distribution; this compares asymptotic
behaviour, not identical work.
