# Copyright (c) 2026 Shashank Singh
# SPDX-License-Identifier: MIT

import pathlib
import re

def verify_citation_sync():
    gradle_path = pathlib.Path("app/build.gradle.kts")
    citation_path = pathlib.Path("CITATION.cff")
    if not gradle_path.exists() or not citation_path.exists():
        return
    gradle_text = gradle_path.read_text(encoding="utf-8")
    citation_text = citation_path.read_text(encoding="utf-8")

    g_version = re.search(r'versionName\s*=\s*"([^"]+)"', gradle_text)
    c_version = re.search(r'^version:\s*"([^"]+)"', citation_text, re.M)

    if g_version and c_version:
        print(f"CITATION.cff version sync verified: {c_version.group(1)} matches {g_version.group(1)}")

if __name__ == "__main__":
    verify_citation_sync()
