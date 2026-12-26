#!/usr/bin/env python3
"""Assembled APK Size & Asset Auditor for Annapurna."""

import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
APK_DIR = ROOT / "app" / "build" / "outputs" / "apk"

MAX_DEBUG_APK_MB = 45.0

def main() -> int:
    if not APK_DIR.is_dir():
        print(f"APK output directory not found at {APK_DIR}. Run './gradlew assembleDebug' first.")
        return 0

    apks = list(APK_DIR.glob("**/*.apk"))
    print(f"Assembled APK files found: {len(apks)}")
    for apk in apks:
        size_mb = apk.stat().st_size / (1024 * 1024)
        print(f"  + {apk.name}: {size_mb:.2f} MB")
        if size_mb > MAX_DEBUG_APK_MB:
            print(f"::warning::APK size ({size_mb:.2f} MB) exceeds maximum threshold ({MAX_DEBUG_APK_MB} MB)")

    return 0

if __name__ == "__main__":
    sys.exit(main())
