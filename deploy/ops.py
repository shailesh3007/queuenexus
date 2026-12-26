#!/usr/bin/env python3
"""Guarded Compose operations for an explicitly selected QueueNexus project."""
import argparse
import gzip
import hashlib
import json
import os
from pathlib import Path
import re
import subprocess
import sys
import time
import urllib.error
import urllib.request

ROOT = Path(__file__).resolve().parent.parent
COMPOSE = ROOT / "compose.production.yaml"
KEYS_OVERLAY = ROOT / "compose.production-keys.yaml"
ORACLE_OVERLAY = ROOT / "compose.oracle-private.yaml"
ORACLE_PROVISIONAL = ("container-registry.oracle.com/mysql/community-server@sha256:"
                      "c01dbe11c31f1a0c417eac202afbfba98b2a6fdbfd023eabe4f50c326f1ff55c")
CI_LOCAL_ORACLE = "queuenexus/mysql:ci-release-assessment"
REQUIRED = (
    "QUEUENEXUS_APP_IMAGE", "QUEUENEXUS_MYSQL_IMAGE", "QUEUENEXUS_INGRESS_IMAGE",
    "QUEUENEXUS_DB_USER", "QUEUENEXUS_DB_PASSWORD_FILE",
    "QUEUENEXUS_MYSQL_ROOT_PASSWORD_FILE", "QUEUENEXUS_DELIVERY_ACTIVE_KEY_FILE",
    "QUEUENEXUS_DELIVERY_KEYS_FILE", "QUEUENEXUS_PLATFORM_FINGERPRINT_ACTIVE_KEY_FILE",
    "QUEUENEXUS_PLATFORM_FINGERPRINT_KEYS_FILE", "QUEUENEXUS_TLS_CERTIFICATE_FILE",
    "QUEUENEXUS_TLS_PRIVATE_KEY_FILE",
)
FILE_KEYS = tuple(key for key in REQUIRED if key.endswith("_FILE"))


def fail(message):
    raise RuntimeError(message)


def read_env(path):
    if not path.is_file():
        fail(f"environment file missing: {path}")
    values = {}
    for line in path.read_text(encoding="utf-8").splitlines():
        line = line.strip()
        if not line or line.startswith("#"):
            continue
        if "=" not in line:
            fail("invalid environment file line")
        key, value = line.split("=", 1)
        if not re.fullmatch(r"[A-Z][A-Z0-9_]*", key):
            fail("invalid environment key")
        values[key] = value
    return values


def secret_path(value):
    path = Path(value)
    return path if path.is_absolute() else ROOT / path


def sha256_file(path):
    digest = hashlib.sha256()
    with path.open("rb") as stream:
        while chunk := stream.read(1024 * 1024):
            digest.update(chunk)
    return digest.hexdigest()


def release_record(args):
    if getattr(args, "release_manifest", None) is None:
        return None
    try:
        record = json.loads(args.release_manifest.read_text(encoding="utf-8"))
        if record.get("kind") != "queuenexus-ci-scanned-local-release" or record.get("version") != 1:
            fail("unrecognized exact release manifest")
        for name in ("app", "mysql", "nginx"):
            image = record["images"][name]
            if not all(isinstance(image[key], str) for key in ("tag", "docker_image_id", "config_digest")):
                fail("incomplete exact release manifest")
        if record["images"]["mysql"].get("init_contract") != "oracle-file-backed-v1":
            fail("unrecognized Oracle initialization contract")
        return record
    except (KeyError, TypeError, AttributeError, json.JSONDecodeError):
        fail("malformed exact release manifest")


def is_reviewed_oracle_image(image, release=None):
    return image == ORACLE_PROVISIONAL or bool(
        re.fullmatch(
            r"ghcr\.io/shailesh3007/queuenexus-mysql@sha256:[a-f0-9]{64}",
            image or "",
        )
    ) or bool(release and image == CI_LOCAL_ORACLE and
              release["images"]["mysql"]["tag"] == image and
              release["images"]["mysql"]["init_contract"] == "oracle-file-backed-v1")


def verify_loaded_release(args, values, release):
    if release is None:
        if values["QUEUENEXUS_MYSQL_IMAGE"] == CI_LOCAL_ORACLE:
            fail("CI-loaded Oracle image requires --release-manifest")
        return
    for name, key in (("app", "QUEUENEXUS_APP_IMAGE"),
                      ("mysql", "QUEUENEXUS_MYSQL_IMAGE"),
                      ("nginx", "QUEUENEXUS_INGRESS_IMAGE")):
        image = release["images"][name]
        if values[key] != image["tag"]:
            fail(f"{name} image differs from the exact release manifest")
        result = subprocess.run(["docker", "image", "inspect", image["tag"],
                                 "--format", "{{.Id}}"], capture_output=True, text=True)
        if result.returncode or result.stdout.strip() not in (image["docker_image_id"], image["config_digest"]):
            fail(f"{name} local image identity differs from the exact release manifest")


def compose_prefix(args):
    image = read_env(args.env_file).get("QUEUENEXUS_MYSQL_IMAGE")
    release = release_record(args)
    if image and image.startswith("container-registry.oracle.com/mysql/community-server") and image != ORACLE_PROVISIONAL:
        fail("Oracle MySQL private candidate identity differs from the reviewed digest")
    if image == CI_LOCAL_ORACLE and not is_reviewed_oracle_image(image, release):
        fail("CI-loaded Oracle image requires its exact release manifest")
    files = ["-f", str(COMPOSE), "-f", str(KEYS_OVERLAY)]
    if is_reviewed_oracle_image(image, release):
        files.extend(("-f", str(ORACLE_OVERLAY)))
    return ["docker", "compose", "--env-file", str(args.env_file), *files, "-p", args.project]


def compose(args, *command, capture=False, input_data=None):
    argv = [*compose_prefix(args), *command]
    return subprocess.run(argv, cwd=ROOT, input=input_data, capture_output=capture,
                          check=True)


def validate(args, values):
    release = release_record(args)
    for key in REQUIRED:
        if not values.get(key):
            fail(f"required configuration missing: {key}")
    if values.get("QUEUENEXUS_ENQUIRY_ENABLED", "false").lower() != "false":
        fail("live enquiry requires a separately reviewed protected overlay")
    for key in FILE_KEYS:
        path = secret_path(values[key])
        if not path.is_file():
            fail(f"required secret file missing: {key}")
        if path.stat().st_mode & 0o077:
            fail(f"secret file permissions must be 0600: {key}")
        if path.stat().st_size == 0:
            fail(f"secret file is empty: {key}")
    if is_reviewed_oracle_image(values["QUEUENEXUS_MYSQL_IMAGE"], release):
        if not re.fullmatch(r"[A-Za-z][A-Za-z0-9_]{2,63}", values["QUEUENEXUS_DB_USER"]):
            fail("invalid Oracle application user")
        if values["QUEUENEXUS_DB_USER"] in ("root", "healthchecker"):
            fail("reserved Oracle application user")
        root_password = secret_path(values["QUEUENEXUS_MYSQL_ROOT_PASSWORD_FILE"]).read_bytes()
        app_password = secret_path(values["QUEUENEXUS_DB_PASSWORD_FILE"]).read_bytes()
        if not re.fullmatch(rb"[A-Za-z0-9_-]{32,128}", root_password):
            fail("Oracle root password file must contain one URL-safe token of 32–128 bytes")
        if not re.fullmatch(rb"[A-Za-z0-9_-]{32,128}", app_password):
            fail("Oracle application password file must contain one URL-safe token of 32–128 bytes")
        if root_password == app_password:
            fail("Oracle root and application passwords must differ")
    if not re.fullmatch(r"[a-z][a-z0-9_-]{2,40}", args.project) or args.project == "qn441":
        fail("select an explicit project other than protected qn441")
    if values.get("QUEUENEXUS_HTTPS_BIND_ADDRESS", "127.0.0.1") not in ("127.0.0.1", "localhost"):
        fail("this private automation requires loopback HTTPS binding")
    verify_loaded_release(args, values, release)
    compose(args, "config", "--quiet", capture=True)
    print("Configuration and protected file checks passed; public release authorization remains separate.")


def smoke(args, values):
    port = int(values.get("QUEUENEXUS_HTTPS_PORT", "8443"))
    cert = secret_path(values["QUEUENEXUS_TLS_CERTIFICATE_FILE"])
    import ssl
    context = ssl.create_default_context(cafile=str(cert))
    base = f"https://127.0.0.1:{port}"
    for path, needle in (("/actuator/health/readiness", b"UP"),
                         ("/actuator/health/liveness", b"UP"),
                         ("/", b"QueueNexus"), ("/platform/login", b"QueueNexus"),
                         ("/assets/journey.css", b"")):
        with urllib.request.urlopen(base + path, context=context, timeout=8) as response:
            body = response.read(100000)
            if response.status != 200 or needle not in body:
                fail(f"smoke failed: {path}")
            if "max-age=" not in response.headers.get("Strict-Transport-Security", ""):
                fail(f"HSTS missing: {path}")
            if response.headers.get("X-Content-Type-Options", "").lower() != "nosniff":
                fail(f"nosniff missing: {path}")
        print(f"HTTPS trusted smoke passed: {path}")
    try:
        urllib.request.urlopen(base + "/t/qn49-no-such-tenant", context=context, timeout=8)
    except urllib.error.HTTPError as error:
        if error.code != 404:
            fail("unknown synthetic tenant did not return 404")
    else:
        fail("unknown synthetic tenant unexpectedly resolved")
    print("HTTPS tenant negative smoke passed: unknown slug returned 404")


def backup(args):
    destination = Path(args.output).resolve()
    if destination.exists() or destination.with_suffix(destination.suffix + ".json").exists():
        fail("backup destination already exists")
    if not destination.parent.is_dir():
        fail("backup parent directory missing")
    argv = [*compose_prefix(args), "exec", "-T", "mysql", "sh", "-ec",
            "MYSQL_PWD=$(cat /run/secrets/mysql_db_password) exec mysqldump --single-transaction --quick --routines --triggers --events --set-gtid-purged=OFF --no-tablespaces -u \"$MYSQL_USER\" queuenexus"]
    old_umask = os.umask(0o077)
    try:
        process = subprocess.Popen(argv, cwd=ROOT, stdout=subprocess.PIPE, stderr=subprocess.PIPE)
        with destination.open("xb") as stream:
            with gzip.GzipFile(fileobj=stream, mode="wb", mtime=0) as archive:
                while chunk := process.stdout.read(1024 * 1024):
                    archive.write(chunk)
        stderr = process.stderr.read()
        if process.wait() != 0:
            destination.unlink(missing_ok=True)
            fail("mysqldump failed; inspect isolated database state")
        digest = sha256_file(destination)
        metadata = {"source_project": args.project, "database": "queuenexus",
                    "sha256": digest, "size_bytes": destination.stat().st_size,
                    "created_utc": time.strftime("%Y-%m-%dT%H:%M:%SZ", time.gmtime())}
        with destination.with_suffix(destination.suffix + ".json").open("x", encoding="utf-8") as stream:
            stream.write(json.dumps(metadata, indent=2) + "\n")
    finally:
        os.umask(old_umask)
    print(f"Backup and integrity metadata written: {destination}")


def restore(args):
    if args.confirm_project != args.project:
        fail("restore requires --confirm-project matching the isolated target")
    archive = Path(args.input).resolve()
    metadata = json.loads(archive.with_suffix(archive.suffix + ".json").read_text())
    digest = sha256_file(archive)
    if digest != metadata.get("sha256"):
        fail("backup SHA-256 mismatch")
    if metadata.get("database") != "queuenexus":
        fail("unexpected backup database")
    count = compose(args, "exec", "-T", "mysql", "sh", "-ec",
                    "MYSQL_PWD=$(cat /run/secrets/mysql_db_password) exec mysql -Nse \"SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='queuenexus'\" -u \"$MYSQL_USER\" queuenexus",
                    capture=True).stdout.strip()
    if count != b"0":
        fail("restore target is not an empty isolated database")
    argv = [*compose_prefix(args), "exec", "-T", "mysql", "sh", "-ec",
            "MYSQL_PWD=$(cat /run/secrets/mysql_db_password) exec mysql -u \"$MYSQL_USER\" queuenexus"]
    process = subprocess.Popen(argv, cwd=ROOT, stdin=subprocess.PIPE, stderr=subprocess.PIPE)
    with gzip.open(archive, "rb") as source:
        while chunk := source.read(1024 * 1024):
            process.stdin.write(chunk)
    process.stdin.close()
    if process.wait() != 0:
        fail("restore failed; target may be partial and requires isolated review")
    print("Restore completed into explicitly confirmed empty isolated database.")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--project", required=True)
    parser.add_argument("--env-file", type=Path, required=True)
    parser.add_argument("--release-manifest", type=Path,
                        help="checked CI bundle identity manifest for loaded local images")
    sub = parser.add_subparsers(dest="action", required=True)
    for name in ("validate", "start", "status", "stop", "smoke", "backup", "restore"):
        sub.add_parser(name)
    sub.choices["backup"].add_argument("--output", required=True)
    sub.choices["restore"].add_argument("--input", required=True)
    sub.choices["restore"].add_argument("--confirm-project", required=True)
    args = parser.parse_args()
    args.env_file = args.env_file.resolve()
    if args.release_manifest is not None:
        args.release_manifest = args.release_manifest.resolve()
    values = read_env(args.env_file)
    if args.project == "qn441":
        fail("protected owner project qn441 is excluded from this tool")
    if args.action in ("validate", "start", "smoke", "backup", "restore"):
        validate(args, values)
    if args.action == "start":
        compose(args, "up", "-d", "--no-build", "--pull", "never")
        deadline = time.monotonic() + 180
        while time.monotonic() < deadline:
            try:
                smoke(args, values)
                return
            except (RuntimeError, urllib.error.URLError):
                time.sleep(5)
        fail("readiness deadline exceeded; inspect isolated project logs")
    elif args.action == "smoke":
        smoke(args, values)
    elif args.action == "status":
        compose(args, "ps")
    elif args.action == "stop":
        compose(args, "stop")
    elif args.action == "backup":
        backup(args)
    elif args.action == "restore":
        restore(args)


if __name__ == "__main__":
    try:
        main()
    except subprocess.CalledProcessError as exc:
        print(f"QueueNexus operation failed: Docker Compose exited {exc.returncode}; check daemon access, exact local images and the isolated project state.", file=sys.stderr)
        raise SystemExit(1)
    except (RuntimeError, OSError, ValueError) as exc:
        print(f"QueueNexus operation failed: {exc if isinstance(exc, RuntimeError) else type(exc).__name__}", file=sys.stderr)
        raise SystemExit(1)
