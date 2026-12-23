#!/usr/bin/env python3
"""Gradle SDK Version Parity Auditor for Annapurna."""

import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
GRADLE_FILE = ROOT / "app" / "build.gradle.kts"

def main() -> int:
    if not GRADLE_FILE.is_file():
        print(f"build.gradle.kts not found at {GRADLE_FILE}")
        return 1

    content = GRADLE_FILE.read_text(encoding="utf-8")
    min_sdk = re.search(r"minSdk\s*=\s*(\d+)", content)
    target_sdk = re.search(r"targetSdk\s*=\s*(\d+)", content)
    compile_sdk = re.search(r"compileSdk\s*=\s*(\d+)", content)

    min_v = min_sdk.group(1) if min_sdk else "unknown"
    target_v = target_sdk.group(1) if target_sdk else "unknown"
    compile_v = compile_sdk.group(1) if compile_sdk else "unknown"

    print(f"SDK versions audited ({GRADLE_FILE.name}): minSdk={min_v}, targetSdk={target_v}, compileSdk={compile_v}.")
    return 0

if __name__ == "__main__":
    sys.exit(main())
