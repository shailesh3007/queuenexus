# SaaS authorization, lifecycle and configuration contract

**Design baseline, not implementation.** Approved foundations: SA-D01–SA-D06 and SA-D08. Details marked Owner decision are not authorized by those high-level decisions.

## 1. Identity and authority realms

### Platform realm

Proposed separate `platform_admin` identity and permission records, independent login route/session/cookie, current-authority recheck, CSRF, fixation protection, rate limiting, logout, platform audit and protected bootstrap/recovery. Never model platform super-admin as tenant `StaffRole.ADMINISTRATOR`. Do not make public registration. Do not store initial password/default credential in repo or seed.

Platform permission catalogue proposal:

- `CLIENT_CREATE`, `CLIENT_PROFILE_SET`, `ENTITLEMENT_ACTIVATE`, `CLIENT_ADMIN_BOOTSTRAP`.
- `CONFIG_CEILING_SET` (only after ceiling model approval).
- `FEATURED_CLIENT_PUBLISH` / `FEATURED_CLIENT_UNPUBLISH`.
- `PLATFORM_AUDIT_VIEW`, `PLATFORM_SUMMARY_VIEW` (aggregates only by default).
- No implicit `CUSTOMER_CREDENTIAL_READ`, `CROSS_TENANT_QUEUE_OPERATE`, or raw private-data access.

**Owner decisions:** platform admin bootstrap ceremony, MFA, count/role of platform admins, independent recovery, password/session policy and whether just-in-time support access is needed. No support impersonation is implemented or included by implication.

### Tenant staff realm

Existing operational roles remain tenant scoped: RECEPTIONIST, COUNTER_OPERATOR, SUPERVISOR, ADMINISTRATOR. Existing authority checks in `StaffPrincipal`, `QueueAuthority`, `StaffAdministration.authorize`, `StaffSessionFilter` are reusable, but the request-established establishment must replace the global process setting. Re-read account enabled state, role and auth version per request and before idempotent outcome replay. Revoke rights on the next protected operation; do not silently terminate physical service.

### Customer authority

Anonymous context and opaque VIEW/MANAGE credentials remain separate. A resolved slug never grants access. Tenant ID must agree among cookie/context, credential, visit and request. Display token/UUID is never authorization. Preserve expiry, revocation, encrypted delivery, scope, rate limits, no-store/private and CSRF.

## 2. Delegated configuration permissions

Proposed permission codes (fixed catalogue; actual allocation remains owner-reviewable):

| Permission | Scope |
|---|---|
| `BUSINESS_PROFILE_MANAGE` | Own client display name, timezone effective date, non-sensitive profile |
| `PORTAL_BRANDING_MANAGE` | Approved client logo/colors within safe constraints |
| `SERVICES_MANAGE` | Own services, labels, enablement |
| `SERVICE_DURATION_MANAGE` | Expected duration for future sessions |
| `SESSIONS_MANAGE` | Future operating sessions, session-service availability |
| `ARRIVAL_WINDOW_POLICY_MANAGE` | Window length/alignment for future inventory |
| `BOOKING_MODE_MANAGE` | TIME_WINDOW_BASED/SEQUENCE_BASED per service-session |
| `CAPACITY_MANAGE` | Future caps/quotas subject to already committed capacity |
| `COUNTERS_MANAGE` | Create/update/retire counters subject to active commitments |
| `COUNTER_SERVICE_COMPATIBILITY_MANAGE` | Own compatibility map, with lifecycle lock |
| `STAFF_ACCOUNTS_MANAGE` | Own tenant staff provisioning/disablement |
| `STAFF_ROLE_ASSIGN` | Only tenant operational roles and grants within delegated ceiling |
| `SCHEDULING_POLICY_MANAGE` | Only FIFO/ARRIVAL_AWARE_FAIR; retain active-work guard |
| `OPERATIONAL_REPORTS_VIEW` | Tenant-only reports |
| `TENANT_AUDIT_VIEW` | Authorized tenant audit projection |

Tenant admin permissions are granted by platform ceiling; a tenant admin can grant only a subset assigned to that tenant. No user can alter another tenant or create platform roles. Permission changes are attributed, reasoned, versioned/idempotent/audited as approved. Check current permission on every request. The existing four operational roles remain distinct and are not broadened to configuration authority by name.

**Reduced MVP recommendation:** client admin may provision staff and delegate only the approved operational role/counter combinations; platform operator performs initial configuration. Add a few setting-specific permissions only after all critical isolation tests pass. Rich self-service config is a later slice if time is constrained, but both synthetic configuration profiles must still be created through supported bootstrap/configuration rather than client-specific source.

## 3. Client lifecycle and entitlement

SA-D06 authorizes manual activation only; it does not approve a suspension state machine. Minimal candidate lifecycle for owner decision:

- `DRAFT`: hidden, no customer booking or staff operation; platform onboarding only.
- `ACTIVE`: client portals and configured operations enabled; subscription entitlement manually set by platform admin.
- `SUSPENDED`: proposed state only; block new bookings and ordinary new staff mutations without cancelling confirmed bookings, interrupting service, deleting records or revoking valid view/recovery rights. A defined recovery/operations mode is necessary.

Do not implement automatic expiry. No PAST_DUE/GRACE/closed state is required for competition MVP unless owner approves. Reinstatement must preserve booking/config/audit history. Owner must determine suspension effects on check-in, call-next, in-progress service, cancel/reschedule, credential expiry/replacement, customer visibility and recovery before code. No data deletion at suspension. Retention/export/deletion and customer notice are open policy decisions.

## 4. Configuration contract

The [configuration audit](../design/PRODUCT_CONFIGURATION_AUDIT_34DA1.md) is the source-grounded implementation inventory. Configuration writes must include resolved establishment, current actor permission, expected config version, lifecycle validity, safe value validation, idempotency and required audit in the transaction. Mutations affecting active sessions/commitments remain blocked per current `StaffAdministration.configure` design. New settings should be effective-dated/snapshotted for future session inventory.

Never conflate:

- operating-session duration (business opening span);
- arrival-window duration (customer arrival interval);
- expected service duration (capacity estimate);
- actual service duration (measured start/end).

Expected duration is not a start-time guarantee. A confirmed reservation's terms cannot be retroactively changed. Capacity edits cannot invalidate already-booked demand. Timezone changes cannot reinterpret persisted instants or business dates. Booking modes remain server-configured per service-session. STRICT_PRIORITY remains replay-only.

### Minimum editable scope proposal

1. Client display identity/timezone and safe branding.
2. Services, label, expected duration and enabled state.
3. Future operating sessions, booking mode and arrival-window generation.
4. Future inventory capacity/cutoffs subject to commitments.
5. Counters and compatibility with active-work validation.
6. Staff accounts and role/counter assignment.
7. FIFO or ARRIVAL_AWARE_FAIR where current business rules permit.

For clinic demo, create 30-minute time windows. For synthetic bank, create 10-minute time windows and a sequence-mode session for an appropriate service. Current `WindowFixture` seeds fixed 30-minute TIME_WINDOW_BASED sessions and hardcodes the diagnostic service/counter topology; this must become a validated generic configuration/provisioning mechanism. Do not alter production rules to accommodate fixtures.

## 5. Routes and API proposal (not approved API contract)

| Route | Realm and purpose | Scope/authorization |
|---|---|---|
| `/` | Public QueueNexus marketing | Public static/projected content only |
| `/platform/login` | Platform sign-in | Platform identity only |
| `/platform/clients` | Platform client onboarding/activation | Platform permissions + platform audit |
| `/t/{slug}` | Client portal home | Resolved tenant, public catalog projection |
| `/t/{slug}/book` | Booking journey | Tenant scoped public booking APIs and customer context |
| `/t/{slug}/my-visits` | Private visits | Tenant + context grants/VIEW/MANAGE per visit |
| `/t/{slug}/staff/login` | Tenant staff login | Authenticate within tenant |
| `/t/{slug}/staff/*` | Reception/counter/supervisor workspaces | Current role, tenant, counter, state |
| `/t/{slug}/admin/*` | Client admin/config | Tenant admin plus explicit delegated setting permission |

Tenant-aware API paths can be nested under `/t/{slug}/api/...` or share an explicit server-resolved API convention, but must not rely on `X-Tenant` or arbitrary client ID. Update every `journey.js` fetch/poll URL, form action, route link, CSRF token handling, login success/failure redirect, customer cookie name/path, private caching and rate-limit key. Ensure platform and tenant cookies are isolated by path/name and cannot overwrite or authorize each other. Cross-tenant redirects require fresh tenant authorization. No customer-facing tenant directory.

## 6. Public website, enquiries and promotions

MVP can use a single Thymeleaf marketing page plus feature/industry/how-it-works sections and client login link. Featured-client data is a separate public allowlist: approved name, industry, short description, safe public URL, optional approved asset, order and publication consent/status. Public queries never join operational bookings/staff/config. Fictional businesses are explicitly marked synthetic. No real customer, endorsement or traction claims without consent.

SAAS-18 requires a working enquiry/demo contact. Owner must provide approved contact details or approve a minimal stored inquiry form, fields, notice/consent, rate limit, retention and who can view submissions. No outbound email service is approved, so do not claim delivery. No public contact address should be invented. Unrestricted uploads, CMS, campaign scheduling and paid services are excluded.

## Prompt 34D.A.5 decision consolidation

Owner approval SA-D11–SA-D20 is appended in `evidence/03-build/SAAS_OWNER_DECISIONS.md`. It resolves the high-level decisions previously listed as open: protected configuration platform bootstrap (MFA deferred only locally), lowercase stable slugs, DRAFT/ACTIVE/SUSPENDED, fixed delegated catalogue, safe effective-dated config, no impersonation, supervisor-controlled recovery subject to proof approval, simple contact, consented promotions and a separate exact migration approval gate. The earlier open list is historical; this amendment controls.

The proposed exact slug contract, path/session/lifecycle handling and DRAFT/SUSPENDED operation matrix is in private `CLIENT_LIFECYCLE_AND_AUTHORIZATION.md`. Recommended slug is 3–48 ASCII chars, lowercase `[a-z0-9]` segments separated by single hyphens, no leading/trailing hyphen; onboarding normalizes once, persisted lookup is binary/case-sensitive and canonical-only, reserved names rejected, and rename disabled after ACTIVE. The reserved list and edge-state matrix still require implementation checkpoint confirmation. No tenant fallback is allowed. Tenant session principal binds establishment UUID; separate platform cookie/realm; customer context and credentials bind to establishment and visit. Per-establishment coordination remains authoritative.

Lifecycle: DRAFT blocks public catalog/new booking and ordinary operations, while onboarding/config remains authorized. ACTIVE requires ACTIVE manual entitlement. SUSPENDED blocks new remote booking and walk-in intake and hides promotions; existing check-in, in-progress work, cancellation, private credential/status and lineage-preserving replacement/recovery remain available under existing rules. No record deletion or automatic expiration. Exact DRAFT/SUSPENDED staff login mode for resolving legacy obligations remains an owner clarification. Marketing projections filter by consent, PUBLISHED, and ACTIVE tenant; public fields only.

The full lifecycle matrix, fixed permissions and proposal are review materials; they do not create runtime authorization. Platform bootstrap uses separate platform identity, protected one-time configuration and audit, no hardcoded/default account, no tenant StaffRole reuse and no raw customer-secret access. Public exposure requires a separate auth security review.

## Prompt 35B runtime boundaries

Tenant staff login looks up the normalized username within the resolved establishment. A tenant A principal does not authorize requests or logout at tenant B. Current roles, revision and enabled state are verified before protected requests. Configuration and staff administration writes require an active entitlement, the existing administrator role and the applicable grant within the tenant ceiling. A full platform operator realm and delegation management UI remain later work.

DRAFT tenant routes deny normal access. SUSPENDED tenants keep access for existing obligations under normal credential and staff authorization. New booking and walk-in intake are denied at coordinated command boundaries. Suspended catalog, assisted availability and administrative configuration routes deny access. No automatic state transition, cancellation, or retention policy change was introduced.

### 35C continuation — partial implementation

A separate bounded platform session realm uses `QN_PLATFORM`, independent
CSRF, current enabled/version checks and platform-only logout. Optional
protected bootstrap creates at most one platform account and its audit record.
DRAFT now permits only administrator setup paths and requires current delegated
configuration permissions; operational routes remain denied. Administrative
configuration and audit reads recheck their delegated permissions. Platform
client, entitlement, lifecycle, ceiling and audit APIs are implemented with
transactional platform audit and non-password idempotency. At that checkpoint,
the initial administrator API was unavailable pending provenance and replay
decisions; SA-D40–SA-D46 and the 35C.2 amendment above supersede that status.
These changes are not a public-release authorization.
### 35C.2 platform outcomes and initial administrator

Initial administrator creation uses explicit platform grantor references and
versioned HMAC-SHA-256 request fingerprints. Configure a distinct protected
32-byte keyring and active key; missing historical keys fail closed. Outcomes
expire after 30 days; permanent audit keys prevent reuse and return
`IDEMPOTENCY_KEY_EXPIRED` after expiry or cleanup. Platform actor authorization
is checked before replay. These changes require V18 and isolated verification;
they do not authorize persistent deployment or public release.

The protected configuration names are `QUEUENEXUS_PLATFORM_FINGERPRINT_ACTIVE_KEY`
and `QUEUENEXUS_PLATFORM_FINGERPRINT_KEYS`. The keyring uses comma-separated
`key-id:base64-key` entries. Keep prior key versions until all outcomes using
them have expired; key material must differ from credential-delivery keys.
