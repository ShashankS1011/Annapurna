#!/usr/bin/env python3
"""Gradle Version Catalog Upgrade Auditor for Annapurna."""

import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
TOML_FILE = ROOT / "gradle" / "libs.versions.toml"

def main() -> int:
    if not TOML_FILE.is_file():
        print(f"Version catalog file not found at {TOML_FILE}")
        return 1

    content = TOML_FILE.read_text(encoding="utf-8")
    versions = re.findall(r'([a-zA-Z0-9.\-_]+)\s*=\s*"([^"]+)"', content)
    print(f"Audited {TOML_FILE.name}: {len(versions)} version entries cataloged.")
    for name, ver in versions:
        print(f"  + {name:<25} = {ver}")
    return 0

if __name__ == "__main__":
    sys.exit(main())
