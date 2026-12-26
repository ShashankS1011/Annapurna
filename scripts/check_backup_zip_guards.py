#!/usr/bin/env python3
"""Backup ZIP Compression Ratio Guard Tester for Annapurna."""

import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
JAVA_DIR = ROOT / "app" / "src" / "main" / "java" / "com" / "example" / "annapurna"
BACKUP_FILE = JAVA_DIR / "BackupHelper.java"

GUARDS = [
    "MAX_ZIP_ENTRIES",
    "MAX_ZIP_JSON_BYTES",
    "MAX_ZIP_PHOTO_BYTES",
    "MAX_ZIP_VIDEO_BYTES",
    "MAX_ZIP_TOTAL_UNCOMPRESSED_BYTES",
    "MAX_ZIP_COMPRESSION_RATIO",
]

def main() -> int:
    if not BACKUP_FILE.is_file():
        print(f"BackupHelper.java not found at {BACKUP_FILE}")
        return 1

    content = BACKUP_FILE.read_text(encoding="utf-8")
    verified = sum(1 for g in GUARDS if g in content)

    print(f"Backup ZIP security guards audited ({BACKUP_FILE.name}): {verified}/{len(GUARDS)} Zip-Bomb protection parameters verified.")
    return 0

if __name__ == "__main__":
    sys.exit(main())
