# Prompt 35B implementation inventory

## Operational entry points

Routes below are relative to /t/{slug}.

| Method | Path | Scope | Controller |
|---|---|---|---|
| GET | /api/v1/catalog/services | Tenant customer | BookingApi.java |
| GET | /api/v1/catalog/services/{service}/sessions | Tenant customer | BookingApi.java |
| POST | /api/v1/customer/context | Tenant customer | BookingApi.java |
| GET | /api/v1/catalog/sessions/{id}/availability | Tenant customer | BookingApi.java |
| POST | /api/v1/bookings | Tenant customer | BookingApi.java |
| POST | /api/v1/staff/bookings | Tenant staff | BookingApi.java |
| GET | /api/v1/bookings/{id} | Tenant customer | BookingApi.java |
| GET | /api/v1/customer/visits | Tenant customer | BookingApi.java |
| GET | /api/v1/bookings/{id}/replacement-options | Tenant customer | BookingApi.java |
| POST | /api/v1/bookings/{id}/replace | Tenant customer | BookingApi.java |
| POST | /api/v1/bookings/{id}/decline | Tenant customer | BookingApi.java |
| POST | /api/v1/bookings/{id}/cancel | Tenant customer | BookingApi.java |
| POST | /api/v1/staff/bookings/{id}/cancel | Tenant staff | BookingApi.java |
| POST | /api/v1/customer/credentials/exchange | Tenant customer | BookingApi.java |
| POST | /api/v1/customer/credentials/{id}/replace | Tenant customer | BookingApi.java |
| POST | /api/v1/staff/bookings/{id}/check-in | Tenant staff | QueueApi.java |
| POST | /api/v1/staff/bookings/{id}/verify-early | Tenant staff | QueueApi.java |
| POST | /api/v1/staff/bookings/{id}/convert-early | Tenant staff | QueueApi.java |
| POST | /api/v1/staff/bookings/{id}/admit-late | Tenant staff | QueueApi.java |
| GET | /api/v1/staff/tickets/lookup | Tenant staff | QueueApi.java |
| POST | /api/v1/staff/tickets/{id}/return | Tenant staff | QueueApi.java |
| POST | /api/v1/staff/tickets/{id}/absence | Tenant staff | QueueApi.java |
| POST | /api/v1/staff/tickets/{id}/withdraw | Tenant staff | QueueApi.java |
| POST | /api/v1/staff/corrections | Tenant staff | QueueApi.java |
| POST | /api/v1/staff/corrections/{id} | Tenant staff | QueueApi.java |
| GET | /api/v1/staff/sessions | Tenant staff | QueueApi.java |
| POST | /api/v1/staff/sessions/{id}/finalize | Tenant staff | QueueApi.java |
| GET | /api/v1/staff/sessions/{id}/unserved-candidates | Tenant staff | QueueApi.java |
| POST | /api/v1/staff/sessions/{id}/resolve-unserved | Tenant staff | QueueApi.java |
| POST | /api/v1/staff/walk-ins | Tenant staff | QueueApi.java |
| GET | /api/v1/tickets/{id} | Tenant customer | QueueApi.java |
| POST | /api/v1/staff/tickets/{id}/priority | Tenant staff | QueueApi.java |
| POST | /api/v1/staff/counters/{id}/call-next | Tenant staff | QueueApi.java |
| POST | /api/v1/staff/counters/{id}/early-call | Tenant staff | QueueApi.java |
| POST | /api/v1/staff/counters/{id}/state | Tenant staff | QueueApi.java |
| POST | /api/v1/staff/assignments/{id}/interrupt | Tenant staff | QueueApi.java |
| POST | /api/v1/staff/assignments/{id}/release | Tenant staff | QueueApi.java |
| POST | /api/v1/staff/assignments/{id}/resolve | Tenant staff | QueueApi.java |
| POST | /api/v1/staff/dispatch/coordinated | Tenant staff | QueueApi.java |
| POST | /api/v1/staff/assignments/{id}/start | Tenant staff | QueueApi.java |
| POST | /api/v1/staff/assignments/{id}/complete | Tenant staff | QueueApi.java |
| GET | /api/v1/staff/admin/retention | Tenant staff | StaffOperationsApi.java |
| POST | /api/v1/staff/admin/provision | Tenant staff | StaffOperationsApi.java |
| GET | /api/v1/staff/admin/config | Tenant staff | StaffOperationsApi.java |
| POST | /api/v1/staff/admin/config | Tenant staff | StaffOperationsApi.java |
| POST | /api/v1/staff/admin/retention | Tenant staff | StaffOperationsApi.java |
| GET | /api/v1/staff/incidents/current | Tenant staff | StaffOperationsApi.java |
| POST | /api/v1/staff/incidents | Tenant staff | StaffOperationsApi.java |
| POST | /api/v1/staff/incidents/{id}/observe | Tenant staff | StaffOperationsApi.java |
| POST | /api/v1/staff/incidents/{id}/resolve | Tenant staff | StaffOperationsApi.java |
| POST | /api/v1/staff/admin/accounts/{id}/access | Tenant staff | StaffOperationsApi.java |
| GET | /api/v1/staff/admin/audit | Tenant staff | StaffOperationsApi.java |
| GET | /api/v1/staff/operations/audit | Tenant staff | StaffOperationsApi.java |
| GET | /api/v1/catalog/calendar | Tenant customer | WorkspaceApi.java |
| GET | /api/v1/staff/bookings/availability | Tenant staff | WorkspaceApi.java |
| GET | /api/v1/staff/bookings/lookup | Tenant staff | WorkspaceApi.java |
| GET | /api/v1/staff/dashboard | Tenant staff | WorkspaceApi.java |
| GET | / | Tenant portal or platform homepage | Pages.java |
| GET | /demo | Tenant customer | Pages.java |
| GET | /staff/login | Tenant staff | Pages.java |
| GET | /staff | Tenant staff | Pages.java |
| GET | /staff/admin | Tenant staff | Pages.java |
| GET | /book | Tenant customer | JourneyPages.java |
| GET | /access | Tenant customer | JourneyPages.java |
| GET | /my-visits | Tenant customer | JourneyPages.java |
| GET | /booking/{id} | Tenant customer | JourneyPages.java |
| GET | /ticket/{id} | Tenant customer | JourneyPages.java |
| GET | /staff/reception | Tenant staff | JourneyPages.java |
| GET | /staff/counters | Tenant staff | JourneyPages.java |
| GET | /staff/operations | Tenant staff | JourneyPages.java |
| GET | /staff/counters/{id} | Tenant staff | JourneyPages.java |
| POST | /staff/login, /staff/logout | Tenant staff authentication | SecurityConfiguration.java |

Unscoped routes are limited to the platform homepage, shared assets and the existing health policy. The servlet filter rejects unscoped operational entry points. Platform login is deferred. Scheduled queue and booking work use explicit database tenant enumeration. Retention is an authorized tenant operation. Replay is a nonoperational synthetic entry point and does not open a database.

## Persistence ownership

| Owner | Scope and persistence boundary |
|---|---|
| BookingService / WindowInventory / QuotaLedger | Scoped reservations, catalog, sessions, inventory and capacity. Quota locks, balance writes and movement records contain the tenant UUID. |
| VisitChains / SessionStore / RecoveryStore | Replacement lineage, closure and recovery. Dependent IDs come from scoped parents within the coordinated transaction and are constrained by database lineage. |
| SyntheticConfiguration / WindowFixture / StaffBootstrap | Opt-in synthetic bootstrap only. Establishment metadata and mandatory tenant columns are populated. |
| StaffDirectory / StaffAccountRepository / StaffAdministration | Scoped login, account, role and counter grants. Configuration and staff management use current authority and applicable delegated permission. |
| CustomerAuthority / CredentialDelivery | Scoped anonymous context, credentials, grants and envelopes. Keyring and nonce cursor retain their existing infrastructure-wide scope and crypto formats. |
| WorkspaceQueries / ConfigurationQueries | Explicit establishment projections. Private customer DTOs recheck per-visit authority. Staff reports recheck current role and counter scope. |
| QueueAuthority / QueueStore / QueueService | Tenant-scoped queue, ticket, claims, dispatch, assignment, episodes and state transitions. Assignment objects preserve their owning establishment. |
| OfflineReconciliation / ReconciliationGate | Tenant incident, observation, actor and hold checks. |
| BookingMaintenance / QueueMaintenance | Enumerate eligible tenants in canonical ID order. Run bounded workloads with explicit establishment arguments. |
| RetentionMaintenance | Tenant-scoped selection and deletion of the chosen ticket, credential, delivery, audit and idempotency records. |
| CommandTransaction / CommandRecords / SequenceAllocator / DisplayIssues | Keep the existing tenant-specific locks and sequence allocation. Outcomes key by tenant, operation, actor kind, actor UUID and idempotency key. |

Some child queries reference globally unique keys obtained from tenant-scoped parents inside the same coordinated transaction. The ID itself grants no authorization.


## 35B.1 verification status

The existing route and persistence inventory was reconciled against current
source. Representative HTTP integration cases passed for booking and
credentials, same-key outcomes across tenants, staff auth, counter and
assignment scoping, session candidates and audit. An independent two-tenant
background, quota/fairness concurrency and delegation revocation matrix
remains to be verified. This inventory describes implementation boundaries
and does not certify every entry point or join with a dedicated negative test.


## 35B.2 measured coverage

Added five real MySQL tests. They cover four concurrent booking requests
across two one-unit tenants, independent dispatch under a held tenant lock,
independent bypass counters and protected ordinary selection, controlled-time
execution of both scheduled production methods, and delegated permission
revocation with current authorization before replay. Permission fixtures
provision an isolated non-login platform actor and use the existing tenant
admin API. These checks do not implement platform or permission management.


## 35B.5B retention and outage checks

The targeted tenant suite verifies expired versus newly issued delivery
retention, tenant-local durable outcomes, preserved confirmed reservations,
referential links and same-key repeated cleanup. It verifies scoped holds,
foreign staff session, counter, ticket and linked assignment references,
foreign incident and foreign observation references, unaffected tenant
dispatch and preservation of its CALLED assignment. A foreign assignment
is reached only through a foreign ticket/counter in the current API, so the
request is denied before independently exercising an assignment lookup.
Cross-tenant standalone ticket retention protections for nonexpired outcomes
and observation references remain without a dedicated two-tenant case; the
existing single-tenant BookingIT retention suite provides historical coverage.

## 35B.5B.1 acceptance closure

The real-MySQL tenant suite now covers standalone terminal tickets in two
tenants. Authorized repeated retention in tenant A preserves its still-replayable
dispatch outcome and referenced ticket, a separate ticket with resolved offline
observations, and tenant B's ticket, assignment and observation. Referential
integrity is checked after cleanup. This supplements the existing single-tenant
retention regression and the delivery, nonexpired-record and repeated-cleanup
cases recorded above.

The observation API has no assignment-ID request field: its strict request parser
rejects that field. `OfflineReconciliation.observe` derives an active assignment
from the ticket through `QueueStore.activeTicketAssignment`, whose lookup is
scoped by establishment. The tenant suite verifies rejection of a submitted
assignment field and foreign ticket and counter references, no successful
outcome, and preservation of the foreign assignment. Independent assignment-ID
submission is therefore not applicable to this API, rather than an untested
supported operation. The complete targeted tenant suite passed 14 tests with
no failures, errors or skips. This closes these two acceptance items only; the
remaining 35B gates are not implied complete.
# 35C.2 verification boundary

V18 was exercised on isolated pinned MySQL for fresh installation and a
synthetic populated V17 upgrade. Focused platform, tenant, foundation and HMAC
tests passed. Comprehensive original migrated-row preservation, key-rotation
integration, failure injection, full regression, replay, coverage and browser
acceptance remain outstanding; no candidate was activated.
# 35C.3 targeted clearance

Real-MySQL platform HTTP verification exercised historical fingerprint-key
rotation and missing-key denial, current authority before replay, separate
logout, competing platform actors and an injected outcome-write failure with
transaction rollback. V18 grantor, outcome and branding checks passed. A
populated V17 database was upgraded by the application, followed by platform
login, administrator creation, restart and authenticated replay. Comprehensive
original migrated-row preservation, full regression, coverage, replay, browser
acceptance and public-release security gates remain assigned to 35G/Stage 4.

# 35D implementation in progress

Profile/branding persistence, service changes, counter compatibility and
staff-origin delegated permission mutations use the existing tenant authority,
coordination, idempotency and audit boundaries. Service and counter removals
reject unresolved operational obligations. Future session creation now snapshots
service duration, creates time-window or sequence inventory, accepts validated
per-counter staffing intervals, and checks current setup permissions, tenant
ownership and config version. A dedicated real-MySQL API test exercises both
modes and customer bookings. The client admin page wires profile/branding,
services, counters, compatibility, staff provisioning/counter grants, sessions,
inventory, report, audit, delegated permission and scheduling-policy controls to
tenant APIs; current capabilities hide unavailable forms. The session form
supports selected counter intervals and mode-specific cutoffs. Branding uses a
same-origin value-sanitized stylesheet.

Still incomplete: safe edits to existing sessions and inventory/quota capacity,
full two-tenant DRAFT onboarding/configuration/activation proof, a complete UI
for arbitrary counter staffing intervals, and comprehensive focused verification
of all latest additions. The existing staff-provisioning replay limitation remains
tracked. Full 35G and public-release gates remain open.

## Prompt 35D.2 · Configuration completion

Added safe replacement of future, scheduled sessions only when no reservation,
ticket or assignment exists. Session replacement, generated inventory,
staffing, audit and idempotency outcome commit under the tenant coordination
transaction and configuration version. Added mutable future inventory capacity
and suspension with tenant-scoped lookup, optimistic versioning, rejection
below used quota, rejection when customer obligations exist, and a shared
staffed-minute ceiling for capacity increases. The administration page exposes
session replacement, add/remove per-counter staffed intervals, and per-inventory
capacity/suspension controls. Individual profile/branding, service-duration,
counter compatibility and booking-mode controls follow the current delegated
permission set; inventory refreshes after a successful change.

The real-MySQL workflow test provisions two tenants through platform HTTP,
configures both while DRAFT through tenant HTTP, activates them, and books from
TIME_WINDOW_BASED (30-minute windows) and SEQUENCE_BASED inventory. The focused
suite passed 21 tenant integration cases plus the end-to-end workflow case
under `TZ=Asia/Kolkata`, with JDBC explicitly pinned to UTC. A separate test
fixture key collision was corrected by using distinct synthetic key material;
application key validation remains unchanged. Comprehensive browser and
accessibility review, full 35G verification and public-release gates remain
open. The historical 35D.1 incomplete list above is preserved as a checkpoint
record, not current status.

## Prompt 35G verification disposition

The integrated 57-unit/140-real-MySQL regression, coverage gates and 24 replay
outputs passed. The inactive candidate was built and smoke-tested. Comprehensive
original migrated-row comparison remains blocked because its verified protected
V13 baseline/digest evidence is unavailable. Staff provisioning replay was
confirmed to conflict after the provisioned account password changes; it stores
no password-derived fingerprint and does not duplicate the effect. Broader
SA-D41 applicability is not assumed.

## Prompt 35G.2.1 · Tenant provisioning replay

New ADMIN_PROVISION outcomes store a `tenant-provision-hmac-v1` format and
key ID alongside the safe result, with HMAC-SHA-256 in the existing fingerprint
column. The canonical input binds tenant, staff actor, operation, key, username,
role and exact password. Current role and delegated permissions are checked
before replay. The platform fingerprint keyring must be provisioned with an
active protected key for new staff provisioning; missing active or historical
keys fail closed. Legacy outcomes keep their previous BCrypt-based replay
behavior. Existing outcomes for other commands are unchanged. A focused same-key concurrency test passed. Injected rollback verification
of this new path remains pending.

## Prompt 35G.2.2 · Provisioning acceptance verification

Real-MySQL HTTP verification covered rollback and retry, cross-tenant key
isolation, permission and ceiling revocation, disabled actor, expiry cleanup,
and disclosure checks. An expired tenant outcome replays while retained; after
cleanup an identical request is rejected by tenant username uniqueness. This
does not extend the platform-specific expired-key contract to tenant outcomes.
