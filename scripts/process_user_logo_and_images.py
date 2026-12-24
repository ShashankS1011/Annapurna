#!/usr/bin/env python3
"""Build launcher and store icons from the uploaded PNG artwork."""

import sys
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
DOCS_DIR = ROOT / "docs"
RES_DIR = ROOT / "app" / "src" / "main" / "res"
FASTLANE_DIR = ROOT / "fastlane" / "metadata" / "android" / "en-US" / "images"

REQUIRED_ARTWORK = (
    "annapurna-logo.png",
    "social-preview-m3.png",
    "spice-themes-palette-m3.png",
)

MIPMAP_SIZES = {
    "mipmap-mdpi": 48,
    "mipmap-hdpi": 72,
    "mipmap-xhdpi": 96,
    "mipmap-xxhdpi": 144,
    "mipmap-xxxhdpi": 192,
}


def save_icon(logo, path, size):
    path.parent.mkdir(parents=True, exist_ok=True)
    logo.resize((size, size), Image.Resampling.LANCZOS).save(path, "PNG")
    print(f"Wrote {path.relative_to(ROOT)}")


def main():
    missing = [name for name in REQUIRED_ARTWORK if not (DOCS_DIR / name).is_file()]
    if missing:
        for name in missing:
            print(f"Error: docs/{name} not found", file=sys.stderr)
        return 1

    with Image.open(DOCS_DIR / "annapurna-logo.png") as source:
        logo = source.convert("RGBA")

    save_icon(logo, DOCS_DIR / "annapurna-logo.png", 512)
    save_icon(logo, FASTLANE_DIR / "icon.png", 512); save_icon(logo, RES_DIR / "drawable-nodpi" / "annapurna_logo.png", 512)
    for folder, size in MIPMAP_SIZES.items():
        save_icon(logo, RES_DIR / folder / "ic_launcher.png", size)
        save_icon(logo, RES_DIR / folder / "ic_launcher_round.png", size)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
