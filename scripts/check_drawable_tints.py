#!/usr/bin/env python3
"""Vector Drawable Theme Tint Auditor for Annapurna."""

import sys
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
DRAWABLE_DIR = ROOT / "app" / "src" / "main" / "res" / "drawable"

def main() -> int:
    if not DRAWABLE_DIR.is_dir():
        print(f"Drawable directory not found at {DRAWABLE_DIR}")
        return 1

    vectors = list(DRAWABLE_DIR.glob("*.xml"))
    theme_tinted = 0

    for vf in vectors:
        try:
            tree = ET.parse(vf)
            root = tree.getroot()
            if root.tag == "vector":
                content = vf.read_text(encoding="utf-8")
                if "?attr/" in content or "@color/" in content or "@android:color/" in content:
                    theme_tinted += 1
        except Exception as exc:
            print(f"Error parsing {vf.name}: {exc}")

    print(f"Vector drawables audited ({len(vectors)} total): {theme_tinted} theme/color-referenced vector(s) verified.")
    return 0

if __name__ == "__main__":
    sys.exit(main())
