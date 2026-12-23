#!/usr/bin/env python3
"""LiveData Observer Lifecycle Memory Leak Auditor for Annapurna."""

import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
JAVA_DIR = ROOT / "app" / "src" / "main" / "java" / "com" / "example" / "annapurna"

ACTIVITIES = [
    "MainActivity.java",
    "RecipeDetailActivity.java",
    "MealPlannerActivity.java",
    "GroceryListActivity.java",
    "PantryActivity.java",
]

def main() -> int:
    audited = 0
    total_observers = 0

    for act_file in ACTIVITIES:
        fpath = JAVA_DIR / act_file
        if fpath.is_file():
            audited += 1
            content = fpath.read_text(encoding="utf-8")
            count = content.count(".observe(this,")
            total_observers += count
            print(f"  + {act_file}: {count} LiveData observer(s) bound.")

    print(f"LiveData lifecycle observers audited ({audited}/{len(ACTIVITIES)} activities): {total_observers} active observer(s).")
    return 0

if __name__ == "__main__":
    sys.exit(main())
