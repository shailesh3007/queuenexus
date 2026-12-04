# Architecture · Java 21 modular monolith

**Engineering design for FR-001–FR-017. ED-01 is human-approved.** Use one Maven project unless an approved concrete implementation need emerges. Preserve the [approved stack](../planning/APPROVED_REMAINING_DECISIONS.md), one establishment, one deployable application and one authoritative MySQL/InnoDB database. Synthetic service labels are configured. No clinical triage or payment processing is in P0.

```mermaid
flowchart LR
    C[Customer browser] --> H[HTTPS same-origin application]
    S[Staff browser] --> H
    H --> W[MVC and REST adapters]
    W --> A[Application command and query facades]
    J[Repeat-safe reconciler] --> A
    A --> P[Pure policy evaluator]
    A --> M[(Private MySQL InnoDB)]
    R[Scripted replay process] --> P
    O[Restricted operator] --> H
```

Runtime includes one TLS entry point, one Spring Boot application with server-side staff sessions, and a privately networked MySQL instance with persistent storage. Replay is a separate invocation inside the same codebase and does not use the running web service or database. See [deployment design](OPERATIONS_AND_RECOVERY.md).

| Boundary | Public Java interfaces or contracts | Owns |
| --- | --- | --- |
| Configuration | EstablishmentConfigQueries, ConfigurationCommands | Establishment, service, counter capabilities, mode/policy configuration and structural validation. |
| Booking | BookingCommands, BookingQueries, internal CapacityPort | Operating sessions, inventory, reservation, chains, quota movements. Closure orchestrates with queue through the application facade. |
| Queue | QueueCommands, QueueQueries, internal DispatchProjection | Tickets, presence, assignment, display allocation, eligibility episodes, bypass and recovery. |
| Policy | evaluate(PolicyInput) → Decision; recompute(RecoveryInput) → changes | Pure data and deterministic rule evaluation shared by queue and replay. No database ownership. |
| Identity | Authorize, CustomerCredentialCommands, StaffAdminCommands | Staff, scoped sessions/permissions, anonymous context, credentials and encrypted delivery. |
| Reliability | OperationStore, AuditWriter, ReconciliationCommands | Establishment coordination, durable outcomes, audits, incident holds and scheduler commands. |
| Replay | ReplayRunner and fixture adapter | In-memory projection, phase clock, fixtures and output metrics. No live persistence access. |

```mermaid
flowchart TD
    Web[web] --> App[application]
    Jobs[jobs] --> App
    App --> B[booking]
    App --> Q[queue]
    App --> C[config]
    App --> I[identity]
    App --> R[reliability]
    Q --> P[policy]
    Replay[replay] --> P
    B --> V[shared values]
    Q --> V
    P --> V
    C --> V
    I --> V
    R --> V
```

Proposed package root `io.queuenexus` contains `web/{customer,staff,api}`, `application/{command,query}`, `config`, `booking`, `queue`, `policy`, `identity`, `reliability`, `jobs`, `replay`, and `shared`. Modules keep persistence and implementation packages private by convention. The shared package holds immutable typed IDs, UTC instant/business-date wrappers, `AgeKey`, and business result/error types. It has no service locator or repository. Application coordinators call module ports, and modules do not call their application orchestrator or import another module's repositories. Booking and queue coordinate via the facade for a claim or finalization. HTTP and Spring Security concepts stop at adapters and authorization ports. Translate typed business errors centrally to ProblemDetail. Controllers, schedulers and replay may not mutate tables directly.

For a live call, decode and authenticate, authorize under the establishment lock, load eligible facts and counter compatibility, capture a trusted instant, evaluate the policy, and persist the outcome plus accounting atomically. Coordinated dispatch updates the local projection after each selection. The replay runner constructs the same contract from canonical input events, applies returned effects in memory, and passes an explicit clock. Policy has no direct system clock, HTTP, MVC, security, JPA, JDBC or database access. [Transaction protocol](TRANSACTION_PROTOCOL.md) · [Policy design](SCHEDULING_ENGINE.md)
