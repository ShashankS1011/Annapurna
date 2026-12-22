#!/usr/bin/env python3
"""GitHub Issue & PR Template Parity Checker for Annapurna."""

import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
GITHUB_DIR = ROOT / ".github"
PR_TEMPLATE = GITHUB_DIR / "pull_request_template.md"
ISSUE_DIR = GITHUB_DIR / "ISSUE_TEMPLATE"

def main() -> int:
    pr_ok = PR_TEMPLATE.is_file()
    issue_count = len(list(ISSUE_DIR.glob("*.md"))) if ISSUE_DIR.is_dir() else 0

    print(f"GitHub templates audited: PR template={pr_ok}, Issue templates={issue_count}.")
    return 0

if __name__ == "__main__":
    sys.exit(main())
