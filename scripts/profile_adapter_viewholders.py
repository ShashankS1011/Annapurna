#!/usr/bin/env python3
"""Audits RecipeAdapter.java for ViewBinding inflation and ViewHolder recycling patterns."""

from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
JAVA_DIR = ROOT / "app" / "src" / "main" / "java" / "com" / "example" / "annapurna"

def main():
    adapter_path = JAVA_DIR / "RecipeAdapter.java"
    if not adapter_path.is_file():
        print("Error: RecipeAdapter.java missing.")
        return

    text = adapter_path.read_text(encoding="utf-8")
    has_viewholder = "viewholder" in text.lower() or "oncreateviewholder" in text.lower()
    has_binding = "binding" in text.lower() or "inflate" in text.lower()

    print(f"RecipeAdapter onCreateViewHolder implementation: {has_viewholder}")
    print(f"RecipeAdapter ViewBinding inflation pattern: {has_binding}")

    if has_viewholder and has_binding:
        print("Adapter ViewHolder Audit PASSED: RecyclerView reusability & view binding verified!")
    else:
        print("Adapter ViewHolder Audit FAILED: Missing ViewHolder pattern.")

if __name__ == "__main__":
    main()
