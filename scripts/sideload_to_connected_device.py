#!/usr/bin/env python3
"""Detects connected Android devices via ADB and sideloads the latest staged release APK."""

from pathlib import Path
import subprocess

ROOT = Path(__file__).resolve().parents[1]
STAGING_DIR = ROOT / "release-assets"

def main():
    universal_apk = STAGING_DIR / "Annapurna-v2.16.0.apk"
    if not universal_apk.is_file():
        print(f"Error: {universal_apk} not found. Run ./gradlew assembleRelease first.")
        return

    try:
        devices = subprocess.check_output(["adb", "devices"], text=True).splitlines()
        active_devices = [line.split()[0] for line in devices if "\tdevice" in line]

        if not active_devices:
            print("Note: No active ADB devices or emulators connected. Sideload skipped.")
            return

        for dev in active_devices:
            print(f"Installing {universal_apk.name} on device {dev}...")
            res = subprocess.run(["adb", "-s", dev, "install", "-r", str(universal_apk)])
            if res.returncode == 0:
                print(f"Successfully sideloaded to {dev}!")
            else:
                print(f"Failed to sideload to {dev}")
    except Exception as e:
        print(f"ADB Sideload note: {e}")

if __name__ == "__main__":
    main()
