#!/usr/bin/env python3
"""Vector Drawable Path Data Optimizer for Annapurna."""

import re
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
DRAWABLE_DIR = ROOT / "app" / "src" / "main" / "res" / "drawable"

_FLOAT_RE = re.compile(r"(\d+\.\d{3,})")

def optimize_path_data(path_str: str) -> str:
    def _trim(m: re.Match) -> str:
        val = float(m.group(1))
        return f"{val:.2f}".rstrip("0").rstrip(".")
    return _FLOAT_RE.sub(_trim, path_str)

def main() -> int:
    if not DRAWABLE_DIR.is_dir():
        print(f"Drawable directory not found at {DRAWABLE_DIR}")
        return 1

    optimized_count = 0
    for xml_file in sorted(DRAWABLE_DIR.glob("*.xml")):
        try:
            content = xml_file.read_text(encoding="utf-8")
            if "<vector" not in content:
                continue
            new_content = optimize_path_data(content)
            if new_content != content:
                xml_file.write_text(new_content, encoding="utf-8")
                optimized_count += 1
        except Exception as exc:
            print(f"Error processing {xml_file.name}: {exc}")

    print(f"Vector drawables processed: {optimized_count} file(s) optimized.")
    return 0

if __name__ == "__main__":
    sys.exit(main())
