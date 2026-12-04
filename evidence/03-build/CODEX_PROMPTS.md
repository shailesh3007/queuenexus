# Stage 3 Codex prompts

Verbatim user prompt bodies; IDE-added context is omitted.

## Official Codex Prompt 10 · S00 engineering foundation

````text
```
# OFFICIAL CODEX PROMPT 10

Project: QueueNexus
Tagline: Less Waiting. Fairer Queues. Smarter Service.
Challenge: GeeksforGeeks × OpenAI Codex
Stage: 03 — Build
Implementation slice: S00 — Engineering Foundation
Execution mode: Controlled application implementation
Human authorization: APPROVED

Repository:
https://github.com/shailesh3007/queuenexus

Submission deadline:
December 31, 2026.

## 1. Objective

Implement and verify the S00 engineering foundation for
QueueNexus using the approved Stage 2 planning baseline.

Establish a runnable, secure, maintainable and testable
Spring Boot modular monolith.

Do not implement the complete QueueNexus product.

Do not begin S01 booking-to-service functionality.

The objective is a verified foundation upon which subsequent
vertical slices can be implemented without unnecessary
architectural rework.

## 2. Human authorization and delivery baseline

The owner has accepted the Stage 2 planning deliverables
and published the Stage 2 documentation commit.

Expected Stage 2 commit:

36e47012f96f8db756f7e0272a409caeb63a2b25

Commit message:

docs: complete stage 2 architecture and implementation planning

The owner has explicitly authorized Stage 3 implementation
and approved the accelerated delivery calendar.

Approved remaining availability:

- 20 weekdays at seven gross hours per day.
- Eight weekend days at six gross hours per day.
- Total gross availability: 188 hours.
- Assumed productive efficiency: 80%.
- Declared productive capacity: 150.4 hours.
- Implementation and release forecast: 148 hours.
- Baseline contingency: 2.4 hours.
- Unvalidated optimization target: 135 hours.
- Potential contingency at optimization target: 15.4 hours.

The approved implementation forecast is:

S00: 12 hours.
S01: 30 hours.
S02: 22 hours.
S03: 26 hours.
S04: 25 hours.
S05: 14 hours.
S06: 19 hours.

Total: 148 hours.

S00 completion target: December 6, 2026.

The official submission date is December 31, 2026.

December 30 remains an aspirational early submission target,
not a guaranteed commitment.

The exact submission cutoff time and timezone remain
unverified.

The declared capacity assumes all approved remaining effort
is usable. Do not count elapsed or unavailable time as future
capacity.

Do not assume employer permission for office-time work.

Do not fabricate measured effort or Codex productivity gains.

Retain the mandatory re-estimation checkpoint after S01.

## 3. Approved product and engineering baseline

Preserve:

- D-01 through D-06.
- P-01 through P-09.
- C-01 and C-02.
- ED-01 through ED-15.
- All approved engineering refinements.
- All 40 P0 requirement and business-rule identifiers.
- All mandatory acceptance and release verification gates.

The existing repository documentation is the authoritative
source for approved requirements and design.

Do not silently change approved architecture or business
behavior.

If implementation reveals a material contradiction, stop
the affected work and report the decision required.

Minor implementation choices within approved boundaries
may be made, but document their rationale.

## 4. Authorized execution boundaries

You are authorized to:

- Inspect repository instructions and design documents.
- Inspect local and remote Git state.
- Inspect the local development environment.
- Create a dedicated S00 feature branch.
- Initialize the Java 21 Spring Boot Maven project.
- Download required project dependencies.
- Create the Maven Wrapper.
- Create foundational application source code.
- Create S00 database migrations.
- Create foundational persistence and security components.
- Create minimal frontend foundation.
- Create Docker and Docker Compose configuration.
- Create application configuration profiles.
- Create foundational tests.
- Execute builds and applicable tests.
- Start project-specific local containers.
- Create GitHub Actions CI configuration.
- Update implementation documentation.
- Record actual Codex evidence.
- Perform implementation review and verification.

You are NOT authorized to:

- Implement S01 or later business functionality.
- Implement complete reservation or ticket lifecycle.
- Implement production scheduling or fairness behavior.
- Implement missed-turn or late-arrival recovery.
- Implement the comparative replay runner.
- Implement payment processing.
- Introduce real patient or employer data.
- Introduce Redis, Kafka or Kubernetes.
- Split the application into microservices.
- Introduce React or Angular.
- Deploy to a public production environment.
- Purchase infrastructure or paid services.
- Modify unrelated system configuration.
- Delete existing database volumes.
- Modify the original research PDF.
- Overwrite unrelated user work.
- Stage or commit unrelated files.
- Force push or rewrite Git history.
- Automatically merge the feature branch into main.

Git staging, commit and push for S00 require separate human
approval after the implementation report has been reviewed.

Do not begin the next implementation slice automatically.

## 5. Initial repository verification

Before making changes:

1. Read AGENTS.md and applicable nested instructions.
2. Confirm the repository root.
3. Inspect the current branch.
4. Record the full HEAD commit.
5. Inspect recent Git history.
6. Inspect staged and unstaged changes.
7. Inspect untracked files.
8. Inspect the configured origin remote.
9. Confirm origin matches the approved repository.
10. Verify the actual remote main reference where possible.
11. Record the research PDF checksum.
12. Identify unrelated IDE files and existing user work.

The expected starting baseline is:

Branch:
main

HEAD:
36e47012f96f8db756f7e0272a409caeb63a2b25

Expected index:
Empty.

Expected unrelated files:
Existing .idea/ files.

The actual repository state takes precedence over historical
reported values.

If the local branch contains unexpected commits or unrelated
modifications, do not discard them.

If remote verification is unavailable, report the limitation.

Do not claim remote synchronization without evidence.

If a material repository conflict prevents safe implementation,
stop and request human guidance.

## 6. Read the approved engineering design

Inspect the actual contents of:

README.md
AGENTS.md

docs/REQUIREMENTS.md
docs/MVP_SCOPE.md
docs/ACCEPTANCE_CRITERIA.md
docs/OPEN_QUESTIONS.md
docs/RISK_REGISTER.md

docs/planning/APPROVED_ARCHITECTURE_DECISIONS.md
docs/planning/APPROVED_REMAINING_DECISIONS.md
docs/planning/APPROVED_CONFLICT_RESOLUTIONS.md
docs/planning/IMPLEMENTATION_BACKLOG.md
docs/planning/DELIVERY_BASELINE.md
docs/planning/FINAL_DESIGN_VERIFICATION.md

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
evidence/02-plan/STAGE_SUMMARY.md
evidence/02-plan/DECISION_LOG.md

Read additional relevant repository files where necessary.

Identify the exact approved backlog tasks assigned to S00.

Identify the requirement IDs, engineering decisions and
test specifications applicable to S00.

Do not invent backlog identifiers.

Create an implementation checklist based on the actual
approved backlog.

Distinguish:

- S00 mandatory work.
- S00 foundational verification.
- Conditional engineering verification.
- S01 and later work.
- Optional tooling.

Do not reopen completed product discovery or expand the
planning documentation unnecessarily.

## 7. Inspect the development environment

Inspect and report actual versions or availability of:

- Operating system.
- Java runtime.
- Java compiler.
- Maven, if installed.
- Git.
- Docker.
- Docker Compose.
- Available container runtime.
- Existing MySQL service, if relevant.
- Required local ports.
- Available disk space where relevant.

Use non-destructive inspection commands.

Do not expose environment variables containing secrets.

Do not install operating-system packages, modify Docker
permissions, use sudo, or change system-wide configuration
without separate human approval.

Downloading normal Maven dependencies and required project
container images is authorized.

If Java 21, Docker or another required capability is missing,
report the exact blocker and provide safe setup instructions.

Continue independent S00 work where possible.

Do not replace required real MySQL verification with H2.

## 8. Create the implementation branch

After confirming the approved baseline, create a dedicated
feature branch.

Preferred branch name:

feature/s00-engineering-foundation

If the branch already exists, inspect its state before using
it.

Do not overwrite an existing branch.

Do not reset or discard existing work.

Do not implement directly on main unless the approved
repository instructions explicitly require that workflow
and the owner authorizes the deviation.

Record the actual branch name and starting commit.

## 9. Reconcile the approved delivery calendar

Update the existing delivery baseline and applicable
implementation tracking documents with the owner-approved
150.4-hour productive capacity.

Preserve historical estimates and previous capacity scenarios.

Record:

- 188 gross hours.
- 150.4 productive hours.
- 148-hour implementation forecast.
- 2.4-hour baseline contingency.
- 135-hour unvalidated optimization target.
- December 31 submission deadline.
- S01 re-estimation checkpoint.
- Actual remaining capacity uncertainty.

Use the approved milestone targets:

S00: December 6.
S01: December 12.
S02: December 16.
S03: December 21.
S04: December 25.
S05: December 28.
S06: December 31.

These are target dates, not guarantees.

Record Stage 3 as authorized and in progress.

Do not mark any implementation slice complete before its
applicable verification gates pass.

## 10. Initialize the Spring Boot project

Create a single Maven project in the approved repository
structure.

Use:

- Java 21.
- A supported Spring Boot release compatible with Java 21.
- Maven Wrapper.
- Spring Boot dependency management.
- Standard Maven source and test directories.
- UTF-8 source encoding.

Use the group ID, artifact ID and base package defined in
the approved repository design, if present.

If they are not defined, select a consistent project-specific
namespace and record the decision.

Do not introduce multiple Maven modules unless the approved
design explicitly requires them.

Do not introduce a separate frontend build system.

Select exact framework and dependency versions using
available official compatibility information.

Prefer stable, supported releases.

Do not use milestone, snapshot or release-candidate
dependencies without explicit approval.

Do not claim compatibility or absence of vulnerabilities
without verification.

Record the actual selected versions and rationale.

## 11. Dependency foundation

Include only dependencies required for the approved S00
foundation.

Expected capabilities:

- Spring MVC and embedded web server.
- Spring Data JPA.
- Spring JDBC.
- Bean Validation.
- Spring Security.
- Thymeleaf.
- MySQL Connector/J.
- Flyway with MySQL support where required.
- Spring Boot Actuator.
- Micrometer through the approved observability foundation.
- JUnit 5.
- Mockito.
- AssertJ.
- Spring Boot Test.
- Spring Security Test.
- Testcontainers with real MySQL support.
- JaCoCo coverage reporting.

Use the Spring Boot managed dependency versions wherever
appropriate.

Inspect dependency resolution.

Avoid unnecessary duplicate dependencies.

Do not introduce Redis, Kafka, RabbitMQ, JWT libraries,
Eureka, API Gateway, Spring Cloud or Kubernetes dependencies.

Do not introduce optional architecture tooling merely
because it is available.

Do not use Lombok @Data on persistence entities.

Do not introduce MapStruct or other optional libraries
without a concrete S00 requirement.

If OpenAPI tooling is required by the approved S00 backlog,
select a compatible version and restrict its exposure.

Otherwise defer endpoint-specific API documentation until
the relevant application endpoints are implemented.

## 12. Modular monolith structure

Implement the approved package boundaries from ARCHITECTURE.md
and ENGINEERING_DECISIONS.md.

Preserve ED-01:

- One deployable application.
- One Maven project.
- Explicit application orchestration.
- Clear domain responsibilities.
- No unnecessary service fragmentation.

Preserve dependency direction.

Keep the future deterministic scheduling engine independent
of Spring, HTTP, JPA and database infrastructure.

Create only packages and classes with an actual foundational
responsibility.

Do not create dozens of empty placeholder classes.

Do not create fake repositories, fake business services or
unimplemented production endpoints to simulate progress.

Avoid premature abstractions.

Document how later slices will extend the foundation.

## 13. Application configuration

Use application.properties and appropriate profile-specific
properties in accordance with the approved design.

Support the approved local, test, demo and production
configuration approach.

Create only configuration needed for S00.

Requirements:

- Externalized database configuration.
- Environment-provided secrets.
- No committed real passwords or cryptographic keys.
- Explicit production-safe defaults.
- JPA open-in-view disabled.
- Flyway as the schema migration authority.
- Hibernate schema validation.
- No Hibernate automatic schema creation or updates.
- Configurable server port.
- UTC persistence conventions.
- Configurable establishment timezone.
- Sanitized logging.
- No SQL parameter logging containing sensitive data.
- No raw credentials in logs.

Do not silently activate a demo security configuration
in production.

Fail clearly when mandatory production configuration
is missing.

Provide an example environment configuration containing
only variable names and non-sensitive placeholders.

Ensure actual local environment files are ignored by Git.

## 14. MySQL and Flyway foundation

Use MySQL InnoDB as the authoritative persistence system.

Implement only the initial schema required by the approved
S00 backlog.

Inspect DATABASE_DESIGN.md before writing migrations.

Preserve:

- Approved binary UUID representation.
- Explicit numeric ordering keys where applicable.
- UTC timestamp conventions.
- Foreign-key integrity.
- Required unique constraints.
- Explicit nullability.
- Approved transaction ownership boundaries.

Create versioned Flyway migrations for foundational schema.

Use the naming convention required by the repository design.

If no convention exists, use standard Flyway versioned
migration naming and document it.

Do not create the complete booking, scheduling, assignment,
recovery and audit schema unless the approved S00 backlog
explicitly requires those tables.

Do not prematurely implement later-slice business invariants.

Do not use H2 as a substitute for MySQL persistence tests.

Do not use Flyway clean against existing databases.

Do not delete or reset an existing database or Docker volume.

Ensure migrations work against a fresh project-specific
MySQL database.

Verify restart behavior does not reapply already completed
versioned migrations.

Record the exact MySQL version or container image used.

## 15. Persistence and transaction foundation

Preserve ED-02, ED-06, ED-07 and ED-08.

Use JPA and JdbcTemplate with the approved ownership rules.

Use a shared datasource and compatible transaction manager.

Do not create independent transaction managers that silently
split a required atomic operation.

Do not write the same aggregate through JPA and JDBC without
the approved ownership and synchronization rules.

Implement foundational UUID conversion consistently.

Where applicable to S00, verify:

- Binary UUID write/read round-trips.
- JPA and JDBC access to the same database.
- Participation in a shared transaction.
- Rollback of both JPA and JDBC changes.
- Correct transaction visibility.
- Required schema constraints.

READ COMMITTED remains the approved candidate isolation level
subject to real MySQL verification.

Do not claim that later dispatch or booking concurrency
protocols are verified merely because the datasource starts.

The establishment coordination protocol and seven lock groups
must remain intact in the design.

Implement coordination infrastructure only if required by
the actual S00 backlog.

Full booking and dispatch race tests remain assigned to
their applicable implementation slices.

## 16. Staff security foundation

Preserve ED-09, ED-10 and the approved security design.

Implement the foundational staff authentication mechanism
required by S00.

Use Spring Security with server-side staff sessions.

Use the approved roles:

- Receptionist.
- Counter Operator.
- Supervisor.
- Administrator.

Do not introduce JWT-based staff authentication.

Requirements applicable to S00:

- Secure password hashing using BCrypt.
- Approved initial BCrypt cost of 12, subject to verification.
- Controlled staff bootstrap.
- No public staff registration.
- Authentication required for protected staff resources.
- Role-based authorization foundation.
- Current account and authorization validation.
- Disabled-account rejection.
- Session fixation protection.
- CSRF protection for browser mutations.
- Logout and session invalidation.
- Approved session timeout configuration.
- Secure production cookie settings.
- Appropriate security headers.
- No unrestricted CORS configuration.

Preserve the approved 30-minute idle timeout and
12-hour absolute session lifetime.

Do not claim absolute session expiry is enforced merely
because the idle timeout is configured.

Implement and test the portions assigned to S00.

If a required security capability belongs to a later
approved backlog task, record it explicitly as pending.

Do not implement anonymous booking credentials or AES-GCM
credential delivery prematurely.

Do not implement credential replacement or recovery APIs
before their approved implementation slice.

Do not expose fake staff dashboards containing fabricated
business functionality.

## 17. Controlled bootstrap and synthetic configuration

Implement repeat-safe bootstrap behavior only where required
by the approved S00 backlog.

Use generic synthetic configuration.

The approved demonstration establishment represents a
diagnostic-centre service environment without real patient
or clinical data.

Preserve the approved conceptual topology:

- General Registration.
- Blood Sample Collection.
- Counter C1 supports both services.
- Counter C2 supports registration only.

Seed only the configuration supported by the implemented
foundational schema.

Do not create unsupported booking or scheduling records.

Do not overwrite existing durable configuration on restart.

Do not create production accounts with hardcoded passwords.

If a local bootstrap administrator is required, obtain
its initial password through approved external configuration.

Do not print the password.

Do not commit it.

Do not create an insecure fallback administrator.

Verify repeat execution does not duplicate staff accounts
or overwrite existing passwords.

Preserve the approved separation between administrator
authority and live queue operational authority.

## 18. Minimal frontend foundation

Use Thymeleaf, Bootstrap 5 and vanilla JavaScript.

Create only the minimal functional frontend required by S00.

Expected foundation:

- Basic QueueNexus landing page.
- Staff login page.
- Minimal authenticated staff landing page.
- Shared page layout.
- Appropriate authentication and error feedback.

Use the approved project name and tagline.

Avoid unnecessary frontend polish.

Do not create a full booking interface.

Do not create a fake live queue dashboard.

Do not fabricate waiting times, booking counts or operational
statistics.

Use escaped template output.

Avoid unsafe inline script or HTML injection patterns.

Prefer locally served frontend assets compatible with the
approved restrictive security policy.

Do not add a Node-based frontend toolchain without approval.

Ensure the frontend remains functional without relying on
unverified external services.

## 19. API and error-handling foundation

Preserve ED-13 and the approved API contract.

Implement a minimal consistent error-handling foundation
using RFC 9457 Problem Details where applicable.

Do not expose stack traces, SQL errors, internal secrets
or sensitive exception messages to clients.

Preserve stable error-code conventions defined in the
approved API contract.

Do not invent incompatible aliases.

Do not implement all future API endpoints as stubs.

Create only actual functional S00 endpoints.

Keep browser-oriented authentication behavior and API
error behavior consistent with their respective contracts.

Ensure validation errors are appropriately sanitized.

## 20. Observability foundation

Configure the approved Spring Boot Actuator and logging
foundation.

Provide applicable:

- Application health.
- Database health.
- Liveness.
- Readiness.
- Sanitized application logs.
- Basic application metrics.

Expose only explicitly approved actuator endpoints.

Do not publicly expose:

- Environment variables.
- Configuration properties.
- Heap dumps.
- Thread dumps.
- Loggers management.
- Database credentials.
- Sensitive application metrics.

Do not treat application startup alone as proof of readiness.

Verify health and readiness behavior against actual
database availability where applicable.

Avoid logging raw request bodies or authentication headers.

Do not introduce external monitoring infrastructure in S00.

## 21. Docker foundation

Create the Docker configuration required by the approved
S00 backlog.

Provide:

- A reproducible application image build.
- A project-specific MySQL service.
- Docker Compose configuration.
- Persistent MySQL storage.
- Appropriate health checks.
- Environment-based configuration.
- Clear startup and shutdown instructions.

Use a supported Java 21 runtime image.

Prefer a non-root application runtime.

Do not embed credentials in the application image.

Use a project-specific container and volume namespace.

Do not expose MySQL publicly.

If local host access is necessary, bind the database port
to loopback and document the local-only requirement.

Do not use host networking unnecessarily.

Do not use privileged containers.

Do not delete existing Docker volumes.

Do not execute:

docker compose down -v

against any existing project environment.

Do not claim a persistent Docker volume is a backup.

Verified backup restoration remains an applicable later
implementation and release gate.

Do not deploy to a public hosting provider during S00.

## 22. Git ignore and repository hygiene

Inspect the existing repository ignore rules.

Add appropriate exclusions for:

- .idea/
- IDE metadata.
- target/
- Local environment files.
- Logs.
- Temporary files.
- Local credentials.
- Generated application artifacts.

Preserve Maven Wrapper files required for reproducibility.

Preserve the existing unrelated IDE files on disk.

Do not delete them.

Do not accidentally ignore approved source code, migrations,
test fixtures or documentation.

Do not remove or modify the original research PDF.

## 23. Foundational test implementation

Implement tests mapped to the actual approved S00 backlog
and TEST_STRATEGY.md.

Use:

- JUnit 5.
- Mockito where appropriate.
- AssertJ.
- Spring Boot Test.
- MockMvc.
- Spring Security Test.
- Testcontainers with MySQL.

Applicable foundational tests should cover:

A. Application startup
- Application context loads.
- Required configuration is valid.

B. Database migrations
- Fresh MySQL migration succeeds.
- Expected foundational tables exist.
- Migration history is correct.
- Repeated startup does not duplicate migrations.

C. Persistence
- Binary UUID round-trip where applicable.
- JPA and JDBC participation in the same transaction.
- Shared rollback behavior.
- Applicable schema constraints.

D. Staff security
- Protected resources reject unauthenticated access.
- Valid authentication succeeds.
- Invalid credentials are rejected.
- Passwords are stored as hashes.
- Disabled accounts are rejected.
- Applicable role restrictions work.
- CSRF protection is active.
- Logout invalidates the session.
- Applicable session and cookie behavior is verified.

E. Bootstrap
- Repeated initialization is safe.
- Existing staff credentials are not overwritten.
- No unintended production demo accounts are created.

F. Operational foundation
- Health endpoint behavior.
- Readiness behavior where applicable.
- Minimal frontend renders successfully.
- Sensitive actuator endpoints are not publicly exposed.

Map actual tests to the applicable approved test
specifications.

Do not claim every listed test is required in S00 if the
approved backlog explicitly assigns it to a later slice.

Do not move an approved S00 test to a later slice merely
because it is difficult.

Do not write meaningless tests solely to increase coverage.

Do not weaken assertions to make tests pass.

Do not disable required tests.

If Docker is unavailable, report real MySQL integration
tests as blocked or not executed.

A skipped integration test is not a passed integration test.

## 24. Maven build and verification

Verify the Maven Wrapper works.

Run the applicable build commands, including:

./mvnw --version

./mvnw clean verify

Use additional targeted test commands where necessary.

If the approved project structure separates unit tests
and integration tests, ensure the verify lifecycle executes
both required categories.

Configure JaCoCo reporting.

Report actual coverage only if generated.

Do not claim the final scheduling-engine coverage target
has been met during S00.

Do not run the final comparative scheduling benchmark.

Inspect build output and resolve implementation defects
within the authorized scope.

If a build fails due to environment restrictions, distinguish
environment failure from application failure.

Do not conceal failures.

## 25. GitHub Actions CI foundation

Create the approved GitHub Actions workflow.

The workflow should verify the application using Java 21
and the Maven Wrapper.

Include:

- Repository checkout.
- Java 21 setup.
- Maven dependency caching where appropriate.
- Maven verification.
- Required unit tests.
- Required real MySQL integration tests.
- Test and coverage artifacts where appropriate.

Ensure the CI environment supports the selected
Testcontainers strategy.

Use least-privilege workflow permissions.

Use supported action versions.

Prefer immutable action references where practical and
record any selected versioning approach.

Do not embed GitHub credentials or repository secrets.

Do not create public deployment workflows in S00.

Do not claim GitHub Actions has passed before an actual
remote workflow run has completed.

Local workflow inspection is not remote CI verification.

Record remote CI execution as pending until the branch
is separately authorized for publication and a workflow
run is observed.

## 26. Local application smoke verification

Where the environment permits:

1. Start the project-specific MySQL environment.
2. Verify database health.
3. Start QueueNexus using the approved local configuration.
4. Verify application startup.
5. Verify Flyway migration results.
6. Verify the landing page.
7. Verify the staff login page.
8. Verify authenticated staff access.
9. Verify protected-resource rejection.
10. Verify application health and readiness.
11. Restart the application.
12. Verify persistent foundational data remains intact.
13. Verify bootstrap does not duplicate or overwrite data.

If Docker Compose includes the application service,
verify the approved Compose startup path where possible.

Use only synthetic demonstration configuration.

Do not expose the application to the public internet.

Do not leave unnecessary background processes running.

If temporary resources were created, stop only those
resources owned by this task.

Preserve project data volumes.

Report actual smoke-test results and limitations.

## 27. Documentation updates

Update existing documentation only where necessary.

Expected updates include:

README.md
AGENTS.md, if implementation instructions require updates
docs/planning/DELIVERY_BASELINE.md
docs/planning/IMPLEMENTATION_BACKLOG.md
docs/OPEN_QUESTIONS.md
docs/RISK_REGISTER.md

Document:

- Actual Java version.
- Actual Spring Boot version.
- Actual Maven Wrapper version.
- Actual MySQL version.
- Local prerequisites.
- Environment configuration.
- Database startup instructions.
- Application startup instructions.
- Test commands.
- Docker Compose commands.
- Foundational architecture.
- Security bootstrap instructions.
- Actual verification results.
- Known limitations.
- Remaining implementation work.

Do not rewrite approved design decisions without evidence
and human authorization.

Do not mark unimplemented features as available.

Do not claim QueueNexus is production-ready.

## 28. Stage 3 Codex evidence

Create the Stage 3 evidence directory using the existing
repository evidence convention.

Expected directory:

evidence/03-build/

Expected evidence files, unless the repository defines
a different convention:

CODEX_PROMPTS.md
CODEX_USAGE.md
DECISION_LOG.md
STAGE_SUMMARY.md

Append this Official Codex Prompt 10 verbatim to the
appropriate prompt evidence file.

Record:

- Prompt number.
- Stage and implementation slice.
- Human authorization.
- Actual execution date if reliably available.
- Actual model only if observable.
- Actual capabilities used.
- Files inspected.
- Environment checks performed.
- Architecture and dependency choices.
- Files created or modified.
- Commands actually executed.
- Test results actually observed.
- Implementation decisions.
- Blockers and limitations.
- Requirement and backlog mappings.
- Actual Git branch.
- Git publication status.

Record the owner-approved accelerated calendar.

Do not fabricate:

- Model names.
- Token counts.
- Execution duration.
- Productivity savings.
- Test results.
- Coverage percentages.
- CI results.
- Deployment results.
- Git publication.

Do not mark Stage 3 complete after S00.

Update evidence/README.md where appropriate.

## 29. Implementation review

Before completing the task, review all changes.

Check:

- Approved architecture compliance.
- Scope boundaries.
- Java and Spring compatibility.
- Dependency necessity.
- Configuration safety.
- Secret handling.
- Security configuration.
- Persistence correctness.
- Flyway migration correctness.
- JPA/JDBC ownership.
- Transaction behavior.
- Test quality.
- Docker configuration.
- CI configuration.
- Documentation accuracy.
- Requirement traceability.
- Unrelated file preservation.

Run git diff --check.

Inspect both tracked and untracked implementation files.

Check for common secret patterns.

Verify the research PDF checksum remains unchanged.

Do not treat a secret-pattern scan as a complete security
audit.

Inspect the actual final diff.

Identify technical debt or decisions requiring human review.

Fix defects within S00 scope.

Do not silently expand into S01.

## 30. S00 completion gates

Use the actual approved backlog as the authoritative
completion checklist.

The expected foundation gates include:

- Java 21 Maven project initialized.
- Maven Wrapper functional.
- Approved modular architecture established.
- Compatible dependencies resolved.
- MySQL configuration functional.
- Required Flyway migrations verified.
- Foundational persistence verified.
- Foundational security verified.
- Minimal frontend functional.
- Applicable real MySQL tests executed successfully.
- Applicable unit and security tests passed.
- Local application startup verified.
- Health and readiness verified.
- Docker configuration verified where applicable.
- CI workflow created and locally reviewed.
- Actual remote CI status accurately reported.
- Documentation and evidence updated.
- No unauthorized business functionality implemented.
- No unauthorized changes to approved P0 scope.

Do not mark S00 fully verified if mandatory checks are
blocked, failed or not executed.

Separate local implementation readiness from remote CI
verification and final publication.

The task must remain reviewable before Git commit.

## 31. Final Git state

Do not stage, commit, push or merge S00 changes in this
execution.

The owner will review the implementation report before
separately authorizing publication.

Inspect and report:

- Current branch.
- Starting commit.
- Current HEAD.
- Tracked modifications.
- Untracked files.
- Intended implementation files.
- Unrelated files.
- Index state.
- Research PDF checksum.
- Local container state.

Preserve existing user work.

Do not discard changes to make the working tree appear clean.

Do not create a completion commit without authorization.

## 32. Required implementation verdict

Return exactly one primary verdict:

S00_LOCAL_VERIFIED_PENDING_REVIEW

or

S00_IMPLEMENTED_VERIFICATION_INCOMPLETE

or

S00_PARTIALLY_IMPLEMENTED

or

S00_BLOCKED

Use S00_LOCAL_VERIFIED_PENDING_REVIEW only when:

- The approved S00 implementation scope is complete.
- All mandatory local verification gates pass.
- Applicable real MySQL tests actually execute and pass.
- Required local application behavior is verified.
- Documentation and evidence are complete.
- No material unresolved implementation defect remains.
- Remote CI and publication are accurately identified
  as pending where applicable.

Use S00_IMPLEMENTED_VERIFICATION_INCOMPLETE when the
implementation exists but mandatory verification is
blocked, failed or incomplete.

Use S00_PARTIALLY_IMPLEMENTED when required S00 functionality
remains unimplemented.

Use S00_BLOCKED when safe progress is prevented by an
environment, repository, design or authorization blocker.

Do not claim S00 has been published.

Do not claim Stage 3 is complete.

## 33. Required final execution report

Return a structured report containing:

A. Executive summary
- Primary implementation verdict.
- S00 completion status.
- Stage 3 status.
- Material blockers.

B. Repository baseline
- Repository root.
- Starting branch.
- Starting commit.
- Actual remote verification.
- Implementation branch.

C. Environment verification
- Operating system.
- Java runtime and compiler.
- Maven Wrapper.
- Docker.
- Docker Compose.
- MySQL version.
- Environment limitations.

D. Approved backlog mapping
- Actual S00 task IDs.
- Applicable requirement IDs.
- Applicable engineering decisions.
- Completed tasks.
- Incomplete tasks.
- Deferred later-slice work.

E. Technology decisions
- Exact selected versions.
- Dependency choices.
- Package namespace.
- Architecture choices.
- Rationale.
- Decisions requiring owner review.

F. Implementation summary
- Application initialization.
- Package structure.
- Configuration.
- Database migrations.
- Persistence.
- Security.
- Bootstrap.
- Frontend.
- Observability.
- Docker.
- CI.

G. File changes
- Files created.
- Files modified.
- Important source files.
- Migration files.
- Test files.
- Documentation and evidence files.

H. Verification report
- Commands executed.
- Unit-test results.
- Integration-test results.
- Security-test results.
- MySQL verification.
- Migration verification.
- Transaction verification.
- Smoke-test results.
- Coverage results if generated.
- Failed, skipped or blocked checks.

I. Security and correctness review
- Findings.
- Resolved defects.
- Remaining risks.
- Verification limitations.

J. Delivery baseline
- Approved 150.4-hour capacity.
- 148-hour forecast.
- S00 12-hour allocation.
- Actual effort only if reliably measured.
- Remaining forecast implications.
- S01 re-estimation checkpoint.

K. Codex evidence
- Prompt 10 recording.
- Actual capabilities used.
- Actual model if observable.
- Human authorization.
- Evidence files updated.

L. Final Git state
- Branch.
- HEAD.
- Index.
- Tracked changes.
- Untracked changes.
- Unrelated files.
- Research PDF preservation.
- No unauthorized commit or push.

M. Local runtime state
- Application status.
- Container status.
- Preserved volumes.
- Exact startup instructions.

N. Recommended next action
- Required human review.
- Any owner decisions needed.
- Remaining S00 verification work.
- Separate S00 commit and publication authorization.
- Separate S01 implementation authorization.

Stop after producing the report.

Do not stage changes.
Do not commit.
Do not push.
Do not merge.
Do not begin S01.
Do not execute another implementation prompt automatically.
```
````

## Official Codex Prompt 11 · Remaining S00 verification

````text
# OFFICIAL CODEX PROMPT 11

Project: QueueNexus
Challenge: GeeksforGeeks × OpenAI Codex
Stage: 03 — Build
Implementation slice: S00 — Engineering Foundation
Task: Remaining verification and defect resolution

Repository:
https://github.com/shailesh3007/queuenexus

## 1. Objective

Complete the remaining S00 engineering foundation
verification following Official Codex Prompt 10.

Resolve applicable foundation defects, verify the
target MySQL container environment, verify the Docker
application image and Compose startup, review the
implementation, and prepare S00 for human approval.

Do not begin S01.

Do not stage, commit, push or merge changes.

## 2. Previous execution result

Official Codex Prompt 10 returned:

S00_IMPLEMENTED_VERIFICATION_INCOMPLETE

Reported successful verification:

- Java 21 project initialization.
- Maven Wrapper.
- Spring Boot application startup.
- Three unit tests.
- Ten real MySQL integration tests.
- Zero test failures and zero skips on the native
  MySQL verification path.
- Flyway migration and restart verification.
- Binary UUID round-trip.
- Shared JPA/JDBC transaction participation.
- Shared transaction rollback.
- READ COMMITTED foundation connection.
- Staff authentication.
- CSRF protection.
- Controlled staff bootstrap.
- Application restart persistence.
- Production-profile secure cookie behavior.
- Database outage readiness behavior.
- Minimal frontend.
- Docker Compose syntax validation.

Reported foundation coverage:

235 covered lines.
19 missed lines.
254 total lines.
Approximately 92.52% line coverage.

These are previous execution observations.

Revalidate applicable behavior against the actual
current source code.

Do not assume that previous results establish the
correctness of subsequent modifications.

## 3. Repository baseline

Expected implementation branch:

feature/s00-engineering-foundation

Expected HEAD:

36e47012f96f8db756f7e0272a409caeb63a2b25

Previous reported working tree:

- Eight modified tracked files.
- 43 new files.
- Empty Git index.
- Existing unrelated .idea/ files preserved.
- Original research PDF unchanged.

Inspect the actual current state before proceeding.

Do not overwrite or discard existing work.

## 4. Newly verified Docker environment

The human owner performed additional diagnostics.

Observed results:

Docker CLI:
28.0.4.

Docker Desktop server:
28.0.4.

Docker Compose:
v2.34.0-desktop.1.

Active Docker context:
desktop-linux.

Docker Desktop endpoint:

unix:///home/stpl/.docker/desktop/docker.sock

Docker Desktop resources:

- Eight CPUs.
- Approximately 3.675 GiB memory.

Native Docker Engine system service is running,
but the current terminal cannot connect to:

unix:///var/run/docker.sock

The exact cause of the native connection failure
has not been diagnosed.

The owner successfully executed:

docker run --rm hello-world

The image was downloaded from Docker Hub and
the container executed successfully.

This establishes Docker container execution in
the owner's terminal.

It does not establish Docker connectivity inside
the Codex execution environment or Testcontainers.

The intended local verification environment is
Docker Desktop.

Do not attempt to repair or reconfigure the native
Docker Engine during this task.

## 5. Authorized scope

You are authorized to:

- Inspect repository instructions and source code.
- Inspect the approved S00 backlog and test strategy.
- Inspect the current implementation diff.
- Inspect the local Java and Docker environment.
- Use Docker Desktop for project-specific verification.
- Download required Maven dependencies and images.
- Execute unit and integration tests.
- Build the QueueNexus Docker image.
- Start project-specific Compose services.
- Verify application behavior.
- Resolve defects within S00 scope.
- Add necessary S00 regression tests.
- Update documentation and Codex evidence.
- Stop task-owned runtime resources safely.

You are NOT authorized to:

- Begin S01 or later implementation slices.
- Change approved P0 requirements.
- Modify unrelated operating-system configuration.
- Use sudo without separate human approval.
- Change Docker socket permissions.
- Modify Docker daemon security settings.
- Disable Testcontainers security or cleanup mechanisms
  merely to bypass an environment problem.
- Delete existing containers belonging to other projects.
- Delete existing database volumes.
- Execute indiscriminate Docker cleanup commands.
- Expose the application publicly.
- Include real credentials or confidential data.
- Modify the original research PDF.
- Stage, commit, push or merge changes.

If sandbox restrictions prevent Docker access,
report the restriction and request the necessary
human-approved execution path.

Do not bypass sandbox restrictions.

## 6. Initial repository inspection

Read AGENTS.md and applicable nested instructions.

Inspect:

- Repository root.
- Current branch.
- Full HEAD commit.
- Git status.
- Staged changes.
- Unstaged changes.
- Untracked files.
- Current implementation diff.
- Original research PDF checksum.

Read the applicable approved design documents,
including:

docs/planning/IMPLEMENTATION_BACKLOG.md
docs/planning/DELIVERY_BASELINE.md
docs/design/ARCHITECTURE.md
docs/design/DATABASE_DESIGN.md
docs/design/TRANSACTION_PROTOCOL.md
docs/design/SECURITY_DESIGN.md
docs/design/TEST_STRATEGY.md
docs/design/ENGINEERING_DECISIONS.md

Read the actual S00 implementation and evidence.

Verify the approved S00 backlog tasks:

S00-01
S00-02

Verify the associated requirements, acceptance
criteria and engineering decisions against the
actual repository.

Do not invent identifiers.

## 7. Java and Maven verification

Prompt 10 reported:

Java and javac:
21.0.12.1.

Maven:
3.9.14 through Maven Wrapper.

Maven Wrapper:
3.3.4.

The default shell previously selected Java 17
and Maven 3.6.3.

Inspect:

java -version
javac -version
./mvnw --version

Select the existing Java 21 installation using
the appropriate session-local JAVA_HOME and PATH
configuration if necessary.

Do not modify system-wide Java alternatives.

Do not install another JDK unnecessarily.

Confirm the Maven Wrapper actually uses Java 21.

Record the selected runtime and compiler.

## 8. Docker Desktop connectivity verification

Inspect the current Docker context and actual
daemon connectivity.

Applicable commands:

docker context ls
docker version
docker info

Verify the Docker Desktop socket exists and is
accessible from the current execution environment.

The intended session-local configuration is:

DOCKER_HOST=unix://${HOME}/.docker/desktop/docker.sock

TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE=/var/run/docker.sock

Use these settings where appropriate.

The first setting identifies the host-side
Docker Desktop endpoint.

The second is the socket path used by applicable
Testcontainers helper containers inside the
Docker environment.

Do not confuse the two socket paths.

Do not permanently modify shell configuration.

Do not expose unrelated environment variables.

If necessary, verify container execution using
the already downloaded hello-world image.

Inspect existing containers and project port
requirements before starting QueueNexus resources.

Do not stop or modify unrelated containers.

Record Docker Desktop security warnings as
environment limitations.

Do not claim the local Docker environment is
production-hardened.

## 9. Inspect the existing implementation

Review all S00 source and configuration files.

Pay particular attention to:

- pom.xml.
- Maven Wrapper.
- Application package structure.
- Application properties and profiles.
- Flyway V1 migration.
- Staff entities and repositories.
- Binary UUID conversion.
- Shared transaction configuration.
- Staff authentication.
- Current account and role validation.
- Counter-grant foundation.
- Session lifetime enforcement.
- CSRF configuration.
- Security headers.
- Controlled bootstrap.
- Error handling.
- Health and readiness configuration.
- Thymeleaf templates.
- Locally served frontend assets.
- Dockerfile.
- Compose configuration.
- GitHub Actions workflow.
- Unit and integration tests.
- Environment example.
- Git ignore rules.

Check consistency against the approved S00 scope.

Identify actual defects rather than introducing
unnecessary architectural changes.

Do not implement later-slice features.

## 10. Verify Testcontainers with target MySQL

Prompt 10 reported:

Native MySQL used for previous verification:
8.0.46.

Configured target container:
mysql:8.4.13.

Testcontainers:
1.21.4.

Inspect the actual test configuration.

Verify the exact external integration database
variables used by the previous native MySQL path.

Ensure the new verification run does not use
that external database fallback.

Unset only the applicable external integration
database variables for the verification process.

Do not print their secret values.

Run the normal container-backed verification
path using the approved Maven lifecycle.

Expected command:

./mvnw -B -ntp clean verify

Verify from actual execution evidence:

- Testcontainers detects Docker Desktop.
- The intended MySQL image is used.
- A fresh isolated MySQL container starts.
- MySQL becomes ready.
- The application connects to that container.
- Flyway V1 executes successfully.
- Hibernate schema validation succeeds.
- Unit tests execute.
- Integration tests execute.
- No mandatory tests are skipped.
- Required assertions pass.
- Test resources are cleaned up appropriately.

Confirm the actual database version using
appropriate runtime evidence.

Do not silently fall back to native MySQL.

Do not replace MySQL with H2.

Do not weaken test assertions.

Do not disable required integration tests.

Do not change the approved target MySQL version
merely to avoid a verification failure.

If the image cannot be downloaded or started,
report the exact sanitized failure.

If a version change is necessary, explain the
compatibility implications and request approval
where it affects the approved baseline.

## 11. Required database verification

Verify the applicable S00 database behavior
against the target MySQL container.

Include:

- Fresh schema migration.
- Expected foundational tables.
- InnoDB storage.
- Flyway migration history.
- Binary UUID round-trip.
- JPA/JDBC shared datasource.
- Shared transaction participation.
- Shared rollback.
- Applicable foreign-key constraints.
- Applicable uniqueness constraints.
- READ COMMITTED connection behavior.
- Controlled bootstrap persistence.

Prompt 10 reported an initial test fixture
failure caused by updating a staff role through
JDBC after loading the entity through JPA.

The fixture was corrected to use JPA for staff
roles and JDBC for grants.

Inspect the actual correction.

Verify it follows ED-08 persistence ownership.

Do not conceal stale-state defects by weakening
tests or changing assertions.

Do not claim later booking or dispatch
concurrency has been verified.

## 12. Security verification

Review and test the approved S00 security
foundation.

Verify applicable behavior:

- BCrypt cost 12.
- Passwords stored as hashes.
- No public staff registration.
- Controlled administrator bootstrap.
- Valid authentication.
- Invalid credential rejection.
- Disabled-account rejection.
- Current role and account validation.
- Applicable counter-grant restrictions.
- Session fixation protection.
- CSRF enforcement.
- Logout and session invalidation.
- Thirty-minute idle timeout.
- Twelve-hour absolute session lifetime.
- Production cookie configuration.
- Appropriate security headers.
- Restricted actuator exposure.
- No hardcoded production credentials.

Use deterministic tests for session expiry
where practical.

Do not wait twelve real hours to test absolute
session expiry.

Do not claim that configuring an idle timeout
enforces an absolute session lifetime.

Inspect the actual implementation and test
evidence.

Preserve the distinction between administrator
authority and live queue operational authority.

Do not implement anonymous booking credentials,
credential encryption or booking-specific
authorization before their approved slices.

Record any applicable S00 security gaps.

Resolve defects within the approved scope.

## 13. Docker image build verification

Inspect the existing Dockerfile.

Verify:

- Java 21 build and runtime compatibility.
- Reproducible Maven build configuration.
- Correct packaged application artifact.
- Appropriate runtime user.
- No embedded credentials.
- Appropriate container startup behavior.
- Appropriate health-check behavior where defined.
- No unnecessary sensitive files in the build context.

Build the QueueNexus application image using
the approved Docker or Compose build path.

Record:

- Actual build command.
- Build outcome.
- Base images used.
- Application image identifier.
- Image size if observed.
- Relevant warnings or failures.

Do not claim image security merely because
the build succeeds.

Do not publish the image to a registry.

Do not introduce unrelated infrastructure.

## 14. Docker Compose smoke verification

Inspect the existing Compose configuration
and environment example.

Identify:

- Actual service names.
- Required environment variables.
- Configured ports.
- Health checks.
- Database volume.
- Application dependencies.
- Existing project-specific resources.

Validate the Compose configuration.

Use an isolated verification project name
where practical.

Do not overwrite an existing .env file.

Use temporary synthetic credentials supplied
through an appropriate ignored or temporary
environment file.

Do not print those credentials.

Do not commit them.

Do not use real personal or employer data.

If controlled staff bootstrap is required,
enable it only for the isolated verification
environment.

Start the approved Compose services.

Verify:

- MySQL container starts.
- MySQL health check passes.
- Application container starts.
- Flyway migration succeeds.
- Application readiness becomes healthy.
- Database is not publicly exposed.
- Landing page is accessible locally.
- Bundled frontend assets are served.
- Staff login page renders.
- Unauthenticated staff access is rejected
  or redirected according to the contract.
- Valid staff authentication works.
- Authenticated staff landing page renders.
- Applicable administrator view works.
- Sensitive actuator endpoints remain protected.

Use the actual configured ports and routes.

Do not invent endpoint names.

Do not create fake operational data.

## 15. Restart and persistence verification

Using only the isolated QueueNexus
verification environment:

- Restart the application.
- Verify foundational database records persist.
- Verify Flyway does not reapply V1.
- Verify staff bootstrap does not duplicate
  existing accounts.
- Verify existing passwords are not overwritten.
- Verify existing configuration is preserved.
- Verify readiness recovers.

Where safe and applicable, verify database
container restart behavior.

Do not delete the persistent volume.

Do not describe volume persistence as
backup restoration.

Actual backup restoration remains a separate
approved release gate.

## 16. Outage and readiness verification

Where safe within the isolated environment:

- Confirm normal application readiness.
- Temporarily stop the task-owned database.
- Verify readiness reports unavailable.
- Verify liveness remains appropriate.
- Restore the task-owned database.
- Verify application readiness recovers.

Do not stop an unrelated database.

Do not alter production resources.

Do not introduce artificial success responses.

Record the actual HTTP status codes and
observed health states.

## 17. GitHub Actions workflow review

Inspect the existing CI workflow.

Verify:

- Java 21 configuration.
- Maven Wrapper execution.
- Unit-test execution.
- Integration-test execution.
- Real MySQL Testcontainers compatibility.
- Appropriate workflow permissions.
- Pinned action references where implemented.
- Appropriate test and coverage artifacts.
- No embedded credentials.
- No deployment operation.

Confirm that CI does not silently select the
native external-database verification path.

Do not claim remote CI has passed.

Remote CI remains pending until the owner
authorizes publication and an actual GitHub
Actions run is observed.

## 18. Defect resolution

Resolve confirmed defects within S00 scope.

For every material defect, record:

- Observed failure.
- Root cause.
- Affected component.
- Relevant requirement or engineering decision.
- Files changed.
- Corrective action.
- Regression test.
- Actual verification result.

Avoid speculative refactoring.

Do not change approved architecture without
authorization.

Do not expand into booking, ticket lifecycle,
scheduling, fairness or recovery implementation.

After modifying application code or tests,
rerun the applicable verification.

Run a final complete Maven verification after
the last relevant implementation change.

## 19. Coverage and test reporting

Record actual final test counts.

Distinguish:

- Unit tests.
- Integration tests.
- Security-related tests.
- Failures.
- Errors.
- Skipped tests.

Security tests may overlap with unit or
integration categories. Do not double-count
them in the total.

Inspect generated Surefire and Failsafe reports
where applicable.

Inspect actual JaCoCo output.

Report:

- Covered lines.
- Missed lines.
- Total lines.
- Line coverage percentage.
- Branch coverage if available.

Do not fabricate coverage results.

Do not claim scheduling-engine coverage.

Do not treat high coverage as proof of
complete correctness.

## 20. Final source and security review

Inspect the complete S00 implementation diff,
including untracked files.

Review:

- Scope compliance.
- Architecture boundaries.
- Dependency choices.
- Database migration correctness.
- Persistence ownership.
- Transaction behavior.
- Authentication and authorization.
- Session handling.
- Bootstrap behavior.
- Configuration safety.
- Secret handling.
- Error handling.
- Frontend safety.
- Docker build configuration.
- Compose isolation.
- CI workflow.
- Test quality.
- Documentation accuracy.

Run git diff --check.

Inspect new files separately.

Perform common secret-pattern screening.

Verify that actual local environment files
and generated artifacts are ignored.

Verify the original research PDF checksum.

Preserve unrelated IDE files.

Report material findings and limitations.

Do not describe a secret-pattern screen as
a comprehensive security audit.

## 21. Runtime cleanup

After verification, stop only runtime
resources created or owned by this task.

Preserve database volumes.

Do not execute:

docker system prune
docker volume prune
docker compose down -v

Do not stop unrelated containers.

Do not shut down Docker Desktop.

Remove temporary verification credentials
and files where safe.

Report:

- Application runtime state.
- Project container state.
- Preserved volume state.
- Any remaining task-owned resources.

## 22. Documentation updates

Update the applicable existing documents with
actual verification results.

Include:

- Docker Desktop verification instructions.
- Session-local Docker environment settings.
- Java 21 selection instructions.
- Target MySQL container verification.
- Actual test commands.
- Actual test results.
- Docker image build results.
- Compose startup results.
- Restart and outage results.
- Remaining limitations.

Preserve the native MySQL verification results
as historical evidence.

Do not replace historical failed checks with
fabricated successful results.

Record that the native Docker socket problem
remains undiagnosed.

Do not mark remote CI as passed.

Do not mark S00 as published.

Do not mark Stage 3 as complete.

## 23. Codex evidence

Append this Official Codex Prompt 11 verbatim
to the applicable Stage 3 prompt evidence file.

Update:

evidence/03-build/CODEX_PROMPTS.md
evidence/03-build/CODEX_USAGE.md
evidence/03-build/DECISION_LOG.md
evidence/03-build/STAGE_SUMMARY.md

Use the actual repository evidence convention
if filenames differ.

Record:

- Previous Prompt 10 verdict.
- Human-provided Docker diagnostics.
- Successful hello-world execution.
- Docker Desktop verification decision.
- Actual model only if observable.
- Actual capabilities used.
- Commands actually executed.
- Actual test results.
- Actual image build results.
- Actual Compose results.
- Defects found and resolved.
- Source files changed.
- Remaining limitations.
- Current Git state.

Do not fabricate model identifiers, token
counts, execution duration or productivity
savings.

## 24. Delivery baseline

Preserve the approved delivery baseline:

Productive capacity:
150.4 hours.

Implementation forecast:
148 hours.

S00 allocation:
12 hours.

Optimization target:
135 hours, unvalidated.

Submission deadline:
December 31, 2026.

S00 target:
December 6, 2026.

Actual productive effort remains unmeasured
unless reliable measurement is available.

Do not claim time savings based solely on
the calendar date.

Retain the mandatory S01 re-estimation
checkpoint.

## 25. Final Git state

Do not stage changes.

Do not commit.

Do not push.

Do not merge.

Inspect:

- Current branch.
- Current HEAD.
- Index state.
- Tracked modifications.
- Untracked files.
- Files changed by Prompt 11.
- Unrelated file preservation.
- Research PDF checksum.

The current implementation must remain
available for human review.

## 26. Required final verdict

Return exactly one primary verdict:

S00_LOCAL_VERIFIED_PENDING_REVIEW

or

S00_IMPLEMENTED_VERIFICATION_INCOMPLETE

or

S00_PARTIALLY_IMPLEMENTED

or

S00_BLOCKED

Use S00_LOCAL_VERIFIED_PENDING_REVIEW only if:

- Approved S00 implementation is complete.
- Required unit tests pass.
- Required integration tests execute and pass
  against the approved MySQL container.
- No mandatory tests are skipped.
- Applicable foundational security checks pass.
- Docker application image builds.
- Compose application and database start.
- Required local smoke checks pass.
- Restart and applicable outage checks pass.
- No material unresolved S00 defect remains.
- Documentation and evidence are updated.
- Remote CI and publication are accurately
  identified as pending.

Do not mark S00 fully completed or published.

If mandatory verification remains incomplete,
report the applicable incomplete verdict.

## 27. Required final execution report

Return a structured report containing:

A. Executive summary
- Primary verdict.
- S00 verification status.
- Material blockers.

B. Repository baseline
- Branch.
- HEAD.
- Initial and final Git state.

C. Environment verification
- Java and Maven versions.
- Docker Desktop connectivity.
- Testcontainers connectivity.
- Actual MySQL version.
- Environment limitations.

D. Test results
- Commands executed.
- Unit tests.
- Integration tests.
- Security verification.
- Failures, errors and skips.
- Actual coverage.

E. Database verification
- Flyway.
- UUID persistence.
- Shared transactions.
- Rollback.
- Isolation.
- Constraints.

F. Docker verification
- Image build result.
- Application image identifier.
- Compose startup result.
- Container health.
- Application smoke results.

G. Operational verification
- Restart results.
- Persistence results.
- Bootstrap results.
- Outage and readiness results.

H. Defect resolution
- Defects found.
- Root causes.
- Corrective changes.
- Regression results.

I. Final implementation review
- Scope compliance.
- Security findings.
- Correctness findings.
- Remaining limitations.

J. File changes
- Source files.
- Tests.
- Configuration.
- Documentation.
- Evidence.

K. Delivery status
- S00 allocation.
- Actual effort if reliably measured.
- Remaining forecast.
- Schedule risks.

L. Final runtime state
- Running or stopped application.
- Container state.
- Preserved volumes.
- Temporary resource cleanup.

M. Evidence and Git status
- Prompt 11 recording.
- Actual capabilities used.
- Final branch and HEAD.
- Index state.
- No unauthorized commit or push.

N. Recommended next action
- Human review.
- Separate publication authorization.
- Actual remote CI verification.
- Separate S01 authorization.

Stop after producing the report.

Do not stage.
Do not commit.
Do not push.
Do not merge.
Do not begin S01.
````

## Official Codex Prompt 12 · Final review and publication

````text
# OFFICIAL CODEX PROMPT 12

Project: QueueNexus
Tagline: Less Waiting. Fairer Queues. Smarter Service.
Challenge: GeeksforGeeks × OpenAI Codex
Stage: 03 — Build
Implementation slice: S00 — Engineering Foundation
Task: Final review, Git commit, feature-branch publication
      and remote CI verification

Repository:
https://github.com/shailesh3007/queuenexus

Human authorization: APPROVED

## 1. Objective

Finalize the locally verified S00 engineering foundation.

Review the actual implementation and evidence, resolve
publication-blocking findings within the authorized scope,
create the approved implementation commit, publish the
feature branch, and verify actual GitHub Actions execution.

Preserve all approved requirements and engineering decisions.

Do not merge into main.

Do not begin S01.

Do not mark Stage 3 complete.

## 2. Explicit human authorization

The owner has stated:

"I accept the Official Codex Prompt 11 execution report
and approve S00 final review, Git commit, feature-branch
publication and remote CI verification with all listed
safeguards. Proceed with Official Codex Prompt 12.
Do not merge into main or begin S01 without separate
approval."

This authorization permits:

- Final source and configuration inspection.
- Final implementation and evidence review.
- Flyway compatibility warning investigation.
- Dependency compatibility and security review.
- Narrow S00 publication-blocking defect correction.
- Applicable regression verification.
- Documentation and evidence updates.
- Explicit Git staging of approved implementation files.
- Creation of the S00 implementation commit.
- Normal push of the S00 feature branch.
- Actual remote branch verification.
- Read-only inspection of GitHub Actions execution.
- Reporting of CI success, failure or pending status.

This authorization does not permit:

- Merging into main.
- Pushing implementation changes directly to main.
- Creating a public production deployment.
- Publishing a release tag.
- Starting S01 or any later implementation slice.
- Introducing new product features.
- Silently changing approved architecture.
- Force pushing or rewriting Git history.
- Bypassing mandatory tests or security checks.
- Disabling branch protection or repository security.
- Changing GitHub repository permissions.
- Installing unrelated system software.
- Exposing GitHub credentials.
- Deleting existing database volumes.
- Overwriting unrelated user work.

Stop and request human approval if a material issue
requires work outside these boundaries.

## 3. Previous verified implementation result

Official Codex Prompt 11 returned:

S00_LOCAL_VERIFIED_PENDING_REVIEW

Reported results:

- Three unit tests passed.
- Twelve MySQL integration tests passed.
- Fifteen total tests passed.
- Ten security-related tests included in those totals.
- Zero failures.
- Zero errors.
- Zero skipped tests.

JaCoCo line coverage:

237 covered lines.
17 missed lines.
254 total lines.
93.31 percent.

JaCoCo branch coverage:

62 covered branches.
30 missed branches.
92 total branches.
67.39 percent.

Target MySQL:

8.4.13, confirmed by SQL.

Flyway:

V1 and V2 applied successfully.
Hibernate schema validation passed.
Restart found the schema current.

Docker:

Application image built successfully.
Both Compose services became healthy.
Application runs as UID:GID 10001:10001.

Previously observed application image:

queuenexus-p11-app

Image identifier:

sha256:6295595d06a8f3de9c357efc8817b9399c97dd2abcfa039ff36885bc07cbf5e3

Image size:

353981682 bytes.

The host and container JARs matched byte for byte
under the tested UTC build configuration.

Operational verification:

- Application startup passed.
- Staff authentication passed.
- Administrator view passed.
- Application restart passed.
- Bootstrap repeat safety passed.
- Database persistence passed.
- Database outage readiness passed.
- Database restoration and readiness recovery passed.

During the database outage:

Readiness: HTTP 503 / DOWN.
Liveness: HTTP 200 / UP.

After restoration:

Readiness: HTTP 200 / UP.
Liveness: HTTP 200 / UP.

These are historical observations from Prompt 11.

Inspect the actual source and verification evidence.

Do not assume previous results apply to newly modified
application files without appropriate regression testing.

## 4. Approved planning baseline

Preserve all approved:

D-01 through D-06.
P-01 through P-09.
C-01 and C-02.
ED-01 through ED-15.

Preserve all 40 approved P0 requirement and business-rule
identifiers and mandatory release verification gates.

Applicable S00 backlog tasks:

S00-01.
S00-02.

Previously reported mappings:

S00-01:

FR-001
NFR-005
NFR-007
NFR-008
BR-007
AC-21
AC-25
AC-27

S00-02:

FR-002
FR-017
NFR-004
NFR-008
BR-014
AC-05
AC-26

Verify these mappings against the actual approved
repository documentation.

Do not invent identifiers or silently modify
traceability.

## 5. Repository baseline verification

Expected repository root:

/home/stpl/Desktop/gfgXcodex/queuenexus

Expected current branch:

feature/s00-engineering-foundation

Expected current HEAD:

36e47012f96f8db756f7e0272a409caeb63a2b25

Expected parent commit message:

docs: complete stage 2 architecture and implementation planning

Previously reported working tree:

- Eight modified tracked files.
- Forty-four untracked implementation files.
- Approximately 52 intended changed files.
- Empty Git index.
- Existing unrelated IDE files preserved.
- Original research PDF unchanged.

Before modifying or staging anything:

1. Read AGENTS.md and applicable nested instructions.
2. Confirm the repository root.
3. Inspect the current branch.
4. Record the full HEAD commit.
5. Inspect recent Git history.
6. Inspect the Git index.
7. Inspect tracked modifications.
8. Inspect untracked files.
9. Inspect relevant ignored files.
10. Inspect the configured origin.
11. Confirm origin identifies the approved repository.
12. Inspect the actual remote main reference.
13. Inspect whether the remote S00 feature branch exists.
14. Record the original research PDF checksum.

The actual observed state takes precedence over
historical reported values.

Use non-destructive Git commands.

A normal fetch is permitted after confirming the
correct repository and remote.

Do not merge, rebase, reset or discard existing work.

If remote main has advanced unexpectedly, inspect and
report the divergence.

Do not silently integrate unexpected changes.

If the remote feature branch contains unexpected commits,
stop before publication.

Do not overwrite another contributor's work.

## 6. Research PDF preservation

The original research PDF previously matched HEAD at:

SHA-256:

d8d08acdc0eb4ebf271df4da3790ad0f9f947fc76a9c06f765b1cefd22c43d98

Identify the actual PDF path from the repository.

Verify its checksum.

Preserve the file without modification.

If the checksum differs, investigate and report the
difference before staging.

Do not restore or overwrite the PDF automatically.

## 7. Read applicable source and design

Inspect the actual repository contents, including:

README.md
AGENTS.md

docs/REQUIREMENTS.md
docs/MVP_SCOPE.md
docs/ACCEPTANCE_CRITERIA.md
docs/OPEN_QUESTIONS.md
docs/RISK_REGISTER.md

docs/planning/IMPLEMENTATION_BACKLOG.md
docs/planning/DELIVERY_BASELINE.md
docs/planning/FINAL_DESIGN_VERIFICATION.md

docs/design/ARCHITECTURE.md
docs/design/DATABASE_DESIGN.md
docs/design/TRANSACTION_PROTOCOL.md
docs/design/SECURITY_DESIGN.md
docs/design/TEST_STRATEGY.md
docs/design/ENGINEERING_DECISIONS.md

evidence/README.md
evidence/03-build/CODEX_PROMPTS.md
evidence/03-build/CODEX_USAGE.md
evidence/03-build/DECISION_LOG.md
evidence/03-build/STAGE_SUMMARY.md

Inspect all actual S00 implementation files.

Include both tracked modifications and untracked files.

Do not rely solely on the previous execution summary.

## 8. Final architecture review

Verify that S00 preserves:

- One deployable Spring Boot application.
- One Maven project.
- Java 21.
- Approved modular monolith boundaries.
- Explicit persistence ownership.
- Shared datasource and transaction manager.
- Flyway schema migration authority.
- MySQL InnoDB.
- Binary UUID representation.
- Server-side staff sessions.
- Same-origin Thymeleaf frontend.
- Minimal operational foundation.

Confirm that no unauthorized functionality was introduced.

Specifically verify that S00 has not implemented:

- Reservation lifecycle.
- Booking inventory operations.
- Production ticket dispatch.
- Fairness policy execution.
- Missed-turn recovery.
- Late-arrival recovery.
- Comparative replay.
- Payment processing.
- Redis, Kafka or Kubernetes.
- Microservices.
- Unapproved frontend frameworks.

Do not create later-slice placeholder implementations
to inflate apparent progress.

## 9. Dependency compatibility review

Inspect the actual pom.xml and resolved dependency tree.

Previously reported versions:

Java:
21.0.12.1.

Spring Boot:
3.5.16.

Spring Security:
6.5.11.

Hibernate:
6.6.53.Final.

Flyway:
11.7.2.

MySQL Connector/J:
9.7.0.

Testcontainers:
1.21.4.

Thymeleaf:
3.1.5.RELEASE.

Bootstrap:
5.3.8.

JaCoCo:
0.8.14.

Maven:
3.9.14.

Maven Wrapper:
3.3.4.

MySQL target:
8.4.13.

Confirm actual resolved versions rather than copying
the historical list.

Review available authoritative compatibility
documentation.

Inspect dependency security advisories using available
trusted sources or existing approved tooling.

Do not introduce an unnecessary permanent dependency
scanner merely to satisfy this review.

Distinguish:

- Confirmed compatibility.
- Successful observed runtime verification.
- Officially documented support.
- Known security findings.
- Unverified security status.

Do not claim that dependencies are vulnerability-free.

If advisory information cannot be accessed, record
that limitation.

If a material security issue affects the foundation,
stop publication until it is appropriately resolved
or explicitly reviewed by the owner.

## 10. Flyway compatibility warning

Prompt 11 reported that Flyway 11.7.2 emitted a
MySQL 8.4 compatibility warning.

Investigate the exact warning.

Identify:

- Actual warning text.
- Component emitting the warning.
- Installed Flyway version.
- Actual MySQL server version.
- Relevant official compatibility documentation.
- Whether the warning indicates an untested version,
  unsupported configuration or demonstrated defect.
- Whether an applicable security advisory exists.

Do not infer official support solely from successful
local migrations.

The following historical observations are relevant:

- Fresh MySQL 8.4.13 migrations passed.
- V1 and V2 applied successfully.
- Hibernate validation passed.
- Restart found the schema current.
- Integration tests passed.

If the warning is non-blocking and no material
compatibility defect is demonstrated, retain the
verified versions and document the residual risk.

Do not upgrade Flyway, Spring Boot or MySQL solely
to suppress a warning.

If a version change is materially necessary,
explain the reason and impact.

Request separate approval before a significant
dependency or architecture change.

## 11. Database migration review

Inspect V1 and V2 directly.

Verify:

- Versioned migration ordering.
- V1 preservation.
- Explicit case-sensitive collations in V2.
- Approved identifier semantics.
- InnoDB storage.
- Binary UUID representation.
- Foreign-key integrity.
- Required unique constraints.
- Explicit nullability.
- No unintended destructive schema operations.
- Compatibility with the current foundational data.

Prompt 11 corrected inherited case-insensitive
collations for establishment, service and counter codes.

Verify the actual migration and regression assertions.

Confirm that fresh-schema verification does not
conceal an upgrade-path defect.

Where applicable, verify migration from an isolated
V1 schema containing synthetic foundational records
to V2.

Do not alter an existing user database.

Do not edit already-applied migration files merely
to avoid a migration-history problem.

If additional verification is required, use isolated
task-owned test resources.

## 12. Persistence and transaction review

Preserve ED-02, ED-06, ED-07 and ED-08.

Verify:

- Canonical binary UUID conversion.
- JPA and JDBC access to the same datasource.
- Compatible transaction manager.
- Shared transaction participation.
- Shared rollback behavior.
- Correct persistence ownership.
- No unintended stale JPA-managed state.
- READ COMMITTED foundation configuration.

Inspect the corrected staff-role and counter-grant
test fixture.

Confirm staff roles are written through the approved
JPA ownership path and grants through the approved
JDBC ownership path.

Do not claim that S01 booking concurrency or S02
dispatch concurrency is verified.

Those remain separate mandatory gates.

## 13. Staff security review

Inspect the actual implementation and tests for:

- BCrypt cost 12.
- Password hash storage.
- Controlled staff bootstrap.
- No public staff registration.
- Current account status validation.
- Current role validation.
- Counter-grant validation.
- Disabled-account rejection.
- Session fixation protection.
- CSRF enforcement.
- Logout and invalidation.
- Thirty-minute idle timeout configuration.
- Twelve-hour absolute session lifetime.
- Production cookie flags.
- Security headers.
- Restricted actuator exposure.
- Administrator and operational-role separation.

Verify that role and account checks are not merely
stale authentication-time snapshots where current
authorization is required.

Inspect relevant uncovered security branches.

Do not increase coverage by writing meaningless tests.

Do not claim a comprehensive security audit.

Do not introduce anonymous booking credentials,
AES-GCM credential delivery or later booking-specific
authorization during this task.

## 14. Docker and build review

Inspect:

Dockerfile.
Compose configuration.
Docker ignore configuration.
Environment example.
Maven Wrapper.
Maven packaging configuration.

Verify:

- Java 21 build and runtime.
- Non-root application runtime.
- Maven distribution checksum verification.
- Required unzip support.
- Restricted Docker build context.
- No embedded secrets.
- No unnecessary local files in the image.
- Appropriate health checks.
- Local-only database exposure.
- Persistent database storage.
- No privileged container configuration.

Preserve the verified fixed Maven archive timestamp.

Preserve the documented UTC build configuration.

Do not claim universal reproducibility from one
byte-for-byte comparison.

The prior comparison applies to the tested build
inputs and environment.

Inspect base image references and note any
reproducibility or security limitations.

Do not publish an image to a container registry.

## 15. Docker environment safeguards

The verified local environment is Docker Desktop.

Previous observed configuration:

Docker Desktop:
4.40.0.

Docker Engine:
28.0.4.

Docker Compose:
v2.34.0-desktop.1.

Docker context:
desktop-linux.

Session-local settings:

DOCKER_HOST=unix://${HOME}/.docker/desktop/docker.sock

TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE=/var/run/docker.sock

The native Docker socket connection issue remains
undiagnosed.

The previous sandbox denied Docker Desktop socket
access, and the approved execution path succeeded.

Use the approved execution path where required.

Do not bypass sandbox restrictions.

Do not use sudo or change socket permissions.

Do not modify Docker daemon security settings.

Preserve the reported environment limitations:

- Unconfined seccomp warning.
- Insecure internal registry proxy warning.
- DOCKER_INSECURE_NO_IPTABLES_RAW warning.

Do not represent this local environment as
production-hardened.

Do not stop unrelated containers.

Do not delete existing volumes.

Preserve the existing verification volume:

queuenexus-p11_mysql-data

unless the owner separately authorizes removal.

## 16. Test and verification requirements

Inspect the actual Prompt 11 test evidence.

Verify that the reported 15 tests apply to the
current application source.

Inspect Surefire, Failsafe and JaCoCo reports
where available.

Run final applicable verification using Java 21.

Preferred full verification command:

TZ=UTC ./mvnw -B -ntp clean verify

Use the approved Docker Desktop settings.

Ensure all three external integration database
overrides are unset for the container-backed run.

Inspect their actual names in the test configuration.

Do not print secret values.

Verify:

- Three or more applicable unit tests.
- Twelve or more applicable integration tests.
- Real MySQL 8.4.13 execution.
- Zero mandatory test failures.
- Zero mandatory test errors.
- Zero mandatory test skips.

If tests are added, report the actual updated counts.

Do not hardcode expected historical test counts
as the final result.

If application code, migration files, dependency
versions, security configuration or tests change,
rerun the complete applicable verification after
the last relevant change.

If Docker configuration changes, rerun the affected
image build and Compose smoke verification.

If no runtime-affecting files change, previously
verified image and Compose results may be retained
as historical evidence, provided the relevant file
contents are confirmed unchanged.

Clearly distinguish fresh verification from retained
historical evidence.

If required verification cannot execute, report
the blocker.

Do not publish an unverified implementation merely
to meet the schedule.

## 17. CI workflow review

Inspect the actual GitHub Actions workflow.

Verify:

- Appropriate push or pull-request triggers.
- Feature-branch publication can trigger the
  required verification workflow.
- Java 21 configuration.
- Maven Wrapper execution.
- Full Maven verification lifecycle.
- Required real MySQL integration tests.
- Testcontainers-compatible hosted runner.
- No external integration database fallback.
- Appropriate workflow permissions.
- Pinned action references where implemented.
- Test report artifacts.
- Coverage artifacts.
- No deployment operation.
- No embedded credentials.

Check whether the workflow triggers on the intended
feature branch.

If the existing workflow cannot run for the approved
feature-branch publication, correct the trigger
within the approved CI foundation scope.

Do not broaden repository permissions unnecessarily.

Do not add an unrelated deployment workflow.

Do not create a pull request unless separately
authorized.

## 18. Final defect handling

Classify findings as:

- Publication-blocking.
- Non-blocking residual risk.
- Later-slice verification requirement.
- Optional improvement.

Resolve only narrow, confirmed S00 defects within
the authorized scope.

Record:

- Observed finding.
- Root cause.
- Affected requirement.
- Corrective action.
- Files changed.
- Regression verification.
- Remaining limitation.

Do not perform speculative refactoring.

Do not silently change product behavior.

Do not upgrade dependencies without a concrete reason.

If a material design decision is required, stop the
affected work and request human guidance.

## 19. Delivery baseline preservation

Preserve:

Submission deadline:
December 31, 2026.

Declared gross availability:
188 hours.

Declared productive capacity:
150.4 hours.

Original implementation and release forecast:
148 hours.

S00 allocation:
12 hours.

Nominal original contingency:
2.4 hours.

Unvalidated optimization target:
135 hours.

S00 completion target:
December 6, 2026.

Remaining baseline allocation after complete S00 closure:

S01: 30 hours.
S02: 22 hours.
S03: 26 hours.
S04: 25 hours.
S05: 14 hours.
S06: 19 hours.

Total:
136 hours.

The 136-hour value is an arithmetic remaining
allocation, not a measured revised forecast.

Actual effort remains unmeasured unless reliable
measurements are available.

Do not claim productivity savings solely because
the calendar date precedes the milestone target.

Do not treat elapsed capacity as future capacity.

Retain the mandatory S01 re-estimation checkpoint.

Do not change the approved P0 scope.

## 20. Documentation and evidence preparation

Update applicable documentation with the actual
final review and verification results.

Expected evidence files:

evidence/03-build/CODEX_PROMPTS.md
evidence/03-build/CODEX_USAGE.md
evidence/03-build/DECISION_LOG.md
evidence/03-build/STAGE_SUMMARY.md

Append this Official Codex Prompt 12 verbatim.

Record:

- Explicit human authorization.
- Prompt 11 accepted verdict.
- Actual final source review.
- Actual dependency review.
- Flyway warning findings.
- Actual verification commands.
- Actual test results.
- Actual coverage.
- Confirmed defects and corrections.
- Residual risks.
- Approved Git publication scope.
- Intended feature branch.
- Actual model identifier only if observable.
- Actual capabilities used.
- Remaining release gates.

Do not fabricate execution duration, token counts,
model names, test results or productivity gains.

Before the commit, accurately describe publication
and remote CI as pending.

Do not record a successful future push or future
CI result as if it has already occurred.

Do not insert a fabricated commit hash.

Do not attempt to embed the commit's own final hash
inside its committed content.

The committed evidence should describe the actual
pre-publication state.

The final execution report must record the actual
post-publication and CI outcomes.

Do not create an unnecessary follow-up commit solely
to embed the first commit hash or CI result.

Record post-publication evidence in the final
execution report for later authorized consolidation.

## 21. Explicit Git staging allowlist

Before staging, construct an exact file allowlist
from the reviewed working tree.

The expected intended files include:

- Maven project files.
- Maven Wrapper files.
- Application source.
- Application configuration.
- Flyway migrations.
- Frontend templates and assets.
- Unit and integration tests.
- Dockerfile.
- Compose configuration.
- Docker ignore configuration.
- Git ignore configuration.
- Environment example.
- GitHub Actions workflow.
- Applicable README and repository instructions.
- Applicable planning and risk documentation.
- Stage 3 evidence files.

Inspect actual paths.

Do not assume the historical count of 52 files
remains exact.

Do not include:

- .idea/ files.
- IDE metadata.
- Real .env files.
- Temporary verification credentials.
- Database dumps.
- Local database files.
- Build outputs.
- target/ directories.
- Test-generated artifacts.
- Log files.
- Unrelated user files.
- Original research PDF modifications.
- GitHub tokens.
- Passwords.
- Private keys.
- Confidential employer information.

Do not use:

git add .
git add -A
git commit -a

Stage only explicitly reviewed file paths.

Use a safe path-specific staging approach.

If the initial index contains unexpected changes,
stop before staging.

Do not unstage another person's work automatically.

## 22. Pre-commit verification

After staging the approved files:

Inspect:

git status
git diff --cached --stat
git diff --cached --name-status
git diff --cached
git diff --cached --check

Verify:

- Staged files exactly match the reviewed allowlist.
- No unrelated files are staged.
- No generated build artifacts are staged.
- No real environment files are staged.
- No common secret patterns are present.
- No confidential data is present.
- The original research PDF remains unchanged.
- Maven Wrapper executable permissions are correct.
- Relevant Markdown links resolve.
- Prompt 12 is recorded verbatim.
- Requirement mappings remain accurate.
- No premature publication or CI claims exist.
- No S01 implementation is present.

Inspect staged new files as well as modified files.

A common secret-pattern screen is not a
comprehensive security audit.

If the staged content differs materially from
the reviewed implementation, stop and investigate.

Do not commit until publication-blocking findings
are resolved.

## 23. Create the approved S00 commit

Create one meaningful S00 implementation commit.

Approved commit message:

feat: establish verified QueueNexus engineering foundation

Do not amend the Stage 2 commit.

Do not squash unrelated history.

Do not bypass failing Git hooks.

Do not use --no-verify merely to avoid a check.

After committing, record:

- Full commit hash.
- Short commit hash.
- Parent commit hash.
- Commit message.
- Branch.
- Changed-file count.
- Insertions.
- Deletions.
- Final index state.
- Remaining working-tree changes.

Verify that the commit contains the intended
implementation and evidence only.

Confirm that local main has not been modified.

If commit creation fails, report the failure and
preserve the reviewed implementation.

## 24. Feature-branch publication

Publish only:

feature/s00-engineering-foundation

Before pushing:

- Reconfirm the correct origin.
- Reconfirm the current branch.
- Reconfirm the intended local commit.
- Inspect the actual remote feature-branch reference.
- Verify that publication will not overwrite
  unexpected remote work.

Use a normal push.

Preferred command:

git push -u origin feature/s00-engineering-foundation

Do not push main.

Do not force push.

Do not use --force-with-lease.

Do not push all branches.

Do not push tags.

Do not change repository authentication settings.

If HTTPS authentication is unavailable, preserve
the local commit.

Report the exact sanitized authentication failure.

Provide the owner with the safe command needed
to publish from an authenticated terminal.

Do not request that the owner paste a GitHub token
into the conversation.

Do not expose stored credentials.

Do not claim publication succeeded if the push fails.

## 25. Independently verify remote publication

After a successful push, query the actual remote
feature-branch reference.

Use an appropriate command such as:

git ls-remote --heads origin refs/heads/feature/s00-engineering-foundation

Compare the returned full commit hash with the
local S00 HEAD.

A cached origin tracking reference alone is not
sufficient evidence of remote publication.

Record:

- Local full commit hash.
- Actual remote feature-branch hash.
- Whether they match.
- Actual remote main hash.
- Feature-branch URL.
- Commit URL.

Confirm that main remains unchanged by this task.

If main changed externally, distinguish that
external change from actions performed here.

Do not claim the S00 commit was merged.

If remote publication cannot be independently
verified, report publication as unverified.

## 26. Verify actual GitHub Actions execution

After verified feature-branch publication,
inspect the actual GitHub Actions workflow run.

Use available authorized GitHub tooling.

If GitHub CLI is installed and authenticated,
appropriate read-only commands may include:

gh run list --branch feature/s00-engineering-foundation

gh run view RUN_ID

gh run view RUN_ID --log-failed

Use the actual observed workflow run ID.

Do not invent a run ID.

If GitHub CLI is unavailable, use another available
authorized read-only GitHub access method.

Do not install GitHub CLI or alter authentication
without separate approval.

Verify that the workflow run:

- Belongs to the correct repository.
- Belongs to the approved feature branch.
- Uses the exact published S00 commit SHA.
- Executes the intended verification workflow.
- Completes all mandatory jobs successfully.
- Runs the required Maven verification.
- Executes real MySQL Testcontainers integration tests.
- Does not silently skip mandatory tests.
- Produces the expected artifacts where applicable.

Record:

- Workflow name.
- Workflow run ID.
- Run URL.
- Branch.
- Head commit SHA.
- Trigger event.
- Run status.
- Final conclusion.
- Relevant job results.
- Test execution evidence.
- Available test and coverage artifacts.

Do not treat a successful push as successful CI.

Do not treat a queued or running workflow as passed.

Do not treat a successful workflow from an older
commit as verification of the current commit.

Do not claim specific test counts from CI unless
the actual logs or reports support those counts.

Use a bounded observation period.

Do not wait indefinitely.

If the run remains queued or in progress, report
CI as pending and provide the run URL.

If no run is triggered, investigate the actual
workflow trigger and report the limitation.

Do not create a pull request, rerun a workflow,
modify repository settings or create a second
implementation commit without separate approval.

If CI fails, inspect available failure logs and
report the exact sanitized cause.

Do not automatically weaken tests or change
dependencies to make CI pass.

## 27. Runtime cleanup

If this task creates temporary verification
resources, stop only task-owned resources.

Preserve existing database volumes.

Do not execute:

docker system prune
docker volume prune
docker compose down -v

Do not stop Docker Desktop.

Do not stop unrelated services.

Remove temporary verification credentials and
temporary files where safe.

Record the final application and container state.

Preserve the previous verification volume and
application image unless separately authorized.

## 28. S00 finalization gates

S00 may be considered published and CI-verified
only when:

- Approved S00 implementation scope is complete.
- Final source review is complete.
- No material publication-blocking defect remains.
- Required local verification is valid for the
  published implementation.
- Required MySQL integration tests passed.
- Docker and Compose verification remains valid.
- Security foundation verification remains valid.
- Documentation and evidence are accurate.
- The approved commit exists.
- The actual remote feature branch matches it.
- Actual CI for that exact commit succeeds.
- Mandatory CI jobs and tests are not skipped.
- No unauthorized changes were made.

Merging into main remains a separate approval gate.

Do not declare the complete Stage 3 implementation
finished.

## 29. Required final verdict

Return exactly one primary verdict.

Use one of the following:

S00_PUBLISHED_CI_VERIFIED_PENDING_MERGE

S00_PUBLISHED_CI_PENDING

S00_PUBLISHED_CI_FAILED

S00_PUBLISHED_CI_UNVERIFIED

S00_COMMITTED_PUBLICATION_PENDING

S00_PUBLICATION_UNVERIFIED

S00_FINALIZATION_BLOCKED

Use:

S00_PUBLISHED_CI_VERIFIED_PENDING_MERGE

only when the exact S00 commit is independently
verified on the remote feature branch and the
required actual CI run for that commit has
completed successfully with the required
verification evidence.

Use:

S00_PUBLISHED_CI_PENDING

when publication is verified but the required
workflow is queued or running.

Use:

S00_PUBLISHED_CI_FAILED

when publication is verified and the required
workflow has failed.

Use:

S00_PUBLISHED_CI_UNVERIFIED

when publication is verified but sufficient
remote CI evidence cannot be obtained, including
a missing workflow run.

Use:

S00_COMMITTED_PUBLICATION_PENDING

when the local commit exists but publication
failed or has not occurred.

Use:

S00_PUBLICATION_UNVERIFIED

when publication may have occurred but the actual
remote branch cannot be independently verified.

Use:

S00_FINALIZATION_BLOCKED

when material review, implementation, verification,
repository or authorization issues prevent safe
finalization.

Do not return a successful verdict based on
assumptions.

## 30. Required final execution report

Return a structured report containing:

A. Executive summary

- Primary verdict.
- Local verification status.
- Publication status.
- Remote CI status.
- Material blockers.

B. Repository baseline

- Repository root.
- Starting branch.
- Starting HEAD.
- Initial Git state.
- Actual remote main.
- Initial remote feature-branch state.

C. Final implementation review

- S00-01 status.
- S00-02 status.
- Applicable requirement mappings.
- Architecture compliance.
- Scope compliance.
- Findings and limitations.

D. Dependency and compatibility review

- Actual resolved versions.
- Exact Flyway warning.
- Official compatibility evidence where available.
- Security advisory review results.
- Residual risks.
- Any owner decisions required.

E. Final verification

- Commands executed.
- Actual Java and Maven versions.
- Unit-test counts.
- Integration-test counts.
- Actual MySQL version.
- Security verification.
- Failures, errors and skips.
- Actual coverage.
- Fresh versus retained verification evidence.

F. Defect resolution

- Findings.
- Root causes.
- Files changed.
- Corrective actions.
- Regression verification.

G. Staging review

- Explicit staged file allowlist.
- Actual changed-file count.
- Staged diff verification.
- Secret-pattern screening.
- IDE file preservation.
- Research PDF checksum.

H. Git commit

- Full commit hash.
- Parent commit hash.
- Commit message.
- Branch.
- Changed files.
- Insertions.
- Deletions.

I. GitHub publication

- Actual push command.
- Push outcome.
- Local commit hash.
- Actual remote feature-branch hash.
- Match status.
- Actual remote main hash.
- Branch URL.
- Commit URL.

J. Remote CI verification

- Workflow name.
- Workflow run ID.
- Workflow URL.
- Exact head SHA.
- Run status.
- Final conclusion.
- Required job outcomes.
- Actual test evidence.
- Artifacts.
- Any failures or verification limitations.

K. Delivery baseline

- Approved original productive capacity.
- Original 148-hour forecast.
- S00 allocation.
- Remaining baseline allocation after closure.
- Actual effort if reliably measured.
- Remaining schedule risk.
- Mandatory S01 re-estimation checkpoint.

L. Codex evidence

- Prompt 12 recording.
- Actual model if observable.
- Actual capabilities used.
- Human authorization.
- Evidence files updated.
- Post-publication evidence for later consolidation.

M. Final runtime and Git state

- Current branch.
- Current HEAD.
- Index state.
- Working-tree state.
- Remote feature-branch state.
- Local and remote main preservation.
- Container state.
- Preserved volumes.
- Temporary resource cleanup.

N. Recommended next action

If publication and CI are verified:

Recommend separate human authorization for
integration of the verified S00 feature branch
into main.

If publication or CI remains incomplete:

Recommend the exact next corrective or
verification action.

Do not merge.

Do not begin S01.

## 31. Mandatory stop condition

Stop after returning the final execution report.

Do not merge into main.

Do not push main.

Do not create a pull request.

Do not create a release tag.

Do not deploy publicly.

Do not begin S01.

Do not execute another implementation prompt
automatically.
````

## Official Codex Prompt 12A · Dependency security remediation

````text
# OFFICIAL CODEX PROMPT 12A

Project: QueueNexus
Tagline: Less Waiting. Fairer Queues. Smarter Service.
Challenge: GeeksforGeeks × OpenAI Codex
Stage: 03 — Build
Implementation slice: S00 — Engineering Foundation
Task: Dependency security remediation
Decision: SEC-01
Human authorization: APPROVED

Repository:
https://github.com/shailesh3007/queuenexus

## 1. Objective

Resolve the Connector/J security blocker identified
during Official Codex Prompt 12.

Evaluate and implement MySQL Connector/J 26.10.0,
investigate outstanding security advisories, repeat
all mandatory S00 verification, and prepare a
security-remediated implementation for human review.

Do not stage, commit, push or merge.

Do not begin S01.

Do not mark Stage 3 complete.

## 2. Explicit human authorization

The owner has stated:

"I approve SEC-01: evaluate and implement MySQL
Connector/J 26.10.0, review the November 2026 MySQL
Server security advisories and other applicable
findings, and repeat all mandatory S00 verification.
Preserve the existing baseline unless a further
material change is separately approved. Proceed
with Official Codex Prompt 12A. Do not commit,
push, merge or begin S01."

This authorization permits:

- Repository and source inspection.
- Authoritative security advisory investigation.
- Connector/J 26.10.0 compatibility evaluation.
- A targeted Maven dependency version override.
- Necessary narrow driver-compatibility corrections.
- Dependency and container image downloads.
- Unit and integration testing.
- Populated database migration verification.
- Docker image rebuilding.
- Compose startup and smoke verification.
- Restart, persistence and outage verification.
- Security risk and documentation updates.
- Codex evidence updates.
- Safe cleanup of task-owned resources.

This authorization does not permit:

- Further material dependency upgrades.
- Changing the MySQL Server version without approval.
- Changing Spring Boot or Flyway versions without approval.
- Changing the approved architecture.
- Weakening security controls.
- Disabling required tests.
- Suppressing security warnings to conceal findings.
- Modifying unrelated operating-system configuration.
- Using sudo without separate approval.
- Changing Docker daemon security settings.
- Deleting existing database volumes.
- Git staging, committing, pushing or merging.
- Public deployment.
- S01 or later implementation.

If another material dependency change is necessary,
document the finding and request separate approval.

## 3. Previous execution result

Official Codex Prompt 12 returned:

S00_FINALIZATION_BLOCKED

Reported publication blocker:

CVE-2026-61082 affecting MySQL Connector/J 9.7.0.

The previous review reported that the vulnerable
dependency was resolved and packaged by QueueNexus.

The affected component is used for JDBC communication
with MySQL.

Exploitability in the local loopback demo was not
established.

Do not confuse an affected dependency with confirmed
exploitation of QueueNexus.

Previous local verification:

- Three unit tests passed.
- Twelve MySQL integration tests passed.
- Fifteen total tests passed.
- Zero failures, errors or skips.
- MySQL Server 8.4.13.
- Flyway V1 and V2 passed.
- Populated V1-to-V2 upgrade passed.
- Docker image build passed.
- Compose startup passed.
- Staff authentication passed.
- Restart and persistence passed.
- Outage readiness and recovery passed.

Previous JaCoCo results:

Line coverage:
237 covered, 17 missed, 254 total.
93.31 percent.

Branch coverage:
62 covered, 30 missed, 92 total.
67.39 percent.

These are historical results obtained before the
approved driver remediation.

Do not use them as proof that the replacement driver
works correctly.

## 4. Repository baseline

Expected repository root:

/home/stpl/Desktop/gfgXcodex/queuenexus

Expected branch:

feature/s00-engineering-foundation

Expected HEAD:

36e47012f96f8db756f7e0272a409caeb63a2b25

Expected current state:

- S00 implementation remains uncommitted.
- Prompt 10, 11 and 12 evidence is present.
- Git index is empty.
- No S00 remote feature branch was previously observed.
- Local and remote main remained at the Stage 2 commit.
- Unrelated IDE files remain preserved.
- Original research PDF remains unchanged.

Inspect the actual current state.

The actual observed repository state takes precedence
over historical file counts.

Read AGENTS.md and applicable nested instructions.

Inspect:

- Repository root.
- Current branch.
- Full HEAD commit.
- Git status.
- Staged changes.
- Tracked modifications.
- Untracked files.
- Existing implementation diff.
- Current origin configuration.

Do not overwrite or discard existing work.

If unexpected staged changes exist, report them
and preserve the index.

## 5. Preserve research evidence

The previously verified research PDF SHA-256 was:

d8d08acdc0eb4ebf271df4da3790ad0f9f947fc76a9c06f765b1cefd22c43d98

Identify its actual repository path.

Verify the checksum before and after remediation.

Do not modify or replace the original research PDF.

## 6. Approved architecture and scope

Preserve all approved:

D-01 through D-06.
P-01 through P-09.
C-01 and C-02.
ED-01 through ED-15.

Preserve all 40 approved P0 identifiers and mandatory
release verification gates.

Applicable backlog tasks:

S00-01.
S00-02.

Preserve:

- Java 21.
- Single Spring Boot modular monolith.
- Single Maven project.
- MySQL InnoDB.
- Flyway-controlled migrations.
- Binary UUID representation.
- Shared JPA/JDBC transaction participation.
- Explicit persistence ownership.
- Server-side staff sessions.
- Thymeleaf frontend.
- Docker Compose.
- GitHub Actions verification.

Do not introduce booking, scheduling, ticket dispatch,
fairness, recovery or replay functionality.

## 7. Inspect current dependencies

Read the actual pom.xml and applicable Maven
configuration.

Inspect the effective POM and resolved dependency tree.

Previously reported versions:

Spring Boot:
3.5.16.

Spring Framework:
6.2.19.

Spring Security:
6.5.11.

Hibernate:
6.6.53.Final.

Flyway:
11.7.2.

MySQL Connector/J:
9.7.0.

Tomcat:
10.1.55.

Thymeleaf:
3.1.5.RELEASE.

Bootstrap:
5.3.8.

Testcontainers:
1.21.4.

JaCoCo:
0.8.14.

MySQL Server:
8.4.13.

Confirm actual versions rather than copying the
historical list.

Identify how Connector/J is currently managed.

Determine whether Spring Boot parent properties,
imported BOM dependency management, or an explicit
dependency declaration controls its version.

Inspect the existing packaged artifact where available.

Confirm the reported presence of Connector/J 9.7.0.

## 8. Independently verify CVE-2026-61082

Review authoritative security information.

Starting reference:

https://www.oracle.com/security-alerts/cpujul2026.html

Verify:

- Exact CVE identifier.
- Affected product.
- Affected component.
- Affected version range.
- Published severity.
- Attack prerequisites.
- Potential impact.
- Vendor remediation guidance.
- Whether later advisories supersede or clarify it.

Record the source URL, advisory date and access date.

Do not rely solely on the previous conversation
or Codex execution report.

If authoritative information conflicts with previous
claims, document the discrepancy.

Do not fabricate advisory details.

Do not perform exploit attempts against any system.

This task requires defensive dependency remediation
and applicability analysis, not vulnerability exploitation.

## 9. Evaluate Connector/J 26.10.0

Approved replacement candidate:

com.mysql:mysql-connector-j:26.10.0

Review official documentation, including:

https://dev.mysql.com/doc/relnotes/connector-j/en/news-26-10-0.html

https://dev.mysql.com/doc/connector-j/en/connector-j-versions.html

Verify:

- Artifact availability from the approved repository.
- Official release status.
- Java 21 compatibility.
- MySQL Server 8.4 compatibility.
- JDBC compatibility.
- Relevant release-note changes.
- Authentication compatibility.
- TLS behavior changes.
- Connection property changes.
- Timezone handling changes.
- Binary data handling changes.
- Known security advisories affecting the candidate.

Determine whether authoritative evidence supports
remediation of CVE-2026-61082.

Being outside a reported affected version range is
not equivalent to proof that the candidate has no
known vulnerabilities.

Do not describe Connector/J 26.10.0 as vulnerability-free.

If the candidate is unavailable, incompatible or
affected by a material unresolved vulnerability,
stop the affected remediation and report alternatives.

Do not select another driver version without approval.

## 10. November 2026 MySQL Server advisory review

Review the applicable Oracle security advisory.

Starting reference:

https://www.oracle.com/security-alerts/cspunov2026.html

Verify the actual advisory title, publication date
and relevant MySQL Server entries.

Review the affected-version ranges for MySQL 8.4.13.

Also check whether subsequent authoritative updates
are available as of the actual execution date.

For every potentially applicable material finding,
record:

- CVE identifier.
- Affected component.
- Affected version range.
- Severity and impact.
- Required privileges.
- Network or local access prerequisites.
- Relevant QueueNexus configuration.
- Whether the affected functionality is used.
- Exposure in the local demo.
- Exposure in the intended public deployment.
- Available vendor remediation.
- Remaining uncertainty.
- Proposed disposition.

Classify findings as:

PUBLICATION_BLOCKING

NON_BLOCKING_WITH_DOCUMENTED_RISK

RELEASE_BLOCKING

NOT_APPLICABLE_WITH_EVIDENCE

APPLICABILITY_UNVERIFIED

Do not assume that a private database port eliminates
all vulnerability exposure.

Consider authenticated application connections,
database credentials, internal network access and
future deployment conditions.

Do not dismiss a material issue merely because the
current database is local.

Do not change MySQL Server 8.4.13 during this task.

If a server upgrade is required, provide a separate
owner decision request with the verified patched
version, compatibility implications and required tests.

Do not invent a patched version.

## 11. Other applicable security findings

Review the actual advisory references recorded
during Prompt 12.

Include:

- Reported Spring Boot health-selector advisory.
- Reported Thymeleaf advisory.
- Applicable Spring Framework and Spring Security
  advisories.
- Applicable Tomcat advisories.
- Applicable Hibernate and Flyway advisories.
- Connector/J candidate advisories.
- Material runtime dependency findings.
- Material container base-image findings where
  reliable information is available.

Inspect the actual health endpoint configuration.

Determine whether the affected advisory behavior is
reachable in the current application.

Distinguish:

- Shallow public health status.
- Detailed health component exposure.
- Restricted actuator endpoints.
- Actual application configuration.
- Advisory-specific attack prerequisites.

Do not conclude that HTTP 403 from two actuator
endpoints proves every management endpoint is safe.

Do not introduce a permanent security scanner
without a concrete project requirement.

Existing approved tools or read-only advisory
queries may be used.

If advisory coverage is incomplete, state the
limitation explicitly.

Do not claim comprehensive transitive dependency
or operating-system package security coverage.

If a material additional vulnerability is identified,
record its disposition and request approval for any
required material dependency change.

## 12. Flyway compatibility risk

Prompt 12 reported this exact warning:

"Flyway upgrade recommended: MySQL 8.4 is newer
than this version of Flyway and support has not
been tested. The latest supported version of
MySQL is 8.1."

Previous observations:

- Fresh V1 and V2 migrations passed.
- Hibernate validation passed.
- Populated V1-to-V2 upgrade passed.
- Binary IDs and relationships were preserved.
- Restart found the schema current.

Official support for the exact Flyway 11.7.2 and
MySQL 8.4.13 pairing remains unconfirmed.

Preserve Flyway 11.7.2 initially.

Recheck the warning after the Connector/J change.

Review relevant compatibility and security evidence.

Do not upgrade Flyway merely to suppress the warning.

If a material Flyway upgrade becomes necessary,
request separate owner approval.

## 13. Implement targeted driver remediation

After evaluating the approved candidate, implement
the smallest correct Maven dependency change.

If the actual project uses Spring Boot parent-based
dependency management and the effective POM confirms
the relevant property, a possible implementation is:

<mysql.version>26.10.0</mysql.version>

This is an example, not an instruction to assume
the existing POM structure.

Use the mechanism appropriate to the actual project.

If an explicit dependency-management override is
necessary, document why.

Preserve the existing dependency coordinates:

com.mysql:mysql-connector-j

Preserve the appropriate dependency scope.

Do not introduce a second JDBC driver.

Do not modify unrelated managed dependency versions.

Do not upgrade Spring Boot as a shortcut.

Do not disable Maven checksum verification.

Do not add untrusted artifact repositories.

Document the temporary or maintained nature of the
version override.

Record SEC-01 in the applicable decision log.

## 14. Verify effective dependency resolution

Inspect the effective POM after remediation.

Run an appropriate dependency-tree command, such as:

./mvnw dependency:tree \
  -Dincludes=com.mysql:mysql-connector-j

Verify:

- Connector/J 26.10.0 is actually resolved.
- Connector/J 9.7.0 is absent from the effective
  application dependency graph.
- No conflicting driver versions remain.
- Dependency scope remains appropriate.
- No unexpected material dependency changes occurred.

Inspect any relevant transitive dependency changes
introduced by the replacement driver.

Compare before and after dependency resolution.

Do not assume that editing pom.xml establishes the
actual resolved dependency version.

## 15. Java and Docker environment

Use the existing verified Java 21 installation.

Previously observed:

Java and javac:
21.0.12.1.

Maven Wrapper:
3.3.4.

Maven:
3.9.14.

Docker Desktop:
4.40.0.

Docker Engine:
28.0.4.

Docker Compose:
v2.34.0-desktop.1.

Docker context:
desktop-linux.

Session-local settings:

DOCKER_HOST=unix://${HOME}/.docker/desktop/docker.sock

TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE=/var/run/docker.sock

Verify actual connectivity.

The previous sandbox denied Docker socket access,
and the approved execution path succeeded.

Use the approved execution path where necessary.

Do not bypass sandbox restrictions.

Do not use sudo.

Do not modify socket permissions.

Do not change daemon security settings.

The native Docker socket issue remains undiagnosed.

Preserve the reported Docker Desktop limitations:

- Unconfined seccomp warning.
- Insecure internal registry proxy warning.
- DOCKER_INSECURE_NO_IPTABLES_RAW warning.

Do not claim production hardening.

## 16. Complete Maven regression verification

Inspect the actual integration-test configuration.

Identify the three external database overrides
used by the native MySQL fallback.

Unset only the applicable overrides for the
container-backed verification process.

Do not print secret values.

Run:

TZ=UTC ./mvnw -B -ntp clean verify

Verify from actual evidence:

- Maven runs on Java 21.
- Connector/J 26.10.0 is loaded.
- Testcontainers uses Docker Desktop.
- Ryuk cleanup remains enabled.
- Approved MySQL 8.4.13 container starts.
- Actual database version is confirmed.
- Flyway migrations execute.
- Hibernate validation succeeds.
- All mandatory unit tests execute.
- All mandatory integration tests execute.
- No mandatory tests are skipped.
- All assertions pass.

Do not fall back to native MySQL or H2.

Do not disable integration tests.

Do not weaken assertions.

If driver behavior changes cause a failure, identify
the actual root cause.

Resolve narrow compatibility defects only within
the authorized scope.

Do not weaken authentication or TLS settings to
make the replacement driver work.

## 17. JDBC-specific regression verification

Pay particular attention to behavior potentially
affected by the JDBC driver change.

Verify:

- Connection establishment.
- Database authentication.
- Connection-pool startup.
- Canonical binary UUID round-trip.
- JDBC and JPA binary representation consistency.
- Shared connection and transaction participation.
- Shared rollback across persistence adapters.
- READ COMMITTED isolation.
- Foreign-key enforcement.
- Unique-constraint enforcement.
- Timestamp and UTC handling.
- Connection recovery after database interruption.
- Applicable SQL exception handling.

Inspect existing tests before adding new tests.

Add focused regression assertions if a material
driver-specific behavior is not adequately covered.

Do not introduce unrelated tests merely to increase
coverage statistics.

Do not claim later booking or dispatch concurrency
has been verified.

## 18. Populated migration regression

Repeat the isolated populated V1-to-V2 migration
verification using Connector/J 26.10.0.

Use an isolated MySQL 8.4.13 environment.

Verify:

1. Start a fresh isolated database.
2. Apply V1 using the actual migration.
3. Insert linked synthetic foundational records.
4. Apply V2 using the actual migration.
5. Verify records and relationships are preserved.
6. Verify binary UUIDs are preserved.
7. Verify intended case-sensitive identifier
   collations.
8. Verify applicable uniqueness constraints.
9. Verify Hibernate schema validation.
10. Verify subsequent migration applies zero
    additional migrations.

Do not modify V1 or V2 merely to make the driver
upgrade pass.

Do not use real customer, patient or employer data.

Do not alter an existing user database.

Record the actual migration and driver versions.

## 19. Security foundation regression

Repeat the applicable S00 security checks.

Verify:

- BCrypt cost 12.
- Password hash storage.
- Valid authentication.
- Invalid credential rejection.
- Disabled-account rejection.
- Current account and role validation.
- Counter-grant validation.
- Session fixation protection.
- CSRF enforcement.
- Logout and session invalidation.
- Configured thirty-minute idle timeout.
- Twelve-hour absolute session expiry.
- Production cookie configuration.
- Security headers.
- Restricted actuator access.
- No public staff registration.
- Administrator and operational authority separation.
- Controlled bootstrap behavior.

Use deterministic session-expiry tests.

Do not wait twelve actual hours.

Do not weaken any existing security configuration.

Do not claim a comprehensive penetration test.

## 20. Packaged application verification

Inspect the newly generated application JAR.

Confirm that the packaged dependency includes:

mysql-connector-j-26.10.0.jar

Confirm that it does not include:

mysql-connector-j-9.7.0.jar

Inspect the actual packaged library inventory.

Do not rely exclusively on Maven dependency-tree
output.

Record:

- Packaged application path.
- Packaged Connector/J version.
- Relevant artifact checksum.
- Duplicate-driver inspection result.

Do not publish the artifact.

## 21. Rebuild Docker application image

The previous image contains the old dependency and
cannot serve as final remediation evidence.

Build a new isolated verification image using the
actual Dockerfile and Compose configuration.

Preserve:

- Java 21 build and runtime.
- Non-root application user.
- Maven distribution checksum verification.
- Restricted Docker build context.
- Fixed archive timestamp.
- Documented UTC build behavior.

Use a distinct task-specific Compose project name
where practical.

Record:

- Actual build command.
- Base images and observed identifiers.
- Build result.
- Application image identifier.
- Image size.
- Runtime UID and GID.
- Relevant build warnings.

Inspect the application JAR inside the rebuilt image.

Verify Connector/J 26.10.0 is packaged.

Verify Connector/J 9.7.0 is absent from the rebuilt
application artifact.

Do not claim the complete image is vulnerability-free.

Do not push an image to a registry.

Do not delete previous verification images or volumes.

## 22. Compose startup and smoke verification

Inspect the actual Compose configuration.

Use isolated task-owned services and synthetic
temporary credentials.

Do not overwrite existing .env files.

Do not print credentials.

Verify:

- MySQL 8.4.13 starts.
- MySQL health check passes.
- Rebuilt application starts.
- Application uses Connector/J 26.10.0.
- Flyway migration succeeds.
- Hibernate validation succeeds.
- Application readiness becomes healthy.
- Database is not publicly exposed.
- Landing page returns the expected response.
- Bundled frontend assets are served.
- Staff login page renders.
- Anonymous staff access is rejected or redirected.
- Valid staff authentication works.
- Authenticated workspace renders.
- Administrator view renders.
- Applicable sensitive actuator endpoints remain
  protected.

Use actual configured ports and routes.

Inspect the public health response shape against
the relevant advisory applicability analysis.

Do not expose the application publicly.

## 23. Restart and persistence verification

Using only the isolated task-owned environment:

- Restart the application.
- Verify persisted foundational data remains.
- Verify Flyway does not reapply existing migrations.
- Verify bootstrap does not duplicate accounts.
- Verify bootstrap does not overwrite existing
  passwords.
- Verify existing configuration remains intact.
- Verify the original working staff password remains
  valid.
- Verify readiness recovers.

Where applicable, recreate the application container
without deleting its database volume.

Verify database restart persistence.

Do not describe persistent-volume behavior as
verified backup restoration.

Actual backup restoration remains a later mandatory
release gate.

## 24. Database outage and recovery verification

Using only the isolated verification database:

1. Confirm normal readiness and liveness.
2. Stop the task-owned database.
3. Verify readiness reports unavailable.
4. Verify liveness remains appropriate.
5. Restore the task-owned database.
6. Verify readiness recovers.
7. Verify persisted data remains.
8. Verify staff authentication works again.

Expected historical behavior:

Normal:
Readiness 200 / UP.
Liveness 200 / UP.

Database outage:
Readiness 503 / DOWN.
Liveness 200 / UP.

Recovered:
Readiness 200 / UP.
Liveness 200 / UP.

Record actual observations rather than copying
expected results.

Investigate any driver-related connection recovery
regression.

Do not stop unrelated databases.

## 25. Final test and coverage reporting

Inspect actual Surefire and Failsafe reports.

Report:

- Unit-test count.
- Integration-test count.
- Security-related test count.
- Total tests.
- Failures.
- Errors.
- Skipped tests.
- Actual MySQL version.
- Actual Connector/J version.

Security-related tests may overlap with other
categories.

Do not double-count them.

Inspect actual JaCoCo reports.

Report:

- Covered lines.
- Missed lines.
- Total lines.
- Line coverage percentage.
- Covered branches.
- Missed branches.
- Total branches.
- Branch coverage percentage.

Do not fabricate coverage values.

Do not claim scheduling-engine coverage.

Run final complete applicable verification after
the last runtime-affecting modification.

## 26. Security findings and risk disposition

Prepare a consolidated findings table.

For each material finding, include:

- Finding identifier.
- CVE identifier where applicable.
- Affected component.
- Current version.
- Authoritative source.
- Affected-version evidence.
- QueueNexus applicability.
- Severity.
- Local exposure.
- Intended deployment exposure.
- Remediation.
- Verification result.
- Remaining uncertainty.
- Publication or release disposition.
- Owner decision required.

At minimum, include:

- CVE-2026-61082.
- Applicable November 2026 MySQL Server findings.
- Reported Spring Boot health-selector finding.
- Reported Thymeleaf finding.
- Flyway compatibility warning.
- Docker Desktop security limitations.
- Incomplete transitive advisory coverage.

Do not assign unsupported CVE identifiers or
severity scores.

Do not treat every advisory as automatically
applicable.

Do not dismiss a finding without evidence.

Distinguish a confirmed remediation from a
risk acceptance.

The owner has not authorized acceptance of
additional material security risks.

If a new publication-blocking finding remains,
the final verdict must remain blocked even if
the Connector/J remediation succeeds.

## 27. CI workflow consistency

Inspect the existing GitHub Actions workflow.

Verify that the approved dependency override
will be used by the normal CI build.

Preserve:

- Java 21.
- Maven Wrapper.
- Full Maven verification.
- Real MySQL Testcontainers.
- Pinned actions.
- Read-only repository permissions.
- Test and coverage artifacts.
- No deployment step.

Do not change workflow triggers unnecessarily.

Do not claim remote CI passed.

Remote CI remains pending because no S00
implementation commit has been published.

## 28. Documentation updates

Update the applicable existing repository
documentation with actual findings.

Include:

- Approved SEC-01 decision.
- Previous affected Connector/J version.
- Approved replacement version.
- Maven override rationale.
- Authoritative advisory references.
- Compatibility verification.
- Actual regression results.
- Packaged artifact verification.
- Docker image verification.
- Remaining security findings.
- Flyway compatibility limitation.
- Any required owner decisions.

Update the risk register and open questions
where appropriate.

Preserve historical findings and prior failed
verification results.

Do not rewrite history to imply the vulnerable
dependency was never present.

Do not mark publication complete.

Do not mark Stage 3 complete.

## 29. Codex evidence

Append Official Codex Prompt 12A verbatim to
the applicable prompt evidence file.

Update:

evidence/03-build/CODEX_PROMPTS.md
evidence/03-build/CODEX_USAGE.md
evidence/03-build/DECISION_LOG.md
evidence/03-build/STAGE_SUMMARY.md

Use actual repository conventions if filenames
differ.

Record:

- Human SEC-01 approval.
- Prompt 12 blocked verdict.
- Actual advisory research.
- Source URLs and access dates.
- Actual dependency changes.
- Before-and-after resolved versions.
- Actual commands executed.
- Actual test results.
- Actual migration verification.
- Actual packaged artifact inspection.
- Actual Docker image verification.
- Actual restart and outage results.
- Remaining findings.
- Actual model identifier only if observable.
- Actual capabilities used.
- Actual Git state.

Do not fabricate execution time, token counts,
model identifiers or productivity savings.

## 30. Delivery baseline

Preserve the approved baseline:

Submission deadline:
December 31, 2026.

Original productive capacity:
150.4 hours.

Original forecast:
148 hours.

S00 allocation:
12 hours.

Nominal original contingency:
2.4 hours.

Unvalidated optimization target:
135 hours.

Remaining baseline allocation after S00 closure:
136 hours.

The previously proposed remediation estimate of
80 to 150 minutes is not measured effort.

Record actual productive effort only if reliable
measurement exists.

Do not assume the original contingency remains
fully available.

Do not silently reduce P0 requirements.

Retain the mandatory S01 re-estimation checkpoint.

Security and correctness gates must not be weakened
to protect the schedule.

## 31. Final source and Git review

Inspect all changes introduced by Prompt 12A.

Verify:

- Targeted dependency remediation only.
- No unauthorized material dependency upgrades.
- No S01 implementation.
- No unrelated refactoring.
- No real credentials.
- No generated artifacts intended for Git.
- No confidential employer information.
- Research PDF unchanged.
- Existing IDE files preserved.
- Existing implementation work preserved.

Run:

git diff --check

Inspect new and modified files.

Perform common secret-pattern screening.

Do not describe this screening as a comprehensive
security audit.

Confirm the Git index remains empty.

Do not stage any file.

Do not commit.

Do not push.

Do not merge.

## 32. Runtime cleanup

Stop only task-owned verification resources.

Preserve existing database volumes.

Preserve previous verification images.

Do not execute:

docker system prune
docker volume prune
docker compose down -v

Do not stop Docker Desktop.

Do not stop unrelated containers.

Remove temporary verification credentials and
temporary files where safe.

Report:

- Application runtime state.
- Container state.
- Preserved volumes.
- Preserved images.
- Remaining task-owned resources.

## 33. Required final verdict

Return exactly one primary verdict:

S00_SECURITY_REMEDIATED_PENDING_PUBLICATION_REVIEW

S00_DRIVER_REMEDIATED_ADDITIONAL_SECURITY_BLOCKER

S00_SECURITY_REMEDIATION_VERIFICATION_INCOMPLETE

S00_SECURITY_REMEDIATION_BLOCKED

Use:

S00_SECURITY_REMEDIATED_PENDING_PUBLICATION_REVIEW

only if:

- Connector/J 26.10.0 is successfully resolved.
- Authoritative evidence supports remediation
  of the identified Connector/J vulnerability.
- Connector/J 9.7.0 is absent from the final
  packaged application and rebuilt image.
- All mandatory local verification passes.
- Populated migration verification passes.
- Docker image rebuild passes.
- Compose smoke verification passes.
- Restart and outage verification passes.
- Applicable security findings have been reviewed.
- No material publication-blocking finding remains.
- Documentation and evidence are accurate.
- No unauthorized Git operation occurred.

Use:

S00_DRIVER_REMEDIATED_ADDITIONAL_SECURITY_BLOCKER

if the approved driver remediation succeeds but
another material security finding prevents safe
publication.

Use:

S00_SECURITY_REMEDIATION_VERIFICATION_INCOMPLETE

if the candidate is implemented but required
verification or material applicability analysis
remains incomplete.

Use:

S00_SECURITY_REMEDIATION_BLOCKED

if the candidate is unavailable, incompatible,
materially vulnerable or cannot be safely
implemented within the approved scope.

Do not claim complete application security.

Do not claim publication or CI success.

## 34. Required final execution report

Return a structured report containing:

A. Executive summary
- Primary verdict.
- Connector/J remediation status.
- Local verification status.
- Additional blockers.

B. Repository baseline
- Repository root.
- Branch.
- Starting and final HEAD.
- Initial and final Git state.

C. Advisory verification
- CVE-2026-61082 findings.
- Authoritative references.
- Candidate remediation evidence.
- November MySQL Server advisory findings.
- Other applicable security findings.

D. Dependency remediation
- Previous resolved version.
- New resolved version.
- Maven override mechanism.
- Files changed.
- Relevant transitive changes.
- Compatibility findings.

E. Packaged artifact verification
- Actual packaged driver.
- Absence of previous driver.
- Application artifact checksum.
- Rebuilt image inspection.

F. Maven verification
- Commands executed.
- Java and Maven versions.
- Unit tests.
- Integration tests.
- Security-related tests.
- Failures, errors and skips.
- Actual coverage.

G. Database verification
- MySQL version.
- JDBC driver version.
- Binary UUID verification.
- Shared transactions.
- Rollback.
- Isolation.
- Constraints.
- Populated migration results.

H. Docker verification
- Build command.
- New image identifier.
- Image size.
- Runtime user.
- Compose startup.
- Health and authentication results.

I. Operational verification
- Restart results.
- Persistence results.
- Bootstrap results.
- Outage results.
- Recovery results.

J. Consolidated security findings
- Confirmed remediations.
- Non-blocking residual risks.
- Publication blockers.
- Release blockers.
- Unverified applicability.
- Owner decisions required.

K. Documentation and evidence
- SEC-01 recording.
- Prompt 12A recording.
- Actual capabilities used.
- Actual model if observable.
- Updated files.

L. Delivery status
- Original baseline.
- Actual effort if measured.
- Schedule risks.
- S01 re-estimation checkpoint.

M. Final Git and runtime state
- Branch.
- HEAD.
- Index state.
- Working-tree changes.
- Research PDF checksum.
- Runtime cleanup.
- Preserved volumes and images.

N. Recommended next action
- If remediation is complete, recommend separate
  authorization for Prompt 12B publication.
- If another material finding remains, present a
  separate owner decision request.
- If verification is incomplete, identify the
  exact remaining verification action.

## 35. Mandatory stop condition

Stop after returning the final execution report.

Do not stage.
Do not commit.
Do not push.
Do not merge.
Do not begin S01.
Do not deploy publicly.
Do not automatically execute Prompt 12B.
````

## Official Codex Prompt 12A.1 · Complete interrupted security verification

````text
# OFFICIAL CODEX PROMPT 12A.1

Project: QueueNexus
Tagline: Less Waiting. Fairer Queues. Smarter Service.
Challenge: GeeksforGeeks × OpenAI Codex
Stage: 03 — Build
Implementation slice: S00 — Engineering Foundation
Task: Complete interrupted security verification
Decision: SEC-01
Authorization: Continuation of approved Prompt 12A

Repository:
https://github.com/shailesh3007/queuenexus

## 1. Objective

Complete the mandatory S00 verification interrupted
during Official Codex Prompt 12A by a Docker Desktop
HTTP 500 API failure.

Preserve the implemented Connector/J 26.10.0
remediation and all approved architectural decisions.

Reuse valid previous verification evidence where
the relevant source, configuration, dependencies
and artifacts remain demonstrably unchanged.

Complete every outstanding mandatory verification
gate before recommending publication.

Do not stage, commit, push or merge.

Do not begin S01.

## 2. Authorization boundaries

This task continues the existing SEC-01 authorization.

Permitted:

- Repository and artifact inspection.
- Docker connectivity verification.
- Patched MySQL image verification.
- Isolated populated migration verification.
- Compose startup and smoke verification.
- Staff authentication verification.
- Restart and persistence verification.
- Database outage and recovery verification.
- Applicable regression testing.
- Security advisory disposition review.
- Narrow S00 defect correction within SEC-01.
- Documentation and evidence updates.
- Safe cleanup of task-owned resources.

Not permitted:

- Further material dependency upgrades.
- Changing the approved MySQL Server baseline.
- Changing Spring Boot or Flyway versions.
- Changing approved architecture.
- Weakening security controls.
- Disabling required tests.
- Changing Docker daemon security settings.
- Deleting existing database volumes.
- Staging or committing files.
- Pushing or merging branches.
- Public deployment.
- S01 or later implementation.

Request separate owner approval for any material
change outside the existing SEC-01 authorization.

## 3. Previous execution result

Official Codex Prompt 12A returned:

S00_SECURITY_REMEDIATION_VERIFICATION_INCOMPLETE

Successfully completed:

- Connector/J 9.7.0 replaced with 26.10.0.
- Effective POM confirmed the intended override.
- Dependency-tree comparison completed.
- No unrelated managed dependency changes reported.
- Three unit tests passed.
- Twelve MySQL integration tests passed.
- Ten security-related tests included in those totals.
- Zero failures, errors or skips.
- Fresh V1 and V2 migrations passed.
- Hibernate validation passed.
- Binary UUID verification passed.
- Shared JPA/JDBC transaction verification passed.
- Shared rollback verification passed.
- READ COMMITTED isolation verified.
- Database constraints verified.
- Application-context restart verification passed.
- Bootstrap retention verified.
- Application image rebuilt.
- Host and image JAR checksums matched.
- Old Connector/J version absent from the final JAR.

Previous JaCoCo results:

Line coverage:
237 covered, 17 missed, 254 total.
93.31 percent.

Branch coverage:
62 covered, 30 missed, 92 total.
67.39 percent.

Outstanding verification:

- Populated V1-to-V2 migration with the new driver.
- Compose startup and smoke checks.
- Containerized staff authentication.
- Application restart and recreation.
- Database persistence.
- Database outage and recovery.
- Final security disposition.

The previous Docker Desktop failure prevented
these checks from completing.

Do not describe incomplete checks as passed.

## 4. Owner-performed Docker recovery

After Prompt 12A, the owner confirmed the Docker
Desktop API failure from a normal terminal.

The owner restarted Docker Desktop using:

systemctl --user restart docker-desktop

The subsequent command succeeded:

docker --context desktop-linux info

Observed environment:

Docker client:
28.0.4.

Docker server:
28.0.4.

Docker Compose:
2.34.0-desktop.1.

Docker context:
desktop-linux.

Docker Desktop VM:
8 CPUs.
3.675 GiB memory.

The owner verified the preserved application image:

docker --context desktop-linux image inspect \
  queuenexus-12a-etnvnqan-app \
  --format '{{.Id}}'

Observed image identifier:

sha256:c9dfbce161afd21619dcc48d8c37e31e17c3e10140adccbea87450b4bb325021

The identifier exactly matched Prompt 12A.

The owner confirmed these volumes remain present:

queuenexus-p11_mysql-data

queuenexus-recheck-akcwgmbc_mysql-data

The owner successfully removed the temporary
extraction container:

docker --context desktop-linux rm \
  queuenexus-12a-etnvnqan-jar

The owner successfully executed:

docker --context desktop-linux run --rm hello-world

Observed result:

Hello from Docker!
This message shows that your installation appears
to be working correctly.

Record these as owner-performed recovery actions,
not actions performed by Codex.

The exact root cause of the original Docker Desktop
failure remains undiagnosed.

## 5. Repository baseline verification

Expected repository root:

/home/stpl/Desktop/gfgXcodex/queuenexus

Expected branch:

feature/s00-engineering-foundation

Expected HEAD:

36e47012f96f8db756f7e0272a409caeb63a2b25

Expected state:

- S00 implementation remains uncommitted.
- SEC-01 remediation remains uncommitted.
- Git index is empty.
- No S00 feature-branch publication occurred.
- No remote CI execution occurred.
- S01 has not started.

Read AGENTS.md and applicable nested instructions.

Inspect the actual:

- Repository root.
- Branch.
- HEAD.
- Git status.
- Git index.
- Tracked modifications.
- Untracked files.
- Current implementation diff.
- Relevant evidence files.

The actual observed state takes precedence over
historical file counts.

Do not overwrite existing work.

If unexpected staged changes or conflicting
modifications exist, report them before proceeding.

## 6. Preserve the approved baseline

Preserve all approved:

D-01 through D-06.
P-01 through P-09.
C-01 and C-02.
ED-01 through ED-15.

Preserve all 40 approved P0 identifiers.

Applicable backlog tasks:

S00-01.
S00-02.

Preserve:

- Java 21.
- Spring Boot modular monolith.
- Single Maven project.
- MySQL InnoDB.
- Flyway migrations.
- Binary UUID representation.
- Shared JPA/JDBC transactions.
- Staff session security.
- Thymeleaf frontend.
- Docker Compose.
- GitHub Actions verification.

Do not implement booking, ticket dispatch,
fairness, recovery or comparative replay.

## 7. Research PDF preservation

Expected original research PDF SHA-256:

d8d08acdc0eb4ebf271df4da3790ad0f9f947fc76a9c06f765b1cefd22c43d98

Identify the actual PDF path.

Verify its checksum before and after the task.

Do not modify or replace the PDF.

Preserve unrelated IDE files.

## 8. Docker environment verification

Verify actual Docker connectivity from Codex.

Use the existing Docker Desktop environment.

Session-local settings:

DOCKER_HOST=unix://${HOME}/.docker/desktop/docker.sock

TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE=/var/run/docker.sock

Use the approved execution path where sandbox
approval is required.

Do not bypass sandbox restrictions.

Verify:

- Docker server responds.
- Docker Compose responds.
- Container execution is available.
- Required images are accessible.
- Existing verification volumes remain present.

Preserve the previously reported warnings:

- Unconfined seccomp profile.
- Insecure internal registry proxy.
- DOCKER_INSECURE_NO_IPTABLES_RAW.

The native Docker socket issue remains undiagnosed.

Do not change daemon configuration.

Do not restart Docker Desktop automatically.

If Docker connectivity fails again, collect relevant
sanitized diagnostic information and stop the
affected verification.

Do not repeatedly restart or reset the environment.

## 9. Verify previous remediation integrity

Inspect the actual pom.xml and effective POM.

Confirm that SEC-01 still resolves:

com.mysql:mysql-connector-j:26.10.0

Confirm that Connector/J 9.7.0 is absent from the
effective application dependency graph.

Previously reported override:

mysql.version = 26.10.0

Verify the actual implementation.

Confirm that no unrelated material dependency
changes occurred after Prompt 12A.

Inspect the relevant application source,
configuration, migration and test files.

Determine whether the previous Maven verification
remains valid for the current source.

Do not assume unchanged source solely because
HEAD is unchanged; the implementation is uncommitted.

Use available checksums, recorded diffs, build
evidence and artifact inspection.

If source equivalence cannot be established,
repeat the full mandatory Maven verification.

## 10. Verify preserved application artifact

Previously built image:

queuenexus-12a-etnvnqan-app

Expected image identifier:

sha256:c9dfbce161afd21619dcc48d8c37e31e17c3e10140adccbea87450b4bb325021

Previously reported image size:

353993313 bytes.

Expected runtime UID:GID:

10001:10001.

Previously reported host and image JAR SHA-256:

15f6e13d66f82c5cbb381a4247cbe351a5ac5713ab9f828b66a04acaea8f7e5c

Verify actual image identity.

Inspect the packaged JAR using a safe,
bounded extraction or inspection method.

Confirm:

- Exactly one MySQL JDBC driver is packaged.
- mysql-connector-j-26.10.0.jar is present.
- mysql-connector-j-9.7.0.jar is absent.
- The application image matches the reviewed source
  or demonstrably valid prior build evidence.
- The runtime user remains non-root.

If the image is missing, differs unexpectedly,
or cannot be associated with the current source,
rebuild it using the approved Dockerfile.

Do not rebuild unnecessarily if the verified
artifact remains valid.

If extracting through a temporary container,
remove only that task-owned container afterward.

Do not remove the application image.

## 11. Reconfirm patched MySQL image

Prompt 12A reported:

mysql:8.4.13

and:

mysql:8.4.13.1

resolved to the same official image digest.

The observed installed package was:

mysql-community-server-minimal-8.4.13.1-1.el9.x86_64

SQL and binary version output reported 8.4.13.

The previous review concluded that the patched RPM
resolved the applicable November 2026 findings for
the observed image.

Reconfirm this conclusion using actual evidence.

Inspect:

- Configured MySQL image reference.
- Local image identifier.
- Repository digest.
- Platform-specific image identity.
- Actual installed server package.
- Package owning the native client.
- Actual server version.
- Relevant official patch-release documentation.

Verify the exact package version in the image
used for the remaining tests.

Do not rely solely on the Docker tag.

Do not rely solely on SELECT VERSION().

Record the actual digest in the security evidence.

Confirm whether the configured tag currently
resolves to the expected patched official image.

If the image is unpatched or its security status
cannot be established, stop affected verification
and report the finding.

Do not silently change the configured MySQL version.

Do not introduce a permanent digest pin without
separate approval if it materially changes the
approved configuration.

Using the verified digest for isolated test execution
is permitted where necessary to ensure artifact
identity, provided the distinction from the normal
Compose configuration is documented.

## 12. Security advisory disposition review

Preserve the actual Prompt 12A advisory findings.

Review the recorded authoritative references.

At minimum, reassess:

- CVE-2026-61082.
- Applicable November MySQL Server findings.
- Spring Boot health-selector advisory.
- Thymeleaf advisory.
- Relevant Java runtime findings.
- Flyway compatibility warning.
- Docker Desktop security limitations.

Verify that Connector/J 26.10.0 remains an
appropriate remediation for the identified CVE.

Verify that the actual MySQL image used for this
task contains the patched server package.

For the Spring Boot health-selector advisory,
inspect actual configuration and observed responses.

The previous review reported:

- Shallow public health status.
- Health details disabled.
- No custom protected health groups.

Do not assume those conditions alone establish
non-applicability.

Compare the actual configuration and reachable
behavior with the advisory prerequisites.

Do not perform destructive or external exploitation.

Distinguish:

- Confirmed remediation.
- Configuration-based mitigation.
- Demonstrated non-applicability.
- Residual risk.
- Publication-blocking finding.
- Release-blocking finding.
- Unverified applicability.

Do not accept a new material security risk on
behalf of the owner.

If authoritative information has changed or a
material finding remains unresolved, report it.

Do not claim comprehensive dependency or
operating-system package security coverage.

## 13. Retain or repeat Maven verification

Prompt 12A already passed:

TZ=UTC ./mvnw -B -ntp clean verify

Observed environment:

Java:
21.0.12.1.

Maven:
3.9.14.

Connector/J:
26.10.0.

MySQL:
8.4.13.

Testcontainers:
Docker Desktop with Ryuk enabled.

All three external integration database overrides
were unset.

The reported result was:

3 unit tests.
12 integration tests.
15 total tests.
0 failures.
0 errors.
0 skips.

Inspect available reports and current source.

Retain these results only if they remain valid
for the exact implementation and dependencies.

Repeat the complete Maven suite if:

- Runtime-affecting source changed.
- Dependency configuration changed.
- Migration files changed.
- Test configuration changed.
- Relevant source equivalence is uncertain.
- The verified MySQL image differs materially.
- Existing verification evidence is insufficient.
- A new defect correction is introduced.

If rerunning, use real MySQL Testcontainers.

Do not fall back to native MySQL or H2.

Do not disable Ryuk.

Do not skip required tests.

Clearly distinguish fresh results from retained
Prompt 12A evidence.

## 14. Complete populated migration verification

This is a mandatory outstanding gate.

Use a fresh isolated MySQL environment containing
the verified patched server package.

Use Connector/J 26.10.0 for migration execution.

Verify:

1. Start the isolated database.
2. Confirm the actual server package and version.
3. Apply the original V1 migration.
4. Insert linked synthetic foundational records.
5. Record relevant binary UUIDs and relationships.
6. Apply the original V2 migration.
7. Verify the records remain intact.
8. Verify binary UUIDs remain unchanged.
9. Verify foreign-key relationships remain intact.
10. Verify the three identifier columns acquire
    the intended case-sensitive collations.
11. Verify applicable uniqueness constraints.
12. Verify Hibernate schema validation.
13. Run the subsequent migration check.
14. Confirm zero additional migrations are applied.

Record actual:

- Flyway version.
- JDBC driver version.
- MySQL package and version.
- Migration history.
- Synthetic record verification.
- Collation verification.
- Constraint verification.

Do not alter existing user databases.

Do not modify V1 or V2 merely to make this
verification pass.

Do not use real customer, patient or employer data.

## 15. Prepare isolated Compose verification

Use a distinct task-owned Compose project name.

Suggested project name:

queuenexus-p12a1

Verify that the name does not conflict with
existing resources.

Inspect the actual Compose configuration.

Use temporary synthetic credentials.

Do not overwrite an existing .env file.

Do not print secret values.

Preserve:

queuenexus-p11_mysql-data

queuenexus-recheck-akcwgmbc_mysql-data

Do not attach existing verification volumes to
a fresh migration test.

Use a new isolated task-owned database volume.

Verify the intended application image and
patched MySQL image before startup.

Reuse the preserved verified application image
through an isolated Compose override if necessary.

Do not silently substitute a different image.

Record any temporary override and ensure it
does not become an unintended repository change.

## 16. Complete Compose startup verification

Start only the isolated task-owned services.

Verify:

- MySQL container starts.
- MySQL health check passes.
- Actual MySQL package is patched.
- Application container starts.
- Actual application image identifier matches
  the verified remediated image.
- Connector/J 26.10.0 is used.
- Flyway V1 and V2 execute on the fresh schema.
- Hibernate schema validation succeeds.
- Application health becomes ready.
- Runtime UID:GID remains 10001:10001.
- Database is not publicly exposed.
- Application exposure remains local-only.

Use bounded startup waits.

If startup fails, inspect relevant sanitized logs.

Do not report healthy services solely because
container creation succeeded.

## 17. Complete HTTP smoke verification

Use actual configured ports and routes.

Verify:

- Landing page.
- Bundled CSS and frontend assets.
- Staff login page.
- Anonymous staff access restriction.
- Valid staff authentication.
- Authenticated workspace.
- Administrator view.
- Administrator and operational-role separation.
- Relevant invalid authentication behavior.
- CSRF protection.
- Restricted actuator endpoints.
- Public health response shape.

Record actual HTTP status codes.

Where applicable, verify the expected redirects.

Do not print passwords, cookies, CSRF tokens,
authorization headers or other credentials.

Inspect public health behavior in relation to
the reported Spring Boot advisory.

Verify production-profile cookie and header
behavior using applicable existing checks.

Do not claim production TLS deployment has
been verified.

## 18. Complete restart and persistence checks

Using only the isolated Compose environment:

1. Record relevant persisted synthetic state.
2. Restart the application container.
3. Verify application readiness.
4. Verify existing staff authentication.
5. Verify foundational configuration remains.
6. Verify Flyway does not reapply migrations.
7. Verify bootstrap does not duplicate accounts.
8. Recreate the application with a changed
   synthetic bootstrap password.
9. Verify the original working password remains.
10. Verify bootstrap does not overwrite existing
    password hashes.
11. Verify provisioning audit history remains.
12. Restart the isolated database.
13. Verify application recovery and persistence.

Confirm the relevant records and counts using
actual database queries.

Do not expose password hashes or credentials
in the final report.

Do not claim backup restoration has passed.

Backup restoration remains a separate later gate.

## 19. Complete database outage verification

Using only the isolated task-owned environment:

1. Confirm normal readiness and liveness.
2. Stop the task-owned MySQL service.
3. Observe readiness during database outage.
4. Observe liveness during database outage.
5. Restore the task-owned MySQL service.
6. Wait for database health using a bounded period.
7. Verify application readiness recovery.
8. Verify liveness remains appropriate.
9. Verify persisted synthetic state.
10. Verify staff authentication works again.

Expected historical observations:

Normal:
Readiness HTTP 200 / UP.
Liveness HTTP 200 / UP.

Database outage:
Readiness HTTP 503 / DOWN.
Liveness HTTP 200 / UP.

Recovered:
Readiness HTTP 200 / UP.
Liveness HTTP 200 / UP.

Record actual observations.

Investigate any JDBC connection-pool recovery
regression.

Do not stop unrelated containers.

## 20. Flyway compatibility limitation

The existing Flyway 11.7.2 warning is:

"Flyway upgrade recommended: MySQL 8.4 is newer
than this version of Flyway and support has not
been tested. The latest supported version of
MySQL is 8.1."

Record whether this warning persists.

Distinguish:

- Successful observed migration behavior.
- Successful populated upgrade behavior.
- Successful restart validation.
- Officially documented compatibility.

Do not infer official support from passing tests.

Preserve Flyway 11.7.2 unless a material issue
requires a separate owner decision.

Do not suppress the warning merely to improve
the final report.

## 21. Defect handling

If any verification fails:

- Record the exact observed failure.
- Identify the affected verification gate.
- Investigate the actual root cause.
- Distinguish infrastructure failures from
  application or dependency defects.
- Correct only narrow issues within SEC-01.
- Record affected files.
- Repeat all applicable regression checks.

Do not perform speculative refactoring.

Do not introduce another dependency upgrade.

Do not weaken security configuration.

Do not remove required assertions.

If a material change is necessary, stop the
affected work and request owner approval.

## 22. Final security findings table

Consolidate the actual findings.

For each material finding, report:

- Finding identifier.
- CVE identifier where applicable.
- Affected component.
- Actual current version.
- Authoritative source.
- Applicability evidence.
- Remediation or mitigation.
- Verification result.
- Remaining uncertainty.
- Publication disposition.
- Release disposition.
- Owner decision required.

Include at minimum:

CVE-2026-61082.
November MySQL Server findings.
Spring Boot health-selector advisory.
Thymeleaf advisory.
Flyway compatibility warning.
Docker Desktop security warnings.
Incomplete transitive dependency coverage.
Incomplete OS package advisory coverage.

Do not describe QueueNexus as vulnerability-free.

Do not recommend publication if a material
publication-blocking finding remains unresolved.

## 23. Documentation and Codex evidence

Update applicable repository documentation.

Record the actual final SEC-01 verification results.

Append Official Codex Prompt 12A.1 verbatim.

Update:

evidence/03-build/CODEX_PROMPTS.md
evidence/03-build/CODEX_USAGE.md
evidence/03-build/DECISION_LOG.md
evidence/03-build/STAGE_SUMMARY.md

Use actual repository conventions if paths differ.

Record:

- Prompt 12A incomplete verdict.
- Original Docker Desktop HTTP 500 failure.
- Owner-performed Docker Desktop restart.
- Owner-performed resource preservation checks.
- Owner-performed extraction-container cleanup.
- Owner-performed hello-world execution.
- Actual Codex Docker connectivity checks.
- Retained versus fresh verification evidence.
- Actual application image identifier.
- Actual MySQL image digest and patched package.
- Populated migration verification.
- Compose startup and HTTP checks.
- Restart and persistence checks.
- Database outage and recovery checks.
- Final security findings and dispositions.
- Actual capabilities used.
- Actual model identifier only if observable.
- Remaining release gates.

Do not erase historical failures.

Do not fabricate effort, token counts,
model identifiers or verification results.

Do not record publication or CI success.

## 24. Delivery baseline preservation

Preserve:

Submission deadline:
December 31, 2026.

Original gross availability:
188 hours.

Original productive capacity:
150.4 hours.

Original implementation forecast:
148 hours.

S00 allocation:
12 hours.

Original nominal contingency:
2.4 hours.

Unvalidated optimization target:
135 hours.

Remaining baseline allocation after S00 closure:
136 hours.

Actual productive effort remains unmeasured
unless reliable measurements exist.

Do not assume the original contingency remains
available.

Retain the mandatory S01 re-estimation checkpoint.

Do not weaken security or correctness gates
to protect the schedule.

## 25. Runtime cleanup

Stop and remove only task-owned verification
containers and networks.

Preserve all database volumes.

Preserve previous verification images.

Preserve the remediated application image.

Do not execute:

docker system prune
docker volume prune
docker compose down -v

Do not stop Docker Desktop.

Do not remove Expense Tracker, Kafka, ZooKeeper
or other unrelated resources.

Remove temporary verification credentials
and temporary files where safe.

Confirm that the old extraction container:

queuenexus-12a-etnvnqan-jar

is absent following the owner's cleanup.

Do not attempt to remove it again if it is absent.

Record any remaining task-owned resources.

## 26. Final Git verification

Inspect the final working tree.

Verify:

- SEC-01 remains correctly implemented.
- No unauthorized dependency changes.
- No S01 implementation.
- No unrelated refactoring.
- No real credentials.
- No generated build artifacts intended for Git.
- No confidential employer information.
- Research PDF unchanged.
- IDE files preserved.

Run:

git diff --check

Perform applicable common secret-pattern screening.

Do not describe this as a comprehensive
security audit.

Confirm:

- Current branch remains
  feature/s00-engineering-foundation.
- HEAD remains unchanged unless unexpected
  external activity is observed.
- Git index remains empty.
- No commit was created.
- No push occurred.
- No merge occurred.

Do not stage any file.

## 27. Required final verdict

Return exactly one primary verdict.

S00_SECURITY_REMEDIATED_PENDING_PUBLICATION_REVIEW

S00_DRIVER_REMEDIATED_ADDITIONAL_SECURITY_BLOCKER

S00_SECURITY_REMEDIATION_VERIFICATION_INCOMPLETE

S00_SECURITY_REMEDIATION_BLOCKED

Use:

S00_SECURITY_REMEDIATED_PENDING_PUBLICATION_REVIEW

only when:

- Connector/J 26.10.0 remediation remains valid.
- Previous vulnerable driver is absent.
- Mandatory Maven verification remains valid.
- Patched MySQL image is verified.
- Populated V1-to-V2 migration passes.
- Application image verification passes.
- Compose startup passes.
- HTTP smoke checks pass.
- Authentication checks pass.
- Restart and persistence checks pass.
- Database outage and recovery checks pass.
- No material publication-blocking security
  finding remains.
- Documentation and evidence are accurate.
- No unauthorized Git operations occurred.

Use:

S00_DRIVER_REMEDIATED_ADDITIONAL_SECURITY_BLOCKER

when the driver remediation is successful but
another material security issue blocks publication.

Use:

S00_SECURITY_REMEDIATION_VERIFICATION_INCOMPLETE

when required verification or material advisory
applicability analysis remains incomplete.

Use:

S00_SECURITY_REMEDIATION_BLOCKED

when the approved remediation cannot be safely
maintained or verified within its authorized scope
because of a material implementation or
dependency issue.

Do not claim publication or CI success.

## 28. Required final execution report

Return a structured report containing:

A. Executive summary
- Primary verdict.
- Docker recovery status.
- SEC-01 status.
- Remaining blockers.

B. Repository baseline
- Repository root.
- Branch.
- Starting and final HEAD.
- Initial and final Git state.

C. Environment recovery
- Owner-performed recovery actions.
- Actual Codex connectivity checks.
- Remaining environment limitations.

D. Dependency and artifact verification
- Effective Connector/J version.
- Packaged driver inventory.
- Application JAR checksum.
- Application image identifier.
- Runtime UID:GID.
- Retained or rebuilt artifact status.

E. MySQL security verification
- Configured image reference.
- Actual image identifier and digest.
- Actual server package.
- Actual native client package.
- SQL server version.
- November advisory disposition.

F. Maven verification
- Retained or fresh evidence.
- Source-equivalence basis.
- Actual test counts.
- Failures, errors and skips.
- Coverage results.

G. Populated migration verification
- V1 execution.
- Synthetic record insertion.
- V2 execution.
- Binary UUID preservation.
- Relationship preservation.
- Collation verification.
- Constraints.
- Hibernate validation.
- Subsequent migration result.

H. Compose and HTTP verification
- Actual Compose project.
- Application and database image identities.
- Service health.
- HTTP status codes.
- Staff authentication.
- Security configuration observations.

I. Operational verification
- Restart.
- Recreation.
- Bootstrap retention.
- Persistence.
- Database outage.
- Readiness and liveness.
- Recovery.

J. Consolidated security findings
- Confirmed remediations.
- Configuration-based mitigations.
- Residual risks.
- Publication blockers.
- Release blockers.
- Owner decisions required.

K. Defects and corrections
- Actual findings.
- Root causes.
- Files changed.
- Regression results.

L. Documentation and evidence
- Prompt 12A.1 recording.
- Owner recovery evidence.
- Actual capabilities used.
- Actual model if observable.
- Updated files.

M. Delivery status
- Original approved baseline.
- Actual effort if reliably measured.
- Remaining schedule risks.
- Mandatory S01 re-estimation.

N. Final Git and runtime state
- Branch.
- HEAD.
- Index state.
- Working-tree state.
- Research PDF checksum.
- Preserved images.
- Preserved volumes.
- Temporary resource cleanup.

O. Recommended next action
- Recommend Prompt 12B only if every mandatory
  verification gate has passed and no material
  publication blocker remains.
- Otherwise identify the exact remaining blocker
  and necessary owner decision.

## 29. Mandatory stop condition

Stop after returning the final execution report.

Do not stage.
Do not commit.
Do not push.
Do not merge.
Do not begin S01.
Do not deploy publicly.
Do not automatically execute Prompt 12B.
````

## Official Codex Prompt 12B · Publication review and exact-SHA CI

````text
# OFFICIAL CODEX PROMPT 12B

Project: QueueNexus
Tagline: Less Waiting. Fairer Queues. Smarter Service.
Challenge: GeeksforGeeks × OpenAI Codex
Stage: 03 — Build
Implementation slice: S00 — Engineering Foundation
Task: Final publication review and remote CI verification
Security decision: SEC-01
Human authorization: APPROVED

Repository:
https://github.com/shailesh3007/queuenexus

## 1. Objective

Complete the S00 publication process originally
interrupted during Official Codex Prompt 12.

Review the final SEC-01-remediated implementation,
verify the integrity of all mandatory local evidence,
stage only explicitly reviewed files, create one
meaningful S00 implementation commit, publish the
feature branch, and verify GitHub Actions CI against
the exact published commit SHA.

Do not merge into main.

Do not deploy publicly.

Do not begin S01.

Do not mark Stage 3 complete.

## 2. Explicit human authorization

The owner has stated:

"I accept the Official Codex Prompt 12A.1 execution
report and approve SEC-01 local verification closure.
I authorize S00 final publication review, explicit
allowlist staging, one Git commit, feature-branch
publication and exact-SHA remote CI verification
with all listed safeguards. Proceed with Official
Codex Prompt 12B. Do not merge into main, deploy
publicly or begin S01 without separate approval."

This authorization permits:

- Final repository inspection.
- Final implementation and architecture review.
- Final dependency and security review.
- Verification of existing test evidence.
- Additional applicable local verification.
- Documentation and evidence reconciliation.
- Explicit file-by-file allowlist staging.
- One S00 implementation commit.
- Normal feature-branch publication.
- Read-only remote repository verification.
- Read-only GitHub Actions verification.
- Bounded waiting for the associated CI run.
- Safe cleanup of task-owned verification resources.

This authorization does not permit:

- Further material dependency changes.
- Unrelated implementation changes.
- Weakening security controls.
- Disabling or skipping required tests.
- Force pushing.
- Rewriting Git history.
- Amending an existing commit.
- Direct publication to main.
- Merging into main.
- Creating a pull request without approval.
- Automatically rerunning failed remote CI.
- Creating a release or release tag.
- Public deployment.
- S01 or later implementation.
- Deleting existing database volumes.
- Changing Docker daemon security configuration.

If a material implementation or security defect
is discovered, stop publication and report the
necessary owner decision.

## 3. Previous execution history

Official Codex Prompt 10:
S00 implementation.

Official Codex Prompt 11:
Mandatory local engineering verification.

Official Codex Prompt 12:
S00_FINALIZATION_BLOCKED.

Publication was blocked because Connector/J 9.7.0
was identified as affected by CVE-2026-61082.

Official Codex Prompt 12A:
S00_SECURITY_REMEDIATION_VERIFICATION_INCOMPLETE.

Connector/J 26.10.0 was implemented successfully,
but Docker Desktop HTTP 500 interrupted operational
verification.

The owner subsequently recovered Docker Desktop.

Official Codex Prompt 12A.1:
S00_SECURITY_REMEDIATED_PENDING_PUBLICATION_REVIEW.

All mandatory local verification passed.

The owner accepted the report and approved
SEC-01 local verification closure.

Preserve this history accurately.

Do not rewrite the evidence to imply that the
original vulnerability or infrastructure failure
never occurred.

## 4. Expected repository baseline

Expected repository root:

/home/stpl/Desktop/gfgXcodex/queuenexus

Expected feature branch:

feature/s00-engineering-foundation

Expected starting HEAD:

36e47012f96f8db756f7e0272a409caeb63a2b25

Expected local main:

36e47012f96f8db756f7e0272a409caeb63a2b25

Previously verified remote main:

36e47012f96f8db756f7e0272a409caeb63a2b25

Expected origin:

https://github.com/shailesh3007/queuenexus

Expected initial state:

- S00 implementation remains uncommitted.
- SEC-01 remediation remains uncommitted.
- Git index is empty.
- Previous Codex evidence is present.
- No S00 remote feature ref was previously observed.
- No S00 remote CI execution has occurred.
- Original research PDF is unchanged.
- Unrelated IDE files are preserved.

Inspect actual repository state.

Actual observations take precedence over historical
file counts or assumptions.

Read AGENTS.md and all applicable nested instructions.

Inspect:

- Repository root.
- Current branch.
- Full HEAD commit.
- Local main reference.
- Git status.
- Git index.
- Tracked modifications.
- Untracked files.
- Current origin configuration.
- Existing implementation and evidence changes.

If unexpected staged changes, branch changes,
commits or conflicting modifications exist, stop
and report them before publication.

Do not reset, discard or overwrite existing work.

## 5. Remote baseline verification

Use read-only remote Git operations.

Verify the configured origin corresponds to the
approved QueueNexus repository.

Check the actual remote main reference.

Check whether the S00 feature branch already exists.

Appropriate commands include:

git ls-remote --heads origin refs/heads/main

git ls-remote --heads origin \
  refs/heads/feature/s00-engineering-foundation

Do not assume a failed remote request means that
the branch does not exist.

Distinguish:

- Successful query with no matching feature ref.
- Successful query with an existing feature ref.
- Authentication failure.
- Network failure.
- Other remote access failure.

If remote main has changed unexpectedly, stop
publication and report the divergence.

If an unexpected remote feature branch exists,
do not overwrite or force push it.

Do not merge, rebase or reset automatically.

Do not expose authentication credentials embedded
in remote configuration.

## 6. Preserve original research evidence

Previously verified research PDF SHA-256:

d8d08acdc0eb4ebf271df4da3790ad0f9f947fc76a9c06f765b1cefd22c43d98

Identify the actual repository path.

Verify the checksum before staging.

Verify the original PDF remains unchanged after
the commit and publication process.

Do not modify, replace or restage the PDF as an
unrelated change.

Preserve unrelated IDE files.

## 7. Approved architecture and scope

Preserve all approved:

D-01 through D-06.
P-01 through P-09.
C-01 and C-02.
ED-01 through ED-15.

Preserve all 40 approved P0 identifiers.

Applicable implementation tasks:

S00-01.
S00-02.
SEC-01.

Review the actual requirement, architecture,
engineering design and backlog documents.

Verify traceability to the actual identifiers.

Previously reported S00-01 traceability:

FR-001.
NFR-005.
NFR-007.
NFR-008.
BR-007.
AC-21.
AC-25.
AC-27.

Previously reported S00-02 traceability:

FR-002.
FR-017.
NFR-004.
NFR-008.
BR-014.
AC-05.
AC-26.

Confirm these against actual repository documents.

Preserve:

- Java 21.
- Single Spring Boot modular monolith.
- Single Maven project.
- MySQL InnoDB.
- Flyway-controlled migrations.
- Binary UUID representation.
- Shared JPA/JDBC transaction participation.
- Explicit persistence ownership.
- Server-side staff sessions.
- Thymeleaf frontend.
- Docker Compose.
- GitHub Actions verification.

Do not introduce booking, ticket dispatch,
fairness, recovery, comparative replay or other
S01 and later functionality.

Do not claim later acceptance criteria have
already been fully satisfied.

## 8. Final implementation review

Inspect all actual S00 implementation files.

Review applicable:

- Maven configuration.
- Maven Wrapper.
- Application bootstrap.
- Application profiles.
- Persistence configuration.
- JPA entities and repositories.
- JDBC persistence adapters.
- Transaction configuration.
- Flyway migrations.
- Staff authentication.
- Authorization and counter scope.
- Session management.
- Security configuration.
- CSRF handling.
- Logout behavior.
- Staff bootstrap.
- Administrator view.
- Thymeleaf templates.
- Bundled frontend assets.
- Actuator configuration.
- Logging configuration.
- Dockerfile.
- Docker Compose.
- Environment-variable examples.
- GitHub Actions workflow.
- Unit and integration tests.
- README and engineering documentation.

Verify that implementation matches the approved
S00 scope and previous verification evidence.

Look specifically for:

- Hardcoded real credentials.
- Accidental confidential information.
- Unauthorized dependencies.
- Disabled security controls.
- Unintended public endpoint exposure.
- Unexpected migration modifications.
- Unrelated refactoring.
- Incomplete or misleading documentation.
- Generated artifacts intended for Git.
- Unapproved later-slice functionality.

Do not perform speculative refactoring.

If a material defect requires implementation
changes, stop publication and report it.

Documentation-only corrections are permitted
when they accurately reconcile observed evidence.

## 9. Final dependency verification

Inspect the actual pom.xml, effective POM and
resolved dependency tree.

Previously verified baseline:

Java:
21.

Spring Boot:
3.5.16.

Spring Framework:
6.2.19.

Spring Security:
6.5.11.

Hibernate:
6.6.53.Final.

Flyway:
11.7.2.

MySQL Connector/J:
26.10.0.

MySQL Server:
8.4.13 with patched 8.4.13.1 package.

Tomcat:
10.1.55.

Thymeleaf:
3.1.5.RELEASE.

Bootstrap:
5.3.8.

Testcontainers:
1.21.4.

JaCoCo:
0.8.14.

Verify actual versions rather than copying the
historical list.

Confirm that the SEC-01 Maven override remains
correctly implemented.

Previously reported override:

mysql.version = 26.10.0

Verify:

- Connector/J 26.10.0 is resolved.
- Connector/J 9.7.0 is absent.
- No duplicate JDBC drivers are resolved.
- No unexpected material dependency changes exist.
- The effective dependency scope is appropriate.
- The normal CI build uses the same override.

Do not introduce another dependency upgrade.

## 10. Final SEC-01 security review

Review the authoritative references recorded
during Prompts 12, 12A and 12A.1.

Verify the final disposition of CVE-2026-61082.

Confirm:

- Connector/J 9.7.0 was the affected dependency.
- Connector/J 26.10.0 is the approved replacement.
- The previous vulnerable driver is absent from
  the final packaged application.
- The recorded remediation is supported by
  authoritative advisory evidence.

Check for material changes in relevant advisory
information since the previous review.

Use authoritative sources.

Record source URLs and access dates.

Do not fabricate CVE details.

Do not claim the replacement driver or application
is vulnerability-free.

If authoritative information identifies a new
material publication blocker, stop publication.

Do not accept a new material security risk on
behalf of the owner.

## 11. Verify patched MySQL image identity

Previously verified running MySQL image ID:

sha256:33f341bb4280a492e81e481adfb539cfaf0f47e3874bdf8f28f3fcb8fc13fd9a

Previously verified shared image index digest:

sha256:dda33f32f0a2dce4cdbf3ffc3ea4db2a99d8f3fa4f22ad41986995f5b9fa46e5

Previously reported image tags:

mysql:8.4.13

mysql:8.4.13.1

Previously verified installed server package:

mysql-community-server-minimal-8.4.13.1-1.el9.x86_64

SQL and binary version output:

8.4.13.

Reconfirm the actual image identity and installed
package using safe inspection.

Distinguish:

- Mutable image tag.
- Multi-platform image index digest.
- Platform-specific manifest digest.
- Local image identifier.
- Installed server package version.
- SQL-reported version.

Do not treat these identifiers as interchangeable.

Verify that the configured image reference still
resolves to the expected patched official image,
or accurately report any change.

Record the platform used for local verification.

Do not assume a cached image proves what a clean
CI runner will pull.

If the configured image now resolves to an
unpatched or materially different image, stop
and assess the impact before publication.

Do not silently change the configured MySQL tag.

Do not introduce a permanent digest pin without
separate owner approval.

Retain the requirement to verify the actual
deployment image before public release.

## 12. Residual security findings

Preserve the documented findings concerning:

- Spring Boot health-selector advisory.
- Reviewed Thymeleaf advisory.
- Reviewed container Java advisory.
- Flyway compatibility warning.
- Docker Desktop security limitations.
- Incomplete transitive dependency coverage.
- Incomplete operating-system package coverage.

For Spring Boot, confirm the actual configuration
remains consistent with the reviewed mitigation.

Previously observed:

- Health component details are disabled.
- Root health exposes status and the two built-in
  group names.
- No custom protected health groups are configured.
- Protected actuator paths returned HTTP 403.

Do not claim root health exposes only a status
field if group names are also present.

Do not treat these observations as a dependency
patch.

Preserve the distinction between configuration-
limited risk and confirmed vendor remediation.

For Flyway, preserve the exact compatibility
warning and its documented limitation.

Successful migration tests do not establish
official vendor support.

For Docker Desktop, preserve:

- Unconfined seccomp profile warning.
- Insecure internal registry proxy warning.
- DOCKER_INSECURE_NO_IPTABLES_RAW warning.
- Undiagnosed original HTTP 500 root cause.
- Undiagnosed native Docker socket issue.

Do not claim production infrastructure hardening.

## 13. Mandatory local verification evidence

Official Codex Prompt 12A.1 reran:

TZ=UTC ./mvnw -B -ntp clean verify

Previously observed:

Java:
21.0.12.1.

Maven:
3.9.14.

Real MySQL Testcontainers.

Ryuk enabled.

All three external database overrides unset.

Results:

3 unit tests.
12 integration tests.
15 total tests.

10 security-related tests within those totals.

0 failures.
0 errors.
0 skips.

JaCoCo line coverage:

237 covered.
17 missed.
254 total.
93.31 percent.

JaCoCo branch coverage:

62 covered.
30 missed.
92 total.
67.39 percent.

Inspect actual Surefire, Failsafe and JaCoCo
reports where available.

Inspect the relevant source, configuration,
dependencies, migrations and test files.

Determine whether the previous successful
verification remains valid for the final
publication candidate.

Do not assume source equivalence merely because
HEAD is unchanged.

The implementation remains uncommitted.

Use available recorded diffs, checksums, build
evidence and artifact inspection.

Repeat the full mandatory Maven suite if:

- Relevant source equivalence is uncertain.
- Runtime-affecting files changed.
- Dependency configuration changed.
- Migration files changed.
- Test configuration changed.
- Previous verification evidence is insufficient.
- The actual MySQL image differs materially.

Use Java 21 and real MySQL Testcontainers.

Do not fall back to native MySQL or H2.

Do not disable Ryuk.

Do not skip required tests.

Clearly distinguish retained evidence from
freshly executed verification.

## 14. Packaged artifact verification

Previously verified application JAR SHA-256:

15f6e13d66f82c5cbb381a4247cbe351a5ac5713ab9f828b66a04acaea8f7e5c

Previously verified application image:

queuenexus-12a-etnvnqan-app

Previously verified image identifier:

sha256:c9dfbce161afd21619dcc48d8c37e31e17c3e10140adccbea87450b4bb325021

Previously verified image size:

353993313 bytes.

Previously verified runtime UID:GID:

10001:10001.

Confirm the final publication candidate remains
consistent with this artifact evidence.

Verify the packaged JAR contains exactly one
MySQL JDBC driver:

mysql-connector-j-26.10.0.jar

Verify it does not contain:

mysql-connector-j-9.7.0.jar

Inspect the actual packaged artifact.

If a fresh build is required, record the new
artifact checksum.

If the runtime implementation or dependency
configuration changed, the previous image and
operational evidence must not be reused without
appropriate regression verification.

Do not publish a Docker image or JAR artifact
outside the normal approved GitHub CI workflow.

## 15. Populated migration evidence

Prompt 12A.1 reported:

- V1 applied to a fresh isolated database.
- Linked synthetic foundational records inserted.
- V2 applied successfully.
- Binary UUIDs preserved.
- Relationships preserved.
- V1 migration history preserved.
- Three identifier columns acquired intended
  case-sensitive collations.
- Duplicate writes rejected.
- Invalid foreign-key writes rejected.
- Hibernate validation passed.
- Subsequent migration applied zero migrations.

Inspect the actual migration files and recorded
verification evidence.

Confirm that the migrations and applicable
persistence configuration remain unchanged.

Retain the verified result only if the evidence
remains applicable.

Repeat the populated migration check if relevant
changes or uncertainty invalidate prior evidence.

Do not alter existing user databases.

Do not modify migration history.

## 16. Operational verification evidence

Prompt 12A.1 reported successful:

- Compose startup.
- MySQL health checks.
- Application readiness.
- Loopback-only exposure.
- Non-root runtime execution.
- Landing page and CSS.
- Staff login.
- Authenticated workspace.
- Administrator page.
- Anonymous access restriction.
- CSRF rejection.
- Operator access restriction to administrator view.
- Protected actuator access restriction.
- Application restart.
- Application recreation.
- Bootstrap password retention.
- Provisioning audit retention.
- Database restart persistence.
- Database outage recovery.

Previously observed health transitions:

Normal:
Readiness HTTP 200 / UP.
Liveness HTTP 200 / UP.

Database outage:
Readiness HTTP 503 / DOWN.
Liveness HTTP 200 / UP.

Recovered:
Readiness HTTP 200 / UP.
Liveness HTTP 200 / UP.

Staff authentication passed after recovery.

Verify that the final implementation and
configuration remain consistent with these results.

If relevant runtime changes invalidate this
evidence, repeat the affected mandatory checks.

Do not claim backup restoration has passed.

Do not claim production TLS has been verified.

## 17. GitHub Actions workflow review

Inspect the actual workflow files.

Verify:

- Workflow is triggered for the approved feature
  branch.
- Java 21 is selected.
- Maven Wrapper is used.
- Full Maven verification executes.
- Real MySQL Testcontainers is used.
- External integration database overrides are
  not enabled in normal CI.
- Mandatory tests are not skipped.
- Action revisions are pinned.
- Repository permissions are appropriately
  restricted.
- Test reports are uploaded as configured.
- Coverage reports are uploaded as configured.
- No deployment step exists.
- No unintended privileged workflow exists.
- No real credentials are embedded.

Verify pinned action revisions against upstream
references where necessary.

Do not replace pinned actions merely because a
newer version exists.

Do not introduce unnecessary workflow changes.

Do not weaken the CI verification gate.

## 18. Documentation consistency

Inspect all relevant S00 documentation.

Verify:

- README describes the actual implemented scope.
- Local startup instructions match the repository.
- Required Java and Docker prerequisites are clear.
- Staff bootstrap instructions use synthetic or
  externally supplied credentials.
- Connector/J override is documented.
- SEC-01 remediation history is preserved.
- MySQL patched-image evidence is documented.
- Flyway compatibility warning is retained.
- Docker Desktop limitations are retained.
- Outstanding release gates remain visible.
- No unsupported production-readiness claims exist.
- No unsupported performance claims exist.
- No clinical or real-patient data is included.

Verify local Markdown links where practical.

Preserve approved product and architecture decisions.

Do not mark S00 merged.

Do not mark Stage 3 complete.

## 19. Record human authorization and prompt evidence

Append Official Codex Prompt 12B verbatim to the
applicable prompt evidence file.

Update applicable:

evidence/03-build/CODEX_PROMPTS.md
evidence/03-build/CODEX_USAGE.md
evidence/03-build/DECISION_LOG.md
evidence/03-build/STAGE_SUMMARY.md

Use actual repository conventions if paths differ.

Record:

- Human acceptance of Prompt 12A.1.
- SEC-01 local verification closure.
- Authorization for one S00 implementation commit.
- Authorization for feature-branch publication.
- Authorization for exact-SHA remote CI verification.
- Final pre-publication review.
- Actual dependency and security dispositions.
- Actual verification commands and results.
- Retained versus fresh verification evidence.
- Actual capabilities used.
- Actual model identifier only if observable.
- Actual pre-commit Git state.
- Remaining release gates.

Preserve previous failed and interrupted execution
history.

Do not fabricate model identifiers, token counts,
execution time or productivity savings.

Do not record future commit hashes.

Do not record publication or remote CI success
before those events occur.

The committed evidence must accurately describe
the state that exists before the commit.

## 20. Delivery baseline preservation

Preserve the approved baseline:

Submission deadline:
December 31, 2026.

Original gross availability:
188 hours.

Original productive capacity:
150.4 hours.

Original implementation forecast:
148 hours.

S00 allocation:
12 hours.

Original nominal contingency:
2.4 hours.

Unvalidated optimization target:
135 hours.

Remaining baseline allocation after S00 closure:
136 hours.

Actual productive effort remains unmeasured unless
reliable measurement exists.

Do not present the original contingency as
confirmed remaining capacity.

Retain the mandatory S01 re-estimation checkpoint.

Do not silently reduce approved P0 requirements.

Do not weaken security or correctness gates to
protect the schedule.

## 21. Pre-staging publication gate

Before staging any file, explicitly assess:

- Approved S00 scope preserved.
- SEC-01 remediation remains valid.
- No material publication-blocking finding remains.
- Mandatory local verification remains valid.
- Populated migration evidence remains valid.
- Operational verification evidence remains valid.
- Final documentation is accurate.
- Research PDF remains unchanged.
- Git index remains empty.
- Expected branch and HEAD remain correct.
- Remote baseline is verified.
- No unauthorized later-slice implementation exists.

If any mandatory condition fails, do not stage
or commit.

Return S00_FINALIZATION_BLOCKED with the exact
reason and required owner action.

## 22. Explicit staging allowlist

Inspect every tracked modification and untracked
file proposed for inclusion.

Construct an explicit path-by-path staging
allowlist.

Group reviewed paths by:

- Build and dependency configuration.
- Application source.
- Application resources.
- Database migrations.
- Unit and integration tests.
- Docker configuration.
- CI workflow.
- Project documentation.
- Codex evidence.
- Other specifically justified S00 files.

Verify each path is required or appropriate for
the approved S00 implementation.

Do not stage:

- IDE metadata.
- Real .env files.
- Credentials.
- Private keys.
- Session cookies.
- Temporary verification credentials.
- Generated JARs.
- Maven target directories.
- Test logs.
- Temporary Docker overrides.
- Local database data.
- Unrelated project files.
- Confidential employer information.
- Real customer or patient information.
- Unrelated modifications.
- Original research PDF changes.

A reviewed synthetic .env.example may be included
if it contains no real secrets.

Do not use:

git add .
git add -A
git add --all
git commit -a

Stage only explicitly reviewed paths.

Use commands equivalent to:

git add -- path/to/reviewed-file

Do not use a broad directory path as a substitute
for reviewing individual new files.

Record the exact final allowlist in the execution
report.

## 23. Staged-diff verification

After explicit staging, inspect:

git diff --cached --name-status

git diff --cached --stat

git diff --cached --check

git diff --cached

Inspect the full staged change.

Verify:

- Every staged path belongs to the allowlist.
- Every intended S00 file is staged.
- No unrelated file is staged.
- No real secret is staged.
- No generated artifact is staged.
- No unauthorized implementation is staged.
- SEC-01 dependency override is included.
- Required tests are included.
- Required documentation is included.
- Prompt history is included.
- Research PDF is unchanged.
- Required executable permissions are correct.

Perform common secret-pattern screening on the
actual staged content.

Include relevant credential patterns, private keys,
access tokens and connection secrets.

Do not expose any discovered secret in the report.

Do not describe pattern screening as a comprehensive
security audit.

If the staged content differs materially from the
reviewed publication candidate, stop and investigate.

Do not commit until the staged publication gate
passes.

## 24. Create exactly one S00 implementation commit

The approved commit message is:

feat: establish verified QueueNexus engineering foundation

Create one commit using the explicitly reviewed
staged content.

Do not use --no-verify to bypass repository hooks.

Do not amend another commit.

Do not create multiple implementation commits.

Do not modify Git identity or credential
configuration without owner approval.

If commit creation fails, preserve the reviewed
state and report the actual failure.

After successful commit creation, verify:

- Full commit SHA.
- Commit message.
- Commit parent.
- Commit author information.
- Committed file list.
- Commit diff summary.
- Git index state.
- Working-tree state.
- Current feature branch.
- Local main remains unchanged.

Expected commit parent:

36e47012f96f8db756f7e0272a409caeb63a2b25

The commit must contain the final remediated S00
implementation, not the previous vulnerable driver.

Record the actual commit SHA.

Do not invent or predict the commit hash.

## 25. Feature-branch publication

Before pushing, verify:

- Current branch is
  feature/s00-engineering-foundation.
- The new S00 commit is the branch HEAD.
- The origin is the approved repository.
- Local main remains unchanged.
- No unexpected remote divergence exists.
- The committed content matches the reviewed
  publication candidate.

Use a normal feature-branch push:

git push -u origin feature/s00-engineering-foundation

Do not push main.

Do not use force.

Do not push tags.

Do not push other branches.

Do not create a pull request.

Do not modify remote repository settings.

If authentication fails:

- Preserve the local commit.
- Report the actual error without exposing secrets.
- Do not repeatedly attempt authentication.
- Do not request credentials in chat.
- Provide the owner with the exact normal push
  command to execute manually.
- Return S00_COMMITTED_PUBLICATION_PENDING.

Do not claim publication succeeded merely because
a push command was attempted.

## 26. Independently verify remote publication

After a successful push, independently query:

git ls-remote --heads origin \
  refs/heads/feature/s00-engineering-foundation

Verify that the actual remote feature SHA exactly
matches the newly created local commit SHA.

Also query:

git ls-remote --heads origin refs/heads/main

Verify remote main remains at the expected Stage 2
commit unless unexpected external activity occurred.

If the feature SHA cannot be independently
verified, do not claim confirmed publication.

If remote main changes unexpectedly, report the
external change and do not perform integration.

Record:

- Local commit SHA.
- Remote feature-branch SHA.
- Remote main SHA.
- Exact equality result.
- Remote verification method.
- Feature-branch URL.

Expected feature-branch URL:

https://github.com/shailesh3007/queuenexus/tree/feature/s00-engineering-foundation

Use the actual verified branch reference.

## 27. Exact-SHA remote CI discovery

Identify the actual GitHub Actions workflow run
associated with the published S00 commit.

Use available authorized read-only methods.

If GitHub CLI is available, inspect its status
without printing authentication tokens.

Possible commands include:

gh run list \
  --repo shailesh3007/queuenexus \
  --branch feature/s00-engineering-foundation \
  --commit <ACTUAL_S00_COMMIT_SHA> \
  --limit 10

Inspect the actual matching run:

gh run view <ACTUAL_RUN_ID> \
  --repo shailesh3007/queuenexus

Use actual run IDs and commit hashes.

Alternatively, use an authorized read-only GitHub
API or public GitHub Actions inspection method.

Do not assume the most recent workflow run belongs
to the new S00 commit.

Verify:

- Repository.
- Workflow identity.
- Feature branch.
- Triggering event.
- Exact head SHA.
- Run identifier.
- Run attempt.
- Run status.
- Run conclusion.
- Relevant jobs.

If multiple required workflows exist, verify all
applicable required workflows for the exact SHA.

Do not claim CI success based on a different commit.

## 28. Bounded remote CI monitoring

Allow a reasonable bounded wait for the workflow
to appear and finish.

Suggested maximum observation window:

15 minutes total.

Use moderate polling intervals.

Do not poll continuously or indefinitely.

Do not create an additional commit to trigger CI.

Do not automatically rerun a failed workflow.

Do not dispatch a new workflow manually.

Do not change workflow configuration to obtain
a passing result.

If the matching run is queued or in progress when
the observation window ends, report its actual
status and return:

S00_PUBLISHED_CI_PENDING

If the run cannot be inspected reliably, return:

S00_PUBLISHED_CI_UNVERIFIED

If a required workflow fails, is cancelled,
times out or does not successfully execute its
mandatory verification jobs, report the actual
conclusion.

Do not treat skipped mandatory verification as
success.

## 29. Remote CI acceptance criteria

For successful remote CI verification, confirm:

- Workflow belongs to the approved repository.
- Workflow runs against the exact published SHA.
- Required verification jobs execute.
- Required verification jobs conclude successfully.
- Java 21 is used.
- Maven Wrapper verification executes.
- Mandatory unit tests execute.
- Mandatory integration tests execute.
- Real MySQL Testcontainers is used.
- Connector/J remediation remains effective.
- No mandatory tests are skipped.
- Required report artifacts are uploaded as
  configured.

Inspect actual logs and report artifacts where
available.

Record the actual remote test counts and coverage
only if observable.

Do not copy local test counts into remote results
without evidence.

Verify the actual MySQL image identity and patched
package used by CI if the logs or available
artifacts establish it.

If remote image identity is not observable,
explicitly report that limitation.

Do not claim the remote image package was
independently verified without evidence.

If evidence shows CI used an unpatched image,
treat that as a material security finding.

Distinguish:

- CI workflow conclusion.
- Observed remote test execution.
- Observed remote report artifacts.
- Remote image security evidence.
- Local verification evidence.

## 30. Remote CI failure handling

If remote CI fails:

- Preserve the published commit.
- Record the actual run ID and URL.
- Identify the failed job.
- Identify the failed step.
- Inspect relevant sanitized failure logs.
- Distinguish infrastructure failure from an
  application or test defect where evidence allows.
- Identify whether a material security issue exists.
- Recommend the smallest appropriate correction.

Do not automatically edit the implementation.

Do not create a second commit.

Do not rerun CI automatically.

Do not merge.

Return:

S00_PUBLISHED_CI_FAILED

If the failure requires another material dependency
change, request separate owner approval.

## 31. Post-publication evidence handling

The owner authorized exactly one S00 implementation
commit.

Do not create an additional commit merely to record
the newly generated commit SHA or CI result.

Return the actual post-publication evidence in the
final execution report.

Include:

- Commit SHA.
- Commit message.
- Push result.
- Remote feature SHA.
- Remote main SHA.
- GitHub Actions run ID.
- Run URL.
- Exact head SHA.
- Workflow status.
- Workflow conclusion.
- Actual job results.
- Actual observable test results.
- Actual artifact availability.
- Remaining limitations.

Do not modify already committed evidence files
after publication merely to record these results.

Preserve the post-publication report for separately
authorized integration-stage evidence consolidation.

Do not amend the S00 commit.

Do not introduce a second evidence-only commit.

Do not claim the committed evidence contains
post-publication results that occurred after
the commit was created.

## 32. Runtime cleanup

If additional local verification was necessary,
stop and remove only task-owned temporary
containers and networks.

Preserve all database volumes.

Preserve previous verification images.

Preserve the remediated application image.

Do not execute:

docker system prune
docker volume prune
docker compose down -v

Do not stop Docker Desktop.

Do not remove unrelated Expense Tracker, Kafka,
ZooKeeper or other resources.

Remove temporary verification credentials and
temporary files where safe.

If Docker was not used for additional runtime
verification, accurately report that fact.

Do not fabricate cleanup actions.

## 33. Final Git verification

Inspect:

git status --short

git diff --check

git diff --cached --check

git log -1

Verify:

- Current branch is the S00 feature branch.
- Exactly one authorized S00 commit was created,
  if publication gates passed.
- Local HEAD matches the reported commit SHA.
- Git index is empty after a successful commit.
- No unexpected tracked modifications remain.
- Unrelated pre-existing files are preserved.
- Local main remains unchanged.
- Remote main remains unchanged, if verified.
- Remote feature branch matches local HEAD,
  if publication succeeded.
- Research PDF checksum matches the baseline.
- No merge occurred.
- No public deployment occurred.
- S01 has not started.

Do not delete unrelated untracked files merely
to obtain a clean Git status.

Report any remaining files accurately.

## 34. Required final verdict

Return exactly one primary verdict.

S00_PUBLISHED_CI_VERIFIED_PENDING_MERGE

S00_PUBLISHED_CI_PENDING

S00_PUBLISHED_CI_FAILED

S00_PUBLISHED_CI_UNVERIFIED

S00_COMMITTED_PUBLICATION_PENDING

S00_PUBLICATION_UNVERIFIED

S00_FINALIZATION_BLOCKED

Use:

S00_PUBLISHED_CI_VERIFIED_PENDING_MERGE

only when:

- Final publication review passed.
- No material publication blocker remains.
- Mandatory local verification remains valid.
- Explicit allowlist staging passed.
- Exactly one authorized commit was created.
- Feature-branch push succeeded.
- Remote feature SHA exactly matches local HEAD.
- Required remote CI workflows for that SHA
  successfully executed.
- Mandatory remote verification is not skipped.
- No merge or public deployment occurred.
- S01 has not started.

Use:

S00_PUBLISHED_CI_PENDING

when publication is independently verified but
the matching required CI run remains queued
or in progress.

Use:

S00_PUBLISHED_CI_FAILED

when publication is independently verified but
required remote CI does not complete successfully.

Use:

S00_PUBLISHED_CI_UNVERIFIED

when publication is independently verified but
required exact-SHA CI status cannot be established.

Use:

S00_COMMITTED_PUBLICATION_PENDING

when the local commit exists but publication
has not succeeded.

Use:

S00_PUBLICATION_UNVERIFIED

when a push was reported successful or may have
occurred but exact remote feature SHA verification
cannot be completed.

Use:

S00_FINALIZATION_BLOCKED

when a mandatory pre-publication gate fails or
the authorized commit cannot safely be created.

Do not use the success verdict if any mandatory
condition remains unresolved.

## 35. Required final execution report

Return a structured report containing:

A. Executive summary
- Primary verdict.
- Final publication review status.
- SEC-01 closure status.
- Commit status.
- Publication status.
- Remote CI status.
- Remaining blockers.

B. Repository baseline
- Repository root.
- Initial branch.
- Starting HEAD.
- Initial local main SHA.
- Initial remote main SHA.
- Initial remote feature state.
- Initial Git status.

C. Implementation review
- S00-01 scope and traceability.
- S00-02 scope and traceability.
- SEC-01 scope.
- Approved architecture compliance.
- All 40 P0 identifiers preserved.
- Findings and limitations.

D. Dependency and security review
- Actual resolved dependency versions.
- Connector/J remediation.
- Packaged driver verification.
- MySQL image identity.
- MySQL patched package.
- Relevant advisory dispositions.
- Residual risks.
- Publication blockers.
- Release blockers.

E. Local verification
- Retained versus fresh verification evidence.
- Source-equivalence basis.
- Actual commands executed.
- Unit and integration test results.
- Failures, errors and skips.
- Coverage.
- Migration evidence.
- Operational verification evidence.

F. Documentation and evidence
- Human authorization recorded.
- Prompt 12B recorded.
- Files updated.
- Actual capabilities used.
- Actual model identifier if observable.
- Historical failures preserved.
- Outstanding release gates.

G. Staging review
- Exact staged file allowlist.
- File count.
- Diff statistics.
- Staged-diff check.
- Secret-pattern screening result.
- Excluded files and reasons.

H. Commit
- Actual full commit SHA.
- Actual parent SHA.
- Commit message.
- Commit creation result.
- Committed file count.
- Commit diff statistics.
- Local Git state.

I. Publication
- Actual push command.
- Actual push result.
- Remote feature SHA.
- Local and remote SHA equality.
- Remote main SHA.
- Verified branch URL.
- Authentication limitations if applicable.

J. Remote CI
- Workflow name.
- Run ID.
- Run URL.
- Exact head SHA.
- Triggering event.
- Run attempt.
- Status.
- Conclusion.
- Required job results.
- Observable test results.
- Observable coverage results.
- Report artifacts.
- Remote MySQL image evidence if observable.
- Verification limitations.

K. Defects and blockers
- Actual findings.
- Affected verification gates.
- Root cause if established.
- Required owner decisions.
- Recommended corrective action.

L. Delivery status
- Original approved baseline.
- Actual effort if reliably measured.
- Remaining schedule risks.
- Mandatory S01 re-estimation checkpoint.

M. Final Git and runtime state
- Final branch.
- Final HEAD.
- Final local main.
- Final remote main.
- Final remote feature SHA.
- Index state.
- Working-tree state.
- Research PDF checksum.
- Runtime cleanup.
- Preserved images and volumes.

N. Recommended next action
- If exact-SHA remote CI passed, recommend
  separate authorization for Prompt 13.
- If CI remains pending, provide the actual run
  URL and status.
- If CI failed, identify the required correction.
- If publication failed, provide the exact
  remaining publication action.
- If finalization is blocked, identify the
  necessary owner decision.

## 36. Mandatory stop condition

Stop after returning the final execution report.

Do not merge into main.

Do not push main.

Do not create a pull request.

Do not create another commit.

Do not amend the S00 commit.

Do not rerun failed CI automatically.

Do not create a release or tag.

Do not deploy publicly.

Do not begin S01.

Do not automatically execute Official Codex Prompt 13.
````
