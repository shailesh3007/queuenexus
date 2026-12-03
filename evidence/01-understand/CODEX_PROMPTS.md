# Stage 1 Codex prompts

Verbatim user prompt text from the current conversation. The owner submitted the assessment twice. Its identical text appears once here. IDE-added editor context and machine-local paths are omitted.

## Repository inspection

````text
can you read this project
````

## Task 01 — Assessment

````text
Act as a senior product analyst, software architect and requirements engineer.

# Project Context

Product Name: QueueNexus
Competition: GeeksforGeeks × OpenAI Codex Challenge
Current Stage: Stage 1 — Understand
Development Duration: One month
Team Size: One developer

# Product Vision

QueueNexus is an intelligent, explainable and configurable service orchestration platform that balances remote reservations, walk-in customers, verified priorities and available service capacity.

The primary differentiator is fair, arrival-aware and explainable queue scheduling.

# Target Users

- Private clinics
- Diagnostic centres
- Banks
- Retail shops
- Other appointment-based establishments

# Problems Identified

1. Long and uncertain waiting times.
2. Remote reservations blocking physically available customers.
3. Ghost bookings and no-shows.
4. Emergency and urgent service requirements.
5. Unfair queue prioritization and starvation.
6. Multiple counters with different service capabilities.
7. Unexpected counter closures and employee unavailability.
8. Inaccurate waiting-time estimation.
9. Customers without smartphones.
10. Online booking fees and cash-on-arrival payments.
11. Concurrent token generation and duplicate assignments.
12. Data consistency and infrastructure failures.
13. Unauthorized staff actions and cross-tenant data access.

# Proposed Capabilities

- Remote reservations and walk-in management.
- Arrival verification.
- Configurable priority scheduling.
- Starvation prevention.
- Multi-counter service routing.
- Dynamic waiting-time estimation.
- Real-time queue tracking.
- Explainable scheduling decisions.
- Queue simulation and scheduling policy comparison.
- No-show and cancellation management.
- Online sandbox payments and cash on arrival.
- Role-based access control and audit logging.

# Proposed Technology Stack

Java 21, Spring Boot, Maven, MySQL, Redis, Docker and GitHub Actions.

Additional technologies will be finalized during Stage 2.

# Research Context

The repository contains a secondary research PDF originally prepared under the working name QueueLess. The product has since been renamed QueueNexus.

Initial competitor research identified Waitwhile, Qminder, QLess, Qmatic, Skiplino, QCare, PracticeOak and Sehat Nxt.

Existing competitors already offer many standard queue management capabilities. Our proposed differentiation is explainable scheduling, fairness, arrival-aware capacity allocation and queue policy simulation.

Primary customer interviews have not been conducted. Secondary research is considered sufficient for initial competition development, but market assumptions must remain explicitly documented.

# Your Tasks

1. Inspect the existing repository and available research documents.
2. Understand the product vision and business problems.
3. Critically evaluate the proposed product direction.
4. Identify missing requirements, contradictions and assumptions.
5. Identify business, technical, security and operational risks.
6. Challenge the feasibility of the proposed scope for one developer in one month.
7. Recommend a realistic MVP.
8. Separate mandatory features from optional and future features.
9. Identify measurable product success criteria.
10. Identify unresolved questions requiring human decisions.

# Constraints

- Do not implement application code.
- Do not initialize a Spring Boot project.
- Do not finalize architecture or database schema yet.
- Do not fabricate research findings.
- Do not claim competitor capabilities are absent without evidence.
- Do not use real medical, banking or payment data.
- Do not treat proposed requirements as validated market facts.
- Do not commit or push any changes.

For this first task, only analyze the available information and provide a structured assessment in the conversation.

Wait for my approval before creating or modifying documentation files.
````

## Task 02 — Product discovery documentation

````text
```
# QueueNexus — Stage 1: Understand
## Task 02: Product Discovery Documentation

Act as a senior product analyst, requirements engineer, technical documentation specialist and software architect.

Continue from your previous QueueNexus Stage 1 assessment.

I have reviewed your assessment with ChatGPT and approved the following product decisions. You are now authorized to create and update documentation files inside the repository.

# 1. Project Context

- Product Name: QueueNexus
- Product Category: Intelligent Service Orchestration Platform
- Tagline: Less Waiting. Fairer Queues. Smarter Service.
- Competition: GeeksforGeeks × OpenAI Codex Challenge
- Current Stage: Stage 1 — Understand
- Team Size: One developer
- Development Duration: One month
- Release Type: Competition-ready working demonstration

## Product Vision

QueueNexus is a configurable, intelligent and explainable service orchestration platform that balances remote reservations, walk-in customers, verified priorities and available service capacity through arrival-aware and fair scheduling.

The primary differentiators are:

- Arrival-aware scheduling.
- Bounded overtaking and fairness.
- Compatible service counter routing.
- Explainable scheduling decisions.
- Repeatable scheduling policy comparison.

These are proposed product differentiators, not claims of proven market uniqueness.

# 2. Approved Human Decisions

## 2.1 Target Establishment

Build a generic service orchestration engine with a synthetic diagnostic centre as the initial demonstration.

The engine must not contain hardcoded healthcare-specific business logic.

Initial demonstration:

- One establishment.
- Two service types: General Registration and Blood Sample Collection.
- Counter 1 supports both services.
- Counter 2 supports General Registration only.

Use synthetic data exclusively.

## 2.2 Reservation Policy

- Support same-day reservations.
- Default arrival window: 30 minutes.
- Early check-in allowance: 10 minutes.
- Late arrival grace period: 10 minutes.
- Early check-in confirms arrival, but reservation preference activates when the reservation window begins.
- Customers arriving within the permitted window or grace period receive reservation preference.
- Customers arriving after the grace period may register as ordinary walk-ins.
- Unclaimed reservations expire automatically.
- Booking capacity must be limited per service and arrival window.
- Cancelled reservations release unused booking capacity.
- Remote reservations must never block an available compatible counter when eligible customers are waiting.
- A reservation provides conditional scheduling preference, not a guaranteed service start time.

Identify any remaining ambiguity concerning early-arrival service eligibility, exact time boundaries and reservation quota calculation. Do not silently invent final rules.

## 2.3 Priority Policy

Initial scheduling categories:

1. Verified priority customer.
2. On-time reservation customer.
3. Normal walk-in customer.

Rules:

- Priority requests must be verified by authorized staff.
- Customers cannot independently assign themselves elevated priority.
- Counter compatibility and availability must be evaluated before customer ranking.
- Use deterministic FIFO ordering within equivalent scheduling categories.
- Record sensitive priority changes in an audit log.
- Medical emergencies must follow the establishment's emergency escalation procedures outside the ordinary queue.
- QueueNexus must not perform automated medical triage.

## 2.4 Fairness Policy

Use bounded overtaking instead of continuously increasing priority scores for the initial release.

- Default maximum overtaking allowance: two.
- Both verified priority and reservation preference consume the same overtaking allowance.
- Count a bypass only when an older, continuously eligible ordinary customer could have been served by the available counter.
- Once the applicable ordinary customer reaches the bypass limit, give that customer precedence at the next compatible dispatch opportunity.
- Scheduling decisions must be deterministic and explainable.
- Do not claim a guaranteed maximum waiting time under overload, counter unavailability or insufficient service capacity.

Identify unresolved multi-counter fairness semantics and tie-breaking rules for Stage 2.

## 2.5 Exceptions and Recovery

- Missed-call grace period: two minutes.
- Mark an unanswered called ticket as skipped after the grace period.
- Authorized staff may requeue a skipped customer at the end of their applicable category, subject to valid eligibility.
- Paused counters must not receive new assignments.
- Unexpected counter closures must support controlled ticket recovery.
- In-service tickets require explicit staff resolution.
- Incorrect check-in requires authorized supervisor correction.
- Display service unavailability when no compatible counter is operational.
- Sensitive manual corrections must be audited.

## 2.6 Release Boundary

Build a competition-ready demonstration, not a production-certified healthcare or banking system.

- Synthetic customer and establishment data.
- No medical records.
- No bank account information.
- No real financial transactions.
- No employer-owned source code or confidential business data.
- No production credentials.
- No automated clinical triage.

# 3. Approved Feature Priorities

## P0 — Mandatory MVP

- Single-establishment service and counter configuration.
- Staff and supervisor authentication and authorization.
- Same-day remote reservations.
- Walk-in registration.
- Staff-assisted arrival verification.
- Phone-free customer registration.
- Reservation cancellation and expiry.
- Verified priority scheduling.
- Bounded overtaking.
- Compatible multi-counter routing.
- Deterministic dispatch decisions.
- Token lifecycle management.
- Counter pause and recovery.
- Explainable dispatch decisions.
- Customer status tracking through an opaque reference.
- Basic customer-facing interface.
- Staff dashboard.
- Audit logging.
- Concurrency-safe token allocation and assignment.
- Idempotent handling of applicable requests.
- Repeatable synthetic scheduling policy comparison.
- Automated testing.
- Reproducible Docker-based deployment.
- GitHub Actions quality checks.

## P1 — Enhancements After P0 Is Stable

- Redis caching where justified by measured requirements.
- Server-Sent Events for real-time updates.
- Basic dynamic waiting-time estimation.
- QR-based arrival verification.
- Public token display.
- Cash-on-arrival payment recording.
- Razorpay sandbox payment integration.
- Interactive Queue Simulation Lab.

Do not allow P1 features to delay completion of the mandatory workflow.

## P2 — Future Roadmap

- Multi-tenant SaaS operation.
- Multiple establishments and branches.
- SMS and WhatsApp notifications.
- Advanced payment reconciliation.
- Automated refunds.
- Advanced business analytics.
- AI-powered waiting-time prediction.
- Multi-department service workflows.
- Industry-specific integrations.
- Native mobile applications.

# 4. Technology Direction

Approved technology direction:

- Java 21.
- Spring Boot.
- Maven.
- MySQL.
- Redis, introduced incrementally after the core workflow.
- Docker and Docker Compose.
- GitHub Actions.
- Modular monolith architecture.

Candidate technologies for Stage 2 evaluation:

- Spring Security.
- JWT or another suitable authentication mechanism.
- Spring Data JPA.
- Flyway.
- JUnit 5.
- Mockito.
- Testcontainers.
- OpenAPI.
- Server-Sent Events.
- k6.
- Razorpay Test Mode.

Frontend technology remains undecided.

Do not select unnecessary dependencies, exact framework versions or implementation patterns during this task.

# 5. Research Context

Inspect the existing secondary research PDF and repository files.

Previous competitor discovery identified:

- Waitwhile.
- Qminder.
- QLess.
- Qmatic.
- Skiplino.
- QCare.
- PracticeOak.
- Sehat Nxt.

Existing competitors already provide many conventional queue management capabilities.

Our proposed differentiation is explainable scheduling, bounded overtaking, arrival-aware capacity allocation and measurable scheduling policy comparison.

Research limitations:

- No primary customer interviews have been conducted.
- Original research publications have not all been independently verified.
- Vendor-sponsored surveys may contain commercial bias.
- International survey findings may not directly represent Indian establishments.
- Business adoption and willingness to pay remain unvalidated.
- Competitor feature absence and market uniqueness have not been established.
- QueueNexus is approved as the competition project name, but trademark and domain availability have not been formally cleared.

The human project owner has accepted preliminary secondary research as sufficient to proceed with competition development.

Do not fabricate research findings, citations, source URLs, customer interviews or competitor capabilities.

# 6. Proposed Acceptance Criteria

Document the following measurable competition-readiness targets:

- Zero dispatches of unchecked-in reservations.
- Zero assignments to incompatible or paused counters.
- Zero duplicate tokens in concurrency tests.
- Zero conflicting active counter or ticket assignments.
- Zero successful unauthorized priority changes in authorization tests.
- Maximum two eligible bypasses under the approved fairness policy.
- Every dispatch has a recorded explanation consistent with the scheduling policy.
- Identical replay inputs produce deterministic scheduling results.
- Committed queue state survives application restart.
- Staff-assisted registration can be completed without a smartphone.
- Provisional staff-assisted token issuance target: 30 seconds after staff sign-in.
- Every successful sensitive override records the actor, action and reason.

These are proposed acceptance targets, not achieved results.

## Scheduling Comparison

Compare QueueNexus against a baseline of first-come, first-served scheduling among checked-in customers eligible for the available counter.

Use identical synthetic workloads for both policies.

Include:

- Mixed reservations and walk-ins.
- Verified priority bursts.
- Reservation no-shows.
- Counter closures.
- Different service durations.
- Overlapping counter capabilities.

Measure:

- Mean waiting time.
- Median waiting time.
- 90th-percentile waiting time.
- Waiting time by customer category.
- Longest outstanding wait.
- Counter utilization.
- Idle compatible capacity.
- Throughput.
- Remaining unserved tickets.
- Fairness policy violations.

A separate comparison against a policy that holds capacity for absent reservations may be used to demonstrate the cost of those holds.

Report negative outcomes and trade-offs honestly. Do not assume QueueNexus will outperform FIFO on every metric.

# 7. Documentation Deliverables

Create or update the following files:

## Repository Root

### README.md

Include:

- Project name and tagline.
- Product overview.
- Problem being addressed.
- Proposed differentiators.
- Initial demonstration scenario.
- Technology direction.
- Competition context.
- Development lifecycle progress.
- Current project status.
- Links to relevant documentation.
- Research and release limitations.

Do not claim that planned features are implemented.

### AGENTS.md

Create repository-level instructions for Codex covering:

- Product context and objectives.
- Approved technology direction.
- Development and architecture principles.
- Scope control.
- Security and privacy requirements.
- Testing expectations.
- Documentation requirements.
- Human approval boundaries.
- Git and change-management practices.
- Competition evidence requirements.

Keep the instructions concise, actionable and maintainable.

Do not invent build commands, module paths or coding conventions that have not yet been established.

## Product Documentation

### docs/PRODUCT_VISION.md

Document product vision, target users, stakeholder needs, objectives, differentiators, expected value and release boundaries.

### docs/PROBLEM_STATEMENT.md

Document the real-world problems, available evidence, affected stakeholders, existing limitations and why the project is being developed.

### docs/REQUIREMENTS.md

Document functional and non-functional requirements.

Assign stable identifiers such as:

- FR-001 for functional requirements.
- NFR-001 for non-functional requirements.
- BR-001 for business rules.

Include priority, description and relevant acceptance criteria.

### docs/USER_STORIES.md

Create user stories for:

- Customer.
- Receptionist.
- Service counter employee.
- Supervisor.
- Establishment administrator.

Use clear acceptance criteria, including Given/When/Then scenarios where appropriate.

### docs/MVP_SCOPE.md

Document P0, P1 and P2 scope, dependencies, exclusions, delivery constraints and scope-control rules.

### docs/RISK_REGISTER.md

Document business, technical, security, operational, adoption and delivery risks.

Include risk ID, description, likelihood, impact, mitigation and residual risk.

### docs/ACCEPTANCE_CRITERIA.md

Document measurable success criteria, scheduling comparison methodology and critical failure scenarios.

### docs/OPEN_QUESTIONS.md

Record unresolved requirements and technical decisions for Stage 2.

Include ambiguities related to reservation boundaries, booking quotas, early arrival eligibility, multi-counter fairness, tie-breaking, lifecycle recovery, authentication and frontend selection.

## Research Documentation

### docs/research/COMPETITOR_ANALYSIS.md

Document the available competitor discovery findings.

Clearly distinguish confirmed capabilities, reported capabilities and unverified assumptions.

Do not invent feature comparison results or claim a feature is absent merely because it has not been verified.

### docs/research/RESEARCH_LIMITATIONS.md

Document the limitations of secondary research, competitor analysis and market validation.

### docs/research/HYPOTHESIS_VALIDATION.md

Classify product hypotheses as supported by preliminary secondary evidence, partially supported, unvalidated or contradicted.

Explain the evidence and limitations for each classification.

Preserve the existing research PDF without modifying its content.

## Competition Evidence

### evidence/README.md

Explain the evidence pack structure across the eight competition stages:

1. Understand.
2. Plan.
3. Build.
4. Test.
5. Review.
6. Document.
7. Ship.
8. Automate.

### evidence/01-understand/CODEX_PROMPTS.md

Record the actual Stage 1 prompts available in the current conversation, including the previous assessment prompt and this documentation prompt.

If an exact prompt is unavailable, leave a clearly identified placeholder for the human project owner.

Do not reconstruct a prompt and represent it as an exact historical record.

### evidence/01-understand/DECISION_LOG.md

Document:

- Original proposals.
- Codex recommendations.
- Approved human decisions.
- Deferred features.
- Reasons for scope reduction.
- Remaining uncertainties.

### evidence/01-understand/CODEX_USAGE.md

Document the actual Codex capabilities used during Stage 1.

Record repository inspection, requirements analysis, risk identification, scope evaluation and documentation generation where actually performed.

Record model and environment details only if reliably available. Otherwise, mark them as requiring human confirmation.

### evidence/01-understand/STAGE_SUMMARY.md

Summarize Stage 1 activities, outcomes, deliverables, remaining limitations and readiness for Stage 2.

Mark Stage 1 as awaiting human review rather than completed.

# 8. Execution Instructions

Before editing:

1. Inspect the repository structure.
2. Read existing documentation and research material.
3. Check Git status.
4. Preserve existing human changes.
5. Identify any naming or content inconsistencies.

During execution:

- Create or update the requested Markdown documentation.
- Use consistent terminology throughout.
- Cross-reference related documents.
- Avoid unnecessary duplication.
- Keep requirements traceable.
- Distinguish approved decisions from proposals and unresolved questions.
- Preserve the original research material.
- Do not overwrite unrelated files.
- Do not create fabricated evidence.

After execution:

1. Review all generated documentation.
2. Check for contradictory requirements.
3. Check internal documentation links.
4. Verify consistency of P0, P1 and P2 scope.
5. Verify that approved human decisions are accurately represented.
6. Identify any missing information or unresolved requirements.
7. Inspect the final Git diff and status.

# 9. Strict Constraints

- Do not generate application source code.
- Do not initialize Spring Boot.
- Do not create a Maven project.
- Do not implement APIs.
- Do not create database schemas.
- Do not finalize detailed architecture.
- Do not install dependencies.
- Do not configure CI/CD yet.
- Do not create fabricated test results.
- Do not claim that planned features are implemented.
- Do not commit or push changes.
- Do not proceed to Stage 2.

# 10. Expected Final Response

After completing the documentation, provide:

1. Executive summary of the work completed.
2. List of files created.
3. List of files modified.
4. Final repository structure.
5. Important approved decisions captured.
6. Remaining open questions.
7. Documentation consistency checks performed.
8. Any blockers, limitations or assumptions.
9. Git change summary.
10. Human review checklist.
11. Recommended readiness status for Stage 2.

Stop after completing Stage 1 documentation and wait for human review.
```
````

## Task 03 — Finalize, commit and push

````text
# QueueNexus — Stage 1: Understand
## Task 03: Finalize, Commit and Push

I have reviewed and approved the generated Stage 1 documentation.

You are now authorized to finalize, commit and push the Stage 1 documentation to the remote GitHub repository.

Perform the following tasks:

1. Inspect the current repository status, active branch and configured Git remote.
2. Review all staged and unstaged changes.
3. Verify that all approved Stage 1 documentation files exist.
4. Verify internal documentation links and consistency of approved product decisions.
5. Ensure no application source code or premature implementation has been introduced.
6. Check that no credentials, secrets, confidential information or personal data are included.
7. Preserve the original secondary research PDF.
8. Update README.md to mark Stage 1 as completed and Stage 2 as pending.
9. Update evidence/01-understand/STAGE_SUMMARY.md to reflect human approval.
10. Record this actual prompt in the Stage 1 evidence documentation.
11. Update the decision log and Codex usage documentation with the activities actually performed.
12. Stage only the relevant and approved Stage 1 files.
13. Review the final staged Git diff.
14. Create the following Git commit:

docs: complete stage 1 product discovery and requirements

15. Push the commit to the appropriate remote branch.
16. Verify that the push succeeded and report the final Git status.

## Constraints

- Do not implement application code.
- Do not start Stage 2.
- Do not modify approved business rules.
- Do not fabricate research findings or competition evidence.
- Do not include unrelated files in the commit.
- Do not force push.
- Do not amend or rewrite existing Git history.
- Do not bypass Git hooks or security checks.
- Stop and report any unexpected changes, conflicts or security concerns before committing.

## Expected Final Response

Provide:

1. Summary of completed activities.
2. Documentation verification results.
3. Files included in the commit.
4. Commit message.
5. Commit hash.
6. Branch name.
7. Push status.
8. Final Git status.
9. Repository URL.
10. Remaining limitations and open questions.
11. Stage 1 completion status.

Stop after successfully completing Stage 1 and wait for human instructions before starting Stage 2: Plan.
````

## Follow-up — Local commit only

````text
yeah it's approved and i'll push manually just do steps till commit
````
