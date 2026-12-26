#!/usr/bin/env python3
"""Fastlane App Store Metadata Character Limit Auditor for Annapurna."""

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

    failed = False
    for filename, max_len in LIMITS.items():
        fpath = META_DIR / filename
        if fpath.is_file():
            text = fpath.read_text(encoding="utf-8").strip()
            length = len(text)
            if length > max_len:
                print(f"::error::{filename} length ({length}) exceeds maximum Play Store limit ({max_len})")
                failed = True
            else:
                print(f"  + {filename}: {length}/{max_len} chars (OK)")

    print(f"Fastlane store metadata character limits audited ({META_DIR.name}).")
    return 1 if failed else 0

if __name__ == "__main__":
    sys.exit(main())
