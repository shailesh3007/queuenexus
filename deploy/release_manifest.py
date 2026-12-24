#!/usr/bin/env python3
"""Record local artifact identity without claiming release approval."""
import argparse
from datetime import datetime, timezone
import hashlib
import json
import os
from pathlib import Path
import re
import subprocess
from urllib.parse import urlsplit, urlunsplit
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parent.parent


def git(*args):
    return subprocess.check_output(["git", *args], cwd=ROOT, text=True).strip()


def public_repository_url():
    remote = git("config", "--get", "remote.origin.url")
    if "://" not in remote:
        return remote
    parsed = urlsplit(remote)
    host = parsed.hostname or ""
    if parsed.port:
        host += f":{parsed.port}"
    return urlunsplit((parsed.scheme, host, parsed.path, parsed.query, parsed.fragment))


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--jar", type=Path)
    parser.add_argument("--app-image-id", default="UNVERIFIED")
    parser.add_argument("--scan-reference", default="NOT_CURRENTLY_VERIFIED")
    parser.add_argument("--evidence-reference", default="UNSPECIFIED")
    parser.add_argument("--runtime-base-digest", default="UNVERIFIED")
    parser.add_argument("--mysql-image-id", default="UNVERIFIED")
    parser.add_argument("--nginx-image-id", default="UNVERIFIED")
    parser.add_argument("--test-evidence", default="NOT_CURRENTLY_VERIFIED")
    parser.add_argument("--coverage-evidence", default="NOT_CURRENTLY_VERIFIED")
    parser.add_argument("--scanner-version", default="NOT_CURRENTLY_VERIFIED")
    parser.add_argument("--os-db-updated", default="NOT_CURRENTLY_VERIFIED")
    parser.add_argument("--java-db-updated", default="NOT_CURRENTLY_VERIFIED")
    parser.add_argument("--image-created", default="UNVERIFIED")
    parser.add_argument("--env-file", type=Path, required=True)
    parser.add_argument("--output", type=Path, required=True)
    args = parser.parse_args()
    if args.output.exists():
        parser.error("manifest output exists; refusing overwrite")
    pom = ET.parse(ROOT / "pom.xml")
    ns = {"m": "http://maven.apache.org/POM/4.0.0"}
    version = pom.findtext("m:version", namespaces=ns)
    properties = pom.find("m:properties", ns)
    parent = pom.find("m:parent", ns)
    env = {}
    if args.env_file.is_file():
        for line in args.env_file.read_text().splitlines():
            if line and not line.startswith("#") and "=" in line:
                key, value = line.split("=", 1)
                if key in ("QUEUENEXUS_APP_IMAGE", "QUEUENEXUS_MYSQL_IMAGE", "QUEUENEXUS_INGRESS_IMAGE"):
                    env[key] = value
    jar_digest = "NOT_PROVIDED"
    if args.jar:
        digest = hashlib.sha256()
        with args.jar.open("rb") as stream:
            while chunk := stream.read(1024 * 1024):
                digest.update(chunk)
        jar_digest = digest.hexdigest()
    migrations = [int(match.group(1)) for path in (ROOT / "src/main/resources/db/migration").glob("V*__*.sql")
                  if (match := re.match(r"V(\d+)__", path.name))]
    manifest = {
        "manifest_generated_at_utc": datetime.now(timezone.utc).isoformat(),
        "repository_url": public_repository_url(),
        "commit": git("rev-parse", "HEAD"),
        "branch": git("branch", "--show-current"),
        "working_tree": "DIRTY" if git("status", "--porcelain") else "CLEAN",
        "application_version": version,
        "java_version": properties.findtext("m:java.version", namespaces=ns),
        "spring_boot_version": parent.findtext("m:version", namespaces=ns),
        "tomcat_embedded_versions": {
            name: properties.findtext("m:tomcat.version", namespaces=ns)
            for name in ("core", "el", "websocket")},
        "maven_version": "3.9.14 (wrapper; verify runner output)",
        "jar_sha256": jar_digest,
        "application_image_id": args.app_image_id,
        "application_image_created": args.image_created,
        "build_timestamp_limit": "Docker Created may predate this repository build when verified layers are reused from cache; see execution evidence",
        "runtime_base_digest": args.runtime_base_digest,
        "images": env,
        "mysql_image_id": args.mysql_image_id,
        "nginx_image_id": args.nginx_image_id,
        "schema_expected_latest": max(migrations),
        "build": "Repository Dockerfile; Java 21; Maven wrapper; clean verify is mandatory CI",
        "test_evidence": args.test_evidence,
        "coverage_evidence": args.coverage_evidence,
        "scanner_version": args.scanner_version,
        "os_db_updated": args.os_db_updated,
        "java_db_updated": args.java_db_updated,
        "scan_reference": args.scan_reference,
        "evidence_reference": args.evidence_reference,
        "outstanding_release_blockers": [
            "SD-04 Oracle MySQL and Nginx High findings have no approved dispositions",
            "Current committed CI and final exact-release integrated verification are outstanding",
            "Formal owner manual acceptance and public deployment authorization are outstanding"],
        "public_release_approved": False,
    }
    fd = os.open(args.output, os.O_WRONLY | os.O_CREAT | os.O_EXCL, 0o600)
    with os.fdopen(fd, "w", encoding="utf-8") as stream:
        stream.write(json.dumps(manifest, indent=2) + "\n")
    print(f"Local identity manifest written: {args.output}")


if __name__ == "__main__":
    main()
