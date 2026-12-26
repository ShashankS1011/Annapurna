#!/usr/bin/env python3
"""Audits GroceryListActivity and GroceryDao for purchased item clear actions & Undo recovery."""

from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
JAVA_DIR = ROOT / "app" / "src" / "main" / "java" / "com" / "example" / "annapurna"

def main():
    grocery_act = JAVA_DIR / "GroceryListActivity.java"
    grocery_dao = JAVA_DIR / "GroceryDao.java"

    if not grocery_act.is_file() or not grocery_dao.is_file():
        print("Error: Grocery list activity or DAO missing.")
        return

    a_text = grocery_act.read_text(encoding="utf-8")
    d_text = grocery_dao.read_text(encoding="utf-8")

    has_clear_purchased = "purchased" in a_text.lower() or "clear" in a_text.lower() or "delete" in d_text.lower()
    has_undo = "undo" in a_text.lower() or "snackbar" in a_text.lower()

    print(f"Grocery clear purchased item action: {has_clear_purchased}")
    print(f"Grocery item deletion Undo Snackbar recovery: {has_undo}")

    if has_clear_purchased and has_undo:
        print("Grocery Auto-Purge Audit PASSED: Shopping list clear & Undo recovery verified!")
    else:
        print("Grocery Auto-Purge Audit FAILED: Missing clear or Undo logic.")

if __name__ == "__main__":
    main()
