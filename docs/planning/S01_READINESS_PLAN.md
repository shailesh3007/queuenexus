# S01 booking journey · readiness and effort proposal

December 5, 2026 · Prompt 12C · Planning only

The owner locally accepted S00 and approved temporary CI deferral and stacked development after separate implementation authorization. The branch point is the verified S00 SHA, 8dcd22ac81fca232488b026f3acc7374cca1b931. The [delivery baseline](DELIVERY_BASELINE.md) remains approved and unchanged.

## Stack and approval sequence

The proposed feature/s01-booking-journey ref was absent locally and remotely. At implementation authorization, recheck both ref namespaces, the empty index, and that HEAD still equals the S00 SHA. A same-commit switch with the command below carries these unstaged documentation edits and the untracked plan forward. Compare status and the planned documentation diff before and after the switch. Stop if any ref diverges or unrelated edits appear. Keep PR #1 on its S00 head.

```bash
git switch -c feature/s01-booking-journey 8dcd22ac81fca232488b026f3acc7374cca1b931
```

After GitHub restores Actions, verify the exact S00 SHA, obtain rerun authorization, observe both required checks executing successfully, and obtain separate integration approval. Prefer an ancestry-preserving integration of S00 if repository policy permits. After integration, inspect the actual history with git merge-base --is-ancestor and compare the S01-only diff. A squash does not retain the original S00 ancestor. If squashed or S00 needs a corrective commit, verify content equivalence and test conflicts before proposing an approved history-preserving reconciliation. If a linear history is required, propose transplanting only S01 commits to a fresh branch from the integrated main. Verify S01 independently before integration.

## Scope and traceability

Preserve [D-01–D-06](APPROVED_ARCHITECTURE_DECISIONS.md), [P-01–P-09](APPROVED_REMAINING_DECISIONS.md), [C-01/C-02](APPROVED_CONFLICT_RESOLUTIONS.md), [ED-01–ED-15](../design/ENGINEERING_DECISIONS.md), and all 40 P0 IDs. The customer window-booking through fulfilled service workflow is the first complete path. The [backlog](IMPLEMENTATION_BACKLOG.md) additionally requires cancellation, expiry, staffed-capacity checks, and a phone-free reception walk-in.

| Task | Requirements and rules | Acceptance contribution | Principal design |
| --- | --- | --- | --- |
| S01-01 | FR-003/005/014, NFR-001/002, BR-001/002/010/013 | AC-14/16/18/25 | P-01/03/05, C-01, ED-02/06/07/08. Window mode, shared staffing envelope, booking/cancel/expiry and durable retry. |
| S01-02 | FR-009, NFR-004, BR-012/013 | AC-20/25/26 | P-05/06/07, ED-09/10/12/13/15. Context, private status, exchange, encrypted receipt recovery and version-safe owner credential replacement. |
| S01-03 | FR-004/006/007/010, NFR-006, BR-003/010/011/012 | AC-01/03/04/10/11/13 | P-01/02/04/05/06, C-01/C-02, ED-02/03/04/05/06/10/13. Verified reception admission and walk-in, FIFO and service completion. |
| S01-04 | FR-011/016, NFR-001/002, BR-013/014 | AC-09/12/18 | P-05/06/07, ED-06/07/08/09/12/15. Required audit, lost response, rollback, restart. |

Also exercise applicable parts of FR-002, NFR-003/008, BR-005/007 and AC-02/07/19/21/26 through scoped authorization, compatibility, FIFO explanation, exclusive start, failure handling and synthetic data. AC-11 is a provisional measurement target. AC-03/14/16 cover other modes and later workflows, and AC-09/12/13/18/19/21/25/26 span later recovery, audit, security or release work. AC-27 remains a full release gate. Defer advanced precedence, bounded overtaking and coordinated dispatch to S02. Sequence, very-early conversion, return/recovery, replacement booking and correction remain S03. Finalization, disruption, administrative revocation, cleanup and restoration remain S04. Replay and release stay S05/S06. P1/P2 remain deferred.

## Foundation reuse

| Committed and locally verified | S01 extension | Later |
| --- | --- | --- |
| Java 21 Spring Boot monolith, one datasource and transaction manager, JDBC and JPA rollback, UTC, BinaryUuid, V1/V2 Flyway | Application command/query facades; JDBC booking, queue and reliability ownership. Reuse IDs, datasource and explicit transactions. | Replay uses shared pure policy, separate from live persistence. |
| Establishment, service, counter capabilities and coordination row. Bootstrap already takes a row lock. | Reuse the topology and make the barrier common to commands. Add seeded session and staffed window inputs. | Management writes, mixed modes and disruption. |
| StaffAccount JPA repository, StaffDirectory grant query, current StaffSessionFilter checks, BCrypt and server sessions | Recheck current role, account, establishment, resource and counter after the lock. Add a separate anonymous context and scoped credential authority. | Full staff administration and supervised credential recovery. |
| Business audit table and bootstrap audit writer; ApiProblems; basic Thymeleaf views and shared layout | Add operation store, required transactional audit writes, typed command errors and customer/reception/counter projections. | Supervisor operations and audit screens. |
| Compose, FoundationIT, Maven Wrapper, pinned Java verification workflow | Reuse test infrastructure with independent database connections, deterministic clocks and request tests. | Public TLS, restore and remote release acceptance. |

The S00 seed currently stores ARRIVAL_AWARE_FAIR. Under approved S01-D03, the isolated S01 synthetic fixture explicitly chooses FIFO before enabling service actions. Preserve existing committed data and reject an unsupported configured policy. Do not silently fall back to FIFO.

## Schema and ownership

V1 and V2 are the existing migrations. V3 is the proposed next version. Keep both prior files intact. Follow the approved [data catalog](../design/DATABASE_DESIGN.md), InnoDB, BINARY(16) in canonical order, UTC DATETIME(6), frozen establishment/business-date terms, scoped composite FKs where available, and RESTRICT for historical references. Use state checks and required columns except where a state, mode or assisted flow makes them optional. The command transaction owns the writes described below.

| Schema and owner | Primary keys, constraints and access | Invariants and retention |
| --- | --- | --- |
| operating_session, staffed_interval, session_service · booking | UUID PKs, scoped establishment/session/service/counter FKs, unique session/service and session/counter/start. Index establishment/date/open and phase/end. Positive nonoverlapping staffed intervals, ordered times, shares sum to 100, mode-specific nullable sequence cutoffs and nullable finalization time. | Freeze supported grace and duration. Retain while commitments reference terms. G3, ED-06/08, C-01. |
| booking_inventory, quota_movement · booking | Inventory UUID, session-service FK, unique session-service/slot start and cutoff index. Ledger PK reservation/kind, inventory and reservation FKs, one unit per movement with nonnegative capped use. | Lock check net ledger and aggregate/restricted staffing. Release at most once and never reopen closed inventory. Preserve ledger with booking. G3/7, ED-06/07/08. |
| replacement_chain, reservation, claim_attempt · booking | UUID PKs, scoped establishment, inventory and chain FKs, unique chain/ordinal and establishment/booking sequence. Initial ordinal 0 only. Context optional for assisted booking, predecessor/display/terminal facts optional as appropriate. Index status/deadline, inventory/status and context/status. Claim FKs reservation/ticket, unique reservation/kind and generated live claim/ticket unique keys. | One valid NORMAL claim, unchanged quota on claim. Keep original deadlines and history. No remedial mutation in S01. G4/5, ED-02/04. |
| sequence_cursor, display_issue, ticket, eligibility_episode · queue | Cursor PK establishment/kind/scope day. Display UUID, unique establishment/business-date/number. Ticket UUID, session-service and unique display FKs, unique establishment/queue sequence and state/presence index. Episode UUID and unique establishment/episode sequence; ticket link, current pointer initially nullable for atomic wiring, end nullable until ended. | Checked increment under lock, no MAX+1 or same-day reuse. Preserve separate booking, display, queue and episode numbers. G5/6, ED-02/05. |
| dispatch_record, assignment · queue | UUID PKs; dispatch establishment/counter and optional selected ticket, unique operation/step. Assignment FKs ticket/counter/unique dispatch. Generated active-ticket and active-counter keys, history and cutoff indexes. Actual start/end nullable until observed. | Hold uniqueness for CALLED and IN_SERVICE and for unresolved INTERRUPTED when its lifecycle arrives. Terminal release alone grants no eligibility. Keep history and safe decision. G5/6/7, ED-03/12/13. |
| anonymous_context, customer_credential, context_grant · identity | UUID PKs for context and credential, unique cookie/secret digest. Exactly one credential target, optional creation context, terminal expiry and revocation. Grant PK context/credential, scoped FKs; target/scope access index. | Revalidate on every read/replay; no raw values persisted. Terminal authority seven days per baseline. ED-09/10. |
| operation_outcome, credential_delivery, credential_nonce_cursor · reliability/identity | Outcome UUID, unique establishment/actor kind/actor ID/operation/client key, fingerprint and expiry index. Delivery outcome PK/FK with unique key/nonce, bounded ciphertext and expiry. Nonce cursor keyed by actual key ID with 96-bit monotonic value and reservation count. | Outcome 30 days; delivery 15 minutes. Remove dependent delivery before outcome later; retain nonce nonreuse independently. ED-06/07/09. |
| Existing business_audit · reliability | Reuse UUID and establishment FK, logical actor/target/operation references, recording/target indexes; optional observed timestamps. | Append allowlisted audit in G7 with business writes. 180-day audit and 90-day terminal history defaults. General cleanup/restore remains later. ED-12. |

## Transactions, lifecycle and FIFO

Use the [seven lock groups](../design/TRANSACTION_PROTOCOL.md): G1 establishment, G2 operation, G3 session/inventory, G4 reservation/chain, G5 ticket/counter/cursors, G6 assignment/episode, G7 accounting/audit/outcome. Validate DTO shape, acquire G1, capture authoritative UTC, re-read current authority before returning any G2 replay, then use stable intra-group order and current reads at READ COMMITTED. A typed canonical fingerprint is independent of credentials and mutable metadata. Changed input returns conflict. Rollback leaves no committed outcome or business effect. Retry only classified transients outside the failed transaction, at most three fresh attempts. Unknown delivery recovers using the original operation key. Return 503 if MySQL cannot safely accept work. No external I/O under the barrier or lock during physical service.

| Command and authority | Groups after G1/G2 | Revalidation, durable writes and response |
| --- | --- | --- |
| BOOK · customer context or scoped reception | G3/4/5/7 | Check date, horizon, staffing, compatible restricted and aggregate budgets, limits and exclusive cutoff. CONFIRMED plus one consume, appropriate credentials/envelope, attributed audit and safe 201 result. No window display at booking. |
| CANCEL · M or scoped reception; EXPIRE · system | G3/4/5 as needed/7 | Only unclaimed CONFIRMED. CANCELLED or EXPIRED, release once and retire unused issue where applicable. Internal expiry uses deadline-derived key. No reopening, 200 cancellation result. |
| CLAIM or WALK · scoped reception | G3/4 for claim/5/6/7 | Verify physical presence, mode and admission terms. CONFIRMED→CLAIMED and one linked WAITING/PRESENT ticket or independent walk-in. Allocate business-date display and queue/episode order, keep claim quota, audit and return 201. |
| CALL · scoped R/O | G3/4 if relevant/5/6/7 | OPEN idle compatible counter and eligible WAITING/PRESENT projection; persist CALLED ticket/assignment, exclusive two-minute cutoff, reason/audit/outcome. Idle OPEN with no eligible customer yields 200/null assignment. Occupied/unavailable yields 409. |
| START · assigned O; MISS · system | G3/5/6/7 | START before exclusive cutoff writes IN_SERVICE and actual start. Approved minimum MISS (S01-D01) at/after the two-minute exclusive start cutoff, with no start or known disruption, records MISSED/SKIPPED, ends the episode, releases occupancy, and persists the audited repeat-safe outcome atomically. The reservation remains CLAIMED, and both reservation and ticket identities, their live linkage, and quota remain intact. Never auto-requeue or label a known establishment disruption as customer absence. |
| COMPLETE · assigned O | G3/4/5/6/7 | IN_SERVICE→COMPLETED and linked CLAIMED→FULFILLED; close episode, release unique occupancy, persist actual completion, audit and safe 200. Repeat/new-key conflict cannot duplicate completion. |
| CREDENTIAL_REPLACE · exact M | G4/5 target and current credential facts, then G7 | Recheck expected ID and authority; revoke prior scope/redelivery, issue replacement with separate K and audit, no queue/quota changes. 200 or version conflict. |

C-01 keeps aligned supported windows and staffed grace, independent cutoffs, and valid original confirmed grace during CLOSING. Ordinary early admission starts inclusively, original claim expires exclusively. Effective deadlines protect the system even when jobs lag. Reject wrong-session, very-early and late-recovery claims without effects. Already admitted service can continue through scheduled closing. No silent finalization.

FIFO filters compatibility and current valid eligibility before comparing admission/active episode sequence across service heads. No selection by display number, booking creation time, UUID, unarrived reservation or request-supplied ticket. Persist FIFO_ORDER or NO_ELIGIBLE_CUSTOMER and safe decision facts. Keep a pure Java policy input/output over a detached projection and explicit time so S02 can add precedence and bypass logic without replacing the orchestration.

## Credentials, API and screens

Separate VIEW and MANAGE, each 256-bit SecureRandom encoded unpadded Base64URL and stored as SHA-256 digest. A separate secure anonymous cookie stores only its digest in MySQL. Exact-resource grants are rechecked on access. An opaque ID or display number grants nothing. Resolve linked booking/ticket status only through a valid visit-scoped grant. Use HTTPS for deployment, CSRF on browser mutations, safe no-store projections, and no secrets in URLs, localStorage, audit, stable outcomes or logs.

Encrypt delivery with AES-256-GCM, 96-bit nonce, 128-bit tag, external versioned keys and exclusive 15-minute delivery. Canonical AAD binds immutable outcome, target, scope, format, establishment, key ID and deadline. Reserve disjoint per-key monotonic ranges before business locks in a committed allocator-only transaction. Never recycle ranges on rollback, restart or restore. Use the design ceiling and fail closed, rotate with fresh actual key material and retain decrypt-only keys only for approved delivery. Initial issuance failure rolls back booking, quota and audit. Replay authorizes current actor/resource and releases only original still-valid credentials. Expired, revoked or unopenable envelopes provide an authorized safe receipt without secrets. Explicit version-safe owner replacement is distinct from deferred replacement booking and supervised lost-authority recovery.

All paths below are relative to /api/v1 and come from the [API contract](../design/API_CONTRACT.md). K denotes Idempotency-Key, coordinated writes and applicable transactional audit. All client errors use safe RFC 9457 code and correlation. Common 400 malformed, 401 missing staff session, 403 scope/CSRF, 404 absent or unauthorized private target, 409 state/key conflict, 429 rate limit and 503 dependency outcomes apply per command. Retain existing HTML login/logout redirects; the contract's versioned 204 endpoints, if needed, are separate adapters to the same sessions.

| Method and path | Actor, fields and response |
| --- | --- |
| POST /customer/context | Browser C bootstrap under abuse controls. 200 opaque cookie and CSRF, no durable K. |
| GET /catalog/services; GET /catalog/services/{s}/sessions; GET /catalog/sessions/{id}/availability | Public catalog service/date filters; C for service/date availability. 200 labels, modes/session metadata or option IDs/cutoffs. Read only, no capacity hold. |
| POST /bookings; POST /staff/bookings | C or scoped R, session/inventory option, K. 201 safe BookingReceipt plus conditional authorized delivery. BOOKING_QUOTA_EXHAUSTED or BOOKING_WINDOW_CLOSED when applicable. |
| GET /bookings/{id}; GET /tickets/{id} | Exact V/M authority. 200 safe own status/token/reason and permissible action. No mutations. |
| POST /bookings/{id}/cancel; POST /staff/bookings/{id}/cancel | Exact M or scoped R, optional bounded reason, K. 200 BookingStatus, conflict if already claimed or terminal. |
| POST /customer/credentials/exchange | C plus secret in body and intended scope. 200 bound scope, non-disclosing failure. No durable K or broader grant. |
| POST /customer/credentials/{id}/replace | Exact M, expected current credential ID, reason/scope, K. 200 conditional receipt or CREDENTIAL_VERSION_CONFLICT. |
| GET /staff/dashboard | Current scoped R/O/S, session or allowed counter filter. 200 safe revision/time and reasons; read only. |
| POST /staff/walk-ins; POST /staff/bookings/{id}/check-in | Scoped R, verified presence and applicable service/session, K. 201 TicketReceipt. Reject expiry, duplicate claim and invalid transition without effects. |
| POST /staff/counters/{id}/call-next | Current R/O and exact counter grant, empty body, K. 200 CallResult including approved no-selection; COUNTER_NOT_IDLE or COUNTER_UNAVAILABLE as applicable. |
| POST /staff/assignments/{id}/start; POST /staff/assignments/{id}/complete | O with current assigned-counter grant, expected state, K. 200 AssignmentStatus or INVALID_STATE_TRANSITION. |

Keep minimum Thymeleaf/Bootstrap/vanilla JS views at /book, /booking/{id}, /access, /ticket/{id}, /staff/reception and /staff/counters/{id}. Customer selects availability and sees secure delivery and status. Reception verifies arrival or supplies a phone-free walk-in display number verbally/on paper. Staff sees queue/reason and permitted actions, with Start/Complete limited to scoped operators. Forms and REST share services, preserve intent keys on ambiguous results, and show stale/unavailable states. Same-origin polling is read-only, customer ten seconds and staff five by default, with hidden-tab limits, bounded backoff and terminal customer stop. No public display, WebSocket, SSE or new frontend framework.

## Mandatory tests

Use the approved [T-01–T-22 strategy](../design/TEST_STRATEGY.md). The planning case IDs below add detail while leaving existing IDs stable. Unit uses JUnit 5/AssertJ and Mockito where appropriate. Web uses Spring Boot Test, MockMvc and Spring Security Test. Database races use real patched MySQL Testcontainers, two connections, a controlled clock and bounded barriers. Inspect durable state, audit and outcomes after commit/rollback.

| Case, trace | Preconditions and action | Expected outcome | Level and status |
| --- | --- | --- | --- |
| S01-T01 · T-01/03/13, AC-14/16/25 | Overlapping service capabilities, unsupported staffed grace, invalid session/window, exact or post-lock cutoff. Query then try confirmation. | Advisory options, no stale admission, exact bounds and compatible pooled/restricted budgets. | Unit + MySQL, mandatory. |
| S01-T02 · T-03/07/18, AC-14/18/25 | Race final unit, duplicate same and changed input, cancellation/expiry and closed-slot release under context limits. | One consumption, one release, no reopen, durable same receipt and changed-input conflict. | Concurrent MySQL, mandatory. |
| S01-T03 · T-05/13, AC-03/14/19 | Verified/unverified presence, early boundary, closing grace and expiry; race claims and display allocation across dates. | Single live claim, valid window display and stable sequences, unchanged claim quota, no date confusion. | Concurrent MySQL, mandatory for windows. |
| S01-T04 · T-07/17, AC-01/02/04/07/18 | Unarrived, absent, tied and incompatible demand; idle/occupied/paused/closed counter; race calls on one and several counters. | Eligible FIFO only, stable reason, 200 no selection versus 409, unique active assignment per ticket and counter. | Unit/MVC/concurrent MySQL, mandatory. |
| S01-T05 · T-10/14, AC-13/18/24 | Start races deadline reconcile, exact cutoff, known disruption, then same-key and new-key COMPLETE attempts. | Exclusive start, one atomic MISSED/SKIPPED result, available counter, unchanged CLAIMED reservation/ticket/claim identity and quota, one audit/outcome, no invented miss or auto-requeue, one fulfillment on the normal path. | Concurrent MySQL/restart, mandatory. |
| S01-T06 · T-15/18/19, AC-20/25/26 | Own/foreign V/M, invalid/expired context, guessed token, envelope expiry, missing key or invalid tag. Verify private assisted receipt, lost response and same receptionist/key replay, then revoke or try a different recipient/scope. | Non-disclosing scope, private handoff without a phone, safe authorized replay with only original still-valid delivery, and no unauthorized secret disclosure. | Unit/MVC/MySQL, mandatory. |
| S01-T07 · T-15/16, AC-20/25/26 | Race owner replacement and original replay; revoke grant/role, restart and roll back allocator consumers. | Expected version conflict, current authority before replay, no old/new unauthorized delivery, nonce nonreuse and unchanged quota. | Unit/concurrent MySQL, mandatory. |
| S01-T08 · T-16/17/19, AC-05/10/11/19/26 | R/O/A and foreign counter; disable or revoke before replay; missing CSRF, hostile text and phone-free walk-in. | Reception may call with grant but cannot start, admin has no implicit grant, safe rendering and measured assisted time. | MVC/MySQL, mandatory. |
| S01-T09 · T-07/12/13/15, AC-09/12/18/25 | Inject quota/encryption/assignment/audit/outcome failure and eligible transient; lose response after commit. | Atomic rollback except allocator-only reservation, bounded fresh retries, same-key recovery, no false success. | Application faults + MySQL, mandatory. |
| S01-T10 · T-14/19/22, AC-09/10/21/27 | Run window booking through fulfilled service and private status, plus walk-in; restart after booking/call/start and stop isolated DB. | Durable business state and operation/audit, no reassigned in-service work, read-only polling, unavailable writes, green S00 regression locally. | E2E/Compose/MySQL, mandatory. |
| Later T-02/04/06/08/09/11/20/21 and remaining portions of T-14/15/16/22 | Finalization, replacements, very-early service, fairness, recovery/disruption, retention/restore, replay and secure release. | Full cross-slice evidence on real implementations. | Deferred to S02–S06. |

## Prompt 12C estimate · historical comparison

Productive hours for one developer. Optimistic assumes first-pass constraints and straightforward joins. Most likely includes one correction cycle. Pessimistic includes additional concurrency, crypto and integration defects. Time includes applicable tests, documentation and review but excludes external waiting, material S00 corrections and scope expansion.

| Package | Dependency, modules and definition of done | Tests above | Opt / likely / pess |
| --- | --- | --- | --- |
| S01-01 coordination and durable commands | S00 → application/reliability. V3 groundwork, current authority, stable outcomes, required audit and retry ports. Risk: lock ordering. | T02/T09 | 2 / 3 / 5 |
| S01-01 sessions and capacity | Coordination → booking/config/query. Seed isolated FIFO window fixtures and prove staffed/restricted budgets and catalog. Risk: overlapping capacity. | T01 | 4 / 6 / 10 |
| S01-01 booking/cancel/expiry | Inventory plus identity issuance integration → booking. Prove durable quota, deadline, audit and repeat-safe effects. Risk: cutoff race. | T01/T02/T09 | 4 / 6 / 10 |
| S01-02 customer authority and encrypted delivery | Coordination + booking contract → identity/web. Prove scoped visibility, crypto, versioned key/cursor, conditional retry and replacement. Risk: nonce and revocation failures. | T06/T07/T09 | 5 / 8 / 13 |
| S01-03 arrival, walk-in and allocation | Inventory + booking → booking/queue/application. One live claim, independent walk-in, correct date/token. Risk: absent-row races. | T03/T08 | 3 / 5 / 8 |
| S01-03 FIFO and service transitions | Arrival and grant checks → queue/policy/jobs. Explainable FIFO, unique attempts, deadline and fulfilled state. Risk: stuck occupancy or double start. | T04/T05 | 4 / 6 / 10 |
| S01-02/03 minimal customer/staff UI | Command/query contracts → MVC, REST, Thymeleaf and local JS. Usable private and assisted paths with safe status. Risk: authority leakage across pages. | T06/T08/T10 | 4 / 6 / 10 |
| S01-04 race, fault and runtime closure | Prior paths → fixtures and Compose smoke. Confirm transaction invariants, persistence and S00 regression. Risk: integration rework. | T02–T10 | 4 / 7 / 12 |
| S01-04 documentation and review | Verified paths → operator instructions, traceability, measurements and S01 checkpoint estimate. | T10 evidence | 2 / 3 / 5 |
| **Total S01** | | | **32 / 50 / 83** |

Critical path: coordination → capacity → booking plus secure issuance → verified admission → FIFO service → end-to-end fault and runtime evidence. Develop booking and identity as separate units with a joint atomic acceptance gate. Split future Prompt 14 into separately authorized checkpoints covering (1) coordination, window booking and secure customer authority, (2) assisted admission and FIFO service, and (3) UI, regression, evidence and re-estimation. Each checkpoint closes its relevant security and real-MySQL tests.

**Prompt 12C proposed allocation: 56 productive hours**, 26 above the original 30. The likely estimate is 50, 20 above baseline. Other approved slices total 106 hours. Allow 1/2/3 hours for S00 CI recovery and 1/2/3 hours for integration and stack verification, excluding blocked wait, material fixes and review delays. The remaining forecast is **140/160/195 hours**, with **166 hours** as the proposed planning allocation. That is 15.6 hours above the original full-calendar productive capacity before elapsed or unavailable time. Preserve 188 gross/150.4 productive hours, 148 original forecast, 12 allocated to S00, 136 remaining baseline, 2.4 nominal original contingency, the unvalidated 135-hour target and the December 31 deadline. Actual productive effort is unmeasured. Re-estimate again after S01 using observed work.

## Prompt 12D · Owner decisions and optimized forecast

| Decision | Reconciled implementation boundary |
| --- | --- |
| **S01-D01 approved** | Use an internal authenticated MISS command keyed by assignment plus immutable start cutoff. Serialize START and MISS at the exclusive two-minute boundary using the existing lock order and trusted post-lock time. For eligible timeout, write assignment MISSED, ticket SKIPPED, end the episode, release the active counter/ticket keys and commit audit/outcome atomically. The linked reservation remains CLAIMED, with its original reservation, ticket and display identity, claim and quota preserved. A known disruption blocks automatic miss classification. Return and preferential recovery remain S03. |
| **S01-D02 approved** | Receptionist-assisted BOOK uses the same atomic quota, safe receipt, encrypted delivery and current-authority replay as customer booking. Verify the intended recipient in person and present separate VIEW and MANAGE material through a restricted, no-store handoff. A private paper receipt is the planning default for phone-free access; only the recipient receives it. No general staff retrieval, automatic print spool integration, accounts, mandatory OTP, mobile number, or delivery by URL. Staff audit records safe verification/handoff facts without credentials. On retry reauthorize the scoped receptionist and exact same operation/recipient before conditional original delivery. After expiry or revocation return only the safe authorized receipt. The precise private receipt handling and synthetic acceptance fixture should be reviewed at 14A entry; no unresolved product-policy ambiguity requires reopening the approved decisions. |
| **S01-D03 approved** | Isolated synthetic FIFO fixture and one pure Java policy interface, with eligibility/compatibility filtered before deterministic ranking, atomic coordinated assignment and auditable reasons. Keep the advanced fixture and final policy intact. No fairness, coordinated multi-counter dispatch or recovery accounting ahead of its slice. |
| **S01-D04 approach approved** | Preserve calendar assumptions and all correctness/security gates. Reuse foundation and split delivery. Revised hours and implementation remain subject to owner approval. |

### Work-package optimization

Ranges are optimistic/most likely/pessimistic productive hours. Earlier estimates already assumed reuse of S00, so the table credits only newly identified repetition. Risks and mandatory cases use the S01-Txx labels above.

| Work package | 12C → 12D | Reuse, required work, duplication avoided and remaining uncertainty |
| --- | --- | --- |
| S01-01 coordination/durable commands | 2/3/5 → 2/3/5 | After S00, reuse TransactionTemplate, one datasource, UTC clock and the coordination row pattern in SyntheticConfiguration. Add one explicit application command boundary for post-lock time and authority, operation/fingerprint/outcome, audit, and transient retry outside the transaction. Reuse BinaryUuid and the existing audit table. Do not spread retry across controllers or generalize beyond actual commands. T02/T09 remain. No estimate credit because row ordering, replay authorization and error classification are new. |
| S01-01 sessions/capacity | 4/6/10 → 4/6/10 | Depends on coordination and existing establishment/service/counter topology. Reuse ConfigurationQueries patterns; add session/inventory projection, compatible staffing, independent grace/cutoffs, scope and synthetic seed. Keep pooled/restricted-capacity validation in one booking owner. T01 remains; overlapping capacity and time boundaries dominate, so no reduction. |
| S01-01 booking/cancel/expiry | 4/6/10 → 4/6/10 | Depends on inventory and joint identity issuance. Customer and receptionist adapters share BOOK and the same ledger/cutoff checks. CANCEL and EXPIRE share release rules with distinct authority/triggers. Book and queue use a shared cursor allocator with typed scopes when needed, not duplicated numbering services. T01/T02/T09 remain; expiry/claim races and rollback are still new. |
| S01-02 authority/encrypted delivery | 5/8/13 → 5/8/13 | Depends on booking/operation contract. Retain S00 staff sessions, current grants and CSRF. New anonymous scope, nonce reservation, AES-GCM, safe receipt/replacement and verified assisted-delivery authorization use one envelope path. No duplicate crypto or staff login path. T06/T07/T09 remain; D02 access and redelivery proof offset any efficiency. |
| S01-03 arrival/walk-in/allocation | 3/5/8 → 3/5/8 | Depends on booked terms, receptionist authority and cursor. Share fact validation/ticket issuance where semantics agree; one claim with frozen date/entitlement and one independent walk-in. New live-claim uniqueness and date-scoped display writes remain. T03/T08 remain; concurrent absent rows and date switches are unproven. |
| S01-03 FIFO and lifecycle | 4/6/10 → 4/6/10 | Depends on admission and counter grants. Reuse StaffDirectory/current authority, compatible catalog and command boundary. New projected policy, constrained assignment, start/complete and D01 timeout/recovery guard. Stable projection/reason shape avoids S02 rework. T04/T05 remain; race and restart behavior warrant unchanged allowance. |
| S01-02/03 minimum UI | 4/6/10 → 4/5/9 | Depends on proven command/query adapters. Reuse layout.html and bundled Bootstrap, group controls in reception/counter workspaces and reuse view fragments across booking/ticket status. One hour of duplicated shell/presentation work removed. Keep private handoff surface, keyboard access, accessible labels/errors, CSRF and safe polling. T06/T08/T10 remain. |
| S01-04 race/fault/runtime closure | 4/7/12 → 4/6/11 | Depends on package checks running as each command lands. FoundationIT provides real MySQL startup, dynamic properties, transaction and MockMvc/CSRF patterns; its private login/container helpers are not currently shared. Where actually reused, use thin test-only helpers for boot, scoped staff/request setup and deterministic clock, then new reservation builders, isolated data, two-connection barriers and fault injection. Share fixture setup across package and final regressions, saving one hour of repeated setup, not assertions. T02–T10 remain; real DB isolation and independent failures still require proof. |
| S01-04 documentation/review | 2/3/5 → 2/2/5 | Link to package evidence as results arrive, record a single acceptance matrix and concise operator walkthrough. Saves one likely hour of recopied evidence while keeping independent review, measured results, challenge evidence and post-S01 estimate. Review/defect uncertainty is unchanged. |
| **S01 total** | **32/50/83 → 32/47/81** | **53-hour allocation** replaces the 56-hour proposal, subject to approval. Retain a six-hour difference between likely S01 work and its planning allocation. |

Apply only additive Flyway versions beginning at V3. Land booking/identity schema in 14A and queue/assignment schema in 14B where dependency ordering permits. Keep approved keys, checks, indexes, FK history and lock anchors. Hold recovery-only and replay-only schema until needed. Use dependencies already in the committed POM, Compose and workflow. Keep internal code small and extract shared helpers only for actual call sites. Reuse the policy projection, ledger, command envelope, credential authority and test fixtures in S02–S06; those baseline estimates already depend on that reuse and remain unchanged.

### Proposed implementation authorization checkpoints

| Package and effort opt/likely/pess; allocation | Scope and dependencies | Gate before next package |
| --- | --- | --- |
| **14A · 15/23/38; 25 h** | S01-01/02 and S01-04 command invariants. Exact S00 base, additive booking/identity Flyway, session/staffing and capacity, advisory catalog, shared booking and staff BOOK, atomic quota/credentials/audit/replay, cancel/expiry, scoped exchange/status and owner replacement. Build D02 authority, private receipt and replay semantics here, including a minimal private presentation adapter if needed to verify it safely. Relevant FR-003/005/009/014, BR-001/002/012/013/014 and AC-14/18/20/25/26. Expected booking, identity, reliability, config, application, web/API and integration tests. | Real MySQL T01/T02/T06/T07/T09 for the 14A commands. Same and changed-key outcomes, revoked/expired secrets, quota and cutoff races, rollback and no scope leakage. Staff route stays inaccessible until recipient verification and safe handoff are verified. |
| **14B · 7/11/18; 13 h** | S01-03 and S01-04 command invariants. 14A accepted first. Add queue/assignment schema, assisted reception workflow wired to 14A delivery, phone-free walk-in, verified check-in, numbering, isolated FIFO Call Next, Start/Complete and D01 reconciliation. FR-004/006/007/010, BR-003/005/010/011/012 and AC-01/03/04/10/13/18. Expected booking/queue/policy/jobs, application command and scoped staff/API adapters. | Real MySQL and scoped HTTP T03/T04/T05/T08 plus relevant T09 fault checks. Verify exact cutoff race, transactionally released occupancy and preserved CLAIMED linkage, role/counter checks, no unarrived/incompatible assignment and exactly one fulfillment. Demonstrate D02 assisted handoff with a synthetic recipient. |
| **14C · 10/13/25; 15 h** | Remaining S01-02/03 interfaces and S01-04 integrated closure. 14A/14B gates complete first. Consolidated Thymeleaf/Bootstrap customer/reception/counter views, safe polling, walkthrough, restart/outage, end-to-end regression, evidence and re-estimate. FR-009/010/011/016, NFR-001/002/004/006/008 and AC-09/10/12/18/21/25/26. Expected web/templates and tests with Compose, docs and evidence. | T10 plus complete mandatory matrix and unchanged S00 regression. Record actual results, authorization and release limits. Strong package-specific security, locking, audit, atomicity and rollback gates have already been applied in 14A/14B. |

### Capacity and forecast proposal

December 5–31 inclusive gives 19 weekdays × 7 plus 8 weekend days × 6 = **181 gross hours**, or **144.8 productive hours** at 80%. This is a full-period ceiling, before any elapsed time, unavailable hours, missing owner review windows and exact cutoff. The original baseline, original remaining allocations and December 31 deadline remain unchanged.

| Remaining work | Optimistic | Most likely | Pessimistic | Planning allocation |
| --- | ---: | ---: | ---: | ---: |
| S00 CI recovery, active handling | 1 | 2 | 3 | 2 |
| S00 integration and stack verification | 1 | 2 | 3 | 2 |
| S01 | 32 | 47 | 81 | 53 |
| S02/S03/S04/S05/S06 | 106 | 106 | 106 | 106 |
| **Total hours** | **140** | **157** | **193** | **163** |
| **Margin vs 144.8 h ceiling** | **4.8 spare** | **12.2 short** | **48.2 short** | **18.2 short** |

S02–S06 retain **22/26/25/14/19 hours** respectively. S06 includes final automation evidence, secure demo, documentation, release checks and challenge submission. Disaggregate its existing 19 hours as 6 for secure deployment and operator guide, 7 for integrated verification, and 6 for evidence/submission, matching S06-01/02/03. Counting CI authoring or submission separately would double-count. The 163-hour allocation is **3 hours below the previous 166-hour proposal**. Its six hours above the most-likely estimate are planning contingency, with no capacity contingency available at the December ceiling.

Human estimates are focused review, implementation, debugging, active verification and evidence work from one developer. Unattended Codex execution and unattended builds/tests do not consume active hours, but may hold a dependent milestone. Active diagnosis is included. Owner review turnaround, hosted verification waiting and support resolution are elapsed dependencies separate from the productive estimates. S00 estimates exclude material fixes after CI. No additional work hours or employer permission are assumed.

### Milestone calendar · capacity ceilings, not commitments

Assumes December 5 start, full original daily availability, approvals at boundaries, a single active work stream, no verification delay, and four hours of S00 handling not yet placed in the date targets. Calendar dates show when allocated work could finish at the earliest under those assumptions. If S00 handling interrupts earlier work, the targets move later. S05 skeleton may be sequenced once S02 comparator interfaces settle, but that doesn't add developer capacity.

| Milestone | Cumulative allocated hours before S00 | Earliest capacity date and dependency |
| --- | ---: | --- |
| Prompt 14A | 25 | Dec 9, after separate implementation approval and exact-S00 branch setup |
| Prompt 14B | 38 | Dec 12, after 14A MySQL/security gates |
| Prompt 14C and mandatory post-S01 re-estimation | 53 | Dec 15, after 14B gates and integrated local verification |
| S02 | 75 | Dec 18, after policy projection and first journey |
| S03 | 101 | Dec 23, after S02 dispatch checks |
| S04 | 126 | Dec 28, after recovery paths and with restore/drill verification |
| S05 | 140 | Dec 31, final scenarios depend on S03/S04 |
| S06 final verification, docs, automation, release and submission | 159 plus 4 S00 | Cannot finish by Dec 31 on this allocation. Only 4.8 h for S06 or S00 remain even under the full ceiling after S05. Release/submission completion requires an approved capacity or scope decision and passing CI. |

Keep S00 remote CI recovery off the local implementation critical path where the stack permits. Its external date is unknown. Required S00 CI, authorized integration, stacked-history reconciliation, independent S01 verification, public release and final submission evidence cannot be scheduled as passed while CI remains blocked. Preserve minimum UI, early integration feedback and evidence reuse. The optimistic 4.8-hour margin cannot absorb a typical bad case or establish deadline feasibility.

**Owner decision remaining.** Choose a realistic allocation/calendar or separately approve a precise P0 change. Obtain actual remaining hours per day, unavailable dates, review windows and exact submission cutoff/timezone before committing to milestone dates. No scope change is proposed here. Once capacity and scope are accepted, separately authorize 14A and the exact-SHA stack switch with the existing planning edits carried forward. Confirm 14B and 14C only at their gates. Re-estimate again after S01 and keep CI mandatory before integration.

## Review sources

- Repository and product: AGENTS.md, README.md, docs/PRODUCT_VISION.md, docs/REQUIREMENTS.md, docs/USER_STORIES.md, docs/MVP_SCOPE.md, docs/ACCEPTANCE_CRITERIA.md, docs/RISK_REGISTER.md and docs/OPEN_QUESTIONS.md.
- Approved planning: docs/planning/APPROVED_ARCHITECTURE_DECISIONS.md, APPROVED_REMAINING_DECISIONS.md, APPROVED_CONFLICT_RESOLUTIONS.md, FINAL_DESIGN_VERIFICATION.md, IMPLEMENTATION_BACKLOG.md and DELIVERY_BASELINE.md.
- Engineering: docs/design/README.md, ARCHITECTURE.md, ENGINEERING_DECISIONS.md, DATABASE_DESIGN.md, API_CONTRACT.md, LIFECYCLE_SPECIFICATION.md, TRANSACTION_PROTOCOL.md, SECURITY_DESIGN.md, SCHEDULING_ENGINE.md, FRONTEND_WORKFLOWS.md, OPERATIONS_AND_RECOVERY.md and TEST_STRATEGY.md.
- Implementation anchors: pom.xml, compose.yaml, .github/workflows/s00-ci.yml, src/main/resources/application.properties and db/migration/V1__foundation.sql and V2__case_sensitive_identifiers.sql under the same resources tree. The reuse review used the committed application structure, DemoBootstrap, SyntheticConfiguration, ConfigurationQueries, StaffAccountRepository, StaffDirectory, StaffSessionFilter, SecurityConfiguration, BinaryUuid, ApiProblems, Thymeleaf templates and FoundationIT. The exact Java and template paths are discoverable in the commit tree.
- Execution record: evidence/03-build/CODEX_PROMPTS.md, CODEX_USAGE.md, DECISION_LOG.md and STAGE_SUMMARY.md. Any historical “pending verification” language in the approved Stage 2 design is read alongside these newer S00 results and does not authorize later-slice work.

## Prompt 14A · implementation checkpoint

The owner approved S01-D04 with 25/13/15 productive hours for 14A/14B/14C and the 163-hour risk-bearing working forecast. The previous 144.8-hour capacity ceiling and 18.2-hour shortfall remain historical planning inputs. This entry preserves the original estimate and D01–D03 boundaries.

| Workstream | Approved trace | Verification in 14A |
| --- | --- | --- |
| A1 · Coordination, outcome and audit | S01-01/02/04, NFR-001/002, BR-010/013/014, FR-011, AC-18/25/26, ED-06/07/12 | T-03/07/12/13/18. Real MySQL contention and rollback, current actor and target before replay, same and changed input, classified fresh retry. |
| A2 · Window inventory and capacity | S01-01, FR-003/014, BR-001/002, AC-14/16/18, P-01, C-01, ED-02/08 | T-01/03/18. Availability and horizon, half-open cutoffs, grace support, shared and restricted counter budgets, last unit. Arrival and dispatch assertions follow the relevant later packages. |
| A3 · Confirm, cancel and expire | S01-01, FR-003/005, BR-002/013, AC-14/18/25, P-03/05, ED-06/07/08 | T-03/07/13/18. Single consumption and release, no reopening, logical expiry ahead of reconciliation, cancel/expire contention. |
| A4 · Anonymous and private authority | S01-02, FR-009, NFR-004, BR-012/013, AC-20/25/26, P-05/06/07, ED-09/10/13 | T-15/16/19. Context and scope checks, exact target, revocation, expiry, CSRF and private error shape. |
| A5 · Temporary encrypted delivery | S01-02/04, FR-009/011, BR-012/013, AC-20/25/26, ED-07/09/12 | T-07/12/15/19. Conditional original receipt, cutoff, wrong/missing key and tamper, quota-neutral replacement, atomic rollback and restart. |
| A6 · Assisted booking and paper handoff | S01-01/02, S01-D02, FR-003/009, BR-002/012/014, AC-18/20/26, ED-09/10/12 | T-15/16/19. Verified physical presence, current receptionist role, operator-private delivery, no phone or account, no duplicate quota. A supervisor must hold the receptionist role to use the approved BOOK route. |
| A7 · Limits and abuse controls | S01-01/02, FR-003/005/009, NFR-004, BR-002/012, AC-18/20/26, P-06, ED-10/13 | T-16/18/19. Scoped business limits, bounded single-instance throttles, current role and private resources. Contexts are not unique human identities. |

Allocation, failures and commands are recorded in the [Stage 3 checkpoint](../../evidence/03-build/STAGE_SUMMARY.md#prompt-14a--window-booking-and-secure-customer-authority). The current [portable private operator guide](../../deploy/README.md) describes synthetic setup; the earlier README section referenced by this historical plan was superseded.

### Prompt 14A.1 · Final authorization review

The ordinary assisted BOOK role boundary remains the one approved in P-06 and the API/security designs. Supervisor-only authority does not grant ordinary BOOK or replay. A supervisor with a current receptionist role may use assisted BOOK in establishment scope. Regressions cover the other single-role denials, stale and refreshed staff after receptionist-role revocation, disablement, cross-establishment attempts, and public-reference use without private authority. This covers the relevant A4, A6 and A7 portions of FR-003, FR-009, BR-012/014, AC-20/26 and T-15/16/19. [Verification evidence](../../evidence/03-build/STAGE_SUMMARY.md#prompt-14a1--final-verification-and-authorization-review)

## Prompt 14B · implementation checklist

| Workstream | Approved trace | Verification anchors |
| --- | --- | --- |
| B1 · Verified arrival and normal claim | S01-03, FR-004/014, BR-001/002/012/015, AC-01/03/14/18, C-01, ED-02/04/06 | T-02/05/13; first valid presence, half-open early and grace, one live claim, quota unchanged. |
| B2 · Phone-free walk-in | S01-03, FR-004/009/014, BR-002/012, AC-11/14/20, ED-02/09/10 | T-01/05/15/17/19; staff authority, compatible staffing, shared cutoff and exact private view. |
| B3 · Display, queue and episode identities | S01-03, FR-004/014, BR-003/012, AC-03/09/18, ED-02/05 | T-05/14; numeric cursors and uniqueness by business date, distinct identities after restart. |
| B4 · Isolated FIFO | S01-03, FR-006/010, BR-003/010, AC-01/04/10, ED-05/06, S01-D03 | T-07/08/17; eligibility and compatibility before common episode age, stable tie-break, reason. |
| B5 · Call and occupancy | S01-03, FR-006/010, BR-010/014, AC-04/05/18, ED-03/06/07 | T-07/12/17; scoped counter, no-selection outcome, one active assignment per counter and ticket. |
| B6 · Start and complete | S01-03/04, FR-007/011, BR-005/013/014, AC-09/10/12/13/18, ED-03/06/07/12 | T-10/12/14/16; scoped operator, exclusive deadline, once-only fulfillment, atomic audit. |
| B7 · Missed-call reconciliation | S01-03/04, FR-007/011, BR-005/013, AC-09/12/13/18, ED-03/06/07, S01-D01 | T-10/12/14; repeat-safe MISSED/SKIPPED, claimed reservation and identities preserved. |
| B8 · Security, idempotency and operational regression | S01-04, FR-002/009/011/016, BR-012/013/014, AC-05/09/12/18/20/25/26, ED-06/07/09/10/12/13/15 | T-07/12/13/14/15/16/17/19/22; scoped replay, rollback, restart, outage and final artifact. |

The 14B local gates passed after correcting the signed-in staff outage response. The final 41 tests, isolated Compose journeys, full two-minute miss, restart and outage checks are recorded with exact report and image evidence. The 14C integration work can reuse these commands, state projections and private handoff APIs. Retain 10/13/25 productive hours and the 15-hour allocation for 14C, awaiting separate authorization. [14B execution evidence](../../evidence/03-build/STAGE_SUMMARY.md#prompt-14b--assisted-arrival-walk-ins-and-fifo-service-lifecycle)

## Prompt 14C · Browser implementation checklist

| Workstream | Approved trace | Verification anchors |
| --- | --- | --- |
| C1 · Window booking and private receipt | S01-01/02, FR-003/009, BR-001/002/012/013, AC-14/20/25, ED-07/09 | T-01/03/07/15/19/22. Advisory availability, committed receipt, original-key retry. |
| C2 · Scoped tracking and cancellation | S01-02, FR-005/009, BR-002/012, AC-14/20/26, ED-09/10/13 | T-15/19/22. Distinct VIEW/MANAGE authority, read-only status and once-only quota release. |
| C3 · Reception lookup and admission | S01-03, FR-003/004/010/014, BR-001/012/014, AC-03/10/11/14, S01-D02 | T-05/16/17/22. Lookup without mutation, explicit presence, phone-free receipt. |
| C4 · Counter lifecycle and deadline | S01-03, FR-006/007/010, BR-003/005/010, AC-04/05/10/13/18, S01-D01/D03 | T-07/10/13/14/17. Current grant, compatible FIFO, original deadline and no implied recovery. |
| C5 · Supervisor/Admin read scope | S00-02 and applicable S01-03, FR-010/017, BR-014, AC-05/26, ED-10 | T-16/17. Supervisor oversight and existing read-only configuration. S04-04 audit/admin mutations remain allocated. |
| C6 · Browser authority, polling and error handling | S01-02/03/04, FR-002/009/010/011, BR-012/013/014, AC-05/12/20/25/26, ED-07/09/10/12/13 | T-12/15/16/17/19. CSRF, no-store, scoped projections, stale handling, no polling writes. |
| C7 · Regression and operational verification | S01-04, FR-016, NFR-001/002/004/008, BR-010/013, AC-09/18/21/25/26 | T-07/10/12/13/14/22. Real MySQL races, restart, outage and final artifact. |
| C8 · Traceability and handoff | S01-04, FR-011/016, NFR-005/007/008, BR-013/014, AC-12/21/27 | T-17/22. Report observed runtime evidence and preserve separate integration and release gates. |

### Post-14C estimate basis

The completed browser adapters, same-origin command client, scoped read views, and isolated operational fixtures are reusable. The prior plan already anticipated reuse, so this checkpoint credits no automatic savings and makes no calendar or scope change. Active human effort was unavailable. Compare actual Maven, Docker and browser elapsed durations separately from the original 15 productive hours.

| Remaining work | Previously approved or planned hours | New optimistic / likely / pessimistic productive hours |
| --- | ---: | --- |
| Prompt 15 review and evidence closeout | Separate approval checkpoint | 2 / 4 / 7 |
| S02 policy and transactional verification | 22 | 16 / 22 / 30 |
| S03 booking and recovery variants | 26 | 19 / 26 / 37 |
| S04 resilience, runtime and recovery | 25 | 19 / 25 / 36 |
| S05 reproducible policy replay | 14 | 10 / 14 / 20 |
| S06 release and challenge verification | 19 | 14 / 19 / 29 |
| S00 closeout | Restored and reconciled | 0 / 0 / 2 for an evidence follow-up if found |
| Total after 14C completion | Future slices previously 106, excluding Prompt 15 | 80 / 110 / 161 |

The largest uncertainties are real concurrency and replay behavior, restore verification, hosted security setup, and owner/review availability. The 144.8-hour ceiling and 18.2-hour gap remain historical. Current confirmed available hours are unknown, so current contingency and shortfall cannot be calculated. Use the owner-confirmed December 31, 2026 deadline, with exact cutoff still unverified. The approved 53-hour S01 allocation and 163-hour risk-bearing forecast remain the reference. Prompt 15 should reconcile real availability and validate the release path before future implementation authorization.

### Local 14C verification outcome

14A and 14B regression assertions remained in place, and the 43-test Maven candidate passed. Isolated Chrome and Compose verification passed the integrated customer and staff journeys, restart, original call deadline and database recovery. The 14C implementation and evidence remain unstaged. Prompt 15 is pending separate owner authorization. No mandatory 14C work remains in the estimate above. [Final tests, runtime results and artifact evidence](../../evidence/03-build/STAGE_SUMMARY.md#prompt-14c--integrated-customer-and-staff-interfaces)

## Prompt 15 · Scope and publication review

The final slice matrix below applies to the S01 portions of the existing P0 requirements. The A1–A7, B1–B8 and C1–C8 checklists above retain the detailed workstream links. Requirements spanning another release slice remain in the approved backlog.

| S01 capability and status | Approved identifiers | Implementing components | Verification and remaining scope |
| --- | --- | --- | --- |
| Window catalog, horizon, capacity, confirmation, cancellation and expiry · IMPLEMENTED_AND_VERIFIED | FR-001/003/005/014, BR-001/002, AC-14/16/18, ED-06/07/08 | WindowInventory, WindowFixture, BookingService, BookingMaintenance, V3 and CommandTransaction | T-01/03/07/13. Real MySQL contention, original cutoff, once-only release, populated upgrade and browser capacity conflict. Sequence mode and replacement remain S03. |
| Staff authentication, resource authority and private VIEW/MANAGE · IMPLEMENTED_AND_VERIFIED | FR-002/009, NFR-004, BR-007/012/014, AC-05/20/26, P-05/P-06, ED-09/10/13 | SecurityConfiguration, StaffSessionFilter, QueueAuthority, CustomerAuthority, CredentialDelivery and BookingThrottle | T-15/16/17/19. Current grants, CSRF, secure session and logout, delivery/revocation, invalid keys and shared HTML/API status limit. No phone or account requirement for customers. |
| Verified arrival, phone-free admission and durable display/queue identities · IMPLEMENTED_AND_VERIFIED | FR-004/010/014, NFR-006, BR-010/011/012, AC-03/10/11/14, ED-02/03, S01-D02 | QueueService, QueueStore, SequenceAllocator, V4 and reception pages | T-05/07/17/22. Claim versus cancellation/expiry, duplicate walk-in, concurrent tokens and observed browser journey. Manual stopwatch evidence for the provisional target is a later demonstration metric. |
| FIFO, counter assignment and lifecycle · IMPLEMENTED_AND_VERIFIED | FR-006/007/010, NFR-003, BR-003/005/010/011, AC-01/02/04/05/07/13, ED-03/05, S01-D01/D03 | DispatchPolicy, FifoPolicy, QueueStore, QueueService, QueueMaintenance, V4 and counter pages | T-07/08/10/12/14. Compatible selection, concurrent calls, deadline and once-only completion. The ARRIVAL_AWARE_FAIR default is preserved. Verified priority and fairness remain S02. |
| Audit, durability, idempotency and shallow health · IMPLEMENTED_AND_VERIFIED | FR-011/016, NFR-001/002, BR-013/014, AC-09/12/18/21, ED-06/07/08/12 | CommandTransaction, CommandRecords, S01 command services and StaffSessionFilter | T-07/12/13/14/15. Fault-injection rollback, durable outcome and restart, full original call cutoff, 503/DOWN readiness and independent 200/UP liveness. Thirty-day default outcome retention and 15-minute credential redelivery. |
| Configuration/oversight and same-origin release foundation · IMPLEMENTED_WITH_LIMITATION | FR-017, NFR-005/007/008, AC-21/25/26/27, ED-01/10/15 | WorkspaceQueries, staff routes and existing Docker, Flyway and CI definitions | T-16/17/22. Scoped read views, V1–V4 and local artifacts exercised. Administrative writes and formal operational audit views remain S04. Exact-SHA CI follows authorized publication. Deployment TLS, backup restoration and release evidence remain explicit gates. |
| Future policy, corrections, recovery and reproducible replay · DEFERRED_APPROVED | FR-008/012/013/015, BR-004/006/008/009/015, AC-06/08/15/17/19/22/23/24, C-01/C-02, ED-04/11/14 | Approved S02–S06 backlog | T-04/06/08/09/11/14/20/21/22 as applicable to future slices. No future workflow enabled here. |

### Remaining effort proposal

Prompt 14C projected 80/110/161 productive hours including 2/4/7 for Prompt 15. The forecast below retires that review work on completion and adds the separately authorized S01 publication and exact-SHA CI evidence leg, which had no explicit line in the prior table. It retains the existing S02–S06 and contingent S00 estimates. This is a remaining-work forecast with no change to the approved 53-hour S01 allocation or 163-hour overall forecast.

| Remaining work | Optimistic / likely / pessimistic productive hours |
| --- | --- |
| S01 staging, commit, branch publication, exact-SHA remote CI and controlled merge review | 2 / 3 / 6 |
| S02 policy and transactional verification | 16 / 22 / 30 |
| S03 booking and recovery variants | 19 / 26 / 37 |
| S04 resilience, runtime and recovery | 19 / 25 / 36 |
| S05 policy replay and metrics | 10 / 14 / 20 |
| S06 release and formal challenge closeout | 14 / 19 / 29 |
| S00 evidence follow-up if needed | 0 / 0 / 2 |
| **Remaining** | **80 / 109 / 160** |

No human productive effort was measured. Runtime and build times are elapsed execution. External CI, review and approval wait times are outside the productive-hour totals. Keep remaining capacity and its shortfall or contingency unquantified until availability and the December 31 cutoff are confirmed. Protect the staging, review and release gates by scheduling those handoffs before the cutoff. Restore, TLS, policy/recovery contention and remote artifact access remain the main uncertainties.

S02 can reuse the coordination barrier, operation envelope, epoch age comparator inputs, dated display cursor, assignment constraints, audit rollback pattern and MySQL/browser workspaces. Preserve category ordering, access and explanation requirements when designing the S02 policy. The future dispatch planner still needs its own contention and pure deterministic tests. Whole-engine fairness, coordination, and replay are separate acceptance work.
