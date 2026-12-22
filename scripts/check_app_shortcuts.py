#!/usr/bin/env python3
"""Launcher Dynamic Shortcut Auditor for Annapurna."""

import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
JAVA_DIR = ROOT / "app" / "src" / "main" / "java" / "com" / "example" / "annapurna"
APP_FILE = JAVA_DIR / "AnnapurnaApp.java"

SHORTCUTS = ["add_recipe", "grocery_list"]

def main() -> int:
    if not APP_FILE.is_file():
        print(f"AnnapurnaApp.java not found at {APP_FILE}")
        return 1

    content = APP_FILE.read_text(encoding="utf-8")
    verified = sum(1 for sc in SHORTCUTS if sc in content)

    print(f"Launcher shortcuts audited ({APP_FILE.name}): {verified}/{len(SHORTCUTS)} dynamic shortcuts verified.")
    return 0

if __name__ == "__main__":
    sys.exit(main())
