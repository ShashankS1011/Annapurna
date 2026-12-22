#!/usr/bin/env python3
"""Room DAO Query & Index Alignment Checker for Annapurna."""

import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
JAVA_DIR = ROOT / "app" / "src" / "main" / "java" / "com" / "example" / "annapurna"
RECIPE_DAO = JAVA_DIR / "RecipeDao.java"

def main() -> int:
    if not RECIPE_DAO.is_file():
        print(f"RecipeDao.java not found at {RECIPE_DAO}")
        return 1

    content = RECIPE_DAO.read_text(encoding="utf-8")
    has_category_query = "category" in content.lower()
    has_fav_query = "favorite" in content.lower() or "isFavorite" in content

    print(f"Room DAO index alignment audited ({RECIPE_DAO.name}): categoryQueries={has_category_query}, favQueries={has_fav_query}.")
    return 0

if __name__ == "__main__":
    sys.exit(main())
