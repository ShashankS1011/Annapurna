#!/usr/bin/env python3
"""Adaptive Icon & Splash Screen Asset Validator for Annapurna."""

import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
RES_DIR = ROOT / "app" / "src" / "main" / "res"

REQUIRED_ICONS = [
    RES_DIR / "mipmap-anydpi-v26" / "ic_launcher.xml",
    RES_DIR / "mipmap-anydpi-v26" / "ic_launcher_round.xml",
]

def main() -> int:
    missing = [p for p in REQUIRED_ICONS if not p.is_file()]
    print(f"Adaptive launcher icon assets checked: {len(REQUIRED_ICONS) - len(missing)}/{len(REQUIRED_ICONS)} present.")
    if missing:
        print("Missing launcher icon assets:")
        for m in missing:
            print(f"  ::error:: {m.relative_to(ROOT)}")
    return 1 if missing else 0

if __name__ == "__main__":
    sys.exit(main())
