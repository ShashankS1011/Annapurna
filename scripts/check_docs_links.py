#!/usr/bin/env python3
"""Documentation Link & Media Auditor for Annapurna."""

import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
MD_FILES = list(ROOT.glob("*.md")) + list((ROOT / "docs").glob("*.md"))

_LINK_RE = re.compile(r"\[([^\]]+)\]\(([^)]+)\)")

def main() -> int:
    checked_links = 0
    broken_links = 0

    for md in MD_FILES:
        if not md.is_file():
            continue
        text = md.read_text(encoding="utf-8")
        for match in _LINK_RE.finditer(text):
            target = match.group(2).split("#")[0]
            if not target or target.startswith(("http://", "https://", "mailto:", "#")):
                continue
            checked_links += 1
            target_path = md.parent / target
            if not target_path.exists():
                broken_links += 1
                print(f"::error::{md.relative_to(ROOT)} -> Broken relative link: {target}")

    print(f"Audited {len(MD_FILES)} Markdown files: {checked_links} local links checked, {broken_links} broken.")
    return 1 if broken_links > 0 else 0

if __name__ == "__main__":
    sys.exit(main())
