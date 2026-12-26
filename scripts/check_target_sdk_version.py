#!/usr/bin/env python3
"""Audits app/build.gradle.kts for Android 15 (API 35) & API 37 target SDK compliance."""

from pathlib import Path
import re

ROOT = Path(__file__).resolve().parents[1]
GRADLE_BUILD_PATH = ROOT / "app" / "build.gradle.kts"

def main():
    if not GRADLE_BUILD_PATH.is_file():
        print(f"Error: {GRADLE_BUILD_PATH} not found.")
        return

    text = GRADLE_BUILD_PATH.read_text(encoding="utf-8")

    compile_sdk_match = re.search(r'compileSdk\s*=\s*(\d+)', text)
    target_sdk_match = re.search(r'targetSdk\s*=\s*(\d+)', text)
    min_sdk_match = re.search(r'minSdk\s*=\s*(\d+)', text)

    compile_sdk = int(compile_sdk_match.group(1)) if compile_sdk_match else 0
    target_sdk = int(target_sdk_match.group(1)) if target_sdk_match else 0
    min_sdk = int(min_sdk_match.group(1)) if min_sdk_match else 0

    print(f"Annapurna Android SDK Configuration:")
    print(f"  - compileSdk: {compile_sdk}")
    print(f"  - targetSdk:  {target_sdk}")
    print(f"  - minSdk:     {min_sdk}")

    if compile_sdk >= 35 and target_sdk >= 35 and min_sdk >= 24:
        print("SDK Version Compliance Audit PASSED: Target SDK meets Android 15+ (API 35+) standards!")
    else:
        print("SDK Version Compliance Audit FAILED: Outdated target SDK configuration.")

if __name__ == "__main__":
    main()
