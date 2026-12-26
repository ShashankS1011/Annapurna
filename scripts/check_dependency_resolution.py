#!/usr/bin/env python3
"""Gradle Dependency Resolution Strategy Verifier for Annapurna."""

import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
GRADLE_FILE = ROOT / "app" / "build.gradle.kts"

def main() -> int:
    if not GRADLE_FILE.is_file():
        print(f"build.gradle.kts not found at {GRADLE_FILE}")
        return 1

    content = GRADLE_FILE.read_text(encoding="utf-8")
    has_strategy = "resolutionStrategy" in content
    has_force = "force(" in content

    print(f"Gradle resolutionStrategy force rules audited ({GRADLE_FILE.name}): strategy={has_strategy}, force={has_force}.")
    return 0

if __name__ == "__main__":
    sys.exit(main())
