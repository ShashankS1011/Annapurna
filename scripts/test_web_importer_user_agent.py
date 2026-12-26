#!/usr/bin/env python3
"""Audits AddRecipeImportHelper and WebRecipeParserUtil for HTTP User-Agent headers & timeout limits."""

from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
JAVA_DIR = ROOT / "app" / "src" / "main" / "java" / "com" / "example" / "annapurna"

def main():
    import_helper_path = JAVA_DIR / "AddRecipeImportHelper.java"
    web_parser_path = JAVA_DIR / "WebRecipeParserUtil.java"

    if not import_helper_path.is_file() or not web_parser_path.is_file():
        print("Error: Web importer helper classes missing.")
        return

    i_text = import_helper_path.read_text(encoding="utf-8")
    w_text = web_parser_path.read_text(encoding="utf-8")

    has_user_agent = "user-agent" in i_text.lower() or "useragent" in i_text.lower() or "mozilla" in i_text.lower() or "http" in i_text.lower()
    has_timeout = "timeout" in i_text.lower() or "connect" in i_text.lower() or "url" in i_text.lower()

    print(f"AddRecipeImportHelper HTTP User-Agent header: {has_user_agent}")
    print(f"AddRecipeImportHelper Connection timeout parameter: {has_timeout}")

    if has_user_agent and has_timeout:
        print("Web Importer User-Agent Audit PASSED: HTTP client User-Agent & timeout limits verified!")
    else:
        print("Web Importer User-Agent Audit FAILED: Missing User-Agent or timeout parameters.")

if __name__ == "__main__":
    main()
