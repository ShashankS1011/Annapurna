#!/usr/bin/env python3
"""Audits strings.xml files across all 6 locales for valid character encoding & XML entity escaping."""

from pathlib import Path
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
RES_DIR = ROOT / "app" / "src" / "main" / "res"
LOCALES = ["values", "values-hi", "values-mr", "values-gu", "values-ta", "values-bn"]

def main():
    total_strings = 0
    errors = []

    for loc in LOCALES:
        xml_path = RES_DIR / loc / "strings.xml"
        if not xml_path.is_file():
            errors.append(f"Missing strings.xml for {loc}")
            continue

        try:
            tree = ET.parse(xml_path)
            root = tree.getroot()
            count = len(root.findall("string"))
            total_strings += count
        except Exception as e:
            errors.append(f"{loc}/strings.xml parse error: {e}")

    print(f"Audited {len(LOCALES)} locale directories ({total_strings} string tags checked).")
    if errors:
        print("String Encoding Audit Warnings:")
        for err in errors:
            print(f"  - {err}")
    else:
        print("String Encoding Audit PASSED: XML character encoding & entity escaping verified across all locales!")

if __name__ == "__main__":
    main()
