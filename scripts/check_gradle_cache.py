#!/usr/bin/env python3
"""Gradle Build Cache & Artifact Cleanliness Auditor for Annapurna."""

import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
BUILD_DIR = ROOT / "app" / "build"

def main() -> int:
    if not BUILD_DIR.is_dir():
        print(f"Gradle build directory not found at {BUILD_DIR}")
        return 0

    total_size_mb = sum(f.stat().st_size for f in BUILD_DIR.rglob("*") if f.is_file()) / (1024 * 1024)
    print(f"Gradle build directory size: {total_size_mb:.1f} MB ({BUILD_DIR.relative_to(ROOT)})")
    return 0

if __name__ == "__main__":
    sys.exit(main())
