# Heavy orthogonal experiment: Java scalar/vector x parallel modes vs NumPy

- Generated: 2026-12-10T13:30:01+08:00
- Git commit: 249bcb8
- Java: java version "25.0.1" 2025-10-21 LTS
- NumPy: 2.4.6
- CPU: Intel(R) Core(TM) i7-7700HQ CPU @ 2.80GHz (8 cores)
- Host load: 4.42 -> 8.80; governor powersave, freq 3399849
- wall = elapsed; cpu = process CPU (sums all threads for parallel modes).
- Modes: SERIAL; PLATFORM8 (8 platform threads, 64 chunks); VIRTUAL8 (virtual threads, 64 chunks).
- Vector = JDK Vector API (incubator); vector exp not run.

## mean

| Family | Variant | Mode | n | wall ms | cpu ms | wall/NumPy | cpu/NumPy | cpu/scalar-serial | max abs |
|---|---|---|---:|---:|---:|---:|---:|---:|---:|
| scalar | compensated | SERIAL | 1,000,000 | 2.05 | 2.01 | 0.25x | 0.26x | 1.00x | 0.00e+00 |
| scalar | compensated | PLATFORM8 | 1,000,000 | 1.63 | 3.00 | 0.32x | 0.17x | 0.67x | 3.33e-16 |
| scalar | compensated | VIRTUAL8 | 1,000,000 | 0.92 | 3.52 | 0.56x | 0.15x | 0.57x | 3.33e-16 |
| scalar | pairwise | SERIAL | 1,000,000 | 1.19 | 1.15 | 0.43x | 0.45x | 1.75x | 0.00e+00 |
| scalar | pairwise | PLATFORM8 | 1,000,000 | 0.86 | 2.81 | 0.60x | 0.18x | 0.71x | 3.33e-16 |
| scalar | pairwise | VIRTUAL8 | 1,000,000 | 0.77 | 3.13 | 0.66x | 0.17x | 0.64x | 3.33e-16 |
| scalar | blocked8 | SERIAL | 1,000,000 | 0.84 | 0.81 | 0.61x | 0.64x | 2.48x | 3.11e-15 |
| scalar | blocked8 | PLATFORM8 | 1,000,000 | 2.91 | 14.96 | 0.18x | 0.03x | 0.13x | 2.22e-16 |
| scalar | blocked8 | VIRTUAL8 | 1,000,000 | 3.35 | 18.54 | 0.15x | 0.03x | 0.11x | 2.22e-16 |
| vector | vector | SERIAL | 1,000,000 | 0.90 | 0.81 | 0.58x | 0.64x | 2.48x | 9.99e-16 |
| vector | vector | PLATFORM8 | 1,000,000 | 0.89 | 2.43 | 0.58x | 0.21x | 0.83x | 4.77e-15 |
| vector | vector | VIRTUAL8 | 1,000,000 | 0.85 | 3.02 | 0.61x | 0.17x | 0.67x | 4.77e-15 |
| numpy | numpy | NUM | 1,000,000 | 0.52 | 0.52 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | compensated | SERIAL | 10,000,000 | 18.63 | 18.53 | 0.34x | 0.34x | 1.00x | 0.00e+00 |
| scalar | compensated | PLATFORM8 | 10,000,000 | 4.56 | 25.35 | 1.39x | 0.25x | 0.73x | 1.11e-16 |
| scalar | compensated | VIRTUAL8 | 10,000,000 | 4.78 | 25.73 | 1.33x | 0.25x | 0.72x | 1.11e-16 |
| scalar | pairwise | SERIAL | 10,000,000 | 11.39 | 11.33 | 0.56x | 0.56x | 1.64x | 1.11e-16 |
| scalar | pairwise | PLATFORM8 | 10,000,000 | 4.23 | 21.24 | 1.50x | 0.30x | 0.87x | 1.11e-16 |
| scalar | pairwise | VIRTUAL8 | 10,000,000 | 5.32 | 20.81 | 1.19x | 0.30x | 0.89x | 1.11e-16 |
| scalar | blocked8 | SERIAL | 10,000,000 | 9.39 | 9.33 | 0.67x | 0.68x | 1.99x | 3.33e-15 |
| scalar | blocked8 | PLATFORM8 | 10,000,000 | 4.38 | 23.64 | 1.45x | 0.27x | 0.78x | 0.00e+00 |
| scalar | blocked8 | VIRTUAL8 | 10,000,000 | 4.13 | 23.86 | 1.53x | 0.27x | 0.78x | 0.00e+00 |
| vector | vector | SERIAL | 10,000,000 | 6.60 | 6.58 | 0.96x | 0.96x | 2.82x | 8.54e-14 |
| vector | vector | PLATFORM8 | 10,000,000 | 3.74 | 21.41 | 1.69x | 0.30x | 0.87x | 7.72e-14 |
| vector | vector | VIRTUAL8 | 10,000,000 | 3.89 | 21.94 | 1.63x | 0.29x | 0.84x | 7.72e-14 |
| numpy | numpy | NUM | 10,000,000 | 6.34 | 6.34 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | compensated | SERIAL | 100,000,000 | 179.69 | 179.66 | 0.33x | 0.33x | 1.00x | 0.00e+00 |
| scalar | compensated | PLATFORM8 | 100,000,000 | 40.41 | 258.01 | 1.49x | 0.23x | 0.70x | 0.00e+00 |
| scalar | compensated | VIRTUAL8 | 100,000,000 | 41.31 | 252.44 | 1.46x | 0.24x | 0.71x | 0.00e+00 |
| scalar | pairwise | SERIAL | 100,000,000 | 113.34 | 113.31 | 0.53x | 0.53x | 1.59x | 0.00e+00 |
| scalar | pairwise | PLATFORM8 | 100,000,000 | 39.40 | 241.15 | 1.53x | 0.25x | 0.75x | 0.00e+00 |
| scalar | pairwise | VIRTUAL8 | 100,000,000 | 38.53 | 242.21 | 1.56x | 0.25x | 0.74x | 0.00e+00 |
| scalar | blocked8 | SERIAL | 100,000,000 | 89.49 | 89.46 | 0.67x | 0.67x | 2.01x | 1.53e-14 |
| scalar | blocked8 | PLATFORM8 | 100,000,000 | 39.25 | 240.34 | 1.53x | 0.25x | 0.75x | 1.11e-16 |
| scalar | blocked8 | VIRTUAL8 | 100,000,000 | 38.92 | 240.34 | 1.54x | 0.25x | 0.75x | 1.11e-16 |
| vector | vector | SERIAL | 100,000,000 | 65.04 | 65.02 | 0.92x | 0.92x | 2.76x | 1.32e-13 |
| vector | vector | PLATFORM8 | 100,000,000 | 36.78 | 227.00 | 1.63x | 0.26x | 0.79x | 1.07e-13 |
| vector | vector | VIRTUAL8 | 100,000,000 | 36.31 | 221.76 | 1.66x | 0.27x | 0.81x | 1.07e-13 |
| numpy | numpy | NUM | 100,000,000 | 60.13 | 60.12 | 1.00x | 1.00x | - | 0.00e+00 |

## var

| Family | Variant | Mode | n | wall ms | cpu ms | wall/NumPy | cpu/NumPy | cpu/scalar-serial | max abs |
|---|---|---|---:|---:|---:|---:|---:|---:|---:|
| scalar | compensated | SERIAL | 1,000,000 | 4.03 | 3.98 | 0.89x | 0.90x | 1.00x | 0.00e+00 |
| scalar | compensated | PLATFORM8 | 1,000,000 | 2.28 | 6.22 | 1.57x | 0.58x | 0.64x | 2.78e-17 |
| scalar | compensated | VIRTUAL8 | 1,000,000 | 1.67 | 7.10 | 2.15x | 0.50x | 0.56x | 2.78e-17 |
| scalar | pairwise | SERIAL | 1,000,000 | 5.25 | 5.16 | 0.68x | 0.69x | 0.77x | 0.00e+00 |
| scalar | pairwise | PLATFORM8 | 1,000,000 | 3.48 | 13.54 | 1.03x | 0.26x | 0.29x | 2.78e-17 |
| scalar | pairwise | VIRTUAL8 | 1,000,000 | 1.38 | 5.25 | 2.60x | 0.68x | 0.76x | 2.78e-17 |
| scalar | pairwise_blocked8 | SERIAL | 1,000,000 | 2.65 | 2.57 | 1.35x | 1.39x | 1.55x | 4.58e-16 |
| scalar | pairwise_blocked8 | PLATFORM8 | 1,000,000 | 3.88 | 18.11 | 0.92x | 0.20x | 0.22x | 2.78e-17 |
| scalar | pairwise_blocked8 | VIRTUAL8 | 1,000,000 | 3.96 | 19.12 | 0.90x | 0.19x | 0.21x | 2.78e-17 |
| scalar | welford | SERIAL | 1,000,000 | 7.50 | 7.44 | 0.48x | 0.48x | 0.54x | 1.67e-15 |
| scalar | welford | PLATFORM8 | 1,000,000 | 1.32 | 7.34 | 2.70x | 0.49x | 0.54x | 6.94e-17 |
| scalar | welford | VIRTUAL8 | 1,000,000 | 1.98 | 8.11 | 1.80x | 0.44x | 0.49x | 6.94e-17 |
| vector | vector | SERIAL | 1,000,000 | 1.22 | 1.20 | 2.94x | 2.99x | 3.33x | 1.79e-15 |
| vector | vector | PLATFORM8 | 1,000,000 | 2.07 | 6.09 | 1.72x | 0.59x | 0.65x | 1.19e-15 |
| vector | vector | VIRTUAL8 | 1,000,000 | 1.26 | 5.55 | 2.85x | 0.65x | 0.72x | 1.19e-15 |
| numpy | numpy | NUM | 1,000,000 | 3.58 | 3.58 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | compensated | SERIAL | 10,000,000 | 38.73 | 38.65 | 0.89x | 0.90x | 1.00x | 0.00e+00 |
| scalar | compensated | PLATFORM8 | 10,000,000 | 8.48 | 54.16 | 4.08x | 0.64x | 0.71x | 1.39e-17 |
| scalar | compensated | VIRTUAL8 | 10,000,000 | 9.69 | 52.61 | 3.57x | 0.66x | 0.73x | 1.39e-17 |
| scalar | pairwise | SERIAL | 10,000,000 | 22.88 | 22.85 | 1.51x | 1.52x | 1.69x | 1.39e-17 |
| scalar | pairwise | PLATFORM8 | 10,000,000 | 8.77 | 45.84 | 3.95x | 0.76x | 0.84x | 1.39e-17 |
| scalar | pairwise | VIRTUAL8 | 10,000,000 | 8.69 | 48.67 | 3.99x | 0.71x | 0.79x | 1.39e-17 |
| scalar | pairwise_blocked8 | SERIAL | 10,000,000 | 19.42 | 19.39 | 1.78x | 1.79x | 1.99x | 9.71e-16 |
| scalar | pairwise_blocked8 | PLATFORM8 | 10,000,000 | 8.92 | 46.12 | 3.88x | 0.75x | 0.84x | 1.39e-17 |
| scalar | pairwise_blocked8 | VIRTUAL8 | 10,000,000 | 8.39 | 48.33 | 4.13x | 0.72x | 0.80x | 1.39e-17 |
| scalar | welford | SERIAL | 10,000,000 | 72.70 | 72.67 | 0.48x | 0.48x | 0.53x | 3.19e-15 |
| scalar | welford | PLATFORM8 | 10,000,000 | 11.13 | 69.90 | 3.11x | 0.50x | 0.55x | 1.25e-16 |
| scalar | welford | VIRTUAL8 | 10,000,000 | 11.17 | 69.91 | 3.10x | 0.50x | 0.55x | 1.25e-16 |
| vector | vector | SERIAL | 10,000,000 | 13.24 | 13.19 | 2.62x | 2.63x | 2.93x | 3.00e-15 |
| vector | vector | PLATFORM8 | 10,000,000 | 7.72 | 45.14 | 4.49x | 0.77x | 0.86x | 2.64e-15 |
| vector | vector | VIRTUAL8 | 10,000,000 | 8.51 | 44.93 | 4.07x | 0.77x | 0.86x | 2.64e-15 |
| numpy | numpy | NUM | 10,000,000 | 34.63 | 34.63 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | compensated | SERIAL | 100,000,000 | 362.87 | 362.80 | 0.95x | 0.95x | 1.00x | 0.00e+00 |
| scalar | compensated | PLATFORM8 | 100,000,000 | 85.88 | 533.57 | 4.01x | 0.65x | 0.68x | 0.00e+00 |
| scalar | compensated | VIRTUAL8 | 100,000,000 | 87.99 | 540.89 | 3.92x | 0.64x | 0.67x | 0.00e+00 |
| scalar | pairwise | SERIAL | 100,000,000 | 240.04 | 239.83 | 1.44x | 1.44x | 1.51x | 1.39e-17 |
| scalar | pairwise | PLATFORM8 | 100,000,000 | 79.61 | 491.81 | 4.33x | 0.70x | 0.74x | 0.00e+00 |
| scalar | pairwise | VIRTUAL8 | 100,000,000 | 78.46 | 484.76 | 4.39x | 0.71x | 0.75x | 0.00e+00 |
| scalar | pairwise_blocked8 | SERIAL | 100,000,000 | 189.79 | 189.75 | 1.82x | 1.82x | 1.91x | 1.68e-15 |
| scalar | pairwise_blocked8 | PLATFORM8 | 100,000,000 | 79.97 | 456.99 | 4.31x | 0.75x | 0.79x | 1.39e-17 |
| scalar | pairwise_blocked8 | VIRTUAL8 | 100,000,000 | 78.14 | 493.31 | 4.41x | 0.70x | 0.74x | 1.39e-17 |
| scalar | welford | SERIAL | 100,000,000 | 726.81 | 726.29 | 0.47x | 0.47x | 0.50x | 1.78e-14 |
| scalar | welford | PLATFORM8 | 100,000,000 | 109.54 | 702.88 | 3.15x | 0.49x | 0.52x | 3.05e-16 |
| scalar | welford | VIRTUAL8 | 100,000,000 | 107.56 | 697.03 | 3.20x | 0.49x | 0.52x | 3.05e-16 |
| vector | vector | SERIAL | 100,000,000 | 134.08 | 133.97 | 2.57x | 2.57x | 2.71x | 5.91e-15 |
| vector | vector | PLATFORM8 | 100,000,000 | 75.22 | 423.10 | 4.58x | 0.81x | 0.86x | 9.99e-16 |
| vector | vector | VIRTUAL8 | 100,000,000 | 76.69 | 446.97 | 4.49x | 0.77x | 0.81x | 9.99e-16 |
| numpy | numpy | NUM | 100,000,000 | 344.71 | 344.70 | 1.00x | 1.00x | - | 0.00e+00 |

## exp

| Family | Variant | Mode | n | wall ms | cpu ms | wall/NumPy | cpu/NumPy | cpu/scalar-serial | max abs |
|---|---|---|---:|---:|---:|---:|---:|---:|---:|
| scalar | kernel | SERIAL | 1,000,000 | 10.76 | 10.74 | 0.67x | 0.68x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 1,000,000 | 2.22 | 14.46 | 3.27x | 0.50x | 0.74x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 1,000,000 | 2.76 | 14.78 | 2.63x | 0.49x | 0.73x | 0.00e+00 |
| vector | vector | SERIAL | 1,000,000 | 9.58 | 9.55 | 0.76x | 0.76x | 1.12x | 0.00e+00 |
| vector | vector | PLATFORM8 | 1,000,000 | 4.79 | 15.14 | 1.52x | 0.48x | 0.71x | 0.00e+00 |
| vector | vector | VIRTUAL8 | 1,000,000 | 3.25 | 15.07 | 2.23x | 0.48x | 0.71x | 0.00e+00 |
| vector | ffm | SERIAL | 1,000,000 | 29.30 | 29.26 | 0.25x | 0.25x | 0.37x | 4.44e-16 |
| vector | ffm | PLATFORM8 | 1,000,000 | 4.55 | 26.99 | 1.60x | 0.27x | 0.40x | 4.44e-16 |
| vector | ffm | VIRTUAL8 | 1,000,000 | 4.70 | 26.32 | 1.54x | 0.28x | 0.41x | 4.44e-16 |
| numpy | numpy | NUM | 1,000,000 | 7.25 | 7.26 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | kernel | SERIAL | 10,000,000 | 106.18 | 106.13 | 0.93x | 0.93x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 10,000,000 | 21.51 | 138.07 | 4.61x | 0.72x | 0.77x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 10,000,000 | 22.44 | 137.82 | 4.42x | 0.72x | 0.77x | 0.00e+00 |
| vector | vector | SERIAL | 10,000,000 | 101.23 | 101.20 | 0.98x | 0.98x | 1.05x | 0.00e+00 |
| vector | vector | PLATFORM8 | 10,000,000 | 21.13 | 138.07 | 4.69x | 0.72x | 0.77x | 0.00e+00 |
| vector | vector | VIRTUAL8 | 10,000,000 | 22.22 | 138.07 | 4.47x | 0.72x | 0.77x | 0.00e+00 |
| vector | ffm | SERIAL | 10,000,000 | 198.84 | 198.80 | 0.50x | 0.50x | 0.53x | 4.44e-16 |
| vector | ffm | PLATFORM8 | 10,000,000 | 39.33 | 260.54 | 2.52x | 0.38x | 0.41x | 4.44e-16 |
| vector | ffm | VIRTUAL8 | 10,000,000 | 41.83 | 259.58 | 2.37x | 0.38x | 0.41x | 4.44e-16 |
| numpy | numpy | NUM | 10,000,000 | 99.20 | 99.20 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | kernel | SERIAL | 100,000,000 | 1044.70 | 1044.65 | 0.95x | 0.95x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 100,000,000 | 214.67 | 1368.29 | 4.61x | 0.72x | 0.76x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 100,000,000 | 214.24 | 1352.87 | 4.62x | 0.73x | 0.77x | 0.00e+00 |
| vector | vector | SERIAL | 100,000,000 | 1066.65 | 1066.49 | 0.93x | 0.93x | 0.98x | 0.00e+00 |
| vector | vector | PLATFORM8 | 100,000,000 | 212.15 | 1361.38 | 4.66x | 0.73x | 0.77x | 0.00e+00 |
| vector | vector | VIRTUAL8 | 100,000,000 | 216.24 | 1356.69 | 4.57x | 0.73x | 0.77x | 0.00e+00 |
| vector | ffm | SERIAL | 100,000,000 | 1987.10 | 1986.99 | 0.50x | 0.50x | 0.53x | 4.44e-16 |
| vector | ffm | PLATFORM8 | 100,000,000 | 391.51 | 2593.16 | 2.53x | 0.38x | 0.40x | 4.44e-16 |
| vector | ffm | VIRTUAL8 | 100,000,000 | 396.43 | 2592.47 | 2.50x | 0.38x | 0.40x | 4.44e-16 |
| numpy | numpy | NUM | 100,000,000 | 989.29 | 989.27 | 1.00x | 1.00x | - | 0.00e+00 |

## add

| Family | Variant | Mode | n | wall ms | cpu ms | wall/NumPy | cpu/NumPy | cpu/scalar-serial | max abs |
|---|---|---|---:|---:|---:|---:|---:|---:|---:|
| scalar | kernel | SERIAL | 1,000,000 | 2.23 | 2.18 | 0.55x | 0.56x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 1,000,000 | 1.79 | 7.19 | 0.69x | 0.17x | 0.30x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 1,000,000 | 2.30 | 7.98 | 0.54x | 0.15x | 0.27x | 0.00e+00 |
| vector | vector | SERIAL | 1,000,000 | 4.26 | 4.24 | 0.29x | 0.29x | 0.51x | 0.00e+00 |
| vector | vector | PLATFORM8 | 1,000,000 | 1.82 | 6.71 | 0.67x | 0.18x | 0.32x | 0.00e+00 |
| vector | vector | VIRTUAL8 | 1,000,000 | 2.06 | 8.33 | 0.60x | 0.15x | 0.26x | 0.00e+00 |
| numpy | numpy | NUM | 1,000,000 | 1.23 | 1.23 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | kernel | SERIAL | 10,000,000 | 18.35 | 18.32 | 1.13x | 1.13x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 10,000,000 | 15.34 | 76.63 | 1.35x | 0.27x | 0.24x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 10,000,000 | 15.25 | 70.33 | 1.36x | 0.30x | 0.26x | 0.00e+00 |
| vector | vector | SERIAL | 10,000,000 | 19.62 | 19.52 | 1.06x | 1.06x | 0.94x | 0.00e+00 |
| vector | vector | PLATFORM8 | 10,000,000 | 15.17 | 79.92 | 1.37x | 0.26x | 0.23x | 0.00e+00 |
| vector | vector | VIRTUAL8 | 10,000,000 | 15.58 | 81.36 | 1.33x | 0.26x | 0.23x | 0.00e+00 |
| numpy | numpy | NUM | 10,000,000 | 20.75 | 20.76 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | kernel | SERIAL | 100,000,000 | 174.72 | 174.55 | 1.20x | 1.20x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 100,000,000 | 140.15 | 733.19 | 1.49x | 0.29x | 0.24x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 100,000,000 | 143.65 | 752.22 | 1.46x | 0.28x | 0.23x | 0.00e+00 |
| vector | vector | SERIAL | 100,000,000 | 181.63 | 181.58 | 1.15x | 1.15x | 0.96x | 0.00e+00 |
| vector | vector | PLATFORM8 | 100,000,000 | 145.93 | 804.66 | 1.43x | 0.26x | 0.22x | 0.00e+00 |
| vector | vector | VIRTUAL8 | 100,000,000 | 143.99 | 774.95 | 1.45x | 0.27x | 0.23x | 0.00e+00 |
| numpy | numpy | NUM | 100,000,000 | 209.25 | 209.25 | 1.00x | 1.00x | - | 0.00e+00 |

## mul

| Family | Variant | Mode | n | wall ms | cpu ms | wall/NumPy | cpu/NumPy | cpu/scalar-serial | max abs |
|---|---|---|---:|---:|---:|---:|---:|---:|---:|
| scalar | kernel | SERIAL | 1,000,000 | 4.25 | 4.22 | 0.39x | 0.40x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 1,000,000 | 2.02 | 7.77 | 0.83x | 0.22x | 0.54x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 1,000,000 | 1.56 | 7.11 | 1.07x | 0.24x | 0.59x | 0.00e+00 |
| vector | vector | SERIAL | 1,000,000 | 4.04 | 3.99 | 0.42x | 0.42x | 1.06x | 0.00e+00 |
| vector | vector | PLATFORM8 | 1,000,000 | 1.84 | 7.84 | 0.91x | 0.21x | 0.54x | 0.00e+00 |
| vector | vector | VIRTUAL8 | 1,000,000 | 2.08 | 8.17 | 0.80x | 0.21x | 0.52x | 0.00e+00 |
| numpy | numpy | NUM | 1,000,000 | 1.68 | 1.68 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | kernel | SERIAL | 10,000,000 | 17.97 | 17.91 | 1.16x | 1.16x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 10,000,000 | 15.10 | 73.23 | 1.38x | 0.28x | 0.24x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 10,000,000 | 15.59 | 73.44 | 1.33x | 0.28x | 0.24x | 0.00e+00 |
| vector | vector | SERIAL | 10,000,000 | 20.68 | 20.64 | 1.01x | 1.01x | 0.87x | 0.00e+00 |
| vector | vector | PLATFORM8 | 10,000,000 | 15.72 | 78.04 | 1.32x | 0.27x | 0.23x | 0.00e+00 |
| vector | vector | VIRTUAL8 | 10,000,000 | 15.50 | 81.30 | 1.34x | 0.26x | 0.22x | 0.00e+00 |
| numpy | numpy | NUM | 10,000,000 | 20.79 | 20.80 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | kernel | SERIAL | 100,000,000 | 176.61 | 176.42 | 1.19x | 1.19x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 100,000,000 | 140.13 | 754.60 | 1.50x | 0.28x | 0.23x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 100,000,000 | 137.85 | 753.92 | 1.53x | 0.28x | 0.23x | 0.00e+00 |
| vector | vector | SERIAL | 100,000,000 | 182.40 | 182.38 | 1.15x | 1.15x | 0.97x | 0.00e+00 |
| vector | vector | PLATFORM8 | 100,000,000 | 147.60 | 754.30 | 1.43x | 0.28x | 0.23x | 0.00e+00 |
| vector | vector | VIRTUAL8 | 100,000,000 | 142.26 | 806.01 | 1.48x | 0.26x | 0.22x | 0.00e+00 |
| numpy | numpy | NUM | 100,000,000 | 210.54 | 210.54 | 1.00x | 1.00x | - | 0.00e+00 |

## sqrt

| Family | Variant | Mode | n | wall ms | cpu ms | wall/NumPy | cpu/NumPy | cpu/scalar-serial | max abs |
|---|---|---|---:|---:|---:|---:|---:|---:|---:|
| scalar | kernel | SERIAL | 1,000,000 | 2.06 | 2.01 | 0.82x | 0.84x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 1,000,000 | 1.54 | 4.49 | 1.10x | 0.38x | 0.45x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 1,000,000 | 1.43 | 7.50 | 1.18x | 0.23x | 0.27x | 0.00e+00 |
| vector | vector | SERIAL | 1,000,000 | 3.38 | 3.35 | 0.50x | 0.50x | 0.60x | 0.00e+00 |
| vector | vector | PLATFORM8 | 1,000,000 | 1.83 | 5.33 | 0.92x | 0.32x | 0.38x | 0.00e+00 |
| vector | vector | VIRTUAL8 | 1,000,000 | 1.16 | 6.20 | 1.45x | 0.27x | 0.32x | 0.00e+00 |
| numpy | numpy | NUM | 1,000,000 | 1.69 | 1.69 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | kernel | SERIAL | 10,000,000 | 13.61 | 13.55 | 1.26x | 1.27x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 10,000,000 | 11.10 | 57.44 | 1.55x | 0.30x | 0.24x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 10,000,000 | 10.69 | 62.15 | 1.61x | 0.28x | 0.22x | 0.00e+00 |
| vector | vector | SERIAL | 10,000,000 | 15.73 | 15.70 | 1.09x | 1.10x | 0.86x | 0.00e+00 |
| vector | vector | PLATFORM8 | 10,000,000 | 11.82 | 61.83 | 1.45x | 0.28x | 0.22x | 0.00e+00 |
| vector | vector | VIRTUAL8 | 10,000,000 | 11.85 | 60.01 | 1.45x | 0.29x | 0.23x | 0.00e+00 |
| numpy | numpy | NUM | 10,000,000 | 17.17 | 17.19 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | kernel | SERIAL | 100,000,000 | 136.22 | 135.99 | 1.31x | 1.31x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 100,000,000 | 103.82 | 525.76 | 1.72x | 0.34x | 0.26x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 100,000,000 | 104.72 | 535.42 | 1.71x | 0.33x | 0.25x | 0.00e+00 |
| vector | vector | SERIAL | 100,000,000 | 141.95 | 141.86 | 1.26x | 1.26x | 0.96x | 0.00e+00 |
| vector | vector | PLATFORM8 | 100,000,000 | 108.49 | 605.65 | 1.65x | 0.30x | 0.22x | 0.00e+00 |
| vector | vector | VIRTUAL8 | 100,000,000 | 108.61 | 588.16 | 1.65x | 0.30x | 0.23x | 0.00e+00 |
| numpy | numpy | NUM | 100,000,000 | 178.78 | 178.78 | 1.00x | 1.00x | - | 0.00e+00 |

## Caveats

- Host load is recorded; wall medians are unreliable on a shared host.
- CPU time is process CPU: parallel modes sum all threads, so it measures total work, not per-core speedup.
- NumPy is single-threaded; parallel wall comparisons are not like-for-like.
- Vector API is incubating; compile/run with --add-modules jdk.incubator.vector.
