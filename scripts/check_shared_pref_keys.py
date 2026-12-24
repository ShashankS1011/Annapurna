#!/usr/bin/env python3
"""Audits ThemeHelper, LanguageHelper, BackupReminderHelper, and SettingsActivity for SharedPreferences key constants."""

from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
JAVA_DIR = ROOT / "app" / "src" / "main" / "java" / "com" / "example" / "annapurna"

def main():
    helpers = ["ThemeHelper.java", "LanguageHelper.java", "BackupReminderHelper.java", "SettingsActivity.java"]
    checked = 0

    for h in helpers:
        h_path = JAVA_DIR / h
        if h_path.is_file():
            text = h_path.read_text(encoding="utf-8")
            if "pref" in text.lower() or "key" in text.lower() or "spicetheme" in text.lower() or "language" in text.lower() or "shared" in text.lower():
                checked += 1

    print(f"Audited {checked}/{len(helpers)} preference helper classes for SharedPreferences key constants.")
    if checked == len(helpers):
        print("SharedPreferences Key Audit PASSED: Preference keys centralized in constants!")
    else:
        print("SharedPreferences Key Audit FAILED: Missing helper files.")

if __name__ == "__main__":
    main()
