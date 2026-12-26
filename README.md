# QueueNexus

**Less Waiting. Fairer Queues. Smarter Service.**

QueueNexus is a configurable, multi-tenant queue and appointment orchestration platform for service businesses. It coordinates remote reservations and walk-ins with available staff and compatible counters, then explains each dispatch decision. A diagnostic-centre configuration is the synthetic demo; salons, photography studios and retail desks are illustrative configurations of the same general product. QueueNexus does not perform medical triage, diagnosis or clinical decision-making.

## Why it exists

Customers face uncertain waits, early or late arrival, missed calls and interrupted visits. Staff must reconcile appointments with walk-ins, avoid sending work to an incompatible counter, and keep ordinary customers from being overtaken indefinitely. Different businesses need different services, durations, sessions, capacity and booking modes without changing the scheduling engine.

## Implemented capabilities

- **Businesses and staff:** Platform onboarding; DRAFT/ACTIVE/SUSPENDED lifecycle and separate manual entitlement; tenant branding and public promotion with consent; fixed permission ceilings, explicit grants, roles, counter assignments, password change/reset and tenant-scoped reports/audit.
- **Booking and visits:** Tenant-authoritative service/date/inventory selection; arrival-window and sequence modes; walk-in and staff-assisted admission; check-in; private status and management credentials; My Visits, cancellation and bounded replacement; configurable customer information capture and retention.
- **Operations:** FIFO or arrival-aware fair dispatch, compatible counters, bounded overtaking, verified priority, missed-turn and late-arrival recovery, interruption reconciliation, outage hold and controlled session closing. Commands use durable idempotency outcomes and explainable decisions.
- **Contact:** Optional, protected SMTP business enquiry with consent and bounded, restart-safe throttling.

These are implemented capabilities, not a claim that every manual or release gate has passed. See the [known limits](docs/PROJECT_GUIDE.md#status-and-limitations).

## Technology

Java 21; Spring Boot **4.0.10** with Spring Security, MVC, JPA and JDBC; MySQL **8.4**/InnoDB; Flyway **V1–V20**; Maven; Thymeleaf, Bootstrap **5.3.8** and JavaScript; Docker Compose and Nginx; JUnit, Testcontainers and GitHub Actions. The implementation is a single modular monolith and one authoritative database. Redis, Kafka, Kubernetes and microservices are not part of this MVP. Exact image digests and release limitations are tracked in [release readiness](docs/design/RELEASE_READINESS.md), not inferred from the version names above.

```mermaid
flowchart LR
  Customer[Customer browser] --> HTTPS[Nginx HTTPS]
  Staff[Staff browser] --> HTTPS
  Platform[Platform administrator] --> HTTPS
  HTTPS --> App[Java 21 modular monolith]
  App --> DB[(MySQL / Flyway V20)]
  App -->|Optional enquiry only| SMTP[Protected SMTP]
```

## Explore and develop

1. Read the [current project guide](docs/PROJECT_GUIDE.md), [architecture](docs/design/ARCHITECTURE.md) and [approved decisions](evidence/03-build/SAAS_OWNER_DECISIONS.md).
2. Install Java 21 and Docker/Compose. The Maven wrapper is included. `./mvnw -B -ntp clean verify` is the Java CI lifecycle; it needs a working Docker daemon for real-MySQL Testcontainers. The selected **CI #32** Linux AMD64 candidate passed 66 unit and 150 real-MySQL integration tests with 96.34% core line coverage. The exact three archived images passed automated SD-04, synthetic private HTTPS and service completion, clean-directory installation and separate restore on the same host. The December 26 assessment found 87 Medium and 24 Low rows shared across application and runtime. Owner risk review, formal manual acceptance and distribution permission remain open.

The selected CI #32 candidate passed 66 unit tests and 150 MySQL integration tests with 96.34% core coverage. The exact images passed the automated SD-04 job, a private assisted booking through completion, a clean-directory installation and a separate restore. Fresh intelligence found 87 Medium and 24 Low rows shared across app and runtime. Owner risk disposition, formal acceptance and binary distribution clearance remain open.

See the [private guide](deploy/README.md), [source setup](deploy/README.md#source-only-evaluator-fallback) and [release record](evidence/07-ship/PROMPT52_8_EXECUTION.md). The synthetic demonstration works independently of cloud billing. [Replay comparisons](docs/design/REPLAY_RESULTS.md) cover eight fixtures and three dispatch policies.

## Documentation and challenge evidence

[Documentation index](docs/README.md) · [Database V20](docs/DATABASE_V20_REFERENCE.md) · [Business rules](docs/design/SCHEDULING_ENGINE.md) · [Security](docs/design/SECURITY_DESIGN.md) · [Testing](docs/design/TEST_STRATEGY.md) · [Competition evidence by stage](evidence/README.md) · [Demo script](docs/DEMO_SCRIPT.md).

Project repository: [shailesh3007/queuenexus](https://github.com/shailesh3007/queuenexus). This is a one-developer GeeksforGeeks × OpenAI Codex Build with Codex challenge project. Evidence records distinguish Codex-assisted work, owner observations and results from other tools; they do not invent adoption or validation metrics.

## Infrastructure security engineering

QueueNexus completed targeted infrastructure hardening:
28 OS package upgrades and removal of unused MySQL Shell.

Both final experimental infrastructure candidates reported
zero vulnerabilities against the December 25, 2026 Trivy
database. Isolated HTTPS, database migrations, restart
persistence, backup and restoration were verified.

These are candidate-level results, not a claim that the
entire application is vulnerability-free.

[Security and compatibility evidence](evidence/07-ship/PROMPT52_INFRASTRUCTURE_REMEDIATION.md)
