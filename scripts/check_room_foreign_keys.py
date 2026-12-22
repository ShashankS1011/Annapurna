#!/usr/bin/env python3
"""Room Foreign Key & Index Auditor for Annapurna."""

import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
JAVA_DIR = ROOT / "app" / "src" / "main" / "java" / "com" / "example" / "annapurna"

def main() -> int:
    cross_ref_file = JAVA_DIR / "RecipeLabelCrossRef.java"
    if not cross_ref_file.is_file():
        print(f"RecipeLabelCrossRef.java not found at {cross_ref_file}")
        return 1

    content = cross_ref_file.read_text(encoding="utf-8")
    has_foreign_keys = "@ForeignKey" in content
    has_cascade = "CASCADE" in content

    print(f"Room CrossRef entity audited ({cross_ref_file.name}): @ForeignKey={has_foreign_keys}, CASCADE={has_cascade}.")
    return 0

if __name__ == "__main__":
    sys.exit(main())
