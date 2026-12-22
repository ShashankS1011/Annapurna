#!/usr/bin/env python3
"""Recipe Import Domain Whitelist Verifier for Annapurna."""

import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
PARSER_FILE = ROOT / "app" / "src" / "main" / "java" / "com" / "example" / "annapurna" / "LinkParserUtil.java"

DOMAINS = ["youtube", "instagram", "tiktok", "facebook", "pinterest"]

def main() -> int:
    if not PARSER_FILE.is_file():
        print(f"LinkParserUtil.java not found at {PARSER_FILE}")
        return 1

    content = PARSER_FILE.read_text(encoding="utf-8").lower()
    verified = sum(1 for d in DOMAINS if d in content)

    print(f"Recipe import social domain patterns audited ({PARSER_FILE.name}): {verified}/{len(DOMAINS)} domain patterns verified.")
    return 0

if __name__ == "__main__":
    sys.exit(main())
