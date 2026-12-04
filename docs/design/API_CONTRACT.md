# API contract · v1 design

Business operations under `/api/v1`. Pages use the same application services. All DTOs are projections, with UTF-8 JSON for JSON requests and RFC 9457 Problem Details responses using Spring ProblemDetail. Identifiers exposed in URLs are opaque resource IDs or public catalog identifiers and carry no authority. Credentials are submitted only in HTTPS POST bodies, never returned in a URL. [Lifecycle](LIFECYCLE_SPECIFICATION.md) · [Security](SECURITY_DESIGN.md)

**Conventions.** C = anonymous context; V/M = resource-scoped view/manage; R/O/S/A = authorized RECEPTIONIST, COUNTER_OPERATOR, SUPERVISOR, ADMINISTRATOR. R/O counter commands check current counter grant. S/A require current establishment scope, and A needs a separately assigned role for operational dispatch. All business mutations marked K require Idempotency-Key and shared transactional authorization. Exchange, login, logout and context creation use secure session semantics without durable business operation replay. All session-backed mutation routes require CSRF. Dates are ISO local business dates and UTC instants are ISO-8601 with up to six fractional digits. Reject extra or out-of-scope DTO fields, malformed IDs, invalid intervals, and arbitrary ticket selection for Call Next. Response shapes below are contracts, with sample fields rather than persistence entities.

| Method and relative path | Command, actor and scope | Input → output, success and checks | Trace |
| --- | --- | --- | --- |
| POST `/customer/context` | Establish C | Context bootstrap → cookie + CSRF bootstrap, 200. Create/reuse current context under abuse controls. | FR-009, BR-012 |
| GET `/catalog/services`, GET `/catalog/services/{s}/sessions` | Public catalog | Active catalog/date filter → labels, modes and session metadata, 200. No private queue details. | FR-001/003 |
| GET `/catalog/sessions/{id}/availability` | C | Service/date → available option IDs and cutoff times, 200. Advisory, no hold. | FR-003/013 |
| POST `/bookings` | BOOK · C · K | Session/inventory option → BookingReceipt, 201. Revalidate capacity/cutoff and anonymous limits. | FR-003, BR-002 |
| GET `/bookings/{id}`, GET `/tickets/{id}` | V or M for exact target | StatusDTO with own token, status, disruption, permissible next action and safe reason, 200. No sensitive reasons or other identities. | FR-009, NFR-003 |
| POST `/bookings/{id}/cancel` | CANCEL · M · K | Optional bounded reason code → BookingStatus, 200. Eligible unclaimed only. | FR-005 |
| GET `/bookings/{id}/replacement-options` | M | OptionsDTO, 200. Requires eligible expired original, no slot held. | FR-013 |
| POST `/bookings/{id}/replace` | REPLACE · M · K | Valid option → BookingReceipt, 201. Revalidate chain and recovery exclusion. | FR-013, BR-008 |
| POST `/bookings/{id}/decline` | DECLINE · M · K | Acknowledgment → BookingStatus, 200. Original expiry remains. | FR-013 |
| POST `/customer/credentials/exchange` | CREDENTIAL_EXCHANGE · C plus supplied secret | Secret + intended scope → bound scope acknowledgment, 200. No broader grant than credential allows. | FR-009, BR-012 |
| POST `/customer/credentials/{id}/replace` | CREDENTIAL_REPLACE · M on same resource · K | Expected current credential ID, reason and scope → safe record + conditional delivery, 200. No privilege escalation. | FR-009, BR-012/013 |
| POST `/staff/login`, POST `/staff/logout` | Staff session | Username/password or existing session → rotated secure session/new CSRF or session destroyed, 204. Generic login failures. | FR-002 |
| GET `/staff/dashboard` | R/O/S scoped operational view | Session or authorized counter filter → DashboardDTO and revision/time, 200. Limited staff status and reasons. | FR-010 |
| POST `/staff/walk-ins` | WALK · R · K | Service/session and verified presence → TicketReceipt, 201. Ordinary cutoff and valid session. | FR-004/014 |
| POST `/staff/bookings` | BOOK · R · K | Same quota selection on behalf of customer → BookingReceipt, 201. No privileged bypass of capacity. | FR-003 |
| POST `/staff/bookings/{id}/cancel` | CANCEL · R · K | Reason → BookingStatus, 200. Unclaimed only. | FR-005 |
| POST `/staff/bookings/{id}/{action}` | CLAIM, LATE or CONVERT · R · K. Allowed actions `check-in`, `admit-late`, `convert-early` | Verified presence and consent where applicable → TicketReceipt, 201. Original deadlines, exclusivity and admitted state. | FR-004/013/014, BR-015 |
| POST `/staff/bookings/{id}/verify-early` | VERIFY_EARLY · R · K | Staff-verified presence → verified opportunity status, 200. Same date/session, no live admission or quota release. | FR-004/014, BR-015 |
| POST `/staff/counters/{id}/early-call` | EARLY · R/O counter scope · K | Counter path + empty command body → CallResult, 200. Engine selects among previously verified opportunities. If existing eligible demand would be displaced, no early claim. | FR-006/014, BR-015 |
| POST `/staff/tickets/{id}/{action}` | RETURN, ABSENCE or WITHDRAW · R · K. Actions `return`, `absence`, `withdraw` | Verified facts/reason → TicketStatus, 200. Current presence, consent, assignment and eligibility checks. | FR-007/015 |
| POST `/staff/counters/{id}/call-next` | CALL · R/O exact counter · K | Counter path + empty command body → CallResult, 200 for an authorized OPEN idle counter including no eligible customer. Occupied or unavailable counters return 409. No ticket override. | FR-006/010 |
| POST `/staff/dispatch/coordinated` | COORDINATE · S · K | Distinct authorized counter IDs → ordered CallResult list, 200. Same authoritative snapshot then sequential projections. | FR-006, BR-010 |
| POST `/staff/assignments/{id}/{action}` | START, COMPLETE or INTERRUPT · O assigned counter · K. Actions `start`, `complete`, `interrupt` | Expected assignment state and required reason for interrupt → AssignmentStatus, 200. Start cutoff and occupancy checked. | FR-007/008 |
| POST `/staff/counters/{id}/state` | COUNTER_MODE · O pause/open with scope, S close and approved reopen · K | Target operation state and reason → CounterStatus, 200. Existing service controlled separately. | FR-008 |
| POST `/staff/tickets/{id}/priority` | PRIORITY · S · K | Grant/revoke and structured reason → TicketStatus, 200. No arbitrary customer selection. | FR-006/011 |
| POST `/staff/assignments/{id}/release`, POST `/staff/assignments/{id}/resolve` | RELEASE or RESOLVE · S · K | Allowed resolution and reason → AssignmentStatus, 200. Held/interruption flags and physical facts validated. | FR-008/015 |
| POST `/staff/corrections` | REMEDY or CORRECT · S · K | Typed subject, expected current state, verified facts/reason → CorrectionReceipt, 200. No hypothetical events or automatic new work. | FR-011/015, BR-015 |
| POST `/staff/credentials/recovery` | CREDENTIAL_REPLACE or REVOKE · S · K | Identified scope, expected current credential ID where replacing, and verification/reason → RecoveryReceipt, 200. Authorized assisted delivery only. | FR-009/011, BR-012 |
| POST `/staff/incidents`, POST `/staff/incidents/{id}/{action}` | HOLD, OFFLINE_FACT, CLEAR_HOLD · S · K. Actions `observe`, `resolve` | Scope, observed fact/time or resolution → IncidentStatus, 201 for open, 200 otherwise. No historical effect synthesis. | FR-016 |
| POST `/staff/sessions/{id}/resolve-unserved`, POST `/staff/sessions/{id}/finalize` | UNSERVED or FINALIZE · S · K | Explicit target/outcome/reason or finalization reason → SessionStatus, 200. Return C-01 guard counts to authorized supervisor only. | FR-015, BR-011 |
| GET `/staff/audit` | S operational / A admin-security | Filtered cursor and AuditDTO page, 200. Access scope checked per category. | FR-011/017 |
| GET `/staff/admin/config`, GET `/staff/admin/accounts` | A | Scoped read → sanitized config/account DTO, 200. No password/hash secrets. | FR-001/017 |
| POST `/staff/admin/{action}` | ADMIN or CONFIG · A · K. Actions `provision`, `disable`, `roles`, `counter-grants`, `config` | Typed target, version, validated params and reason → AdminReceipt, 201 for provision, 200 otherwise. Preserve active commitments and last admin. | FR-002/017, BR-014 |

Scheduler commands EXPIRE, MISS and SESSION_CLOCK use internal authenticated system context and deterministic operation identity. No public equivalent endpoint.

## Errors, validation and privacy

| Status | Stable error codes and meaning |
| --- | --- |
| 400 | VALIDATION_FAILED for malformed or invalid input. Include safe structured field errors as applicable. |
| 401 | AUTHENTICATION_REQUIRED for missing/expired staff authentication and generic sign-in failure. |
| 403 | ACCESS_DENIED for known action lacking authority or CSRF, without private-target disclosure. |
| 404 | RESOURCE_NOT_FOUND for both absent and unauthorized private resources. Apply equivalent public lookup semantics to rejected private credential exchanges. |
| 409 | BOOKING_QUOTA_EXHAUSTED, BOOKING_WINDOW_CLOSED, RESERVATION_EXPIRED, RESERVATION_ALREADY_CLAIMED, COUNTER_NOT_IDLE, COUNTER_UNAVAILABLE, INVALID_STATE_TRANSITION, IDEMPOTENCY_KEY_CONFLICT, RECOVERY_NOT_ELIGIBLE, SESSION_FINALIZATION_BLOCKED, RECONCILIATION_REQUIRED or CREDENTIAL_VERSION_CONFLICT for endpoint-specific state conflicts. |
| 429 | RATE_LIMIT_EXCEEDED. Return Retry-After if reliably known. |
| 500 | INTERNAL_ERROR for unexpected failures with safe detail and correlation only. |
| 503 | SERVICE_UNAVAILABLE when dependencies or coordination cannot safely produce a response. Return Retry-After when reliable. Recover an uncertain mutation with its original operation key. |

Centralize exception translation and integrate Spring Security AuthenticationEntryPoint and AccessDeniedHandler for API failures. Return type/title/status, safe detail, stable code, correlation identifier and safe structured field errors where applicable. Thymeleaf uses the same application rules and business codes. Use 400 for semantic input constraints independent of stored state and 409 for conflicts with current state. No separate 422 required for P0. Authenticated protected responses are private/no-store. Redact input, secrets, subject details, cross-customer identifiers and backend exception traces. Detailed reasons visible only to appropriate staff.

Illustrative DTOs, with no usable secrets:

```json
{"sessionId":"00000000-0000-4000-8000-000000000101","inventoryId":"00000000-0000-4000-8000-000000000102","serviceCode":"REGISTRATION"}
```

```json
{"bookingId":"00000000-0000-4000-8000-000000000103","status":"CONFIRMED","deadline":"2026-12-10T05:10:00Z","credentialDelivery":"AVAILABLE"}
```

```json
{"counterId":"00000000-0000-4000-8000-000000000104","assignmentId":"00000000-0000-4000-8000-000000000105","displayNumber":12,"reason":"FAIRNESS_PROTECTION","startBefore":"2026-12-10T05:12:00Z"}
```

```json
{"type":"urn:queuenexus:problem:reservation-expired","title":"Reservation expired","status":409,"detail":"The reservation admission window has ended.","code":"RESERVATION_EXPIRED","correlationId":"request-demo"}
```

```json
{"outcome":"NO_ELIGIBLE_CUSTOMER","assignment":null}
```

This is HTTP 200 for an authorized Call Next on an OPEN idle counter. A blocked or occupied counter is a conflict even if no customers are waiting. A credential-bearing receipt has a separate no-store delivery field when both issuance and current replay rules authorize it. It is absent after delivery expiry or revocation. Status polling does not perform maintenance writes. [Credential and idempotency contract](SECURITY_DESIGN.md)
