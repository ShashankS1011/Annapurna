#!/usr/bin/env python3
"""Recipe Web Scraper Fixture Validator for Annapurna."""

import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
FIXTURES_DIR = ROOT / "app" / "src" / "test" / "resources" / "fixtures"

def main() -> int:
    if not FIXTURES_DIR.is_dir():
        print(f"Recipe fixtures directory not found at {FIXTURES_DIR}")
        return 0

    fixtures = list(FIXTURES_DIR.glob("*.html")) + list(FIXTURES_DIR.glob("*.json"))
    print(f"Recipe parser test fixtures found: {len(fixtures)}")
    for f in fixtures:
        size_kb = f.stat().st_size / 1024
        print(f"  + {f.name}: {size_kb:.1f} KB")
    return 0

if __name__ == "__main__":
    sys.exit(main())
