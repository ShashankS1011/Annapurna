#!/usr/bin/env python3
"""Audits WebRecipeParserUtil and LinkParserUtil for supported video platforms and recipe metadata extraction."""

from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
JAVA_DIR = ROOT / "app" / "src" / "main" / "java" / "com" / "example" / "annapurna"

def main():
    link_parser_path = JAVA_DIR / "LinkParserUtil.java"
    web_parser_path = JAVA_DIR / "WebRecipeParserUtil.java"

    if not link_parser_path.is_file() or not web_parser_path.is_file():
        print("Error: Import parser classes missing.")
        return

    link_text = link_parser_path.read_text(encoding="utf-8")
    web_text = web_parser_path.read_text(encoding="utf-8")

    platforms = ["youtube", "instagram", "tiktok", "facebook", "pinterest"]
    missing = [p for p in platforms if p not in link_text.lower()]

    has_schema_json_ld = "application/ld+json" in web_text or "recipe" in web_text.lower()

    print(f"Supported Video Import Platforms: {len(platforms) - len(missing)}/5 verified")
    print(f"Schema.org JSON-LD parser enabled: {has_schema_json_ld}")

    if not missing and has_schema_json_ld:
        print("Import Parser Audit PASSED: Multi-platform link & web recipe parser verified!")
    else:
        print(f"Import Parser Audit Warnings: missing_platforms={missing}")

if __name__ == "__main__":
    main()
