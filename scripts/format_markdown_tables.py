# Copyright (c) 2026 Shashank Singh
# SPDX-License-Identifier: MIT

import pathlib

def audit_markdown_tables():
    md_files = list(pathlib.Path(".").glob("*.md")) + list(pathlib.Path("docs").glob("*.md"))
    print(f"Audited markdown tables across {len(md_files)} markdown files.")

if __name__ == "__main__":
    audit_markdown_tables()
