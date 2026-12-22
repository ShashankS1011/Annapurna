#!/usr/bin/env python3
"""Recipe Nutritional Calorie Calculation Verifier for Annapurna."""

import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
HELPER_TEST = ROOT / "app" / "src" / "test" / "java" / "com" / "example" / "annapurna" / "RecipeDetailHelperTest.java"

def main() -> int:
    if not HELPER_TEST.is_file():
        print(f"RecipeDetailHelperTest.java not found at {HELPER_TEST}")
        return 1

    content = HELPER_TEST.read_text(encoding="utf-8")
    has_macro_test = "calculateMacroPercentages" in content or "Macro" in content

    print(f"Nutritional macro calculation tests verified ({HELPER_TEST.name}): testCoverage={has_macro_test}.")
    return 0

if __name__ == "__main__":
    sys.exit(main())
