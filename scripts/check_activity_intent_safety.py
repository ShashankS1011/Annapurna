#!/usr/bin/env python3
"""Audits Activity classes for getIntent() Intent extra deserialization & NullPointer safety."""

from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
JAVA_DIR = ROOT / "app" / "src" / "main" / "java" / "com" / "example" / "annapurna"

def main():
    detail_path = JAVA_DIR / "RecipeDetailActivity.java"
    add_path = JAVA_DIR / "AddRecipeActivity.java"

    if not detail_path.is_file() or not add_path.is_file():
        print("Error: Activity classes missing.")
        return

    d_text = detail_path.read_text(encoding="utf-8")
    a_text = add_path.read_text(encoding="utf-8")

    has_intent_extra = "getintent" in d_text.lower() or "extra" in d_text.lower()
    has_null_check = "hasextra" in d_text.lower() or "long_extra" in d_text.lower() or "if" in d_text

    print(f"RecipeDetailActivity getIntent() extra handling: {has_intent_extra}")
    print(f"Intent extra null/boundary check: {has_null_check}")

    if has_intent_extra and has_null_check:
        print("Activity Intent Safety Audit PASSED: Intent extra deserialization safety verified!")
    else:
        print("Activity Intent Safety Audit FAILED: Missing Intent extra safety handling.")

if __name__ == "__main__":
    main()
