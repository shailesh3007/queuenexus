# Delivery baseline · P-09

**APPROVED scope and sequence. Provisional dates and estimates. IMPLEMENTATION PENDING.** P0 scope is frozen until explicit owner approval changes it. P1/P2 work waits for mandatory release gates. Approved simplifications are one configured establishment, seeded generic configuration, synthetic diagnostic-centre demonstration, minimal functional same-origin UI and admin controls, anonymous customer access, polling, one application instance and authoritative MySQL database, scripted replay, in-app status, basic operational reports/audit views and documented maintenance. [Scope](../MVP_SCOPE.md) · [Feasibility](MVP_FEASIBILITY_REVIEW.md)

## Historical P-09 scope-to-slice estimate

The IDs below identify implementation slices, distinct from replay scenarios. Each slice includes applicable data/migrations, domain and services, API/UI, authorization, transactions, retries, audit, unit and integration tests, docs and traceability. Earlier slices establish safety for their workflows. Later slices exercise the same guarantees for expanded behavior.

| Slice | Primary delivery | Requirement ownership and cross-cutting coverage | Estimated hours |
| --- | --- | --- | --- |
| S00 | Engineering foundation, module boundaries, MySQL, Flyway, security, configuration, Docker, starter CI, health and test setup | FR-001, FR-002, FR-017, NFR-004, NFR-005, NFR-007, NFR-008, BR-007, BR-014 | 8 |
| S01 | First usable window visit from booking/quota and credentials through physical check-in, Call Next, service and status | FR-003, FR-004, FR-005, FR-007, FR-009, FR-010, FR-011, NFR-001, NFR-002, NFR-006, BR-001, BR-002, BR-010, BR-012, BR-013, BR-015 | 15 |
| S02 | Compatibility, priority, preference, protected precedence, explanation and coordinated dispatch | FR-006, NFR-003, BR-003, BR-004, BR-010 | 15 |
| S03 | Sequence, early service/conversion, missed and late recovery, replacement, cancellation and quota release | FR-003, FR-005, FR-007, FR-013, FR-014, BR-001, BR-002, BR-005, BR-008, BR-009, BR-011, BR-012, BR-015 | 15 |
| S04 | Disruption/interruption, correction, finalization, manual outage, reconciliation, restart, security verification and restore | FR-008, FR-011, FR-015, FR-016, FR-017, NFR-001, NFR-002, NFR-007, NFR-008, BR-006, BR-011, BR-013, BR-014 | 15 |
| S05 | Deterministic replay using the shared engine, three comparators, eight scenarios, metrics and repeatability evidence. Start incrementally alongside S02. | FR-012, NFR-003, BR-003, BR-004, BR-009 | 10 |
| S06 | Integrated verification, HTTPS deployment, documentation, actual results, verified tag, demo and submission evidence | NFR-004, NFR-005, NFR-007, NFR-008 and release review of all P0 requirements | 14 |

Remaining detailed design is estimated at eight hours, for **100 illustrative hours total**. Example availability is 17 weekdays × 2 hours plus 7 weekend days × 5 hours, or 69 hours gross. At 20% contingency, 55.2 productive hours leaves an illustrative **44.8-hour shortfall**. Actual availability, official deadline and submission requirements are unverified. Re-estimate after detailed design and S01.

## Historical provisional December 2026 schedule

| Dates | Target |
| --- | --- |
| Dec 4–6 | Complete planning and review design feasibility |
| Dec 7–8 | Engineering foundation |
| Dec 9–11 | First working journey |
| Dec 12–14 | Scheduling and fairness |
| Dec 15–17 | Booking/recovery and core functionality |
| Dec 18–19 | Operational exceptions |
| Dec 20–22 | Replay, focused testing and release candidate |
| Dec 23 | Review and remediation |
| Dec 24–25 | Documentation |
| Dec 26–27 | Deployment and readiness |
| Dec 28 | Automation evidence and final verification |
| Dec 29–31 | Contingency/submission buffer |

Checkpoints Dec 6, 11, 17, 22 and 27 record completed requirements, actual and remaining effort, defects/blockers, revised forecast and decisions needed. If behind, stop P1/P2 work, reduce decorative polish, consolidate interfaces, cut optional tooling and nonessential reporting, then request explicit approval for any P0 change. Preserve transactional, authorization, fairness, lifecycle and audit correctness and describe incomplete behavior honestly.

## Workflow, completion and release gates

Use focused Codex tasks with human review after planning, then implement, test, review, document and commit. Prefer lightweight feature branches, meaningful commits and verified main. Keep secrets and IDE configuration outside commits.

A slice is done after approved behavior, lifecycle, authorization, validation/error handling, transaction review, applicable concurrency and idempotency, audit, regression coverage and minimal UI are verified. Update docs and traceability, review and commit under authorization.

Release requires invariant, scheduling, concurrency, security, idempotency, rollback, restart and replay checks, verified backup restoration, zero open critical defects, and passing CI. Measure and report coverage, targeting 80% line coverage for the core scheduling domain. Coverage accompanies invariant verification.

Final delivery targets a secure public demo, public GitHub repository, meaningful history, AGENTS.md, a verified tag, reproducible Docker setup, actual benchmark results, setup/architecture/API docs, operational guides and limitations, authentic evidence for all eight stages and verified submission requirements. The 8–10 minute demo duration is illustrative.

## Historical Task 05 re-estimate

The calendar and original estimates above are historical provisional targets. The [implementation backlog](IMPLEMENTATION_BACKLOG.md) re-estimates 148 implementation/release hours plus six further design review hours. At the illustrative 55.2 productive hours, the remaining gap is 98.8 hours. These were the prior assumptions. The current forecast below records the owner-declared effort capacity and completed engineering review. P0 stays frozen.

## Historical Task 07 forecast and relative schedule

The owner declares 25 working days and 12 weekend days of availability at five gross hours per day. This is 185 gross hours and, at 80% assumed efficiency, **148 productive hours** across 37 effort days, or four productive hours per day. The owner reports doing substantial challenge work during office hours. This is declared availability and carries no independent finding of employer permission or future productivity. Keep employer code, proprietary data and confidential information separate.

The 154-hour Task 05 plan is historical. Its six engineering review hours are no longer future work. Task 07 document reconciliation has been done in this task. Allow two hours for remaining owner documentation review, finalization and evidence checks. Retain the 148-hour S00–S06 estimate pending actual effort data. Remaining **150 hours** means a **two-hour effort gap and no contingency** against declared capacity. The 135-hour optimization target would leave 13 hours of contingency but requires 15 hours of demonstrated savings against this forecast. Reusing application services, fixtures and policy, building replay incrementally, keeping the UI minimal, and avoiding optional tooling are plausible ways to reduce duplication. They are already partly reflected in Task 05 design and do not justify automatically subtracting 15 hours. Preserve required coverage and release gates. Re-estimate after S01 using actual effort, defects and remaining throughput.

| Relative productive hours | Development days at four productive hours/day | Checkpoint |
| --- | --- | --- |
| 0–2 | 1 | Documentation review and separately authorized finalization |
| 2–14 | 1–4 | S00 foundation and technical verification plan |
| 14–44 | 4–11 | S01 first verified booking-to-service journey and re-estimate |
| 44–66 | 12–17 | S02 fairness, compatibility, coordinated dispatch |
| 66–92 | 17–23 | S03 booking and recovery variants |
| 92–117 | 24–30 | S04 reliability, security, reconciliation and restore |
| 117–131 | 30–33 | S05 complete replay scenarios and evidence; start runner work alongside S02 |
| 131–150 | 33–38 | S06 integrated verification, release and evidence, subject to deadline and authorization |

A day can contain adjacent slices. This is an effort sequence, not a calendar commitment. Dec 4 through Dec 31, 2026 inclusive has at most 28 calendar days, or **112 illustrative productive hours** at four per day. This is **38 hours below** the forecast and 23 hours below the 135-hour target. It ignores elapsed and unavailable days. Thirty-seven consecutive dates beginning Dec 4 end Jan 9, 2027 inclusive. Actual calendar availability can be shorter or spread over more time. Official deadline and submission rules require owner verification. Recompute after confirmation. Preserve the historical December schedule above. Continue the approved contingency order if the gap persists, and seek explicit owner approval for any scope or schedule change.

## Task 08 · Confirmed submission calendar

**Submission date · December 31, 2026, confirmed by the owner.** Exact cutoff time and timezone have not been independently verified. The owner-supplied form requires a public GitHub repository containing source code, commit history, AGENTS.md and tests, a Codex evidence pack covering stages, capabilities and models used, and a live URL or runnable release with clear setup instructions. These are submission requirements, separate from QueueNexus engineering release gates.

The historical 37 effort days (25 working days and 12 weekend days) at five gross hours/day and 80% productivity gave 185 gross and 148 productive hours. Starting Dec 4, that spans through Jan 9, 2027 and cannot be treated as capacity before submission. Dec 4–31 inclusive is 28 calendar days, 20 weekdays and eight weekend days. At the old daily assumptions that gives **140 gross / 112 productive hours** for the entire window. The execution date is Dec 4. The full-window comparison includes today and does not assume its elapsed time or any subsequent day is available.

Prompt 08 forecast 150 hours including two for planning finalization, a 38-hour gap against the illustrative window. Planning finalization is complete for the delivery forecast. The **remaining S00–S06 forecast is 148 hours**, a 36-hour gap against the same full window and not a measurement of post-finalization capacity. Historically 154 hours included six hours of completed human review. Neither review nor finalization allocations are measured durations. The unvalidated 135-hour optimization target is still 23 hours above the illustrative window. No estimates or P0 release gates were reduced.

| Gross hours/day | Full 28-day productive hours at 80% |
| ---: | ---: |
| 5 | 112 |
| 6 | 134.4 |
| 7 | 156.8 |
| 7.5 | 168 |
| 8 | 179.2 |

These are sensitivity scenarios. Increased hours and an accelerated calendar are not approved or assumed. December 30 is a proposed internal submission target only. Reserve December 31 as an emergency buffer only if the owner approves the calendar and actual time permits. Confirm actual remaining daily availability and exact cutoff, then recalculate. Retain small changes, shared services, incremental replay, reusable fixtures, minimal UI and the S01 re-estimation checkpoint. Do not assume productivity gains or permission for office-time work. Keep employer code and proprietary data separate. Documentation can be finalized while implementation remains unauthorized and delivery, release and submission readiness are unverified.

## Prompt 10 · Owner-approved accelerated calendar

Stage 3 Build is authorized and in progress for S00. The owner approved 20 weekdays × seven gross hours and eight weekend days × six gross hours: **188 gross hours, 150.4 productive hours at 80%**. Against the **148-hour** forecast the nominal contingency is **2.4 hours**. The unvalidated **135-hour** target would yield **15.4 hours**. Historical scenarios above are retained for context. Usable future capacity must exclude elapsed and unavailable time. This does not establish employer permission or measured productivity.

Owner-approved targets are S00 Dec 6, S01 Dec 12, S02 Dec 16, S03 Dec 21, S04 Dec 25, S05 Dec 28 and S06 Dec 31, 2026. December 31 remains the owner-confirmed submission date with exact cutoff unverified. December 30 is aspirational. No dates are guarantees. **Re-estimate after S01** from observed implementation, tests and remaining work. S00 keeps its 12-hour allocation, not a measured duration.
