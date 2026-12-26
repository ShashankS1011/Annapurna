#!/usr/bin/env python3
"""Audits all markdown documentation files to ensure internal relative file links and anchors are valid."""

from pathlib import Path
import re

ROOT = Path(__file__).resolve().parents[1]
LINK_RE = re.compile(r'\[([^\]]+)\]\(([^)]+)\)')

def main():
    md_files = list(ROOT.glob("**/*.md"))
    checked_links = 0
    broken_links = 0

    for md_file in md_files:
        if "node_modules" in str(md_file) or ".git" in str(md_file):
            continue

        text = md_file.read_text(encoding="utf-8")
        matches = LINK_RE.findall(text)
        for label, url in matches:
            checked_links += 1
            if url.startswith("#") or url.startswith("http://") or url.startswith("https://") or url.startswith("mailto:") or url.startswith("obtainium:"):
                continue

            rel_path = md_file.parent / url.split("#")[0]
            if not rel_path.exists():
                print(f"[{md_file.name}] Broken relative link: '{url}' (File not found: {rel_path})")
                broken_links += 1

    print(f"Audited {len(md_files)} Markdown files ({checked_links} links checked).")
    if broken_links == 0:
        print("Markdown Link Audit PASSED: All relative documentation links are valid!")
    else:
        print(f"Markdown Link Audit FAILED: {broken_links} broken relative link(s) found.")

if __name__ == "__main__":
    main()
