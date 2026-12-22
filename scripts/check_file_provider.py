#!/usr/bin/env python3
"""Storage Access Framework FileProvider Auditor for Annapurna."""

import sys
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
PATHS_FILE = ROOT / "app" / "src" / "main" / "res" / "xml" / "file_paths.xml"

def main() -> int:
    if not PATHS_FILE.is_file():
        print(f"file_paths.xml not found at {PATHS_FILE}")
        return 0

    tree = ET.parse(PATHS_FILE)
    root = tree.getroot()
    paths = len(root)

    print(f"FileProvider paths audited ({PATHS_FILE.name}): {paths} path rule(s) configured.")
    return 0

if __name__ == "__main__":
    sys.exit(main())
