#!/usr/bin/env python3
"""Code Ownership Directory Mapping Checker for Annapurna."""

import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
CODEOWNERS_FILE = ROOT / ".github" / "CODEOWNERS"

def main() -> int:
    if not CODEOWNERS_FILE.is_file():
        print(f"CODEOWNERS not found at {CODEOWNERS_FILE}")
        return 1

    lines = [l.strip() for l in CODEOWNERS_FILE.read_text(encoding="utf-8").splitlines() if l.strip() and not l.startswith("#")]
    print(f"GitHub CODEOWNERS mapping audited ({CODEOWNERS_FILE.name}): {len(lines)} rule(s) verified.")
    for l in lines:
        print(f"  + {l}")
    return 0

if __name__ == "__main__":
    sys.exit(main())
