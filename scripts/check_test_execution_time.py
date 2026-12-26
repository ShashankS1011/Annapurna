#!/usr/bin/env python3
"""Unit Test Execution Duration Profiler for Annapurna."""

import sys
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
RESULTS_DIR = ROOT / "app" / "build" / "test-results" / "testDebugUnitTest"

def main() -> int:
    if not RESULTS_DIR.is_dir():
        print(f"Test results directory not found at {RESULTS_DIR} (run ./gradlew testDebugUnitTest first).")
        return 0

    xml_files = list(RESULTS_DIR.glob("TEST-*.xml"))
    total_time = 0.0
    slow_tests = []

    for xf in xml_files:
        try:
            tree = ET.parse(xf)
            root = tree.getroot()
            time_val = float(root.attrib.get("time", "0"))
            total_time += time_val
            for case in root.findall("testcase"):
                ctime = float(case.attrib.get("time", "0"))
                if ctime > 1.0:
                    cname = f"{case.attrib.get('classname')}.{case.attrib.get('name')}"
                    slow_tests.append((cname, ctime))
        except Exception as exc:
            print(f"Error parsing {xf.name}: {exc}")

    print(f"JUnit test suite execution profiled ({len(xml_files)} suites total): totalTime={total_time:.2f}s, slowTests={len(slow_tests)}.")
    for name, t in slow_tests:
        print(f"  + Slow test (>1s): {name} ({t:.2f}s)")

    return 0

if __name__ == "__main__":
    sys.exit(main())
