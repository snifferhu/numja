# Heavy orthogonal experiment: Java scalar/vector x parallel modes vs NumPy

- Generated: 2026-12-10T09:39:59+08:00
- Git commit: be2c444
- Java: java version "25.0.1" 2025-10-21 LTS
- NumPy: 2.4.6
- CPU: Intel(R) Core(TM) i7-7700HQ CPU @ 2.80GHz (8 cores)
- Host load: 3.13 -> 9.95; governor powersave, freq 3429024
- wall = elapsed; cpu = process CPU (sums all threads for parallel modes).
- Modes: SERIAL; PLATFORM8 (8 platform threads, 64 chunks); VIRTUAL8 (virtual threads, 64 chunks).
- Vector = JDK Vector API (incubator); vector exp not run.

## mean

| Family | Variant | Mode | n | wall ms | cpu ms | wall/NumPy | cpu/NumPy | cpu/scalar-serial | max abs |
|---|---|---|---:|---:|---:|---:|---:|---:|---:|
| scalar | compensated | SERIAL | 1,000,000 | 1.83 | 1.77 | 0.38x | 0.39x | 1.00x | 0.00e+00 |
| scalar | compensated | PLATFORM8 | 1,000,000 | 0.85 | 2.90 | 0.82x | 0.24x | 0.61x | 3.33e-16 |
| scalar | compensated | VIRTUAL8 | 1,000,000 | 0.87 | 3.26 | 0.81x | 0.21x | 0.54x | 3.33e-16 |
| scalar | pairwise | SERIAL | 1,000,000 | 1.04 | 1.02 | 0.67x | 0.68x | 1.73x | 0.00e+00 |
| scalar | pairwise | PLATFORM8 | 1,000,000 | 2.08 | 2.03 | 0.34x | 0.34x | 0.87x | 3.33e-16 |
| scalar | pairwise | VIRTUAL8 | 1,000,000 | 0.80 | 3.11 | 0.88x | 0.22x | 0.57x | 3.33e-16 |
| scalar | blocked8 | SERIAL | 1,000,000 | 1.42 | 1.37 | 0.49x | 0.51x | 1.29x | 3.11e-15 |
| scalar | blocked8 | PLATFORM8 | 1,000,000 | 3.98 | 10.85 | 0.18x | 0.06x | 0.16x | 2.22e-16 |
| scalar | blocked8 | VIRTUAL8 | 1,000,000 | 3.92 | 16.73 | 0.18x | 0.04x | 0.11x | 2.22e-16 |
| vector | vector | SERIAL | 1,000,000 | 0.95 | 0.87 | 0.73x | 0.80x | 2.04x | 9.99e-16 |
| vector | vector | PLATFORM8 | 1,000,000 | 1.19 | 1.94 | 0.59x | 0.36x | 0.91x | 4.77e-15 |
| vector | vector | VIRTUAL8 | 1,000,000 | 2.11 | 3.97 | 0.33x | 0.17x | 0.45x | 4.77e-15 |
| numpy | numpy | NUM | 1,000,000 | 0.70 | 0.69 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | compensated | SERIAL | 10,000,000 | 18.04 | 18.01 | 0.33x | 0.33x | 1.00x | 0.00e+00 |
| scalar | compensated | PLATFORM8 | 10,000,000 | 10.73 | 27.05 | 0.56x | 0.22x | 0.67x | 1.11e-16 |
| scalar | compensated | VIRTUAL8 | 10,000,000 | 4.34 | 23.90 | 1.38x | 0.25x | 0.75x | 1.11e-16 |
| scalar | pairwise | SERIAL | 10,000,000 | 10.93 | 10.90 | 0.55x | 0.55x | 1.65x | 1.11e-16 |
| scalar | pairwise | PLATFORM8 | 10,000,000 | 6.58 | 17.71 | 0.91x | 0.34x | 1.02x | 1.11e-16 |
| scalar | pairwise | VIRTUAL8 | 10,000,000 | 4.79 | 23.40 | 1.25x | 0.26x | 0.77x | 1.11e-16 |
| scalar | blocked8 | SERIAL | 10,000,000 | 9.18 | 9.14 | 0.65x | 0.65x | 1.97x | 3.33e-15 |
| scalar | blocked8 | PLATFORM8 | 10,000,000 | 5.89 | 21.19 | 1.02x | 0.28x | 0.85x | 0.00e+00 |
| scalar | blocked8 | VIRTUAL8 | 10,000,000 | 4.46 | 24.73 | 1.34x | 0.24x | 0.73x | 0.00e+00 |
| vector | vector | SERIAL | 10,000,000 | 7.01 | 6.99 | 0.85x | 0.86x | 2.58x | 8.54e-14 |
| vector | vector | PLATFORM8 | 10,000,000 | 3.46 | 20.08 | 1.73x | 0.30x | 0.90x | 7.72e-14 |
| vector | vector | VIRTUAL8 | 10,000,000 | 5.83 | 17.56 | 1.03x | 0.34x | 1.03x | 7.72e-14 |
| numpy | numpy | NUM | 10,000,000 | 5.97 | 5.98 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | compensated | SERIAL | 100,000,000 | 178.59 | 178.56 | 0.46x | 0.45x | 1.00x | 0.00e+00 |
| scalar | compensated | PLATFORM8 | 100,000,000 | 62.56 | 239.75 | 1.31x | 0.33x | 0.74x | 0.00e+00 |
| scalar | compensated | VIRTUAL8 | 100,000,000 | 46.10 | 251.05 | 1.78x | 0.32x | 0.71x | 0.00e+00 |
| scalar | pairwise | SERIAL | 100,000,000 | 110.37 | 110.31 | 0.74x | 0.72x | 1.62x | 0.00e+00 |
| scalar | pairwise | PLATFORM8 | 100,000,000 | 45.07 | 225.18 | 1.82x | 0.35x | 0.79x | 0.00e+00 |
| scalar | pairwise | VIRTUAL8 | 100,000,000 | 40.31 | 224.68 | 2.04x | 0.35x | 0.79x | 0.00e+00 |
| scalar | blocked8 | SERIAL | 100,000,000 | 84.50 | 84.46 | 0.97x | 0.94x | 2.11x | 1.53e-14 |
| scalar | blocked8 | PLATFORM8 | 100,000,000 | 44.93 | 221.32 | 1.83x | 0.36x | 0.81x | 1.11e-16 |
| scalar | blocked8 | VIRTUAL8 | 100,000,000 | 43.03 | 229.09 | 1.91x | 0.35x | 0.78x | 1.11e-16 |
| vector | vector | SERIAL | 100,000,000 | 67.54 | 67.51 | 1.22x | 1.18x | 2.65x | 1.32e-13 |
| vector | vector | PLATFORM8 | 100,000,000 | 37.25 | 199.78 | 2.21x | 0.40x | 0.89x | 1.07e-13 |
| vector | vector | VIRTUAL8 | 100,000,000 | 41.40 | 206.93 | 1.99x | 0.39x | 0.86x | 1.07e-13 |
| numpy | numpy | NUM | 100,000,000 | 82.21 | 79.71 | 1.00x | 1.00x | - | 0.00e+00 |

## var

| Family | Variant | Mode | n | wall ms | cpu ms | wall/NumPy | cpu/NumPy | cpu/scalar-serial | max abs |
|---|---|---|---:|---:|---:|---:|---:|---:|---:|
| scalar | compensated | SERIAL | 1,000,000 | 3.61 | 3.58 | 1.06x | 1.07x | 1.00x | 0.00e+00 |
| scalar | compensated | PLATFORM8 | 1,000,000 | 2.23 | 5.83 | 1.71x | 0.66x | 0.61x | 2.78e-17 |
| scalar | compensated | VIRTUAL8 | 1,000,000 | 2.33 | 7.10 | 1.64x | 0.54x | 0.50x | 2.78e-17 |
| scalar | pairwise | SERIAL | 1,000,000 | 2.97 | 2.94 | 1.29x | 1.30x | 1.22x | 0.00e+00 |
| scalar | pairwise | PLATFORM8 | 1,000,000 | 3.80 | 11.62 | 1.01x | 0.33x | 0.31x | 2.78e-17 |
| scalar | pairwise | VIRTUAL8 | 1,000,000 | 1.65 | 6.46 | 2.32x | 0.59x | 0.55x | 2.78e-17 |
| scalar | welford | SERIAL | 1,000,000 | 7.37 | 7.28 | 0.52x | 0.53x | 0.49x | 1.67e-15 |
| scalar | welford | PLATFORM8 | 1,000,000 | 2.16 | 7.71 | 1.77x | 0.50x | 0.46x | 6.94e-17 |
| scalar | welford | VIRTUAL8 | 1,000,000 | 1.67 | 8.07 | 2.29x | 0.47x | 0.44x | 6.94e-17 |
| vector | vector | SERIAL | 1,000,000 | 2.14 | 2.08 | 1.79x | 1.84x | 1.72x | 1.79e-15 |
| vector | vector | PLATFORM8 | 1,000,000 | 3.58 | 4.52 | 1.07x | 0.85x | 0.79x | 1.19e-15 |
| vector | vector | VIRTUAL8 | 1,000,000 | 2.07 | 5.23 | 1.85x | 0.73x | 0.68x | 1.19e-15 |
| numpy | numpy | NUM | 1,000,000 | 3.82 | 3.82 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | compensated | SERIAL | 10,000,000 | 36.33 | 36.29 | 0.99x | 1.00x | 1.00x | 0.00e+00 |
| scalar | compensated | PLATFORM8 | 10,000,000 | 12.48 | 50.12 | 2.90x | 0.72x | 0.72x | 1.39e-17 |
| scalar | compensated | VIRTUAL8 | 10,000,000 | 12.95 | 51.26 | 2.79x | 0.71x | 0.71x | 1.39e-17 |
| scalar | pairwise | SERIAL | 10,000,000 | 22.52 | 22.48 | 1.60x | 1.61x | 1.61x | 1.39e-17 |
| scalar | pairwise | PLATFORM8 | 10,000,000 | 14.28 | 43.99 | 2.53x | 0.82x | 0.82x | 1.39e-17 |
| scalar | pairwise | VIRTUAL8 | 10,000,000 | 8.98 | 39.52 | 4.02x | 0.91x | 0.92x | 1.39e-17 |
| scalar | welford | SERIAL | 10,000,000 | 72.87 | 72.83 | 0.50x | 0.50x | 0.50x | 3.19e-15 |
| scalar | welford | PLATFORM8 | 10,000,000 | 21.51 | 72.85 | 1.68x | 0.50x | 0.50x | 1.25e-16 |
| scalar | welford | VIRTUAL8 | 10,000,000 | 13.99 | 71.12 | 2.58x | 0.51x | 0.51x | 1.25e-16 |
| vector | vector | SERIAL | 10,000,000 | 15.34 | 15.31 | 2.36x | 2.36x | 2.37x | 3.00e-15 |
| vector | vector | PLATFORM8 | 10,000,000 | 8.29 | 40.07 | 4.36x | 0.90x | 0.91x | 2.64e-15 |
| vector | vector | VIRTUAL8 | 10,000,000 | 10.26 | 39.06 | 3.52x | 0.93x | 0.93x | 2.64e-15 |
| numpy | numpy | NUM | 10,000,000 | 36.14 | 36.15 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | compensated | SERIAL | 100,000,000 | 350.10 | 350.04 | 1.25x | 1.25x | 1.00x | 0.00e+00 |
| scalar | compensated | PLATFORM8 | 100,000,000 | 105.04 | 523.52 | 4.16x | 0.83x | 0.67x | 0.00e+00 |
| scalar | compensated | VIRTUAL8 | 100,000,000 | 111.74 | 525.46 | 3.91x | 0.83x | 0.67x | 0.00e+00 |
| scalar | pairwise | SERIAL | 100,000,000 | 246.52 | 246.49 | 1.77x | 1.77x | 1.42x | 1.39e-17 |
| scalar | pairwise | PLATFORM8 | 100,000,000 | 103.59 | 429.25 | 4.22x | 1.02x | 0.82x | 0.00e+00 |
| scalar | pairwise | VIRTUAL8 | 100,000,000 | 100.57 | 449.27 | 4.34x | 0.97x | 0.78x | 0.00e+00 |
| scalar | welford | SERIAL | 100,000,000 | 732.32 | 730.14 | 0.60x | 0.60x | 0.48x | 1.78e-14 |
| scalar | welford | PLATFORM8 | 100,000,000 | 142.89 | 709.05 | 3.06x | 0.62x | 0.49x | 3.05e-16 |
| scalar | welford | VIRTUAL8 | 100,000,000 | 151.81 | 708.79 | 2.88x | 0.62x | 0.49x | 3.05e-16 |
| vector | vector | SERIAL | 100,000,000 | 138.80 | 138.77 | 3.15x | 3.15x | 2.52x | 5.91e-15 |
| vector | vector | PLATFORM8 | 100,000,000 | 74.20 | 441.67 | 5.89x | 0.99x | 0.79x | 9.99e-16 |
| vector | vector | VIRTUAL8 | 100,000,000 | 109.07 | 298.27 | 4.01x | 1.46x | 1.17x | 9.99e-16 |
| numpy | numpy | NUM | 100,000,000 | 436.98 | 436.91 | 1.00x | 1.00x | - | 0.00e+00 |

## exp

| Family | Variant | Mode | n | wall ms | cpu ms | wall/NumPy | cpu/NumPy | cpu/scalar-serial | max abs |
|---|---|---|---:|---:|---:|---:|---:|---:|---:|
| scalar | kernel | SERIAL | 1,000,000 | 9.64 | 9.59 | 1.55x | 1.56x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 1,000,000 | 2.94 | 14.10 | 5.09x | 1.06x | 0.68x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 1,000,000 | 2.31 | 14.60 | 6.47x | 1.02x | 0.66x | 0.00e+00 |
| numpy | numpy | NUM | 1,000,000 | 14.96 | 14.96 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | kernel | SERIAL | 10,000,000 | 112.96 | 112.86 | 1.34x | 1.31x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 10,000,000 | 30.26 | 140.21 | 5.01x | 1.05x | 0.80x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 10,000,000 | 25.40 | 140.28 | 5.97x | 1.05x | 0.80x | 0.00e+00 |
| numpy | numpy | NUM | 10,000,000 | 151.71 | 147.36 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | kernel | SERIAL | 100,000,000 | 1366.94 | 1366.82 | 0.83x | 0.83x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 100,000,000 | 274.76 | 1381.76 | 4.11x | 0.82x | 0.99x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 100,000,000 | 302.18 | 1396.93 | 3.74x | 0.81x | 0.98x | 0.00e+00 |
| numpy | numpy | NUM | 100,000,000 | 1128.86 | 1128.43 | 1.00x | 1.00x | - | 0.00e+00 |

## add

| Family | Variant | Mode | n | wall ms | cpu ms | wall/NumPy | cpu/NumPy | cpu/scalar-serial | max abs |
|---|---|---|---:|---:|---:|---:|---:|---:|---:|
| scalar | kernel | SERIAL | 1,000,000 | 1.88 | 1.83 | 1.04x | 1.07x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 1,000,000 | 1.89 | 5.19 | 1.04x | 0.38x | 0.35x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 1,000,000 | 1.84 | 11.05 | 1.07x | 0.18x | 0.17x | 0.00e+00 |
| vector | vector | SERIAL | 1,000,000 | 4.68 | 4.63 | 0.42x | 0.42x | 0.40x | 0.00e+00 |
| vector | vector | PLATFORM8 | 1,000,000 | 1.69 | 4.70 | 1.16x | 0.42x | 0.39x | 0.00e+00 |
| vector | vector | VIRTUAL8 | 1,000,000 | 2.72 | 6.65 | 0.72x | 0.30x | 0.27x | 0.00e+00 |
| numpy | numpy | NUM | 1,000,000 | 1.96 | 1.96 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | kernel | SERIAL | 10,000,000 | 17.26 | 17.23 | 1.39x | 1.39x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 10,000,000 | 16.08 | 67.39 | 1.49x | 0.36x | 0.26x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 10,000,000 | 15.66 | 68.82 | 1.53x | 0.35x | 0.25x | 0.00e+00 |
| vector | vector | SERIAL | 10,000,000 | 19.27 | 19.24 | 1.24x | 1.25x | 0.90x | 0.00e+00 |
| vector | vector | PLATFORM8 | 10,000,000 | 18.00 | 63.30 | 1.33x | 0.38x | 0.27x | 0.00e+00 |
| vector | vector | VIRTUAL8 | 10,000,000 | 17.58 | 63.65 | 1.36x | 0.38x | 0.27x | 0.00e+00 |
| numpy | numpy | NUM | 10,000,000 | 23.98 | 23.98 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | kernel | SERIAL | 100,000,000 | 179.28 | 179.26 | 1.06x | 1.06x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 100,000,000 | 141.09 | 583.18 | 1.35x | 0.33x | 0.31x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 100,000,000 | 154.07 | 591.81 | 1.24x | 0.32x | 0.30x | 0.00e+00 |
| vector | vector | SERIAL | 100,000,000 | 237.97 | 237.84 | 0.80x | 0.80x | 0.75x | 0.00e+00 |
| vector | vector | PLATFORM8 | 100,000,000 | 149.95 | 792.01 | 1.27x | 0.24x | 0.23x | 0.00e+00 |
| vector | vector | VIRTUAL8 | 100,000,000 | 149.01 | 681.98 | 1.28x | 0.28x | 0.26x | 0.00e+00 |
| numpy | numpy | NUM | 100,000,000 | 190.31 | 190.32 | 1.00x | 1.00x | - | 0.00e+00 |

## mul

| Family | Variant | Mode | n | wall ms | cpu ms | wall/NumPy | cpu/NumPy | cpu/scalar-serial | max abs |
|---|---|---|---:|---:|---:|---:|---:|---:|---:|
| scalar | kernel | SERIAL | 1,000,000 | 1.86 | 1.80 | 0.77x | 0.80x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 1,000,000 | 1.97 | 5.85 | 0.73x | 0.25x | 0.31x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 1,000,000 | 2.43 | 8.39 | 0.59x | 0.17x | 0.21x | 0.00e+00 |
| vector | vector | SERIAL | 1,000,000 | 3.86 | 3.82 | 0.37x | 0.38x | 0.47x | 0.00e+00 |
| vector | vector | PLATFORM8 | 1,000,000 | 2.42 | 4.96 | 0.59x | 0.29x | 0.36x | 0.00e+00 |
| vector | vector | VIRTUAL8 | 1,000,000 | 1.69 | 8.16 | 0.85x | 0.18x | 0.22x | 0.00e+00 |
| numpy | numpy | NUM | 1,000,000 | 1.44 | 1.44 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | kernel | SERIAL | 10,000,000 | 16.97 | 16.94 | 1.34x | 1.34x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 10,000,000 | 16.34 | 64.79 | 1.39x | 0.35x | 0.26x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 10,000,000 | 14.99 | 72.31 | 1.51x | 0.31x | 0.23x | 0.00e+00 |
| vector | vector | SERIAL | 10,000,000 | 22.69 | 22.66 | 1.00x | 1.00x | 0.75x | 0.00e+00 |
| vector | vector | PLATFORM8 | 10,000,000 | 17.66 | 64.78 | 1.28x | 0.35x | 0.26x | 0.00e+00 |
| vector | vector | VIRTUAL8 | 10,000,000 | 16.82 | 60.22 | 1.35x | 0.38x | 0.28x | 0.00e+00 |
| numpy | numpy | NUM | 10,000,000 | 22.68 | 22.68 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | kernel | SERIAL | 100,000,000 | 196.53 | 196.48 | 1.06x | 1.06x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 100,000,000 | 147.51 | 677.88 | 1.41x | 0.31x | 0.29x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 100,000,000 | 148.25 | 635.65 | 1.40x | 0.33x | 0.31x | 0.00e+00 |
| vector | vector | SERIAL | 100,000,000 | 210.20 | 209.76 | 0.99x | 0.99x | 0.94x | 0.00e+00 |
| vector | vector | PLATFORM8 | 100,000,000 | 156.60 | 680.49 | 1.33x | 0.30x | 0.29x | 0.00e+00 |
| vector | vector | VIRTUAL8 | 100,000,000 | 153.07 | 686.04 | 1.36x | 0.30x | 0.29x | 0.00e+00 |
| numpy | numpy | NUM | 100,000,000 | 207.59 | 207.53 | 1.00x | 1.00x | - | 0.00e+00 |

## sqrt

| Family | Variant | Mode | n | wall ms | cpu ms | wall/NumPy | cpu/NumPy | cpu/scalar-serial | max abs |
|---|---|---|---:|---:|---:|---:|---:|---:|---:|
| scalar | kernel | SERIAL | 1,000,000 | 2.11 | 2.09 | 0.77x | 0.78x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 1,000,000 | 1.31 | 4.15 | 1.23x | 0.39x | 0.50x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 1,000,000 | 1.13 | 5.64 | 1.43x | 0.29x | 0.37x | 0.00e+00 |
| vector | vector | SERIAL | 1,000,000 | 3.80 | 3.75 | 0.43x | 0.43x | 0.56x | 0.00e+00 |
| vector | vector | PLATFORM8 | 1,000,000 | 3.52 | 3.49 | 0.46x | 0.46x | 0.60x | 0.00e+00 |
| vector | vector | VIRTUAL8 | 1,000,000 | 2.52 | 5.34 | 0.64x | 0.30x | 0.39x | 0.00e+00 |
| numpy | numpy | NUM | 1,000,000 | 1.62 | 1.62 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | kernel | SERIAL | 10,000,000 | 14.51 | 14.48 | 1.26x | 1.25x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 10,000,000 | 11.96 | 53.72 | 1.52x | 0.34x | 0.27x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 10,000,000 | 10.44 | 44.26 | 1.75x | 0.41x | 0.33x | 0.00e+00 |
| vector | vector | SERIAL | 10,000,000 | 14.70 | 14.67 | 1.24x | 1.23x | 0.99x | 0.00e+00 |
| vector | vector | PLATFORM8 | 10,000,000 | 14.43 | 52.30 | 1.26x | 0.35x | 0.28x | 0.00e+00 |
| vector | vector | VIRTUAL8 | 10,000,000 | 15.30 | 37.34 | 1.19x | 0.48x | 0.39x | 0.00e+00 |
| numpy | numpy | NUM | 10,000,000 | 18.22 | 18.07 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | kernel | SERIAL | 100,000,000 | 156.16 | 156.14 | 1.13x | 1.13x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 100,000,000 | 109.67 | 480.99 | 1.61x | 0.37x | 0.32x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 100,000,000 | 116.26 | 446.72 | 1.52x | 0.40x | 0.35x | 0.00e+00 |
| vector | vector | SERIAL | 100,000,000 | 169.64 | 169.59 | 1.04x | 1.04x | 0.92x | 0.00e+00 |
| vector | vector | PLATFORM8 | 100,000,000 | 107.20 | 580.11 | 1.65x | 0.30x | 0.27x | 0.00e+00 |
| vector | vector | VIRTUAL8 | 100,000,000 | 112.07 | 393.42 | 1.58x | 0.45x | 0.40x | 0.00e+00 |
| numpy | numpy | NUM | 100,000,000 | 176.62 | 176.56 | 1.00x | 1.00x | - | 0.00e+00 |

## Caveats

- Host load is recorded; wall medians are unreliable on a shared host.
- CPU time is process CPU: parallel modes sum all threads, so it measures total work, not per-core speedup.
- NumPy is single-threaded; parallel wall comparisons are not like-for-like.
- Vector API is incubating; compile/run with --add-modules jdk.incubator.vector.
