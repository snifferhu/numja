#!/usr/bin/env python3
"""Cross-language correctness tests: numja (Java) vs NumPy (Python).

For deterministic inputs generated here, NumPy is the reference. The Java
implementation is executed through the test-scope CompareMain runner, and its
binary outputs are compared element-wise. Random generators cannot be compared
element-wise (different algorithms), so randn and the forward cloud generator
are checked statistically instead.
"""

from __future__ import annotations

import argparse
import math
import subprocess
import sys
from pathlib import Path

import numpy as np

sys.path.insert(0, str(Path(__file__).resolve().parent))
import env as env_mod  # noqa: E402

ATOL = 1e-6
RTOL = 1e-12
CLOUD_N = 1_000_000
RANDN_N = 1_000_000
FORWARD_EX, FORWARD_EN, FORWARD_HE = 5.0, 1.5, 0.3
FORWARD_SEED = 20261208


def write_bin(path: Path, values: np.ndarray) -> None:
    values.astype("<f8").tofile(path)


def read_bin(path: Path) -> np.ndarray:
    return np.fromfile(path, dtype="<f8")


def make_inputs(data_dir: Path, n: int) -> dict:
    data_dir.mkdir(parents=True, exist_ok=True)
    rng = np.random.default_rng(20261208 + n)

    sqrt_in = rng.uniform(0.0, 1000.0, n)
    exp_in = rng.uniform(-15.0, 15.0, n)
    add_a = rng.uniform(-100.0, 100.0, n)
    add_b = rng.uniform(-100.0, 100.0, n)
    sub_a = rng.uniform(-100.0, 100.0, n)
    sub_b = rng.uniform(-100.0, 100.0, n)
    mul_a = rng.uniform(-100.0, 100.0, n)
    mul_b = rng.uniform(-100.0, 100.0, n)
    div_a = rng.uniform(-100.0, 100.0, n)
    div_b = rng.uniform(0.5, 2.0, n) * rng.choice([-1.0, 1.0], n)
    pow_a = rng.uniform(0.1, 10.0, n)
    pow_b = rng.uniform(-3.0, 3.0, n)
    mean_in = rng.uniform(-100.0, 100.0, n)
    var_in = rng.uniform(-100.0, 100.0, n)

    write_bin(data_dir / "sqrt_in.bin", sqrt_in)
    write_bin(data_dir / "exp_in.bin", exp_in)
    for name, a, b in [
        ("add", add_a, add_b),
        ("sub", sub_a, sub_b),
        ("mul", mul_a, mul_b),
        ("div", div_a, div_b),
        ("pow", pow_a, pow_b),
    ]:
        write_bin(data_dir / (name + "_a.bin"), a)
        write_bin(data_dir / (name + "_b.bin"), b)
    write_bin(data_dir / "mean_in.bin", mean_in)
    write_bin(data_dir / "var_in.bin", var_in)

    (data_dir / "randn_n.txt").write_text(str(RANDN_N), encoding="utf-8")
    (data_dir / "randn_seed.txt").write_text("20261208", encoding="utf-8")
    (data_dir / "forward_params.txt").write_text(
        str(FORWARD_EX) + " " + str(FORWARD_EN) + " " + str(FORWARD_HE)
        + " " + str(CLOUD_N) + " " + str(FORWARD_SEED),
        encoding="utf-8",
    )
    write_bin(data_dir / "cloud_samples.bin", rng.normal(5.0, 2.0, CLOUD_N))

    return {
        "sqrt": np.sqrt(sqrt_in),
        "exp": np.exp(exp_in),
        "add": add_a + add_b,
        "sub": sub_a - sub_b,
        "mul": mul_a * mul_b,
        "div": div_a / div_b,
        "pow": np.power(pow_a, pow_b),
        "mean": np.array([mean_in.mean()]),
        "var": np.array([var_in.var(ddof=1)]),
    }


def run_java(repo_root: Path, java_home: str | None, data_dir: Path) -> None:
    java = str(Path(java_home) / "bin" / "java") if java_home else "java"
    separator = ";" if sys.platform.startswith("win") else ":"
    classpath = (
        str(repo_root / "target" / "classes")
        + separator
        + str(repo_root / "target" / "test-classes")
    )
    command = [
        java,
        "--add-modules",
        "jdk.incubator.vector",
        "-cp",
        classpath,
        "io.github.snifferhu.numja.compare.CompareMain",
        str(data_dir),
    ]
    result = subprocess.run(command, capture_output=True, text=True)
    if result.returncode != 0:
        raise RuntimeError(
            "CompareMain failed (run 'mvn test-compile' first):\n"
            + result.stdout
            + result.stderr
        )


def elementwise_result(op: str, n: int, reference: np.ndarray, actual: np.ndarray) -> dict:
    if reference.shape != actual.shape:
        return {
            "op": op,
            "n": n,
            "kind": "elementwise",
            "max_abs_error": None,
            "pass": False,
            "note": "shape mismatch: " + str(reference.shape) + " vs " + str(actual.shape),
        }
    difference = np.abs(reference - actual)
    max_abs = float(np.nanmax(difference)) if difference.size else 0.0
    denominator = np.abs(reference)
    nonzero = denominator > 0.0
    max_rel = (
        float(np.nanmax(difference[nonzero] / denominator[nonzero]))
        if np.any(nonzero)
        else 0.0
    )
    finite = bool(np.all(np.isfinite(actual)))
    close = bool(np.allclose(reference, actual, rtol=RTOL, atol=ATOL, equal_nan=False))
    return {
        "op": op,
        "n": n,
        "kind": "elementwise",
        "max_abs_error": max_abs,
        "max_rel_error": max_rel,
        "pass": bool(close and finite),
        "note": "" if finite else "non-finite values in Java output",
    }


def randn_result(java_out: np.ndarray, reference: np.ndarray) -> dict:
    mean = float(java_out.mean())
    std = float(java_out.std(ddof=1))
    ref_mean = float(reference.mean())
    ref_std = float(reference.std(ddof=1))
    ok = (
        bool(np.all(np.isfinite(java_out)))
        and abs(mean - ref_mean) < 0.01
        and abs(std - ref_std) < 0.02
    )
    return {
        "op": "randn",
        "n": int(java_out.size),
        "kind": "statistical",
        "mean": mean,
        "std": std,
        "reference_mean": ref_mean,
        "reference_std": ref_std,
        "pass": ok,
        "note": "moments vs NumPy: |dmean| < 0.01, |dstd| < 0.02",
    }


def numpy_forward(ex: float, en: float, he: float, n: int, rng) -> np.ndarray:
    en_prime = en + he * rng.standard_normal(n)
    return ex + np.abs(en_prime) * rng.standard_normal(n)


def forward_result(samples: np.ndarray, reference: np.ndarray) -> dict:
    mean = float(samples.mean())
    variance = float(samples.var(ddof=1))
    ref_mean = float(reference.mean())
    ref_variance = float(reference.var(ddof=1))
    ok = (
        bool(np.all(np.isfinite(samples)))
        and abs(mean - ref_mean) < 0.02
        and abs(variance - ref_variance) / ref_variance < 0.03
    )
    return {
        "op": "forward_cloud",
        "n": int(samples.size),
        "kind": "statistical",
        "mean": mean,
        "variance": variance,
        "reference_mean": ref_mean,
        "reference_variance": ref_variance,
        "pass": ok,
        "note": "moments vs NumPy: |dmean| < 0.02, |dvar|/var < 0.03",
    }


def backward_result(samples: np.ndarray, actual: np.ndarray) -> dict:
    ex = float(samples.mean())
    en = float(math.sqrt(math.pi / 2.0) * np.mean(np.abs(samples - ex)))
    variance = float(samples.var(ddof=1))
    he = float(math.sqrt(max(0.0, variance - en * en)))
    reference = np.array([ex, en, he])
    difference = np.abs(reference - actual)
    max_abs = float(np.max(difference))
    denominator = np.abs(reference)
    nonzero = denominator > 0.0
    max_rel = (
        float(np.max(difference[nonzero] / denominator[nonzero]))
        if np.any(nonzero)
        else 0.0
    )
    return {
        "op": "backward_cloud",
        "n": int(samples.size),
        "kind": "elementwise",
        "max_abs_error": max_abs,
        "max_rel_error": max_rel,
        "pass": bool(np.allclose(reference, actual, rtol=RTOL, atol=ATOL, equal_nan=False)),
        "note": "Ex/En/He recovered from identical samples",
    }


def render_markdown(results: list[dict], environment: dict, out: Path) -> None:
    commit = environment.get("git_commit") or "(none)"
    lines = [
        "# Correctness: numja vs NumPy",
        "",
        "- Generated: " + environment["generated_at"],
        "- Git commit: " + commit,
        "- Java: " + environment["java"],
        "- Python: " + environment["python"] + " / NumPy " + environment["numpy"],
        "- CPU: " + environment["cpu"] + " (" + str(environment["cpu_count"]) + " cores)",
        "- Tolerance: |delta| <= " + format(ATOL, "g") + " + " + format(RTOL, "g")
        + " * |reference| (np.allclose)",
        "",
        "## Element-wise (deterministic inputs)",
        "",
        "| Op | n | max abs | max rel | Pass |",
        "|---|---:|---:|---:|---|",
    ]
    for row in results:
        if row["kind"] != "elementwise":
            continue
        lines.append(
            "| " + row["op"] + " | " + format(row["n"], ",")
            + " | " + format(row["max_abs_error"], ".3e")
            + " | " + format(row["max_rel_error"], ".3e")
            + " | " + ("PASS" if row["pass"] else "FAIL") + " |"
        )
    lines += [
        "",
        "## Statistical (RNG-based; moments compared with NumPy)",
        "",
        "| Op | n | metric | Pass |",
        "|---|---:|---|---|",
    ]
    for row in results:
        if row["kind"] != "statistical":
            continue
        if row["op"] == "randn":
            metric = (
                "mean d=" + format(row["mean"] - row["reference_mean"], ".2e")
                + ", std d=" + format(row["std"] - row["reference_std"], ".2e")
            )
        else:
            metric = (
                "mean d=" + format(row["mean"] - row["reference_mean"], ".2e")
                + ", var rel d=" + format(
                    abs(row["variance"] - row["reference_variance"]) / row["reference_variance"],
                    ".2e",
                )
            )
        lines.append(
            "| " + row["op"] + " | " + format(row["n"], ",") + " | " + metric
            + " | " + ("PASS" if row["pass"] else "FAIL") + " |"
        )
    passed = sum(1 for row in results if row["pass"])
    lines += [
        "",
        "**" + str(passed) + "/" + str(len(results)) + " checks passed.**",
        "",
        "Element-wise checks compare the same deterministic inputs. Random generators",
        "(randn, forward cloud) are compared by their first two moments because NumPy",
        "and numja use different RNG algorithms.",
        "",
    ]
    out.write_text("\n".join(lines), encoding="utf-8")


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--repo-root", type=Path, default=Path(__file__).resolve().parents[2])
    parser.add_argument("--java-home", default=None)
    parser.add_argument("--sizes", type=int, nargs="+", default=[1_000, 10_000, 100_000])
    parser.add_argument("--data-dir", type=Path, default=None)
    parser.add_argument("--results-dir", type=Path, default=None)
    args = parser.parse_args()

    repo_root = args.repo_root.resolve()
    data_root = args.data_dir or (repo_root / "test" / "data")
    results_dir = args.results_dir or (repo_root / "test" / "results")
    results_dir.mkdir(parents=True, exist_ok=True)

    environment = env_mod.collect(repo_root, args.java_home)
    results: list[dict] = []

    reference_rng = np.random.default_rng(20261209)
    numpy_randn = reference_rng.standard_normal(RANDN_N)
    numpy_forward_samples = numpy_forward(
        FORWARD_EX, FORWARD_EN, FORWARD_HE, CLOUD_N, np.random.default_rng(20261210)
    )

    for n in args.sizes:
        data_dir = data_root / ("correctness-n" + str(n))
        references = make_inputs(data_dir, n)
        run_java(repo_root, args.java_home, data_dir)

        for op in ["sqrt", "exp", "add", "sub", "mul", "div", "pow"]:
            actual = read_bin(data_dir / ("out_" + op + ".bin"))
            results.append(elementwise_result(op, n, references[op], actual))

        results.append(elementwise_result("mean", n, references["mean"],
                                          read_bin(data_dir / "out_mean.bin")))
        results.append(elementwise_result("var", n, references["var"],
                                          read_bin(data_dir / "out_var.bin")))
        results.append(randn_result(read_bin(data_dir / "out_randn.bin"), numpy_randn))
        results.append(forward_result(read_bin(data_dir / "out_forward.bin"), numpy_forward_samples))
        results.append(backward_result(
            read_bin(data_dir / "cloud_samples.bin"),
            read_bin(data_dir / "out_cloud.bin"),
        ))

    passed = sum(1 for row in results if row["pass"])
    report = {
        "atol": ATOL,
        "rtol": RTOL,
        "environment": environment,
        "passed": passed,
        "total": len(results),
        "checks": results,
    }
    env_mod.write_json(results_dir / "correctness.json", report)
    render_markdown(results, environment, results_dir / "correctness.md")

    for row in results:
        if not row["pass"]:
            print("FAIL " + row["op"] + " n=" + str(row["n"]) + ": " + str(row))
    print(str(passed) + "/" + str(len(results)) + " correctness checks passed")
    return 0 if passed == len(results) else 1


if __name__ == "__main__":
    raise SystemExit(main())
