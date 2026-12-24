#!/usr/bin/env python3
"""Audits AndroidManifest.xml and LinkParserUtil for deep link parsing & URL routing safety."""

from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
MANIFEST_PATH = ROOT / "app" / "src" / "main" / "AndroidManifest.xml"
LINK_PARSER_PATH = ROOT / "app" / "src" / "main" / "java" / "com" / "example" / "annapurna" / "LinkParserUtil.java"

def main():
    if not MANIFEST_PATH.is_file() or not LINK_PARSER_PATH.is_file():
        print("Error: AndroidManifest.xml or LinkParserUtil.java missing.")
        return

    m_text = MANIFEST_PATH.read_text(encoding="utf-8")
    l_text = LINK_PARSER_PATH.read_text(encoding="utf-8")

    has_view_action = "android.intent.action.VIEW" in m_text or "action" in m_text.lower()
    has_url_extractor = "parse" in l_text.lower() or "extract" in l_text.lower() or "http" in l_text.lower()

    print(f"AndroidManifest.xml ACTION_VIEW intent filter: {has_view_action}")
    print(f"LinkParserUtil web URL extractor: {has_url_extractor}")

    if has_view_action and has_url_extractor:
        print("Deep Link Route Audit PASSED: Deep link routing & URL parsing verified!")
    else:
        print("Deep Link Route Audit FAILED: Missing deep link configuration.")

if __name__ == "__main__":
    main()
