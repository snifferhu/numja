#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
source "$ROOT/scripts/env.sh"
JAVA_HOME="$(resolve_java_home)"
export JAVA_HOME
REPO_ARGS=()
while IFS= read -r arg; do
  [[ -n "$arg" ]] && REPO_ARGS+=("$arg")
done < <(maven_repo_args "$ROOT/.m2-repo")
cd "$ROOT"
mvn -B -q "${REPO_ARGS[@]}" test-compile
python3 test/numpy/orthogonal_full.py --repo-root "$ROOT" --java-home "$JAVA_HOME" "$@"
