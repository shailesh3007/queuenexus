#!/usr/bin/env python3
"""Render a public physical-constraint reference from isolated metadata only."""
import argparse
from collections import defaultdict
import json
from pathlib import Path


def group(rows, key_width, field):
    grouped = defaultdict(list)
    for row in rows:
        grouped[tuple(row[:key_width])].append(row[field])
    return grouped


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("snapshot", type=Path)
    parser.add_argument("output", type=Path)
    args = parser.parse_args()
    data = json.loads(args.snapshot.read_text())
    primary = group(data["primary_keys"], 1, 1)
    unique = group(data["unique_columns"], 2, 2)
    fk = defaultdict(list)
    for table, name, col, ref_table, ref_col, _ in data["foreign_keys"]:
        fk[(table, name)].append((col, ref_table, ref_col))
    generated = defaultdict(list)
    for table, col, expression in data["generated_columns"]:
        generated[table].append((col, expression))
    lines = [
        "# V20 physical database constraints",
        "",
        "Read-only `information_schema` and `flyway_schema_history` snapshot from a fresh isolated synthetic MySQL 8.4.13 Compose project in Prompt 49. This is the **actual final V20 metadata** for that runtime, not a declaration count or owner database query. The full machine-readable snapshot was kept outside Git. Each FK below is a physical constraint; conceptual arrows in the [eight ER views](DATABASE_V20_REFERENCE.md) are broader explanatory views.",
        "",
        f"**Inventory:** {len(data['tables'])} tables (including Flyway history), {len(primary)} primary keys, {len(unique)} unique constraints, {len(fk)} foreign-key constraints ({len(data['foreign_keys'])} column pairs), {len(data['generated_columns'])} generated columns. Flyway applied through V{data['flyway'][-1][1]} with {len(data['flyway'])} successful rows.",
        "",
        "| Table | Primary key | Unique constraints (columns) | Physical foreign keys (columns → table.columns) |",
        "| --- | --- | --- | --- |",
    ]
    for (table,) in data["tables"]:
        uk = [f"`{name}` ({', '.join(cols)})" for (owner, name), cols in unique.items() if owner == table]
        foreign = []
        for (owner, name), pairs in fk.items():
            if owner == table:
                foreign.append(f"`{name}` ({', '.join(p[0] for p in pairs)} → {pairs[0][1]}.{', '.join(p[2] for p in pairs)})")
        lines.append(f"| `{table}` | {', '.join(primary.get((table,), [])) or '—'} | {'; '.join(uk) or '—'} | {'; '.join(foreign) or '—'} |")
    lines += ["", "## Generated columns", "", "| Table | Column | Expression |", "| --- | --- | --- |"]
    for table, cols in sorted(generated.items()):
        for col, expression in cols:
            lines.append(f"| `{table}` | `{col}` | `{expression.replace('|', '&#124;')}` |")
    lines += ["", "The prior 75 orphan checks are read-only validation queries; they are **not** a count of physical FKs or proof that every constraint rejects a bad write. For tenant isolation, inspect each composite `(est_id, …)` FK and its independent negative test evidence. This snapshot does not prove a restored database or arbitrary future MySQL image has identical metadata.", ""]
    if args.output.exists():
        parser.error("output exists; refusing overwrite")
    args.output.write_text("\n".join(lines))
    print(f"Rendered {len(data['tables'])} physical table rows to {args.output}")


if __name__ == "__main__":
    main()
