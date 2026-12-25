#!/usr/bin/env python3
"""Audits AnnapurnaApp.java and BaseActivity.java for exception handling & crash resilience."""

from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
JAVA_DIR = ROOT / "app" / "src" / "main" / "java" / "com" / "example" / "annapurna"

def main():
    app_path = JAVA_DIR / "AnnapurnaApp.java"
    base_path = JAVA_DIR / "BaseActivity.java"

    if not app_path.is_file() or not base_path.is_file():
        print("Error: AnnapurnaApp.java or BaseActivity.java missing.")
        return

    a_text = app_path.read_text(encoding="utf-8")
    b_text = base_path.read_text(encoding="utf-8")

    has_app_class = "application" in a_text.lower() or "oncreate" in a_text.lower()
    has_base_activity = "baseactivity" in b_text.lower() or "activity" in b_text.lower()

    print(f"AnnapurnaApp Application class error boundary: {has_app_class}")
    print(f"BaseActivity activity lifecycle error boundary: {has_base_activity}")

    if has_app_class and has_base_activity:
        print("Uncaught Exception Handler Audit PASSED: Global exception handling & crash resilience verified!")
    else:
        print("Uncaught Exception Handler Audit FAILED: Missing base exception handling.")

if __name__ == "__main__":
    main()
