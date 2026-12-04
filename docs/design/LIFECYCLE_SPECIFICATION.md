# Lifecycle specification

Proposed transition design. Required states come from D-05/P-03/P-04/C-01. Scheduling category and eligibility episode are independent of lifecycle. [Policy design](SCHEDULING_ENGINE.md) · [Transaction protocol](TRANSACTION_PROTOCOL.md) · [API](API_CONTRACT.md)

```mermaid
stateDiagram-v2
    [*] --> SCHEDULED
    SCHEDULED --> OPEN: configured opening
    OPEN --> CLOSING: scheduled end
    SCHEDULED --> CLOSING: reconcile missed opening
    CLOSING --> FINALIZED: supervisor resolves all obligations
```

```mermaid
stateDiagram-v2
    [*] --> WAITING
    WAITING --> CALLED: dispatch
    CALLED --> IN_SERVICE: start before deadline
    CALLED --> SKIPPED: unanswered timeout
    CALLED --> WAITING: controlled release
    IN_SERVICE --> INTERRUPTED: service disrupted
    INTERRUPTED --> IN_SERVICE: resume same physical attempt
    INTERRUPTED --> WAITING: safe requeue
    INTERRUPTED --> ABORTED: abort
    INTERRUPTED --> COMPLETED: verify completion
    IN_SERVICE --> COMPLETED: complete
    SKIPPED --> WAITING: verified return
    WAITING --> CANCELLED: valid withdrawal
    WAITING --> EXPIRED: authorized unserved resolution
    SKIPPED --> EXPIRED: authorized unserved resolution
```

**State vocabulary.** Reservation CONFIRMED, CLAIMED, FULFILLED, CANCELLED, EXPIRED, WITHDRAWN. Ticket WAITING, CALLED, IN_SERVICE, COMPLETED, SKIPPED, INTERRUPTED, CANCELLED, EXPIRED, ABORTED. Assignment CALLED, IN_SERVICE, COMPLETED, MISSED, RELEASED, INTERRUPTED, ABORTED. Counter operation OPEN, PAUSED, CLOSED. Counter occupancy IDLE, CALLED, IN_SERVICE, or held INTERRUPTED. Presence on a live ticket PRESENT or ABSENT, with SKIPPED separately blocking eligibility until verified return. Incident HOLD or RESOLVED. Credential status derives from issue, terminal expiry and revocation. All transitions below use the same transaction and current authority model unless labeled read-only. Use the ED-13 endpoint-specific codes in the API contract, including INVALID_STATE_TRANSITION, BOOKING_WINDOW_CLOSED and RESERVATION_EXPIRED. Unauthorized commands use non-disclosing access rules, and rejected actions do not mutate domain state. `Q` = quota ledger, `F` = eligibility/fairness, `R` = recovery, `A` = assignment. Omitted effects remain untouched. All sensitive changes append required audit. Mutation command retries use the shared protocol and never add a second transition.

## Admission and booking

| Command | Actor, source → target and guard | Effects and required evidence |
| --- | --- | --- |
| BOOK | Anonymous authorized context or reception. No booking → CONFIRMED. Open inventory, before cutoff, configured date/horizon, compatible staffed budget, quota and duplicate limits. | Consume Q once, allocate sequence-mode display identity against booked date and booking sequence. Issue scoped credentials if customer flow. Record booking audit and outcome. |
| CANCEL | Owner management grant or reception. CONFIRMED → CANCELLED. Claimed/terminal commands conflict. | Release Q once and retire unused issue. Clear replacement pointer if applicable under same visit lock. Preserve closed inventory and audit. |
| EXPIRE | System. Unclaimed CONFIRMED at or after immutable deadline → EXPIRED. | Release accounting Q once without carryover/reopen. Clear replacement pointer if applicable and record outcome. Valid verified arrivals classified differently below. |
| CLAIM | Reception. CONFIRMED to CLAIMED after verified presence, original deadline exclusive. Early ordinary interval, on-time/late grace or valid sequence window. CLOSING permits confirmed valid claim until original deadline. | Start eligibility episode, link valid WAITING ticket, reuse sequence display or allocate window display. Q unchanged. Carry preference activation instant, record audit and disruption when applicable. |
| VERIFY_EARLY | Reception. Staff verify a physically present very-early confirmed reservation within its booked date and session. | Record verified opportunity facts and a stable order key without admitting live demand, allocating an assignment or releasing quota. |
| EARLY | Reception or operator authorized for counter. Same-session/date very-early presence is verified by reception. One targeted compatible OPEN/idle counter, before ordinary early eligibility and no existing eligible demand displaced. Use policy to select from current verified opportunities for this counter. Request identifies the counter, and does not nominate a customer. | Atomically claim, create/link ticket and provisional display, create CALLED assignment, release Q once and persist decision/audit/outcome. If no selection, no claim or release. Preserve valid ticket after post-commit failure. |
| CONVERT | Reception, verified voluntary consent within admissible ordinary session. CONFIRMED → CANCELLED plus new ordinary WAITING visit. | Release Q once, retire unused preallocated number, trace new visit to original booking, allocate ordinary token and new episode. No future claim or preference. |
| REPLACE | Scoped owner or permitted reception. Original EXPIRED, eligible option, before replacement cutoff, no active on-site option or completed recovery, chain allowance available. | BOOK for linked replacement with atomic Q and chain ordinal. Record replacement pointer against missed visit and audit. Existing expired booking stays terminal. |
| DECLINE | Owner management grant. Missed booking remains EXPIRED. | Record explicit choice/status without Q or automatic booking. Does not override active recovery or cancel a confirmed replacement. |
| LATE | Reception. Verified present for original expired reservation, before both applicable late-recovery and session admission cutoffs, unused allowance, no competing active replacement. | Admit WAITING recovery visit with new episode, latch allowance and active recovery pointer. Carry trace link and original available display identity where one was issued for this visit, else allocate at admission. No old preference or Q. Record audit. |
| WALK | Reception. Valid staffed session admission and verified presence before ordinary cutoff. | Allocate display and queue/episode sequences, WAITING/PRESENT. Full reservation quota does not prevent walk-in admission. Record admission. |
| REMEDY | Supervisor. Erroneous normal claim, never assigned or physically started, original admission deadline still valid, no prior remedial claim. CLAIMED remains linked to one valid ticket. | Invalidate prior attempt, attach remedial claim to validated identity and initialize valid episode. Reuse original owned display identity, preserve claim history, no Q changes. Audit rationale. |
| CORRECT | Supervisor. Apply authorized error correction against current revision. | Unassigned walk-in service change revalidates and creates a new fairness episode. Different-service claimed booking requires explicit disposition and valid new service path, never silent Q transfer. Called work requires RELEASE first, started work requires INTERRUPT or COMPLETE. Compensate only demonstrable entitlement and preserve committed effects. |

## Dispatch, service and presence

| Command | Actor, source → target and guard | Effects and required evidence |
| --- | --- | --- |
| CALL / COORDINATE | Authorized reception/counter for CALL, supervisor for COORDINATE. OPEN idle counter, valid eligible compatible WAITING/PRESENT ticket selected by policy. | Ticket and A CALLED, record two-minute exclusive start cutoff, F/R effects, reason and audit. Under coordinated call consider updated state for every step. A no-selection decision has no allocation effects. |
| START | Authorized counter operator. CALLED → IN_SERVICE before cutoff, valid callable presence, physical service available. | Persist actual start and required audit. A planned pause does not cancel a valid call. Closure or hold guards apply. |
| COMPLETE | Authorized counter operator. IN_SERVICE → COMPLETED. | Record actual completion, release occupancy, fulfill linked reservation and mark completed on-site recovery where applicable. End episode, update demand snapshot, audit. |
| MISS | System. CALLED at/after start cutoff, no start and no known disruption causing no service. | A MISSED, ticket SKIPPED, release occupancy, end common eligible episode and preserve valid history. No additional Q. |
| RETURN | Reception. Staff-verified return of SKIPPED or voluntarily ABSENT visit. | WAITING/PRESENT with new episode. Offer missed recovery only for a missed call with unused allowance, otherwise ordinary re-entry. Never create missed recovery for a pre-call absence. R tracks applicable demand. |
| ABSENCE | Reception. WAITING/PRESENT → WAITING/ABSENT on verified absence. Called absence follows missed-call workflow. | End episode, stop F accrual and update R demand without manufacturing progress. Audit. |
| WITHDRAW | Reception. Authorized staff-assisted withdrawal of WAITING or SKIPPED, or after controlled release of called work. | Ticket CANCELLED, linked CLAIMED reservation WITHDRAWN, release active recovery pointer without resetting committed admission allowance. Q unchanged for claimed reservation. Stop F/R demand, audit. Physical in-service state requires explicit handling. |
| COUNTER_MODE | Authorized operator pause/open for own counter, supervisor close or operational restore. | OPEN/PAUSED/CLOSED transitions do not silently clear occupancy. Pause blocks new calls. Known closure routes called work to RELEASE or explicit hold and active work to INTERRUPT. Revalidate booking inventory and freeze R where required. Audit. |
| RELEASE | Supervisor-authorized controlled release after erroneous assignment or pre-service disruption. CALLED → RELEASED, ticket → WAITING where valid. | Clear occupancy. Preserve entitlement after involuntary release. Keep old decision and F/R events and use new A on subsequent dispatch. |
| INTERRUPT | Operator report or supervisor closure. IN_SERVICE → INTERRUPTED. | Hold active assignment unique keys, occupy counter until resolution, record observed state and audit. No automatic repeat. |
| RESOLVE | Supervisor. INTERRUPTED → IN_SERVICE, COMPLETED or ABORTED. Requeue closes A as RELEASED and returns ticket WAITING. | Resume only if operationally valid and same physical attempt. Confirm actual completed service on completion, retain observed times and audit. Abort explicitly, record a linked claimed reservation as WITHDRAWN with the service-abort reason, and keep consumed quota. No silent repeat. Involuntary requeue retains valid F and requires distinct next assignment. |
| PRIORITY | Supervisor. Grant/revoke administrative priority on eligible valid visit. | Change rank entry facts and audit; preserve common age. Store no sensitive identity or medical detail in customer explanation. |

## Session, credentials and outage

| Command | Actor, state and guard | Effects and audit |
| --- | --- | --- |
| SESSION_CLOCK | System or authorized write through the same time predicates. SCHEDULED → OPEN at configured time, OPEN/SCHEDULED → CLOSING at scheduled end. | Process effective time even if job delayed. No cancellations, silent transfer, or truncation of immutable grace. Record committed lifecycle change once. |
| FINALIZE | Supervisor, effective CLOSING → FINALIZED. | Under admission/dispatch coordination reject any valid unclaimed entitlement, unresolved WAITING/SKIPPED, CALLED/IN_SERVICE/INTERRUPTED or applicable incident. Reconcile any now-expired CONFIRMED rows under the same coordination before committing closure. Explicit unserved records and finalization audit. No implicit physical termination. |
| UNSERVED | Supervisor resolution during session finalization workflow, WAITING or SKIPPED → EXPIRED or approved explicit terminal outcome. | Preserve observed arrival, reason and original booking linkage. For an unserved linked CLAIMED reservation, record WITHDRAWN with the attributed unserved reason, without an unclaimed expiry or quota release. Distinguish establishment disruption from no-show. No phantom service/bypass. |
| HOLD / OFFLINE_FACT / CLEAR_HOLD | Supervisor. Open hold, append verified observations, clear after explicit resolution. | Authoritative recording time is separate from observed time. Affected claimed/assignment state changes only via valid attributed correction commands. Closed hold never creates dispatch history. |
| CREDENTIAL_ISSUE / CREDENTIAL_EXCHANGE | Booking or explicit authorized issue. Secret exists until revoked or terminal deadline. Exchange validates exact scope. | Issue hashes and optional encrypted delivery, or attach scope to anonymous context. Read scope never grants management. Require CSRF and current authorization. |
| CREDENTIAL_REPLACE / REVOKE | Authorized owner management or staff recovery via supervisor. | Revoke old scope, issue replacement scope where requested, audit and invalidate redelivery. No automatic rotation on retries. |
| ADMIN / CONFIG | Administrator with explicit rights. Validate current actor/version and target scope. | Audit staff/roles/counter grants or validated structural config. Preserve existing commitments, last administrator and active service. No implied dispatch authority. |

All session and customer deadlines use authoritative time captured after coordination. Jobs may reconcile late, but no write can claim a reservation or start a call past its deadline on the basis of a stale stored state. If closure and timeout compete, evaluate current known cause under the lock and preserve observed physical facts. [Operational recovery](OPERATIONS_AND_RECOVERY.md)
