#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
source "$SCRIPT_DIR/scripts/env.sh"

WITH_TESTS=0
PREFIX=""

usage() {
  cat <<'EOF'
Usage: ./install.sh [options]

Builds numja and installs it into the local Maven repository.

Options:
  --with-tests      run the unit tests during the build (default: skipped)
  --prefix DIR      additionally copy the jar to DIR/lib
  -h, --help        show this help
EOF
}

while (( $# > 0 )); do
  case "$1" in
    --with-tests)
      WITH_TESTS=1
      shift
      ;;
    --prefix)
      [[ $# -ge 2 ]] || die "--prefix requires a directory"
      PREFIX="$2"
      shift 2
      ;;
    -h|--help)
      usage
      exit 0
      ;;
    *)
      die "unknown option: $1"
      ;;
  esac
done

require_maven
JAVA_HOME="$(resolve_java_home)"
export JAVA_HOME
REPO_ARGS=()
while IFS= read -r arg; do
  [[ -n "$arg" ]] && REPO_ARGS+=("$arg")
done < <(maven_repo_args "$PROJECT_ROOT/.m2-repo")

if (( WITH_TESTS == 1 )); then
  SKIP_TESTS=()
else
  SKIP_TESTS=(-DskipTests)
fi

echo "Using JAVA_HOME=$JAVA_HOME"
cd "$PROJECT_ROOT"
mvn -B "${REPO_ARGS[@]}" "${SKIP_TESTS[@]}" install

VERSION="$(sed -n 's:.*<version>\(.*\)</version>.*:\1:p' pom.xml | head -n 1)"
JAR="target/numja-${VERSION}.jar"
[[ -f "$JAR" ]] || die "build output not found: $JAR"

echo
echo "Installed io.github.snifferhu:numja:${VERSION} into the local Maven repository."
echo "Add it to your project with:"
echo
echo "  <dependency>"
echo "    <groupId>io.github.snifferhu</groupId>"
echo "    <artifactId>numja</artifactId>"
echo "    <version>${VERSION}</version>"
echo "  </dependency>"
echo

if [[ -n "$PREFIX" ]]; then
  mkdir -p "$PREFIX/lib"
  cp "$JAR" "$PREFIX/lib/"
  echo "Jar copied to $PREFIX/lib/$(basename "$JAR")"
  echo "Compile against it with: javac -cp $PREFIX/lib/$(basename "$JAR") ..."
fi
