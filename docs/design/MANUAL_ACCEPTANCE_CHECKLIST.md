# QueueNexus manual product acceptance checklist

**Latest reconciliation:** [Prompt 47 owner observations and evidence limits](../../evidence/04-test/PROMPT47_FINAL_RECONCILIATION.md) supersede older `NOT RUN` labels only for the specifically owner-reported steps. Other steps and negative assertions within the same MA scenario remain open. No owner observation alone proves internal atomicity, fairness under competing demand, or exact inventory movement.

**Later presentation candidate:** SA-D106 approved MAN-023 deferral and Prompt 47.1 prepared an inactive corrected candidate for expiry wording, missed-turn progress and business-creation validation. These corrections were verified in isolation; the owner `qn441` environment still runs the prior candidate, so its manual results remain attributed to that version.

This is an owner-executable product review, not a record of tests already passed. Run in the private synthetic local environment described in [LOCAL_ACCEPTANCE_RUNBOOK.md](LOCAL_ACCEPTANCE_RUNBOOK.md). Each result starts **NOT RUN**. Use synthetic customer names and contact data only. Capture screenshots with browser address, private credentials, customer contact data and secrets removed. Keep booking/ticket identifiers in the owner's private notes rather than public evidence.

Requirements and acceptance criteria below are the repository's stable IDs from [REQUIREMENTS.md](../REQUIREMENTS.md) and [ACCEPTANCE_CRITERIA.md](../ACCEPTANCE_CRITERIA.md). The implementation exposes several actions only through same-origin JSON APIs; those rows identify them. Do not simulate business events by editing MySQL.

## Scenarios

### MA-01 — Customer remote booking

- **Trace:** FR-003, FR-014; BR-001/002; AC-03, AC-14, AC-16.
- **Role:** Customer (unauthenticated).
- **Preconditions:** Open synthetic booking inventory; choose an available future session/window.
- **Steps:** Open `/book`; select service, date/session and available window; confirm booking. Where inventory permits, book a second different service on the same date, then try a second booking for the first service/date. Continue with distinct eligible service/date pairs only when checking the active-booking cap. Keep the private receipt locally.
- **Expected:** Each booking is confirmed once with an opaque reference and separate private view/management credentials delivered on the receipt; selected capacity is consumed according to the booking mode. A different service on the same date is allowed when otherwise eligible. A duplicate active service/date is identified separately from the maximum of three active unclaimed bookings; a fourth is rejected with safe, actionable guidance. Capacity exhaustion and a closed booking window have distinct guidance.
- **Capture:** Redacted receipt showing service/window and success; do not capture credentials.
- **Actual result:** **OWNER-REPORTED PARTIAL (December 21, 2026)** — Customer arrival-window and sequence bookings succeeded. Duplicate, maximum-active, exhausted capacity and cutoff browser paths remain unconfirmed. See Prompt 46.3 evidence.

Prompt 34C added regression coverage for the active limit and distinct duplicate-service/date feedback. Manual owner acceptance remains **NOT RUN**; use the approved customer path and never record credential values in screenshots.

The customer flow labels each operating session with its configured booking mode. For `TIME_WINDOW_BASED`, select an available arrival window. For `SEQUENCE_BASED`, choose the operating session; the application uses the session's sole server-provided full-session option and displays the assigned token only after confirmation. The current synthetic bootstrap seeds time-window sessions only, so sequence-mode browser acceptance requires a separately prepared isolated synthetic configuration. Do not modify the persistent owner acceptance setup to create one. Booking mode is a session configuration; FIFO/ARRIVAL_AWARE_FAIR is a separate establishment dispatch policy.

### MA-02 — Customer private status tracking

- **Trace:** FR-009; BR-012; AC-20, AC-26.
- **Role:** Customer (unauthenticated).
- **Preconditions:** A synthetic booking and its status credential from MA-01.
- **Steps:** Open `/access`; choose status credential; enter it in the password field; open the visit. In a separate private session, try another booking identifier without its credential.
- **Expected:** Owner of the credential sees only their visit's private status; an identifier alone or another visit's credential does not disclose it. Private page responses are not cacheable.
- **Capture:** Redacted status page and denied/neutral response; never capture credential or unrelated data.
- **Actual result:** **OWNER-REPORTED PARTIAL (December 21, 2026)** — My Visits displayed distinct reservations and an individual visit status loaded. Cross-tenant and identifier-only denial remain separately evidenced by automated tests, not this owner session.

### MA-03 — Cancellation and replacement booking

- **Trace:** FR-005, FR-009, FR-013; BR-008; AC-14, AC-15.
- **Role:** Customer with management credential.
- **Preconditions:** A still-confirmed, unclaimed synthetic booking; for replacement, an eligible expired/recovery booking.
- **Steps:** Open `/access`, choose management credential, then use the eligible cancellation action or replacement browse/confirm/decline controls on the visit page.
- **Expected:** Only an eligible booking can be cancelled; replacement browsing does not consume capacity, confirmation is linked to the prior booking and obeys the chain limit, and decline is explicit. Repeated cancellation does not release quota twice.
- **Capture:** Redacted status transition and linked replacement confirmation if exercised.
- **Actual result:** **OWNER-REPORTED PARTIAL (December 21, 2026)** — Sequence reservation cancellation returned HTTP 200, persisted in My Visits, and allowance changed 2/3 to 1/3. Capacity release, replacement-booking recovery and repeat cancellation were not owner-confirmed.

### MA-04 — Receptionist walk-in registration

- **Trace:** FR-004, FR-010; NFR-006; AC-10, AC-11.
- **Role:** Receptionist.
- **Preconditions:** Sign in at `/staff/login`; synthetic service/session open.
- **Steps:** From `/staff`, open **Reception** (`/staff/reception`); choose **Admit a walk-in**; select service/session and submit after confirming physical presence. Time from initiation to token issuance separately for AC-11.
- **Expected:** A walk-in is registered without a smartphone, receives a display token and private receipt, and appears in authorized queue views. No medical data is requested.
- **Capture:** Redacted receipt and measured elapsed time with conditions.
- **Actual result:** **OWNER-REPORTED (December 21, 2026)** — In `ac11-ready`, `ac11reception` admitted a phone-free Diagnostic Lab walk-in and issued display number 1; `ac11operator` called it at C1 at 14:57 IST, started and completed service at 14:58, and the counter returned to IDLE. Subsequent Call Next said no eligible customer. Owner reports registration under 30 seconds, without a stopwatch duration. AC-10 end-to-end is owner-reported; AC-11 timing is owner-reported and not independently measured.

### MA-05 — Reservation arrival and check-in

- **Trace:** FR-004, FR-014; BR-001/002; AC-14, AC-16.
- **Role:** Receptionist.
- **Preconditions:** A synthetic confirmed reservation within its valid check-in boundary.
- **Steps:** `/staff/reception` → **Check in a reservation**; look up its booking reference; verify physical presence and submit **Check in**. Do not use a reservation outside its approved timing boundary unless explicitly testing that boundary.
- **Expected:** A valid arrival is admitted once, receives its queue token, and the applicable shared quota changes once; invalid or duplicate check-in is rejected safely.
- **Capture:** Redacted success/status and resulting queue token.
- **Actual result:** **NOT RUN** — Notes/evidence: __________

### MA-06 — Ordinary FIFO dispatch and explanation

- **Trace:** FR-006, FR-010; BR-003/004/010; AC-01, AC-02, AC-04, AC-07.
- **Role:** Counter operator.
- **Preconditions:** At least two compatible checked-in ordinary synthetic tickets; C1/C2 open and authorized to operator.
- **Steps:** Sign in; open **My counters** (`/staff/counters`), choose a counter; use **Call Next** once. Observe the selected ticket and reason; repeat only with a prepared second ticket.
- **Expected:** Selection is from eligible, compatible customers; ordinary ordering is stable FIFO; no active ticket/counter conflict; decision explanation reflects eligibility and ordering.
- **Capture:** Redacted counter status and dispatch explanation.
- **Actual result:** **OWNER-REPORTED PARTIAL (December 21, 2026)** — One authorized call, service start/completion and subsequent no-eligible outcome occurred at C1. The two-ticket FIFO/fairness sequence and explanation assertions were not observed in this owner run.

### MA-07 — Reservation preference

- **Trace:** FR-006; BR-001/003/004; AC-01, AC-06, AC-07.
- **Role:** Receptionist then counter operator.
- **Preconditions:** A verified early reservation and an older ordinary ticket eligible at that same counter, with approved timing conditions met.
- **Steps:** Verify early arrival in `/staff/reception`; after reservation preference is active, call next on a compatible counter. Review the explanation and relevant audit/operational view.
- **Expected:** A reservation cannot dispatch before check-in; preference follows the approved eligibility episode rules and bounded-overtaking protection; the reason is observable.
- **Capture:** Redacted before/after queue view and dispatch explanation.
- **Actual result:** **NOT RUN** — Notes/evidence: __________

### MA-08 — Administrative priority and audit

- **Trace:** FR-002, FR-006, FR-011, FR-017; BR-003/014; AC-05, AC-12, AC-26.
- **Role:** Administrator or authorized supervisor; unauthorized comparison as receptionist/operator.
- **Preconditions:** Eligible synthetic ticket and a policy-approved reason; never use a fabricated clinical emergency.
- **Steps:** Use the authorized priority action exposed by the staff API (`POST /api/v1/staff/tickets/{id}/priority`; inspect the API contract for request fields). Submit with same-origin CSRF token and operation key. Retry as a role without permission.
- **Expected:** Authorized priority change requires the required reason and records actor/action/reason; unauthorized request is rejected with no state change.
- **Capture:** Redacted response and corresponding audit entry; omit identity secrets.
- **Actual result:** **NOT RUN** — Notes/evidence: __________

### MA-09 — Fairness protection under mixed demand

- **Trace:** FR-006; BR-003/004/009; AC-06, AC-17, AC-18.
- **Role:** Supervisor and counter operator.
- **Preconditions:** A deliberately prepared synthetic mix of ordinary demand, eligible reservations and eligible recovery; enough dispatches to observe counters. This is a multi-step scenario; record all IDs privately.
- **Steps:** Dispatch through `/staff/operations` coordinated workflow or counter **Call Next**; inspect each reason and authorized operational data. Compare ordinary ticket eligibility age and bypass count with AC-06/C-02.
- **Expected:** Maximum two qualifying eligible bypasses per ordinary eligibility episode; protected FIFO and recovery counters follow approved rules; retries or failed operations do not add counts.
- **Capture:** Redacted sequence of reasons and final fairness counts.
- **Actual result:** **NOT RUN** — Notes/evidence: __________

### MA-10 — Missed-turn and late-arrival recovery

- **Trace:** FR-007, FR-008, FR-013; BR-005/008/009; AC-13, AC-15, AC-17.
- **Role:** Receptionist then supervisor/operator as permitted.
- **Preconditions:** A synthetic booking/ticket beyond an approved boundary; use a controlled scenario and do not falsify observed times.
- **Steps:** In `/staff/reception`, look up reservation or ticket by booking reference/business date/display number. Use **Admit for late recovery**, **Confirm return** or **Record absence** only when the current state permits it. For customer recovery use `/access` with management credentials.
- **Expected:** Admission/recovery is gated by time and eligibility; missed turn preserves token; preferential recovery thresholds and limits are respected; no automatic repeat of physical service.
- **Capture:** Redacted state transition, reason and audit where applicable.
- **Actual result:** **NOT RUN** — Notes/evidence: __________

### MA-11 — Multi-counter service compatibility

- **Trace:** FR-001, FR-006, FR-010; BR-003/010; AC-02, AC-04.
- **Role:** Counter operator and supervisor.
- **Preconditions:** General Registration and Blood Sample Collection demand; C1 supports both and C2 supports Registration only.
- **Steps:** Use `/staff/counters` to inspect authorized counters; create eligible synthetic demand via customer/reception workflows; dispatch from C1 and C2 or use `/staff/operations` coordinated dispatch.
- **Expected:** Collection is not assigned to C2; compatible work is selected without conflicting active assignments; coordinated dispatch respects compatible capabilities.
- **Capture:** Redacted counter/capability views and assignment reasons.
- **Actual result:** **NOT RUN** — Notes/evidence: __________

### MA-12 — Start and complete service

- **Trace:** FR-007, FR-010; BR-005/011; AC-09, AC-13.
- **Role:** Counter operator.
- **Preconditions:** A ticket assigned to an authorized counter.
- **Steps:** Open that counter page (`/staff/counters/{counter-id}`); select **Start service**, then **Complete service** after the synthetic service interval. Observe status between transitions.
- **Expected:** Only the authorized operator can start/complete within lifecycle deadlines; timestamps and assignment history are recorded; customer status updates without exposing other visits.
- **Capture:** Redacted before/after counter state.
- **Actual result:** **NOT RUN** — Notes/evidence: __________

### MA-13 — Pause and resume a counter

- **Trace:** FR-008; BR-006; AC-02, AC-13.
- **Role:** Counter operator.
- **Preconditions:** Authorized C1 or C2; no active service that would make the requested action invalid.
- **Steps:** Open `/staff/counters/{counter-id}`; select **Pause new calls**, then **Restore counter**. Refresh the counter list between changes.
- **Expected:** Paused counter receives no new assignment; restoration makes it operational again without rewriting completed work.
- **Capture:** Redacted operational status before, during and after.
- **Actual result:** **NOT RUN** — Notes/evidence: __________

### MA-14 — Disruption and interrupted service

- **Trace:** FR-008; BR-006/011; AC-13, AC-19, AC-24.
- **Role:** Operator then supervisor.
- **Preconditions:** Synthetic active assignment; coordinate the demonstration so no physical service is represented as real.
- **Steps:** On counter page use **Close due to disruption** or **Report service interruption** as applicable; then sign in as supervisor and open `/staff/operations` to resolve according to verified synthetic facts.
- **Expected:** Disruption prevents new calls; interrupted service holds occupancy until explicitly resolved; the system does not automatically repeat physical service; the resolution is audited.
- **Capture:** Redacted interruption and resolution state.
- **Actual result:** **NOT RUN** — Notes/evidence: __________

### MA-15 — Supervisor correction and session closing

- **Trace:** FR-011, FR-015, FR-017; BR-011/014; AC-12, AC-19, AC-23.
- **Role:** Supervisor.
- **Preconditions:** Synthetic erroneous record specifically staged for correction, or a session ready for guarded closing. Never invent a real-world event.
- **Steps:** Open `/staff/operations`; use **Correct an unassigned check-in**, **Correct a recorded visit**, or **Session closing** controls only when their checks are met. Supply the observed reason/verification. Session finalization is API-backed where no form is displayed; use `POST /api/v1/staff/sessions/{id}/finalize` only after reviewing blockers and API contract.
- **Expected:** Invalid corrections/finalization are refused; accepted correction preserves physical history and records actor/reason; finalization is repeat-safe and blocked until all required work is resolved.
- **Capture:** Redacted validation/confirmation and audit entry.
- **Actual result:** **NOT RUN** — Notes/evidence: __________

### MA-16 — Outage reconciliation hold

- **Trace:** FR-016; BR-013; AC-21, AC-24.
- **Role:** Supervisor.
- **Preconditions:** Private synthetic environment; perform only a simulated hold/reconciliation, not a real database outage.
- **Steps:** `/staff/operations` → **Outage reconciliation**; inspect current hold. If the controlled demo requires it, declare a hold, record only a synthetic observed event with a unique offline reference, verify it, then release the hold.
- **Expected:** Normal operations are held until the required verification and supervisor release; records are attributable, repeat-safe, and not backdated or invented.
- **Capture:** Redacted hold and audit status. Do not actually stop MySQL during owner acceptance unless separately planned.
- **Actual result:** **NOT RUN** — Notes/evidence: __________

### MA-17 — Staff authorization and account roles

- **Trace:** FR-002, FR-017; BR-014; AC-05, AC-26.
- **Role:** Receptionist, counter operator, supervisor and administrator.
- **Preconditions:** Local role accounts from the protected credentials file.
- **Steps:** Sign in through `/staff/login` as each role. Visit `/staff`, `/staff/reception`, `/staff/counters`, `/staff/operations`, `/staff/admin` as appropriate; attempt one action outside the role's authority; use **Sign out** and verify the session ends.
- **Expected:** Only role-authorized navigation and actions succeed; backend rejects forbidden requests; current role/access status is enforced; logout ends the session.
- **Capture:** Redacted allowed/denied page states and logout. Never capture passwords/session cookies.
- **Actual result:** **NOT RUN** — Notes/evidence: __________

### MA-18 — Administrative configuration and audit history

- **Trace:** FR-001, FR-011, FR-017; BR-014; AC-12, AC-19, AC-26.
- **Role:** Administrator; supervisor for scoped operational audit where authorized.
- **Preconditions:** Signed in; synthetic establishment only.
- **Steps:** `/staff/admin` displays configured counter/service capabilities and retention preview. For mutations, use the documented same-origin APIs `GET/POST /api/v1/staff/admin/config`, `GET /api/v1/staff/admin/audit`, and `GET /api/v1/staff/operations/audit`; consult API contract and send CSRF and idempotency headers. Do not change the approved scheduling policy during acceptance.
- **Expected:** Administrator sees only permitted establishment configuration; audit is scoped and attributed; unauthorized roles cannot read/change administrative data.
- **Capture:** Redacted configuration and audit rows without personal or credential data.
- **Actual result:** **NOT RUN** — Notes/evidence: __________

### MA-19 — Persistence across application restart

- **Trace:** NFR-002; AC-09.
- **Role:** Administrator plus customer/staff participant.
- **Preconditions:** One synthetic booking/ticket with a committed state; note its ID privately.
- **Steps:** Use the runbook's project-scoped `restart` on `app` (or Compose `restart app`); wait until healthy; reload customer tracking and authorized staff counter view.
- **Expected:** MySQL-backed booking, ticket, assignment, recovery/fairness state and audit remain durable; no in-service work is automatically reassigned. Expect a brief ingress 502 during app readiness recovery.
- **Capture:** Redacted before/after state and health status.
- **Actual result:** **NOT RUN** — Notes/evidence: __________

### MA-20 — Full-stack persistence restart

- **Trace:** NFR-002, NFR-007; AC-09, AC-21, AC-27.
- **Role:** Owner/operator.
- **Preconditions:** Synthetic committed booking/ticket; never use private credentials in captured material.
- **Steps:** Stop the Compose project using the runbook (do not add `-v`); verify stopped; start it again with `up -d --wait`; check health and re-open the private status credential in a private browser session.
- **Expected:** The named MySQL volume retains committed synthetic state through container stop/start; app migrations validate the current schema (V20 in the `qn441` owner environment); ingress and readiness recover. This is not the formal isolated backup/restore criterion.
- **Capture:** Redacted `compose ps` health and status page.
- **Actual result:** **NOT RUN** — Notes/evidence: __________

## API-only or limited-interaction capabilities

The UI provides customer booking/tracking, staff sign-in, reception, counter workflow, counter coordination, operational correction, closing, outage reconciliation and V20 tenant administration. The current `/staff/admin` page has forms for business profile, customer policy, services, counters, staff, delegated permissions, operating sessions, inventory, reports, audit and retention preview. Some edge actions remain API-first and require same-origin CSRF and idempotency headers, including priority changes and exact deadline/concurrency/replay checks. AC-04, AC-06, AC-08, AC-18, AC-22, AC-25 and many timing/contention cases require automated or API-driven fixtures and are not fully exercised by this manual browser checklist. Use `docs/design/API_CONTRACT.md`, `SECURITY_DESIGN.md`, and `ACCEPTANCE_CRITERIA.md` before executing those API actions.

## Acceptance record

Owner: __________  Date: __________  Browser/version: __________

Local URL: __________ (`qn441` owner UI candidate: `https://127.0.0.1:18475/`)  Synthetic data confirmed: __________

Unresolved defects, negative results and follow-up actions: __________

## Customer Experience V2 follow-up

These owner-executed checks are additional to MA-01–MA-20. Each starts **NOT RUN**. Use only synthetic information and redact all access credentials from screenshots.

### MA-CX-01 — Landing and responsive booking journey

- **Trace:** FR-003; NFR-003; BR-002; AC-14/16.
- **Role:** Customer (unauthenticated).
- **Preconditions:** Synthetic future inventory available.
- **Steps:** At 360px, 768px and desktop width, open `/`; inspect primary actions and service cards; use **Book a visit**, select service/date/session/window, review and confirm. Use keyboard only for one full pass.
- **Expected:** No horizontal overflow; catalog-derived services and available windows; visible focus and associated labels; only one reservation after confirmation; previous receipt never appears as the current failed outcome.
- **Capture:** Redacted screenshots and viewport/browser version; no credential values.
- **Actual result:** **NOT RUN** — Notes/evidence: __________

### MA-CX-02 — Private receipt and scoped My Visits

- **Trace:** FR-009; NFR-003/004; BR-012; AC-20/25.
- **Role:** Customer with newly issued synthetic private access credentials.
- **Preconditions:** A booking with separately issued VIEW and MANAGE credentials.
- **Steps:** Inspect the success receipt; reveal and copy each private credential only in the labeled disclosure; use the supported access exchange for the intended scope; open `/my-visits`; compare active, maximum and remaining allowance with the booking state.
- **Expected:** Secret details stay collapsed initially and are never in URLs; My Visits lists only resources explicitly authorized to this context; VIEW cannot manage or see management metadata; no-context state is neutral; private response is not cached.
- **Capture:** Redacted receipt/list and allowance only.
- **Actual result:** **NOT RUN** — Notes/evidence: __________

### MA-CX-03 — Customer status and credential replacement

- **Trace:** FR-009/013; NFR-004; BR-008/012/013; AC-20/25.
- **Role:** Customer with MANAGE authority for one synthetic booking.
- **Preconditions:** A booking whose existing management credential can be rotated under current lifecycle rules.
- **Steps:** Open the visit using authorized private access; inspect the lifecycle timeline; request replacement for a selected credential with a supported reason; save the newly delivered private credential; verify the replaced credential no longer works and the new credential works only at its intended scope.
- **Expected:** Status labels reflect supported server state; previous credential is revoked; retry is safe and does not mint duplicates; no credential appears in logs, URL or unrelated visit listing. Lost management access has no customer replacement path. Staff-assisted replacement requires an existing exact private credential and authorized supervisor action; complete credential loss does not permit digital recovery.
- **Capture:** Redacted state and replacement result; never capture either secret.
- **Actual result:** **NOT RUN** — Notes/evidence: __________

MA-B02 (third active reservation confirmation) remains **NOT RUN**. No customer-executed result is inferred from automated tests or the implementation checkpoint.
