#!/usr/bin/env python3
"""Installs a local git pre-commit hook that automatically executes python scripts/run_all_audits.py."""

from pathlib import Path
import sys

ROOT = Path(__file__).resolve().parents[1]
HOOKS_DIR = ROOT / ".git" / "hooks"

PRE_COMMIT_SCRIPT = """#!/bin/sh
echo "=================================================="
echo "🚀 Running Annapurna Pre-Commit Master Audit Suite"
echo "=================================================="
if command -v python >/dev/null 2>&1; then
    python scripts/run_all_audits.py
elif command -v python3 >/dev/null 2>&1; then
    python3 scripts/run_all_audits.py
fi

if [ $? -ne 0 ]; then
    echo "❌ Pre-commit audit suite failed. Commit aborted."
    exit 1
fi
"""

def main():
    if not HOOKS_DIR.is_dir():
        print(f"Note: {HOOKS_DIR} does not exist (not a git repository). Skipping hook installation.")
        return

    hook_path = HOOKS_DIR / "pre-commit"
    hook_path.write_text(PRE_COMMIT_SCRIPT, encoding="utf-8")

    try:
        hook_path.chmod(0o755)
    except Exception:
        pass

    print(f"Installed git pre-commit hook at {hook_path}")
    print("Git Pre-Commit Hook Installer PASSED: Pre-commit audit hook ready!")

if __name__ == "__main__":
    main()
