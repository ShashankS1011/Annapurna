#!/usr/bin/env python3
"""Audits XML vector drawables to ensure file sizes stay under 15 KB for optimal inflation speed."""

from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
DRAWABLE_DIR = ROOT / "app" / "src" / "main" / "res" / "drawable"

def main():
    max_kb = 15.0
    vectors_checked = 0
    oversized = []

    for xml_file in DRAWABLE_DIR.glob("*.xml"):
        text = xml_file.read_text(encoding="utf-8")
        if "<vector" in text:
            vectors_checked += 1
            size_kb = xml_file.stat().st_size / 1024.0
            if size_kb > max_kb:
                oversized.append((xml_file.name, size_kb))

    print(f"Audited {vectors_checked} vector drawables for asset size caps.")
    if oversized:
        print("Vector Asset Size Warnings:")
        for name, size in oversized:
            print(f"  - {name}: {size:.2f} KB exceeds {max_kb} KB limit")
    else:
        print("Vector Asset Size Audit PASSED: All vector drawables are within 15 KB size limit!")

if __name__ == "__main__":
    main()
