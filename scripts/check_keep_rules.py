#!/usr/bin/env python3
"""ProGuard & R8 Keep Rule Auditor for Annapurna."""

import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
PROGUARD_FILE = ROOT / "app" / "proguard-rules.pro"

REQUIRED_RULES = [
    "-keep class com.example.annapurna.** { *; }",
    "-keepclassmembers class * extends androidx.room.RoomDatabase",
    "-keepclassmembers class * { @androidx.room.TypeConverter *; }",
]

def main() -> int:
    if not PROGUARD_FILE.is_file():
        print(f"ProGuard rules file not found at {PROGUARD_FILE}")
        return 1

    content = PROGUARD_FILE.read_text(encoding="utf-8")
    missing = []
    for rule in REQUIRED_RULES:
        rule_key = rule.split()[1] if len(rule.split()) > 1 else rule
        if rule_key not in content:
            missing.append(rule)

    print(f"Audited {PROGUARD_FILE.name}: {len(REQUIRED_RULES) - len(missing)}/{len(REQUIRED_RULES)} key rules verified.")
    if missing:
        print("Missing recommended keep rules:")
        for m in missing:
            print(f"  + {m}")
    return 0

if __name__ == "__main__":
    sys.exit(main())
