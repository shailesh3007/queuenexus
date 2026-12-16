# SaaS tenant isolation contract

**Normative target for future implementation; not yet implemented.** Decision source: SA-D01–SA-D05. One establishment is one tenant. This contract applies to every request, background operation and tenant-owned row in the shared database.

## 1. Tenant context lifecycle

1. Parse the path slug and canonicalize according to the approved slug policy; resolve exactly one active establishment. Unknown, disabled or missing context fails closed. There is no `demo` or first-row fallback.
2. Create an immutable `TenantContext(establishmentId, canonicalSlug, state, correlationId)` at the trusted web boundary. The resolver is the only place mapping slug to ID. Slug is not an authorization credential.
3. Pass the context or its establishment ID explicitly through controller → application service → repository/JDBC method. Tenant-owned APIs without a context are unavailable. Avoid optional/nullable scope parameters and implicit global methods.
4. Authenticate staff in the selected establishment; then compare principal establishment and re-read current account enabled/auth version/roles/grants for every protected request. Customer context/credential checks bind to the same establishment and authorized visit resource. Resource IDs are always looked up with establishment scope.
5. Authorize business role, delegated permission, resource ownership/counter grant and lifecycle before fetching/replaying idempotent outcomes. Tenant B IDs under A produce a safe denial/not-found response with no state disclosure.
6. Clear request context in `finally`; do not store tenant in an unbounded ThreadLocal. If a scoped context carrier is needed for framework code, it must be installed/cleared by a filter and never be sole authority.
7. Async/background work must carry explicit establishment ID from a trusted DB enumeration or durable task record. Missing scope is an error, never a default. Each tenant batch executes under that establishment's `est_coordination` transaction where mutation semantics require it. No tenant context propagates implicitly across thread pools.

## 2. Component/table contract

| Component/table | Current source and behavior | Risk | Required target / DB and tests | Slice |
|---|---|---|---|---|
| Establishment resolution | `WindowInventory.java:63-81`; `StaffDirectory.java:19-37`; controllers call `inventory.establishment()` | Process-wide env chooses one tenant; no request scope | Route resolver, explicit context; active/canonical slug unique; missing/unknown fail closed; MT slug/default tests | SaaS-02 |
| Service/counter/capability | V1 `service`, `counter`, `counter_service`, scoped by est in reads | Some joins rely on globally unique IDs; compatibility PK lacks est | Tenant predicates in all reads/writes; composite keys/FKs; same code allowed in A/B; MT-29/14 | SaaS-01/02/04 |
| Staff/account/roles/grants | V1 account est_id and scoped username; role via staff; staff_counter composite FKs; StaffDirectory/Principal/QueueAuthority | Fixed global login context and coarse roles | Tenant-scoped login/current authority; config grants tied to account+est; composite FKs; MT-03/04/10–13/27/29 | SaaS-01/02/04 |
| Audit | V1 business_audit est_id; `CommandRecords.audit` writes actor/est; StaffAdministration reads est | Existing tenant audit works under global selector; platform events need separate realm | Tenant audit always scoped; separate platform audit target schema/projection; composite actor policy; MT-05/19 | SaaS-01/03 |
| Sessions/staffed intervals/session service/inventory | V3 `operating_session.est_id`; `staffed_interval`, `session_service`, `booking_inventory` lack est and use bare FKs | DB can link tenant A session to tenant B service/counter | Add est scope, `(est_id,id)` unique parents, composite FKs; scope joins/updates; orphan mismatch preflight; MT-14/config | SaaS-01 |
| Context/chain/reservation/quota | V3 context/chain/reservation carry est; reservation references inventory/chain/context with bare FKs; quota derives from reservation | Cross-establishment relationship can pass ID-based integrity; context cookie is global unique | Add tenant composite FKs; explicit context and cookie tenant route policy; quota queries scoped through reservation; MT-01/02/07/14 | SaaS-01/02 |
| Customer credentials/grants/delivery | V3/V4 credential, grant and delivery linked by bare IDs; CustomerAuthority already checks est via reservation/ticket paths | High-value secret authority edges need DB-level same-tenant guarantees | Carry/derive est, composite FKs context/resource/credential/outcome; keep VIEW/MANAGE split and encryption keyring platform-managed; MT-06/07/14 | SaaS-01/02 |
| Idempotency/outcome | V3 `operation_outcome` unique `(est_id, actor_kind, actor_id, operation, client_key)`; CommandRecords queries est | Strong scope, but actor namespace must distinguish platform | Retain key; platform realm actor namespace; current auth before replay; MT-12/15 | SaaS-01/02 |
| Display/token sequences | V3 sequence_cursor `(est_id,kind,scope_day)`; V4 display_issue unique `(est_id,business_date,number)`; SequenceAllocator uses est | Existing semantics are compatible with one-est tenant; any accidental global sequence would serialize/leak | Preserve per-tenant/date uniqueness and lock; cross-tenant same number allowed; MT-16/17 | SaaS-02 |
| Ticket/episodes/claim/dispatch/assignment | V4/V6 mostly est scoped with composite constraints; claim_attempt lacks est; dispatch operation_id and some generated keys globally unique | Bare claim and assignment/dispatch relationships; ensure same tenant | Add tenant scope/composite FKs for claim, ticket/session service, dispatch/assignment and all lineage edges; retain one active ticket/counter invariants; MT-03/14/17 | SaaS-01/02 |
| Fairness/recovery | V6 bypass_event est; V8 missed recovery/recovery_state est; several child references unique IDs | Potential cross-scope links if bad config/import; fairness state must never cross tenant | Composite FKs and scoped snapshots; per-tenant locks/state; unchanged policy semantics; MT-17/23/24 | SaaS-01/02 |
| Reconciliation | V12 incidents/observations est and scoped constraints; assignment FK bare | Cross-tenant assignment reference could pass global ID FK | Add `(est_id,assignment_id)` FK and actor tenant/platform rules; retain one hold per establishment; MT-14/18 | SaaS-01/02 |
| Retention/cleanup | RetentionMaintenance takes est but uses IDs for dependent deletes; one establishment job | Job currently receives one environment establishment; dependent deletes need explicit cross-tenant safe joins | Iterate tenant IDs in bounded batches and per-tenant txn; scope selection/deletes and prove no A cleanup affects B; MT-18/30 | SaaS-02 |
| Reports/dashboard | WorkspaceQueries uses inventory selector and scoped store | Single configured context; report joins need systematic inventory | Require TenantContext and SQL tenant predicates/DTO allowlist; MT-19 | SaaS-02/05 |
| Rate-limit keys | BookingThrottle and LoginThrottle currently use IP/customer/staff identity; context from current establishment | Shared keys might cause cross-tenant interference or weaken per-tenant abuse controls | Include establishment and actor/IP dimension deliberately; platform separate namespace; preserve global edge/IP abuse caps; MT-27 | SaaS-02 |
| Scheduled jobs | QueueMaintenance/BookingMaintenance resolve one establishment | Other tenants not processed, or dangerous global query if naively widened | Enumerate active establishment IDs; bounded per-tenant process, lock, failure isolation and metrics; no arbitrary fallback; MT-18 | SaaS-02 |
| Public promotions/enquiries | No current tenant promotion/enquiry models | Accidental private fields in public projection | Explicit allowlist DTO, consent/publish state, separate platform scope; MT-20/21 | SaaS-05 |

## 3. Query and persistence rules

- Perform a complete inventory of `JdbcTemplate`, Spring Data JPA, native SQL, named queries, retention SQL, report queries, and entity loading. A `WHERE id=?` is not accepted for tenant data unless tenant ownership is independently validated in the same transaction and query path; prefer `WHERE est_id=? AND id=?`.
- All tenant-to-tenant references use composite foreign keys `(est_id,parent_id)` after parent has a matching unique key. Tables that currently infer tenant from a parent should add explicit `est_id` when necessary for safe scoping, indexes and audit.
- Tenant-local natural constraints include usernames, service/counter codes, per-tenant config identifiers, date token sequences and scoped idempotency. Keep globally unique IDs/digests where this is a security benefit, not a substitute for scope.
- Generated active assignment/recovery keys must be reviewed for whether uniqueness is intended globally or per tenant; preserve invariants of one active assignment per ticket/counter. Do not weaken them in migration.
- Query and authorize before returning existence-sensitive information. Management operations validate current roles, counters, tenant, state and version before replaying stored results.
- No cache is currently used as a tenant layer. If caching is added, keys and invalidation include establishment ID; public static assets may remain shared.
- MySQL credentials remain server-side and least privilege. Never rely on database username per tenant or client-supplied tenant IDs as the isolation model.

## 4. Locking, concurrency and jobs

Keep `CommandTransaction`'s short `SELECT est_id FROM est_coordination ... FOR UPDATE` per establishment and existing deterministic lock order. Do not create a global platform lock for tenant operations. Sequence allocation stays per establishment/date. Platform onboarding may lock only the new establishment plus platform idempotency row in a documented order. Cross-tenant operation should run concurrently without shared mutable tenant state.

A scheduled worker enumerates eligible tenants from the platform scope, then invokes one explicit tenant operation at a time or in bounded independent transactions. One tenant failure must not prevent other tenant processing, but must be observable and safely retryable. Reconciliation and retention preserve their current idempotency/audit/hold semantics. Do not process tenant work with missing scope or use a default tenant.

## 5. Security acceptance

MT-01–MT-30 in `SAAS_TRACEABILITY_AND_ACCEPTANCE.md` are mandatory. At minimum, create A and B with colliding natural keys; attempt all reads, writes, credentials, staff operation, config, report, idempotent replay and cross-parent DB writes using B IDs from A. Verify no cross-tenant mutation or information leak. Tests run against real MySQL and are release-blocking. Existing full suite, replay, restore, browser and P0 credential recovery remain required.

## Prompt 35B implementation record

Operational routes use the canonical same-origin /t/{slug} prefix. The servlet filter validates and resolves the slug once and attaches an immutable request attribute. Controllers pass the resolved ID or establishment projection explicitly to services. The filter adapts the servlet context path so Spring Security matchers, Thymeleaf form actions and qn-base links remain tenant relative. Missing and unknown tenant routes deny operational access. Background and async tasks have no inherited tenant context.

See the [35B implementation inventory](../design/SAAS_35B_IMPLEMENTATION_INVENTORY.md) for entry points and aggregate ownership. The historical source descriptions above precede this change.
