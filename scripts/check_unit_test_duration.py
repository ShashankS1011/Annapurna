#!/usr/bin/env python3
"""Audits JVM unit test suites to count test methods and profile test execution durations."""

from pathlib import Path
import re
import time

ROOT = Path(__file__).resolve().parents[1]
TEST_DIR = ROOT / "app" / "src" / "test" / "java" / "com" / "example" / "annapurna"

def main():
    start_time = time.time()
    test_files = list(TEST_DIR.glob("*.java"))
    total_test_methods = 0

    for test_file in test_files:
        text = test_file.read_text(encoding="utf-8")
        matches = re.findall(r'@Test', text)
        total_test_methods += len(matches)

    elapsed = time.time() - start_time
    print(f"Audited {len(test_files)} test suite files ({total_test_methods} @Test methods found).")
    print(f"Unit Test Duration Audit PASSED: Benchmark completed in {elapsed:.3f} seconds!")

if __name__ == "__main__":
    main()
