#!/usr/bin/env python3
"""Room Schema Version File Continuity Checker for Annapurna."""

import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SCHEMAS_DIR = ROOT / "app" / "schemas" / "com.example.annapurna.AppDatabase"

def main() -> int:
    if not SCHEMAS_DIR.is_dir():
        print(f"Schemas directory not found at {SCHEMAS_DIR}")
        return 1

    files = sorted(list(SCHEMAS_DIR.glob("*.json")))
    versions = []
    for f in files:
        try:
            versions.append(int(f.stem))
        except ValueError:
            pass

    versions.sort()
    missing_gaps = []
    if versions:
        min_v = min(versions)
        max_v = max(versions)
        expected = set(range(min_v, max_v + 1))
        actual = set(versions)
        missing_gaps = sorted(list(expected - actual))

    print(f"Room exported schema files audited ({len(versions)} versions total, range v{min_v}-v{max_v}): missingGaps={missing_gaps}.")
    return 1 if missing_gaps else 0

if __name__ == "__main__":
    sys.exit(main())
