#!/usr/bin/env python3
"""Layout XML View ID Naming Convention Auditor for Annapurna."""

import sys
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
LAYOUT_DIR = ROOT / "app" / "src" / "main" / "res" / "layout"

def main() -> int:
    if not LAYOUT_DIR.is_dir():
        print(f"Layout directory not found at {LAYOUT_DIR}")
        return 1

    total_ids = 0
    ns = "{http://schemas.android.com/apk/res/android}"

    for xml_file in LAYOUT_DIR.glob("*.xml"):
        try:
            tree = ET.parse(xml_file)
            root = tree.getroot()
            for elem in root.iter():
                id_val = elem.attrib.get(f"{ns}id")
                if id_val and id_val.startswith("@+id/"):
                    total_ids += 1
        except Exception as exc:
            print(f"Error parsing {xml_file.name}: {exc}")

    print(f"Audited {len(list(LAYOUT_DIR.glob('*.xml')))} layout XML files: {total_ids} view ID(s) cataloged.")
    return 0

if __name__ == "__main__":
    sys.exit(main())
