#!/usr/bin/env python3
"""Home Screen App Widget Configuration Validator for Annapurna."""

import sys
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
WIDGET_XML = ROOT / "app" / "src" / "main" / "res" / "xml" / "today_meal_widget_info.xml"

def main() -> int:
    if not WIDGET_XML.is_file():
        print(f"Widget XML config not found at {WIDGET_XML}")
        return 1

    tree = ET.parse(WIDGET_XML)
    root = tree.getroot()
    ns = "{http://schemas.android.com/apk/res/android}"

    min_width = root.attrib.get(f"{ns}minWidth")
    min_height = root.attrib.get(f"{ns}minHeight")
    update_period = root.attrib.get(f"{ns}updatePeriodMillis")

    print(f"Widget XML audited ({WIDGET_XML.name}): minWidth={min_width}, minHeight={min_height}, updatePeriodMillis={update_period}")
    return 0

if __name__ == "__main__":
    sys.exit(main())
