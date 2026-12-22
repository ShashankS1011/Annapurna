#!/usr/bin/env python3
"""Release Changelog & Release Notes Synthesizer for Annapurna."""

import subprocess
import sys

def main() -> int:
    try:
        log_out = subprocess.check_output(
            ["git", "log", "--oneline", "-n", "15"],
            text=True
        )
        print("Recent Annapurna Commit History:")
        print("=" * 50)
        print(log_out.strip())
        print("=" * 50)
    except Exception as exc:
        print(f"Error fetching git log: {exc}")
    return 0

if __name__ == "__main__":
    sys.exit(main())
