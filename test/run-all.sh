#!/usr/bin/env bash
set -euo pipefail

TEST_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
source "$TEST_DIR/../scripts/env.sh"

QUICK=""
SKIP_BENCH=0
for arg in "$@"; do
  case "$arg" in
    --quick)
      QUICK="--quick"
      ;;
    --skip-benchmark)
      SKIP_BENCH=1
      ;;
    -h|--help)
      cat <<'EOF'
Usage: test/run-all.sh [--quick]

Runs:
  1. JUnit unit tests (mvn test)
  2. Cross-language correctness tests against NumPy
  3. JMH + NumPy benchmark (three Java representations)

--quick            shorter benchmark (tiers up to 1e6, one iteration)
--skip-benchmark   run unit + correctness tests only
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

if (( SKIP_BENCH == 0 )); then
  echo "==> Build JMH classpath"
  mvn -B -q "${REPO_ARGS[@]}" test-compile dependency:build-classpath \
    -Dmdep.outputFile=target/bench-classpath.txt -Dmdep.includeScope=test

  echo "==> Benchmark vs NumPy (JMH)"
  python3 test/numpy/benchmark.py --repo-root "$PROJECT_ROOT" --java-home "$JAVA_HOME" \
    --classpath-file target/bench-classpath.txt $QUICK
fi

echo
echo "Results written to test/results/:"
ls -1 test/results/
