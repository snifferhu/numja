# Heavy orthogonal experiment: Java scalar/vector x parallel modes vs NumPy

- Generated: 2026-12-10T12:35:18+08:00
- Git commit: 57dad30
- Java: java version "25.0.1" 2025-10-21 LTS
- NumPy: 2.4.6
- CPU: Intel(R) Core(TM) i7-7700HQ CPU @ 2.80GHz (8 cores)
- Host load: 2.53 -> 2.70; governor powersave, freq 3506242
- wall = elapsed; cpu = process CPU (sums all threads for parallel modes).
- Modes: SERIAL; PLATFORM8 (8 platform threads, 64 chunks); VIRTUAL8 (virtual threads, 64 chunks).
- Vector = JDK Vector API (incubator); vector exp not run.

## mean

| Family | Variant | Mode | n | wall ms | cpu ms | wall/NumPy | cpu/NumPy | cpu/scalar-serial | max abs |
|---|---|---|---:|---:|---:|---:|---:|---:|---:|
| scalar | compensated | SERIAL | 1,000,000 | 1.86 | 1.83 | 0.23x | 0.23x | 1.00x | 0.00e+00 |
| scalar | compensated | PLATFORM8 | 1,000,000 | 0.64 | 2.77 | 0.67x | 0.15x | 0.66x | 3.33e-16 |
| scalar | compensated | VIRTUAL8 | 1,000,000 | 0.70 | 3.32 | 0.61x | 0.13x | 0.55x | 3.33e-16 |
| scalar | pairwise | SERIAL | 1,000,000 | 1.08 | 1.02 | 0.39x | 0.42x | 1.79x | 0.00e+00 |
| scalar | pairwise | PLATFORM8 | 1,000,000 | 0.62 | 2.40 | 0.69x | 0.18x | 0.76x | 3.33e-16 |
| scalar | pairwise | VIRTUAL8 | 1,000,000 | 0.71 | 2.97 | 0.60x | 0.14x | 0.62x | 3.33e-16 |
| scalar | blocked8 | SERIAL | 1,000,000 | 1.34 | 1.30 | 0.32x | 0.33x | 1.41x | 3.11e-15 |
| scalar | blocked8 | PLATFORM8 | 1,000,000 | 2.59 | 15.32 | 0.17x | 0.03x | 0.12x | 2.22e-16 |
| scalar | blocked8 | VIRTUAL8 | 1,000,000 | 3.07 | 16.22 | 0.14x | 0.03x | 0.11x | 2.22e-16 |
| vector | vector | SERIAL | 1,000,000 | 0.54 | 0.51 | 0.79x | 0.84x | 3.62x | 9.99e-16 |
| vector | vector | PLATFORM8 | 1,000,000 | 0.72 | 2.14 | 0.59x | 0.20x | 0.86x | 4.77e-15 |
| vector | vector | VIRTUAL8 | 1,000,000 | 0.83 | 2.66 | 0.51x | 0.16x | 0.69x | 4.77e-15 |
| numpy | numpy | NUM | 1,000,000 | 0.43 | 0.43 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | compensated | SERIAL | 10,000,000 | 17.15 | 17.12 | 0.27x | 0.27x | 1.00x | 0.00e+00 |
| scalar | compensated | PLATFORM8 | 10,000,000 | 3.37 | 22.84 | 1.36x | 0.20x | 0.75x | 1.11e-16 |
| scalar | compensated | VIRTUAL8 | 10,000,000 | 3.73 | 23.67 | 1.23x | 0.19x | 0.72x | 1.11e-16 |
| scalar | pairwise | SERIAL | 10,000,000 | 9.72 | 9.67 | 0.47x | 0.47x | 1.77x | 1.11e-16 |
| scalar | pairwise | PLATFORM8 | 10,000,000 | 3.27 | 20.32 | 1.40x | 0.23x | 0.84x | 1.11e-16 |
| scalar | pairwise | VIRTUAL8 | 10,000,000 | 3.54 | 19.25 | 1.29x | 0.24x | 0.89x | 1.11e-16 |
| scalar | blocked8 | SERIAL | 10,000,000 | 7.88 | 7.83 | 0.58x | 0.59x | 2.19x | 3.33e-15 |
| scalar | blocked8 | PLATFORM8 | 10,000,000 | 3.32 | 20.63 | 1.38x | 0.22x | 0.83x | 0.00e+00 |
| scalar | blocked8 | VIRTUAL8 | 10,000,000 | 3.30 | 21.24 | 1.39x | 0.22x | 0.81x | 0.00e+00 |
| vector | vector | SERIAL | 10,000,000 | 5.12 | 5.10 | 0.89x | 0.90x | 3.36x | 8.54e-14 |
| vector | vector | PLATFORM8 | 10,000,000 | 3.15 | 18.76 | 1.45x | 0.24x | 0.91x | 7.72e-14 |
| vector | vector | VIRTUAL8 | 10,000,000 | 3.26 | 18.85 | 1.41x | 0.24x | 0.91x | 7.72e-14 |
| numpy | numpy | NUM | 10,000,000 | 4.58 | 4.58 | 1.00x | 1.00x | - | 0.00e+00 |

## var

| Family | Variant | Mode | n | wall ms | cpu ms | wall/NumPy | cpu/NumPy | cpu/scalar-serial | max abs |
|---|---|---|---:|---:|---:|---:|---:|---:|---:|
| scalar | compensated | SERIAL | 1,000,000 | 3.53 | 3.50 | 0.73x | 0.73x | 1.00x | 0.00e+00 |
| scalar | compensated | PLATFORM8 | 1,000,000 | 1.50 | 5.87 | 1.71x | 0.44x | 0.60x | 2.78e-17 |
| scalar | compensated | VIRTUAL8 | 1,000,000 | 1.50 | 6.41 | 1.71x | 0.40x | 0.55x | 2.78e-17 |
| scalar | pairwise | SERIAL | 1,000,000 | 4.30 | 4.28 | 0.60x | 0.60x | 0.82x | 0.00e+00 |
| scalar | pairwise | PLATFORM8 | 1,000,000 | 2.54 | 13.82 | 1.01x | 0.19x | 0.25x | 2.78e-17 |
| scalar | pairwise | VIRTUAL8 | 1,000,000 | 1.15 | 5.37 | 2.24x | 0.48x | 0.65x | 2.78e-17 |
| scalar | welford | SERIAL | 1,000,000 | 7.45 | 7.41 | 0.34x | 0.35x | 0.47x | 1.67e-15 |
| scalar | welford | PLATFORM8 | 1,000,000 | 1.36 | 7.43 | 1.89x | 0.35x | 0.47x | 6.94e-17 |
| scalar | welford | VIRTUAL8 | 1,000,000 | 1.70 | 7.92 | 1.51x | 0.32x | 0.44x | 6.94e-17 |
| vector | vector | SERIAL | 1,000,000 | 1.34 | 1.29 | 1.92x | 1.99x | 2.70x | 1.79e-15 |
| vector | vector | PLATFORM8 | 1,000,000 | 1.25 | 4.04 | 2.05x | 0.64x | 0.87x | 1.19e-15 |
| vector | vector | VIRTUAL8 | 1,000,000 | 2.51 | 4.40 | 1.02x | 0.58x | 0.79x | 1.19e-15 |
| numpy | numpy | NUM | 1,000,000 | 2.57 | 2.57 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | compensated | SERIAL | 10,000,000 | 34.01 | 33.99 | 0.82x | 0.82x | 1.00x | 0.00e+00 |
| scalar | compensated | PLATFORM8 | 10,000,000 | 7.89 | 47.43 | 3.52x | 0.59x | 0.72x | 1.39e-17 |
| scalar | compensated | VIRTUAL8 | 10,000,000 | 8.62 | 46.40 | 3.22x | 0.60x | 0.73x | 1.39e-17 |
| scalar | pairwise | SERIAL | 10,000,000 | 20.25 | 20.22 | 1.37x | 1.37x | 1.68x | 1.39e-17 |
| scalar | pairwise | PLATFORM8 | 10,000,000 | 6.23 | 43.65 | 4.46x | 0.64x | 0.78x | 1.39e-17 |
| scalar | pairwise | VIRTUAL8 | 10,000,000 | 6.38 | 41.89 | 4.35x | 0.66x | 0.81x | 1.39e-17 |
| scalar | welford | SERIAL | 10,000,000 | 70.55 | 70.50 | 0.39x | 0.39x | 0.48x | 3.19e-15 |
| scalar | welford | PLATFORM8 | 10,000,000 | 9.70 | 69.19 | 2.86x | 0.40x | 0.49x | 1.25e-16 |
| scalar | welford | VIRTUAL8 | 10,000,000 | 10.25 | 69.18 | 2.71x | 0.40x | 0.49x | 1.25e-16 |
| vector | vector | SERIAL | 10,000,000 | 10.63 | 10.60 | 2.61x | 2.62x | 3.21x | 3.00e-15 |
| vector | vector | PLATFORM8 | 10,000,000 | 5.83 | 40.42 | 4.77x | 0.69x | 0.84x | 2.64e-15 |
| vector | vector | VIRTUAL8 | 10,000,000 | 6.20 | 38.16 | 4.48x | 0.73x | 0.89x | 2.64e-15 |
| numpy | numpy | NUM | 10,000,000 | 27.76 | 27.76 | 1.00x | 1.00x | - | 0.00e+00 |

## exp

| Family | Variant | Mode | n | wall ms | cpu ms | wall/NumPy | cpu/NumPy | cpu/scalar-serial | max abs |
|---|---|---|---:|---:|---:|---:|---:|---:|---:|
| scalar | kernel | SERIAL | 1,000,000 | 12.74 | 12.71 | 0.99x | 0.99x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 1,000,000 | 2.04 | 13.83 | 6.17x | 0.91x | 0.92x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 1,000,000 | 2.16 | 14.24 | 5.82x | 0.88x | 0.89x | 0.00e+00 |
| numpy | numpy | NUM | 1,000,000 | 12.59 | 12.59 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | kernel | SERIAL | 10,000,000 | 94.40 | 94.38 | 1.48x | 1.48x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 10,000,000 | 18.46 | 134.96 | 7.55x | 1.03x | 0.70x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 10,000,000 | 18.60 | 135.08 | 7.49x | 1.03x | 0.70x | 0.00e+00 |
| numpy | numpy | NUM | 10,000,000 | 139.32 | 139.23 | 1.00x | 1.00x | - | 0.00e+00 |

## add

| Family | Variant | Mode | n | wall ms | cpu ms | wall/NumPy | cpu/NumPy | cpu/scalar-serial | max abs |
|---|---|---|---:|---:|---:|---:|---:|---:|---:|
| scalar | kernel | SERIAL | 1,000,000 | 4.20 | 4.15 | 0.28x | 0.28x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 1,000,000 | 1.30 | 7.92 | 0.91x | 0.15x | 0.52x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 1,000,000 | 1.44 | 8.65 | 0.82x | 0.14x | 0.48x | 0.00e+00 |
| vector | vector | SERIAL | 1,000,000 | 4.00 | 3.94 | 0.29x | 0.30x | 1.05x | 0.00e+00 |
| vector | vector | PLATFORM8 | 1,000,000 | 1.50 | 5.41 | 0.79x | 0.22x | 0.77x | 0.00e+00 |
| vector | vector | VIRTUAL8 | 1,000,000 | 2.69 | 9.61 | 0.44x | 0.12x | 0.43x | 0.00e+00 |
| numpy | numpy | NUM | 1,000,000 | 1.18 | 1.18 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | kernel | SERIAL | 10,000,000 | 13.69 | 13.63 | 1.97x | 1.98x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 10,000,000 | 11.59 | 83.87 | 2.33x | 0.32x | 0.16x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 10,000,000 | 11.94 | 79.81 | 2.26x | 0.34x | 0.17x | 0.00e+00 |
| vector | vector | SERIAL | 10,000,000 | 19.94 | 19.81 | 1.35x | 1.36x | 0.69x | 0.00e+00 |
| vector | vector | PLATFORM8 | 10,000,000 | 11.81 | 82.23 | 2.28x | 0.33x | 0.17x | 0.00e+00 |
| vector | vector | VIRTUAL8 | 10,000,000 | 12.85 | 74.41 | 2.10x | 0.36x | 0.18x | 0.00e+00 |
| numpy | numpy | NUM | 10,000,000 | 26.98 | 26.98 | 1.00x | 1.00x | - | 0.00e+00 |

## mul

| Family | Variant | Mode | n | wall ms | cpu ms | wall/NumPy | cpu/NumPy | cpu/scalar-serial | max abs |
|---|---|---|---:|---:|---:|---:|---:|---:|---:|
| scalar | kernel | SERIAL | 1,000,000 | 1.52 | 1.47 | 0.94x | 0.97x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 1,000,000 | 1.40 | 7.30 | 1.01x | 0.19x | 0.20x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 1,000,000 | 1.44 | 8.71 | 0.99x | 0.16x | 0.17x | 0.00e+00 |
| vector | vector | SERIAL | 1,000,000 | 3.79 | 3.73 | 0.37x | 0.38x | 0.39x | 0.00e+00 |
| vector | vector | PLATFORM8 | 1,000,000 | 1.47 | 6.33 | 0.97x | 0.22x | 0.23x | 0.00e+00 |
| vector | vector | VIRTUAL8 | 1,000,000 | 2.02 | 5.78 | 0.70x | 0.25x | 0.25x | 0.00e+00 |
| numpy | numpy | NUM | 1,000,000 | 1.42 | 1.42 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | kernel | SERIAL | 10,000,000 | 12.94 | 12.85 | 1.68x | 1.69x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 10,000,000 | 12.04 | 69.46 | 1.81x | 0.31x | 0.19x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 10,000,000 | 11.63 | 81.00 | 1.87x | 0.27x | 0.16x | 0.00e+00 |
| vector | vector | SERIAL | 10,000,000 | 13.76 | 13.72 | 1.58x | 1.59x | 0.94x | 0.00e+00 |
| vector | vector | PLATFORM8 | 10,000,000 | 13.00 | 79.48 | 1.67x | 0.27x | 0.16x | 0.00e+00 |
| vector | vector | VIRTUAL8 | 10,000,000 | 13.00 | 59.70 | 1.67x | 0.36x | 0.22x | 0.00e+00 |
| numpy | numpy | NUM | 10,000,000 | 21.74 | 21.76 | 1.00x | 1.00x | - | 0.00e+00 |

## sqrt

| Family | Variant | Mode | n | wall ms | cpu ms | wall/NumPy | cpu/NumPy | cpu/scalar-serial | max abs |
|---|---|---|---:|---:|---:|---:|---:|---:|---:|
| scalar | kernel | SERIAL | 1,000,000 | 1.20 | 1.18 | 0.90x | 0.92x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 1,000,000 | 1.02 | 5.27 | 1.07x | 0.21x | 0.22x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 1,000,000 | 1.10 | 5.51 | 0.98x | 0.20x | 0.21x | 0.00e+00 |
| vector | vector | SERIAL | 1,000,000 | 2.48 | 2.46 | 0.44x | 0.44x | 0.48x | 0.00e+00 |
| vector | vector | PLATFORM8 | 1,000,000 | 2.91 | 4.01 | 0.37x | 0.27x | 0.29x | 0.00e+00 |
| vector | vector | VIRTUAL8 | 1,000,000 | 1.08 | 6.21 | 1.00x | 0.17x | 0.19x | 0.00e+00 |
| numpy | numpy | NUM | 1,000,000 | 1.08 | 1.08 | 1.00x | 1.00x | - | 0.00e+00 |
| scalar | kernel | SERIAL | 10,000,000 | 10.67 | 10.61 | 1.38x | 1.39x | 1.00x | 0.00e+00 |
| scalar | kernel | PLATFORM8 | 10,000,000 | 8.80 | 56.65 | 1.67x | 0.26x | 0.19x | 0.00e+00 |
| scalar | kernel | VIRTUAL8 | 10,000,000 | 8.56 | 61.94 | 1.72x | 0.24x | 0.17x | 0.00e+00 |
| vector | vector | SERIAL | 10,000,000 | 11.22 | 11.20 | 1.31x | 1.31x | 0.95x | 0.00e+00 |
| vector | vector | PLATFORM8 | 10,000,000 | 8.84 | 62.13 | 1.66x | 0.24x | 0.17x | 0.00e+00 |
| vector | vector | VIRTUAL8 | 10,000,000 | 8.96 | 62.77 | 1.64x | 0.23x | 0.17x | 0.00e+00 |
| numpy | numpy | NUM | 10,000,000 | 14.71 | 14.72 | 1.00x | 1.00x | - | 0.00e+00 |

## Caveats

- Host load is recorded; wall medians are unreliable on a shared host.
- CPU time is process CPU: parallel modes sum all threads, so it measures total work, not per-core speedup.
- NumPy is single-threaded; parallel wall comparisons are not like-for-like.
- Vector API is incubating; compile/run with --add-modules jdk.incubator.vector.
