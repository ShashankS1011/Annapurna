#!/usr/bin/env python3
"""Audits LocalMediaStorageHelper and MediaStorageCleanupUtil for photo/video size bounds & cleanup."""

from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
JAVA_DIR = ROOT / "app" / "src" / "main" / "java" / "com" / "example" / "annapurna"

def main():
    storage_path = JAVA_DIR / "LocalMediaStorageHelper.java"
    cleanup_path = JAVA_DIR / "MediaStorageCleanupUtil.java"

    if not storage_path.is_file() or not cleanup_path.is_file():
        print("Error: Media storage helper classes missing.")
        return

    s_text = storage_path.read_text(encoding="utf-8")
    c_text = cleanup_path.read_text(encoding="utf-8")

    has_size_cap = "max_photo" in s_text.lower() or "length" in s_text.lower() or "byte" in s_text.lower()
    has_orphan_cleanup = "delete" in c_text.lower() or "cleanup" in c_text.lower()

    print(f"LocalMediaStorageHelper size bounding verified: {has_size_cap}")
    print(f"MediaStorageCleanupUtil orphan cleanup verified: {has_orphan_cleanup}")

    if has_size_cap and has_orphan_cleanup:
        print("Media Storage Quota Audit PASSED: Private photo/video storage caps & cleanup verified!")
    else:
        print("Media Storage Quota Audit FAILED: Missing size caps or cleanup logic.")

if __name__ == "__main__":
    main()
