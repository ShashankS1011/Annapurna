#!/usr/bin/env python3
"""Audits layout XML view hierarchy depth to prevent view inflation jank."""

from pathlib import Path
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
LAYOUT_DIR = ROOT / "app" / "src" / "main" / "res" / "layout"

def get_max_depth(element):
    if not len(element):
        return 1
    return 1 + max(get_max_depth(child) for child in element)

def main():
    layout_files = list(LAYOUT_DIR.glob("*.xml"))
    max_depth_found = 0
    deep_layouts = []

    for xml_file in layout_files:
        try:
            tree = ET.parse(xml_file)
            root = tree.getroot()
            depth = get_max_depth(root)
            if depth > max_depth_found:
                max_depth_found = depth
            if depth > 10:
                deep_layouts.append((xml_file.name, depth))
        except Exception as e:
            print(f"Warning parsing {xml_file.name}: {e}")

    print(f"Audited {len(layout_files)} layout XML files (Max view depth found: {max_depth_found}).")
    if deep_layouts:
        print("UI Rendering Jank Audit Warnings:")
        for name, d in deep_layouts:
            print(f"  - {name}: depth={d} exceeds 10 levels")
    else:
        print("UI Rendering Jank Audit PASSED: View hierarchy depths are within 10 levels!")

if __name__ == "__main__":
    main()
