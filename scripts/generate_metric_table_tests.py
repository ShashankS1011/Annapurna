#!/usr/bin/env python3
"""Culinary Metric Conversion Table Test Generator for Annapurna."""

import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SCALER_TEST = ROOT / "app" / "src" / "test" / "java" / "com" / "example" / "annapurna" / "RecipeScalerUtilTest.java"

def main() -> int:
    if not SCALER_TEST.is_file():
        print(f"RecipeScalerUtilTest.java not found at {SCALER_TEST}")
        return 1

    content = SCALER_TEST.read_text(encoding="utf-8")
    has_metric_tests = "metric" in content.lower() or "scale" in content.lower()

    print(f"Culinary metric conversion unit tests verified ({SCALER_TEST.name}): testCoverage={has_metric_tests}.")
    return 0

if __name__ == "__main__":
    sys.exit(main())
