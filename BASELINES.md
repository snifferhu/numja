# Benchmark baselines

This repository keeps **immutable-ish baseline snapshots** for reproducing and
comparing Phase 1/2 performance work. A baseline is a git tag, not a copy of
the tree.

## Why tags, not archives

- A tag points at one commit: checkout, diff, and reproduce without duplicating code.
- An archive (zip of the tree) duplicates code, drifts from git, and makes diffs
  hard. Use archives only as *release artifacts generated from a tag*.
- Baseline tags use `v0.0.x`. They are **not** package releases; the release
  workflow skips `v0.0.*`.

## Baseline table

| Tag | Tag commit | Code commit | Date | Status | Scope |
|---|---|---|---|---|---|
| `v0.0.1` | `b1ee4be` | `f97b702` | 2026-12-09 | superseded by `v0.0.2` | Phase 2 A preallocated-output API; 21 tests; task A review: 需改 (F1–F3 open) |
| `v0.0.2` | `139767e` | `8f078b6` | 2026-12-09 | superseded by `v0.0.3` | F1–F3 rework: design piece recorded, alias `out==b` test, evidence re-stamped |
| `v0.0.3` | `da779ef` | `da779ef` | 2026-12-10 | **accepted baseline** (user, 2026-12-10) | Phase 2 B: blocked/pairwise mean/var (default), exp vectorization via `VectorOperators.EXP` (2.2x NumPy), TornadoVM removed (native = Panama FFM), FFM experiment track; 21 tests + 36/36 NumPy correctness |

> The tag points at the commit that **contains the evidence**. The evidence header's
> `Git commit` is the code commit; it is the parent of the evidence commit by construction.

## Reproduce a baseline

```bash
git checkout v0.0.1
export JAVA_HOME=/opt/java25   # JDK 22+ required; this machine uses 25
./test/run-all.sh              # unit + NumPy correctness + full JMH
./test/run-all.sh --skip-benchmark  # fast: unit + correctness only
```

The harness records the JDK, NumPy, CPU and git commit in
`test/results/environment.json`; benchmark results go to
`test/results/benchmark.md` / `benchmark.csv`.

## Compare two baselines

- Results are committed, so you can diff them directly:
  `git diff v0.0.1 v0.0.2 -- test/results/benchmark.csv`
- For a same-machine, same-day comparison, check out each tag in turn and run
  `./test/run-all.sh`; compare `test/results/benchmark.csv` per (impl, op, n).
- JMH settings are intentionally short (one fork, one warm-up, two short
  measurement iterations); treat small differences as noise and repeat runs.

## Rules

- Never move an existing baseline tag; create a new `v0.0.x` tag instead.
- Each baseline commit must include the tests/benchmark harness used to produce
  its results.
- A baseline tag is a **comparison point**, not an acceptance verdict; review
  and user adjudication are separate.
