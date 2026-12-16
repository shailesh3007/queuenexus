# QueueNexus SaaS architecture amendment

**Status: architecture direction owner-approved; implementation and migration SQL require separate approval.** This is an append-only scope amendment to the historic single-establishment P0 baseline. It does not claim tenant isolation is implemented.

## 1. Authority, scope and prior decisions

The owner approved SA-D01–SA-D10 on 2026-12-14. These are the canonical SaaS amendment decisions. Prompt 34D.A.3 used SAAS-01–SAAS-20 as proposed requirements and described SD-04/SD-06–SD-10 from older release decisions. There is no identifier equivalence: SA-D04 means separate Platform Super Admin authority; historical SD-04 remains the zero-unresolved-Critical release policy. SD-06–SD-10 retain their existing technology/security/delivery meanings. Historical D/P/C/ED decisions remain in their original records.

| Decision | Approved meaning |
|---|---|
| SA-D01 | One client business maps to one existing establishment; no parent tenant or multi-branch model in competition MVP. |
| SA-D02 | Shared Spring Boot application infrastructure and shared MySQL database. |
| SA-D03 | Same-origin `/t/{slug}` routing; slug selects tenant but does not authorize. |
| SA-D04 | Platform Super Admin authority is separate from tenant admin and operational staff. |
| SA-D05 | Isolation uses trusted tenant resolution, authentication, authorization, scoped queries, service validation, DB constraints and mandatory integration tests. |
| SA-D06 | Client entitlement is activated manually by platform administrators; automated billing is deferred. |
| SA-D07 | V1–V13 contents/checksums preserved; propose new migrations separately for explicit approval. |
| SA-D08 | Multi-branch support and automated billing deferred. |
| SA-D09 | Existing technology/dependency/image versions remain frozen. |
| SA-D10 | Existing booking, scheduling, fairness, recovery, quota, concurrency, idempotency and audit semantics preserved. |

### Historical assumptions explicitly amended

P-09 and the approved delivery baseline assumed one configured establishment per deployment, seeded generic configuration and a single app instance. D-04/BR-010 coordinate transactions per establishment; current controllers resolve one environment-configured establishment. This amendment changes the product scope to multiple client establishments in one shared runtime. It does not rewrite the historical rationale or claim the original architecture was multi-tenant. The one-client/one-establishment mapping preserves the approved coordination and fairness boundary. Multi-branch is deferred, not implicitly represented as supported.

## 2. Target architecture

```text
Public browser
  ├─ /                         QueueNexus marketing (public projection only)
  ├─ /platform/*               separate Platform Super Admin security realm
  └─ /t/{slug}/*               resolved client workspace
       ├─ customer portal      catalog, booking, My Visits, private status
       ├─ client administration profile/config/staff/delegation
       └─ staff operations    reception, counters, supervisor, audit
                 │
                 ▼
Spring Boot modular monolith
  tenant resolver → authentication/current-authority check → scoped services
  existing booking/queue/policy engine (business semantics unchanged)
  scheduled maintenance iterates establishment IDs, per-tenant transactions
                 │
                 ▼
Shared MySQL 8.4.13 / one Flyway history
  establishment = tenant boundary; tenant-keyed rows, scoped queries/FKs
```

Existing Docker Compose already describes one app, MySQL and Nginx (`compose.production.yaml`). Current application reads one `QUEUENEXUS_ESTABLISHMENT_CODE` in `WindowInventory` and `StaffDirectory`, so shared infrastructure is not yet shared-tenant behavior. Proposed tenant resolver must pass immutable establishment scope through every HTTP service/repository call. There is no default-tenant fallback.

### Boundaries

- **Public marketing:** no client directory. Public page exposes QueueNexus product information and only explicitly approved featured-client fields.
- **Platform realm:** creates/activates establishments, delegates bounded permissions, and maintains platform audit. It does not gain implicit customer-credential or tenant-operational access.
- **Tenant realm:** every client page, API, staff session, customer context, report and mutation is scoped to the resolved establishment and revalidated current permissions.
- **Pure policy engine:** remains deterministic Java. Tenant resolution/configuration/persistence stay outside policy code. No rule or replay-contract change is authorized.
- **Database:** shared MySQL; tenant isolation through explicit scope, tenant-composite constraints and real-MySQL negative tests. MySQL native row-level policy is not assumed.

## 3. Approved product requirements

Preserve SAAS-01–SAAS-20 as defined in the assessment catalogue. Detailed current status and links to existing IDs/tests are in [SAAS_TRACEABILITY_AND_ACCEPTANCE.md](SAAS_TRACEABILITY_AND_ACCEPTANCE.md). They cover B2B subscriptions, shared infrastructure, isolation, platform/client administration, onboarding, delegated permissions, configuration, both booking modes, portals, reports, marketing, featured clients and enquiries. QueueNexus is not a marketplace. Client portals do not list unrelated businesses.

The approved architecture does not settle: platform-admin bootstrap/MFA/recovery, subscription suspension consequences, slug rename behavior, exact permission catalogue, support access, mutable setting defaults/effective dates, marketing contact mechanism, data retention/deletion, and assisted credential verification. Those decisions must precede their dependent implementation slices.

## 4. Isolation and persistence direction

The detailed implementation contract is [SAAS_TENANT_ISOLATION_CONTRACT.md](SAAS_TENANT_ISOLATION_CONTRACT.md); migration sequence is [SAAS_MIGRATION_PROPOSAL.md](SAAS_MIGRATION_PROPOSAL.md). V1–V13 are immutable. Key source findings:

- `WindowInventory.establishment()` resolves one global environment-selected row (`src/main/java/io/queuenexus/booking/WindowInventory.java:63-105`). Booking and staff controllers call this selector (`src/main/java/io/queuenexus/web/api/BookingApi.java:106-250`, `StaffOperationsApi.java:65-138`).
- `StaffDirectory.loadUserByUsername` queries within that configured establishment (`src/main/java/io/queuenexus/identity/StaffDirectory.java:19-37`); `StaffPrincipal` captures establishment/current roles, and `QueueAuthority` rechecks them (`identity/StaffPrincipal.java:11-38`, `queue/QueueAuthority.java:18-60`). These are reusable patterns but require request-resolved scope.
- V1 gives service, counter and staff rows `est_id`; V3 gives sessions, reservations, operation outcomes and sequence cursors `est_id`. V3 session-service/inventory and reservation parent FKs are partly bare (`db/migration/V3__window_booking.sql:30-55,86-115`). V4 claim and several ticket/assignment relations similarly depend on bare IDs (`V4__fifo_service_lifecycle.sql:13-100`). V12 includes composite scope for incident/ticket/counter but assignment FK is bare (`V12__offline_reconciliation.sql:17-39`).
- `CommandTransaction` locks one `est_coordination` row (`reliability/CommandTransaction.java:34-54`); `SequenceAllocator` scopes counters by establishment/date (`SequenceAllocator.java:13-36`). Preserve that per-client coordination, not a global lock.
- `QueueMaintenance` and `BookingMaintenance` process only the configured establishment (`queue/QueueMaintenance.java:26-36`, `booking/BookingMaintenance.java:39-57`). Tenant-aware background execution is mandatory.

## 5. Platform, client and operational authority

Platform administrators must use a separate identity, session/authentication realm, routes, current-authority checks, audit and recovery. They may create tenants and set manual entitlement; no tenant operational power or secret access is implied. Client operational roles remain Receptionist, Counter Operator, Supervisor and Administrator. Configuration permissions are distinct, server-enforced and bounded by a platform-delegated ceiling. Client admins cannot create platform identities, cross tenant scope or weaken P0 lifecycle/fairness/audit rules.

A minimal proposal and open decisions are documented in [SAAS_AUTHORIZATION_AND_CONFIGURATION.md](SAAS_AUTHORIZATION_AND_CONFIGURATION.md). Tenant subscription states are not approved by this amendment beyond manual activation. DRAFT/ACTIVE/SUSPENDED is a design proposal only; do not enforce until suspension, existing bookings, in-progress work, access, recovery and reinstatement are explicitly approved.

## 6. Technology and release boundaries

Retain Java 21, Spring Boot 4.0.10, Spring Framework 7.0.11, Security 7.0.9, Tomcat 11.0.27, Hibernate 7.2.25.Final, Flyway 11.14.1, Connector/J 26.10.0, MySQL 8.4.13, Testcontainers 2.0.5, Bootstrap 5.3.8, Thymeleaf, existing digest-pinned Java/Nginx images, Maven and Docker Compose. See `pom.xml`, `Dockerfile`, `compose.production.yaml`, and `docs/design/FRAMEWORK_MIGRATION_33B.md`/`INTEGRATED_VERIFICATION_33D.md` for evidence. No Redis, Kafka, Kubernetes, microservices, separate DB server, billing integration or new frontend framework.

The two unresolved MySQL Critical findings remain release blockers under historical SD-04. No exception or remediation is approved by this architecture amendment. Prompt 34DA1 browser acceptance is still pending; its candidate remains inactive. P0 staff-assisted credential recovery is not implemented.

## 7. Implementation gate

This is an architecture and planning amendment only. SaaS-00 through SaaS-06 in [SAAS_DELIVERY_BASELINE.md](SAAS_DELIVERY_BASELINE.md) are proposed implementation slices. SaaS-01 migration SQL requires a separate reviewed approval. Do not start implementation until the owner resolves the blocking decisions listed in `SAAS_OWNER_DECISIONS.md` and explicitly authorizes SaaS-00/SaaS-01. No secure multi-tenancy or product readiness is claimed.
