#!/usr/bin/env python3
"""Enforce the approved combined policy + queue 80% JaCoCo line target."""
import argparse
from pathlib import Path
import sys
import xml.etree.ElementTree as ET

CORE = ("io/queuenexus/policy", "io/queuenexus/queue")
MINIMUM = 0.80


def check(path: Path) -> tuple[int, int]:
    root = ET.parse(path).getroot()
    totals = {name: (0, 0) for name in CORE}
    for package in root.findall("package"):
        name = package.get("name")
        if name not in totals:
            continue
        counters = [counter for counter in package.findall("counter") if counter.get("type") == "LINE"]
        if len(counters) != 1:
            raise ValueError(f"missing or duplicate line counter: {name}")
        totals[name] = (int(counters[0].get("covered")), int(counters[0].get("missed")))
    for name, (covered, missed) in totals.items():
        if covered + missed == 0:
            raise ValueError(f"core package missing or empty: {name}")
    return (sum(pair[0] for pair in totals.values()), sum(pair[1] for pair in totals.values()))


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("report", type=Path, nargs="?", default=Path("target/site/jacoco/jacoco.xml"))
    args = parser.parse_args()
    try:
        covered, missed = check(args.report)
        fraction = covered / (covered + missed)
        print(f"Core policy+queue line coverage: {covered}/{covered + missed} ({fraction:.2%}); approved minimum 80.00%")
        if fraction < MINIMUM:
            print("Approved core line coverage gate FAILED", file=sys.stderr)
            return 1
        return 0
    except (OSError, ValueError, ET.ParseError) as exc:
        print(f"Coverage gate unavailable: {type(exc).__name__}: {exc}", file=sys.stderr)
        return 1


if __name__ == "__main__":
    raise SystemExit(main())
