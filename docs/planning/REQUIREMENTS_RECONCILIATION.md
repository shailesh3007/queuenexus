# Requirements reconciliation

Use the [current requirements](../REQUIREMENTS.md) and [approved decisions](APPROVED_ARCHITECTURE_DECISIONS.md) for new design. The [Stage 1 log](../../evidence/01-understand/DECISION_LOG.md) preserves earlier intent. Stable IDs retain their subject. Expanded acceptance tests are proposals for verifying approved behavior and have no recorded results.

| Decision | Requirements | Acceptance checks | Superseded or extended Stage 1 wording |
| --- | --- | --- | --- |
| D-01 | FR-003/004/005/013, BR-001/002/008 | AC-01/14/15 | Same-day-only booking is superseded by the seven-day horizon. Early check-in is ordinary-eligible. Expiry supports explicit customer or on-site recovery without restoring original preference. |
| D-02 | FR-001/003/005/007/014, BR-002/005 | AC-03/13/14/16/17 | Single window-based flow is expanded to sequence and window modes. Generic skipped-ticket requeue is extended by one preferential recovery. |
| D-03 | FR-006/012, NFR-003, BR-003/004/009 | AC-06/07/08/17/22 | Three-category precedence is superseded by six ranks. The shared two-bypass allowance now has explicit ticket-level history and protected precedence. Strict priority is a third replay comparator. |
| D-04 | FR-006/008/010, NFR-001, BR-006/010 | AC-02/04/06/17/18 | Staff-triggered assignment and shared consistency boundary are now explicit. Recovery progress and gate are per service. |
| D-05 | FR-002/007/008/011/015, BR-005/006/011 | AC-05/12/13/19 | The broad ticket lifecycle is split into reservation, ticket, assignment and counter concerns. Supervision, recovery and finalization are explicit. |
| D-06 | FR-009/016, NFR-001/002/004/005/007, BR-012/013 | AC-03/09/10/18/20/21 | Opaque tracking now has independent authority, expiry and revocation. Repeat-safe outcomes, scheduled reconciliation, backup restoration and outage procedures become explicit. |

## Task 02 historical design-sensitive findings

These findings predate Task 03 approval. The Task 04 mapping below and [current register](REMAINING_DECISIONS.md) record their disposition.

| Finding | Severity | Decision still needed |
| --- | --- | --- |
| F-01 · Sequence sessions | BLOCKER | Define admission versus service closure timestamps, sequence expiry, late admission, and how future dates or multiple sessions affect admission. |
| F-02 · Preallocated number | BLOCKER | Specify the ownership and business date of a sequence number before ticket creation, including a later session, midnight, and a corrected claim. A preallocated number cannot make a customer eligible. |
| F-03 · Ordering and category change | BLOCKER | Clarify how original sequence FIFO applies within and across ranks, how mixed booking modes are configured, and what ordering key defines older across categories. Preserve earned protection on activation. Decide the fate of a partial tally and how to order otherwise tied protected tickets. |
| F-04 · Overlap and recovery | BLOCKER | Preserve per-service progress across overlapping counters while accounting for ordinary bypass across compatible counters. Specify eligibility when a compatible counter is paused, a gated recovery becomes spare-capacity work, or protected ordinary entitlement survives a category change. Define gate reset and progress use for each event. |
| F-05 · Recovery under pressure | IMPORTANT | Define queued recovery expiry and what staff show under sustained preferred demand. The 60-minute admission deadline does not itself define an already-admitted ticket's lifetime. Keep policy limits and report outstanding cases. |
| F-06 · Early quota release | BLOCKER | Define the precise claim/release point and disposition after failed assignment, failed physical service or correction, especially if another booking has consumed the released quota. The approved once-only release and no-reuse rules must hold. |
| F-07 · Replacement and cancellation | BLOCKER | Define atomic quota and chain exclusivity across reschedule versus on-site admission. Clarify whether another replacement is allowed after a declined or cancelled replacement, how limits count, and how a cancellation after cutoff changes historical accounting without reopening saleable quota. |
| F-08 · Claim correction | BLOCKER | A correction may restore valid entitlement, while ordinary successful claims are unique. Specify audited remedies, live-ticket handling and quota revalidation without silently reopening a terminal state. |
| F-09 · Erroneous dispatch | BLOCKER | Preserve committed history and physical service outcomes. Decide whether and when a compensating event restores fairness/recovery entitlement and how replay interprets the event. |
| F-10 · Occupancy and interruption | BLOCKER | Define when interrupted assignments cease occupying the counter, when another ticket may start, and the allowed supervisor outcomes. A planned pause keeps work in progress and an outage restart never automatically reassigns it. |
| F-11 · Missed call during outage | IMPORTANT | Deadline remains authoritative and start must be rejected at or after it. Define reconciliation order among miss, counter closure, and staff-observed offline service. |
| F-12 · Arrival versus presence | IMPORTANT | Verification establishes arrival at a moment in time. Define if and how staff mark customers temporarily absent before a call and how they re-enter eligibility. |
| F-13 · Locking and isolation | BLOCKER | Define a single lock acquisition order for booking, dispatch, lifecycle, correction and scheduled work. Evaluate isolation and post-lock rereads against stale snapshots, races and supported retry behavior. |
| F-14 · Repeat-safe requests | BLOCKER | Specify canonical request fields and actor context for fingerprints, authorization on retrieval and safe results for operations that originally delivered a secret. Define outcomes before and after retention expires. |
| F-15 · Private credential handling | IMPORTANT | Decide delivery and replacement, hash handling, revocation semantics, terminal expiry clock, and how secrets avoid logs and browser leakage. Separate view and action authority. |
| F-16 · Outage reconciliation | IMPORTANT | Define what staff record manually, which facts supervisors may reconcile, and when a record must stay outside the live queue. Keep automated offline synchronization deferred. |
| F-17 · Delivery feasibility | BLOCKER | Expanded P0 is high risk for one month. Approve a thin presentation and delivery sequence or explicitly revisit scope if a milestone slips. [Feasibility review](MVP_FEASIBILITY_REVIEW.md) |
| F-18 · Advanced automation | DEFERRED | Evaluate dynamic estimates, advanced resource matching, external outbox and offline synchronization outside the P0 path. |

## Task 04 · Approved P decisions and traceability

The Task 02 findings above are historical. The [current register](REMAINING_DECISIONS.md) owns remaining clarifications and detailed-design validation. Each P decision is approved, and the checks are proposed with validation pending. Use the [delivery baseline](DELIVERY_BASELINE.md) for the complete P0 slice map.

| Decision | Requirements and business rules | Stories and acceptance | Slices and risks | Design dependency |
| --- | --- | --- | --- | --- |
| P-01 | FR-001/003/005/014/015, BR-001/002/012/015 | US-01/03/08/11/12, AC-03/14/16/19 | S00/S01/S03/S04, R-03/13/16 | Session boundaries and shared quota, C-01 |
| P-02 | FR-006/007/012, NFR-003, BR-003/004/005/009/010 | US-04/05/07, AC-06/07/17/22 | S02/S03/S05, R-05/17 | Ordering, progress, protection, C-02 |
| P-03 | FR-003/005/011/013/015, BR-002/008/011/015 | US-03/06/09/11/12, AC-14/15/16/19/23 | S01/S03/S04, R-04/13 | Claim history, uniqueness and compensation |
| P-04 | FR-007/008/011/015/016, BR-005/006/011/013 | US-05/06/08/13, AC-04/13/19/21/24 | S03/S04, R-06/15 | Occupancy, outage hold and deadline transitions |
| P-05 | FR-003/009/016, NFR-001/002/004/007/008, BR-010/012/013 | US-01/09/11/15, AC-03/18/20/21/25 | S00/S01/S04, R-03/04/07/14 | Lock order, isolation, result retrieval and keys |
| P-06 | FR-001/002/011/015/017, BR-011/014 | US-06/07/08/10/14, AC-05/12/19/26 | S00/S04, R-07/18 | Role revocation and retention dependencies |
| P-07 | FR-002/009/010/017, NFR-004/005/007/008, BR-012/014 | US-02/10/14/15, AC-18/20/25/26/27 | S00/S01/S04/S06, R-07/14/18 | Versions, browser/session contracts, repository ownership and deployment |
| P-08 | FR-012, NFR-003, BR-003/004/009 | US-16, AC-08/17/22 | S02/S05, R-05/17 | Event phases and utilization arithmetic |
| P-09 | NFR-005/007/008, all P0 requirements | US-01 through US-16, AC-27 | S00–S06, R-09/12/19 | Time budget, verification and owner checkpoints |

### Sensitive intersections reviewed

| Intersection | Approved reconciliation or pending detail |
| --- | --- |
| 1 · Display allocation / remedial claim | Preserve the booked-date number and link for the same customer. Retain the invalid claim and enforce one live valid ticket and at most one remedial claim. Representation remains design work. |
| 2 · Expiry / late recovery | Original remains expired. Recovery is separate, consumes its own allowance and cannot coexist with active replacement. It never restores original preference. |
| 3 · Session admission / grace | Generic admission cutoff cannot invalidate grace. Finalization with an existing conflicting confirmation needs C-01. |
| 4 · Early release / failed service | Release once in the committed early assignment. If service later fails, recover the same valid ticket and never restore released quota. Rollback has no effects. |
| 5 · Earned preference / ordinary protection | Protected entitlement survives activation and selection under protection counts as ordinary for recovery. |
| 6 · Partial tally / category change | Archive partial unprotected tally at preference activation. No ordinary accrual while preferred. A cross-category age comparator still needs C-02. |
| 7 · Recovery / disruption | Freeze earned counters and fairness only when no compatible operational counter remains. Busy alone does not freeze. |
| 8 · Spare recovery / gate | A spare-capacity selection consumes the allowance, resets its progress and closes the gate. Preserve the other category when demand remains. |
| 9 · Counter availability / interruption | An OPEN counter can remain held by unresolved interrupted occupancy. Restoration and resolution are separate. |
| 10 · Timeout / disruption | Keep the authoritative deadline and serialize transitions. Route known disruption through disruption handling, not a missed customer turn. Specify event-race resolution. |
| 11 · Offline / authoritative events | Record observation and recording times separately. No backdating or automatic replay into authoritative progress. |
| 12 · Retry / delivery expiry | Preserve the authorized committed outcome after encrypted delivery expires. Replacement is separate, authorized and audited. |
| 13 · Revocation / prior replay | Current access is checked before returning any protected outcome. Durable prior effects remain intact. |
| 14 · JPA / JDBC | One datasource and coordinated ownership are approved. Specify flush, stale state and lock handling in design. |
| 15 · Audit / terminal cleanup | Audit can outlast terminal history. Design cleanup and audit references to preserve required evidence and unresolved incidents. |
| 16 · Fixed cohorts / policy effects | Fix offered cohort and exogenous inputs. Keep calls and responses policy-dependent and report actual dispatch category separately. |
| 17 · Utilization / pause and interruption | Keep service completed during pause. Split active, idle, called, held and unavailable time. Define exact blocked-time denominator in detailed design. |
| 18 · P0 / capacity | Scope remains frozen. The illustrative forecast shows a 44.8-hour shortfall and needs re-estimation. |
| 19 · Live / replay FIFO | Live FIFO keeps recovery re-entry without preferred overtaking. Standard replay FIFO explicitly disables preferential recovery. |
| 20 · Shared engine / strict comparator | Reuse policy evaluation and accounting. STRICT_PRIORITY is a replay configuration and not a live selectable mode. |

## Task 05 · Approved C-01 and C-02

The Task 04 questions above are historical. Both have owner-approved resolutions in [Official Codex Prompt 07](../../evidence/02-plan/CODEX_PROMPTS.md). [Current approved rules](APPROVED_CONFLICT_RESOLUTIONS.md)

| Decision | Requirements and stories | Acceptance and design | Effect |
| --- | --- | --- | --- |
| C-01 | FR-001/003/004/008/015/016, BR-001/002/006/011/013, US-01/03/06/08/13 | AC-09/14/16/19/21/24, T-01/T-02/T-14 | Prevent incompatible inventory and preserve original grace during coordinated closing. Finalization waits for explicit resolution. |
| C-02 | FR-006/007/012, NFR-003, BR-003/004/005/009/010, US-04/05/07/16 | AC-06/07/08/09/17/18/22/23/24, T-08/T-09/T-21 | Compare valid eligibility episode ages, maintain independent rank and display order, and apply committed multi-counter effects consistently. |

[Cross-design verification review](../design/ENGINEERING_DECISIONS.md) · [Backlog](IMPLEMENTATION_BACKLOG.md)

## Task 07 engineering verification

The owner approved [ED-01–ED-15](../design/ENGINEERING_DECISIONS.md). The [final verification report](FINAL_DESIGN_VERIFICATION.md) links all 40 P0 IDs to journeys, design/authority paths, tests, the backlog and release verification. No stable product identifiers or P0 scope changed. The ED-14 independent demand-period reset, ED-11 utilization formula, ED-06 lock groups, ED-09 secure delivery and ED-13 API contracts supersede conflicting prior design wording. Technical validation remains unexecuted.
