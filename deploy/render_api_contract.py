#!/usr/bin/env python3
"""Render a conservative route/model/error reference from current Java source."""
from collections import defaultdict
import argparse
from pathlib import Path
import re

ROOT = Path(__file__).resolve().parent.parent
DETAILS = ROOT / "docs/API_V20_SOURCE_DETAILS.md"
OUTPUT = ROOT / "docs/API_V20_CONTRACT_MATRIX.md"
ROW = re.compile(r"^\| `(?P<method>GET|POST|PUT)` \| `(?P<route>[^`]+)` \| (?P<body>[^|]+) \| (?P<params>[^|]+) \| `(?P<returns>[^`]+)` \| `(?P<status>[^`]+)` \| `(?P<source>[^`]+)` \|$")
MAPPING = re.compile(r"^\s*@(GetMapping|PostMapping|PutMapping|RequestMapping)\b")
OVERRIDES = {
    ("GET", "/platform/api/v1/clients"): "List<PlatformClients.Client>",
    ("POST", "/platform/api/v1/clients"): "PlatformClients.Client",
    ("GET", "/platform/api/v1/clients/{id}"): "PlatformClients.Client",
    ("GET", "/platform/api/v1/audit"): "List<PlatformClients.Audit>",
    ("POST", "/platform/api/v1/clients/{id}/entitlement"): "PlatformClients.Client",
    ("POST", "/platform/api/v1/clients/{id}/lifecycle"): "PlatformClients.Client",
    ("GET", "/platform/api/v1/clients/{id}/ceiling"): "PlatformClients.Ceiling",
    ("POST", "/platform/api/v1/clients/{id}/ceiling"): "PlatformClients.Ceiling",
    ("POST", "/platform/api/v1/clients/{id}/admin"): "PlatformClients.AdminCreated",
    ("GET", "/platform/api/v1/clients/{id}/featured"): "PlatformClients.Featured",
    ("POST", "/platform/api/v1/clients/{id}/featured"): "PlatformClients.Featured",
    ("POST", "/platform/api/v1/account/password"): "PasswordManagement.Changed",
    ("POST", "/api/v1/staff/account/password"): "PasswordManagement.Changed",
    ("POST", "/api/v1/staff/admin/accounts/{id}/password-reset"): "PasswordManagement.Reset",
    ("POST", "/api/v1/staff/bookings"): "BookingApi.DeliveryResponse or text/html when printable=true",
    ("POST", "/api/v1/staff/walk-ins"): "QueueApi.TicketResponse or text/html when printable=true",
    ("POST", "/api/v1/customer/context"): "Map<String,String> [outcome]",
    ("POST", "/api/v1/public/enquiries"): "Map<String,String> [outcome]",
}


def balanced(source, start):
    depth = 0
    for index in range(start, len(source)):
        if source[index] == "(":
            depth += 1
        elif source[index] == ")":
            depth -= 1
            if depth == 0:
                return source[start + 1:index]
    return ""


def parts(value):
    result, start, depth = [], 0, 0
    for index, char in enumerate(value):
        if char in "(<[":
            depth += 1
        elif char in ")>]":
            depth -= 1
        elif char == "," and depth == 0:
            result.append(value[start:index].strip())
            start = index + 1
    result.append(value[start:].strip())
    return [item for item in result if item]


def fields(value):
    result = []
    for item in parts(value):
        match = re.search(r"([A-Za-z][A-Za-z0-9_]*)\s*$", item)
        if match:
            required = bool(re.search(r"@(?:NotNull|NotBlank|NotEmpty)\b", item))
            result.append(match.group(1) + ("*" if required else ""))
    return ", ".join(result)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--output", type=Path, default=OUTPUT)
    args = parser.parse_args()
    if args.output.exists():
        raise SystemExit("output exists; refusing overwrite")
    sources = {path.name: path for path in (ROOT / "src/main/java").rglob("*.java")}
    records = defaultdict(list)
    for source in sources.values():
        content = source.read_text()
        for match in re.finditer(r"\brecord\s+(\w+)\s*\(", content):
            key = f"{source.stem}.{match.group(1)}"
            records[key].append(fields(balanced(content, match.end() - 1)))
    lines = ["# V20 API response and error reference", "",
             "This is a **static source reconciliation** for the uncommitted V20 controller set. It joins the [91-route source inventory](API_V20_SOURCE_DETAILS.md) with record fields and controller-local error branches. `*` means an annotation directly requires a field; unmarked fields may still be required by service rules. These rows are not 91 independently executed HTTP tests. Service-dependent failures and container/security-filter responses are described below and are not claimed exhaustive.", "",
             "| Method | Route | Body model | Path/query/header | Response model / fields | Success | Direct controller errors |",
             "| --- | --- | --- | --- | --- | --- | --- |"]
    rows, used = [], set()
    for line in DETAILS.read_text().splitlines():
        match = ROW.match(line)
        if not match:
            continue
        method, route = match["method"], match["route"]
        body = match["body"].strip(" `")
        response = match["returns"]
        if response.startswith("ResponseEntity<"):
            response = response[len("ResponseEntity<"):-1]
        response = OVERRIDES.get((method, route), response)
        names = re.findall(r"(?:[A-Z][A-Za-z0-9_]*\.)?[A-Z][A-Za-z0-9_]*", response)
        field_text = response
        for name in names:
            candidates = records.get(name, [])
            if not candidates and "." not in name:
                candidates = [value for key, values in records.items() if key.endswith("." + name) for value in values]
            if len(candidates) == 1 and candidates[0]:
                field_text += f" [{candidates[0]}]"
                used.add(name)
                break
        source_name, source_line = match["source"].split(":")
        source_lines = sources[source_name].read_text().splitlines()
        start = int(source_line) - 1
        end = next((i for i in range(start + 1, len(source_lines)) if MAPPING.match(source_lines[i])), len(source_lines))
        block = "\n".join(source_lines[start:end])
        direct = set(re.findall(r"new\s+BusinessProblem\s*\(\s*(\d{3})\s*,\s*\"([A-Z_]+)\"", block))
        direct |= {("409", code) for code in re.findall(r"BusinessProblem\.conflict\s*\(\s*\"([A-Z_]+)\"", block)}
        if "BusinessProblem.forbidden()" in block:
            direct.add(("403", "ACCESS_DENIED"))
        if "BusinessProblem.missing()" in block:
            direct.add(("404", "RESOURCE_NOT_FOUND"))
        direct_text = ", ".join(f"{status} {code}" for status, code in sorted(direct)) or "—"
        body_text = body
        if body != "—":
            candidates = records.get(body, [])
            if not candidates and "." not in body:
                candidates = records.get(f"{source_name.removesuffix('.java')}.{body}", [])
            if len(candidates) == 1 and candidates[0]:
                body_text += f" [{candidates[0]}]"
            elif body == "Enquiry":
                body_text += " [fullName*, businessName*, email*, industry*, description*, consent*, contactNumber, location, dailyVisitors, bookingPreference, honeypot]"
        value = [method, route, body_text, match["params"].strip(" `"), field_text,
                 match["status"], direct_text]
        lines.append("| " + " | ".join(item.replace("|", "&#124;") for item in value) + " |")
        rows.append((method, route))
    if len(rows) != 91 or len(set(rows)) != len(rows):
        raise SystemExit(f"controller route reconciliation failed: {len(rows)} rows / {len(set(rows))} distinct")
    lines += ["", "## Shared response and error contract", "",
              "Successful DTO fields are listed above where a unique Java record declaration was found. `Map<String,String>` customer context returns `outcome=CONTEXT_READY`; public enquiry returns `outcome=SUBMITTED`. The two printable staff commands return a private HTML receipt instead of JSON when `printable=true`. Dynamic `ResponseEntity<?>` platform commands return the service record shown; all are private and no-store. `GET` endpoints and mutation handlers may invoke deeper service validation, so a missing direct error in the table does **not** promise success.", "",
              "`BookingErrors` converts request-binding and body errors to `400 VALIDATION_FAILED`, `BusinessProblem` to its declared status/code, transient database failures to `503 SERVICE_UNAVAILABLE`, and otherwise unexpected runtime errors to `500 INTERNAL_ERROR`. `ApiProblems` emits RFC 9457 JSON with `type`, `title`, `status`, safe `detail`, stable `code` and `correlationId`; it sets no-store and a known `Retry-After` for 429/503. Platform and tenant authentication filters can reject before a controller executes; unknown or foreign tenant/resource lookups are denied. Session-backed mutations require CSRF. Durable business mutations with `Idempotency-Key` require a random UUID, current authorization before replay, and retain conflict semantics. See [API contract](design/API_CONTRACT.md), [tenant authorization](planning/SAAS_AUTHORIZATION_AND_CONFIGURATION.md) and the actual service method for operation-specific state rules.", "",
              "## Literal business code catalog", "",
              "The following status/code pairs occur literally in production source. They are a source inventory, **not** a claim that every code applies to every route or that dynamic paths are exhausted.", "",
              "| Status | Code | Source files |", "| --- | --- | --- |"]
    codes = defaultdict(set)
    for source in sources.values():
        content = source.read_text()
        for status, code in re.findall(r"new\s+BusinessProblem\s*\(\s*(\d{3})\s*,\s*\"([A-Z_]+)\"", content):
            codes[(status, code)].add(source.name)
        for code in re.findall(r"BusinessProblem\.conflict\s*\(\s*\"([A-Z_]+)\"", content):
            codes[("409", code)].add(source.name)
    for (status, code), files in sorted(codes.items()):
        lines.append(f"| {status} | `{code}` | {', '.join(sorted(files))} |")
    lines += ["", "**Boundary:** response fields of non-record or conditional branches, per-route service-level validation/status reachability, and runtime behavior beyond the cited tests require focused contract review before claiming a machine-readable complete API contract. Do not infer undocumented behavior from this static inventory.", ""]
    args.output.write_text("\n".join(lines))
    print(f"Rendered {len(rows)} distinct routes and {len(codes)} literal business codes")


if __name__ == "__main__":
    main()
