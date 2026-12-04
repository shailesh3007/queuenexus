# Stage 2 Codex prompts

Verbatim user prompt bodies from the conversation. IDE-added editor context is omitted.

## Task 01 · Requirements review

````text
```
# QueueNexus — Stage 2: Plan
## Task 01: Requirements Review and Design Readiness

Act as a senior software architect, Java backend engineer and distributed systems specialist.

We have completed Stage 1: Understand for QueueNexus and are now beginning Stage 2: Plan.

The objective of this task is to establish a reliable foundation for system architecture and engineering design.

# 1. Repository Inspection

Inspect the current repository, including:

- README.md
- AGENTS.md
- docs/PRODUCT_VISION.md
- docs/PROBLEM_STATEMENT.md
- docs/REQUIREMENTS.md
- docs/USER_STORIES.md
- docs/MVP_SCOPE.md
- docs/RISK_REGISTER.md
- docs/ACCEPTANCE_CRITERIA.md
- docs/OPEN_QUESTIONS.md
- Research documentation
- Stage 1 competition evidence
- Approved human decision log

Use the actual repository files as the source of truth.

Check the current Git status, branch and latest commit.

Identify missing files, inconsistencies or uncommitted changes without modifying them.

# 2. Requirements Consistency Review

Review the approved requirements and identify:

- Contradictory business rules.
- Ambiguous requirements.
- Missing acceptance criteria.
- Unresolved dependencies.
- Scope inconsistencies.
- Requirements that are difficult to implement or test.
- P1 features that accidentally appear as P0 dependencies.

Do not silently change approved requirements.

# 3. Outstanding Business Decisions

Analyze unresolved questions related to:

## Reservation Management

- Booking window boundaries.
- Early arrival service eligibility.
- Late arrival handling.
- Reservation capacity calculation.
- Overlapping counter capabilities.
- Multiple active reservations.
- Reservation expiry and cancellation.
- Ghost booking prevention.

## Queue Management

- Token uniqueness and numbering scope.
- Queue ordering.
- Check-in corrections.
- Missed calls.
- Requeue behavior.
- Customer cancellation.
- Ticket lifecycle transitions.

## Scheduling and Fairness

- Bounded overtaking semantics.
- Shared bypass allowance for reservations and verified priorities.
- Definition of continuously eligible customers.
- Multi-counter fairness.
- Simultaneous dispatch requests.
- Deterministic tie-breaking.
- Counter compatibility.
- Flexible versus specialist counter allocation.
- Prevention of duplicate assignments.

## Operational Recovery

- Counter pause and closure.
- Called ticket recovery.
- In-service ticket recovery.
- Application restart.
- Failed transactions.
- Duplicate requests.
- Unknown outcomes after network failures.

## Security and Privacy

- Staff roles and permissions.
- Supervisor authority.
- Customer status access.
- Priority verification.
- Audit requirements.
- Public information exposure.

# 4. Human Decision Recommendations

For every unresolved question, provide:

1. Unique decision identifier.
2. Relevant existing requirement identifiers.
3. Description of the problem.
4. Why the decision matters.
5. Available alternatives.
6. Advantages and disadvantages.
7. Recommended MVP approach.
8. Concrete example.
9. Acceptance test scenario.
10. Consequences of deferring the decision.

Prioritize decisions using:

- BLOCKER: Must resolve before architecture or database design.
- IMPORTANT: Must resolve before implementation of the affected module.
- DEFERRED: Can safely resolve later.

Group related decisions to avoid unnecessary duplication.

# 5. Preliminary Architecture Assessment

Evaluate whether the approved modular monolith architecture remains appropriate for the mandatory MVP.

Consider:

- Domain boundaries.
- Transactional consistency.
- Scheduling concurrency.
- Maintainability.
- Testability.
- Deployment simplicity.
- Future extensibility.
- One-developer delivery constraints.

Identify architecture-sensitive business decisions, but do not finalize detailed architecture.

# 6. Technology Assessment

Evaluate the existing technology direction:

- Java 21.
- Spring Boot.
- Maven.
- MySQL.
- Docker.
- GitHub Actions.
- Redis as a P1 enhancement.

Identify technologies that require further evaluation during Stage 2.

Do not install dependencies or select exact framework versions during this task.

# 7. Stage 2 Planning Roadmap

Recommend a logical sequence for:

1. Requirements clarification.
2. Technology selection.
3. High-level architecture.
4. Module boundaries.
5. Domain models and state machines.
6. Database design.
7. Scheduling algorithm design.
8. Concurrency and transaction design.
9. API contracts.
10. Security design.
11. Frontend design.
12. Testing strategy.
13. Implementation milestones.
14. Architecture review and documentation.

Identify dependencies between these activities.

# 8. Constraints

- Preserve all approved Stage 1 decisions.
- Do not fabricate repository content.
- Do not implement application code.
- Do not initialize Spring Boot.
- Do not create database migrations.
- Do not generate final database schemas.
- Do not implement APIs.
- Do not modify documentation files yet.
- Do not install dependencies.
- Do not commit or push changes.
- Do not expand the approved MVP without explicit human approval.
- Keep the project feasible for one developer within the competition timeline.

# 9. Expected Response

Provide:

1. Executive summary.
2. Repository inspection results.
3. Requirements consistency assessment.
4. Prioritized unresolved decision register.
5. Recommended business rules with examples.
6. Architecture-sensitive decisions.
7. Technology assessment.
8. Stage 2 planning sequence.
9. Risks and blockers.
10. Human decisions required before proceeding.

Focus on decisions that materially affect correctness, fairness, data integrity and delivery feasibility.

This is an analysis-only task.

Stop after presenting your assessment and wait for human approval.
```
````

## Task 02 · Official Codex Prompt 05

````text
```
# QueueNexus — Stage 2: Plan
## Task 02: Consolidate Approved Decisions and Reconcile Requirements
### Official Codex Prompt 05

## 1. Project context

QueueNexus is an intelligent, explainable and arrival-aware queue management and service orchestration platform being developed for the GFG × OpenAI Codex Challenge.

Repository: https://github.com/shailesh3007/queuenexus

The project follows eight lifecycle stages:

Understand → Plan → Build → Test → Review → Document → Ship → Automate.

Stage 1 product discovery has been completed.

During Stage 2 Task 01, you inspected the repository and identified architecture decisions D-01 through D-13, including six primary blockers.

The human project owner has now reviewed, discussed, revised and explicitly approved D-01 through D-06.

Your task is to consolidate these approved decisions, reconcile them with existing Stage 1 requirements, identify remaining inconsistencies, assess implementation feasibility and prepare the repository for detailed architecture design.

Do not begin application implementation.

## 2. Repository inspection

Before modifying anything:

- Inspect the current repository structure.
- Read README.md and AGENTS.md.
- Read all Stage 1 product, requirement, scope, acceptance, risk and research documentation.
- Read the existing evidence and decision logs.
- Review your previous Stage 2 Task 01 assessment if available in the conversation.
- Inspect Git status, current branch and latest commit.
- Identify existing human changes and preserve them.
- Inspect the existing research PDF without modifying it.
- Identify existing requirement IDs and cross-document references.

Do not assume that repository files are unchanged from your previous inspection.

If existing instructions prohibit documentation updates during Stage 2, this prompt explicitly authorizes the documentation changes described below. Do not remove unrelated safeguards.

## 3. Approved D-01: Reservation time and eligibility

The human owner approved the following rules:

- Establishment-configurable timezone, with Asia/Kolkata for the demo.
- Store authoritative timestamps consistently and evaluate business deadlines using server-side time.
- Use explicit half-open time boundaries.
- Default reservation window: 30 minutes.
- Early check-in: 10 minutes before the window starts.
- Late arrival grace: 10 minutes after the window ends.
- Early checked-in customers initially participate as ordinary customers.
- Reservation preference activates at the window opening if the customer remains eligible.
- Earned reservation preference persists within the same eligible queue episode.
- Unclaimed reservations expire at the late-arrival cutoff.
- Background expiry processing must not extend eligibility deadlines.
- Staff verify physical arrival before live queue admission.
- Remote or absent bookings must not block compatible available counters.

Very early arrivals may receive opportunistic service if a compatible counter is available and no existing eligible customer is displaced.

The original reservation must not be reusable after successful early claim. Successful service fulfills the original reservation. Unused future quota is released once according to the approved capacity policy. Failed early assignment requires controlled recovery.

Customers arriving after reservation expiry lose their original reservation preference.

The system supports customer-initiated reservation recovery:

- Display an in-app missed-appointment notification.
- Offer same-day rescheduling to another available window.
- Offer booking on another available day.
- Allow the customer to decline further service.
- No response means the original reservation remains expired.
- Viewing available windows does not reserve quota.
- Replacement confirmation must revalidate capacity atomically.
- Default advance booking horizon: seven days.
- Maximum two reschedules per booking chain.
- No automatic rebooking.
- Maintain original and replacement reservation relationships.
- Only one replacement reservation or active on-site recovery ticket may exist for the same missed visit.

For physically present late customers:

- Staff may admit one late-recovery opportunity per expired reservation.
- Default recovery interval: five ordinary dispatches.
- Default admission limit: 60 minutes after reservation expiry.
- Recovery does not restore the original reservation preference.
- Recovery remains subject to compatibility, operating hours, fairness and higher-ranked demand.
- Recovery may use spare capacity when no higher-ranked eligible demand exists.

P0 notifications are in-app status updates. External SMS, email, WhatsApp and reliable push notifications are deferred.

P0 rescheduling uses available configured capacity. Dynamic arrival recommendations based on live workload are P1.

Medical emergencies remain outside the queue scheduling engine. QueueNexus does not perform clinical triage.

## 4. Approved D-02: Quota and shared capacity

Support two configurable booking modes:

1. Sequence-based booking.
2. Time-window-based booking.

Both modes must reuse a common scheduling engine and lifecycle model.

Sequence-based booking supports sequential token allocation and daily or session-based booking quotas.

Time-window-based booking supports service-specific quotas by establishment, business date and window.

Approved demo configuration:

- One synthetic diagnostic centre.
- General Registration service.
- Blood Sample Collection service.
- Counter 1 supports both services.
- Counter 2 supports registration only.
- Do not hardcode healthcare-specific business logic into the generic scheduling engine.

Approved capacity model:

- Static conservative booking quotas with shared capacity validation.
- Default planning allocation: 60% reservation capacity, 30% walk-in allowance and 10% operational buffer.
- These are configurable planning assumptions, not physically partitioned counter capacity.
- Eligible customers may use available compatible capacity regardless of the planning allocation.
- Validate overlapping counter capabilities to avoid double-counting capacity.
- Configurable estimated service durations.
- No live forecasting requirement for P0.
- Booking cutoff defaults to ten minutes before the relevant time window.
- No new time-window booking after the window has started.
- Atomic validation and consumption of quota.
- Concurrent attempts for the last slot must not overbook.
- Unclaimed cancellation releases unused quota at most once.
- Released quota is reusable only while booking remains open.
- Normal claimed reservations retain consumed quota.
- Expired reservations do not create quota carryover.
- Early opportunistic claim releases unused future quota once, subject to controlled recovery rules.
- Full reservation quota must not block walk-in admission.
- Absent bookings must not hold an available counter.
- Counter disruption suspends affected new bookings while preserving existing reservations and exposing disruption information.
- No automatic cancellation or rescheduling due to disruption.
- No automatic next-day quota carryover.

Record actual service start and completion timestamps for future ETA improvements.

### Firsthand operational observation

The project owner personally visited a local doctor's clinic and observed:

- Customers received sequential booking numbers.
- Customers were generally served in FIFO order.
- Consultation duration was approximately 10–20 minutes, depending on the patient.
- When a customer missed their call, staff called the next customer.
- When the missed customer returned, staff reintegrated them after some waiting.

Document this as one anecdotal firsthand observation, not a formal survey, interview or representative market study.

Do not invent the clinic name, visit date, sample size beyond one observed establishment, measured timings or additional observations.

This observation informed the decision to support sequence-based booking and controlled missed-turn recovery.

For checked-in customers who miss a queue turn:

- Default missed-call grace: two minutes.
- Staff verify the customer's return.
- Retain the original token number.
- Default preferential recovery after two ordinary dispatches.
- Maximum one preferential missed-turn recovery per ticket.
- Subsequent missed turns receive ordinary FIFO requeue.
- Never interrupt an ongoing service.
- Allow spare-capacity recovery when no higher-ranked eligible demand exists.

## 5. Approved D-03: Bypass accounting and FIFO

Support two scheduling policies:

- Simple FIFO.
- Advanced arrival-aware fairness.

For the advanced policy, apply eligibility and counter compatibility before ranking.

Approved precedence:

1. Protected customers.
2. Staff-verified administrative priority.
3. Customers with earned reservation preference.
4. Eligible recovery customers with an available recovery opportunity.
5. Ordinary customers.
6. Opportunistic spare-capacity customers.

Protected status is an earned fairness entitlement, not an independent lifecycle state.

Bounded overtaking rules:

- Maximum two qualifying preferred-category bypasses per ordinary fairness episode.
- Maintain bypass count per ticket across all compatible counters.
- Increment every qualifying older, continuously eligible ordinary ticket when a preferred dispatch overtakes it.
- Count only committed dispatches.
- Do not count incompatible counters, absent customers, skipped customers, failed transactions or duplicate requests.
- Do not count preferred customers that are older under the applicable ordering semantics.
- Do not count dispatches of another protected ordinary customer as preferred overtakes.
- All preferred categories share the same ordinary bypass allowance.
- After two qualifying bypasses, a customer receives precedence over preferred customers at the next compatible opportunity, subject to protected FIFO ordering.
- Preserve protection during temporary counter disruption.
- Preserve already-earned protection when an early ordinary customer becomes reservation-eligible.
- Voluntary missed-turn requeue starts a new fairness episode.
- Involuntary requeue preserves queue age and fairness entitlement.
- Persist historical bypass events for audit and simulation.

Maintain separate booking creation time, check-in time, queue entry time, category entry time, stable queue sequence and display token identity.

Sequence-based initial FIFO uses original booking sequence among physically present eligible customers.

Time-window scheduling uses category entry order with deterministic sequence tie-breaking.

Recovery rules:

- Missed-turn interval: two ordinary dispatches.
- Late reservation recovery interval: five ordinary dispatches.
- Maintain separate progress for each recovery category.
- Accumulate progress only while eligible recovery demand exists.
- Cap progress at the configured threshold.
- Reset the selected recovery category's progress when its opportunity is consumed.
- Preserve the other category's earned eligibility.
- Require at least one further compatible ordinary dispatch between preferential recoveries when ordinary demand exists.
- Apply existing ordinary fairness protection before recovery preference.
- If both recovery categories qualify, choose the earliest recovery entry with deterministic tie-breaking.
- Recovery may use spare capacity when no higher-ranked eligible demand exists.

The scheduling engine must produce deterministic, explainable decisions.

Staff receive appropriate decision explanations. Customers must not receive other customers' identities or sensitive priority reasons.

Do not claim a maximum waiting-time guarantee or starvation prevention for every category under sustained overload.

## 6. Approved D-04: Concurrent dispatch and counter allocation

Use MySQL-backed pessimistic coordination with an establishment-level serialization boundary for P0.

Requirements:

- Short atomic assignment transactions.
- Do not hold database locks during physical service.
- Maximum one active assignment per ticket.
- Maximum one active assignment per counter.
- Mandatory compatibility and operational-state validation.
- Primary dispatch mode: employee-initiated Call Next.
- Receptionists may call on behalf of authorized counters.
- Counter operators may call for their authorized counters.
- Supervisor-authorized coordinated dispatch.
- Automatic customer selection by the scheduling engine.
- No arbitrary customer selection by ordinary staff.
- Single-counter requests must not wait for hypothetical future counter requests.
- Coordinated dispatch processes less-flexible counters first, followed by stable counter ID.
- Do not violate approved fairness protection solely to improve utilization.
- Automatic dispatch and advanced resource matching are P1.

Separate counter operational state from assignment state.

Recovery accounting:

- Recovery progress is maintained per service.
- An ordinary dispatch advances recovery progress for its own service only.
- Protected ordinary dispatches also contribute to their own service's recovery progress.
- Failed, duplicate and preferred dispatches do not advance ordinary recovery progress.
- The shared recovery gate applies per service.
- Cross-service ordinary bypass accounting still considers counter compatibility.

Atomically persist assignment creation, ticket state, bypass updates, recovery progress, decision explanations, required audit events and repeat-safe operation outcomes.

Counter closure, pause, dispatch and other conflicting state transitions must participate in compatible database coordination.

MySQL remains authoritative. Redis distributed locking is not required for P0.

## 7. Approved D-05: Lifecycle, cancellation and correction

Maintain separate reservation, queue ticket, assignment and counter lifecycles.

Approved conceptual reservation statuses:

- CONFIRMED
- CLAIMED
- FULFILLED
- CANCELLED
- EXPIRED
- WITHDRAWN

Approved conceptual ticket statuses:

- WAITING
- CALLED
- IN_SERVICE
- COMPLETED
- SKIPPED
- INTERRUPTED
- CANCELLED
- EXPIRED
- ABORTED

Approved conceptual assignment statuses:

- CALLED
- IN_SERVICE
- COMPLETED
- MISSED
- RELEASED
- INTERRUPTED
- ABORTED

Counter operational states:

- OPEN
- PAUSED
- CLOSED

Counter assignment states:

- IDLE
- CALLED
- IN_SERVICE

These are approved conceptual lifecycle directions. Detailed transition modeling may identify required refinements, but do not silently change their business meaning.

Lifecycle rules:

- A reservation may be successfully claimed only once under normal operation.
- At most one linked live ticket per reservation.
- A ticket may have multiple historical assignment attempts.
- Retain the original display token during requeue.
- Create a new assignment for each new service attempt.
- Rescheduling creates a linked replacement reservation.
- Do not reopen expired reservations.
- Customers may cancel their own unclaimed reservation.
- Post-check-in withdrawal is staff-assisted.
- Normal cancellation during service is prohibited.
- Missed-call deadline is two minutes from the committed call timestamp.
- Service start at or after the deadline is rejected.
- Starting service and marking a missed call must be mutually exclusive.
- Returning customers require staff confirmation.
- Counter failure before service requires controlled assignment release and requeue.
- Preserve original queue age and fairness for involuntary disruption.
- Interrupted service requires explicit supervisor resolution.
- Do not automatically repeat physical service after interruption.
- Planned pauses prevent new assignments without silently terminating existing service.
- Separate admission closure from final service closure.
- Allow controlled completion of already-admitted customers.
- Explicitly resolve unserved customers when finalizing a session.
- No automatic next-day ticket transfer.
- No silent reopening of terminal states.

Supervisor corrections:

- Correct erroneous check-in before assignment.
- Correct wrong service with eligibility and quota revalidation.
- Revoke incorrectly granted priority.
- Restore valid customer entitlement after staff-caused errors.
- Release incorrect assignments through controlled operations.
- Resolve incorrectly recorded service states without silently rewriting history.
- Mandatory reason and audit for sensitive corrections.
- Do not undo physical service already provided to another customer.
- Sensitive changes must roll back if required audit persistence fails.

Authorization:

- Customers manage only their own permitted booking and tracking actions.
- Receptionists register walk-ins, verify arrival, confirm returns and call next on behalf of authorized counters.
- Counter operators call next, start service, complete service and report interruptions for authorized counters.
- Supervisors perform coordinated dispatch, verified priority authorization, sensitive corrections, interrupted-service resolution and session finalization.
- Receptionist Call Next is explicitly approved.
- Receptionist Start Service and Complete Service remain outside the current default permissions.

Use append-only application-level audit history. Full event sourcing is not required.

## 8. Approved D-06: Token identity, idempotency and durability

Separate:

- Internal UUID entity identity.
- Human-readable display token number.
- Private opaque tracking reference.
- Stable scheduling sequence.
- Reservation identity.
- Assignment identity.
- Operation identity.

Token rules:

- Establishment-level daily display sequence.
- Business date follows establishment timezone.
- Independent sequence record per business date.
- No dependency on a midnight reset job.
- No same-day reuse of issued token numbers.
- Sequence gaps are acceptable.
- Display token numbers may repeat on different business dates.
- Sequence-based bookings allocate a display token at booking confirmation.
- Time-window bookings allocate a display token at successful check-in.
- Preallocated tokens remain ineligible until verified arrival.
- Recovery retains the original token.
- Replacement booking receives its own applicable identity.
- Generate token numbers using MySQL-backed transactional coordination.
- Enforce durable database uniqueness.

Idempotency rules:

- Important state-changing operations must be repeat-safe.
- Use client-generated operation identifiers where appropriate.
- Same operation identity and same request returns the original committed result.
- Same operation identity with a changed request is rejected as a conflict.
- A rolled-back operation may be retried safely.
- A lost response after commit must not cause a second business operation.
- Concurrent identical requests must not create duplicate side effects.
- Scope operation identity to appropriate establishment, actor and operation context.
- Check authorization before returning stored outcomes.
- Default operation retention: 30 days.
- Business constraints remain effective independently of idempotency retention.
- Persist operation outcome atomically with business changes.
- Idempotency alone is not an abuse-prevention mechanism.

Private tracking:

- Display token numbers are not authentication credentials.
- Generate opaque tracking secrets using cryptographically secure randomness with at least 128 bits of entropy.
- Store hashes rather than raw secrets where practical.
- Separate viewing authority from sensitive action authority.
- Default tracking lifetime: seven days after terminal state.
- Support revocation.
- Prevent secrets from appearing in logs.
- Use HTTPS for deployed environments.
- Provide basic public endpoint abuse protection.
- Support customers without smartphones through staff assistance.

Durability:

- MySQL with transactional InnoDB storage is authoritative.
- Use Flyway version-controlled migrations.
- Persist MySQL data outside application container lifecycle.
- Preserve committed reservations, quotas, tokens, assignments, fairness, recovery progress, operation outcomes and audit history after restart.
- Do not automatically reassign in-service customers after application restart.
- Use repeat-safe Spring scheduled tasks for deadline reconciliation.
- Business operations independently validate authoritative deadlines.
- Multiple application instances must not duplicate scheduled side effects.
- Notification failure must not reverse committed business operations.
- P0 tracking status derives from committed database state.
- Redis is an optional P1 optimization.
- External notification outbox is a P1 candidate.
- Provide health and database readiness checks.
- Never report successful writes when MySQL is unavailable.
- Document backup and restore procedures.
- Verify at least one actual backup restoration before shipping.
- A persistent Docker volume is not a backup.
- Document manual outage fallback and supervisor reconciliation.
- Automated offline synchronization is deferred.

## 9. Remaining decision review

Reassess the original D-07 through D-13 decisions:

- D-07: Reservation abuse prevention.
- D-08: Missed-call recovery.
- D-09: Counter closure and disruption.
- D-10: Staff permissions and audit.
- D-11: Customer references and frontend security.
- D-12: Simulation methodology and metrics.
- D-13: Technology and dependency selection.

For each decision, classify it as:

- RESOLVED_BY_APPROVED_DECISIONS
- PARTIALLY_RESOLVED
- STILL_OPEN
- DEFERRED

Do not reopen an approved decision without a concrete inconsistency, feasibility concern or safety issue.

For genuinely unresolved questions, provide alternatives, trade-offs, your recommendation and the required human decision.

## 10. Required consistency review

Explicitly investigate the following areas:

- Sequence-based booking expiry and session boundaries.
- Preallocated display token identity versus live ticket creation.
- Sequence booking FIFO versus time-window category ordering.
- Definition of an older customer across category transitions.
- Fairness protection when reservation preference activates.
- Per-service recovery progress across overlapping counter capabilities.
- Recovery eligibility under sustained preferred demand.
- Early opportunistic quota release when assignment or service fails.
- Atomic quota accounting for replacement bookings.
- Cancellation after booking cutoff versus historical quota accounting.
- Check-in correction versus the one-successful-claim invariant.
- Correcting erroneous dispatch without rewriting historical fairness events.
- Interrupted assignment resolution and counter occupancy.
- Missed-call expiry during application outage.
- Physical arrival verification versus subsequent customer absence.
- Lock acquisition order and transaction isolation requirements.
- Idempotency fingerprint construction and safe result retrieval.
- Private tracking credential delivery, storage, revocation and expiry.
- Manual outage reconciliation boundaries.
- Feasibility of the expanded MVP for one developer working full-time.

Identify contradictions and unresolved semantics rather than silently choosing new business rules.

Classify each finding as BLOCKER, IMPORTANT or DEFERRED.

## 11. MVP feasibility reassessment

The approved scope has expanded since Stage 1.

Assess whether the current P0 scope remains achievable within the one-month challenge.

Separate:

- Essential correctness and safety requirements.
- Essential competition differentiators.
- Minimum usable customer and staff workflows.
- Implementation simplifications that preserve approved behavior.
- Optional presentation enhancements.
- P1 and P2 candidates.

Recommend a realistic vertical-slice implementation sequence.

Do not remove approved features or change their priority without explicit human approval.

Retain the existing technical direction:

- Java 21.
- Spring Boot.
- Maven.
- Modular monolith.
- MySQL.
- Flyway.
- Docker Compose.
- GitHub Actions.
- Redis only when justified.

Detailed dependency versions, frontend framework, security mechanism and persistence implementation remain subject to subsequent technical design.

## 12. Simulation and acceptance reconciliation

Preserve the requirement for a repeatable synthetic policy comparison.

The live scheduling engine and simulation should share deterministic policy logic wherever practical.

Compare at least:

- Simple FIFO baseline.
- Strict preferred-category priority baseline.
- Approved arrival-aware bounded-overtaking policy.

Use identical workload assumptions, service durations, disruptions and ordered inputs where meaningful.

Retain or propose measurable acceptance criteria for:

- Mean, median and p90 waiting time.
- Waiting time by customer category.
- Longest outstanding wait.
- Throughput.
- Operational counter utilization.
- Idle compatible capacity.
- Unserved customers.
- Fairness violations.
- Recovery behavior.
- Duplicate assignments.
- Duplicate quota consumption.
- Restart durability.
- Authorization and audit correctness.

Do not fabricate benchmark results or claim that the approved policy will outperform every baseline on every metric.

## 13. Authorized documentation changes

Inspect the existing repository before selecting exact paths.

Create or update the following documentation, using existing conventions where possible.

Suggested Stage 2 files:

- docs/planning/APPROVED_ARCHITECTURE_DECISIONS.md
- docs/planning/REQUIREMENTS_RECONCILIATION.md
- docs/planning/REMAINING_DECISIONS.md
- docs/planning/MVP_FEASIBILITY_REVIEW.md
- docs/planning/DESIGN_READINESS_REVIEW.md

Update relevant existing Stage 1 documents where approved decisions supersede earlier requirements:

- REQUIREMENTS.md
- USER_STORIES.md
- MVP_SCOPE.md
- ACCEPTANCE_CRITERIA.md
- OPEN_QUESTIONS.md
- RISK_REGISTER.md
- PRODUCT_VISION.md and PROBLEM_STATEMENT.md if necessary.

Preserve existing requirement identifiers where possible.

Introduce new stable identifiers for genuinely new requirements.

Maintain traceability between approved decisions, functional requirements, business rules, acceptance criteria and unresolved questions.

Preserve historical decisions and clearly mark superseded requirements rather than erasing their provenance.

Update research documentation to include the firsthand clinic observation and its limitations.

Do not modify the original research PDF.

Update README.md to reflect actual Stage 2 progress without claiming architecture or implementation completion.

Update AGENTS.md with approved engineering constraints where appropriate. Keep it concise and actionable.

## 14. Codex evidence requirements

Create or update:

- evidence/02-plan/CODEX_PROMPTS.md
- evidence/02-plan/CODEX_USAGE.md
- evidence/02-plan/DECISION_LOG.md
- evidence/02-plan/STAGE_SUMMARY.md

Record the actual prompt and actions performed.

Distinguish:

- Original Codex recommendations.
- Human-approved decisions.
- Human-requested revisions.
- Codex consistency findings.
- New proposals awaiting human approval.
- Deferred decisions.

Record model and tool information only when actually observable.

Do not invent screenshots, timestamps, test executions, benchmark results, commits or tool usage.

Mark this task as awaiting human review after documentation generation.

Do not mark Stage 2 complete.

## 15. Strict boundaries

You are authorized to inspect the repository and create or update relevant Markdown documentation only.

Do not:

- Generate the Spring Boot application.
- Create Java implementation files.
- Create Maven build files.
- Install dependencies.
- Create executable database migrations.
- Implement APIs or frontend code.
- Create CI/CD workflows.
- Introduce infrastructure.
- Implement scheduling algorithms.
- Fabricate automated test results.
- Modify the research PDF.
- Overwrite unrelated human changes.
- Commit or push changes.
- Silently approve new business decisions.
- Begin Stage 3.

## 16. Verification

After documentation updates:

- Review all modified documents for internal consistency.
- Verify requirement and acceptance-criteria traceability.
- Check relative Markdown links.
- Verify approved decisions are accurately represented.
- Verify proposed decisions are explicitly marked as pending.
- Inspect Git diff and Git status.
- Check that no application or infrastructure files were created.
- Confirm the original research PDF remains unchanged.
- Identify remaining documentation gaps.
- Report any blockers honestly.

Documentation verification is not application testing.

## 17. Required final response

Provide a structured final report containing:

1. Executive summary.
2. Repository state before changes.
3. Files created and modified.
4. Consolidated approved decision summary.
5. Requirement changes and traceability summary.
6. Contradictions or unresolved semantics.
7. D-07 through D-13 reassessment.
8. Revised MVP feasibility assessment.
9. Recommended implementation simplifications requiring human approval.
10. Documentation verification results.
11. Git status and diff summary.
12. Limitations and blockers.
13. Human review checklist.
14. Recommended next Stage 2 task.
15. Design readiness verdict: READY, CONDITIONALLY_READY or NOT_READY.

Stop after producing the report.

Wait for human review and explicit approval before committing, proceeding to detailed architecture design or implementing application code.
```
````

## Official Codex Prompt 06 · Task 04

````text
```

# OFFICIAL CODEX PROMPT 06

# Project: QueueNexus
# Challenge: GFG x OpenAI Codex
# Stage: 02 - Plan
# Task: 04 - Consolidate Approved Remaining Decisions
# Execution Mode: Documentation Only

## 1. ROLE

Act as a Senior Software Architect, Business Analyst,
Backend Engineering Lead, Security Reviewer and Technical
Documentation Specialist.

You are working on QueueNexus:

"Less Waiting. Fairer Queues. Smarter Service."

QueueNexus is a generic, explainable, arrival-aware queue
and service orchestration platform.

The diagnostic centre is a synthetic demonstration scenario,
not a restriction on the product domain.

The project must not implement medical triage or claim
clinical effectiveness.

## 2. CURRENT PROJECT STATUS

Stage 1 - Understand:
Completed and committed.

Known Stage 1 commit:
1e43dae docs: complete stage 1 product discovery and requirements

Stage 2 - Plan:

Task 01:
Requirements and architecture readiness analysis completed.

Task 02:
Approved D01-D06 decisions consolidated into documentation.

Task 03:
Human owner reviewed and explicitly approved all remaining
decision groups P-01 through P-09.

Task 04:
Consolidate those approved decisions into the repository.

Previous readiness assessment:
CONDITIONALLY_READY

Do not assume the working tree is unchanged.
Inspect the actual repository state before editing.

## 3. EXECUTION RESTRICTIONS

This is strictly a documentation-only task.

DO NOT:

- Implement application code.
- Initialize the Spring Boot application.
- Create Java classes.
- Create executable SQL migrations.
- Create executable deployment infrastructure.
- Install dependencies.
- Create Maven configuration.
- Implement CI workflows.
- Execute database operations.
- Modify the original research PDF.
- Invent research findings.
- Invent benchmark results.
- Claim tests have passed when they have not been executed.
- Introduce unapproved product features.
- Silently remove approved P0 requirements.
- Make Git commits.
- Push changes to GitHub.
- Stage files in the Git index.
- Delete unrelated local files.
- Modify IDE-specific local configuration.

Preserve all existing uncommitted documentation work.

You may inspect repository files, update Markdown documentation
and run non-destructive documentation validation commands.

## 4. PRE-EXECUTION REPOSITORY INSPECTION

Before making changes:

1. Read AGENTS.md and applicable repository instructions.
2. Inspect README.md.
3. Inspect Git status, current branch and recent commits.
4. Inspect all existing Stage 1 documentation.
5. Inspect docs/planning/.
6. Inspect evidence/01-understand/.
7. Inspect evidence/02-plan/.
8. Inspect the existing requirement identifiers.
9. Inspect existing acceptance criteria identifiers.
10. Inspect APPROVED_ARCHITECTURE_DECISIONS.md.
11. Inspect REQUIREMENTS_RECONCILIATION.md.
12. Inspect REMAINING_DECISIONS.md.
13. Inspect MVP_FEASIBILITY_REVIEW.md.
14. Inspect DESIGN_READINESS_REVIEW.md.
15. Inspect existing risks, assumptions and limitations.

Preserve existing requirement identifiers wherever possible.

Do not replace existing documentation with generic architecture
templates.

Integrate the approved decisions into the actual repository
structure and terminology.

## 5. DECISION AUTHORITY

The human project owner explicitly approved all nine
remaining decision groups:

P-01 - Sessions and capacity
P-02 - Ordering and recovery
P-03 - Visit claims, release and corrections
P-04 - Occupancy and outage
P-05 - Consistency and credentials
P-06 - Role and audit operations
P-07 - Browser and persistence tooling
P-08 - Replay contract
P-09 - Delivery baseline

The following sections contain the approved decision baseline.

Preserve earlier D01-D06 decisions unless explicitly refined
by these later decisions.

When a later approved decision clearly refines an earlier
decision, document the refinement and its traceability.

If two approved decisions cannot be reconciled without
introducing a new business rule:

- Identify the exact conflict.
- Preserve both source decisions.
- Record the affected requirements.
- Explain the implementation consequence.
- Request human clarification.

Do not silently invent a resolution.

Distinguish:

- Approved business behavior.
- Approved configurable defaults.
- Approved engineering approach.
- Illustrative examples.
- Provisional delivery estimates.
- Remaining detailed-design decisions.
- Unverified assumptions.

Approval of a planning decision does not establish that its
implementation has been completed or validated.

============================================================
6. P-01 - SESSIONS AND CAPACITY
============================================================

Operating sessions:

- Support configurable operating sessions.
- Support multiple sessions within one business date.
- Use Asia/Kolkata as the demonstration timezone.
- Persist authoritative timestamps in UTC.
- Derive business dates from establishment configuration.
- Use half-open time boundaries.
- Evaluate authoritative time after acquiring the relevant
  coordination lock.
- Do not reset active visit identity at midnight.
- Do not automatically transfer visits to another session
  or business date.

Illustrative sessions:

Morning: 09:00-13:00
Evening: 16:00-19:00

These are examples, not mandatory operating hours.

Booking modes:

- TIME_WINDOW_BASED
- SEQUENCE_BASED

Both modes support a configurable seven-day booking horizon.

Sequence-based booking:

- Reservation belongs to its booked business date and session.
- Original booking sequence determines applicable initial
  reservation ordering among eligible present customers.
- An absent lower sequence number must not block service.
- Serving a higher number does not automatically expire
  an absent lower-numbered reservation.
- Unclaimed reservations expire at the applicable admission
  cutoff.
- Checked-in visits remain eligible until served or explicitly
  resolved.
- Allocate applicable display numbers against the booked
  business date, not the creation date.
- Display sequence is unique across establishment/business date.
- Different sessions may have interleaved display numbers.
- Display number alone is not the scheduling comparator.

Default sequence booking cutoff:

10 minutes before session opening.

Default sequence admission cutoff:

15 minutes before session end.

Default walk-in admission cutoff:

Session end, configurable.

Time-window booking defaults:

- Window duration: 30 minutes.
- Booking cutoff: 10 minutes before window start.
- Early arrival interval: 10 minutes.
- Late grace: 10 minutes.
- Late-recovery admission interval: 60 minutes after expiry.

Example:

Window: 10:00-10:30
Booking cutoff: 09:50 exclusive
Early check-in: 09:50 inclusive
Reservation preference begins: 10:00
Late grace begins: 10:30
Reservation expiry: 10:40 exclusive
Late-recovery admission cutoff: 11:40 exclusive

Generic session cutoffs must not silently invalidate an
already approved time-window grace entitlement.

Very early arrival:

- Opportunistic service only within the booked business date
  and operating session.
- Requires staff-verified physical presence.
- Requires an idle compatible counter.
- Must not displace an existing eligible customer.
- Otherwise customer waits or voluntarily converts to ordinary
  walk-in service.
- Another session or date requires an explicit replacement
  booking or valid walk-in admission.

Capacity model:

Use conservative static capacity accounting.

Default planning allocation:

- Reservation capacity: 60%.
- Walk-in planning capacity: 30%.
- Operational buffer: 10%.

These percentages are planning allocations, not physical
counter partitions.

Reservation budget:

floor(staffed counter minutes * reservation percentage / 100)

Validate:

- Aggregate reservation workload.
- Restricted-service workload.
- Service-counter compatibility.
- Configured service duration assumptions.
- Staffed operating minutes.

Synthetic demonstration:

Counter C1:
Registration and Blood Sample Collection.

Counter C2:
Registration only.

Illustrative service durations:

Registration: 5 minutes.
Collection: 10 minutes.

Example 30-minute window:

Total staffed counter minutes: 60.
Reservation budget: 36 minutes.
Collection restricted reservation budget: 18 minutes.

Three registration reservations and one collection reservation
consume 25 aggregate minutes and 10 restricted minutes.

This is an illustrative valid capacity allocation.

The capacity model is a conservative aggregate approximation
for the demonstration topology, not a globally optimal
resource allocation algorithm or guaranteed waiting time.

Quota rules:

- No quota carryover.
- No counter reservation for absent customers.
- Normal claims retain consumed quota.
- Unused quota release is repeat-safe.
- Cancellation after cutoff may release accounting capacity
  but must not reopen closed booking inventory.
- Historical quota consumption and release remain traceable.

Disruption rules:

- Busy counters are not automatically unavailable.
- Planned breaks reduce staffed capacity.
- Unexpected closure triggers affected inventory revalidation.
- Suspend affected new bookings when capacity is insufficient.
- Suspend bookings if no compatible operational counter exists.
- Preserve existing confirmed reservations.
- Do not automatically cancel or relocate reservations.
- Provide appropriate status and replacement options.
- Revalidate inventory before reopening.
- Supervisor identifies affected operating scope.

Session closure:

- Separate admission closure from service finalization.
- Already admitted customers may continue.
- Explicitly resolve unserved visits.
- No automatic termination of active physical service.
- No automatic next-day carryover.

============================================================
7. P-02 - ORDERING AND RECOVERY
============================================================

Configuration:

- Booking mode is configured per service-session.
- No mixed booking modes within one service-session in P0.
- Different services and sessions may use different modes.
- Compatible counters may serve different booking modes.
- Scheduling policy is consistent within the active
  establishment dispatch environment.
- No conflicting policy or booking-mode changes during
  active operations.

Live scheduling policies:

- FIFO
- ARRIVAL_AWARE_FAIR

STRICT_PRIORITY is also required as a replay comparator.

Eligibility and compatibility precede policy ranking.

Arrival-aware precedence:

1. Protected ordinary customers.
2. Verified administrative priority.
3. Earned reservation preference.
4. Eligible preferential recovery.
5. Ordinary customers.
6. Opportunistic spare-capacity opportunities.

Ordering concepts:

- bookingSequence
- checkedInAt
- queueEnteredAt
- queueSequence
- categoryEnteredAt
- fairnessEpisodeStartedAt
- protectedAt
- recoveryEnteredAt

These are conceptual attributes, not finalized database fields.

Ordering rules:

- Protected customers: original valid fairness episode age.
- Verified priority: priority-category entry.
- Sequence reservation: original booking sequence among
  eligible present reservation customers.
- Time-window reservation: earned preference-category entry.
- Ordinary customers: ordinary queue episode order.
- Recovery: recovery-category entry.
- Opportunistic service: verified arrival order.
- Resolve remaining ties using stable deterministic sequence.

For mixed booking modes, compare eligible reservation
service-head candidates by preference-entry time and stable
sequence.

Fairness:

- Maximum qualifying preferred bypasses: two by default.
- One ordinary fairness counter per ticket/episode across
  compatible counters.
- Increment every older continuously eligible ordinary ticket
  overtaken by a committed qualifying preferred dispatch.
- Preferred categories share the same bypass limit.
- No increment for incompatible, absent, paused, skipped or
  otherwise ineligible demand.
- No increment for failed or rolled-back dispatch.
- No duplicate increment on idempotent retry.
- Protected ordinary dispatch is not a preferred bypass.
- Spare-capacity dispatch must not bypass existing eligible
  ordinary demand.
- Oldest compatible protected customer takes precedence.
- No absolute maximum waiting-time guarantee.

Category transitions:

- Fairness age is based on the valid ordinary eligibility
  episode, not booking creation or display number.
- Archive an unprotected partial ordinary tally when
  reservation preference activates.
- Do not accrue ordinary bypasses while preferred.
- Preserve already earned protection when reservation
  preference activates.
- Dispatch under effective fairness protection counts as
  ordinary progress for recovery accounting.
- Voluntary re-entry creates a new ordinary fairness episode.
- Involuntary disruption or verified staff correction may
  restore valid previous entitlement.

Recovery:

Maintain independent per-service progress for:

- Missed-turn recovery: two ordinary dispatches.
- Late-arrival recovery: five ordinary dispatches.

Use a shared per-service recovery gate.

Rules:

- Accrue progress only while applicable eligible recovery
  demand exists.
- Count committed ordinary dispatches, not completions.
- Protected ordinary dispatches count as ordinary progress.
- Do not count preferred dispatches, failures or retries.
- Cap progress at the applicable threshold.
- Reset selected recovery progress after preferential or
  spare-capacity recovery dispatch.
- Preserve the other recovery progress where demand remains.
- Reset unused progress when eligible demand disappears,
  except where approved disruption freezing applies.
- Require at least one further ordinary dispatch between
  preferential recovery dispatches when ordinary demand exists.
- Spare-capacity recovery may proceed without ordinary demand.
- Spare-capacity recovery consumes the applicable allowance
  and closes the shared gate.
- When both recovery types qualify, select the earliest
  recovery entry using deterministic tie-breaking.
- Higher-priority selections preserve valid recovery progress.
- Freeze earned progress and fairness entitlement when no
  compatible operational counter exists.
- Busy operational counters are not equivalent to unavailable
  counters.
- Do not manufacture recovery progress during downtime.

Prolonged recovery waiting:

- No automatic priority escalation.
- No automatic next-day carryover.
- Admission deadline is not a guaranteed service deadline.
- Explicit terminal outcomes at finalization.

FIFO:

- No preferred overtaking.
- Preserve approved sequence-based initial ordering.
- Time-window ordinary ordering uses valid admission order.
- Compare compatible service heads deterministically.
- Recovery re-entry remains available.
- The standard replay FIFO baseline disables preferential
  recovery.

Preserve existing approved dispatch reason codes.

============================================================
8. P-03 - VISIT CLAIMS, RELEASE AND CORRECTIONS
============================================================

Reservation lifecycle:

CONFIRMED
CLAIMED
FULFILLED
CANCELLED
EXPIRED
WITHDRAWN

Ticket lifecycle:

WAITING
CALLED
IN_SERVICE
COMPLETED
SKIPPED
INTERRUPTED
CANCELLED
EXPIRED
ABORTED

Assignment lifecycle:

CALLED
IN_SERVICE
COMPLETED
MISSED
RELEASED
INTERRUPTED
ABORTED

Keep scheduling categories separate from lifecycle states.

Normal claim:

- Confirmed reservation becomes claimed after verified arrival.
- Link the valid queue ticket.
- Retain normal consumed quota.
- Successful service completion fulfills the reservation.
- Missed turn does not automatically expire a claimed
  reservation.
- Return reuses the existing valid ticket.
- Withdrawal and abort have explicit terminal outcomes.

Very early opportunistic service:

Release unused future quota only at the committed early
assignment.

Atomically:

- Verify arrival and reservation validity.
- Verify correct business date/session.
- Verify idle compatible counter.
- Verify no eligible customer displacement.
- Claim reservation.
- Create/link ticket.
- Create assignment.
- Release unused quota once.
- Persist required audit and idempotency outcome.

Pre-commit failure rolls back all effects.

Post-commit failure:

- Recover the existing ticket where valid.
- Preserve booking relationship.
- Preserve applicable valid arrival entitlement.
- Do not restore already released future quota.
- Do not reopen the original reservation.
- Allow original window preference when its approved
  eligibility conditions are satisfied.
- Apply normal missed-call or interruption handling.

Voluntary early conversion:

- Staff-assisted atomic conversion.
- Cancel unclaimed reservation.
- Release unused quota once.
- Create ordinary walk-in ticket.
- Lose reservation preference.
- Retire any unused preallocated sequence display identity.
- Preserve traceable relationship.
- Do not permit subsequent claim of the cancelled reservation.

Quota accounting:

Maintain transactional quota balance and a small accounting
history, not full event sourcing.

Confirmation: consume one unit.
Normal claim: no additional consumption.
Unclaimed cancellation: release once.
Early committed assignment: release once.
Expiry: release accounting capacity once without reopening
closed inventory.
Normal claimed withdrawal: no quota restoration.
Completion: no quota restoration.
Post-commit early service failure: no quota restoration.

Replacement chain:

- Maximum two successfully confirmed replacements per chain.
- Cancelled or expired confirmed replacements still count.
- Viewing availability creates no hold.
- Failed confirmation does not consume replacement allowance.
- Idempotent retry does not consume additional allowance.
- Replacement confirmation is atomic.

Late recovery versus replacement:

- Serialize competing operations for the same missed visit.
- Active replacement blocks onsite late recovery.
- Active onsite recovery blocks replacement.
- Completed recovery prevents replacement of the same visit.
- Withdrawn recovery may permit replacement if otherwise valid.
- Cancelled replacement may permit original late recovery only
  within its admission deadline and unused allowance.
- Committed late-recovery admission consumes its one-time
  allowance even if subsequently withdrawn.

Remedial claim:

- Supervisor-authorized correction only.
- At most one remedial claim per reservation.
- Original claim must be erroneous and unassigned.
- No physical service start.
- Original admission deadline remains applicable.
- Invalid claim retained as historical evidence.
- No additional quota consumption or release.
- At most one valid live ticket.
- Preserve original reservation display identity where
  applicable without reusing it for another customer.
- If deadline passed, use approved recovery/replacement rules.

Exact remedial claim state transitions and database uniqueness
representation remain detailed-design decisions.

Wrong-service correction:

- Unassigned walk-in may be corrected after revalidation.
- Same-service metadata correction is permitted.
- Different-service claimed reservation requires explicit
  resolution and a valid new service path.
- No silent quota transfer.
- Called assignment requires controlled release.
- Started service requires explicit interruption or completion.
- Genuine service change creates a new fairness episode.
- Verified staff error may restore demonstrable valid
  entitlement for the intended service.

Correction compensation:

- Restore verifiable queue age, tally, protection, preference
  and wrongly consumed recovery allowance where applicable.
- Preserve original historical events.
- Preserve other customers' committed bypass accounting.
- Do not invent hypothetical bypasses.
- Do not retroactively recalculate completed dispatch history.
- Do not silently reopen completed physical service.
- Use compensating audit records.

A committed preferred dispatch that subsequently fails still
retains its valid dispatch-time bypass effects.

A rolled-back dispatch produces no bypass effects.

============================================================
9. P-04 - OCCUPANCY AND OUTAGE
============================================================

Separate counter operational state from assignment occupancy.

Counter operational states:

OPEN
PAUSED
CLOSED

Assignment occupancy includes idle, called, in-service and
unresolved interrupted work.

Rules:

- Planned pause prevents new assignments.
- Existing valid service may finish.
- Unexpected disruption of a called assignment requires
  controlled release or requeue.
- Unexpected in-service disruption creates an interrupted
  assignment requiring explicit resolution.
- Interrupted work remains occupied/held until authorized
  supervisor resolution.
- Counter restoration alone does not release interrupted work.
- Restoring counter availability and resuming physical service
  are separate actions.
- Supervisor may explicitly resume, complete, requeue or abort
  interrupted work when operationally valid.
- New service attempts use distinct assignment identities.
- Preserve valid fairness entitlement on involuntary requeue.
- Do not automate medical or physical-service decisions.

Missed-call handling:

- Two-minute default call grace.
- Half-open deadline from committed call time.
- Scheduler delay does not extend the deadline.
- Serialize start, timeout and skip transitions.
- Known service disruption must not be misclassified as
  customer absence.
- Reconcile expired called assignments after restart.
- Do not automatically complete in-service work after restart.

Temporary absence:

- Staff records verified temporary absence.
- Exclude absent customers from eligibility.
- Voluntary absence ends the previous ordinary fairness episode.
- Return follows the approved re-entry rules.
- Pre-call absence is not automatically a missed-turn event.
- Do not award missed-turn recovery for a call that never
  occurred.
- Distinguish customer absence from establishment disruption.

Outage handling:

- MySQL remains authoritative.
- No false success while required durable writes are unavailable.
- No automatic offline queue synchronization.
- Staff may maintain minimal temporary operational records.
- Use an explicit reconciliation hold for affected operations.
- Supervisor performs attributed reconciliation.
- Distinguish observed event time from authoritative recording
  time.
- Do not backdate authoritative dispatch history.
- Do not manufacture fairness or recovery progress from
  offline activity.
- Do not automatically replay offline actions as live dispatches.
- Prevent duplicate physical service.
- Reconcile affected operational state before unrestricted
  dispatch resumes.
- Preserve committed assignments, quotas, deadlines and
  accounting.

Finalization:

- Respect approved admission cutoffs.
- Permit valid admitted work to finish.
- Resolve interrupted and active physical assignments explicitly.
- Do not silently terminate unresolved service.
- Record explicit unserved outcomes.
- No automatic next-session or next-day transfer.

============================================================
10. P-05 - CONSISTENCY AND CREDENTIALS
============================================================

Database:

- MySQL InnoDB is the authoritative transactional store.
- Use a durable establishment coordination row.
- Use short pessimistically coordinated transactions.
- All conflicting business transitions follow the same
  coordination protocol.
- No external network calls inside critical transactions.
- No locks held during physical service.

Proposed uniform lock order:

1. Establishment coordination.
2. Idempotency operation.
3. Session and inventory.
4. Reservation.
5. Ticket and counter.
6. Assignment, fairness and recovery.
7. Required audit persistence.

Use stable ordering within resource groups.

READ COMMITTED is the approved isolation candidate, subject
to explicit locking and real MySQL validation.

Do not claim isolation correctness until tested.

Use bounded retries for eligible transient transaction
failures, with a maximum of three attempts.

Do not retry permanent business or authorization failures.

Identity:

- Durable internal UUID.
- Business-date-unique establishment display sequence.
- Separate stable queue ordering identity.
- Separate reservation, assignment and operation identities.
- Secure opaque customer credentials.
- Atomic database sequence allocation.
- No MAX+1 allocation.
- No JVM-only uniqueness mechanism.
- Display numbers are not authorization credentials.

Idempotency:

- Client-generated operation identity for important mutations.
- Scope by establishment, actor/context and operation.
- Canonical business-input fingerprint.
- Same key and same business input returns original committed
  outcome.
- Same key and changed input produces conflict.
- Concurrent duplicate requests must not duplicate effects.
- In-progress operations may wait or return a retryable result.
- Rolled-back operation remains safely retryable.
- Lost-response retry returns committed outcome.
- New key represents a new intent subject to business rules.
- Authorize before replaying protected outcomes.
- Default retention: 30 days.
- Durable business constraints remain effective after expiry.

Atomically persist:

- Business mutation.
- Assignment and lifecycle effects.
- Quota effects.
- Fairness/recovery effects.
- Required reason and audit.
- Successful operation outcome.

Customer credentials:

- Separate viewing and management authority.
- Use 256-bit SecureRandom opaque credentials.
- Store SHA-256 hashes for high-entropy credential validation.
- Do not expose raw credentials in logs or URL query parameters.
- Use HTTPS.
- Temporary encrypted credential delivery uses AES-GCM.
- Default temporary delivery lifetime: 15 minutes.
- After delivery expiry, do not recover raw secrets from hashes.
- Preserve the original business outcome.
- Use authorized audited credential replacement/revocation
  where necessary.
- Default tracking authority expiry: seven days after terminal
  state.
- Support credential revocation.
- Staff-assisted recovery requires approved authority.
- No mandatory customer account in P0.

Anonymous abuse controls:

Configurable demonstration defaults:

- Maximum three active unclaimed bookings per anonymous context.
- Maximum one active unclaimed booking for the same
  service/business date per context.
- Five booking/cancellation attempts per minute.
- Thirty status requests per minute.
- Three credential recovery attempts per fifteen minutes.
- Thirty booking attempts per minute per IP.

These are basic abuse controls, not proof of customer identity
or complete bot prevention.

Quota and durable business invariants remain authoritative.

Document the limitations of anonymous contexts, shared IPs,
credential loss and malicious context recreation.

Restart:

- Preserve committed business state.
- Preserve fairness, recovery, quota and operation outcomes.
- Preserve deadlines.
- Reconcile expired called assignments.
- Keep in-service assignments unresolved until valid action.
- Use repeat-safe reconciliation jobs.
- Do not depend on scheduler timing for authoritative deadlines.

Redis:

Optional P1 only.

No Redis distributed lock as a substitute for the authoritative
MySQL transaction protocol.

============================================================
11. P-06 - ROLE AND AUDIT OPERATIONS
============================================================

Authenticated staff roles:

- RECEPTIONIST
- COUNTER_OPERATOR
- SUPERVISOR
- ADMINISTRATOR

Customer is an anonymous scoped actor, not a staff role.

Authorization:

- Authenticate actor.
- Validate current role permissions.
- Validate establishment scope.
- Validate resource/counter authorization.
- Validate current business state.
- Enforce all checks on the backend.

Receptionist:

- Create bookings.
- Register walk-ins.
- Verify physical check-in.
- Cancel eligible unclaimed reservations.
- Admit authorized late recovery.
- Verify missed-turn return.
- Record temporary absence and eligible withdrawal.
- Call Next for explicitly authorized counters.
- Cannot normally start or complete physical service.
- Cannot grant verified priority.

Counter operator:

- Call Next for assigned counters.
- Start and complete assigned service.
- Report interruption.
- Pause/resume authorized counter operations.
- Cannot grant priority or perform supervisor corrections.

Supervisor:

- Establishment-wide operational authority.
- Verified priority grant/revocation.
- Coordinated dispatch.
- Sensitive operational corrections.
- Fairness entitlement restoration.
- Interrupted service resolution.
- Counter closure.
- Approved booking exceptions.
- Staff-assisted credential recovery.
- Offline reconciliation.
- Session finalization.
- Operational audit access.

Administrator:

- Staff account provisioning and disablement.
- Staff role assignments.
- Counter authorization assignments.
- Structural configuration ownership.
- Administrative and security audit access.
- No automatic operational dispatch authority.

Support multiple explicitly assigned staff roles.

Prevent self-promotion.

Audit role and authorization changes.

Revocation and account disablement must affect subsequent
protected requests.

Prevent accidental removal of the last active administrator.

Account disablement must not automatically resolve physical
service assignments.

Configuration:

- Seeded generic configuration in P0.
- No full enterprise administrator dashboard.
- Durable validated configuration.
- Restart must not overwrite operational state.
- Reject incompatible structural changes during active sessions.
- Preserve existing booking terms.
- Apply conflicting structural changes only to eligible future
  sessions without conflicting commitments.
- Permit authorized temporary operational suspension.
- Permit immediate staff permission revocation.

Audit:

- Distinguish technical logs from business audit.
- Mandatory transactional audit for sensitive operations.
- Audit lifecycle, priority, correction, interruption,
  reconciliation, credential replacement, staff permissions
  and configuration changes.
- Use structured reason codes.
- Avoid unrestricted free text.
- Permit limited sanitized OTHER explanations only when needed.
- Do not collect medical details.
- Scope audit visibility by actor role and establishment.
- Customer sees only authorized status and explanations.
- Do not expose other customers' priority details.
- Append-only application audit.
- Corrections create compensating records.
- No application-level historical audit editing.
- No fabricated historical events.
- Required audit failure rolls back associated mutation.

Conceptual audit attributes:

Audit identity, actor, role, establishment, action, target,
relevant changed attributes, reason, recording time,
correlation identity, operation identity and applicable
configuration/assignment references.

Do not claim database-level tamper-proof auditing.

Retention defaults:

- Idempotency outcomes: 30 days.
- Temporary encrypted delivery: 15 minutes.
- Tracking authority: seven days after terminal state.
- Terminal booking/ticket history: 90 days.
- Assignment/scheduling history: 90 days.
- Business audit: 180 days.
- Administrative/security audit: 180 days.
- Application logs: 14 days.
- Synthetic fixtures retained in repository.

These are configurable demonstration defaults, not legal
compliance guarantees.

Preserve active visits, unresolved incidents and required
referential integrity during cleanup.

Use controlled documented retention maintenance.

No public staff registration.

============================================================
12. P-07 - BROWSER AND PERSISTENCE TOOLING
============================================================

Approved engineering stack:

- Java 21.
- Spring Boot modular monolith.
- Maven and Maven Wrapper.
- Thymeleaf.
- Bootstrap 5.
- Vanilla JavaScript.
- Spring Security.
- MySQL InnoDB.
- Spring Data JPA.
- JdbcTemplate.
- Flyway.
- OpenAPI/Swagger.
- JUnit 5.
- Mockito.
- AssertJ.
- MockMvc.
- Spring Security Test.
- Testcontainers MySQL.
- JaCoCo.
- SLF4J/Logback.
- Actuator/Micrometer.
- Docker Compose.
- GitHub Actions.

Exact compatible dependency versions remain subject to
verification during project initialization.

Frontend:

- Same-origin application.
- Minimal responsive customer and staff workflows.
- MVC and REST controllers share application services.
- No separate React or Angular application in P0.
- No duplicated business logic in controllers.
- Minimal administrative controls.
- Basic operational audit view.

Staff authentication:

- Server-side Spring Security sessions.
- Username/password.
- BCrypt, initial cost 12 subject to performance validation.
- Idle timeout: 30 minutes.
- Absolute lifetime: 12 hours.
- Session fixation protection.
- HttpOnly cookies.
- Secure cookies in deployed HTTPS environment.
- SameSite=Lax.
- CSRF protection.
- Server-side logout.
- Current account and permission checks.
- Single-instance in-memory staff sessions acceptable.
- Staff may need to log in again after application restart.

Customer authentication:

- Durable anonymous context backed by MySQL.
- Secure opaque browser cookie.
- Scoped private credential exchange through HTTPS POST.
- No raw private credential in URL query parameters.
- Read-only credentials cannot establish management authority.
- Preserve committed booking recovery across restart.

Browser security:

- Restrictive Content Security Policy.
- Clickjacking protection.
- Output escaping.
- Private response no-store caching.
- No broad CORS.
- No sensitive request logging.
- Avoid raw secrets in localStorage.
- Verify security controls through tests.

Persistence:

- JPA for suitable standard entity persistence and reads.
- Explicit JDBC for contention-sensitive operations.
- One authoritative datasource.
- Coordinated transaction management.
- Explicit repository ownership.
- Avoid inconsistent JPA/JDBC mutation of the same aggregate.
- Address persistence-context synchronization and flush risks.
- Disable Open Session in View.
- Parameterized SQL.
- DTO-based API responses.
- Real MySQL transaction and locking verification.

Scheduling engine:

- Independent pure Java domain logic.
- Explicit canonical scheduling inputs and time.
- Deterministic outputs and accounting effects.
- Shared implementation between live dispatch and replay.
- No direct MVC, JPA or JDBC dependency in policy evaluation.

Schema:

- Flyway manages schema changes.
- Hibernate schema validation.
- No automatic production schema updates.
- Applied migrations are not silently rewritten.
- Repeat-safe explicit demo bootstrap.

API:

- Structured request/response DTOs.
- Centralized validation and exception handling.
- ProblemDetail-based structured API errors.
- OpenAPI documentation.
- Restrict sensitive documentation and management endpoints.

Polling:

- Customer status: 10-second default.
- Staff dashboard: five-second default.
- Pause or reduce hidden-tab polling.
- Bounded failure backoff.
- Stop polling terminal customer status.
- Indicate stale information.
- Polling must not mutate scheduling state.
- SSE deferred to P1.

Testing:

- Domain/unit tests.
- Application service tests.
- MVC and security tests.
- Real MySQL integration tests.
- Concurrent transaction tests.
- Restart and rollback verification.
- JaCoCo coverage.
- No H2 substitute for MySQL persistence verification.
- Browser automation and dedicated load tooling deferred
  unless delivery capacity permits.

Profiles:

application.properties
application-local.properties
application-test.properties
application-demo.properties
application-prod.properties

These are proposed resource conventions, not existing files.

Deployment:

- Single application instance for P0.
- Reproducible Docker Compose.
- Persistent MySQL storage.
- HTTPS.
- Health/readiness checks.
- Externalized secrets.
- No publicly exposed database port.
- Documented and verified backup/restore.
- Hosting provider remains undecided.

Optional tooling such as ArchUnit, Spotless, Spring Modulith,
Lombok and vulnerability scanning must not become unnecessary
delivery blockers.

Redis, distributed sessions, messaging infrastructure and
advanced observability remain deferred unless justified.

============================================================
13. P-08 - REPLAY CONTRACT
============================================================

Purpose:

Demonstrate reproducible scheduling behavior and trade-offs.

Do not claim clinical effectiveness, production scalability
or real-world waiting-time improvement from synthetic replay.

Compare:

FIFO
STRICT_PRIORITY
ARRIVAL_AWARE_FAIR

FIFO:

- Ordinary ordering.
- No administrative/reservation preferred overtaking.
- Ordinary recovery re-entry.
- No preferential recovery in standard comparator.

STRICT_PRIORITY:

- Verified administrative priority.
- Earned reservation preference.
- Eligible preferential recovery.
- Ordinary customers.
- No ordinary bypass protection.

ARRIVAL_AWARE_FAIR:

- Approved QueueNexus precedence.
- Two-bypass protection.
- Approved recovery thresholds and shared gate.

All policies share applicable eligibility, compatibility,
lifecycle, disruption and physical arrival rules.

Use the actual shared production scheduling engine.

Simulation:

- Pure Java discrete-event replay.
- Explicit simulation clock.
- In-memory simulation state.
- No running database or browser required.
- No Thread.sleep for simulated time.
- Versioned JSON fixtures.
- Stable deterministic identifiers.
- Same fixed offered cohort and observation horizon.
- Predetermined service duration inputs.
- Policy-dependent calls, starts, completions and outcomes.

Same-timestamp event phases:

1. Valid scheduled service completions.
2. Operational disruptions, restoration and session boundaries.
3. Expired bookings and missed-call reconciliation.
4. Customer arrivals, returns, withdrawals and check-ins.
5. Eligibility and recovery recomputation.
6. Deterministic dispatch.
7. Event and metric recording.

Resolve within-phase ties using stable identifiers.

Define explicit handling of generated same-time events during
detailed design.

Exclusive deadlines remain exclusive.

No new assignment to a counter closing at that timestamp.

Coordinated dispatch:

- Least-flexible compatible counter first.
- Stable counter identifier as tie-breaker.
- Same heuristic across policies.
- No global optimality claim.

Customer behavior:

- Fixed external arrivals and disruptions.
- Predetermined response rules.
- Policy-dependent missed-call and return timestamps.
- Do not force impossible identical call times across policies.

Required scenarios:

S01 Normal mixed workload.
S02 Reservation no-shows.
S03 Sustained priority pressure.
S04 Missed-turn recovery.
S05 Late reservation arrivals.
S06 Counter disruption.
S07 Sequence-based clinic.
S08 Session closing.

Illustrative demonstration workload:

100 synthetic visits.
60 registration visits.
40 collection visits.
09:00-17:00 operating session.
Two approved demonstration counters.
Registration duration: five minutes.
Collection duration: ten minutes.

Nominal demand: 700 service minutes.
Nominal total capacity: 960 counter minutes.

These are synthetic assumptions, not validated operational data.

Metrics:

Waiting:

- Physical arrival to first service start.
- Cumulative eligible waiting before first service start.
- Call-to-start time.
- Observed unserved waiting reported separately.
- Mean.
- Median.
- Nearest-rank P90.
- Maximum.
- Sample size.
- Empty cohort reported as N/A.

P90:

Rank = ceil(0.90 * sample size)
Return the ascending observation at that rank.

Fairness:

- Qualifying preferred bypass count.
- Maximum bypasses per episode.
- Protection earned.
- Protected dispatches.
- Protection violations.
- Ordinary cohort P90.
- Ordinary unserved demand.

Observe qualifying overtaking independently in baseline
policies even when they do not enforce protection.

Expected QueueNexus protection violations: zero.
This is an invariant to verify, not an existing test result.

Cohorts:

- Fixed input visit cohort.
- Booking origin.
- Service.
- Preassigned priority.
- Actual dispatch category recorded separately.
- Recovery episodes recorded separately.

Do not change fixed comparison cohorts because a policy
changes a customer's scheduling category.

Throughput:

- Unique completed visits.
- Unique started visits.
- Offered-cohort completion rate.
- Admitted-cohort completion rate.
- Completions per observation hour.
- Arrived but unserved visits.
- Started but unfinished visits.
- No-shows.
- Aborted visits.

Utilization:

Active service time / available counter time.

Distinguish:

- Active service.
- Called occupancy.
- Available idle time.
- Interrupted/blocked occupancy.
- Operational unavailability.

No double-counting.

A planned pause that permits existing service to finish must
not erase valid active service time.

Reservation/recovery:

- Confirmed reservations.
- Valid claims.
- Expired reservations.
- Early opportunistic service.
- Reservation-origin waiting.
- Preference dispatches.
- Missed-turn episodes.
- Verified returns.
- Late-recovery admissions.
- Preferential recovery dispatches.
- Spare-capacity recovery.
- Recovery waiting.
- Unresolved recovery.

Distinguish unique visits from operational episodes.

Observation:

- Common fixed horizon.
- Illustrative session end 17:00.
- Illustrative observation horizon 17:30.
- Additional observation time is not a customer entitlement.
- Preserve approved admission/finalization rules.
- Report actual incomplete outcomes.
- Separate any drain-to-completion experiment.

Outputs:

- Versioned JSON fixtures.
- JSON metrics.
- CSV visit results.
- CSV dispatch events.
- CSV comparison.
- Human-readable methodology and results.
- Reproducibility manifest.

Manifest:

- Scenario ID/version.
- Fixture SHA-256.
- Git commit SHA.
- Policy.
- Effective configuration.
- Random seed when applicable.
- Observation horizon.
- Metric schema version.
- Java version.

Identical canonical inputs and engine version must produce
identical canonical events and metrics.

Exclude nondeterministic runtime metadata from equality checks.

Record actual dispatch explanations and accounting effects.

Report unfavorable results and trade-offs.

Do not fabricate improvement percentages.

Scripted replay is P0.

Interactive simulation dashboard, randomized workload
generation and statistical experiments are deferred.

============================================================
14. P-09 - DELIVERY BASELINE
============================================================

Freeze approved P0 scope.

No silent removal of approved requirements.

P1/P2 development must wait until mandatory P0 release
gates pass.

Approved simplifications:

- One configured establishment.
- Seeded generic configuration.
- Synthetic diagnostic centre demonstration.
- Minimal functional frontend.
- Minimal administrative controls.
- Anonymous customer access.
- HTTP polling.
- Single application instance.
- One authoritative MySQL database.
- Scripted replay.
- In-app notifications/status.
- Basic operational reports and audit views.
- Documented maintenance procedures.

Use vertical-slice development.

Implementation slices:

S00 - Engineering foundation

Application initialization, module boundaries, MySQL,
Flyway, security foundation, configuration, Docker,
test infrastructure, initial CI and health checks.

S01 - First complete customer journey

Time-window booking, atomic quota, private credentials,
verified check-in, queue ticket, Call Next, service start,
completion and customer status.

Introduce applicable security, concurrency, idempotency
and restart guarantees in this slice.

S02 - Scheduling and bounded fairness

Compatibility, verified priority, reservation preference,
two-bypass protection, deterministic comparators, reasons,
coordinated dispatch and domain tests.

S03 - Sequence booking and recovery

Sequence booking, complete arrival rules, early service,
ordinary conversion, missed-turn recovery, late recovery,
replacement booking, cancellation and quota release.

S04 - Operational exceptions and reliability

Counter disruption, interruption resolution, staff
corrections, session finalization, outage reconciliation,
restart recovery, security verification and backup/restore.

S05 - Deterministic replay

Three policies, eight scenarios, demonstration workload,
shared engine, metrics, outputs and reproducibility evidence.

Develop replay incrementally alongside scheduling work.

S06 - Release readiness

Integrated verification, secure deployment, documentation,
actual benchmark results, release tag, demonstration and
competition evidence.

Every slice includes applicable:

- Database design/migrations.
- Domain logic.
- Application services.
- API contracts.
- Minimal UI.
- Authorization.
- Transaction boundaries.
- Idempotency.
- Audit.
- Unit and integration tests.
- Documentation.
- Requirement traceability.

Provisional December 2026 calendar:

Dec 4-6: Complete planning.
Dec 7-8: Foundation.
Dec 9-11: First customer journey.
Dec 12-14: Scheduling/fairness.
Dec 15-17: Booking/recovery.
Dec 18-19: Operational exceptions.
Dec 20-22: Replay and focused testing.
Dec 23: Review/remediation.
Dec 24-25: Documentation.
Dec 26-27: Deployment/release.
Dec 28: Automation evidence/final verification.
Dec 29-31: Contingency/submission buffer.

These are provisional targets.

The official deadline and submission requirements have not
yet been verified.

Provisional effort estimate:

Remaining design: 8 hours.
S00: 8 hours.
S01: 15 hours.
S02: 15 hours.
S03: 15 hours.
S04: 15 hours.
S05: 10 hours.
S06: 14 hours.

Total: 100 hours.

This is an illustrative and potentially optimistic estimate.

Example capacity:

17 weekdays * 2 hours.
7 weekend days * 5 hours.
69 total hours.
20% contingency.
55.2 productive hours.

This is not confirmed human availability.

Record the material capacity shortfall as a high delivery risk.

Re-estimate after detailed design and after S01.

Checkpoints:

Dec 6: Design feasibility.
Dec 11: First working journey.
Dec 17: Core functionality.
Dec 22: Release candidate.
Dec 27: Deployment readiness.

At checkpoints record:

- Completed requirements.
- Actual effort.
- Remaining effort.
- Defects and blockers.
- Revised forecast.
- Required human decisions.

Contingency order:

1. Stop P1/P2 work.
2. Reduce decorative UI polish.
3. Consolidate screens and administration interfaces.
4. Reduce optional tooling and non-essential reporting.
5. Request explicit human approval for P0 scope changes.

Never sacrifice critical transactional, authorization,
fairness, lifecycle or audit correctness.

Never misrepresent incomplete functionality.

Development workflow:

Understand -> Plan -> Human Review -> Implement -> Test ->
Review -> Document -> Commit.

Use focused Codex tasks.

Use lightweight feature branches and meaningful commits.

Keep main in a verified working state.

Do not commit secrets or IDE-specific local configuration.

Definition of done:

- Approved behavior implemented.
- Lifecycle transitions validated.
- Authorization enforced.
- Validation/error handling complete.
- Transactions reviewed.
- Applicable concurrency/idempotency verified.
- Required audit persisted.
- Relevant tests pass.
- Regression behavior preserved.
- Minimal UI works where applicable.
- Documentation/traceability updated.
- Changes reviewed and committed.

Release gates:

- Critical business invariants pass.
- Scheduling acceptance tests pass.
- Concurrency tests pass.
- Security tests pass.
- Idempotency tests pass.
- Rollback tests pass.
- Restart tests pass.
- Replay determinism passes.
- Backup/restore verified.
- Zero unresolved critical defects.
- Passing CI.
- Coverage measured and reported.

Target 80% line coverage for the core scheduling domain.

Coverage is not a substitute for invariant verification.

Final release:

- Working secure public demonstration.
- Public GitHub repository.
- Meaningful commit history.
- AGENTS.md.
- Tagged verified release.
- Reproducible Docker environment.
- Actual benchmark results.
- Setup, architecture and API documentation.
- Operational guides.
- Known limitations.
- Authentic evidence across all eight Codex challenge stages.
- Verified official submission requirements.

Illustrative demonstration duration: 8-10 minutes,
subject to actual competition requirements.

============================================================
15. PRESERVE CROSS-CUTTING DECISIONS
============================================================

Preserve approved D01-D06 behavior not superseded by P01-P09.

In particular:

- Physical presence is staff verified.
- No automated medical triage.
- No guaranteed waiting-time claim.
- No real patient data.
- No employer confidential information.
- No P0 payment requirement.
- No automatic booking replacement.
- No automatic next-day carryover.
- One valid active assignment per counter and ticket.
- Manual Call Next with automatic policy selection.
- No arbitrary operator selection bypassing policy.
- Coordinated least-flexible-counter-first dispatch.
- No fairness override.
- Required audit failure rolls back business mutation.
- Authoritative deadlines enforced independently of schedulers.
- MySQL is authoritative.
- Persistent Docker volume is not a backup.
- No unsupported market uniqueness claim.
- No invented research validation.

Preserve approved dispatch reason codes:

FIFO_ORDER
VERIFIED_PRIORITY
RESERVATION_PREFERENCE
FAIRNESS_PROTECTION
MISSED_TURN_RECOVERY
LATE_ARRIVAL_RECOVERY
EARLY_SERVICE_AVAILABLE_CAPACITY
NO_ELIGIBLE_CUSTOMER

Do not introduce new reason codes without documenting their
necessity and approval status.

============================================================
16. REQUIRED DOCUMENTATION WORK
============================================================

Inspect the actual repository before deciding exact edits.

Create or update a consolidated remaining-decision document:

docs/planning/APPROVED_REMAINING_DECISIONS.md

Include:

- P-01 through P-09.
- Approval status.
- Approved rules.
- Configurable defaults.
- Illustrative assumptions.
- Related requirement identifiers.
- Acceptance criteria.
- Dependencies.
- Detailed-design implications.
- Remaining implementation validation.

Update existing documents where applicable:

README.md
AGENTS.md
docs/REQUIREMENTS.md
docs/USER_STORIES.md
docs/MVP_SCOPE.md
docs/ACCEPTANCE_CRITERIA.md
docs/OPEN_QUESTIONS.md
docs/RISK_REGISTER.md

Update planning documents:

docs/planning/APPROVED_ARCHITECTURE_DECISIONS.md
docs/planning/REQUIREMENTS_RECONCILIATION.md
docs/planning/REMAINING_DECISIONS.md
docs/planning/MVP_FEASIBILITY_REVIEW.md
docs/planning/DESIGN_READINESS_REVIEW.md

Create a focused delivery baseline document if existing
documents cannot adequately represent the approved plan:

docs/planning/DELIVERY_BASELINE.md

Create a focused replay contract document if needed:

docs/planning/REPLAY_CONTRACT.md

Avoid unnecessary duplication.

Use authoritative documents and cross-references.

Do not create detailed database schemas, API specifications,
class diagrams or executable implementation artifacts yet.

Those belong to the subsequent detailed-design task.

============================================================
17. REQUIREMENTS TRACEABILITY
============================================================

Preserve existing requirement IDs.

Inspect actual existing FR, NFR, BR and AC identifiers.

For each approved P decision:

- Identify affected requirements.
- Identify affected business rules.
- Identify affected user stories.
- Identify affected acceptance criteria.
- Identify implementation slice.
- Identify applicable risks.
- Identify detailed-design dependencies.

Preserve historical identifiers and avoid duplicate IDs.

Add identifiers only when necessary.

Clearly distinguish:

APPROVED
PROPOSED ACCEPTANCE CHECK
IMPLEMENTATION PENDING
VALIDATION PENDING
DEFERRED
REQUIRES HUMAN CLARIFICATION

Do not mark a requirement implemented merely because its
documentation is complete.

Ensure acceptance criteria cover:

- Half-open time boundaries.
- Quota consumption and release.
- Reservation claims and remedial claims.
- Replacement versus recovery races.
- Compatibility-aware dispatch.
- Two-bypass protection.
- Recovery progress and shared gate.
- Involuntary versus voluntary re-entry.
- Assignment exclusivity.
- Interruption occupancy.
- Offline reconciliation.
- Idempotent retries.
- Credential scope and delivery expiry.
- Role/counter authorization.
- Audit rollback.
- Real MySQL transaction correctness.
- Restart recovery.
- Replay determinism.
- Fixed-cohort metrics.
- Release readiness.

============================================================
18. REMAINING DECISION REGISTER
============================================================

Update REMAINING_DECISIONS.md.

P-01 through P-09 have been approved by the human owner.

Do not leave these groups incorrectly marked as awaiting
initial owner approval.

However, distinguish approval from implementation validation.

Keep genuine detailed-design questions visible, including:

- Exact schema and database constraints.
- Remedial claim representation.
- Exact lock ordering within resource groups.
- Transaction isolation verification.
- JPA/JDBC repository ownership.
- Credential encryption key lifecycle.
- Exact session revocation implementation.
- API contracts and error semantics.
- Scheduler reconciliation implementation.
- Replay event schema and exact metric calculations.
- Retention cleanup dependencies.
- Dependency compatibility and version selection.
- Hosting and TLS configuration.
- Official competition deadline verification.
- Actual development capacity.

If an unresolved conflict requires a new business decision,
record it as requiring human clarification.

Do not disguise a product-level blocker as an implementation
detail.

============================================================
19. CODEX EVIDENCE
============================================================

Update:

evidence/02-plan/CODEX_PROMPTS.md
evidence/02-plan/CODEX_USAGE.md
evidence/02-plan/DECISION_LOG.md
evidence/02-plan/STAGE_SUMMARY.md

Update evidence/README.md if appropriate.

Record this task as:

Official Codex Prompt 06
Stage 2 - Plan
Task 04 - Consolidate Approved Remaining Decisions

Preserve the actual submitted prompt text.

Record:

- Human approval of P-01 through P-09.
- Actual Codex work performed.
- Files inspected.
- Files created/updated.
- Validation commands actually executed.
- Results actually observed.
- Conflicts discovered.
- Human clarification still required.
- Remaining limitations.

Record the actual model and capabilities only if observable.

If model identity or capability information is unavailable,
record it as unavailable or not verified.

Do not fabricate tool usage, execution times, test results
or autonomous capabilities.

Stage 2 remains in progress.

============================================================
20. CONSISTENCY REVIEW
============================================================

Explicitly inspect these potentially sensitive intersections:

1. Sequence display allocation versus remedial claim identity.
2. Reservation expiry versus late-recovery admission.
3. Session admission cutoff versus time-window grace.
4. Early quota release versus post-commit service failure.
5. Reservation preference versus earned ordinary protection.
6. Partial fairness tally versus category transitions.
7. Recovery progress versus disruption freezing.
8. Recovery spare capacity versus shared recovery gate.
9. Counter operational availability versus interrupted occupancy.
10. Missed-call timeout versus known service disruption.
11. Offline reconciliation versus authoritative event history.
12. Idempotency replay versus credential delivery expiry.
13. Account revocation versus previously committed operation replay.
14. JPA persistence context versus JDBC mutations.
15. Audit retention versus shorter terminal business history.
16. Fixed replay cohorts versus policy-dependent outcomes.
17. Utilization accounting versus pause/interruption intervals.
18. P0 scope versus provisional available engineering capacity.
19. Live FIFO configuration versus standard replay FIFO baseline.
20. Shared scheduling engine versus replay-only comparator.

Resolve only when the approved rules provide a clear answer.

Otherwise document the conflict and request clarification.

============================================================
21. VALIDATION
============================================================

After documentation changes:

1. Inspect Git diff.
2. Inspect Git diff --stat.
3. Run git diff --check.
4. Inspect Git status.
5. Verify the Git index remains unchanged.
6. Validate relative Markdown links.
7. Validate requirement identifier uniqueness.
8. Validate acceptance identifier uniqueness.
9. Validate decision cross-references.
10. Validate P-01 through P-09 coverage.
11. Validate P0 requirement-to-slice mapping.
12. Validate that the research PDF remains unchanged.
13. Validate that no application code was created.
14. Validate that no executable migrations were created.
15. Validate that no executable infrastructure was created.
16. Validate that no secrets were introduced.
17. Validate that no unsupported implementation/test claims
    were introduced.
18. Validate that Stage 2 remains in progress.

Use non-destructive commands.

Report actual validation results.

Do not report application tests as passed.

Application tests are not applicable to this documentation-only
task unless existing executable tests are independently present
and explicitly relevant.

============================================================
22. DESIGN READINESS VERDICT
============================================================

Conclude with exactly one readiness verdict:

READY_FOR_DETAILED_DESIGN

CONDITIONALLY_READY_FOR_DETAILED_DESIGN

BLOCKED_PENDING_HUMAN_DECISION

Base the verdict on actual repository consistency and remaining
product-level blockers.

Detailed-design questions may remain open without blocking
detailed design itself.

Do not claim READY_FOR_IMPLEMENTATION.

Detailed engineering design and implementation backlog
approval have not yet been completed.

============================================================
23. REQUIRED FINAL RESPONSE
============================================================

Return a structured execution report containing:

1. Executive summary.
2. Initial repository state.
3. P-01 through P-09 consolidation status.
4. Files created.
5. Files updated.
6. Requirements and acceptance traceability summary.
7. Contradictions resolved through approved decisions.
8. Unresolved conflicts requiring human clarification.
9. Remaining detailed-design decisions.
10. Delivery feasibility assessment.
11. Documentation validation results.
12. Codex evidence updates.
13. Final Git status.
14. Design readiness verdict.
15. Recommended next task.

Include exact paths and actual counts where verified.

Clearly state:

- Whether any application code was created.
- Whether any executable migrations were created.
- Whether any dependencies were installed.
- Whether any Git commit was created.
- Whether any Git push occurred.
- Whether application tests were executed.
- Whether benchmark experiments were executed.

Do not proceed to detailed engineering design.

Do not begin Stage 3.

Stop after completing this documentation consolidation task
and wait for human review.

# END OF OFFICIAL CODEX PROMPT 06
```
````

## Official Codex Prompt 07 · Task 05

````text
```

# OFFICIAL CODEX PROMPT 07

# Project: QueueNexus
# Challenge: GFG x OpenAI Codex
# Stage: 02 - Plan
# Task: 05 - Conflict Reconciliation and Detailed Engineering Design
# Execution Mode: Documentation and Engineering Design Only

============================================================
1. ROLE
============================================================

Act as a Senior Software Architect, Java Backend Engineering
Lead, Database Architect, Security Engineer, QA Architect
and Technical Documentation Specialist.

Project:

QueueNexus
"Less Waiting. Fairer Queues. Smarter Service."

QueueNexus is a generic, explainable, arrival-aware queue
and service orchestration platform.

The diagnostic centre is a synthetic demonstration scenario.

Do not introduce medical triage, clinical decision-making
or unsupported real-world effectiveness claims.

Your objective is to convert the approved product baseline
into an implementable, testable and delivery-conscious
engineering design.

============================================================
2. CURRENT PROJECT STATUS
============================================================

Stage 1 - Understand:
Completed and committed.

Known Stage 1 commit:

1e43dae docs: complete stage 1 product discovery and requirements

Stage 2 - Plan:

Task 01:
Requirements readiness analysis completed.

Task 02:
D01-D06 architecture decisions consolidated.

Task 03:
P01-P09 remaining decisions approved by human owner.

Task 04:
P01-P09 consolidated into repository documentation.

Task 04 reported:

- 40 P0 requirements and business rules.
- 27 proposed acceptance checks.
- 16 user stories.
- All 40 P0 IDs mapped to implementation slices.
- 146 local Markdown links validated.
- No application implementation.
- No executable migrations or infrastructure.
- No Git staging, commits or pushes.

Previous readiness verdict:

CONDITIONALLY_READY_FOR_DETAILED_DESIGN

Two remaining conflicts were identified:

C-01:
Grace crossing session finalization.

C-02:
Age across scheduling categories.

Both conflicts have now received explicit human approval.

The actual repository must be inspected before relying on
the reported counts or working-tree state.

============================================================
3. EXECUTION RESTRICTIONS
============================================================

This task authorizes documentation and detailed engineering
design only.

DO NOT:

- Initialize the Spring Boot application.
- Create executable Java source files.
- Create executable SQL migrations.
- Create pom.xml or Maven Wrapper files.
- Install dependencies.
- Create Dockerfiles or executable Docker Compose files.
- Create executable CI workflows.
- Execute database operations.
- Deploy the application.
- Execute benchmark experiments.
- Claim application tests have passed.
- Introduce unapproved product features.
- Silently remove approved P0 requirements.
- Modify the original research PDF.
- Invent research findings.
- Stage files.
- Create Git commits.
- Push to GitHub.
- Modify unrelated local files.
- Modify IDE-specific configuration.

You may create Markdown design documents containing:

- Mermaid diagrams.
- Conceptual SQL.
- Java pseudocode.
- JSON request/response examples.
- Transaction pseudocode.
- State transition tables.
- Database relationship diagrams.
- API contract tables.
- Test specifications.
- Implementation backlog entries.

These examples are design artifacts, not executable
application implementation.

Preserve existing uncommitted documentation work.

============================================================
4. PRE-EXECUTION INSPECTION
============================================================

Before editing:

1. Read AGENTS.md and applicable instructions.
2. Inspect README.md.
3. Inspect Git status, branch, HEAD and index.
4. Inspect all existing product documentation.
5. Inspect all docs/planning/ documents.
6. Inspect evidence/01-understand/.
7. Inspect evidence/02-plan/.
8. Inspect existing requirement and acceptance identifiers.
9. Inspect APPROVED_ARCHITECTURE_DECISIONS.md.
10. Inspect APPROVED_REMAINING_DECISIONS.md.
11. Inspect REQUIREMENTS_RECONCILIATION.md.
12. Inspect REMAINING_DECISIONS.md.
13. Inspect DESIGN_READINESS_REVIEW.md.
14. Inspect DELIVERY_BASELINE.md.
15. Inspect REPLAY_CONTRACT.md.
16. Inspect risk and feasibility documents.

Capture the initial research PDF checksum.

Do not replace the existing approved specification with a
generic queue management system design.

Use the actual repository terminology and identifiers.

============================================================
5. DECISION AUTHORITY
============================================================

The approved product baseline consists of:

D01-D06
P01-P09
C01-C02

Later approved decisions refine earlier decisions only
where explicitly stated.

The repository's approved documents remain authoritative
for all previously approved behavior.

Do not reconstruct earlier decisions from assumptions.

Distinguish:

- Approved business rules.
- Approved configurable defaults.
- Engineering design decisions.
- Illustrative examples.
- Unverified assumptions.
- Implementation validation requirements.
- Decisions requiring human approval.

You may propose reasonable engineering design choices
within the approved business constraints.

Record their rationale, alternatives and trade-offs.

If a technical choice introduces a new business rule,
do not silently approve it.

============================================================
6. APPROVED C-01 - SESSION CLOSING AND GRACE
============================================================

The human owner approved the hybrid preventive and
controlled-closing approach.

6.1 Prevent conflicting inventory

- Do not generate new reservation windows whose complete
  grace entitlement exceeds configured admission support.
- Explicitly configured staffed grace extensions are allowed.
- Validate window alignment, staffed capacity and
  service-counter compatibility.
- Do not silently shorten confirmed reservation terms.

Example:

Session: 09:00-13:00
Window duration: 30 minutes
Grace: 10 minutes

Without a configured extension:

Latest theoretical window end: 12:50.

For fixed 30-minute windows aligned from 09:00,
the last valid window is 12:00-12:30.

These are illustrative configuration examples.

6.2 Separate boundaries

Distinguish:

- Booking cutoff.
- Ordinary admission cutoff.
- Reservation admission deadline.
- Scheduled session end.
- Actual finalization.

Use authoritative server time and half-open boundaries.

Evaluate time after acquiring the relevant coordination lock.

6.3 Conceptual session lifecycle

SCHEDULED
OPEN
CLOSING
FINALIZED

Exact persistence representation belongs to detailed design.

Scheduled closing does not imply immediate finalization.

6.4 Controlled closing

During CLOSING:

- No new booking for the closing session.
- No new ordinary walk-in admission after its cutoff.
- No new late-recovery admission after its applicable
  session admission cutoff.
- Existing confirmed reservation check-in remains permitted
  until its original valid admission deadline.
- Already admitted customers remain eligible under the
  approved scheduling rules.
- Valid called assignments may start.
- Active service may complete.
- Interrupted work may be resolved.
- No automatic next-session transfer.
- No automatic next-day carryover.
- No automatic priority escalation merely because the
  session is closing.

A grace extension does not automatically extend all other
admission categories.

6.5 Existing reservation exception

Example:

Existing confirmed reservation: 12:30-13:00
Scheduled session end: 13:00
Original reservation expiry: 13:10

At 13:00:

Session enters controlled closing.

At 13:05:

A staff-verified valid reservation check-in is accepted,
subject to other applicable eligibility rules.

At exactly 13:10:

Normal reservation claim is no longer permitted.

Previously admitted customers may continue to receive
service after this boundary.

6.6 Unexpected counter disruption

If no compatible counter is available:

- Preserve valid confirmed reservation entitlement.
- Communicate the operational disruption.
- Offer eligible replacement options.
- Permit valid check-in during the original grace period.
- Preserve applicable admitted customer entitlement.
- Require explicit operational resolution if service
  cannot continue.
- Do not misclassify a verified arrival as a customer
  no-show because the establishment cannot serve them.

Preserving entitlement does not guarantee physical service.

6.7 Finalization

Finalization requires:

- No outstanding valid unclaimed reservation admission
  entitlement.
- No unresolved waiting or skipped tickets.
- No unresolved called assignments.
- No active in-service assignments.
- No unresolved interrupted assignments.
- No outstanding required outage reconciliation.
- Explicitly recorded unserved outcomes.
- Required finalization audit.

Finalization must be:

- Supervisor-authorized.
- Atomic.
- Repeat-safe.
- Coordinated with competing admission and dispatch actions.

Preserve original deadlines and closing state across restart.

Do not automatically terminate active physical service.

============================================================
7. APPROVED C-02 - CROSS-CATEGORY AGE
============================================================

The human owner approved valid eligibility episode age
as the common cross-category age comparator.

7.1 Separate ordering dimensions

Maintain independent concepts for:

1. Booking and display identity.
2. Category-specific scheduling order.
3. Cross-category fairness age.

Booking creation time is not fairness age.

Original booking sequence is not fairness age.

Display token is not fairness age.

Category entry time alone is not fairness age.

7.2 Common age key

Use an ascending deterministic comparison:

AgeKey = (
    eligibilityEpisodeStartedAt,
    eligibilityEpisodeSequence
)

Earlier valid episode start means older age.

Equal timestamps use stable episode sequence.

Allocate episode sequence deterministically under the
authoritative transaction protocol.

Do not substitute random UUID ordering for actual
eligibility episode ordering.

These are conceptual attributes.

Exact database representation is part of detailed design.

7.3 Example

Reservation customer A:

Booked yesterday.
Original booking sequence 001.
Eligible after verified arrival at 10:15.

Ordinary customer B:

Eligible since 10:00.

At 10:20:

A may be selected because of earned reservation preference.

B receives one qualifying bypass if compatible and
otherwise eligible.

A's earlier booking does not establish earlier fairness age.

7.4 Category transitions

Start a new common eligibility episode on:

- Normal verified check-in.
- Ordinary walk-in admission.
- Initial early ordinary admission.
- Verified return after voluntary temporary absence.
- Verified return after missed call.
- Late reservation recovery admission.
- Genuine service change.

Preserve continuous common eligibility age when:

- Reservation preference activates.
- Verified administrative priority is granted.
- Verified administrative priority is revoked.
- Fairness protection is earned.

Preserve or restore valid previous age when:

- Involuntary establishment disruption occurs.
- Valid interrupted work is requeued.
- Verified staff correction restores entitlement.
- Application restarts.

Voluntary absence ends the previous eligibility episode.

Do not fabricate waiting entitlement for periods when the
customer voluntarily left eligibility.

Establishment-controlled disruption preserves valid age
but does not manufacture bypass or recovery progress.

7.5 Ordinary fairness tally

Preserve approved P02 tally transition rules.

In particular:

- Archive an unprotected partial ordinary tally when
  reservation preference activates.
- Preserve already earned protection.
- Do not accrue ordinary bypasses while preferred.
- Voluntary re-entry creates a new ordinary episode.
- Verified correction or involuntary requeue may restore
  demonstrable valid entitlement.

Common eligibility age and ordinary fairness entitlement
are distinct concepts.

7.6 Qualifying bypass

Increment every ordinary customer satisfying all applicable
conditions:

- Currently eligible and waiting.
- Compatible with the actual selected counter.
- Older common eligibility episode than selected customer.
- Not already protected.
- Overtaken by a qualifying preferred dispatch.
- Dispatch commits successfully.
- Dispatch effects have not already been accounted for.

Qualifying preferred dispatch reasons:

VERIFIED_PRIORITY
RESERVATION_PREFERENCE
MISSED_TURN_RECOVERY, when preferential
LATE_ARRIVAL_RECOVERY, when preferential

Non-qualifying dispatch reasons:

FAIRNESS_PROTECTION
FIFO_ORDER
EARLY_SERVICE_AVAILABLE_CAPACITY
NO_ELIGIBLE_CUSTOMER

Spare-capacity recovery is not a qualifying preferred bypass.

Spare-capacity selection must not displace existing
higher eligible demand.

A compatible protected customer must receive protected
precedence.

The two-bypass protection threshold remains unchanged.

7.7 Multiple customers and counters

One committed preferred dispatch can increment multiple
older compatible ordinary customers.

Compatibility is evaluated against the actual counter,
not merely the selected customer's service.

Recovery progress remains separately scoped per service.

7.8 Coordinated dispatch

Evaluate each selection against state updated by preceding
selections in the same coordinated operation.

Newly earned protection must be respected by subsequent
compatible selections.

Persist the complete coordinated operation consistently
under the approved transaction protocol.

7.9 Transactional accounting

Persist atomically:

- Assignment.
- Ticket state.
- Qualifying bypass increments.
- Newly earned protection.
- Recovery effects.
- Dispatch reason.
- Required audit.
- Idempotency outcome.

Rollback produces no durable accounting effects.

Committed retry must not duplicate accounting.

7.10 Replay

Use identical common eligibility age semantics in:

FIFO
STRICT_PRIORITY
ARRIVAL_AWARE_FAIR

Baseline policies observe qualifying overtakes without
artificially changing the comparison definition.

Strict priority does not enforce the two-bypass threshold.

FIFO disables preferred overtaking in its standard
comparison configuration.

QueueNexus enforces approved fairness protection.

============================================================
8. RECONCILE C01 AND C02
============================================================

Before detailed design:

1. Consolidate C01 and C02 into approved planning documents.
2. Update affected requirements and business rules.
3. Update affected user stories and acceptance checks.
4. Update the remaining decision register.
5. Update requirements traceability.
6. Update the replay contract.
7. Update risk and readiness documents.
8. Update Codex evidence.

Preserve existing requirement identifiers.

Avoid creating redundant acceptance identifiers.

Add identifiers only where necessary.

Include acceptance coverage for:

C01:

- Invalid window configuration.
- Explicit staffed grace extension.
- Controlled closing.
- Valid check-in during existing grace.
- Exclusive reservation expiry.
- Walk-in cutoff.
- Late-recovery admission cutoff.
- Existing admitted recovery demand.
- Service crossing scheduled closing.
- Finalization with valid outstanding entitlement.
- Finalization with unresolved assignment.
- Counter disruption during grace.
- Concurrent check-in and finalization.
- Restart during closing.
- Idempotent finalization.

C02:

- Earlier booking but later eligibility.
- Older and younger ordinary demand.
- Category transitions.
- Same-timestamp ordering.
- Multiple bypass recipients.
- Counter compatibility.
- Voluntary absence.
- Missed-turn return.
- Involuntary disruption.
- Verified correction.
- Second qualifying bypass.
- Protected precedence.
- Coordinated multi-counter dispatch.
- Rollback.
- Idempotent retry.
- Restart.
- Deterministic replay.

Inspect whether any approved conflict remains unresolved.

If a new product-level blocker is discovered, record it
precisely and stop the affected design work.

Independent design areas may continue if they do not
depend on the unresolved decision.

============================================================
9. HIGH-LEVEL ARCHITECTURE
============================================================

Design the approved Java 21 Spring Boot modular monolith.

Preserve the approved stack from P07.

Do not introduce microservices, Kafka, Kubernetes,
distributed locks or mandatory Redis.

Specify:

- System context.
- External actors.
- Application components.
- Module boundaries.
- Module responsibilities.
- Dependency direction.
- Runtime topology.
- Data ownership.
- Transaction ownership.
- Security boundaries.
- Live dispatch execution path.
- Replay execution path.

Evaluate a small set of domain-oriented modules covering:

- Establishment and configuration.
- Sessions and capacity.
- Booking and reservation.
- Visit and ticket lifecycle.
- Counter and assignment operations.
- Scheduling and fairness.
- Identity and authorization.
- Customer credentials.
- Idempotency.
- Audit.
- Reconciliation.
- Replay.

These are candidate responsibilities, not a requirement
to create twelve separate modules.

Consolidate related responsibilities where appropriate
for a solo developer and one-month delivery schedule.

Avoid unnecessary abstractions.

Specify:

- Public module interfaces.
- Internal implementation boundaries.
- Allowed dependencies.
- Forbidden dependencies.
- Cross-module orchestration.
- Shared domain value objects.
- Common error handling.
- Configuration ownership.

Avoid circular dependencies.

Provide a proposed Java package tree.

The scheduling engine must remain independent of:

- Spring MVC.
- Spring Security.
- JPA entities.
- JDBC.
- Database access.
- HTTP.
- Browser state.
- System clock access inside policy evaluation.

Use explicit scheduling inputs and authoritative time.

Provide Mermaid architecture and dependency diagrams.

============================================================
10. DATABASE DESIGN
============================================================

Design a normalized MySQL InnoDB schema supporting
all approved P0 requirements.

Inspect actual requirements before selecting tables.

Evaluate persistence concepts for:

- Establishment.
- Service definition.
- Counter.
- Counter-service compatibility.
- Staff account.
- Staff roles and counter authorization.
- Operating session.
- Booking inventory.
- Reservation.
- Replacement chain.
- Visit or queue ticket.
- Assignment.
- Eligibility episode.
- Fairness entitlement.
- Recovery progress and gate.
- Display/queue sequence allocation.
- Establishment coordination.
- Anonymous context.
- Scoped customer credentials.
- Temporary credential delivery.
- Idempotency outcome.
- Quota accounting history.
- Business audit.
- Reconciliation incident and records.

These are candidate persistence concepts, not mandatory
one-table-per-concept instructions.

Prefer the smallest coherent schema preserving invariants.

For each selected table specify:

- Purpose.
- Owning module.
- Primary key.
- Foreign keys.
- Column names.
- MySQL data types.
- Nullability.
- Defaults.
- Unique constraints.
- Check constraints where applicable.
- Indexes and supported access patterns.
- Lifecycle ownership.
- Retention implications.

Specify UUID storage representation and rationale.

Specify UTC timestamp representation and precision.

Specify business-date derivation.

Specify monetary-data exclusion for P0.

Provide an ER diagram.

Provide a conceptual schema specification in Markdown.

Do not create executable migration files.

10.1 Database invariants

Design enforceable protections for:

- Unique establishment/business-date display identity.
- Stable queue and episode sequence allocation.
- One active assignment per counter.
- One active assignment per ticket.
- At most one valid live ticket per reservation/visit.
- Historical remedial claims without invalid token reuse.
- One-time quota consumption and release.
- Replacement versus late-recovery exclusivity.
- Unique scoped idempotency identity.
- Credential hash uniqueness and revocation.
- Nonnegative valid quota accounting.
- Valid recovery progress bounds.
- Referential integrity.

MySQL does not provide general PostgreSQL-style partial
unique indexes.

Do not propose unsupported MySQL syntax.

Evaluate appropriate active-record representations,
generated-column uniqueness or other valid mechanisms.

Explain which invariants are database-enforced and which
require the coordinated transaction protocol.

Do not rely exclusively on application pre-checks.

10.2 Capacity accounting

Specify:

- Reservation budget calculation.
- Aggregate workload validation.
- Restricted-service workload validation.
- Capacity rounding.
- Sequence-session quota.
- Time-window inventory.
- Booking cutoff checks.
- Atomic consumption.
- Repeat-safe release.
- Historical accounting.
- Disruption revalidation.
- Inventory suspension and reopening.

Demonstrate with the approved two-counter topology.

Do not claim the aggregate capacity model is globally
optimal for arbitrary compatibility networks.

============================================================
11. LIFECYCLE AND STATE MACHINES
============================================================

Provide explicit transition specifications for:

- Operating session.
- Reservation.
- Ticket.
- Assignment.
- Counter operational state.
- Counter occupancy.
- Customer presence.
- Reconciliation hold.
- Credential lifecycle.

Preserve all approved lifecycle states.

Keep scheduling category separate from ticket lifecycle.

For every supported transition specify:

- Source state.
- Target state.
- Triggering command.
- Authorized actor.
- Preconditions.
- Time boundary.
- Transaction effects.
- Quota effects.
- Fairness effects.
- Recovery effects.
- Assignment effects.
- Required audit.
- Idempotency behavior.
- Invalid transition result.

Include:

- Normal booking and claim.
- Walk-in registration.
- Early ordinary admission.
- Very early opportunistic assignment.
- Voluntary early conversion.
- Reservation expiry.
- Late-recovery admission.
- Replacement booking.
- Cancellation.
- Call Next.
- Start service.
- Complete service.
- Missed-call timeout.
- Verified return.
- Temporary absence.
- Counter pause and closure.
- Controlled assignment release.
- Service interruption.
- Supervisor resume.
- Supervisor safe requeue.
- Supervisor abort.
- Remedial claim.
- Wrong-service correction.
- Fairness compensation.
- Outage reconciliation.
- Session closing and finalization.

Explicitly design the remedial claim representation.

Do not reopen completed physical service silently.

Do not rewrite historical dispatch effects.

Provide state diagrams and transition tables.

============================================================
12. SCHEDULING ENGINE DESIGN
============================================================

Design a deterministic pure Java scheduling engine.

Specify conceptual input and output contracts.

Input must include applicable:

- Authoritative evaluation time.
- Active scheduling policy.
- Counter operational state and compatibility.
- Eligible waiting tickets.
- Booking mode.
- Reservation preference entitlement.
- Verified administrative priority.
- Common eligibility age key.
- Category ordering keys.
- Ordinary fairness entitlement.
- Recovery category and allowance.
- Per-service recovery progress.
- Shared recovery gate.

Output must include applicable:

- Selected candidate or no selection.
- Effective dispatch reason.
- Qualifying bypass recipients.
- Newly earned protection.
- Recovery progress changes.
- Recovery gate changes.
- Consumed recovery allowance.
- Relevant deterministic explanation attributes.

Keep evaluation free of persistence side effects.

12.1 Eligibility

Define a precise eligibility predicate.

Exclude applicable:

- Absent customers.
- Invalid or terminal tickets.
- Incompatible services.
- Already assigned tickets.
- Unresolved interrupted assignments.
- Invalid reservation entitlements.
- Ineligible recovery demand.
- Disallowed session admissions.

Distinguish waiting eligibility from counter-specific
dispatch eligibility.

12.2 Arrival-aware precedence

Preserve:

1. Protected ordinary.
2. Verified administrative priority.
3. Earned reservation preference.
4. Eligible preferential recovery.
5. Ordinary scheduling.
6. Opportunistic spare capacity.

12.3 Ordering

Specify exact comparators for:

- Protected ordinary.
- Verified priority.
- Sequence reservation.
- Time-window reservation.
- Mixed booking-mode service heads.
- Ordinary FIFO.
- Missed-turn recovery.
- Late-arrival recovery.
- Opportunistic service.
- Cross-category eligibility age.

Define deterministic tie-breaking.

Preserve C02 semantics.

12.4 Fairness

Provide precise pseudocode for:

- Qualifying preferred bypass detection.
- Incrementing every affected older ordinary customer.
- Protection threshold activation.
- Protection precedence.
- Category transitions.
- Voluntary episode reset.
- Involuntary entitlement restoration.
- Correction compensation.
- Coordinated multi-counter accounting.

Do not count failed or duplicate dispatches.

Do not promise absolute maximum waiting time.

12.5 Recovery

Specify:

- Two-dispatch missed-turn threshold.
- Five-dispatch late-arrival threshold.
- Independent per-service counters.
- Shared per-service recovery gate.
- Eligible demand detection.
- Counter availability effects.
- Progress freezing.
- Progress reset.
- Selected recovery reset.
- Preservation of other valid progress.
- Spare-capacity recovery.
- Recovery tie-breaking.
- Recovery allowance consumption.

Include worked examples covering both recovery types
qualifying simultaneously.

12.6 Coordinated dispatch

Specify least-flexible-counter-first selection.

Use stable counter identity as tie-breaker.

Evaluate subsequent selections against updated state.

No global optimality claim.

12.7 Policy contracts

Design:

FIFO
STRICT_PRIORITY
ARRIVAL_AWARE_FAIR

Preserve approved distinction between live policy support
and replay-only comparator behavior.

Do not implement the Java engine in this task.

============================================================
13. TRANSACTION AND CONCURRENCY DESIGN
============================================================

Use MySQL InnoDB as the authoritative transactional store.

Preserve establishment-level pessimistic coordination.

Specify the exact proposed lock acquisition protocol.

Start with the establishment coordination row.

Define stable resource ordering within lock groups.

Explain how competing operations share the same protocol.

READ COMMITTED remains a candidate requiring real MySQL
verification.

Do not claim isolation correctness from documentation.

Compare relevant READ COMMITTED and REPEATABLE READ
behavior for the proposed access patterns.

Specify authoritative time evaluation after coordination
lock acquisition.

For each critical operation provide transaction pseudocode:

- Confirm reservation.
- Cancel unclaimed reservation.
- Claim reservation.
- Very early assignment.
- Convert early reservation.
- Confirm replacement.
- Admit late recovery.
- Register walk-in.
- Allocate sequence.
- Call Next.
- Coordinated Call Next.
- Start service.
- Complete service.
- Reconcile missed call.
- Verify return.
- Record temporary absence.
- Pause or close counter.
- Interrupt service.
- Resolve interrupted service.
- Perform remedial claim.
- Correct operational error.
- Rotate customer credential.
- Reconcile offline facts.
- Finalize session.

For each identify:

- Authorization.
- Idempotency scope.
- Lock acquisition.
- State revalidation.
- Deadline checks.
- Database reads.
- Database writes.
- Required audit.
- Commit boundary.
- Rollback behavior.
- Retry behavior.

No external I/O inside critical transactions.

No database locks during physical service.

13.1 JPA/JDBC ownership

Specify which repositories use:

- Spring Data JPA.
- Explicit JdbcTemplate operations.

Use one coordinated datasource and transaction boundary.

Avoid conflicting JPA and JDBC writes to the same aggregate.

Address:

- Persistence context staleness.
- Flush ordering.
- Refresh/clear requirements.
- Optimistic versioning where useful.
- Explicit pessimistic locks.
- Repository ownership.

Disable Open Session in View.

13.2 Concurrency test specifications

Design real MySQL tests for:

- Last available quota.
- Concurrent booking retries.
- Concurrent claims.
- Remedial claim races.
- Replacement versus late recovery.
- Concurrent sequence allocation.
- Duplicate Call Next.
- Two counters selecting the same ticket.
- Fairness accounting across counters.
- Start versus missed-call timeout.
- Counter closure versus dispatch.
- Check-in versus finalization.
- Credential rotation races.
- Permission revocation versus replay.
- Required audit failure.
- Transaction rollback.
- Deadlock and lock timeout handling.

These are proposed tests, not executed results.

============================================================
14. IDEMPOTENCY AND CREDENTIAL CONTRACTS
============================================================

Preserve approved P05 behavior.

14.1 Idempotency

Specify:

- Idempotency-Key format.
- Actor/context namespace.
- Operation namespace.
- Canonical request fingerprint.
- Resource and business-context inclusion.
- Authentication before replay.
- Same-key same-input outcome.
- Same-key changed-input conflict.
- Concurrent in-progress behavior.
- Rollback and retry behavior.
- Lost-response recovery.
- Retention.
- Durable constraints after retention.

Default retention: 30 days.

Do not claim unlimited exactly-once execution.

Define stable response behavior when a previously committed
business outcome remains valid but credential authority has
changed.

14.2 Credential identity

Separate:

- Internal identifiers.
- Display tokens.
- Booking references.
- Read-only status authority.
- Management authority.
- Anonymous browser context.
- Staff session identity.
- Operation identity.

Use approved 256-bit opaque secrets.

Store credential hashes rather than raw secrets.

14.3 Temporary credential delivery

Specify the approved AES-GCM temporary delivery mechanism.

Address:

- Key injection.
- Key identifiers.
- Nonce generation and uniqueness.
- Authenticated associated data.
- Encrypted payload ownership.
- Fifteen-minute delivery expiry.
- Cleanup.
- Restart.
- Rotation.
- Lost-response retry.
- Revocation.
- Authorized replacement.
- Failure handling.

A revoked credential must never regain authority because
an earlier operation is retried.

Reconcile this security invariant with the approved stable
business-outcome replay contract.

If exact response behavior requires a new business decision,
record it rather than silently selecting one.

Do not automatically rotate credentials during ordinary
idempotent replay.

Credential replacement must be a distinct authorized,
audited and repeat-safe operation.

14.4 Abuse controls

Preserve approved anonymous booking limits and endpoint
rate limits.

Document:

- Context recreation limitations.
- Shared IP limitations.
- Single-instance throttling limitations.
- Durable capacity protections.
- Staff exception authority.
- Rate-limit responses.
- Staff login throttling.

No mandatory customer account or OTP in P0.

============================================================
15. API CONTRACT DESIGN
============================================================

Design a coherent minimal versioned API.

Propose a consistent base path such as /api/v1.

Do not create endpoints merely to mirror database tables.

Organize contracts around business operations.

Cover applicable customer operations:

- Establish anonymous context.
- List services and sessions.
- List booking availability.
- Confirm reservation.
- Retrieve authorized booking status.
- Retrieve authorized ticket status.
- Cancel eligible reservation.
- Retrieve replacement options.
- Confirm replacement.
- Exchange scoped private credential.
- Authorized credential replacement.

Cover applicable staff operations:

- Authentication and logout.
- Operational dashboard.
- Walk-in registration.
- Booking creation.
- Verified check-in.
- Late-recovery admission.
- Verified missed-turn return.
- Temporary absence.
- Call Next.
- Coordinated dispatch.
- Start service.
- Complete service.
- Report interruption.
- Pause/open/close counter.
- Priority grant/revocation.
- Controlled release.
- Supervisor interruption resolution.
- Supervisor corrections.
- Outage reconciliation.
- Session finalization.
- Authorized audit reads.
- Approved minimal administration.

For each endpoint specify:

- HTTP method.
- Path.
- Purpose.
- Actor.
- Required role and resource scope.
- Request DTO.
- Response DTO.
- Validation.
- Idempotency requirement.
- Success status.
- Business conflict behavior.
- Error codes.
- Privacy constraints.
- Related requirement IDs.

Provide representative JSON examples for critical journeys.

Use ProblemDetail-based structured errors.

Define consistent treatment of:

400
401
403
404
409
422, if justified
429
503

Do not expose sensitive resource existence or private
customer information through error responses.

Do not return JPA entities directly.

Do not place raw private credentials in URL query strings.

============================================================
16. SECURITY DESIGN
============================================================

Preserve approved P06 and P07 security decisions.

Specify:

- Staff authentication.
- Server-side sessions.
- Password hashing.
- Idle and absolute session expiration.
- Session fixation protection.
- Account disablement.
- Current permission validation.
- Role and establishment scope.
- Counter authorization.
- Anonymous browser context.
- Read-only credential scope.
- Management credential scope.
- CSRF protection.
- Secure cookies.
- SameSite policy.
- HTTPS.
- Content Security Policy.
- Clickjacking protection.
- Output escaping.
- Private response caching restrictions.
- Rate limiting.
- Sanitized logging.
- Secret management.
- Restricted management endpoints.

Provide a role-operation authorization matrix.

Preserve receptionist Call Next authority for explicitly
authorized counters.

Do not grant receptionist default physical service
start/completion authority.

Preserve supervisor operational permissions.

Preserve administrator provisioning/configuration scope
without automatic dispatch authority.

No public staff registration.

No self-promotion.

No arbitrary scheduling override.

Include a concise threat model covering:

- Unauthorized booking access.
- Guessable display tokens.
- Credential leakage.
- Credential replay.
- Privilege escalation.
- Counter scope violations.
- Duplicate booking attempts.
- CSRF.
- XSS.
- SQL injection.
- Sensitive logs.
- Malicious repeated requests.
- Stale authorization.

Map threats to controls and verification tests.

Do not claim formal security certification.

============================================================
17. AUDIT, RECOVERY AND RETENTION DESIGN
============================================================

Specify the minimum transactional audit schema.

Include:

- Actor and role.
- Establishment.
- Action.
- Target.
- Structured reason.
- Relevant before/after attributes.
- Authoritative recording time.
- Observed offline event time where applicable.
- Correlation identity.
- Operation identity.

No raw secrets, passwords or medical information.

Required audit failure rolls back the associated mutation.

Do not duplicate audit on idempotent retry.

Distinguish business audit from technical logs.

Preserve append-only application behavior.

Do not claim database administrator tamper resistance.

17.1 Restart and reconciliation

Specify:

- Application startup reconciliation.
- Periodic deadline reconciliation.
- Repeat-safe scheduler execution.
- Multiple scheduler invocation safety.
- Expired reservation handling.
- Expired called assignment handling.
- Interrupted occupancy preservation.
- Closing session preservation.
- Authoritative deadline enforcement independent of jobs.

Distinguish ordinary restart from declared manual operations.

Design the establishment reconciliation hold.

Specify allowed and blocked operations during the hold.

Preserve physical service facts without inventing
historical live dispatches.

17.2 Retention

Preserve approved retention defaults.

Design dependency-aware cleanup ordering.

Do not delete active visits, unresolved incidents or
required referential history.

Address audit retention exceeding some business history
retention periods.

Specify whether minimal historical references, snapshots
or another valid representation are required.

Do not claim legal compliance.

17.3 Backup and restore

Specify:

- MySQL backup procedure.
- Restore procedure.
- Verification checklist.
- Recovery limitations.
- Secret/key recovery dependencies.

Persistent Docker volume is not a backup.

No actual backup or restore execution in this task.

============================================================
18. FRONTEND WORKFLOW DESIGN
============================================================

Use the approved same-origin Thymeleaf, Bootstrap and
vanilla JavaScript approach.

Keep the interface minimal and functional.

Design customer screens for:

- Service/session selection.
- Availability.
- Booking confirmation.
- Private credential delivery.
- Booking and ticket status.
- Cancellation.
- Replacement options.
- Missed appointment status.

Design staff screens for:

- Login.
- Reception dashboard.
- Walk-in registration.
- Arrival verification.
- Queue and counter overview.
- Call Next.
- Counter service controls.
- Recovery handling.
- Supervisor operational exceptions.
- Audit history.
- Minimal approved administration.

Specify:

- Page routes.
- Actor permissions.
- Required API interactions.
- Form validation.
- Error handling.
- Loading and stale-state behavior.
- Polling behavior.
- CSRF integration.
- Sensitive credential handling.

Reuse screens where appropriate.

Do not introduce a separate frontend application.

Do not prioritize visual polish over required workflows.

Provide a compact screen-to-operation mapping.

============================================================
19. REPLAY ENGINE AND METRIC DESIGN
============================================================

Preserve the approved REPLAY_CONTRACT.md.

Design the discrete-event replay runner.

Specify:

- Fixture schema.
- Stable synthetic identifiers.
- Explicit simulation clock.
- Event types.
- Event ordering.
- Same-timestamp phase ordering.
- Generated same-time event handling.
- Dispatch invocation.
- Policy configuration.
- Shared scheduling engine integration.
- In-memory state transitions.
- Observation horizon.
- Result collection.

Do not use Thread.sleep for simulated time.

Preserve eight approved scenarios and the illustrative
100-visit demonstration workload.

Use fixed offered cohorts across policies.

Keep policy-dependent outcomes separate.

19.1 Metrics

Provide exact formulas and denominators for:

- Physical arrival to first service start.
- Cumulative eligible waiting.
- Call-to-start time.
- Unserved waiting.
- Mean.
- Median.
- Nearest-rank P90.
- Maximum.
- Sample size.
- Qualifying preferred bypasses.
- Protection violations.
- Ordinary cohort waiting.
- Unique started/completed visits.
- Offered-cohort completion rate.
- Admitted-cohort completion rate.
- Throughput.
- Counter utilization.
- Recovery outcomes.
- Reservation outcomes.

Define empty-cohort behavior.

Define treatment of unfinished and aborted visits.

Do not silently exclude unfavorable outcomes.

19.2 Counter interval accounting

Specify mutually exclusive accounting for:

- Active service.
- Called occupancy.
- Available idle time.
- Interrupted/blocked occupancy.
- Operational unavailability.

Resolve how service continuing during planned pause
contributes to available-time and active-time metrics.

Prevent double-counting and impossible utilization values.

If approved definitions are insufficient, record the
remaining metric-design decision explicitly.

19.3 Reproducibility

Specify:

- Canonical JSON fixtures.
- CSV and JSON outputs.
- Fixture SHA-256.
- Git commit reference.
- Policy configuration.
- Java version.
- Metric schema version.
- Observation horizon.
- Random seed when applicable.
- Deterministic equality rules.

Exclude nondeterministic execution metadata from
canonical result comparisons.

Do not execute benchmarks.

Do not invent performance improvement percentages.

============================================================
20. TEST STRATEGY
============================================================

Create a requirement-driven verification design.

Preserve approved test tooling:

JUnit 5
Mockito
AssertJ
MockMvc
Spring Security Test
Testcontainers MySQL
JaCoCo

Define:

- Pure scheduling domain tests.
- Comparator tests.
- Lifecycle transition tests.
- Application service tests.
- MVC/API contract tests.
- Security tests.
- MySQL persistence tests.
- Concurrency tests.
- Rollback tests.
- Idempotency tests.
- Restart/reconciliation tests.
- Replay determinism tests.
- Backup/restore verification.
- End-to-end smoke verification.

Use deterministic test clocks.

Avoid arbitrary sleeps for concurrency synchronization
where deterministic coordination is possible.

Use real MySQL for persistence and locking verification.

H2 must not substitute for MySQL correctness tests.

For critical tests specify:

- Test identifier.
- Related requirement/acceptance identifiers.
- Preconditions.
- Fixture.
- Action.
- Expected result.
- Expected durable state.
- Expected audit/accounting effects.
- Test layer.

Preserve the target of 80 percent line coverage for the
core scheduling domain.

Coverage is not proof of correctness.

No tests are executed in this documentation-only task.

============================================================
21. DEPLOYMENT AND TOOLING DESIGN
============================================================

Specify the minimal P0 deployment topology.

Use:

- Java 21.
- Spring Boot.
- Maven Wrapper.
- MySQL InnoDB.
- Flyway.
- Docker Compose.
- GitHub Actions.
- Actuator health/readiness.
- HTTPS.
- Externalized secrets.

Propose dependency versions or a version-selection procedure.

Do not invent verified compatibility.

If current official dependency compatibility cannot be
verified, leave exact versions pending S00 verification.

Specify:

- Local environment.
- Test environment.
- Synthetic demonstration environment.
- Production-style deployment configuration.
- Database persistence.
- Network boundaries.
- Health checks.
- Backup requirements.
- Secret injection.
- CI verification stages.

Do not select a paid hosting service or incur costs.

Hosting provider remains subject to human approval.

Do not create executable infrastructure.

============================================================
22. IMPLEMENTATION BACKLOG
============================================================

Create an implementation-ready backlog aligned with
approved vertical slices.

S00 - Engineering foundation.
S01 - First complete customer journey.
S02 - Scheduling and bounded fairness.
S03 - Sequence booking and recovery.
S04 - Operational exceptions and reliability.
S05 - Deterministic replay.
S06 - Release readiness.

For every backlog task specify:

- Stable task identifier.
- Title.
- Objective.
- Related requirement IDs.
- Related acceptance IDs.
- Dependencies.
- Expected implementation scope.
- Expected affected modules.
- Required verification.
- Completion criteria.
- Provisional effort.
- Risk.
- Applicable Codex workflow.

Tasks should be small enough for focused implementation,
review and testing.

Avoid one enormous task per module.

Do not postpone applicable security, transaction,
idempotency or audit work to the final slice.

Map every current P0 requirement to at least one task.

Identify tasks on the critical delivery path.

Identify independently executable tasks where useful.

============================================================
23. DELIVERY FEASIBILITY
============================================================

Preserve the approved P09 scope freeze.

Existing provisional baseline:

100 engineering hours.

Example productive capacity:

55.2 hours.

Example shortfall:

44.8 hours.

These are planning assumptions, not confirmed availability.

Re-estimate remaining engineering effort using the actual
detailed design and backlog.

Do not force the estimate to fit the calendar.

Report:

- Effort by slice.
- Critical path.
- Major uncertainties.
- Remaining design dependencies.
- Potential implementation bottlenecks.
- Delivery risks.
- Recommended simplifications that preserve P0.
- Any proposed P0 scope renegotiation requiring approval.

Use the approved contingency order.

Do not silently remove mandatory features.

Do not claim the official competition deadline is verified
unless actual evidence is available.

Prioritize a working S01 end-to-end journey early.

============================================================
24. REQUIRED DESIGN DOCUMENTS
============================================================

Inspect existing repository structure before creating files.

Proposed design document organization:

docs/design/README.md
docs/design/ARCHITECTURE.md
docs/design/DATABASE_DESIGN.md
docs/design/LIFECYCLE_SPECIFICATION.md
docs/design/SCHEDULING_ENGINE.md
docs/design/TRANSACTION_PROTOCOL.md
docs/design/API_CONTRACT.md
docs/design/SECURITY_DESIGN.md
docs/design/OPERATIONS_AND_RECOVERY.md
docs/design/FRONTEND_WORKFLOWS.md
docs/design/REPLAY_DESIGN.md
docs/design/TEST_STRATEGY.md

Proposed planning document:

docs/planning/IMPLEMENTATION_BACKLOG.md

Create or update a focused engineering decision register
if necessary.

You may consolidate closely related documents to reduce
duplication and maintenance overhead.

Document the actual chosen structure and rationale.

Update existing approved planning documents to reconcile
C01 and C02.

Update:

README.md
AGENTS.md
docs/REQUIREMENTS.md
docs/USER_STORIES.md
docs/MVP_SCOPE.md
docs/ACCEPTANCE_CRITERIA.md
docs/OPEN_QUESTIONS.md
docs/RISK_REGISTER.md

Update relevant planning documents.

Use authoritative cross-references.

Avoid copying entire approved specifications into every
design document.

Keep documentation practical and implementation-oriented.

============================================================
25. ENGINEERING DECISION REGISTER
============================================================

Record material engineering choices made in this task.

For each record:

- Decision identifier.
- Design problem.
- Selected or proposed approach.
- Alternatives considered.
- Rationale.
- Trade-offs.
- Related approved business decisions.
- Validation requirements.
- Human approval status.

Include material decisions concerning:

- Module boundaries.
- Database identity representation.
- Active assignment uniqueness.
- Remedial claim representation.
- Eligibility episode persistence.
- Lock order.
- Isolation candidate.
- JPA/JDBC ownership.
- Credential delivery encryption.
- Session revocation.
- Replay interval accounting.
- Retention cleanup.
- API error semantics.

Do not mark new choices as human-approved.

Distinguish engineering recommendations from new
product-level decisions.

============================================================
26. CODEX EVIDENCE
============================================================

Update:

evidence/02-plan/CODEX_PROMPTS.md
evidence/02-plan/CODEX_USAGE.md
evidence/02-plan/DECISION_LOG.md
evidence/02-plan/STAGE_SUMMARY.md

Update evidence/README.md where appropriate.

Record:

Official Codex Prompt 07
Stage 2 - Plan
Task 05 - Conflict Reconciliation and Detailed Engineering Design

Preserve actual submitted prompt text.

Record:

- Explicit human approval of C01 and C02.
- Actual repository inspection.
- Actual design work.
- Files created and updated.
- Engineering choices.
- Remaining uncertainties.
- Validation commands actually executed.
- Actual observed results.
- Human review requirements.

Record actual model and capabilities only if observable.

Do not fabricate execution times, tool use, test results,
benchmark results or autonomous capabilities.

Stage 2 remains in progress.

============================================================
27. CROSS-DESIGN CONSISTENCY REVIEW
============================================================

Explicitly verify consistency between:

- Requirements and architecture.
- Architecture and module ownership.
- Database and lifecycle states.
- Lifecycle and API contracts.
- API contracts and authorization.
- API contracts and idempotency.
- Transactions and database constraints.
- Scheduling and eligibility episodes.
- Scheduling and recovery progress.
- Scheduling and counter compatibility.
- C01 and session finalization.
- C02 and cross-category fairness.
- Live scheduling and replay.
- Credential expiry and operation replay.
- Audit and retention.
- Outage reconciliation and historical facts.
- Test strategy and acceptance criteria.
- Backlog and P0 requirement coverage.

Check that every required business operation has a coherent
path through:

Actor
-> API or application command
-> Authorization
-> Application service
-> Domain behavior
-> Transaction
-> Persistence
-> Audit
-> Response
-> Verification

Identify missing paths.

Do not claim consistency merely because documents exist.

============================================================
28. DOCUMENTATION VALIDATION
============================================================

After completing the design:

1. Inspect Git diff.
2. Inspect Git diff --stat.
3. Run git diff --check.
4. Inspect Git status.
5. Verify Git index remains unchanged.
6. Validate local Markdown links.
7. Validate requirement identifier uniqueness.
8. Validate acceptance identifier uniqueness.
9. Validate design cross-references.
10. Validate C01 and C02 coverage.
11. Validate P0 requirement-to-backlog coverage.
12. Validate API-to-role mapping.
13. Validate lifecycle-to-transaction mapping.
14. Validate critical acceptance-to-test mapping.
15. Validate research PDF checksum.
16. Verify no executable application code was created.
17. Verify no executable migrations were created.
18. Verify no executable infrastructure was created.
19. Screen for accidentally introduced secrets.
20. Verify no unsupported test or benchmark claims.
21. Verify Stage 2 remains in progress.

Use non-destructive validation commands.

Report actual results and limitations.

If a diagram or design artifact cannot be mechanically
validated, say so.

Do not report application tests as passed.

============================================================
29. DESIGN READINESS VERDICT
============================================================

Conclude with exactly one verdict:

DESIGN_COMPLETE_PENDING_HUMAN_REVIEW

DESIGN_INCOMPLETE_PENDING_ENGINEERING_DECISION

BLOCKED_PENDING_HUMAN_DECISION

Use the first verdict only if:

- C01 and C02 are reconciled.
- No unresolved product blocker prevents implementation.
- Required design areas are specified coherently.
- All current P0 requirements map to implementation tasks.
- Critical invariants have proposed verification coverage.
- Remaining engineering validation is explicitly recorded.

Do not claim READY_FOR_IMPLEMENTATION before human review.

Do not finalize Stage 2.

Do not begin Stage 3.

============================================================
30. REQUIRED FINAL EXECUTION REPORT
============================================================

Return a structured report containing:

1. Executive summary.
2. Initial repository state.
3. C01 and C02 reconciliation status.
4. Files created.
5. Files updated.
6. Architecture and module summary.
7. Database design summary.
8. Lifecycle design summary.
9. Scheduling design summary.
10. Transaction and concurrency summary.
11. API and security summary.
12. Replay and metric design summary.
13. Test strategy summary.
14. Engineering decisions made.
15. Unresolved product or engineering decisions.
16. Implementation backlog summary.
17. Updated effort estimate by slice.
18. Critical delivery path.
19. Requirement and acceptance traceability.
20. Documentation validation results.
21. Codex evidence updates.
22. Final Git status.
23. Design readiness verdict.
24. Recommended next task.

Include exact file paths and verified counts.

Clearly state whether:

- Application code was created.
- Executable migrations were created.
- Dependencies were installed.
- Infrastructure was created.
- Database operations were performed.
- Application tests were executed.
- Benchmarks were executed.
- Files were staged.
- Git commits were created.
- Git pushes occurred.

Stop after completing the documentation and engineering
design task.

Wait for human review.

# END OF OFFICIAL CODEX PROMPT 07
```
````

## Official Codex Prompt 08 · Task 07

````text
```
# OFFICIAL CODEX PROMPT 08

Project: QueueNexus
Tagline: Less Waiting. Fairer Queues. Smarter Service.
Challenge: GeeksforGeeks × OpenAI Codex
Stage: 02 — Plan
Task: 07 — Final Design Verification and Planning Reconciliation
Execution mode: Documentation-only
Human approval status: All 15 engineering decisions approved

## 1. Objective

Consolidate the completed human engineering review into the
QueueNexus repository, reconcile all planning and detailed
engineering design documents, update the delivery baseline,
verify complete requirement traceability, and determine whether
Stage 2 is ready for finalization.

This task follows Official Codex Prompt 07, which produced the
detailed engineering design and implementation backlog.

The previous design verdict was:

DESIGN_COMPLETE_PENDING_HUMAN_REVIEW

The human owner has now explicitly approved ED-01 through ED-15,
including the refinements and safeguards specified below.

Do not begin application implementation.

## 2. Mandatory execution boundaries

You are authorized to:

- Inspect existing repository files.
- Inspect Git status and existing commit history.
- Create or update relevant Markdown documentation.
- Consolidate human-approved engineering decisions.
- Reconcile conflicting documentation.
- Update planning estimates and traceability.
- Perform documentation consistency checks.
- Record actual Codex usage and execution evidence.

You are NOT authorized to:

- Create application source code.
- Initialize a Spring Boot project.
- Create or modify Maven dependencies.
- Create executable SQL migrations.
- Create database tables.
- Create Docker or deployment configuration.
- Create CI/CD workflows.
- Implement tests.
- Execute application benchmarks.
- Modify the original research PDF.
- Stage files.
- Create Git commits.
- Push changes.
- Delete unrelated files.
- Modify IDE configuration.
- Begin Stage 3.

Do not silently expand, reduce or reinterpret approved P0 scope.

If a material contradiction cannot be resolved using the approved
decisions, report it as a blocker requiring human review.

Do not invent human approvals, implementation results, benchmark
results, challenge requirements or technical verification evidence.

## 3. Repository inspection

Before modifying documentation:

1. Read AGENTS.md and all applicable repository instructions.
2. Inspect the current Git branch and working tree.
3. Inspect staged and unstaged changes.
4. Record the current HEAD commit.
5. Inspect the locally recorded origin/main reference, if available.
6. Do not claim remote synchronization unless actually verified.
7. Identify unrelated untracked files such as .idea/.
8. Preserve all existing unrelated changes.
9. Record the original research PDF checksum.
10. Inspect the existing Stage 2 documentation and evidence.

Read the actual source documents rather than relying only on
filenames, previous execution summaries or assumptions.

## 4. Required source documents

Inspect all relevant existing documents, including:

README.md
AGENTS.md

docs/PRODUCT_VISION.md
docs/PROBLEM_STATEMENT.md
docs/REQUIREMENTS.md
docs/USER_STORIES.md
docs/MVP_SCOPE.md
docs/ACCEPTANCE_CRITERIA.md
docs/RISK_REGISTER.md
docs/OPEN_QUESTIONS.md

docs/planning/APPROVED_ARCHITECTURE_DECISIONS.md
docs/planning/APPROVED_REMAINING_DECISIONS.md
docs/planning/APPROVED_CONFLICT_RESOLUTIONS.md
docs/planning/REQUIREMENTS_RECONCILIATION.md
docs/planning/REMAINING_DECISIONS.md
docs/planning/MVP_FEASIBILITY_REVIEW.md
docs/planning/DESIGN_READINESS_REVIEW.md
docs/planning/DELIVERY_BASELINE.md
docs/planning/REPLAY_CONTRACT.md
docs/planning/IMPLEMENTATION_BACKLOG.md

docs/design/README.md
docs/design/ARCHITECTURE.md
docs/design/DATABASE_DESIGN.md
docs/design/LIFECYCLE_SPECIFICATION.md
docs/design/SCHEDULING_ENGINE.md
docs/design/TRANSACTION_PROTOCOL.md
docs/design/API_CONTRACT.md
docs/design/SECURITY_DESIGN.md
docs/design/OPERATIONS_AND_RECOVERY.md
docs/design/FRONTEND_WORKFLOWS.md
docs/design/REPLAY_DESIGN.md
docs/design/TEST_STRATEGY.md
docs/design/ENGINEERING_DECISIONS.md

evidence/README.md
evidence/02-plan/CODEX_PROMPTS.md
evidence/02-plan/CODEX_USAGE.md
evidence/02-plan/DECISION_LOG.md
evidence/02-plan/STAGE_SUMMARY.md

Inspect additional relevant documents discovered in the repository.

If an expected document is missing, report the discrepancy rather
than inventing its contents.

## 5. Approved decision hierarchy

Preserve the following decision hierarchy:

1. Human-approved product requirements and business invariants.
2. Approved D-01 through D-06 architecture decisions.
3. Approved P-01 through P-09 remaining planning decisions.
4. Approved C-01 and C-02 conflict resolutions.
5. Approved ED-01 through ED-15 engineering decisions and
   refinements contained in this prompt.
6. Detailed engineering design derived from those decisions.
7. Implementation proposals requiring technical verification.

Engineering decisions must not silently override approved product
behavior.

The engineering review is complete, but implementation-dependent
technical verification remains pending.

READ COMMITTED, generated-column constraints, cryptographic
behavior, dependency compatibility and deployment behavior must
not be described as tested or proven.

## 6. Group 1 — Approved architecture and persistence

### ED-01: Consolidated modular monolith

Status: HUMAN_APPROVED

Use:

- Java 21.
- Spring Boot.
- Maven with Maven Wrapper.
- One deployable modular monolith.
- One Maven project unless a concrete implementation need emerges.
- Business-domain-oriented package boundaries.
- Explicit application orchestration.
- Explicit transaction boundaries.
- Clear dependency direction.
- No circular module dependencies.
- A pure deterministic Java scheduling engine independent of
  Spring, JPA, JDBC, HTTP and infrastructure.

Avoid unnecessary abstractions, distributed services and
premature architectural complexity.

Preserve the approved same-origin Thymeleaf frontend.

### ED-02: Binary UUID identity

Status: HUMAN_APPROVED_PENDING_TECHNICAL_VERIFICATION

Use BINARY(16) for internal UUID persistence.

Require:

- Consistent UUID byte-order and conversion conventions across
  Java, Hibernate, JDBC and MySQL.
- Separate coordinated numeric sequences for display identity,
  booking order, queue order and eligibility episode ordering.
- No UUID-based scheduling or fairness ordering.
- UUID round-trip and ordering verification using real MySQL.

Preserve all existing identity ownership and token uniqueness
requirements.

### ED-08: JPA and JDBC persistence ownership

Status: HUMAN_APPROVED_PENDING_TECHNICAL_VERIFICATION

Use:

- JPA for eligible staff, configuration and appropriate read
  persistence.
- JdbcTemplate or equivalent explicit JDBC access for contested
  scheduling and coordination state.

Require:

- One authoritative write owner per aggregate.
- Shared datasource and compatible transaction manager.
- Explicit application transaction boundaries.
- No uncontrolled mixed JPA/JDBC writes to the same aggregate.
- Explicit flush or refresh only where necessary and verified.
- Open Session in View disabled.
- Real MySQL verification of shared transaction participation
  and atomic rollback.
- Configuration and staff mutations affecting scheduling or
  authorization must follow applicable coordination rules.

Reconcile exact repository ownership with the detailed design.

### ED-15: Single-instance deployment

Status: HUMAN_APPROVED_PENDING_DEPLOYMENT_VERIFICATION

Use:

- One Spring Boot application instance.
- MySQL InnoDB as authoritative persistence.
- Same-origin frontend.
- HTTPS deployment.
- Persistent database storage.
- No publicly exposed database port.
- Documented backup and verified restore procedure.
- Single-instance session and rate-limiting behavior.

Document availability limitations.

Application restart may require staff reauthentication, but
committed business state must survive.

Preserve conditional credential redelivery rules from ED-09.

Redis remains P1 and conditional on measured need.
Kafka, Kubernetes and microservices remain outside P0.

Do not select a hosting provider without separate authorization.

## 7. Group 2 — Approved data integrity and concurrency

### ED-03: Active assignment uniqueness

Status: HUMAN_APPROVED_PENDING_MYSQL_VERIFICATION

Use generated nullable unique keys for active counter and ticket
assignment uniqueness.

Active assignment states include:

- CALLED
- IN_SERVICE
- INTERRUPTED while unresolved occupancy is held

Require:

- At most one active assignment per counter.
- At most one active assignment per ticket.
- Historical terminal assignments remain retainable.
- Unresolved interruption retains active uniqueness.
- Terminal assignment transitions release applicable uniqueness.
- Releasing uniqueness does not automatically establish ticket
  eligibility.
- Real MySQL tests for generated-column behavior, concurrent
  writes and lifecycle transitions.

Preserve strong operational foreign keys and state constraints.

### ED-04: Historical claim-attempt records

Status: HUMAN_APPROVED_PENDING_TECHNICAL_VERIFICATION

Use separate historical NORMAL and REMEDIAL claim-attempt records.

Require:

- At most one committed NORMAL claim per reservation.
- At most one committed REMEDIAL claim per reservation.
- At most one valid live claim.
- Supervisor authorization for remedial claims.
- Original invalid claim must never have been assigned.
- Original admission deadline remains authoritative.
- No additional quota consumption or release.
- Invalid historical attempts remain attributable.
- No forbidden display identity reuse.
- Atomic correction and required audit.
- Idempotent repeated requests.
- Concurrent remedial requests cannot create multiple valid claims.

Reconcile exact reservation, claim, ticket and display-identity
relationships with approved P-03 and C-01.

Do not reopen expired reservations or silently extend deadlines.

### ED-06: Establishment coordination barrier

Status: HUMAN_APPROVED_PENDING_MYSQL_VERIFICATION

Use one durable establishment coordination row and pessimistic
locking for conflicting mutations.

Preserve the approved lock-group order:

1. Establishment coordination row.
2. Idempotency operation record.
3. Session and inventory records.
4. Reservation and visit-chain records.
5. Ticket and counter records.
6. Assignment, fairness and recovery records.
7. Accounting, audit and operation outcome writes.

Acquire necessary resources within each group in stable identifier
order.

Require:

- All conflicting mutations follow the same protocol.
- Revalidate current authorization.
- Re-read contested state after coordination.
- Capture authoritative evaluation time after coordination.
- Recompute scheduling decisions from current state.
- Keep transactions short.
- Commit assignment, fairness, recovery, accounting, audit and
  idempotency effects atomically.
- No physical service or external network I/O while holding locks.
- Monitor and test contention.

Ensure staff permission changes and other authorization mutations
have a consistent serialization strategy with protected operations.

Do not introduce Redis locks.

### ED-07: Transaction isolation

Status: HUMAN_APPROVED_CONDITIONAL_TECHNICAL_VERIFICATION

READ COMMITTED is the initial implementation candidate.

It is not yet a verified final isolation choice.

Require:

- Explicit locking where necessary.
- Fresh state reads after acquiring coordination.
- No reliance on stale managed JPA entities.
- Consistent participation by conflicting writers.
- Independent database uniqueness constraints.
- Real MySQL concurrency and isolation verification.
- Comparison with REPEATABLE READ where necessary.

Preserve the approved retry policy:

- Maximum three total attempts.
- Retry only classified transient failures.
- Fully roll back the failed transaction.
- Retry in a fresh transaction.
- Retry orchestration outside the failed transaction boundary.
- Preserve the original operation identity.
- Revalidate authorization, time and current business state.
- Do not blindly retry validation or authorization failures.
- Recover unknown commit outcomes using the original idempotency
  operation identity.

## 8. Group 3 — Approved scheduling and replay

### ED-05: Independent eligibility episodes

Status: HUMAN_APPROVED

Persist the common eligibility age independently of category rank,
booking order and display identity.

Use the approved C-02 age key:

(eligibilityEpisodeStartedAt, eligibilityEpisodeSequence)

Compare ascending by timestamp, then stable coordinated sequence.

Require:

- Deterministic tie-breaking.
- Separate common eligibility age, category ordering and ordinary
  fairness entitlement.
- New episodes for verified initial admission, voluntary absence
  return, missed return, late recovery admission and genuine
  service change.
- Preserve common age across continuous reservation preference
  activation, priority grant/revocation and protection activation.
- Preserve or restore demonstrably valid entitlement during
  involuntary disruption and authorized correction.
- No fabricated bypass history.
- No UUID or display-token ordering.
- Persist necessary historical episode information.
- Respect approved episode-ending and restoration rules.

Preserve the two-bypass protection rule and all approved
compatibility and committed-dispatch accounting semantics.

The live scheduling engine and replay must share the same
deterministic age semantics.

### ED-11: Replay utilization accounting

Status: HUMAN_APPROVED_PENDING_REPLAY_VERIFICATION

Use mutually exclusive half-open counter intervals.

Classify observed counter time using this precedence:

1. Active physical service.
2. Interrupted or blocked occupancy.
3. Called occupancy.
4. Available idle.
5. Remaining operationally unavailable time.

Service continuing during a planned pause counts as active service.

An unresolved interrupted assignment counts as blocked occupancy.

All classified durations must sum exactly to the observation
duration for the applicable counter.

Define:

effectiveTime =
    activeServiceTime
    + calledOccupancyTime
    + blockedOccupancyTime
    + availableIdleTime

effectiveUtilization =
    activeServiceTime / effectiveTime

horizonUtilization =
    activeServiceTime / totalObservedCounterTime

operationalUnavailabilityRate =
    unavailableTime / totalObservedCounterTime

Use effective utilization as the primary utilization metric.

Report horizon utilization and operational unavailability alongside
it so that availability differences remain visible.

Require:

- N/A for zero denominators.
- Half-open interval accounting.
- Truncation at observation horizon boundaries.
- No double-counting.
- Weighted multi-counter aggregation using summed durations.
- Identical metric definitions across all replay policies.
- Identical fixed observation horizons and exogenous disruption
  schedules for comparable scenarios.
- Versioned metric definitions.
- Raw duration reporting alongside derived metrics.

Clarify that effectiveTime includes held occupancy and is not
identical to nominal staffed capacity.

Preserve the existing waiting-time, completion, unserved-customer,
fairness, recovery and fixed-cohort reporting requirements.

Do not imply that higher utilization alone demonstrates better
customer experience.

### ED-14: Service-scoped recovery progress

Status: HUMAN_APPROVED_PENDING_SCHEDULING_VERIFICATION

Scope recovery accounting by:

(establishment_id, service_id)

Share progress across compatible counters and concurrently active
sessions for the same service.

Preserve:

- Missed-turn threshold: two qualifying ordinary dispatches.
- Late-arrival threshold: five qualifying ordinary dispatches.
- Independent category progress.
- Shared service-level recovery gate.
- Actual recovery-entry ordering when both categories qualify.
- Individual recovery allowances.
- Spare-capacity rules.
- Approved protected precedence.

Require:

- No progress accrual without applicable eligible demand.
- No reset solely because another operating session opens.
- Previously admitted recovery customers retain valid entitlement
  during controlled closing.
- Finalizing one session must not erase valid recovery progress
  associated with another active session.
- Shared progress does not transfer customers or admission
  entitlements between sessions.
- Freeze valid progress and gate during qualifying operational
  disruption.
- Reset unused category progress when its eligible demand genuinely
  ends, except for approved disruption-preserved entitlement.
- When all eligible recovery demand genuinely ends and no preserved
  entitlement remains, reset unused progress and initialize the
  gate for the next independent recovery-demand period.

Explicitly reconcile the last rule with existing P-02 recovery
gate semantics.

Do not allow a session boundary, temporary absence or disruption
classification to manufacture recovery credit or silently erase
valid entitlement.

If a material contradiction remains, report it for human review.

## 9. Group 4 — Approved security and credentials

### ED-09: Secure temporary credential delivery

Status: HUMAN_APPROVED_PENDING_SECURITY_VERIFICATION

Use:

- 256-bit opaque customer credentials generated using SecureRandom.
- Base64URL encoding without padding.
- SHA-256 verification hashes for high-entropy opaque credentials.
- Separate status and management authority.
- AES-256-GCM temporary credential delivery envelopes.
- 96-bit nonces.
- 128-bit authentication tags.
- A 15-minute exclusive delivery expiry.

Require:

- Safe nonce generation and documented per-key usage limits.
- No nonce reuse under the same encryption key.
- Authenticated associated data bound to immutable operation
  outcome, reservation identity, credential scope and version.
- External encryption key storage.
- Separate keys for unrelated cryptographic purposes.
- Key versioning and controlled rotation.
- Authentication failure must fail closed.
- No raw credential or key logging.
- No permanent plaintext credential storage.
- Atomic initial booking, credential hash, temporary envelope,
  quota, required audit and operation outcome persistence.

Initial credential-generation or encryption failure must roll back
the booking transaction.

An already committed booking must not be duplicated because
subsequent credential redelivery fails.

Conditional redelivery:

- Current authorization is required before exposing any outcome.
- Same operation identity and canonical request fingerprint are
  required.
- Return the stable authorized business outcome.
- Redeliver the original credential only if its delivery envelope
  remains unexpired, the credential remains valid and the required
  cryptographic material is available.
- Never resurrect a revoked or superseded credential.
- Never return a newer replacement credential through the original
  booking operation.
- Never automatically rotate credentials during ordinary replay.
- If secret delivery is unavailable, return an appropriate safe
  outcome without creating another booking or consuming quota.

Credential replacement:

- Separate authorized operation.
- Separate idempotency identity.
- Version-safe concurrent behavior.
- Explicit current management or approved recovery authority.
- Atomic supersession and revocation.
- No booking, quota or queue-position changes.
- Required audit.
- Fail closed when staff-assisted recovery cannot establish
  sufficient authority.

Preserve approved retention, abuse prevention and credential
expiry rules.

Document encryption-key rotation and backup/recovery implications.

Do not describe the cryptographic design as independently
security-audited.

### ED-10: Staff sessions and current authorization

Status: HUMAN_APPROVED_PENDING_SECURITY_VERIFICATION

Use:

- Spring Security.
- Server-side staff sessions.
- Username and password authentication.
- BCrypt with initial cost 12, subject to performance verification.
- 30-minute idle session timeout.
- Explicit 12-hour absolute session lifetime.
- Session fixation protection.
- HttpOnly cookies.
- Secure cookies in deployed HTTPS environments.
- SameSite=Lax.
- CSRF protection for browser mutations.
- No public staff registration.
- Session invalidation on logout.

Require:

- Current account-state validation on every protected request.
- Current role and resource-grant validation.
- Authorization revision or equivalent change detection.
- Current authorization before idempotent replay.
- Applicable authorization revalidation within coordinated
  business transactions.
- Atomic staff permission changes and required audit.
- Immediate enforcement of committed account disablement and
  permission revocation on subsequent protected requests.
- No reliance on stale login-time authorities.
- Separate staff and customer authentication contexts.
- Explicit resource-level authorization.
- No administrator operational powers without additional roles.
- Preserve the last-active-administrator safeguard.
- No unauthorized self-escalation.

Staff revocation must not automatically complete, release or
abort an existing physical assignment.

Require explicit authorized supervisor resolution where necessary.

Preserve:

- HTTPS POST credential exchange.
- No credentials in URL parameters.
- No private credentials in localStorage.
- Restrictive Content Security Policy.
- Output escaping.
- Clickjacking protection.
- Appropriate no-store response headers.
- No unnecessary CORS.
- Approved configurable abuse controls.

JWT is not required for P0.

## 10. Group 5 — Approved audit and API contracts

### ED-12: Independent audit snapshots and retention

Status: HUMAN_APPROVED_PENDING_TECHNICAL_VERIFICATION

Maintain minimal independent historical audit snapshots.

Preserve strong operational foreign keys while avoiding
retention-coupled audit relationships that prevent safe cleanup
or accidentally remove required audit evidence.

Require:

- Application-level append-only audit.
- Explicit privacy allowlists.
- Structured reason codes.
- Relevant actor, action, target and before/after facts.
- Authoritative recorded time.
- Separate verified observed time for offline reconciliation.
- Applicable correlation, operation and policy/configuration
  references.
- Compensating audit records for corrections.
- Scoped historical access.
- No raw request payloads or secrets.
- No fabricated or backdated dispatch history.

Required audit must commit atomically with the corresponding
business mutation and idempotency outcome.

Required audit failure must roll back the business mutation.

Do not use independently committed required business audit
transactions that can survive a failed business operation.

Preserve approved configurable retention defaults:

- Terminal reservation/ticket history: 90 days.
- Applicable terminal assignment/scheduling history: 90 days.
- Business, administrative and security audit: 180 days.
- Idempotency outcomes: 30 days.
- Application logs: 14 days.
- Tracking credentials: seven days after terminal state.
- Temporary encrypted delivery: 15 minutes.

Reconcile retention starting points using applicable terminal
resolution, event recording, committed outcome or creation time.

Credential expiration must be enforced independently of cleanup.

Use controlled maintenance with:

- Retention eligibility checks.
- Active and unresolved record exclusions.
- Dependency and invariant checks.
- Dry-run deletion summaries.
- Authorized bounded cleanup transactions.
- Sanitized maintenance audit and deletion counts.
- Post-cleanup integrity verification.

Preserve durable token, replacement-chain, quota and other
business invariants after cleanup.

Document backup retention separately.

Do not claim regulatory compliance, tamper-proof audit or
production-grade archival capability.

### ED-13: Standard API error contracts

Status: HUMAN_APPROVED_PENDING_CONTRACT_VERIFICATION

Use RFC 9457 Problem Details through Spring ProblemDetail for
REST API failures.

Require:

- Appropriate HTTP status semantics.
- Stable machine-readable business error codes.
- Safe human-readable detail.
- Correlation identifiers.
- Structured field validation errors where applicable.
- Centralized exception translation.
- Spring Security AuthenticationEntryPoint and AccessDeniedHandler
  integration for API failures.
- Consistent application rules for REST and Thymeleaf workflows.
- No SQL, stack trace, secret or internal infrastructure disclosure.

Use applicable HTTP statuses including:

200, 201, 204, 400, 401, 403, 404, 409, 429, 500 and 503.

Use endpoint-specific semantics rather than mechanically applying
one response status to every operation.

An authorized Call Next request on an open, idle counter with
no eligible customer is a valid scheduling outcome:

HTTP 200
outcome = NO_ELIGIBLE_CUSTOMER
assignment = null

An occupied or operationally unavailable counter is an applicable
business conflict.

Use non-disclosing private-resource lookup responses.

Unauthorized access to a private resource and absence of that
resource should have equivalent public lookup error semantics
where required by the security contract.

Do not claim this alone eliminates all enumeration side channels.

Reconcile the existing error catalogue with examples such as:

VALIDATION_FAILED
AUTHENTICATION_REQUIRED
ACCESS_DENIED
RESOURCE_NOT_FOUND
BOOKING_QUOTA_EXHAUSTED
BOOKING_WINDOW_CLOSED
RESERVATION_EXPIRED
RESERVATION_ALREADY_CLAIMED
COUNTER_NOT_IDLE
COUNTER_UNAVAILABLE
INVALID_STATE_TRANSITION
IDEMPOTENCY_KEY_CONFLICT
RECOVERY_NOT_ELIGIBLE
SESSION_FINALIZATION_BLOCKED
RECONCILIATION_REQUIRED
CREDENTIAL_VERSION_CONFLICT
RATE_LIMIT_EXCEEDED
INTERNAL_ERROR
SERVICE_UNAVAILABLE

These examples do not require duplicate aliases or unnecessary
new exception classes.

Preserve safe idempotent retry semantics.

The frontend must not generate a new operation identity when
retrying the same uncertain mutation.

Return Retry-After where appropriate and reliably available.

## 11. Preserve all approved product decisions

Explicitly verify that engineering reconciliation preserves:

- Generic queue orchestration product positioning.
- Synthetic diagnostic-centre demonstration.
- No automated clinical triage.
- Single establishment.
- Registration and blood-sample-collection services.
- Approved counter compatibility topology.
- Sequence-based and time-window-based booking.
- Seven-day booking horizon.
- Arrival verification.
- Approved early and late arrival semantics.
- Missed-turn recovery.
- Replacement-chain limits.
- Reservation quota accounting.
- Two-bypass fairness protection.
- Approved scheduling category precedence.
- Per-service recovery thresholds and gate.
- Deterministic coordinated dispatch.
- Approved lifecycle transitions.
- C-01 controlled grace extension and closing rules.
- C-02 common eligibility age.
- Counter disruption and interruption handling.
- Staff correction and compensation.
- Restart persistence.
- Offline reconciliation hold and supervisor resolution.
- Anonymous customer security.
- Staff authorization.
- Audit and idempotency.
- Shared live/replay scheduling engine.
- Scripted synthetic replay comparisons.
- Runnable release, CI and backup/restore verification.
- All previously approved P0 requirements.

Do not promote P1 or P2 functionality into mandatory P0 scope.

## 12. Delivery capacity reconciliation

The previous feasibility assessment used:

55.2 productive hours of provisional capacity.

That assumption is superseded by the human owner's newly
declared availability.

Updated declared capacity:

- Working days: 25.
- Weekend days: 12.
- Total available days: 37.
- Gross daily effort: five hours.
- Productive efficiency assumption: 80%.
- Gross effort: 185 hours.
- Productive effort: 148 hours.
- Productive daily effort: four hours.

The owner confirmed that substantial challenge work is currently
being performed during office hours and considers the effort
feasible.

Treat this as owner-declared availability, not independently
verified employer permission or guaranteed future productivity.

Preserve separation from employer code, confidential information
and proprietary data.

Previous detailed design estimates:

S00 Engineering foundation: 12 hours
S01 First end-to-end journey: 30 hours
S02 Scheduling and fairness: 22 hours
S03 Booking and recovery variants: 26 hours
S04 Reliability and operational recovery: 25 hours
S05 Replay and comparative evaluation: 14 hours
S06 Release and verification: 19 hours

Implementation/release subtotal: 148 hours
Previous remaining engineering review estimate: 6 hours
Previous total estimate: 154 hours

Previous capacity gap against the updated capacity: six hours.

Human engineering review is now complete.

Do not automatically count the previously estimated six review
hours as future work.

Instead:

- Distinguish completed review work from remaining work.
- Re-estimate remaining documentation reconciliation,
  finalization and implementation effort.
- Preserve the historical 154-hour estimate.
- Explain all estimate changes.
- Avoid unsupported claims about time saved by Codex.
- Do not treat completed design work as completed implementation.

Planning optimization target:

135 hours of remaining effort, leaving a target contingency
of 13 hours against 148 productive hours.

This is a planning target, not a validated estimate.

Evaluate whether it is achievable through:

- Reduced duplicate implementation work.
- Shared application services.
- Incremental replay-engine development.
- Minimal functional frontend.
- Focused vertical slices.
- Efficient test reuse without reducing required coverage.
- Avoidance of optional tooling and unnecessary abstraction.
- Small, reviewable Codex tasks.

Do not reduce estimates merely to make the plan fit.

Do not remove P0 requirements or release gates.

If a credible estimate exceeds 148 hours, report the gap and
contingency options explicitly.

## 13. Calendar and deadline verification

The official challenge submission deadline has not been verified.

The declared 37-day capacity is an effort-availability assumption,
not proof that 37 days remain before submission.

The previous provisional calendar assumed an end-of-December
delivery window.

A 37-day period beginning December 4, 2026 extends into
January 2027.

Do not silently reconcile this inconsistency by inventing a
submission deadline.

Required actions:

- Preserve the previous calendar as historical provisional planning.
- Clearly distinguish effort capacity from calendar capacity.
- Produce a relative development-day schedule.
- Provide a conditional end-of-December feasibility assessment.
- If using December 4 through December 31 inclusive, identify
  the maximum 28 calendar days and the corresponding illustrative
  112 productive hours at four hours per day.
- Do not assume that all those days are available or that already
  elapsed time remains available.
- Mark the official deadline as requiring owner verification.
- Recalculate calendar feasibility when the actual deadline is
  confirmed.

Do not claim the project is guaranteed to finish on time.

## 14. Preserve vertical-slice delivery strategy

Retain:

S00 — Engineering foundation
S01 — First complete booking-to-service journey
S02 — Scheduling, fairness and compatibility
S03 — Booking modes, missed turns and late recovery
S04 — Disruptions, corrections, restart and operational recovery
S05 — Shared-engine replay and comparative evaluation
S06 — Integrated release and verification

Maintain the eight official challenge lifecycle stages separately
from implementation slices.

Preserve requirement-specific security, concurrency, idempotency,
audit and test work inside each relevant implementation slice.

Do not defer all correctness work until S04 or the official
Test stage.

Preserve re-estimation after S01 using actual observed effort,
defects, throughput and remaining backlog.

Preserve meaningful review checkpoints and contingency rules.

## 15. Traceability reconciliation

The previous report identified:

- 40 P0 requirement/business identifiers.
- 27 proposed acceptance checks.
- 16 user stories.
- 22 implementation backlog tasks.
- 22 proposed test specifications.
- 38 lifecycle commands.

Treat these as previous reported counts, not immutable assumptions.

Inspect the actual repository and verify current counts.

For every approved requirement, verify mapping to applicable:

- User stories.
- Acceptance criteria.
- Engineering design.
- Lifecycle commands.
- API contracts.
- Authorization rules.
- Implementation tasks.
- Test specifications.
- Release verification.

Use appropriate many-to-many mappings.

Do not create artificial one-to-one mappings.

Do not renumber stable identifiers without necessity.

Do not create duplicate requirements or test identifiers merely
to increase counts.

Report orphaned, missing, duplicate or contradictory mappings.

Explicitly map ED-01 through ED-15 to implementation and
verification tasks.

## 16. Cross-design consistency verification

Review all relevant documents for contradictions involving:

- Booking and claim deadlines.
- Session closing and finalization.
- Reservation quota movements.
- Remedial claim identity.
- Active assignment uniqueness.
- Interrupted occupancy.
- Common eligibility age.
- Ordinary fairness entitlement.
- Cross-counter bypass accounting.
- Recovery progress and gate resets.
- Overlapping operating sessions.
- Coordinated dispatch.
- Transaction lock order.
- Authorization revocation races.
- Idempotency and unknown commit outcomes.
- Credential redelivery and replacement.
- Credential expiry and retention.
- Audit snapshots and cleanup.
- Restart and offline reconciliation.
- API error semantics.
- Frontend operation identity.
- Replay event ordering.
- Replay utilization denominators.
- Release readiness.

Verify that diagrams, tables, pseudocode and illustrative examples
agree with the normative approved rules.

Distinguish normative requirements from illustrative examples.

Do not claim Mermaid diagrams were rendered unless actually
rendered and inspected.

## 17. Required documentation outputs

Update:

docs/design/ENGINEERING_DECISIONS.md

Convert ED-01 through ED-15 from proposed decisions to
human-approved decisions.

For each entry record:

- Decision identifier.
- Approved approach.
- Approved refinements.
- Rationale.
- Trade-offs.
- Applicable business authority.
- Implementation mapping.
- Verification mapping.
- Approval status.
- Technical verification status.

Create:

docs/planning/FINAL_DESIGN_VERIFICATION.md

Include:

- Executive verdict.
- Review scope.
- Approved decision summary.
- Cross-design consistency findings.
- Requirement traceability results.
- Engineering decision verification matrix.
- Resolved contradictions.
- Remaining blockers.
- Deferred technical verification.
- Delivery feasibility assessment.
- Stage 2 finalization checklist.
- Stage 3 entry conditions.
- Verification limitations.

Update as necessary:

- Detailed design documents.
- Approved planning decisions.
- Requirements reconciliation.
- Remaining decisions.
- Open questions.
- Risk register.
- Delivery baseline.
- Feasibility review.
- Design readiness review.
- Implementation backlog.
- Replay contract.
- README.md.
- AGENTS.md.

Avoid unnecessary duplicated decision registers.

Use one clear canonical location for each approved decision,
with references from related documents.

Do not rewrite unrelated research findings.

## 18. Stage 2 evidence

Update:

evidence/02-plan/CODEX_PROMPTS.md
evidence/02-plan/CODEX_USAGE.md
evidence/02-plan/DECISION_LOG.md
evidence/02-plan/STAGE_SUMMARY.md

Record this prompt verbatim.

Record:

- Prompt number and task.
- Actual execution date if reliably available.
- Actual Codex model only if observable.
- Actual capabilities used.
- Files inspected.
- Documentation modifications.
- Checks actually performed.
- Human approvals supplied in this prompt.
- Remaining technical verification.
- Execution limitations.
- No application implementation.
- No application test execution.
- No benchmark execution.
- No commit or push.

Do not fabricate token counts, execution duration, model names,
tool usage or productivity improvements.

Clearly distinguish the human owner's engineering approval from
Codex's technical recommendations.

## 19. Documentation verification

Perform applicable non-implementation checks:

1. Git diff --check.
2. Relative Markdown link validation.
3. Requirement identifier uniqueness.
4. Acceptance criterion identifier uniqueness.
5. Backlog task identifier uniqueness.
6. Test identifier uniqueness.
7. Engineering decision identifier uniqueness.
8. Requirement and test traceability.
9. Lifecycle/API mapping consistency.
10. Illustrative JSON validity.
11. Obvious unresolved placeholder detection.
12. Contradictory approval-status detection.
13. P0 scope preservation.
14. Common secret-pattern screening.
15. Original research PDF checksum comparison.
16. Git index preservation.
17. Unrelated file preservation.
18. Prompt evidence fidelity.
19. Documentation-only change verification.
20. Final Git status inspection.

Report which checks were actually performed.

A secret-pattern screen is not proof that the repository contains
no sensitive information.

Do not execute application tests or benchmarks that do not yet
exist.

Do not report implementation-dependent checks as passed.

## 20. Final readiness verdict

Return exactly one primary readiness verdict:

READY_FOR_STAGE_2_FINALIZATION

or

CONDITIONALLY_READY_FOR_STAGE_2_FINALIZATION

or

BLOCKED_PENDING_HUMAN_DECISION

or

BLOCKED_PENDING_DOCUMENTATION_CORRECTION

Use READY only if:

- All 15 engineering approvals are consolidated.
- Approved refinements are consistently represented.
- No unresolved material design contradiction remains.
- P0 scope is preserved.
- Requirement traceability is complete.
- Documentation verification is satisfactory.
- Remaining technical verification is explicitly deferred to
  the appropriate implementation and release gates.

The unverified submission deadline must remain a visible delivery
risk. Determine whether it blocks finalization under the actual
repository requirements; do not conceal it.

Do not mark Stage 2 as finalized.

Do not mark Stage 3 as started.

Do not claim that implementation readiness guarantees calendar
feasibility.

## 21. Required final execution report

Return a structured report containing:

A. Executive summary and primary readiness verdict.

B. Initial repository state:
   - Branch.
   - HEAD.
   - Locally recorded remote reference.
   - Existing tracked modifications.
   - Existing untracked files.
   - Initial index state.

C. Engineering approval reconciliation:
   - ED-01 through ED-15.
   - Approved refinements.
   - Technical verification status.
   - Implementation and test mappings.

D. Cross-design findings:
   - Contradictions resolved.
   - Remaining contradictions.
   - Material decisions requiring human approval.

E. Scope and traceability:
   - Actual requirement counts.
   - Actual acceptance-check counts.
   - Actual user-story counts.
   - Actual backlog counts.
   - Actual test-specification counts.
   - Lifecycle/API coverage.
   - Missing or orphaned mappings.
   - P0 scope changes, expected to be none.

F. Delivery feasibility:
   - Historical estimate.
   - Updated 148-hour declared capacity.
   - Revised remaining effort by slice.
   - Documentation/finalization effort.
   - Capacity gap or contingency.
   - Assessment of the 135-hour optimization target.
   - Relative development-day schedule.
   - Conditional calendar feasibility.
   - Official deadline verification status.

G. Files created.

H. Files modified.

I. Verification results:
   - Each check.
   - Actual result.
   - Limitations.

J. Remaining technical verification and release gates.

K. Final repository state:
   - Git status.
   - Index state.
   - PDF checksum preservation.
   - Unrelated file preservation.
   - No implementation confirmation.
   - No commit or push confirmation.

L. Recommended next action.

Stop after producing the report.

Wait for human review before any Stage 2 finalization,
Git commit, Git push or Stage 3 implementation.
```
````

## Revised Official Codex Prompt 09 · Task 08

````text
```
# OFFICIAL CODEX PROMPT 09

Project: QueueNexus
Tagline: Less Waiting. Fairer Queues. Smarter Service.
Challenge: GeeksforGeeks × OpenAI Codex
Stage: 02 — Plan
Task: 08 — Stage 2 Finalization
Execution mode: Documentation finalization, Git commit and push
Human authorization: APPROVED
Owner-confirmed submission deadline: December 31, 2026

## 1. Objective

Finalize Stage 2 of QueueNexus, verify the complete planning
documentation, reconcile the confirmed submission deadline,
record final Codex execution evidence, create a meaningful
Git commit and publish the approved planning baseline to
the public GitHub repository.

Repository:
https://github.com/shailesh3007/queuenexus

Official Codex Prompt 08 returned:

READY_FOR_STAGE_2_FINALIZATION

The human owner has reviewed and accepted that execution report
and explicitly authorized Stage 2 documentation finalization,
Git commit and push.

The owner subsequently confirmed December 31, 2026 as the
challenge submission deadline.

This prompt incorporates that deadline update and supersedes
the previously issued version of Prompt 09.

Stage 3 implementation is NOT authorized.

## 2. Human-approved baseline

Preserve all approved decisions:

- D-01 through D-06.
- P-01 through P-09.
- C-01 and C-02.
- ED-01 through ED-15.
- All approved engineering refinements.
- All approved P0 requirements.
- All mandatory verification and release gates.

The accepted Prompt 08 delivery forecast was:

- Declared productive capacity: 148 hours.
- Declared availability: 37 effort days.
- Remaining effort: 150 hours.
- Implementation and release estimate: 148 hours.
- Remaining planning finalization allocation: two hours.
- Historical capacity shortfall: two hours.
- Optimization target: 135 hours.
- Historical target contingency: 13 hours.

The 135-hour target remains unvalidated.

The previous capacity calculation must now be reconciled
against the owner-confirmed December 31 submission deadline.

Do not reduce implementation estimates without evidence.

Do not silently reduce P0 scope to satisfy the deadline.

## 3. Authorized execution boundaries

You are authorized to:

- Inspect repository files and instructions.
- Inspect local Git history and working-tree state.
- Inspect the configured Git remote.
- Fetch remote Git references.
- Perform final documentation consistency checks.
- Reconcile the confirmed submission deadline.
- Update delivery feasibility and risk documentation.
- Update Stage 2 completion documentation.
- Record actual Codex execution evidence.
- Stage explicitly verified Stage 2 documentation files.
- Create the approved Stage 2 documentation commit.
- Push that commit to origin/main.
- Verify successful remote publication.

You are NOT authorized to:

- Begin Stage 3.
- Initialize a Spring Boot project.
- Create Java application source code.
- Create executable SQL migrations.
- Create database tables.
- Install application dependencies.
- Create Maven project configuration.
- Create Docker or deployment configuration.
- Create CI/CD workflows.
- Implement application tests.
- Execute application benchmarks.
- Modify the original research PDF.
- Delete unrelated files.
- Modify IDE configuration.
- Include secrets or employer-confidential material.
- Change approved product scope.
- Rewrite Git history.
- Force push.
- Automatically merge or rebase unexpected remote changes.
- Reset or discard existing user work.
- Assume additional owner availability without confirmation.

Stop and report any material blocker rather than bypassing it.

## 4. Initial repository verification

Before modifying files:

1. Read AGENTS.md and applicable repository instructions.
2. Confirm the repository root.
3. Confirm the current branch.
4. Inspect Git status, including untracked files.
5. Inspect staged and unstaged changes.
6. Record the full HEAD commit.
7. Inspect recent Git history.
8. Inspect the configured origin remote.
9. Confirm origin corresponds to the approved QueueNexus
   GitHub repository.
10. Record the current index state.
11. Identify unrelated files, including .idea/.
12. Record the original research PDF checksum.

The previous reported repository state was:

Branch:
main

HEAD:
1e43dae5412dcf9b7c92dda29c639d78c9da71c4

Tracked modified Markdown files:
11

Untracked Markdown files:
28

Expected pending Stage 2 documentation files:
39

Expected index:
No staged changes.

Expected unrelated files:
Existing .idea/ files.

These are historical reported values, not assumptions that
override the actual repository state.

If the current repository contains unexpected changes, determine
whether they are authorized Stage 2 documentation changes.

If their ownership or purpose is unclear, stop and report them.

Do not overwrite or stage unrelated work.

## 5. Remote repository verification

Verify the configured origin before any push.

Fetch the applicable remote references using a non-destructive
Git operation.

Inspect:

- Local HEAD.
- Remote main reference.
- Local/remote ancestry.
- Ahead and behind counts.
- Unexpected remote commits.

The previous locally recorded origin/main reference matched
the Stage 1 commit, but remote synchronization had not been
verified.

Do not assume that the remote is unchanged.

If origin/main has unexpected commits or local history has
diverged:

- Stop publication.
- Preserve the working tree and index.
- Report the exact discrepancy.
- Request human authorization for reconciliation.

Do not automatically merge, rebase, reset or force push.

Do not expose remote authentication credentials in evidence
or the execution report.

## 6. Inspect the final planning baseline

Read the actual current documentation.

Required primary sources:

README.md
AGENTS.md

docs/planning/FINAL_DESIGN_VERIFICATION.md
docs/planning/APPROVED_ARCHITECTURE_DECISIONS.md
docs/planning/APPROVED_REMAINING_DECISIONS.md
docs/planning/APPROVED_CONFLICT_RESOLUTIONS.md
docs/planning/REQUIREMENTS_RECONCILIATION.md
docs/planning/IMPLEMENTATION_BACKLOG.md
docs/planning/DELIVERY_BASELINE.md
docs/planning/DESIGN_READINESS_REVIEW.md
docs/planning/MVP_FEASIBILITY_REVIEW.md
docs/planning/REPLAY_CONTRACT.md
docs/planning/REMAINING_DECISIONS.md

docs/design/README.md
docs/design/ENGINEERING_DECISIONS.md
docs/design/ARCHITECTURE.md
docs/design/DATABASE_DESIGN.md
docs/design/LIFECYCLE_SPECIFICATION.md
docs/design/SCHEDULING_ENGINE.md
docs/design/TRANSACTION_PROTOCOL.md
docs/design/API_CONTRACT.md
docs/design/SECURITY_DESIGN.md
docs/design/OPERATIONS_AND_RECOVERY.md
docs/design/FRONTEND_WORKFLOWS.md
docs/design/REPLAY_DESIGN.md
docs/design/TEST_STRATEGY.md

docs/PRODUCT_VISION.md
docs/PROBLEM_STATEMENT.md
docs/REQUIREMENTS.md
docs/USER_STORIES.md
docs/MVP_SCOPE.md
docs/ACCEPTANCE_CRITERIA.md
docs/OPEN_QUESTIONS.md
docs/RISK_REGISTER.md

evidence/README.md
evidence/02-plan/CODEX_PROMPTS.md
evidence/02-plan/CODEX_USAGE.md
evidence/02-plan/DECISION_LOG.md
evidence/02-plan/STAGE_SUMMARY.md

Inspect additional relevant files discovered during review.

Confirm that Prompt 08's readiness verdict remains supported
by the current documentation.

Do not reopen approved engineering decisions without evidence
of a material contradiction.

Do not create unnecessary new planning documents.

## 7. Final Stage 2 acceptance checklist

Verify:

- Product vision and problem statement are documented.
- Research limitations are accurately represented.
- All approved P0 requirements are preserved.
- All six architecture decisions are approved.
- All nine remaining planning decisions are approved.
- Both conflict resolutions are approved.
- All 15 engineering decisions are human-approved.
- Detailed architecture is documented.
- Database design is documented.
- Lifecycle transitions are documented.
- Scheduling behavior is documented.
- Transaction and concurrency protocols are documented.
- API contracts are documented.
- Security design is documented.
- Operational recovery is documented.
- Frontend workflows are documented.
- Replay methodology is documented.
- Test strategy is documented.
- Implementation backlog is documented.
- Delivery risks are documented.
- Requirement traceability is complete.
- Stage 3 entry conditions are documented.
- No material unresolved design contradiction remains.

Do not interpret documentation completeness as runtime
technical verification.

## 8. Requirement traceability verification

The previous execution report identified:

- 40 P0 requirement and business-rule IDs.
- 27 acceptance checks.
- 16 user stories.
- 22 implementation backlog tasks.
- 22 proposed test specifications.
- 38 lifecycle command names.
- 15 approved engineering decisions.

Verify these counts against the actual repository.

Verify:

- Identifier uniqueness.
- Requirement-to-design mapping.
- Requirement-to-backlog mapping.
- Requirement-to-test mapping.
- Acceptance-to-test mapping.
- Lifecycle-to-transaction mapping.
- Applicable API and authorization mapping.
- Engineering-decision verification mapping.
- Release-gate coverage.

Do not introduce new identifiers merely to preserve reported
counts.

If a discrepancy is found, explain it.

Stop finalization if a material traceability gap remains.

## 9. Preserve the approved technical verification gates

The following remain pending implementation verification:

- Java and Spring dependency compatibility.
- Maven Wrapper execution.
- MySQL binary UUID round-trips.
- Generated-column uniqueness constraints.
- Shared JPA/JDBC transaction participation.
- Real MySQL concurrency behavior.
- READ COMMITTED suitability.
- Transaction rollback and retry behavior.
- Deterministic scheduling correctness.
- Fairness and recovery accounting.
- Credential encryption and nonce nonreuse.
- Credential revocation and redelivery.
- Staff authorization revocation races.
- Session security and expiry.
- Audit rollback and retention cleanup.
- API contract behavior.
- Restart and outage recovery.
- Replay reproducibility.
- Actual comparative benchmark results.
- CI execution.
- Secure deployment.
- Backup restoration.

Do not mark any of these as passed merely because the
corresponding design exists.

Preserve conditional engineering decisions and their
implementation verification requirements.

## 10. Delivery baseline finalization

Preserve the historical estimate sequence:

Original provisional productive capacity:
55.2 hours.

Updated owner-declared productive capacity:
148 hours across 37 effort days.

Historical detailed effort estimate:
154 hours.

Completed human engineering review allocation:
Six hours.

Prompt 08 remaining forecast:
150 hours, including two hours for planning finalization.

Implementation and release subtotal:
148 hours.

The two-hour finalization allocation is an estimate, not
measured execution duration.

After documentation finalization, distinguish completed
planning work from the remaining implementation forecast.

Do not claim that actual elapsed effort equals the estimate.

Retain the following implementation estimates:

S00 — Engineering foundation:
12 hours.

S01 — First complete booking-to-service journey:
30 hours.

S02 — Scheduling, fairness and compatibility:
22 hours.

S03 — Booking modes, missed turns and late recovery:
26 hours.

S04 — Disruptions, corrections and operational recovery:
25 hours.

S05 — Shared-engine replay and comparative evaluation:
14 hours.

S06 — Integrated release and verification:
19 hours.

Total implementation and release forecast:
148 hours.

Retain the S01 re-estimation checkpoint.

Do not silently remove P0 requirements, tests or release gates
to improve feasibility.

## 11. Confirmed submission deadline and calendar reconciliation

The human owner has explicitly confirmed:

Submission deadline:
December 31, 2026.

Record this as an owner-confirmed deadline.

The exact submission cutoff time and timezone have not been
independently verified.

Do not continue describing the submission date as unverified
in current planning documents.

Preserve previous deadline uncertainty as historical evidence.

The challenge submission form supplied by the owner requires:

- A public GitHub repository containing source code,
  commit history, AGENTS.md and tests.
- A Codex evidence pack documenting the challenge stages,
  capabilities and models used.
- A live project URL or runnable release with clear setup
  instructions.

Preserve the eight challenge stages:

1. Understand.
2. Plan.
3. Build.
4. Test.
5. Review.
6. Document.
7. Ship.
8. Automate.

Do not invent additional official challenge requirements.

### Historical calendar assumption

The previous availability assumption was:

- 25 working days.
- 12 weekend days.
- 37 total effort days.
- Five gross hours per day.
- 80% productive efficiency.
- 185 gross hours.
- 148 productive hours.

A 37-day period beginning December 4 extends through
January 9, 2027.

That assumption exceeds the confirmed submission calendar.

It must no longer be presented as the available calendar
capacity before submission.

### Revised illustrative calendar capacity

December 4 through December 31, 2026 inclusive contains:

- 28 calendar days.
- 20 weekdays.
- Eight weekend days.

Using the previously declared five gross hours per day and
80% productive efficiency:

Gross capacity:
28 × 5 = 140 hours.

Productive capacity:
140 × 0.80 = 112 hours.

Prompt 08 remaining forecast:
150 hours.

Illustrative shortfall before planning finalization:
150 − 112 = 38 hours.

Implementation and release forecast:
148 hours.

Comparison against the same full-window capacity:
148 − 112 = 36 hours.

The 36-hour comparison is not an assertion of actual remaining
capacity after finalization, because some of the calendar and
effort may already have been consumed.

Optimization target:
135 hours.

Shortfall against the same illustrative 112-hour capacity:
23 hours.

Do not claim that the 135-hour target fits the confirmed
submission calendar at the previously declared daily effort.

### Daily effort scenarios

At 80% productive efficiency, using the illustrative full
28-day window:

Five gross hours/day:
112 productive hours.

Six gross hours/day:
134.4 productive hours.

Seven gross hours/day:
156.8 productive hours.

Seven and a half gross hours/day:
168 productive hours.

Eight gross hours/day:
179.2 productive hours.

These are sensitivity scenarios only.

The owner has NOT yet approved increased daily working hours.

Do not replace the declared availability with a seven-hour
or eight-hour daily commitment.

Do not assume every remaining calendar day is available.

Do not count elapsed time as future capacity.

If the actual execution date is reliably available, report
the remaining calendar window separately.

Do not infer actual available hours solely from the date.

### Submission target

Proposed internal submission target:
December 30, 2026.

Final owner-confirmed deadline:
December 31, 2026.

December 30 is a proposed internal target, not an official
challenge requirement or an approved commitment.

Reserve December 31 as a potential emergency buffer only if
the owner approves the revised schedule and sufficient time
is available.

Do not claim guaranteed completion by either date.

### Required risk treatment

Update the delivery risk register to reflect:

- Confirmed submission deadline.
- Insufficient capacity under the previously declared effort.
- Unconfirmed increased daily availability.
- Unvalidated optimization target.
- Lack of demonstrated implementation productivity.
- Limited contingency.
- Pending release and deployment verification.
- Pending exact submission cutoff time verification.

Preserve the distinction between:

- Documentation readiness.
- Implementation readiness.
- Delivery feasibility.
- Release readiness.
- Submission readiness.

The delivery shortfall does not invalidate the completed
engineering design or block Stage 2 documentation finalization.

However, it must be prominently carried into Stage 3 planning.

Do not remove P0 requirements without explicit human approval.

Preserve separation from employer code, confidential information
and proprietary data.

Do not assume employer permission for office-time work.

## 12. Preserve implementation strategy

Retain the approved vertical slices:

S00 — Engineering foundation.
S01 — First complete booking-to-service journey.
S02 — Scheduling, fairness and compatibility.
S03 — Booking modes, missed turns and late recovery.
S04 — Disruptions, corrections, restart and operational recovery.
S05 — Shared-engine replay and comparative evaluation.
S06 — Integrated release and verification.

Preserve the eight challenge stages separately from the
implementation slices.

Security, concurrency, idempotency, audit and relevant tests
must be implemented within each applicable vertical slice.

Do not defer all correctness work until the official Test stage.

Preserve the following delivery optimization principles:

- Small, reviewable Codex tasks.
- Shared application services.
- Minimal functional frontend.
- Incremental replay-engine development.
- Reusable deterministic test fixtures.
- Avoidance of unnecessary abstractions.
- Avoidance of optional tooling.
- Incremental documentation and evidence recording.
- Meaningful Git commits.
- Continuous verification.

Do not assume a fixed Codex productivity multiplier.

Do not book speculative time savings into the forecast.

Re-estimate after S01 using actual implementation effort,
defects, verification results and remaining backlog.

The owner must separately approve the revised accelerated
calendar and actual remaining availability.

## 13. Final documentation updates

Update only documents requiring finalization.

At minimum, inspect and update where appropriate:

README.md
AGENTS.md
docs/planning/FINAL_DESIGN_VERIFICATION.md
docs/planning/DESIGN_READINESS_REVIEW.md
docs/planning/DELIVERY_BASELINE.md
docs/planning/MVP_FEASIBILITY_REVIEW.md
docs/planning/IMPLEMENTATION_BACKLOG.md
docs/OPEN_QUESTIONS.md
docs/RISK_REGISTER.md
evidence/README.md
evidence/02-plan/CODEX_PROMPTS.md
evidence/02-plan/CODEX_USAGE.md
evidence/02-plan/DECISION_LOG.md
evidence/02-plan/STAGE_SUMMARY.md

Document:

- Human acceptance of Prompt 08.
- Human authorization of Prompt 09.
- Owner-confirmed December 31 submission deadline.
- Revised calendar feasibility.
- Historical and current effort estimates.
- Outstanding availability confirmation.
- Completed Stage 2 planning deliverables.
- All approved decisions.
- Final documentation verification.
- Remaining implementation-dependent verification.
- Outstanding delivery and submission risks.
- Stage 3 entry conditions.
- Explicit prohibition on beginning Stage 3 without
  separate human approval.

Avoid claiming successful publication before it occurs.

The committed documentation may record that Stage 2 planning
deliverables are complete and publication is authorized.

Record the actual publication result in the final execution
report after verifying the remote.

Do not create a self-referential commit-hash requirement
inside the commit being created.

Do not create an unnecessary follow-up commit merely to
embed the hash of the Stage 2 commit in its own evidence.

## 14. Stage 2 completion summary

Ensure STAGE_SUMMARY.md contains:

- Stage objective.
- Completed planning tasks.
- Official Codex prompts used.
- Human decision process.
- Approved architecture.
- Approved product and engineering decisions.
- Documentation deliverables.
- Requirement traceability.
- Design verification outcome.
- Delivery baseline.
- Confirmed submission deadline.
- Calendar feasibility and known risks.
- Technical verification deferred to implementation.
- Stage 3 entry conditions.
- Evidence references.

Preserve the distinction between:

DESIGN APPROVED

and

IMPLEMENTATION VERIFIED

Stage 2 approval does not establish that QueueNexus is
already implemented, deployed or production-ready.

## 15. Record actual Codex evidence

Append this revised Official Codex Prompt 09 verbatim to:

evidence/02-plan/CODEX_PROMPTS.md

This is the actual execution version of Prompt 09.

Do not record the earlier unexecuted version as a completed
Codex execution.

Update CODEX_USAGE.md with:

- Prompt number.
- Stage and task.
- Actual execution date if reliably available.
- Actual model only if observable.
- Actual capabilities used.
- Files inspected.
- Documentation modifications.
- Verification checks actually performed.
- Human authorization.
- Deadline reconciliation.
- Execution limitations.
- Intended Git publication operation.

Update DECISION_LOG.md with:

- Acceptance of Prompt 08.
- Authorization to finalize Stage 2.
- Authorization to commit and push.
- Preservation of P0 scope.
- Acceptance of the provisional delivery forecast.
- Retention of the unvalidated optimization target.
- Owner confirmation of December 31 submission deadline.
- Supersession of the earlier 37-day calendar assumption.
- Outstanding confirmation of revised daily availability.
- Separate Stage 3 authorization requirement.

Do not fabricate:

- Model names.
- Token counts.
- Execution duration.
- Productivity improvements.
- Tool usage.
- Successful tests.
- Benchmark results.
- Git publication results.
- Independent deadline verification.

Record post-commit and post-push facts in the final report.

## 16. Final documentation verification

Before staging, perform applicable checks:

1. Git diff --check.
2. Relative Markdown link validation.
3. Requirement identifier uniqueness.
4. Acceptance criterion identifier uniqueness.
5. Backlog task identifier uniqueness.
6. Test specification identifier uniqueness.
7. Engineering decision identifier uniqueness.
8. Requirement traceability completeness.
9. Lifecycle/API mapping consistency.
10. Illustrative JSON validity.
11. Obvious unresolved placeholder screening.
12. Contradictory approval-status screening.
13. P0 scope preservation.
14. Prompt evidence fidelity.
15. Common secret-pattern screening.
16. Research PDF checksum comparison.
17. Unrelated file preservation.
18. Documentation-only change verification.
19. Stage 3 implementation absence.
20. Final readiness verification.
21. Confirmed deadline consistency across current documents.
22. Delivery capacity arithmetic verification.
23. Separation of historical and current capacity assumptions.
24. Preservation of unconfirmed availability status.

Inspect untracked Markdown files as well as tracked changes.

Git diff --check alone does not validate untracked files.

Do not claim Mermaid diagrams were rendered unless actually
rendered and inspected.

Secret-pattern screening is not a complete security audit.

Report actual results and limitations.

If a material check fails, do not proceed to commit until
the issue is safely resolved within the authorized scope.

## 17. Explicit staging

Construct an explicit allowlist of intended Stage 2
documentation files based on actual repository inspection.

Stage only verified authorized files.

Do not use indiscriminate staging commands such as:

git add .
git add -A
git commit -a

Exclude:

- .idea/
- IDE metadata.
- Local environment files.
- Credentials.
- Private keys.
- Logs.
- Temporary files.
- Generated application artifacts.
- Unrelated user changes.
- The unchanged original research PDF.

Before committing, inspect:

git status --short
git diff --cached --name-status
git diff --cached --stat
git diff --cached --check

Review the staged content.

Confirm:

- All intended Stage 2 files are staged.
- No unrelated files are staged.
- No application implementation is staged.
- No secret material is detected.
- No unauthorized deletion is staged.
- The original research PDF is unchanged.

If unexpected staged content is present, stop and report it.

Do not discard user changes.

## 18. Create the Stage 2 commit

After successful verification, create one meaningful
documentation commit using:

docs: complete stage 2 architecture and implementation planning

Do not amend existing commits.

Do not rewrite history.

After committing, inspect:

- Full commit hash.
- Commit message.
- Parent commit.
- Committed file list.
- Commit statistics.
- Working-tree state.
- Remaining unrelated untracked files.

Confirm the commit contains only authorized Stage 2
documentation changes.

Do not claim the commit exists until Git confirms success.

## 19. Publish the approved commit

Recheck remote ancestry before pushing.

If the remote has changed unexpectedly since the earlier
verification, stop and report the discrepancy.

If the verified history permits a normal fast-forward push,
publish the Stage 2 commit using:

git push origin main

Do not use force-push options.

If authentication, network connectivity, branch protection
or remote divergence prevents publication:

- Preserve the local commit.
- Report the exact sanitized failure.
- Do not create duplicate commits.
- Do not bypass branch protection.
- Do not attempt destructive reconciliation.
- Request human assistance where necessary.

## 20. Verify remote publication

After a successful push, verify the actual remote main
reference using an appropriate remote Git query.

Compare:

- Local HEAD commit.
- Actual remote main commit.

A locally cached origin/main reference alone is insufficient
to establish successful publication.

If both hashes match, record verified publication.

If the push succeeds but remote verification cannot be
completed, report publication as unverified.

Inspect final Git status and index state.

The expected final state is:

- Stage 2 documentation committed.
- Stage 2 commit published and remotely verified.
- No pending authorized Stage 2 documentation changes.
- No staged changes.
- Existing unrelated .idea/ files preserved.
- Research PDF unchanged.
- No Stage 3 implementation.

Do not describe the entire working tree as clean if unrelated
untracked files remain.

## 21. Stage 2 finalization verdict

Return exactly one primary verdict:

STAGE_2_FINALIZED_AND_PUBLISHED

or

STAGE_2_COMMITTED_PUBLICATION_PENDING

or

STAGE_2_PUBLICATION_UNVERIFIED

or

STAGE_2_FINALIZATION_BLOCKED

Use STAGE_2_FINALIZED_AND_PUBLISHED only when:

- All applicable final documentation checks pass.
- All approved decisions are preserved.
- P0 scope is preserved.
- Confirmed deadline is reconciled.
- Delivery risks remain accurately documented.
- Required evidence is recorded.
- The authorized documentation commit exists.
- The remote main reference is verified to match the
  committed local HEAD.
- No unauthorized files were committed.
- Stage 3 has not started.

If a local commit exists but push fails, use:

STAGE_2_COMMITTED_PUBLICATION_PENDING

If push reports success but independent remote verification
cannot be completed, use:

STAGE_2_PUBLICATION_UNVERIFIED

If finalization cannot safely proceed, use:

STAGE_2_FINALIZATION_BLOCKED

Insufficient delivery capacity must remain a visible risk,
but it is not by itself a documentation finalization blocker.

## 22. Required final execution report

Return a structured report containing:

A. Executive summary
   - Primary finalization verdict.
   - Stage 2 completion status.
   - Stage 3 status.

B. Initial repository state
   - Repository.
   - Branch.
   - HEAD.
   - Index state.
   - Tracked modifications.
   - Untracked files.
   - Remote verification findings.

C. Final documentation reconciliation
   - Files updated.
   - Stage 2 completion changes.
   - Approved decision preservation.
   - Scope preservation.
   - Deadline reconciliation.

D. Traceability summary
   - Actual requirement count.
   - Actual acceptance-check count.
   - Actual user-story count.
   - Actual backlog count.
   - Actual test-specification count.
   - Actual lifecycle-command count.
   - Actual engineering-decision count.
   - Missing or orphaned mappings.

E. Verification results
   - Each applicable check.
   - Actual result.
   - Limitations.
   - Any unresolved issue.

F. Delivery baseline
   - Historical Prompt 08 forecast.
   - Remaining implementation forecast.
   - Owner-confirmed December 31 deadline.
   - Historical 148-hour declared capacity.
   - Revised illustrative 112-hour calendar capacity.
   - Capacity shortfall.
   - Daily effort sensitivity scenarios.
   - Actual remaining capacity uncertainty.
   - Optimization target.
   - Outstanding availability confirmation.
   - Outstanding delivery risks.

G. Evidence
   - Revised Prompt 09 recording.
   - Actual capabilities used.
   - Human approval recording.
   - Evidence files updated.

H. Git commit
   - Full commit hash.
   - Commit message.
   - Parent commit.
   - Files committed.
   - Commit statistics.

I. Remote publication
   - Push result.
   - Actual remote main hash.
   - Local HEAD comparison.
   - Verified publication status.
   - Commit URL if verified.

J. Final repository state
   - Git status.
   - Index state.
   - Unrelated file preservation.
   - Research PDF checksum preservation.
   - No unauthorized application implementation.

K. Remaining technical verification
   - Implementation-dependent checks.
   - Release gates.
   - Open operational and delivery risks.

L. Recommended next action
   - Wait for human review.
   - Confirm actual remaining daily availability.
   - Reconcile the accelerated implementation calendar.
   - Request separate Stage 3 authorization.

Stop after producing the report.

Do not begin Stage 3.
Do not initialize the application.
Do not create application source code.
Do not execute any implementation prompt automatically.
```
````
