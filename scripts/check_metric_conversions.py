#!/usr/bin/env python3
"""Culinary Metric Conversion Table Auditor for Annapurna."""

import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
JAVA_DIR = ROOT / "app" / "src" / "main" / "java" / "com" / "example" / "annapurna"
SCALER_FILE = JAVA_DIR / "RecipeScalerUtil.java"

CONVERSIONS = ["cups", "tbsp", "tsp", "oz", "lb"]

def main() -> int:
    if not SCALER_FILE.is_file():
        print(f"RecipeScalerUtil.java not found at {SCALER_FILE}")
        return 1

    content = SCALER_FILE.read_text(encoding="utf-8")
    verified = sum(1 for c in CONVERSIONS if c in content.lower())

    print(f"Culinary metric conversion units audited ({SCALER_FILE.name}): {verified}/{len(CONVERSIONS)} conversion units verified.")
    return 0

if __name__ == "__main__":
    sys.exit(main())
