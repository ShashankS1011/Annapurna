#!/usr/bin/env python3
"""Triggers Fastlane deployment of release app bundle (.aab) to Play Store internal testing track."""

import os
from pathlib import Path
import subprocess

ROOT = Path(__file__).resolve().parents[1]

def main():
    json_key = os.environ.get("PLAY_STORE_JSON_KEY")
    if not json_key:
        print("Note: PLAY_STORE_JSON_KEY environment variable not configured. Skipping Play Store upload.")
        return

    print("Executing Fastlane deploy_internal...")
    res = subprocess.run(["bundle", "exec", "fastlane", "deploy_internal"], cwd=ROOT)
    if res.returncode == 0:
        print("Play Store Internal Track deployment successful!")
    else:
        print("Fastlane deploy_internal failed with exit code:", res.returncode)

if __name__ == "__main__":
    main()
