#!/usr/bin/env python3
"""Image Asset Compression & WebP Auditor for Annapurna."""

import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
RES_DIR = ROOT / "app" / "src" / "main" / "res"
DOCS_DIR = ROOT / "docs"

LARGE_ASSET_THRESHOLD_KB = 350.0

def main() -> int:
    large_assets = []
    total_images = 0

    for search_dir in (RES_DIR, DOCS_DIR):
        if not search_dir.is_dir():
            continue
        for ext in ("*.png", "*.jpg", "*.jpeg"):
            for img in search_dir.rglob(ext):
                total_images += 1
                size_kb = img.stat().st_size / 1024
                if size_kb > LARGE_ASSET_THRESHOLD_KB:
                    large_assets.append((img.relative_to(ROOT), size_kb))

    print(f"Audited {total_images} static image assets across res/ and docs/.")
    if large_assets:
        print(f"Image assets exceeding {LARGE_ASSET_THRESHOLD_KB} KB:")
        for path, size in large_assets:
            print(f"  ::warning:: {path}: {size:.1f} KB (consider WebP or PNGquant compression)")
    return 0

if __name__ == "__main__":
    sys.exit(main())
