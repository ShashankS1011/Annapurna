# Copyright (c) 2026 Shashank Singh
# SPDX-License-Identifier: MIT

import xml.etree.ElementTree as ET
import pathlib
import sys

def audit_missing_translation_keys():
    base_file = pathlib.Path("app/src/main/res/values/strings.xml")
    if not base_file.exists():
        print("Base strings.xml not found")
        return

    tree = ET.parse(base_file)
    root = tree.getroot()
    base_keys = {elem.attrib["name"]: elem.text for elem in root.findall("string") if "name" in elem.attrib}

    locales = ["hi", "mr", "gu", "ta", "bn"]
    for loc in locales:
        loc_file = pathlib.Path(f"app/src/main/res/values-{loc}/strings.xml")
        if not loc_file.exists():
            continue
        loc_tree = ET.parse(loc_file)
        loc_keys = {elem.attrib["name"] for elem in loc_tree.getroot().findall("string") if "name" in elem.attrib}
        missing = set(base_keys.keys()) - loc_keys
        print(f"[{loc}] Missing string keys: {len(missing)}")

if __name__ == "__main__":
    audit_missing_translation_keys()
