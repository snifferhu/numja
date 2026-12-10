# Heavy orthogonal experiment: Java scalar/vector x parallel modes vs NumPy

- Generated: 2026-12-10T18:11:47+08:00
- Git commit: 7ce989a
- Java: java version "25.0.1" 2025-10-21 LTS
- NumPy: 2.4.6
- CPU: Intel(R) Core(TM) i7-7700HQ CPU @ 2.80GHz (8 cores)
- Host load: 7.43 -> 8.19; governor powersave, freq 3299985
- wall = elapsed; cpu = process CPU (sums all threads for parallel modes).
- Modes: SERIAL; PLATFORM8 (8 platform threads, 64 chunks); VIRTUAL8 (virtual threads, 64 chunks).
- Vector = JDK Vector API (incubator); vector exp not run.

## mean

| Family | Variant | Mode | n | wall ms | cpu ms | wall/NumPy | cpu/NumPy | cpu/scalar-serial | max abs |
|---|---|---|---:|---:|---:|---:|---:|---:|---:|
| scalar | compensated | SERIAL | 1,000,000 | 1.86 | 1.80 | 0.36x | 0.37x | 1.00x | 0.00e+00 |
| scalar | compensated | PLATFORM8 | 1,000,000 | 1.73 | 2.92 | 0.39x | 0.23x | 0.62x | 3.33e-16 |
| scalar | compensated | VIRTUAL8 | 1,000,000 | 1.38 | 3.02 | 0.49x | 0.22x | 0.60x | 3.33e-16 |
| scalar | pairwise | SERIAL | 1,000,000 | 1.06 | 1.04 | 0.63x | 0.65x | 1.73x | 0.00e+00 |
| scalar | pairwise | PLATFORM8 | 1,000,000 | 1.65 | 2.23 | 0.41x | 0.30x | 0.81x | 3.33e-16 |
| scalar | pairwise | VIRTUAL8 | 1,000,000 | 1.08 | 2.35 | 0.62x | 0.29x | 0.77x | 3.33e-16 |
| scalar | blocked8 | SERIAL | 1,000,000 | 1.50 | 1.43 | 0.45x | 0.47x | 1.26x | 3.11e-15 |
| scalar | blocked8 | PLATFORM8 | 1,000,000 | 2.94 | 2.00 | 0.23x | 0.34x | 0.90x | 2.22e-16 |
| scalar | blocked8 | VIRTUAL8 | 1,000,000 | 3.32 | 8.99 | 0.20x | 0.07x | 0.20x | 2.22e-16 |
| vector | vector | SERIAL | 1,000,000 | 0.70 | 0.67 | 0.96x | 1.01x | 2.69x | 9.99e-16 |
| vector | vector | PLATFORM8 | 1,000,000 | 1.81 | 1.96 | 0.37x | 0.34x | 0.92x | 4.77e-15 |
| vector | vector | VIRTUAL8 | 1,000,000 | 1.07 | 2.34 | 0.63x | 0.29x | 0.77x | 4.77e-15 |
| numpy | numpy | NUM | 1,000,000 | 0.67 | 0.67 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | compensated | SERIAL | 10,000,000 | 17.28 | 17.25 | 0.49x | 0.49x | 1.00x | 0.00e+00 |
| scalar | compensated | PLATFORM8 | 10,000,000 | 7.65 | 21.14 | 1.11x | 0.40x | 0.82x | 1.11e-16 |
| scalar | compensated | VIRTUAL8 | 10,000,000 | 6.22 | 20.89 | 1.36x | 0.41x | 0.83x | 1.11e-16 |
| scalar | pairwise | SERIAL | 10,000,000 | 9.59 | 9.56 | 0.89x | 0.89x | 1.80x | 1.11e-16 |
| scalar | pairwise | PLATFORM8 | 10,000,000 | 5.73 | 15.40 | 1.48x | 0.55x | 1.12x | 1.11e-16 |
| scalar | pairwise | VIRTUAL8 | 10,000,000 | 5.35 | 15.03 | 1.59x | 0.57x | 1.15x | 1.11e-16 |
| scalar | blocked8 | SERIAL | 10,000,000 | 8.30 | 8.28 | 1.02x | 1.03x | 2.08x | 3.33e-15 |
| scalar | blocked8 | PLATFORM8 | 10,000,000 | 5.29 | 14.21 | 1.60x | 0.60x | 1.21x | 0.00e+00 |
| scalar | blocked8 | VIRTUAL8 | 10,000,000 | 3.52 | 13.19 | 2.41x | 0.64x | 1.31x | 0.00e+00 |
| vector | vector | SERIAL | 10,000,000 | 7.52 | 7.45 | 1.13x | 1.14x | 2.31x | 8.54e-14 |
| vector | vector | PLATFORM8 | 10,000,000 | 4.40 | 13.30 | 1.93x | 0.64x | 1.30x | 7.72e-14 |
| vector | vector | VIRTUAL8 | 10,000,000 | 3.95 | 10.32 | 2.15x | 0.82x | 1.67x | 7.72e-14 |
| numpy | numpy | NUM | 10,000,000 | 8.49 | 8.49 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | compensated | SERIAL | 100,000,000 | 178.39 | 178.37 | 0.37x | 0.37x | 1.00x | 0.00e+00 |
| scalar | compensated | PLATFORM8 | 100,000,000 | 55.66 | 214.60 | 1.19x | 0.31x | 0.83x | 0.00e+00 |
| scalar | compensated | VIRTUAL8 | 100,000,000 | 36.82 | 209.37 | 1.81x | 0.32x | 0.85x | 0.00e+00 |
| scalar | pairwise | SERIAL | 100,000,000 | 106.63 | 106.61 | 0.62x | 0.62x | 1.67x | 0.00e+00 |
| scalar | pairwise | PLATFORM8 | 100,000,000 | 38.53 | 162.08 | 1.73x | 0.41x | 1.10x | 0.00e+00 |
| scalar | pairwise | VIRTUAL8 | 100,000,000 | 31.02 | 174.40 | 2.14x | 0.38x | 1.02x | 0.00e+00 |
| scalar | blocked8 | SERIAL | 100,000,000 | 82.50 | 82.47 | 0.81x | 0.81x | 2.16x | 1.53e-14 |
| scalar | blocked8 | PLATFORM8 | 100,000,000 | 36.00 | 147.16 | 1.85x | 0.45x | 1.21x | 1.11e-16 |
| scalar | blocked8 | VIRTUAL8 | 100,000,000 | 32.97 | 154.75 | 2.02x | 0.43x | 1.15x | 1.11e-16 |
| vector | vector | SERIAL | 100,000,000 | 80.59 | 79.85 | 0.82x | 0.83x | 2.23x | 1.32e-13 |
| vector | vector | PLATFORM8 | 100,000,000 | 42.14 | 157.18 | 1.58x | 0.42x | 1.13x | 1.07e-13 |
| vector | vector | VIRTUAL8 | 100,000,000 | 41.07 | 162.52 | 1.62x | 0.41x | 1.10x | 1.07e-13 |
| numpy | numpy | NUM | 100,000,000 | 66.47 | 66.47 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | compensated | SERIAL | 1,000,000,000 | 1910.27 | 1904.81 | 0.33x | 0.33x | 1.00x | 0.00e+00 |
| scalar | compensated | PLATFORM8 | 1,000,000,000 | 375.74 | 2192.08 | 1.66x | 0.29x | 0.87x | 2.22e-16 |
| scalar | compensated | VIRTUAL8 | 1,000,000,000 | 365.20 | 2115.43 | 1.71x | 0.30x | 0.90x | 2.22e-16 |
| scalar | pairwise | SERIAL | 1,000,000,000 | 1282.93 | 1273.03 | 0.49x | 0.49x | 1.50x | 0.00e+00 |
| scalar | pairwise | PLATFORM8 | 1,000,000,000 | 349.16 | 1778.20 | 1.79x | 0.35x | 1.07x | 1.11e-16 |
| scalar | pairwise | VIRTUAL8 | 1,000,000,000 | 309.47 | 1969.77 | 2.02x | 0.32x | 0.97x | 1.11e-16 |
| scalar | blocked8 | SERIAL | 1,000,000,000 | 1163.67 | 1155.12 | 0.54x | 0.54x | 1.65x | 1.78e-15 |
| scalar | blocked8 | PLATFORM8 | 1,000,000,000 | 314.81 | 1754.36 | 1.99x | 0.36x | 1.09x | 1.78e-15 |
| scalar | blocked8 | VIRTUAL8 | 1,000,000,000 | 296.18 | 1916.01 | 2.11x | 0.33x | 0.99x | 1.78e-15 |
| vector | vector | SERIAL | 1,000,000,000 | 564.17 | 563.89 | 1.11x | 1.11x | 3.38x | 2.20e-14 |
| vector | vector | PLATFORM8 | 1,000,000,000 | 312.26 | 1637.20 | 2.00x | 0.38x | 1.16x | 5.75e-14 |
| vector | vector | VIRTUAL8 | 1,000,000,000 | 331.07 | 1560.45 | 1.89x | 0.40x | 1.22x | 5.75e-14 |
| numpy | numpy | NUM | 1,000,000,000 | 625.54 | 625.50 | 1.00x | 1.00x | - | 0.00e+00 |

## var

| Family | Variant | Mode | n | wall ms | cpu ms | wall/NumPy | cpu/NumPy | cpu/scalar-serial | max abs |
|---|---|---|---:|---:|---:|---:|---:|---:|---:|
| scalar | compensated | SERIAL | 1,000,000 | 5.74 | 4.12 | 0.69x | 0.97x | 1.00x | 0.00e+00 |
| scalar | compensated | PLATFORM8 | 1,000,000 | 3.56 | 5.80 | 1.12x | 0.69x | 0.71x | 2.78e-17 |
| scalar | compensated | VIRTUAL8 | 1,000,000 | 2.28 | 6.71 | 1.74x | 0.59x | 0.61x | 2.78e-17 |
| scalar | pairwise | SERIAL | 1,000,000 | 6.07 | 6.00 | 0.66x | 0.66x | 0.69x | 0.00e+00 |
| scalar | pairwise | PLATFORM8 | 1,000,000 | 5.87 | 8.84 | 0.68x | 0.45x | 0.47x | 2.78e-17 |
| scalar | pairwise | VIRTUAL8 | 1,000,000 | 2.72 | 5.49 | 1.46x | 0.73x | 0.75x | 2.78e-17 |
| scalar | pairwise_blocked8 | SERIAL | 1,000,000 | 3.68 | 3.66 | 1.08x | 1.09x | 1.13x | 4.58e-16 |
| scalar | pairwise_blocked8 | PLATFORM8 | 1,000,000 | 4.48 | 10.25 | 0.89x | 0.39x | 0.40x | 2.78e-17 |
| scalar | pairwise_blocked8 | VIRTUAL8 | 1,000,000 | 4.20 | 11.48 | 0.95x | 0.35x | 0.36x | 2.78e-17 |
| scalar | welford | SERIAL | 1,000,000 | 7.53 | 7.48 | 0.53x | 0.53x | 0.55x | 1.67e-15 |
| scalar | welford | PLATFORM8 | 1,000,000 | 3.82 | 7.50 | 1.04x | 0.53x | 0.55x | 6.94e-17 |
| scalar | welford | VIRTUAL8 | 1,000,000 | 2.25 | 8.04 | 1.77x | 0.50x | 0.51x | 6.94e-17 |
| vector | vector | SERIAL | 1,000,000 | 1.56 | 1.50 | 2.55x | 2.65x | 2.74x | 1.79e-15 |
| vector | vector | PLATFORM8 | 1,000,000 | 2.01 | 3.68 | 1.98x | 1.08x | 1.12x | 1.19e-15 |
| vector | vector | VIRTUAL8 | 1,000,000 | 1.49 | 3.41 | 2.67x | 1.17x | 1.21x | 1.19e-15 |
| numpy | numpy | NUM | 1,000,000 | 3.98 | 3.98 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | compensated | SERIAL | 10,000,000 | 36.74 | 36.69 | 1.14x | 1.14x | 1.00x | 0.00e+00 |
| scalar | compensated | PLATFORM8 | 10,000,000 | 15.16 | 47.20 | 2.76x | 0.89x | 0.78x | 1.39e-17 |
| scalar | compensated | VIRTUAL8 | 10,000,000 | 13.43 | 46.50 | 3.12x | 0.90x | 0.79x | 1.39e-17 |
| scalar | pairwise | SERIAL | 10,000,000 | 23.95 | 23.92 | 1.75x | 1.75x | 1.53x | 1.39e-17 |
| scalar | pairwise | PLATFORM8 | 10,000,000 | 9.38 | 29.91 | 4.47x | 1.40x | 1.23x | 1.39e-17 |
| scalar | pairwise | VIRTUAL8 | 10,000,000 | 8.58 | 30.10 | 4.88x | 1.39x | 1.22x | 1.39e-17 |
| scalar | pairwise_blocked8 | SERIAL | 10,000,000 | 26.28 | 26.23 | 1.60x | 1.60x | 1.40x | 9.71e-16 |
| scalar | pairwise_blocked8 | PLATFORM8 | 10,000,000 | 9.58 | 29.32 | 4.37x | 1.43x | 1.25x | 1.39e-17 |
| scalar | pairwise_blocked8 | VIRTUAL8 | 10,000,000 | 7.39 | 27.52 | 5.67x | 1.52x | 1.33x | 1.39e-17 |
| scalar | welford | SERIAL | 10,000,000 | 73.17 | 73.10 | 0.57x | 0.57x | 0.50x | 3.19e-15 |
| scalar | welford | PLATFORM8 | 10,000,000 | 19.01 | 74.02 | 2.21x | 0.57x | 0.50x | 1.25e-16 |
| scalar | welford | VIRTUAL8 | 10,000,000 | 15.55 | 69.32 | 2.69x | 0.60x | 0.53x | 1.25e-16 |
| vector | vector | SERIAL | 10,000,000 | 15.11 | 15.09 | 2.77x | 2.78x | 2.43x | 3.00e-15 |
| vector | vector | PLATFORM8 | 10,000,000 | 12.28 | 28.19 | 3.41x | 1.49x | 1.30x | 2.64e-15 |
| vector | vector | VIRTUAL8 | 10,000,000 | 8.53 | 21.80 | 4.91x | 1.92x | 1.68x | 2.64e-15 |
| numpy | numpy | NUM | 10,000,000 | 41.91 | 41.92 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | compensated | SERIAL | 100,000,000 | 368.33 | 368.10 | 1.09x | 1.09x | 1.00x | 0.00e+00 |
| scalar | compensated | PLATFORM8 | 100,000,000 | 174.25 | 503.00 | 2.30x | 0.80x | 0.73x | 0.00e+00 |
| scalar | compensated | VIRTUAL8 | 100,000,000 | 91.38 | 466.25 | 4.38x | 0.86x | 0.79x | 0.00e+00 |
| scalar | pairwise | SERIAL | 100,000,000 | 304.70 | 304.66 | 1.31x | 1.31x | 1.21x | 1.39e-17 |
| scalar | pairwise | PLATFORM8 | 100,000,000 | 100.88 | 353.62 | 3.97x | 1.13x | 1.04x | 0.00e+00 |
| scalar | pairwise | VIRTUAL8 | 100,000,000 | 65.60 | 359.51 | 6.10x | 1.11x | 1.02x | 0.00e+00 |
| scalar | pairwise_blocked8 | SERIAL | 100,000,000 | 242.84 | 242.82 | 1.65x | 1.65x | 1.52x | 1.68e-15 |
| scalar | pairwise_blocked8 | PLATFORM8 | 100,000,000 | 119.75 | 300.14 | 3.34x | 1.33x | 1.23x | 1.39e-17 |
| scalar | pairwise_blocked8 | VIRTUAL8 | 100,000,000 | 70.30 | 301.55 | 5.70x | 1.33x | 1.22x | 1.39e-17 |
| scalar | welford | SERIAL | 100,000,000 | 725.98 | 725.95 | 0.55x | 0.55x | 0.51x | 1.78e-14 |
| scalar | welford | PLATFORM8 | 100,000,000 | 226.39 | 744.85 | 1.77x | 0.54x | 0.49x | 3.05e-16 |
| scalar | welford | VIRTUAL8 | 100,000,000 | 145.92 | 691.15 | 2.74x | 0.58x | 0.53x | 3.05e-16 |
| vector | vector | SERIAL | 100,000,000 | 170.69 | 170.66 | 2.35x | 2.35x | 2.16x | 5.91e-15 |
| vector | vector | PLATFORM8 | 100,000,000 | 90.18 | 315.59 | 4.44x | 1.27x | 1.17x | 9.99e-16 |
| vector | vector | VIRTUAL8 | 100,000,000 | 75.93 | 248.88 | 5.27x | 1.61x | 1.48x | 9.99e-16 |
| numpy | numpy | NUM | 100,000,000 | 400.41 | 400.29 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | compensated | SERIAL | 1,000,000,000 | 4347.72 | 4295.16 | 3.41x | 3.44x | 1.00x | 0.00e+00 |
| scalar | compensated | PLATFORM8 | 1,000,000,000 | 891.74 | 4928.72 | 16.64x | 3.00x | 0.87x | 0.00e+00 |
| scalar | compensated | VIRTUAL8 | 1,000,000,000 | 755.88 | 4745.87 | 19.63x | 3.12x | 0.91x | 0.00e+00 |
| scalar | pairwise | SERIAL | 1,000,000,000 | 2851.77 | 2838.03 | 5.20x | 5.21x | 1.51x | 0.00e+00 |
| scalar | pairwise | PLATFORM8 | 1,000,000,000 | 625.73 | 3815.58 | 23.71x | 3.88x | 1.13x | 1.39e-17 |
| scalar | pairwise | VIRTUAL8 | 1,000,000,000 | 620.48 | 3619.94 | 23.91x | 4.09x | 1.19x | 1.39e-17 |
| scalar | pairwise_blocked8 | SERIAL | 1,000,000,000 | 1909.37 | 1908.44 | 7.77x | 7.75x | 2.25x | 1.49e-15 |
| scalar | pairwise_blocked8 | PLATFORM8 | 1,000,000,000 | 662.03 | 3594.52 | 22.41x | 4.11x | 1.19x | 4.16e-17 |
| scalar | pairwise_blocked8 | VIRTUAL8 | 1,000,000,000 | 610.52 | 3597.47 | 24.30x | 4.11x | 1.19x | 4.16e-17 |
| scalar | welford | SERIAL | 1,000,000,000 | 7271.51 | 7269.39 | 2.04x | 2.03x | 0.59x | 1.64e-13 |
| scalar | welford | PLATFORM8 | 1,000,000,000 | 1068.54 | 6872.95 | 13.88x | 2.15x | 0.62x | 2.36e-16 |
| scalar | welford | VIRTUAL8 | 1,000,000,000 | 1081.99 | 6847.04 | 13.71x | 2.16x | 0.63x | 2.36e-16 |
| vector | vector | SERIAL | 1,000,000,000 | 1177.52 | 1177.46 | 12.60x | 12.56x | 3.65x | 4.89e-14 |
| vector | vector | PLATFORM8 | 1,000,000,000 | 639.31 | 2857.94 | 23.21x | 5.18x | 1.50x | 3.27e-14 |
| vector | vector | VIRTUAL8 | 1,000,000,000 | 595.80 | 3702.92 | 24.90x | 3.99x | 1.16x | 3.27e-14 |
| numpy | numpy | NUM | 1,000,000,000 | 14836.45 | 14790.93 | 1.00x | 1.00x | - | 0.00e+00 |

## exp

| Family | Variant | Mode | n | wall ms | cpu ms | wall/NumPy | cpu/NumPy | cpu/scalar-serial | max abs |
|---|---|---|---:|---:|---:|---:|---:|---:|---:|
| scalar | kernel | SERIAL | 1,000,000 | 9.88 | 9.85 | 1.45x | 1.45x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 1,000,000 | 6.54 | 15.31 | 2.19x | 0.94x | 0.64x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 1,000,000 | 4.39 | 15.12 | 3.26x | 0.95x | 0.65x | 0.00e+00 |
| vector | vector | SERIAL | 1,000,000 | 15.00 | 14.95 | 0.96x | 0.96x | 0.66x | 0.00e+00 |
| vector | vector | PLATFORM8 | 1,000,000 | 5.59 | 15.52 | 2.56x | 0.92x | 0.63x | 0.00e+00 |
| vector | vector | VIRTUAL8 | 1,000,000 | 5.80 | 14.95 | 2.47x | 0.96x | 0.66x | 0.00e+00 |
| vector | ffm | SERIAL | 1,000,000 | 27.70 | 27.10 | 0.52x | 0.53x | 0.36x | 0.00e+00 |
| vector | ffm | PLATFORM8 | 1,000,000 | 9.70 | 27.39 | 1.48x | 0.52x | 0.36x | 0.00e+00 |
| vector | ffm | VIRTUAL8 | 1,000,000 | 9.73 | 27.91 | 1.47x | 0.51x | 0.35x | 0.00e+00 |
| numpy | numpy | NUM | 1,000,000 | 14.32 | 14.33 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | kernel | SERIAL | 10,000,000 | 147.09 | 146.59 | 0.62x | 0.62x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 10,000,000 | 34.87 | 147.70 | 2.63x | 0.62x | 0.99x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 10,000,000 | 25.10 | 141.79 | 3.65x | 0.65x | 1.03x | 0.00e+00 |
| vector | vector | SERIAL | 10,000,000 | 136.00 | 135.95 | 0.67x | 0.67x | 1.08x | 0.00e+00 |
| vector | vector | PLATFORM8 | 10,000,000 | 37.19 | 147.82 | 2.46x | 0.62x | 0.99x | 0.00e+00 |
| vector | vector | VIRTUAL8 | 10,000,000 | 43.96 | 147.04 | 2.08x | 0.62x | 1.00x | 0.00e+00 |
| vector | ffm | SERIAL | 10,000,000 | 273.16 | 273.12 | 0.34x | 0.34x | 0.54x | 0.00e+00 |
| vector | ffm | PLATFORM8 | 10,000,000 | 66.98 | 270.60 | 1.37x | 0.34x | 0.54x | 0.00e+00 |
| vector | ffm | VIRTUAL8 | 10,000,000 | 64.05 | 268.74 | 1.43x | 0.34x | 0.55x | 0.00e+00 |
| numpy | numpy | NUM | 10,000,000 | 91.61 | 91.56 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | kernel | SERIAL | 100,000,000 | 1018.75 | 1015.88 | 1.07x | 1.07x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 100,000,000 | 297.75 | 1499.32 | 3.67x | 0.73x | 0.68x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 100,000,000 | 291.75 | 1412.53 | 3.74x | 0.77x | 0.72x | 0.00e+00 |
| vector | vector | SERIAL | 100,000,000 | 1133.55 | 1120.88 | 0.96x | 0.97x | 0.91x | 0.00e+00 |
| vector | vector | PLATFORM8 | 100,000,000 | 366.63 | 1437.75 | 2.98x | 0.76x | 0.71x | 0.00e+00 |
| vector | vector | VIRTUAL8 | 100,000,000 | 202.14 | 1386.43 | 5.40x | 0.79x | 0.73x | 0.00e+00 |
| vector | ffm | SERIAL | 100,000,000 | 2172.83 | 2163.65 | 0.50x | 0.50x | 0.47x | 0.00e+00 |
| vector | ffm | PLATFORM8 | 100,000,000 | 498.22 | 2726.15 | 2.19x | 0.40x | 0.37x | 0.00e+00 |
| vector | ffm | VIRTUAL8 | 100,000,000 | 381.53 | 2670.81 | 2.86x | 0.41x | 0.38x | 0.00e+00 |
| numpy | numpy | NUM | 100,000,000 | 1091.50 | 1090.63 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | kernel | SERIAL | 1,000,000,000 | 11384.81 | 11369.03 | 1.82x | 1.81x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 1,000,000,000 | 2410.89 | 14273.90 | 8.60x | 1.44x | 0.80x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 1,000,000,000 | 1950.03 | 13718.77 | 10.63x | 1.50x | 0.83x | 0.00e+00 |
| vector | vector | SERIAL | 1,000,000,000 | 12391.61 | 12252.77 | 1.67x | 1.68x | 0.93x | 0.00e+00 |
| vector | vector | PLATFORM8 | 1,000,000,000 | 2408.27 | 14047.44 | 8.61x | 1.47x | 0.81x | 0.00e+00 |
| vector | vector | VIRTUAL8 | 1,000,000,000 | 2818.49 | 14345.28 | 7.35x | 1.44x | 0.79x | 0.00e+00 |
| vector | ffm | SERIAL | 1,000,000,000 | 18864.59 | 18858.40 | 1.10x | 1.09x | 0.60x | 0.00e+00 |
| vector | ffm | PLATFORM8 | 1,000,000,000 | 4786.43 | 27226.41 | 4.33x | 0.76x | 0.42x | 0.00e+00 |
| vector | ffm | VIRTUAL8 | 1,000,000,000 | 5288.02 | 27234.88 | 3.92x | 0.76x | 0.42x | 0.00e+00 |
| numpy | numpy | NUM | 1,000,000,000 | 20724.73 | 20597.02 | 1.00x | 1.00x | - | 0.00e+00 |

## add

| Family | Variant | Mode | n | wall ms | cpu ms | wall/NumPy | cpu/NumPy | cpu/scalar-serial | max abs |
|---|---|---|---:|---:|---:|---:|---:|---:|---:|
| scalar | kernel | SERIAL | 1,000,000 | 1.67 | 1.63 | 0.76x | 0.78x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 1,000,000 | 2.49 | 4.21 | 0.51x | 0.30x | 0.39x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 1,000,000 | 1.49 | 5.20 | 0.85x | 0.24x | 0.31x | 0.00e+00 |
| vector | vector | SERIAL | 1,000,000 | 4.22 | 4.18 | 0.30x | 0.30x | 0.39x | 0.00e+00 |
| vector | vector | PLATFORM8 | 1,000,000 | 1.60 | 4.67 | 0.80x | 0.27x | 0.35x | 0.00e+00 |
| vector | vector | VIRTUAL8 | 1,000,000 | 2.02 | 3.23 | 0.63x | 0.39x | 0.50x | 0.00e+00 |
| numpy | numpy | NUM | 1,000,000 | 1.27 | 1.27 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | kernel | SERIAL | 10,000,000 | 15.03 | 14.99 | 1.52x | 1.52x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 10,000,000 | 13.67 | 37.18 | 1.67x | 0.61x | 0.40x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 10,000,000 | 11.99 | 55.50 | 1.91x | 0.41x | 0.27x | 0.00e+00 |
| vector | vector | SERIAL | 10,000,000 | 22.04 | 21.02 | 1.04x | 1.09x | 0.71x | 0.00e+00 |
| vector | vector | PLATFORM8 | 10,000,000 | 16.67 | 42.48 | 1.37x | 0.54x | 0.35x | 0.00e+00 |
| vector | vector | VIRTUAL8 | 10,000,000 | 13.11 | 43.76 | 1.74x | 0.52x | 0.34x | 0.00e+00 |
| numpy | numpy | NUM | 10,000,000 | 22.87 | 22.82 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | kernel | SERIAL | 100,000,000 | 142.34 | 142.31 | 1.65x | 1.65x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 100,000,000 | 124.05 | 615.90 | 1.89x | 0.38x | 0.23x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 100,000,000 | 120.92 | 576.91 | 1.94x | 0.41x | 0.25x | 0.00e+00 |
| vector | vector | SERIAL | 100,000,000 | 188.48 | 186.55 | 1.25x | 1.26x | 0.76x | 0.00e+00 |
| vector | vector | PLATFORM8 | 100,000,000 | 159.46 | 415.95 | 1.47x | 0.56x | 0.34x | 0.00e+00 |
| vector | vector | VIRTUAL8 | 100,000,000 | 121.25 | 627.65 | 1.94x | 0.37x | 0.23x | 0.00e+00 |
| numpy | numpy | NUM | 100,000,000 | 234.72 | 234.38 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | kernel | SERIAL | 1,000,000,000 | 1524.50 | 1522.49 | 6.83x | 6.81x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 1,000,000,000 | 1254.82 | 6736.42 | 8.30x | 1.54x | 0.23x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 1,000,000,000 | 1148.02 | 7455.08 | 9.07x | 1.39x | 0.20x | 0.00e+00 |
| vector | vector | SERIAL | 1,000,000,000 | 1541.51 | 1531.00 | 6.75x | 6.77x | 0.99x | 0.00e+00 |
| vector | vector | PLATFORM8 | 1,000,000,000 | 1309.69 | 6230.42 | 7.95x | 1.66x | 0.24x | 0.00e+00 |
| vector | vector | VIRTUAL8 | 1,000,000,000 | 1202.10 | 7205.21 | 8.66x | 1.44x | 0.21x | 0.00e+00 |
| numpy | numpy | NUM | 1,000,000,000 | 10409.01 | 10363.75 | 1.00x | 1.00x | - | 0.00e+00 |

## mul

| Family | Variant | Mode | n | wall ms | cpu ms | wall/NumPy | cpu/NumPy | cpu/scalar-serial | max abs |
|---|---|---|---:|---:|---:|---:|---:|---:|---:|
| scalar | kernel | SERIAL | 1,000,000 | 1.49 | 1.46 | 1.22x | 1.25x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 1,000,000 | 1.99 | 5.14 | 0.92x | 0.35x | 0.28x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 1,000,000 | 1.45 | 4.28 | 1.26x | 0.43x | 0.34x | 0.00e+00 |
| vector | vector | SERIAL | 1,000,000 | 3.20 | 2.86 | 0.57x | 0.64x | 0.51x | 0.00e+00 |
| vector | vector | PLATFORM8 | 1,000,000 | 2.00 | 3.21 | 0.91x | 0.57x | 0.46x | 0.00e+00 |
| vector | vector | VIRTUAL8 | 1,000,000 | 1.73 | 3.55 | 1.05x | 0.51x | 0.41x | 0.00e+00 |
| numpy | numpy | NUM | 1,000,000 | 1.82 | 1.83 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | kernel | SERIAL | 10,000,000 | 14.53 | 14.28 | 1.60x | 1.62x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 10,000,000 | 13.33 | 46.79 | 1.74x | 0.50x | 0.31x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 10,000,000 | 13.54 | 55.84 | 1.71x | 0.42x | 0.26x | 0.00e+00 |
| vector | vector | SERIAL | 10,000,000 | 19.57 | 19.53 | 1.19x | 1.19x | 0.73x | 0.00e+00 |
| vector | vector | PLATFORM8 | 10,000,000 | 19.23 | 54.92 | 1.21x | 0.42x | 0.26x | 0.00e+00 |
| vector | vector | VIRTUAL8 | 10,000,000 | 12.75 | 42.04 | 1.82x | 0.55x | 0.34x | 0.00e+00 |
| numpy | numpy | NUM | 10,000,000 | 23.22 | 23.21 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | kernel | SERIAL | 100,000,000 | 140.02 | 139.55 | 1.66x | 1.66x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 100,000,000 | 126.45 | 545.13 | 1.84x | 0.42x | 0.26x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 100,000,000 | 114.72 | 745.61 | 2.03x | 0.31x | 0.19x | 0.00e+00 |
| vector | vector | SERIAL | 100,000,000 | 194.68 | 194.52 | 1.20x | 1.19x | 0.72x | 0.00e+00 |
| vector | vector | PLATFORM8 | 100,000,000 | 129.30 | 535.83 | 1.80x | 0.43x | 0.26x | 0.00e+00 |
| vector | vector | VIRTUAL8 | 100,000,000 | 120.00 | 665.09 | 1.94x | 0.35x | 0.21x | 0.00e+00 |
| numpy | numpy | NUM | 100,000,000 | 232.94 | 231.38 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | kernel | SERIAL | 1,000,000,000 | 1842.87 | 1841.45 | 5.71x | 5.71x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 1,000,000,000 | 1513.62 | 6530.44 | 6.96x | 1.61x | 0.28x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 1,000,000,000 | 1135.48 | 7639.36 | 9.27x | 1.38x | 0.24x | 0.00e+00 |
| vector | vector | SERIAL | 1,000,000,000 | 1586.97 | 1586.55 | 6.64x | 6.62x | 1.16x | 0.00e+00 |
| vector | vector | PLATFORM8 | 1,000,000,000 | 1163.47 | 7368.65 | 9.05x | 1.43x | 0.25x | 0.00e+00 |
| vector | vector | VIRTUAL8 | 1,000,000,000 | 1197.96 | 7528.34 | 8.79x | 1.40x | 0.24x | 0.00e+00 |
| numpy | numpy | NUM | 1,000,000,000 | 10531.35 | 10506.25 | 1.00x | 1.00x | - | 0.00e+00 |

## sqrt

| Family | Variant | Mode | n | wall ms | cpu ms | wall/NumPy | cpu/NumPy | cpu/scalar-serial | max abs |
|---|---|---|---:|---:|---:|---:|---:|---:|---:|
| scalar | kernel | SERIAL | 1,000,000 | 1.52 | 1.31 | 1.43x | 1.66x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 1,000,000 | 1.08 | 2.92 | 2.01x | 0.75x | 0.45x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 1,000,000 | 1.27 | 4.09 | 1.71x | 0.53x | 0.32x | 0.00e+00 |
| vector | vector | SERIAL | 1,000,000 | 2.93 | 2.73 | 0.74x | 0.80x | 0.48x | 0.00e+00 |
| vector | vector | PLATFORM8 | 1,000,000 | 1.45 | 2.49 | 1.50x | 0.87x | 0.53x | 0.00e+00 |
| vector | vector | VIRTUAL8 | 1,000,000 | 1.44 | 3.11 | 1.51x | 0.70x | 0.42x | 0.00e+00 |
| numpy | numpy | NUM | 1,000,000 | 2.18 | 2.18 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | kernel | SERIAL | 10,000,000 | 11.69 | 11.48 | 1.69x | 1.72x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 10,000,000 | 9.29 | 32.47 | 2.12x | 0.61x | 0.35x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 10,000,000 | 9.29 | 40.07 | 2.12x | 0.49x | 0.29x | 0.00e+00 |
| vector | vector | SERIAL | 10,000,000 | 16.53 | 16.49 | 1.19x | 1.20x | 0.70x | 0.00e+00 |
| vector | vector | PLATFORM8 | 10,000,000 | 14.16 | 42.22 | 1.39x | 0.47x | 0.27x | 0.00e+00 |
| vector | vector | VIRTUAL8 | 10,000,000 | 11.80 | 26.57 | 1.67x | 0.74x | 0.43x | 0.00e+00 |
| numpy | numpy | NUM | 10,000,000 | 19.72 | 19.72 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | kernel | SERIAL | 100,000,000 | 119.05 | 117.48 | 1.48x | 1.50x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 100,000,000 | 98.46 | 396.20 | 1.79x | 0.44x | 0.30x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 100,000,000 | 87.27 | 431.26 | 2.03x | 0.41x | 0.27x | 0.00e+00 |
| vector | vector | SERIAL | 100,000,000 | 147.39 | 147.29 | 1.20x | 1.20x | 0.80x | 0.00e+00 |
| vector | vector | PLATFORM8 | 100,000,000 | 113.43 | 461.01 | 1.56x | 0.38x | 0.25x | 0.00e+00 |
| vector | vector | VIRTUAL8 | 100,000,000 | 90.75 | 543.26 | 1.95x | 0.32x | 0.22x | 0.00e+00 |
| numpy | numpy | NUM | 100,000,000 | 176.73 | 176.27 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | kernel | SERIAL | 1,000,000,000 | 1577.16 | 1549.45 | 6.50x | 6.58x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 1,000,000,000 | 1103.28 | 4663.63 | 9.29x | 2.19x | 0.33x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 1,000,000,000 | 1065.78 | 4628.22 | 9.62x | 2.20x | 0.33x | 0.00e+00 |
| vector | vector | SERIAL | 1,000,000,000 | 1245.23 | 1245.20 | 8.23x | 8.19x | 1.24x | 0.00e+00 |
| vector | vector | PLATFORM8 | 1,000,000,000 | 868.59 | 5189.77 | 11.80x | 1.96x | 0.30x | 0.00e+00 |
| vector | vector | VIRTUAL8 | 1,000,000,000 | 1130.12 | 5209.73 | 9.07x | 1.96x | 0.30x | 0.00e+00 |
| numpy | numpy | NUM | 1,000,000,000 | 10249.77 | 10196.38 | 1.00x | 1.00x | - | 0.00e+00 |

## Caveats

- Host load is recorded; wall medians are unreliable on a shared host.
- CPU time is process CPU: parallel modes sum all threads, so it measures total work, not per-core speedup.
- NumPy is single-threaded; parallel wall comparisons are not like-for-like.
- Vector API is incubating; compile/run with --add-modules jdk.incubator.vector.
