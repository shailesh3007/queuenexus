# SaaS Migration Proposal — Reconciled Baseline

**Status.** The owner approved this replacement baseline under SA-D27–SA-D34. It reconciles the documentation using verified records. The original Prompt 34D.A.5 bytes remain unavailable. Migration execution was authorized only in isolated disposable databases.

## Approved direction

Apply SA-D01–SA-D34 as recorded in the owner decision evidence. Reuse the existing establishment as the single-branch competition tenant, share the Spring Boot application and MySQL database, route using same-origin `/t/{slug}`, and preserve V1–V13 exactly. Keep technology frozen. The establishment UUID remains unchanged. Proposed legacy values are code `demo`, name `Synthetic Diagnostic Centre`, slug `citycare-diagnostics`, lifecycle ACTIVE, entitlement ACTIVE, and promotion disabled. The owner approved the exact checksums and mapping for the isolated rehearsal.

## Proposed migration sequence

The approved V14–V17 SQL remains under `/tmp/queuenexus-prompt35a2/proposed-migrations/`. Prompt 35A.2 executed that package against the disposable populated and fresh MySQL databases. Prompt 35A.3 used the unchanged package on a separate V13 arrival-window fixture.

- **V14 — tenant/platform foundation:** add stable tenant slug, lifecycle and manual entitlement fields to the existing establishment; separate platform admin identity/audit and permission ceiling; consented public promotion projection; derive a time-window length only from consistent TIME_WINDOW inventory. Do not infer a window from SEQUENCE inventory or duplicate existing expected service duration.
- **V15 — tenant scope backfill:** add nullable establishment scope only where source relationships currently infer ownership; derive strictly from authoritative parents and fail on orphan, ambiguity or mismatch.
- **V16 — composite integrity:** add tenant-safe composite relationships and required indexes while preserving established global UUID integrity, active-assignment generated-key rules, and existing referential actions.
- **V17 — finalization:** validate and require mapped tenant identity/lifecycle/entitlement after preflight and backfill. ACTIVE requires ACTIVE entitlement. Lifecycle authorization remains application-enforced.

The exact SQL, execution order, mapping inputs, DDL failure handling and recovery are governed by the corrected package’s checksums and were explicitly approved for isolated rehearsal only. No blind rerun or reverse-DDL rollback is permitted after MySQL implicit-commit failures; isolate traffic, inspect actual schema state and use an owner-approved forward repair or rebuild only a disposable rehearsal database from the untouched backup.

## Validation and preservation requirements

Before approval, review the V13 metadata and all preflight checks. Any orphan, cross-establishment mismatch, duplicate, invalid/reserved slug, ambiguous ownership, inconsistent time-window inventory, unknown FK definition or unexpected DDL state blocks execution. Preserve all reservations, customer contexts, credentials/delivery records, tickets, assignments, sequence/quota/fairness/recovery state, idempotency outcomes, audit history and configuration. Rehearse against a protected populated V13 copy using the pinned MySQL image; verify logical preservation, application compatibility, negative cross-tenant FK cases and restore. The persistent acceptance database is out of scope.

The Prompt 35A.1 isolated V13 review reported matching row counts across 36 tables, successful `CHECK TABLE`, zero results for 62 FK orphan checks and 24 integrity preflight checks, and exact metadata matches for 22 proposed FK replacements. Those checks do not constitute V14–V17 execution or migration-success evidence.

## Reconciliation and approval gate

This replacement was assembled from the nearest verified 34D.A.4 document, separately preserved A.5 owner decisions, and A.1 corrected-migration evidence. Unknown wording from A.5 cannot be recovered from its checksum. The owner approved this replacement and the isolated execution scope. Application rollout and persistent database migration require their own authorization.

## Documentation reconciliation record

The missing 34D.A.5 document was recorded as SHA-256
`321e3780da462a1264faea19582e12e4e5ee45385088a4f2cbcd5e24c3511b6a`.
The pre-reconciliation repository document had SHA-256
`29e97db453c9a12a5e7f33caa8c497a3844658973bc0fff34d5c0771fc9eea42`.
The approved reconciliation artifact had SHA-256
`2f2fea640bff2d1513b4988118bf720c4ab52e86392baf8621f77b5f625489bb`.
This repository copy incorporates the artifact and records the disposition after the successful isolated rehearsal.

SA-D11–SA-D19 retain protected platform bootstrap, canonical tenant slugs,
client lifecycle controls, delegation ceilings, configuration effective dates,
no support impersonation, gated supervisor recovery, owner-approved contact,
and consent-based promotions. SA-D21–SA-D26 preserve the verified legacy UUID,
enforce slug and lifecycle boundaries, require visit-bound recovery proof,
leave contact pending, and prioritize core SaaS for the Build milestone.
See the owner decisions in `evidence/03-build/SAAS_OWNER_DECISIONS.md`.

The revised SQL uses exact microsecond inventory intervals. An offline
observation linked to an assignment must identify that assignment's ticket.
The observed counter remains optional and conflict reporting may record a
different counter. V16 adds and validates each replacement FK before dropping
its predecessor with foreign key checks enabled. The revised preflight and postflight passed in the isolated rehearsals. The complete database integrity gate passed in Prompt 35A.3. Application-level isolation, credential decryption, and public-release readiness remain pending.

## Prompt 35B application startup

The application migration directory contains the exact approved V14–V17 bytes alongside the unchanged V1–V13 migrations. Fresh startup defaults to FRESH mode and has no production demonstration bootstrap. A legacy V13 upgrade requires explicit queuenexus.migration.mode=LEGACY_UPGRADE, plus legacy-uuid, legacy-code, legacy-slug, legacy-lifecycle, and legacy-entitlement properties under the same prefix. Input checking, exact identity, and the 24 V13 preflight results precede the single Flyway upgrade invocation. Keep old V13 application traffic stopped during the upgrade. An incomplete V14–V16 history requires reviewed recovery.

On V17 startup the application verifies contiguous successful history and Flyway checksums without applying migrations or rechecking the original legacy cardinality. Multiple valid tenants are supported in that path. Operational tenant activation is separate from schema startup.
# 35C.2 additive V18 implementation

Owner decisions SA-D40–SA-D46 authorize V18. It adds platform-origin grant
provenance, private 30-day platform operation outcomes and nullable validated
branding colors. V1–V17 remain unchanged. MySQL DDL has implicit commits; a
partially applied migration requires diagnosis and restoration of a protected
pre-migration backup, not an automatic repair or blind retry. Isolated V17–V18
testing used synthetic staff-origin grant records; comprehensive migrated
business-row preservation remains a 35G gate.
