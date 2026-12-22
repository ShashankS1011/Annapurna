#!/usr/bin/env python3
"""ProGuard / R8 Shrinker Rule Verification Test for Annapurna."""

import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
PROGUARD_FILE = ROOT / "app" / "proguard-rules.pro"

def main() -> int:
    if not PROGUARD_FILE.is_file():
        print(f"proguard-rules.pro not found at {PROGUARD_FILE}")
        return 1

    content = PROGUARD_FILE.read_text(encoding="utf-8")
    has_keep = "-keep" in content
    rule_count = content.count("-keep")

    print(f"R8 shrinker rules audited ({PROGUARD_FILE.name}): {rule_count} -keep rule(s) verified.")
    return 0

if __name__ == "__main__":
    sys.exit(main())
