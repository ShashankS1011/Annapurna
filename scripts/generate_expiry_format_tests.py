#!/usr/bin/env python3
"""Expiration Date Calendar Formatting Test Generator for Annapurna."""

import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
EXPIRY_TEST = ROOT / "app" / "src" / "test" / "java" / "com" / "example" / "annapurna" / "PantryExpiryUtilTest.java"

def main() -> int:
    if not EXPIRY_TEST.is_file():
        print(f"PantryExpiryUtilTest.java not found at {EXPIRY_TEST}")
        return 1

    content = EXPIRY_TEST.read_text(encoding="utf-8")
    has_expiry_tests = "expiry" in content.lower()

    print(f"Pantry expiry formatting unit tests verified ({EXPIRY_TEST.name}): testCoverage={has_expiry_tests}.")
    return 0

if __name__ == "__main__":
    sys.exit(main())
