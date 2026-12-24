#!/usr/bin/env python3
"""Updates Annapurna app launcher mipmaps and Play Store icon from docs/annapurna-logo.png."""

from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
DOCS_DIR = ROOT / "docs"
RES_DIR = ROOT / "app" / "src" / "main" / "res"
FASTLANE_DIR = ROOT / "fastlane" / "metadata" / "android" / "en-US" / "images"

def main():
    logo_path = DOCS_DIR / "annapurna-logo.png"
    if not logo_path.is_file():
        print(f"Error: {logo_path} not found")
        return

    img = Image.open(logo_path).convert("RGBA")
    print(f"Loaded logo from {logo_path} ({img.size[0]}x{img.size[1]})")

    # Save 512x512 icon for Fastlane / Play Store
    FASTLANE_DIR.mkdir(parents=True, exist_ok=True)
    icon_512 = img.resize((512, 512), Image.Resampling.LANCZOS)
    icon_512.save(FASTLANE_DIR / "icon.png", "PNG", quality=95)
    print("Updated fastlane icon.png (512x512)")

    # Resizing densities for launcher mipmaps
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

        # Remove old webp files to prevent AGP merger duplicate resource errors
        for old_webp in target_folder.glob("*.webp"):
            old_webp.unlink()

        resized = img.resize((dim, dim), Image.Resampling.LANCZOS)
        resized.save(target_folder / "ic_launcher.png", "PNG")
        resized.save(target_folder / "ic_launcher_round.png", "PNG")
        print(f"Updated {folder_name} ({dim}x{dim})")

    print("App launcher icons successfully updated from clay pot logo!")

if __name__ == "__main__":
    main()
