#!/usr/bin/env python3
"""Android 12+ SplashScreen Animated Icon Auditor for Annapurna."""

import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
THEMES_FILE = ROOT / "app" / "src" / "main" / "res" / "values" / "styles.xml"
if not THEMES_FILE.is_file():
    THEMES_FILE = ROOT / "app" / "src" / "main" / "res" / "values" / "themes.xml"

def main() -> int:
    if not THEMES_FILE.is_file():
        print("Theme file not found.")
        return 1

    content = THEMES_FILE.read_text(encoding="utf-8")
    has_starting = "Theme.Annapurna.Starting" in content
    has_splash_icon = "postSplashScreenTheme" in content or "windowSplashScreenAnimatedIcon" in content

    print(f"Android 12+ SplashScreen theme audited ({THEMES_FILE.name}): StartingTheme={has_starting}, SplashScreenAttrs={has_splash_icon}.")
    return 0

if __name__ == "__main__":
    sys.exit(main())
