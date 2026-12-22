#!/usr/bin/env python3
"""App Bundle (.AAB) Language Split Auditor for Annapurna."""

import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
GRADLE_FILE = ROOT / "app" / "build.gradle.kts"

def main() -> int:
    if not GRADLE_FILE.is_file():
        print(f"build.gradle.kts not found at {GRADLE_FILE}")
        return 1

    content = GRADLE_FILE.read_text(encoding="utf-8")
    has_bundle_split_disabled = "enableSplit = false" in content

    print(f"App Bundle language split config audited ({GRADLE_FILE.name}): enableSplit=false [{has_bundle_split_disabled}].")
    return 0

if __name__ == "__main__":
    sys.exit(main())
