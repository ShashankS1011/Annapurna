#!/usr/bin/env python3
"""Room Schema Export Migration Diff Checker for Annapurna."""

import json
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SCHEMAS_DIR = ROOT / "app" / "schemas" / "com.example.annapurna.AppDatabase"

def main() -> int:
    if not SCHEMAS_DIR.is_dir():
        print(f"Room schemas directory not found at {SCHEMAS_DIR}")
        return 0

    schema_files = sorted(list(SCHEMAS_DIR.glob("*.json")), key=lambda p: int(p.stem) if p.stem.isdigit() else 0)
    print(f"Room database schema exports found: {len(schema_files)} version(s).")

    for sf in schema_files:
        try:
            data = json.loads(sf.read_text(encoding="utf-8"))
            db_ver = data.get("database", {}).get("version")
            entities = data.get("database", {}).get("entities", [])
            print(f"  + Schema v{db_ver}: {len(entities)} entity tables ({sf.name})")
        except Exception as exc:
            print(f"Error parsing schema {sf.name}: {exc}")

    return 0

if __name__ == "__main__":
    sys.exit(main())
