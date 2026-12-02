#!/usr/bin/env python3
"""WCAG contrast checker for Gallery Lab design tokens (stdlib only)."""
from __future__ import annotations
import json
import sys
from pathlib import Path


def rgb(hex_value: str) -> tuple[float, float, float]:
    value = hex_value.strip().lstrip("#")
    if len(value) == 3:
        value = "".join(ch * 2 for ch in value)
    if len(value) != 6:
        raise ValueError(f"Expected #RGB or #RRGGBB, got {hex_value!r}")
    channels = [int(value[i:i + 2], 16) / 255 for i in (0, 2, 4)]
    return tuple(c / 12.92 if c <= 0.04045 else ((c + 0.055) / 1.055) ** 2.4 for c in channels)


def luminance(hex_value: str) -> float:
    r, g, b = rgb(hex_value)
    return 0.2126 * r + 0.7152 * g + 0.0722 * b


def ratio(a: str, b: str) -> float:
    l1, l2 = sorted((luminance(a), luminance(b)), reverse=True)
    return (l1 + 0.05) / (l2 + 0.05)


def main() -> int:
    path = Path(sys.argv[1] if len(sys.argv) > 1 else "replica/design/tokens.json")
    try:
        data = json.loads(path.read_text(encoding="utf-8"))
        colors = data["color"]
        pairs = data["pairs"]
    except (OSError, KeyError, json.JSONDecodeError) as exc:
        print(f"Could not read design tokens: {exc}", file=sys.stderr)
        return 2

    failures = 0
    print("Gallery Lab WCAG contrast report")
    print("Pair                         Ratio   Requirement  Result")
    print("-" * 62)
    for item in pairs:
        foreground, background = item[0], item[1]
        kind = item[2] if len(item) > 2 else "text"
        try:
            value = ratio(colors[foreground], colors[background])
        except (KeyError, ValueError) as exc:
            print(f"{foreground}/{background}: ERROR {exc}")
            failures += 1
            continue
        required = 3.0 if kind == "ui" else 4.5
        ok = value >= required
        failures += not ok
        print(f"{foreground + '/' + background:<28} {value:>5.2f}:1  {required:>5.1f}:1       {'PASS' if ok else 'FAIL'}")
    print(f"\n{len(pairs) - failures}/{len(pairs)} pairs passed; {failures} failure(s).")
    return 1 if failures else 0


if __name__ == "__main__":
    raise SystemExit(main())
