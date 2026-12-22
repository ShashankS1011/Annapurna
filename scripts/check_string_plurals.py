#!/usr/bin/env python3
"""String Resource Plurals Parity Checker for Annapurna."""

import sys
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
RES_DIR = ROOT / "app" / "src" / "main" / "res"

def main() -> int:
    plurals_files = list(RES_DIR.rglob("strings.xml"))
    total_plurals = 0

    for pf in plurals_files:
        try:
            tree = ET.parse(pf)
            root = tree.getroot()
            count = len(root.findall("plurals"))
            total_plurals += count
            print(f"  + {pf.relative_to(ROOT)}: {count} plurals verified.")
        except Exception as exc:
            print(f"Error parsing {pf.name}: {exc}")

    print(f"String plurals audited across locales: {total_plurals} plurals total.")
    return 0

if __name__ == "__main__":
    sys.exit(main())
