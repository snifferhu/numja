#!/usr/bin/env bash
# Shared helpers for numja build scripts.
# shellcheck shell=bash

set -euo pipefail

PROJECT_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

die() {
  printf 'error: %s\n' "$*" >&2
  exit 1
}

resolve_java_home() {
  local candidate version raw major
  if [[ -n "${JAVA_HOME:-}" && -x "${JAVA_HOME}/bin/java" ]]; then
    candidate="${JAVA_HOME}"
  elif command -v java >/dev/null 2>&1; then
    local java_bin
    java_bin="$(command -v java)"
    if command -v readlink >/dev/null 2>&1 && readlink -f "$java_bin" >/dev/null 2>&1; then
      candidate="$(dirname "$(dirname "$(readlink -f "$java_bin")")")"
    else
      die "JAVA_HOME is not set and the JDK location could not be resolved. Set JAVA_HOME to a JDK 22+ installation."
    fi
  else
    die "Java not found. Install JDK 22+ and set JAVA_HOME."
  fi
  version="$("$candidate/bin/java" -version 2>&1 | head -n 1)"
  raw="${version#*\"}"
  major="${raw%%.*}"
  major="${major//[^0-9]/}"
  if [[ -z "$major" ]]; then
    major=0
  fi
  if (( major < 22 )); then
    die "JDK 22+ required but found: $version. Set JAVA_HOME to a JDK 22+ installation."
  fi
  printf '%s\n' "$candidate"
}

require_maven() {
  command -v mvn >/dev/null 2>&1 || die "Maven 3.9+ not found. Install Maven and retry."
}

require_python() {
  command -v python3 >/dev/null 2>&1 || die "python3 not found."
  python3 -c 'import numpy' >/dev/null 2>&1 || die "NumPy is required for the cross-language tests (pip install numpy)."
}

# Prints -Dmaven.repo.local=... when the default local repository is not
# writable (for example in a read-only sandbox), otherwise prints nothing.
maven_repo_args() {
  local fallback="${1:-$PROJECT_ROOT/.m2-repo}"
  if [[ -n "${NUMJA_MAVEN_REPO:-}" ]]; then
    printf '%s\n' "-Dmaven.repo.local=${NUMJA_MAVEN_REPO}"
    return
  fi
  local default_repo="${HOME}/.m2/repository"
  if [[ -d "$default_repo" && -w "$default_repo" ]]; then
    return
  fi
  mkdir -p "$fallback"
  printf '%s\n' "-Dmaven.repo.local=${fallback}"
}
