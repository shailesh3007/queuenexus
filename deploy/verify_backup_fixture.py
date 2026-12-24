#!/usr/bin/env python3
"""One deterministic synthetic business row for an isolated backup drill."""
import argparse
from pathlib import Path
import subprocess

ROOT = Path(__file__).resolve().parent.parent
ID = "49000000000000000000000000000001"


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--project", required=True)
    parser.add_argument("--env-file", type=Path, required=True)
    parser.add_argument("action", choices=("insert", "check"))
    args = parser.parse_args()
    if args.project == "qn441" or not args.project.startswith("qn49"):
        parser.error("fixture restricted to isolated qn49 projects")
    query = (
        "INSERT INTO establishment(id,code,name,zone,policy,tenant_slug,lifecycle_state,manual_entitlement_state) "
        f"VALUES (X'{ID}','QN49_SNAPSHOT','Synthetic Backup Fixture','UTC','FIFO','qn49-snapshot','DRAFT','INACTIVE')"
        if args.action == "insert" else
        f"SELECT code,name,zone,policy,tenant_slug,lifecycle_state,manual_entitlement_state FROM establishment WHERE id=X'{ID}'"
    )
    argv = ["docker", "compose", "--env-file", str(args.env_file.resolve()),
            "-f", str(ROOT / "compose.production.yaml"), "-p", args.project,
            "exec", "-T", "mysql", "sh", "-ec",
            "MYSQL_PWD=$(cat /run/secrets/mysql_db_password) exec mysql --batch --raw --skip-column-names -u \"$MYSQL_USER\" queuenexus -e \"$1\"",
            "fixture", query]
    output = subprocess.check_output(argv, cwd=ROOT, text=True).strip()
    if args.action == "check":
        expected = "QN49_SNAPSHOT\tSynthetic Backup Fixture\tUTC\tFIFO\tqn49-snapshot\tDRAFT\tINACTIVE"
        if output != expected:
            raise SystemExit("synthetic business record mismatch")
    print(f"Synthetic business record {args.action} verified in {args.project}.")


if __name__ == "__main__":
    main()
