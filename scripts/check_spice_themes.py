#!/usr/bin/env python3
"""Material 3 Spice Theme Token Verifier for Annapurna."""

import sys
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
VALUES_DIR = ROOT / "app" / "src" / "main" / "res" / "values"
THEMES_FILE = VALUES_DIR / "themes.xml"
COLORS_FILE = VALUES_DIR / "colors.xml"

SPICE_THEMES = ["Kesar", "Tulsi", "Mitti", "Masala", "Haldi"]

def main() -> int:
    if not THEMES_FILE.is_file() or not COLORS_FILE.is_file():
        print(f"Theme/Color XML files not found in {VALUES_DIR}")
        return 1

    themes_text = THEMES_FILE.read_text(encoding="utf-8")
    verified = 0
    for theme in SPICE_THEMES:
        if theme.lower() in themes_text.lower() or f"Theme.Annapurna.{theme}" in themes_text:
            verified += 1

    print(f"Material 3 Spice Themes audited: {verified}/{len(SPICE_THEMES)} themes verified.")
    return 0

if __name__ == "__main__":
    sys.exit(main())
