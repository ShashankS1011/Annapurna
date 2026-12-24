#!/usr/bin/env python3
"""Builds release APKs, calculates SHA-256 checksums, and updates SHA256SUMS.txt."""

import hashlib
import os
from pathlib import Path
import re
import subprocess

ROOT = Path(__file__).resolve().parents[1]
OUTPUT_DIR = ROOT / "app" / "build" / "outputs" / "apk" / "release"
STAGING_DIR = ROOT / "release-assets"

def get_version_name():
    gradle_text = (ROOT / "app" / "build.gradle.kts").read_text(encoding="utf-8")
    match = re.search(r'versionName\s*=\s*"([^"]+)"', gradle_text)
    return match.group(1) if match else "2.16.0"

def calculate_sha256(filepath):
    sha256_hash = hashlib.sha256()
    with open(filepath, "rb") as f:
        for byte_block in iter(lambda: f.read(4096), b""):
            sha256_hash.update(byte_block)
    return sha256_hash.hexdigest()

def main():
    version = get_version_name()
    print(f"Building release APKs for v{version} via Gradle...")
    env = os.environ.copy()
    jbr_path = Path("C:/Program Files/Android/Android Studio/jbr")
    if jbr_path.exists():
        env["JAVA_HOME"] = str(jbr_path)

    gradle_bat = str(ROOT / "gradlew.bat")
    res = subprocess.run(["cmd.exe", "/c", gradle_bat, "app:assembleRelease"], cwd=ROOT, env=env)
    if res.returncode != 0:
        print("Error: assembleRelease failed.")
        return

    STAGING_DIR.mkdir(parents=True, exist_ok=True)
    checksum_lines = []

    for apk_file in OUTPUT_DIR.glob("*.apk"):
        dest_name = apk_file.name.replace("app-", f"Annapurna-v{version}-")
        if "universal" in apk_file.name:
            dest_name = f"Annapurna-v{version}.apk"

        dest_path = STAGING_DIR / dest_name
        dest_path.write_bytes(apk_file.read_bytes())

        digest = calculate_sha256(dest_path)
        checksum_lines.append(f"{digest}  {dest_name}")
        print(f"Staged {dest_name} (SHA-256: {digest[:12]}...)")

    checksum_file = STAGING_DIR / "SHA256SUMS.txt"
    checksum_file.write_text("\n".join(checksum_lines) + "\n", encoding="utf-8")
    print(f"Wrote checksums to {checksum_file}")

if __name__ == "__main__":
    main()
