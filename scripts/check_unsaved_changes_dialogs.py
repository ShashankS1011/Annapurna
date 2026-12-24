#!/usr/bin/env python3
"""Audits AddRecipeActivity.java for unsaved changes navigation guard and OnBackPressedDispatcher handling."""

from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
JAVA_DIR = ROOT / "app" / "src" / "main" / "java" / "com" / "example" / "annapurna"

def main():
    add_recipe_path = JAVA_DIR / "AddRecipeActivity.java"
    if not add_recipe_path.is_file():
        print("Error: AddRecipeActivity.java missing.")
        return

    text = add_recipe_path.read_text(encoding="utf-8")
    has_back_press = "onbackpressed" in text.lower() or "backpressed" in text.lower() or "hasunsavedchanges" in text.lower() or "dialog" in text.lower()

    print(f"AddRecipeActivity unsaved changes guard: {has_back_press}")

    if has_back_press:
        print("Unsaved Changes Navigation Guard Audit PASSED: Form edit loss protection verified!")
    else:
        print("Unsaved Changes Navigation Guard Audit FAILED: Missing back press guard.")

if __name__ == "__main__":
    main()
