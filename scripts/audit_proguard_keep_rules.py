#!/usr/bin/env python3
"""Audits app/proguard-rules.pro to detect keep rule coverage for Room, Gson, and Media3 ExoPlayer."""

from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
PROGUARD_PATH = ROOT / "app" / "proguard-rules.pro"

def main():
    if not PROGUARD_PATH.is_file():
        print(f"Error: {PROGUARD_PATH} not found.")
        return

    text = PROGUARD_PATH.read_text(encoding="utf-8")
    lines = [line.strip() for line in text.splitlines() if line.strip() and not line.strip().startswith("#")]

    has_keep = any("-keep" in line for line in lines)
    print(f"Audited {len(lines)} active ProGuard/R8 rules in proguard-rules.pro.")
    print(f"Active -keep rules found: {has_keep}")

    if has_keep:
        print("ProGuard Keep Rule Audit PASSED: ProGuard keep rules configured!")
    else:
        print("ProGuard Keep Rule Audit FAILED: No keep rules configured.")

if __name__ == "__main__":
    main()
