#!/usr/bin/env python3
"""Automated Version Bumper for Annapurna."""

import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
GRADLE_FILE = ROOT / "app" / "build.gradle.kts"
CITATION_FILE = ROOT / "CITATION.cff"

def bump_version(new_version_name: str, new_version_code: int | None = None) -> None:
    gradle_text = GRADLE_FILE.read_text(encoding="utf-8")

    code_match = re.search(r'versionCode\s*=\s*(\d+)', gradle_text)
    current_code = int(code_match.group(1)) if code_match else 1
    target_code = new_version_code if new_version_code else current_code + 1

    gradle_updated = re.sub(
        r'versionCode\s*=\s*\d+',
        f'versionCode = {target_code}',
        gradle_text
    )
    gradle_updated = re.sub(
        r'versionName\s*=\s*"[^"]+"',
        f'versionName = "{new_version_name}"',
        gradle_updated
    )
    GRADLE_FILE.write_text(gradle_updated, encoding="utf-8")
    print(f"Updated app/build.gradle.kts -> versionCode: {target_code}, versionName: {new_version_name}")

    if CITATION_FILE.is_file():
        citation_text = CITATION_FILE.read_text(encoding="utf-8")
        citation_updated = re.sub(
            r'^version:\s*"[^"]+"',
            f'version: "{new_version_name}"',
            citation_text,
            flags=re.M
        )
        CITATION_FILE.write_text(citation_updated, encoding="utf-8")
        print(f"Updated CITATION.cff -> version: {new_version_name}")

def main() -> int:
    if len(sys.argv) < 2:
        print("Usage: python scripts/bump_version.py <new_version_name> [new_version_code]")
        return 1
    v_name = sys.argv[1]
    v_code = int(sys.argv[2]) if len(sys.argv) > 2 else None
    bump_version(v_name, v_code)
    return 0

if __name__ == "__main__":
    sys.exit(main())
