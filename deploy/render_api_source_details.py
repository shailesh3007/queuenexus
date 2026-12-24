#!/usr/bin/env python3
"""Render controller-declared request and success contracts without guessing responses."""
from pathlib import Path
import argparse
import re

ROOT = Path(__file__).resolve().parent.parent
API = ROOT / "docs/API_V20_REFERENCE.md"
OUTPUT = ROOT / "docs/API_V20_SOURCE_DETAILS.md"
ROW = re.compile(r"^\| `(?P<method>GET|POST|PUT)` \| `(?P<path>[^`]+)` \| [^|]+ \| `(?P<file>\w+\.java):(?P<line>\d+)` \|$")
MAPPING = re.compile(r"^\s*@(GetMapping|PostMapping|PutMapping|RequestMapping)\b")


def balanced(text, start):
    depth = 0
    for pos in range(start, len(text)):
        if text[pos] == "(":
            depth += 1
        elif text[pos] == ")":
            depth -= 1
            if depth == 0:
                return text[start + 1:pos]
    return ""


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--output", type=Path, default=OUTPUT)
    args = parser.parse_args()
    if args.output.exists():
        raise SystemExit("output exists; refusing overwrite")
    lines = [
        "# V20 controller-declared API details",
        "",
        "This is a **source-derived** supplement to the [route inventory](API_V20_REFERENCE.md). It records declared body DTOs, path/query/header fields, controller return types and literal success statuses from the current uncommitted source. Runtime-specific branches, validation rules inside services, authorization grants and all possible error codes still require controller/service/handler review. A `?` is an explicit documentation gap, not an inferred success. This is not an OpenAPI schema or runtime contract test.",
        "",
        "| Method | Route | Body DTO | Path/query/header declarations | Declared return type | Literal success status | Source |",
        "| --- | --- | --- | --- | --- | --- | --- |",
    ]
    sources = {path.name: path for path in (ROOT / "src/main/java").rglob("*.java")}
    rows = []
    used_sources = set()
    for line in API.read_text().splitlines():
        match = ROW.match(line)
        if not match:
            continue
        source = sources[match["file"]]
        used_sources.add(source)
        all_lines = source.read_text().splitlines()
        line_no = int(match["line"])
        tail = all_lines[line_no - 1:]
        next_mapping = next((i for i, item in enumerate(tail[1:], 1) if MAPPING.match(item)), len(tail))
        block = "\n".join(tail[:next_mapping])
        body_open = re.search(r"\)\s*\{", block)
        signature = block[:body_open.end() - 1] if body_open else block
        body_match = re.search(r"@RequestBody\s+(?:@\w+(?:\([^)]*\))?\s+)*([\w.<>?]+)\s+\w+", signature)
        body = body_match.group(1) if body_match else "—"
        params = []
        for annotation in ("PathVariable", "RequestParam", "RequestHeader", "CookieValue"):
            for name in re.findall(r"@" + annotation + r"(?:\([^)]*\))?\s+(?:@\w+\s+)*[\w.<>?]+\s+(\w+)", signature):
                params.append(f"{annotation}:{name}")
        return_type = re.search(r"(?:ResponseEntity<[^;{]+?>|List<[^;{]+?>|Map<[^;{]+?>)\s+\w+\s*\(", signature)
        return_text = return_type.group(0).rsplit(" ", 1)[0] if return_type else "?"
        status = re.search(r"(?:privateResponse|response|ResponseEntity\.status)\((\d{3})", block)
        if status:
            code = status.group(1)
        elif "ResponseEntity.ok(" in block:
            code = "200"
        elif "delivered(" in block:
            code = "receipt.httpStatus()"
        elif return_text != "?":
            code = "200 (MVC default)"
        else:
            code = "?"
        rows.append((match["method"], match["path"], body, "; ".join(params) or "—", return_text, code,
                     f"{match['file']}:{line_no}"))
        lines.append("| " + " | ".join(f"`{part.replace('|', '&#124;')}`" if part != "—" else part for part in rows[-1]) + " |")
    lines += ["", f"**Coverage:** {len(rows)} controller route rows; body DTO and status fields above are literal/source-derived, not separately exercised here.", "", "## Controller-local request record declarations", "", "Record components below preserve validation annotations. Requiredness can also arise from service validation, so an unannotated component must not be assumed optional. Nested DTO types and domain enums require their source declarations.", ""]
    records = 0
    for source in sorted(used_sources):
        content = source.read_text()
        for match in re.finditer(r"\brecord\s+(\w+)\s*\(", content):
            fields = balanced(content, match.end() - 1)
            fields = " ".join(fields.split()).replace("|", "&#124;")
            if len(fields) > 550:
                fields = fields[:547] + "..."
            lines.append(f"- `{source.name}.{match.group(1)}`: `{fields}`")
            records += 1
    lines += ["", f"**Record declarations:** {records} across mapped controller files. For non-local body DTOs, follow the qualified Java type in the route table. Error handling is described in [API_CONTRACT](design/API_CONTRACT.md) and `ApiProblems.java`; per-route exhaustive status/code mapping remains a release documentation gap.", ""]
    args.output.write_text("\n".join(lines))
    print(f"Rendered {len(rows)} route details and {records} controller record declarations")


if __name__ == "__main__":
    main()
