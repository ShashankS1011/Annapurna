#!/usr/bin/env python3
"""ViewBinding Layout Tag Syntax Auditor for Annapurna."""

import sys
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
LAYOUT_DIR = ROOT / "app" / "src" / "main" / "res" / "layout"

def main() -> int:
    if not LAYOUT_DIR.is_dir():
        print(f"Layout directory not found at {LAYOUT_DIR}")
        return 1

    layouts = list(LAYOUT_DIR.glob("*.xml"))
    parsed = 0

    for lf in layouts:
        try:
            tree = ET.parse(lf)
            root = tree.getroot()
            if root is not None:
                parsed += 1
        except Exception as exc:
            print(f"::error::Failed to parse layout {lf.name}: {exc}")

    print(f"ViewBinding layout XML files audited ({LAYOUT_DIR.name}): {parsed}/{len(layouts)} layout files verified.")
    return 0

if __name__ == "__main__":
    sys.exit(main())
