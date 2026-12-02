#!/usr/bin/env python3
"""Small standard-library sanity checks; does not compile the Android app."""
from __future__ import annotations
import csv
import json
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parent
checks: list[tuple[str, bool, str]] = []

def check(name: str, action) -> None:
    try:
        action()
        checks.append((name, True, ""))
    except Exception as exc:  # report all checks rather than stopping at the first
        checks.append((name, False, str(exc)))

def parse_tokens() -> None:
    data = json.loads((ROOT / "replica/design/tokens.json").read_text(encoding="utf-8"))
    assert data["color"] and data["pairs"]

def parse_manifest() -> None:
    ET.parse(ROOT / "app/src/main/AndroidManifest.xml")

def parse_features() -> None:
    with (ROOT / "replica/features.csv").open(encoding="utf-8", newline="") as stream:
        rows = list(csv.DictReader(stream))
    assert rows, "feature matrix is empty"
    assert {"feature", "area", "priority", "original", "clone", "notes"}.issubset(rows[0])
    assert all(row["clone"] in {"yes", "partial", "no", "skip"} for row in rows)

def check_paths() -> None:
    required = [
        ".github/workflows/android-build.yml",
        "app/build.gradle.kts",
        "app/src/main/java/dev/bagja/gallery/MainActivity.kt",
        "replica/recon.md",
        "replica/features.csv",
        "replica/design/tokens.json",
        "replica/design/tokens.css",
        "replica/design/components.md",
        "replica/build-log.md",
    ]
    missing = [item for item in required if not (ROOT / item).is_file()]
    assert not missing, f"missing required files: {missing}"

def check_kotlin_delimiters() -> None:
    source = (ROOT / "app/src/main/java/dev/bagja/gallery/MainActivity.kt").read_text(encoding="utf-8")
    assert source.count("{") == source.count("}"), "brace count mismatch"
    assert source.count("(") == source.count(")"), "parenthesis count mismatch"

for name, action in [
    ("design tokens JSON", parse_tokens),
    ("Android manifest XML", parse_manifest),
    ("feature matrix CSV", parse_features),
    ("required project files", check_paths),
    ("Kotlin delimiter balance", check_kotlin_delimiters),
]:
    check(name, action)

for name, ok, message in checks:
    print(f"{'PASS' if ok else 'FAIL'}  {name}" + (f" — {message}" if message else ""))
failed = sum(not ok for _, ok, _ in checks)
print(f"\n{len(checks) - failed}/{len(checks)} checks passed.")
print("Note: these are static sanity checks, not a Kotlin/Gradle compile or device test.")
sys.exit(1 if failed else 0)
