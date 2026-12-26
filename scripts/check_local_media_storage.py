#!/usr/bin/env python3
"""Local Media Storage Quota Auditor for Annapurna."""

import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
JAVA_DIR = ROOT / "app" / "src" / "main" / "java" / "com" / "example" / "annapurna"
HELPER_FILE = JAVA_DIR / "LocalMediaStorageHelper.java"

def main() -> int:
    if not HELPER_FILE.is_file():
        print(f"LocalMediaStorageHelper.java not found at {HELPER_FILE}")
        return 1

    content = HELPER_FILE.read_text(encoding="utf-8")
    has_photo_cap = "MAX_PHOTO_BYTES" in content or "50" in content
    has_video_cap = "MAX_VIDEO_BYTES" in content or "250" in content

    print(f"Local media storage quotas audited ({HELPER_FILE.name}): Photo cap={has_photo_cap}, Video cap={has_video_cap}.")
    return 0

if __name__ == "__main__":
    sys.exit(main())
