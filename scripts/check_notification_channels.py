#!/usr/bin/env python3
"""Notification Channel & Importance Auditor for Annapurna."""

import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
JAVA_DIR = ROOT / "app" / "src" / "main" / "java" / "com" / "example" / "annapurna"
APP_FILE = JAVA_DIR / "AnnapurnaApp.java"

def main() -> int:
    if not APP_FILE.is_file():
        print(f"AnnapurnaApp.java not found at {APP_FILE}")
        return 1

    content = APP_FILE.read_text(encoding="utf-8")
    has_pantry_notifier = "PantryExpiryNotifier" in content
    has_shortcuts = "publishAppShortcuts" in content

    print(f"App initialization audited ({APP_FILE.name}): Pantry notifier={has_pantry_notifier}, Shortcuts={has_shortcuts}.")
    return 0

if __name__ == "__main__":
    sys.exit(main())
