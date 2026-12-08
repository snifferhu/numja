#!/usr/bin/env python3
"""Shared environment reporting for the cross-language test harness."""

from __future__ import annotations

import json
import os
import platform
import subprocess
import sys
from pathlib import Path


def _cpu_model() -> str:
    try:
        with open("/proc/cpuinfo", encoding="utf-8") as handle:
            for line in handle:
                if line.lower().startswith("model name"):
                    return line.split(":", 1)[1].strip()
    except OSError:
        pass
    return platform.processor() or "unknown"


def _memory_gib() -> float | None:
    try:
        with open("/proc/meminfo", encoding="utf-8") as handle:
            for line in handle:
                if line.startswith("MemTotal:"):
                    return round(int(line.split()[1]) / 1024 / 1024, 1)
    except OSError:
        pass
    return None


def _git_commit(repo_root: Path) -> str | None:
    try:
        result = subprocess.run(
            ["git", "-C", str(repo_root), "rev-parse", "--short", "HEAD"],
            capture_output=True,
            text=True,
            check=True,
        )
        return result.stdout.strip() or None
    except (OSError, subprocess.CalledProcessError):
        return None


def java_version(java_home: str | None) -> str:
    java = str(Path(java_home) / "bin" / "java") if java_home else "java"
    try:
        result = subprocess.run([java, "-version"], capture_output=True, text=True)
        lines = (result.stderr or result.stdout).strip().splitlines()
        return lines[0] if lines else "unknown"
    except OSError:
        return "unknown"


def collect(repo_root: Path, java_home: str | None) -> dict:
    import datetime

    import numpy

    return {
        "generated_at": datetime.datetime.now().astimezone().isoformat(timespec="seconds"),
        "git_commit": _git_commit(repo_root),
        "os": platform.platform(),
        "machine": platform.machine(),
        "cpu": _cpu_model(),
        "cpu_count": os.cpu_count(),
        "memory_gib": _memory_gib(),
        "python": sys.version.split()[0],
        "numpy": numpy.__version__,
        "java": java_version(java_home),
        "java_home": os.environ.get("JAVA_HOME", ""),
    }


def write_json(path: Path, value: dict) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(value, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
