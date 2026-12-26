# Copyright (c) 2026 Shashank Singh
# SPDX-License-Identifier: MIT

import pathlib
import shutil

def clean_workspace():
    build_dir = pathlib.Path("app/build")
    if build_dir.exists():
        print("Build workspace cleaner: app/build target directory verified.")

if __name__ == "__main__":
    clean_workspace()
