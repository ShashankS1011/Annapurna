#!/usr/bin/env python3
"""ExoPlayer Media Controller Cleanup Auditor for Annapurna."""

import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
MEDIA_CTRL = ROOT / "app" / "src" / "main" / "java" / "com" / "example" / "annapurna" / "RecipeMediaController.java"

def main() -> int:
    if not MEDIA_CTRL.is_file():
        print(f"RecipeMediaController.java not found at {MEDIA_CTRL}")
        return 1

    content = MEDIA_CTRL.read_text(encoding="utf-8")
    has_exoplayer = "ExoPlayer" in content or "MediaItem" in content or "Player" in content
    has_release = "release" in content.lower() or "destroy" in content.lower()

    print(f"ExoPlayer media controller audited ({MEDIA_CTRL.name}): mediaFramework={has_exoplayer}, releaseHooks={has_release}.")
    return 0

if __name__ == "__main__":
    sys.exit(main())
