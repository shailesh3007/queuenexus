# Approved decisions D-01–D-06

These owner-approved constraints govern planning. [C-01/C-02](APPROVED_CONFLICT_RESOLUTIONS.md) refine closing and cross-category age. Detailed architecture, transition refinements and pending proposals are tracked separately. [Approval prompt](../../evidence/02-plan/CODEX_PROMPTS.md) · [Remaining decisions](REMAINING_DECISIONS.md)

## D-01 · Reservation time, arrival, and missed visits

- Evaluate half-open business deadlines using authoritative server time and a configurable establishment timezone, Asia/Kolkata in the demo. Use consistent timestamp storage. For start S and end E, the default window is [S, E), ordinary early check-in is [S−10 min, S), and late grace is [E, E+10 min). Unclaimed reservations expire at the grace cutoff even if reconciliation runs later.
- Staff verify physical arrival before live admission. Early checked-in customers are ordinary until S. Arrivals verified during the window or grace earn reservation preference. Earned reservation preference persists during the same eligible episode. Absent bookings never hold compatible capacity. Very early arrivals can receive opportunistic service only on a compatible counter when no existing eligible customer is displaced. After a successful early claim the original cannot be reused. Successful service fulfills it. Unused future quota is released once under D-02, and failed early assignments require controlled recovery.
- After expiry, original preference is lost. Show in-app missed-appointment status and offer same-day rescheduling, another available day, or decline. Default horizon is seven days and a chain permits at most two reschedules. Viewing windows uses no quota. Confirm replacements atomically against capacity, retain original/replacement links, and allow only one confirmed replacement or active on-site recovery ticket for the missed visit. No response leaves the original expired. No automatic rebooking.
- Staff may admit one on-site late-recovery opportunity per expired reservation, with a default admission limit of 60 minutes after expiry and an interval of five ordinary dispatches. Apply compatibility, operating hours, fairness, and higher-ranked demand. Spare capacity can serve recovery when higher-ranked eligible demand is absent.
- P0 notification is in-app status and rescheduling uses configured availability. External SMS, email, WhatsApp and reliable push are deferred. Dynamic arrival recommendations are P1. Facility emergency procedures remain outside queue scheduling and the engine performs no clinical triage.

## D-02 · Booking modes, quota, and missed turns

- Sequence and time-window modes use a common lifecycle and scheduling engine. Sequence mode supports sequential tokens and daily or session quotas. Window mode has quotas by establishment, service, business date and window. Preserve the generic demo configuration in the [product vision](../PRODUCT_VISION.md).
- Configure conservative quotas, estimated service durations and shared-capacity validation. Default planning allocations are 60% reservation, 30% walk-in, and 10% buffer. Capacity remains available to eligible compatible demand across these planning allocations. Validate overlapping capabilities and avoid double-counting a counter. P0 needs no live forecast.
- Window booking closes by default ten minutes before start, and new bookings are disallowed once the window starts. Validate and consume quota atomically. Cancellation of an unclaimed booking releases unused quota at most once, reusable only while booking is open. Normal claims retain quota. Expired quota does not carry over, including across business dates. A very early opportunistic claim releases unused future quota once, subject to controlled recovery. Full reservation quota cannot block walk-in admission.
- Counter disruption suspends affected new bookings, preserves existing reservations and exposes disruption. No automatic cancellation or rescheduling. Record actual service start and completion timestamps.
- At a missed turn, wait for the two-minute call deadline, then require staff confirmation of return. Keep the display token. Offer at most one preferential missed-turn recovery per ticket, by default after two ordinary dispatches, or on spare capacity under D-03. Subsequent missed turns rejoin ordinary FIFO. Never interrupt ongoing service.
- The owner's clinic observation informed sequence booking and controlled recovery. [Research note](../research/RESEARCH_LIMITATIONS.md)

## D-03 · FIFO, bounded overtaking, and recovery

- Support simple FIFO and advanced arrival-aware fairness. Filter eligibility and counter compatibility first. Advanced precedence is protected entitlement, verified administrative priority, earned reservation preference, eligible recovery with an available opportunity, ordinary, then opportunistic spare capacity. Protected entitlement belongs to the ticket without adding a lifecycle status.
- Count at most two qualifying preferred-category bypasses per ordinary episode. Track per ticket across compatible counters and increment every qualifying older, continuously eligible ordinary ticket on a committed preferred dispatch. Exclude older preferred customers under applicable ordering, protected ordinary dispatches as preferred overtakes, absent or skipped customers, incompatible counters, retries and failed transactions. At two bypasses apply protected FIFO at the next compatible opportunity. All preferred categories share the allowance.
- Preserve protection across temporary disruption and preserve earned protection at reservation activation. Voluntary missed-turn requeue starts a new episode. Involuntary requeue preserves age and entitlement. Keep historical bypass events.
- Keep booking creation, check-in, queue entry, category entry, stable scheduling sequence and display identity distinct. Initial sequence FIFO uses original booking sequence among physically present eligible customers. Window mode uses category entry order and stable sequence ties.
- Recovery tracks missed turns and late reservations separately, per service. Progress accrues only with eligible demand in that category, caps at its threshold (two or five ordinary dispatches respectively), and resets for the selected category when its opportunity is used. Retain the other category's eligibility. Require one further compatible ordinary dispatch between preferential recoveries when ordinary demand exists. Protected fairness precedes recovery. If both qualify, use earliest recovery entry and deterministic ties. Spare-capacity recovery can proceed when higher-ranked eligible demand is absent.
- Record deterministic reasons. Restrict staff explanation details appropriately and keep other customers' identities and sensitive priority reasons out of customer views. No maximum-wait or universal starvation-prevention claim under overload.

## D-04 · Dispatch coordination

- Use MySQL-backed pessimistic establishment serialization in short transactions for assignment and conflicting writes, including pause and closure. Physical service runs outside locks. Enforce one active assignment per ticket and counter, and revalidate compatibility and operational state. Keep operational and assignment states separate.
- Authorized counter operators and receptionists initiate Call Next. Supervisors may request coordinated dispatch. The engine selects customers. A single-counter request does not wait for other requests. Coordinated dispatch uses less-flexible counters first, then stable counter ID. Preserve fairness protection when improving utilization. Automatic dispatch and advanced resource matching are P1.
- Ordinary dispatches, including protected ordinary dispatches, advance only their own service's eligible recovery progress. Failed, duplicate and preferred dispatches contribute nothing. The shared recovery gate is per service. Cross-service ordinary bypass accounting still uses counter compatibility.
- Commit assignment, ticket transition, bypass history, recovery accounting, explanation, required audit and repeat-safe outcome atomically. MySQL is authoritative. Redis locking is outside P0.

## D-05 · Lifecycle and authority

| Concept | Approved states |
| --- | --- |
| Reservation | CONFIRMED, CLAIMED, FULFILLED, CANCELLED, EXPIRED, WITHDRAWN |
| Ticket | WAITING, CALLED, IN_SERVICE, COMPLETED, SKIPPED, INTERRUPTED, CANCELLED, EXPIRED, ABORTED |
| Assignment | CALLED, IN_SERVICE, COMPLETED, MISSED, RELEASED, INTERRUPTED, ABORTED |
| Counter operation | OPEN, PAUSED, CLOSED |
| Counter assignment | IDLE, CALLED, IN_SERVICE |

- At most one normal successful claim and one linked live ticket per reservation. A ticket can have historical attempts. Each attempt creates its own assignment and requeue keeps the display token. Reschedule through a linked replacement. Expired reservations and terminal states are never silently reopened.
- Customers cancel their own unclaimed reservations. Withdrawal after check-in is staff-assisted. Normal cancellation during physical service is prohibited. Reject service start at or after two minutes from committed call time. Start and miss are mutually exclusive. Staff confirm returns.
- Before service, a counter failure permits controlled release and involuntary requeue with age and fairness preserved. Interrupted service requires supervisor resolution with no automatic replay of physical work. Planned pause blocks new assignments while existing service continues. Separate admission closure from final closure, permit controlled completion, and explicitly resolve outstanding tickets. No automatic next-day transfer.
- Supervisors correct check-in before assignment, revalidate eligibility and quota on wrong-service correction, revoke erroneous priority, restore entitlement after staff error, release incorrect assignments, and resolve incorrectly recorded service states through attributed corrections. Preserve history and physical service already provided to others. Append application audit events with a reason for sensitive changes and roll back if required audit fails. Full event sourcing is unnecessary.
- Customers act only on their permitted booking and tracking scope. Receptionists register, verify arrivals/returns and call for authorized counters. Counter operators call, start, complete and report interruptions for authorized counters. Supervisors coordinate dispatch, authorize verified priority, make sensitive corrections, resolve interruptions and finalize sessions. Receptionist start/complete is outside default permissions.

## D-06 · Identity, retry safety, privacy, and durability

- Separate UUID entity IDs, display token, opaque tracking secret, stable scheduling sequence, reservation ID, assignment ID and operation ID. Display sequence is per establishment business date, independent of a midnight job. Never reuse a number the same day. Gaps and cross-day repetition are allowed. Allocate at confirmation for sequence bookings, at check-in for window bookings, and keep preallocated numbers ineligible before arrival. Recover with the original token. Replacements get their own applicable identities. Coordinate allocation in MySQL with durable uniqueness.
- Important writes are repeat-safe. Where suitable use client-generated operation IDs scoped to establishment, actor and operation context. Same identity and request returns the original committed outcome after authorization. Changed input conflicts. Rollbacks can be retried. Lost responses and concurrent retries have one business effect. Store outcomes atomically with changes. Default retention is 30 days. Permanent business constraints survive expiry of that record. Retry safety is separate from abuse protection.
- Private tracking uses cryptographically secure secrets with at least 128 bits of entropy, hashes where practical, revocation, and default expiry seven days after terminal state. Keep view and sensitive action authority separate. Display numbers carry no authority. Use HTTPS when deployed, protect public endpoints against basic abuse, exclude secrets from logs, and support assisted phone-free use.
- Use authoritative MySQL/InnoDB, Flyway migrations under version control, and durable database storage outside the application container. Preserve committed reservations, quotas, tokens, assignments, fairness, recovery progress, outcomes, and audit through restart. In-service tickets are not reassigned automatically.
- Use repeat-safe Spring scheduled reconciliation across instances and enforce authoritative deadlines in business operations. Notifications cannot reverse a committed write. P0 status reads committed state. Provide health and database readiness, report no successful write while MySQL is unavailable, document backup and restore, and verify one actual restore before shipping. Persistent volumes do not replace backups. Document manual outage fallback and supervisor reconciliation. Offline synchronization is deferred. Redis and an external notification outbox are P1 candidates.

## Task 04 refinement index

The D-01–D-06 record above preserves earlier approved intent. Apply the explicit P refinements in the [approved remaining decisions](APPROVED_REMAINING_DECISIONS.md).

| Earlier decision | Later refinement |
| --- | --- |
| D-01 | P-01 fixes UTC/lock-time, session and booking boundaries. P-03 fixes recovery exclusivity and early claim effects. |
| D-02 | P-01 specifies staffed and restricted workload approximation and booking suspension. P-02/P-03 specify recovery allowance and quota ledger effects. |
| D-03 | P-02 specifies mode/service ordering, protected entitlement after category transitions, disruption freezing and spare recovery gate effects. |
| D-04 | P-02/P-04 refine effective protection and held occupancy. P-05 specifies the durable coordination approach. |
| D-05 | P-03 approves limited remedial claims preserving historical identity, and P-04 makes unresolved interruption held occupancy. P-06 defines roles and audit. |
| D-06 | P-05 raises the approved credential default to 256 bits and defines short-lived encrypted delivery. P-06/P-07 specify retention, sessions and security tooling. |

Unchanged constraints include mandatory staff-verified presence, generic service logic, manual policy-selected dispatch, no clinical triage, no P0 payments, no automatic replacement or carryover, no fairness override and no guaranteed maximum waiting time.
