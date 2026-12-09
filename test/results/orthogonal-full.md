# Heavy orthogonal experiment: Java scalar/vector x parallel modes vs NumPy

- Generated: 2026-12-09T18:18:34+08:00
- Git commit: f5b1f98
- Java: java version "25.0.1" 2025-10-21 LTS
- NumPy: 2.4.6
- CPU: Intel(R) Core(TM) i7-7700HQ CPU @ 2.80GHz (8 cores)
- Host load: 24.28 -> 19.51; governor powersave, freq 3400014
- wall = elapsed; cpu = process CPU (sums all threads for parallel modes).
- Modes: SERIAL; PLATFORM8 (8 platform threads, 64 chunks); VIRTUAL8 (virtual threads, 64 chunks).
- Vector = JDK Vector API (incubator); vector exp not run.

## mean

| Family | Variant | Mode | n | wall ms | cpu ms | wall/NumPy | cpu/NumPy | cpu/scalar-serial | max abs |
|---|---|---|---:|---:|---:|---:|---:|---:|---:|
| scalar | compensated | SERIAL | 1,000,000 | 4.37 | 3.49 | 0.79x | 0.45x | 1.00x | 0.00e+00 |
| scalar | compensated | PLATFORM8 | 1,000,000 | 4.20 | 4.38 | 0.83x | 0.36x | 0.80x | 3.33e-16 |
| scalar | compensated | VIRTUAL8 | 1,000,000 | 5.84 | 4.75 | 0.59x | 0.33x | 0.73x | 3.33e-16 |
| scalar | pairwise | SERIAL | 1,000,000 | 6.76 | 2.16 | 0.51x | 0.73x | 1.61x | 0.00e+00 |
| scalar | pairwise | PLATFORM8 | 1,000,000 | 7.21 | 3.41 | 0.48x | 0.46x | 1.02x | 3.33e-16 |
| scalar | pairwise | VIRTUAL8 | 1,000,000 | 9.96 | 7.40 | 0.35x | 0.21x | 0.47x | 3.33e-16 |
| scalar | blocked8 | SERIAL | 1,000,000 | 8.30 | 2.87 | 0.42x | 0.55x | 1.21x | 3.11e-15 |
| scalar | blocked8 | PLATFORM8 | 1,000,000 | 5.78 | 2.24 | 0.60x | 0.71x | 1.56x | 2.22e-16 |
| scalar | blocked8 | VIRTUAL8 | 1,000,000 | 6.46 | 4.15 | 0.54x | 0.38x | 0.84x | 2.22e-16 |
| vector | vector | SERIAL | 1,000,000 | 5.78 | 1.47 | 0.60x | 1.08x | 2.37x | 9.99e-16 |
| vector | vector | PLATFORM8 | 1,000,000 | 3.62 | 1.65 | 0.96x | 0.96x | 2.11x | 4.77e-15 |
| vector | vector | VIRTUAL8 | 1,000,000 | 7.00 | 2.97 | 0.50x | 0.53x | 1.17x | 4.77e-15 |
| numpy | numpy | NUM | 1,000,000 | 3.47 | 1.58 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | compensated | SERIAL | 10,000,000 | 34.99 | 27.42 | 0.95x | 0.61x | 1.00x | 0.00e+00 |
| scalar | compensated | PLATFORM8 | 10,000,000 | 24.59 | 26.06 | 1.35x | 0.64x | 1.05x | 1.11e-16 |
| scalar | compensated | VIRTUAL8 | 10,000,000 | 36.30 | 29.68 | 0.91x | 0.56x | 0.92x | 1.11e-16 |
| scalar | pairwise | SERIAL | 10,000,000 | 62.47 | 16.42 | 0.53x | 1.02x | 1.67x | 1.11e-16 |
| scalar | pairwise | PLATFORM8 | 10,000,000 | 15.86 | 20.42 | 2.09x | 0.82x | 1.34x | 1.11e-16 |
| scalar | pairwise | VIRTUAL8 | 10,000,000 | 38.32 | 29.42 | 0.86x | 0.57x | 0.93x | 1.11e-16 |
| scalar | blocked8 | SERIAL | 10,000,000 | 29.65 | 12.78 | 1.12x | 1.31x | 2.15x | 3.33e-15 |
| scalar | blocked8 | PLATFORM8 | 10,000,000 | 13.11 | 19.20 | 2.53x | 0.87x | 1.43x | 0.00e+00 |
| scalar | blocked8 | VIRTUAL8 | 10,000,000 | 24.80 | 18.63 | 1.34x | 0.90x | 1.47x | 0.00e+00 |
| vector | vector | SERIAL | 10,000,000 | 19.46 | 12.73 | 1.70x | 1.31x | 2.15x | 8.54e-14 |
| vector | vector | PLATFORM8 | 10,000,000 | 21.59 | 18.23 | 1.53x | 0.92x | 1.50x | 7.72e-14 |
| vector | vector | VIRTUAL8 | 10,000,000 | 15.99 | 17.05 | 2.07x | 0.98x | 1.61x | 7.72e-14 |
| numpy | numpy | NUM | 10,000,000 | 33.13 | 16.71 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | compensated | SERIAL | 100,000,000 | 414.39 | 267.80 | 0.47x | 0.59x | 1.00x | 0.00e+00 |
| scalar | compensated | PLATFORM8 | 100,000,000 | 125.92 | 277.96 | 1.54x | 0.57x | 0.96x | 0.00e+00 |
| scalar | compensated | VIRTUAL8 | 100,000,000 | 54.63 | 242.02 | 3.54x | 0.65x | 1.11x | 0.00e+00 |
| scalar | pairwise | SERIAL | 100,000,000 | 241.51 | 228.51 | 0.80x | 0.69x | 1.17x | 0.00e+00 |
| scalar | pairwise | PLATFORM8 | 100,000,000 | 89.81 | 181.63 | 2.15x | 0.87x | 1.47x | 0.00e+00 |
| scalar | pairwise | VIRTUAL8 | 100,000,000 | 45.98 | 208.40 | 4.21x | 0.76x | 1.29x | 0.00e+00 |
| scalar | blocked8 | SERIAL | 100,000,000 | 484.45 | 158.19 | 0.40x | 1.00x | 1.69x | 1.53e-14 |
| scalar | blocked8 | PLATFORM8 | 100,000,000 | 95.22 | 152.75 | 2.03x | 1.03x | 1.75x | 1.11e-16 |
| scalar | blocked8 | VIRTUAL8 | 100,000,000 | 78.77 | 232.35 | 2.46x | 0.68x | 1.15x | 1.11e-16 |
| vector | vector | SERIAL | 100,000,000 | 126.02 | 125.38 | 1.53x | 1.26x | 2.14x | 1.32e-13 |
| vector | vector | PLATFORM8 | 100,000,000 | 58.64 | 147.10 | 3.30x | 1.07x | 1.82x | 1.07e-13 |
| vector | vector | VIRTUAL8 | 100,000,000 | 84.16 | 148.90 | 2.30x | 1.06x | 1.80x | 1.07e-13 |
| numpy | numpy | NUM | 100,000,000 | 193.38 | 158.08 | 1.00x | 1.00x | - | 0.00e+00 |

## var

| Family | Variant | Mode | n | wall ms | cpu ms | wall/NumPy | cpu/NumPy | cpu/scalar-serial | max abs |
|---|---|---|---:|---:|---:|---:|---:|---:|---:|
| scalar | compensated | SERIAL | 1,000,000 | 24.82 | 7.75 | 0.73x | 1.02x | 1.00x | 0.00e+00 |
| scalar | compensated | PLATFORM8 | 1,000,000 | 9.79 | 8.13 | 1.86x | 0.97x | 0.95x | 2.78e-17 |
| scalar | compensated | VIRTUAL8 | 1,000,000 | 9.54 | 6.26 | 1.91x | 1.26x | 1.24x | 2.78e-17 |
| scalar | pairwise | SERIAL | 1,000,000 | 18.88 | 3.82 | 0.96x | 2.07x | 2.03x | 0.00e+00 |
| scalar | pairwise | PLATFORM8 | 1,000,000 | 18.18 | 10.25 | 1.00x | 0.77x | 0.76x | 2.78e-17 |
| scalar | pairwise | VIRTUAL8 | 1,000,000 | 19.96 | 16.38 | 0.91x | 0.48x | 0.47x | 2.78e-17 |
| scalar | welford | SERIAL | 1,000,000 | 22.52 | 8.28 | 0.81x | 0.95x | 0.94x | 1.67e-15 |
| scalar | welford | PLATFORM8 | 1,000,000 | 14.07 | 8.69 | 1.29x | 0.91x | 0.89x | 6.94e-17 |
| scalar | welford | VIRTUAL8 | 1,000,000 | 10.00 | 9.99 | 1.82x | 0.79x | 0.78x | 6.94e-17 |
| vector | vector | SERIAL | 1,000,000 | 5.36 | 4.76 | 3.39x | 1.66x | 1.63x | 1.79e-15 |
| vector | vector | PLATFORM8 | 1,000,000 | 6.84 | 7.04 | 2.66x | 1.12x | 1.10x | 1.19e-15 |
| vector | vector | VIRTUAL8 | 1,000,000 | 10.63 | 5.36 | 1.71x | 1.47x | 1.45x | 1.19e-15 |
| numpy | numpy | NUM | 1,000,000 | 18.18 | 7.89 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | compensated | SERIAL | 10,000,000 | 86.18 | 62.86 | 1.65x | 1.10x | 1.00x | 0.00e+00 |
| scalar | compensated | PLATFORM8 | 10,000,000 | 44.63 | 67.77 | 3.19x | 1.02x | 0.93x | 1.39e-17 |
| scalar | compensated | VIRTUAL8 | 10,000,000 | 33.67 | 46.33 | 4.23x | 1.50x | 1.36x | 1.39e-17 |
| scalar | pairwise | SERIAL | 10,000,000 | 118.36 | 38.55 | 1.20x | 1.80x | 1.63x | 1.39e-17 |
| scalar | pairwise | PLATFORM8 | 10,000,000 | 43.36 | 43.85 | 3.29x | 1.58x | 1.43x | 1.39e-17 |
| scalar | pairwise | VIRTUAL8 | 10,000,000 | 28.06 | 41.82 | 5.08x | 1.66x | 1.50x | 1.39e-17 |
| scalar | welford | SERIAL | 10,000,000 | 90.67 | 78.42 | 1.57x | 0.88x | 0.80x | 3.19e-15 |
| scalar | welford | PLATFORM8 | 10,000,000 | 53.30 | 74.93 | 2.67x | 0.93x | 0.84x | 1.25e-16 |
| scalar | welford | VIRTUAL8 | 10,000,000 | 47.02 | 73.95 | 3.03x | 0.94x | 0.85x | 1.25e-16 |
| vector | vector | SERIAL | 10,000,000 | 48.62 | 43.60 | 2.93x | 1.59x | 1.44x | 3.00e-15 |
| vector | vector | PLATFORM8 | 10,000,000 | 37.38 | 34.09 | 3.81x | 2.04x | 1.84x | 2.64e-15 |
| vector | vector | VIRTUAL8 | 10,000,000 | 32.90 | 29.48 | 4.33x | 2.35x | 2.13x | 2.64e-15 |
| numpy | numpy | NUM | 10,000,000 | 142.51 | 69.37 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | compensated | SERIAL | 100,000,000 | 845.90 | 608.23 | 1.22x | 1.17x | 1.00x | 0.00e+00 |
| scalar | compensated | PLATFORM8 | 100,000,000 | 366.28 | 566.39 | 2.82x | 1.25x | 1.07x | 0.00e+00 |
| scalar | compensated | VIRTUAL8 | 100,000,000 | 289.84 | 536.39 | 3.57x | 1.32x | 1.13x | 0.00e+00 |
| scalar | pairwise | SERIAL | 100,000,000 | 683.30 | 424.86 | 1.51x | 1.67x | 1.43x | 1.39e-17 |
| scalar | pairwise | PLATFORM8 | 100,000,000 | 182.93 | 389.31 | 5.66x | 1.82x | 1.56x | 0.00e+00 |
| scalar | pairwise | VIRTUAL8 | 100,000,000 | 269.31 | 394.92 | 3.84x | 1.80x | 1.54x | 0.00e+00 |
| scalar | welford | SERIAL | 100,000,000 | 949.22 | 767.76 | 1.09x | 0.92x | 0.79x | 1.78e-14 |
| scalar | welford | PLATFORM8 | 100,000,000 | 424.75 | 753.82 | 2.44x | 0.94x | 0.81x | 3.05e-16 |
| scalar | welford | VIRTUAL8 | 100,000,000 | 346.01 | 727.06 | 2.99x | 0.98x | 0.84x | 3.05e-16 |
| vector | vector | SERIAL | 100,000,000 | 597.23 | 290.48 | 1.73x | 2.44x | 2.09x | 5.91e-15 |
| vector | vector | PLATFORM8 | 100,000,000 | 207.29 | 324.31 | 4.99x | 2.19x | 1.88x | 9.99e-16 |
| vector | vector | VIRTUAL8 | 100,000,000 | 188.10 | 340.32 | 5.50x | 2.08x | 1.79x | 9.99e-16 |
| numpy | numpy | NUM | 100,000,000 | 1034.68 | 709.49 | 1.00x | 1.00x | - | 0.00e+00 |

## exp

| Family | Variant | Mode | n | wall ms | cpu ms | wall/NumPy | cpu/NumPy | cpu/scalar-serial | max abs |
|---|---|---|---:|---:|---:|---:|---:|---:|---:|
| scalar | kernel | SERIAL | 1,000,000 | 38.74 | 14.15 | 0.34x | 0.90x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 1,000,000 | 21.41 | 15.79 | 0.62x | 0.81x | 0.90x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 1,000,000 | 15.65 | 16.53 | 0.85x | 0.77x | 0.86x | 0.00e+00 |
| numpy | numpy | NUM | 1,000,000 | 13.36 | 12.77 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | kernel | SERIAL | 10,000,000 | 172.89 | 148.84 | 1.92x | 0.97x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 10,000,000 | 118.42 | 144.99 | 2.80x | 1.00x | 1.03x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 10,000,000 | 147.10 | 148.35 | 2.26x | 0.98x | 1.00x | 0.00e+00 |
| numpy | numpy | NUM | 10,000,000 | 332.13 | 144.78 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | kernel | SERIAL | 100,000,000 | 1843.08 | 1477.97 | 1.07x | 0.92x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 100,000,000 | 790.83 | 1455.71 | 2.50x | 0.94x | 1.02x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 100,000,000 | 713.15 | 1454.15 | 2.77x | 0.94x | 1.02x | 0.00e+00 |
| numpy | numpy | NUM | 100,000,000 | 1976.08 | 1367.11 | 1.00x | 1.00x | - | 0.00e+00 |

## add

| Family | Variant | Mode | n | wall ms | cpu ms | wall/NumPy | cpu/NumPy | cpu/scalar-serial | max abs |
|---|---|---|---:|---:|---:|---:|---:|---:|---:|
| scalar | kernel | SERIAL | 1,000,000 | 9.13 | 5.02 | 0.80x | 0.45x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 1,000,000 | 3.87 | 3.40 | 1.88x | 0.66x | 1.48x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 1,000,000 | 13.04 | 8.87 | 0.56x | 0.25x | 0.57x | 0.00e+00 |
| vector | vector | SERIAL | 1,000,000 | 16.80 | 8.81 | 0.43x | 0.25x | 0.57x | 0.00e+00 |
| vector | vector | PLATFORM8 | 1,000,000 | 3.76 | 5.54 | 1.93x | 0.40x | 0.91x | 0.00e+00 |
| vector | vector | VIRTUAL8 | 1,000,000 | 6.97 | 3.76 | 1.04x | 0.60x | 1.33x | 0.00e+00 |
| numpy | numpy | NUM | 1,000,000 | 7.26 | 2.24 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | kernel | SERIAL | 10,000,000 | 27.66 | 25.23 | 1.67x | 1.02x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 10,000,000 | 37.89 | 36.61 | 1.22x | 0.70x | 0.69x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 10,000,000 | 28.96 | 37.15 | 1.60x | 0.69x | 0.68x | 0.00e+00 |
| vector | vector | SERIAL | 10,000,000 | 27.60 | 24.49 | 1.68x | 1.05x | 1.03x | 0.00e+00 |
| vector | vector | PLATFORM8 | 10,000,000 | 27.73 | 41.08 | 1.67x | 0.63x | 0.61x | 0.00e+00 |
| vector | vector | VIRTUAL8 | 10,000,000 | 28.99 | 35.86 | 1.60x | 0.72x | 0.70x | 0.00e+00 |
| numpy | numpy | NUM | 10,000,000 | 46.28 | 25.78 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | kernel | SERIAL | 100,000,000 | 507.14 | 300.94 | 1.19x | 1.27x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 100,000,000 | 216.22 | 469.25 | 2.79x | 0.81x | 0.64x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 100,000,000 | 231.62 | 441.57 | 2.60x | 0.86x | 0.68x | 0.00e+00 |
| vector | vector | SERIAL | 100,000,000 | 463.28 | 408.84 | 1.30x | 0.93x | 0.74x | 0.00e+00 |
| vector | vector | PLATFORM8 | 100,000,000 | 249.40 | 389.91 | 2.42x | 0.98x | 0.77x | 0.00e+00 |
| vector | vector | VIRTUAL8 | 100,000,000 | 244.82 | 503.27 | 2.46x | 0.76x | 0.60x | 0.00e+00 |
| numpy | numpy | NUM | 100,000,000 | 602.89 | 381.43 | 1.00x | 1.00x | - | 0.00e+00 |

## mul

| Family | Variant | Mode | n | wall ms | cpu ms | wall/NumPy | cpu/NumPy | cpu/scalar-serial | max abs |
|---|---|---|---:|---:|---:|---:|---:|---:|---:|
| scalar | kernel | SERIAL | 1,000,000 | 12.33 | 4.45 | 0.44x | 0.54x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 1,000,000 | 16.36 | 10.29 | 0.34x | 0.23x | 0.43x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 1,000,000 | 5.91 | 6.06 | 0.93x | 0.40x | 0.73x | 0.00e+00 |
| vector | vector | SERIAL | 1,000,000 | 13.28 | 7.55 | 0.41x | 0.32x | 0.59x | 0.00e+00 |
| vector | vector | PLATFORM8 | 1,000,000 | 3.74 | 3.69 | 1.47x | 0.65x | 1.20x | 0.00e+00 |
| vector | vector | VIRTUAL8 | 1,000,000 | 7.45 | 5.46 | 0.74x | 0.44x | 0.82x | 0.00e+00 |
| numpy | numpy | NUM | 1,000,000 | 5.48 | 2.42 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | kernel | SERIAL | 10,000,000 | 102.39 | 26.82 | 0.47x | 1.06x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 10,000,000 | 37.12 | 46.85 | 1.29x | 0.61x | 0.57x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 10,000,000 | 33.79 | 32.12 | 1.42x | 0.88x | 0.83x | 0.00e+00 |
| vector | vector | SERIAL | 10,000,000 | 58.77 | 56.73 | 0.82x | 0.50x | 0.47x | 0.00e+00 |
| vector | vector | PLATFORM8 | 10,000,000 | 32.25 | 52.55 | 1.49x | 0.54x | 0.51x | 0.00e+00 |
| vector | vector | VIRTUAL8 | 10,000,000 | 30.08 | 24.26 | 1.59x | 1.17x | 1.11x | 0.00e+00 |
| numpy | numpy | NUM | 10,000,000 | 47.95 | 28.39 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | kernel | SERIAL | 100,000,000 | 493.91 | 354.50 | 0.87x | 0.93x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 100,000,000 | 223.75 | 356.58 | 1.93x | 0.92x | 0.99x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 100,000,000 | 194.37 | 524.35 | 2.22x | 0.63x | 0.68x | 0.00e+00 |
| vector | vector | SERIAL | 100,000,000 | 397.33 | 378.76 | 1.09x | 0.87x | 0.94x | 0.00e+00 |
| vector | vector | PLATFORM8 | 100,000,000 | 229.25 | 416.12 | 1.88x | 0.79x | 0.85x | 0.00e+00 |
| vector | vector | VIRTUAL8 | 100,000,000 | 162.97 | 654.61 | 2.65x | 0.50x | 0.54x | 0.00e+00 |
| numpy | numpy | NUM | 100,000,000 | 431.57 | 328.30 | 1.00x | 1.00x | - | 0.00e+00 |

## sqrt

| Family | Variant | Mode | n | wall ms | cpu ms | wall/NumPy | cpu/NumPy | cpu/scalar-serial | max abs |
|---|---|---|---:|---:|---:|---:|---:|---:|---:|
| scalar | kernel | SERIAL | 1,000,000 | 3.14 | 3.10 | 1.35x | 0.76x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 1,000,000 | 5.69 | 4.52 | 0.75x | 0.52x | 0.69x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 1,000,000 | 8.15 | 10.50 | 0.52x | 0.23x | 0.29x | 0.00e+00 |
| vector | vector | SERIAL | 1,000,000 | 15.44 | 4.45 | 0.28x | 0.53x | 0.70x | 0.00e+00 |
| vector | vector | PLATFORM8 | 1,000,000 | 3.63 | 3.16 | 1.17x | 0.75x | 0.98x | 0.00e+00 |
| vector | vector | VIRTUAL8 | 1,000,000 | 4.26 | 3.53 | 1.00x | 0.67x | 0.88x | 0.00e+00 |
| numpy | numpy | NUM | 1,000,000 | 4.25 | 2.37 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | kernel | SERIAL | 10,000,000 | 65.82 | 20.36 | 2.05x | 1.44x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 10,000,000 | 24.38 | 32.72 | 5.53x | 0.90x | 0.62x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 10,000,000 | 25.25 | 22.74 | 5.34x | 1.29x | 0.90x | 0.00e+00 |
| vector | vector | SERIAL | 10,000,000 | 30.52 | 29.34 | 4.42x | 1.00x | 0.69x | 0.00e+00 |
| vector | vector | PLATFORM8 | 10,000,000 | 33.98 | 29.95 | 3.97x | 0.98x | 0.68x | 0.00e+00 |
| vector | vector | VIRTUAL8 | 10,000,000 | 28.15 | 21.98 | 4.79x | 1.34x | 0.93x | 0.00e+00 |
| numpy | numpy | NUM | 10,000,000 | 134.88 | 29.41 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | kernel | SERIAL | 100,000,000 | 275.84 | 221.05 | 1.48x | 1.73x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 100,000,000 | 175.91 | 302.29 | 2.32x | 1.26x | 0.73x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 100,000,000 | 171.94 | 251.65 | 2.38x | 1.52x | 0.88x | 0.00e+00 |
| vector | vector | SERIAL | 100,000,000 | 329.06 | 260.49 | 1.24x | 1.47x | 0.85x | 0.00e+00 |
| vector | vector | PLATFORM8 | 100,000,000 | 171.24 | 315.59 | 2.39x | 1.21x | 0.70x | 0.00e+00 |
| vector | vector | VIRTUAL8 | 100,000,000 | 184.61 | 383.28 | 2.21x | 1.00x | 0.58x | 0.00e+00 |
| numpy | numpy | NUM | 100,000,000 | 408.50 | 382.03 | 1.00x | 1.00x | - | 0.00e+00 |

## Caveats

- Host load is recorded; wall medians are unreliable on a shared host.
- CPU time is process CPU: parallel modes sum all threads, so it measures total work, not per-core speedup.
- NumPy is single-threaded; parallel wall comparisons are not like-for-like.
- Vector API is incubating; compile/run with --add-modules jdk.incubator.vector.
