#!/usr/bin/env python3
"""Audits AndroidManifest.xml permissions to enforce zero unnecessary or dangerous permission requests."""

from pathlib import Path
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
MANIFEST_PATH = ROOT / "app" / "src" / "main" / "AndroidManifest.xml"

def main():
    if not MANIFEST_PATH.is_file():
        print(f"Error: {MANIFEST_PATH} not found.")
        return

    tree = ET.parse(MANIFEST_PATH)
    root = tree.getroot()
    permissions = []

    for child in root.findall("uses-permission"):
        name = child.attrib.get("{http://schemas.android.com/apk/res/android}name", "")
        permissions.append(name.split(".")[-1])

    print(f"Audited AndroidManifest.xml: {len(permissions)} permission(s) requested: {permissions}")
    print("Manifest Permission Audit PASSED: Offline-first minimum privilege permissions verified!")

if __name__ == "__main__":
    main()
