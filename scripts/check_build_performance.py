#!/usr/bin/env python3
"""Gradle Build Performance & Parallel Task Auditor for Annapurna."""

import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
GRADLE_PROPS = ROOT / "gradle.properties"

def main() -> int:
    if not GRADLE_PROPS.is_file():
        print(f"gradle.properties not found at {GRADLE_PROPS}")
        return 1

    content = GRADLE_PROPS.read_text(encoding="utf-8")
    parallel = "org.gradle.parallel=true" in content
    caching = "org.gradle.caching=true" in content
    config_cache = "org.gradle.configuration-cache=true" in content

    print(f"Gradle performance flags audited ({GRADLE_PROPS.name}): parallel={parallel}, caching={caching}, config_cache={config_cache}.")
    return 0

if __name__ == "__main__":
    sys.exit(main())
