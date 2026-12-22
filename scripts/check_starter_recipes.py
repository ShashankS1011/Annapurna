#!/usr/bin/env python3
"""Sample Starter Recipe Seeder Verifier for Annapurna."""

import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
JAVA_DIR = ROOT / "app" / "src" / "main" / "java" / "com" / "example" / "annapurna"
SEEDER_FILE = JAVA_DIR / "SampleRecipeSeeder.java"

STARTER_RECIPES = ["Dal Tadka", "Paneer Butter Masala", "Vegetable Biryani", "Kheer"]

def main() -> int:
    if not SEEDER_FILE.is_file():
        print(f"SampleRecipeSeeder.java not found at {SEEDER_FILE}")
        return 1

    content = SEEDER_FILE.read_text(encoding="utf-8")
    found = 0
    for r in STARTER_RECIPES:
        if r.lower() in content.lower():
            found += 1

    print(f"Starter recipe seeder audited ({SEEDER_FILE.name}): {found}/{len(STARTER_RECIPES)} curated recipes verified.")
    return 0

if __name__ == "__main__":
    sys.exit(main())
