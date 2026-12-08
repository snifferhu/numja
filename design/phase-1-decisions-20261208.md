# Phase 1 — Decision Record

**Status:** ratified 2026-12-08 · **Scope:** Phase 1 (CPU-only reference implementation)
**Context:** Phase 1 scope is defined in the [README](../README.md) roadmap.

This record captures the Phase 1 design decisions, the alternatives that were
rejected, and the conditions under which each decision should be revisited.

---

## Decisions

| # | Area | Decision |
|---|---|---|
| 1 | Public API form | Static utility API over `double[]` (`NumjaMath`, `CloudModel`). No array wrapper type in Phase 1. |
| 2 | Memory representation | Ship the public `double[]` API and implement experimental preallocated `double[]` + off-heap `MemorySegment` kernels for comparison. Off-heap is internal, not public API. |
| 3 | Benchmark method | JMH for the Java side (three representations), median wall-clock timing for NumPy in a separate process. |
| 4 | Numerical tolerance | Element-wise checks pass when `np.allclose(reference, actual, rtol=1e-12, atol=1e-6)`, i.e. `|delta| <= 1e-6 + 1e-12 * |ref|`; reports list both max abs and max rel error. |
| 5 | CI / release | GitHub Actions CI on push and pull request; tag-triggered release workflow attaches the bundle to a GitHub Release. |
| 6 | Design documentation | Design records are public under `design/`. |

### Derived decision

Using `MemorySegment` relies on the final Panama FFM API, which was finalized
in JDK 22. The build baseline is therefore **JDK 22+**, raised from the earlier
JDK 21 target. This is a consequence of decision 2, not an independent choice.

---

## Rejected alternatives

| Candidate | Why rejected | Revisit when |
|---|---|---|
| Full NumPy API in Phase 1 | Negative ROI; full compatibility is a later phase | A later phase scopes full compatibility |
| GPU support in Phase 1 | No CPU baseline yet; transfer costs can erase gains | Phase 2 has a measured baseline |
| Forking the JVM / TornadoVM | Prior attempts died; maintenance becomes mandatory | A later phase proves it is the only viable path |
| LLM-generated design blueprint for NumPy | Descriptions and runtime behaviour live on different semantic levels | Semantic and behavioural checks both pass |
| `MemorySegment` as the public API | Lifecycle and API complexity with no Phase 1 benefit | Off-heap wins the representation benchmark and a safe lifecycle can be exposed |
| Array wrapper type in Phase 1 | Widens the API surface for little Phase 1 value | A spike shows source-compatible evolution |
| NumPy-compatible RNG in Phase 1 | Moment comparison is sufficient for the benchmark | Sample-level reproducibility is required |
| JMH before the first baseline | Dependency and setup cost before any numbers existed | Now adopted (decision 3) |
| CI / Maven Central earlier | Not part of Phase 1 acceptance | Now adopted for CI (decision 5); Central deferred |

---

## Re-affirmation conditions

- **Public API form** stays `double[]` unless a Phase 2 spike shows GPU buffers
  force a breaking change; a breaking change would be recorded as a new decision.
- **Off-heap becomes public** only if it wins the representation benchmark and a
  safe ownership/lifecycle API can be exposed.
- **JMH settings** (one fork, one warm-up, two short iterations) are revisited if
  run-to-run variance changes the crossover conclusion.
- **Dual tolerance** is revisited if ULP analysis finds a gap between the
  absolute and relative thresholds.

---

## Evidence

- [Correctness report](../test/results/correctness.md)
- [Benchmark report](../test/results/benchmark.md)
- [Unit tests](../test/results/unit-tests.md)
- [Environment](../test/results/environment.json)

The benchmark report compares:

- public allocating `double[]` API,
- preallocated `double[]` kernels,
- preallocated off-heap `MemorySegment` kernels,
- NumPy, measured separately.

Results are machine-specific and methodological caveats are listed in the
benchmark report.
