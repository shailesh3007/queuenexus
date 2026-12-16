# API contract · v1 design

Business operations under `/api/v1`. Pages use the same application services. All DTOs are projections, with UTF-8 JSON for JSON requests and RFC 9457 Problem Details responses using Spring ProblemDetail. Identifiers exposed in URLs are opaque resource IDs or public catalog identifiers and carry no authority. Credentials are submitted only in HTTPS POST bodies, never returned in a URL. [Lifecycle](LIFECYCLE_SPECIFICATION.md) · [Security](SECURITY_DESIGN.md)

**Conventions.** C = anonymous context; V/M = resource-scoped view/manage; R/O/S/A = authorized RECEPTIONIST, COUNTER_OPERATOR, SUPERVISOR, ADMINISTRATOR. R/O counter commands check current counter grant. S/A require current establishment scope, and A needs a separately assigned role for operational dispatch. All business mutations marked K require Idempotency-Key and shared transactional authorization. Exchange, login, logout and context creation use secure session semantics without durable business operation replay. All session-backed mutation routes require CSRF. Dates are ISO local business dates and UTC instants are ISO-8601 with up to six fractional digits. Reject extra or out-of-scope DTO fields, malformed IDs, invalid intervals, and arbitrary ticket selection for Call Next. Response shapes below are contracts, with sample fields rather than persistence entities.

| Method and relative path | Command, actor and scope | Input → output, success and checks | Trace |
| --- | --- | --- | --- |
| POST `/customer/context` | Establish C | Context bootstrap → cookie + CSRF bootstrap, 200. Create/reuse current context under abuse controls. | FR-009, BR-012 |
| GET `/customer/visits` | C plus explicitly bound V/M resource grants | Missing/expired context → 401; valid context → authorized visit projections including configured booking `mode`, plus `active`/`maximum` allowance, 200 (empty list if no bound grants). No customer/context ID input. No credentials or encrypted delivery material. No-store/private. | FR-009, BR-012, NFR-003, AC-20 |
| GET `/catalog/services`, GET `/catalog/services/{s}/sessions` | Public catalog | Active catalog/date filter → labels, modes and session metadata, 200. No private queue details. | FR-001/003 |
| GET `/catalog/sessions/{id}/availability` | C | Service/date → available option IDs and cutoff times, 200. Advisory, no hold. | FR-003/013 |
| POST `/bookings` | BOOK · C · K | Session/inventory option → BookingReceipt, 201. Revalidate capacity/cutoff and anonymous limits. | FR-003, BR-002 |
| GET `/bookings/{id}`, GET `/tickets/{id}` | V or M for exact target | Booking status includes the configured booking `mode`; authorized status also includes own token, disruption, permissible next action and safe reason, 200. No sensitive reasons or other identities. | FR-009, NFR-003 |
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
| POST `/t/{slug}/api/v1/staff/credentials/recovery` | Current supervisor · K | Exact `RESERVATION`/`TICKET`, visit ID, proof credential ID and private credential, same replacement scope, approved reason, customer-request and confirmation flags → protected no-store receipt, 200. Requires the presented active credential bound to this tenant and visit. | FR-009/011, BR-012, SA-D49–51 |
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
| 409 | ACTIVE_BOOKING_LIMIT_REACHED, DUPLICATE_SERVICE_DATE, BOOKING_QUOTA_EXHAUSTED, BOOKING_WINDOW_CLOSED, RESERVATION_EXPIRED, RESERVATION_ALREADY_CLAIMED, COUNTER_NOT_IDLE, COUNTER_UNAVAILABLE, INVALID_STATE_TRANSITION, IDEMPOTENCY_KEY_CONFLICT, RECOVERY_NOT_ELIGIBLE, SESSION_FINALIZATION_BLOCKED, RECONCILIATION_REQUIRED or CREDENTIAL_VERSION_CONFLICT for endpoint-specific state conflicts. |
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

## Customer Visits projection

`GET /customer/visits` derives the anonymous context only from `QN_CUSTOMER`. A missing or expired customer context returns `401 AUTHENTICATION_REQUIRED`; a valid context with no bound VIEW/MANAGE grants receives an empty authorized visit list. It returns only reservations with an unrevoked VIEW or MANAGE credential explicitly bound to that context and still within existing tracking retention; every returned resource is rechecked through the ordinary status authorization. The allowance count is computed by the same `BookingService` active-unclaimed count query as booking enforcement. Credential IDs are projected only when current MANAGE authority is present, to support the existing version-checked replacement endpoint; raw secrets, hashes, and encrypted delivery are excluded. Cookie ownership alone does not grant a visit status or management grant.

Supervisor-assisted replacement is implemented at the tenant-scoped route above. Current supervisor authority and visit-bound credential proof are rechecked within the command transaction before mutation and before replay. VIEW replacement issues VIEW only; a separate MANAGE grant is not revoked by VIEW replacement. Replays require the same authenticated supervisor, original operation binding and presented original proof, which may be revoked only for that already-committed operation; replay returns the encrypted delivery only while its existing delivery window and key remain valid. New operations with revoked proof fail closed. Audit records actor, tenant, visit, reason, proof type/scope, replacement scope, operation and outcome without storing proof contents or raw credentials. If all valid private credentials are lost, digital recovery is denied regardless of anonymous context or public booking information; the booking and its obligations are preserved (SA-D49–51).

## Tenant routing in Prompt 35B

Tenant API paths are mounted at /t/{slug}/api/v1. The relative paths and existing request DTOs above remain in use. The path slug is the tenant selector. Headers, DTO properties, cookies and UUIDs cannot override it. Unknown slugs and unscoped operational paths return unavailable responses. Context cookies use the tenant path. Staff authentication is scoped by tenant UUID, account and current role/revision. CSRF remains mandatory on session-backed mutations.


## Prompt 35B.1 assignment lookup verification

The tenant-scoped assignment start endpoint returns `404 RESOURCE_NOT_FOUND`
for both a foreign assignment UUID and an absent UUID. It produces the same
public problem fields in both cases. A failed request does not advance the
foreign assignment or persist an outcome under the caller tenant's key.
Existing authorization checks still apply to assignments found in the
selected tenant.
# Platform administration continuation

The 35C candidate adds private platform routes for sign-in, sign-out, client
listing and creation, entitlement, lifecycle, permission ceilings and platform
audit. Mutations require the independent platform CSRF token and a UUIDv4
`Idempotency-Key`. Initial client administrator creation records platform-origin
grants and uses versioned keyed fingerprints for durable password-bearing
replay. An expired committed key returns `IDEMPOTENCY_KEY_EXPIRED`. Platform and
tenant sessions are separate. Integrated verification and browser acceptance
remain pending.
# 35D partial tenant administration

The candidate adds tenant-scoped `/api/v1/staff/admin/profile`, `/services`,
`/counters` and `/permissions` operations. Structural writes require current
administrator permissions, an idempotency key and (where applicable) the
current configuration version. Profile branding colors are stored as canonical
hex values but are not yet applied to customer portals. Session, inventory and
complete configuration interfaces remain unimplemented; this is not 35D
development clearance.
# Tenant administration API additions (35D)

Tenant administrators use the authenticated `/t/{slug}/api/v1/staff/admin/*`
boundary. The server derives establishment identity from the resolved tenant
context and checks current ADMINISTRATOR role plus the current permission grant
and platform ceiling on every request. Current endpoints include profile and
branding reads/updates, service and counter reads/updates, staff and effective
capability reads, delegated permission changes, future session and inventory
creation, bounded inventory and aggregate report reads, and administrative
audit. Mutations use the existing Idempotency-Key, tenant coordination,
configuration version, audit, and transaction mechanisms where applicable.

Session creation accepts future operating boundaries, grace support, cutoffs,
allocation percentages, counter staffing intervals, service snapshots, and
either time-window arrival widths plus a configured pre-window booking cutoff,
or sequence booking/admission cutoffs. The
generated inventory remains subject to the existing booking service capacity
and eligibility checks. Branding is exposed only as validated same-origin CSS
custom properties; unset colors retain QueueNexus defaults.

## Public business enquiry (35E)

`POST /api/v1/public/enquiries` accepts a bounded, validated business enquiry
without tenant or platform authentication. Same-origin CSRF remains enabled.
The request cannot choose SMTP headers or recipient. Successful responses are
returned only after the configured mail transport accepts a plain-text message
to the fixed official QueueNexus inbox. `503 ENQUIRY_DELIVERY_UNAVAILABLE`
means delivery could not be confirmed and includes the approved direct-contact
fallback; the server does not automatically retry ambiguous SMTP outcomes.
The endpoint does not persist enquiry content. Live Gmail delivery is not
verified, and the mail feature remains disabled until protected configuration
is provisioned.


### Tenant staff provisioning idempotency (SA-D54–SA-D56)

New staff provisioning outcomes require the protected platform fingerprint
keyring and an active key. They bind the exact request and tenant/staff actor
with a domain-separated HMAC; the private stored result carries the version
and key identifier. Current permissions are checked before replay. Retain old
keys until the corresponding outcomes expire. A missing key or unsupported
format fails closed. Historical outcomes retain their prior behavior, including
a possible conflict after the account password changes. Do not place passwords
or HMAC keys in requests logs or audit attributes.
