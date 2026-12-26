#!/usr/bin/env python3
"""Compares exported Room schema JSON files with AppDatabase.java version to verify DB schema continuity."""

import json
from pathlib import Path
import re

ROOT = Path(__file__).resolve().parents[1]
APP_DB_PATH = ROOT / "app" / "src" / "main" / "java" / "com" / "example" / "annapurna" / "AppDatabase.java"
SCHEMAS_DIR = ROOT / "app" / "schemas" / "com.example.annapurna.AppDatabase"

def main():
    if not APP_DB_PATH.is_file():
        print(f"Error: {APP_DB_PATH} not found.")
        return

    db_text = APP_DB_PATH.read_text(encoding="utf-8")
    match = re.search(r'@Database\([^)]*version\s*=\s*(\d+)', db_text, re.S)
    if not match:
        print("Error: Could not parse @Database version in AppDatabase.java")
        return

    db_version = int(match.group(1))
    print(f"Current AppDatabase version: v{db_version}")

    schema_file = SCHEMAS_DIR / f"{db_version}.json"
    if not schema_file.is_file():
        print(f"Error: Missing exported Room schema file {schema_file}")
        return

    schema_data = json.loads(schema_file.read_text(encoding="utf-8"))
    json_version = schema_data.get("database", {}).get("version")
    entities = schema_data.get("database", {}).get("entities", [])

    print(f"Exported schema file {schema_file.name} version: v{json_version}")
    print(f"Total Room Entities in v{db_version}: {len(entities)}")
    for entity in entities:
        print(f"  - Entity: {entity.get('tableName')} ({len(entity.get('fields', []))} columns)")

    if db_version == json_version:
        print("Room Schema Audit PASSED: AppDatabase version matches exported schema file!")
    else:
        print("Room Schema Audit FAILED: Database version mismatch!")

if __name__ == "__main__":
    main()
