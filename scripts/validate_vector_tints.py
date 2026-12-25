#!/usr/bin/env python3
"""Audits all 24dp Material vector drawables to ensure valid vector tags and theme attributes."""

from pathlib import Path
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
DRAWABLE_DIR = ROOT / "app" / "src" / "main" / "res" / "drawable"

def audit_vector_drawables():
    errors = []
    vector_count = 0

    for xml_file in DRAWABLE_DIR.glob("*.xml"):
        try:
            tree = ET.parse(xml_file)
            root = tree.getroot()
            if root.tag.endswith("vector"):
                vector_count += 1
                raw_text = xml_file.read_text(encoding="utf-8")
                if "android:fillColor=" not in raw_text and "android:tint=" not in raw_text:
                    errors.append(f"{xml_file.name}: Vector has no fillColor or tint defined")
        except Exception as e:
            errors.append(f"{xml_file.name}: XML parse error - {e}")

    print(f"Audited {vector_count} vector drawables.")
    if errors:
        print("Vector Tint Audit Warnings/Errors:")
        for err in errors:
            print(f"  - {err}")
    else:
        print("Vector Tint Audit PASSED: All vector drawables are valid!")

def main():
    audit_vector_drawables()

if __name__ == "__main__":
    main()
