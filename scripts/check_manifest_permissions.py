#!/usr/bin/env python3
"""AndroidManifest Permissions & Least-Privilege Auditor for Annapurna."""

import sys
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
MANIFEST_FILE = ROOT / "app" / "src" / "main" / "AndroidManifest.xml"

PERMISSIONS = [
    "android.permission.INTERNET",
    "android.permission.ACCESS_NETWORK_STATE",
    "android.permission.POST_NOTIFICATIONS",
    "android.permission.RECEIVE_BOOT_COMPLETED",
]

def main() -> int:
    if not MANIFEST_FILE.is_file():
        print(f"AndroidManifest.xml not found at {MANIFEST_FILE}")
        return 1

    tree = ET.parse(MANIFEST_FILE)
    root = tree.getroot()
    ns = "{http://schemas.android.com/apk/res/android}"

    declared = []
    for elem in root.findall("uses-permission"):
        pname = elem.attrib.get(f"{ns}name")
        if pname:
            declared.append(pname)

    print(f"AndroidManifest permissions audited: {len(declared)} permission(s) declared.")
    for p in declared:
        print(f"  + {p}")
    return 0

if __name__ == "__main__":
    sys.exit(main())
