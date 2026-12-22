#!/usr/bin/env python3
"""Unused Resource Cleaner & Auditor for Annapurna."""

import sys
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
LINT_REPORT = ROOT / "app" / "build" / "reports" / "lint-results-debug.xml"

def parse_unused_resources(xml_path: Path) -> list[dict[str, str]]:
    if not xml_path.is_file():
        print(f"Lint XML report not found at {xml_path}. Run './gradlew app:lintDebug' first.")
        return []

    tree = ET.parse(xml_path)
    root = tree.getroot()
    unused = []

    for issue in root.findall("issue"):
        issue_id = issue.attrib.get("id")
        if issue_id in ("UnusedResources", "UnusedIds"):
            message = issue.attrib.get("message", "")
            location = issue.find("location")
            file_path = location.attrib.get("file", "") if location is not None else ""
            unused.append({
                "id": issue_id,
                "message": message,
                "file": file_path
            })
    return unused

def main() -> int:
    unused = parse_unused_resources(LINT_REPORT)
    print(f"Unused resources found by Android Lint: {len(unused)}")
    for item in unused:
        print(f"  [{item['id']}] {item['message']} ({item['file']})")
    return 0

if __name__ == "__main__":
    sys.exit(main())
