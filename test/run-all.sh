#!/usr/bin/env bash
set -euo pipefail

TEST_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
source "$TEST_DIR/../scripts/env.sh"

QUICK=""
for arg in "$@"; do
  case "$arg" in
    --quick)
      QUICK="--quick"
      ;;
    -h|--help)
      cat <<'EOF'
Usage: test/run-all.sh [--quick]

Runs:
  1. JUnit unit tests (mvn test)
  2. Cross-language correctness tests against NumPy
  3. Latency benchmark against NumPy

--quick  shorter benchmark (tiers up to 1e6, one repetition)
EOF
      exit 0
      ;;
    *)
      die "unknown option: $arg"
      ;;
  esac
done

require_maven
require_python
JAVA_HOME="$(resolve_java_home)"
export JAVA_HOME
REPO_ARGS=()
while IFS= read -r arg; do
  [[ -n "$arg" ]] && REPO_ARGS+=("$arg")
done < <(maven_repo_args "$PROJECT_ROOT/.m2-repo")

cd "$PROJECT_ROOT"
mkdir -p test/results

echo "==> Unit tests"
mvn -B "${REPO_ARGS[@]}" test

{
  echo "# Unit tests"
  echo
  echo '```'
  for report in target/surefire-reports/*.txt; do
    [[ -f "$report" ]] || continue
    echo "== $(basename "$report" .txt)"
    grep -E '^Tests run:' "$report" || true
  done
  echo '```'
} > test/results/unit-tests.md

echo "==> Correctness vs NumPy"
python3 test/numpy/correctness.py --repo-root "$PROJECT_ROOT" --java-home "$JAVA_HOME"

echo "==> Benchmark vs NumPy"
python3 test/numpy/benchmark.py --repo-root "$PROJECT_ROOT" --java-home "$JAVA_HOME" $QUICK

echo
echo "Results written to test/results/:"
ls -1 test/results/
