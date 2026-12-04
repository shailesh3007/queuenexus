# Implementation backlog · S00–S06

**Engineering baseline approved. Implementation tasks and effort estimates remain planning inputs.** Keep P0 frozen under [P-09](DELIVERY_BASELINE.md). The [design index](../design/README.md) defines commands, schema, interfaces and verification. Every row includes scoped design review, implementation after authorization, focused tests (IDs in [test strategy](../design/TEST_STRATEGY.md)), review, evidence/docs, and authorized commit. For commands, completion includes backend authority, transactional and retry behavior, required audit and regression verification. Hours are indicative engineering effort and exclude waiting for reviews or external services.

| Task | Objective and implementation scope · modules | Requirements · acceptance | Dependencies | Completion evidence and workflow focus | Hours · risk |
| --- | --- | --- | --- | --- | --- |
| S00-01 | Establish Java/Maven/Flyway, config seed, reproducible MySQL, health and real-DB CI harness · config/reliability | FR-001, NFR-005/007/008, BR-007 · AC-21/25/27 | Approved design and versions | Run clean bootstrap, DTO configuration, dependency review and T-20/T-22 infrastructure prerequisites. | 6 · M |
| S00-02 | Staff sessions, CSRF, scoped role/counter foundation and minimal admin baseline · identity/web | FR-002/017, NFR-004/008, BR-014 · AC-05/26 | S00-01 | Verify role defaults and auth gates early, T-16/T-17/T-19 foundation. | 6 · H |
| S01-01 | Coordination, window inventory, quota ledger, booking/cancel/expiry and operation store · booking/reliability | FR-003/005/014, NFR-001/002, BR-001/002/010/013 · AC-14/16/18/25 | S00-01 | Implement atomic booking and retries, prove T-01/T-03/T-07/T-13. | 9 · H |
| S01-02 | Anonymous context, scoped status and encrypted receipt/management recovery · identity/web | FR-009, NFR-004, BR-012/013 · AC-20/25/26 | S00-02, S01-01 | Complete usable booking UI; verify T-15/T-18/T-19. | 8 · H |
| S01-03 | Assisted arrival/walk-in, display sequence and one usable FIFO journey Call Next/start/complete · queue/booking/web | FR-004/006/007/010, NFR-006, BR-003/010/011/012 · AC-01/03/04/10/11/13 | S00-02, S01-01 | End-to-end customer journey and phone-free path; T-05/T-07/T-10/T-17/T-22. | 8 · H |
| S01-04 | Required audit, lost response and restart of first journey · reliability/identity/queue | FR-011/016, NFR-001/002, BR-013/014 · AC-09/12/18 | S01-02, S01-03 | Verify actual rollback, retry and restart behavior, T-07/T-12/T-14/T-15. Review at first-journey checkpoint. | 5 · H |
| S02-01 | Canonical policy, service heads, category and common age order, protected ranking · policy/queue | FR-006/012, NFR-003, BR-003/004 · AC-06/07/08 | S01-03 | Deterministic input and comparator fixtures, T-08/T-21. Replay skeleton can begin. | 9 · H |
| S02-02 | Atomic bypass history, priority, compensation hooks and projected coordinated dispatch · queue/reliability | FR-006/011, NFR-001, BR-004/010 · AC-04/06/12/18/19 | S02-01, S01-04 | Prove recipient selection and newly protected multi-counter order, T-07/T-08/T-12. | 8 · H |
| S02-03 | Dispatch explanations, staff reason visibility and expiry of ordinary/preferred episodes · queue/web | FR-010, NFR-003/004, BR-003/004 · AC-06/07/26 | S02-01, S00-02 | Verify deterministic reasons, safe customer output and category transitions, T-08/T-17/T-19. | 5 · M |
| S03-01 | Sequence booking, staffed shared validation, early/spare service and conversion · booking/queue | FR-003/005/014, BR-001/002/012/015 · AC-03/14/16/23 | S01-01, S02-01 | Verify calendar, immutable terms and once-only release, T-01/T-05/T-06. | 7 · H |
| S03-02 | Missed turns, voluntary absence/return and recovery counters/gate · queue/policy | FR-007, BR-005/009 · AC-13/17/24 | S02-02 | Finish two kinds of progress accounting and spare behavior, T-09/T-10. | 7 · H |
| S03-03 | Replacement, missed-visit exclusivity, late admission and decline · booking/queue/web | FR-009/013, BR-008/015 · AC-15/17/23 | S03-01, S03-02, S01-02 | Verify race and secure replacement workflow, T-04/T-09. | 7 · H |
| S03-04 | Remedial claim and versioned correction/entitlement · booking/queue/reliability | FR-011/015, BR-004/011/015 · AC-12/19/23 | S03-01, S02-02 | Verify error facts, history and required audit, T-05/T-09/T-12. | 5 · H |
| S04-01 | Pause/closure, held interruption, service recovery and staffed suspension · config/queue/booking | FR-008/015, BR-006/011 · AC-02/04/13/19/24 | S02-02, S03-02 | Close versus dispatch and authorized resume/abort/requeue, T-11/T-14. | 7 · H |
| S04-02 | Controlled closing, authoritative reconciliation, outage hold and finalization · booking/reliability | FR-015/016, NFR-002, BR-001/006/011/013 · AC-09/14/19/21/24 | S04-01, S03-03 | Prove grace/expiry/finalization and manual reconciliation, T-02/T-14. | 7 · H |
| S04-03 | Retention, actual backup/restore drill and controlled revocations · reliability/identity | FR-016/017, NFR-007/008, BR-013/014 · AC-21/25/26 | S04-02, S03-04 | Verify retained history, current permissions and restored operational invariants, T-15/T-16/T-20. | 6 · H |
| S04-04 | Supervisor exceptions and basic admin/audit screens · web/reliability/identity | FR-010/011/015/017, BR-014 · AC-12/19/26 | S00-02, S03-04, S04-02 | Verify role-scoped paths and rollback with a minimal UI, T-12/T-17. | 5 · M |
| S05-01 | Discrete-event kernel, canonical JSON fixtures and policy adapters · replay/policy | FR-012, NFR-003, BR-003/004/009 · AC-08/17/22 | S02-01; final scenarios need S03-03 and S04-02 | Deterministic normalized events, eight scenarios, T-21. Start skeleton independently of UI work. | 7 · M |
| S05-02 | Replay metrics, outputs and reproducibility manifest · replay | FR-012, NFR-003 · AC-08/22 | S05-01 | Verify fixed cohorts, incomplete outcomes, exact interval formulas and comparison artifacts, T-21. | 7 · M |
| S06-01 | Secure single-instance public demo and operational guides · web/reliability | NFR-004/005/007/008, BR-007 · AC-21/26/27 | S04-03, S04-04, hosting approval | Confirm HTTPS, private DB, secrets, readiness, restore and operator controls, T-19/T-20/T-22. | 6 · H |
| S06-02 | Integrated acceptance and release evidence · all | NFR-005/008, all P0 · AC-01–AC-27 | S06-01, S05-02 | Run release gates, report actual coverage and replay results, remedy critical defects, T-22. | 7 · H |
| S06-03 | Demo, competition evidence, submissions and verified tag · docs/release | NFR-005/008 · AC-27 | S06-02, official requirements verified | Record eight-stage evidence and verified demo submission artifacts after authorization. | 6 · M |

## Engineering estimate and critical path

| Slice | Revised hours |
| --- | ---: |
| S00 | 12 |
| S01 | 30 |
| S02 | 22 |
| S03 | 26 |
| S04 | 25 |
| S05 | 14 |
| S06 | 19 |
| **Implementation and release** | **148** |

The historical Task 05 estimate was **154 hours**, including six hours of human review. Prompt 08 forecast **150 hours**, including two hours allocated to finalization. Both planning activities are complete. Those allocations were estimates, not measured elapsed time. The **148-hour implementation and release forecast** is unchanged. Against the illustrative December 4–31 full-window capacity of 112 hours, it has a **36-hour gap** before accounting for elapsed or unavailable time. Re-estimate after S01 using observed effort, defects, verification and remaining work. [Relative schedule and calendar sensitivity](DELIVERY_BASELINE.md)

Critical path is design approval → S00 foundation → S01 usable verified booking journey → S02 safe scheduling → S03 recovery and S04 reliability/finalization → integrated S06. S05 kernel can start after comparator work but verified comparison needs full recovery scenarios. Independent review includes fixture authoring, admin presentation and deployment planning once dependency interfaces stabilize. Keep resequencing within [P-09 contingency](DELIVERY_BASELINE.md): defer P1/P2, reduce decoration, consolidate staff screens and trim optional tooling. If the example capacity holds, seek approval for more time or a specific reduced P0 scope. No scope reduction is included here.

## S00 implementation tracking

- **S00-01** · FR-001, NFR-005/007/008, BR-007 → AC-21/25/27. Java/Maven, V1 schema, synthetic topology, health, Compose and CI harness. Local foundational verification draws from T-05/T-12 and T-20/T-22 prerequisites. Container/CI and later restoration are separate gates.
- **S00-02** · FR-002/017, NFR-004/008, BR-014 → AC-05/26. Authenticated staff, role/counter scope, CSRF, current-account enforcement and read-only admin foundation. T-16/T-17/T-19 security foundations apply. Provisioning through local/demo bootstrap is distinct from the S04 administrator workflows and audit views.

The S00 code is on the feature branch for review. See [observed S00 verification](../../evidence/03-build/STAGE_SUMMARY.md). Record container and CI verification separately. Full booking/claim races, operational assignment uniqueness, customer secret delivery, recovery, dispatch and release verification stay in their approved later slices. No subsequent slice is authorized by the S00 implementation. [Accelerated delivery baseline](DELIVERY_BASELINE.md)
