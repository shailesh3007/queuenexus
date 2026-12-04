# Transaction and concurrency protocol

Proposed MySQL/InnoDB contract for NFR-001/002 and BR-010/013. Use approval P-05 as the boundary. [Database](DATABASE_DESIGN.md) · [Command states](LIFECYCLE_SPECIFICATION.md) · [Verification](TEST_STRATEGY.md)

## Shared mutation envelope

```text
validate request shape, establish actor identity and operation/ref context
begin transaction on the one authoritative datasource
lock establishment coordination row with a current write lock
capture trusted UTC instant at microsecond precision after lock acquisition
re-read current actor, scope, revocation and applicable target authority
lookup/lock operation row by scoped key, check equality of canonical fingerprint
    if matching committed outcome: authorize result/secret access and return safely
    if changed input: reject without mutation
lock needed resource groups in fixed order, read current facts and revalidate
apply command state/deadline guards, compute detached policy output if applicable
write domain changes, required audit and stable authorized operation outcome
commit
render safe result and any still-authorized ephemeral delivery
```

Do not publish success or secrets before commit. A lost response can be replayed while the business outcome is authorized. Rolled-back commands have no outcome, quota, bypass or audit effect. Rejected permanent business/authorization results are not retried automatically and do not consume operation keys. Concurrent identical submissions serialize or get a retryable wait result on transient timeout. Retry only classified transient failures, such as eligible deadlock or lock timeout, at most three total attempts. Roll back fully and orchestrate retries outside the failed boundary, in a fresh transaction with the same key and fresh authority, time and state revalidation. Unknown commit delivery needs same-key recovery. Do not repeat with a new intent key. No network calls in critical sections, and no database lock across a physical service interval or a user interaction.

**ED-06 lock groups, in order:** (1) establishment coordination row; (2) scoped operation record; (3) session, session-service, staffing/inventory and quota envelope; (4) reservation and visit-chain state including missed-visit pointers; (5) ticket/counter resources including display/sequence and incident/authorization targets when applicable; (6) assignment, fairness episode/bypass and recovery resources; (7) accounting, required audit and operation outcome writes. Use fixed resource-type order inside each group and ascending canonical PK bytes or numeric/composite IDs within each type. Resolve scope from fresh reads after group 1. Preliminary authorization always precedes returning group 2 outcome. Role, grant, account, configuration and cleanup writers also acquire group 1, so protected reads and writes serialize with committed revocations. Create required FK parents before dependent inserts without acquiring existing-row locks out of group order. Existing accounting rows are locked in group 7 before ledger writes. Credential envelopes/grants and required audit/outcomes commit with their business effects. Reserve ED-09 nonce ranges in a separate allocator-only transaction before business locks. Skip unused groups. No cross-establishment P0 mutation.

READ COMMITTED with locking/current reads is the approved candidate. It avoids relying on a pre-lock consistent snapshot and generally exposes newly committed rows to later fresh reads. REPEATABLE READ can keep a consistent snapshot for nonlocking reads and widen range locking under some plans. A query issued before coordination can be stale under either candidate if the application caches its result. Use a current read before predicates, narrow unique-key lookups, indexed scans, and real MySQL tests for lock order, blocking, retries and partial failure. The existence of the coordination row and constraints, rather than phantom prevention by isolation alone, protects absent-row cases.

## Command bodies

Each row is pseudocode inside the shared envelope. Actor, state, clock boundaries, idempotency and audit inherit the named [lifecycle command](LIFECYCLE_SPECIFICATION.md); API names and grants are in the [API contract](API_CONTRACT.md). All write rows append required audit as applicable and finish at the single envelope commit. Unlisted effects remain unchanged.

| Command | Read/lock and revalidate | Apply |
| --- | --- | --- |
| BOOK | Session/inventory, context caps, compatibility and staffed budget, owned future business date and exclusive cutoff | Allocate booking/optional display, insert confirmation, consume unique movement, issue credentials/envelope and audit. |
| CANCEL / EXPIRE | Lock owning inventory/reservation and recovery pointers; verify authority or stable scheduler transition and no claim | Terminal state, release once, retire display, remove applicable active replacement and audit. |
| CLAIM | Reserve entitlement and session deadline current after lock, including closing exception and verified presence | Claim once and link ticket/initial episode, allocate mode-specific display, leave quota net unchanged. |
| VERIFY_EARLY | Validate current confirmed booking, very-early time and verified physical arrival within booked scope | Record a verified opportunity ordered by allocated sequence, with no live admission or quota mutation. |
| EARLY | Read idle compatible counter plus complete eligible demand, derive all same-session/date verified candidates from current facts | Reject displacement. On valid selection, claim, allocate/link ticket and call, release once atomically. |
| CONVERT | Verify consent, unclaimed reservation and valid ordinary admission | Cancel/retire, release once, create linked ordinary ticket and allocate fresh numbers. |
| REPLACE / DECLINE | Lock chain, missed-visit pointer, original and target inventory. Recheck recovery latch, cutoff, horizon, options and ordinal | Insert linked BOOK atomically with allowance and pointer, or record explicit decline only. |
| LATE | Lock missed-visit latch and original; check expired state, cutoff, entitlement and no replacement | Mark consumed, create valid recovery ticket/episode and active pointer. No Q change. |
| WALK / ALLOCATE | Lock date/kind cursors after session admission; confirm display business date and monotonic queue/episode keys | Increment by one, persist unique issue and WAITING visit where applicable. ALLOCATE is an internal step, never a separate HTTP mutation. |
| CALL / COORDINATE | Lock counters and currently eligible projection including age/recovery; revalidate occupancy and phase | Evaluate each in order, persist dispatch reason, assignment, recipient events and accounting. For no selection record safe decision. All coordinated steps share one operation outcome. |
| START | Lock called ticket/counter/assignment; compare current instant with exclusive recorded cutoff and hold/counter conditions | Set IN_SERVICE and actual start, or reject. Timeout is a separate repeat-safe command. |
| COMPLETE | Lock current assignment/ticket and any linked reservation/recovery | Complete attempt and visit, fulfill reservation when applicable, release active keys, close linkage/episode. |
| MISS | Lock assignment; confirm CALLED, time at/after cutoff, no known disruption and no start | Mark MISSED/SKIPPED, release occupancy, end episode and update recovery demand. |
| RETURN / ABSENCE / WITHDRAW | Lock ticket and assignments and validate staff verification or consent | Update presence and episode, recovery participation and terminal/withdrawal facts. Preserve display and historical counts. |
| COUNTER_MODE / RELEASE | Get affected session inventory and counter, then assignment facts; verify rights and planned/unplanned cause | Change operation mode, apply controlled release where valid, revalidate inventory/freeze. Existing physical service stays controlled. |
| INTERRUPT / RESOLVE | Lock held assignment, counter, visit; verify actor and whether service was started, retained or completed | Apply hold, resume same attempt, complete, abort or release for safe requeue. Renew attempt ID only on a new dispatch. |
| REMEDY / CORRECT / PRIORITY | Lock valid claim/attempt lineage, target service and relevant accounting; verify evidence and supervisor permission | Record invalidated claim or correction, preserve Q and historic effects as applicable, restore demonstrable entitlement via compensation and audit. |
| CREDENTIAL_ISSUE / CREDENTIAL_EXCHANGE / CREDENTIAL_REPLACE / REVOKE | Lock scoped grant/credential facts and target after current authorizations | Bind authorized scope or revoke/issue with fresh hashes and short AES-GCM delivery. Record audit for replacement/revocation. |
| HOLD / OFFLINE_FACT / CLEAR_HOLD | Read current session/incident scope, target operational facts and actor | Persist incident and observed/recording times independently. Apply only authorized real-world corrections, validate unresolved work before clear. No invented historical call. |
| SESSION_CLOCK / UNSERVED / FINALIZE | Lock session and current subject/entitlement set. Re-read all outstanding admissions, waiting/skips and held or active assignments, and outage status | Reconcile phase, explicitly resolve a visit or finalize. Finalization fails on any C-01 guard. Mutation and checked effect are repeat-safe. |
| ADMIN / CONFIG | Lock actor and targets through protocol. Recheck roles, last admin, active and future commitments. | Persist validated changes and audit. In-flight assignments retain state. |

Scheduler writes use a stable internal operation identity derived from command, resource and applicable deadline/state generation. Even after outcome retention, state and unique constraints make repeated reconciliation safe. Read-only tracking, listing, and dashboard use consistent DTO projections without state mutation or row locks for user dwell.

## Persistence ownership

JPA reads standard projections and writes structural config/staff aggregates through dedicated repositories under the shared barrier. JdbcTemplate owns cursor, inventory/quota, booking and claim, queue and assignments, recovery, credential/delivery, operation, incident and audit writes. Counter operational state writes use JDBC only. Structural counter changes must not write the operational-state column through JPA. Use one configured datasource and transaction manager with transaction-aware JDBC participation, validate connection identity with integration tests, and disable Open Session in View. Read aggregate DTOs, avoid a managed entity for JDBC-owned updates, and never merge stale snapshots back. Flush JPA-owned writes explicitly before any dependent JDBC reads or FK inserts and clear/reload if a supported exceptional read requires JPA after an internal SQL change. Where configuration uses revisions, compare expected version to prevent stale administrative updates. Locking tests and the full adversarial command matrix are in [test strategy](TEST_STRATEGY.md).
