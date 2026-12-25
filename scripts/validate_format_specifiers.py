#!/usr/bin/env python3
"""Audits format specifiers (%1$s, %2$d, etc.) across all 6 translation files to ensure argument count & ordering parity."""

from pathlib import Path
import re
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
RES_DIR = ROOT / "app" / "src" / "main" / "res"
LOCALES = ["values", "values-hi", "values-mr", "values-gu", "values-ta", "values-bn"]

SPECIFIER_RE = re.compile(r'%\d+\$[s|d|f]')

def parse_string_specifiers(file_path):
    specifiers_map = {}
    try:
        tree = ET.parse(file_path)
        root = tree.getroot()
        for child in root:
            if child.tag == "string" and "name" in child.attrib:
                name = child.attrib["name"]
                text = child.text or ""
                matches = SPECIFIER_RE.findall(text)
                if matches:
                    specifiers_map[name] = sorted(matches)
    except Exception as e:
        print(f"Error parsing {file_path}: {e}")
    return specifiers_map

def main():
    base_file = RES_DIR / "values" / "strings.xml"
    base_map = parse_string_specifiers(base_file)
    print(f"Base strings.xml contains {len(base_map)} strings with format specifiers.")

    mismatches = 0
    for locale in LOCALES[1:]:
        loc_file = RES_DIR / locale / "strings.xml"
        loc_map = parse_string_specifiers(loc_file)

        for name, base_specs in base_map.items():
            loc_specs = loc_map.get(name, [])
            if base_specs != loc_specs:
                print(f"[{locale}] Mismatch in '{name}': base={base_specs} vs {locale}={loc_specs}")
                mismatches += 1

    if mismatches == 0:
        print("Format Specifier Audit PASSED: All 6 locales have 100% format specifier parity!")
    else:
        print(f"Format Specifier Audit FAILED: {mismatches} mismatch(es) found.")

if __name__ == "__main__":
    main()
