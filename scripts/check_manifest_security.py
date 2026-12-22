#!/usr/bin/env python3
"""AndroidManifest Security & Exported Component Auditor for Annapurna."""

import sys
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
MANIFEST_FILE = ROOT / "app" / "src" / "main" / "AndroidManifest.xml"

def main() -> int:
    if not MANIFEST_FILE.is_file():
        print(f"AndroidManifest.xml not found at {MANIFEST_FILE}")
        return 1

    tree = ET.parse(MANIFEST_FILE)
    root = tree.getroot()
    app = root.find("application")
    if app is None:
        print("Application element missing in AndroidManifest.xml")
        return 1

    components = 0
    exported_components = 0
    ns = "{http://schemas.android.com/apk/res/android}"

    for tag in ("activity", "receiver", "service", "provider"):
        for elem in app.findall(tag):
            components += 1
            exported = elem.attrib.get(f"{ns}exported")
            if exported in ("true", "True"):
                exported_components += 1
                name = elem.attrib.get(f"{ns}name", tag)
                print(f"  + Exported component ({tag}): {name}")

    print(f"AndroidManifest audited: {components} component(s) total | {exported_components} exported.")
    return 0

if __name__ == "__main__":
    sys.exit(main())
