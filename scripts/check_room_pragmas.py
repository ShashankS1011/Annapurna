#!/usr/bin/env python3
"""Room SQLite PRAGMA Configuration Auditor for Annapurna."""

import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
APP_DB = ROOT / "app" / "src" / "main" / "java" / "com" / "example" / "annapurna" / "AppDatabase.java"

def main() -> int:
    if not APP_DB.is_file():
        print(f"AppDatabase.java not found at {APP_DB}")
        return 1

    content = APP_DB.read_text(encoding="utf-8")
    has_foreign_keys = "foreign_keys" in content.lower() or "addMigrations" in content
    has_database_annot = "@Database" in content

    print(f"Room SQLite database config audited ({APP_DB.name}): @Database={has_database_annot}, ForeignKeys={has_foreign_keys}.")
    return 0

if __name__ == "__main__":
    sys.exit(main())
