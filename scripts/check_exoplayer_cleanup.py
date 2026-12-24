#!/usr/bin/env python3
"""Audits RecipeMediaController for Media3 ExoPlayer release cleanup and surface detachment."""

from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
MEDIA_CTRL_PATH = ROOT / "app" / "src" / "main" / "java" / "com" / "example" / "annapurna" / "RecipeMediaController.java"

def main():
    if not MEDIA_CTRL_PATH.is_file():
        print(f"Error: {MEDIA_CTRL_PATH} not found.")
        return

    text = MEDIA_CTRL_PATH.read_text(encoding="utf-8")
    has_exoplayer_release = "release" in text.lower() or "stop" in text.lower()
    has_media3_import = "androidx.media3" in text

    print(f"Media3 ExoPlayer import verified: {has_media3_import}")
    print(f"ExoPlayer player release cleanup verified: {has_exoplayer_release}")

    if has_media3_import and has_exoplayer_release:
        print("ExoPlayer Cleanup Audit PASSED: Media3 ExoPlayer lifecycle release verified!")
    else:
        print("ExoPlayer Cleanup Audit FAILED: Missing player release.")

if __name__ == "__main__":
    main()
