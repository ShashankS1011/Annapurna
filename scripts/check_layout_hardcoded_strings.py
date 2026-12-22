#!/usr/bin/env python3
"""Layout XML Hardcoded String & Accessibility Auditor for Annapurna."""

import sys
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
LAYOUT_DIR = ROOT / "app" / "src" / "main" / "res" / "layout"

def main() -> int:
    if not LAYOUT_DIR.is_dir():
        print(f"Layout directory not found at {LAYOUT_DIR}")
        return 1

    hardcoded_count = 0
    missing_desc_count = 0
    layout_files = list(LAYOUT_DIR.glob("*.xml"))

    for xml_file in layout_files:
        try:
            tree = ET.parse(xml_file)
            root = tree.getroot()
            for elem in root.iter():
                text_val = elem.attrib.get("{http://schemas.android.com/apk/res/android}text")
                if text_val and not text_val.startswith("@string/"):
                    hardcoded_count += 1

                tag = elem.tag.split("}")[-1] if "}" in elem.tag else elem.tag
                if tag in ("ImageView", "ImageButton"):
                    desc = elem.attrib.get("{http://schemas.android.com/apk/res/android}contentDescription")
                    if not desc:
                        missing_desc_count += 1
        except Exception as exc:
            print(f"Error parsing {xml_file.name}: {exc}")

    print(f"Audited {len(layout_files)} layout XMLs: {hardcoded_count} hardcoded text attributes, {missing_desc_count} missing contentDescriptions.")
    return 0

if __name__ == "__main__":
    sys.exit(main())
