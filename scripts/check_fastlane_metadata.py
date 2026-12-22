#!/usr/bin/env python3
"""Fastlane App Store Metadata Character Limits Auditor for Annapurna."""

import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
META_DIR = ROOT / "fastlane" / "metadata" / "android" / "en-US"

LIMITS = {
    "title.txt": 30,
    "short_description.txt": 80,
    "full_description.txt": 4000,
}

def main() -> int:
    if not META_DIR.is_dir():
        print(f"Fastlane metadata directory not found at {META_DIR}")
        return 0

    violations = 0
    for filename, max_len in LIMITS.items():
        file_path = META_DIR / filename
        if file_path.is_file():
            text = file_path.read_text(encoding="utf-8").strip()
            length = len(text)
            status = "OK" if length <= max_len else "EXCEEDED"
            print(f"  + {filename:<25}: {length}/{max_len} chars [{status}]")
            if length > max_len:
                violations += 1

    return 1 if violations > 0 else 0

if __name__ == "__main__":
    sys.exit(main())
