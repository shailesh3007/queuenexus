# MVP scope

One developer has one month to deliver a working competition demonstration. One synthetic establishment supplies two service types and two overlapping counter capability sets. See [product vision](PRODUCT_VISION.md) and [requirements](REQUIREMENTS.md).

| Priority | Approved scope |
| --- | --- |
| P0 | Single-establishment configuration, staff and supervisor authentication and authorization, sequence and time-window booking, seven-day default booking horizon, walk-in and phone-free registration, assisted verification, cancellation, expiry, explicit replacements and in-app missed-appointment recovery. |
| P0 | Verified priority, bounded overtaking, compatible multi-counter routing, deterministic dispatch, token lifecycle, counter pause and disruption, missed-turn and late-recovery accounting, supervisor-coordinated dispatch and corrections, and dispatch explanations. |
| P0 | Basic customer interface, own-ticket status through an opaque reference, staff dashboard, and audit logging. |
| P0 | Concurrency-safe token allocation and assignment, idempotency for applicable requests, three-policy synthetic comparison, automated tests, Docker-based deployment, GitHub Actions checks, readiness and repeat-safe reconciliation, manual outage fallback and verified backup restore. |
| P1 | Redis where measured requirements justify it, Server-Sent Events, basic dynamic ETA, QR arrival verification, public token display, cash-on-arrival payment recording, Razorpay sandbox payments, an interactive Queue Simulation Lab, dynamic arrival recommendations, automatic dispatch and advanced resource matching. An external notification outbox is a P1 candidate. |
| P2 | Multi-tenant SaaS, multiple establishments and branches, SMS and WhatsApp, advanced payment reconciliation, automated refunds, advanced analytics, AI waiting-time prediction, multi-department workflows, industry integrations, and native mobile apps. |

Email, reliable external push and automated offline synchronization are deferred without a release commitment. The [C-01/C-02 baseline](planning/APPROVED_CONFLICT_RESOLUTIONS.md) is approved. Review the [engineering design](design/README.md) and [implementation backlog](planning/IMPLEMENTATION_BACKLOG.md) before authorizing implementation. The reservation, check-in, and service lifecycle supports subsequent routing and recovery tests. A deterministic scheduler supports repeatable comparison. Customer status can use basic refresh, and the P0 comparison can use a scripted run. P1 and P2 work waits until mandatory P0 release gates pass.

See the [approved delivery baseline](planning/DELIVERY_BASELINE.md) for seeded setup, minimal interfaces, single-instance operation and provisional delivery checkpoints. The expanded P0 carries material schedule risk. Feature cuts or priority changes require owner approval.

The approved direction is a modular monolith using Java 21, Spring Boot, Maven, MySQL/InnoDB and Flyway with Docker, Docker Compose, and GitHub Actions. Redis is incremental after the core. The P0 stack, including same-origin frontend, is approved in [P-07](planning/APPROVED_REMAINING_DECISIONS.md). Detailed engineering decisions are [owner-approved](design/ENGINEERING_DECISIONS.md). Version compatibility and technical verification remain open. Production certification, real financial transactions, clinical triage, and sensitive or employer-owned data are outside the release.
