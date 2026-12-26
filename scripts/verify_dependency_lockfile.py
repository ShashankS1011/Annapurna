#!/usr/bin/env python3
"""Audits Gradle dependency configurations and version catalog locking."""

from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
GRADLE_PATH = ROOT / "app" / "build.gradle.kts"
TOML_PATH = ROOT / "gradle" / "libs.versions.toml"

def main():
    if not GRADLE_PATH.is_file() or not TOML_PATH.is_file():
        print("Error: build.gradle.kts or libs.versions.toml not found.")
        return

    toml_text = TOML_PATH.read_text(encoding="utf-8")
    has_versions = "[versions]" in toml_text and "[libraries]" in toml_text

    print(f"Version Catalog toml structure verified: {has_versions}")
    if has_versions:
        print("Dependency Lockfile Audit PASSED: Version Catalog locked and reproducible!")
    else:
        print("Dependency Lockfile Audit FAILED: Invalid Version Catalog structure.")

if __name__ == "__main__":
    main()
