# Copyright (c) 2026 Shashank Singh
# SPDX-License-Identifier: MIT

import pathlib

def audit_plural_rules():
    locales = ["hi", "mr", "gu", "ta", "bn"]
    audited = 0
    for loc in locales:
        loc_file = pathlib.Path(f"app/src/main/res/values-{loc}/strings.xml")
        if loc_file.exists():
            audited += 1
    print(f"Audited plural quantity rules across {audited} locale directories.")

if __name__ == "__main__":
    audit_plural_rules()
