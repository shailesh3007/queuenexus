#!/usr/bin/env python3
"""Check exact Trivy image archives against the unresolved SD-04 release gate.

Raw scans stay in the supplied private directory; stdout and the optional
summary contain only counts, artifact IDs and database timestamps.
"""
import argparse
from collections import Counter
from datetime import datetime, timezone
import hashlib
import json
from pathlib import Path
import re
import sys
import tarfile

ARTIFACTS = ("app", "runtime", "mysql", "nginx")
SEVERITIES = ("CRITICAL", "HIGH", "MEDIUM", "LOW", "UNKNOWN")


def timestamp(value):
    # Trivy metadata uses nanoseconds; Python datetime stores microseconds.
    normalized = re.sub(r"\.(\d{6})\d+(?=Z$)", r".\1", value)
    return datetime.fromisoformat(normalized.replace("Z", "+00:00"))


def config_digest(archive):
    with tarfile.open(archive) as image:
        manifest = json.load(image.extractfile("manifest.json"))
        if len(manifest) != 1:
            raise ValueError(f"expected one platform manifest in {archive.name}")
        config = image.extractfile(manifest[0]["Config"])
        digest = hashlib.sha256()
        for block in iter(lambda: config.read(1024 * 1024), b""):
            digest.update(block)
        return "sha256:" + digest.hexdigest()


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--scan-dir", type=Path, required=True)
    parser.add_argument("--summary", type=Path)
    args = parser.parse_args()
    try:
        now = datetime.now(timezone.utc)
        database = {}
        for name in ("db", "java-db"):
            meta = json.loads((args.scan_dir / f"{name}-metadata.json").read_text())
            updated, next_update = timestamp(meta["UpdatedAt"]), timestamp(meta["NextUpdate"])
            if updated > now or next_update <= now or updated >= next_update:
                raise ValueError(f"{name} intelligence is unavailable or stale")
            database[name] = {"updated_at": meta["UpdatedAt"], "next_update": meta["NextUpdate"]}
        results = {}
        diff_ids = {}
        for name in ARTIFACTS:
            report = json.loads((args.scan_dir / f"{name}.json").read_text())
            if report.get("Trivy", {}).get("Version") != "0.77.0":
                raise ValueError(f"{name} scanner version differs from approved 0.77.0")
            if report.get("ArtifactType") != "container_image":
                raise ValueError(f"{name} is not an image scan")
            actual_config = config_digest(args.scan_dir / f"{name}.tar")
            if report.get("Metadata", {}).get("ImageID") != actual_config:
                raise ValueError(f"{name} scan does not match the exact archive config")
            diff_ids[name] = report.get("Metadata", {}).get("DiffIDs") or []
            if name == "app" and not any(r.get("Type") == "jar" for r in report.get("Results", [])):
                raise ValueError("application scan did not inspect packaged Java libraries")
            findings = [v for result in report.get("Results", []) for v in result.get("Vulnerabilities") or []]
            counts = Counter(v.get("Severity", "UNKNOWN") for v in findings)
            if any(key not in SEVERITIES for key in counts):
                raise ValueError(f"{name} has an unrecognized severity")
            results[name] = {"config_digest": actual_config,
                             "scan_created_at": report.get("CreatedAt"),
                             "finding_rows": {severity: counts[severity] for severity in SEVERITIES},
                             "distinct_ids": len({v.get("VulnerabilityID") for v in findings})}
        if not diff_ids["runtime"] or diff_ids["app"][:len(diff_ids["runtime"])] != diff_ids["runtime"]:
            raise ValueError("application runtime layers differ from separately scanned Temurin image")
        summary = {"policy": "SD-04: unresolved Critical/High/Unknown block; no dispositions approved",
                   "scanner": "Trivy 0.77.0", "databases": database, "artifacts": results,
                   "public_release_approved": False}
        if args.summary:
            with args.summary.open("x", encoding="utf-8") as stream:
                json.dump(summary, stream, indent=2)
                stream.write("\n")
        for name, entry in results.items():
            print(name, entry["config_digest"], entry["finding_rows"])
        blocking = [name for name, entry in results.items()
                    if any(entry["finding_rows"][s] for s in ("CRITICAL", "HIGH", "UNKNOWN"))]
        if blocking:
            print("SD-04 exact-artifact gate BLOCKED: " + ", ".join(blocking), file=sys.stderr)
            return 1
        print("No Critical/High/Unknown rows in these scans; owner review and other release gates remain required.")
        return 0
    except (OSError, KeyError, ValueError, json.JSONDecodeError, tarfile.TarError) as exc:
        print(f"SD-04 exact-artifact gate unavailable: {type(exc).__name__}: {exc}", file=sys.stderr)
        return 1


if __name__ == "__main__":
    raise SystemExit(main())
