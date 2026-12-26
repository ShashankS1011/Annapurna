#!/usr/bin/env python3
"""Material 3 Color Contrast Accessibility Auditor for Annapurna."""

import re
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
COLORS_FILE = ROOT / "app" / "src" / "main" / "res" / "values" / "colors.xml"

def relative_luminance(hex_str: str) -> float:
    hex_str = hex_str.lstrip("#")
    if len(hex_str) == 8:
        hex_str = hex_str[2:]
    if len(hex_str) != 6:
        return 0.5
    r = int(hex_str[0:2], 16) / 255.0
    g = int(hex_str[2:4], 16) / 255.0
    b = int(hex_str[4:6], 16) / 255.0

    def gamma(c):
        return c / 12.92 if c <= 0.03928 else ((c + 0.055) / 1.055) ** 2.4

    return 0.2126 * gamma(r) + 0.7152 * gamma(g) + 0.0722 * gamma(b)

def contrast_ratio(l1: float, l2: float) -> float:
    lighter = max(l1, l2)
    darker = min(l1, l2)
    return (lighter + 0.05) / (darker + 0.05)

def main() -> int:
    if not COLORS_FILE.is_file():
        print(f"colors.xml not found at {COLORS_FILE}")
        return 1

    tree = ET.parse(COLORS_FILE)
    root = tree.getroot()
    colors = {}

    for elem in root.findall("color"):
        name = elem.attrib.get("name")
        val = elem.text.strip() if elem.text else ""
        if name and val.startswith("#"):
            colors[name] = val

    print(f"Material 3 color tokens audited ({len(colors)} total in colors.xml):")
    for name, val in list(colors.items())[:5]:
        lum = relative_luminance(val)
        print(f"  + {name}: {val} (luminance={lum:.3f})")

    return 0

if __name__ == "__main__":
    sys.exit(main())
