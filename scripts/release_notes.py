#!/usr/bin/env python3
"""Extract one release section from CHANGELOG.md.

Usage:
    python3 scripts/release_notes.py --version 1.4.2+1.21.1 --output RELEASE_NOTES.md

The changelog must use Keep a Changelog headings:
    ## [1.4.2+1.21.1] - 2026-11-08
"""

from __future__ import annotations

import argparse
import re
import sys
from pathlib import Path

HEADING = re.compile(r"^##\s+\[(?P<version>[^\]]+)\](?:\s+-\s+(?P<date>\S+))?\s*$")


def extract(text: str, version: str) -> str:
    lines = text.replace("\r\n", "\n").replace("\r", "\n").split("\n")
    start = None
    heading_date = None
    for index, line in enumerate(lines):
        match = HEADING.match(line)
        if match and match.group("version") == version:
            start = index
            heading_date = match.group("date")
            break

    if start is None:
        available = [m.group("version") for line in lines if (m := HEADING.match(line))]
        raise SystemExit(
            f"Version {version!r} not found in changelog. Available: {', '.join(available) or 'none'}"
        )

    end = len(lines)
    for index in range(start + 1, len(lines)):
        if HEADING.match(lines[index]):
            end = index
            break

    body = "\n".join(lines[start + 1 : end]).strip()
    if not body:
        raise SystemExit(f"Version {version!r} has an empty changelog section.")

    header = f"## {version}" + (f" - {heading_date}" if heading_date else "")
    return f"{header}\n\n{body}\n"


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--version", required=True, help="Exact changelog version, e.g. 1.4.2+1.21.1")
    parser.add_argument("--changelog", default="CHANGELOG.md")
    parser.add_argument("--output", default="RELEASE_NOTES.md")
    args = parser.parse_args()

    changelog = Path(args.changelog)
    if not changelog.is_file():
        print(f"error: {changelog} not found", file=sys.stderr)
        return 1

    notes = extract(changelog.read_text(encoding="utf-8"), args.version)
    Path(args.output).write_text(notes, encoding="utf-8", newline="\n")
    print(f"Wrote {args.output} ({len(notes)} chars) for {args.version}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
