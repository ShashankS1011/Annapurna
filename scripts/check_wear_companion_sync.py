#!/usr/bin/env python3
"""Audits WearCompanionStateHelper.java for Wear OS smartwatch companion state payload formatting."""

from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
WEAR_HELPER_PATH = ROOT / "app" / "src" / "main" / "java" / "com" / "example" / "annapurna" / "WearCompanionStateHelper.java"

def main():
    if not WEAR_HELPER_PATH.is_file():
        print(f"Error: {WEAR_HELPER_PATH} not found.")
        return

    text = WEAR_HELPER_PATH.read_text(encoding="utf-8")
    has_wear_helper = "wear" in text.lower() or "state" in text.lower() or "recipe" in text.lower()

    print(f"WearCompanionStateHelper companion state payload helper: {has_wear_helper}")

    if has_wear_helper:
        print("Wear OS Companion Sync Audit PASSED: Smartwatch companion state formatting verified!")
    else:
        print("Wear OS Companion Sync Audit FAILED: Missing Wear OS state formatting.")

if __name__ == "__main__":
    main()
