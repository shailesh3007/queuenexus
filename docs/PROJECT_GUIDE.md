# QueueNexus project guide

This is the current implementation-oriented entry point. The `docs/design/` set preserves approved Stage 2 design and historical deltas; the [decision register](../evidence/03-build/SAAS_OWNER_DECISIONS.md), [V20 migrations](../src/main/resources/db/migration/), controllers and [release readiness](design/RELEASE_READINESS.md) govern later implementation details. All examples below are synthetic. Public release is not approved.

## Architecture

The single Java 21 Spring Boot process serves JSON APIs and Thymeleaf pages. Packages `platform`, `tenant`, `identity`, `booking`, `queue`, `policy`, `reliability`, `application.query`, `replay` and `web` separate platform authority, tenant resolution, access, intake, operations, decisions, durable outcomes, projections, policy comparison and transport. JPA handles selected entity access; JDBC implements explicit lock-sensitive commands and reports. MySQL/InnoDB is authoritative; Flyway applies V1–V20. Nginx terminates HTTPS. SMTP is optional enquiry delivery, not booking or readiness infrastructure.

```mermaid
flowchart TB
  Browser[Customer / tenant staff / platform browser] --> Proxy[Nginx HTTPS]
  Proxy --> UI[Thymeleaf pages + JSON controllers]
  UI --> Tenant[Tenant routing and current authority]
  Tenant --> Booking[Booking and customer credentials]
  Tenant --> Queue[Queue commands and policy]
  Tenant --> Admin[Platform and tenant configuration]
  Booking --> Records[Durable outcomes / audit]
  Queue --> Records
  Admin --> Records
  Booking --> DB[(One MySQL InnoDB database)]
  Queue --> DB
  Records --> DB
  UI -->|Consented optional enquiry| SMTP[Protected SMTP]
```

Platform administrators use `/platform` and a separate platform session; business routes use `/t/{slug}` and tenant-scoped staff/customer authority. No slug fallback is permitted. Tenant-owned rows carry `est_id` and later migrations add composite tenant relationships. Ceilings bound grants; neither lifecycle nor entitlement grants staff permissions. Current authority is rechecked before replay. Establishment coordination and ordered inventory locks serialize affected commands; decisions, audit, fairness counters and replay outcomes commit together. No lock is held during physical service. See [transaction protocol](design/TRANSACTION_PROTOCOL.md), [SaaS isolation contract](planning/SAAS_TENANT_ISOLATION_CONTRACT.md) and [schema reference](DATABASE_V20_REFERENCE.md).

```mermaid
flowchart LR
  PlatformRealm[Platform session] --> SharedApp[One application]
  TenantA[Tenant A staff and customer contexts] --> SharedApp
  TenantB[Tenant B staff and customer contexts] --> SharedApp
  SharedApp --> Gate[Slug resolution + current realm/grant checks]
  Gate --> Rows[(MySQL rows scoped by est_id and composite keys)]
```

```mermaid
flowchart LR
  Browser[Loopback/private browser] -->|HTTPS| Nginx[Nginx ingress]
  Nginx -->|Internal ingress network| App[Non-root read-only app container]
  App -->|Internal database network| MySQL[(Persistent MySQL volume)]
  App -. Optional protected STARTTLS .-> Mail[Fixed enquiry mailbox]
```

### Business command sequences

```mermaid
sequenceDiagram
  participant C as Customer
  participant A as App
  participant DB as MySQL
  participant R as Reception
  C->>A: Choose tenant service/date/mode
  A->>DB: Read authoritative inventory
  C->>A: Confirm booking with operation key
  A->>DB: Lock business/inventory; validate and commit reservation, quota, outcome
  A-->>C: Private receipt and scoped access
  R->>A: Verify physical arrival and check in
  A->>DB: Lock, claim once, issue ticket and audit
  A-->>R: Queue token
```

```mermaid
sequenceDiagram
  participant O as Counter operator
  participant A as App
  participant DB as MySQL
  O->>A: Call Next at granted counter
  A->>DB: Lock business and eligible state
  A->>A: Apply compatibility, FIFO/preference/recovery and bypass rules
  A->>DB: Commit dispatch explanation, assignment, counters, audit and replay outcome
  A-->>O: Selected ticket or no eligible customer
  O->>A: Start, then complete physical service
  A->>DB: Commit each transition separately
```

```mermaid
sequenceDiagram
  participant O as Operator
  participant A as App
  participant DB as MySQL
  participant S as Supervisor
  O->>A: Called customer absent / service interrupted
  A->>DB: Persist missed or interrupted state and audit
  S->>A: Verify return or reconcile interruption with authority
  A->>DB: Lock and evaluate current recovery gates
  A-->>S: Eligible requeue/denial with reason
```

These diagrams summarize supported command boundaries; detailed eligibility, grace, bypass and compensation rules are in [scheduling](design/SCHEDULING_ENGINE.md), [lifecycle](design/LIFECYCLE_SPECIFICATION.md) and [replay contract](planning/REPLAY_CONTRACT.md). Configured service duration, capacity, staffing and booking mode vary by business. A sequence token is not an appointment time. Demonstration data for Diagnostic Lab is synthetic, not a fixed production rule.

## Local development and configuration

- Prerequisites: Java **21**, included Maven wrapper, Docker Engine/Desktop with Compose v2 for the real-MySQL integration suite, and a local MySQL 8.4-compatible database for app startup. Spring Boot is **4.0.10** and Bootstrap is **5.3.8**, as pinned in `pom.xml`.
- Clone: `git clone https://github.com/shailesh3007/queuenexus.git && cd queuenexus`. The current uncommitted Stage 4/5 work is not represented by a new public commit yet.
- `src/main/resources/application.properties` requires `QUEUENEXUS_DB_URL`, `QUEUENEXUS_DB_USER` and `QUEUENEXUS_DB_PASSWORD`; the production profile imports secret files from `/run/secrets/`. Never place real passwords in a committed environment file or command line. The [deployment runbook](design/DEPLOYMENT_RUNBOOK.md) lists the existing protected file contract and Compose inputs; its infrastructure pins are **not** approved for public release under SD-04.
- Start only with a privately prepared synthetic database and required protected keys. Flyway runs on startup, with `clean` disabled. The [portable private package](../deploy/README.md) provides guarded Compose, synthetic secret preparation, smoke and backup/restore commands. The older local acceptance runbook records a specific private environment. Do not use direct SQL to perform business operations.
- Check `/actuator/health/readiness` and `/actuator/health/liveness` over configured HTTPS. The private deployment has app and MySQL on an internal network with Nginx as ingress. Use `docker compose stop` for a retained local stack; never use `down -v` on an owner environment. Backup/restore, TLS renewal, SMTP and rollback require the protected runbooks and operator authority.

| Configuration area | Actual source and boundary |
| --- | --- |
| Database | `QUEUENEXUS_DB_URL`, `QUEUENEXUS_DB_USER`, `QUEUENEXUS_DB_PASSWORD`; UTC JDBC session, tenant business zone per establishment. |
| Platform/bootstrap | `queuenexus.platform.bootstrap.*`, `queuenexus.bootstrap.*`; protected first-use credentials, no plaintext response. |
| Customer credentials | Protected delivery/fingerprint keys, private scoped grants and replay; missing keys fail closed. |
| Enquiry | `QUEUENEXUS_ENQUIRY_ENABLED` defaults false; SMTP host/port default Gmail 587, mandatory STARTTLS/server identity, protected password/configtree; protected journal and trusted peer required for live delivery. |
| Retention | Tenant customer retention defaults and maintenance are in `application.properties` and V19 code; active obligations, replay, audit and backup copies have distinct lifetimes. |
| Security | CSRF, secure cookies behind HTTPS, no-store private visits, SA-D105 exchange 10/60 and replacement 3/15, plus IP/supervisor limits. |

The private Gmail test delivered one owner-confirmed synthetic enquiry; it is not an instruction to send more. Operational commands and safe rollback are in [operations](design/OPERATIONS_AND_RECOVERY.md), [local acceptance](design/LOCAL_ACCEPTANCE_RUNBOOK.md), [portable package](../deploy/README.md), [deployment](design/DEPLOYMENT_RUNBOOK.md) and [SMTP configuration](design/ENQUIRY_SMTP_CONFIGURATION.md). Portable automation is subject to its recorded focused verification and does not clear release gates.

## Security and privacy

Tenant routing, composite ownership, current permission checks, platform/tenant realm separation, auth-version invalidation, scope-bound private credentials, exact-proof supervisor recovery, CSRF, audit attribution and private/no-store responses protect ordinary paths. Customer fields are tenant-configurable and are not verified identities; contact values must not be used to merge people. Staff-assisted anonymous admission remains possible. Never record customer private credentials, password hashes, contact data, raw backup contents or security ledgers in public documentation. V19 retention is configurable, but active/recovery obligations and protected backups require separate handling. These controls do not establish regulatory compliance, penetration-test clearance or production approval. [Security design](design/SECURITY_DESIGN.md) · [release security assessment](design/RELEASE_SECURITY_ASSESSMENT.md).

## Status and limitations

The private owner environment remains on `prompt46-3-final`; the repository-built `prompt51-final-candidate` is isolated and inactive, and switching the owner environment requires separate authorization. Prompt 51 passed 66 unit plus 150 real-Oracle-MySQL integration tests and the approved 80% core line gate locally. Its exact application image scan with still-current December 23 OS/Java intelligence is 0 Critical/0 High. Earlier 69/69 browser/print, 24/24 replay and 33/33 MT evidence has distinct baselines and was not repeated. [Prompt 51 execution](../evidence/08-automate/PROMPT51_FINAL_REPOSITORY_READINESS.md) and [Test reconciliation](../evidence/04-test/PROMPT47_FINAL_RECONCILIATION.md) preserve attribution. Committed remote CI, independent Mermaid rendering, per-route exhaustive service error review, formal manual acceptance and final approved-infrastructure release verification remain open. [SD-04](../evidence/07-ship/PROMPT50_1_SECURITY_REMEDIATION.md) blocks public release. UrbanGlow's DRAFT/INACTIVE creation and 15-ceiling setup were owner-observed; its remaining walkthrough is paused. SA-D106 defers queue-demand monitoring and cosmetic intermediate-width polish; neither is implemented.

## Synthetic multi-industry configurations

The verified diagnostic demo includes General Registration and Diagnostic Lab in the AC11 owner walkthrough. A salon could configure Haircut, Beard Grooming, Facial and Hair Colouring with different durations, compatible counters, staffing and booking modes. A photography studio could configure portrait sessions as appointments and a separate sequence service. The salon and photography service lists are **illustrative configuration ideas**, not manually verified deployments. Industry-neutral scheduling code does not claim market adoption or customer validation.
