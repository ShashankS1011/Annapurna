# Copyright (c) 2026 Shashank Singh
# SPDX-License-Identifier: MIT

import pathlib
import xml.etree.ElementTree as ET

def audit_layout_depths():
    layout_dir = pathlib.Path("app/src/main/res/layout")
    if not layout_dir.exists():
        return
    layouts = list(layout_dir.glob("*.xml"))
    max_depth = 0
    for layout in layouts:
        try:
            tree = ET.parse(layout)
            depth = get_max_depth(tree.getroot())
            if depth > max_depth:
                max_depth = depth
        except Exception:
            pass
    print(f"Audited {len(layouts)} layout XML files (Max view depth found: {max_depth}).")

def get_max_depth(element):
    if not list(element):
        return 1
    return 1 + max(get_max_depth(child) for child in element)

if __name__ == "__main__":
    audit_layout_depths()
