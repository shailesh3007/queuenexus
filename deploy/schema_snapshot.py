#!/usr/bin/env python3
"""Read physical schema metadata from a named isolated QueueNexus project."""
import argparse
import json
import os
from pathlib import Path
import subprocess
import re
from ops import compose_prefix

ROOT = Path(__file__).resolve().parent.parent


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--project", required=True)
    parser.add_argument("--env-file", type=Path, required=True)
    parser.add_argument("--release-manifest", type=Path,
                        help="exact CI bundle identity manifest for a loaded local MySQL image")
    parser.add_argument("--output", type=Path, required=True)
    args = parser.parse_args()
    if args.project == "qn441" or not re.fullmatch(r"qn[a-z0-9_-]{3,38}", args.project):
        parser.error("snapshot requires an explicitly named isolated qn project other than qn441")
    if args.output.exists():
        parser.error("output exists; refusing overwrite")
    queries = {
        "tables": "SELECT table_name FROM information_schema.tables WHERE table_schema='queuenexus' ORDER BY table_name",
        "primary_keys": "SELECT table_name,column_name,ordinal_position FROM information_schema.key_column_usage WHERE table_schema='queuenexus' AND constraint_name='PRIMARY' ORDER BY table_name,ordinal_position",
        "unique_columns": "SELECT k.table_name,k.constraint_name,k.column_name,k.ordinal_position FROM information_schema.key_column_usage k JOIN information_schema.table_constraints c ON c.constraint_schema=k.constraint_schema AND c.table_name=k.table_name AND c.constraint_name=k.constraint_name WHERE k.table_schema='queuenexus' AND c.constraint_type='UNIQUE' ORDER BY k.table_name,k.constraint_name,k.ordinal_position",
        "foreign_keys": "SELECT table_name,constraint_name,column_name,referenced_table_name,referenced_column_name,ordinal_position FROM information_schema.key_column_usage WHERE table_schema='queuenexus' AND referenced_table_name IS NOT NULL ORDER BY table_name,constraint_name,ordinal_position",
        "generated_columns": "SELECT table_name,column_name,generation_expression FROM information_schema.columns WHERE table_schema='queuenexus' AND generation_expression IS NOT NULL AND generation_expression<>'' ORDER BY table_name,column_name",
        "flyway": "SELECT installed_rank,version,description,success FROM flyway_schema_history ORDER BY installed_rank",
    }
    result = {}
    for key, sql in queries.items():
        argv = [*compose_prefix(args), "exec", "-T", "mysql", "sh", "-ec",
                "MYSQL_PWD=$(cat /run/secrets/mysql_db_password) exec mysql --batch --raw --skip-column-names -u \"$MYSQL_USER\" queuenexus -e \"$1\"",
                "schema-snapshot", sql]
        output = subprocess.check_output(argv, cwd=ROOT, text=True)
        result[key] = [line.split("\t") for line in output.splitlines()]
    fd = os.open(args.output, os.O_WRONLY | os.O_CREAT | os.O_EXCL, 0o600)
    with os.fdopen(fd, "w", encoding="utf-8") as stream:
        stream.write(json.dumps(result, indent=2) + "\n")
    print("Snapshot: {} tables, {} FK rows, {} unique-key rows, {} generated columns, Flyway V{}".format(
        len(result["tables"]), len(result["foreign_keys"]), len(result["unique_columns"]),
        len(result["generated_columns"]), result["flyway"][-1][1]))


if __name__ == "__main__":
    main()
