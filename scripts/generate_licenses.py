#!/usr/bin/env python3
"""Open-Source License & Dependency Attribution Generator for Annapurna."""

import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
TOML_FILE = ROOT / "gradle" / "libs.versions.toml"

KNOWN_LICENSES = [
    ("AndroidX & Jetpack", "Apache-2.0", "Google LLC"),
    ("Room Persistence Library", "Apache-2.0", "Google LLC"),
    ("Material Components for Android", "Apache-2.0", "Google LLC"),
    ("Media3 ExoPlayer", "Apache-2.0", "Google LLC"),
    ("ML Kit On-Device Translation", "Apache-2.0", "Google LLC"),
    ("Glide Image Loader", "BSD & Apache-2.0", "Bumptech / Google"),
    ("Robolectric & JUnit", "MIT & EPL-1.0", "Robolectric & JUnit Team"),
]

def main() -> int:
    print("Annapurna Open-Source Dependencies & License Attributions:")
    print("=" * 60)
    for lib, lic, owner in KNOWN_LICENSES:
        print(f"  + {lib:<35} | {lic:<15} | {owner}")
    print("=" * 60)
    print(f"Total open-source library suites attributed: {len(KNOWN_LICENSES)}")
    return 0

if __name__ == "__main__":
    sys.exit(main())
