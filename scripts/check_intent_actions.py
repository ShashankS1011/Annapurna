#!/usr/bin/env python3
"""Android Intent Action & Manifest Alignment Auditor for Annapurna."""

import sys
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
MANIFEST_FILE = ROOT / "app" / "src" / "main" / "AndroidManifest.xml"

INTENT_ACTIONS = [
    "android.intent.action.MAIN",
    "android.intent.action.SEND",
    "android.appwidget.action.APPWIDGET_UPDATE",
    "android.intent.action.BOOT_COMPLETED",
]

def main() -> int:
    if not MANIFEST_FILE.is_file():
        print(f"AndroidManifest.xml not found at {MANIFEST_FILE}")
        return 1

    tree = ET.parse(MANIFEST_FILE)
    root = tree.getroot()
    ns = "{http://schemas.android.com/apk/res/android}"

    declared_actions = []
    for action in root.iter("action"):
        aname = action.attrib.get(f"{ns}name")
        if aname:
            declared_actions.append(aname)

    print(f"AndroidManifest intent actions audited ({len(declared_actions)} total):")
    for act in INTENT_ACTIONS:
        present = act in declared_actions
        print(f"  + {act}: present={present}")

    return 0

if __name__ == "__main__":
    sys.exit(main())
