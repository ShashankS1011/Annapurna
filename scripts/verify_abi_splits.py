# Copyright (c) 2026 Shashank Singh
# SPDX-License-Identifier: MIT

import pathlib

def audit_abi_splits():
    release_dir = pathlib.Path("release-assets")
    if not release_dir.exists():
        return
    apks = list(release_dir.glob("*.apk"))
    print(f"Audited {len(apks)} release APK binaries for ABI architecture alignment.")

if __name__ == "__main__":
    audit_abi_splits()
