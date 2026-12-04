# QueueNexus

**Less Waiting. Fairer Queues. Smarter Service.**

QueueNexus is a proposed intelligent service orchestration platform that balances sequence and time-window reservations, walk-ins, verified priorities, and available service capacity. It addresses uncertain waits, unused capacity when reservations fail to arrive, and queue decisions that staff and customers struggle to explain.

The proposed differentiators are arrival-aware dispatch, bounded overtaking, routing to compatible counters, explainable decisions, and repeatable policy comparison. The initial demo uses a synthetic diagnostic centre. Counter 1 serves General Registration and Blood Sample Collection. Counter 2 serves General Registration only. The engine will model services and counters generically.

## Competition and status

GeeksforGeeks × OpenAI Codex Challenge · one developer · one month

**Stage 1 — Understand is complete and approved. Stage 2 — Plan is complete and approved.** D-01–D-06, P-01–P-09, C-01/C-02 and ED-01–ED-15 are owner-approved. The owner accepted [final design verification](docs/planning/FINAL_DESIGN_VERIFICATION.md) and authorized Stage 2 publication. Stage 3 requires separate authorization. The submission date is owner-confirmed as December 31, 2026. [Calendar feasibility](docs/planning/DELIVERY_BASELINE.md) The repository contains discovery documentation and secondary research. Implementation and test execution are pending. The [competition evidence index](evidence/README.md) tracks all eight stages.

The approved direction is a modular monolith using Java 21, Spring Boot, Maven, MySQL/InnoDB, and Flyway, with Docker, Docker Compose, and GitHub Actions. Redis is a P1 candidate after the core workflow, subject to measured need. The approved frontend is same-origin Thymeleaf, Bootstrap and vanilla JavaScript. Implementation-dependent engineering behavior and exact dependency versions still require verification.

The planned release is a working competition demo using synthetic data only. It excludes automated clinical triage and real payments. Secondary research supports exploring the problem. Customer interviews, independent verification of all original publications, and market-uniqueness claims remain outstanding.

## Documentation

- [Product vision](docs/PRODUCT_VISION.md) and [problem statement](docs/PROBLEM_STATEMENT.md)
- [Requirements](docs/REQUIREMENTS.md) and [user stories](docs/USER_STORIES.md)
- [MVP scope](docs/MVP_SCOPE.md), [risk register](docs/RISK_REGISTER.md), and [acceptance criteria](docs/ACCEPTANCE_CRITERIA.md)
- [Open questions](docs/OPEN_QUESTIONS.md)
- [Research brief](docs/SECONDARY_RESEARCH_BRIEF.pdf), [competitor analysis](docs/research/COMPETITOR_ANALYSIS.md), [research limitations](docs/research/RESEARCH_LIMITATIONS.md), and [hypothesis validation](docs/research/HYPOTHESIS_VALIDATION.md)
- [Codex repository instructions](AGENTS.md) and [Stage 1 summary](evidence/01-understand/STAGE_SUMMARY.md)
- [Stage 2 approved decisions](docs/planning/APPROVED_ARCHITECTURE_DECISIONS.md), [reconciliation](docs/planning/REQUIREMENTS_RECONCILIATION.md), and [readiness review](docs/planning/DESIGN_READINESS_REVIEW.md)
- [Approved P-01–P-09](docs/planning/APPROVED_REMAINING_DECISIONS.md), [replay contract](docs/planning/REPLAY_CONTRACT.md), and [delivery baseline](docs/planning/DELIVERY_BASELINE.md)
- [Task 05 engineering design](docs/design/README.md), [approved conflict resolutions](docs/planning/APPROVED_CONFLICT_RESOLUTIONS.md), and [implementation backlog](docs/planning/IMPLEMENTATION_BACKLOG.md)
