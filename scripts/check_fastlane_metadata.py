#!/usr/bin/env python3
"""Audits Fastlane store metadata text files for Play Store character length limits."""

from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
FASTLANE_DIR = ROOT / "fastlane" / "metadata" / "android" / "en-US"

def main():
    short_desc = FASTLANE_DIR / "short_description.txt"
    full_desc = FASTLANE_DIR / "full_description.txt"

    errors = []

    if short_desc.is_file():
        text = short_desc.read_text(encoding="utf-8").strip()
        length = len(text)
        print(f"Fastlane short_description.txt length: {length}/80 chars")
        if length > 80:
            errors.append(f"short_description.txt ({length} chars) exceeds 80 char Play Store limit")

    if full_desc.is_file():
        text = full_desc.read_text(encoding="utf-8").strip()
        length = len(text)
        print(f"Fastlane full_description.txt length: {length}/4000 chars")
        if length > 4000:
            errors.append(f"full_description.txt ({length} chars) exceeds 4000 char Play Store limit")

    if not errors:
        print("Fastlane Metadata Audit PASSED: Store descriptions comply with Google Play limits!")
    else:
        print("Fastlane Metadata Audit FAILED:")
        for err in errors:
            print(f"  - {err}")

if __name__ == "__main__":
    main()
