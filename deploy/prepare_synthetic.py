#!/usr/bin/env python3
"""Create one disposable, local-only secret set without printing values."""
import argparse
import base64
import os
from pathlib import Path
import secrets
import subprocess
import sys


def write_new(path: Path, value: str) -> None:
    fd = os.open(path, os.O_WRONLY | os.O_CREAT | os.O_EXCL, 0o600)
    with os.fdopen(fd, "w", encoding="utf-8") as stream:
        stream.write(value)


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("directory", type=Path)
    args = parser.parse_args()
    directory = args.directory.resolve()
    if directory.exists():
        parser.error("destination already exists; no secret will be overwritten")
    directory.mkdir(mode=0o700, parents=True)
    os.chmod(directory, 0o700)
    old_umask = os.umask(0o077)
    try:
        delivery = base64.b64encode(secrets.token_bytes(32)).decode("ascii")
        fingerprint = base64.b64encode(secrets.token_bytes(32)).decode("ascii")
        values = {
            "mysql_db_password": secrets.token_urlsafe(36),
            "mysql_root_password": secrets.token_urlsafe(36),
            "delivery_active_key": "d1",
            "delivery_keys": f"d1:{delivery}",
            "platform_fingerprint_active_key": "p1",
            "platform_fingerprint_keys": f"p1:{fingerprint}",
            "platform_bootstrap_username": "qn_admin",
            "platform_bootstrap_password": secrets.token_urlsafe(30),
            "platform_bootstrap_enabled": "true",
        }
        for name, value in values.items():
            write_new(directory / name, value)
        subprocess.run([
            "openssl", "req", "-x509", "-newkey", "rsa:2048", "-nodes",
            "-days", "3", "-subj", "/CN=localhost",
            "-addext", "subjectAltName=DNS:localhost,IP:127.0.0.1",
            "-keyout", str(directory / "https_private_key"),
            "-out", str(directory / "https_certificate"),
        ], check=True, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
        for name in ("https_private_key", "https_certificate"):
            os.chmod(directory / name, 0o600)
    except Exception as exc:
        print(f"Synthetic secret preparation failed: {type(exc).__name__}", file=sys.stderr)
        return 1
    finally:
        os.umask(old_umask)
    print(f"Created disposable synthetic files in {directory}; values were not printed.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
