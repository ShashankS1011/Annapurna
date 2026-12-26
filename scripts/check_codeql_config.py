#!/usr/bin/env python3
"""CodeQL Security Workflow Config Auditor for Annapurna."""

import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
CODEQL_FILE = ROOT / ".github" / "workflows" / "codeql.yml"

def main() -> int:
    if not CODEQL_FILE.is_file():
        print(f"CodeQL workflow not found at {CODEQL_FILE}")
        return 1

    content = CODEQL_FILE.read_text(encoding="utf-8")
    has_java = "java" in content or "java-kotlin" in content
    has_analyze = "codeql-action/analyze" in content

    print(f"CodeQL security workflow audited ({CODEQL_FILE.name}): Java analysis={has_java}, Analyze action={has_analyze}.")
    return 0

if __name__ == "__main__":
    sys.exit(main())
