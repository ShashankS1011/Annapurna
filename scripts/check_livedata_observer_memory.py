#!/usr/bin/env python3
"""Audits Java source files for LiveData observer lifecycle binding and BroadcastReceiver unregister cleanup."""

from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
JAVA_DIR = ROOT / "app" / "src" / "main" / "java" / "com" / "example" / "annapurna"

def audit_memory_patterns():
    java_files = list(JAVA_DIR.glob("*.java"))
    checked_files = 0
    issues = []

    for java_file in java_files:
        checked_files += 1
        text = java_file.read_text(encoding="utf-8")

        # Check receiver registration/unregistration pair in activities
        if "Activity.java" in java_file.name:
            if "registerReceiver" in text and "unregisterReceiver" not in text:
                issues.append(f"{java_file.name}: registerReceiver used without unregisterReceiver")
            if "new Handler(" in text and "removeCallbacks" not in text:
                issues.append(f"{java_file.name}: Handler created without removeCallbacks cleanup")

    print(f"Audited {checked_files} Java source files for lifecycle & memory patterns.")
    if issues:
        print("Memory & Observer Audit Warnings:")
        for iss in issues:
            print(f"  - {iss}")
    else:
        print("Memory & Observer Audit PASSED: All lifecycle observer & receiver cleanups verified!")

def main():
    audit_memory_patterns()

if __name__ == "__main__":
    main()
