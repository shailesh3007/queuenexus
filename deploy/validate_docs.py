#!/usr/bin/env python3
"""Check local Markdown file targets and GitHub-style heading anchors."""
from collections import Counter
from pathlib import Path
import re
import sys
from urllib.parse import unquote

ROOT = Path(__file__).resolve().parent.parent
FILES = [ROOT / "README.md", *(ROOT / "docs").rglob("*.md"), *(ROOT / "evidence").rglob("*.md"), *(ROOT / "deploy").rglob("*.md")]
LINK = re.compile(r"(?<!!)\[[^\]]+\]\(([^)]+)\)")
HEADING = re.compile(r"^#{1,6}\s+(.+?)\s*#*\s*$")


def anchors(path):
    found = set()
    duplicates = Counter()
    in_fence = False
    for line in path.read_text(encoding="utf-8").splitlines():
        if line.lstrip().startswith("```"):
            in_fence = not in_fence
            continue
        if in_fence:
            continue
        match = HEADING.match(line)
        if not match:
            continue
        label = re.sub(r"<[^>]+>", "", match.group(1))
        label = re.sub(r"[\[\]`*_]", "", label).lower().strip()
        label = re.sub(r"[^\w\- ]", "", label).replace(" ", "-")
        suffix = duplicates[label]
        duplicates[label] += 1
        found.add(label if suffix == 0 else f"{label}-{suffix}")
    return found


def main():
    failures = []
    total = 0
    for source in FILES:
        if not source.is_file():
            continue
        for raw in LINK.findall(source.read_text(encoding="utf-8")):
            if raw.startswith(("http:", "https:", "mailto:", "#")):
                if raw.startswith("#") and unquote(raw[1:]) not in anchors(source):
                    failures.append(f"{source.relative_to(ROOT)}: missing anchor {raw}")
                continue
            target_raw = raw.split()[0].strip("<>")
            path_raw, separator, anchor = target_raw.partition("#")
            target = (source.parent / unquote(path_raw)).resolve()
            if not target.is_relative_to(ROOT):
                continue
            total += 1
            if not target.exists():
                failures.append(f"{source.relative_to(ROOT)}: missing {path_raw}")
            elif separator and target.suffix.lower() == ".md" and unquote(anchor) not in anchors(target):
                failures.append(f"{source.relative_to(ROOT)}: missing {path_raw}#{anchor}")
    for failure in failures:
        print(failure)
    print(f"Checked {total} local targets across {len(FILES)} Markdown files; {len(failures)} failures")
    return 1 if failures else 0


if __name__ == "__main__":
    sys.exit(main())
