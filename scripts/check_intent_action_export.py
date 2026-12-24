#!/usr/bin/env python3
"""Audits AndroidManifest.xml components for explicit android:exported flags and intent security."""

from pathlib import Path
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
MANIFEST_PATH = ROOT / "app" / "src" / "main" / "AndroidManifest.xml"

def audit_manifest():
    if not MANIFEST_PATH.is_file():
        print(f"Error: {MANIFEST_PATH} not found.")
        return

    tree = ET.parse(MANIFEST_PATH)
    root = tree.getroot()
    app = root.find("application")
    if app is None:
        print("Error: application element not found in AndroidManifest.xml")
        return

    component_tags = ["activity", "service", "receiver", "provider"]
    components_checked = 0
    issues = []

    for tag in component_tags:
        for elem in app.findall(tag):
            components_checked += 1
            name = elem.attrib.get("{http://schemas.android.com/apk/res/android}name", tag)
            intent_filters = elem.findall("intent-filter")
            exported = elem.attrib.get("{http://schemas.android.com/apk/res/android}exported")

            if intent_filters and exported is None:
                issues.append(f"{name}: Has intent-filter but missing explicit android:exported attribute")

    print(f"Audited {components_checked} manifest components in AndroidManifest.xml.")
    if issues:
        print("Manifest Intent Security Audit Warnings:")
        for iss in issues:
            print(f"  - {iss}")
    else:
        print("Manifest Intent Security Audit PASSED: All exported components & intent-filters compliant with Android 12+ (API 31+)!")

def main():
    audit_manifest()

if __name__ == "__main__":
    main()
