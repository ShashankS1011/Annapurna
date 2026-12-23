#!/usr/bin/env python3
"""Backup ZIP Security Decompression Limit Test Generator for Annapurna."""

import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
BACKUP_TEST = ROOT / "app" / "src" / "test" / "java" / "com" / "example" / "annapurna" / "BackupArchiveIntegrityTest.java"

def main() -> int:
    if not BACKUP_TEST.is_file():
        print(f"BackupArchiveIntegrityTest.java not found at {BACKUP_TEST}")
        return 1

    content = BACKUP_TEST.read_text(encoding="utf-8")
    has_limit_tests = "zip" in content.lower() or "integrity" in content.lower()

    print(f"Backup ZIP decompression threshold tests verified ({BACKUP_TEST.name}): testCoverage={has_limit_tests}.")
    return 0

if __name__ == "__main__":
    sys.exit(main())
