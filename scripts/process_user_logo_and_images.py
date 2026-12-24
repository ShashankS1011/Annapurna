#!/usr/bin/env python3
"""Processes user-uploaded WebP images to update README image links, Play Store icon, and app launcher mipmap icons."""

from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
DOCS_DIR = ROOT / "docs"
RES_DIR = ROOT / "app" / "src" / "main" / "res"
FASTLANE_DIR = ROOT / "fastlane" / "metadata" / "android" / "en-US" / "images"

def main():
    logo_webp = DOCS_DIR / "annapurna-logo.webp"
    social_webp = DOCS_DIR / "social-preview-m3.webp"
    palette_webp = DOCS_DIR / "spice-themes-palette-m3.webp"

    if not logo_webp.is_file():
        print(f"Error: {logo_webp} not found")
        return

    # Convert WebP to PNG for GitHub Social Preview & Fastlane compatibility
    if social_webp.is_file():
        img = Image.open(social_webp).convert("RGBA")
        img.save(DOCS_DIR / "social-preview-m3.png", "PNG", quality=95)
        print("Updated docs/social-preview-m3.png from user WebP")

    if palette_webp.is_file():
        img = Image.open(palette_webp).convert("RGBA")
        img.save(DOCS_DIR / "spice-themes-palette-m3.png", "PNG", quality=95)
        print("Updated docs/spice-themes-palette-m3.png from user WebP")

    # Open user pot logo image
    logo_img = Image.open(logo_webp).convert("RGBA")
    logo_512 = logo_img.resize((512, 512), Image.Resampling.LANCZOS)

    # Save to docs and fastlane metadata
    FASTLANE_DIR.mkdir(parents=True, exist_ok=True)
    logo_512.save(DOCS_DIR / "annapurna-logo.png", "PNG", quality=95)
    logo_512.save(FASTLANE_DIR / "icon.png", "PNG", quality=95)
    print("Updated fastlane icon.png and docs/annapurna-logo.png")

    # Densities for mipmap launcher icons
    densities = {
        "mipmap-mdpi": 48,
        "mipmap-hdpi": 72,
        "mipmap-xhdpi": 96,
        "mipmap-xxhdpi": 144,
        "mipmap-xxxhdpi": 192,
    }

    for folder_name, dim in densities.items():
        target_folder = RES_DIR / folder_name
        target_folder.mkdir(parents=True, exist_ok=True)
        resized = logo_img.resize((dim, dim), Image.Resampling.LANCZOS)
        resized.save(target_folder / "ic_launcher.png", "PNG")
        resized.save(target_folder / "ic_launcher_round.png", "PNG")
        print(f"Updated {folder_name} ({dim}x{dim})")

    print("All app launcher icons and store graphics updated from user upload!")

if __name__ == "__main__":
    main()
