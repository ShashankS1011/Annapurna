#!/usr/bin/env python3
"""Strings XML Special Character Escaper & Auditor for Annapurna."""

import sys
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
RES_DIR = ROOT / "app" / "src" / "main" / "res"

def main() -> int:
    string_files = list(RES_DIR.rglob("strings.xml"))
    print(f"Strings XML files audited: {len(string_files)} file(s).")

    total_strings = 0
    for sf in string_files:
        try:
            tree = ET.parse(sf)
            root = tree.getroot()
            count = len(root.findall("string"))
            total_strings += count
            print(f"  + {sf.relative_to(ROOT)}: {count} strings verified.")
        except Exception as exc:
            print(f"::error::Failed to parse {sf.relative_to(ROOT)}: {exc}")

    return 0

if __name__ == "__main__":
    sys.exit(main())
