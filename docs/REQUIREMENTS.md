# Requirements

IDs are stable. P0 is mandatory for the demonstration. [MVP scope](MVP_SCOPE.md) tracks deferred capabilities. [Acceptance criteria](ACCEPTANCE_CRITERIA.md) define proposed checks. [Open questions](OPEN_QUESTIONS.md) identify details still awaiting decisions.

## Functional requirements

| ID | Priority | Requirement | Acceptance |
| --- | --- | --- | --- |
| FR-001 | P0 | Configure services and counter capabilities for one establishment using a generic engine. | Reproduce both approved capability sets without healthcare-specific scheduling logic. |
| FR-002 | P0 | Authenticate staff and supervisors and authorize protected actions by role. | AC-05, AC-12 |
| FR-003 | P0 | Accept same-day reservations within per-service, per-window capacity. Provide an opaque reference. | BR-001, BR-002, AC-14 |
| FR-004 | P0 | Let staff register walk-ins and verify arrivals, including customers without smartphones. | AC-10, AC-11, AC-14 |
| FR-005 | P0 | Cancel reservations and automatically expire unclaimed reservations. Release unused quota on cancellation. | AC-14 |
| FR-006 | P0 | Let authorized staff verify priority and dispatch by compatible counter, category, fairness, and deterministic FIFO within equivalent categories. | BR-003, BR-004, AC-01, AC-02, AC-05–AC-08 |
| FR-007 | P0 | Manage token lifecycle, including call, service start, completion, skip, and authorized requeue. | BR-005, AC-13 |
| FR-008 | P0 | Pause counters, display service unavailability, and allow controlled ticket recovery. | BR-006, AC-02, AC-13 |
| FR-009 | P0 | Provide a basic customer interface for booking and own-ticket status through an opaque reference. | Display relevant status and avoid exposing other ticket information. |
| FR-010 | P0 | Provide a staff dashboard for registration, queue operations, and dispatch explanations. | Staff can operate the end-to-end workflow and inspect a recorded dispatch reason. See AC-07. |
| FR-011 | P0 | Audit sensitive priority changes and manual corrections, including supervisor correction of incorrect check-in. | AC-05, AC-12, AC-13 |
| FR-012 | P0 | Replay identical synthetic workloads against QueueNexus and the specified FIFO baseline. | AC-08 and replay methodology |

## Non-functional requirements

| ID | Priority | Requirement | Acceptance |
| --- | --- | --- | --- |
| NFR-001 | P0 | Allocate tokens and record assignments safely under concurrent requests. Handle applicable retries idempotently. | AC-03, AC-04 and failure scenarios |
| NFR-002 | P0 | Preserve committed queue state across application restart. | AC-09 |
| NFR-003 | P0 | Make scheduling deterministic and explainable and minimize public data exposure. | AC-07, AC-08 and FR-009 |
| NFR-004 | P0 | Use synthetic data solely and protect sensitive workflow actions. | Inspect demo data, configuration, test inputs, and evidence against BR-007. Exercise AC-05 and AC-12. |
| NFR-005 | P0 | Provide automated tests, reproducible Docker-based deployment, and GitHub Actions quality checks. | Run automated checks and reproduce a demo deployment from a clean checkout using documented steps when available. |
| NFR-006 | P0 | Support low-friction assisted registration. | AC-10 and provisional AC-11 |

## Business rules

| ID | Priority | Rule | Acceptance or dependency |
| --- | --- | --- | --- |
| BR-001 | P0 | Same-day reservations default to a 30-minute arrival window, 10-minute early check-in, and 10-minute late grace. Early arrival can be recorded, and preference starts at window opening. Customers arriving in the window or grace earn preference. After grace they may register as ordinary walk-ins. | AC-14. Exact boundaries and early service eligibility are open. |
| BR-002 | P0 | Enforce quota per service and window, release unused capacity on cancellation, and expire unclaimed reservations. Reservation preference is conditional. Unchecked-in reservations are ineligible and cannot hold an available compatible counter while eligible customers wait. | AC-01, AC-14. Quota calculation is open. |
| BR-003 | P0 | Filter by eligibility and counter compatibility and availability. Rank verified priority, on-time reservation, then normal walk-in, subject to fairness. Use deterministic FIFO within equivalent categories. Authorized staff verify priority. | AC-02, AC-05, AC-07, AC-08. FIFO key and tie-breaks are open. |
| BR-004 | P0 | Both verified priority and reservation preference consume the same default allowance of two overtakes. Count a bypass only for an older, continuously eligible ordinary ticket that could use the available counter. Give it precedence at the next compatible opportunity after reaching the limit. | AC-06. Multi-counter fairness and counter availability semantics are open. Capacity limits preclude a guaranteed maximum wait. |
| BR-005 | P0 | Mark an unanswered call skipped after two minutes. Authorized staff may requeue the customer at the end of the applicable category if eligible. | AC-13. Timer and eligibility transition details are open. |
| BR-006 | P0 | Paused counters receive no new assignments. Recover tickets in a controlled manner after unexpected closure. Resolve in-service tickets explicitly. Show when no compatible counter is operational. Supervisors correct incorrect check-ins. | AC-02, AC-12, AC-13 |
| BR-007 | P0 | Use synthetic data exclusively. Exclude medical records, bank account information, real payments, employer-owned source or confidential data, and production credentials. Facility procedures handle medical emergencies outside the ordinary queue. | Demo and evidence review. The engine performs no automated clinical triage. |
