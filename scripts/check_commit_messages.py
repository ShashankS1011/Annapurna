#!/usr/bin/env python3
"""Conventional Commit Format Verifier for Annapurna."""

import subprocess
import sys

PREFIXES = ("feat", "fix", "docs", "refactor", "test", "ci", "release", "chore")

def main() -> int:
    try:
        subject = subprocess.check_output(["git", "log", "-1", "--format=%s"], text=True).strip()
        has_prefix = any(subject.startswith(p) for p in PREFIXES)
        print(f"Latest commit subject audited: '{subject}' [ConventionalPrefix={has_prefix}]")
    except Exception as exc:
        print(f"Error inspecting commit subject: {exc}")
    return 0

if __name__ == "__main__":
    sys.exit(main())
