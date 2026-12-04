# QueueNexus

**Less Waiting. Fairer Queues. Smarter Service.**

QueueNexus is a proposed intelligent service orchestration platform that balances sequence and time-window reservations, walk-ins, verified priorities, and available service capacity. It addresses uncertain waits, unused capacity when reservations fail to arrive, and queue decisions that staff and customers struggle to explain.

The proposed differentiators are arrival-aware dispatch, bounded overtaking, routing to compatible counters, explainable decisions, and repeatable policy comparison. The initial demo uses a synthetic diagnostic centre. Counter 1 serves General Registration and Blood Sample Collection. Counter 2 serves General Registration only. The engine will model services and counters generically.

## Competition and status

GeeksforGeeks × OpenAI Codex Challenge · one developer · one month

**Stage 1 — Understand is complete and approved. Stage 2 — Plan is complete and approved.** D-01–D-06, P-01–P-09, C-01/C-02 and ED-01–ED-15 are owner-approved. The owner accepted [final design verification](docs/planning/FINAL_DESIGN_VERIFICATION.md) and authorized Stage 2 publication. Stage 3 — Build is authorized and in progress for S00 only. The submission date is owner-confirmed as December 31, 2026. [Calendar feasibility](docs/planning/DELIVERY_BASELINE.md) The repository contains the S00 engineering foundation and planning baseline. Booking and live scheduling remain future slices. The [competition evidence index](evidence/README.md) tracks all eight stages.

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

## Run the S00 foundation locally

Prerequisites are JDK 21, Docker with the Compose plugin, and dependency registry access. This single Maven project uses Maven Wrapper 3.3.4 with Maven 3.9.14, Spring Boot 3.5.16 and configured MySQL image `mysql:8.4.13`. The production-safe base profile requires external database configuration and secure session cookies. The synthetic initializer is opt-in and only available with `local` or `demo`, never `prod`.

SEC-01 overrides Spring Boot's managed MySQL Connector/J version to 26.10.0. The verified `mysql:8.4.13` image contains Oracle's 8.4.13.1 security update even though SQL reports 8.4.13. Verify the image digest and package build when using a fresh or cached image. [Advisory review and verification evidence](evidence/03-build/STAGE_SUMMARY.md)

1. Copy `.env.example` to `.env` and replace the database, separate MySQL root and optional staff passwords with private local values. Set `QUEUENEXUS_BOOTSTRAP_ENABLED=true` to seed the demo topology. To provision the first admin, configure its username and password (at least 12 characters, at most 72 UTF-8 bytes). Subsequent starts keep existing hashes and configuration.
2. Run `docker compose up --build -d`. Open `http://127.0.0.1:8080/` and sign in at `/staff/login`. MySQL is bound to host loopback port 3307 for local access. The app starts only after MySQL passes its service health check.
3. Check `/actuator/health/readiness`. Stop the local stack with `docker compose stop` to retain its data. The persistent volume is not a backup.

For host development start `docker compose up -d mysql`, select JDK 21, export the app database settings from your local configuration, and set `QUEUENEXUS_DB_URL=jdbc:mysql://127.0.0.1:3307/queuenexus?connectionTimeZone=UTC`. Run `./mvnw spring-boot:run -Dspring-boot.run.profiles=local`. `QUEUENEXUS_BIND_ADDRESS` and `QUEUENEXUS_PORT` default to loopback and 8080 on the host. Flyway applies `V1__foundation.sql` and `V2__case_sensitive_identifiers.sql`. Hibernate validates the schema and open-in-view is disabled. The datasource initializes sessions in UTC. `QUEUENEXUS_ESTABLISHMENT_ZONE` controls the synthetic establishment timezone on initial seed.

Run `./mvnw --version` to confirm JDK 21. `./mvnw test` runs the unit tests, and `./mvnw clean verify` runs unit and required integration tests and emits JaCoCo reports. The default integration path starts MySQL 8.4.13 through Testcontainers. For a fresh, task-owned loopback MySQL schema named `queuenexus_it` or `queuenexus_it_<suffix>`, explicitly set the three `QUEUENEXUS_IT_DB_URL`, `QUEUENEXUS_IT_DB_USER` and `QUEUENEXUS_IT_DB_PASSWORD` variables before `verify`. This alternate path uses real MySQL and does not replace the Docker verification gate. Do not point it at a work or production database.

S00 exposes landing, staff login, an authenticated workspace, administrator read-only counter configuration, and shallow health probes. Staff authentication uses database-backed roles, current account and grant checks, BCrypt, CSRF and server-side sessions. Account administration writes, booking, ticket lifecycle, scheduling, recovery, replay and public deployment are outside this slice. [S00 verification evidence](evidence/03-build/STAGE_SUMMARY.md)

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

Prompt 10 ran 3 unit and 10 integration tests on isolated native MySQL 8.0.46. It also verified the packaged JAR locally. That run remains historical. The native Docker socket connection failure remains undiagnosed. See the stage summary for the current Docker Desktop, MySQL 8.4.13, image and Compose results. Remote CI and publication require separate owner action. [S00 verification evidence](evidence/03-build/STAGE_SUMMARY.md)
