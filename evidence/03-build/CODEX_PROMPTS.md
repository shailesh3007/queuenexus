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

## Official Codex Prompt 12C · Controlled CI deferral and S01 readiness

````text
# OFFICIAL CODEX PROMPT 12C

Project: QueueNexus
Tagline: Less Waiting. Fairer Queues. Smarter Service.
Challenge: GeeksforGeeks × OpenAI Codex
Stage: 03 — Build
Task: Controlled CI Deferral and S01 Readiness Review
Mode: Analysis, planning and documentation only
Human authorization: APPROVED

## 1. Objective

Document the approved temporary deferral of S00
remote CI verification, preserve the verified
engineering foundation, establish a safe stacked
feature-branch strategy, and prepare an actionable
S01 implementation plan.

Perform the mandatory S01 effort re-estimation.

Do not implement S01.

Do not merge S00 into main.

Do not weaken or remove the remote CI acceptance
requirement.

## 2. Explicit human authorization

The owner has stated:

"I approve temporary deferral of S00 remote CI
verification due to the GitHub account billing
restriction. Preserve the existing S00 commit,
feature branch and pull request. Keep main unchanged.
Remote CI remains mandatory before S00 integration.
I approve the stacked feature-branch strategy and
authorize Official Codex Prompt 12C for controlled
CI deferral, S01 readiness review and effort
re-estimation. Do not begin S01 implementation
without separate approval."

Record this authorization accurately.

This authorization permits:

- Read-only repository inspection.
- Read-only remote Git verification.
- Read-only GitHub Actions and pull request review.
- Review of approved requirements and architecture.
- Review of the existing S00 implementation.
- S01 technical planning.
- S01 test planning.
- Delivery effort re-estimation.
- Local documentation and evidence updates.

This authorization does not permit:

- S01 application implementation.
- New database migrations.
- Dependency changes.
- CI workflow modifications.
- Creation of a new Git commit.
- Git staging.
- Git push.
- Branch creation during this planning task.
- Pull request creation or modification.
- Remote CI reruns.
- Merge or rebase.
- Public deployment.
- Changes to GitHub billing settings.

## 3. Expected repository state

Repository root:

/home/stpl/Desktop/gfgXcodex/queuenexus

Approved repository:

https://github.com/shailesh3007/queuenexus

Expected current branch:

feature/s00-engineering-foundation

Expected S00 commit:

8dcd22ac81fca232488b026f3acc7374cca1b931

Commit message:

feat: establish verified QueueNexus engineering foundation

Expected S00 parent and main baseline:

36e47012f96f8db756f7e0272a409caeb63a2b25

Existing pull request:

https://github.com/shailesh3007/queuenexus/pull/1

Expected initial working tree:

Clean.

Expected initial index:

Empty.

Inspect actual state before proceeding.

Read AGENTS.md and applicable nested instructions.

Verify:

- Repository root.
- Current branch.
- Full HEAD SHA.
- Commit parent.
- Local main SHA.
- Git status.
- Git index.
- Origin repository.
- Existing local and remote branch references.

Use read-only remote Git queries to establish:

- Actual remote feature SHA.
- Actual remote main SHA.
- Whether remote feature SHA matches local S00 HEAD.

Do not assume that the screenshot establishes
full-SHA equality.

If unexpected divergence or unrelated modifications
exist, stop and report them.

Do not reset, stash, discard or overwrite work.

## 4. Record S00 engineering acceptance

Preserve the complete historical execution record:

Prompt 10:
S00 implementation.

Prompt 11:
Mandatory local verification.

Prompt 12:
Publication blocked by CVE-2026-61082.

Prompt 12A:
Connector/J 26.10.0 remediation implemented,
operational verification interrupted by Docker.

Prompt 12A.1:
Mandatory local verification completed.

Prompt 12B:
Final publication review passed.
One authorized S00 commit created.
Initial automated push failed due to authentication.

Subsequent owner-provided GitHub evidence:
Feature branch and pull request visible.
Push and pull-request verification checks failed.

Owner-provided workflow annotation:

"The job was not started because your account
is locked due to a billing issue."

Owner-provided billing evidence:

- GitHub Free subscription.
- Copilot Free subscription.
- Current metered usage USD 0.07.
- Current included usage USD 0.07.
- No next payment due displayed.
- Empty payment history.

The owner reports submitting a GitHub Support ticket.

The ticket identifier and support response are not
currently supplied.

Do not invent a ticket number or resolution date.

The underlying billing-lock cause remains unknown.

Do not claim that an outstanding payment exists.

Do not claim that the GitHub account is unlocked.

## 5. Remote CI disposition

Where authorized read-only access is available,
inspect the existing workflow runs.

Record actual:

- Repository.
- Workflow identity.
- Run ID.
- Run URL.
- Triggering event.
- Head SHA.
- Status.
- Conclusion.
- Billing-related annotation.

Distinguish push-triggered verification from
pull-request-triggered verification.

A pull-request run may use a generated merge SHA.

Do not claim exact-SHA remote verification unless
the actual run metadata establishes it.

If remote inspection is unavailable, preserve
the owner-provided evidence and report the limitation.

Do not rerun any workflow.

Do not modify the workflow to bypass the restriction.

Do not classify the billing error as an application
test failure.

The approved disposition is:

S00_LOCALLY_ACCEPTED_CI_DEFERRED

This means:

- Local engineering acceptance is approved.
- Remote CI acceptance is outstanding.
- S00 integration into main is not authorized.
- Public deployment is not authorized.
- Subsequent development may proceed using the
  approved stacked-branch strategy after separate
  implementation authorization.

Remote CI is deferred, not waived.

## 6. Preserve S00 verification evidence

Review the actual committed evidence.

Previously observed local verification:

TZ=UTC ./mvnw -B -ntp clean verify

Java 21.0.12.1.
Maven 3.9.14.
Real MySQL Testcontainers.
Ryuk enabled.
All three external database overrides unset.

3 unit tests.
12 integration tests.
15 total tests.
10 security-related tests within those totals.

Zero failures.
Zero errors.
Zero skips.

JaCoCo line coverage:

237/254 = 93.31 percent.

JaCoCo branch coverage:

62/92 = 67.39 percent.

Preserve the successful:

- Binary UUID verification.
- Shared JPA/JDBC transaction verification.
- Transaction rollback verification.
- READ COMMITTED verification.
- Database constraint verification.
- Staff authentication and authorization tests.
- Production cookie and header tests.
- Populated V1-to-V2 migration verification.
- Docker Compose smoke verification.
- Application restart and recreation verification.
- Database persistence verification.
- Database outage and recovery verification.

Do not rerun the full suite merely to repeat
unchanged historical evidence during this
planning-only task.

If evidence integrity cannot be established,
report the limitation and recommend appropriate
verification before S01 implementation.

## 7. Preserve security baseline

SEC-01 remains locally accepted.

MySQL Connector/J 26.10.0 is the approved
replacement for Connector/J 9.7.0.

Preserve the verified remediation of CVE-2026-61082.

Preserve:

- Spring Boot 3.5.16.
- Java 21.
- Flyway 11.7.2.
- MySQL 8.4.13 configured image.
- Verified patched MySQL 8.4.13.1 package.
- Spring Security server-side sessions.
- Existing transaction architecture.
- Existing Docker configuration.
- Existing GitHub Actions workflow.

Verify actual committed configuration rather than
blindly copying historical versions.

Retain documented residual risks:

- Spring Boot health-selector advisory.
- Flyway untested-version warning.
- Docker Desktop security limitations.
- Incomplete broader dependency advisory coverage.
- Incomplete operating-system advisory coverage.
- Mutable image reference and deployment provenance.
- Production TLS verification outstanding.
- Backup restoration outstanding.
- Remote CI outstanding.

Do not introduce another dependency upgrade.

Do not claim production readiness.

## 8. Stacked feature-branch strategy

The approved future branch structure is:

main
  |
  Stage 2 baseline
  |
  feature/s00-engineering-foundation
  |
  S00 commit:
  8dcd22ac81fca232488b026f3acc7374cca1b931
  |
  feature/s01-booking-journey
  |
  Future S01 implementation

The S01 branch must originate from the exact
verified S00 commit, not from the current main.

Proposed future branch command:

git switch -c feature/s01-booking-journey \
  8dcd22ac81fca232488b026f3acc7374cca1b931

Do not execute this command during Prompt 12C.

First inspect whether the proposed branch name
already exists locally or remotely.

If it exists unexpectedly, report the situation.

Preserve:

- Existing main reference.
- Existing S00 commit.
- Existing S00 feature branch.
- Existing pull request.

Do not add S01 implementation commits to the
S00 feature branch.

Do not merge S01 before S00 integration.

When remote CI becomes available:

1. Verify the exact S00 feature SHA.
2. Obtain authorization to rerun existing CI.
3. Verify required S00 workflows.
4. Obtain separate S00 integration approval.
5. Integrate S00 into main.
6. Inspect the resulting main history.
7. Reconcile S01 with the integrated foundation
   using a separately approved Git strategy.
8. Verify S01 independently before integration.

Do not automatically rebase or rewrite history.

Do not assume that a squash merge preserves
the original S00 commit ancestry.

Recommend the safest integration strategy based
on the actual future repository state.

## 9. Approved source-of-truth documents

Read the actual repository documentation relevant
to S01.

Include applicable:

- AGENTS.md.
- README.md.
- Product vision.
- Requirements.
- User stories.
- MVP scope.
- Acceptance criteria.
- Risk register.
- Open questions.
- Approved architecture decisions.
- Approved engineering design.
- Data model.
- API contracts.
- State-transition design.
- Security design.
- Transaction and concurrency design.
- Test strategy.
- Implementation backlog.
- Delivery baseline.
- Existing Stage 3 evidence.

Locate actual filenames and paths.

Do not invent document names.

Preserve all approved:

D-01 through D-06.
P-01 through P-09.
C-01 and C-02.
ED-01 through ED-15.

Preserve all 40 approved P0 identifiers.

Where a historical summary conflicts with an
approved repository document, identify the conflict.

Do not silently reinterpret an approved decision.

## 10. S01 scope assessment

S01 is the first complete time-window-based
booking-to-service vertical slice.

The expected customer journey is:

1. Customer views eligible booking availability.
2. Customer confirms a time-window reservation.
3. Quota is consumed atomically.
4. Private credentials are generated and delivered.
5. Receptionist verifies physical arrival.
6. A valid queue ticket is created.
7. Authorized staff calls the next eligible customer.
8. Authorized counter operator starts service.
9. Authorized counter operator completes service.
10. The reservation reaches its approved fulfilled
    outcome.
11. Customer can view permitted status.
12. Required audit and idempotency records exist.

Confirm the exact scope against the approved
implementation backlog and acceptance criteria.

Do not expand S01 into all later scheduling,
recovery or disruption functionality.

Identify:

- Required S01 tasks.
- Required requirement identifiers.
- Required business rules.
- Required non-functional requirements.
- Required acceptance criteria.
- Required engineering decisions.
- Partial acceptance criteria that span later slices.

Produce a traceability matrix using actual IDs.

Do not claim that S01 alone satisfies all P0
requirements.

## 11. S00 foundation reuse review

Inspect actual S00 implementation.

Identify reusable:

- Spring Boot application structure.
- Package and module boundaries.
- Establishment configuration.
- Service configuration.
- Counter configuration.
- Staff accounts.
- Staff roles.
- Counter authorization grants.
- Session security.
- Current authorization checks.
- Binary UUID conversion.
- Flyway schema.
- Transaction manager.
- JPA repositories.
- JDBC adapters.
- API problem handling.
- Thymeleaf templates.
- Docker Compose.
- Testcontainers infrastructure.
- CI workflow.

Identify genuine missing capabilities needed
for S01.

Do not propose replacing verified S00 components
without a documented technical reason.

Produce a reuse-versus-extension matrix.

Distinguish:

- Existing verified capability.
- Existing partial capability.
- New S01 capability.
- Later-slice capability.

## 12. S01 data model planning

Review the approved data model and actual
V1 and V2 migrations.

Plan only the schema extensions necessary for S01.

Evaluate applicable entities and relationships for:

- Operating sessions.
- Time-window inventory.
- Reservations.
- Anonymous customer context.
- Private credential hashes.
- Temporary encrypted credential delivery.
- Daily display sequences.
- Queue eligibility sequences.
- Reservation claim attempts.
- Queue tickets.
- Counter assignments.
- Establishment coordination.
- Idempotency operations.
- Quota accounting.
- Business audit.

Use actual existing schema terminology.

Identify which tables and constraints already exist.

Do not assume every listed concept requires a
new table.

For each proposed schema change, identify:

- Purpose.
- Owning module.
- Primary key.
- Foreign keys.
- Unique constraints.
- Required indexes.
- Nullability.
- State invariants.
- Transaction ownership.
- Retention implications.
- Relevant engineering decision.

Preserve BINARY(16) UUID representation.

Preserve numeric sequence ordering separately.

Preserve InnoDB and Flyway ownership.

Do not modify V1 or V2.

Do not create a migration file.

Propose the next migration version only after
inspecting the actual migration directory.

## 13. Transaction and concurrency planning

Preserve the approved establishment-level
coordination protocol.

Review the seven approved lock groups.

Map each S01 mutation to the actual required
lock groups.

Plan:

- Reservation confirmation.
- Atomic quota consumption.
- Idempotent reservation replay.
- Verified reservation claim.
- Queue ticket allocation.
- Call Next.
- Start Service.
- Complete Service.
- Required audit writes.

For each operation identify:

- Authorization checks.
- Transaction entry point.
- Lock acquisition order.
- Authoritative time acquisition.
- State revalidation.
- Business invariants.
- Persistence writes.
- Audit writes.
- Idempotency outcome.
- Rollback behavior.
- Retry behavior.
- Response semantics.

Preserve short transactions.

No external I/O inside coordinated transactions.

Do not rely on JVM synchronization alone.

Do not rely on MAX(id) + 1 for sequences.

Do not rely solely on application checks where
approved database constraints are required.

Preserve READ COMMITTED as the candidate
isolation level subject to relevant contention tests.

Do not claim S00 connection-level verification
proves all S01 concurrency properties.

## 14. Customer credential planning

Review the approved credential design.

Preserve:

- 256-bit SecureRandom private credentials.
- Base64URL representation.
- SHA-256 verification hashes.
- Separate status and management authority.
- Secure anonymous customer context.
- AES-256-GCM temporary delivery envelope.
- 96-bit nonce.
- 128-bit authentication tag.
- 15-minute exclusive delivery window.
- External encryption key.
- Key versioning.
- Approved authenticated associated data.
- No raw secrets in logs or audit.
- No secrets in URLs.
- No browser localStorage for private credentials.
- No-store responses where required.
- Explicit authorized credential replacement.
- No replay of revoked credentials.

Identify the minimum S01 credential operations
required by the approved backlog.

Do not defer a mandatory security invariant
merely because the first journey is narrow.

Identify any credential replacement functionality
that belongs to S01 versus a later approved slice.

If the documents are ambiguous, report the
required owner decision.

Do not generate actual secrets.

Do not implement encryption code.

## 15. Reservation and queue lifecycle planning

Use the approved lifecycle state machines.

For the normal S01 journey, verify applicable:

Reservation:

CONFIRMED
CLAIMED
FULFILLED

Queue ticket:

WAITING
CALLED
IN_SERVICE
COMPLETED

Assignment:

CALLED
IN_SERVICE
COMPLETED

Plan valid transitions and rejection behavior.

Preserve:

- Physical arrival verification by authorized staff.
- Applicable booking and arrival deadlines.
- Authoritative time after coordination lock.
- One valid live ticket per reservation visit.
- One active assignment per counter.
- One active assignment per ticket.
- Correct counter compatibility.
- Counter authorization.
- No duplicate quota consumption.
- No duplicate service completion.
- Atomic audit and idempotency outcomes.

Identify required handling of deadlines and
unsupported lifecycle branches.

Do not leave a known unsafe transition merely
because its full recovery workflow belongs to S03.

Where a later-slice dependency is required to
keep S01 correct, identify the minimum necessary
boundary and request owner approval if it
changes the approved slice scope.

## 16. Scheduling boundary

S01 requires a correct initial Call Next path.

Review the approved S01 and S02 boundary.

Plan only the scheduling behavior authorized
for S01.

Preserve:

- Eligibility.
- Counter compatibility.
- Deterministic ordering.
- Valid queue state.
- Authorized OPEN and IDLE counter.
- Atomic assignment.
- Required explanation or reason semantics.
- No eligible customer behavior.

Do not implement full arrival-aware fairness,
priority overtaking, protected-customer scheduling,
coordinated multi-counter dispatch or recovery
accounting ahead of their approved slices.

Do not introduce a temporary implementation
that violates approved fairness or ordering
invariants when those features are inactive.

Identify how the initial scheduling component
will evolve into the shared pure Java engine.

Avoid unnecessary throwaway architecture.

## 17. API and authorization planning

Read the approved API contract.

Identify the exact S01 endpoints and commands.

For each endpoint specify:

- HTTP method.
- Approved path.
- Actor.
- Required role or credential.
- Resource authorization.
- Request fields.
- Response fields.
- Idempotency requirement.
- Success status.
- Relevant error codes.
- Transaction behavior.
- Audit requirement.

Preserve RFC 9457 ProblemDetail conventions.

Preserve authorization before idempotent replay.

Preserve current account and role validation.

Preserve CSRF for browser mutations.

Do not introduce JWT.

Do not introduce public staff registration.

Do not invent incompatible API paths.

Identify any API contract ambiguities that
require owner clarification.

## 18. User interface planning

Preserve the approved frontend baseline:

- Thymeleaf.
- Bootstrap.
- Vanilla JavaScript.
- Same-origin application.
- Minimal functional screens.

Plan the minimum S01 customer and staff pages.

Identify applicable:

- Booking availability.
- Reservation confirmation.
- Private credential delivery.
- Customer status.
- Receptionist arrival verification.
- Staff waiting queue.
- Counter workspace.
- Call Next.
- Start Service.
- Complete Service.

Preserve privacy and resource authorization.

Do not expose another customer's private status.

Do not add React or Angular.

Do not add SSE, WebSocket or public display
features unless explicitly required by the
approved S01 scope.

Preserve approved polling behavior where applicable.

Do not create templates or JavaScript files.

## 19. S01 test plan

Create a requirement-traceable test matrix.

Use:

- JUnit 5.
- Mockito where appropriate.
- AssertJ.
- Spring Boot Test.
- MockMvc.
- Spring Security Test.
- Real MySQL Testcontainers.

Do not substitute H2 for MySQL persistence
and concurrency verification.

Cover applicable:

A. Normal journey

- Valid availability lookup.
- Reservation confirmation.
- Quota consumption.
- Credential delivery.
- Verified arrival.
- Ticket creation.
- Call Next.
- Start Service.
- Complete Service.
- Fulfilled reservation.
- Customer status.

B. Boundary and validation

- Invalid service or session.
- Invalid booking window.
- Booking cutoff boundary.
- Arrival boundary.
- Exhausted quota.
- Invalid state transitions.
- No eligible customer.
- Incompatible counter.

C. Security

- Anonymous access restrictions.
- Staff role restrictions.
- Counter resource restrictions.
- Current authorization revocation.
- CSRF rejection.
- Private credential scope.
- Invalid credential behavior.
- Credential expiration.
- Revoked credential replay.
- No raw secret exposure.

D. Idempotency

- Same key and same request.
- Same key and changed request.
- Concurrent duplicate request.
- Lost response replay.
- Rollback followed by safe retry.
- Duplicate claim prevention.
- Duplicate completion prevention.

E. Concurrency

- Competing final quota claims.
- Competing claims for one reservation.
- Concurrent sequence allocation.
- Competing Call Next requests.
- Competing assignment attempts.
- Start and conflicting state transition.
- Completion replay.

F. Atomicity

- Required audit write failure.
- Quota write failure.
- Credential encryption failure.
- Assignment write failure.
- Idempotency outcome write failure.
- Full rollback of dependent state.

G. Persistence and regression

- Application restart.
- Committed reservation persistence.
- Committed ticket persistence.
- Committed assignment persistence.
- Idempotency persistence.
- Existing S00 regression suite.

Only include tests relevant to the actual approved
S01 scope.

Identify later-slice test dependencies separately.

For every test specify:

- Test identifier.
- Requirement or acceptance criterion.
- Preconditions.
- Action.
- Expected outcome.
- Test level.
- Required infrastructure.
- Mandatory or deferred classification.

Do not write test source files.

## 20. Implementation decomposition

Break S01 into small dependency-ordered work packages.

Suggested planning categories:

- S01 foundation extension.
- Operating session and availability.
- Reservation confirmation and quota.
- Anonymous context and private credentials.
- Verified arrival and queue ticket.
- Initial Call Next and assignment.
- Start and Complete Service.
- Customer and staff interfaces.
- Security and concurrency verification.
- Documentation and evidence.

These are suggested categories, not new
approved backlog identifiers.

Use actual backlog task identifiers where available.

For each work package provide:

- Objective.
- Requirements.
- Dependencies.
- Expected files or modules.
- Database impact.
- Security impact.
- Transaction impact.
- Mandatory tests.
- Definition of done.
- Estimated productive effort.
- Principal risks.

Identify opportunities to reuse S00 code.

Identify the critical path.

Recommend whether Prompt 14 should be split into
smaller separately authorized implementation prompts.

Do not implement any work package.

## 21. Mandatory effort re-estimation

The original approved delivery baseline is:

Submission deadline:
December 31, 2026.

Original gross availability:
188 hours.

Original productive capacity:
150.4 hours.

Original total implementation forecast:
148 hours.

Original nominal contingency:
2.4 hours.

Unvalidated optimization target:
135 hours.

Original slice allocations:

S00: 12 hours.
S01: 30 hours.
S02: 22 hours.
S03: 26 hours.
S04: 25 hours.
S05: 14 hours.
S06: 19 hours.

Original remaining allocation after S00:
136 hours.

S00 local engineering work is accepted.

S00 remote CI recovery and integration remain
outstanding.

Actual S00 productive effort is unmeasured.

Do not assume exactly 12 hours were consumed.

Do not assume the original 150.4 productive hours
remain available.

Perform a bottom-up S01 estimate based on:

- Actual approved scope.
- Existing S00 implementation.
- Required schema changes.
- Transaction complexity.
- Credential security.
- API implementation.
- Frontend implementation.
- Concurrency tests.
- Rollback tests.
- Documentation.
- Review and defect correction.
- Integration and regression verification.

For each work package estimate:

- Optimistic productive hours.
- Most likely productive hours.
- Pessimistic productive hours.

Explain assumptions and estimation uncertainty.

Provide:

- Total optimistic estimate.
- Total most likely estimate.
- Total pessimistic estimate.
- Recommended planning allocation.
- Comparison against original 30-hour allocation.
- Expected critical path.
- Deferred S00 CI recovery effort.
- Deferred S00 integration effort.
- Remaining delivery forecast.

Separate human productive effort from external
waiting time.

Do not invent a GitHub Support resolution date.

If actual elapsed effort or remaining availability
is needed, identify the exact owner input required.

Do not silently revise the approved delivery
baseline.

Present any revised schedule as a proposal
requiring owner acceptance.

## 22. Delivery risk assessment

Evaluate:

- GitHub account billing restriction.
- Unknown support response time.
- Stacked-branch integration risk.
- Potential S00 corrections after remote CI.
- S01 credential security complexity.
- MySQL concurrency verification complexity.
- Cross-slice schema dependencies.
- Unmeasured actual productive effort.
- December 31 submission deadline.
- Original narrow nominal contingency.

Propose mitigation without weakening:

- Security.
- Business correctness.
- Transaction atomicity.
- Audit requirements.
- Idempotency.
- Required tests.
- Remote CI acceptance.
- Honest challenge evidence.

Preserve all approved P0 requirements.

Keep P1 and P2 deferred.

If scope renegotiation is necessary, identify
the precise owner decision rather than silently
removing functionality.

## 23. Documentation and evidence updates

Record Official Codex Prompt 12C verbatim.

Update applicable existing:

evidence/03-build/CODEX_PROMPTS.md
evidence/03-build/CODEX_USAGE.md
evidence/03-build/DECISION_LOG.md
evidence/03-build/STAGE_SUMMARY.md

Use actual repository conventions.

Record:

- Owner-approved temporary CI deferral.
- GitHub billing error.
- Owner-reported support ticket submission.
- Remote CI remains mandatory.
- Stacked feature-branch strategy.
- Main remains unchanged.
- S00 implementation commit preserved.
- S01 readiness review authorization.
- No S01 implementation authorization.
- Actual capabilities used.
- Actual model identifier only if observable.

Create or update a focused S01 readiness and
implementation planning document in the
appropriate existing documentation structure.

Use the smallest necessary documentation change.

Record the proposed effort estimate separately
from the approved delivery baseline.

Do not overwrite the original baseline.

Do not modify approved requirements merely
to simplify S01.

All documentation changes must remain unstaged
and uncommitted.

These planning changes are intended for review
and later inclusion on the authorized S01 branch,
not as modifications to the published S00 commit.

Report the exact paths and explain how the
pending planning changes should be carried
onto the future S01 branch safely.

Do not create an evidence-only commit.

## 24. Preserve research evidence

Original research PDF SHA-256:

d8d08acdc0eb4ebf271df4da3790ad0f9f947fc76a9c06f765b1cefd22c43d98

Identify its actual path.

Verify the checksum remains unchanged.

Do not modify the PDF.

Preserve unrelated IDE files and local resources.

## 25. Final readiness gate

Assess whether S01 is ready for separate
implementation authorization.

Verify:

- Exact local S00 commit established.
- Remote publication independently verified
  or its verification limitation documented.
- Main remains unchanged.
- CI deferral accurately recorded.
- S00 verification evidence remains valid.
- Stacked-branch strategy is feasible.
- Approved S01 scope is understood.
- Required source documents were reviewed.
- Existing foundation reuse is understood.
- Data model changes are planned.
- Transaction boundaries are planned.
- Credential security is planned.
- API contracts are mapped.
- User interfaces are mapped.
- Mandatory test matrix is prepared.
- Work packages are dependency ordered.
- Bottom-up effort estimate is available.
- Open owner decisions are identified.

Do not classify unresolved material technical
decisions as completed.

The GitHub billing restriction alone must not
prevent S01 planning readiness under the
approved deferral.

It still prevents formal S00 remote CI acceptance
and integration.

## 26. Required primary verdict

Return exactly one primary verdict:

S01_READY_PENDING_IMPLEMENTATION_APPROVAL

S01_READINESS_REQUIRES_OWNER_DECISIONS

S01_READINESS_BLOCKED

Use S01_READY_PENDING_IMPLEMENTATION_APPROVAL
only when the planning and technical readiness
gates pass.

The verdict does not authorize implementation.

Use S01_READINESS_REQUIRES_OWNER_DECISIONS
when specific scope, architecture, security or
delivery decisions require owner approval.

Use S01_READINESS_BLOCKED when a material
repository, evidence or technical problem
prevents a reliable readiness assessment.

## 27. Required final execution report

A. Executive summary
- Primary verdict.
- S00 local acceptance status.
- Remote CI deferral status.
- S01 readiness status.
- Required owner decisions.

B. Repository verification
- Actual repository root.
- Current branch.
- Local HEAD.
- S00 commit parent.
- Local main SHA.
- Remote main SHA.
- Remote feature SHA.
- Exact SHA equality result.
- Pull request status.
- Verification limitations.

C. External CI blocker
- Observed billing annotation.
- Actual workflow metadata if available.
- Owner-reported support ticket status.
- Confirmed versus unconfirmed findings.
- Deferred recovery procedure.

D. Foundation reuse
- Existing S00 capabilities.
- Required extensions.
- Architecture compliance.
- Residual security findings.

E. S01 scope and traceability
- Actual backlog tasks.
- Requirement IDs.
- Business rules.
- Acceptance criteria.
- Engineering decisions.
- Explicit exclusions.

F. S01 technical plan
- Data model.
- Transactions and locking.
- Credential security.
- Lifecycle transitions.
- Scheduling boundary.
- API contracts.
- User interface plan.

G. S01 test plan
- Requirement-traceable test matrix.
- Mandatory tests.
- Concurrency tests.
- Security tests.
- Rollback tests.
- Regression tests.

H. Implementation work packages
- Dependency order.
- Critical path.
- Expected modules.
- Definition of done.
- Recommended prompt decomposition.

I. Effort re-estimation
- Optimistic estimate.
- Most likely estimate.
- Pessimistic estimate.
- Recommended S01 allocation.
- Comparison with original 30 hours.
- Outstanding S00 recovery effort.
- Revised remaining forecast proposal.
- Missing owner inputs.

J. Risks and decisions
- Material risks.
- Mitigations.
- Unresolved decisions.
- Recommended owner actions.

K. Documentation and evidence
- Exact files reviewed.
- Exact files created or modified.
- Prompt evidence.
- Authorization evidence.
- Actual capabilities used.
- Actual model identifier if observable.

L. Final Git state
- Current branch.
- HEAD SHA.
- Local main SHA.
- Index state.
- Working-tree changes.
- Research PDF checksum.
- Confirmation no commit or push occurred.
- Confirmation no S01 implementation occurred.

M. Recommended next action
- Specific approval needed.
- Proposed Prompt 14 implementation sequence.
- Safe transfer of planning changes to the
  future S01 branch.
- Deferred S00 CI recovery action.

## 28. Mandatory stop condition

Stop after returning the readiness report.

Do not create the S01 branch.

Do not implement S01.

Do not write application source code.

Do not create database migrations.

Do not write test source code.

Do not change dependencies.

Do not modify CI workflows.

Do not stage files.

Do not commit.

Do not push.

Do not merge.

Do not rerun remote CI.

Do not deploy publicly.

Do not automatically execute Prompt 14.
````

## Official Codex Prompt 12D · Owner decisions and delivery optimization

````text
# OFFICIAL CODEX PROMPT 12D

Project: QueueNexus
Challenge: GeeksforGeeks × OpenAI Codex
Stage: 03 — Build
Task: S01 Owner Decision Consolidation and
      Delivery Optimization
Mode: Planning and documentation only

## 1. Objective

Consolidate the approved S01 owner decisions,
inspect the detailed Prompt 12C readiness plan,
and optimize the implementation sequence.

Produce a defensible remaining delivery forecast
that respects the December 31, 2026 deadline.

Do not begin S01 implementation.

## 2. Approved owner decisions

S01-D01 — APPROVED

Include minimum repeat-safe, audited missed-call
reconciliation in S01.

Preserve:
- Two-minute exclusive call deadline.
- Atomic counter occupancy release.
- Ticket transition to SKIPPED.
- Assignment transition to MISSED.
- Reservation remains CLAIMED.
- Original reservation and ticket identity.
- Authorization, concurrency and audit safeguards.

Defer customer return and preferential recovery
to S03.

S01-D02 — APPROVED

Include verified private credential handoff for
receptionist-assisted reservations.

Preserve:
- Separate status and management credentials.
- Secure temporary encrypted delivery.
- Authorized idempotent replay.
- Phone-free customer access.
- Privacy, audit and transaction safeguards.

Do not introduce mandatory OTP, mobile numbers
or customer accounts.

S01-D03 — APPROVED

Use an isolated FIFO scheduling fixture for S01.

Preserve:
- Deterministic ordering.
- Eligibility.
- Counter compatibility.
- Reusable pure Java scheduling logic.
- Atomic assignment.
- Authorization.
- Idempotency.
- Required audit.

Keep advanced scheduling and recovery in their
approved later slices.

Do not silently change the final scheduling policy.

S01-D04 — OPTIMIZATION APPROACH APPROVED

The owner accepts the recommended approach:

- Preserve original working-hour assumptions.
- Inspect detailed work-package estimates.
- Optimize implementation sequencing.
- Reuse verified foundation components.
- Split S01 into smaller implementation packages.
- Preserve mandatory engineering requirements.

The final revised effort allocation remains
subject to separate owner acceptance.

This is not implementation authorization.

## 3. Repository safeguards

Expected branch:

feature/s00-engineering-foundation

Expected HEAD:

8dcd22ac81fca232488b026f3acc7374cca1b931

Expected main:

36e47012f96f8db756f7e0272a409caeb63a2b25

Expected pending changes:

- S01 readiness planning document.
- evidence/03-build/CODEX_PROMPTS.md
- evidence/03-build/CODEX_USAGE.md
- evidence/03-build/DECISION_LOG.md
- evidence/03-build/STAGE_SUMMARY.md

Inspect actual state.

Preserve existing Prompt 12C planning changes.

Do not reset, stash or discard them.

Stop if unexpected application changes,
repository divergence or unrelated work exists.

Preserve the existing S00 commit, feature branch
and pull request.

Keep main unchanged.

Remote CI remains mandatory before integration.

## 4. Review actual readiness plan

Read the S01 readiness document created by
Prompt 12C.

Read applicable approved requirements,
engineering decisions and backlog documents.

Locate actual document paths.

Do not rely solely on the previous execution
report or historical summaries.

Reconcile S01-D01, S01-D02 and S01-D03 against
the detailed technical plan.

Identify any remaining material ambiguity.

Do not silently reinterpret approved decisions.

## 5. Inspect detailed effort estimates

Previous Prompt 12C estimates:

S01 optimistic: 32 hours.
S01 most likely: 50 hours.
S01 pessimistic: 83 hours.
S01 proposed allocation: 56 hours.

S00 outstanding CI and integration:
Optimistic: 2 hours.
Most likely: 4 hours.
Pessimistic: 6 hours.

S02: 22 hours.
S03: 26 hours.
S04: 25 hours.
S05: 14 hours.
S06: 19 hours.

Previous remaining forecast: 166 hours.

Extract the actual work-package estimates.

For every S01 work package identify:

- Existing estimate.
- Scope.
- Dependencies.
- Existing reusable implementation.
- Required new implementation.
- Mandatory tests.
- Security and transaction complexity.
- Potential duplicated work.
- Proposed optimization.
- Revised estimate.
- Reason for any estimate reduction.
- Remaining uncertainty.

Do not reduce estimates merely to fit the deadline.

## 6. Evaluate legitimate optimizations

Evaluate the following opportunities against
actual repository source and approved design.

A. Foundation reuse

Reuse existing:

- Staff authentication and authorization.
- Binary UUID conversion.
- Configuration queries.
- Transaction infrastructure.
- API problem handling.
- Thymeleaf layouts.
- Docker Compose.
- Testcontainers infrastructure.
- Existing CI configuration.

Avoid unnecessary rewrites.

B. Shared transactional components

Evaluate reusable components for:

- Establishment coordination.
- Authoritative time.
- Idempotency.
- Required audit writes.
- Sequence allocation.
- Transaction retry classification.

Avoid duplicating transaction orchestration
across individual commands.

Do not introduce unnecessary abstractions.

C. Schema planning

Plan coherent additive Flyway migrations.

Preserve existing V1 and V2.

Avoid speculative tables or fields that are not
required by approved scope.

Do not omit required constraints or indexes.

D. Test infrastructure

Evaluate reusable:

- MySQL test fixtures.
- Staff authentication helpers.
- Reservation builders.
- Deterministic clock controls.
- Concurrency test helpers.
- Transaction failure injection.
- Integration test setup.

Reuse infrastructure without reducing mandatory
test coverage or isolation.

E. Frontend efficiency

Use existing Thymeleaf and Bootstrap components.

Prefer minimal functional screens.

Consolidate screens where appropriate.

Avoid custom design systems, animation,
unnecessary styling and frontend frameworks.

Preserve accessibility, security and usability.

F. Incremental scheduling architecture

Implement the initial FIFO component so that
S02 can extend it without unnecessary rewrites.

Do not implement advanced scheduling early.

G. Evidence and documentation

Record implementation evidence incrementally.

Avoid repeating identical information across
multiple documents where references suffice.

Preserve required challenge evidence.

## 7. Proposed S01 implementation sequence

Evaluate the following three-package structure.

Prompt 14A:
Booking and secure customer authority.

Candidate scope:
- Required schema extensions.
- Operating sessions and availability.
- Reservation confirmation.
- Atomic quota accounting.
- Anonymous customer context.
- Private credential generation.
- Encrypted temporary delivery.
- Idempotency.
- Cancellation and expiry.
- Relevant mandatory tests.

Prompt 14B:
Arrival and service lifecycle.

Candidate scope:
- Assisted reservation handoff.
- Phone-free walk-ins.
- Verified arrival.
- Queue ticket allocation.
- Isolated FIFO scheduling.
- Call Next.
- Start Service.
- Complete Service.
- Minimum missed-call reconciliation.
- Relevant mandatory tests.

Prompt 14C:
User interfaces and integrated verification.

Candidate scope:
- Minimal customer and staff interfaces.
- End-to-end verification.
- Security regression.
- Concurrency regression.
- Persistence and rollback verification.
- Documentation and evidence.

Reconcile this decomposition with the actual
S01-01 through S01-04 backlog.

Adjust package boundaries if required by
technical dependencies.

Do not defer security, audit, atomicity or
mandatory package-specific tests until 14C.

For each package provide:

- Exact scope.
- Requirement traceability.
- Dependencies.
- Expected files and modules.
- Mandatory verification gates.
- Definition of done.
- Optimistic effort.
- Most likely effort.
- Pessimistic effort.
- Recommended allocation.

## 8. Remaining delivery capacity

Retain the original planning assumptions:

7 gross hours per weekday.
6 gross hours per weekend day.
80 percent productive efficiency.

December 5 through December 31 inclusive:

19 weekdays.
8 weekend days.

Gross availability:

19 × 7 + 8 × 6 = 181 hours.

Maximum estimated productive capacity:

181 × 0.8 = 144.8 hours.

This is an upper-bound calendar estimate.

Actual elapsed effort, unavailable time,
owner review windows and the exact submission
cutoff remain unconfirmed.

Do not assume all 144.8 hours are still available.

Do not assume additional working hours.

Do not invent employer permission or availability.

Do not count unattended Codex execution time
as human productive effort.

Distinguish:

- Human active effort.
- Codex execution time.
- Verification waiting time.
- External support waiting time.

Account for dependencies and critical-path delays.

## 9. Remaining forecast optimization

Produce a revised forecast covering:

- Outstanding S00 CI recovery.
- S00 integration.
- S01 implementation.
- S02 implementation.
- S03 implementation.
- S04 implementation.
- S05 implementation.
- S06 implementation.
- Required release and challenge evidence.

Retain original S02–S06 estimates unless actual
evidence supports a revised estimate.

Identify legitimate cross-slice reuse opportunities.

Avoid double-counting shared infrastructure.

Preserve required post-S01 re-estimation.

Provide:

- Optimistic remaining forecast.
- Most likely remaining forecast.
- Pessimistic remaining forecast.
- Recommended planning allocation.
- Difference from previous 166-hour forecast.
- Difference from maximum 144.8-hour capacity.
- Remaining contingency or shortfall.
- Assumptions.
- Principal delivery risks.

Prefer a meaningful contingency.

If the full approved scope cannot realistically
fit the calendar, state that explicitly.

Do not manufacture a feasible forecast.

## 10. Non-negotiable requirements

Preserve:

- All 40 approved P0 identifiers.
- Approved business rules.
- Approved architecture.
- Approved engineering decisions.
- Credential security.
- Transaction atomicity.
- Concurrency correctness.
- Idempotency.
- Required audit.
- Mandatory verification.
- Real MySQL persistence tests.
- Remote CI acceptance.
- Honest challenge evidence.

Keep P1 and P2 deferred.

Do not remove functionality without separate
owner authorization.

Do not weaken tests to reduce estimates.

Do not introduce additional dependencies
merely for convenience.

## 11. Revised milestone calendar

Propose a dependency-ordered delivery calendar.

Include:

- Prompt 14A.
- Prompt 14B.
- Prompt 14C.
- Post-S01 re-estimation.
- S02.
- S03.
- S04.
- S05.
- S06.
- Final verification.
- Documentation.
- Release.
- Automation.
- Challenge submission.

Treat S00 remote CI recovery as an independent
external dependency until integration.

Do not invent a GitHub Support resolution date.

Identify milestones affected by unresolved CI.

Present the revised calendar as a proposal,
not an approved replacement baseline.

## 12. Documentation and evidence

Record Prompt 12D verbatim.

Record the three approved technical decisions
and the approved optimization approach.

Update the existing S01 readiness plan.

Update applicable Stage 3 evidence files.

Preserve the original approved delivery baseline.

Record revised estimates as proposals.

Use the smallest necessary documentation changes.

Keep all changes unstaged and uncommitted.

Do not modify application source, tests,
migrations, dependencies or CI workflows.

Preserve the research PDF checksum.

## 13. Required final verdict

Return exactly one primary verdict:

S01_OPTIMIZED_PLAN_PENDING_APPROVAL

S01_DELIVERY_CAPACITY_SHORTFALL

S01_PLANNING_REQUIRES_CLARIFICATION

Do not report implementation readiness as
authorization to begin implementation.

## 14. Required execution report

A. Executive summary and verdict.

B. Consolidated owner decisions.

C. Detailed original versus revised S01
   work-package estimates.

D. Evidence supporting each optimization.

E. Prompt 14A, 14B and 14C scope,
   dependencies and verification gates.

F. Revised remaining forecast.

G. Remaining capacity and contingency.

H. Proposed milestone calendar.

I. Unresolved risks and owner decisions.

J. Exact documentation changes.

K. Final repository state.

L. Recommended next authorization.

## 15. Mandatory stop condition

Do not create the S01 branch.

Do not implement S01.

Do not write application code.

Do not create migrations or test source files.

Do not stage or commit.

Do not push.

Do not merge or rebase.

Do not rerun remote CI.

Do not deploy.

Stop after returning the optimization report.
````

## Official Codex Prompt 12B.1 · Remote CI verification interrupted by integration

````text
# OFFICIAL CODEX PROMPT 12B.1

Project: QueueNexus
Challenge: GeeksforGeeks × OpenAI Codex
Stage: 03 — Build
Task: S00 Remote CI Verification and
      Integration Readiness Review
Mode: Read-only repository verification
      and evidence documentation

## 1. Objective

Verify successful remote GitHub Actions execution
for the existing S00 engineering foundation commit.

The owner has supplied a GitHub PR screenshot
showing:

- All checks have passed.
- Two successful checks.
- No conflicts with the base branch.
- Pull request #1 remains open.
- Displayed commit abbreviation: 8dcd22a.

Treat this screenshot as preliminary evidence.

Independently verify the exact commit, workflow
execution, available test results, artifacts,
and integration readiness.

Do not merge or begin S01.

## 2. Owner authorization

The owner explicitly states:

"I accept the Prompt 12D optimization report.
I authorize Official Codex Prompt 12B.1 for
exact-SHA remote CI verification and S00
integration readiness review. Preserve all five
pending planning and evidence paths. Do not merge,
commit, create branches or begin S01 implementation.
The final delivery allocation remains pending."

Do not expand this authorization.

## 3. Expected repository baseline

Repository:
https://github.com/shailesh3007/queuenexus

Local repository:
/home/stpl/Desktop/gfgXcodex/queuenexus

Expected current branch:
feature/s00-engineering-foundation

Expected S00 commit:
8dcd22ac81fca232488b026f3acc7374cca1b931

Expected commit message:
feat: establish verified QueueNexus engineering foundation

Expected parent and main:
36e47012f96f8db756f7e0272a409caeb63a2b25

Expected pull request:
#1

Expected PR head:
feature/s00-engineering-foundation

Expected PR base:
main

Inspect actual state rather than assuming
these values remain correct.

## 4. Preserve pending planning changes

Prompt 12C and Prompt 12D produced five
pending planning and evidence paths:

- Existing S01 readiness planning document.
- evidence/03-build/CODEX_PROMPTS.md
- evidence/03-build/CODEX_USAGE.md
- evidence/03-build/DECISION_LOG.md
- evidence/03-build/STAGE_SUMMARY.md

Locate the exact readiness document path.

Inspect:

- git status
- Current branch and HEAD
- Staged changes
- Unstaged changes
- Untracked files
- Local branch references

Record the initial content hashes of the five
pending files where practical.

Preserve all existing planning content.

Do not reset, stash, clean, checkout, switch,
rebase or discard changes.

The index must remain empty.

Stop if unexpected application changes,
repository divergence or unrelated work exists.

## 5. Verify remote repository references

Use authorized read-only GitHub access.

Verify independently:

- Remote S00 feature branch SHA.
- Remote main SHA.
- Local S00 HEAD.
- Local main SHA.
- S00 commit parent.
- Pull request head and base references.
- Pull request open and unmerged state.
- Pull request mergeability.
- Absence of an S01 feature branch.

Confirm the remote S00 feature SHA equals:

8dcd22ac81fca232488b026f3acc7374cca1b931

Confirm main remains unchanged at:

36e47012f96f8db756f7e0272a409caeb63a2b25

Use git ls-remote or authorized read-only
GitHub API queries where appropriate.

Do not update or rewrite remote references.

## 6. Preserve historical CI failure evidence

Previously observed workflow runs:

Push:
47418301690

Pull request:
47418413763

Previously observed failure:

"The job was not started because your account
is locked due to a billing issue."

Both previous executions failed before
application verification began.

Preserve this history.

Do not replace earlier failure records with
the later successful outcome.

Determine whether the successful checks are:

- Rerun attempts of the existing runs.
- New workflow runs.
- Another verifiable execution mechanism.

Record actual run IDs and attempt numbers.

Do not assume the original billing restriction
has been permanently resolved.

## 7. Exact-SHA workflow verification

Inspect the committed workflow definition at:

.github/workflows/s00-ci.yml

Read it from the exact committed S00 revision.

Identify its actual:

- Workflow name.
- Trigger events.
- Job names.
- Runner environment.
- Java configuration.
- Maven verification commands.
- Docker build commands, if configured.
- Artifact upload configuration.
- Permissions.
- Pinned action revisions.

Verify the successful push workflow.

Verify the successful pull request workflow.

For each execution record:

- Workflow name.
- Run ID.
- Run attempt.
- Event type.
- Head branch.
- Head SHA.
- Workflow conclusion.
- Job conclusion.
- Relevant timestamps.
- Job and run URLs.
- Actual checked-out revision where observable.

For pull request execution, distinguish the
PR head SHA from the synthetic merge SHA.

Do not incorrectly require a PR merge-ref
checkout to equal the feature branch SHA.

Verify the synthetic merge revision corresponds
to the approved S00 head and expected base.

Previously observed synthetic merge SHA:

dc100f208f590eaa57e3e60da061fae3679f9731

Treat this as historical evidence, not a
guaranteed current value.

## 8. Inspect actual remote verification results

Inspect available successful workflow logs.

Confirm which steps actually executed.

Where supported by the evidence, record:

- Java version.
- Maven wrapper version.
- Maven runtime version.
- MySQL Testcontainers execution.
- MySQL server version.
- Ryuk behavior.
- Unit test count.
- Integration test count.
- Security-related test count.
- Failures.
- Errors.
- Skipped tests.
- Maven build conclusion.
- JaCoCo coverage.
- Application packaging.
- Docker image build, if configured.

The previously verified local results were:

3 unit tests.
12 integration tests.
15 total tests.
10 security-related tests within those totals.

Zero failures.
Zero errors.
Zero skips.

Line coverage:
237/254 = 93.31 percent.

Branch coverage:
62/92 = 67.39 percent.

These are local results only.

Do not copy them into the remote results
unless independently supported by remote
logs or artifacts.

Investigate material differences.

Do not modify source or rerun workflows
to eliminate differences.

## 9. Verify workflow artifacts

Inspect actual artifact metadata.

Where authorized and available, download
relevant artifacts to an isolated temporary
location outside the repository.

Inspect applicable:

- Surefire reports.
- Failsafe reports.
- JaCoCo reports.
- Packaged application artifact.
- Other configured verification artifacts.

Record:

- Artifact name.
- Associated workflow run and attempt.
- Availability.
- Size where observable.
- Relevant contents.
- Verification result.

Inspect the packaged JDBC dependency if the
application JAR is available.

Confirm whether Connector/J 26.10.0 is the
sole packaged MySQL JDBC driver.

Do not require artifacts that the approved
workflow does not produce.

Distinguish:

- Verified.
- Not configured.
- Unavailable.
- Not independently verified.

Do not claim Docker image publication or
deployment from a successful image build.

Do not require remote artifact hashes to
match the local artifact unless the build
environment and reproducibility conditions
justify that comparison.

## 10. Security and operational evidence

Preserve the accepted SEC-01 local evidence.

Previously verified:

- Connector/J 26.10.0.
- CVE-2026-61082 remediation.
- Patched MySQL 8.4.13.1 RPM.
- Populated V1-to-V2 migration.
- Shared JPA/JDBC transaction rollback.
- Binary UUID handling.
- READ COMMITTED behavior.
- Staff authorization.
- Restart and persistence.
- Database outage and recovery.

Do not claim that remote CI independently
verified all these operational scenarios
unless the remote evidence supports it.

Inspect available remote MySQL image identity
and package provenance evidence.

If the exact patched package or image digest
cannot be established remotely, record that
limitation.

Preserve existing residual risks:

- Spring Boot health-selector advisory.
- Flyway MySQL version-support warning.
- Incomplete transitive dependency coverage.
- Incomplete container OS advisory coverage.
- Docker Desktop security limitations.
- Production TLS verification.
- Backup restoration verification.
- Deployment image provenance.

Do not change dependencies, migrations,
application code or configuration.

If a new material security blocker is
identified, report it and stop.

## 11. Integration readiness assessment

Determine whether S00 satisfies the previously
approved integration requirements.

Evaluate:

- Exact remote feature SHA.
- Successful required workflow execution.
- Actual execution of mandatory test steps.
- Available verification artifacts.
- Unchanged main.
- Open and unmerged pull request.
- No unresolved material security blocker.
- No merge conflict.
- Preservation of pending planning work.

Do not treat a green check icon alone as
complete verification.

If mandatory evidence is inaccessible,
identify the exact missing evidence.

Do not invent results or bypass the gate.

Do not merge even if all gates pass.

## 12. Future integration strategy

The owner previously approved stacked branching
because remote CI was blocked.

Successful CI may remove the need for that
temporary workaround.

Evaluate the feasibility of returning to:

1. Integrate S00 into main.
2. Verify the resulting main revision.
3. Preserve all pending S01 planning work.
4. Create the future S01 branch from the
   verified integrated main.

This is a recommendation only.

Identify a safe procedure for transferring
the five pending planning and evidence paths
without losing content or accidentally
including them in S00 integration.

Prefer preserving the existing S00 commit
and its verified ancestry.

Do not execute any branch or merge operation.

Any integration method and change to the
branching strategy require separate approval.

## 13. Preserve the delivery forecast

Prompt 12D verdict:

S01_DELIVERY_CAPACITY_SHORTFALL

Current remaining estimates:

Optimistic: 140 productive hours.
Most likely: 157 productive hours.
Pessimistic: 193 productive hours.
Recommended allocation: 163 productive hours.

Proposed S01 allocation:

14A: 25 hours.
14B: 13 hours.
14C: 15 hours.

Total S01 allocation: 53 hours.

Maximum December 5–31 productive capacity:
144.8 hours before elapsed or unavailable time.

Recommended allocation shortfall:
18.2 hours.

Most-likely forecast shortfall:
12.2 hours.

The final delivery allocation remains pending.

Successful remote CI may reduce uncertainty
in S00 closeout, but do not automatically
subtract its entire four-hour allowance.

Integration and evidence review still require
effort.

Do not revise the approved delivery baseline.

Record actual effort only if measurable.

Do not invent recovered capacity.

## 14. Evidence documentation

Record Official Codex Prompt 12B.1 verbatim.

Update applicable existing Stage 3 evidence:

- CODEX_PROMPTS.md
- CODEX_USAGE.md
- DECISION_LOG.md
- STAGE_SUMMARY.md

Record:

- Owner authorization.
- Historical billing-related CI failures.
- Successful workflow runs and attempts.
- Exact verified commit references.
- Actual remote test results.
- Artifact verification.
- Security dispositions.
- Remaining limitations.
- Integration readiness verdict.
- Recommended next authorization.

Record actual Codex model and reasoning
effort only if observable.

Preserve the existing S01 readiness plan.

Do not rewrite Prompt 12C or Prompt 12D
historical evidence.

If a current-status clarification is necessary
in the readiness plan, preserve its original
findings and clearly identify the later update.

Do not introduce additional documentation
files unless separately authorized.

Keep all changes unstaged and uncommitted.

## 15. Final repository safeguards

Verify:

- Current branch unchanged.
- HEAD unchanged.
- Local main unchanged.
- Remote main unchanged.
- Remote S00 feature SHA unchanged.
- Pull request remains open and unmerged.
- No S01 branch created.
- Index empty.
- All five pending planning paths preserved.
- No application source changes.
- No test source changes.
- No migration changes.
- No dependency changes.
- No CI workflow changes.
- No unexpected files.
- git diff --check passes for changed content.

Verify the research PDF checksum remains:

d8d08acdc0eb4ebf271df4da3790ad0f9f947fc76a9c06f765b1cefd22c43d98

Remove only temporary files created by this task.

Do not remove Docker images, containers,
volumes or unrelated user files.

## 16. Required final verdict

Return exactly one primary verdict:

S00_REMOTE_CI_VERIFIED_PENDING_INTEGRATION_APPROVAL

S00_REMOTE_CI_VERIFICATION_INCOMPLETE

S00_INTEGRATION_BLOCKED

Select the verdict based on actual evidence.

Do not report S00 as integrated.

## 17. Required execution report

A. Executive summary and primary verdict.

B. Local and remote repository references.

C. Historical CI failure and recovery timeline.

D. Successful workflow verification table.

E. Remote test and coverage results.

F. Artifact and build verification.

G. Security and operational evidence.

H. Integration readiness assessment.

I. Proposed safe integration procedure.

J. Pending planning file preservation.

K. Delivery forecast status.

L. Exact documentation changes.

M. Final repository state.

N. Remaining risks and limitations.

O. Recommended next owner authorization.

Include direct GitHub workflow and PR links
where available.

Clearly distinguish local evidence from
remote evidence.

## 18. Mandatory stop condition

Do not stage.

Do not commit.

Do not push.

Do not merge.

Do not rebase.

Do not create or switch branches.

Do not rerun GitHub Actions.

Do not modify application source.

Do not modify tests or migrations.

Do not modify dependencies or CI workflows.

Do not deploy.

Do not begin S01 implementation.

Stop after returning the verification report.
````

## Official Codex Prompt 12B.2 · Post-integration verification interrupted by revert

````text
# OFFICIAL CODEX PROMPT 12B.2

Project: QueueNexus
Challenge: GeeksforGeeks × OpenAI Codex
Stage: 03 — Build
Task: S00 Post-Integration Verification
      and Evidence Closure
Mode: Read-only repository verification
      and evidence documentation

## 1. Objective

Complete the S00 verification interrupted by
the unexpected remote integration discovered
during Official Codex Prompt 12B.1.

The owner has confirmed that PR #1 was
intentionally merged.

Verify the integrated baseline, inspect both
successful remote CI executions and their
artifacts, and accurately document the
integration history.

Do not synchronize local main or begin S01.

## 2. Explicit owner authorization

The owner states:

"I confirm that PR #1 was intentionally merged.
I accept e808589e46a25dc7f47c0818eda98fbcd74d0cd7
as the intended integrated baseline, subject to
verification. I authorize Official Codex Prompt
12B.2 for post-integration verification, remote
CI artifact inspection and evidence documentation.
Preserve all five pending planning paths.
Do not synchronize local main, create branches,
commit, push or begin S01 implementation."

Do not expand this authorization.

## 3. Expected repository state

Repository:
https://github.com/shailesh3007/queuenexus

Local repository:
/home/stpl/Desktop/gfgXcodex/queuenexus

Current branch:
feature/s00-engineering-foundation

Expected local HEAD and remote S00 feature SHA:
8dcd22ac81fca232488b026f3acc7374cca1b931

Expected local main:
36e47012f96f8db756f7e0272a409caeb63a2b25

Expected remote main:
e808589e46a25dc7f47c0818eda98fbcd74d0cd7

Expected pull request:
#1, merged and closed.

Expected S01 branch:
Absent locally and remotely.

Inspect actual state independently.

Stop if additional unexpected divergence,
application modifications or unrelated work
is discovered.

## 4. Preserve pending planning work

Locate and preserve the five pending paths:

- S01 readiness planning document.
- evidence/03-build/CODEX_PROMPTS.md
- evidence/03-build/CODEX_USAGE.md
- evidence/03-build/DECISION_LOG.md
- evidence/03-build/STAGE_SUMMARY.md

Record:

- Exact paths.
- Initial file hashes.
- Tracked or untracked status.
- Staged and unstaged state.
- Current branch and HEAD.

Preserve all previously recorded owner decisions,
planning estimates and historical evidence.

Do not reset, stash, clean, checkout, switch,
rebase or discard changes.

The index must remain empty.

## 5. Verify the integrated remote baseline

Use authorized read-only GitHub API access
and git ls-remote where appropriate.

Verify:

- Remote main SHA.
- Remote S00 feature SHA.
- PR #1 merged status.
- PR head and base references.
- Merge commit SHA.
- Merge timestamp.
- Merge actor where observable.
- Merge commit parents.
- S00 commit ancestry.

Expected merge commit:

e808589e46a25dc7f47c0818eda98fbcd74d0cd7

Expected first parent:

36e47012f96f8db756f7e0272a409caeb63a2b25

Expected second parent:

8dcd22ac81fca232488b026f3acc7374cca1b931

Confirm the original verified S00 commit is
preserved in integrated main history.

Do not assume parent verification alone
establishes identical application content.

## 6. Verify integrated tree equivalence

Compare the Git tree of the integrated merge
commit against the exact verified S00 commit.

Prefer authoritative commit tree identifiers
from read-only GitHub API responses.

Determine whether:

Tree(e808589...) == Tree(8dcd22a...)

If identical, record the exact tree SHA and
the evidence supporting equivalence.

If different:

- Identify every differing path.
- Determine whether the differences affect
  application code, tests, migrations,
  dependencies, workflows or documentation.
- Report the materiality of the differences.
- Do not automatically accept changed content.
- Stop if additional owner approval is required.

Do not fetch into or update local repository
references during this task.

If remote inspection is insufficient, report
the limitation rather than synchronizing main.

## 7. Preserve historical CI failures

Previously observed GitHub Actions runs:

Push:
47418301690, attempt 1.

Pull request:
47418413763, attempt 1.

Previously reported annotation:

"The job was not started because your account
is locked due to a billing issue."

Verify available attempt history.

Inspect intermediate attempts where accessible.

Do not invent the result of PR attempt 2.

Preserve the distinction between:

- Billing-blocked attempts.
- Successful reruns.
- Application test failures, if any.
- Attempts whose evidence is unavailable.

The owner reported submitting a GitHub Support
ticket.

Do not invent its ID, response or resolution.

Successful workflow execution does not establish
permanent resolution of the billing restriction.

## 8. Verify successful remote CI executions

Previously observed successful executions:

Push workflow:
Run 47418301690.
Attempt 2.
Artifact ID 15892085398.
Previously observed size: 321214 bytes.

Pull request workflow:
Run 47418413763.
Attempt 3.
Artifact ID 15890033362.
Previously observed size: 321210 bytes.

Independently verify current metadata.

For each successful execution record:

- Workflow name.
- Run ID.
- Attempt number.
- Trigger event.
- Head branch.
- Head SHA.
- Actual checked-out revision.
- Workflow conclusion.
- Job conclusion.
- Relevant step conclusions.
- Start and completion timestamps.
- Run and job URLs.

Both runs must correspond to the approved
S00 head commit:

8dcd22ac81fca232488b026f3acc7374cca1b931

For the pull request workflow, distinguish
the PR head SHA from the synthetic merge SHA.

Previously observed synthetic merge SHA:

dc100f208f590eaa57e3e60da061fae3679f9731

Inspect checkout logs where available.

Verify the actual PR checkout revision and
its relationship to the approved head and base.

Do not confuse the synthetic CI merge revision
with the final integrated merge commit.

## 9. Inspect the committed workflow

Read the exact S00 revision of:

.github/workflows/s00-ci.yml

Verify its actual:

- Workflow triggers.
- Runner environment.
- Java configuration.
- Maven verification command.
- MySQL Testcontainers verification.
- Artifact upload configuration.
- Permissions.
- Pinned action revisions.

Prompt 12B.1 reported that the workflow uploads
Surefire, Failsafe and JaCoCo reports.

It does not configure a Docker image build
or application JAR upload.

Verify these statements against the committed
workflow rather than assuming them.

Do not modify the workflow.

## 10. Inspect remote verification artifacts

Use authorized read-only GitHub access.

Download both successful verification artifacts
to isolated temporary locations outside the
repository, where access permits.

Do not expose authentication tokens or secrets.

Inspect the archives safely.

Verify artifact association with the correct
workflow run and successful attempt.

Inspect applicable:

- Surefire XML reports.
- Failsafe XML reports.
- JaCoCo XML or HTML reports.
- Maven verification summaries.
- Other configured verification evidence.

Record separately for each successful run:

- Unit test count.
- Integration test count.
- Total test count.
- Security-related test count, where identifiable.
- Failures.
- Errors.
- Skipped tests.
- Line coverage.
- Branch coverage.
- Maven verification conclusion.

Avoid double-counting aggregate and individual
test reports.

Derive coverage from actual report counters.

Compare remote results with the accepted
local verification baseline:

3 unit tests.
12 integration tests.
15 total tests.
10 security-related tests within those totals.

Zero failures.
Zero errors.
Zero skips.

Line coverage:
237/254 = 93.31 percent.

Branch coverage:
62/92 = 67.39 percent.

These local values are comparison data only.

Do not claim identical remote results unless
supported by the downloaded reports.

Investigate material discrepancies.

If artifacts or logs are inaccessible, report
the exact access limitation and missing evidence.

Do not rerun CI.

## 11. Remote runtime and security evidence

Inspect available logs for:

- Java runtime version.
- Maven wrapper and runtime versions.
- Testcontainers execution.
- Ryuk behavior.
- MySQL image identity.
- MySQL server version.
- Actual dependency resolution, where observable.

Determine whether remote evidence establishes
the patched MySQL package provenance.

Do not infer RPM patch identity solely from
the SQL server version.

Preserve the accepted local SEC-01 evidence:

- Connector/J 26.10.0 is the sole packaged driver.
- CVE-2026-61082 remediation.
- Patched MySQL 8.4.13.1 RPM.
- Populated V1-to-V2 migration.
- Shared JPA/JDBC transaction rollback.
- Binary UUID verification.
- READ COMMITTED behavior.
- Staff authorization.
- Restart and persistence.
- Database outage and recovery.

Distinguish local verification from remote
verification.

The workflow reportedly does not upload a JAR
or build a Docker image.

Do not claim remote JAR inspection, Docker
image verification or deployment unless
actual evidence establishes those operations.

Preserve all documented residual security risks.

If a new material security blocker is discovered,
report it and stop.

## 12. Inspect integrated-main CI status

Determine whether the committed workflow
is configured to execute after a push to main.

Inspect any available workflow runs associated
with the exact integrated merge commit:

e808589e46a25dc7f47c0818eda98fbcd74d0cd7

If a run exists, record:

- Run ID and attempt.
- Trigger.
- Exact SHA.
- Workflow and job conclusions.
- Available verification evidence.

If no run exists, distinguish:

- Workflow not configured for main.
- Workflow configured but not observed.
- Workflow pending.
- Evidence inaccessible.

Do not introduce a new mandatory main-branch
CI requirement if it was not part of the
approved integration gates.

However, report any observed failing or
incomplete integrated-main verification.

Do not rerun or modify CI.

## 13. Post-integration acceptance assessment

Evaluate:

- Owner confirmation of intentional merge.
- Exact integrated remote main SHA.
- Expected merge parents.
- Preserved S00 commit ancestry.
- Integrated tree equivalence.
- Successful push CI execution.
- Successful PR CI execution.
- Mandatory remote verification steps.
- Actual test and coverage artifacts.
- Security dispositions.
- Preservation of all pending planning work.

Clearly distinguish:

- Verified integration.
- Integration performed outside the original
  Codex authorization sequence.
- Verification completed after integration.

Do not retroactively claim Prompt 13 was
executed or that Codex performed the merge.

Do not rewrite historical evidence.

## 14. Prepare local reconciliation procedure

Propose a safe procedure for a future,
separately authorized Prompt 13R.

The proposed procedure must:

- Preserve the existing S00 feature branch.
- Preserve all five pending planning paths.
- Verify the remote main revision again.
- Synchronize local main using a fast-forward
  only operation or equivalent safe ref update.
- Preserve the original verified S00 ancestry.
- Avoid accidental inclusion of pending
  planning files in main.
- Establish a verified baseline for a future
  S01 feature branch.
- Verify file preservation before and after
  any future branch transition.

Evaluate whether verified tree equivalence
allows a safe transition without stashing
or recreating pending files.

Identify any conditions requiring a different
procedure or additional approval.

Do not execute the proposed procedure.

Do not create the S01 branch.

## 15. Preserve delivery planning decisions

Current S01 decisions:

S01-D01: Approved.
Minimum audited missed-call reconciliation.

S01-D02: Approved.
Verified private credential handoff.

S01-D03: Approved.
Isolated FIFO scheduling fixture.

S01-D04:
Optimization approach approved.
Final delivery allocation pending.

Current proposed allocation:

14A: 25 productive hours.
14B: 13 productive hours.
14C: 15 productive hours.

S01 total: 53 productive hours.

Remaining delivery forecast:

Optimistic: 140 hours.
Most likely: 157 hours.
Pessimistic: 193 hours.
Recommended allocation: 163 hours.

Maximum estimated December 5–31 capacity:
144.8 productive hours.

Recommended allocation shortfall:
18.2 hours.

Preserve the original approved delivery baseline.

Do not automatically deduct S00 closeout hours
because the merge has already occurred.

Record measurable effort only.

Actual remaining availability, review windows
and submission cutoff remain unconfirmed.

Do not authorize implementation.

## 16. Evidence documentation

Prompt 12B.1 stopped without updating evidence.

Record that interruption accurately.

If the exact original Prompt 12B.1 text is
available, append it verbatim with its actual
execution outcome.

If unavailable, record the limitation and
a factual execution summary.

Do not reconstruct text and label it verbatim.

Record Official Codex Prompt 12B.2 verbatim.

Update the applicable existing evidence files:

- CODEX_PROMPTS.md
- CODEX_USAGE.md
- DECISION_LOG.md
- STAGE_SUMMARY.md

Record:

- Owner confirmation of intentional merge.
- Actual merge history.
- Prompt 12B.1 stop condition.
- Exact integrated commit and tree verification.
- Historical billing-related failures.
- Successful CI attempts.
- Remote test and coverage results.
- Artifact inspection.
- Security and runtime evidence.
- Remaining limitations.
- Post-integration acceptance verdict.
- Proposed local reconciliation procedure.

Record actual Codex model and reasoning effort
only if observable.

Preserve the existing S01 readiness plan.

If a status clarification is necessary, append
a clearly identified update without replacing
historical planning findings.

Keep all changes unstaged and uncommitted.

## 17. Final repository safeguards

Verify:

- Current branch unchanged.
- Local HEAD unchanged.
- Local main unchanged.
- Remote main remains at the accepted merge SHA.
- Remote S00 feature ref unchanged.
- PR #1 remains merged and closed.
- No S01 branch created.
- Index empty.
- All five pending paths preserved.
- No unexpected files.
- No application source changes.
- No test changes.
- No migration changes.
- No dependency changes.
- No CI workflow changes.
- git diff --check passes for changed content.

Verify research PDF SHA-256:

d8d08acdc0eb4ebf271df4da3790ad0f9f947fc76a9c06f765b1cefd22c43d98

Remove only temporary files created by
this verification task.

Preserve all Docker images, containers,
volumes and unrelated user files.

## 18. Required final verdict

Return exactly one primary verdict:

S00_POST_INTEGRATION_VERIFIED_PENDING_LOCAL_SYNC

S00_POST_INTEGRATION_VERIFICATION_INCOMPLETE

S00_INTEGRATED_BASELINE_REVIEW_BLOCKED

Select the verdict based on actual evidence.

Do not claim local synchronization or
S01 implementation readiness authorization.

## 19. Required execution report

A. Executive summary and primary verdict.

B. Owner-confirmed integration history.

C. Exact repository references.

D. Merge ancestry and tree equivalence.

E. Historical CI attempts and successful reruns.

F. Remote test and coverage comparison.

G. Artifact inspection results.

H. Integrated-main CI status.

I. Security and runtime evidence.

J. Post-integration acceptance assessment.

K. Proposed Prompt 13R reconciliation procedure.

L. Pending planning file preservation.

M. Delivery forecast status.

N. Exact documentation changes.

O. Final repository state.

P. Remaining risks and limitations.

Q. Recommended next owner authorization.

Include direct GitHub links where available.

Clearly distinguish verified facts,
historical reports and unavailable evidence.

## 20. Mandatory stop condition

Do not synchronize local main.

Do not fetch into local repository references.

Do not stage.

Do not commit.

Do not push.

Do not merge.

Do not rebase.

Do not create or switch branches.

Do not stash or discard planning work.

Do not rerun GitHub Actions.

Do not modify application source.

Do not modify tests or migrations.

Do not modify dependencies or CI workflows.

Do not deploy.

Do not begin S01 implementation.

Stop after returning the verification report.
````

## Official Codex Prompt 13R · Final repository reconciliation

````text
# OFFICIAL CODEX PROMPT 13R

Project: QueueNexus
Stage: 03 — Build
Task: S00 Final Repository Reconciliation

## Objective

Close the S00 repository reconciliation checkpoint
and establish the verified baseline for S01.

The owner has requested forward progress after
reviewing the public GitHub repository.

The latest public GitHub review establishes:

- PR #5 has been merged.
- Merge commit abbreviation: e098b3c.
- The merge restores 52 changed files.
- The S00 application, tests, migrations,
  configuration and evidence are restored.
- All five listed GitHub Actions workflows
  have successful conclusions.
- No open pull requests are listed.

Treat these findings as preliminary evidence.
Independently verify the exact current state.

## 1. Repository verification

Repository:
/home/stpl/Desktop/gfgXcodex/queuenexus

Original approved S00 commit:
8dcd22ac81fca232488b026f3acc7374cca1b931

Approved S00 tree:
68ab18fa446f0bc84eb1b04863c2853234b37b47

Previous Stage 2 baseline:
36e47012f96f8db756f7e0272a409caeb63a2b25

Historical first integration:
e808589e46a25dc7f47c0818eda98fbcd74d0cd7

Previous reverted main:
35a3ef7e6ca6369c78c28e71e34465cf09f1dd9f

Latest observed restored merge:
e098b3c

Resolve its full SHA independently.

Verify:

- Current remote main.
- Current local main.
- Current local HEAD and branch.
- Original S00 feature branch.
- PR #1 through PR #5 history.
- Latest main ancestry.
- Exact restored tree identity.
- Absence of unexpected application changes.

Do not assume identical diff statistics prove
identical Git trees.

The restored main tree must exactly match the
approved S00 tree before synchronization.

If it differs, stop and report the differences.

## 2. Preserve pending work

Locate all five pending planning paths:

- S01 readiness planning document.
- evidence/03-build/CODEX_PROMPTS.md
- evidence/03-build/CODEX_USAGE.md
- evidence/03-build/DECISION_LOG.md
- evidence/03-build/STAGE_SUMMARY.md

Record their exact paths, status and SHA-256
hashes before any repository operation.

Preserve their contents.

Do not stash, reset, clean or discard files.

The index must remain empty.

Stop if unrelated or unexpected changes exist.

## 3. Complete remote CI verification

Verify the successful executions associated with:

- Original S00 feature push.
- Original S00 pull request.
- Historical PR #1 integration.
- PR #5 restoration.
- Restored main commit.

Record exact run IDs, attempts, SHAs,
job conclusions and available artifacts.

Confirm mandatory Maven verification executed.

Inspect available Surefire, Failsafe and JaCoCo
reports using existing authorized access.

If artifact or log access remains blocked:

- Record the actual HTTP or access error.
- Identify the missing evidence.
- Preserve verified workflow metadata.
- Do not fabricate remote test totals.
- Do not copy local coverage into remote results.
- Do not request or expose credentials in chat.

Preserve the previously accepted local
verification and SEC-01 evidence.

Do not rerun CI or change the workflow.

If an approved mandatory verification gate
remains unsatisfied, report it explicitly.

## 4. Safe local main synchronization

Proceed only when:

- Current remote main is the expected restored
  S00-bearing revision.
- Its tree exactly matches the approved S00 tree.
- Original S00 ancestry is preserved.
- Required CI execution is successful.
- No material security blocker exists.
- All pending planning paths are accounted for.

Fetch the verified main revision.

Verify the fetched SHA and tree again.

Confirm local main is an ancestor of the
verified restored main.

Fast-forward local main without switching
the current dirty feature-branch worktree.

Use a safe fast-forward-only operation.

Do not force-update or rewrite history.

Do not change the current feature branch HEAD.

Do not create or switch to an S01 branch.

Verify all five pending file hashes immediately
after synchronization and before documentation
updates.

If any synchronization precondition fails,
stop without attempting destructive recovery.

## 5. Evidence reconciliation

Accurately document:

- Prompt 12B.1 interrupted verification.
- Prompt 12B.2 interrupted verification.
- Owner-confirmed intentional PR #1 merge.
- Subsequent revert and restoration history.
- Actual PR #2 through PR #5 outcomes.
- Successful remote CI executions.
- Exact restored main SHA and tree.
- Local main synchronization.
- Remaining artifact-access limitations.

Do not invent reasons for manual GitHub actions.

Record exact historical prompts verbatim only
where their original text is available.

Record this Prompt 13R verbatim.

Update existing Stage 3 evidence files only.

Preserve all prior planning content.

Keep evidence changes unstaged and uncommitted.

## 6. Delivery planning

Preserve the approved S01 decisions:

D01: Audited missed-call reconciliation.
D02: Verified private credential handoff.
D03: Isolated deterministic FIFO fixture.
D04: Optimization approved; final allocation
     remains pending.

Proposed S01 allocation:

14A: 25 productive hours.
14B: 13 productive hours.
14C: 15 productive hours.

Total: 53 productive hours.

Remaining proposed allocation: 163 hours.
Previous maximum capacity: 144.8 hours.

Do not assume recovered capacity.
Do not reduce approved P0 requirements.
Do not authorize S01 implementation.

## 7. Final safeguards

Verify:

- Local main equals verified remote main.
- Main contains the exact approved S00 tree.
- Original S00 feature branch is preserved.
- Current feature branch HEAD is unchanged.
- All five pending planning paths are preserved.
- Index remains empty.
- No S01 branch exists.
- No application, test, migration, dependency
  or workflow modifications occurred.
- git diff --check passes.

Verify research PDF SHA-256:

d8d08acdc0eb4ebf271df4da3790ad0f9f947fc76a9c06f765b1cefd22c43d98

## 8. Final verdict

Return exactly one:

S00_RECONCILED_PENDING_S01_AUTHORIZATION

S00_RECONCILIATION_INCOMPLETE

S00_RECONCILIATION_BLOCKED

Report:

1. Exact repository references.
2. PR and restoration history.
3. Restored tree verification.
4. Remote CI evidence.
5. Local synchronization result.
6. Pending file preservation.
7. Documentation changes.
8. Remaining limitations.
9. Recommended S01 entry procedure.

## Mandatory stop condition

Do not commit.
Do not push.
Do not merge.
Do not force-push.
Do not reset.
Do not create or switch branches.
Do not modify application code.
Do not begin S01 implementation.

Stop after returning the execution report.
````

## Official Prompt 14A · Window booking and secure customer authority

````text
# OFFICIAL CODEX PROMPT 14A

Project: QueueNexus
Tagline: Less Waiting. Fairer Queues. Smarter Service.
Challenge: GeeksforGeeks × OpenAI Codex
Stage: 03 — Build
Slice: S01 — Booking and Service Lifecycle
Package: A — Window Booking and Secure Customer Authority
Mode: Authorized implementation, testing and documentation
Working allocation: 25 productive hours

## 1. Objective

Implement the first approved QueueNexus business
functionality on top of the verified S00 engineering
foundation.

Deliver the time-window reservation workflow,
transaction coordination, durable command handling,
capacity accounting, anonymous customer authority,
secure credential delivery, receptionist-assisted
booking, cancellation and reservation expiry.

Implement mandatory security, concurrency,
transactional integrity, audit and verification
requirements alongside the functionality.

Do not implement Package 14B or Package 14C.

This is an implementation task, not another
planning-only exercise.

## 2. Explicit owner authorization

The owner states:

"I accept the S00 reconciliation report.
I approve S01-D04 with the 53-hour S01 allocation
and the 163-hour remaining risk-bearing working
forecast. Preserve all approved P0 requirements
and mandatory verification gates. Track actual
effort and re-estimate after each package.
I authorize Official Codex Prompt 14A, including
safe creation of feature/s01-booking-service-lifecycle
from verified main
e098b3c7367500b9e9a5fed20fecf8ceb19d6f67.
Preserve all five pending planning and evidence
paths. Do not commit, push, merge or begin 14B
without separate approval."

Do not expand this authorization.

## 3. Source-of-truth review

Before implementation, inspect:

- AGENTS.md.
- README.md.
- Approved product requirements.
- Acceptance criteria.
- User stories.
- MVP scope.
- Architecture and engineering design.
- Data model and lifecycle specifications.
- Security and authorization design.
- Transaction and concurrency design.
- API and error contracts.
- Testing strategy.
- Implementation backlog.
- S01 readiness planning document.
- Stage 3 evidence and decision logs.
- Existing S00 implementation and tests.

Locate actual document paths from the repository.

Reconcile the approved D01-D06, P01-P09,
C01-C02, ED01-ED15 and S01-D01-D04 decisions
where relevant to this package.

Produce a concise implementation checklist
mapping each 14A responsibility to its actual
requirement, business rule, acceptance criterion
and test specification.

Do not invent traceability identifiers.

Use the approved repository documents as
the source of truth.

This prompt does not supersede approved
business rules or engineering decisions.

If a material contradiction or missing
owner decision prevents safe implementation,
stop the affected work and report it.

Do not request approval for routine class,
method or package naming decisions.

## 4. Verified repository baseline

Repository:

/home/stpl/Desktop/gfgXcodex/queuenexus

Expected local and remote main:

e098b3c7367500b9e9a5fed20fecf8ceb19d6f67

Expected approved S00 tree:

68ab18fa446f0bc84eb1b04863c2853234b37b47

Original S00 commit:

8dcd22ac81fca232488b026f3acc7374cca1b931

Expected current local branch:

feature/s00-engineering-foundation

Expected current local HEAD:

8dcd22ac81fca232488b026f3acc7374cca1b931

Last observed remote S00 feature SHA:

d7d3e353ce02088796e445c0b7995d0ea38603be

The local and remote S00 feature branches
intentionally differ following the previously
documented merge, revert and restoration history.

Do not synchronize or modify either S00
feature branch.

Inspect actual current repository state.

Verify:

- Local main SHA and tree.
- Remote main SHA.
- Current branch and HEAD.
- Original S00 ancestry.
- Empty Git index.
- No unexpected application changes.
- S01 branch absent locally and remotely.

Stop if unexpected repository divergence
or unrelated work is discovered.

## 5. Preserve pending planning work

Locate the five pending paths:

- Existing S01 readiness planning document.
- evidence/03-build/CODEX_PROMPTS.md
- evidence/03-build/CODEX_USAGE.md
- evidence/03-build/DECISION_LOG.md
- evidence/03-build/STAGE_SUMMARY.md

Record their exact paths and SHA-256 hashes.

Preserve all prior content and decisions.

Verify the current committed tree and
verified main tree are identical.

Create and switch to:

feature/s01-booking-service-lifecycle

Use the exact approved local main commit
as the branch starting point.

Do not create the branch from the original
S00 feature branch or its remote counterpart.

Verify immediately after switching:

- New branch name.
- Exact starting HEAD.
- Main remains unchanged.
- All five pending file hashes match.
- Index remains empty.
- No pending work was lost.

Do not stash, reset, clean, force checkout
or discard any pending files.

If the normal safe branch transition fails,
stop and report the blocker.

## 6. Delivery allocation and effort tracking

Approved S01 allocation:

14A: 25 productive hours.
14B: 13 productive hours.
14C: 15 productive hours.

Total: 53 productive hours.

Approved remaining risk-bearing forecast:
163 productive hours.

Previous capacity ceiling:
144.8 productive hours.

Previously identified allocation shortfall:
18.2 hours.

Do not treat the allocation as a guaranteed
delivery deadline.

Record measurable:

- Human active effort, when supplied.
- Codex execution duration, when observable.
- Test and build execution duration.
- Environment or external dependency delays.
- Review and approval waiting time.
- Completed and remaining work.

Do not invent elapsed effort or convert
unattended execution directly into human hours.

Re-estimate remaining S01 effort after
completing this package.

If the allocation is exceeded, report the
actual reason rather than weakening scope
or verification.

## 7. Preserve the approved technical baseline

Reuse the S00 foundation.

Retain:

- Java 21.
- Spring Boot 3.5.16.
- Maven wrapper.
- MySQL/InnoDB.
- Connector/J 26.10.0.
- Flyway-controlled schema.
- Binary UUID persistence.
- Existing datasource and transaction manager.
- Existing READ COMMITTED baseline.
- Spring Security staff authentication.
- Existing staff role and resource authorization.
- Thymeleaf and Bootstrap.
- Docker Compose.
- Real MySQL Testcontainers verification.
- Existing GitHub Actions workflow.

Inspect actual resolved versions before work.

Do not introduce Redis, Kafka, Kubernetes,
microservices, JWT authentication or a
separate frontend application.

Do not introduce unnecessary dependencies.

Any material baseline or dependency change
requires separate owner approval.

## 8. Implementation workstream A1:
   Coordination and durable commands

Implement reusable transaction coordination
for contested establishment mutations.

Follow the approved lock order:

1. Establishment coordination row.
2. Idempotency operation.
3. Session and inventory.
4. Reservation and visit chain.
5. Ticket and counter.
6. Assignment, fairness and recovery.
7. Accounting, audit and outcome writes.

Only acquire relevant locks for 14A.

Use stable ordering when locking multiple
resources within a group.

Use the approved MySQL pessimistic locking
approach.

Read authoritative time after acquiring
the establishment coordination lock.

Revalidate authorization, current resource
state, deadlines and business constraints
inside the transaction.

Implement durable idempotent command handling.

Requirements:

- Client-generated high-entropy operation key.
- Establishment scope.
- Authorized actor or anonymous context scope.
- Operation-type scope.
- Canonical business request fingerprint.
- Same key and same request returns the
  authorized original committed outcome.
- Same key and changed request conflicts.
- Authorization before replay.
- Atomic business mutation, audit and outcome.
- Rollback leaves no committed false success.
- Safe retry after a lost response.
- Durable constraints remain authoritative.
- Approved configurable retention.

Use the approved retry classification.

Where applicable, allow at most three total
fresh transaction attempts for classified
retryable failures.

Do not blindly retry validation, authorization
or permanent business conflicts.

Do not perform external network calls,
physical receipt delivery or other external
I/O inside the business transaction.

Reuse the coordination and command components
in later slices without implementing those
later business operations now.

## 9. Implementation workstream A2:
   Sessions, time windows and capacity

Implement the approved operating session
and time-window booking foundation.

Use the configured establishment timezone
for business-date interpretation.

Persist authoritative timestamps in UTC.

Preserve the approved synthetic demo topology:

- One establishment.
- General Registration.
- Blood Sample Collection.
- C1 supports both services.
- C2 supports General Registration.

Use the exact approved configuration and
fixture values from repository documents.

Implement applicable rules for:

- Seven-day booking horizon.
- Configured operating sessions.
- Time-window inventory.
- Booking cutoff.
- Reservation grace deadline.
- Admission support.
- Session and service availability.
- Booking suspension.
- Conservative reservation quota.
- Shared counter capacity.
- Restricted compatibility capacity.

Respect half-open time intervals.

The approved default time-window model includes:

- 30-minute booking windows.
- 10-minute booking cutoff before window start.
- 10-minute early-arrival interval.
- 10-minute late grace interval.

Example for a 10:00-10:30 window:

- Booking cutoff: 09:50, exclusive.
- Early arrival begins: 09:50, inclusive.
- Reservation preference begins: 10:00.
- Window ends: 10:30.
- Reservation expires: 10:40, exclusive.

Implement only the booking and expiry behavior
needed by 14A.

Arrival eligibility and dispatch behavior
belong to subsequent packages.

Validate that new booking windows have
the required configured admission support
through their full grace period.

Preserve the approved capacity model:

- 60 percent reservation planning budget.
- 30 percent walk-in planning allocation.
- 10 percent buffer.

These are planning allocations, not physical
counter partitions.

Apply aggregate and restricted compatibility
capacity checks for the approved topology.

Do not claim exact scheduling optimization,
real-world wait guarantees or validated
clinical service durations.

No dynamic capacity recommendation engine.

No sequence-based booking implementation
in this package.

## 10. Implementation workstream A3:
   Reservation lifecycle

Implement the approved time-window booking
operations:

- Read available booking windows.
- Confirm a reservation.
- Read authorized reservation status.
- Cancel an unclaimed reservation.
- Reconcile expired unclaimed reservations.

Use the approved lifecycle states.

14A primarily exercises:

CONFIRMED
CANCELLED
EXPIRED

Preserve compatibility with future:

CLAIMED
FULFILLED
WITHDRAWN

Do not implement arrival claims, fulfillment,
ticket creation or dispatch in this package.

Booking confirmation must atomically:

- Validate current authority.
- Validate service and operating session.
- Validate booking horizon and cutoff.
- Validate active booking constraints.
- Validate current capacity.
- Consume exactly one quota unit.
- Create the reservation.
- Create private customer authority.
- Create the required accounting history.
- Write required audit evidence.
- Persist the idempotent operation outcome.

Availability reads must not reserve capacity.

Concurrent confirmations must not oversell
the final available quota unit.

Cancellation must:

- Require appropriate authority.
- Apply only to valid unclaimed reservations.
- Preserve the original reservation history.
- Release unused quota at most once.
- Respect the approved booking cutoff.
- Avoid reopening closed inventory.
- Persist audit and operation outcome atomically.

Expiry must:

- Use the original authoritative deadline.
- Apply the approved exclusive cutoff.
- Be repeat-safe.
- Release unused quota according to the
  approved accounting rules.
- Never silently create a new booking.
- Never reopen expired reservations.

Use the approved deadline reconciliation
approach.

Scheduler lag must not extend customer rights
or permit invalid commands.

Do not introduce automatic rescheduling,
late recovery or replacement chains beyond
the infrastructure explicitly required
by the approved 14A readiness plan.

## 11. Implementation workstream A4:
   Anonymous customer authority

Implement durable anonymous customer authority
without mandatory customer accounts.

Use a secure server-issued browser context.

Preserve separation between:

- Internal reservation UUID.
- Nonsecret booking reference.
- Anonymous browser context.
- Private status credential.
- Private management credential.
- Idempotency operation key.

Generate private credentials using the
approved cryptographically secure approach:

- SecureRandom.
- 256 bits of entropy.
- Base64URL representation.
- SHA-256 hashes for normal durable storage.

Do not store raw credentials in ordinary
reservation or authority tables.

Status authority permits only the approved
customer status operations.

Management authority permits only approved
customer management operations.

A status credential must not authorize
cancellation, credential replacement or
staff operations.

A public booking reference must not
authorize private customer operations.

Enforce current authority on every protected
request, including idempotent replay.

Implement approved expiration, revocation
and credential replacement behavior
required by the secure delivery design.

Never resurrect revoked credentials.

Never automatically rotate credentials
merely because an original operation is
retried.

Use secure credential exchange.

Do not put secrets in:

- URL query parameters.
- Application logs.
- Audit records.
- Browser localStorage.
- Error responses.
- Tracing metadata.
- Repository files.

Preserve approved HTTPS, cookie, CSRF,
session isolation and no-store requirements.

Keep staff authentication unchanged except
for necessary integration with existing
authorization components.

## 12. Implementation workstream A5:
   Encrypted temporary credential delivery

Implement the approved temporary credential
delivery envelope.

Use:

- AES-256-GCM.
- 96-bit nonce.
- 128-bit authentication tag.
- Approved authenticated associated data.
- External encryption key configuration.
- Key version metadata.
- Approved nonce uniqueness safeguards.

Follow ED09 and the approved key lifecycle.

The encryption key must not be committed
or exposed through application logs.

Use separate secure configuration for
temporary delivery encryption.

Persist the encrypted delivery envelope
in the same transaction as:

- Reservation.
- Quota consumption.
- Credential hashes.
- Required audit.
- Idempotent operation outcome.

The approved delivery window is 15 minutes,
with an exclusive expiry boundary.

An authorized retry of the original command
may recover the original credentials only
when they remain valid, unrevoked and within
the approved delivery window.

After delivery expiry:

- Return the permitted stable nonsecret
  original outcome.
- Do not create another reservation.
- Do not consume additional quota.
- Do not silently issue new credentials.
- Use a separate authorized credential
  replacement operation where permitted.

Credential replacement must be version-safe,
audited and independent of quota consumption.

If the encryption key is unavailable,
invalid or unable to authenticate the
envelope, fail closed according to the
approved contract.

A precommit encryption failure must roll
back the entire booking operation.

Implement approved cleanup and logical
expiration behavior.

Do not rely on cleanup timing to enforce
credential expiry.

Use deterministic clocks and controlled
test keys in tests.

Never use production credentials in fixtures.

## 13. Implementation workstream A6:
   Receptionist-assisted booking

Implement the approved S01-D02 assisted
booking capability.

Use the existing staff authentication and
resource authorization foundation.

Require the appropriate receptionist or
supervisor authority.

Support a physically present customer who
does not possess a smartphone or customer
account.

Preserve separate status and management
credentials.

Use the same transactional booking,
capacity, idempotency and audit rules
as self-service booking.

Do not create an unrestricted staff
credential retrieval endpoint.

The readiness plan proposes a private
paper receipt.

Review this proposal against approved
credential handling and privacy requirements.

For the minimum receipt mechanism:

- Limit delivery to the authorized assisted
  booking operation and its permitted replay.
- Present only necessary booking information.
- Clearly distinguish status and management
  credentials.
- Avoid public display of private credentials.
- Apply no-store handling.
- Avoid secrets in URLs and application logs.
- Do not retain plaintext server-side receipts.
- Do not require a phone, email or OTP.
- Document physical private handoff limitations.

Use a minimal private printable response
or equivalent approved handoff mechanism.

Do not implement printer hardware integration.

Do not claim that the application can
guarantee physical receipt confidentiality.

If the exact receipt design requires a
material new privacy or authority decision,
report it before implementing that behavior.

Do not silently weaken the approved
phone-free customer access requirement.

## 14. Implementation workstream A7:
   Abuse controls and authorization

Implement applicable approved controls
for the new 14A operations.

Review P05 and P06 for exact applicability.

Approved anonymous booking constraints include:

- Maximum three active unclaimed confirmed
  reservations per anonymous context.
- Maximum one active reservation for the
  same service and business date.
- Seven-day booking horizon.

Apply authorized staff exceptions only
where explicitly approved.

Staff exceptions must not bypass physical
capacity or quota invariants.

Implement the applicable approved rate
limits for booking, cancellation, status
and credential recovery.

Use the approved single-instance P0
throttling approach.

Do not introduce Redis.

Use durable business constraints as the
authoritative protection against invalid
or duplicate state.

Acknowledge that anonymous browser
contexts are not unique human identities.

Apply current staff account and role
checks to assisted operations and replay.

Administrators do not receive operational
booking permissions merely because they
have administrative authority.

Do not add public staff registration.

## 15. Persistence and migration requirements

Inspect the existing V1 and V2 migrations.

Do not modify previously applied migrations.

Introduce additive Flyway migration changes
for the approved 14A schema.

Use the exact next migration version and
repository naming conventions.

Implement the necessary persistence for:

- Operating sessions.
- Time-window inventory.
- Reservation records.
- Quota accounting history.
- Establishment coordination.
- Durable command outcomes.
- Anonymous browser contexts.
- Credential hashes and lifecycle.
- Temporary encrypted delivery.
- Required audit records.

Reuse existing tables and components
where appropriate.

Do not create duplicate foundations.

Do not implement speculative S02-S06 tables
unless explicitly required by the approved
S01 schema and 14A readiness plan.

Use appropriate:

- Foreign keys.
- Unique constraints.
- Check constraints where supported.
- Indexes.
- Binary UUID representation.
- UTC timestamp handling.
- Durable quota invariants.

Preserve existing S00 configuration and
staff records during populated upgrades.

Flyway remains the sole schema authority.

Keep Hibernate schema validation enabled.

No ddl-auto update.

No H2 substitution for persistence tests.

Use the approved JPA/JDBC write ownership.

Avoid stale persistence-context reads
after direct JDBC mutations.

Verify the shared transaction boundary.

## 16. API and error contracts

Implement the minimum API and delivery
surfaces required for 14A.

Follow approved API naming, DTO and
response conventions.

Use the existing project conventions
rather than introducing a parallel API style.

Apply:

- Bean Validation.
- Explicit request DTOs.
- Safe response DTOs.
- Centralized ProblemDetail handling.
- Stable error codes.
- Safe correlation identifiers.
- Resource-level authorization.
- Consistent HTTP semantics.
- CSRF protection for browser mutations.
- No-store on sensitive delivery responses.

Use the approved distinction between:

400: Invalid request.
401: Authentication required.
403: Forbidden.
404: Missing or inaccessible private resource.
409: Business or idempotency conflict.
429: Rate limited.
500: Unexpected internal failure.
503: Temporarily unavailable.

Follow the actual approved error contract
for each operation.

Do not expose stack traces, SQL details,
credential material or internal security
diagnostics to customers.

Do not expose persistence entities directly.

Use only minimal interface functionality
necessary to exercise secure 14A delivery.

Full customer and staff interface integration
remains in Package 14C.

## 17. Mandatory audit requirements

Use the approved audit design.

Persist required audit records atomically
with business mutations.

Record relevant:

- Actor and role.
- Establishment.
- Action.
- Target.
- Authoritative timestamp.
- Operation identity.
- Correlation identifier.
- Allowlisted state changes.
- Structured reason code where required.

Do not store raw request bodies,
credentials, passwords or clinical data.

If a mandatory audit write fails,
roll back the associated mutation.

Do not use an independent REQUIRES_NEW
transaction for required business audit.

Preserve append-only application semantics.

Do not claim tamperproof or regulatory
compliance guarantees.

## 18. Mandatory verification

Map tests to actual approved requirements
and acceptance criteria.

Use the existing JUnit, Mockito,
AssertJ, Spring Boot Test, MockMvc,
Spring Security Test and real MySQL
Testcontainers foundation.

Share test infrastructure where useful.

Do not replace real concurrency tests
with mocks.

Use separate transactions and connections
for contested MySQL operations.

Avoid timing-sensitive sleeps when
deterministic synchronization is possible.

At minimum, verify applicable scenarios:

### Foundation and migrations

- Clean database migration.
- Populated V1/V2 upgrade.
- Existing staff/configuration preservation.
- Hibernate schema validation.
- Repeat-safe application startup.
- Binary UUID persistence.
- Shared JPA/JDBC rollback.

### Booking and capacity

- Valid time-window confirmation.
- Invalid service or session.
- Booking horizon boundaries.
- Exact booking cutoff boundary.
- Grace-support validation.
- Shared capacity validation.
- Restricted compatibility capacity.
- Concurrent booking of final quota unit.
- No overselling.
- Availability reads do not consume quota.

### Durable command handling

- Same-key same-request replay.
- Same-key changed-request conflict.
- Concurrent identical commands.
- Lost-response recovery.
- Authorization before replay.
- Cross-context operation isolation.
- Complete rollback on failed mutation.
- Required audit failure rollback.
- Retryable transaction failure handling.

### Cancellation and expiry

- Valid authorized cancellation.
- Unauthorized cancellation rejection.
- Once-only quota release.
- Cancellation versus expiry race.
- Repeated cancellation or expiry.
- No reopening closed inventory.
- Exact exclusive expiry boundary.
- Scheduler delay does not extend validity.

### Customer authority

- Secure anonymous context establishment.
- Valid status credential.
- Valid management credential.
- Status credential cannot cancel.
- Public booking reference cannot authorize.
- Cross-customer resource access rejection.
- Revoked credential rejection.
- Expired credential rejection.
- CSRF enforcement.
- Applicable booking limits and throttling.

### Encrypted delivery

- Correct authenticated encryption.
- Original authorized replay within window.
- Exclusive 15-minute expiry boundary.
- Tampered envelope rejection.
- Invalid associated data rejection.
- Unavailable or incorrect key handling.
- Precommit encryption failure rollback.
- No automatic credential resurrection.
- Version-safe authorized replacement.
- Replacement does not consume quota.
- No plaintext secrets in durable storage
  outside the approved encrypted envelope.
- No secrets in captured logs or audit.

### Assisted booking

- Authorized receptionist-assisted booking.
- Authorized supervisor-assisted booking.
- Unauthorized role rejection.
- Disabled or revoked staff rejection.
- Same quota rules as self-service.
- Private handoff behavior.
- Current-authority replay.
- Phone-free operation.
- No unrestricted credential retrieval.

### Regression and durability

- Existing S00 tests remain passing.
- Durable booking survives restart.
- Quota accounting survives restart.
- Operation outcome survives restart.
- Valid encrypted delivery survives restart
  with the approved key configuration.
- Database failure does not report success.

These scenarios are minimum coverage areas,
not an invented final test count.

Where an approved scenario belongs to a
later package, document its exact deferral
and traceability.

Do not mark an unimplemented requirement
as passed.

Do not weaken assertions to obtain green tests.

## 19. Build and runtime verification

Inspect the current Java and Docker environment.

Previously verified environment used Java 21
and Docker Desktop with real MySQL Testcontainers.

Use the actual current environment.

Do not assume historical socket settings
remain valid.

Run focused tests during implementation.

Run the mandatory full regression:

TZ=UTC ./mvnw -B -ntp clean verify

Use the verified Java 21 runtime.

Record:

- Java version.
- Maven wrapper/runtime version.
- Docker environment.
- MySQL image and server identity.
- Resolved Connector/J version.
- Unit test totals.
- Integration test totals.
- Failures.
- Errors.
- Skipped tests.
- JaCoCo line coverage.
- JaCoCo branch coverage.
- Build conclusion.

Inspect actual Surefire, Failsafe and
JaCoCo reports.

Do not reuse historical test counts
as current verification results.

Recheck applicable runtime and packaging
behavior for the new implementation.

Perform required local restart and
database durability verification.

Preserve existing Docker images, volumes
and unrelated containers.

Use isolated verification resources.

Do not delete existing user data.

Do not deploy publicly.

## 20. Security review

Preserve accepted SEC-01 remediation.

Verify Connector/J 26.10.0 remains resolved.

Inspect new code for:

- Broken access control.
- Credential exposure.
- Insecure direct object references.
- Incorrect authorization on replay.
- SQL injection.
- CSRF regressions.
- Cryptographic misuse.
- Nonce reuse.
- Sensitive logging.
- Race conditions.
- Transaction boundary violations.
- Unbounded sensitive data retention.
- Unsafe default configuration.

Review any newly introduced dependencies
or runtime changes.

Do not claim comprehensive security
certification from a focused review.

If a new material security blocker
requires a baseline change, stop and
request separate approval.

## 21. Explicitly excluded scope

Do not implement Package 14B:

- Physical arrival claims.
- Walk-in ticket admission.
- Queue sequence allocation for live tickets.
- FIFO dispatch.
- Call Next.
- START.
- COMPLETE.
- MISS reconciliation.
- Counter assignment lifecycle.

Do not implement Package 14C:

- Complete integrated customer/staff UI.
- Full S01 end-to-end service lifecycle.
- Final S01 acceptance review.

Do not implement S02-S06 features:

- Advanced priority and fairness.
- Sequence-based scheduling.
- Late-arrival recovery.
- Missed-turn recovery.
- Replacement-chain workflows beyond
  explicitly approved 14A prerequisites.
- Coordinated multi-counter dispatch.
- Operational disruption reconciliation.
- Policy simulation.
- Public deployment.

Do not add P1 or P2 features.

Do not introduce clinical triage,
patient medical records or payment data.

## 22. Documentation and Codex evidence

Record Official Codex Prompt 14A verbatim.

Update the existing Stage 3 evidence:

- CODEX_PROMPTS.md
- CODEX_USAGE.md
- DECISION_LOG.md
- STAGE_SUMMARY.md

Record:

- Owner authorization.
- S01-D04 approval.
- Exact branch starting revision.
- Pending file preservation.
- Actual implementation scope.
- Requirements traceability.
- Engineering decisions.
- Tests executed.
- Actual verification results.
- Security findings.
- Failures and corrective work.
- Remaining limitations.
- Measurable effort.
- Updated remaining estimates.

Record actual Codex model, reasoning effort
and capabilities only where observable.

Do not invent tool usage or model details.

Update applicable existing technical
documentation for implemented functionality.

Preserve the S01 readiness plan and
its historical estimates.

Append clearly identified progress updates
rather than rewriting historical findings.

Document how to run the new functionality
locally without committing real secrets.

Keep all changes unstaged and uncommitted.

## 23. Package completion criteria

14A is complete only when:

- S01 branch was created from exact
  verified main.
- Pending planning work was preserved.
- Approved 14A functionality is implemented.
- Applicable schema and migration tests pass.
- Booking quota invariants are enforced.
- Durable idempotency is verified.
- Customer authority separation is verified.
- Temporary encrypted delivery is verified.
- Assisted booking is verified.
- Mandatory audit rollback is verified.
- Applicable concurrency tests pass.
- Full regression passes.
- Required runtime checks pass.
- No unresolved material security blocker.
- Requirements and test traceability exist.
- Evidence documentation is accurate.
- Remaining scope is explicitly identified.

Do not claim the entire S01 slice is complete.

Do not claim release readiness.

## 24. Post-package re-estimation

Compare actual implementation progress
with the 25-hour working allocation.

Report measurable effort and uncertainty.

Re-estimate:

- Remaining 14A work, if any.
- 14B optimistic/likely/pessimistic effort.
- 14C optimistic/likely/pessimistic effort.
- Remaining S01 allocation.
- Impact on the overall delivery forecast.

Identify actual reusable components
created by 14A.

Do not double-count previous savings.

Do not reduce mandatory scope.

Do not automatically change the approved
163-hour working forecast.

Recommend changes for owner review.

## 25. Final repository safeguards

Verify:

- Current branch is
  feature/s01-booking-service-lifecycle.
- HEAD remains at the approved starting
  commit because no commit is authorized.
- Local main remains unchanged.
- Remote main remains unchanged.
- Original S00 local branch remains unchanged.
- All five pending planning paths are preserved.
- Index remains empty.
- No unauthorized files or dependencies.
- No secrets or generated build outputs
  are staged or intended for publication.
- git diff --check passes.

Verify the research PDF SHA-256:

d8d08acdc0eb4ebf271df4da3790ad0f9f947fc76a9c06f765b1cefd22c43d98

Do not remove unrelated files.

## 26. Required final verdict

Return exactly one primary verdict:

S01_14A_IMPLEMENTED_AND_VERIFIED

S01_14A_IMPLEMENTATION_INCOMPLETE

S01_14A_VERIFICATION_BLOCKED

S01_14A_REQUIRES_OWNER_DECISION

Select the verdict from actual results.

## 27. Required execution report

A. Executive summary and primary verdict.

B. Branch creation and baseline verification.

C. Requirements and acceptance traceability.

D. Implemented workstreams A1-A7.

E. Schema and migration changes.

F. API and authorization contracts.

G. Transaction and idempotency behavior.

H. Capacity and quota accounting.

I. Credential and assisted delivery design.

J. Unit and integration verification.

K. Concurrency and rollback verification.

L. Runtime and restart verification.

M. Security review and findings.

N. Exact changed-file summary.

O. Documentation and Codex evidence.

P. Actual effort and updated estimates.

Q. Final repository state.

R. Remaining limitations and deferred scope.

S. Recommended next owner authorization.

Include exact commands, test counts,
coverage counters and artifact identities
where available.

Clearly distinguish implemented,
verified, deferred and blocked work.

## 28. Mandatory stop condition

Do not stage.
Do not commit.
Do not push.
Do not merge.
Do not rebase.
Do not force-push.
Do not modify main.
Do not deploy.
Do not begin Package 14B.
Do not begin Package 14C.
Do not implement S02-S06.

Stop after completing the authorized
implementation, verification, documentation
and execution report.
````

## Official Prompt 14A.1 · Final Verification and Authorization Review

````text
# OFFICIAL CODEX PROMPT 14A.1

Project: QueueNexus
Stage: 03 — Build
Slice: S01
Package: A — Final Verification and Authorization Review

Previous verdict:
S01_14A_VERIFICATION_BLOCKED

## 1. Objective

Resume the interrupted Package 14A verification.

Docker Desktop has been restored by the owner.

Complete all outstanding mandatory verification
against the final implementation candidate.

Review the reported supervisor-assisted booking
authorization discrepancy.

Correct confirmed defects within the already
approved 14A scope.

Do not expand the implementation scope.

Do not begin Package 14B or 14C.

## 2. Owner-provided Docker recovery evidence

The following commands completed successfully:

docker --context desktop-linux ps -a

docker --context desktop-linux volume ls

docker --context desktop-linux run --rm hello-world

The hello-world container executed successfully.

The following task-owned containers remain:

0a077f203b32
queuenexus-14a-yosgo7yw-app-1
Exited (255)

a786ce9fdbec
queuenexus-14a-yosgo7yw-mysql-1
Exited (255)

Unrelated containers:

38c637419d2d
expense_tracker_redis

b49be0e89cae
expense_tracker_mysql

Both unrelated containers must be preserved.

All existing Docker volumes must be preserved.

Do not claim the underlying Docker Desktop
failure has been permanently resolved.

## 3. Repository safeguards

Repository:

/home/stpl/Desktop/gfgXcodex/queuenexus

Expected branch:

feature/s01-booking-service-lifecycle

Expected HEAD and local/remote main:

e098b3c7367500b9e9a5fed20fecf8ceb19d6f67

Approved S00 tree:

68ab18fa446f0bc84eb1b04863c2853234b37b47

Original local S00 feature commit:

8dcd22ac81fca232488b026f3acc7374cca1b931

Last verified remote S00 feature commit:

d7d3e353ce02088796e445c0b7995d0ea38603be

Verify actual repository state.

Account for all 26 previously reported
pending paths.

Record their exact paths, status and hashes
before beginning corrective work.

Preserve existing implementation, planning
documents and historical evidence.

The Git index must remain empty.

Stop if unexpected repository changes
or unrelated modifications are discovered.

Do not switch branches.

## 4. Verify Docker recovery independently

Inspect:

- Current Docker context.
- DOCKER_HOST configuration.
- Docker client and server versions.
- Docker Desktop socket connectivity.
- Docker API /_ping and /version.
- Existing containers.
- Existing images.
- Existing volumes.
- Existing networks.
- Available disk and memory resources.

Use bounded timeouts for Docker operations.

Confirm Testcontainers can communicate
with the intended Docker engine.

Previously used environment:

DOCKER_HOST="unix://${HOME}/.docker/desktop/docker.sock"

TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE=/var/run/docker.sock

Verify these settings remain appropriate
before using them.

Do not disable Ryuk merely to bypass
an unhealthy Docker environment.

If Docker returns HTTP 500 again,
stop and report the environment blocker.

Do not repeatedly restart Docker Desktop.

Do not modify unrelated system configuration.

## 5. Controlled cleanup

Inspect the exact task-owned containers:

queuenexus-14a-yosgo7yw-app-1

queuenexus-14a-yosgo7yw-mysql-1

Verify their Compose project ownership
using container labels.

Remove only these stopped task-owned
containers after confirming ownership.

Inspect the associated task-owned network.

Remove it only if ownership is verified
and no unrelated containers use it.

Preserve every existing volume.

Preserve existing images.

Do not remove Expense Tracker resources.

Do not execute:

docker system prune
docker volume prune
docker image prune
docker container prune
docker network prune
docker compose down -v

Do not factory-reset Docker Desktop.

Record exact cleanup actions and results.

## 6. Mandatory authorization review

The previous 14A report stated:

"A supervisor can use it with a separately
assigned receptionist role."

Review this behavior against:

- Approved P06 authorization design.
- Approved S01-D02 decision.
- Existing staff authorization matrix.
- Relevant requirements and acceptance criteria.
- Actual 14A implementation and tests.

The approved design permits receptionists
and supervisors to perform assisted booking.

Determine whether the implementation
incorrectly requires supervisors to hold
an additional receptionist role.

Inspect the actual source and repository
documents before reaching a conclusion.

If confirmed as a defect, correct it
within the approved 14A scope.

Do not broaden unrelated staff permissions.

Verify the following independently:

- Receptionist-only account: allowed.
- Supervisor-only account: allowed,
  if required by approved P06.
- Counter-operator-only account: denied.
- Administrator-only account: denied.
- Disabled staff account: denied.
- Revoked operational authority: denied.
- Authorized multi-role account:
  permitted according to approved rules.
- Unauthorized idempotent replay: denied.
- Appropriate establishment/resource
  restrictions remain enforced.

Apply authorization consistently to
initial booking and authorized replay.

Preserve private credential handoff,
audit, capacity and transaction invariants.

Add or strengthen regression tests.

If the approved documents materially
contradict one another, stop and report
the required owner decision.

Do not silently change the authorization model.

## 7. Final candidate review

Review all 14A implementation workstreams
against the existing traceability checklist.

A1: Coordination and durable commands.
A2: Sessions, time windows and capacity.
A3: Reservation lifecycle.
A4: Anonymous customer authority.
A5: Encrypted temporary credential delivery.
A6: Receptionist-assisted booking.
A7: Abuse controls and authorization.

Review the final opaque booking reference
change specifically.

Verify:

- Booking reference is nonsecret.
- Booking reference is distinct from
  numeric sequence and internal UUID.
- Booking reference alone does not
  authorize private operations.
- Reference generation and uniqueness
  follow approved design.
- Existing idempotency behavior remains valid.
- No private credential leakage.

Resolve confirmed defects within the
approved Package 14A scope.

Do not perform unrelated refactoring.

Do not introduce dependencies or change
the approved technical baseline without
separate owner authorization.

## 8. Mandatory final Maven verification

Use the verified Java 21 runtime.

Previously observed:

Java: 21.0.12.1
Maven: 3.9.14
Maven Wrapper: 3.3.4

Inspect actual current versions.

Identify the three external database
overrides from the existing verification
configuration and unset them for the run.

Do not invent environment variable names.

Execute:

TZ=UTC ./mvnw -B -ntp clean verify

Run Maven verification independently
before starting Compose builds.

Do not run Docker-intensive verification
workloads concurrently.

Inspect actual Surefire and Failsafe reports.

Record:

- Unit test count.
- Integration test count.
- Total test count.
- Failures.
- Errors.
- Skipped tests.
- Test duration.
- Maven execution duration.
- Build conclusion.

Previous successful candidate:

4 unit tests.
26 real MySQL integration tests.
30 total tests.
Zero failures, errors or skips.

These are historical results only.

Do not assume the final test count
must remain 30 after corrective work.

Verify all applicable S00 regression tests
and 14A mandatory tests execute successfully.

Do not count Docker initialization failures
as executed business assertions.

Do not skip mandatory integration tests.

## 9. Coverage verification

Inspect the final candidate JaCoCo reports.

Record exact:

- Covered lines.
- Missed lines.
- Total lines.
- Line coverage percentage.
- Covered branches.
- Missed branches.
- Total branches.
- Branch coverage percentage.

Report module-level coverage where available.

Earlier 29-test candidate coverage:

85.12 percent line coverage.
69.77 percent branch coverage.

Do not reuse those values as final coverage.

Coverage does not replace mandatory
business, security or concurrency tests.

## 10. Migration and database verification

Verify final candidate tests cover:

- Clean Flyway V1-V3 migration.
- Populated V1/V2 upgrade to V3.
- Existing staff/configuration preservation.
- Hibernate schema validation.
- Binary UUID persistence.
- Shared JPA/JDBC transaction rollback.
- Real MySQL contention.
- Last available quota-unit contention.
- Concurrent duplicate command replay.
- Authoritative lock-time cutoff.
- Cancellation and expiry consistency.
- Required audit failure rollback.
- Credential delivery failure rollback.
- Credential replacement and revocation.

Confirm V1 and V2 remain unchanged.

Verify actual MySQL runtime identity.

Previously verified:

SQL version: 8.4.13
Patched RPM version: 8.4.13.1

Do not infer patched package identity
from SQL version alone.

Record the actual image ID, digest
and relevant package provenance.

## 11. Final application artifact verification

Inspect the final Maven application JAR.

Previous final candidate SHA-256:

ff7957eb666fc6d8bf3d12979ab82c0e9247c4b1d98fba138dcf90b8873805a5

Treat this as historical artifact identity.

Record the newly verified JAR checksum.

A rebuild or corrective change may produce
a different checksum.

Verify the packaged application contains
exactly one MySQL JDBC driver:

Connector/J 26.10.0

Confirm the resolved dependency tree.

Preserve SEC-01 remediation.

Do not downgrade the JDBC driver.

## 12. Sequential Compose verification

Only begin after Maven verification succeeds.

Use an isolated task-owned Compose project.

Use fresh temporary verification credentials
and approved encryption key configuration.

Do not commit or log secrets.

Preserve existing images and volumes.

Build the final candidate Compose image.

Apply bounded timeouts.

Record:

- Compose project name.
- Application image ID.
- Image size.
- MySQL image identity.
- Application runtime user.
- Build duration.
- Container health.

Verify the application JAR inside the
final image using an in-container checksum.

Inspect the actual Dockerfile and JAR path.

Avoid the previously stalled docker cp path.

Compare the in-image JAR with the exact
artifact used as the image build input.

If the Dockerfile rebuilds the JAR,
document the artifact relationship and
verify the resulting packaged application.

Do not claim checksum equivalence unless
it was actually established.

Do not run unnecessary concurrent builds.

## 13. Mandatory runtime smoke verification

Against the final candidate, verify:

### Application health

- Application starts successfully.
- Flyway migration completes.
- Readiness returns 200/UP.
- Liveness returns 200/UP.
- Existing staff login succeeds.

### Booking and customer authority

- Anonymous browser context establishment.
- Valid time-window booking.
- Booking response follows approved contract.
- Same-key authorized booking replay.
- No duplicate reservation.
- No additional quota consumption.
- Private status credential works.
- Status credential cannot manage booking.
- Management credential authorization works.
- Public reference cannot authorize access.
- Approved cancellation behavior.

### Assisted booking

- Receptionist-assisted booking.
- Supervisor-assisted booking according
  to the verified authorization matrix.
- Private printable handoff.
- No phone or account requirement.
- Unauthorized staff access rejected.
- Sensitive responses use no-store.
- No credentials in logs or audit records.

### Restart durability

Restart the application while preserving
the isolated verification database.

Verify:

- Reservation remains available.
- Quota accounting remains correct.
- Durable operation outcome remains valid.
- Original authorized credential delivery
  remains recoverable within its valid window.
- Revoked or expired credentials do not
  become valid after restart.

Use the same approved encryption key
configuration during restart verification.

Do not extend credential deadlines
merely to obtain a passing test.

### Database outage and recovery

Stop only the isolated verification database.

Verify:

- Readiness returns 503/DOWN.
- Liveness remains 200/UP.
- A new booking cannot report false success.
- Failure response follows approved contract.
- No unintended partial business mutation.

Restore the same verification database.

Verify:

- Readiness returns 200/UP.
- Liveness returns 200/UP.
- Previously committed booking is preserved.
- Quota and operation outcomes are preserved.
- Authorized access recovers correctly.

Do not simulate outages against unrelated
databases or containers.

## 14. Security and final acceptance review

Review the final candidate for:

- Incorrect role authorization.
- Cross-customer resource access.
- Unauthorized operation replay.
- Credential leakage.
- Plaintext secret persistence.
- Cryptographic misuse.
- Nonce reuse.
- Invalid credential expiry behavior.
- CSRF regressions.
- Transaction atomicity violations.
- Quota overselling.
- Audit rollback failures.
- Unsafe error responses.

Verify all applicable mandatory 14A
acceptance gates from Prompt 14A.

Record actual test and inspection evidence.

Do not claim comprehensive security
certification.

Preserve previously documented residual
security and deployment limitations.

If a material unresolved defect exists,
do not accept Package 14A.

## 15. Documentation and evidence

Record Official Codex Prompt 14A.1 verbatim.

Update existing Stage 3 evidence:

CODEX_PROMPTS.md
CODEX_USAGE.md
DECISION_LOG.md
STAGE_SUMMARY.md

Update the existing readiness/progress
documentation where applicable.

Record:

- Original Docker failure.
- Owner-provided recovery evidence.
- Independent Docker recovery verification.
- Controlled cleanup actions.
- Authorization review findings.
- Corrective changes, if any.
- Final test results.
- Final coverage counters.
- Final artifact identities.
- Runtime smoke results.
- Restart and outage verification.
- Remaining limitations.
- Updated effort estimates.

Preserve historical failed runs and
previously successful candidate results.

Do not overwrite historical evidence
with final candidate results.

Record actual Codex capabilities and
model information only where observable.

Do not invent execution duration
or human active effort.

## 16. Effort and delivery re-estimation

Previous remaining estimates:

14A verification:
0.5 / 1 / 2 productive hours.

14B:
7 / 11 / 18 productive hours.

14C:
10 / 13 / 25 productive hours.

Approved S01 allocation:
53 productive hours.

Approved remaining working forecast:
163 productive hours.

Record measured verification durations.

Distinguish human effort from unattended
Codex, Docker and Maven execution.

Re-estimate remaining work after final
14A verification.

Do not assume unmeasured effort is zero.

Do not automatically revise the approved
working allocation.

## 17. Final repository safeguards

Verify:

- Current S01 branch unchanged.
- HEAD remains at the approved starting SHA.
- Local and remote main unchanged.
- Original S00 feature refs preserved.
- Existing planning content preserved.
- All changes remain unstaged.
- Git index empty.
- git diff --check passes.
- No unauthorized dependency changes.
- No committed or staged secrets.
- No unrelated files modified.

Verify research PDF SHA-256:

d8d08acdc0eb4ebf271df4da3790ad0f9f947fc76a9c06f765b1cefd22c43d98

Remove temporary verification credentials.

Clean up only task-owned verification
containers and networks where safe.

Preserve all existing volumes and images.

Report any cleanup that could not complete.

## 18. Required final verdict

Return exactly one:

S01_14A_IMPLEMENTED_AND_VERIFIED

S01_14A_IMPLEMENTATION_INCOMPLETE

S01_14A_VERIFICATION_BLOCKED

S01_14A_REQUIRES_OWNER_DECISION

Base the verdict on actual final
candidate verification.

## 19. Required execution report

A. Executive summary and verdict.

B. Docker recovery and environment.

C. Controlled cleanup results.

D. Supervisor authorization review.

E. Corrective implementation changes.

F. Final Maven verification.

G. Exact test and coverage counters.

H. Migration and concurrency verification.

I. JAR and Docker image identity.

J. Runtime smoke verification.

K. Restart and outage verification.

L. Security findings.

M. Requirements and acceptance traceability.

N. Changed-file summary.

O. Documentation and evidence.

P. Actual effort and revised estimates.

Q. Final repository state.

R. Remaining limitations.

S. Recommended next owner authorization.

## 20. Mandatory stop condition

Do not stage.
Do not commit.
Do not push.
Do not merge.
Do not rebase.
Do not switch branches.
Do not modify main.
Do not deploy.
Do not begin Package 14B.
Do not begin Package 14C.

Stop after returning the execution report.
````

## Official Prompt 14B · Assisted arrival, walk-ins and FIFO service lifecycle

````text
# OFFICIAL CODEX PROMPT 14B

Project: QueueNexus
Tagline: Less Waiting. Fairer Queues. Smarter Service.
Challenge: GeeksforGeeks × OpenAI Codex
Stage: 03 — Build
Slice: S01 — Booking and Service Lifecycle
Package: B — Assisted Arrival, Walk-ins and FIFO Service Lifecycle
Mode: Authorized implementation, testing and documentation
Working allocation: 13 productive hours

## 1. Objective

Extend the verified Package 14A implementation
with the first complete operational service lifecycle.

Implement verified physical arrival, reservation
claiming, walk-in admission, durable ticket identity,
deterministic FIFO selection, counter assignment,
Call Next, START, COMPLETE and missed-call
reconciliation.

Reuse the existing transaction coordination,
durable idempotency, customer authority,
authorization and audit infrastructure.

Implement mandatory verification alongside
the business functionality.

Do not implement Package 14C or S02-S06.

This is an implementation task, not another
planning-only exercise.

## 2. Explicit owner authorization

The owner states:

"I accept the final Package 14A verification
report and its documented authorization behavior.
I authorize Official Codex Prompt 14B —
Assisted Arrival, Walk-ins and FIFO Service
Lifecycle, with the approved 13-hour working
allocation.

Continue on feature/s01-booking-service-lifecycle.
Preserve the verified 14A implementation and
all historical evidence.

Implement the approved 14B scope, including
S01-D01 and S01-D03, with mandatory security,
concurrency, idempotency, audit and regression
verification.

Track actual effort and re-estimate remaining work.

Do not commit, push, merge, begin 14C or
implement S02-S06 without separate approval."

Do not expand this authorization.

## 3. Source-of-truth inspection

Before implementation, inspect:

- AGENTS.md.
- README.md.
- Approved product requirements.
- Acceptance criteria.
- User stories.
- MVP scope.
- Architecture and engineering design.
- Data model.
- Reservation, ticket and assignment lifecycles.
- API contracts.
- Authorization matrix.
- Transaction and concurrency design.
- Scheduling policy design.
- Testing strategy.
- Implementation backlog.
- S01 readiness planning document.
- Existing 14A implementation.
- Prompt 14A and 14A.1 execution evidence.

Locate the actual repository document paths.

Reconcile applicable approved decisions:

D01-D06.
P01-P09.
C01-C02.
ED01-ED15.
S01-D01-D04.

Create a concise B1-B8 implementation
checklist using actual requirement, business
rule, acceptance criterion and test identifiers.

Do not invent traceability identifiers.

The approved repository documents remain
the source of truth.

This prompt does not override finalized
business rules or authorization contracts.

If material contradictions are discovered,
stop the affected work and report them.

Do not request approval for routine
implementation naming or organization.

## 4. Verified repository baseline

Repository:

/home/stpl/Desktop/gfgXcodex/queuenexus

Expected current branch:

feature/s01-booking-service-lifecycle

Expected HEAD, local main and remote main:

e098b3c7367500b9e9a5fed20fecf8ceb19d6f67

Approved committed S00 tree:

68ab18fa446f0bc84eb1b04863c2853234b37b47

Original local S00 feature commit:

8dcd22ac81fca232488b026f3acc7374cca1b931

Last verified remote S00 feature commit:

d7d3e353ce02088796e445c0b7995d0ea38603be

The verified 14A implementation exists
as uncommitted working-tree changes.

Do not assume HEAD contains 14A.

Inspect actual repository state.

Verify:

- Current branch and HEAD.
- Local main.
- Remote main.
- Original S00 feature references.
- Empty Git index.
- Existing pending implementation paths.
- Existing planning and evidence paths.
- No unexpected unrelated changes.

Account for all pending paths from the
14A and 14A.1 execution reports.

Record exact paths, status and SHA-256
hashes before making changes.

Preserve all verified 14A behavior.

Where a 14A component must be extended
for 14B, document the reason and regression
verification.

Do not overwrite historical evidence.

Do not create or switch branches.

Do not stash, reset, clean or discard
existing working-tree changes.

## 5. Accepted 14A verification baseline

The accepted final 14A candidate reported:

4 unit tests.
26 real MySQL integration tests.
30 total tests.
0 failures.
0 errors.
0 skipped.

JaCoCo:

804 covered lines.
138 missed lines.
942 total lines.
85.35 percent line coverage.

252 covered branches.
106 missed branches.
358 total branches.
70.39 percent branch coverage.

Final Maven verification duration:

51.682 seconds.

Final Compose build duration:

61.53 seconds.

Verified application JAR SHA-256:

ff7957eb666fc6d8bf3d12979ab82c0e9247c4b1d98fba138dcf90b8873805a5

Verified application image:

sha256:b1d70051f3f2261e96673d6e7604f116045654d1daa3bf7ad3197c08baf16509

Image size:

354092033 bytes.

Runtime UID:GID:

10001:10001

Connector/J:

26.10.0

MySQL SQL version:

8.4.13

Verified patched server/client RPM:

8.4.13.1

These are historical baseline results.

Do not report them as new 14B results.

## 6. Delivery allocation and effort tracking

Approved S01 allocation:

14A: 25 productive hours.
14B: 13 productive hours.
14C: 15 productive hours.

Total: 53 productive hours.

Approved overall risk-bearing forecast:

163 productive hours.

Previous maximum capacity:

144.8 productive hours.

Previously identified allocation shortfall:

18.2 productive hours.

Current remaining effort estimates:

14B:
Optimistic: 7 hours.
Likely: 11 hours.
Pessimistic: 18 hours.

14C:
Optimistic: 10 hours.
Likely: 13 hours.
Pessimistic: 25 hours.

Record measurable:

- Human active effort, when supplied.
- Codex execution duration, when observable.
- Build and test execution duration.
- Environment recovery delays.
- Review and approval waiting time.
- Completed and remaining work.

Do not invent human active effort.

Do not equate unattended Codex execution
with human productive hours.

Do not reduce mandatory scope or tests
to meet the working allocation.

Re-estimate remaining S01 work after 14B.

## 7. Preserve the technical baseline

Retain:

- Java 21.
- Spring Boot 3.5.16.
- Maven wrapper.
- MySQL/InnoDB.
- Connector/J 26.10.0.
- Flyway.
- Binary UUID persistence.
- Existing datasource and transaction manager.
- READ COMMITTED transaction baseline.
- Existing Spring Security foundation.
- Existing anonymous customer authority.
- Existing Thymeleaf and Bootstrap foundation.
- Docker Compose.
- Real MySQL Testcontainers.
- Existing GitHub Actions workflow.

Reuse the 14A coordination lock,
durable command handling, audit,
credential and error components.

Do not introduce Redis, Kafka,
Kubernetes, microservices, JWT
or a separate frontend application.

Do not introduce unnecessary dependencies.

Material technical baseline changes
require separate owner approval.

## 8. Workstream B1:
   Verified physical arrival

Implement staff-verified physical arrival
for an existing time-window reservation.

Use the approved arrival and claim rules.

Validate:

- Current staff authorization.
- Establishment and resource scope.
- Reservation existence.
- Reservation lifecycle state.
- Booked service.
- Business date.
- Operating session.
- Authoritative arrival time.
- Original reservation deadline.
- Existing claim and ticket constraints.

Physical arrival is verified by authorized
staff, not inferred from online booking,
GPS or customer status-page access.

Do not claim identity verification
beyond the approved operational procedure.

For the approved example:

Window: 10:00-10:30.
Early-arrival boundary: 09:50 inclusive.
Preference activation: 10:00.
Reservation expiry: 10:40 exclusive.

Apply the approved normal arrival
admission boundaries.

Implement normal valid early-window
and on-time check-in where required
by the S01 readiness plan.

Do not implement opportunistic very-early
assignment, early voluntary conversion
or late-arrival recovery.

Those belong to S03.

The isolated S01 FIFO fixture must not
silently activate advanced reservation
preference behavior.

Preserve the original reservation terms
and timestamps required by later slices.

Normal claim must atomically:

- Validate current authority.
- Acquire the establishment coordination lock.
- Re-read reservation and session state.
- Read authoritative time.
- Validate the original admission deadline.
- Transition CONFIRMED to CLAIMED.
- Create exactly one valid live ticket.
- Allocate required ticket identities.
- Establish initial eligibility ordering.
- Persist required audit evidence.
- Persist the durable command outcome.

Normal claim must not consume another
reservation quota unit.

Normal claim must not release previously
consumed reservation quota.

The reservation becomes FULFILLED only
after successful service completion.

Do not mark a reservation fulfilled
merely because the customer checked in.

Concurrent claims must not create
multiple valid live tickets.

A cancellation or expiry that wins the
transaction race must prevent invalid claim.

A valid claim that wins the race must
prevent unclaimed cancellation or expiry.

Enforce authoritative deadlines independently
of scheduler execution timing.

Preserve original booking and customer
authority relationships.

Do not implement supervisor remedial
claim correction unless explicitly assigned
to this package by approved documents.

## 9. Workstream B2:
   Walk-in admission

Implement authorized staff-assisted
walk-in admission.

A customer must not require:

- A reservation.
- A smartphone.
- A customer account.
- An email address.
- An OTP.
- A payment.
- Clinical information.

Validate:

- Current staff authority.
- Establishment scope.
- Service availability.
- Business date.
- Operating session.
- Applicable admission cutoff.
- Relevant operational constraints.

Use the approved walk-in admission rules.

Walk-in admission must not consume
reservation quota.

The approved reservation/walk-in/buffer
planning percentages must not become
hard physical counter partitions.

Create a durable WAITING ticket.

Allocate a daily display token and
stable queue-ordering identity.

Persist required audit and idempotent
outcome atomically.

Reuse the approved private customer
authority and delivery infrastructure
where required for walk-in status access.

Do not create a parallel credential system.

Support the approved phone-free handoff.

Do not expose private credentials through
public ticket numbers or display tokens.

Do not implement full customer-facing
and staff-facing UI integration.

That remains Package 14C.

## 10. Workstream B3:
   Ticket identity and sequencing

Implement the approved ticket identity model.

Keep distinct:

- Internal ticket UUID.
- Public display token.
- Booking reference, where applicable.
- Stable queue sequence.
- Eligibility episode identity.
- Assignment UUID.
- Private customer authority.
- Idempotency operation identity.

Use the approved business-date interpretation
in the establishment timezone.

Persist authoritative timestamps in UTC.

Allocate display tokens using durable
database-backed sequence coordination.

Do not use MAX(id) + 1.

Do not use JVM-only counters.

Do not use random UUID ordering as
a scheduling tie-breaker.

Do not use display tokens as the sole
queue scheduling order.

Display token allocation must be:

- Atomic.
- Durable.
- Establishment-scoped.
- Business-date-scoped.
- Unique across applicable sessions.
- Safe under concurrent admission.
- Preserved across restart.

Gaps are acceptable under approved rules.

Do not reuse a display token for another
customer on the same business date.

Do not reset active ticket identities
merely because midnight passes.

For time-window reservations, allocate
the display token at the approved claim
or check-in transition.

Do not implement sequence-based booking
token preallocation in this package.

Implement the approved stable ordering
foundation required by the FIFO fixture
and future scheduling policies.

Use the common eligibility-age model
where applicable:

AgeKey =
(eligibilityEpisodeStartedAt,
 eligibilityEpisodeSequence)

Preserve separation between:

- Common eligibility age.
- Queue-entry ordering.
- Category ordering.
- Future ordinary fairness entitlement.

Do not implement fairness counters or
priority category transitions in 14B.

Do not introduce speculative fields
without an approved schema requirement.

## 11. Workstream B4:
   Deterministic FIFO scheduling

Implement the isolated FIFO fixture
approved by S01-D03.

The selection engine must be reusable
by later scheduling slices.

Keep the scheduling decision logic
in a pure Java domain component.

The pure engine must not depend on:

- Spring application context.
- JPA entities.
- JDBC repositories.
- HTTP requests.
- System clock access.
- Random UUID ordering.
- Database iteration order.

Pass explicit deterministic inputs.

The engine should return the selected
candidate and approved decision reason,
or no eligible candidate.

Apply eligibility and compatibility
before ordering.

A candidate must satisfy applicable:

- Establishment scope.
- Service compatibility.
- Session eligibility.
- Ticket lifecycle state.
- Physical presence rules.
- Absence of conflicting active assignment.
- Current admission and operational rules.

Do not allow unclaimed reservations
or absent booked customers to block
eligible waiting customers.

Select the oldest eligible compatible
candidate according to the approved
FIFO ordering and stable tie-breaker.

Do not silently implement arrival-aware
fairness, priority overtaking or reservation
preference in the S01 fixture.

Do not silently replace the approved
production policy configuration with FIFO.

Keep the fixture isolated as specified
by the approved readiness plan.

Use approved decision reasons:

FIFO_ORDER
NO_ELIGIBLE_CUSTOMER

Use exact repository contracts where
their representation differs.

Persist sufficient decision evidence
for traceability.

Do not claim that this simple FIFO
implementation guarantees bounded wait,
global optimization or starvation freedom.

Advanced scheduling belongs to S02.

## 12. Workstream B5:
   Counter assignment and Call Next

Implement the approved manual Call Next
operation.

Staff initiates the command.

The system selects the eligible customer.

Do not permit arbitrary operator selection
of a different customer.

Validate:

- Current staff authorization.
- Establishment scope.
- Counter assignment permission.
- Counter service compatibility.
- Counter operational availability.
- Counter occupancy.
- Applicable session state.
- Current ticket eligibility.

Preserve the separation between
counter operational state and assignment
occupancy state.

Only an authorized OPEN and IDLE counter
may receive a new assignment.

Use the actual approved counter-state
representation from the repository.

Within one transaction:

1. Acquire establishment coordination.
2. Validate current authority and operation.
3. Re-read relevant counter and queue state.
4. Read authoritative time.
5. Construct deterministic scheduling input.
6. Select the eligible compatible ticket.
7. Create the assignment.
8. Transition the ticket to CALLED.
9. Establish the authoritative call deadline.
10. Persist decision reason and audit.
11. Persist the idempotent outcome.

The approved call grace is two minutes.

Calculate the deadline from the
authoritative committed call transition
according to the approved time semantics.

Enforce at most:

- One active assignment per counter.
- One active assignment per ticket.

Implement the approved durable database
constraints from ED03.

Where applicable, use generated nullable
active-counter and active-ticket identifiers
with unique indexes.

Active occupancy must include all
approved held assignment states.

Do not rely only on application-level
existence checks.

Concurrent Call Next requests must not
assign the same ticket to two counters.

Concurrent requests for the same counter
must not create multiple active assignments.

Do not hold a database transaction open
while waiting for the customer or while
physical service occurs.

If no eligible candidate exists, return
the approved successful no-selection
outcome.

The approved contract uses:

HTTP 200
NO_ELIGIBLE_CUSTOMER
No assignment.

An occupied or unavailable counter
must follow the approved conflict contract.

Do not confuse no eligible customer
with an unavailable counter.

Do not implement coordinated batch
dispatch or automatic dispatch.

## 13. Workstream B6:
   START and COMPLETE

Implement the approved service lifecycle.

Normal ticket progression:

WAITING
CALLED
IN_SERVICE
COMPLETED

Normal assignment progression:

CALLED
IN_SERVICE
COMPLETED

For START:

- Require current staff authority.
- Validate counter resource permission.
- Validate assignment identity.
- Validate current assignment state.
- Validate linked ticket state.
- Validate authoritative call deadline.
- Record actual service start time.
- Transition assignment and ticket atomically.
- Persist required audit and command outcome.

START must not succeed at or after
the exclusive call deadline.

Scheduler lag must not extend
the valid START interval.

Do not start an already missed,
completed or otherwise invalid assignment.

For COMPLETE:

- Require current staff authority.
- Validate assignment and counter scope.
- Require valid IN_SERVICE state.
- Record actual service completion time.
- Transition assignment to COMPLETED.
- Transition ticket to COMPLETED.
- Fulfill the linked CLAIMED reservation
  when applicable.
- Release counter occupancy.
- Persist required audit and outcome.

Reservation fulfillment must occur
exactly once.

A completed reservation must not
produce another normal service ticket.

Do not release normal consumed reservation
quota on successful service completion.

Walk-in completion must not require
a linked reservation.

Do not automatically dispatch another
customer as a side effect of COMPLETE.

Duplicate requests must follow the
existing durable idempotency contract.

A new operation key must not bypass
lifecycle constraints.

Do not implement service interruption,
supervisor correction, pause/resume
workflows or abort handling assigned
to later slices.

## 14. Workstream B7:
   Missed-call reconciliation

Implement S01-D01 Option B.

The approved two-minute call deadline
is authoritative and exclusive.

For an assignment called at time T:

START is permitted before T + 2 minutes.

START is rejected at or after
T + 2 minutes.

Implement the minimum approved
repeat-safe missed-call reconciliation.

When the authoritative deadline
has been reached and the assignment
remains CALLED:

- Acquire establishment coordination.
- Re-read current assignment and ticket.
- Revalidate the original deadline.
- Transition assignment to MISSED.
- Transition ticket to SKIPPED.
- Release counter occupancy.
- Preserve ticket identity.
- Preserve assignment history.
- Preserve the linked reservation
  as CLAIMED.
- Persist required audit evidence.
- Persist the applicable durable
  command or reconciliation outcome.

Do not mark a missed customer COMPLETED.

Do not mark the reservation FULFILLED.

Do not convert the reservation into
an unclaimed EXPIRED booking.

Do not create a replacement reservation.

Do not release normal consumed
reservation quota.

Do not create a new display token.

The SKIPPED ticket must remain
ineligible for ordinary dispatch.

Return verification and missed-turn
recovery belong to S03.

Implement the approved scheduler or
reconciliation mechanism.

Use bounded, repeat-safe processing.

Revalidate state and deadline inside
the coordinated transaction.

Multiple scheduler instances must not
create duplicate missed transitions
or duplicate required audit records.

START versus MISS must be serialized
under the same coordination protocol.

If START commits validly before the
deadline, MISS must not subsequently
mark the in-service assignment missed.

If the deadline has been reached,
START must not succeed merely because
MISS has not executed yet.

Do not automatically mark an IN_SERVICE
assignment missed.

Do not extend deadlines on application
restart.

Restart must preserve CALLED and
IN_SERVICE assignment state.

Expired CALLED assignments must be
reconciled according to the approved
S01 behavior.

Do not implement manual-outage
reconciliation or advanced recovery
policies in this package.

## 15. Transaction and idempotency requirements

Reuse the verified 14A infrastructure.

Follow the approved lock order:

1. Establishment coordination.
2. Idempotency operation.
3. Session and inventory.
4. Reservation and visit chain.
5. Ticket and counter.
6. Assignment, fairness and recovery.
7. Accounting, audit and outcome writes.

Acquire only relevant locks.

Use stable resource ordering where
multiple records require locking.

Read authoritative time after acquiring
the establishment coordination lock.

Revalidate current authorization,
resource state and deadline inside
the coordinated transaction.

Apply durable idempotency to important
mutating operations, including:

- Reservation claim.
- Walk-in admission.
- Call Next.
- START.
- COMPLETE.
- Applicable explicit MISS commands.

Use the approved repeat-safe mechanism
for automated reconciliation.

Preserve:

- Actor and establishment scoping.
- Operation-type scoping.
- Canonical request fingerprint.
- Same-key same-request replay.
- Changed-request conflict.
- Authorization before replay.
- Lost-response recovery.
- Atomic audit and business outcome.
- Durable lifecycle constraints.

Do not blindly replay an operation
after authority has been revoked.

Do not introduce a second idempotency
framework.

Use approved classified transient retries
with fresh transactions.

Do not retry permanent authorization,
validation or lifecycle conflicts.

Do not perform physical service,
printing or external network I/O
inside business transactions.

## 16. Authorization requirements

Use the finalized repository
authorization matrix.

Do not infer permissions from role names.

Preserve the accepted 14A authorization
behavior:

Ordinary assisted booking requires
current receptionist authority.

Supervisor-only ordinary assisted
booking remains denied.

A supervisor with a current receptionist
role may perform that operation.

Do not expand this policy.

For new 14B operations, inspect and
apply the actual approved role matrix
for:

- Verified arrival.
- Walk-in admission.
- Call Next.
- START.
- COMPLETE.
- Explicit missed-call handling,
  where applicable.

Verify counter-specific permissions.

Do not grant START or COMPLETE to
receptionists merely because they
can admit customers or call tickets.

Administrators do not automatically
receive operational permissions.

Revalidate current account status,
roles and resource permissions on
every protected operation.

Revalidate authorization before
idempotent replay.

Preserve establishment isolation.

A customer must not be able to:

- Self-authorize physical check-in.
- Create an operational ticket directly.
- Select a counter.
- Invoke Call Next.
- Start service.
- Complete service.
- Mark another customer missed.

Customer status authority remains
read-only and resource-scoped.

Use the approved customer status
representation for linked tickets.

Do not expose other customers'
private information.

## 17. Persistence and migration requirements

Inspect V1, V2 and V3.

Do not modify previously applied
Flyway migrations.

Introduce additive migration changes
using the next approved migration
version and naming convention.

Implement necessary persistence for:

- Ticket identity.
- Reservation-to-ticket relationship.
- Durable display-token allocation.
- Stable queue sequencing.
- Eligibility ordering.
- Counter occupancy.
- Assignment lifecycle.
- Authoritative call deadlines.
- Service start/completion timestamps.
- Decision reasons.
- Required audit and command outcomes.

Reuse existing configuration,
authority, quota and reservation tables.

Use appropriate:

- Foreign keys.
- Unique constraints.
- Check constraints.
- Generated active-assignment identifiers.
- Supporting indexes.
- Binary UUID persistence.
- UTC timestamp handling.

Enforce one valid live ticket per
applicable reservation or visit.

Enforce one active assignment per
counter and per ticket.

Preserve historical assignment attempts.

Terminal assignment transitions must
release active occupancy constraints
without deleting history.

Preserve existing populated V1-V3 data.

The populated upgrade must include
representative existing 14A records:

- Confirmed reservations.
- Cancelled or expired reservations.
- Quota accounting.
- Anonymous authority.
- Credential hashes.
- Encrypted delivery.
- Durable command outcomes.
- Audit history.

Do not expose raw secrets in fixtures
or migration output.

Flyway remains the sole schema authority.

Keep Hibernate schema validation enabled.

Do not introduce ddl-auto update.

Do not substitute H2 for MySQL tests.

Respect existing JPA/JDBC write ownership.

Verify the shared transaction boundary.

## 18. API and error contracts

Implement the minimum approved API
surfaces required for 14B.

Inspect existing API contracts
before choosing routes and DTOs.

Do not invent a competing API style.

Apply:

- Explicit request DTOs.
- Safe response DTOs.
- Bean Validation.
- Resource authorization.
- Current-authority replay checks.
- Centralized ProblemDetail handling.
- Stable error codes.
- Safe correlation identifiers.
- CSRF protection for browser mutations.
- No-store for sensitive responses.

Follow the approved status-code contract.

Distinguish:

400: Invalid request.
401: Authentication required.
403: Forbidden.
404: Missing or inaccessible resource.
409: Lifecycle or idempotency conflict.
429: Rate limited, where applicable.
500: Unexpected internal failure.
503: Temporarily unavailable.

Use actual approved operation-specific
success and failure responses.

Do not expose internal persistence
entities directly.

Do not expose SQL, stack traces,
private credentials or sensitive
authorization diagnostics.

Implement minimal interfaces necessary
to exercise and verify 14B.

Full UI integration belongs to 14C.

## 19. Audit and explanation requirements

Reuse the approved audit infrastructure.

Persist required audit atomically
with every applicable mutation.

Record relevant:

- Actor identity and role.
- Establishment.
- Operation identity.
- Correlation identifier.
- Action.
- Target.
- Relevant before/after state.
- Authoritative UTC timestamp.
- Counter and assignment identifiers.
- Approved structured reason.
- Scheduling decision reason.

Record automated reconciliation
using the approved system actor
representation.

Do not fabricate a staff actor.

Do not store raw request bodies,
private credentials or clinical data.

If required audit persistence fails,
roll back the associated business
mutation and command outcome.

Do not use independent REQUIRES_NEW
transactions for required business audit.

Preserve append-only application
audit semantics.

Do not rewrite historical decisions.

Customer-visible explanations must
be safe and limited to their own
authorized status.

Do not expose other customers'
identities or private booking details.

## 20. Mandatory verification:
   Pure domain tests

Use deterministic tests for the
FIFO engine and applicable lifecycle rules.

Verify:

- Empty eligible queue.
- One eligible candidate.
- Multiple eligible candidates.
- Stable FIFO ordering.
- Deterministic tie-breaking.
- Incompatible service excluded.
- Non-WAITING tickets excluded.
- Ineligible or absent candidates excluded
  according to the approved model.
- Unclaimed reservations do not block.
- Already assigned ticket excluded.
- Input order does not change the result.
- Correct FIFO_ORDER explanation.
- Correct NO_ELIGIBLE_CUSTOMER outcome.

Verify the engine remains independent
of Spring, persistence and system time.

Do not implement or test advanced
fairness as though S02 were complete.

## 21. Mandatory verification:
   Real MySQL integration

Use real MySQL Testcontainers.

Reuse existing shared test infrastructure.

Keep Ryuk enabled.

Use separate transactions and connections
for contested database operations.

Use deterministic synchronization
instead of timing-sensitive sleeps
where practical.

At minimum, verify applicable scenarios:

### Migrations and persistence

- Clean migration through the new version.
- Populated V3 upgrade.
- Existing 14A data preserved.
- Hibernate schema validation.
- Binary UUID round trip.
- Shared JPA/JDBC rollback.
- Durable unique assignment constraints.
- Durable display-token constraints.

### Reservation claim

- Valid staff-verified claim.
- Approved early-arrival boundary.
- Valid on-time claim.
- Exact exclusive expiry boundary.
- Too-early claim rejected where applicable.
- Expired reservation cannot be claimed.
- Cancelled reservation cannot be claimed.
- Duplicate claim cannot create two tickets.
- Normal claim does not consume more quota.
- Claim versus cancellation race.
- Claim versus expiry race.
- Audit failure rolls back claim.
- Unauthorized claim rejected.

### Walk-in admission

- Valid staff-assisted admission.
- Phone-free admission.
- Invalid service rejected.
- Invalid session rejected.
- Admission cutoff enforced.
- No reservation quota consumption.
- Concurrent token allocation.
- Same-key replay creates one ticket.
- Changed-request conflict.
- Required audit rollback.

### Call Next

- Compatible FIFO candidate selected.
- Incompatible older ticket excluded.
- No eligible customer outcome.
- Occupied counter rejected.
- Unavailable counter rejected.
- Unauthorized counter rejected.
- Concurrent calls on one counter.
- Concurrent calls on different counters.
- No duplicate active ticket assignment.
- Direct database constraint enforcement.
- Durable idempotent replay.
- Audit failure rolls back assignment.

### START and COMPLETE

- Valid START.
- START before deadline.
- START at deadline rejected.
- START after deadline rejected.
- Invalid assignment state rejected.
- Unauthorized START rejected.
- Valid COMPLETE.
- COMPLETE before START rejected.
- Reservation fulfilled exactly once.
- Walk-in completion succeeds.
- Counter occupancy released.
- Repeated COMPLETE does not duplicate effects.
- Audit failure rolls back transition.
- Current authority required before replay.

### Missed-call reconciliation

- Before deadline does not mark missed.
- Exact deadline permits reconciliation.
- After deadline reconciles correctly.
- Assignment becomes MISSED.
- Ticket becomes SKIPPED.
- Counter occupancy released.
- Linked reservation remains CLAIMED.
- Ticket identity preserved.
- Reservation quota unchanged.
- SKIPPED ticket excluded from FIFO.
- Repeated reconciliation is safe.
- Concurrent reconciliation is safe.
- START versus MISS race.
- In-service assignment not marked missed.
- Required audit rollback.
- Restart does not extend call deadline.

These are coverage areas, not a
prescribed final test count.

Map each test to actual approved
requirements and acceptance criteria.

If a scenario belongs to a later
package, document the exact deferral.

Do not mark unimplemented scenarios
as passed.

## 22. Mandatory verification:
   Security and regression

Verify the actual role matrix for
every new protected operation.

Cover:

- Authorized receptionist.
- Authorized counter operator.
- Authorized supervisor.
- Administrator-only restrictions.
- Counter resource restrictions.
- Cross-establishment rejection.
- Disabled staff rejection.
- Revoked authority rejection.
- Unauthorized replay rejection.
- Customer attempts to invoke staff commands.
- CSRF enforcement.
- Private customer status isolation.
- Public display token grants no private access.
- Booking reference grants no private access.
- No private credential exposure.

Preserve all accepted 14A behavior.

Run all existing S00 and 14A tests.

Do not weaken previous assertions.

Do not remove tests merely because
new functionality changes implementation
structure.

Any legitimate test adaptation must
preserve its original business invariant
and be documented.

Review newly introduced logs and audit
records for sensitive information.

## 23. Mandatory verification:
   Docker environment

The previous 14A Docker Desktop failure
returned HTTP 500 on /_ping and /version.

The owner restored Docker Desktop.

The underlying cause remains unresolved.

Before Docker-intensive verification:

- Inspect actual Docker context.
- Verify intended socket configuration.
- Verify client and server connectivity.
- Check /_ping and /version.
- Inspect available memory and disk.
- Account for existing resources.

Previously verified configuration:

DOCKER_HOST="unix://${HOME}/.docker/desktop/docker.sock"

TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE=/var/run/docker.sock

Use these only if still appropriate.

Use bounded timeouts.

Run Maven verification and Compose
builds sequentially.

Do not run unnecessary concurrent
Docker-intensive workloads.

Do not repeatedly restart Docker Desktop.

If the daemon returns HTTP 500 or
becomes unresponsive, stop the affected
verification and report the blocker.

Preserve all existing images, volumes
and unrelated containers.

Do not prune or factory-reset Docker.

## 24. Mandatory full Maven verification

Use the verified Java 21 runtime.

Previously observed:

Java: 21.0.12.1
Maven: 3.9.14
Maven Wrapper: 3.3.4

Inspect actual versions.

Identify and unset the three external
database overrides used by the existing
verification configuration.

Do not invent environment variable names.

Run focused tests during implementation.

Then execute:

TZ=UTC ./mvnw -B -ntp clean verify

Inspect actual Surefire, Failsafe and
JaCoCo reports.

Record:

- Unit test count.
- Integration test count.
- Total test count.
- Failures.
- Errors.
- Skipped tests.
- Test execution duration.
- Maven execution duration.
- Covered/missed/total lines.
- Covered/missed/total branches.
- Coverage percentages.
- Build conclusion.

Report coverage for the scheduling
domain separately where available.

Do not claim the overall coverage
percentage proves scheduling correctness.

Do not skip mandatory integration tests.

Do not reuse historical 14A results.

## 25. Final artifact and Compose verification

After Maven verification succeeds,
build the final candidate Compose image.

Use isolated task-owned resources.

Use fresh temporary verification
credentials and encryption keys.

Do not log or commit secrets.

Record:

- Maven JAR SHA-256.
- Resolved Connector/J version.
- Packaged JDBC driver identity.
- Application image ID.
- Image size.
- Runtime UID:GID.
- Build duration.
- MySQL image ID and digest.
- Actual MySQL SQL version.
- Actual server/client package provenance.

Verify Connector/J 26.10.0 remains
the sole packaged MySQL JDBC driver.

Preserve SEC-01 remediation.

Do not infer patched MySQL RPM identity
from SQL version alone.

Verify the application JAR inside
the image using an in-container checksum.

Compare it with the actual build input.

Avoid the previously stalled docker cp
verification path.

Do not claim checksum equivalence
unless established.

Preserve all existing images and volumes.

## 26. Mandatory runtime smoke verification

Exercise the final 14B candidate
through the minimum approved API surfaces.

### Reservation service journey

1. Establish anonymous customer authority.
2. Confirm a valid reservation.
3. Verify physical arrival through staff.
4. Create one linked WAITING ticket.
5. Call Next on a compatible counter.
6. Transition to CALLED.
7. START within the valid deadline.
8. Transition to IN_SERVICE.
9. COMPLETE successfully.
10. Verify ticket COMPLETED.
11. Verify assignment COMPLETED.
12. Verify reservation FULFILLED.
13. Verify counter IDLE.
14. Verify authorized customer status.

### Walk-in service journey

1. Admit a phone-free walk-in.
2. Allocate a unique display token.
3. Verify WAITING state.
4. Call Next on a compatible counter.
5. START.
6. COMPLETE.
7. Verify terminal state and released
   counter occupancy.

### Missed-call journey

1. Admit an eligible customer.
2. Call Next.
3. Allow the original authoritative
   deadline to be reached.
4. Reconcile the missed assignment.
5. Verify assignment MISSED.
6. Verify ticket SKIPPED.
7. Verify counter occupancy released.
8. Verify linked reservation remains
   CLAIMED, when applicable.
9. Verify the skipped ticket cannot
   be dispatched normally.

Do not shorten production deadlines
or weaken business rules to obtain
a successful smoke result.

Use approved deterministic clock
controls for automated boundary tests.

### Idempotency and authorization

Verify representative authorized
replays and unauthorized commands.

Verify no duplicate tickets,
assignments or fulfillment effects.

Verify required audit evidence.

### Health

Verify:

- Readiness 200/UP.
- Liveness 200/UP.
- Existing staff login.
- Existing 14A booking functionality.

Do not claim full S01 interface
acceptance from API smoke tests.

## 27. Restart and database outage verification

Verify applicable durable state survives
application restart:

- Confirmed and claimed reservations.
- Waiting tickets.
- Daily token allocation.
- Queue sequence.
- Active CALLED assignment.
- Active IN_SERVICE assignment.
- Original call deadline.
- Completed assignments.
- Durable command outcomes.
- Required audit records.

Verify restart does not:

- Reuse display tokens.
- Create duplicate assignments.
- Automatically complete service.
- Extend a call deadline.
- Resurrect a missed assignment.
- Lose committed reservation fulfillment.

Reconcile expired CALLED assignments
according to approved S01 rules.

Preserve IN_SERVICE assignments.

Use the same approved encryption key
configuration for customer authority.

Simulate database outage only against
the isolated verification database.

Verify:

- Readiness 503/DOWN.
- Liveness remains 200/UP.
- Operational mutation cannot report
  false success.
- Failure follows approved error contract.
- No unintended partial business effects.

Restore the same verification database.

Verify health recovery and preservation
of previously committed state.

Do not implement advanced manual-outage
reconciliation in this package.

## 28. Security review

Inspect the final candidate for:

- Broken access control.
- Insecure direct object references.
- Unauthorized operation replay.
- Cross-establishment access.
- Duplicate reservation claims.
- Duplicate active assignments.
- Unsafe counter occupancy transitions.
- Race conditions.
- Deadline bypass.
- Incorrect reservation fulfillment.
- Incorrect quota release.
- Audit transaction violations.
- SQL injection.
- CSRF regressions.
- Sensitive logging.
- Private credential exposure.

Review any newly introduced dependency
or runtime changes.

Preserve previously accepted security
and deployment limitations.

Do not claim comprehensive security
certification.

If a material security blocker requires
a baseline change, stop and request
separate approval.

## 29. Explicitly excluded scope

Do not implement Package 14C:

- Full customer interface integration.
- Full receptionist dashboard.
- Full counter-operator dashboard.
- Final S01 integrated acceptance.
- Complete UI polling integration.

Do not implement S02:

- Verified-priority scheduling.
- Reservation preference scheduling.
- Ordinary bypass accounting.
- Fairness protection.
- Advanced mixed-mode ordering.
- Coordinated multi-counter dispatch.

Do not implement S03:

- Sequence-based booking.
- Opportunistic very-early service.
- Early reservation conversion.
- Late-arrival recovery.
- Missed-turn return.
- Recovery progress and shared gate.
- Replacement-chain workflows.

Do not implement S04:

- Advanced counter disruption handling.
- Service interruption resolution.
- Supervisor corrections.
- Full session finalization.
- Offline reconciliation.
- Backup restoration workflow.

Do not implement S05:

- Policy replay and simulation.
- Comparative metrics.
- Synthetic scenario reports.

Do not implement S06:

- Public deployment.
- Release tagging.
- Production infrastructure changes.

Do not introduce P1 or P2 features.

Do not introduce clinical triage,
medical records or payment information.

## 30. Documentation and Codex evidence

Record Official Codex Prompt 14B verbatim.

Update existing Stage 3 evidence:

CODEX_PROMPTS.md
CODEX_USAGE.md
DECISION_LOG.md
STAGE_SUMMARY.md

Update the existing readiness and
progress documentation where appropriate.

Record:

- Owner authorization.
- Verified 14A starting baseline.
- Pending path preservation.
- B1-B8 implementation traceability.
- Schema changes.
- Lifecycle transitions.
- Scheduling decisions.
- Authorization behavior.
- Transaction and idempotency behavior.
- Actual tests executed.
- Actual verification results.
- Runtime and restart results.
- Security findings.
- Corrective work.
- Deferred scope.
- Measurable effort.
- Revised remaining estimates.

Preserve historical planning and
verification evidence.

Append progress updates rather than
rewriting historical results.

Record actual Codex model, reasoning
effort and capabilities only where
observable.

Do not invent usage details.

Update applicable technical and
local operating documentation.

Keep all changes unstaged and
uncommitted.

## 31. Package completion criteria

14B is complete only when:

- Verified 14A behavior is preserved.
- Physical arrival and normal claim work.
- Walk-in admission works.
- Ticket identities are durable and unique.
- FIFO selection is deterministic.
- Service compatibility is enforced.
- Counter assignment is atomic.
- Active assignment constraints hold.
- START and COMPLETE work.
- Reservation fulfillment is once-only.
- S01-D01 missed-call reconciliation works.
- S01-D03 FIFO fixture remains isolated.
- Current authorization is enforced.
- Durable idempotency is verified.
- Required audit rollback is verified.
- Applicable concurrency tests pass.
- Full regression passes.
- Required runtime checks pass.
- Restart and outage checks pass.
- No unresolved material security blocker.
- Requirements and test traceability exist.
- Evidence documentation is accurate.

Do not claim the entire S01 slice
is complete.

Do not claim release readiness.

## 32. Post-package re-estimation

Compare actual progress against
the approved 13-hour working allocation.

Record measured durations and
remaining uncertainty.

Re-estimate:

- Remaining 14B work, if any.
- 14C optimistic effort.
- 14C likely effort.
- 14C pessimistic effort.
- Remaining S01 allocation.
- Impact on overall delivery forecast.

Identify actual reusable components
created by 14B.

Do not double-count earlier savings.

Do not assume unmeasured effort is zero.

Do not automatically change the approved
53-hour S01 allocation or the 163-hour
overall working forecast.

Recommend changes for owner review.

## 33. Final repository safeguards

Verify:

- Current branch remains
  feature/s01-booking-service-lifecycle.
- HEAD remains at the approved starting SHA.
- Local main remains unchanged.
- Remote main remains unchanged.
- Original S00 feature refs remain unchanged.
- Verified 14A behavior is preserved.
- Historical planning content is preserved.
- Git index remains empty.
- All changes remain unstaged.
- No unauthorized dependency changes.
- No real credentials or generated
  build outputs intended for publication.
- No unrelated files modified.
- git diff --check passes.

Verify research PDF SHA-256:

d8d08acdc0eb4ebf271df4da3790ad0f9f947fc76a9c06f765b1cefd22c43d98

Remove temporary verification credentials.

Clean up only verified task-owned
containers and networks where safe.

Preserve all existing volumes and images.

Report any incomplete cleanup.

## 34. Required final verdict

Return exactly one primary verdict:

S01_14B_IMPLEMENTED_AND_VERIFIED

S01_14B_IMPLEMENTATION_INCOMPLETE

S01_14B_VERIFICATION_BLOCKED

S01_14B_REQUIRES_OWNER_DECISION

Base the verdict on actual results.

## 35. Required execution report

A. Executive summary and verdict.

B. Repository baseline and preservation.

C. Requirements and acceptance traceability.

D. Implemented workstreams B1-B8.

E. Schema and migration changes.

F. Physical arrival and walk-in behavior.

G. Ticket identity and queue ordering.

H. FIFO engine and compatibility behavior.

I. Counter assignment and lifecycle.

J. Missed-call reconciliation.

K. Authorization and API contracts.

L. Transaction, idempotency and audit.

M. Unit and integration verification.

N. Concurrency and rollback verification.

O. Artifact and runtime verification.

P. Restart and outage verification.

Q. Security review and findings.

R. Exact changed-file summary.

S. Documentation and Codex evidence.

T. Actual effort and revised estimates.

U. Final repository state.

V. Remaining limitations and deferred scope.

W. Recommended next owner authorization.

Include exact commands, test counts,
coverage counters and artifact identities
where available.

Distinguish implemented, verified,
deferred and blocked work.

## 36. Mandatory stop condition

Do not stage.
Do not commit.
Do not push.
Do not merge.
Do not rebase.
Do not force-push.
Do not create or switch branches.
Do not modify main.
Do not deploy.
Do not begin Package 14C.
Do not implement S02-S06.

Stop after completing the authorized
implementation, verification, documentation
and execution report.
````

## Official Prompt 14C · Integrated customer and staff interfaces

````text
# OFFICIAL CODEX PROMPT 14C

Project: QueueNexus
Tagline: Less Waiting. Fairer Queues. Smarter Service.
Challenge: GeeksforGeeks × OpenAI Codex
Stage: 03 — Build
Slice: S01 — Booking and Service Lifecycle
Package: C — Integrated Customer and Staff Interfaces
Mode: Authorized implementation, testing and documentation
Working allocation: 15 productive hours

## 1. Objective

Complete the first usable QueueNexus vertical slice
by integrating the verified Package 14A and 14B
backend capabilities into secure browser interfaces.

Implement functional customer booking and status
pages, receptionist workflows, counter operator
workflows and the minimum authorized supervisor
and administrative integration assigned to S01.

Use Thymeleaf, Bootstrap 5 and minimal vanilla
JavaScript.

Prioritize functional correctness, accessibility,
security and understandable operational workflows
over elaborate visual design.

Verify the complete S01 browser-facing journey,
including authorization, idempotency, concurrency,
runtime behavior, restart and database outage.

This is an implementation task.

Do not perform another planning-only exercise.

Do not begin Prompt 15 or S02-S06.

## 2. Explicit owner authorization

The owner states:

"I accept the final Package 14B verification report.
I authorize Official Codex Prompt 14C — Integrated
Customer and Staff Interfaces, with the approved
15-hour working allocation.

Continue on feature/s01-booking-service-lifecycle.
Preserve the verified 14A and 14B implementation
and all historical evidence.

Implement the approved 14C scope using Thymeleaf,
Bootstrap and minimal vanilla JavaScript, with
mandatory security, browser-facing integration,
regression, runtime and durability verification.

Preserve all approved P0 requirements.
Track actual effort and re-estimate remaining work.

Do not commit, push, merge, begin Prompt 15 or
implement S02-S06 without separate approval."

Do not expand this authorization.

## 3. Source-of-truth inspection

Inspect the actual repository documents before
implementation:

- AGENTS.md.
- README.md.
- Product requirements.
- User stories.
- MVP scope.
- Acceptance criteria.
- Architecture and engineering design.
- API contracts.
- Authorization matrix.
- Customer authority and credential design.
- Scheduling policy design.
- Lifecycle and state-transition specifications.
- Transaction and concurrency design.
- Testing strategy.
- Implementation backlog.
- S01 readiness plan.
- Existing customer and staff templates.
- Existing application services and API adapters.
- Prompt 14A and 14A.1 evidence.
- Prompt 14B evidence.

Locate the actual paths.

Reconcile applicable decisions:

D01-D06.
P01-P09.
C01-C02.
ED01-ED15.
S01-D01-D04.

Construct a concise C1-C8 implementation checklist
using actual approved requirement, business-rule,
acceptance-criterion and test identifiers.

Do not invent identifiers.

The finalized repository documents remain the
source of truth.

The interface concepts described in this prompt
are implementation guidance, not authorization
to change approved product behavior.

If material contradictions are discovered, stop
the affected work and report the contradiction.

Do not request owner approval for routine
template naming, CSS organization or equivalent
implementation details.

## 4. Repository baseline and preservation

Repository:

/home/stpl/Desktop/gfgXcodex/queuenexus

Expected current branch:

feature/s01-booking-service-lifecycle

Expected HEAD, local main and remote main:

e098b3c7367500b9e9a5fed20fecf8ceb19d6f67

Approved committed S00 tree:

68ab18fa446f0bc84eb1b04863c2853234b37b47

Original local S00 feature commit:

8dcd22ac81fca232488b026f3acc7374cca1b931

Last verified remote S00 feature commit:

d7d3e353ce02088796e445c0b7995d0ea38603be

The verified 14A and 14B implementations exist
as uncommitted working-tree changes.

Do not assume HEAD contains those implementations.

Inspect and verify:

- Current branch.
- HEAD.
- Local main.
- Remote main.
- Both S00 feature references.
- Empty Git index.
- All pending implementation paths.
- All pending planning and evidence paths.
- Absence of unexpected unrelated changes.

Recover the exact final 14B changed-file list
from existing execution evidence.

Record pending file paths, Git status and
SHA-256 hashes before making changes.

Preserve the previously verified business
behavior and historical evidence.

Where existing components require extension,
document the reason and regression coverage.

Do not create or switch branches.

Do not stash, reset, clean or discard existing
working-tree changes.

## 5. Accepted 14B verification baseline

Historical final 14B results:

Unit tests: 7.
Integration tests: 34.
Total tests: 41.
Failures: 0.
Errors: 0.
Skipped: 0.

Line coverage:

1128 covered.
161 missed.
1289 total.
87.51 percent.

Branch coverage:

370 covered.
124 missed.
494 total.
74.90 percent.

Pure FIFO package:

10/10 lines.
12/12 branches.

Maven verification duration:

1 minute 7 seconds.

Compose build duration:

120.89 seconds.

Runtime UID:GID:

10001:10001.

Connector/J:

26.10.0.

MySQL SQL version:

8.4.13.

Verified patched server/client RPM:

8.4.13.1.

Flyway migrations:

V1 through V4.

Recover the exact final 14B JAR checksum,
application image ID, image size and available
MySQL provenance from recorded evidence.

Do not invent missing artifact identities.

The accepted 14B report established:

- Valid physical reservation check-in.
- Phone-free walk-in admission.
- Durable ticket and queue identities.
- Explicitly selected isolated FIFO fixture.
- Compatible counter assignment.
- START and COMPLETE.
- Once-only reservation fulfillment.
- Exclusive two-minute missed-call deadline.
- Repeat-safe system MISS reconciliation.
- Restart durability.
- Database outage HTTP 503 behavior.

Preserve the corrected staff session filter
that resolved the authenticated HTTP 500
during database outage.

These are historical baseline results.

Do not present them as newly executed 14C tests.

## 6. Delivery allocation and effort tracking

Approved S01 allocation:

14A: 25 productive hours.
14B: 13 productive hours.
14C: 15 productive hours.

Total: 53 productive hours.

Approved overall risk-bearing forecast:

163 productive hours.

Previously identified maximum capacity:

144.8 productive hours.

Previously identified allocation shortfall:

18.2 productive hours.

Current 14C estimate:

Optimistic: 10 productive hours.
Likely: 13 productive hours.
Pessimistic: 25 productive hours.

Record measurable:

- Human active effort, when supplied.
- Codex execution duration, when observable.
- Build and test durations.
- Environment recovery delays.
- Review and approval waiting time.
- Completed and remaining work.

Do not invent human active effort.

Do not equate unattended Codex execution
with human productive hours.

Do not reduce mandatory scope or verification
to meet the working allocation.

Prefer reuse and consolidated functional pages.

Re-estimate remaining work after 14C.

Do not automatically change the approved
53-hour S01 allocation or 163-hour forecast.

## 7. Preserve the technical baseline

Retain:

- Java 21.
- Spring Boot 3.5.16.
- Maven wrapper.
- MySQL/InnoDB.
- Connector/J 26.10.0.
- Flyway.
- Binary UUID persistence.
- Existing datasource and transaction manager.
- READ COMMITTED transaction baseline.
- Existing Spring Security sessions.
- Existing anonymous customer authority.
- Thymeleaf.
- Bootstrap 5.
- Minimal vanilla JavaScript.
- Docker Compose.
- Real MySQL Testcontainers.
- Existing GitHub Actions workflow.

Reuse existing local frontend assets where
available.

Avoid introducing external CDN dependencies,
especially where they conflict with the
approved content security policy.

Do not introduce:

- React.
- Angular.
- Vue.
- A separate frontend build pipeline.
- Redis.
- Kafka.
- Kubernetes.
- Microservices.
- JWT authentication.
- Unnecessary dependencies.

Do not introduce another business service
layer that duplicates 14A or 14B behavior.

MVC and REST adapters must share the same
approved application services.

## 8. Interface organization

Implement the minimum functional pages
required by the approved S01 scope.

Suggested organization:

Public/customer:
- Landing and service selection.
- Booking availability and confirmation.
- Secure private credential handoff.
- Private status access.
- Authorized booking management.

Staff:
- Existing staff login.
- Role-aware landing page.
- Receptionist workspace.
- Counter operator workspace.
- Applicable supervisor read views.
- Existing authorized administration controls.

Use the actual approved route conventions.

Do not introduce competing routes merely
to match this suggested organization.

Reuse common Thymeleaf fragments for:

- Page layout.
- Navigation.
- Form validation.
- Error messages.
- Status presentation.
- Session and authorization handling.

Use QueueNexus branding consistently.

Use a simple responsive layout with clear
labels, readable typography and accessible
contrast.

Do not spend substantial effort on decorative
animations, elaborate charts or marketing pages.

All visible functionality must be backed by
actual implemented application behavior.

Do not create misleading active controls for
future features.

## 9. Workstream C1:
   Customer booking interface

Implement the approved anonymous customer
booking journey.

Allow the customer to:

- Select an available service.
- Select an eligible business date.
- View applicable operating sessions.
- View available time windows.
- Review the selected booking.
- Confirm the reservation.
- Receive the authorized private credentials.
- Access the resulting private booking status.

Use actual backend service and inventory data.

Do not hard-code demonstration availability
into production templates or JavaScript.

Apply the approved seven-day booking horizon,
booking cutoff and capacity rules through
the existing backend services.

Display availability as advisory.

Selecting a window must not reserve capacity.

Confirmation must revalidate capacity,
authority and authoritative time.

Handle the case where another customer
consumes the last available unit.

Show a clear conflict message and allow the
customer to refresh availability.

Do not silently confirm a different window.

Do not automatically rebook after a conflict.

Do not require:

- Customer account.
- Phone number.
- Email address.
- OTP.
- Payment.
- Clinical information.

Establish the approved secure anonymous
browser context before confirmation.

Reuse the existing durable booking command.

Preserve the same idempotency operation key
when retrying the same booking intent.

A network timeout must not automatically
generate a new booking intent.

Generate a new operation identity only
for an intentional new business action.

Show confirmed booking details only after
the backend establishes successful commitment.

Do not treat a submitted form as proof
that a reservation was created.

## 10. Workstream C1:
    Private credential delivery

Reuse the verified 14A credential model.

Preserve separate VIEW and MANAGE authority.

Use the approved secure POST exchange.

Do not place private credentials in:

- Query parameters.
- URL paths.
- Browser localStorage.
- Browser sessionStorage.
- Analytics events.
- Console output.
- Application logs.
- Audit payloads.
- Error messages.

Do not include raw private credentials
in ordinary page navigation.

Sensitive delivery pages must use the
approved no-store response behavior.

Preserve the exclusive 15-minute encrypted
delivery window.

Authorized same-key replay may recover the
original delivery only when still permitted
by the existing credential rules.

Do not resurrect revoked credentials.

Do not silently rotate credentials during
ordinary booking replay.

Where credential replacement is exposed,
reuse the approved explicit authorized
replacement operation.

Preserve version checks and revocation.

Do not grant MANAGE authority to a VIEW
credential.

Do not grant private authority through
a public display token or booking reference.

Provide concise instructions explaining
the difference between public identifiers
and private access credentials.

Any printable private receipt must be
deliberately requested or presented through
the approved private handoff workflow.

Do not expose private receipt content in
shared queue views.

Do not automatically send credentials to
external services or printers.

## 11. Workstream C2:
    Private customer status

Implement an authorized customer status
interface using the existing VIEW and
MANAGE authority infrastructure.

Display applicable:

- Service.
- Business date.
- Booked time window.
- Public booking reference.
- Reservation status.
- Ticket display token, after allocation.
- Ticket status.
- Assigned counter, when permitted.
- Safe customer-facing explanation.
- Last successful refresh time.

Display only information authorized for
the current customer resource.

Support implemented states, including:

Reservation:
CONFIRMED.
CLAIMED.
FULFILLED.
CANCELLED.
EXPIRED.

Ticket:
WAITING.
CALLED.
IN_SERVICE.
COMPLETED.
SKIPPED.

Use the actual approved state representation.

Do not invent transitions for unimplemented
future states.

Provide understandable customer-facing
messages for the existing lifecycle.

Examples:

CONFIRMED:
Booking confirmed. Arrive within the
applicable admission window.

WAITING:
Checked in. Please remain available for
your service call.

CALLED:
Please proceed to the assigned counter.

IN_SERVICE:
Service is in progress.

COMPLETED:
Service has been completed.

SKIPPED:
Your call was missed. Please contact staff.

The SKIPPED message must not promise
implemented missed-turn recovery.

That workflow belongs to S03.

For an expired reservation, explain that
the original admission entitlement ended.

Do not implement replacement or late-arrival
recovery workflows in this package.

Preserve their approved future P0 scope.

Do not claim a guaranteed waiting time,
exact queue position or ETA unless an
approved implemented contract supports it.

Do not expose other customers' identities,
private bookings or detailed priority data.

## 12. Workstream C2:
    Authorized cancellation and management

Expose the existing approved cancellation
operation for eligible unclaimed reservations.

Require current MANAGE authority.

VIEW-only customers must not gain cancellation
authority through the browser interface.

Use a clear confirmation step for cancellation.

Reuse the existing durable cancellation command.

Preserve:

- Same-key replay.
- Changed-request conflict.
- Current authorization before replay.
- Release of unused quota at most once.
- No reopening of a closed booking window.
- Existing lifecycle restrictions.

Do not implement cancellation of claimed
or in-service tickets through this interface.

Do not introduce an unsupported staff
withdrawal workflow.

Show the authoritative outcome returned
by the backend.

Refresh current status after success.

If a reservation becomes claimed or expired
while the page is open, handle the resulting
conflict without presenting false success.

Do not use a client-side status check as
the final cancellation authorization.

## 13. Workstream C3:
    Receptionist workspace

Implement a functional workspace for staff
holding the approved reception authority.

Support the implemented workflows:

- Assisted reservation booking.
- Authorized reservation lookup.
- Staff-verified physical arrival.
- Normal reservation claim.
- Phone-free walk-in admission.
- Private printable receipt or handoff.
- Applicable authorized Call Next.
- Relevant operational status views.

Use actual approved authorization contracts.

Preserve the accepted 14A behavior:

Ordinary assisted booking requires current
receptionist authority.

Supervisor-only ordinary assisted booking
remains denied.

A supervisor with a current receptionist
role may perform that operation.

Preserve the accepted 14B behavior for
check-in and walk-in admission.

Do not infer additional permissions from
a supervisor or administrator role name.

Physical arrival must require the approved
staff verification or attestation.

Do not automatically claim a reservation
when a receptionist merely searches for it.

Display the minimum information required
to verify and admit the customer.

Do not expose unrestricted customer secrets
through reservation lookup.

Handle:

- Valid check-in.
- Too-early arrival.
- Expired reservation.
- Cancelled reservation.
- Already claimed reservation.
- Invalid service or session.
- Admission cutoff.
- Duplicate submission.
- Authorization failure.
- Database unavailability.

Do not implement opportunistic very-early
assignment or late-arrival recovery.

Do not fabricate customer identity verification
beyond the approved physical-arrival procedure.

## 14. Workstream C3:
    Phone-free walk-in journey

Allow authorized reception staff to admit
a walk-in without a reservation.

Use the existing 14B admission service.

Allow selection of the applicable service
and operating session.

Validate the actual admission cutoff.

Do not require a phone, email, customer
account or OTP.

Do not consume reservation quota.

On successful admission, display:

- Allocated public display token.
- Service.
- Relevant business date/session.
- Current WAITING status.
- Approved private status-access instructions.

Reuse the existing private customer authority
and credential delivery implementation.

Where private handoff is required, present
it separately from ordinary public ticket
information.

Support a practical phone-free paper workflow.

Do not require the customer to open a browser
before being eligible for physical service.

Do not duplicate token allocation logic
in the controller or template.

A repeated submission must not allocate
another ticket for the same operation intent.

Do not implement automatic dispatch.

## 15. Workstream C4:
    Counter operator workspace

Implement a workspace for the currently
authenticated staff member's authorized counters.

Use the actual current counter grants.

Do not trust a counter identifier merely
because it was rendered in the page.

Display applicable:

- Counter identifier.
- Compatible services.
- Operational availability.
- Current occupancy.
- Current assignment.
- Current public ticket token.
- Service associated with the assignment.
- Relevant call or service timestamps.
- Permitted lifecycle actions.

Keep operational state separate from
assignment occupancy.

Provide Call Next only where applicable.

Call Next must use the existing application
service and deterministic FIFO fixture.

The browser must not choose the customer.

Do not introduce arbitrary manual selection
of a waiting customer.

Handle the approved no-eligible-customer
response as a successful no-selection outcome.

Do not display it as an unexpected server error.

Distinguish:

- No eligible customer.
- Counter occupied.
- Counter unavailable.
- Unauthorized counter.
- Temporarily unavailable database.

For CALLED assignments, expose the approved
START operation to authorized staff.

For IN_SERVICE assignments, expose the
approved COMPLETE operation to authorized staff.

Do not grant START or COMPLETE to a
receptionist merely because that user
can admit or call customers.

Preserve the accepted scoped counter
operator authorization.

Do not automatically invoke COMPLETE
or Call Next when a page refreshes.

## 16. Workstream C4:
    Call deadline presentation

Use the authoritative call deadline
returned by the backend.

The approved call grace remains two minutes.

If a countdown is implemented, treat it
as an informational presentation.

Do not calculate a new deadline when:

- The browser reloads.
- The staff member signs in again.
- Polling resumes.
- The network reconnects.
- The application restarts.

Do not use browser time as the authority
for accepting START.

START must be validated by the existing
backend transaction.

At or after the authoritative exclusive
deadline, START must not succeed.

MISS remains system-only as established
by the accepted 14B implementation.

Do not introduce a staff-accessible MISS
button unless an approved source explicitly
requires a separate authorized operation.

Display the reconciled MISSED/SKIPPED
outcome when returned by the backend.

Do not automatically requeue the skipped
customer.

Do not implement missed-turn return.

Do not mark a reservation fulfilled merely
because the call expired.

Preserve the claimed reservation and
original ticket identity.

## 17. Workstream C5:
    Supervisor and administrative integration

Inspect the exact approved S01 scope.

Reuse the existing staff administration
and authorization foundation.

Provide only applicable authorized views
and controls assigned to S01.

Potential read views, where approved:

- Establishment operational overview.
- Counter availability and occupancy.
- Relevant reservation and ticket status.
- Existing operational audit information.

Do not create unrestricted global access.

Apply establishment and resource scoping.

Keep administrative authority separate
from operational authority.

An administrator-only account must not
gain queue mutation permissions.

Do not introduce public staff registration.

Do not expand the accepted receptionist
or counter operator role contracts.

Do not implement future supervisor workflows:

- Priority granting.
- Fairness correction.
- Coordinated dispatch.
- Remedial claim.
- Interrupted service resolution.
- Offline reconciliation.
- Final session closure.

Do not introduce a complete administration
platform beyond the approved S01 allocation.

If an approved P0 control belongs to a later
slice, preserve it in traceability and record
the exact deferral.

Do not silently remove it from the MVP.

## 18. Workstream C6:
    Polling and state synchronization

Implement approved polling behavior.

Default customer refresh:

10 seconds.

Default staff refresh:

5 seconds.

Use configurable values where the approved
technical design requires configuration.

Polling must be read-only.

Polling must not:

- Claim reservations.
- Create tickets.
- Allocate tokens.
- Advance lifecycle state.
- Mark assignments missed.
- Complete service.
- Trigger automatic dispatch.
- Consume reservation quota.

The existing backend reconciliation
mechanisms remain authoritative.

Avoid overlapping polling requests.

Pause or reduce polling when the page
is hidden, according to the approved design.

Resume with a fresh authorized status read.

Implement bounded failure backoff.

Display stale-data information when the
last refresh failed.

Do not present stale data as live status.

Provide a manual refresh mechanism.

Stop automatic customer polling when
the relevant status is terminal.

Do not stop polling prematurely for
recoverable or unresolved states.

Handle session expiration and revoked
customer authority safely.

Do not retry authorization failures
indefinitely.

Do not let an older asynchronous response
overwrite newer confirmed state.

Do not expose private data through shared
browser caches.

Do not implement SSE or WebSockets.

Those remain outside the approved P0
interface approach.

## 19. Workstream C6:
    Form submission and durable idempotency

Reuse the existing durable command
infrastructure for all applicable mutations.

Generate an approved high-entropy operation
identity for each intentional business action.

Preserve that identity during:

- Double-click protection.
- Network timeout.
- Uncertain response.
- Retry of the same request.

A disabled submit button is a usability
control, not a concurrency guarantee.

The backend must remain authoritative.

Do not generate a fresh operation key
for every automatic retry.

Do not reuse an operation identity for
a changed business request.

If a request outcome is uncertain,
present an appropriate message.

Allow safe retry of the same intent
where the existing contract permits it.

Do not automatically repeat a mutation
with a different operation key.

Do not store private customer credentials
in browser persistence to implement retries.

Use the approved server-side or ephemeral
browser operation context.

Apply safe post-redirect-get behavior
where appropriate.

Sensitive credential delivery must retain
the approved no-store and private handoff
properties.

Do not redirect raw credentials through URLs.

## 20. Workstream C6:
    Security requirements

Reuse the existing Spring Security
configuration and current-authority checks.

Preserve:

- Staff server-side sessions.
- Session fixation protection.
- Approved idle and absolute expiration.
- HttpOnly cookies.
- Secure cookies in deployed HTTPS mode.
- SameSite policy.
- CSRF protection.
- Current account and role checks.
- Current counter/resource authorization.
- Separate customer authority scopes.
- Logout behavior.

All applicable browser mutations must
require valid CSRF protection.

For JavaScript requests, use the approved
CSRF token mechanism.

Do not disable CSRF to simplify frontend
integration.

Do not introduce broad CORS rules.

Do not weaken the existing content
security policy to accommodate inline
scripts or external assets.

Prefer external local JavaScript files.

Use safe Thymeleaf escaping.

Avoid unescaped rendering of user-controlled
or operational text.

Do not insert untrusted response data
using unsafe HTML APIs.

Do not expose internal UUIDs unnecessarily.

Do not expose raw stack traces, SQL,
credentials or sensitive authorization
diagnostics.

Role-aware navigation is not authorization.

Every protected route and application
operation must independently enforce
the approved authority.

A hidden button must not be the only
security control.

Customer and staff contexts must remain
separate.

Do not accidentally grant staff powers
through customer authority.

Do not accidentally grant access to
private customer resources through
ordinary staff navigation.

## 21. Workstream C6:
    Errors, usability and accessibility

Use the existing ProblemDetail contracts.

Provide understandable messages for:

400: Invalid request.
401: Authentication required.
403: Forbidden.
404: Missing or inaccessible resource.
409: Lifecycle or idempotency conflict.
429: Rate limited.
500: Unexpected internal failure.
503: Temporarily unavailable.

Follow actual approved operation-specific
contracts.

Do not display raw ProblemDetail diagnostics
without appropriate safe presentation.

Preserve correlation identifiers where
useful for support.

Show validation errors near relevant fields.

Preserve non-sensitive form inputs where
appropriate.

Do not redisplay submitted private
credentials in ordinary error pages.

Provide clear labels and instructions.

Ensure keyboard-accessible navigation
and form controls.

Use semantic headings and appropriate
form elements.

Do not communicate important status
through color alone.

Use readable text and accessible contrast.

Provide responsive layouts for ordinary
desktop and mobile browser widths.

Do not require advanced animations.

Use accessible status announcements for
important asynchronous updates where
appropriate.

Distinguish loading, success, conflict,
stale state and unavailable state.

Do not claim success before the backend
has confirmed the committed result.

## 22. Scheduling fixture isolation

Preserve S01-D03.

The accepted 14B FIFO engine requires
explicit isolated fixture selection.

The existing ARRIVAL_AWARE_FAIR
configuration must remain preserved.

Do not silently change the production
policy to FIFO.

Inspect the actual approved fixture
activation mechanism.

Document how to start and exercise the
S01 demonstration using the isolated
FIFO fixture.

Where appropriate, identify the current
demonstration policy in authorized staff
views or local operating documentation.

Do not label the current FIFO behavior
as implemented arrival-aware fairness.

Do not implement:

- Verified-priority selection.
- Reservation preference.
- Ordinary bypass accounting.
- Fairness protection.
- Advanced recovery.
- Coordinated batch dispatch.

Do not introduce simulated fairness
metrics or fabricated scheduling results.

## 23. Persistence and application boundaries

Reuse the verified V1-V4 schema.

Prefer no additional migration unless
an actual approved 14C requirement
requires durable persistence changes.

Do not modify existing Flyway migrations.

If a new migration is necessary:

- Document the approved requirement.
- Explain why existing persistence
  is insufficient.
- Use the next additive migration.
- Preserve populated V1-V4 data.
- Verify clean and populated upgrades.
- Preserve Hibernate schema validation.
- Verify existing constraints.

Do not introduce a separate frontend
database or browser-authoritative store.

Do not duplicate business rules in MVC
controllers or template expressions.

Keep controllers focused on:

- Request validation.
- Authorization integration.
- Application service invocation.
- Safe response mapping.
- View model construction.

Keep business mutation transactions
inside the existing application layer.

Preserve the establishment coordination
lock and approved lock ordering.

Preserve current-authority revalidation
before idempotent replay.

Preserve atomic required audit and
business outcomes.

Do not perform network I/O, printing
or physical service inside transactions.

## 24. Mandatory verification:
    MVC and browser-facing integration

Use the existing test stack.

Add appropriate:

- Spring MVC tests.
- MockMvc tests.
- Spring Security tests.
- Template rendering tests.
- Real MySQL integration tests.

Exercise actual application services
where integrated behavior is required.

Do not rely exclusively on mocked
controller success responses.

Verify applicable customer scenarios:

- Public booking page renders.
- Actual service data is displayed.
- Availability is obtained from backend.
- Valid booking confirmation succeeds.
- Invalid request is handled.
- Capacity conflict is handled.
- Same-intent retry creates one booking.
- Private credential delivery is scoped.
- Sensitive responses use no-store.
- Secure POST credential exchange works.
- VIEW cannot perform cancellation.
- MANAGE can cancel an eligible booking.
- Private status shows only authorized data.
- Public identifiers grant no private access.
- Expired or revoked authority is rejected.
- Claimed reservation cannot be cancelled
  through the unclaimed cancellation path.

Verify applicable receptionist scenarios:

- Authorized workspace renders.
- Unauthorized workspace access is denied.
- Assisted booking works.
- Private receipt handoff works.
- Reservation lookup does not claim.
- Physical verification and claim work.
- Duplicate claim does not create two tickets.
- Phone-free walk-in works.
- Repeated admission does not create
  duplicate tickets.
- Invalid service/session/cutoff handled.
- Receptionist cannot gain unauthorized
  START or COMPLETE permissions.

Verify applicable operator scenarios:

- Authorized counters are displayed.
- Unauthorized counters are inaccessible.
- Call Next selects compatible FIFO ticket.
- No-eligible outcome is presented correctly.
- Occupied counter conflict is handled.
- START succeeds within valid deadline.
- START at exclusive deadline is rejected.
- COMPLETE fulfills reservation once.
- Counter occupancy is released.
- Missed-call outcome is presented.
- SKIPPED ticket is not dispatched normally.
- Browser refresh does not repeat mutations.

Verify applicable supervisor and administrator
scope using the actual authorization matrix.

Do not mark deferred functionality as passed.

## 25. Mandatory verification:
    Security and browser behavior

Verify:

- CSRF rejection for missing/invalid tokens.
- Direct unauthorized route access.
- Direct unauthorized API access.
- Cross-establishment isolation.
- Counter-specific authorization.
- Disabled staff.
- Revoked roles and counter grants.
- Authorization before idempotent replay.
- Staff session expiration.
- Customer authority separation.
- VIEW versus MANAGE scope.
- Private receipt authorization.
- No credentials in URLs.
- No credentials in ordinary logs.
- No credentials in audit payloads.
- No-store for sensitive responses.
- Safe output escaping.
- Existing CSP and security headers.
- Logout behavior.

Inspect generated HTML for accidental
private data exposure.

Test browser-facing error responses.

Verify the corrected authenticated
database-outage behavior remains intact.

Verify polling endpoints do not mutate
business state.

Verify terminal customer polling stops
where applicable.

Verify stale-data and network failure
handling.

Verify retry behavior preserves the
operation identity for the same intent.

Verify changed intent does not reuse
an incompatible operation identity.

Use actual browser execution if a
supported browser environment is available.

Do not introduce Playwright or another
browser automation dependency merely
to satisfy an invented tooling requirement.

The approved P0 browser-facing verification
may combine MockMvc, rendered HTML,
HTTP integration and actual browser checks.

Clearly distinguish:

- Automated MVC/HTTP verification.
- JavaScript execution verification.
- Actual browser interaction.
- Visual/manual review.

Do not claim JavaScript or browser
interaction was executed if only HTTP
responses were inspected.

If required browser-only verification
cannot be performed, report the exact
remaining gate and required owner action.

Do not silently waive a mandatory gate.

## 26. Mandatory verification:
    Business invariants and regression

Preserve all existing S00, 14A and 14B
tests and business invariants.

Do not remove tests to obtain a passing
build.

Any legitimate test adaptation must
preserve the original assertion intent.

Verify browser adapters cannot bypass:

- Booking cutoff.
- Capacity validation.
- Current authorization.
- Reservation claim constraints.
- Daily token uniqueness.
- Queue ordering.
- Service compatibility.
- Active assignment uniqueness.
- START deadline.
- Once-only completion.
- Required audit.
- Durable idempotency.

Reuse real MySQL Testcontainers.

Keep Ryuk enabled.

Retain separate transactions and
connections for contested operations.

Verify applicable integrated races:

- Booking versus final quota unit.
- Claim versus cancellation.
- Claim versus expiry.
- Duplicate walk-in submission.
- Concurrent Call Next.
- START versus MISS.
- Duplicate COMPLETE.

The interface must present the authoritative
winning outcome or approved conflict.

Do not add browser-specific business
mutation paths that avoid the existing
coordination protocol.

## 27. Mandatory Docker environment checks

The earlier Docker Desktop failure
returned HTTP 500 on /_ping and /version.

Docker was restored, but the root cause
remains unresolved.

Before Docker-intensive verification:

- Inspect actual Docker context.
- Verify intended socket.
- Verify client/server connectivity.
- Verify /_ping and /version.
- Inspect available memory and disk.
- Account for existing resources.

Previously verified configuration:

DOCKER_HOST="unix://${HOME}/.docker/desktop/docker.sock"

TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE=/var/run/docker.sock

Use these only if still appropriate.

Run Maven verification and Compose
builds sequentially.

Use bounded timeouts.

Avoid unnecessary concurrent
Docker-intensive workloads.

If Docker becomes unresponsive, stop
the affected verification and report
the blocker.

Do not repeatedly restart Docker Desktop.

Do not prune Docker resources.

Do not factory-reset Docker.

Preserve all existing images, volumes
and unrelated containers.

## 28. Mandatory full Maven verification

Use the verified Java 21 runtime.

Previously observed:

Java: 21.0.12.1.
Maven: 3.9.14.
Maven Wrapper: 3.3.4.

Inspect actual versions.

Identify and unset the three external
database overrides used by the existing
verification configuration.

Do not invent environment variable names.

Run focused tests during implementation.

Then execute:

TZ=UTC ./mvnw -B -ntp clean verify

Inspect actual Surefire, Failsafe and
JaCoCo reports.

Record:

- Unit test count.
- Integration test count.
- Total test count.
- Failures.
- Errors.
- Skipped tests.
- Test execution duration.
- Maven execution duration.
- Covered/missed/total lines.
- Covered/missed/total branches.
- Coverage percentages.
- Scheduling package coverage.
- Build conclusion.

Do not reuse historical 14A or 14B
verification results.

Do not skip mandatory integration tests.

Do not claim coverage proves correctness.

If source code changes after final
verification, rerun the affected tests
and final mandatory verification for
the actual final candidate.

## 29. Mandatory artifact verification

After successful Maven verification,
build the final candidate Compose image.

Use isolated task-owned resources.

Use fresh temporary verification
credentials and encryption keys.

Do not log or commit secrets.

Record:

- Maven JAR SHA-256.
- Resolved Connector/J version.
- Packaged JDBC driver identity.
- Application image ID.
- Image size.
- Runtime UID:GID.
- Compose build duration.
- MySQL image ID and digest.
- Actual MySQL SQL version.
- Actual server/client package provenance.

Verify Connector/J 26.10.0 remains the
sole packaged MySQL JDBC driver.

Preserve SEC-01 remediation.

Do not infer patched RPM identity from
the SQL version alone.

Verify the JAR checksum inside the
final image.

Compare it with the actual Maven
build artifact used as image input.

Avoid the previously stalled docker cp
verification path.

Verify packaged templates, JavaScript
and CSS resources are present and served
as intended.

Verify no development secrets or
temporary verification credentials
were packaged.

Preserve all existing images and volumes.

## 30. Mandatory integrated runtime journeys

Exercise the final 14C candidate
through its browser-facing interfaces.

Use actual approved route names.

### Journey A: Anonymous reservation

1. Open the customer booking page.
2. Establish approved anonymous context.
3. Select a service and available window.
4. Confirm the reservation.
5. Verify private credential delivery.
6. Access authorized private status.
7. Verify reservation CONFIRMED.
8. Verify safe replay of the same intent.

### Journey B: Reservation service

1. Sign in as authorized reception staff.
2. Locate the confirmed reservation.
3. Verify physical arrival.
4. Claim the reservation.
5. Verify one linked WAITING ticket.
6. Observe the customer status update.
7. Sign in as an authorized counter operator.
8. Select an authorized compatible counter.
9. Invoke Call Next.
10. Verify CALLED status.
11. START within the authoritative deadline.
12. Verify IN_SERVICE status.
13. COMPLETE service.
14. Verify ticket COMPLETED.
15. Verify assignment COMPLETED.
16. Verify reservation FULFILLED.
17. Verify counter occupancy released.
18. Verify customer terminal status.

### Journey C: Phone-free walk-in

1. Sign in as authorized reception staff.
2. Admit a walk-in without phone or account.
3. Verify unique public display token.
4. Verify approved private handoff.
5. Verify WAITING status.
6. Call the customer on a compatible counter.
7. START.
8. COMPLETE.
9. Verify terminal status and released counter.

### Journey D: Authorized cancellation

1. Confirm an eligible reservation.
2. Access with VIEW authority.
3. Verify cancellation is not authorized.
4. Access with MANAGE authority.
5. Cancel the eligible reservation.
6. Verify CANCELLED status.
7. Verify unused quota released once.
8. Verify same-key replay.
9. Verify no invalid reopening after cutoff.

### Journey E: Missed call

1. Admit an eligible customer.
2. Invoke Call Next.
3. Preserve the original call deadline.
4. Allow the authoritative deadline to pass.
5. Verify START is rejected.
6. Verify system reconciliation.
7. Verify assignment MISSED.
8. Verify ticket SKIPPED.
9. Verify counter released.
10. Verify linked reservation remains CLAIMED
    where applicable.
11. Verify the interface does not offer
    unimplemented recovery behavior.

Do not shorten the approved two-minute
deadline for runtime verification.

Use approved deterministic clock control
for automated boundary tests.

### Journey F: Authorization and conflicts

Exercise representative:

- Unauthorized staff route.
- Unauthorized counter.
- Customer attempting staff operation.
- Invalid CSRF.
- Revoked authority.
- Capacity conflict.
- Duplicate submission.
- Occupied counter.
- No eligible customer.

Verify the browser-facing presentation
matches the authoritative result.

Do not claim a complete journey was
verified if a required step was omitted.

## 31. Mandatory restart and outage verification

Verify the final candidate preserves
committed state across application restart.

Include representative:

- Confirmed reservation.
- Claimed reservation.
- Waiting ticket.
- CALLED assignment.
- IN_SERVICE assignment.
- Completed assignment.
- Daily token allocation.
- Durable command outcomes.
- Required audit.
- Customer authority and revocation.

Verify original deadlines remain unchanged.

Staff may need to authenticate again
under the approved session model.

Do not claim in-memory staff sessions
must survive application restart.

Verify authorized customer status
can be re-established using the
approved durable authority mechanism.

Verify expired CALLED assignments are
reconciled according to existing rules.

Verify IN_SERVICE assignments remain
in service.

Do not automatically complete or
reassign physical service.

Simulate database outage only against
the isolated verification database.

Verify:

- Readiness 503/DOWN.
- Liveness 200/UP.
- Authenticated mutation returns the
  approved unavailable response.
- No false success.
- No unintended partial business effect.
- Customer/staff status presentation
  indicates unavailable or stale data.

Restore the same verification database.

Verify health recovery.

Verify committed state is preserved.

Verify a representative uncertain or
failed operation can be safely retried
using its original operation identity.

Verify successful replay does not
duplicate effects.

Do not implement advanced manual-outage
reconciliation.

That remains S04.

## 32. Mandatory security and quality review

Review the final candidate for:

- Broken access control.
- Insecure direct object references.
- CSRF regressions.
- Cross-site scripting.
- Unsafe HTML rendering.
- Credential exposure.
- Insecure browser storage.
- Sensitive caching.
- Unauthorized operation replay.
- Cross-establishment access.
- Duplicate submissions.
- Client-side lifecycle bypass.
- Deadline bypass.
- Incorrect quota accounting.
- Duplicate assignment.
- Incorrect fulfillment.
- Unsafe error disclosure.
- Audit transaction violations.
- SQL injection.
- Polling side effects.
- Unbounded polling retries.

Inspect new or changed dependencies
and runtime configuration.

Preserve previously accepted security
remediations.

Do not claim comprehensive penetration
testing or security certification.

If a material security issue requires
an unauthorized baseline change,
stop and request owner approval.

Fix in-scope defects and rerun the
applicable mandatory verification.

## 33. Explicitly excluded scope

Do not begin Prompt 15.

Do not implement S02:

- Verified-priority scheduling.
- Reservation preference scheduling.
- Ordinary bypass accounting.
- Fairness protection.
- Advanced mixed-mode ordering.
- Coordinated multi-counter dispatch.

Do not implement S03:

- Sequence-based booking.
- Opportunistic very-early service.
- Early voluntary conversion.
- Late-arrival recovery.
- Missed-turn return.
- Recovery progress and shared gate.
- Replacement-chain workflows.

Do not implement S04:

- Advanced counter disruption handling.
- Service interruption resolution.
- Supervisor corrections.
- Full session finalization.
- Offline reconciliation.
- Backup restoration workflow.

Do not implement S05:

- Policy replay and simulation.
- Comparative scheduling metrics.
- Synthetic scenario reports.

Do not implement S06:

- Public deployment.
- Production hosting changes.
- Release tagging.
- Final production TLS setup.

Do not introduce P1 or P2 features:

- Redis caching.
- SSE.
- ETA prediction.
- QR check-in.
- Public queue display.
- Payment integration.
- SMS or WhatsApp.
- Interactive simulation.
- Multi-tenancy expansion.

Do not introduce clinical triage,
medical records or real patient data.

Preserve all approved future P0
requirements and traceability.

## 34. Documentation and Codex evidence

Record Official Codex Prompt 14C verbatim.

Update existing Stage 3 evidence:

CODEX_PROMPTS.md
CODEX_USAGE.md
DECISION_LOG.md
STAGE_SUMMARY.md

Update the existing S01 readiness plan
and progress documentation.

Record:

- Owner authorization.
- Verified 14B baseline.
- Pending path preservation.
- C1-C8 traceability.
- Implemented routes and interfaces.
- Reused backend services.
- Authorization behavior.
- Customer authority behavior.
- Polling implementation.
- Idempotency handling.
- Actual tests executed.
- Actual browser verification.
- Runtime verification.
- Restart and outage results.
- Security findings.
- Corrective work.
- Deferred scope.
- Measurable effort.
- Revised remaining estimates.

Preserve historical evidence.

Append progress updates rather than
rewriting historical results.

Record actual Codex model, reasoning
effort and capabilities only where
observable.

Do not invent usage information.

Update README and applicable local
operating documentation with:

- Actual prerequisites.
- Actual startup commands.
- Required configuration variable names.
- Secure secret-generation instructions.
- Explicit FIFO fixture activation.
- Actual browser entry points.
- Staff bootstrap procedure.
- Customer booking demonstration.
- Receptionist demonstration.
- Counter operator demonstration.
- Missed-call behavior.
- Known limitations.
- Safe shutdown instructions.

Do not publish actual passwords,
private credentials or encryption keys.

If screenshots are captured, use
synthetic data and redact secrets.

Do not fabricate screenshots.

Do not represent conceptual wireframes
as implemented interface evidence.

Keep all changes unstaged and uncommitted.

## 35. Package completion criteria

14C is complete only when:

- Verified 14A behavior is preserved.
- Verified 14B behavior is preserved.
- Customer booking interface works.
- Private credential delivery works.
- Authorized customer status works.
- Eligible cancellation works.
- Receptionist workflows work.
- Phone-free admission works.
- Counter operator workflows work.
- Applicable supervisor/admin scope works.
- Current authorization is enforced.
- CSRF protection is verified.
- Sensitive data handling is verified.
- Polling is read-only and appropriate.
- Durable idempotency is preserved.
- Browser-facing errors are handled.
- Required integrated journeys pass.
- Mandatory concurrency gates pass.
- Full regression passes.
- Final artifact verification passes.
- Required runtime checks pass.
- Restart and outage checks pass.
- No unresolved material security blocker.
- Requirements and test traceability exist.
- Documentation and evidence are accurate.

Do not claim S01 has received final
engineering acceptance.

Prompt 15 remains a separate review
and owner authorization checkpoint.

Do not claim production release readiness.

## 36. Post-package delivery re-estimation

Compare actual progress against the
approved 15-hour working allocation.

Record measured durations and
remaining uncertainty.

Reconcile completed S01 packages:

14A.
14B.
14C.

Identify actual reusable components
available for subsequent slices.

Do not double-count previously assumed
reuse or savings.

Re-estimate:

- Remaining 14C work, if any.
- Prompt 15 review and closeout effort.
- S02 implementation and verification.
- S03 implementation and verification.
- S04 implementation and verification.
- S05 implementation and verification.
- S06 release and verification.
- Any remaining S00 closeout obligations.

Separate original approved allocations
from newly estimated remaining effort.

Do not automatically deduct planned
hours as if they were measured actuals.

Do not assume unmeasured effort is zero.

Calculate remaining delivery capacity
only from confirmed current availability
and explicitly stated assumptions.

Do not invent the owner's remaining
working schedule.

Preserve the submission deadline
of December 31, 2026, with the exact
cutoff time/timezone still unverified
unless new evidence establishes it.

Report optimistic, likely and
pessimistic remaining effort.

Identify remaining capacity shortfall
or contingency.

Do not silently remove P0 requirements
or mandatory release gates.

Recommend changes for owner review.

Do not implement future slices while
performing this re-estimation.

## 37. Final repository safeguards

Verify:

- Current branch remains
  feature/s01-booking-service-lifecycle.
- HEAD remains at the approved SHA.
- Local main remains unchanged.
- Remote main remains unchanged.
- Both original S00 feature references
  remain preserved.
- Verified 14A and 14B behavior is preserved.
- Historical planning content is preserved.
- Git index remains empty.
- All changes remain unstaged.
- No unauthorized dependency changes.
- No unrelated files modified.
- No real credentials intended for publication.
- No generated build outputs intended
  for publication.
- git diff --check passes.

Verify research PDF SHA-256:

d8d08acdc0eb4ebf271df4da3790ad0f9f947fc76a9c06f765b1cefd22c43d98

Remove temporary verification credentials.

Clean up only verified task-owned
containers and networks where safe.

Preserve all existing volumes and images.

Preserve unrelated Expense Tracker
resources.

Report incomplete cleanup if any.

## 38. Required final verdict

Return exactly one primary verdict:

S01_14C_IMPLEMENTED_AND_VERIFIED

S01_14C_IMPLEMENTATION_INCOMPLETE

S01_14C_VERIFICATION_BLOCKED

S01_14C_REQUIRES_OWNER_DECISION

Base the verdict on actual results.

Do not select the successful verdict
while mandatory verification remains
incomplete.

## 39. Required execution report

A. Executive summary and verdict.

B. Repository baseline and preservation.

C. Requirements and acceptance traceability.

D. Implemented workstreams C1-C8.

E. Actual page and route inventory.

F. Customer booking and credential delivery.

G. Private status and cancellation.

H. Receptionist and phone-free workflows.

I. Counter operator and deadline presentation.

J. Supervisor and administrative scope.

K. Polling and idempotent form behavior.

L. Authorization and interface security.

M. MVC and integration verification.

N. Actual browser and JavaScript verification.

O. Concurrency and regression verification.

P. Artifact and Compose verification.

Q. Integrated runtime journeys.

R. Restart and database outage verification.

S. Security review and corrective findings.

T. Exact changed-file summary.

U. Documentation and Codex evidence.

V. Actual effort and revised delivery estimates.

W. Final repository state.

X. Remaining limitations and deferred scope.

Y. Recommended next owner authorization.

Include actual commands, test counts,
coverage counters, artifact identities
and verification durations.

Distinguish implemented, verified,
deferred and blocked work.

Identify any required owner-side
browser verification explicitly.

## 40. Mandatory stop condition

Do not stage.
Do not commit.
Do not push.
Do not merge.
Do not rebase.
Do not force-push.
Do not create or switch branches.
Do not modify main.
Do not deploy.
Do not begin Prompt 15.
Do not implement S02-S06.

Stop after completing the authorized
implementation, verification,
documentation and execution report.
````

## Official Prompt 15 · Final engineering acceptance and publication review

```text
# OFFICIAL CODEX PROMPT 15

Project: QueueNexus
Tagline: Less Waiting. Fairer Queues. Smarter Service.
Challenge: GeeksforGeeks × OpenAI Codex
Stage: 03 — Build
Slice: S01 — Booking and Service Lifecycle
Task: Final Engineering Acceptance and Publication Review
Mode: Engineering review, authorized defect remediation,
      verification and documentation
Working allocation: 4 productive hours

## 1. Objective

Perform the consolidated final engineering review
of the complete S01 implementation delivered
through Packages 14A, 14A.1, 14B and 14C.

Establish whether the exact current candidate is:

- Correct against approved S01 requirements.
- Secure against identified application threats.
- Transactionally consistent.
- Concurrency-safe.
- Repeat-safe.
- Auditable.
- Maintainable.
- Reproducible.
- Browser-operable.
- Ready for controlled Git publication.

Inspect actual source code, configuration,
migrations, tests, templates, JavaScript,
documentation and recorded verification artifacts.

Do not merely summarize earlier execution reports.

Resolve confirmed in-scope defects.

Rerun applicable mandatory verification.

Prepare publication readiness evidence without
actually staging, committing or publishing.

Do not implement S02-S06.

## 2. Explicit owner authorization

The owner states:

"I accept the final Package 14C verification report.
I authorize Official Codex Prompt 15 — S01 Final
Engineering Acceptance and Publication Review,
with the proposed 4-hour working allocation.

Review the complete 14A–14C implementation and
all 55 pending paths on
feature/s01-booking-service-lifecycle.

Verify requirements traceability, architecture,
security, concurrency, idempotency, audit,
browser behavior, test evidence, artifact
integrity and publication readiness.

Resolve confirmed in-scope defects and rerun
applicable mandatory verification.

Preserve all approved P0 requirements and
historical evidence.

Review the proposed 80/110/161-hour remaining
forecast without automatically changing approved
allocations.

Do not stage, commit, push, merge, deploy or
begin S02-S06 without separate approval."

Do not expand this authorization.

## 3. Review operating principles

This is a review-first task.

Use a risk-based engineering approach.

Prioritize:

1. Security and private data protection.
2. Business invariant correctness.
3. Transactional consistency.
4. Concurrency and idempotency.
5. Lifecycle and deadline correctness.
6. Regression and runtime durability.
7. Publication safety.
8. Maintainability and documentation.

Inspect the entire pending candidate.

Do not limit review to changed lines alone
where surrounding code affects correctness.

Do not introduce speculative refactoring.

Do not rewrite working components merely
to improve personal coding preferences.

Do not introduce new dependencies without
a demonstrated approved requirement.

Do not chase arbitrary coverage percentages.

Do not manufacture findings to demonstrate
review activity.

Distinguish confirmed defects from possible
risks, recommendations and deferred scope.

Do not reduce mandatory verification to
fit the four-hour allocation.

If additional effort is required, report it.

## 4. Repository baseline

Repository:

/home/stpl/Desktop/gfgXcodex/queuenexus

Expected active branch:

feature/s01-booking-service-lifecycle

Expected HEAD, local main and remote main:

e098b3c7367500b9e9a5fed20fecf8ceb19d6f67

Approved committed S00 tree:

68ab18fa446f0bc84eb1b04863c2853234b37b47

Original local S00 feature commit:

8dcd22ac81fca232488b026f3acc7374cca1b931

Last verified remote S00 feature commit:

d7d3e353ce02088796e445c0b7995d0ea38603be

Expected pending paths:

55.

Expected staged changes:

0.

The complete S01 implementation is currently
present in the working tree.

HEAD alone does not identify the S01 candidate.

Inspect:

- Current branch.
- HEAD.
- Local main.
- Remote main.
- Both S00 feature references.
- Git index.
- Tracked modifications.
- Untracked files.
- Deleted files, if any.
- Pending path inventory.
- Git diff whitespace validation.

Use read-only remote verification where
appropriate.

Do not fetch, pull or alter refs unnecessarily.

If remote verification is unavailable,
report the exact limitation.

If unexpected repository changes are found,
stop affected work and request clarification.

Do not discard any existing changes.

## 5. Candidate fingerprint and preservation

Before reviewing or modifying files:

Recover the exact final 14C changed-file
inventory from recorded evidence.

Compare it with the actual working tree.

Record each pending path and its status.

Calculate SHA-256 hashes for applicable
tracked and untracked candidate files.

Create a deterministic candidate manifest
using sorted repository-relative paths,
file status and content hashes.

Include relevant file modes and deletions
where applicable.

Distinguish:

- Product source candidate.
- Build and runtime configuration.
- Tests and verification scripts.
- Documentation and historical evidence.

Do not rely only on git diff because
untracked files may contain implementation.

Do not write sensitive file contents
into the manifest.

Avoid self-referential evidence hashes.

Keep temporary manifests outside the
publishable working tree where appropriate.

Record the final product candidate
fingerprint after authorized remediation.

Verify research PDF SHA-256:

d8d08acdc0eb4ebf271df4da3790ad0f9f947fc76a9c06f765b1cefd22c43d98

Preserve the five existing planning
and evidence histories.

Do not rewrite historical execution results.

## 6. Source-of-truth inspection

Read actual repository documents:

- AGENTS.md.
- README.md.
- Product vision.
- Problem statement.
- Requirements.
- User stories.
- MVP scope.
- Acceptance criteria.
- Architecture.
- Engineering design.
- API contracts.
- Authorization matrix.
- State-transition specifications.
- Transaction and concurrency design.
- Customer credential design.
- Testing strategy.
- Implementation backlog.
- S01 readiness plan.
- Stage 3 decision log.
- Stage 3 prompt history.
- Stage 3 usage evidence.
- Stage 3 summary.

Locate actual paths.

Reconcile applicable approved decisions:

D01-D06.
P01-P09.
C01-C02.
ED01-ED15.
S01-D01-D04.

Inspect the recorded reports for:

Prompt 14A.
Prompt 14A.1.
Prompt 14B.
Prompt 14C.

Do not invent requirements or identifiers.

Do not silently resolve contradictions
by changing approved policy.

Preserve accepted owner decisions,
including the explicitly accepted 14A
authorization behavior.

If a material unresolved contradiction
remains, report exact source locations,
implemented behavior and required decision.

## 7. Accepted historical verification baseline

Package 14A:

4 unit tests.
26 integration tests.
30 total tests.
Zero failures, errors or skips.
85.35 percent line coverage.
70.39 percent branch coverage.

Package 14B:

7 unit tests.
34 integration tests.
41 total tests.
Zero failures, errors or skips.
87.51 percent line coverage.
74.90 percent branch coverage.

Package 14C:

7 unit tests.
36 integration tests.
43 total tests.
Zero failures, errors or skips.

Final line coverage:

1270 covered.
166 missed.
1436 total.
88.44 percent.

Final branch coverage:

400 covered.
143 missed.
543 total.
73.66 percent.

Pure FIFO package:

10/10 lines.
12/12 branches.

Final Maven verification:

1 minute 4 seconds.

Actual Chrome version:

151.

Chrome and isolated Compose verification:

229.10 seconds.

Compose build:

57.64 seconds.

Packaged JDBC driver:

Connector/J 26.10.0.

MySQL SQL version:

8.4.13.

Verified patched server/client package:

8.4.13.1.

Recover exact final artifact identities
from actual evidence.

These are historical results.

Do not represent them as newly executed
Prompt 15 verification.

## 8. R1 — Repository and evidence integrity

Review all 55 pending paths.

Classify each path:

- Production Java source.
- Persistence migration.
- Security configuration.
- MVC controller.
- REST adapter.
- Thymeleaf template.
- JavaScript or CSS.
- Automated test.
- Browser verification script.
- Build/runtime configuration.
- Product documentation.
- Planning or challenge evidence.
- Other.

Inspect actual file content.

For every path, record:

- Purpose.
- Applicable package.
- Relevant review outcome.
- Confirmed finding, if any.
- Publication disposition.

Do not mark a path reviewed merely
because its filename was listed.

Check that the actual implementation
matches the reported 14A-14C scope.

Identify unexpected generated files,
temporary credentials or local artifacts.

Preserve original evidence and research.

## 9. R2 — Requirements traceability

Construct or reconcile the final
S01 traceability matrix.

For each applicable approved requirement:

- Actual requirement identifier.
- Applicable acceptance criterion.
- Approved decision or business rule.
- Implementing component.
- Verification test or runtime evidence.
- Current status.
- Remaining limitation.

Use statuses:

IMPLEMENTED_AND_VERIFIED.
IMPLEMENTED_WITH_LIMITATION.
IMPLEMENTED_VERIFICATION_MISSING.
DEFERRED_APPROVED.
NOT_APPLICABLE_TO_S01.
DEFECT_CONFIRMED.
OWNER_DECISION_REQUIRED.

Review A1-A7, B1-B8 and C1-C8
against actual implementation.

Verify the S01 vertical slice includes:

- Anonymous time-window booking.
- Advisory availability.
- Atomic confirmation.
- Durable quota accounting.
- Secure customer authority.
- Private credential delivery.
- Authorized cancellation.
- Staff-assisted booking.
- Verified physical arrival.
- Phone-free walk-in admission.
- Durable ticket identity.
- Compatible FIFO counter selection.
- Atomic assignment.
- START and COMPLETE.
- Reservation fulfillment.
- System MISS reconciliation.
- Customer and staff browser interfaces.

Do not mark future P0 requirements
as implemented.

Ensure all deferred P0 requirements
remain visible in the backlog.

## 10. R3 — Architecture and maintainability

Review actual package boundaries.

Inspect:

- Domain model.
- Application services.
- Persistence repositories.
- Transaction boundaries.
- Security integration.
- REST adapters.
- MVC controllers.
- View models.
- Templates and JavaScript.
- Configuration.
- Scheduling implementation.

Verify:

- Modular monolith architecture retained.
- Shared application services.
- No duplicate business logic in controllers.
- No browser-authoritative lifecycle decisions.
- No scheduling rules duplicated in JavaScript.
- Clear repository ownership.
- Parameterized SQL.
- Appropriate DTO boundaries.
- Consistent exception mapping.
- No inappropriate entity exposure.
- Existing datasource and transaction manager.
- No accidental external I/O inside transactions.

Inspect excessive complexity and duplication
where they create actual correctness or
maintenance risks.

Record recommendations without performing
unnecessary broad refactoring.

## 11. R3 — Persistence and migration review

Inspect actual Flyway V1-V4 migrations.

Verify previously approved migrations
were not silently modified.

Review:

- Foreign keys.
- Unique constraints.
- Nullability.
- Binary UUID storage.
- Durable command outcome constraints.
- Reservation quota accounting.
- Daily token uniqueness.
- Queue and eligibility sequencing.
- Claim history.
- Active assignment uniqueness.
- Customer authority persistence.
- Encrypted delivery persistence.
- Required audit records.

Inspect generated-column constraints
where used for active assignments.

Verify database constraints complement
application-level validation.

Inspect JPA/JDBC transaction integration.

Check for stale persistence context
risks and conflicting aggregate ownership.

Inspect schema validation configuration.

Verify Flyway remains the migration
authority.

Do not introduce destructive migrations.

If a confirmed defect requires a schema
change, use an additive migration only
when authorized by existing requirements.

Verify clean and populated upgrades
for any such change.

## 12. R3 — Scheduling isolation

Inspect S01-D03 implementation.

Verify:

- FIFO requires explicit fixture activation.
- ARRIVAL_AWARE_FAIR configuration preserved.
- FIFO is not silently activated in production.
- Compatible counter selection is deterministic.
- Eligibility ordering is stable.
- Numeric sequence tie-breaking is correct.
- Absent or ineligible tickets are excluded.
- SKIPPED tickets are not normally dispatched.
- Browser does not select arbitrary customers.

Inspect the pure FIFO implementation.

Confirm that its reported 100 percent
coverage applies to the actual FIFO package.

Do not describe this as complete coverage
of the future scheduling engine.

Identify reusable domain boundaries
for S02 without implementing S02.

Do not add priority, reservation preference,
fairness protection or coordinated dispatch.

## 13. R4 — Authorization review

Inspect actual Spring Security configuration,
filters, application services and resource
authorization checks.

Review the effective authorization matrix
for:

- Anonymous customer.
- VIEW authority.
- MANAGE authority.
- Receptionist.
- Counter operator.
- Supervisor.
- Administrator.
- System-only operations.

Preserve accepted 14A behavior:

Ordinary assisted booking requires
current receptionist authority.

Supervisor-only ordinary assisted booking
remains denied.

A supervisor with current receptionist
authority may perform the operation.

Preserve accepted 14B and 14C authorization.

Verify:

- Current staff account status.
- Current roles.
- Current establishment membership.
- Current counter grants.
- Authorization before idempotent replay.
- Cross-establishment isolation.
- Resource-specific access.
- Customer/staff context separation.
- Administrator-only operational denial.
- Supervisor/admin read-view scoping.
- System-only MISS.

Do not infer authority from role names.

Do not treat role-aware navigation as
sufficient access control.

Inspect direct API access independently
from browser page visibility.

If approved documents remain inconsistent
with accepted behavior, identify the
contradiction rather than silently
expanding permissions.

## 14. R4 — Customer credential security

Inspect the actual credential implementation.

Verify:

- SecureRandom generation.
- Approved entropy.
- Opaque booking reference.
- Separate internal UUID and numeric sequence.
- Separate VIEW and MANAGE scopes.
- Appropriate hashing.
- Durable anonymous context.
- Current authority checks.
- Revocation and replacement.
- Expected version validation.
- Exclusive delivery expiry.
- Authorized original delivery replay.

Inspect AES-GCM implementation:

- Approved key size.
- Nonce generation.
- Authentication tag.
- Associated authenticated data.
- Key configuration.
- Version binding.
- Tamper rejection.
- Fail-closed behavior.

Verify expired or revoked credentials
cannot be resurrected through replay.

Verify public references do not grant
private customer authority.

Inspect potential credential leakage in:

- URLs.
- HTML.
- JavaScript.
- Browser storage.
- Logs.
- Audit.
- Exceptions.
- Test output.
- Documentation.
- Temporary files.
- Container configuration.

Distinguish legitimate authorized delivery
from unintended credential disclosure.

Do not reproduce real credential values
in review evidence.

## 15. R4 — Browser security

Inspect final 14C browser implementation.

Review:

- CSRF protection.
- Session fixation.
- Idle and absolute expiration.
- Logout.
- Cookie attributes.
- HTTPS-dependent Secure behavior.
- Content Security Policy.
- Safe Thymeleaf escaping.
- Safe JavaScript DOM updates.
- No-store responses.
- Sensitive form handling.
- Private receipt authorization.
- Error response sanitization.

Review the 14C CSP correction:

connect-src 'self'

Verify it enables necessary same-origin
requests without introducing unnecessary
external connections.

Confirm script restrictions and CSRF
controls remain effective.

Inspect inline scripts, event handlers,
unsafe HTML insertion and external assets.

Do not weaken CSP to simplify review.

Verify local development security
exceptions are not silently enabled
in production configuration.

Do not claim production TLS has been
verified when it remains an S06 task.

## 16. R4 — Abuse controls

Inspect applicable implemented P05 controls.

Review:

- Anonymous booking limits.
- Same-service/business-date constraints.
- Booking horizon.
- Rate limits.
- Staff login throttling.
- Credential recovery throttling.
- Current authorization.
- Authorized staff exceptions, if implemented.

Verify durable business limits do not
depend solely on in-memory throttling.

Identify explicitly accepted single-instance
limitations.

Do not claim anonymous browser context
identifies a unique human being.

Do not introduce Redis or distributed
rate limiting.

Do not implement future replacement-chain
or recovery rules in this review.

## 17. R4 — Transaction and concurrency review

Inspect every applicable S01 mutation.

Verify the approved establishment
coordination protocol is used.

Inspect:

- Lock acquisition order.
- READ COMMITTED configuration.
- Authoritative time after coordination lock.
- Resource revalidation after locking.
- Transaction boundaries.
- Deadlock and timeout handling.
- Fresh transaction retry behavior.
- Rollback semantics.
- Audit participation.
- Durable command outcome persistence.

Review representative contested operations:

- Final quota confirmation.
- Duplicate booking.
- Cancellation versus claim.
- Claim versus expiry.
- Duplicate check-in.
- Duplicate walk-in admission.
- Concurrent Call Next.
- Active counter assignment.
- Active ticket assignment.
- START versus MISS.
- Duplicate COMPLETE.

Verify the application does not rely
on JVM synchronization alone for
database business invariants.

Verify no transaction remains open
during physical service.

Inspect whether new browser adapters
bypass the approved command protocol.

Review actual integration test assertions
and transaction separation.

Do not assume a concurrent test proves
a race was exercised merely because
multiple threads were created.

## 18. R4 — Idempotency review

Inspect durable operation handling.

Verify:

- Approved operation identity.
- Establishment and actor scope.
- Operation-type scope.
- Canonical request fingerprint.
- Same-key same-intent replay.
- Changed-request conflict.
- Authorization before replay.
- Atomic business mutation and outcome.
- Safe retry after rollback.
- Safe retry after uncertain response.
- Durable constraints beyond replay retention.

Review browser operation identity handling.

Verify same-intent retry retains the
original operation identity.

Verify changed business intent does
not silently reuse an incompatible key.

Verify a lost response cannot cause
automatic duplicate booking, ticket
allocation, quota release or fulfillment.

Inspect successful credential replay
and replacement independently.

Do not claim unlimited exactly-once
execution.

Record actual retention limitations.

## 19. R4 — Lifecycle and deadline review

Review actual state transitions.

Reservation:

CONFIRMED.
CLAIMED.
FULFILLED.
CANCELLED.
EXPIRED.

Ticket:

WAITING.
CALLED.
IN_SERVICE.
COMPLETED.
SKIPPED.

Assignment:

CALLED.
IN_SERVICE.
COMPLETED.
MISSED.

Use the actual implemented state model.

Verify:

- Valid confirmation consumes quota once.
- Normal check-in preserves consumed quota.
- Eligible cancellation releases unused
  quota at most once.
- Expiry does not reopen closed inventory.
- Walk-in admission does not consume
  reservation quota.
- Claim creates at most one valid live ticket.
- Call Next creates at most one active
  assignment per counter and ticket.
- START requires current authorization.
- START before the exclusive deadline
  is valid subject to other invariants.
- START at or after the deadline is rejected.
- MISS is repeat-safe.
- MISS releases counter occupancy.
- MISS preserves the claimed reservation.
- MISS preserves original ticket identity.
- COMPLETE fulfills the reservation once.
- COMPLETE releases counter occupancy.

Inspect scheduler reconciliation.

Verify scheduler lag does not extend
the authoritative deadline.

Verify restart does not reset deadlines.

Verify in-service work is not automatically
completed or reassigned.

Do not implement missed-turn return,
late recovery or supervisor correction.

## 20. R4 — Audit and observability

Inspect required audit persistence.

Verify applicable records include:

- Actor.
- Role.
- Establishment.
- Action.
- Target.
- Relevant state change.
- Authoritative timestamp.
- Reason where required.
- Correlation identifier.
- Operation identity.

Verify required audit writes participate
in the same transaction as the mutation.

Inspect audit failure rollback tests.

Verify replay does not duplicate
business audit effects.

Inspect application logs for:

- Raw passwords.
- Raw customer credentials.
- Session cookies.
- Authorization headers.
- Encryption keys.
- Sensitive request payloads.
- Unnecessary private identifiers.

Verify denied actions and failures
are represented safely.

Review actuator exposure.

Verify readiness and liveness remain
distinct during database failure.

Do not claim tamper-proof auditing
or regulatory compliance.

## 21. R5 — Test quality review

Inspect actual test source and assertions.

Review the historical 43-test baseline.

Verify previous S00, 14A and 14B tests
were not removed or weakened.

Check:

- Meaningful assertions.
- Negative authorization cases.
- Actual database behavior.
- Transaction separation.
- Race synchronization.
- Deterministic clock usage.
- Deadline boundaries.
- Audit rollback.
- Encryption failure rollback.
- Credential revocation.
- Idempotency conflict.
- Restart persistence.
- Database outage handling.

Inspect test isolation.

Verify real MySQL Testcontainers
remain in use.

Verify Ryuk is enabled.

Identify disabled tests, ignored tests,
conditional skips or weakened assertions.

Inspect browser verification scripts.

Verify they exercise actual pages,
JavaScript and backend behavior rather
than mocked success responses.

Do not treat test count alone as
evidence of complete coverage.

## 22. R5 — Coverage gap analysis

Review actual JaCoCo reports.

Historical 14B:

87.51 percent line coverage.
74.90 percent branch coverage.

Historical 14C:

88.44 percent line coverage.
73.66 percent branch coverage.

Branch coverage declined by 1.24
percentage points.

Inspect uncovered branches by class
and relevant method.

Prioritize uncovered paths involving:

- Authorization denial.
- Customer credential scope.
- Revocation.
- Deadline boundaries.
- Quota accounting.
- Transaction rollback.
- Idempotency conflicts.
- Database failure.
- Unsafe error disclosure.
- Invalid lifecycle transitions.

Distinguish:

- Critical unverified behavior.
- Existing verification outside JaCoCo.
- Defensive branches.
- Framework/generated behavior.
- Low-risk presentation logic.
- Approved deferred behavior.

Add focused tests for confirmed
material verification gaps.

Do not add meaningless tests solely
to increase a percentage.

Record justified remaining gaps.

Do not confuse FIFO coverage with
future arrival-aware engine coverage.

## 23. R6 — Integrated browser review

Inspect actual implemented page inventory.

Review:

- Public landing and booking.
- Availability.
- Confirmation.
- Private credential delivery.
- Private status.
- Authorized cancellation.
- Staff login.
- Receptionist workspace.
- Assisted booking.
- Verified arrival.
- Phone-free walk-in.
- Private handoff.
- Counter operator workspace.
- Applicable supervisor/admin views.

Verify visible actions correspond to
implemented and authorized behavior.

Inspect:

- Form labels.
- Validation messages.
- Keyboard accessibility.
- Responsive layouts.
- Status clarity.
- Safe error presentation.
- Stale-data indication.
- Loading behavior.
- Duplicate submission protection.
- Session expiry handling.

Verify polling is read-only.

Verify applicable customer polling:

10 seconds by default.

Verify applicable staff polling:

5 seconds by default.

Inspect hidden-page handling, bounded
backoff, overlapping requests and
out-of-order response handling.

Verify terminal customer polling stops
where appropriate.

Verify browser refresh does not repeat
a business mutation.

Verify no unsupported ETA or guaranteed
waiting-time claims.

Verify SKIPPED status does not advertise
unimplemented missed-turn recovery.

Do not introduce major visual redesign.

## 24. R6 — Manual and visual limitations

The accepted 14C report established:

- Actual Chrome 151 execution.
- Desktop and mobile viewport verification.
- Real JavaScript execution.
- Integrated browser journeys.

It did not establish:

- Physical printing.
- Owner-performed manual visual review.

Inspect printable receipt rendering,
print-specific styles and authorized
handoff behavior.

If supported, inspect actual rendered
pages or sanitized screenshots.

Do not claim a physical printer was used.

Do not claim owner manual review occurred.

Determine whether any remaining manual
check is an approved mandatory S01 gate.

If mandatory, report the exact owner
action required before final acceptance.

Otherwise record it as a non-blocking
limitation with justification.

Do not silently waive mandatory checks.

## 25. Finding classification

Assign a stable review finding ID.

For each confirmed finding, record:

- Finding ID.
- Severity.
- Affected requirement.
- File and line location.
- Observed behavior.
- Expected behavior.
- Reproduction or supporting evidence.
- Impact.
- Recommended remediation.
- Resolution status.
- Verification evidence.

Severity:

CRITICAL:
Credential compromise, unauthorized
privileged access, severe data integrity
failure or equivalent release-blocking issue.

HIGH:
Material business invariant, security,
concurrency, durability or lifecycle failure.

MEDIUM:
Meaningful correctness, reliability,
maintainability or usability issue.

LOW:
Minor non-blocking quality issue.

INFORMATIONAL:
Observation, recommendation or limitation.

Do not assign severity solely from
a static scanner label.

Separate confirmed findings from
unverified hypotheses.

Do not suppress findings because
the existing test suite passed.

## 26. Authorized remediation rules

The owner authorizes confirmed
in-scope S01 defect remediation.

Before modifying code:

- Establish the defect.
- Identify the applicable approved rule.
- Identify affected components.
- Define focused regression verification.

Prefer minimal, maintainable fixes.

Preserve accepted authorization policy.

Preserve existing architecture.

Preserve all approved P0 requirements.

Do not add unrelated features.

Do not introduce speculative optimizations.

Do not expand the implementation into
future slices.

For material policy ambiguity or
unauthorized architectural changes:

Stop affected work.

Present the exact issue and options.

Request owner approval.

Record before/after evidence for
each corrected finding.

Do not conceal defects discovered
during review.

## 27. Verification environment safeguards

Inspect actual Java, Maven and Docker
configuration before execution.

Previously verified environment:

Java 21.0.12.1.
Maven 3.9.14.
Maven Wrapper 3.3.4.
Docker Desktop context desktop-linux.

Previously verified socket:

unix://${HOME}/.docker/desktop/docker.sock

Previously used:

DOCKER_HOST="unix://${HOME}/.docker/desktop/docker.sock"

TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE=/var/run/docker.sock

Use only if still appropriate.

Verify:

- Docker client/server connectivity.
- Intended Docker socket.
- /_ping.
- /version.
- Available memory.
- Available disk.
- Existing containers and volumes.

Docker Desktop's previous HTTP 500
root cause remains unresolved.

Run Docker-intensive workloads
sequentially.

Use bounded execution timeouts.

Do not restart Docker Desktop repeatedly.

Do not prune.

Do not factory-reset.

Do not delete unrelated resources.

If the environment becomes unavailable,
report the exact blocked verification.

## 28. Mandatory final Maven verification

Inspect the actual final candidate.

Identify and unset the three external
database overrides used by the existing
verification configuration.

Do not invent variable names.

Use the verified Java 21 runtime.

Run focused tests for corrected findings.

Then execute:

TZ=UTC ./mvnw -B -ntp clean verify

Use real MySQL Testcontainers.

Keep Ryuk enabled.

Inspect actual Surefire, Failsafe and
JaCoCo reports.

Record:

- Unit tests.
- Integration tests.
- Total tests.
- Failures.
- Errors.
- Skipped tests.
- Maven duration.
- Covered/missed/total lines.
- Covered/missed/total branches.
- Coverage percentages.
- FIFO package coverage.
- Build conclusion.

Do not reuse historical counts as
new verification results.

Do not skip mandatory tests.

If final product source changes after
verification, rerun applicable tests
and final mandatory verification.

Documentation-only evidence updates
must be distinguished from product
candidate changes.

## 29. Mandatory final artifact verification

Recover final 14C artifact identities
from recorded evidence.

Establish the exact Prompt 15 candidate
artifact provenance.

After successful Maven verification,
build the final Compose candidate.

Record:

- Host Maven JAR SHA-256.
- In-container JAR SHA-256.
- Application image ID.
- Application image size.
- Runtime UID:GID.
- Compose build duration.
- Packaged Connector/J identity.
- MySQL image ID and digest.
- MySQL SQL version.
- Actual installed server/client
  package provenance.

Verify the host and container JAR
checksums match.

Verify Connector/J 26.10.0 remains
the sole packaged MySQL JDBC driver.

Preserve SEC-01 remediation.

Verify patched MySQL package identity.

Do not infer RPM patch identity
from SQL version alone.

Inspect packaged frontend assets.

Verify no temporary credentials or
development secrets were packaged.

Avoid the previously stalled docker cp
verification approach.

Do not claim byte-for-byte reproducible
builds unless independently demonstrated.

## 30. Mandatory integrated runtime verification

Reuse the actual 14C browser verification
approach and existing scripts.

Exercise the final reviewed candidate.

Verify applicable journeys:

A. Anonymous reservation and private
   credential delivery.

B. Verified reception check-in through
   Call Next, START and COMPLETE.

C. Phone-free walk-in and service completion.

D. VIEW versus MANAGE cancellation authority.

E. Missed-call reconciliation at the
   original exclusive two-minute deadline.

F. Authorization failures and conflicts.

G. Same-intent retry after lost response.

H. Application restart durability.

I. Database outage and recovery.

Use actual Chrome execution where
the previously verified environment
remains available.

Do not replace actual browser execution
with mocked HTTP success responses.

Reuse consolidated runtime verification
rather than duplicating equivalent runs.

Record actual steps and assertions.

Verify the isolated FIFO fixture remains
explicitly selected.

Verify the full two-minute runtime
deadline is preserved.

Do not shorten the business deadline
to accelerate verification.

## 31. Restart and outage verification

Review historical 14A-14C durability
evidence and execute the final applicable
runtime checks.

Verify restart preserves:

- Confirmed reservations.
- Claimed reservations.
- Waiting tickets.
- Active assignments.
- Original call deadlines.
- In-service work.
- Durable operation outcomes.
- Customer authority and revocation.
- Quota accounting.
- Required audit.

Verify expired CALLED assignments
reconcile correctly.

Verify one miss is recorded.

Verify no automatic service completion.

During isolated database outage verify:

Readiness: 503/DOWN.
Liveness: 200/UP.

Verify authenticated mutation failure
uses the approved unavailable response.

Preserve the 14B staff session filter
correction.

Verify no false success or partial
business effect.

Restore the same verification database.

Verify health recovery.

Verify committed state remains intact.

Verify original operation identity
can be safely retried.

Do not implement S04 manual-outage
reconciliation.

## 32. R7 — Publication safety review

Inspect the complete proposed
publication inventory.

Include tracked and untracked files.

Review:

- Source files.
- Tests.
- Migrations.
- Templates.
- JavaScript.
- Configuration.
- README.
- AGENTS.md.
- Planning documents.
- Challenge evidence.
- Research files.
- Verification scripts.

Check for:

- Real passwords.
- Private credentials.
- Encryption keys.
- API tokens.
- Session values.
- Personal access tokens.
- Environment files.
- Database dumps.
- Real customer information.
- Employer confidential information.
- Machine-specific sensitive data.
- Generated build outputs.
- Temporary browser profiles.
- Unredacted screenshots.
- Sensitive test logs.

Use appropriate available secret
inspection methods.

Do not print discovered secret values.

Do not claim a comprehensive security
scan unless actually executed.

Review .gitignore behavior.

Identify paths that must not be published.

Do not delete unexpected files without
establishing their ownership and purpose.

If a secret may already exist in
published history, report it and
recommend appropriate rotation and
owner-approved remediation.

Do not rewrite Git history.

## 33. R7 — Documentation review

Review README and applicable
operating documentation.

Verify instructions match actual code.

Check:

- Java prerequisites.
- Maven wrapper usage.
- Docker requirements.
- Environment variable names.
- Secure secret generation.
- Staff bootstrap.
- Explicit FIFO fixture activation.
- Actual application entry points.
- Customer booking workflow.
- Receptionist workflow.
- Counter operator workflow.
- Private credential handling.
- Missed-call behavior.
- Safe shutdown.
- Known limitations.

Verify examples do not contain
real secrets.

Verify commands do not unnecessarily
delete persistent volumes.

Verify local startup is reproducible
from the documented configuration.

Do not claim production deployment.

Do not claim advanced scheduling
is implemented.

Preserve the synthetic diagnostic
centre demonstration framing.

Do not claim medical triage capability.

## 34. R7 — Proposed Git publication plan

Prepare a publication plan only.

Do not execute it.

Recommend a coherent commit structure.

Consider whether a single integrated
S01 commit or multiple independently
reviewable commits is safer.

For each proposed commit provide:

- Purpose.
- Proposed commit message.
- Exact file inventory.
- Dependency ordering.
- Verification implications.

Do not fabricate intermediate
historical commits.

Do not imply each earlier package
was independently committed.

If splitting commits would create
non-buildable intermediate states,
recommend a single coherent commit.

Identify proposed branch push target.

Recommend exact-SHA remote CI
verification after publication.

Keep merge authorization separate.

Account for the earlier S00
merge/revert complications.

Do not stage, commit or push.

Do not create a pull request.

Do not merge.

## 35. R8 — Delivery forecast review

Approved S01 allocation:

14A: 25 productive hours.
14B: 13 productive hours.
14C: 15 productive hours.

Total: 53 productive hours.

Approved overall risk-bearing forecast:

163 productive hours.

Newly approved Prompt 15 working
allocation:

4 productive hours.

Do not automatically add or subtract
this allocation from the approved
overall forecast.

Reconcile its actual treatment in
the remaining-work estimate.

Proposed remaining estimate before
Prompt 15:

Optimistic: 80 productive hours.
Likely: 110 productive hours.
Pessimistic: 161 productive hours.

Including Prompt 15:

Optimistic: 2 hours.
Likely: 4 hours.
Pessimistic: 7 hours.

Inspect the actual estimate breakdown
recorded by Prompt 14C.

Do not invent missing per-slice estimates.

Review remaining work for:

- Prompt 15.
- S01 publication and remote CI.
- S02.
- S03.
- S04.
- S05.
- S06.
- Remaining S00 closeout obligations.
- Formal challenge-stage closeouts,
  where not already included.

Identify omissions and double counting.

Do not count planned allocation as
measured effort.

Do not assume unmeasured human effort
was zero.

Record observable Codex execution,
build and test durations separately.

Identify reusable components only
where actual source supports reuse.

Do not double-count previous savings.

Return revised remaining estimates
after Prompt 15.

Keep approved allocations unchanged
unless the owner separately approves
a revision.

## 36. R8 — Capacity and delivery risks

Submission deadline:

December 31, 2026.

Exact cutoff time and timezone
remain unconfirmed.

Current owner availability remains
unconfirmed.

Earlier availability assumptions:

7 gross hours per weekday.
6 gross hours per weekend day.
80 percent productive efficiency.

Treat these as historical assumptions,
not newly confirmed availability.

If calculating remaining capacity:

- Use the actual current date.
- Count remaining weekdays/weekends.
- State whether today is included.
- State whether December 31 is included.
- Account for unconfirmed cutoff.
- Separate gross and productive hours.
- Present assumptions explicitly.

Do not assume the full submission
day is available.

Do not silently remove approved P0
requirements to fit capacity.

Identify remaining risks:

- Scheduling engine complexity.
- Recovery policy complexity.
- Operational correction complexity.
- Replay and metric validity.
- Deployment and TLS.
- Backup restoration.
- Remote CI artifact accessibility.
- Docker Desktop reliability.
- Unmeasured owner effort.

Recommend contingency actions.

Preserve all mandatory correctness,
security, audit and release gates.

## 37. S02 readiness assessment

Assess readiness only.

Do not implement S02.

Inspect whether the verified S01
foundation provides reusable:

- Establishment coordination.
- Durable operation outcomes.
- Stable queue identity.
- Eligibility ordering.
- Compatible counter model.
- Active assignment constraints.
- Audit integration.
- Pure scheduling boundary.
- Real MySQL test infrastructure.
- Browser workspaces.

Identify any confirmed S01 defect
that would block S02.

Identify future design questions
requiring owner decisions.

Preserve approved S02 requirements:

- Verified administrative priority.
- Reservation preference.
- Protected ordinary precedence.
- Bounded preferred bypass accounting.
- Stable eligibility age.
- Compatibility-aware selection.
- Coordinated dispatch.
- Explainable selection reasons.
- Deterministic shared domain logic.

Do not introduce these capabilities
during Prompt 15.

Do not create S02 branches or files
beyond necessary readiness documentation.

## 38. Evidence and historical preservation

Record Official Codex Prompt 15 verbatim.

Update existing Stage 3 evidence:

CODEX_PROMPTS.md
CODEX_USAGE.md
DECISION_LOG.md
STAGE_SUMMARY.md

Update the existing S01 readiness plan.

Record:

- Owner authorization.
- Initial candidate fingerprint.
- All 55 original pending paths.
- R1-R8 review results.
- Actual source references.
- Requirements traceability.
- Confirmed findings.
- Finding severity.
- Corrective changes.
- Actual tests executed.
- Coverage analysis.
- Browser verification.
- Artifact provenance.
- Restart/outage results.
- Publication readiness.
- Remaining limitations.
- Delivery re-estimation.
- Final candidate fingerprint.
- Proposed publication plan.

Preserve historical evidence.

Append new findings and corrections
rather than rewriting old results.

Record actual Codex model and
reasoning effort only if observable.

Do not invent usage statistics.

Do not fabricate screenshots.

Do not include private credentials
in evidence.

## 39. Final acceptance gates

S01 may be declared ready for
publication authorization only when:

- Repository baseline is verified.
- Original pending paths are accounted for.
- Applicable approved requirements
  are implemented and verified.
- Approved deferred scope is preserved.
- No unresolved material policy conflict.
- No unresolved critical/high finding.
- No other finding blocks a mandatory
  acceptance criterion.
- Security review is complete.
- Concurrency invariants are verified.
- Durable idempotency is verified.
- Required audit is verified.
- Full final Maven verification passes.
- Final artifact verification passes.
- Applicable browser/runtime checks pass.
- Restart and outage checks pass.
- Publication inventory is safe.
- Documentation is accurate.
- Candidate fingerprint is recorded.
- Remaining limitations are explicit.
- Proposed publication plan is complete.

Do not equate a passing build with
engineering acceptance.

Do not waive mandatory verification.

Do not declare production release
readiness.

## 40. Final repository safeguards

Verify:

- Active branch remains
  feature/s01-booking-service-lifecycle.
- HEAD remains at the approved SHA.
- Local main remains unchanged.
- Remote main remains unchanged,
  subject to actual read-only verification.
- Both S00 feature refs remain preserved.
- Original 55 pending paths are accounted for.
- Any added or modified paths are authorized.
- Historical evidence is preserved.
- Research PDF checksum is unchanged.
- Git index remains empty.
- All changes remain unstaged.
- git diff --check passes.
- No unrelated files modified.
- No real secrets intended for publication.

Remove temporary verification credentials.

Remove only verified task-owned
containers and networks where safe.

Preserve existing images and volumes.

Preserve unrelated Expense Tracker
resources.

Report incomplete cleanup.

Do not use destructive cleanup commands.

## 41. Required primary verdict

Return exactly one primary verdict:

S01_ENGINEERING_ACCEPTED_READY_FOR_PUBLICATION_AUTHORIZATION

S01_ENGINEERING_REVIEW_INCOMPLETE

S01_ENGINEERING_VERIFICATION_BLOCKED

S01_ENGINEERING_REQUIRES_OWNER_DECISION

Use the successful verdict only when
all mandatory S01 acceptance gates
are satisfied.

A recommendation to publish is not
authorization to publish.

If mandatory owner-side verification
remains, do not select the successful
verdict prematurely.

## 42. Required final execution report

A. Executive summary and primary verdict.

B. Initial repository baseline.

C. Original 55-path review inventory.

D. Initial and final candidate fingerprints.

E. Requirements and acceptance traceability.

F. Architecture and maintainability review.

G. Persistence and migration review.

H. Authorization and credential security.

I. Browser security and usability review.

J. Concurrency and transaction review.

K. Idempotency and lifecycle review.

L. Audit and observability review.

M. Confirmed findings by severity.

N. Corrective changes and regression evidence.

O. Coverage gap analysis.

P. Final Maven verification.

Q. Final artifact provenance.

R. Actual browser and runtime verification.

S. Restart and database outage verification.

T. Publication safety review.

U. Proposed commit and publication plan.

V. Documentation and challenge evidence.

W. Measured effort and revised estimates.

X. S02 readiness assessment.

Y. Final repository state.

Z. Remaining limitations and recommended
   next owner authorization.

Include actual file paths and line
references for material findings.

Include actual commands, test counts,
coverage counters, artifact identities
and measured execution durations.

Distinguish:

- Historical verification.
- Newly executed verification.
- Confirmed findings.
- Resolved findings.
- Open limitations.
- Approved deferred requirements.

Do not claim independent verification
of evidence that could not be inspected.

## 43. Mandatory stop condition

Do not stage.
Do not commit.
Do not push.
Do not merge.
Do not rebase.
Do not force-push.
Do not create a pull request.
Do not create or switch branches.
Do not modify main.
Do not deploy.
Do not implement S02-S06.
Do not begin another official prompt.

Stop after completing the authorized
engineering review, in-scope defect
remediation, mandatory verification,
documentation and execution report.

Await separate owner authorization
for actual Git publication.
```

## Official Prompt 16A · Controlled S01 publication and CI verification

````text
# Official Codex Prompt 16A — Controlled S01 Publication and CI Verification

## 1. Objective and owner authorization

Publish the complete, engineering-accepted S01 implementation as one coherent Git commit, verify its remote identity, and inspect mandatory GitHub Actions CI evidence against the exact published commit SHA.

Owner authorization:

"I accept the Prompt 15 final S01 engineering acceptance report and the proposed single-commit publication plan. I authorize Official Codex Prompt 16A — Controlled S01 Publication and CI Verification, with the approved one-hour productive working allocation. Verify the final reviewed candidate fingerprint and exact 55-path publication inventory on feature/s01-booking-service-lifecycle. Stage only the approved candidate, create one commit with message 'feat: implement verified S01 booking and service lifecycle', push only to origin/feature/s01-booking-service-lifecycle, and verify remote identity and mandatory CI against the exact commit SHA. Preserve main, both S00 references, all approved P0 requirements, historical evidence and the approved delivery plan. Record actual effort and report any CI evidence limitations without automatically waiving them. Do not modify reviewed product source, create a pull request, merge, rebase, force-push, deploy or begin S02-S06 without separate approval."

## 2. Source of truth

Before taking any mutating Git action, inspect:

- AGENTS.md and applicable repository instructions.
- Approved Stage 1 and Stage 2 specifications.
- S01 implementation and readiness planning documents.
- Package 14A, 14A.1, 14B, 14C and Prompt 15 execution evidence.
- Final Prompt 15 candidate fingerprints and exact 55-path publication inventory.
- Stage 03 evidence documents under evidence/03-build/.
- Existing GitHub Actions workflow definitions.
- Historical S00 publication, CI accessibility and reconciliation evidence.

Use the actual repository documents as the authoritative source. Do not reconstruct missing fingerprints or inventory entries from assumptions.

If required source evidence is missing, inconsistent or insufficient to establish candidate identity, stop before staging and report the discrepancy.

## 3. Approved delivery baseline

Preserve the following owner-approved planning decisions:

- Six gross hours available daily.
- 80% assumed productive efficiency.
- 115.2 productive hours available from December 6 through December 29, 2026.
- Provisional remaining forecast: 80 / 109 / 160 productive hours, optimistic / likely / pessimistic.
- Likely implementation contingency: 6.2 hours.
- December 30–31 reserved for submission and contingency.
- Prompt 16A working allocation: one productive hour.
- Approved S01 implementation allocation: 53 hours, unchanged.
- Approved overall forecast: 163 hours, unchanged.
- All approved P0 requirements and mandatory verification gates preserved.
- P1 and P2 implementation remains deferred.
- Adopt shorter source-referenced prompts and smaller verified Git checkpoints for subsequent implementation.

Track actual human productive effort, Codex execution duration and infrastructure waiting time separately. If human effort cannot be measured, report it as unmeasured.

Do not automatically change approved allocations or remove requirements.

## 4. Repository preflight

Expected repository:

- Repository: QueueNexus
- Remote: https://github.com/shailesh3007/queuenexus
- Active branch: feature/s01-booking-service-lifecycle
- HEAD: e098b3c7367500b9e9a5fed20fecf8ceb19d6f67
- Local main: e098b3c7367500b9e9a5fed20fecf8ceb19d6f67
- Remote main: e098b3c7367500b9e9a5fed20fecf8ceb19d6f67
- Pending reviewed paths: 55
- Git index: empty

Preserve both historical S00 feature references:

- Local S00 feature SHA: 8dcd22ac81fca232488b026f3acc7374cca1b931
- Remote S00 feature SHA: d7d3e353ce02088796e445c0b7995d0ea38603be

Verify the actual reference names from repository evidence.

Preserve the historical research PDF and verify its recorded SHA-256:

d8d08acdc0eb4ebf271df4da3790ad0f9f947fc76a9c06f765b1cefd22c43d98

Verify:

- Current branch, HEAD and working-tree status.
- Empty index.
- Local and actual remote main identities.
- Remote origin identity.
- Local and remote S00 references.
- Remote S01 branch existence and ancestry, if present.
- Historical evidence preservation.
- Exact pending-path inventory.
- git diff --check.

Use read-only remote inspection where practical.

Do not expose credentials embedded in Git configuration or authentication output.

If the remote S01 branch has unexpected history, stop before committing or pushing. Do not reconcile it through an unauthorized merge, rebase, reset or force-push.

## 5. Verify the engineering-accepted candidate

Recover the final Prompt 15 candidate manifest and compare all reviewed paths, including untracked files.

The accepted baseline is:

- 44 automated tests passed.
- 7 unit tests and 37 real MySQL integration tests.
- Zero failures, errors or skips.
- JaCoCo lines: 1,295 / 1,443, 89.74%.
- JaCoCo branches: 404 / 544, 74.26%.
- Pure FIFO package: 10/10 lines and 12/12 branches.
- Chrome 151 and isolated Compose verification passed.
- Restart, missed-call deadline and database outage verification passed.
- No unresolved critical or high findings.
- P15-01 shared HTML/JSON status rate-limit correction included.

Historical verified artifact identities:

JAR SHA-256:

4026c954a657ebc01460bfcdba1019a892272339154d3f2bdee9e367a837eee4

Application image:

sha256:0516f281a3dd1900bd070dbacddb78c76bafb81510c7fcd94df47a61e74a2b69

Additional baseline:

- Sole packaged MySQL Connector/J: 26.10.0.
- MySQL SQL version: 8.4.13.
- Patched server and client RPM: 8.4.13.1.
- Runtime UID:GID: 10001:10001.

These are historical local verification results, not evidence of a new CI execution.

Inspect the exact candidate for:

- Unexpected changes since Prompt 15.
- Missing reviewed files.
- Credentials, private delivery material, encryption keys, authentication tokens or sensitive logs.
- Generated build artifacts, temporary browser files, local environment files and unrelated project resources.
- Accidental confidential or employer-owned material.
- Unapproved scope expansion.
- Historical evidence modification or deletion.

Do not modify reviewed product source.

If candidate identity cannot be established or a confirmed publication-blocking defect is discovered, stop and request separate remediation authorization.

Do not repeat expensive local verification merely to duplicate the accepted Prompt 15 evidence. If a specific integrity concern requires additional verification, explain the concern and perform only authorized, non-mutating checks. A material candidate change requires renewed engineering acceptance.

## 6. Evidence handling and exact inventory

Preserve the accepted 55-path publication inventory.

Record this prompt and the owner authorization in the established Stage 03 evidence structure where doing so can be accomplished within the already reviewed evidence paths.

Any pre-commit evidence-only additions must:

- Be append-only with respect to historical evidence.
- Be explicitly identified as Prompt 16A publication metadata.
- Remain within the approved 55-path inventory.
- Preserve the accepted product, test and configuration fingerprints.
- Be separately inspected before staging.
- Contain no invented commit SHA, remote result or CI outcome.

Report the original Prompt 15 fingerprints and any authorized evidence-only fingerprint differences separately.

If recording evidence would require an additional path or an unapproved modification, do not silently expand the inventory.

Post-commit publication and CI results cannot be included retrospectively in the same immutable commit. Record them in the execution report and identify any pending evidence-only documentation for subsequent owner authorization.

Do not amend the commit or create a second commit.

## 7. Controlled staging and commit

Only after successful preflight and candidate integrity verification:

1. Stage the exact reviewed 55-path inventory explicitly.
2. Do not use unrestricted git add commands.
3. Verify the staged inventory, staged diff, staged fingerprints and git diff --cached --check.
4. Confirm no unrelated or unexpected content is staged.
5. Confirm no reviewed product, test or configuration content differs from the accepted candidate.
6. Confirm the branch and parent SHA remain correct.
7. Create exactly one commit with the following message:

feat: implement verified S01 booking and service lifecycle

Do not bypass Git hooks or signing requirements.

Record:

- Commit SHA.
- Tree SHA.
- Parent SHA.
- Commit message.
- Exact committed-path inventory.
- Change statistics.
- Post-commit working-tree and index state.

Verify that the commit parent is the approved S00 main baseline and that the committed tree matches the approved candidate plus any explicitly permitted evidence-only additions.

If commit creation fails, report the actual repository state. Do not discard changes or perform unauthorized cleanup.

## 8. Controlled feature-branch publication

Before pushing, recheck the actual remote main and S01 branch state.

Push only the authorized branch using an explicit destination:

git push -u origin feature/s01-booking-service-lifecycle:refs/heads/feature/s01-booking-service-lifecycle

Never push main, other branches or tags.

Do not force-push.

After the push, independently verify:

- Remote S01 branch points to the exact new commit SHA.
- Local and remote main remain unchanged.
- Both S00 feature references remain unchanged.
- Local HEAD remains on the authorized S01 branch.
- No unexpected pull request, merge or repository mutation was performed by this execution.

If push authentication or network access fails, preserve the local commit and report the blocker. Do not expose credentials or attempt unauthorized authentication workarounds.

## 9. Exact-SHA GitHub Actions verification

Inspect the committed workflow configuration and identify:

- Applicable workflow triggers.
- Mandatory jobs and checks.
- Required Maven verification commands.
- Real MySQL integration-test configuration.
- Artifact publication steps.
- Any workflow conditions that could skip required verification.

Locate the workflow run associated with the exact newly published commit SHA.

Do not treat a previous S00 run, another branch, a different SHA or a historical local result as current S01 CI evidence.

For each applicable mandatory workflow, record:

- Workflow name.
- Run ID and attempt.
- Run URL.
- Trigger event.
- Head branch and exact head SHA.
- Job names and conclusions.
- Mandatory verification steps and conclusions.
- Artifact names and IDs.
- Available test counts, failures, errors and skips.
- Available coverage and dependency evidence.
- Any required evidence that cannot be inspected.

Verify accessible logs and artifacts rather than relying exclusively on a green workflow conclusion.

Where applicable, confirm the mandatory real MySQL Maven verification actually executed and was not skipped.

Distinguish:

- Locally verified Prompt 15 evidence.
- Remote workflow and job metadata.
- Independently inspected remote logs and artifacts.
- Unavailable or unverified remote evidence.

Do not assume CI artifacts are byte-identical to the historical local JAR or image.

If CI requires a pull request to run, report that trigger constraint. Do not create a pull request.

If logs or artifact downloads are inaccessible, record the exact failure and any independently verified metadata. Do not automatically apply the earlier S00 evidence exception.

Use bounded CI polling. Record waiting time separately and report pending CI if it does not finish within a reasonable execution window.

Do not modify workflows, rerun failed workflows or repair CI without separate authorization.

## 10. Final safeguards

Before concluding, verify and report:

- Final active branch and HEAD.
- Local main and actual remote main.
- Local and remote S00 references.
- Actual remote S01 feature SHA.
- Commit count created by this execution.
- Index and working-tree status.
- Research PDF checksum.
- Historical evidence preservation.
- Approved P0 scope preservation.
- No unauthorized source changes.
- No unauthorized PR, merge, rebase, force-push, deployment or S02–S06 implementation.

Preserve all existing Docker resources and unrelated Expense Tracker resources. This publication task does not authorize Docker cleanup or new runtime infrastructure.

## 11. Effort and remaining forecast

Report:

- Approved allocation: one productive hour.
- Actual human productive effort, if measurable.
- Codex execution duration.
- CI and infrastructure waiting time.
- Remaining publication or integration obligations.
- Any variance and its cause.

Review the provisional 80 / 109 / 160-hour remaining forecast.

Reconcile the estimate against actual remaining work, including:

- S01 integration and post-integration verification.
- Outstanding S00 closeout obligations, if any.
- S02–S06.
- Formal challenge-stage closeouts.
- Release, deployment and submission requirements.

Do not simply subtract one hour from all forecast scenarios without checking their underlying work breakdown.

Preserve the approved 53-hour S01 allocation and 163-hour overall forecast.

Any revised estimate is a proposal requiring owner approval.

## 12. Required final report

Return a concise, evidence-based report with these sections:

A. Executive verdict.

B. Preflight and accepted candidate integrity.

C. Exact 55-path inventory and staged-content verification.

D. Publication safety and evidence-only changes, if any.

E. Commit SHA, tree SHA, parent SHA and commit statistics.

F. Push result and independently verified remote identity.

G. Exact-SHA CI workflow, job and artifact evidence.

H. Historical local evidence versus newly verified remote evidence.

I. Final repository safeguards and unchanged references.

J. Actual effort, remaining obligations and proposed forecast.

K. Blockers, limitations and required owner decisions.

L. Recommended next authorization.

Provide exact source references, commands, fingerprints, run URLs and artifact identifiers where available.

Select exactly one final verdict:

- S01_PUBLISHED_AND_CI_VERIFIED
- S01_PUBLISHED_CI_EVIDENCE_LIMITED
- S01_PUBLISHED_CI_FAILED
- S01_PUBLISHED_CI_PENDING
- S01_PUBLICATION_BLOCKED
- S01_PUBLICATION_REQUIRES_OWNER_DECISION

Use S01_PUBLISHED_AND_CI_VERIFIED only when publication, remote commit identity and all applicable mandatory CI evidence have been verified.

A successful push alone is not sufficient.

## 13. Stop condition

Stop after the authorized publication and CI verification attempt.

Do not:

- Modify reviewed product source.
- Create additional commits or amend the authorized commit.
- Create a pull request.
- Merge into main.
- Rebase, reset or force-push.
- Deploy or create a release.
- Begin Prompt 16B.
- Implement S02–S06.
- Waive missing CI evidence.
- Change approved allocations or P0 requirements.

Request separate owner authorization for the next action.

End of Official Codex Prompt 16A.
````

## Prompt 16A · Historical execution outcome

**S01_PUBLICATION_BLOCKED.** The authorized 55-path S01 commit was created as `ca04a75065379c18fc374a31a41fa47354a4cbd2`. The explicit feature-branch push failed because Git could not obtain a GitHub username in the non-interactive session. At that checkpoint, the remote S01 branch was absent and the exact-SHA push-run query returned zero runs. The original authorization and prompt above remain the publication record.

## Prompt 16A.1 · Post-push verification

**Authorization and execution summary.** The owner resolved authentication and manually pushed the existing commit. The owner then issued read-only verification authorization. Codex verified the feature SHA `ca04a75065379c18fc374a31a41fa47354a4cbd2`, its tree `b2933178d21013a295c0e72f92d19e8323d5d55a`, the 55-path inventory, and successful exact-SHA feature CI metadata. Complete logs and artifact contents were inaccessible. The read-only checks discovered the existing PR #6 merge on remote main. **Verdict — S01_PUBLISHED_CI_EVIDENCE_LIMITED.** [CI and integration record](STAGE_SUMMARY.md#s01-engineering-and-publication-closeout)

## Proposed Prompt 16A.2 · CI archive inspection

**Proposed Codex prompt and separate ChatGPT inspection.** There is no evidence of a standalone Prompt 16A.2 Codex execution. The owner supplied the feature and integrated-main verification ZIPs to ChatGPT and accepted its report. Both reports recorded 7 unit tests, 37 integration tests, no failures, errors, or skips, and real MySQL Testcontainers. Prompt 16B-R later confirmed that the GitHub artifact digests matched the supplied archive checksums. Complete remote logs and authenticated download provenance for the supplied copies remain limited. [Archive results and limitations](STAGE_SUMMARY.md#owner-accepted-report-contents)

## Prompt 16B-R · Final reconciliation and local main synchronization

**Authorization and execution summary.** The owner confirmed that PR #6 was intentionally merged and authorized 25 productive minutes for preflight, exact-SHA CI reconciliation under S01-CI-E01, focused read-only CI-01/CI-02 review and conditional local synchronization. Local main could advance only from `e098b3c7367500b9e9a5fed20fecf8ceb19d6f67` to the accepted merge `11fbc06f5e3cb905cec78a5453175f2b6cef7ed7` after the ref, ancestry, tree, CI and clean-state checks. Codex fetched only main, switched to local main and used a fast-forward-only merge. **Verdict — S01_RECONCILED_AND_ACCEPTED.** The owner subsequently accepted that reconciliation and the scoped evidence decision. [Reconciliation record](STAGE_SUMMARY.md#pr-6-and-local-main-reconciliation)

## Prompt 16C · S01 evidence finalization

**Issued authorization summary.** The owner accepted Prompt 16B-R, the S01 engineering and integration outcomes, the non-blocking CI-01 and CI-02 dispositions, and the 78.5 / 107 / 156-hour forecast. The owner authorized append-only documentation in the four existing Stage 03 evidence files. The one-hour closeout allocation includes 40 proposed minutes for evidence preparation and 20 reserved for owner review and separately authorized publication. The exact documentation diff requires owner review. Staging, commit, push and S02 implementation are outside this authorization.

## Official Prompt 17 · S02 intelligent scheduling, Part A

The owner authorized eight productive hours within the existing 22-hour S02 allocation for S02-A (pure deterministic scheduling) and S02-B (verified administrative priority and earned reservation preference). The prompt required a clean local S02 branch at the integrated PR #7 checkpoint, focused policy and real MySQL regressions, and no GitHub access or Git publication. Live advanced dispatch remains gated on mandatory fairness accounting. Prompt 18 is a separate authorization. [Implementation and verification](STAGE_SUMMARY.md#official-prompt-17--s02-a-and-s02-b)

## Official Prompt 18 · S02 fairness and coordinated dispatch

The owner authorized eight productive hours within the existing 22-hour S02 allocation for S02-C/D. The prompt specified atomic bypass and protection accounting, compatible counter selection, supervisor coordination, focused pure-policy and real MySQL regressions, and execution against the accepted unstaged Prompt 17 baseline. Prompt 19 retains full S02 acceptance. [Implementation and verification](STAGE_SUMMARY.md#official-prompt-18--s02-c-and-s02-d)

## Official Prompt 19 · S02 final engineering acceptance

The owner authorized six productive hours within the existing 22-hour S02 allocation for complete S02 review, in-scope fixes, clean Ryuk-enabled MySQL verification, isolated Compose and Chrome acceptance, and an unstaged publication candidate. GitHub access and publication remained outside the authorization. [Acceptance and evidence](STAGE_SUMMARY.md#official-prompt-19--s02-final-engineering-acceptance)

## Official Prompt 20 · S03 arrival lifecycle and early service

The owner authorized eight productive hours within the existing 26-hour S03 allocation for normal arrival in sequence and window modes, verified spare-capacity early service, and consent-based early conversion. Implementation used the local PR #8 merge and excluded GitHub verification, publication and later recovery work. [Implementation and verification](STAGE_SUMMARY.md#official-prompt-20--s03-arrival-lifecycle-and-early-service)

## Official Prompt 21 · S03 missed-turn and late-arrival recovery

The owner authorized eight productive hours within the existing 26-hour S03 allocation for verified return and late admission, shared per-service progress and gate, durable visit exclusivity, and focused recovery verification on real MySQL. Full replacement, disruption and replay workflows remained outside the work package. [Implementation and verification](STAGE_SUMMARY.md#official-prompt-21--s03-missed-turn-and-late-arrival-recovery)

## Official Prompt 22 · S03 replacement and remedial correction

The owner authorized six productive hours within the existing 26-hour S03 allocation for the absence-accounting clarification, private recovery options and linked replacement, visit-chain exclusivity, and narrow supervisor remedial claim correction. Prompt 23 retains S03 acceptance. [Implementation and verification](STAGE_SUMMARY.md#official-prompt-22--s03-replacement-and-remedial-correction)

## Official Prompt 23 · S03 final engineering acceptance

The owner authorized four productive hours within the existing 26-hour S03 allocation to review and fix S03, run clean MySQL, Chrome and isolated Compose acceptance, append the existing evidence, and prepare exact publication artifacts outside the repository. The owner reserved all Git publication and authorization of S04–S06. The required baseline was feature/s03-arrival-recovery at 9120a219c0917f75f166690d2b094f70dad953cd with tree 0d48d26b483e4316ee3188d71eade9d7309af0f9 and an empty index. [Acceptance and verification](STAGE_SUMMARY.md#official-prompt-23--s03-final-engineering-acceptance)

## Official Prompt 24 · S04 counter disruption and interruption

The owner authorized eight productive hours within the existing 25-hour S04 allocation for counter operation, controlled release, interruption resolution, staffed capacity revalidation and focused verification. The expected local branch was feature/s04-operational-resilience at f956b78fe7b2a4294f25bb63f4931bd594a7f281 with baseline tree d93cb1ed9f9eb84145204907183dfcf97ed1987f. Git publication and later work packages remain separate. [Implementation and verification](STAGE_SUMMARY.md#official-prompt-24--s04-counter-disruption-and-interruption)

## Official Prompt 25 · S04 supervisor corrections and session closure

The owner authorized six productive hours within the existing 25-hour S04 allocation for approved compensating corrections, controlled session closing and finalization, applicable staff safeguards, and verification. Prompt 24 changes were the intentional unstaged baseline on feature/s04-operational-resilience at f956b78fe7b2a4294f25bb63f4931bd594a7f281. The owner confirmed continuation with the independent untracked workflow skill left untouched. [Implementation and verification](STAGE_SUMMARY.md#official-prompt-25--s04-supervisor-corrections-and-session-closure)

## Official Prompt 26 · S04 offline reconciliation, retention and durability

The owner authorized seven productive hours within the existing 25-hour S04 allocation for fail-closed outage behavior, manual reconciliation and hold release, restart safety, controlled retention, an actual isolated MySQL restore, and append-only evidence. Prompt 24–25 changes were the intentional unstaged baseline on feature/s04-operational-resilience at f956b78fe7b2a4294f25bb63f4931bd594a7f281. The unrelated untracked `skills/system/run-workflow/SKILL.md` is excluded from product publication. [Implementation and verification](STAGE_SUMMARY.md#official-prompt-26--s04-offline-reconciliation-retention-and-durability)

## Official Prompt 27 · S04 final engineering acceptance

The owner authorized four productive hours within the existing S04 allocation for integrated review and in-scope fixes, fresh real MySQL and browser verification, runtime and restoration checks, append-only evidence, and an externally generated exact candidate for owner-managed Git publication. The baseline is feature/s04-operational-resilience at f956b78fe7b2a4294f25bb63f4931bd594a7f281, tree d93cb1ed9f9eb84145204907183dfcf97ed1987f, with an empty index. The independent `skills/system/run-workflow/SKILL.md` is excluded. [Acceptance record](STAGE_SUMMARY.md#official-prompt-27--s04-final-engineering-acceptance)

## Official Prompt 28 · S05 deterministic replay engine

The owner authorized five productive hours within the existing 14-hour S05 allocation for the standalone replay foundation, shared live policy reuse, versioned synthetic fixtures, deterministic event output, and focused and live regression verification. The baseline was feature/s05-policy-simulation at `788816ce22df5fb54eee3be7ea35826318d5ae37`, tree `3e86c81e4edcc0fcc7db6c2bd2d6515c248726a5`, with a clean worktree and empty index. The complete scenario catalogue and metrics remain separate packages. [Implementation and verification](STAGE_SUMMARY.md#official-prompt-28--s05-deterministic-replay-engine)

## Official Prompt 29 · Synthetic scenarios and policy comparison

The owner authorized four productive hours within S05 for the eight approved fixtures, all three policies, independent assertions, repeatability checks and live regression verification. The owner clarified that the unrelated skills directory is outside the work. The approved replay contract determines scenario numbering. [Run instructions](../../docs/design/REPLAY_SUITE.md)

## Official Prompt 30 · S05 metrics and reproducible reports

The owner authorized three productive hours within S05 for the approved metrics, ED-11 capacity accounting, comparative artifacts and reproducibility manifest. The existing eight fixtures and policies are held fixed. The work uses the local S04 baseline plus the accepted, uncommitted Prompt 28–29 work. [Metric and report commands](../../docs/design/REPLAY_REPORTS.md)

## Official Prompt 31 · S05 final engineering acceptance

The owner authorized integrated review and in-scope corrections within the final two productive hours of the 14-hour S05 allocation. The supplied prompt ended during the clean-verification instruction. The run followed the visible requirements and the established Java 21 Maven and real MySQL verification path. The requested branch and baseline were verified locally. Publication is owner-managed.

## Official Prompt 31A · S05 acceptance closeout

The owner supplied the final acceptance, evidence, candidate fingerprint and forecast requirements missing from the truncated Prompt 31. The closeout authorizes append-only final evidence and offline candidate verification against the expected branch, HEAD and tree, with an empty Git index. The prior successful verification is reused. Publication requires separate owner authorization.

## Official Prompt 32 · S06 release readiness and security hardening

The owner authorized five productive hours within the existing 19-hour S06 allocation for local readiness inventory, security fixes and verification. Public deployment, Git publication and later S06 work remain subject to separate authorization. The owner reported publication of S05 feature commit `46b2c8723d79f31c705c1e51f0af304f94dc6e06` and synchronization of merge `21c103d6f4a7b4e5602f3729c4d1c61b1e4177f6` with tree `e1b7a3797a18188691fd3b66c658538793a86eae`. Local ancestry and the first-parent diff confirmed 29 changed files, 3,377 insertions and 13 deletions. Exact staged candidate bytes and detailed remote CI evidence remain unconfirmed.

## Prompt 32A · Environment recovery and final verification

The owner reported a system-wide memory exhaustion event and confirmed preservation of the Prompt 32 candidate and temporary evidence. The recovery update authorizes continuing final verification of the existing candidate. It requires one verified Docker environment, sequential Maven and browser checks, available memory and container monitoring, cleanup of task-owned resources, and stopping if memory becomes unsafe or another environmental failure occurs. Prompt 33 remains outside this authorization.

## Official Prompt 33 · Production packaging and deployment preparation

The owner authorized local production packaging, a private single-instance Compose deployment with HTTPS ingress, actual image assessment where the environment supports it, an operational runbook and synthetic local release checks. Public deployment, purchases, publication, tagging and later S06 work are excluded. Preserve the Prompt 32/32A candidate, record the exact baseline and inherited changes, use the verified Docker Desktop daemon, run resource-intensive phases sequentially with memory monitoring, and retain evidence outside Git.

## Official Prompt 33A · Release security assessment and remediation planning

The owner authorized exact Prompt 33 app, MySQL and Nginx image scanning with a current vulnerability database, authoritative analysis of CVE-2026-47890 and CVE-2026-47884, a read-only Boot 4 migration feasibility review and comparison of supported remediation paths. The existing worktree and empty index were preserved. Dependency migration, image replacement, public deployment, Prompt 34 and Git publication were excluded. The [security assessment](../../docs/design/RELEASE_SECURITY_ASSESSMENT.md) records results and owner decisions.

## Official Prompt 33B · Spring Boot 4 migration and dependency compatibility

On 2026-12-12 the owner approved SD-01 through SD-05 and authorized a coherent Spring Boot 3.5.16 to 4.0.10 migration with only directly necessary source/test compatibility changes. The requested gates are Java 21 Maven and real MySQL, unchanged V1–V13, 80% core scheduling line coverage, byte-identical deterministic replay outputs, the migrated production image and 17 container-backed browser checks, and a current application-library Trivy/OSV assessment. The existing Prompt 32/32A/33/33A worktree, branch, HEAD and empty index must be preserved. Patched MySQL/Java/Nginx images belong to Prompt 33C; integrated final security verification to Prompt 33D. Public deployment, Prompt 34/35, purchases, unrelated features and Git publication are excluded. [Migration record](../../docs/design/FRAMEWORK_MIGRATION_33B.md)

## Official Prompt 33C · Container image security remediation

The owner authorized SD-02/03 image remediation and application of SD-04 residual policy, while requiring immutable image identities, exact Trivy scans, real-MySQL restore and regression verification, local HTTPS checks and separate Prompt 33D final verification. The prompt explicitly requires stopping for an unresolved Critical, an individual High exception needing owner approval, an unsupported custom database image, failed compatibility or unsafe environment. No public deployment or Git publication is authorized. The [partial candidate assessment](../../docs/design/IMAGE_CANDIDATE_ASSESSMENT_33C.md) records the database-image decision boundary reached before configuration changes.

## Official Prompt 33C-A · Technology freeze and focused security disposition

On 2026-12-13 the owner directed SD-06–SD-10: retain existing MySQL 8.4.13 as the assessment candidate, exclude custom or derived MySQL images, assess the existing findings' applicability, freeze pinned Java and Nginx images, and return to the original S06 product delivery roadmap. Preserve Spring Boot 4.0.10 and all accepted Prompt 33B work. Review the saved Prompt 33A/B/C machine-readable scans and authoritative advisories, keep the zero-unresolved-Critical gate, and record proposed dispositions pending individual approval. No source, POM, Dockerfile, Compose, image reference, migration, full test rerun, public deployment, Prompt 33D or Git integration is authorized. [Focused assessment](../../docs/design/RELEASE_SECURITY_ASSESSMENT.md#prompt-33c-a-technology-freeze-and-focused-disposition--december-13-2026)

## Official Prompt 33D · Integrated local verification and candidate preparation

The owner authorized integrated local engineering verification of the frozen Prompt 33B/S06 candidate: full Java 21 real-MySQL Maven tests, deterministic replay, exact image/JAR identity, synthetic loopback Compose and 17 browser checks, isolated restore, one current unsuppressed image/library Trivy/OSV assessment, S06-01/02/03 traceability and an owner-side Git candidate manifest. SD-06–SD-10 and the zero-unresolved-Critical public release gate remain in force. Unresolved deployment findings do not prevent unaffected local engineering checks. Dependency/image upgrades, security exceptions, public deployment, Git integration, Prompt 34/35 and final release acceptance are excluded. [Integrated record](../../docs/design/INTEGRATED_VERIFICATION_33D.md)

## Official Prompt 34 · Persistent private local deployment and acceptance preparation

The owner approved a private local deployment for manual synthetic product acceptance before separately evaluating temporary/free public hosting. Public deployment remains unapproved. Preserve SD-06–SD-10 technology freeze and SD-04 security policy. Reuse the verified Prompt 33D images and production Compose architecture; bind HTTPS ingress to loopback, use persistent MySQL data and external protected secrets, use supported bootstrap/admin paths only, prepare an owner-executable checklist, and leave the stack available. No upgrades, public exposure, security exceptions, source/config/migration/business-rule changes, destructive reset, Git integration, Prompt 35 or formal Stage 04 are authorized. [Local runbook](../../docs/design/LOCAL_ACCEPTANCE_RUNBOOK.md) · [Manual checklist](../../docs/design/MANUAL_ACCEPTANCE_CHECKLIST.md)

## Official Prompt 34B · Booking failure and customer experience diagnosis

The owner authorized a read-only diagnosis of the reported anonymous booking rejection and a credential/UI experience inventory. No application source changes, database modifications, credential revocation, or redesign were authorized. Diagnosis was inconclusive because the observed request could not be associated with an inspected anonymous context; stop before implementation absent further authorization.

## Official Prompt 34C · Reservation limit verification and error diagnostics

The owner supplied a captured 409 response labeled `INVALID_STATE_TRANSITION` with active-limit text and authorized confirming reservation-count semantics, correcting confirmed defects and clarifying customer errors/diagnostics. Preserve the active limit of three, persistent owner database, security policy and technology freeze. Do not deploy the new candidate to the owner stack without approval. The response condition alone is not proof that the active count was correct. [Prompt 34C record](../../docs/design/RELEASE_READINESS.md#prompt-34c--booking-limit-diagnostics-and-customer-errors)

## Prompt 34C.1 · App-only local activation

The owner explicitly authorized switching only the persistent local app service to the already verified Prompt 34C image. Verify the 18-path pre-update candidate manifest and exact image/JAR identities, retain MySQL/Nginx/volume/secrets/TLS/reservations, and preserve the public release security gate. No Maven rerun, source change, database recreation, public exposure or Git integration was authorized.

## Prompt 34D · Customer Experience V2

Owner-authorized customer experience checkpoint. Implemented a context/grant-scoped My Visits API, shared active-booking allowance, customer landing/booking/receipt/status/access/replacement UX and visual system. Preserved limits and authorization. Java 21 offline full verify passed 46 unit + 101 real-MySQL integration tests, zero failures/errors/skips; 92.38% overall line/75.30% branch and 96.78% core line/81.37% branch. ReplaySuite reran eight scenarios × three policies in both output orders and matched 25 artifacts. Separate candidate image `sha256:780236532a98bd25c6e912695e2cc2faed1ccf6b383ffc0f23f31c8865636001` contains a Maven-identical JAR (`c935b7a7926068262131514da679ff0c73418b893f52185cd3af80a930c451d3`). Isolated HTTPS/readiness/migration/non-root/security smoke passed. CUA browser host was unavailable; responsive/keyboard/visual checks remain pending. Persistent stack not switched. Previously owner-shared synthetic screenshot credentials are treated as exposed; values are excluded from records and no credential or booking was automatically changed. Staff-assisted credential recovery remains an approved but unimplemented P0 gap. See `docs/design/CUSTOMER_EXPERIENCE_V2.md`; private evidence `/tmp/queuenexus-prompt34d/`.

## Prompt 34D.1 · Private Customer Experience V2 activation

The owner authorized an app-only update to the Prompt 34D candidate in `queuenexus-local-acceptance`. Preflight verified the expected branch/HEAD/tree, empty Git index, the 40-path Prompt 34D candidate manifest checksum, exact Prompt 34C current image and Prompt 34D candidate/JAR identities, persistent container/volume identities and anonymized pre-update database aggregates. The current protected Compose env file was overridden explicitly with `QUEUENEXUS_APP_IMAGE=queuenexus:prompt34d-candidate`; only the app container was recreated. The persistent MySQL and Nginx containers, volume, credentials, accounts and records were preserved. No owner credential was used, cancelled or rotated. Certificate-validated route/health/CSP/cache/access-boundary checks passed. Authenticated access to an existing customer visit and all owner browser checks remain NOT RUN. Prompt 34C is retained for app-only rollback. See the runbook and private `/tmp/queuenexus-prompt34d1/` evidence.

## Prompt 34D.A.1 · Product identity, browser corrections and dual-mode booking

On 2026-12-14, verified the expected `feature/s06-local-acceptance` HEAD/tree and empty index while preserving 40 inherited candidate paths. Fixed booking initialization after tracing a handler binding to absent `#receipt-close` while the template provides `#receipt-clear`; this exception prevented catalog and date initialization. Added catalog and booking loading/retry/empty states, catalog-validated service preselection, scoped high-contrast hero controls, generic QueueNexus product landing and `/demo` synthetic portal. Booking UI now branches on authoritative session mode and mode appears in private visit/status projections. No business rule or migration changed.

Java 21 offline Maven `clean verify` final run passed 46 unit + 102 real-MySQL integration tests (zero failures/errors/skips); coverage 92.38% overall line/75.27% branch and 96.78%/81.37% core policy/queue. An earlier run exposed an outdated tagline expectation and `/demo` access rule; both were corrected before the final passing run. JavaScript syntax passed. V1–V13 unchanged. Forward/reverse locale replay matched 24 outputs at `d30a2455682d970ddfc90afab144446c458b7a55976fa7bb02a6796d03453e85`; reports matched `3570f4fe1244041d483b9886d22496821939f494d265a286bca0712b7cd8783d`.

Built, but did not activate, `queuenexus:prompt34da1-candidate` (linux/amd64, image ID `sha256:ef1cbd3b3ba5ee1a55097546746f74477db22b2eaee078879ec17d7f108f227f`; no registry digest). Its Java 21.0.13.1 JAR matches Maven at SHA-256 `304a84ceeb497222a29c18c5a3e4dc83066701294d400b52a23708cf2a8f76db`; runtime UID/GID 10001. Browser access host unavailable, so CX browser journeys, viewport, keyboard, console and certificate UI remain pending. Config audit identified no supported second-establishment provisioning workflow; sequence booking is covered in isolated MySQL tests but absent from current demo seed. MA-B02/owner acceptance remain NOT RUN; staff-assisted credential recovery is an open P0 gap; unresolved MySQL Criticals still block public release. Private logs/replay/image evidence are under `/tmp/queuenexus-prompt34da1/`. The existing acceptance Compose app/database were not modified.

## Prompt 34D.A.4 · SaaS architecture amendment and delivery baseline

On 2026-12-14, verified the required feature branch, HEAD/tree and empty Git index; verified all eight Prompt 34D.A.3 assessment artifact checksums. Converted owner-approved SA-D01–SA-D10 into an append-only architecture amendment and implementation baseline. SAAS-01–20 remain additive product requirements; canonical SA-D decisions are explicitly distinguished from historical SD/D/P decisions. The amendment specifies the one-establishment-per-client boundary, shared application/MySQL, `/t/{slug}` context routing, layered tenant isolation, V14+ migration proposal (not executable), separate platform authority, client lifecycle/permission/configuration contracts, route proposal, mandatory real-MySQL security tests, P0 staff-assisted credential recovery, traceability and dependency-ordered slices.

No application, template, JavaScript, dependency, infrastructure or migration content was changed by this checkpoint; no migration, test suite, container operation or acceptance-data mutation was executed. The delivery baseline reconciles the detailed 79/131/205-hour full estimate and 36–52-hour reduced-core estimate with a scoped 52/72/105-hour estimate for the full presently stated scope. Confirmed capacity is 38.4 productive hours through Dec 20; 57.6 through proposed Dec 23 is conditional and remains below realistic scope. The full SAAS-01–20 target therefore needs owner scope/date reassessment; tenant isolation, security tests and P0 recovery are not proposed for waiver. Existing MySQL Critical findings continue to block public release under historical SD-04. Documentation and private checksums are recorded in `/tmp/queuenexus-prompt34da4/`.

## Prompt 34D.A.5 · Owner decisions and exact SaaS approval package

On 2026-12-14, verified branch/HEAD/tree, empty index, 49-path Prompt 34D.A.4 manifest (`50ba7eb194b4870fb6a6d0571f60b9c6391d650ea27b605dbef5b489957f67ba`) and eight Prompt 34D.A.3 artifact checksums. Consolidated owner-approved SA-D11–SA-D20 without renumbering prior decisions. Classified SAAS-01–20 and prepared a reduced-scope decision matrix, tenant route/lifecycle contract, credential-recovery proof proposal and dependency plan.

Created review-only SQL drafts outside Git under `/tmp/queuenexus-prompt34da5/proposed-migrations/`: V14 tenant/platform foundation; V15 scope backfill; V16 composite integrity; V17 state/config finalization; legacy mapping template; preflight and postflight SQL. Drafts reference actual V1–V13 tables and parent paths. No SQL was parsed against a database, executed, or placed in executable Flyway resources. Generated FK names, populated-data preflight and explicit initial legacy lifecycle/entitlement mapping require exact V13-copy rehearsal and owner approval. Customer recovery remains an explicit owner decision: current context bound to visit plus supervisor attestation is proposed; all-context-and-credential-lost fails closed.

Owner-confirmed capacity is 52.8 productive hours through Dec 23. The reduced competition scope's realistic estimate remains 72 hours (19.2h gap before contingency; 24h with 4.8h reserve). Local code, V1–V13, dependency/infrastructure pins, containers and acceptance database were untouched. No Maven, SQL execution, Docker mutation or browser verification occurred.


## Prompt 35A.1 · Migration correction and V13 schema verification

Reviewed the 34DA5 V14–V17 drafts against V1–V13 and a protected isolated restore. Corrected only the new review-only package under `/tmp/queuenexus-prompt35a1/proposed-migrations/`; the original 34DA5 package was preserved. The exact establishment mapping was verified without changing it. No V14–V17 DDL, backfill or mapping UPDATE was executed, and the persistent acceptance DB was not a migration target. Prompt 35A.2 must wait for owner approval of the corrected package checksums and mapping.


## Prompts 35A.2 Phase B and 35A.3 · Isolated migration rehearsal

SA-D27–SA-D33 authorized the immutable V14–V17 package and exact mapping.
35A.2 successfully migrated a populated V13 restore and a fresh database,
verified original logical business projections, and restored a migrated
backup. Its integrity suite stopped at duplicate-key error 1062 in the
first cross-tenant staff-role fixture, before the intended FK check.

After explicit SA-D34 approval, 35A.3 resumed with the verified migrated
backup and a separate disposable V13 interval fixture. It corrected only
fixture data, completed the database integrity matrix, then adopted the
approved reconciled documentation. No executable application migrations were
added. No persistent database or application was a rehearsal target.


## Prompt 35B.1 · Tenant implementation continuation

SA-D35 approved reconciling the existing worktree after the 35B manifest
gate identified 18 changed inherited files. Preserved the checkpoint and
reproduced the failing cross-tenant assignment test. Strengthened the test
to check missing-resource equivalence, unchanged assignment state and
absence of a rejected operation outcome. No migration bytes changed.


## Prompt 35B.2 · Remaining tenant acceptance

Verified the 85-path continuation candidate and previous evidence.
Continued under SA-D01–SA-D35. Added focused two-tenant scheduled, quota,
dispatch/fairness and delegated-permission cases and attempted authenticated
HTTP and restart verification on the isolated migrated copy. No new platform
features or migration SQL changes.

## Prompt 35C · Platform administration

The owner authorized platform authentication, onboarding, manual activation,
delegated permissions and associated tests, while freezing V1–V17 and requiring
truthful platform-origin grant attribution. The source review identified the
V16 grantor constraint as an unresolved implementation boundary.

## Prompt 35C continuation

The owner instructed Codex to implement independent platform functionality
while leaving initial administrator provenance and password-bearing replay
pending, preserving the approved migrations and infrastructure.
## Prompt 35C.2

The owner approved SA-D40–SA-D46 and authorized additive V18, truthful grant
provenance, keyed password-request replay and isolated verification.
## Prompt 35C.3

The owner authorized focused platform clearance checks without a full project
regression, image build or deployment.
## Prompt 35D · Tenant configuration

The owner authorized tenant configuration, dual-mode booking setup and focused
verification under the existing schema, security and scheduling constraints.

## Prompt 35D.1 · Remaining tenant configuration

The owner authorized continuation from the recoverable 35D worktree, including
session and inventory administration, dual-mode booking proof, tenant reports,
branding delivery and administration UI within the V1–V18 schema.

## Prompt 35D.2 · Finish implementation first

The owner authorized completion of eligible session editing, mutable inventory
capacity, remaining tenant administration UI, two-tenant DRAFT configuration
and booking proof in both modes, and investigation of fixed-clock failures
under a non-UTC host timezone. Codex preserved prior work, added the missing
session/inventory mutations and end-to-end real-MySQL workflow, then ran one
grouped targeted suite under `TZ=Asia/Kolkata`.

## Prompt 35E · Customer portals and enquiry amendment

The owner authorized completion of reduced-scope customer-facing marketing and
tenant portal work, then approved SA-D47/SA-D48 and the official public contact
email. Codex updated the generic homepage, safe featured-profile projection,
static synthetic demo and public enquiry email flow. No live email was sent.

## Prompt 35F.1 · Approved staff-assisted credential replacement

The owner approved SA-D49–SA-D51 and authorized the existing 35F recovery
scope. Codex added tenant-scoped supervisor recovery with exact visit-bound
credential proof, same-scope replacement, encrypted receipt replay, rollback,
audit and complete-loss denial. No persistent environment or migration changes
were authorized or made.

## Prompt 35G · Integrated SaaS Build verification

The owner authorized integrated regression, canonical replay, migration and
row-preservation review, candidate construction, isolated smoke and current
image scanning. Codex verified the inherited 118-path worktree and completed
the final full Java/MySQL lifecycle, replay, pinned image build and isolated
smoke. The exact scan findings and unresolved preservation/security gates are
recorded in the Build evidence and RELEASE_SECURITY_ASSESSMENT.md.

## Prompt 35G.2.1 · Continue incomplete Build work

The owner directed completion of the retained V13 replacement-baseline
migration and SA-D54–SA-D56 tenant provisioning replay, with focused and final
integrated verification and no persistent environment changes.

## Prompt 35G.2.2 · Close remaining provisioning checks

The owner requested targeted rollback, expiry, disclosure, cross-tenant and
current-authorization verification, reusing the unchanged candidate and
prior integrated evidence where production inputs remain identical.

## Prompt 36 · Formal Build finalization review

The owner requested an evidence-only reconciliation of Stage 3, tenant outcome
expiry, candidate preservation, release obligations and an owner-managed Git
procedure. Stage 4 and Git mutations were not authorized in this checkpoint.

## Prompt 36.1 · Minimum Build browser gate

The owner requested representative rendered customer journeys in both booking
modes, staff operations and desktop/mobile checks on the inactive candidate,
using isolated disposable infrastructure. Comprehensive Stage 4 acceptance
and public-release gates were to remain open.

### Prompt 36.2 · Alternative local browser verification

The owner authorized direct local Chrome/CDP automation after the previous browser host failed, isolated candidate deployment, minimum customer/staff/responsive checks, and a scoped correction if a blocking defect appeared. No persistent activation, Git mutation or Stage 4 work was authorized.
