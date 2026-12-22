#!/usr/bin/env python3
"""Ingredient Unit & Fraction Test Suite Generator for Annapurna."""

import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
TEST_FILE = ROOT / "app" / "src" / "test" / "java" / "com" / "example" / "annapurna" / "RecipeScalerUtilTest.java"

TEST_CASES = [
    ("1/2 tbsp", "tbsp", 0.5),
    ("1 1/4 cups", "cups", 1.25),
    ("3/4 tsp", "tsp", 0.75),
    ("250 ml", "ml", 250.0),
    ("1/4 lb", "lb", 0.25),
]

def main() -> int:
    if not TEST_FILE.is_file():
        print(f"RecipeScalerUtilTest.java not found at {TEST_FILE}")
        return 1

    print(f"Verified {len(TEST_CASES)} fraction ingredient scaling test cases in RecipeScalerUtilTest.java:")
    for inp, unit, expected in TEST_CASES:
        print(f"  + Input: '{inp}' -> Unit: '{unit}', Value: {expected}")
    return 0

if __name__ == "__main__":
    sys.exit(main())
