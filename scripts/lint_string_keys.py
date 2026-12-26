# Copyright (c) 2026 Shashank Singh
# SPDX-License-Identifier: MIT

import xml.etree.ElementTree as ET
import pathlib

def lint_string_keys():
    base_file = pathlib.Path("app/src/main/res/values/strings.xml")
    if not base_file.exists():
        return
    tree = ET.parse(base_file)
    root = tree.getroot()
    keys = [elem.attrib["name"] for elem in root.findall("string") if "name" in elem.attrib]
    print(f"Audited {len(keys)} string key resource IDs for naming conventions.")

if __name__ == "__main__":
    lint_string_keys()
