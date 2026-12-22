#!/usr/bin/env python3
"""Fastlane Screengrab Frame Overlay Auditor for Annapurna."""

import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
IMAGES_DIR = ROOT / "fastlane" / "metadata" / "android" / "en-US" / "images" / "phoneScreenshots"

def main() -> int:
    if not IMAGES_DIR.is_dir():
        print(f"Fastlane images directory not found at {IMAGES_DIR}")
        return 0

    images = list(IMAGES_DIR.glob("*.png"))
    print(f"Fastlane store screenshot frames cataloged ({IMAGES_DIR.name}): {len(images)} image(s) found.")
    for img in images:
        size_kb = img.stat().st_size / 1024
        print(f"  + {img.name}: {size_kb:.1f} KB")
    return 0

if __name__ == "__main__":
    sys.exit(main())
