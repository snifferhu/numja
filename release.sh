#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
source "$SCRIPT_DIR/scripts/env.sh"

VERSION_ARG="${1:-}"

usage() {
  cat <<'EOF'
Usage: ./release.sh [VERSION]

Runs the full build (unit tests included) and writes release artifacts to dist/:
  dist/numja-VERSION/            staged tree
  dist/numja-VERSION.tar.gz      source + binary bundle
  dist/numja-VERSION.zip         source + binary bundle
  dist/SHA256SUMS                checksums

VERSION must match the version in pom.xml.
EOF
}

if [[ "${1:-}" == "-h" || "${1:-}" == "--help" ]]; then
  usage
  exit 0
fi
if (( $# > 0 )); then
  VERSION_ARG="$1"
fi

require_maven
JAVA_HOME="$(resolve_java_home)"
export JAVA_HOME
REPO_ARGS=()
while IFS= read -r arg; do
  [[ -n "$arg" ]] && REPO_ARGS+=("$arg")
done < <(maven_repo_args "$PROJECT_ROOT/.m2-repo")

cd "$PROJECT_ROOT"
VERSION="$(sed -n 's:.*<version>\(.*\)</version>.*:\1:p' pom.xml | head -n 1)"
if [[ -n "$VERSION_ARG" && "$VERSION_ARG" != "$VERSION" ]]; then
  die "requested version $VERSION_ARG does not match pom.xml version $VERSION; update pom.xml first"
fi

echo "Building numja $VERSION with JAVA_HOME=$JAVA_HOME"
mvn -B "${REPO_ARGS[@]}" clean verify

JAR="target/numja-${VERSION}.jar"
SOURCES="target/numja-${VERSION}-sources.jar"
[[ -f "$JAR" ]] || die "missing $JAR"
[[ -f "$SOURCES" ]] || die "missing $SOURCES"

DIST_DIR="$PROJECT_ROOT/dist"
STAGE="$DIST_DIR/numja-${VERSION}"
rm -rf "$STAGE"
mkdir -p "$STAGE"
cp "$JAR" "$SOURCES" LICENSE README.md README.zh-CN.md "$STAGE/"

rm -f "$DIST_DIR/numja-${VERSION}.tar.gz" "$DIST_DIR/numja-${VERSION}.zip"
tar -czf "$DIST_DIR/numja-${VERSION}.tar.gz" -C "$DIST_DIR" "numja-${VERSION}"
(cd "$DIST_DIR" && zip -qr "numja-${VERSION}.zip" "numja-${VERSION}")
(cd "$DIST_DIR" && sha256sum "numja-${VERSION}.tar.gz" "numja-${VERSION}.zip" > SHA256SUMS)

echo
echo "Release artifacts written to $DIST_DIR:"
ls -lh "$DIST_DIR/numja-${VERSION}.tar.gz" "$DIST_DIR/numja-${VERSION}.zip" "$DIST_DIR/SHA256SUMS"
