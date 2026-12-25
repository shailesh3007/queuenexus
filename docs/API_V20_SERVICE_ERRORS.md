# V20 focused service-level API error review

Source baseline: `cdbd716a97d22f672a86fe9da6995c04a0eb58cb`. Static inspection of the archived Java source; no requests or tests executed for this review. Paths below omit the common `/api/v1` or `/platform/api/v1` prefix; tenant routes retain the `/t/{tenantSlug}` external prefix. This supplement is not an exhaustive runtime contract. A service-thrown status/code is not necessarily the HTTP response unless the applicable handler is established.

## Common conditions

`BusinessProblem.missing()` declares 404 `RESOURCE_NOT_FOUND`; `forbidden()` declares 403 `ACCESS_DENIED`; `conflict()` declares 409 with the supplied code; `unavailable()` declares 503 `SERVICE_UNAVAILABLE`. `BookingErrors` maps these for its listed controllers (BookingApi, QueueApi, WorkspaceApi, StaffOperationsApi, PlatformApi, PublicEnquiryApi), maps binding failures to 400 `VALIDATION_FAILED`, database availability failures to 503 and unexpected runtime failures to 500 `INTERNAL_ERROR`. Current authorization can fail before business validation or replay. `CommandRecords.requireSame` declares 409 `IDEMPOTENCY_KEY_CONFLICT` for changed fingerprints on paths using it. `ReconciliationGate.requireAvailable` declares 409 `RECONCILIATION_REQUIRED` only where invoked. `Tenants.requireIntake` requires active lifecycle and entitlement; `requireSetup` also allows DRAFT. Staff and platform filters can return 403 `PASSWORD_CHANGE_REQUIRED` before controller execution. These conditions are not universal to every route.

## Platform and account operations

| Route(s) | Confirmed conditions / source |
| --- | --- |
| GET platform `/clients`, `/audit`, `/clients/{id}`, `/clients/{id}/ceiling`, `/clients/{id}/featured` | Current platform authority required; client-specific lookups use tenant coordination and can reject absent client. `PlatformClients.current`, `coordination`, `get`, read methods. |
| POST platform client mutations | Shared `PlatformClients.mutation`: invalid random operation key 400; expired key/tombstone 409 `IDEMPOTENCY_KEY_EXPIRED`; different fingerprint 409 `IDEMPOTENCY_KEY_CONFLICT`; data integrity collision 409 `INVALID_STATE_TRANSITION`. Protected fingerprint keys unavailable can yield 503. |
| POST `/clients` | 400 invalid code (3–48, alphanumeric initial), blank or >100 name, invalid slug, zone or policy; policy FIFO or ARRIVAL_AWARE_FAIR. Zone whitespace normalized. `PlatformClients.create`. |
| POST `/clients/{id}/entitlement`, `/lifecycle` | 400 unsupported requested state; 409 `INVALID_STATE_TRANSITION` for deactivating active client without suspension, invalid activation/suspension transition, activation without active entitlement or enabled admin. |
| POST `/clients/{id}/ceiling` | 400 missing or invalid permission set. Removed ceiling permissions remove associated grants. |
| POST `/clients/{id}/admin` | 400 invalid username/password/permission collection; 409 initial admin already exists or client not DRAFT; 403 grants exceed ceiling. |
| POST `/clients/{id}/featured` | 400 incompatible publish/withdraw request or invalid public fields/consent; 403 publication authority restriction. |
| POST platform or staff `/account/password` | `PasswordManagement.platformChange` / `staffChange`: 429 rate limit, 403 stale/disabled authority or incorrect current password, 400 invalid/new password or confirmation. Successful change invalidates session. |
| POST staff `/admin/accounts/{id}/password-reset` | `PasswordManagement.reset`: 400 invalid key/target/password, 403 self reset, missing authority, missing delegated STAFF_ACCOUNTS_MANAGE, disabled or admin target; changed replay 409, unavailable protected replay envelope/key 503. |

**Resolved mapping finding — SA-D122:** `AccountPasswordApi` was omitted from `BookingErrors`' `assignableTypes`. The omission was reproduced through an unhandled `BusinessProblem` during focused HTTP regression testing. The controller was added to the existing advice allowlist. GREEN regression verified HTTP 400 and 403 problem responses, stable codes, no-store headers and correlation IDs across the two-tenant workflow. Other conditional error branches remain source-derived rather than exhaustively HTTP-tested. See [SA-D122 remediation evidence](../evidence/05-review/SA-D122_PASSWORD_API_ERROR_CONTRACT.md).

## Customer booking and credentials

| Route(s) | Confirmed conditions / source |
| --- | --- |
| GET `/catalog/customer-policy`, `/catalog/services`, `/catalog/calendar` | Read projections; no specific business conflict established in these methods. Tenant filter still applies. |
| GET `/catalog/services/{service}/sessions` | 400 date outside booking horizon; 404 unavailable service. `WindowInventory.sessions`, `requireHorizon`. |
| POST `/customer/context` | IP throttle 429; valid context reused or new context created. Returns CONTEXT_READY and cookie/CSRF headers. `BookingApi.context`, `CustomerAuthority.establish`. |
| GET `/catalog/sessions/{id}/availability`, staff `/bookings/availability` | Customer current context required (401), or receptionist authority for staff variant (403); 400 horizon, 404 no matching inventory; existing but nonbookable options filtered, not automatically 409. `WindowInventory.availability`, `bookableOptions`. |
| POST `/bookings`, `/staff/bookings` | `BookingService.book/assist`: intake authority, current context or receptionist; assisted verified presence required (400); IP/actor throttle 429; mismatched inventory/date 404; hold 409; closed window 409 BOOKING_WINDOW_CLOSED; exhausted quota 409 BOOKING_QUOTA_EXHAUSTED; customer-context booking limits 409 ACTIVE_BOOKING_LIMIT_REACHED or DUPLICATE_SERVICE_DATE. Customer capture can yield 400 VALIDATION_FAILED or 409 CUSTOMER_POLICY_CHANGED; replay/key conditions apply. |
| GET `/bookings/{id}`, `/customer/visits`, `/tickets/{id}` | Current context required; scoped authorization enforced for private visits; missing/foreign/ungranted resource denied using missing where applicable; status throttle 429. My Visits lists visible reservations, not all tenant records. `WorkspaceQueries`, `CustomerAuthority`. |
| GET `/bookings/{id}/replacement-options` | Current context and MANAGE scope; 409 INVALID_STATE_TRANSITION if not expired or no replacement allowance; horizon validation and scoped inventory query. |
| POST `/bookings/{id}/replace` | Current context, MANAGE, throttle, replay, reconciliation hold; source must be expired and replacement allowance available (409 INVALID_STATE_TRANSITION); mismatched destination service/date 404; closed window, quota and active-limit conflicts. `BookingService.replaceBooking`. The controller accepts Book but forwards only selection; customer policy/data fields are not forwarded for this command. |
| POST `/bookings/{id}/decline` | Optional empty Decline body; current context, MANAGE, throttle, replay, hold; 409 INVALID_STATE_TRANSITION when source not expired. |
| POST `/bookings/{id}/cancel`, `/staff/bookings/{id}/cancel` | Customer optional Cancel reason defaults to CUSTOMER_REQUEST; staff reason required (400). Current MANAGE or receptionist authority, throttle, replay; unconfirmed/claimed state 409 INVALID_STATE_TRANSITION; expired reservation 409 RESERVATION_EXPIRED. `BookingService.cancel/terminate`. |
| POST `/customer/credentials/exchange` | Context required, IP and context exchange throttle; 404 invalid, wrong-scope, revoked, foreign or out-of-retention credential. `CustomerAuthority.exchange`. |
| POST `/customer/credentials/{id}/replace` | Context, recovery throttle, scoped credential target, version conflict 409 CREDENTIAL_VERSION_CONFLICT; replay and protected delivery conditions. `BookingService.replace`. |
| POST `/staff/credentials/recovery` | Supervisor authority, recovery IP/actor limits, verified customer request and confirmation (400), exact private proof (404 if unavailable), lifecycle restrictions (403), replay and protected delivery. `BookingService.recoverCredential`. |
| POST global `/public/enquiries` | 400 invalid body/honeypot, 429 throttle, 503 ENQUIRY_DELIVERY_UNAVAILABLE when disabled, transport/configuration unavailable or send fails. `PublicEnquirySizeFilter` declares 413 REQUEST_TOO_LARGE for >16 KiB declared length; streamed overflow also has a 413 branch if response not committed. Do not guarantee 413 for every malformed streaming request. |

`LinkedBookingStatus` uses `@JsonUnwrapped` on its booking record (top-level booking status fields rather than nested `booking`). Delivery responses omit null fields and distinguish AVAILABLE/UNAVAILABLE delivery; the staff printable booking/walk-in variants return private HTML, which may contain credentials and must not be logged or shared. Customer capture uses configurable REQUIRED/OPTIONAL/HIDDEN modes, current policy version, valid DOB/email, field bounds and notice acknowledgement. Walk-ins may omit a profile, but policy version is still checked. Check-in, early verification and late admission reuse `AdmissionRequest` but forward admission fields only; walk-in additionally forwards customer capture fields.

## Queue, dispatch and operational commands

| Route(s) | Confirmed conditions / source |
| --- | --- |
| POST staff `/bookings/{id}/check-in` | Receptionist, verified presence (400), scoped matching session/date/service (404), hold, 409 RESERVATION_ALREADY_CLAIMED / RESERVATION_EXPIRED / INVALID_STATE_TRANSITION for invalid admission. `QueueService.claim`. |
| POST staff `/bookings/{id}/verify-early`, `/convert-early`, `/admit-late` | Receptionist, verified presence, matching terms; early verification requires confirmed very-early arrival and not previously verified; conversion requires consent (400), unclaimed before admission and walk-in admission availability; late admission requires permitted recovery window. State violations 409 INVALID_STATE_TRANSITION. |
| POST staff `/walk-ins` | Receptionist, verified presence, intake/session admission, customer capture policy and replay conditions; 409 INVALID_STATE_TRANSITION for unavailable walk-in admission. |
| GET staff `/tickets/lookup`, `/bookings/lookup`, `/dashboard` | Reception/authorized workspace roles; scoped lookup missing 404; booking reference format invalid 400; dashboard counter parameter optional. `WorkspaceApi`, `WorkspaceQueries`. |
| POST staff `/tickets/{id}/return`, `/absence`, `/withdraw` | Receptionist; physical verification or explicit consent 400; ineligible presence change or occupied/nonwaiting withdrawal 409 INVALID_STATE_TRANSITION; replay and hold. |
| POST staff `/tickets/{id}/priority` | Supervisor; inconsistent action/reason 400; already requested state 409 INVALID_STATE_TRANSITION. |
| POST staff `/corrections`, `/corrections/{id}` | `QueueService.remedyClaim/correct`: verified facts and reason, expected ticket/assignment and state checks; invalid remedy/correction state 409; remedy missing presence/reason 400. Exact branches depend on correction kind. |
| GET staff `/sessions`, `/sessions/{id}/unserved-candidates`; POST `/sessions/{id}/finalize`, `/resolve-unserved` | Scoped session access; supervisor mutations. Finalize only closing session with obligations/holds resolved and correct reason; unserved needs closing session and no active assignment; invalid state 409, mismatched ticket/session 404. |
| POST staff `/counters/{id}/call-next`, `/early-call`, `/dispatch/coordinated` | Counter-granted operator/receptionist for individual call; supervisor for coordinated. Distinct nonempty IDs for coordinated (400). Hold; closed/paused counter 409 COUNTER_UNAVAILABLE, occupied 409 COUNTER_NOT_IDLE. No candidate is an outcome rather than necessarily an error. |
| POST staff `/counters/{id}/state` | Supervisor or scoped operator depending on change; invalid/stale state or reason 409 INVALID_STATE_TRANSITION. |
| POST staff `/assignments/{id}/start`, `/complete` | Counter-granted operator; hold, required assignment/ticket state (CALLED or IN_SERVICE respectively), start deadline; 409 INVALID_STATE_TRANSITION, closed counter 409 COUNTER_UNAVAILABLE where checked. |
| POST staff `/assignments/{id}/interrupt`, `/release`, `/resolve` | `operationalAssignment` and `resolveInterrupted`: authority depends on operation; invalid state/reason, missing verified facts, invalid completion time, unavailable resume or requeue facts yield 409 INVALID_STATE_TRANSITION. Resume checks reconciliation availability. |
| GET staff `/incidents/current`; POST `/incidents`, `/incidents/{id}/observe`, `/resolve` | `OfflineReconciliation`: supervisor; duplicate active hold, wrong incident, invalid/conflicting observations or unresolved facts/assignments before release yield 409 INVALID_STATE_TRANSITION. |

## Tenant configuration and administration

All paths below are under `/api/v1/staff`. `StaffAdministration` checks current role/tenant and applicable delegated grants; missing grant yields 403. Mutation replay applies where records are used. Do not infer that administrator role alone grants every operation.

| Route(s) | Confirmed conditions / source |
| --- | --- |
| GET/POST `/admin/customer-policy` | Administrator plus BUSINESS_PROFILE_MANAGE; update validates modes, version, notice identifier (1–32 allowed characters), retention 1–3650 days; stale version 409 CUSTOMER_POLICY_CHANGED. |
| POST `/admin/provision` | STAFF_ACCOUNTS_MANAGE and STAFF_ROLE_ASSIGN; invalid credentials 400, duplicate username 409 INVALID_STATE_TRANSITION, changed replay 409 IDEMPOTENCY_KEY_CONFLICT. |
| GET `/admin/config`, `/admin/profile`, `/admin/services`, `/admin/counters`, `/admin/staff`, `/admin/capabilities`, `/admin/audit`, `/operations/audit` | Read authority checks in corresponding StaffAdministration methods. Staff listing requires STAFF_ACCOUNTS_MANAGE; no blanket mutation error assignment to reads. |
| POST `/admin/profile` | BUSINESS_PROFILE_MANAGE for name, PORTAL_BRANDING_MANAGE for branding; invalid name/color/update flag 400; no change or stale version 409 INVALID_STATE_TRANSITION. |
| POST `/admin/permissions` | STAFF_ROLE_ASSIGN and permission being granted/revoked; invalid permission/target 400, missing target 404, self change/disabled target/already in state 409 INVALID_STATE_TRANSITION. |
| POST `/admin/services` | SERVICES_MANAGE or SERVICE_DURATION_MANAGE as applicable; invalid label/duration/details 400; stale version, duplicate code or outstanding obligations before disable 409 INVALID_STATE_TRANSITION; missing service 404. |
| POST `/admin/counters` | Applicable counter/configuration grants; invalid action/details 400; missing counter 404; stale version, duplicate code, existing obligations or duplicate compatibility state 409 INVALID_STATE_TRANSITION. |
| GET `/admin/reports`, `/admin/inventory` | OPERATIONAL_REPORTS_VIEW / CAPACITY_MANAGE respectively; invalid range 400; max inclusive range 93 / 14 days respectively. |
| POST `/admin/inventory` | CAPACITY_MANAGE; invalid change 400; missing inventory 404; stale version, nonfuture inventory, capacity below used quota, obligations or insufficient staffed budget 409 INVALID_STATE_TRANSITION. |
| POST `/admin/sessions`; PUT or POST `/admin/sessions/{sessionId}` | SESSIONS_MANAGE, COUNTERS_MANAGE, CAPACITY_MANAGE, BOOKING_MODE_MANAGE and ARRIVAL_WINDOW_POLICY_MANAGE when applicable. Invalid times, cutoff, allocation, duplicate services, overlapping staffed intervals or invalid mode/window 400; arrival window 1–240 minutes, cutoff 0–1440 minutes. Missing open counter/enabled service 404; stale version, duplicate session, nonfuture edit, obligations, incompatible/insufficient staffed capacity 409 INVALID_STATE_TRANSITION. |
| POST `/admin/config` | `StaffAdministration.configure`: invalid structural change, stale version or active commitments 409 INVALID_STATE_TRANSITION; missing counter 404 where updated. |
| POST `/admin/accounts/{id}/access` | `StaffAdministration.change`: missing target 404; mismatched action/reason/scope, invalid grant target, removing final administrator or authority already unavailable 409 INVALID_STATE_TRANSITION. |
| GET/POST `/admin/retention` | `RetentionMaintenance.preview/clean` authority; mutation requires verified confirmation (409 INVALID_STATE_TRANSITION in controller), replay and reconciliation availability. |

## Remaining boundaries

The tables above supplement the 91-route inventory with operation-family conditions. They do not prove exhaustive call-graph reachability, complete nested serialization, security-filter ordering, exact status precedence or runtime behavior of every branch. In particular the staff password advice coverage finding remains open, and generated reference scripts may overwrite manual table edits if rerun. Review those generators before regeneration. No source changes, new tests or public-release clearance are implied.
