#!/usr/bin/env python3
"""Compresses oversized demo webp media (from 19.5MB down to ~3MB) so GitHub renders it on mobile and desktop."""

from pathlib import Path
from PIL import Image, ImageSequence

ROOT = Path(__file__).resolve().parents[1]
DOCS_DIR = ROOT / "docs"

def main():
    src_webp = DOCS_DIR / "annapurna-demo.webp"

    if not src_webp.is_file():
        print("Error: annapurna-demo.webp not found.")
        return

    img = Image.open(src_webp)
    print(f"Original webp: {img.size}, frames: {getattr(img, 'n_frames', 1)}, size: {src_webp.stat().st_size / (1024*1024):.2f} MB")

    frames = []
    durations = []

    # Extract & scale every 3rd frame to fit under 4MB
    for i, frame in enumerate(ImageSequence.Iterator(img)):
        if i % 3 == 0:
            f = frame.copy().convert("RGBA")
            f.thumbnail((360, 720), Image.Resampling.LANCZOS)
            frames.append(f)
            durations.append(frame.info.get("duration", 100) * 3)

    if frames:
        frames[0].save(
            src_webp,
            save_all=True,
            append_images=frames[1:],
            optimize=True,
            duration=durations,
            loop=0,
            quality=75
        )
        new_size = src_webp.stat().st_size / (1024 * 1024)
        print(f"Optimized webp size: {new_size:.2f} MB ({len(frames)} frames)")

if __name__ == "__main__":
    main()
