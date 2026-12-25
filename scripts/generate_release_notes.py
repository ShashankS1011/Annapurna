#!/usr/bin/env python3
"""Parses git commit logs between release tags, groups changes by type, and generates Fastlane changelogs."""

from pathlib import Path
import re
import subprocess
import sys

ROOT = Path(__file__).resolve().parents[1]
CHANGELOG_DIR = ROOT / "fastlane" / "metadata" / "android" / "en-US" / "changelogs"

def get_current_version():
    gradle_file = ROOT / "app" / "build.gradle.kts"
    text = gradle_file.read_text(encoding="utf-8")
    code_match = re.search(r'versionCode\s*=\s*(\d+)', text)
    name_match = re.search(r'versionName\s*=\s*"([^"]+)"', text)
    code = int(code_match.group(1)) if code_match else 32
    name = name_match.group(1) if name_match else "2.16.0"
    return code, name

def get_recent_commits():
    try:
        tags = subprocess.check_output(["git", "tag", "--sort=-creatordate"], text=True).splitlines()
        if len(tags) >= 2:
            range_spec = f"{tags[1]}..HEAD"
        else:
            range_spec = "HEAD~20..HEAD"
        log = subprocess.check_output(["git", "log", range_spec, "--oneline"], text=True).splitlines()
        return log
    except Exception:
        return []

def categorize_commits(commits):
    categories = {
        "Features": [],
        "Fixes": [],
        "Localization": [],
        "Documentation": [],
        "Maintenance": []
    }
    for line in commits:
        clean = re.sub(r'^[a-f0-9]+\s+', '', line).strip()
        lower = clean.lower()
        if lower.startswith("feat") or "add" in lower:
            if "i18n" in lower or "locale" in lower or "language" in lower or "translation" in lower:
                categories["Localization"].append(clean)
            else:
                categories["Features"].append(clean)
        elif lower.startswith("fix") or "bug" in lower or "repair" in lower:
            categories["Fixes"].append(clean)
        elif lower.startswith("docs") or "readme" in lower or "guide" in lower:
            categories["Documentation"].append(clean)
        else:
            categories["Maintenance"].append(clean)
    return categories

def main():
    version_code, version_name = get_current_version()
    commits = get_recent_commits()
    cat = categorize_commits(commits)

    lines = [f"What's new in v{version_name} (Build {version_code}):\n"]
    for category, items in cat.items():
        if items:
            lines.append(f"• {category}:")
            for item in items[:4]:
                lines.append(f"  - {item}")

    changelog_text = "\n".join(lines).strip()
    CHANGELOG_DIR.mkdir(parents=True, exist_ok=True)
    out_file = CHANGELOG_DIR / f"{version_code}.txt"
    out_file.write_text(changelog_text + "\n", encoding="utf-8")
    print(f"Generated Fastlane changelog at {out_file}:")
    print(changelog_text)

if __name__ == "__main__":
    main()
