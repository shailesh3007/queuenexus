# MVP scope

One developer has one month to deliver a working competition demonstration. One synthetic establishment supplies two service types and two overlapping counter capability sets. See [product vision](PRODUCT_VISION.md) and [requirements](REQUIREMENTS.md).

| Priority | Approved scope |
| --- | --- |
| P0 | Single-establishment configuration, staff and supervisor authentication and authorization, same-day remote booking, walk-in and phone-free registration, assisted arrival verification, cancellation and expiry. |
| P0 | Verified priority, bounded overtaking, compatible multi-counter routing, deterministic dispatch, token lifecycle, counter pause and recovery, and dispatch explanations. |
| P0 | Basic customer interface, own-ticket status through an opaque reference, staff dashboard, and audit logging. |
| P0 | Concurrency-safe token allocation and assignment, idempotency for applicable requests, repeatable synthetic policy comparison, automated testing, Docker-based deployment, and GitHub Actions quality checks. |
| P1 | Redis where measured requirements justify it, Server-Sent Events, basic dynamic ETA, QR arrival verification, public token display, cash-on-arrival payment recording, Razorpay sandbox payments, and an interactive Queue Simulation Lab. |
| P2 | Multi-tenant SaaS, multiple establishments and branches, SMS and WhatsApp, advanced payment reconciliation, automated refunds, advanced analytics, AI waiting-time prediction, multi-department workflows, industry integrations, and native mobile apps. |

Resolve core policy questions before implementation. The reservation, check-in, and service lifecycle supports subsequent routing and recovery tests. A deterministic scheduler supports repeatable comparison. Customer status can use basic refresh, and the P0 comparison can use a scripted run. P1 work starts only after the P0 workflow and critical failure cases are stable and must fit the remaining time.

Proposed delivery sequence is policy and acceptance definition in week 1, end-to-end booking and service in week 2, dispatch and failure paths in week 3, and validation and demo rehearsal in week 4. Feature cuts or policy changes require owner approval.

The approved direction is a modular monolith using Java 21, Spring Boot, Maven, and MySQL with Docker, Docker Compose, and GitHub Actions. Redis is incremental after the core. Candidate components and frontend selection are deferred to [Stage 2 questions](OPEN_QUESTIONS.md). Production certification, real financial transactions, clinical triage, and sensitive or employer-owned data are outside the release.
