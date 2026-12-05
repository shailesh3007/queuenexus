# QueueNexus

**Less Waiting. Fairer Queues. Smarter Service.**

QueueNexus is a proposed intelligent service orchestration platform that balances sequence and time-window reservations, walk-ins, verified priorities, and available service capacity. It addresses uncertain waits, unused capacity when reservations fail to arrive, and queue decisions that staff and customers struggle to explain.

The proposed differentiators are arrival-aware dispatch, bounded overtaking, routing to compatible counters, explainable decisions, and repeatable policy comparison. The initial demo uses a synthetic diagnostic centre. Counter 1 serves General Registration and Blood Sample Collection. Counter 2 serves General Registration only. The engine will model services and counters generically.

## Competition and status

GeeksforGeeks × OpenAI Codex Challenge · one developer · one month

**Stage 1 — Understand is complete and approved. Stage 2 — Plan is complete and approved.** D-01–D-06, P-01–P-09, C-01/C-02 and ED-01–ED-15 are owner-approved. The owner accepted [final design verification](docs/planning/FINAL_DESIGN_VERIFICATION.md) and authorized Stage 2 publication. Stage 3 — Build is in progress. The owner authorized S01 Packages 14A–14C from the restored S00 foundation. The submission date is owner-confirmed as December 31, 2026. [Calendar feasibility](docs/planning/DELIVERY_BASELINE.md) The repository contains the S00 foundation and the planning baseline. S01 now includes window booking, customer authority, staff-verified admission, and the isolated FIFO service lifecycle. The [competition evidence index](evidence/README.md) tracks all eight stages.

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

## Run QueueNexus locally

Prerequisites are JDK 21, Docker with the Compose plugin, and dependency registry access. This single Maven project uses Maven Wrapper 3.3.4 with Maven 3.9.14, Spring Boot 3.5.16 and configured MySQL image `mysql:8.4.13`. The production-safe base profile requires external database configuration and secure session cookies. The synthetic initializer is opt-in and only available with `local` or `demo`, never `prod`.

SEC-01 overrides Spring Boot's managed MySQL Connector/J version to 26.10.0. The verified `mysql:8.4.13` image contains Oracle's 8.4.13.1 security update even though SQL reports 8.4.13. Verify the image digest and package build when using a fresh or cached image. [Advisory review and verification evidence](evidence/03-build/STAGE_SUMMARY.md)

1. Copy `.env.example` to `.env` and replace the database, separate MySQL root and optional staff passwords with private local values. Set `QUEUENEXUS_BOOTSTRAP_ENABLED=true` to seed the demo topology. To provision the first admin, configure its username and password (at least 12 characters, at most 72 UTF-8 bytes). Subsequent starts keep existing hashes and configuration.
2. Run `docker compose up --build -d`. Open `http://127.0.0.1:8080/` and sign in at `/staff/login`. MySQL is bound to host loopback port 3307 for local access. The app starts only after MySQL passes its service health check.
3. Check `/actuator/health/readiness`. Stop the local stack with `docker compose stop` to retain its data. The persistent volume is not a backup.

For host development start `docker compose up -d mysql`, select JDK 21, export the app database settings from your local configuration, and set `QUEUENEXUS_DB_URL=jdbc:mysql://127.0.0.1:3307/queuenexus?connectionTimeZone=UTC`. Run `TZ=UTC ./mvnw spring-boot:run -Dspring-boot.run.profiles=local`. `QUEUENEXUS_BIND_ADDRESS` and `QUEUENEXUS_PORT` default to loopback and 8080 on the host. Flyway applies the foundation and identifier migrations, `V3__window_booking.sql`, and `V4__fifo_service_lifecycle.sql`. Hibernate validates the schema and open-in-view is disabled. The datasource initializes sessions in UTC. `QUEUENEXUS_ESTABLISHMENT_ZONE` controls the synthetic establishment timezone on initial seed.

Run `./mvnw --version` to confirm JDK 21. `./mvnw test` runs the unit tests, and `./mvnw clean verify` runs unit and required integration tests and emits JaCoCo reports. The default integration path starts MySQL 8.4.13 through Testcontainers. For a fresh, task-owned loopback MySQL schema named `queuenexus_it` or `queuenexus_it_<suffix>`, explicitly set the three `QUEUENEXUS_IT_DB_URL`, `QUEUENEXUS_IT_DB_USER` and `QUEUENEXUS_IT_DB_PASSWORD` variables before `verify`. This alternate path applies to the S00 suite. The booking suite always starts real MySQL with Testcontainers. Do not point it at a work or production database.

S00 exposes landing, staff login, an authenticated workspace, administrator read-only counter configuration, and shallow health probes. Staff authentication uses database-backed roles, current account and grant checks, BCrypt, CSRF and server-side sessions. The browser booking, reception and FIFO counter workflows reuse these staff sessions and the existing application commands. [S00 verification evidence](evidence/03-build/STAGE_SUMMARY.md)

### Docker Desktop verification on Linux

Select the existing JDK 21 for this shell if an older Java is active. Adjust the JDK path to match your installation.

```bash
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64
export PATH="$JAVA_HOME/bin:$PATH"
java -version
javac -version
./mvnw --version
```

Use the Docker Desktop host socket for Maven and Docker commands, and give Testcontainers helpers the socket path inside the Docker environment.

```bash
export DOCKER_HOST="unix://${HOME}/.docker/desktop/docker.sock"
export TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE=/var/run/docker.sock
docker version
env -u QUEUENEXUS_IT_DB_URL -u QUEUENEXUS_IT_DB_USER -u QUEUENEXUS_IT_DB_PASSWORD \
  TZ=UTC ./mvnw -B -ntp clean verify
```

For a dedicated smoke test, prepare a private temporary environment file using the variable names in `.env.example`. Set distinct synthetic passwords, enable bootstrap if testing sign-in, and choose unused loopback ports. Use a separate Compose project name with `docker compose -p <project> --env-file <file> config --quiet`, then use the same project and environment flags for the Compose `build` and `up -d --wait` commands. Check `/actuator/health/readiness` and `/actuator/health/liveness` on the selected app port. Run Compose `down` with those same flags to remove the project's containers and network while retaining the database volume. Remove the temporary file afterward.

Prompt 10 ran 3 unit and 10 integration tests on isolated native MySQL 8.0.46. It also verified the packaged JAR locally. That run remains historical. The native Docker socket connection failure remains undiagnosed. See the stage summary for the current Docker Desktop, MySQL 8.4.13, image and Compose results. S00 restoration and CI metadata are recorded under Prompt 13R. This package is local work. [S00 verification evidence](evidence/03-build/STAGE_SUMMARY.md)

## Exercise window booking and private handoff

Use the host-development setup above with the `local` profile and an isolated synthetic database. Enable `QUEUENEXUS_BOOTSTRAP_ENABLED=true` and `QUEUENEXUS_BOOKING_SEED=true`. The seed adds a rolling seven-day fixture when the local application starts. It preserves existing configuration and reservations. For assisted booking, set a separate synthetic `QUEUENEXUS_DEMO_RECEPTIONIST_USERNAME` and `QUEUENEXUS_DEMO_RECEPTIONIST_PASSWORD` using the same password rules as the admin fixture. Never use a real password in source or evidence.

Set `QUEUENEXUS_DELIVERY_ACTIVE_KEY` to a key identifier and supply `QUEUENEXUS_DELIVERY_KEYS` as comma-separated `id:base64` entries. Supply 32 random bytes per key from external private configuration. For an isolated demo, `openssl rand -base64 32` generates the value. Keep the same keyring for a restart test. New issuance requires an active key. Keep retired keys only for decrypting still-valid delivery. After restoring allocator state, use fresh key material and do not reactivate an older key.

1. Read `GET /api/v1/catalog/services`. Retain the session cookie and the CSRF response header in the same client. Send that header on browser mutations, including `POST /api/v1/customer/context`, and retain the customer context cookie.
2. Read `GET /api/v1/catalog/services/{service}/sessions?date=YYYY-MM-DD` and `GET /api/v1/catalog/sessions/{id}/availability?serviceCode=REGISTRATION&date=YYYY-MM-DD`. A listing makes no capacity reservation.
3. Send `POST /api/v1/bookings` with the returned `sessionId`, `inventoryId`, case-sensitive `serviceCode` and `businessDate`. Use a freshly generated UUIDv4 `Idempotency-Key` and keep that key for retries of the same intent. Read current private status via `GET /api/v1/bookings/{id}`. Cancel with `POST /api/v1/bookings/{id}/cancel` and its own key. The cutoff stops new bookings. Cancellation can release unused quota after the booking cutoff without reopening the window. An unclaimed booking expires at its exclusive claim deadline even if the reconciler is late.
4. In another customer context, submit the appropriate credential only in the POST body of `/api/v1/customer/credentials/exchange`. Use `VIEW` for status and `MANAGE` for management. Explicit replacement requires current management authority and the expected credential ID. The original authorized booking retry can return its original still-valid credentials within 15 minutes. Keep credentials out of command history, saved HTTP traces, shared screens, URLs and logs.
5. For a verified in-person customer, sign in as a receptionist and send `POST /api/v1/staff/bookings?printable=true` with the same selection nested under `booking`, a stable opaque UUID `recipientReference` and `verifiedPresent: true`. Assign the opaque reference to this recipient at the desk and keep it constant across retries. Print and hand the private receipt only to that customer. No phone, email or account is required. The application applies no-store and retains no plaintext receipt. Physical handling and workstation print history remain the operator's responsibility.

The local listener is for synthetic exercise. Production cookies require HTTPS. Public TLS, backup restoration, deployment image provenance and the release verification gates remain separate. [API contract](docs/design/API_CONTRACT.md) · [S01 traceability and status](docs/planning/S01_READINESS_PLAN.md)

## Exercise the isolated 14B FIFO lifecycle

Start the app against a fresh, isolated synthetic database using the booking setup above. The S00 fixture still defaults to ARRIVAL_AWARE_FAIR. Select FIFO explicitly in the isolated fixture before dispatch, under the establishment coordination lock. Apply the example only to a fresh synthetic database with no admissions or assignments.

```sql
START TRANSACTION;
SELECT ec.est_id FROM est_coordination ec JOIN establishment e ON e.id=ec.est_id
  WHERE e.code='demo' FOR UPDATE;
UPDATE establishment SET policy='FIFO' WHERE code='demo'
  AND NOT EXISTS (SELECT 1 FROM ticket);
COMMIT;
```

Provide a separate synthetic receptionist and operator. To prepare the operator in an isolated database, bootstrap a second synthetic account with the existing receptionist seed options, stop the app, and set that second account's role to COUNTER_OPERATOR in the fixture. Use the configured demonstration usernames in place of the synthetic names below. The explicit grant applies to C1. The existing receptionist or the operator can Call Next with that grant, and only the operator can start and complete service. The administration UI for managing grants is outside this package.

```sql
START TRANSACTION;
SELECT ec.est_id FROM est_coordination ec JOIN establishment e ON e.id=ec.est_id
  WHERE e.code='demo' FOR UPDATE;
DELETE r FROM staff_role r JOIN staff_account a ON a.id=r.staff_id
  JOIN establishment e ON e.id=a.est_id
  WHERE e.code='demo' AND a.username='demo-operator' AND r.role='RECEPTIONIST';
INSERT INTO staff_role (staff_id, role)
  SELECT a.id, 'COUNTER_OPERATOR' FROM staff_account a JOIN establishment e ON e.id=a.est_id
  WHERE e.code='demo' AND a.username='demo-operator';
UPDATE staff_account a JOIN establishment e ON e.id=a.est_id
  SET a.auth_version=a.auth_version+1 WHERE e.code='demo' AND a.username='demo-operator';
INSERT INTO staff_counter (est_id, staff_id, counter_id)
  SELECT a.est_id, a.id, c.id FROM staff_account a
    JOIN establishment e ON e.id=a.est_id JOIN counter c ON c.est_id=a.est_id
  WHERE e.code='demo' AND a.username IN ('demo-reception','demo-operator') AND c.code='C1';
COMMIT;
```

| Operation | Request |
| --- | --- |
| Verify arrival | Reception POST to /api/v1/staff/bookings/{id}/check-in with sessionId, serviceCode, businessDate and verifiedPresent. Claim a window at or after its early boundary and before its original exclusive deadline. |
| Admit a walk-in | Reception POST to /api/v1/staff/walk-ins with the same admission fields while the session admits walk-ins. Use printable=true for private, phone-free status credential handoff. |
| Call Next | Reception or operator POST to /api/v1/staff/counters/{id}/call-next with an empty object or no body. Use the actor's exact counter grant. FIFO chooses the oldest eligible compatible ticket. |
| Start or complete | Scoped operator POST to /api/v1/staff/assignments/{id}/start with expectedState CALLED, or to /complete with expectedState IN_SERVICE. Start before startBefore. |
| Private tracking | GET /api/v1/tickets/{id} with the linked reservation authority or exact walk-in VIEW grant exchanged through the existing credential endpoint. Only a valid private grant enables status. |

Use the same CSRF header and operation-key practices as booking. The application reconciles expired calls through the internal job and keeps the original deadline across restart. The two-minute cutoff remains exclusive even while the job is behind. Wait for the customer and perform physical service outside the command transaction. Return and recovery workflows, advanced scheduling, and deployment remain separate. [API contract](docs/design/API_CONTRACT.md) · [14B checklist](docs/planning/S01_READINESS_PLAN.md#prompt-14b--implementation-checklist)

## S01 browser walkthrough

Use the isolated local startup, synthetic staff bootstrap, and explicit FIFO fixture steps above. Open the loopback URL over a browser that supports JavaScript modules and Web Crypto. For host development, run MySQL with Compose and start the local Spring profile with the documented database settings, optional booking seed, and private delivery keyring. The default release configuration keeps its existing dispatch policy. A runtime using the advanced policy does not silently switch to FIFO.

| Page | What to do |
| --- | --- |
| /book | Select a service, business date, session and window. Confirm the exact selection, then open private status or retain the two distinct credentials. Availability is advisory until the command commits. |
| /access | Submit a private status or management credential. A public reference or display number carries no authority. Management enables cancellation only while the booking is eligible. |
| /booking/{id} and /ticket/{id} | Read your visit, claim deadline, status and assigned counter when applicable. Refresh manually when connectivity returns. |
| /staff/reception | Look up a public booking reference, verify presence, then check in. Use the intake form for assisted booking or phone-free walk-in, and print a private receipt only when needed. |
| /staff/counters and /staff/counters/{id} | Select a granted counter, call the next eligible customer, and use Start or Complete with a scoped operator account. The displayed deadline comes from the server. |
| /staff/operations and /staff/admin | A supervisor can view counter availability and occupancy. An administrator can view counter configuration. The existing role rules govern operational mutations. |

When the browser cannot confirm a mutation, use **Retry original action** on the same page. This keeps the original operation key in page memory. If the page was closed, check the committed visit or counter state before starting a new action. Clear the private receipt before serving the next customer. App restart may require signing in again with staff credentials. The system keeps the original call cutoff and reconciles an unanswered call to SKIPPED. Contact reception for an operational decision. The browser exposes no return or recovery action in this package.

Stop the isolated host app when finished and use the same Compose project and environment arguments with `docker compose down`. Retain the database volume. Deployment HTTPS, backup restoration, advanced outage reconciliation and formal S01 acceptance remain separate gates.
