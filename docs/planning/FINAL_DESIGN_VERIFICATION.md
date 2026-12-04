# Final design verification · Stage 2 Task 07

**Stage 2 planning complete and owner-approved.** Prompt 08 recorded readiness for finalization. Prompt 09 accepts that review and authorizes finalization and publication. ED-01–ED-15 are reconciled with the approved D, P and C baseline. This is a documentation readiness verdict. Stage 3 work requires separate authorization. The [engineering register](../design/ENGINEERING_DECISIONS.md) is the decision-by-decision approval and implementation/verification matrix.

## Review and resolved discrepancies

| Design area | Reconciliation |
| --- | --- |
| Admissions and C-01 | Keep immutable confirmed grace and authorized closing admissions distinct from new inventory, ordinary cutoff and late-recovery cutoff. Finalization remains guarded by active claims, assignments and holds as specified in C-01. A remedial claim is attributable, supervisor-only and before the original cutoff. |
| Data and transaction | Preserve distinct UUID and numeric identities, generated active uniqueness while interruption holds occupancy, and historical claims. Restore the seven approved coordination groups, placing accounting, audit and outcome writes last. Current permission checks serialize with changes. READ COMMITTED remains an initial candidate. |
| Scheduling and ED-14 | Preserve C-02 episode age, cross-counter bypass recipients, individual recovery allowance and protected precedence. A service-level demand period spans active sessions. A recovery closes the service gate. A subsequent ordinary dispatch can reopen it while demand persists. Genuine exhaustion with no preserved entitlement starts a fresh independent period without credit. Session changes, temporary absence or disruption do not manufacture a reset. |
| Client retry and ED-09 | Initial key allocation/encryption failure cannot commit a booking. Committed business outcome can replay after redelivery expiry with current authorization. Only the exact original still-valid credential may be redelivered. An explicit version-safe replacement has a separate key and audit and changes no booking, quota or queue position. |
| Audit and ED-12 | Keep audit snapshots past shorter operational history. Coordinate business/audit/outcome writes, independently enforce expiration, and gate cleanup by time, live references, dry run, authorization and verification. Preserve observed offline facts without adding historical dispatch. |
| API and ED-13 | One RFC 9457 catalogue plus centralized security translation. No eligible customer on an OPEN idle counter is a successful 200 scheduling outcome with null assignment. An occupied or unavailable counter is a 409. Use equivalent lookup errors for absent and out-of-scope private resources. |
| Replay and ED-11 | Replaced the OPEN-only held-time proposal with the approved precedence and effective denominator including all blocked occupancy. Report horizon utilization and unavailability, with weighted aggregation from raw durations. Event order and fixed cohorts stay unchanged. |
| Deployment and ED-15 | Approved single instance, private MySQL and HTTPS. Restart may require staff login again. Preserve committed business state and conditional delivery. Document downtime and restore gates. |

No material product contradiction remains after these changes. Decisions about technical mechanisms remain subject to implementation verification. Keep the generic product, synthetic diagnostic centre and two approved counters, two booking modes and seven-day horizon, arrival/recovery, quota, bounded fairness, deterministic call, correction/closing, security, replay and release safeguards exactly in P0. P1/P2 remain deferred.

## Requirement-to-release traceability

Each row is a related requirement family. The paths are many-to-many: stories do not represent a new software operation, and cross-cutting checks apply wherever their constraints are used. Architectural or deployment rules can have no dedicated customer endpoint. API command names and roles use the [API contract](../design/API_CONTRACT.md) and [authorization matrix](../design/SECURITY_DESIGN.md). The [lifecycle](../design/LIFECYCLE_SPECIFICATION.md) and [transactions](../design/TRANSACTION_PROTOCOL.md) define mutation ownership. Internal MISS, EXPIRE and SESSION_CLOCK have system scope. Credential issuance is part of an authorized booking/replacement. T-22 and AC-27 provide integrated release verification across the rows.

| Requirements | Stories and acceptance | Design and operation/authority | Backlog and test |
| --- | --- | --- | --- |
| FR-001, BR-001 | US-01/03/08/11, AC-01/14/16/19 | [Architecture](../design/ARCHITECTURE.md), configuration and session lifecycle. A owns structure, R verifies arrival, S finalizes. | S00-01, S01-01, S03-01, S04-02 · T-01/T-02/T-06 |
| FR-002, FR-017, BR-014 | US-07/10/14, AC-05/12/19/26 | Staff LOGIN, ADMIN/CONFIG and scope checks. A provisions/assigns, S handles operational audit/actions. | S00-02, S04-03/S04-04 · T-16/T-17/T-19/T-20 |
| FR-003, FR-005, FR-014, BR-002 | US-01/09/11/12, AC-03/14/15/16/18/23 | [Database](../design/DATABASE_DESIGN.md), BOOK/CANCEL/EXPIRE/CONVERT, scoped customer or R and system expiry. | S01-01, S03-01/S03-03 · T-01/T-03/T-04/T-05/T-06/T-07 |
| FR-004, NFR-006, BR-012 | US-02/03/11/15, AC-03/10/11/14/20 | WALK/CLAIM/VERIFY_EARLY, R; authorized credential exchange; private status; allocator internal. | S01-02/S01-03, S03-01 · T-05/T-15/T-17 |
| FR-006, BR-003, BR-004, BR-010 | US-04/07/10/16, AC-02/04/05/06/07/08/17/18 | [Scheduling](../design/SCHEDULING_ENGINE.md), authorized R/O CALL, S PRIORITY/COORDINATE, same pure evaluator in replay. | S01-03, S02-01/S02-02/S02-03 · T-07/T-08/T-09/T-11/T-21 |
| FR-007, BR-005, BR-009 | US-05/06/09/13, AC-13/17/19/24 | START/COMPLETE scoped O, system MISS, R RETURN/ABSENCE and LATE, S resolves exceptions. | S01-03, S03-02/S03-03, S04-01 · T-09/T-10/T-11/T-14 |
| FR-008, BR-006 | US-06/08/13, AC-02/04/12/13/19/24 | COUNTER_MODE and INTERRUPT scoped O, RELEASE/RESOLVE or closure under S. | S04-01/S04-02/S04-04 · T-02/T-11/T-14 |
| FR-009, BR-013 | US-01/09/15, AC-09/15/18/20/21/25 | Credential and outcome replay, authorized customer context or scoped grant; S assisted recovery. | S01-01/S01-02/S01-04, S04-02 · T-07/T-13/T-14/T-15/T-19 |
| FR-010, NFR-003 | US-04/10/16, AC-07/08/10/11/22 | [Frontend](../design/FRONTEND_WORKFLOWS.md), scoped dashboard and safe reasons, deterministic policy output. | S01-03, S02-01/S02-03, S05-01/S05-02 · T-08/T-17/T-21 |
| FR-011, BR-015 | US-06/07/12/14, AC-12/16/19/23/26 | [Operations](../design/OPERATIONS_AND_RECOVERY.md), atomic audit and claims, S REMEDY/CORRECT, authorized EARLY/CONVERT. | S01-04, S03-01/S03-04, S04-03/S04-04 · T-05/T-06/T-12/T-20 |
| FR-012 | US-16, AC-08/22 | [Replay](../design/REPLAY_DESIGN.md), developer scenario runner, no live endpoint or private data. | S02-01, S05-01/S05-02 · T-21 |
| FR-013, BR-008 | US-09/12, AC-15/17/23 | Replacement options and M REPLACE/DECLINE, R LATE, same missed-visit exclusion. | S03-02/S03-03 · T-04/T-09 |
| FR-015, FR-016, BR-011 | US-06/13, AC-09/12/13/19/21/24 | S FINALIZE/UNSERVED/HOLD/OFFLINE_FACT/CLEAR_HOLD, controlled claims and assignments, repeat-safe system reconciliation. | S01-04, S03-04, S04-01/S04-02/S04-03/S04-04 · T-02/T-05/T-11/T-12/T-14/T-20 |
| NFR-001, NFR-002, NFR-007 | US-01/06/13/15, AC-03/04/09/18/21/25/27 | Shared command protocol and durable invariants, system reconciliation and restricted operator restore drill. | S00-01, S01-01/S01-04, S04-02/S04-03, S06-01 · T-03/T-07/T-12/T-13/T-14/T-20 |
| NFR-004, NFR-005, NFR-008, BR-007 | US-02/13/14/15/16, AC-05/20/21/25/26/27 | Synthetic data, authorized API, secure single-instance runtime, CI and operational evidence; release actor under separate approval. | S00-01/S00-02, S01-02, S04-03, S06-01/S06-02/S06-03 · T-16/T-17/T-19/T-20/T-22 |

## Delivery and finalization

See the [delivery baseline](DELIVERY_BASELINE.md) for the December 31, 2026 owner-confirmed deadline, the unchanged 148-hour implementation and release forecast, and the illustrative 112-hour full-calendar capacity. The historical 154-hour total included six review hours, and the Prompt 08 total of 150 included a two-hour planning allocation. The 135-hour target remains unvalidated. Exact cutoff time, timezone and actual remaining availability still need confirmation. The resulting delivery risk does not block documentation finalization.

- [x] Consolidate explicit approvals, reconcile affected documents, preserve stable IDs and P0.
- [x] Review linked requirement, authorization, lifecycle, API, backlog, and test paths. Screen documents without claiming application proof.
- [x] Owner accepted the Prompt 08 report and confirmed the December 31, 2026 submission date.
- [x] Obtain explicit authorization for Stage 2 finalization and publication. Task 08 evidence records the document checks; the execution report records actual Git results.
- [ ] Confirm available hours, cutoff time and timezone, and approve any revised calendar before Stage 3. Obtain separate Stage 3 authorization and refine S00/JDK/dependency compatibility, then start S01 and re-estimate with observed work and defects.

Real MySQL isolation/generated-key/ownership tests, credential cryptography and sessions, replay, deployment, backup restoration, benchmarks and release gates remain unexecuted. Mermaid was reviewed as source. Static link, identifier, role and command mapping checks complement human design review. A secret-pattern screen is not a security audit. Actual checks are in the [evidence record](../../evidence/02-plan/CODEX_USAGE.md).
