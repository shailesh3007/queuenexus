# Replay contract · P-08

**APPROVED. IMPLEMENTATION PENDING. VALIDATION PENDING.** Scripted, pure Java discrete-event replay uses the same deterministic scheduling engine as live dispatch, an explicit simulation clock, in-memory state and versioned JSON fixtures with stable identifiers. It requires no database, browser or wall-clock sleep. Interactive dashboards, randomized workload generation and statistical experiments are deferred. [Source approval](../../evidence/02-plan/CODEX_PROMPTS.md) · [Requirements](../REQUIREMENTS.md)

| Policy | Comparison behavior |
| --- | --- |
| FIFO | Ordinary ordering with approved sequence behavior and ordinary recovery re-entry. No priority, reservation or preferential recovery overtaking in this standard baseline. |
| STRICT_PRIORITY | Verified administrative priority, earned reservation preference, eligible preferential recovery, then ordinary. No ordinary bypass protection. Replay-only comparator. |
| ARRIVAL_AWARE_FAIR | Approved protected precedence, two-bypass protection by default, and recovery thresholds and shared gate. |

All share applicable presence, eligibility, compatibility, lifecycle and disruption rules and the [C-01/C-02 baseline](APPROVED_CONFLICT_RESOLUTIONS.md). Standard FIFO and strict priority use the same age definition for observing overtakes without inheriting advanced protection. Use the same fixed offered cohort, observation horizon, external arrivals, disruptions, predetermined duration inputs and response rules. Calls, starts, finishes, missed-call returns and outcomes can vary with policy. Use coordinated least-flexible-first dispatch with stable counter ID across policies. The heuristic carries no global optimality claim.

## Event order

For equal timestamps, process valid completions; operational disruptions, restoration and session boundaries; expiry and missed-call reconciliation; arrivals, returns, withdrawals and check-ins; eligibility and recovery recomputation; dispatch; then event and metric recording. Use stable within-phase ties. A cutoff remains exclusive and a counter closing at an instant receives no new assignment then. Generated same-time events and fixture schema are specified for review in the [replay design](../design/REPLAY_DESIGN.md).

| Scenario | Required synthetic case |
| --- | --- |
| S01 | Normal mixed workload |
| S02 | Reservation no-shows |
| S03 | Sustained priority pressure |
| S04 | Missed-turn recovery |
| S05 | Late reservation arrivals |
| S06 | Counter disruption |
| S07 | Sequence-based clinic |
| S08 | Session closing |

These scenario IDs are replay-local. The illustrative demo uses 100 visits (60 registration and 40 collection), two approved counters, 09:00–17:00 service, five and ten minutes respectively, 700 nominal service minutes and 960 nominal counter minutes. An illustrative observation horizon is 17:30. This is synthetic input, not operating evidence. Extended observation confers no service entitlement. Report incomplete work and separate any drain-to-completion experiment.

## Metrics and evidence

- **Waits:** physical arrival to first start, cumulative eligible wait before first start, call-to-start and observed unserved wait reported separately. Report mean, median, maximum, sample size and nearest-rank P90 (ascending rank `ceil(0.90 × n)`). Empty cohort results are N/A. Include longest outstanding wait.
- **Cohorts:** fixed offered visit, booking origin, service and preassigned priority. Record actual dispatch category and recovery episodes separately. Policy-dependent outcomes do not move visits between fixed cohorts.
- **Fairness:** observe qualifying overtakes independently for all policies. Report bypass distribution and maximum per episode, protection earned and dispatched, protection violations, ordinary P90 and unserved demand. Zero protection violations is an invariant to verify for advanced policy.
- **Throughput:** unique started and completed visits, completion rates for offered/admitted cohorts, completions per observation hour, arrived but unserved, started but unfinished, no-shows and aborted visits.
- **Utilization (ED-11):** primary effective utilization includes active, called, blocked and idle time in its denominator. Also report horizon utilization, operational unavailability and raw durations using identical half-open horizons and fixed disruption inputs. The [replay design](../design/REPLAY_DESIGN.md) defines precedence, weighted aggregation, zero-denominator behavior and idle compatible capacity. Implementation verification is pending.
- **Reservations and recovery:** report confirmed/claimed/expired bookings, very early service, reservation-origin waiting and preference dispatches, missed calls, verified returns, late recovery admissions, preferential/spare recovery, recovery waits and unresolved recovery. Separate unique visits from episodes.
- **Outputs:** versioned JSON fixtures and JSON metrics, CSV visits/dispatches/comparison, human-readable methodology and results, and a manifest with scenario/version, fixture SHA-256, Git SHA, policy, effective config, seed if applicable, observation horizon, metric schema version and Java version. Compare canonical events and metrics for identical inputs and engine version, excluding nondeterministic runtime fields. Include actual reasons and accounting effects.
- **Interpretation:** report unfavorable outcomes and trade-offs. Synthetic replay cannot establish clinical effectiveness, production scalability or real waiting-time improvement. No benchmark has been executed. [Acceptance criteria](../ACCEPTANCE_CRITERIA.md)
