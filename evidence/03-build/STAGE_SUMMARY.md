# Stage 3 · Build

**Stage 3 in progress. S00 security remediation passed local verification and awaits publication review.** Prompt 12 identified the affected MySQL driver. Prompt 12A replaced it and passed Maven verification before a Docker Desktop outage. Prompt 12A.1 completed the interrupted Compose and operational checks after owner-performed recovery. Publication and remote CI remain pending. Merge and S01 require separate authorization.

S00-01 delivers the Java 21/Maven foundation, V1 migration, generic configuration, local Compose and CI harness. S00-02 delivers externally provisioned local/demo bootstrap, BCrypt staff sessions, authoritative account checks, CSRF, role and counter-scope foundation, and a read-only administrative configuration view. These are engineering foundations, with booking, active queue and dispatch, scheduling/fairness, customer credential delivery, correction/recovery and replay deferred to approved slices.

The accelerated calendar is **188 gross / 150.4 productive hours** versus a **148-hour** implementation and release forecast, with **2.4 hours** nominal contingency. S00 allocation is 12 hours, with target December 6, 2026. Submission date is December 31, 2026, exact cutoff unverified. The 135-hour target is unvalidated. Re-estimate after S01. No elapsed effort or productivity gain is claimed. [Calendar](../../docs/planning/DELIVERY_BASELINE.md)

## Prompt 10 · Historical verification

- JDK and compiler 21.0.12.1, Maven 3.9.14 via Apache Wrapper 3.3.4. The shell also had Java 17 and Maven 3.6.3 defaults. Ubuntu 22.04.5 LTS, Git 2.34.1, Docker CLI 28.0.4 and Compose v2.34.0-desktop.1.
- `./mvnw -B -ntp clean verify` ran against a fresh, task-owned loopback MySQL **8.0.46** schema with 3 unit and 10 integration tests, no failures or skips. Flyway applied V1 once and validated it on restart. MySQL tests covered binary UUID, foreign keys, shared JDBC/JPA visibility and rollback, account and grant revalidation, role/CSRF controls, login/logout, expiry, safe health and bootstrap idempotence.
- Packaged JAR smoke checks passed on the local profile for landing, local CSS, staff redirect, valid CSRF login, admin read view and restart persistence. A separate production-profile launch returned Secure, HttpOnly and SameSite=Lax session cookies. Readiness returned 503/DOWN when the owned MySQL instance stopped, and liveness stayed HTTP 200/UP.
- JaCoCo recorded **235 covered and 19 missed foundation lines**. This is not scheduling coverage.
- Compose configuration parsed with `docker compose --env-file .env.example config --quiet`. Neither existing Docker socket exposed a running daemon, so the configured MySQL 8.4.13 image, Docker build/startup and Testcontainers execution were not verified locally. CI is defined with the default MySQL Testcontainers path and has not run remotely.
- Task-owned app and native MySQL processes were stopped. No containers or Docker volumes were created, removed or reset.

[Implementation decisions](DECISION_LOG.md) · [Usage](CODEX_USAGE.md) · [Verbatim prompt](CODEX_PROMPTS.md) · [Setup](../../README.md)

## Prompt 11 · Docker Desktop verification

### Environment and test evidence

- OpenJDK and javac 21.0.12.1 were already selected. Maven 3.9.14 via Wrapper 3.3.4 reported that JDK. Docker Desktop 4.40.0 ran Engine 28.0.4 with 8 CPUs and 3.675 GiB memory. The CLI was 28.0.4 and Compose was v2.34.0-desktop.1. Docker access required approved execution outside the socket-restricted sandbox. Docker reported an unconfined seccomp profile, `DOCKER_INSECURE_NO_IPTABLES_RAW` and the internal insecure hub proxy registry. The native Docker socket failure remains undiagnosed.
- Final `./mvnw -B -ntp clean verify` used session-local `DOCKER_HOST=unix://${HOME}/.docker/desktop/docker.sock` and `TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE=/var/run/docker.sock`. It explicitly unset `QUEUENEXUS_IT_DB_URL`, `QUEUENEXUS_IT_DB_USER` and `QUEUENEXUS_IT_DB_PASSWORD`. Testcontainers 1.21.4 detected Desktop, started official Ryuk 0.12.0 and a fresh `mysql:8.4.13` container, and waited for JDBC readiness. `SELECT VERSION()` asserted MySQL 8.4.13.
- Surefire reported **3 unit tests** and Failsafe reported **12 integration tests**. Across the **15 total**, failures, errors and skips were all **0**. Ten tests cover security-related behavior, including two unit tests and eight integration tests covering authentication, authority, health exposure and controlled provisioning. The initial pull-related errors remain recorded in the usage log.
- JaCoCo reported **237 covered, 17 missed, 254 total lines (93.31%)**, and **62 covered, 30 missed, 92 total branches (67.39%)** for the foundation.
- Flyway applied V1 and V2 to an empty schema. Both restarts opened the migrated schema at version 2 without reapplying V1. Hibernate schema validation passed. Assertions covered the foundational InnoDB tables and Flyway history, canonical binary UUIDs, shared JPA/JDBC connection identity and visibility, rollback of both writes, READ COMMITTED, and rejection of duplicate usernames and invalid counter references. The grant fixture persists the staff account and role with JPA and uses JDBC for the grant. Separate revocation probes inject committed database changes between requests.
- Security checks covered BCrypt cost 12 and stored hashes, valid/invalid/disabled logins, role and counter scope, session fixation, CSRF on login and logout, logout invalidation, the servlet container's 30-minute idle setting and deterministic rejection at 12 hours. A real production-profile HTTP request confirmed Secure, HttpOnly and SameSite=Lax cookie flags, frame denial, content-type protection and the absence of an anonymous staff registration flow. Thymeleaf used escaped output, the frontend used local assets, and health exposure was restricted.
- Flyway 11.7.2 warned it had not tested MySQL 8.4 and reported 8.1 as its latest supported version. Fresh migration, schema validation and restart succeeded on the actual target. The dependency and MySQL target remain pinned to the S00 baseline.

### Image build

`docker compose -p queuenexus-p11 --env-file .env.example build` succeeded with the corrected Dockerfile. The build used `eclipse-temurin:21-jdk-jammy` at `sha256:d8f38a1b0dd10ea48bfdd161614157d29ef6154ca86371446dcd54cadcda8faf`. The runtime used `eclipse-temurin:21-jre-jammy` at `sha256:a1f290685211bdddc1bae17d9de360807e6e2c21db84111d9420416786905e9c`. The local image `queuenexus-p11-app` is `sha256:6295595d06a8f3de9c357efc8817b9399c97dd2abcfa039ff36885bc07cbf5e3`, 353,981,682 bytes as reported by Docker. It runs as `10001:10001` and launches `java -jar /app/queuenexus.jar`. The packaged JAR showed the configured stable entry timestamp. The runtime image build used no application credentials. The approved build retains the Maven distribution checksum and uses mutable Temurin tags, whose resolved digests are recorded above.

### Compose, restart and outage

- Started `mysql` and `app` with `docker compose -p queuenexus-p11 --env-file <temporary-file> up -d --no-build --wait --wait-timeout 150`. Both services reported healthy. MySQL reported 8.4.13 and Flyway applied V1 and V2 to the fresh volume. The app was published only on `127.0.0.1:37057` and MySQL only on `127.0.0.1:60471`.
- Landing, bundled CSS and staff login returned HTTP 200. Anonymous `/staff` redirected with 302. CSRF-bearing staff sign-in returned 302 and the workspace and read-only administrator pages returned 200. `/actuator/env` and `/actuator/metrics` returned 403.
- App restart and app recreation with a different bootstrap password both recovered readiness. The original credentials still signed in. The staff hash, one staff account, one provisioning audit event, establishment configuration, counter/service identities and capabilities, and Flyway versions, checksums and install times matched the initial snapshot.
- Stopped only the isolated MySQL container. Readiness returned **503/DOWN** and liveness remained **200/UP**. After starting MySQL, readiness and liveness returned **200/UP**, persistence checks passed, and staff sign-in and staff/admin rendering succeeded again.
- Compose `down` removed the two project containers and project network, preserving `queuenexus-p11_mysql-data`. The temporary credential file was deleted. The app image remains local. Backup restoration and secure deployment are later release gates.

### Review and remaining gates

The GitHub Actions workflow specifies Java 21, the Maven Wrapper's full verification lifecycle, immutable action pins, read-only repository permission, and Surefire, Failsafe and JaCoCo artifacts. The hosted job supplies no external integration DB overrides and has no deployment step. Remote CI and publication remain pending. S00-01 and S00-02 cover foundational behavior only. Booking and dispatch concurrency, customer credentials, release TLS and backup restoration remain separate gates. Inspect the recorded Flyway compatibility and Docker Desktop security warnings during human review.

Branch `feature/s00-engineering-foundation`, HEAD `36e47012f96f8db756f7e0272a409caeb63a2b25`, empty index. The initial tree had 8 tracked modifications and 43 untracked files. The final tree has 8 tracked modifications and 44 untracked files. Prompt 11 changed `.dockerignore`, `Dockerfile`, `pom.xml`, `FoundationIT.java`, `README.md`, `docs/OPEN_QUESTIONS.md`, and the four Stage 3 evidence files, and added `V2__case_sensitive_identifiers.sql`. Git diff checks, new-file whitespace checks and common secret-pattern screening passed. The ignored IDE files were preserved. The original research PDF matched HEAD at SHA-256 `d8d08acdc0eb4ebf271df4da3790ad0f9f947fc76a9c06f765b1cefd22c43d98`. No changes were staged, committed, pushed or merged. S01 remains unauthorized.

The final Maven rerun used `TZ=UTC` and retained the same test totals and coverage. The host and container JARs matched byte for byte at SHA-256 `ef04d162368af0b8f70bf9fe8dde601536f9db50712002d1f75da8aebf8c10a5`. Before matching the build timezones, their entry contents matched but ZIP timestamp metadata differed.

## Prompt 12 · Final review paused before staging

- The fresh Java 21.0.12.1 and Maven 3.9.14 run used `TZ=UTC ./mvnw -B -ntp clean verify` with all three external integration database overrides unset and Docker Desktop enabled. MySQL 8.4.13 ran 12 integration tests alongside 3 unit tests. All 15 passed with no failures, errors or skips. JaCoCo recorded 237 of 254 lines (93.31%) and 62 of 92 branches (67.39%).
- A separate temporary MySQL 8.4.13 instance applied V1, accepted linked synthetic establishment, counter and service records, and then applied V2. The relationships, codes and binary IDs persisted. The three code columns used `utf8mb4_0900_as_cs`, migration validation passed, and a subsequent migration check was a no-op. The instance used temporary in-memory database storage and was stopped after verification.
- The dependency tree and packaged JAR confirmed MySQL Connector/J 9.7.0. Oracle's July advisory lists that version under CVE-2026-61082 for the MySQL protocol used by S00 JDBC. The exact reachability in the loopback demo was not established. The owner must approve the cross-series move to a supported Connector/J release or explicitly review the residual risk. [Oracle advisory](https://www.oracle.com/security-alerts/cpujul2026.html) · [Connector/J developer guide](https://docs.oracle.com/cd/E17952_01/connector-j-en/index.html)
- Prompt 11's Compose, sign-in, restart and outage checks remain historical evidence for the same runtime files. The follow-up before Prompt 12 independently confirmed healthy Compose startup and successful migrations. The native Docker socket issue and Docker Desktop environment warnings remain open.
- Local and remote `main` were both observed at `36e47012f96f8db756f7e0272a409caeb63a2b25`. The remote feature branch was absent. The local index is empty. Publication and remote CI await resolution of the driver finding.

## Prompt 12A · SEC-01 regression

- The Boot-managed Connector/J dependency changed from 9.7.0 to 26.10.0 at runtime. The effective POM and tree confirmed the override, with no additional resolved dependency changes. Oracle lists the previous version as affected by CVE-2026-61082 and recommends the replacement release, which is outside the affected range. The official Connector/J guide supports JRE 8+, MySQL 8.4+ and JDBC 4.2. No JDBC settings or compatibility code changed. [Advisory findings and scope](DECISION_LOG.md#prompt-12a--sec-01-and-advisory-dispositions)
- Java 21.0.12.1, Maven 3.9.14 and Wrapper 3.3.4 ran `TZ=UTC ./mvnw -B -ntp clean verify` with the three external DB overrides unset. Docker Desktop Engine 28.0.4, Testcontainers 1.21.4 and Ryuk 0.12.0 started a fresh database. SQL reported MySQL 8.4.13. The image uses the 8.4.13.1 RPM update. Flyway 11.7.2 applied V1 and V2, and Hibernate validated the schema. The Flyway untested-version warning recurred.
- All 3 unit and 12 integration tests passed. The 10 security-related tests are included in that total. Failures, errors and skips were zero. JaCoCo reported 237 covered and 17 missed lines (93.31%) and 62 covered and 30 missed branches (67.39%). The tests covered binary UUIDs, shared JDBC/JPA transactions and rollback, READ COMMITTED, constraints, application restart and bootstrap retention, current staff authority, CSRF, sessions and secure cookies.
- `target/queuenexus-0.1.0-SNAPSHOT.jar` contains one MySQL JDBC driver, `mysql-connector-j-26.10.0.jar`. `docker compose -p queuenexus-12a-etnvnqan --env-file <temporary-file> build` succeeded. Application image `sha256:c9dfbce161afd21619dcc48d8c37e31e17c3e10140adccbea87450b4bb325021` is 353,993,313 bytes and configured as UID:GID 10001:10001. The Temurin build and runtime digests were `sha256:d8f38a1b0dd10ea48bfdd161614157d29ef6154ca86371446dcd54cadcda8faf` and `sha256:a1f290685211bdddc1bae17d9de360807e6e2c21db84111d9420416786905e9c`. The image ran a checksum probe that returned the same JAR SHA-256 as the host, `15f6e13d66f82c5cbb381a4247cbe351a5ac5713ab9f828b66a04acaea8f7e5c`.
- Docker Desktop lost its route to the VM engine during a redundant JAR copy, before Compose services started. The API returned HTTP 500 on ping, version and container queries. The native socket was also unreachable. The stalled copy client was terminated and temporary credentials and partial files were removed. No Compose services or database volume were created by this run. A stopped extraction container named `queuenexus-12a-etnvnqan-jar` may remain because the API rejected cleanup. Prior volumes and images were preserved. The fresh checks still due are populated V1-to-V2, Compose smoke, container restart and persistence, and database outage and recovery. Prompt 11 results remain historical.
- Branch and HEAD are unchanged, the index is empty, and the research PDF checksum is unchanged. The normal CI workflow will use the POM override when an authorized branch is published. The approved delivery baseline and S01 re-estimation checkpoint remain in force.

## Prompt 12A.1 · SEC-01 verification completed

- The owner restarted Docker Desktop after reproducing the HTTP 500, verified the image and existing volumes, removed the old extraction container, and ran `hello-world`. Codex confirmed the container's absence, the preserved artifacts, and a responsive Engine 28.0.4 and Compose 2.34.0-desktop.1. The Desktop VM reported 8 CPUs and 3.675 GiB. The non-default seccomp and insecure iptables warnings recurred. The prior registry proxy warning remains historical and the root cause of the earlier outage is undiagnosed.
- Fresh Java 21.0.12.1 and Maven 3.9.14 verification used `TZ=UTC ./mvnw -B -ntp clean verify`, Docker Desktop, Ryuk and no external DB overrides. All **3 unit and 12 integration tests** passed, including 10 security-related tests counted within those totals. Failures, errors and skips were zero. JaCoCo reported **237/254 lines (93.31%)** and **62/92 branches (67.39%)**. The fresh suite covered Hibernate validation, UUIDs, shared JPA/JDBC transactions and rollback, READ COMMITTED, constraints, staff authorization and production cookie and header behavior.
- The effective POM and tree still resolve Connector/J 26.10.0 as the sole MySQL JDBC driver. The fresh packaged inventory contains only `mysql-connector-j-26.10.0.jar`. Its SHA-256 `15f6e13d66f82c5cbb381a4247cbe351a5ac5713ab9f828b66a04acaea8f7e5c` matches the checksum computed inside the preserved image. The app image `sha256:c9dfbce161afd21619dcc48d8c37e31e17c3e10140adccbea87450b4bb325021` is 353,993,313 bytes and the real Compose process ran under UID:GID 10001:10001 with Temurin 21.0.13.1+2.
- In `queuenexus-p12a1-vvwgcsti`, a temporary Compose override reused the verified app image and disabled image pulls. The running MySQL image ID was `sha256:33f341bb4280a492e81e481adfb539cfaf0f47e3874bdf8f28f3fcb8fc13fd9a`. Official tags 8.4.13 and 8.4.13.1 shared index `sha256:dda33f32f0a2dce4cdbf3ffc3ea4db2a99d8f3fa4f22ad41986995f5b9fa46e5` and amd64 manifest `sha256:8ab06871f85315a16804c7d32308089e969b40760267cac32ba7f7c5e62de090`. Server and native client were both owned by `mysql-community-server-minimal-8.4.13.1-1.el9.x86_64`. SQL reported 8.4.13.
- Flyway 11.7.2 initially targeted V1 on a fresh volume. The normal bootstrap wrote a linked synthetic establishment, services, counters, capability relationships, staff account and audit record. Removing the target override applied V2 with Connector/J 26.10.0. The binary IDs and records matched the V1 snapshot, V1 history retained its checksum and install time, and all three code columns used `utf8mb4_0900_as_cs`. SQL accepted the case variant in a rolled-back transaction, rejected a duplicate with error 1062 and rejected a missing counter reference with error 1452. Hibernate initialized with validation enabled. Later startup found schema V2 current and applied zero additional migrations. The Flyway warning recurred.
- Both services became healthy and bound only to loopback. Landing, CSS, login, workspace and administrator pages returned HTTP 200. Anonymous staff access and successful sign-in redirected with 302. Invalid credentials redirected to the login error with 302, missing CSRF returned 403, and an authenticated operator could open the workspace but received 403 from the admin page. The environment, metrics and direct DB health component paths returned 403. Root health returned status and the built-in group names. The probes returned status only.
- App restart, app recreation with a changed bootstrap password and database restart passed. The original password worked, the saved hash and provisioning audit row matched, and configuration and migration history were preserved. Database outage yielded readiness **503/DOWN** and liveness **200/UP**. Restoration returned both to **200/UP**, with persistence and staff sign-in verified again.
- Both task projects' containers and networks were removed. The existing volumes and app images were preserved, along with `queuenexus-p12a1-hyvmgsiv_mysql-data` and `queuenexus-p12a1-vvwgcsti_mysql-data`. Temporary credentials and files were removed. No application or dependency source changed in this continuation. No material publication blocker remained in the reviewed S00 configuration. TLS deployment, backup restoration and remote CI remain open. [Final security dispositions](DECISION_LOG.md#prompt-12a1--final-sec-01-disposition)

## Prompt 12B · Reviewed publication candidate

- The owner accepted Prompt 12A.1 and authorized one S00 feature-branch commit and exact-SHA CI verification. Initial local branch was `feature/s00-engineering-foundation` at `36e47012f96f8db756f7e0272a409caeb63a2b25` with eight modified tracked files, 44 untracked files, and an empty index. Local and remote main matched that SHA. The successful remote query returned no S00 feature ref. Publication and remote CI were pending during this review.
- Fresh Java 21.0.12.1 and Maven 3.9.14 verification used UTC, Docker Desktop, real MySQL Testcontainers with Ryuk, and no external integration database overrides. All 3 unit and 12 integration tests passed, including 10 security-related tests, with zero failures, errors or skips. JaCoCo reported 237/254 lines (93.31%) and 62/92 branches (67.39%).
- The packaged JAR has only Connector/J 26.10.0. Its hash again matched the preserved app image JAR. The published MySQL tag still returned the verified amd64 manifest and the local image contained the 8.4.13.1 server and client RPM. No runtime source, migration, Compose or dependency change was made. The populated migration, Compose smoke, restart and outage evidence from Prompt 12A.1 remains applicable. The exact-SHA GitHub results are recorded separately after publication.

## Prompt 12C · Controlled CI deferral

**S00_LOCALLY_ACCEPTED_CI_DEFERRED.** The owner accepted S00 and SEC-01 local evidence and approved temporary CI deferral. Remote CI remains mandatory before an independently authorized integration into main. Public deployment remains outside this authorization.

- Read-only Git queries confirmed local and remote S00 at `8dcd22ac81fca232488b026f3acc7374cca1b931` and its parent, local main and remote main at `36e47012f96f8db756f7e0272a409caeb63a2b25`. PR #1 is open and unmerged, with that exact S00 head and main base. The PR API separately reports synthetic merge SHA `dc100f208f590eaa57e3e60da061fae3679f9731`. The future S01 ref was absent locally and remotely. [PR #1](https://github.com/shailesh3007/queuenexus/pull/1)
- Both `Java verification` runs report completed/failure and metadata head SHA `8dcd22ac81fca232488b026f3acc7374cca1b931`. The push run is `47418301690`, job `145339786437`. The pull-request run is `47418413763`, job `145343709808`. Both jobs had no steps. Both API annotations read: “The job was not started because your account is locked due to a billing issue.” This is an external execution restriction. Neither run executed application tests or established exact-SHA remote CI acceptance. [Push run](https://github.com/shailesh3007/queuenexus/actions/runs/47418301690) · [PR run](https://github.com/shailesh3007/queuenexus/actions/runs/47418413763)
- The owner reports GitHub Free and Copilot Free, USD 0.07 metered and USD 0.07 included usage, no next payment due displayed, empty payment history, and submission of a GitHub Support ticket. Ticket ID, response, underlying cause and resolution date are unknown. This evidence does not establish a balance due or an unlocked account.
- The exact committed implementation and local evidence were reviewed. Retained 3 unit and 12 real-MySQL integration tests with no failures, errors or skips, 237/254 line and 62/92 branch coverage, the patched MySQL package and SEC-01 driver, populated migration, operational smoke and restart/outage result. The suite was not rerun in this planning task. SEC-01 residual risks and release gates remain recorded above.
- S01 is planned from the exact S00 SHA after separate implementation approval, using a stacked feature branch. The estimate proposal is 32/50/83 productive hours for S01, with 56 recommended for planning. The approved delivery baseline is unchanged. Owner decisions on scope boundaries and capacity remain open. [S01 readiness plan](../../docs/planning/S01_READINESS_PLAN.md)

## Prompt 12D · S01 decisions and capacity shortfall

The owner approved minimum missed-call reconciliation (S01-D01), verified private assisted credential delivery (S01-D02), an isolated FIFO fixture (S01-D03) and the optimization approach (S01-D04). Approval of the revised allocation and implementation is separate. Staff authorization, security, audit, atomicity, concurrency and mandatory verification remain in every relevant package.

The proposal estimates S01 at **32/47/81 productive hours** and allocates **53 hours**, down from 56. The remaining proposal is **140/157/193 hours** with a **163-hour** planning allocation. December 5–31 provides at most **144.8 productive hours**, so the likely work exceeds even that ceiling by **12.2 hours**, and the planning allocation exceeds it by **18.2 hours**. Actual usable time and support waiting remain unknown. The original delivery baseline and December 31 deadline were preserved. [Detailed optimization and milestone proposal](../../docs/planning/S01_READINESS_PLAN.md)

Local and remote S00 remain at `8dcd22ac81fca232488b026f3acc7374cca1b931`. Local and remote main remain at `36e47012f96f8db756f7e0272a409caeb63a2b25`. The proposed S01 ref remains absent. PR #1 was left untouched, and CI remains mandatory before integration. All five planning/evidence paths remain unstaged and uncommitted.

## Prompt 13R · S00 restored and local main reconciled

The owner intentionally merged PR #1, as confirmed in Prompt 12B.2. Prompt 12B.1 stopped when it discovered the merge during a pre-integration review. Prompt 12B.2 verified the historical merge and CI metadata, then stopped when it discovered the subsequent revert. Both interruptions left the repository evidence untouched. Their original prompts were recovered from the session and recorded verbatim in Prompt 13R.

| PR | Observed outcome |
| --- | --- |
| [#1](https://github.com/shailesh3007/queuenexus/pull/1) | S00 merged into main at `e808589e46a25dc7f47c0818eda98fbcd74d0cd7`. |
| [#2](https://github.com/shailesh3007/queuenexus/pull/2) | S00 reverted on main at `35a3ef7e6ca6369c78c28e71e34465cf09f1dd9f`. |
| [#3](https://github.com/shailesh3007/queuenexus/pull/3) | Main merged into the revert branch at `fe8222dbd4c43bf9d78d6640d693772e31c4471c`, with zero changed files in the PR. |
| [#4](https://github.com/shailesh3007/queuenexus/pull/4) | Reverted main merged into the remote S00 feature branch at `d7d3e353ce02088796e445c0b7995d0ea38603be`. That remote branch retains original S00 ancestry and has the Stage 2 tree. |
| [#5](https://github.com/shailesh3007/queuenexus/pull/5) | Restoration head `c2580e80ff1c9d71314eb38698e5f6a3aac4ba5d` merged into main at `e098b3c7367500b9e9a5fed20fecf8ceb19d6f67`. |

All five PRs were merged and closed. The restored main tree is exactly `68ab18fa446f0bc84eb1b04863c2853234b37b47`, the tree of `8dcd22ac81fca232488b026f3acc7374cca1b931`. The GitHub comparison showed zero differing paths from S00. Local ancestry checks confirmed that both the Stage 2 baseline and original S00 commit are ancestors of restored main.

| Java verification event and run | Head SHA | Attempt, job and unexpired verification artifact |
| --- | --- | --- |
| [Original S00 push](https://github.com/shailesh3007/queuenexus/actions/runs/47418301690/attempts/2) | `8dcd22ac81fca232488b026f3acc7374cca1b931` | 2, job 145365259454, artifact 15892085398 (321214 bytes) |
| [PR #1](https://github.com/shailesh3007/queuenexus/actions/runs/47418413763/attempts/3) | `8dcd22ac81fca232488b026f3acc7374cca1b931` | 3, job 145363979964, artifact 15890033362 (321210 bytes) |
| [First main integration](https://github.com/shailesh3007/queuenexus/actions/runs/47426088978) | `e808589e46a25dc7f47c0818eda98fbcd74d0cd7` | 1, job 145366852193, artifact 15891880706 (321180 bytes) |
| [PR #5](https://github.com/shailesh3007/queuenexus/actions/runs/47428908735) | `c2580e80ff1c9d71314eb38698e5f6a3aac4ba5d` | 1, job 145376688718, artifact 15892139855 (321243 bytes) |
| [Restored main push](https://github.com/shailesh3007/queuenexus/actions/runs/47429197846) | `e098b3c7367500b9e9a5fed20fecf8ceb19d6f67` | 1, job 145377724241, artifact 15891267218 (321255 bytes) |

Each workflow, verify job, mandatory MySQL Testcontainers Maven step and artifact upload concluded successfully. Artifact download attempts returned HTTP 401 and job log requests returned HTTP 403. Remote report contents, checkout lines, test totals, coverage and MySQL package provenance remain unverified. The accepted local SEC-01, patched MySQL and operational results remain applicable to the restored tree. Push attempt 1 and PR #1 attempts 1 and 2 had the historical billing-lock annotation and no application test steps.

Fetched the exact restored commit object and fast-forwarded only local main from `36e47012f96f8db756f7e0272a409caeb63a2b25` to `e098b3c7367500b9e9a5fed20fecf8ceb19d6f67` after verifying ancestry and tree identity. The checked-out local feature branch remained at original S00. All five pending paths matched their initial hashes immediately after the ref change. Only these existing evidence files were subsequently extended. The remote-tracking refs were left untouched; authoritative remote checks used ls-remote.

S01 awaits independent allocation and implementation authorization. The proposals remain 25/13/15 hours for 14A/14B/14C, 53 hours for S01, and 163 hours remaining against the prior 144.8-hour ceiling. No recovered capacity was assumed. After authorization, recheck remote main, tree and file hashes before creating S01 from verified local main. The two commits have the same tree, so a same-tree branch transition can carry the five pending paths if the refs, worktree and index are as expected.

## Prompt 14A · Window booking and secure customer authority

**Verdict — `S01_14A_VERIFICATION_BLOCKED`.** 14A code and evidence are local. Docker Desktop failed during final verification after the opaque booking reference change. The owner approved the package and the risk-bearing delivery allocation. The S01 branch starts at restored main `e098b3c7367500b9e9a5fed20fecf8ceb19d6f67`, tree `68ab18fa446f0bc84eb1b04863c2853234b37b47`, with original S00 commit `8dcd22ac81fca232488b026f3acc7374cca1b931` in its ancestry. The original local S00 branch still points at that commit. Live remote main matched local main, remote S00 remained `d7d3e353ce02088796e445c0b7995d0ea38603be`, and the remote S01 branch was absent. The five pending files matched their pre-switch hashes and all prior content was preserved. The research PDF retained SHA-256 `d8d08acdc0eb4ebf271df4da3790ad0f9f947fc76a9c06f765b1cefd22c43d98`.

- **Implementation.** Additive V3 adds operating sessions, staffing and service snapshots, window inventory, reservations and reference allocation, quota movements, durable command outcomes, customer contexts, grants and credentials, nonce allocation and encrypted delivery. BOOK coordinates and revalidates after the establishment lock, checks whole-unit capacity and compatibility, and commits quota, business state, audit, outcome and temporary delivery together. CANCEL and EXPIRE share repeat-safe release rules. Status uses the original deadline regardless of reconciliation lag. The authorized booking API provides separate VIEW and MANAGE credentials, secure POST exchange and version-safe replacement. The assisted path verifies current receptionist authority and the in-person attestation, then returns a private printable receipt when requested. [Requirements and verification checklist](../../docs/planning/S01_READINESS_PLAN.md#prompt-14a--implementation-checkpoint)
- **Earlier full regression.** Before the final opaque reference change, `TZ=UTC ./mvnw -B -ntp clean verify` passed 4 unit and 26 real MySQL integration tests, including 12 S00 integration tests, with zero failures, errors or skips. This included clean V3 and populated V2-to-V3 migration, shared JPA/JDBC rollback, contention for quota and repeat commands, authoritative cutoff after a lock wait, audit rollback, scoped credential replacement, tampered AAD/ciphertext and restart. An earlier 29-test successful run reported 795 covered and 139 missed lines, and 247 covered and 107 missed branches. Its coverage is historical.
- **Earlier Compose verification.** Project `queuenexus-14a-vgfip8f5` built image `sha256:31c53a9980a3881f09be27d1c07d16d5910f7af5ba4f0f24cb60e82476b197ee`. The host and image JAR both hashed to `43d84202ab4c996197a6ed7ef383ff98f2e3b7836c297b272525ea09fbb89b28`. The image ran as 10001:10001 on loopback. MySQL tagged `8.4.13`, local ID `sha256:33f341bb4280a492e81e481adfb539cfaf0f47e3874bdf8f28f3fcb8fc13fd9a`, index `sha256:dda33f32f0a2dce4cdbf3ffc3ea4db2a99d8f3fa4f22ad41986995f5b9fa46e5`, reported SQL 8.4.13 and the server and CLI RPM `mysql-community-server-minimal-8.4.13.1-1.el9.x86_64`. Customer context, CSRF, availability, booking, private status and same-key delivery passed. Application restart retrieved the original booking and original delivery. Database outage returned readiness 503/DOWN, liveness 200/UP and booking 503. Database recovery returned both probes to 200/UP, preserved the booking and delivery, and allowed a receptionist to complete an assisted booking and render a private receipt. Compose removed this project's services and network, retaining its image and volume.
- **Final candidate.** Review identified that using the booking sequence as a reference could expose order. V3 now stores an independent opaque UUID reference alongside the numeric sequence. The final host JAR SHA-256 is `ff7957eb666fc6d8bf3d12979ab82c0e9247c4b1d98fba138dcf90b8873805a5`. The archive contains exactly one MySQL JDBC driver, 26.10.0. Maven Wrapper 3.3.4 selected Maven 3.9.14 under Java 21.0.12.1. The dependency tree resolved Spring Boot 3.5.16, Spring Framework 6.2.19, Spring Security 6.5.11, Flyway 11.7.2, Testcontainers 1.21.4 and Connector/J 26.10.0. The final Maven attempt spent 54.835 seconds and all four unit tests passed. Docker Desktop returned HTTP 500, so the 26 Failsafe entries were initialization errors before integration assertions. The mandatory suite, current JaCoCo coverage and final Compose operational checks remain outstanding.
- **Docker incident.** The intermediate project `queuenexus-14a-yosgo7yw` built an image and reached service health. Its JAR copy stalled. The final project `queuenexus-14a-gbovftdx` paused during image build and took 134.12 seconds elapsed before exit. Docker Desktop returned HTTP 500 for ping, version and both project cleanup queries. The native endpoint could not connect. Stopped the two stalled task clients. The `queuenexus-14a-yosgo7yw` app, database and network may require project-scoped cleanup after recovery. No final project services were observed before its build stalled. Existing images and all volumes were preserved. The exact cause remains undiagnosed. Re-run full Maven with Ryuk and patched MySQL after Docker recovers, build Compose sequentially and compare the JAR hash from inside the running app.
- **Boundaries and estimate.** The local synthetic topology, capacity, credential scopes and non-root runtime align with the approved S00 design. Flyway still warns that MySQL 8.4 is untested for this Flyway version. Existing security limitations, production TLS, deployment image provenance, full retention housekeeping and actual backup restoration remain open. No 14B or 14C work began. Remaining 14A active handling is provisionally 0.5/1/2 hours after Docker returns, excluding external recovery wait or any newly found defect. Retain 14B at 7/11/18 hours and 14C at 10/13/25 hours (optimistic/likely/pessimistic), with 28 allocated for those packages and a combined current remaining S01 estimate of 17.5/25/45 hours including 14A verification. Reuse the coordinator, outcomes, quota and customer authority for 14B. Human effort and recovered calendar capacity remain unmeasured. The approved 163-hour forecast stays in force pending a measured checkpoint.

## Prompt 14A.1 · Final verification and authorization review

The owner reported successful Docker ps, volume listing and hello-world after restoring Docker Desktop. Independent inspection returned HTTP 200 for both Docker ping and version. The active context was desktop-linux, Docker client/server 28.0.4, API 1.48, amd64, eight CPUs and 3.675 GiB engine memory. The cause of the earlier HTTP 500 remains unresolved.

Removed stopped task containers 0a077f203b32 and a786ce9fdbec after checking names, exited state and the queuenexus-14a-yosgo7yw project label. Removed the labeled empty queuenexus-14a-yosgo7yw_default network. Preserved the Expense Tracker containers and all existing volumes and images.

The verified authorization boundary is receptionist BOOK with current establishment scope. P-06 lists approved supervisor booking exceptions, and the API and security matrix assign ordinary BOOK to reception. S01-D02 provides private handoff under that role. Updated BookingIT for role and opaque-reference regressions. Production behavior, migrations, dependencies and CI configuration are unchanged.

The Java 21 Maven clean verify passed with all three QUEUENEXUS_IT_DB overrides unset, Docker Desktop, real MySQL and Ryuk 0.12.0. Java 21.0.12.1 and Maven Wrapper 3.3.4 selected Maven 3.9.14. Surefire ran 4 tests in a summed 2.950 seconds, and Failsafe ran 26 tests in a summed 41.504 seconds, including 12 S00 tests and 14 14A tests. Zero failures, errors or skips across all 30 tests. Maven elapsed 51.682 seconds. Clean V1–V3 and populated V2-to-V3 upgrades, Hibernate validation, binary UUID and shared JPA/JDBC rollback, last-unit contention, duplicate replay, cutoff after lock, cancellation/expiry, required audit rollback, encryption failure rollback, replacement and revocation passed.

JaCoCo module coverage is 804 covered and 138 missed lines of 942 (85.35%) and 252 covered and 106 missed branches of 358 (70.39%). Per package, line/branch counts are booking 301/331 and 109/146, identity/customer 133/146 and 39/50, reliability 52/60 and 16/20, web/api 73/140 and 20/46, identity 75/79 and 18/26, web/staff 105/117 and 41/60, config 36/36 and 4/4, application/command 11/13 and 5/6, application root 2/4 and shared 16/16. The last two have zero branches.

The sole packaged MySQL driver is Connector/J 26.10.0. Maven JAR SHA-256 is ff7957eb666fc6d8bf3d12979ab82c0e9247c4b1d98fba138dcf90b8873805a5. SEC-01 remains in force. Flyway 11.7.2 repeated the known MySQL version warning.

<details>
<summary>Entry manifest of the 26 pending paths</summary>

The columns are Git porcelain status, SHA-256, and path. The index was empty.

```text
 M 16d42f1c8c6c64682066dde7dce05f8e13254d25b3b8fbb1d5dd5ee4dbcb2411 README.md
 M ca328e3371f182c8f2e3e1c5e06c70853d0d9c86eb6de4ff6546e9007c518bcb evidence/03-build/CODEX_PROMPTS.md
 M df26915cc2f8aca77ff82e5770cea496a0065a1098525b5cc1944844f13da171 evidence/03-build/CODEX_USAGE.md
 M 47698e250f3bb22566b1572552fe3d513e8aa1a7ab6d19e9ad52d8993f583828 evidence/03-build/DECISION_LOG.md
 M ce4229d11e8275636dab8c21d842e959d5524d6fc7b649f6a1915a7a98cdda11 evidence/03-build/STAGE_SUMMARY.md
 M 6cb52e133eee5a36c6a2ea3958346d16a1b95240af1db64f3334d4eb989a00c1 src/main/java/io/queuenexus/application/command/DemoBootstrap.java
 M aaaf93eb551d8ec916fa7b149ecef912bd5c6efceee9d32360df8cc10eb079a4 src/main/java/io/queuenexus/identity/StaffBootstrap.java
 M 12e05b39a8e43088d165758e3de1baad495bded1bdaf29d2de0c976cdcdfec98 src/main/java/io/queuenexus/shared/BinaryUuid.java
 M 5ce30db4f5a9efcaac561992832b1d5ee6099ebb421ebcff0a41dbc68634bef6 src/main/java/io/queuenexus/web/staff/SecurityConfiguration.java
 M af26906d54a511b7563dc00b94f9c4962116654bae27c287c712361fa4059328 src/test/java/io/queuenexus/identity/FoundationIT.java
?? 80e13f7c409fed4f77ddd3684ad4a7626a58bf2e908552affe3368b31901603a docs/planning/S01_READINESS_PLAN.md
?? 902e1aec8c2eb3668d1f4feb52a76a5e7c61f22f65495b12970b7748d83c78fd src/main/java/io/queuenexus/booking/BookingMaintenance.java
?? 2cbe769f3fcae29726a213c335c910a05b6a010aeb74d18eacbbbd0333b0b885 src/main/java/io/queuenexus/booking/BookingService.java
?? 8807bd0613f86c8726ddda70fe7e95611b4f9e7b57de50b0ff53cd9896cf13f7 src/main/java/io/queuenexus/booking/WindowFixture.java
?? c7eb1c3f64e79e1f89789a67b08a4cd3c3b6107740f23d6f7a9fe739506cb8ff src/main/java/io/queuenexus/booking/WindowInventory.java
?? 0a6ebdfebedaa21477123ea5841e183094e50e7a56b8603d9149071549332d0f src/main/java/io/queuenexus/identity/customer/CredentialDelivery.java
?? 26dbc5b62e42f387875b9c26c38257bbf0568b97fe03bb9a5964c17e74a948b7 src/main/java/io/queuenexus/identity/customer/CustomerAuthority.java
?? c21aaf63defb6c7517bb5965cd277c71febb2ac53ffa7fee57878ec7bae2d4a3 src/main/java/io/queuenexus/reliability/CommandRecords.java
?? 8b7948ef49841a60fddf24bf331e9206ea653c0c8ab65764be98522bec9a18de src/main/java/io/queuenexus/reliability/CommandTransaction.java
?? ee893f9d3ccd56c799892d1c73d1b2c04c6c3e6b4d857cefa6c2a136496dee5a src/main/java/io/queuenexus/shared/BusinessProblem.java
?? c331e0e4d1a6ec76f47e54cd1ae082e1d9e9374f268cb029af8e20f008dca43d src/main/java/io/queuenexus/web/api/BookingApi.java
?? 911efcbe11b8ec43a40fd834c03fbc4856879bf842f971e1d0aaddcd9dd9e64c src/main/java/io/queuenexus/web/api/BookingErrors.java
?? 2fd6fc32cd41102c96ceda86161f959c89b0e14918419e3abe5545adec8dd221 src/main/java/io/queuenexus/web/api/BookingThrottle.java
?? 58bb713070f1202a61ba54db56a3ae53e97839b840bb7215284dab4c1134a083 src/main/resources/db/migration/V3__window_booking.sql
?? e562376b795316e7a50c09ea321e2710d00cd06620e53bad132dd36d01eb97fb src/test/java/io/queuenexus/booking/BookingIT.java
?? dfd99ecba8024ec4b79d48f217219221d163d881aff3aa235f8c515515181422 src/test/java/io/queuenexus/reliability/CommandTransactionTest.java
```

</details>

**Verdict — S01_14A_IMPLEMENTED_AND_VERIFIED.** The independent Docker recovery was sufficient for this run. After Maven completed, isolated Compose project queuenexus-14a1-uqsqmojd built in 61.53 seconds, completed the smoke and cleanup in 122.74 seconds elapsed, and ran both services on loopback. App runtime UID:GID was 10001:10001. The app image is sha256:b1d70051f3f2261e96673d6e7604f116045654d1daa3bf7ad3197c08baf16509, 354092033 bytes. The Dockerfile rebuilt the same source with Maven. The JAR checksum measured from inside the running app exactly matched the independently built host JAR. No archive copy was used.

MySQL image ID sha256:33f341bb4280a492e81e481adfb539cfaf0f47e3874bdf8f28f3fcb8fc13fd9a matched the approved amd64 image. Its repository index digest remained sha256:dda33f32f0a2dce4cdbf3ffc3ea4db2a99d8f3fa4f22ad41986995f5b9fa46e5. SQL reported 8.4.13, and server and client ownership checks reported the installed mysql-community-server-minimal-8.4.13.1-1.el9.x86_64 RPM.

Runtime checks confirmed both probes were 200/UP, browser CSRF enforcement, context and availability, booking 201 and same-key 201 with one reservation/consume/outcome, private status and VIEW separation, public-reference denial, and MANAGE cancellation with one release. A restart preserved the original encrypted delivery. After explicit credential replacement, a second restart preserved revocation. During the database outage, readiness was 503/DOWN, liveness 200/UP and a new booking returned 503 SERVICE_UNAVAILABLE. On database recovery, both probes were 200/UP and reservation count, quota balance, operation count and quota history matched the pre-outage snapshot. Supervisor-only BOOK returned 403; a receptionist completed the private no-store printable handoff without a phone or customer account. The sampled credentials were absent from app logs and business audit. These checks do not establish production TLS, backup restoration or comprehensive security coverage.

The smoke project services and network were removed and its image and database volume retained. Identity comparisons confirmed every earlier volume and image was preserved. The index is empty, branch and HEAD remain at the approved 14A starting revision, local and remote main remain at the same restored revision, and both S00 feature refs remain as recorded at entry. Research PDF SHA-256 remains d8d08acdc0eb4ebf271df4da3790ad0f9f947fc76a9c06f765b1cefd22c43d98.

No planned 14A verification remains. The remaining S01 estimates are 7/11/18 hours for 14B and 10/13/25 hours for 14C, for 17/24/43 combined optimistic/likely/pessimistic productive hours and 28 allocated hours. Human active effort was not measured. The approved 53-hour S01 allocation and 163-hour working forecast have not been revised. Request separate 14B authorization after owner review. Any grant of ordinary assisted BOOK to supervisor-only accounts requires an explicit role-policy decision.

## Prompt 14B · Assisted arrival, walk-ins and FIFO service lifecycle

The owner accepted the verified 14A candidate and authorized 14B with 13 productive hours. The S01 branch remained at restored main e098b3c7367500b9e9a5fed20fecf8ceb19d6f67, whose committed tree is 68ab18fa446f0bc84eb1b04863c2853234b37b47. The 14A starting candidate was entirely in the unstaged worktree. No Git ref changed. The existing P0 scope and approvals remain in place.

- **B1–B3.** Coordinated verification of presence, session, service, date and applicable original admission deadline. Normal CLAIM links one WAITING ticket with unchanged quota. WALK uses the staffed ordinary admission cutoff and adds no reservation quota. V4 persists a daily display issue, establishment-wide queue and episode sequences, a ticket, and the normal claim history. Walk-in VIEW credentials use the existing hashed grants and encrypted delivery, with private printable handoff.
- **B4–B7.** Pure Java FIFO filters current eligible compatible candidates and orders by episode start then numeric episode sequence. Dispatch persists explicit policy, reason and selected ticket when applicable. Only the explicit FIFO configuration enables CALL in this slice. START and COMPLETE are scoped to the current counter operator. Generated active-counter and active-ticket keys hold CALLED, IN_SERVICE and INTERRUPTED occupancy. The system reconciles the immutable two-minute cutoff, retaining consumed quota and CLAIMED status for a missed reservation. COMPLETE fulfills a claimed reservation once and releases occupancy atomically.
- **B8.** Reused the 14A command coordinator, idempotent operation records, AES-GCM delivery, staff session, CSRF, audit and ProblemDetail handling. Extended the 14A allocator and generic audit write; V1–V3, POM, Dockerfile, Compose and workflow are unchanged. No unsupported policy, advanced scheduling or integrated UI is enabled. [Checklist](../../docs/planning/S01_READINESS_PLAN.md#prompt-14b--implementation-checklist)

The focused FIFO domain suite passed two tests. The pre-outage-correction candidate, after the full implementation and additional fixtures, Java 21.0.12.1 and Maven 3.9.14 through Wrapper 3.3.4 ran TZ=UTC ./mvnw -B -ntp clean verify with the three external database overrides unset. Real MySQL 8.4.13 and Ryuk 0.12.0 were used. The build succeeded in 57.444 seconds. Surefire ran 6 tests with summed time 2.648 seconds. Failsafe ran 34 tests in 47.802 seconds, comprising 12 foundation and 22 booking/queue tests. Total 40, with zero failures, errors or skips.

The populated V3 migration test issued actual bookings before V4, including CONFIRMED and CANCELLED histories. It compared quota movements, context digest, credential digests, AES-GCM ciphertext, command identity and audit values before and after migration, then replayed a prior receipt. Clean V1–V4, Hibernate validation, binary UUIDs, shared JPA/JDBC rollback, cutoff, contention, unique active assignment and display constraints, rollback on required audit failures, revoked replay, private HTTP scope, and restart with CALLED and IN_SERVICE passed.

| JaCoCo scope | Lines covered / missed / total | Branches covered / missed / total |
| --- | --- | --- |
| Application | 1124 / 165 / 1289 (87.20%) | 369 / 125 / 494 (74.70%) |
| Pure scheduling package | 10 / 0 / 10 (100.00%) | 12 / 0 / 12 (100.00%) |
| Queue package | 263 / 13 / 276 (95.29%) | 96 / 18 / 114 (84.21%) |

The pre-outage-correction Maven JAR SHA-256 was 922a7ca4d73d51427faaceafbe34367d709c8161b26e91bc74f2b4d6466b9c12. Its sole MySQL JDBC driver is Connector/J 26.10.0. Docker Desktop before testing was reachable on localhost, context desktop-linux, client/server 28.0.4, API 1.48, amd64, eight CPUs and 3.675 GiB engine memory. The task did not change daemon settings. The original 14A HTTP 500 cause and Flyway's MySQL compatibility warning remain recorded limitations.

<details>
<summary>Entry manifest of all 26 pending paths</summary>

Git porcelain status, SHA-256, and path.

```text
 M 16d42f1c8c6c64682066dde7dce05f8e13254d25b3b8fbb1d5dd5ee4dbcb2411 README.md
 M 939c4c9ac059d469268991af132549126ca7ec66017836e3d8413ef58b824e4a evidence/03-build/CODEX_PROMPTS.md
 M 0e9da85fdd963d18ddcbc96ea6e9cb73ef4ef8659dc829ea13f8f1d0d121383d evidence/03-build/CODEX_USAGE.md
 M 28d46af35295ba39a07c38731c844ebe2889366a4eb2faa9a79f13edb21c4555 evidence/03-build/DECISION_LOG.md
 M 031e391fc6fdf9c010762fef3d66857d3f8dfb17aa60500c6c22de2cade91303 evidence/03-build/STAGE_SUMMARY.md
 M 6cb52e133eee5a36c6a2ea3958346d16a1b95240af1db64f3334d4eb989a00c1 src/main/java/io/queuenexus/application/command/DemoBootstrap.java
 M aaaf93eb551d8ec916fa7b149ecef912bd5c6efceee9d32360df8cc10eb079a4 src/main/java/io/queuenexus/identity/StaffBootstrap.java
 M 12e05b39a8e43088d165758e3de1baad495bded1bdaf29d2de0c976cdcdfec98 src/main/java/io/queuenexus/shared/BinaryUuid.java
 M 5ce30db4f5a9efcaac561992832b1d5ee6099ebb421ebcff0a41dbc68634bef6 src/main/java/io/queuenexus/web/staff/SecurityConfiguration.java
 M af26906d54a511b7563dc00b94f9c4962116654bae27c287c712361fa4059328 src/test/java/io/queuenexus/identity/FoundationIT.java
?? 5dd2b0f4e44edf2099e4b4144d183eacd1ed7e2a43fc13b577cde46ea7e91e9a docs/planning/S01_READINESS_PLAN.md
?? 902e1aec8c2eb3668d1f4feb52a76a5e7c61f22f65495b12970b7748d83c78fd src/main/java/io/queuenexus/booking/BookingMaintenance.java
?? 2cbe769f3fcae29726a213c335c910a05b6a010aeb74d18eacbbbd0333b0b885 src/main/java/io/queuenexus/booking/BookingService.java
?? 8807bd0613f86c8726ddda70fe7e95611b4f9e7b57de50b0ff53cd9896cf13f7 src/main/java/io/queuenexus/booking/WindowFixture.java
?? c7eb1c3f64e79e1f89789a67b08a4cd3c3b6107740f23d6f7a9fe739506cb8ff src/main/java/io/queuenexus/booking/WindowInventory.java
?? 0a6ebdfebedaa21477123ea5841e183094e50e7a56b8603d9149071549332d0f src/main/java/io/queuenexus/identity/customer/CredentialDelivery.java
?? 26dbc5b62e42f387875b9c26c38257bbf0568b97fe03bb9a5964c17e74a948b7 src/main/java/io/queuenexus/identity/customer/CustomerAuthority.java
?? c21aaf63defb6c7517bb5965cd277c71febb2ac53ffa7fee57878ec7bae2d4a3 src/main/java/io/queuenexus/reliability/CommandRecords.java
?? 8b7948ef49841a60fddf24bf331e9206ea653c0c8ab65764be98522bec9a18de src/main/java/io/queuenexus/reliability/CommandTransaction.java
?? ee893f9d3ccd56c799892d1c73d1b2c04c6c3e6b4d857cefa6c2a136496dee5a src/main/java/io/queuenexus/shared/BusinessProblem.java
?? c331e0e4d1a6ec76f47e54cd1ae082e1d9e9374f268cb029af8e20f008dca43d src/main/java/io/queuenexus/web/api/BookingApi.java
?? 911efcbe11b8ec43a40fd834c03fbc4856879bf842f971e1d0aaddcd9dd9e64c src/main/java/io/queuenexus/web/api/BookingErrors.java
?? 2fd6fc32cd41102c96ceda86161f959c89b0e14918419e3abe5545adec8dd221 src/main/java/io/queuenexus/web/api/BookingThrottle.java
?? 58bb713070f1202a61ba54db56a3ae53e97839b840bb7215284dab4c1134a083 src/main/resources/db/migration/V3__window_booking.sql
?? 2382709123b45cf498d175d2901dd35eacddf29b0ddcbf06e054b804d93c796e src/test/java/io/queuenexus/booking/BookingIT.java
?? dfd99ecba8024ec4b79d48f217219221d163d881aff3aa235f8c515515181422 src/test/java/io/queuenexus/reliability/CommandTransactionTest.java
```

</details>

The repository Dockerfile built the pre-outage-correction image in 216.57 seconds after Maven had completed. Image sha256:4f803ec160eb99e5ddaa14741613a539ad5fba98076d92f7ef582c2e84810e4d is 354145361 bytes. The running app used UID:GID 10001:10001. The in-container JAR checksum matched the host Maven JAR exactly, without copying the archive out of the image. MySQL was the amd64 image sha256:33f341bb4280a492e81e481adfb539cfaf0f47e3874bdf8f28f3fcb8fc13fd9a, index digest sha256:dda33f32f0a2dce4cdbf3ffc3ea4db2a99d8f3fa4f22ad41986995f5b9fa46e5. SQL reported 8.4.13 and both server and native client provenance checks identified mysql-community-server-minimal-8.4.13.1-1.el9.x86_64.

The first isolated smoke run built and started both services and verified packaging. Its temporary SQL fixture failed before HTTP exercise because the computed business date was NULL. Corrected the harness to set UTC time and business date in separate statements and used a fresh isolated volume with the exact verified image. That harness correction did not require a production or test-suite change.

<details>
<summary>Exact paths created or extended in 14B</summary>

New files

- `src/main/java/io/queuenexus/policy/DispatchPolicy.java`
- `src/main/java/io/queuenexus/policy/FifoPolicy.java`
- `src/main/java/io/queuenexus/queue/QueueAuthority.java`
- `src/main/java/io/queuenexus/queue/QueueMaintenance.java`
- `src/main/java/io/queuenexus/queue/QueueService.java`
- `src/main/java/io/queuenexus/queue/QueueStore.java`
- `src/main/java/io/queuenexus/reliability/SequenceAllocator.java`
- `src/main/java/io/queuenexus/web/api/QueueApi.java`
- `src/main/resources/db/migration/V4__fifo_service_lifecycle.sql`
- `src/test/java/io/queuenexus/policy/FifoPolicyTest.java`
- `src/test/java/io/queuenexus/web/staff/StaffSessionFilterTest.java`

Existing paths updated

- `README.md`
- `docs/planning/S01_READINESS_PLAN.md`
- `evidence/03-build/CODEX_PROMPTS.md`
- `evidence/03-build/CODEX_USAGE.md`
- `evidence/03-build/DECISION_LOG.md`
- `evidence/03-build/STAGE_SUMMARY.md`
- `src/main/java/io/queuenexus/booking/BookingService.java`
- `src/main/java/io/queuenexus/identity/customer/CustomerAuthority.java`
- `src/main/java/io/queuenexus/reliability/CommandRecords.java`
- `src/main/java/io/queuenexus/web/api/BookingApi.java`
- `src/main/java/io/queuenexus/web/api/BookingErrors.java`
- `src/main/java/io/queuenexus/web/staff/SecurityConfiguration.java`
- `src/main/java/io/queuenexus/web/staff/StaffSessionFilter.java`
- `src/test/java/io/queuenexus/booking/BookingIT.java`
- `src/test/java/io/queuenexus/identity/FoundationIT.java`

</details>

The corrected smoke fixture passed reservation and walk-in journeys plus application restart and the full two-minute missed-call job. The subsequent outage exposed a real pre-controller error: a logged-in staff mutation returned 500 because the staff session filter handled JDBC data-access exceptions while JPA transaction startup can throw CannotCreateTransactionException. Extended that exception mapping to the existing safe 503 path and added a filter regression that verifies the command chain is not entered and the staff session remains available for recovery. Rebuilt and reran verification on the correction as a separate candidate.

### Final candidate after outage correction

The complete final Maven regression passed with Java 21.0.12.1, Maven Wrapper 3.3.4 and Maven 3.9.14. The command was TZ=UTC ./mvnw -B -ntp clean verify with the three external database overrides unset, Docker Desktop, real MySQL and Ryuk enabled. Maven reported 1 minute 7 seconds. Surefire ran 7 tests in a summed 4.292 seconds. Failsafe ran 34 tests in a summed 53.831 seconds, including all 12 foundation and 14 14A tests. Total 41 tests, with zero failures, errors or skips.

| JaCoCo scope | Lines covered / missed / total | Branches covered / missed / total |
| --- | --- | --- |
| Application | 1128 / 161 / 1289 (87.51%) | 370 / 124 / 494 (74.90%) |
| Pure scheduling package | 10 / 0 / 10 (100.00%) | 12 / 0 / 12 (100.00%) |
| Queue package | 263 / 13 / 276 (95.29%) | 96 / 18 / 114 (84.21%) |

The corrected host Maven JAR SHA-256 is 87f72cb1fb7d997174435cb5101d2ac5a5c66c059a215477dcee1ee230601efd. Packaged inventory and the resolved tree confirm the sole runtime JDBC driver Connector/J 26.10.0.

**Verdict — S01_14B_IMPLEMENTED_AND_VERIFIED.** The corrected Dockerfile build took 120.89 seconds. The full isolated Compose run took 313.12 seconds, including clean startup, the full two-minute call grace, outage/recovery and cleanup. Image sha256:6cd5760d0ca41732eaf962441c77c2bc8491a2e8b4f0fb5673a62dd65919b350 is 354145415 bytes and runs as UID:GID 10001:10001. The in-container JAR checksum equals the final host Maven checksum. MySQL retained the verified image ID, digest, SQL and patched server/client RPM identities above.

- Verified customer booking through confirmed, staff claim, WAITING, FIFO CALLED, operator START and COMPLETE. Replay had one outcome, fulfillment and quota effects. Customer ticket and reservation status matched COMPLETED/FULFILLED and the counter was IDLE.
- Verified phone-free walk-in, private no-store receipt, scoped VIEW, unique display, compatible selection and completed service. Unauthorized staff action, separate customer authority and unverified or late state remained blocked as exercised by integration and smoke tests.
- App restart preserved confirmed, claimed and fulfilled reservations, WAITING, CALLED, IN_SERVICE and completed work, allocation cursors, audit and durable outcomes. The original start cutoff survived restart. At expiry START returned 409 and the system recorded MISSED/SKIPPED once. The claim, ticket/display identities and reservation quota survived. The skipped ticket did not dispatch again.
- During the isolated database outage readiness returned 503/DOWN, liveness 200/UP and the authenticated new mutation returned 503/SERVICE_UNAVAILABLE. Recovery restored both probes to 200/UP and preserved the pre-outage database snapshot. The original intent then succeeded once and replayed safely using the same staff session. Sampled private credentials were absent from logs and audit.

Preserved all baseline volumes, images, Expense Tracker resources and S00 refs. Removed the three 14B Compose projects' containers and networks, plus temporary credentials. Retained their volumes and built images. No staged, committed, published or deployed work. S01 HEAD and local/remote main remained e098b3c7367500b9e9a5fed20fecf8ceb19d6f67. The index was empty and the research PDF SHA-256 remained d8d08acdc0eb4ebf271df4da3790ad0f9f947fc76a9c06f765b1cefd22c43d98.

No planned 14B verification remains. Active human effort was unmeasured, so measured test, build and smoke durations cannot be compared as productive hours with the 13-hour allocation. For 14C retain 10/13/25 productive hours and the approved 15-hour allocation. The queue commands, explicit scopes, private status and durable outcomes are reusable; the estimate already assumed reusable APIs, so no savings are deducted. Keep the 53-hour S01 allocation and 163-hour working forecast. The original Docker failure root cause, Flyway warning, deployment provenance, production TLS, backup restoration, advanced policy, and full UI remain separate. Request separate 14C authorization.

## Prompt 14C · Integrated customer and staff interfaces

The owner accepted the verified 14B candidate and authorized 14C with 15 productive hours. Entry branch feature/s01-booking-service-lifecycle and local/remote main were at e098b3c7367500b9e9a5fed20fecf8ceb19d6f67 with approved committed tree 68ab18fa446f0bc84eb1b04863c2853234b37b47. Local S00 remained 8dcd22ac81fca232488b026f3acc7374cca1b931 and remote S00 remained d7d3e353ce02088796e445c0b7995d0ea38603be. The 14A/14B candidate lived in the unstaged working tree. Its final recorded 14B JAR was 87f72cb1fb7d997174435cb5101d2ac5a5c66c059a215477dcee1ee230601efd and image sha256:6cd5760d0ca41732eaf962441c77c2bc8491a2e8b4f0fb5673a62dd65919b350 was 354145415 bytes. Historical 14B tests and artifacts were not reused as 14C results.

### Implemented scope

| Work | Entry points and behavior |
| --- | --- |
| C1–C2 customer | /book, /access, /booking/{id}, /ticket/{id}. Catalog and live advisory availability, committed private receipt, separate VIEW and MANAGE access, safe ticket status, and confirmed eligible cancellation. |
| C3 reception | /staff/reception. Scoped read-only reference lookup, explicit presence and check-in, walk-in and assisted booking. Private receipts are printable only by choice. |
| C4–C5 staff | /staff, /staff/counters, /staff/counters/{id}, /staff/operations and /staff/admin. Granted counter and supervisor read scopes, explicit operator-only START/COMPLETE, original deadline, and existing read-only admin configuration. |
| C6 browser behavior | Versioned APIs and existing commands, CSRF header, same-origin CSP, no-store private responses, ephemeral UUIDv4 intents and explicit same-key retry, read-only refresh with bounded backoff, foreground refresh and terminal customer stop. |
| C7–C8 | Real MySQL integration, Chrome and Compose runs, scope/traceability, local walkthrough and updated estimates. No dependency or database migration was introduced. |

[Requirements, business rules, acceptance criteria and test IDs](../../docs/planning/S01_READINESS_PLAN.md#prompt-14c--browser-implementation-checklist)

<details>
<summary>Entry manifest of all 38 pending paths</summary>

Git porcelain status, SHA-256, and path.

```text
 M d30eb47ebe5ce4dd91e54738857ac5b69f615afa341313693e7917b94bddb36c README.md
 M 9401af0af44373cd3242ae30ed862565f5d0d3ea8439013bbccf6d94b9447765 evidence/03-build/CODEX_PROMPTS.md
 M 73196e4e9a9d91f5e1e7ca71071aab3b40186534c27d21a5a14769e9cdd1f115 evidence/03-build/CODEX_USAGE.md
 M a4fa2f1b8c35f0ef7c0a467ea274e479041b28e29b9ccfb6d7a096fc11feba79 evidence/03-build/DECISION_LOG.md
 M 8df56a557b7b790197cffbcd6fe51039dad3150f31357ebb02f17272e374265c evidence/03-build/STAGE_SUMMARY.md
 M 6cb52e133eee5a36c6a2ea3958346d16a1b95240af1db64f3334d4eb989a00c1 src/main/java/io/queuenexus/application/command/DemoBootstrap.java
 M aaaf93eb551d8ec916fa7b149ecef912bd5c6efceee9d32360df8cc10eb079a4 src/main/java/io/queuenexus/identity/StaffBootstrap.java
 M 12e05b39a8e43088d165758e3de1baad495bded1bdaf29d2de0c976cdcdfec98 src/main/java/io/queuenexus/shared/BinaryUuid.java
 M 0338f4b5502438aeac71e0a37143bbea317c40969afffbd6fecae34713b726f3 src/main/java/io/queuenexus/web/staff/SecurityConfiguration.java
 M e383bd6711f33a85b14eebf056d4392e4fa75baaf82a510799fbee1405efaf66 src/main/java/io/queuenexus/web/staff/StaffSessionFilter.java
 M 717663351325139e5b763f5d83b844da8a270723e5faa5409eafa2ec175b2e13 src/test/java/io/queuenexus/identity/FoundationIT.java
?? 2cb2101e74c1c58e05b04335eeb6f7d843b1f035d556628fe64ad09b6f6f7ac2 docs/planning/S01_READINESS_PLAN.md
?? 902e1aec8c2eb3668d1f4feb52a76a5e7c61f22f65495b12970b7748d83c78fd src/main/java/io/queuenexus/booking/BookingMaintenance.java
?? 2e982477035cf50a95ab70ff33e97345989a9b35e8609d4b7fe6054b8bb1c934 src/main/java/io/queuenexus/booking/BookingService.java
?? 8807bd0613f86c8726ddda70fe7e95611b4f9e7b57de50b0ff53cd9896cf13f7 src/main/java/io/queuenexus/booking/WindowFixture.java
?? c7eb1c3f64e79e1f89789a67b08a4cd3c3b6107740f23d6f7a9fe739506cb8ff src/main/java/io/queuenexus/booking/WindowInventory.java
?? 0a6ebdfebedaa21477123ea5841e183094e50e7a56b8603d9149071549332d0f src/main/java/io/queuenexus/identity/customer/CredentialDelivery.java
?? d9f6e8a1999b1d0099db543eef8c3cb9b928de184cc3b5cdd98e1e00c9d04ec7 src/main/java/io/queuenexus/identity/customer/CustomerAuthority.java
?? 9f122ab9a7426b171384f415b091a4df3efe56a9a790121cb71232ea43968261 src/main/java/io/queuenexus/policy/DispatchPolicy.java
?? 64a6265eb1965eee0f50bc4c9557a8bd4b2c515cb7894664ef2967b3479b2637 src/main/java/io/queuenexus/policy/FifoPolicy.java
?? 0c2ec5f831b34c6e1e2d0544f7717fb9aec08fe0cc7cf3319f83dfd1b2686ce1 src/main/java/io/queuenexus/queue/QueueAuthority.java
?? c27fff520a20d438ee460194f007434444c07b9c07015e62f8aa2471e40a3f3b src/main/java/io/queuenexus/queue/QueueMaintenance.java
?? 23102b851772ae305189e255544c96478d1b539678239d8f1c4b31def353369c src/main/java/io/queuenexus/queue/QueueService.java
?? b846d1bcc9a21a4cec20d22386aabb44ff9fa4e80bf4b25846901b90e98ed33f src/main/java/io/queuenexus/queue/QueueStore.java
?? 6092d1af05199430442003b2ef088d66682cc23485f2e81db49e403014c17143 src/main/java/io/queuenexus/reliability/CommandRecords.java
?? 8b7948ef49841a60fddf24bf331e9206ea653c0c8ab65764be98522bec9a18de src/main/java/io/queuenexus/reliability/CommandTransaction.java
?? b01f19dedcc86c203e80a6fbb6ec80a798d150ee2eb6e950a242dae04ad8102c src/main/java/io/queuenexus/reliability/SequenceAllocator.java
?? ee893f9d3ccd56c799892d1c73d1b2c04c6c3e6b4d857cefa6c2a136496dee5a src/main/java/io/queuenexus/shared/BusinessProblem.java
?? 876462c68b1f3e281de77c183cd7fbdf3b6a440c32f6cd445318d84589049f51 src/main/java/io/queuenexus/web/api/BookingApi.java
?? d56a8a72b8586e602478d80dc82026c49151dfe257190761178739de48a14296 src/main/java/io/queuenexus/web/api/BookingErrors.java
?? 2fd6fc32cd41102c96ceda86161f959c89b0e14918419e3abe5545adec8dd221 src/main/java/io/queuenexus/web/api/BookingThrottle.java
?? a1fe25dbb1e17a0f7a0072bcf274305fed8d8eaa1cf83af285a9e30245c02bf4 src/main/java/io/queuenexus/web/api/QueueApi.java
?? 58bb713070f1202a61ba54db56a3ae53e97839b840bb7215284dab4c1134a083 src/main/resources/db/migration/V3__window_booking.sql
?? 974ed3d58c285fe2bc08aac53d8eaf145c9731d392b16f58bd0e1e908da434fc src/main/resources/db/migration/V4__fifo_service_lifecycle.sql
?? 5dc41297738503e596b840058cc634e54d04f28d57c585b4004829842ab78e3a src/test/java/io/queuenexus/booking/BookingIT.java
?? d1ff5fad63525026f023b7b7e4df76c86154fddd8f8785f0e7f65733428f7fb7 src/test/java/io/queuenexus/policy/FifoPolicyTest.java
?? dfd99ecba8024ec4b79d48f217219221d163d881aff3aa235f8c515515181422 src/test/java/io/queuenexus/reliability/CommandTransactionTest.java
?? 1408e46d2bf5b40daeedea9383d453f1fa130abafe891c386128080a24a0c0d3 src/test/java/io/queuenexus/web/staff/StaffSessionFilterTest.java
```

</details>

### Final Maven and artifact results

After the first Chrome candidate identified that same-origin requests were blocked by the CSP default, the final candidate added `connect-src 'self'`. It retains the existing CSP script restrictions, frame denial, CSRF rules, and staff session outage handling. Initial browser-driver retries also refined interaction timing and the observation window for the existing two-minute call deadline.

The final command was `TZ=UTC ./mvnw -B -ntp clean verify` with `QUEUENEXUS_IT_DB_URL`, `QUEUENEXUS_IT_DB_USER` and `QUEUENEXUS_IT_DB_PASSWORD` unset. Java 21.0.12.1, Maven Wrapper 3.3.4, Maven 3.9.14 and Docker Desktop 28.0.4 ran real MySQL 8.4.13 under Testcontainers with Ryuk enabled. Maven reported 1 minute 4 seconds and BUILD SUCCESS. Surefire ran 7 unit tests in 3.191 summed seconds. Failsafe ran 36 MySQL integration tests in 53.716 summed seconds. Total 43 tests with zero failures, errors or skips.

| JaCoCo scope | Lines covered / missed / total | Branches covered / missed / total |
| --- | --- | --- |
| Application | 1,270 / 166 / 1,436 (88.44%) | 400 / 143 / 543 (73.66%) |
| Pure FIFO package | 10 / 0 / 10 (100%) | 12 / 0 / 12 (100%) |

The added MVC integration tests exercised rendered booking, private tracking, VIEW/MANAGE separation, authorized staff and supervisor views, scope revocation, and that lookup and polling do not perform queue mutations. The existing suite exercised clean and populated V1–V4 migrations, final quota contention, duplicate commands, claim versus cancellation or expiry, concurrent calls, START versus MISS, completion replay, required-audit rollback, role and counter revocation, and durable status. The existing test assertions and schema versions were preserved.

Built the final Compose application image in 57.64 seconds after Maven. Image `sha256:1721be80117b237975cebf870e387c50378004666e024ae9ef0d4727635ca690` is 354187015 bytes and ran as UID:GID 10001:10001. Host and in-container JAR SHA-256 both equal `8bcecbe56e193a3ba67ea7fa0d422b5c0aff1606a17e9fc5006d360f4a210e2e`. The archive contains the selected local templates, JavaScript and CSS and exactly one MySQL JDBC driver, Connector/J 26.10.0, matching Maven resolution. Docker used MySQL image `sha256:33f341bb4280a492e81e481adfb539cfaf0f47e3874bdf8f28f3fcb8fc13fd9a` with amd64 repository digest `sha256:dda33f32f0a2dce4cdbf3ffc3ea4db2a99d8f3fa4f22ad41986995f5b9fa46e5`. SQL returned 8.4.13 and both server and client provenance resolved to the patched `mysql-community-server-minimal-8.4.13.1-1.el9.x86_64` package.

<details>
<summary>Exact 14C changes compared with the entry manifest</summary>

- `README.md`
- `evidence/03-build/CODEX_PROMPTS.md`
- `evidence/03-build/CODEX_USAGE.md`
- `evidence/03-build/DECISION_LOG.md`
- `evidence/03-build/STAGE_SUMMARY.md`
- `src/main/java/io/queuenexus/web/staff/Pages.java`
- `src/main/java/io/queuenexus/web/staff/SecurityConfiguration.java`
- `src/main/resources/templates/home.html`
- `src/main/resources/templates/layout.html`
- `src/main/resources/templates/staff.html`
- `docs/planning/S01_READINESS_PLAN.md`
- `src/main/java/io/queuenexus/application/query/WorkspaceQueries.java`
- `src/main/java/io/queuenexus/booking/BookingService.java`
- `src/main/java/io/queuenexus/booking/WindowInventory.java`
- `src/main/java/io/queuenexus/identity/customer/CustomerAuthority.java`
- `src/main/java/io/queuenexus/web/api/BookingApi.java`
- `src/main/java/io/queuenexus/web/api/BookingErrors.java`
- `src/main/java/io/queuenexus/web/api/QueueApi.java`
- `src/main/java/io/queuenexus/web/api/WorkspaceApi.java`
- `src/main/java/io/queuenexus/web/ui/JourneyPages.java`
- `src/main/resources/static/assets/journey.css`
- `src/main/resources/static/assets/journey.js`
- `src/main/resources/templates/access.html`
- `src/main/resources/templates/book.html`
- `src/main/resources/templates/counter.html`
- `src/main/resources/templates/counters.html`
- `src/main/resources/templates/journey-error.html`
- `src/main/resources/templates/journey-parts.html`
- `src/main/resources/templates/reception.html`
- `src/main/resources/templates/tracking.html`
- `src/test/java/io/queuenexus/booking/BookingIT.java`

</details>

### Integrated Chrome and Compose verification

**Verdict — S01_14C_IMPLEMENTED_AND_VERIFIED.** Chrome 151.0.7922.108 executed the Thymeleaf and JavaScript interfaces in isolated loopback Compose project `queuenexus-14c-6pnw2ok5` using the verified image. The full run took 229.10 seconds including startup, actual two-minute call grace, restart, isolated database outage, recovery and cleanup. It used synthetic credentials, independent browser contexts and desktop and 390-pixel mobile viewports. Browser checks were automated. Physical printing and manual visual review were outside this evidence.

| Journey | Result |
| --- | --- |
| Anonymous booking | Actual catalog and availability, committed private receipt, authorized status and a lost-response booking replay with the original operation key. A full-window conflict kept the original selection until the user explicitly selected another. |
| Reservation service | Reception reference lookup left the queue unchanged. Staff attested presence, created one WAITING ticket, and the granted operator called, started and completed it. Customer status reached COMPLETED/FULFILLED and occupancy returned to IDLE. |
| Walk-in and assisted booking | Reception used phone-free intake and a private printable handoff. The walk-in reached completion on a compatible counter. Assisted booking issued separate VIEW and MANAGE credentials. |
| Cancellation | VIEW hid management and MANAGE could cancel. A deliberately dropped response was retried with the same key, leaving one quota release after cutoff. Customer terminal polling stopped. |
| Missed call and restart | Existing CALLED and IN_SERVICE assignments survived the restart and the original cutoff was unchanged. Durable customer authority reopened a confirmed visit. At the original deadline the job recorded a single system MISS, released the counter and presented SKIPPED. START returned 409 after the cutoff. The linked reservation remained CLAIMED and the other in-service assignment remained IN_SERVICE. |
| Scope, conflicts and outage | The browser exercised no-selection, capacity conflict, CSRF denial, supervisor oversight and administrator operational denial. During isolated database outage, readiness was 503/DOWN, liveness 200/UP, staff status showed stale data, and the authenticated mutation could not report success. Recovery restored both probes to 200/UP and preserved ticket, quota and durable outcome counts. The original intent succeeded after retry. |

No sampled private credential appeared in application logs, audit data or browser persistence. Integrated access checks, retained security tests, and source review covered browser escaping, scoped lookup/status and counter grants, current authority on replay, and no-store delivery. Verification retains the prior Flyway support warning and deployment TLS, backup restoration, and image-provenance release gates. S02–S06, Prompt 15 and policy or recovery features beyond the approved fixture were outside the package.

### Final repository and delivery checkpoint

The branch remains `feature/s01-booking-service-lifecycle`. HEAD and local and remote main remain `e098b3c7367500b9e9a5fed20fecf8ceb19d6f67`. The local and remote S00 feature references remain at the entry SHAs. Remote S01 had no matching ref. The index is empty and `git diff --check` passed. All 38 entry paths are accounted for and the final worktree has 55 unstaged paths. The five planning and evidence paths retain their entire previous contents. V1–V4, the build dependency declaration, Dockerfile, Compose and workflow files were unchanged. The research PDF SHA-256 remains `d8d08acdc0eb4ebf271df4da3790ad0f9f947fc76a9c06f765b1cefd22c43d98`. No staging, commit, publication, merge, branch switch or deployment took place.

Removed task-owned Compose containers, networks, browser profiles and temporary configuration with credentials. Preserved the two Expense Tracker containers, all 22 pre-existing volumes and all 20 pre-existing image entries. Retained task-created images and volumes. No 14C runtime containers or networks remain.

Human productive effort was unavailable, so the 1:04 Maven, 57.64-second build and 229.10-second final browser/Compose run cannot be compared to the 15-hour allocation as human effort. No mandatory 14C work remains. The proposal for remaining work is 80/110/161 productive hours, including 2/4/7 for Prompt 15 closeout. Current owner availability and exact submission cutoff are unconfirmed. The 53-hour S01 and 163-hour overall working forecasts remain unchanged. [Post-package estimate and assumptions](../../docs/planning/S01_READINESS_PLAN.md#post-14c-estimate-basis)

Request separate owner authorization for Prompt 15 engineering acceptance and publication review.


## Prompt 15 · S01 final engineering and publication review

### R1 · Baseline, preservation and fingerprints

The owner accepted Package 14C and authorized the four-hour local engineering review, defect remediation and verification. The branch was `feature/s01-booking-service-lifecycle`, with HEAD and local/remote main at `e098b3c7367500b9e9a5fed20fecf8ceb19d6f67`. The committed S00 tree was `68ab18fa446f0bc84eb1b04863c2853234b37b47`. Local S00 was `8dcd22ac81fca232488b026f3acc7374cca1b931` and remote S00 was `d7d3e353ce02088796e445c0b7995d0ea38603be`. The read-only remote query found no S01 feature ref. The index was empty. The 55 paths matched the final 14C inventory exactly, including tracked and untracked files. No deleted or unrelated pending paths were found.

The deterministic manifest is sorted by repository-relative path and hashed as UTF-8 tab-separated rows of category, two-character Git status, mode, SHA-256 and path, with a final newline. P identifies pending product, T identifies tests and D covers documentation and evidence. C identifies the separate unchanged runtime and build inputs. The committed tree plus these manifests identify the candidate beyond HEAD.

| Scope | Entry SHA-256 | Final candidate SHA-256 |
| --- | --- | --- |
| All 55 pending paths before review, including historical evidence | `67d029bf8975c5f9eb4868a115e819a86d2447b2fa86320e4da33ff862ff96b6` | Evidence updated after verification and excluded from the final product digest. |
| 44 pending product paths | `822d169f28e6efd967793ba1f555cda4d22d0e6e3bb48254a928ac2240986ae3` | `4c776f135509fa2f7532f1f9b3c97c7202ccbff04432c3fa1238cc896e44e827` |
| Five pending test paths | `ac50fd9f08ac34f40f960ac43599618aa38179a3339ca749e43613d0b1a7fe1d` | `3dbffb400d384425731ee8867401798761bf1a53edec6f5afea6758fd64d639b` |
| Ten unchanged tracked build/runtime inputs | `53c622cee280ac751d8c2ab09308bd30cc70c25998ec25afa03f5ecc8dbce814` | Same as entry. |

Build/runtime inputs are Dockerfile, compose.yaml, pom.xml, Maven wrapper properties, .env.example, the GitHub workflow and the four application profile files. [Final S01 requirements and acceptance matrix](../../docs/planning/S01_READINESS_PLAN.md#prompt-15--scope-and-publication-review)

<details>
<summary>Original 55 paths reviewed and exact proposed commit inventory</summary>

The proposed single-commit allowlist uses the repository-relative paths below. Include means eligible for the proposed commit after separate owner authorization. P15-01 corrections and final append-only evidence are the versions proposed.

| Path | Entry status | Kind and package | Review outcome | Disposition |
| --- | --- | --- | --- | --- |
| `README.md` | `M` | Documentation · 14A–C | Checked the Java 21 and Maven startup, local-only synthetic fixture, external delivery keys, explicit FIFO SQL, staff grant example and volume-preserving shutdown. Retains the host-development route for full S01. | Include |
| `docs/planning/S01_READINESS_PLAN.md` | `??` | Planning · 14A–C/15 | A1–A7, B1–B8 and C1–C8 mapped to approved IDs. Append final findings, scope matrix and revised remaining hours. | Include |
| `evidence/03-build/CODEX_PROMPTS.md` | `M` | Challenge evidence · 14A–C/15 | Historical prompt bodies and approvals preserved, including accepted role policy. Add the exact Prompt 15 body. | Include |
| `evidence/03-build/CODEX_USAGE.md` | `M` | Challenge evidence · 14A–C/15 | Actual tools, verification and retry details distinguished from assumptions. Append the real Prompt 15 tools and results. | Include |
| `evidence/03-build/DECISION_LOG.md` | `M` | Planning evidence · 14A–C/15 | P-06 explanation, guarded FIFO, grant scope and late/return deferrals intact. Append P15-01 and proposed publication. | Include |
| `evidence/03-build/STAGE_SUMMARY.md` | `M` | Verification evidence · 14A–C/15 | Historical package reports, manifests and hashes preserved. Append fresh proof and this inventory. | Include |
| `src/main/java/io/queuenexus/application/command/DemoBootstrap.java` | `M` | Production Java · 14A/B | Role assignment and seeded slots stay under the local/demo initialization and transaction boundary. Existing config survives restart. | Include |
| `src/main/java/io/queuenexus/application/query/WorkspaceQueries.java` | `??` | Production query · 14C | Parameterized scoped projections and bounded views omit secrets. Browser status, lookup and polling paths are reads. | Include |
| `src/main/java/io/queuenexus/booking/BookingMaintenance.java` | `??` | Production Java · 14A | Due reservation reconciliation checks the original deadline at execution. Delivery and outcome cleanup share the establishment barrier. | Include |
| `src/main/java/io/queuenexus/booking/BookingService.java` | `??` | Production Java · 14A/C | Checks authority before replay and writes quota, receipt pointers, audit and outcome within the transaction. Original grant-only receipt replay. | Include |
| `src/main/java/io/queuenexus/booking/WindowFixture.java` | `??` | Production Java · 14A | Synthetic rolling inventory and staffed availability written from local seed. Preserves earlier configuration, deadline and inventory records. | Include |
| `src/main/java/io/queuenexus/booking/WindowInventory.java` | `??` | Production Java · 14A/C | Half-open horizon and cutoff, defined demo time zone, restricted compatibility, shared capacity and grace validation. | Include |
| `src/main/java/io/queuenexus/identity/StaffBootstrap.java` | `M` | Production Java · 14A/B | Separate opt-in receptionist credentials, real BCrypt, seed without replacement and role control. | Include |
| `src/main/java/io/queuenexus/identity/customer/CredentialDelivery.java` | `??` | Security Java · 14A | AES-256-GCM and AAD bind target/outcome/scope/key/expiry. Durable counter and unique digest prevent same-key reuse. Fail closed on missing or invalid key. | Include |
| `src/main/java/io/queuenexus/identity/customer/CustomerAuthority.java` | `??` | Security Java · 14A/C | Random opaque scopes, digests, current context, revocation, exact visit binding and no public identifier access. | Include |
| `src/main/java/io/queuenexus/policy/DispatchPolicy.java` | `??` | Domain Java · 14B | Pure candidate/reason interface remains independent of repository and browser. Shared boundary for S02. | Include |
| `src/main/java/io/queuenexus/policy/FifoPolicy.java` | `??` | Domain Java · 14B | Filters ineligible and assigned candidates; orders by eligibility timestamp then numeric sequence. Explicit fixture only. | Include |
| `src/main/java/io/queuenexus/queue/QueueAuthority.java` | `??` | Security Java · 14B | Current actor, establishment, role and counter grant enforced separately. Supervisor-only and administrator-only mutation denial preserved. | Include |
| `src/main/java/io/queuenexus/queue/QueueMaintenance.java` | `??` | Production Java · 14B | System reconciliation uses coordinated writes and catches safe infrastructure failures. No staff MISS endpoint. | Include |
| `src/main/java/io/queuenexus/queue/QueueService.java` | `??` | Production Java · 14B | Claim, walk, call, start, complete and deadline reconciliation preserve actor scope, repeat-safe outcomes and physical-state boundaries. | Include |
| `src/main/java/io/queuenexus/queue/QueueStore.java` | `??` | Persistence Java · 14B | Parameterized SQL, compatible staffing, durable display/queue allocation and atomic completion or miss. Scoped row predicates and protected active constraints. | Include |
| `src/main/java/io/queuenexus/reliability/CommandRecords.java` | `??` | Persistence Java · 14A/B | Scoped operation identity and fingerprints, bounded retention and allowlisted audit details. No stored raw credentials in the safe result. | Include |
| `src/main/java/io/queuenexus/reliability/CommandTransaction.java` | `??` | Production Java · 14A | Serialized established-state writes with post-lock time, fresh retry for classified transient SQL failures, business rollback intact. | Include |
| `src/main/java/io/queuenexus/reliability/SequenceAllocator.java` | `??` | Persistence Java · 14A/B | Transaction-aware cursor with separate kinds and per-business-day display sequence. No observational max allocation. | Include |
| `src/main/java/io/queuenexus/shared/BinaryUuid.java` | `M` | Production Java · 14A | UUID conversion is canonical binary order and null-safe where expected. Numeric order is separately persisted. | Include |
| `src/main/java/io/queuenexus/shared/BusinessProblem.java` | `??` | Production Java · 14A | Domain errors carry bounded safe codes and map to appropriate non-disclosing errors. | Include |
| `src/main/java/io/queuenexus/web/api/BookingApi.java` | `??` | REST · 14A/C/15 | GET and commands share scopes, Cookie HttpOnly and Secure policy, fingerprintable DTOs and no-store. P15-01 corrected shared status budget. | Include |
| `src/main/java/io/queuenexus/web/api/BookingErrors.java` | `??` | REST errors · 14A/C | Validation, transient failures and unexpected runtime errors emit sanitized status and fresh correlation metadata. | Include |
| `src/main/java/io/queuenexus/web/api/BookingThrottle.java` | `??` | Security Java · 14A/15 | Configurable bounded windows with expiry and rejection. P15-01 extends current context limit across safe HTML and JSON projections. | Include |
| `src/main/java/io/queuenexus/web/api/QueueApi.java` | `??` | REST · 14B/C/15 | Explicit DTOs, no-store status and authorized print response; stable operation keys and shared status budget with MVC. | Include |
| `src/main/java/io/queuenexus/web/api/WorkspaceApi.java` | `??` | REST · 14C | Calendar, reception availability and reference lookup, and counter dashboard apply exact projection scopes. | Include |
| `src/main/java/io/queuenexus/web/staff/Pages.java` | `M` | MVC · 14C | Workspace links use role hints and leave enforcement to security and scoped queries. Administrator uses existing read-only configuration view. | Include |
| `src/main/java/io/queuenexus/web/staff/SecurityConfiguration.java` | `M` | Security configuration · 14A–C | Reviewed request matchers, current-session filter, CSRF, fixation, secure-profile guard, CSP and flat ProblemDetail mapping. | Include |
| `src/main/java/io/queuenexus/web/staff/StaffSessionFilter.java` | `M` | Security filter · 14B | Revokes stale account authority and preserves session during infrastructure unavailability. Authenticated JDBC/JPA outage mapping retained. | Include |
| `src/main/java/io/queuenexus/web/ui/JourneyPages.java` | `??` | MVC · 14C/15 | Private markup requires current authority and no-store. P15-01 charges the shared status budget before loading the projection. | Include |
| `src/main/resources/db/migration/V3__window_booking.sql` | `??` | Migration · 14A | Binary keys, FK relationships, quota/accounting uniqueness, nonce/key digest and retention indexes. Populated migration and rollback verified. | Include |
| `src/main/resources/db/migration/V4__fifo_service_lifecycle.sql` | `??` | Migration · 14B | Durable sequencing, claim lineage for implemented normal claim, and generated active counter/ticket index constraints. History retained after release. | Include |
| `src/main/resources/static/assets/journey.css` | `??` | Browser CSS · 14C | Responsive and keyboard-focus rules and private receipt-only print styling. No hardware print verification required by S01. | Include |
| `src/main/resources/static/assets/journey.js` | `??` | Browser JavaScript · 14C | Same-origin fetch, DOM text rendering and no password/secret persistence. Same operation key after ambiguity, read-only polling and bounded retries. | Include |
| `src/main/resources/templates/access.html` | `??` | Thymeleaf · 14C | Private secret typed into scoped exchange form and submitted by POST. No secret in navigation or page model. | Include |
| `src/main/resources/templates/book.html` | `??` | Thymeleaf · 14C | Explicit service/window review with understandable advisory availability and receipt handoff. | Include |
| `src/main/resources/templates/counter.html` | `??` | Thymeleaf · 14C | Live status, server deadline and controls driven by authorized projection. No browser assignment selection or MISS. | Include |
| `src/main/resources/templates/counters.html` | `??` | Thymeleaf · 14C | Scoped operational grid and accessible status. Dashboard no mutation. | Include |
| `src/main/resources/templates/home.html` | `M` | Thymeleaf · 14C | Public navigation to booking, access and staff pages. No customer data. | Include |
| `src/main/resources/templates/journey-error.html` | `??` | Thymeleaf · 14C | Escaped safe refusal and unavailable message, no secret reflection. | Include |
| `src/main/resources/templates/journey-parts.html` | `??` | Thymeleaf · 14C | Reusable safe receipt/status fragments with clear and print controls and labelled fields. | Include |
| `src/main/resources/templates/layout.html` | `M` | Thymeleaf · 14C | Local Bootstrap and scripts only, same-origin CSRF metadata, escaped page content, keyboard-visible navigation. | Include |
| `src/main/resources/templates/reception.html` | `??` | Thymeleaf · 14C | Separated lookup, presence attestation and admission, private printable handoff. | Include |
| `src/main/resources/templates/staff.html` | `M` | Thymeleaf · 14C | Escaped staff display, action links by role and CSRF-protected logout. | Include |
| `src/main/resources/templates/tracking.html` | `??` | Thymeleaf · 14C | Exact authorized status and explicit cancellation confirmation, no ETA or future recovery control. | Include |
| `src/test/java/io/queuenexus/booking/BookingIT.java` | `??` | Integration test · 14A–C/15 | Real MySQL contention and locks, rollback and tampering, authorized browser projections and new shared four-route throttle test. | Include |
| `src/test/java/io/queuenexus/identity/FoundationIT.java` | `M` | Integration test · 14A/B | S00 cases retained, including live grants, session/CSRF and JPA/JDBC shared rollback. Validates V1–V4. | Include |
| `src/test/java/io/queuenexus/policy/FifoPolicyTest.java` | `??` | Unit test · 14B | Determinism under input reordering, eligibility exclusion and correct observable decision reasons. | Include |
| `src/test/java/io/queuenexus/reliability/CommandTransactionTest.java` | `??` | Unit test · 14A/B | Classified SQL error retries use fresh attempts, permanent error propagation retained. | Include |
| `src/test/java/io/queuenexus/web/staff/StaffSessionFilterTest.java` | `??` | Unit test · 14B | Transaction creation outage terminates the request safely and keeps staff authenticated for recovery. | Include |

</details>

<details>
<summary>Full entry content-hash manifest</summary>

```text
D	 M	-rw-rw-r--	5f3da8073c1a0a383d84a2ccf4bdf8c3b6f8b0ed8500d5a87792f558dda921df	README.md
D	??	-rw-rw-r--	14d3c3c5adfa46872c2da36d6550d4bb288abab5ea1f28234294a971df34cb86	docs/planning/S01_READINESS_PLAN.md
D	 M	-rw-rw-r--	a1e241324b0665a9bf90176980b5435110093bec6759e0cbaf27ba27d4eec711	evidence/03-build/CODEX_PROMPTS.md
D	 M	-rw-rw-r--	fd6c24159e5a4f321f4a417b78743fedc6965c09e6312a0c45f5dc071b927250	evidence/03-build/CODEX_USAGE.md
D	 M	-rw-rw-r--	65c89e2a7b174d840c6efe31e6ab6afeedce37259a80aac401a60fde16f6a96a	evidence/03-build/DECISION_LOG.md
D	 M	-rw-rw-r--	dd271a4514e46d7df2e92565c58d0d3d500510d06e4862ac2aad602dc7158e63	evidence/03-build/STAGE_SUMMARY.md
P	 M	-rw-rw-r--	6cb52e133eee5a36c6a2ea3958346d16a1b95240af1db64f3334d4eb989a00c1	src/main/java/io/queuenexus/application/command/DemoBootstrap.java
P	??	-rw-rw-r--	b04f68c25d2e55cc142e6e14e15676657bd6bd01eda33b66017a494b4c2a6458	src/main/java/io/queuenexus/application/query/WorkspaceQueries.java
P	??	-rw-rw-r--	902e1aec8c2eb3668d1f4feb52a76a5e7c61f22f65495b12970b7748d83c78fd	src/main/java/io/queuenexus/booking/BookingMaintenance.java
P	??	-rw-rw-r--	04fb4661326b815a2ad5e31eceba3d39eb470f6cc6d9a6a17a86cd57c22e8069	src/main/java/io/queuenexus/booking/BookingService.java
P	??	-rw-rw-r--	8807bd0613f86c8726ddda70fe7e95611b4f9e7b57de50b0ff53cd9896cf13f7	src/main/java/io/queuenexus/booking/WindowFixture.java
P	??	-rw-rw-r--	847230431dc933f2ced4dfaed8465b8ee4f3b6f43bd626c049cb5597800455da	src/main/java/io/queuenexus/booking/WindowInventory.java
P	 M	-rw-rw-r--	aaaf93eb551d8ec916fa7b149ecef912bd5c6efceee9d32360df8cc10eb079a4	src/main/java/io/queuenexus/identity/StaffBootstrap.java
P	??	-rw-rw-r--	0a6ebdfebedaa21477123ea5841e183094e50e7a56b8603d9149071549332d0f	src/main/java/io/queuenexus/identity/customer/CredentialDelivery.java
P	??	-rw-rw-r--	26c16acfa7cc283082ae227a22014656f3c5e501f4da771c8ae5cc4120e62068	src/main/java/io/queuenexus/identity/customer/CustomerAuthority.java
P	??	-rw-rw-r--	9f122ab9a7426b171384f415b091a4df3efe56a9a790121cb71232ea43968261	src/main/java/io/queuenexus/policy/DispatchPolicy.java
P	??	-rw-rw-r--	64a6265eb1965eee0f50bc4c9557a8bd4b2c515cb7894664ef2967b3479b2637	src/main/java/io/queuenexus/policy/FifoPolicy.java
P	??	-rw-rw-r--	0c2ec5f831b34c6e1e2d0544f7717fb9aec08fe0cc7cf3319f83dfd1b2686ce1	src/main/java/io/queuenexus/queue/QueueAuthority.java
P	??	-rw-rw-r--	c27fff520a20d438ee460194f007434444c07b9c07015e62f8aa2471e40a3f3b	src/main/java/io/queuenexus/queue/QueueMaintenance.java
P	??	-rw-rw-r--	23102b851772ae305189e255544c96478d1b539678239d8f1c4b31def353369c	src/main/java/io/queuenexus/queue/QueueService.java
P	??	-rw-rw-r--	b846d1bcc9a21a4cec20d22386aabb44ff9fa4e80bf4b25846901b90e98ed33f	src/main/java/io/queuenexus/queue/QueueStore.java
P	??	-rw-rw-r--	6092d1af05199430442003b2ef088d66682cc23485f2e81db49e403014c17143	src/main/java/io/queuenexus/reliability/CommandRecords.java
P	??	-rw-rw-r--	8b7948ef49841a60fddf24bf331e9206ea653c0c8ab65764be98522bec9a18de	src/main/java/io/queuenexus/reliability/CommandTransaction.java
P	??	-rw-rw-r--	b01f19dedcc86c203e80a6fbb6ec80a798d150ee2eb6e950a242dae04ad8102c	src/main/java/io/queuenexus/reliability/SequenceAllocator.java
P	 M	-rw-rw-r--	12e05b39a8e43088d165758e3de1baad495bded1bdaf29d2de0c976cdcdfec98	src/main/java/io/queuenexus/shared/BinaryUuid.java
P	??	-rw-rw-r--	ee893f9d3ccd56c799892d1c73d1b2c04c6c3e6b4d857cefa6c2a136496dee5a	src/main/java/io/queuenexus/shared/BusinessProblem.java
P	??	-rw-rw-r--	0ec63bce506370fc3556b2e3c44473c271950d7279f26aaeea3783216c676c4d	src/main/java/io/queuenexus/web/api/BookingApi.java
P	??	-rw-rw-r--	eb057bf81fe2a7e634d9a372daf3da8f226272c4d732e95fe4ae015c6309c801	src/main/java/io/queuenexus/web/api/BookingErrors.java
P	??	-rw-rw-r--	2fd6fc32cd41102c96ceda86161f959c89b0e14918419e3abe5545adec8dd221	src/main/java/io/queuenexus/web/api/BookingThrottle.java
P	??	-rw-rw-r--	4f005cb46d1c07bb5e0666360c1b72884d68e6cf6b6828574873eb4cb1ba4285	src/main/java/io/queuenexus/web/api/QueueApi.java
P	??	-rw-rw-r--	22947778c895ecc9cf5ceb36dc1e082a965377c55b4ae4130d192cdcfdb4b63a	src/main/java/io/queuenexus/web/api/WorkspaceApi.java
P	 M	-rw-rw-r--	01891a9a62f6a3ee47485652e4231377fb8e5876083e8d17b0d27521dc5445e0	src/main/java/io/queuenexus/web/staff/Pages.java
P	 M	-rw-rw-r--	592be0dbb1e74b93b2338a4db52eb8c652c9ca05e6f34c2a81b06a87ddac3d28	src/main/java/io/queuenexus/web/staff/SecurityConfiguration.java
P	 M	-rw-rw-r--	e383bd6711f33a85b14eebf056d4392e4fa75baaf82a510799fbee1405efaf66	src/main/java/io/queuenexus/web/staff/StaffSessionFilter.java
P	??	-rw-rw-r--	b7bd9364563899e897e12699f2201d6d30f0d75ff08d393db5d62408c9531465	src/main/java/io/queuenexus/web/ui/JourneyPages.java
P	??	-rw-rw-r--	58bb713070f1202a61ba54db56a3ae53e97839b840bb7215284dab4c1134a083	src/main/resources/db/migration/V3__window_booking.sql
P	??	-rw-rw-r--	974ed3d58c285fe2bc08aac53d8eaf145c9731d392b16f58bd0e1e908da434fc	src/main/resources/db/migration/V4__fifo_service_lifecycle.sql
P	??	-rw-rw-r--	0658d274884233d95effc95163395b1632b0614508677449a2f7419898c34940	src/main/resources/static/assets/journey.css
P	??	-rw-rw-r--	aaea002bd5ac72ba1cc276a5e707d75607539f55ed89ae8a1adcd6c50745dc65	src/main/resources/static/assets/journey.js
P	??	-rw-rw-r--	3b5900eaf68d6e6dd97a076481526dad24978b4092bbb824f8fb20eade176654	src/main/resources/templates/access.html
P	??	-rw-rw-r--	93e1d8facaedc6b69495208a9186bf4b7128bf3ef74993b44380f0fbd8b7edbd	src/main/resources/templates/book.html
P	??	-rw-rw-r--	6164ca9d16d19d88d7093e004b4b829788b98bdae42519b375aba6382b3afad1	src/main/resources/templates/counter.html
P	??	-rw-rw-r--	d246f1134f7645113adfc4d367c8c25aa5be7a84cf85a0085ca1fed0c3c3230c	src/main/resources/templates/counters.html
P	 M	-rw-rw-r--	57e9aeee2900ea76dad141a346db51173a03345d790ad4496b186106bef4b26e	src/main/resources/templates/home.html
P	??	-rw-rw-r--	4f7539a81b7701fb0113b1b5667cb90b8464961e32a280bdbcea8d6ebd991568	src/main/resources/templates/journey-error.html
P	??	-rw-rw-r--	bc2f52ed252083c002f11558d4db77ecc030f6bed39b5588f57f8bafcb1c7927	src/main/resources/templates/journey-parts.html
P	 M	-rw-rw-r--	ee1c7ec6bfe1d2bf4363d5c9e7ff77b62db8a747ae346f29290b40b3b88e2b1a	src/main/resources/templates/layout.html
P	??	-rw-rw-r--	36540e77d533277bd86dcc2487a7de71ae817bdddad4e78f4d1cce901f984929	src/main/resources/templates/reception.html
P	 M	-rw-rw-r--	400d0eff3dec9a42c12eb41d18079c00b8324fb41d3547cc47ea677e982450b7	src/main/resources/templates/staff.html
P	??	-rw-rw-r--	cdfebc2fa91aecf1524aa03fa94308eb9e54a3d71159310e5b50fe1116338045	src/main/resources/templates/tracking.html
T	??	-rw-rw-r--	e17abe7ebbf0f20719943f87ca4f725cbf11036a5cc0a04a22a753a084663306	src/test/java/io/queuenexus/booking/BookingIT.java
T	 M	-rw-rw-r--	717663351325139e5b763f5d83b844da8a270723e5faa5409eafa2ec175b2e13	src/test/java/io/queuenexus/identity/FoundationIT.java
T	??	-rw-rw-r--	d1ff5fad63525026f023b7b7e4df76c86154fddd8f8785f0e7f65733428f7fb7	src/test/java/io/queuenexus/policy/FifoPolicyTest.java
T	??	-rw-rw-r--	dfd99ecba8024ec4b79d48f217219221d163d881aff3aa235f8c515515181422	src/test/java/io/queuenexus/reliability/CommandTransactionTest.java
T	??	-rw-rw-r--	1408e46d2bf5b40daeedea9383d453f1fa130abafe891c386128080a24a0c0d3	src/test/java/io/queuenexus/web/staff/StaffSessionFilterTest.java
```

</details>

### R2–R4 · Requirements, architecture and risk findings

The existing S01 traceability now ties each applicable FR, NFR and business rule to acceptance criteria, approved decisions, implementation, and local evidence. S01 exercises windows, the verified arrival and basic service lifecycle, credential authority and handoff, audit/rollback and explicit FIFO. D-01–D-06, P-01–P-09, C-01/C-02 and ED-01–ED-15 remain applicable as allocated. S01-D01 preserves system MISS, D02 preserves scoped phone-free reception handoff, D03 keeps FIFO behind explicit fixture selection, and D04 retains the approved work allocation. Approved future P0 work stays in the backlog. [R2 traceability](../../docs/planning/S01_READINESS_PLAN.md#prompt-15--scope-and-publication-review)

- The modular monolith shares command services across REST and the browser, uses separate scoped query projections and pure FIFO ordering, and binds SQL parameters. The browser has no authoritative access grant, capacity, time or policy decisions. The S00 JPA configuration/staff ownership remains separate from contested S01 JDBC writes on the same datasource and transaction manager. OSIV is disabled and Hibernate validates Flyway-managed V1–V4. V1 and V2 match the committed baseline. The entry V3/V4 content hashes match the accepted package manifest and neither changed.
- MySQL-backed establishment coordination serializes commands at READ COMMITTED. Resource eligibility and current authority are revalidated before actions or replay. Time is captured after the barrier. Generated nullable unique assignment keys protect counter and ticket occupancy, unique cursor values protect display/eligibility ordering and the ledger prevents double quota movement. Database faults and required-audit failures roll back state and outcome. Retries use fresh transactions for classified lock failures. The suite synchronizes contested requests, uses separate transactions and verifies actual rows, outcomes, and the post-lock deadline.
- Confirmation, claim, closure, completion and reconciliation preserve original deadlines and identities. Claim retains quota. Miss releases only counter occupancy, preserves the claimed reservation and ticket, and prevents redispatch of SKIPPED. The two-minute START deadline is exclusive. Replay binds actor, operation and canonical input. The default 30-day outcome window bounds replay. The unique business constraints remain after expiry, and authorized redelivery is limited to the original 15-minute envelope.
- Authorization is current and scoped across HTML and direct API. VIEW cannot cancel. MANAGE and authorized reception follow their defined cancellation paths. Ordinary assisted BOOK stays receptionist-only. Scoped reception may call where granted. Only a granted operator may START or COMPLETE. Supervisor and admin have their distinct read views, and MISS remains system-only. Staff expiry, fixation protection, CSRF, secure production cookies, applied CSP and no-store private data were inspected. Local synthetic settings remain separate from production.
- The credential review traced SecureRandom 256-bit values, SHA-256 digests, binary IDs, external AES-256-GCM keyring, persisted nonce allocation, bound AAD and version/expiry checks. Status queries and staff reference lookup disclose their allowed projections. No raw credential appears in the browser navigation, persisted browser storage, approved audit attributes, or sampled logs. Rotated and expired authority are tested. Single-instance rate limits and browser contexts are abuse controls with shared-IP and renewal limitations.
- Business audit records capture actor, role, establishment, action, target, safe state/reason, authoritative time, operation and correlation identifiers. Audit and outcome share business rollback. Replay adds no duplicate effects. Audit is application append-only with scoped planned access. Service logs and shallow actuator were checked for safe details. Release gates remain for broader audit controls, hosted HTTPS and backup restoration.

| Finding | Severity and trace | Before / correction / verification |
| --- | --- | --- |
| P15-01 · HTML bypass of status throttle | Medium · P-05, FR-009, AC-20/26 | `JourneyPages.java` private status methods called scoped projections directly. JSON status routes charged the 30/minute per-context budget. This let a valid context repeatedly perform the same database-backed status query through HTML. Shared `BookingThrottle.checkCustomerStatus` now charges all four entry points before projections. HTML returns no-store 429 with safe guidance. `BookingIT.privateHtmlAndJsonStatusShareTheApprovedCustomerBudget` verifies one shared budget across both private resources and both representations, denial on 31, and renewal at 60 seconds. The focused MySQL test and full clean run passed. |

No critical or high confirmed finding remained. The initialized Docker engine, security posture for this single instance and browser acceptance are separate from production deployment proof.

### R5 · Fresh verification and coverage gaps

The environment used Java 21.0.12.1, Maven 3.9.14 via Wrapper 3.3.4, Docker Desktop 28.0.4/API 1.48 and the desktop-linux socket. Both `/_ping` and `/version` succeeded. Available host resources at entry included 274 GiB disk free and 3.0 GiB RAM available. The existing Expense Tracker containers were stopped before verification. Docker-intensive workloads were sequential. The prior HTTP 500 root cause remains unconfirmed.

Focused command used `./mvnw -B -ntp -Dtest=NoSuchTest -Dsurefire.failIfNoSpecifiedTests=false '-Dit.test=BookingIT#privateHtmlAndJsonStatusShareTheApprovedCustomerBudget' verify` with real MySQL. The selected regression passed in a 29.271-second Maven run. The incremental JaCoCo report saw prior class data and was discarded as coverage evidence.

The final command was `TZ=UTC ./mvnw -B -ntp clean verify`, with `QUEUENEXUS_IT_DB_URL`, `QUEUENEXUS_IT_DB_USER` and `QUEUENEXUS_IT_DB_PASSWORD` unset. The verified environment used `DOCKER_HOST=unix://$HOME/.docker/desktop/docker.sock` and `TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE=/var/run/docker.sock`. Testcontainers started Ryuk and connected to real MySQL 8.4.13. Maven completed in 1 minute 6 seconds with BUILD SUCCESS. Surefire ran 7 tests in 3.384 summed seconds. Failsafe ran 37 tests (12 FoundationIT, 25 BookingIT) in 54.944 summed seconds. All 44 completed with 0 failures, errors or skips.

| JaCoCo | Covered / missed / total lines | Covered / missed / total branches |
| --- | --- | --- |
| Application | 1295 / 148 / 1443 (89.74%) | 404 / 140 / 544 (74.26%) |
| Pure FIFO package | 10 / 0 / 10 (100%) | 12 / 0 / 12 (100%) |

Compared with historical 14C, the clean report increased 1.30 percentage points on lines and 0.60 on branches. FIFO metrics apply only to the actual pure FIFO package. Inspection of the reported method counters found residual defensive or partially covered branches in invalid key syntax and allocator exhaustion (CredentialDelivery), negative retention and impossible quota ledger state (BookingService), no-row and SQL-error chain handling (CommandTransaction), delegated-role/empty dashboard variants (WorkspaceQueries), unexpected HTML error rendering (JourneyPages), limiter maximum-key eviction (BookingThrottle), and queue lifecycle guards and session filter alternatives. The suite observes the principal authorization, revocation, quota rollback, wrong key, tamper, stale state and deadline behaviors. Actual Chrome and outage verification cover additional behavior outside the JaCoCo-instrumented run. Added regression targets the observed cross-surface gap only. S02 fairness, S04 operator recovery, and release-mode environment variants remain separate verification.

### R6 · Artifact, browser and runtime

Historical 14C evidence recorded host/runtime JAR `8bcecbe56e193a3ba67ea7fa0d422b5c0aff1606a17e9fc5006d360f4a210e2e` and image `sha256:1721be80117b237975cebf870e387c50378004666e024ae9ef0d4727635ca690` at 354187015 bytes. The fresh result uses different bytes due to P15-01.

The local Maven JAR and independently rebuilt in-container JAR both hashed to `4026c954a657ebc01460bfcdba1019a892272339154d3f2bdee9e367a837eee4`. Compose rebuilt the app from the reviewed source in 53.00 seconds. App image ID is `sha256:0516f281a3dd1900bd070dbacddb78c76bafb81510c7fcd94df47a61e74a2b69`, size 354187284 bytes, running UID:GID 10001:10001. The archive includes the private and staff templates, local JavaScript/CSS and the existing packaged Bootstrap. Its only MySQL JDBC driver is Connector/J 26.10.0. No environment, key, log or browser profile entries were found in the app archive. The observed host and container equality is for these builds. MySQL runtime image ID was `sha256:33f341bb4280a492e81e481adfb539cfaf0f47e3874bdf8f28f3fcb8fc13fd9a`, amd64, repository digest `sha256:dda33f32f0a2dce4cdbf3ffc3ea4db2a99d8f3fa4f22ad41986995f5b9fa46e5`. SQL reported 8.4.13 and the server/client package owner was `mysql-community-server-minimal-8.4.13.1-1.el9.x86_64`. SEC-01 stays in force. The earlier Flyway compatibility warning remains.

The reviewed temporary Chrome DevTools scripts click the actual page controls, drive browser-context isolation and real HTTP, simulate lost responses, and query only the isolated MySQL fixture to verify business effects. Verified local Bootstrap, responsive layout, escaped Thymeleaf output, text-only DOM updates, ephemeral action/credential handling, read-only 10-second customer and 5-second staff polling, bounded backoff, terminal stop and visibility handling. The approved frontend and test specifications require safe phone-free handoff and an integrated journey. Physical printing and owner-performed visual review are outside the mandatory S01 gate. The printable page/styling and authorized handoff were inspected without a printer.

### R7 · Publication and operating documentation

The 55-path allowlist above is the exact proposed publication inventory. Checked the tracked and untracked paths, ignored-file classification, evidence and application sources for candidate secrets and generated artifacts. Local pattern checks across 61 candidate/context files returned zero recognized GitHub/GitLab token, AWS identifier, private-key or fixed bearer patterns. The three assignment-pattern hits were documented placeholders in `.env.example`. Package inventory exposed the expected app assets and no test secrets, browser profile, log or environment files. This was a targeted inspection with filename, code and content checks. Local `.idea/`, `target/`, environment files, keys, logs, disposable scripts and verification credentials are excluded from publication. Preserve the existing tracked research PDF unchanged and keep the existing sample environment file as baseline.

The README separates the existing Compose start from host development with the full synthetic feature setup. Checked configured variable names, a locally generated external 32-byte delivery key, local/demo bootstrap, loopback services, controlled FIFO SQL, actual browser entry points, and no-volume-removal shutdown. The temporary verification override and fixture were exercised against an isolated database. The accepted demo models synthetic service workflows and requires no health records, payments or identity claim.

Proposed single commit: `feat: implement verified S01 booking and service lifecycle`. The 55 paths in the review table form one buildable unit containing the dependent migrations, app, browser, acceptance tests and evidence. No historical intermediate package commits are assumed. After authorization, compare the exact allowlist, status, entry ref and final source/test hashes, then verify the actual commit tree. Publication target is `origin/feature/s01-booking-service-lifecycle`. Verify the exact feature-push SHA and corresponding PR head/merge context in the pinned Java verification workflow and inspect available Surefire, Failsafe and JaCoCo artifacts. Keep PR creation and merge separately authorized. Reconfirm the restored main SHA and tree before integration because the earlier S00 history includes merge, revert and restoration. Do not force-update refs or use a history rewrite.

### R8 · Delivery and S02 readiness

The four-hour work allocation remains separate from measured execution. The focused and clean Maven runs and Compose duration are recorded above. Manual working time is unknown. The forecast now includes the distinct authorization, controlled publication and remote CI review work, producing a proposed 80/109/160 productive hours optimistic/likely/pessimistic. This retains later-slice allocations and keeps the 53-hour S01 and 163-hour approved forecast unchanged. The December 31, 2026 date remains, and owner availability and the exact cutoff leave remaining capacity undetermined. No separate S00 remediation work is confirmed, so the prior allowance stays contingent. [Breakdown and dependency risks](../../docs/planning/S01_READINESS_PLAN.md#remaining-effort-proposal)

S02 can reuse the establishment lock, scoped outcomes and audit, stable eligibility age and durable display/token ownership, compatible counter projection, active assignment constraints, pure policy port, browser workspaces and MySQL fixtures. Approved advanced rank, priority, protected ordinary precedence, bounded bypass and coordinated dispatch require separate implementation and contention verification. Existing S01 coverage only evaluates the explicit FIFO fixture. Production TLS, restored data validation and final publishing workflows remain later gates.

### Final runtime result and repository state

Chrome 151.0.7922.108 passed the final synthetic run in project `queuenexus-15-rmybyosa`. The measured 285.42 seconds include the Compose build, startup, browser journeys, full two-minute deadline, app restart, MySQL outage and cleanup. These results are new for Prompt 15.

- In independent desktop and mobile browser contexts, confirmed booking and scoped redelivery survived a deliberately dropped HTTP response using the identical operation key. Capacity conflict prevented an extra booking. Private VIEW and MANAGE differed correctly, and cancellation after the booking cutoff released one unit without reopening booking. A second dropped response exercised same-key cancellation.
- Reception reference lookup made no operational mutation. Explicit presence advanced the reservation to CLAIMED with one waiting ticket. The granted counter operator called, started and completed service, releasing occupancy. Browser status confirmed FULFILLED and COMPLETED. The separate phone-free walk-in with private printable handoff also completed. An assisted booking produced the expected separate credentials.
- Authorization and conflict checks exercised CSRF rejection, scoped supervisor oversight, administrator operational denial, no eligible customer and capacity conflict. Verified terminal polling stops. The real MySQL integration suite additionally exercised counter grant loss, replay authorization, conflicting assignments and role changes.
- Immediately after app restart, SQL snapshots matched for confirmed and claimed reservations, waiting tickets, completed, in-service and called assignments, quota, operation outcomes, allocator cursors and audit count. The original call cutoff was unchanged and durable private authority still opened a confirmed booking. After the full real deadline, START was rejected and one system MISS released the counter and reported SKIPPED. The reservation stayed CLAIMED and the separate IN_SERVICE assignment remained intact.
- Stopping only the isolated database returned readiness 503/DOWN and liveness 200/UP. Staff read status became stale and the signed-in mutation returned the unavailable outcome. Restoring that same database returned both probes to 200/UP and preserved pre-outage ticket, quota and outcome counts. Browser DevTools observed the same operation key on retry, followed by exactly one new ticket and one durable outcome with no quota change. No sampled receipt credential was found in logs or audit.

Task-owned Compose services, its network, ephemeral browser profile and credential configuration were removed. The new verification image and volume were retained. All 27 pre-existing volumes and 22 pre-existing image inventory entries were preserved, and both pre-existing Expense Tracker containers remained stopped. No verification resource container or network remains.

The branch, committed HEAD, main and both local/remote S00 refs matched the entry values at exit. Remote S01 remained absent. All 55 original paths were accounted for. Four production files, one regression test and five append-only documents changed during Prompt 15. The source, test and configuration fingerprints above matched after the runtime check. V1–V4, build dependencies, Docker/Compose and CI were unchanged. The five historical planning and evidence prefixes were verified byte for byte. The index stayed empty and `git diff --check` passed. The research PDF retained SHA-256 `d8d08acdc0eb4ebf271df4da3790ad0f9f947fc76a9c06f765b1cefd22c43d98`.

**Verdict — S01_ENGINEERING_ACCEPTED_READY_FOR_PUBLICATION_AUTHORIZATION.** All mandatory local engineering gates passed for the fingerprinted candidate. Request separate authorization for controlled Git publication and exact-SHA CI review. No staging, commit, push, PR creation, merge, branch switch, deployment or S02–S06 work occurred.

## Prompt 16A · Publication metadata before commit

The owner accepted the Prompt 15 engineering review and authorized one commit and a normal push of `feature/s01-booking-service-lifecycle`, followed by exact-SHA CI inspection. The authorized message is `feat: implement verified S01 booking and service lifecycle`. The owner allocated one productive hour and kept PR creation, merge, deployment and later implementation under separate approval. The exact authorization is in [Official Prompt 16A](CODEX_PROMPTS.md#official-prompt-16a--controlled-s01-publication-and-ci-verification).

Before these append-only evidence additions, the 55-path manifest matched the Prompt 15 exit manifest at `97a323b73b560dd8a31de7ca01caf5b1ba95bf6adf77811097a5e4879e18afe2`. Product, test and runtime configuration fingerprints match the final Prompt 15 values recorded above. The branch was based on restored main at `e098b3c7367500b9e9a5fed20fecf8ceb19d6f67`. Remote main and both S00 reference identities matched the reviewed baseline. The remote S01 branch was absent in the preflight read, and the index was empty. The final commit identity, push and CI outcomes belong to the post-commit execution report.

The owner approved six gross hours daily at 80% productivity, or 115.2 productive hours over December 6–29, 2026, with December 30–31 reserved for submission and contingency. The provisional forecast is 80/109/160 productive hours and the likely contingency at approval is 6.2 hours. The 53-hour S01 allocation and 163-hour overall forecast remain in force. Preserve all P0 requirements and mandatory verification. P1 and P2 stay deferred. Subsequent work should use shorter source-referenced prompts and smaller verified Git checkpoints.

## S01 engineering and publication closeout

### Accepted engineering evidence

Prompt 15 historically verified 7 unit tests and 37 real MySQL integration tests, all 44 passing with zero failures, errors or skips. Local JaCoCo reported 1295/1443 lines (89.74%) and 404/544 branches (74.26%). The FIFO policy reported 10/10 lines and 12/12 branches. The recorded Chrome journeys, original-deadline and restart durability, outage and recovery, authorization and transaction review, and local artifact and dependency inspection remain the engineering evidence. Prompts 16B-R and 16C did not rerun those checks. [Final Prompt 15 verification](#final-runtime-result-and-repository-state)

### Published S01 implementation

| Item | Recorded identity |
| --- | --- |
| Commit | `ca04a75065379c18fc374a31a41fa47354a4cbd2` |
| Parent | `e098b3c7367500b9e9a5fed20fecf8ceb19d6f67` |
| Tree | `b2933178d21013a295c0e72f92d19e8323d5d55a` |
| Message | `feat: implement verified S01 booking and service lifecycle` |
| Inventory | 55 changed paths, 40 added files, 15 modified files, 18,830 insertions, 18 deletions |

Prompt 16A created the commit but its feature push failed for lack of non-interactive GitHub authentication. The owner subsequently pushed that commit. Prompt 16A.1 independently verified the published feature and returned `S01_PUBLISHED_CI_EVIDENCE_LIMITED`. Prompt 16B-R reconciled the publication manifest with Prompt 15 and verified that only append-only publication metadata in CODEX_PROMPTS.md and STAGE_SUMMARY.md differed. The reviewed product, test and configuration fingerprints matched. [Published commit](https://github.com/shailesh3007/queuenexus/commit/ca04a75065379c18fc374a31a41fa47354a4cbd2) · [Manifest decision](DECISION_LOG.md#prompts-16a-through-16c--s01-evidence-closeout-decisions)

### Exact-SHA CI metadata

Both runs were Java verification, event `push`, attempt 1. The `verify` jobs and mandatory `Verify with MySQL Testcontainers` step succeeded without a skip. The committed command was `./mvnw -B -ntp clean verify`. GitHub metadata confirmed successful upload of the `verification` artifact in both runs. [Committed workflow](../../.github/workflows/s00-ci.yml)

| Head | Run | Verify job | Maven step | Artifact ID and size | SHA-256 digest |
| --- | --- | --- | ---: | --- | --- |
| Feature `ca04a75065379c18fc374a31a41fa47354a4cbd2` | [47508557626](https://github.com/shailesh3007/queuenexus/actions/runs/47508557626) | `145638328755` | 75 seconds | `15927927053`, 581,682 bytes | `2c5934e6cac189ad61044fd62d831789ebc79e56f3fb75b7a21d946fcb9d8eae` |
| Main `11fbc06f5e3cb905cec78a5453175f2b6cef7ed7` | [47508738218](https://github.com/shailesh3007/queuenexus/actions/runs/47508738218) | `145638892402` | 79 seconds | `15927264197`, 581,679 bytes | `574f2d6822e71bc818ad64c0b79780d117e0321c44a47aa5c08192ad46fd8f24` |

### Owner-accepted report contents

The owner-accepted ChatGPT archive inspection report records for each archive 7 unit tests, 37 integration tests, 44 passing tests, zero failures, errors or skips, coverage of 1295/1443 lines and 402/544 branches, and 10/10 FIFO lines and 12/12 FIFO branches. It also reports real MySQL Testcontainers, image tag `mysql:8.4.13`, and Connector/J 26.10.0 on the test classpath.

Prompt 16B-R directly verified GitHub metadata associating the artifacts with their exact runs and SHAs, and digests matching the supplied archive checksums. Codex did not directly inspect the supplied archive copies. Complete remote logs were inaccessible and authenticated provenance of the copies was not fully established. The image tag and test classpath leave the remote RPM patch and packaged driver exclusivity unverified. The owner accepted this evidence combination under S01-CI-E01, limited to S01. CI-01 and CI-02 remain non-blocking with their separate counters and unestablished causes. Required dependency, runtime, packaging and release security revalidation remains open. [Decision record](DECISION_LOG.md#prompts-16a-through-16c--s01-evidence-closeout-decisions)

### PR #6 and local main reconciliation

The owner confirmed the existing merge was intentional and accepted it subject to reconciliation. Prompt 16B-R verified merge `11fbc06f5e3cb905cec78a5453175f2b6cef7ed7`, first parent `e098b3c7367500b9e9a5fed20fecf8ceb19d6f67`, second parent `ca04a75065379c18fc374a31a41fa47354a4cbd2`, and integrated tree `b2933178d21013a295c0e72f92d19e8323d5d55a`. Feature and integrated trees were identical. [PR #6](https://github.com/shailesh3007/queuenexus/pull/6) · [Merge commit](https://github.com/shailesh3007/queuenexus/commit/11fbc06f5e3cb905cec78a5453175f2b6cef7ed7)

Prompt 16B-R ended on `main` with HEAD, local main, origin/main and actual remote main all at the merge SHA. The index was empty, the working tree was clean, and local and tracked main showed zero divergence. The local and remote S01 feature remained at the published SHA. The historical S00 feature remained `8dcd22ac81fca232488b026f3acc7374cca1b931` locally and `d7d3e353ce02088796e445c0b7995d0ea38603be` remotely. The research PDF retained SHA-256 `d8d08acdc0eb4ebf271df4da3790ad0f9f947fc76a9c06f765b1cefd22c43d98`. The execution created zero commits and changed zero remote refs. **Verdict — S01_RECONCILED_AND_ACCEPTED.** The owner subsequently accepted the result.

### Approved remaining work

| Remaining work | Optimistic | Likely | Pessimistic |
| --- | ---: | ---: | ---: |
| S01 evidence documentation | 0.5 | 1 | 2 |
| S02 intelligent scheduling | 16 | 22 | 30 |
| S03 arrival and recovery | 19 | 26 | 37 |
| S04 operational resilience | 19 | 25 | 36 |
| S05 policy simulation | 10 | 14 | 20 |
| S06 release and challenge closeout | 14 | 19 | 29 |
| Contingent S00 follow-up | 0 | 0 | 2 |
| Total productive hours | 78.5 | 107 | 156 |

The owner accepted these figures as the forecast baseline. Preserve the six-hour gross workday, 80% productivity assumption, 115.2-hour December 6–29 productive capacity and December 30–31 submission reserve. The 53-hour S01 and 163-hour overall allocations and approved P0 requirements remain in force. The nominal likely contingency is 8.2 hours. Actual remaining contingency is unmeasured. The one-hour documentation closeout includes preparation, owner review and separate publication.

### Challenge-stage status at the S01 evidence checkpoint

| Stage | Status |
| --- | --- |
| Understand | Complete. |
| Plan | Complete. |
| Build | S00 and S01 engineering complete. S02–S06 pending. |
| Test | Incremental verification ongoing. |
| Review | Incremental engineering review ongoing. |
| Document | S01 evidence candidate awaits exact-diff review and controlled publication. |
| Ship | Final release and deployment pending. |
| Automate | CI foundation operational. Remaining challenge automation obligations pending. |

Prompt 16C authorizes only an unstaged evidence candidate for review. Publication and S02 require separate owner authorization. The stage index and approved planning documents remain outside this documentation allowlist. [Challenge evidence index](../README.md)

## S01 documentation publication and integration

After Codex DNS failures during Prompt 16D and 16D.1, the owner created the publication branch, staged the reviewed evidence, committed, pushed, integrated PR #7, and synchronized the local repository. The documentation commit is `f5abc9952ffab8590e4582d8ad8dd0a609bafc96`. Prompt 17 locally verified that the commit is in the ancestry of the PR #7 merge `b42f414276af335b27f98211227a6a7603cf7bcc`, with integrated tree `980e398a3f5574b5aa5e000d02fb47b193aae80a`. Documentation CI confirmation remains owner-managed. S01-CI-E01 remains limited to S01. CI-01 and CI-02 remain accepted non-blocking findings. Required release security, dependency, runtime and packaging verification remains open.

## Official Prompt 17 · S02-A and S02-B

- S02-A consolidated FIFO and the advanced ordering for this package in `DispatchPolicy`. It filters eligibility and compatibility, applies stable ordering across sequence and window service heads, and returns approved reasons including no eligible customer. Protection supplied by a caller ranks first in the advanced evaluator. Live dispatch continues to use FIFO.
- S02-B added supervisor grant/revoke with structured reasons, durable entry order, repeat-safe audit, and unchanged episode age. An early verified window claim starts as ordinary and gains preference at slot start. A valid in-window or grace claim earns preference at its actual claim time. The original cutoff is exclusive, and earned preference persists through the same episode. Sequence ordering is covered in the pure evaluator. The live sequence booking and recovery workflows remain deferred.
- Java 21 offline Maven verification passed 12 unit tests and 40 real MySQL 8.4.13 integration tests, with zero failures, errors or skips. The integration suite verified populated V4-to-V5 migration, FIFO and advanced-policy gating, role and establishment scoping, CSRF, replay, actor attribution, and rollback on required audit failure. Full S02 verification remains required in Prompt 19.

## Official Prompt 18 · S02-C and S02-D

- S02-C added the shared two-bypass limit across compatible counters. A preferred dispatch counts each older, eligible ordinary episode once. Protected episodes rank by common age before preferred categories. Reservation activation archives unprotected partial tallies and preserves earned protection. V6 keeps committed event history and supports earlier FIFO rows.
- S02-D added the supervisor coordinated endpoint and operations control. It validates the requested OPEN idle counters, evaluates the least flexible first, and reads tentative assignments and protection again at each step. The entire request commits together. Existing single-counter grants and immediate Call Next semantics remain in place. Dispatch reason and safe decision facts are persisted, and staff views display the reason.
- Final offline Java 21 Maven verification passed 13 unit tests and 44 real MySQL 8.4.13 integration tests, with zero failures, errors or skips. Coverage of the scenarios included a priority bypass followed by a reservation-preference bypass, shared counting across counters, rollback of an entire coordinated request on second-step audit failure, repeat-safe replay, concurrent assignment uniqueness, current staff scope, populated V5-to-V6 migration, and FIFO/no-selection regression. JavaScript syntax passed. Browser and full S02 acceptance remain Prompt 19 work.

## Official Prompt 19 · S02 final engineering acceptance

**S02_ENGINEERING_ACCEPTED_READY_FOR_PUBLICATION_AUTHORIZATION.** FR-006/010/011 and BR-003/004/010 are verified for the implemented S02 scope against AC-02/04/05/06/07/12/18/25/26. FR-012 and AC-08 have the shared deterministic engine and policy fixtures needed by S05. The scheduled replay scenarios and later recovery and disruption lifecycles remain in their approved slices. Reviewed one assignment creation path, all qualifying older compatible ordinary recipients, durable two-bypass protection, post-lock time, role freshness, rollback and private explanation boundaries. Prompt 19 added a targeted post-lock regression and left product code unchanged.

- Clean Java 21 Maven verification with Ryuk 0.12.0 and MySQL 8.4.13 passed 13 unit and 45 integration tests, with zero failures, errors or skips in 72 seconds. Clean V1–V6 migration, populated V4/V5 upgrades, Hibernate schema validation, rollback, replay, cross-counter contention and S01 regressions passed. JaCoCo reported overall 1502/1650 lines (91.03%) and 513/662 branches (77.49%). Core policy plus queue reported 473/484 lines (97.73%) and 215/248 branches (86.69%), above the 80% core line target. The pure policy reported 93/94 lines (98.94%) and 76/82 branches (92.68%).
- Chrome 151.0.7922.108 verified the booking and private status path, check-in, authorized priority grant and revoke, role and CSRF denial, early reservation activation, two bypasses, coordinated protection and staff DOM explanations, no-selection and occupied/paused responses, scoped no-store status, polling, FIFO, restart and same-key response recovery. An isolated database stop made readiness return 503 while liveness remained 200. Readiness recovered on restart. JavaScript syntax passed.
- The isolated Compose runtime used the clean host-built JAR and the cached Temurin runtime stage equivalent. The host/container SHA-256 matched at `7697d814674bd05c6ea5c59d8476834c16263448bf6b9f5157e787745a41f7d5`. Runtime UID/GID was 10001:10001. Connector/J 26.10.0 was resolved and was the sole packaged MySQL JDBC driver. Both runtime MySQL executables belonged to `mysql-community-server-minimal-8.4.13.1-1.el9.x86_64`. A fresh multi-stage Dockerfile image build remains release work. S01-CI-E01, CI-01, CI-02 and mandatory release security, dependency, runtime and packaging revalidation remain in force. S01 documentation CI confirmation remains owner-managed.
- The carried-forward engineering forecast for S03–S06 and contingent S00 is 62 / 84 / 124 productive hours. Owner publication and CI handling remain outside this projection. The approved allocations and submission reserve remain in force. Human productive effort is unmeasured.

## S02 owner-managed publication and integration

The owner published S02 feature commit `5602453df043e220c83f00b667460bf9b6a0d742` and integrated PR #8 at merge `9120a219c0917f75f166690d2b094f70dad953cd`. Prompt 20 confirmed the feature commit in local ancestry and the integrated tree `0d48d26b483e4316ee3188d71eade9d7309af0f9`. GitHub PR checks were reported successful by the owner. Exact staged candidate identity and detailed feature/main CI artifacts remain unconfirmed. S01-CI-E01, CI-01, CI-02 and mandatory release security, dependency, runtime and packaging revalidation remain in force.

## Official Prompt 20 · S03 arrival lifecycle and early service

- Confirmation and claim support configured sequence service-sessions alongside time windows. Sequence numbers are issued at confirmation and reused at check-in, with half-open session admission and absent bookings excluded from dispatch. Time-window claims honor their original grace during controlled closing.
- Reception can record a verified very-early opportunity. A scoped early call uses the shared policy to protect existing demand and commits a compatible assignment, once-only quota release, audit and repeat-safe result. A missed provisional assignment retains the claimed relationship and release. Staff-assisted conversion with explicit consent cancels the original booking and admits an ordinary ticket in an independently valid walk-in session. V7 records verified order, claim provenance and conversion lineage.
- Offline Java 21 Maven clean verification passed 14 unit and 53 real MySQL 8.4.13 integration tests, with zero failures, errors or skips. Coverage of scenarios included staffed sequence and mixed-mode quotas, closing grace, early selection and no displacement, concurrency, replay, explicit conversion, current staff scope and CSRF, late audit rollback, and FIFO and advanced policy regressions. Ryuk was enabled and JavaScript syntax passed. Sequence mode was exercised using configured synthetic fixtures. The default synthetic seed continues to use time windows.

## Official Prompt 21 · S03 missed-turn and late-arrival recovery

- Preserved the exclusive two-minute deadline and stable ticket identity, then added verified return and temporary absence through receptionist-scoped commands. Missed-turn preference is usable once. Later return uses ordinary ordering. Late recovery links a new eligibility episode to its expired booking and keeps its original display issue where present. V8 enforces one active alternative per chain and persists the two recovery counters and shared gate.
- Single and coordinated dispatch use the same policy and transactional accounting. Protected ordinary dispatch advances demanded same-service categories. Preferential recovery creates qualifying bypasses, and spare recovery proceeds only with no higher eligible demand. Existing private booking status links authorized recovery tickets, and staff receive recovery explanations without exposing credentials. Historical S01 CI limitations, the S02 CI evidence limitation and mandatory release revalidation remain in force.
- Offline Java 21 clean Maven verification with Ryuk and MySQL 8.4.13 passed 16 unit and 62 integration tests in 92 seconds, with zero failures, errors or skips. A focused policy run also passed all 11 tests. Verified original deadlines and token identity, late admission and call contention, once-only allowances, both thresholds, protected ordinary contribution, cross-session same-service progress, frozen and absent demand, fair bypasses, second-step rollback, replay, FIFO, authorization, CSRF and private recovery status. JavaScript syntax passed. Browser journeys remain unverified for this package.

## Official Prompt 22 · S03 replacement and remedial correction

- Corrected Prompt 21's category-credit retention for voluntary absence. A category with no eligible demand loses unused credits when operational, while other eligible demand preserves its progress. Disruption freezes the state. Temporary absence alone retains the gate state until a qualifying ordinary dispatch or the approved genuine end of all demand.
- Added private read-only replacement options across the existing seven-day horizon, linked replacement with a durable two-confirmation cap, explicit decline, and staff-assisted withdrawal. Active replacement and onsite admission are mutually exclusive. Cancellation and expiry clear an unclaimed alternative once. Withdrawal clears the active pointer while preserving consumed admission and quota. Completed visits block replacement.
- Added a supervisor-only remedial claim that terminalizes the invalid unassigned ticket, preserves historical lineage, and keeps the original display, reservation and quota. V9 provides parent lineage, one live claim and one live display issue while retaining invalid history. S01-CI-E01, CI-01, CI-02, the S02 publication evidence limitations, and release revalidation obligations remain in force.
- Clean Java 21 Maven verification with Ryuk and real MySQL 8.4.13 passed 16 unit and 72 integration tests in 103 seconds, with zero failures, errors or skips. Clean V1–V9 and populated upgrade fixtures passed. The focused rerun passed 11 policy and four MySQL tests. Verified read-only options, horizon and cutoff, lineage and ledger, replacement races and quota contention, completion and withdrawal, remediation limits, active authority, CSRF, replay, rollback, and S01–S03 regressions. JavaScript syntax passed. Browser and full runtime acceptance remain Prompt 23 work.

## Official Prompt 23 · S03 final engineering acceptance

**S03_ENGINEERING_ACCEPTED_READY_FOR_PUBLICATION_AUTHORIZATION.** Local acceptance covers the implemented S03 scope. The verified baseline is feature/s03-arrival-recovery at 9120a219c0917f75f166690d2b094f70dad953cd with tree 0d48d26b483e4316ee3188d71eade9d7309af0f9. Publication remains owner-managed. [Review decisions](DECISION_LOG.md#official-prompt-23--acceptance-findings-and-boundaries)

| Work item | Requirements and rules | Acceptance and test specification | Observed verification |
| --- | --- | --- | --- |
| S03-01 | FR-003/005/014, BR-001/002/012/015 | AC-03/14/16/23, T-01/05/06 | Sequence booking and check-in preserve original order and display. Window grace is original and exclusive during closing. Earlier ordinary demand blocks an early call. A compatible spare call or consented conversion releases quota once. |
| S03-02 | FR-007, BR-005/009 | AC-13/17/24, T-09/10 | Original two-minute call cutoff, verified return, one missed preference, ordinary subsequent return, service-specific two/five thresholds, shared gate, absence reset and disruption freeze. FIFO and advanced policy, coordinated selection, protected ordinary progress and bypass effects passed. |
| S03-03 | FR-009/013, BR-008/015 | AC-15/17/23, T-04/09 | Private read-only browsing, exact cutoffs, two confirmed replacements per chain, cancellation/expiry, voluntary decline, competing last quota and onsite admission, completed-visit rejection and admitted-ticket history passed. |
| S03-04 | FR-011/015, BR-004/011/015 | AC-12/19/23, T-05/09/12 | Supervisor remedy preserves booking order, quota and display identity. Invalid history remains, with one live claim and no remedy for assigned or expired claims. Injected audit failure rolled back the correction. |

The shared establishment barrier and READ COMMITTED control conflicting commands. Source and tests covered current time and authority after the barrier, sorted explicit inventory locks, database uniqueness of live claims and active assignments, atomic quota/recovery/bypass/audit effects and replay or conflict on matching or changed requests. Current credential scope, delivery expiry, revocation, CSRF, and purpose-limited private status were checked. The two medium findings were fixed. A regression extends the existing early-call audit failure case and Chrome reproduced then verified the receipt clearing defect. No open critical or high defect was identified in the S03 review. [Requirements](../../docs/REQUIREMENTS.md) · [Acceptance criteria](../../docs/ACCEPTANCE_CRITERIA.md) · [Test specification](../../docs/design/TEST_STRATEGY.md)

Clean Java 21 Maven offline verification ran with real MySQL 8.4.13 Testcontainers and Ryuk 0.12.0 enabled. All 16 unit and 72 integration tests passed with zero failures, errors or skips. External wall time was 137.39 seconds. Maven reported 2 min 15 sec. Clean V1–V9, populated upgrades through V7, V8 and V9 with pre-upgrade snapshots and authorized replay, Hibernate schema validation, S00–S02 regressions and JavaScript syntax all passed. JaCoCo reported overall 2,156/2,330 lines (92.53%) and 854/1,084 branches (78.78%). Policy plus queue reported 885/902 lines (98.12%) and 450/510 branches (88.24%), above the 80% line minimum.

Chrome 151.0.7922.108 drove the actual JavaScript UI on loopback with isolated real MySQL. Observed window booking, receipt delivery and clearing, private credential exchange, denied unauthorized status and missing CSRF, staffed sequence check-in, early no-displacement and spare service, voluntary conversion, real first missed-call expiry, verified return, preferential recovery at both thresholds, subsequent ordinary return, temporary absence, visible dispatch explanations, shared service gate close and reopen, same-day and future-day replacement and cancellation, late admission, and supervisor correction with receptionist denial. The browser checked no-store and CSP, the HttpOnly/Lax customer context, and sampled credentials absent from browser storage, URLs and app logs. Synthetic fixture changes expedited booking expiry and the second missed deadline; the first two-minute boundary elapsed normally. Headless Chrome did not exercise physical printing or a mobile device. The repository's default demo configuration remained unchanged.

Isolated Compose used a multi-stage Dockerfile build and a rebuild of the corrected source. Temurin 21.0.13.1 ran as UID/GID 10001:10001. Corrected app image SHA-256 was e3c6f4856982b12dd664fc33c2ec233570dffb48a6c85ec161005b817d9223b2. The running JAR SHA-256 was 58b3d57d06a62d4fb4e0500f8eff2254cd26f1632967392e0d2ac094fbf0e0e9. The host clean Maven JAR SHA-256 was dd157ea87b10e5af31b2c5ac539be3ab9d9feaf668b4d4f5ba3fc5fdf0f523be. All 181 packaged application entries and the sole packaged MySQL JDBC driver, Connector/J 26.10.0, matched byte for byte across the two JARs. SQL reported MySQL 8.4.13, and the server package was mysql-community-server-minimal-8.4.13.1-1.el9.x86_64. Runtime Flyway history showed V1–V9 successful. The existing Flyway MySQL support warning remains.

Snapshots survived restarts with original booking and assignment deadlines, tickets, chains, allowances, quota movements, a closed gate with outstanding demand, and an open gate with nonzero progress. Exact booking, both replacements and late-admission replays after restart left business, outcome and audit state unchanged. A changed request returned 409. During a MySQL outage, readiness and a fresh mutation returned 503. Readiness and browser mutations recovered after the database was restored, with no outage writes observed.

S01-CI-E01 stays limited to S01. CI-01 and CI-02 and the S01 documentation CI limitation carry forward. S02 exact staged identity and detailed feature/main CI artifacts remain unconfirmed. No GitHub access or publication operation occurred in Prompt 23. S04 disruption, finalization, authoritative outage reconciliation and retention remain pending. S05 simulation and S06 release work remain pending, including security scanning and image provenance, secure deployment, release packaging and the actual backup/restore verification. S03 runtime smoke and package inventory do not discharge those release gates.

| Remaining engineering work | Low | Likely | High |
| --- | ---: | ---: | ---: |
| S04 operational resilience | 19 | 25 | 36 |
| S05 policy simulation | 10 | 14 | 20 |
| S06 release and challenge closeout | 14 | 19 | 29 |
| Contingent S00 follow-up | 0 | 0 | 2 |
| Total productive hours | 43 | 58 | 87 |

The previous 62/84/124 forecast included S03. The later bands are retained because the remaining resilience, simulation and release requirements are unchanged. Approved allocations and submission reserve remain in force. Owner publication and CI handling are outside the engineering forecast. Observed Prompt 23 execution took approximately 24 minutes of wall time. Human productive effort was unmeasured against the four-hour allocation.

Both task-owned Compose projects, their volumes and the remaining rootless Testcontainers resources were removed. The isolated Chrome session and Docker daemon were stopped. The owner can regenerate the allowlist-bound manifest and binary patch with the external fingerprint script. No index write is needed for regeneration.

## S03 owner-managed publication and integration

The owner published S03 feature commit `3728c1cfd147f2731d4da61438159bbea7e5a64a` and integrated PR #9 at merge `f956b78fe7b2a4294f25bb63f4931bd594a7f281`. The owner supplied merge and local synchronization evidence matching 30 changed paths, 3,350 insertions and 230 deletions. Prompt 24 confirmed local ancestry, those merge counts and baseline tree `d93cb1ed9f9eb84145204907183dfcf97ed1987f` with a clean worktree and empty index. Exact published candidate identity and detailed remote CI execution remain unconfirmed. S01-CI-E01, CI-01, CI-02, the S01 documentation CI and S02 publication evidence limitations, and all mandatory release verification remain in force.

## Official Prompt 24 · S04 counter disruption and interruption

- S04-01 implements the applicable FR-008/015 and BR-006/011 scope. AC-02/04/13/19/24 and T-11 were exercised with planned pause, release before service, held interruption, supervisor resolution, current authority and concurrent Call Next, Start and Complete. The release retains the original episode and earned protection. Resolution retains physical start and dispatch history. Abort ends the visit without refunding consumed quota. T-14 work on authoritative outage reconciliation and finalization remains with S04-02. [Backlog](../../docs/planning/IMPLEMENTATION_BACKLOG.md) · [Test specification](../../docs/design/TEST_STRATEGY.md)
- The same staffed allocator reads the persisted counter mode during booking and availability. Unavailable counters reduce confirmable capacity without changing a confirmed reservation or deadline. OPEN occupied counters continue to count as staffed capacity. Applicable recovery state freezes and unfreezes in the coordinated transaction, with no added credits on restoration. V10 extends the ticket and assignment lifecycle constraints and retains the existing active uniqueness keys. [Implementation decisions](DECISION_LOG.md#official-prompt-24--counter-operation-and-physical-work)
- Focused verification passed 11 existing policy tests and eight disruption MySQL regressions. The final clean Java 21 `mvn -o clean verify` included the added recovery-gate policy test and passed 17 unit tests and 80 integration tests with zero failures, errors or skips in 280.84 seconds wall time. MySQL 8.4.13, Testcontainers and Ryuk 0.12.0 were observed. Clean V1–V10, populated V9→V10 with historical rows retained, Hibernate validation, S00–S03 regressions and JavaScript syntax passed. The Flyway support warning remains. JaCoCo reported overall lines 2,314/2,498 (92.63%) and branches 969/1,229 (78.84%). Core policy plus queue lines were 1,031/1,055 (97.73%) and branches 557/645 (86.36%).
- Headless Chrome exercised the new controls through the packaged host app with isolated real MySQL. It observed suspended availability and the private capacity warning, closure and controlled release, redispatch with the same display number, occupied hold on restore, supervisor resume and verified completion. The MySQL regressions exercised safe requeue, abort and the remaining authorization and concurrency cases. The first full run found a stale exact migration count assertion, which was updated. A later run stopped with the session, so the final result comes from a clean rerun after restoring the isolated daemon.
- **S04_24_IMPLEMENTED_AND_VERIFIED.** Approximately 26 minutes of active wall time across the two sessions, excluding the interruption. Human productive effort was unmeasured. All four historical evidence prefixes were preserved, and all changes remain unstaged. Remaining S04 work includes controlled session closing and finalization, authoritative outage reconciliation, retention and restoration, and broader supervisor and administrative operations. Approved allocations remain in force.

## Official Prompt 25 · S04 supervisor corrections and session closure

**S04_25_IMPLEMENTED_AND_VERIFIED.** This package covers the correction and closure portions of S04-02 and S04-04, including FR-011/015/017, applicable FR-008/016, BR-001/004/005/006/009/011/013/014/015 and AC-05/06/09/12/13/14/17/18/19/24/26. Verified applicable T-02/05/09/10/11/12/13/16/17 behavior. T-14 manual outage work and T-20 retention and restoration remain pending. [Backlog](../../docs/planning/IMPLEMENTATION_BACKLOG.md) · [Test specification](../../docs/design/TEST_STRATEGY.md)

- Supervisor corrections cover erroneous check-in through the existing remedy, erroneous absence and miss through verifiable episode reinstatement, wrong service before assignment, incorrect counter assignment through controlled release, a mistaken start after interruption, and individually proven recovery compensation. The commands preserve historical dispatch effects, enforce current authority and atomically audit the correction and replay outcome. [Correction decisions](DECISION_LOG.md#official-prompt-25--compensation-closure-and-authority)
- V11 persists session phase, finalization time, the ordinary admission cutoff, the Prompt 26 reconciliation-hold boundary and corrected-visit linkage. During CLOSING, valid confirmed grace and service for admitted customers survive. Finalization blocks on valid entitlements, waiting or absent visits, skipped visits, active assignments, unresolved alternatives and a session hold. It requires explicit resolution and expires due unclaimed bookings atomically. Staff safeguards protect the last active administrator, immediately apply revocations to later actions and keep operational and administrative audit access role-scoped.
- Focused verification passed 13 unit and seven MySQL integration tests. Final Java 21 `mvn -o clean verify` passed 18 unit and 87 integration tests with zero failures, errors or skips in 321.37 seconds wall time. Real MySQL 8.4.13 and Ryuk 0.12.0 were observed. Clean V1–V11, populated upgrades through V11, Hibernate validation, JavaScript syntax and S00–S03 and Prompt 24 regressions passed. JaCoCo overall lines were 2,604/2,818 (92.41%) and branches 1,118/1,450 (77.10%). Core policy and queue lines were 1,254/1,286 (97.51%) and branches 672/802 (83.79%).
- Headless Chrome confirmed wrong-service correction with the same display, the closing blocker, explicit unserved resolution and successful finalization. The scheduled end was adjusted only inside the disposable fixture. The existing Flyway MySQL support warning, S01–S03 CI evidence limitations and mandatory release checks carry forward.
- The baseline HEAD and empty index were verified, with Prompt 24 work preserved. GitHub was not accessed. Approximately 23 minutes of active wall time were observed across sessions, excluding time between sessions and the owner decision. Human productive effort was unmeasured. The six-hour package and existing S04 allocation remain in force.

## Official Prompt 26 · S04 offline reconciliation, retention and durability

- S04-02 and S04-03 implement applicable FR-015/016/017, NFR-002/007/008 and BR-006/011/013/014. The durable hold, authoritative deadlines and supervised facts trace to AC-04/13/14/19/21/24 and T-14/T-15/T-16. Retention and the isolated restore trace to AC-12/21/25/26 and T-12/T-20. [Backlog](../../docs/planning/IMPLEMENTATION_BACKLOG.md) · [Test specification](../../docs/design/TEST_STRATEGY.md)
- V12 adds the establishment hold and immutable linked observations. Under the existing establishment transaction, a supervised hold gates fresh admissions, booking and normal service commands, dispatch, expiry classification and finalization. It allows authenticated status and approved supervision. Release requires explicit verification, resolved observations and no active assignments. Offline facts preserve observed and recorded timestamps, protect occupancy and original deadlines, and add no synthetic dispatch or fairness/recovery credits.
- Administrators can preview and explicitly run bounded retention batches. Tracking and encrypted redelivery validity are independent of cleanup. The bounded deletion path covers expired delivery material and outcomes, eligible standalone terminal visits and their age-mature admission audit once the visits are retired. Linked quota, visit-chain, fairness and incident evidence stays protected. The runbook records database isolation and manual activity steps, lost-response retry, restore validation and the external key and configuration dependencies. [Runbook](../../docs/design/OPERATIONS_AND_RECOVERY.md)
- The final Java 21 `mvn -o clean verify` succeeded in 2 minutes 29 seconds with MySQL 8.4.13 and Ryuk 0.12.0. All 18 unit and 93 integration tests passed, with zero failures, errors or skips. Clean V1–V12, populated upgrades through V7–V12 and Hibernate validation passed. JaCoCo measured overall 2,867/3,114 lines (92.07%) and 1,278/1,679 branches (76.12%). Core policy and queue measured 1,435/1,481 lines (96.89%) and 806/987 branches (81.66%), above the 80% line target. JavaScript syntax and whitespace checks passed.
- The MySQL drill exported synthetic data with `mysqldump --single-transaction` and imported it into a separate isolated schema. It matched serialized row digests for 14 tables covering quota, bookings, assignments, visit chains, episodes, recovery, hold and observations, audit, outcomes and Flyway. The restored application validated the schema and replayed the original booking, hold and observation without a duplicate write. The expired digital call retained its original deadline and remained called under the active hold. Earlier restore keys were retained for valid decryption and the drill configured a new write key.
- Actual Chrome against the host-built package and isolated MySQL exercised declaration, conflict, premature release prevention, verified release and missing-CSRF rejection. In the outage drill, readiness returned 503, liveness stayed 200, and the authenticated mutation returned 503 without an incident identifier. Both probes recovered to 200. The same key then succeeded and replayed the same incident with one declaration audit for that intent.
- Chrome on the final packaged build also exercised the linked offline-only start, interruption and completion, with release blocked at both pending stages and allowed after the final fact. A missing-CSRF request returned 403. The runtime used a host-built JAR with Docker Compose MySQL. The JAR includes Connector/J 26.10.0 and has SHA-256 `1e331996d7ed4dca0df3c409787cc514a5e08c6688e7724ddf959092a1236d68`.
- **S04_26_IMPLEMENTED_AND_VERIFIED.** Approximately 38 minutes elapsed across editor interruptions and verification retries. Human productive effort was unmeasured. S04 integrated acceptance and candidate preparation remain for Prompt 27. Outstanding S01–S03 CI limitations and the Flyway warning on MySQL 8.4 remain. Final release packaging, image provenance/security checks, deployment and release-environment backup/restore remain S06 gates. The index is empty, the four historical evidence prefixes are preserved, and the unchanged unrelated untracked workflow skill is excluded from product publication.

## Official Prompt 27 · S04 final engineering acceptance

| S04 slice | Requirements and decision coverage | Acceptance evidence |
| --- | --- | --- |
| S04-01 | FR-008/015, BR-006/011/015, P-02/P-04, C-02, ED-03/06/14. Independent counter state, planned pause, controlled release, occupied interruption, compatible capacity, and accounting preservation. | AC-02/04/13/17/19/24, T-09/10/11/14. Disruption races with existing dispatch and service paths, original confirmed deadlines, and preservation of assignment, eligibility and recovery history. |
| S04-02 | FR-015/016, NFR-002, BR-001/006/011/013, P-03/P-04/P-05, C-01, ED-06/07/14. Closing, finalization, hold admission barriers, original deadlines, offline facts and restart. | AC-09/14/18/19/21/24, T-02/13/14/15. Concurrent finalization, hold and service guards, original deadlines, authorized replay and observed versus recorded facts. |
| S04-03 | FR-016/017, NFR-007/008, BR-013/014, P-05/P-06/P-07, ED-06/07/12/15. Retention, backup/restore and current-authority safeguards. | AC-12/21/25/26, T-12/15/16/20. Bounded preview, age and reference safety, audit rollback, current permission and restore/replay checks. |
| S04-04 | FR-010/011/015/017, BR-014/015, D-05/D-06, P-03/P-06, C-02, ED-06/07/12. Compensating corrections, staff administration and scoped audit. | AC-05/06/12/19/23/26, T-09/12/16/17. Supervisor correction and historical identity, administrator separation, revision checks and attributable audit. |

Closing and finalization retain original eligible grace and reject unresolved obligations. Corrections append compensating events for erroneous claims, wrong service, false missed turns or absence, mistaken start and wrongly consumed recovery. Controlled release preserves valid age and does not reverse already committed bypass effects. Explicit verification allows ongoing service or a held interruption to retain the same assignment when a reconciliation hold is released. Release still blocks unverified occupancy and open conflicts. See the [decision record](DECISION_LOG.md#official-prompt-27--integrated-resilience-review).

The reconciliation interlock depends on the operator isolating traffic before manual service and choosing the declaration-required startup mode for reported or suspected activity. The implemented database hold independently blocks normal mutations and missed-call classification once declared. Reconnecting the database does not lift the hold. Routine restart uses original deadlines and does not declare a hold. [Runbook](../../docs/design/OPERATIONS_AND_RECOVERY.md)

| Remaining engineering forecast | Low | Likely | High |
| --- | ---: | ---: | ---: |
| S05 policy simulation | 10 | 14 | 20 |
| S06 secure release and closeout | 14 | 19 | 29 |
| Contingent S00 follow-up | 0 | 0 | 2 |
| Total productive hours | 24 | 33 | 51 |

Retain the existing forecast bands and approved allocations. Simulation, final release-environment backup/restore, release dependency and image security checks, provenance and secure deployment are separate gates. S01 CI-01/CI-02 and documentation CI limitations, S02 candidate identity and remote CI limitations, and S03 exact committed candidate and detailed CI limitations carry forward. Flyway continues to warn that MySQL 8.4 exceeds its tested support version.

- Exact candidate Java 21 clean verification succeeded in 2 minutes 41 seconds. Surefire ran 18 unit tests and Failsafe ran 97 real MySQL 8.4.13 integration tests with Ryuk 0.12.0 enabled, with zero failures, errors or skips. Clean V1–V13, staged populated upgrades through V10–V13, Hibernate validation, READ COMMITTED configuration, JavaScript syntax and the S00–S03 and Prompt 24–26 regressions passed. The first review run exposed nondeterministic fixture deletion order for linked observations, which was fixed by removing dependents before their referenced rows.
- JaCoCo overall coverage was 2,942/3,205 lines (91.79%) and 1,334/1,772 branches (75.28%). Core policy and queue were 1,442/1,490 lines (96.78%) and 814/1,000 branches (81.40%). Reviewed remaining paths include invalid or mismatched correction proof, invalid observed time and identity, requeue with absent presence, mismatched session resolution, hold attestation prerequisites and label/configuration input guards. No additional branch threshold was imposed. The retained-dispatch test checks both single and coordinated outcomes before and after expiry.
- Current-candidate Chrome confirmed a resumed application's active assignment, planned pause preserving service, explicit interruption, restore retaining occupancy, supervisor resume, an age and dependency retention preview, administrator operational denial, and rejection of a policy change during active work. The earlier current-candidate run preserved the original display with release/redispatch in the fixture, recorded and cleared a conflict, blocked normal dispatch and premature release, released the hold while a verified assignment stayed in service, and rejected a missing-CSRF request. Capacity suspension/restoration, private disruption warning, wrong-service correction, blocked finalization, unserved resolution and successful finalization use the existing Prompt 24–25 browser evidence and current MySQL regression suite. Those specific browser journeys were not repeated end to end in the final regression.
- A fresh multi-stage Dockerfile build produced image `sha256:1d141546ebca0c3568f71f9a4ed87280771a410657f79af4e8bae01f0eb6275a` running as UID/GID 10001. Image JAR SHA-256 is `50e88837e7d84e5213fb825893a79be13ddb98d74bfdf391cb46884d63bdfe4f`. The host package SHA-256 is `0ac7860c9e110407ec5ffc6588ec590297f3931227e1cb96b8e65a1242a18b17`. The 233 class/resource entries and 76 dependency entries matched byte for byte. The inventory includes Connector/J 26.10.0, Flyway 11.7.2 and Spring Boot 3.5.16.
- The Compose state snapshot matched across app restart and database outage for the active hold and interruption, original assignment timestamps, recovery rows, inventory and sampled outcomes. With MySQL confirmed stopped, container readiness returned 503 and liveness returned 200. The browser mutation returned 503 and replayed the original incident once connectivity returned. Both probes returned 200 after recovery. The real logical backup/restore was repeated in the final suite against a separate V13 schema. Fourteen table digests matched, and the restored application validated Flyway history, retained the hold and original assignment deadline, and replayed the original booking, hold, and observation without extra effects.
- **S04_ENGINEERING_ACCEPTED_READY_FOR_PUBLICATION_AUTHORIZATION.** The baseline HEAD and tree were exact, the Git index was empty and the four existing evidence files retained their byte prefixes. The unrelated workflow skill retained SHA-256 `82ed7c2e93d79fd95a01188c78539b6987f4c2a2dfc49c3b8991bebbe8925bf8` and was excluded from the explicit candidate path list. Prompt 27 took approximately 44 minutes elapsed including the editor interruption. Human productive effort was unmeasured. Publication remains owner-managed.

## Official Prompt 28 · S05 deterministic replay engine

The owner published S04 feature commit `47ddf1cc97b3f0d013d4537cd59cb7903b83d9ed` and synchronized merge `788816ce22df5fb54eee3be7ea35826318d5ae37` with tree `3e86c81e4edcc0fcc7db6c2bd2d6515c248726a5`. Local ancestry, tree and first-parent diff matched the owner's 40 paths, 3,509 insertions and 110 deletions. Exact published candidate byte identity and detailed remote CI execution remain unconfirmed. Outstanding S01–S04 CI limitations, the Flyway MySQL 8.4 support warning and final S06 release checks carry forward.

- S05-01 foundation covers applicable FR-012, NFR-003 and BR-003/004/009 under P-08, C-01/C-02, ED-01/05/11/14, AC-08/17/22 and T-21. The Java engine uses an isolated virtual clock, immutable versioned inputs, a deterministic event queue, and transient per-run projections. No application start or data service is required for replay. The canonical event and visit/counter snapshots supply source facts for later metrics. [Backlog](../../docs/planning/IMPLEMENTATION_BACKLOG.md) · [Replay contract](../../docs/planning/REPLAY_CONTRACT.md)
- All policies reuse compatible service-head ordering, stable eligibility age and coordinated counter ordering. Strict priority observes qualifying bypasses without enforcing the two-bypass bound. Arrival-aware fairness and the per-service recovery thresholds and shared gate use the live evaluator and recovery transition. Re-entry, closing grace, outage release and held interruption use explicit fixture events and preserve applicable age and attempt identities. At the fixed horizon, unresolved demand and occupancy remain explicit. [Decisions](DECISION_LOG.md#official-prompt-28--shared-replay-decisions-and-observation-boundaries)
- The fixture reader validates version, identities, topology, chronological prerequisites, response rules, intervals, dates and stable ordinals. Exact cutoff and policy-dependent requests are rejected deterministically during execution. Fixtures carry preconfirmed entitlements and verified observations, while live credential, quota, transactional command and persistence machinery stays in the live application. One versioned JSON fixture and hand-verifiable programmatic fixtures exercise the engine. Complete comparative workloads, interval utilization calculations, metrics and reports remain subsequent S05 work.
- Focused Java 21 verification passed 13 replay and 12 shared policy tests in 7.328 seconds without a Spring context or database. The final clean verification reports show 31 unit and 97 real MySQL 8.4.13 integration tests, with zero failures, errors or skips. Ryuk 0.12.0, Flyway V1–V13 and JaCoCo report generation were observed. Recorded suite durations were 3.995 and 113.965 seconds respectively. The final Maven run took approximately 2 minutes 29 seconds by timestamps. The exact Maven duration log was unavailable after the session interruption.
- JaCoCo measured overall 3,423/3,733 lines (91.70%) and 1,663/2,254 branches (73.78%). Core policy and queue measured 1,445/1,493 lines (96.78%) and 817/1,004 branches (81.37%). Replay measured 478/525 lines (91.05%) and 326/478 branches (68.20%).
- **S05_28_IMPLEMENTED_AND_VERIFIED.** Approximately 14 minutes elapsed from preflight through test report generation before the session interruption. Human productive effort was unmeasured. The index remains empty and all four historical evidence prefixes were preserved. The previously documented independent workflow skill reappeared on resumption with its existing identity and was left untouched. Product changes remain local. Prompt 29 owns further fixtures and metrics. No policy superiority is claimed.

## Official Prompt 29 · Synthetic scenarios and policy comparison

S05-01 implements the approved S01–S08 workload matrix and contributes FR-012, NFR-003, BR-003/004/009, AC-08/17/22 and T-21 under P-08, C-01/C-02 and ED-05/11/14. The reference S01 workload has 60 five-minute registration and 40 ten-minute collection offers, C1 serving both and C2 registration, 09:00–17:00 staffing and 17:30 observation cutoff in Asia/Kolkata. Targeted workloads use the approved numbering and smaller synthetic cohorts. [Fixture assumptions and exact standalone commands](../../docs/design/REPLAY_SUITE.md)

The table lists event counts in FIFO / Strict Priority / Arrival-Aware Fair order. Visit counts were identical across policies for these inputs. Endogenous timing and selected reasons differ. The complete TSV has the version, fixture digest, policy, horizon, counts, four representative decisions and full output SHA-256 for every run.

| Fixture | Events FIFO / Strict / Fair | Offered | Arrived | Completed | Unfinished | Never started |
| --- | --- | ---: | ---: | ---: | ---: | ---: |
| S01 | 506 / 508 / 508 | 100 | 100 | 100 | 0 | 0 |
| S02 | 18 / 18 / 18 | 4 | 2 | 2 | 0 | 2 |
| S03 | 41 / 46 / 43 | 7 | 7 | 7 | 0 | 0 |
| S04 | 47 / 55 / 55 | 7 | 7 | 7 | 0 | 0 |
| S05 | 51 / 60 / 60 | 9 | 9 | 8 | 0 | 1 |
| S06 | 50 / 55 / 55 | 5 | 5 | 5 | 0 | 0 |
| S07 | 25 / 25 / 25 | 5 | 4 | 3 | 0 | 2 |
| S08 | 35 / 39 / 39 | 8 | 8 | 3 | 3 | 4 |

Two standalone Java processes ran the 24 combinations in opposite order. All 24 canonical JSON files and the matrix matched byte for byte. The sorted matrix SHA-256 is `d30a2455682d970ddfc90afab144446c458b7a55976fa7bb02a6796d03453e85`. Per-run hashes, canonical artifacts, and the deterministic comparison log are in `/tmp/queuenexus-prompt29`. No generated event dumps enter Git.

Independent assertions reconstructed physical arrival and readiness, compatible staffing, counter and visit exclusivity, valid started attempts, half-open deadlines and horizon, and applicable older-ordinary bypasses. The targeted checks cover no-show expiry and nominal quota release, original sequence preference, two-bypass protection versus strict priority, selective recovery, release and interruption, and preserved late recovery credit during disruption. This verifies bounded qualifying bypasses within these fixtures. It does not establish a maximum waiting time or real-world performance.

Java 21 focused replay and policy tests passed 28 tests in 8.731 seconds. Fresh `mvn -o clean verify` passed 34 unit and 97 real MySQL 8.4.13 integration tests with Ryuk 0.12.0 in 2 minutes 24 seconds. Zero failures, errors or skips. V1–V13 and populated migration regressions, Hibernate validation, and JavaScript syntax checks passed. The Flyway support warning and S01–S04 CI limitations carry forward.

| Coverage | Lines | Branches |
| --- | ---: | ---: |
| Overall | 3,469/3,784 (91.68%) | 1,691/2,288 (73.91%) |
| Core policy and queue | 1,445/1,493 (96.78%) | 817/1,004 (81.37%) |
| Replay | 525/576 (91.15%) | 355/512 (69.34%) |

Reviewed uncovered paths include rejected replay transitions, stale response/completion tasks, and the event-phase guard. The fixtures exercise exact cutoffs, ordinary and preferential recovery, held occupancy and the half-open horizon. The approved 80% core line target passed. No additional branch threshold applies. Maven logs and the matrix were copied to an outside-repository evidence directory as well as `/tmp/queuenexus-prompt29`.

**S05_29_IMPLEMENTED_AND_VERIFIED.** Approximately 11 minutes elapsed after the owner clarification, including image retrieval and verification. Human productive effort was unmeasured. The branch and HEAD were preserved with an empty index. The skills directory was left outside the work. Prompt 30 owns the final metrics, comparative reports, utilization accounting and reproducibility manifest. Mandatory S06 release verification remains open.

## Official Prompt 30 · S05 metrics and reproducible reports

The metrics and report layer advances S05-02, FR-012, NFR-003, AC-08/17/22 and T-21 under P-08, C-02, ED-11 and ED-14. It reconstructs observed wait, active assignments, ordinary eligibility episodes, recovery and counter intervals from canonical events. The offered-cohort outcome ledger excludes rejected and expired admissions from active unfinished work. It carries separate overlapping counts for never-started and unserved visits. [Definitions, denominators and standalone commands](../../docs/design/REPLAY_REPORTS.md)

The eight fixtures and live scheduling behavior are unchanged. S05 reconciles eight completions and one rejected admission. S07 reconciles three completions, one rejected admission and one no-show. S08 reconciles three completions, one in service and two waiting at the horizon, and two rejected admissions. Recovery uses original visit and attempt identities and distinguishes admission, selection, actual start and completion. Nominal reservation consumption and release come from the replay facts.

| Fixture | Completed/offered, all policies | Ordinary P90 in minutes, FIFO / Strict / Fair | Effective utilization, all policies |
| --- | ---: | ---: | ---: |
| S01 | 100/100 | 0 / 0 / 0 | 72.916667% |
| S02 | 2/4 | 9 / 9 / 9 | 2.083333% |
| S03 | 7/7 | 9 / 59 / 29 | 7.291667% |
| S04 | 7/7 | 64 / 64 / 64 | 7.291667% |
| S05 | 8/9 | 60 / 60 / 60 | 7.812500% |
| S06 | 5/5 | 41 / 31 / 31 | 5.219207% |
| S07 | 3/5 | 0 / 0 / 0 | 3.125000% |
| S08 | 3/8 | 30 / 30 / 30 | 3.131313% |

In S03 the fixed ordinary P90 was 30 minutes shorter for Fair than Strict and 20 minutes longer than FIFO, with two observed qualifying bypasses at most for Fair versus five for Strict. In S06 the ordinary P90 was ten minutes shorter for Fair than FIFO and equal to Strict. In S08 the ordinary P90 matched, but three ordinary arrivals never started under Fair and Strict versus two under FIFO. The served-only samples differ there. Completion and weighted effective utilization were equal across policies within each fixture. No ARRIVAL_AWARE_FAIR bound violation was observed. These are synthetic comparisons without clinical, production load or statistical claims. The bounded rule establishes no maximum wait.

ED-11 hand calculations verified 14 active, six interrupted, two called, and eight idle seconds in one 30-second counter horizon, including service during a planned pause. A second entirely unavailable counter had N/A effective utilization. The combined effective utilization was 46.666667%, horizon utilization 23.333333%, and unavailability 50%. S06 conserved 1,020 counter-minutes per policy. Fair partitioned that as 50 active, eight interrupted, one called, 899 available idle and 62 unavailable.

Independent tests check nearest-rank P90, mean, median, empty samples, separate eligibility episodes, multiple attempts, exact horizon treatment, weighted utilization, reconciliation, observed bypass totals, recovery and zero-baseline comparisons. In S04 a preferential recovery dispatch missed again. It counts as a selection and a missed attempt, with no recovery service start or completion. In S05 both late recovery visits started and completed, with one preferential and one spare selection under Fair.

Separate Java processes generated all 24 metrics reports in reversed order, also varying the locale. The 29 deterministic artifacts matched byte for byte. Each fixture and canonical event/terminal-state digest matched its Prompt 29 SHA-256. The manifest records per-run metrics hashes, with baseline identity, dirty status, package hash and Java runtime in separate execution metadata. Artifacts are in `/tmp/queuenexus-prompt30/final-forward`, with a checked copy in the outside-repository IDE evidence directory. The manifest SHA-256 is `3570f4fe1244041d483b9886d22496821939f494d265a286bca0712b7cd8783d`, comparison CSV SHA-256 is `3de41041aa3083c609e0ae433b7e8e0e53dd5d599aade86160579d3083e5fcd5`, and report SHA-256 is `3461e1917540eea0ffccada4cb099c0058167035eb0898e837afdacb8f71e7de`. [Standalone commands](../../docs/design/REPLAY_REPORTS.md)

Final Java 21 focused verification passed 34 tests in 8.466 seconds. The fresh clean Maven run passed 40 unit tests and 97 real MySQL 8.4.13 integration tests with Ryuk 0.12.0 in 2 minutes 31 seconds, with zero failures, errors or skips. V1–V13 clean and populated migration regressions, Hibernate validation, and JavaScript syntax passed. The exact Maven log is saved outside Git in the run and IDE evidence directories.

| Coverage | Line | Branch |
| --- | ---: | ---: |
| Overall | 3,863/4,185 (92.31%) | 2,010/2,677 (75.08%) |
| Core policy and queue | 1,445/1,493 (96.78%) | 817/1,004 (81.37%) |
| Replay | 918/977 (93.96%) | 673/901 (74.69%) |
| Metrics calculator | 275/281 (97.86%) | 265/313 (84.66%) |
| Report generator | 109/119 (91.60%) | 49/76 (64.47%) |

**S05_30_IMPLEMENTED_AND_VERIFIED.** Approximately 14 minutes elapsed. Human productive effort was unmeasured. The index remains empty and historical evidence prefixes were preserved. S01–S04 CI limitations and the MySQL 8.4 Flyway support warning remain. S05 integrated acceptance and publication fingerprinting are Prompt 31 work. Real-world efficacy, production scale and all mandatory final S06 release gates remain outside these synthetic results.

## Official Prompt 31 · S05 final engineering acceptance

| Scope | Reviewed implementation and evidence |
| --- | --- |
| S05-01 · FR-012, NFR-003, BR-003/004/009 · AC-08/17/22 | `ReplayEngine` runs a standalone virtual clock, versioned fixtures and fixed half-open observation. Verified shared live/replay evaluation, least-flexible compatible counter ordering with a fresh projection after assignment, sequence and window heads, stable event phases, completion before disruption, exclusive cutoffs, closing grace, original visit identity and recovery threshold/gate/freeze behavior. Strict Priority uses replay-only ranking without bounded protection. `ReplayEngineTest` and `ReplaySuiteTest` verify deterministic lifecycle, compatibility and independent event invariants. |
| S05-02 · FR-012, NFR-003 · AC-08/22 | `ReplayMetrics` reconstructs fixed cohorts, physical and eligible waits, call identities, offered-cohort dispositions, recovery and conservation of half-open counter intervals. `ReplayReports` emits versioned JSON, CSV, Markdown and a reproducibility manifest. `ReplayMetricsTest` checks hand-calculated waits, samples, disruption occupancy, weighted ratios, outcomes and recovery. |
| T-21 · P-08, C-01/C-02, ED-05/11/14 | All 24 runs reproduced across separate processes, reversed execution order and differing locales. Canonical outputs include terminal state. Independently recovered the target P90 values and sample sizes from canonical arrival and start events, and compared fair bypass effects with the independent observer. |

Two confirmed defects were confined to measurement. The fairness observer previously capped its own qualifying bypass count, masking the magnitude of a hypothetical violation. It also used window activation time for a sequence claim, which earns preference at check-in. The corrections and targeted regressions leave all eight fixture inputs and scheduling behavior intact. The corrected metrics for the approved workload reproduce the Prompt 30 manifest byte for byte. The approved P-08 fixed booking-origin, service and preassigned priority breakdowns are present. Non-priority walk-ins supply the fixed ordinary wait series, while actual selection reasons and ordinary eligibility episode counts remain separate. No outstanding P0 gap was identified in this review of the approved S05 scope.

The [synthetic results](../../docs/design/REPLAY_RESULTS.md) retain S03’s disadvantage relative to FIFO, S06’s tie with Strict Priority and S08’s unequal served samples. Total completions, throughput and effective utilization were equal across policies within each scenario. The 24 canonical replay files and matrix matched Prompt 29. The 29 deterministic report files matched Prompt 30. The dirty-candidate JAR SHA-256 was `5625fc9efa45ae5b776e260aede601c38ec4da6088f712165c4e0a614fd0d4c7`. Execution metadata records Java 21.0.13.1 and baseline `788816ce22df5fb54eee3be7ea35826318d5ae37` separately from that package identity. Reports, the verification log and publication patch are outside Git under `/tmp/queuenexus-prompt31`.

Focused Java 21 Maven verification passed 36 tests. Fresh `TZ=UTC mvn -o -B -ntp clean verify` passed 42 unit tests and 97 integration tests with zero failures, errors or skips in 2 minutes 34 seconds. The successful run used isolated rootless Testcontainers with MySQL 8.4.13 and Ryuk 0.12.0 after the unavailable Docker Desktop socket blocked the first attempt. Clean and populated Flyway migrations through V13, Hibernate validation and JavaScript syntax checks passed. Flyway’s MySQL 8.4 support warning, prior remote CI evidence limitations and final S06 release gates carry forward.

| Coverage | Line | Branch |
| --- | ---: | ---: |
| Overall | 3,867/4,188 (92.34%) | 2,013/2,675 (75.25%) |
| Core policy and queue | 1,445/1,493 (96.78%) | 817/1,004 (81.37%) |
| Replay | 922/980 (94.08%) | 676/899 (75.19%) |
| Metrics calculator | 279/284 (98.24%) | 268/311 (86.17%) |

**S05 engineering acceptance passed.** The publication patch is based on tree `3e86c81e4edcc0fcc7db6c2bd2d6515c248726a5` and excludes the unrelated workflow skill. Git publication remains with the owner.

## Official Prompt 31A · S05 acceptance closeout

The owner supplied the missing final requirements after Prompt 31 ended mid-instruction. This closeout corroborated the [approved S05 backlog](../../docs/planning/IMPLEMENTATION_BACKLOG.md), [P-08 replay contract](../../docs/planning/REPLAY_CONTRACT.md), [acceptance criteria](../../docs/ACCEPTANCE_CRITERIA.md) and [T-21 test strategy](../../docs/design/TEST_STRATEGY.md). S05-01 covers FR-012, NFR-003 and BR-003/004/009 through shared pure dispatch and recovery logic, deterministic event phases, eight unchanged fixtures and AC-08/17/22. FIFO and Fair use the live evaluator. Strict Priority observes preferred selection without bounded protection. S05-02 covers FR-012 and NFR-003 through event-derived timing, fixed and actual cohorts, incomplete outcomes, ED-11 duration conservation, canonical reporting and versioned manifest under AC-08/22 and T-21. Existing live adapters and integration regressions cover persistence, coordination and authorization. No unresolved critical or high S05 findings remain. Prompt 31 resolved the capped independent bypass observation and sequence preference at check-in with two targeted regressions.

| Synthetic scenario | FIFO ordinary P90 (n) | Strict Priority ordinary P90 (n) | Fair ordinary P90 (n) |
| --- | ---: | ---: | ---: |
| S03 Sustained priority | 9 min (2) | 59 min (2) | 29 min (2) |
| S06 Counter disruption | 41 min (4) | 31 min (4) | 31 min (4) |
| S08 Session closing | 30 min (4) | 30 min (3) | 30 min (3) |

S03 Fair was 30 minutes lower than Strict Priority (50.85%) and 20 minutes higher than FIFO. Qualifying bypass maxima were 0, 5 and 2 respectively, a 60% reduction for Fair relative to Strict Priority. No Fair protection violations were observed. In S08, two FIFO and three Strict Priority and Fair ordinary arrivals never started. Completions, throughput and weighted effective utilization tied within each fixture. The fixed ordinary cohort is non-priority walk-ins. The independent review reconstructed waits from physical arrivals and first starts and compared the observer with actual bypass effects. Synthetic evidence leaves clinical, statistical and production claims untested. [Results and reproducibility](../../docs/design/REPLAY_RESULTS.md)

Prompt 31 ran `TZ=UTC mvn -o -B -ntp clean verify` on Java 21 in 2 minutes 34 seconds. Surefire XML confirms 42 unit tests and Failsafe XML confirms 97 real MySQL 8.4.13 integration tests, with zero failures, errors or skips. Flyway validated and applied clean V1–V13 and exercised populated upgrades. Hibernate initialized successfully with schema validation enabled. The successful run used rootless Docker 28.0.4 with the vfs driver, slirp4netns and cached MySQL images. Testcontainers used `DOCKER_HOST=unix:///tmp/queuenexus-prompt31/docker.sock` and `TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE=/tmp/queuenexus-prompt31/docker.sock`. Ryuk 0.12.0 started successfully. Docker Desktop was unavailable on the initial attempt. The closeout repeated only the applicable `node --check src/main/resources/static/assets/journey.js` syntax check and offline evidence checks. The existing integration run supplies current live runtime checks. Earlier S01–S04 browser and operational evidence remains historical.

JaCoCo confirmed line/branch coverage of 92.34%/75.25% overall, 96.78%/81.37% for core policy and queue, 94.08%/75.19% for replay and 98.24%/86.17% for the metrics calculator. Core line coverage exceeds the approved 80% target by 16.78 percentage points. The packaged JAR identified in Prompt 31 ran the standalone suite and report entry points in separate Java processes with reversed order and en-US/tr-TR locales. Closeout compared the existing outputs directly against each other and against Prompt 29 and 30. All 24 canonical outputs and 29 deterministic artifacts matched.

The final candidate in `/tmp/queuenexus-prompt31-final` uses the expected baseline and an explicit path list. Independent fingerprint regeneration, patch application to a clean baseline archive, byte and file-mode comparison, whitespace validation and historical evidence prefix verification are part of closeout. The worktree is intentionally modified and the index remains empty. The unrelated workflow skill retains its original SHA-256 and is excluded.

| Remaining productive hours | Low | Likely | High |
| --- | ---: | ---: | ---: |
| S06 secure release and closeout | 14 | 19 | 29 |
| Contingent S00 follow-up | 0 | 0 | 2 |
| Total | 14 | 19 | 31 |

Approved allocations are retained. S01–S04 CI evidence limitations, the Flyway MySQL 8.4 support warning and mandatory S06 release gates carry forward. Prompt 31's first test log to preliminary patch interval was approximately 5 minutes 27 seconds. Human productive effort was unmeasured in both prompts.

Prompt 31A took 115 seconds from the first closeout timestamp to evidence freeze, before publication fingerprint validation.

**S05_ENGINEERING_ACCEPTED_READY_FOR_PUBLICATION_AUTHORIZATION**

## Official Prompt 32 · S06 release readiness and security hardening

Preflight matched branch `feature/s06-release-deployment`, HEAD `21c103d6f4a7b4e5602f3729c4d1c61b1e4177f6` and tree `e1b7a3797a18188691fd3b66c658538793a86eae`. Local ancestry contains owner-published S05 feature commit `46b2c8723d79f31c705c1e51f0af304f94dc6e06`. The merge first-parent diff matches 29 paths, 3,377 insertions and 13 deletions. Exact staged bytes and detailed remote CI remain unconfirmed. The product worktree and index were clean at entry. The unrelated workflow skill was absent.

The [release inventory](../../docs/design/RELEASE_READINESS.md) traces S06-01/02/03, NFR-004/005/007/008 and BR-007 to AC-21/26/27 and T-19/20/22. Existing tests cover session and current authority, protected replay, private delivery, idempotency, audit rollback, active-assignment uniqueness, restart deadlines, reconciliation, correction, retention and finalization. Prompt 32 adds production delivery key validation and disabled-by-default forwarded-header handling. Production still uses external database settings and disabled automatic demo provisioning. No business rules, migrations, fixtures or release allocations changed.

Dependency review combined Maven tree, effective POM, JAR inventory, upstream advisories and a public OSV batch over 126 Maven coordinates. Tomcat moved from 10.1.55 to 10.1.63 and Jackson from 2.21.4 to 2.21.9 within their existing lines. Six OSV matches remain across four coordinates. Review identified feature-specific Spring and Log4j API paths absent from the application and Commons Compress in test scope. This is a scoped disposition. The JAR contained 76 libraries, one Connector/J 26.10.0 and Bootstrap WebJar 5.3.8. The cached MySQL image was `sha256:1e675fcd2f5817c01d4f8ec4546d34b4508fe7462e333a93ee9a79ef252e9280`. RPM and SQL update identity confirmed 8.4.13.1 for that image. Temurin JDK and JRE Jammy tag manifests were inventoried remotely, while final release image build, provenance and OS vulnerability scans remain pending. Flyway 11.7.2 continued to warn about untested MySQL 8.4. No warning was suppressed.

| Verification | Observed result |
| --- | --- |
| Final focused `mvn -o -B -ntp -Dtest='Production*Test,StaffSessionFilterTest,DispatchPolicyTest,Replay*Test,CommandTransactionTest' test` | 41 passed in 7.386 seconds, zero failures, errors or skips. |
| Intermediate `TZ=UTC mvn -o -B -ntp clean verify` with Tomcat 10.1.63 and pre-update Jackson | 44 unit and 97 real MySQL integration tests passed in 2 minutes 43 seconds, zero failures, errors or skips. Clean V1–V13, populated upgrades, Hibernate validation and real restore regression passed. |
| Final `TZ=UTC mvn -o -B -ntp clean verify` with updated Jackson | 44 unit tests passed with zero failures, errors or skips. Editor interruptions stopped the isolated Docker and Maven processes before a full integration exit. No final-candidate integration total or JaCoCo threshold confirmation is available. The earlier 96.78% S05 core line coverage remains historical. |
| Browser and JavaScript | Chrome rendered the preliminary production-profile loopback HTTPS sign-in page. The final package's authenticated and anonymous browser checks were interrupted before completion. `node --check src/main/resources/static/assets/journey.js` passed. |
| Packaged replay | The final package reproduced 24 canonical runs and 29 deterministic report artifacts byte for byte in reversed order and different locales. Matrix SHA-256 `d30a2455682d970ddfc90afab144446c458b7a55976fa7bb02a6796d03453e85`. Report manifest SHA-256 `3570f4fe1244041d483b9886d22496821939f494d265a286bca0712b7cd8783d`. |

Docker Desktop was unavailable. The successful intermediate run used Docker 28.0.4 rootless with vfs and slirp4netns, Testcontainers 1.21.4, and Ryuk 0.12.0 enabled. `DOCKER_HOST=unix:///tmp/queuenexus-prompt32/docker.sock` and `TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE=/tmp/queuenexus-prompt32/docker.sock` selected the task daemon. The final reruns reached real Testcontainers startup, and the earlier final attempt observed Ryuk running. The full final run and local browser check still need an uninterrupted execution. Logs, scan responses, runtime inventory and package are under `/tmp/queuenexus-prompt32`.

**S06_32_IMPLEMENTED_AND_VERIFIED.** Prompt 32A later completed the final-candidate Maven and local HTTPS browser checks. Prompt 33 retains deployment shape, HTTPS and current container scans. Prompt 34 retains exact candidate CI, restore, rollback and integrated gates. Prompt 35 retains demo, verified tag and official submission evidence. S01–S04 CI limitations, the Flyway support warning and final S06 release gates carry forward. No public deployment or Git publication occurred.

Measured wall time through evidence closeout was approximately 22 minutes 11 seconds, including editor interruptions. Human productive effort was unmeasured.

## Prompt 32A · Recovered final-candidate verification

The recovery continued on `feature/s06-release-deployment` at `21c103d6f4a7b4e5602f3729c4d1c61b1e4177f6`. The host system Docker service was active and its root-owned socket had a listener, but the CLI could not connect through that endpoint. Docker Desktop answered the version and container inventory checks. Both verification phases used that existing daemon and cached images. The previous rootless endpoints were left alone.

`TZ=UTC mvn -o -B -ntp clean verify` succeeded in 2 minutes 14 seconds on Java 21.0.13.1. Surefire and Failsafe XML confirmed 44 unit tests and 97 real-MySQL integration tests with zero failures, errors or skips. The suite covered fresh V1–V13 migrations, populated upgrades, Hibernate validation and restore. Flyway 11.7.2 continued to emit its MySQL 8.4 support warning. JaCoCo reported 92.37% line and 75.35% branch coverage overall, and 96.78% line and 81.37% branch coverage for policy and queue. Core scheduling lines exceeded the 80% target.

The rebuilt JAR matched the preserved Prompt 32 replay package byte for byte at SHA-256 `a594b96c416420ec34f8a0fdbc6e3e98e99455a0401e4b93355cdc2b03ca73e1`. That identity carries forward the prior deterministic replay evidence. `node --check src/main/resources/static/assets/journey.js` also passed.

After Maven exited and its containers were removed, headless Chrome exercised the rebuilt JAR under `prod` over loopback HTTPS with synthetic data and disposable MySQL 8.4.13.1. The first attempt evaluated JavaScript before the sign-in document was ready. After the harness waited for the HTTPS document and sign-in form, all 11 checks passed. They covered the secure context, CSP, frame denial, HSTS, sign-in, staff authorization, CSRF, anonymous context cache control, browser storage, endpoint exposure and logout.

The lowest sampled available memory was 9.03 GiB. The post-run Docker inventory matched the six original container IDs after each phase. No temporary daemon was started. Original Prompt 32 evidence remains in `/tmp/queuenexus-prompt32`. Maven and browser logs, cleanup inventories and memory samples for this run are in `/tmp/queuenexus-prompt32a.q32UUj`.

**Prompt 32 local verification complete.** Deployment verification, release image scanning, and exact-candidate remote CI remain open under the later S06 prompts.

## Official Prompt 33 · Production packaging and deployment preparation

Entry matched `feature/s06-release-deployment`, HEAD `21c103d6f4a7b4e5602f3729c4d1c61b1e4177f6`, tree `e1b7a3797a18188691fd3b66c658538793a86eae`, and an empty index. The inherited Prompt 32/32A worktree comprised nine modified tracked files (78 insertions, four deletions) and two untracked paths: `docs/design/RELEASE_READINESS.md` and `src/test/java/io/queuenexus/identity/customer/ProductionDeliveryTest.java`. Prompt 33 preserved them. Its new product paths are `Dockerfile`, `compose.production.yaml`, `deploy/nginx/nginx.conf`, `deploy/nginx/queuenexus.conf`, `deploy/nginx/snippets/queuenexus-proxy.conf`, and `docs/design/DEPLOYMENT_RUNBOOK.md`; it also added production config-tree import and graceful shutdown settings and updated the four evidence records and release readiness inventory. No commit, tag, push or public deployment occurred.

The Dockerfile pins Temurin 21 JDK/JRE base manifest digests, uses Maven Wrapper strict checksum mode in a multi-stage build, copies only the application JAR into the runtime, runs UID/GID 10001, adds a readiness healthcheck, a container-relative JVM heap limit and SIGTERM. Compose runs one production-profile app with a read-only root filesystem, MySQL 8.4.13 on persistent storage and an internal database network, and Nginx as the sole HTTPS listener. App/MySQL publish no host ports. External file-backed secrets supply database credentials, credential-delivery keys and TLS material. Nginx strips or replaces inbound forwarding metadata, omits request targets and referrers from access logs, restricts Actuator, and rewrites upstream redirects to HTTPS while the app continues to ignore forwarded headers. The local listener was `127.0.0.1:18473` with a disposable self-signed certificate.

Exact commands included `docker --context desktop-linux buildx build --platform linux/amd64 --progress=plain --load --tag queuenexus:prompt33-candidate .`, `TZ=UTC mvn -o -B -ntp clean verify` through `/tmp/queuenexus-prompt33/maven-monitored.sh`, `docker --context desktop-linux compose --env-file /tmp/queuenexus-prompt33/compose.env -p queuenexus-prompt33 -f compose.production.yaml config --quiet`, `up -d mysql`, a one-time `run --rm --no-deps` local-profile synthetic fixture bootstrap, `up -d app ingress`, `bash /tmp/queuenexus-prompt33/browser-run.sh`, `restart app`, and `down -v`. The exact Docker Scout attempt was `docker --context desktop-linux scout cves --format sarif --output /tmp/queuenexus-prompt33/scout-app.sarif.json local://queuenexus:prompt33-candidate`. Scout 1.28.0 returned exit 1 before analysis because it required Docker sign-in; no vulnerability database timestamp or image findings were produced. Trivy, Grype and Syft were unavailable.

The final local image is `sha256:b80177cafe89a2b500090fa650e832323bfa5da9ff3e086f19ed56add96ed2ea`, linux/amd64, 354,695,688 bytes, with no registry RepoDigest. The image-extracted JAR and clean Maven JAR match at SHA-256 `90162963f1ae64527a7dba35960a4a81f8af896c3c7ceadc4f7f29f5c3224365`. Relative to accepted Prompt 32A JAR `a594b96c416420ec34f8a0fdbc6e3e98e99455a0401e4b93355cdc2b03ca73e1`, only `BOOT-INF/classes/application-prod.properties` changed. The packaged runtime has one Connector/J 26.10.0, Tomcat 10.1.63, Jackson core/databind/modules 2.21.9 and Jackson annotations 2.21 (the BOM's artifact-specific version); Commons Compress is absent. The JRE base image ID is `sha256:711491d1cb4699b857691adbc8b8714ccbb2f12682b56b115dde866466132bb9`, MySQL is `sha256:33f341bb4280a492e81e481adfb539cfaf0f47e3874bdf8f28f3fcb8fc13fd9a`, and Nginx is `sha256:4e1344beeb5325f610d40944e24a9cdfda2854969343779710cd8bfab9b5b09b`; all are linux/amd64. Dockerfile/Compose record their immutable base manifest digests separately. Java inside the app was Temurin 21.0.13.1.

Clean verification passed 44 unit and 97 real-MySQL integration tests, zero failures, errors or skips, in 2m15s. Fresh/populated V1–V13 Flyway migrations, Hibernate validation and restore regressions passed; Flyway's MySQL 8.4 warning remains. JaCoCo was 92.39% line and 75.38% branch overall, and 96.78% line and 81.37% branch in policy plus queue, above the 80% core line gate. The image JAR reproduced all 24 canonical replay outputs in forward/reverse order; matrix SHA-256 was `d30a2455682d970ddfc90afab144446c458b7a55976fa7bb02a6796d03453e85`.

The Compose app applied all 13 migrations and Hibernate validation against the disposable MySQL image. All three services reached healthy status. Headless Chrome passed 17 production-profile checks covering HTTPS, CSP/HSTS, role-limited staff login, CSRF, anonymous booking, opaque private credential delivery, no-store responses, Secure/HttpOnly/SameSite cookies, restricted management and logout. An oversized request returned 413. A spoofed Forwarded/X-Forwarded request did not alter the HTTPS redirect or authority. App and MySQL host ports were unreachable. Restarting only the app preserved three synthetic reservation rows and three credential-delivery rows in MySQL; no ticket had yet been generated. These local checks establish neither production availability nor public deployment.

The preserved Prompt 32 OSV inventory reported six Maven matches: four Moderate (two Commons Compress test-scope, one Log4j API, one Spring Web) and two Critical Spring WebMVC 6.2.19 advisories (GHSA-j9f9-w8pj-32f8 and GHSA-pc63-qcmh-9cmg). The critical affected SSE-fragment and XsltView routes are absent from this application, but the packaged version is still flagged. With no exact-image scan and no approved major Spring Boot/Framework migration, both remain release blockers. An upstream 6.2 fix requires enterprise support; the listed OSS fixed line is Spring Framework 7. Owner selection of a supported remediation path is required before Prompt 34. The exact app/MySQL/Nginx OS-image findings and fix availability are unknown.

Failed attempts remain in `/tmp/queuenexus-prompt33`: sandbox access to the Desktop socket required escalation; Docker Desktop could not bind-mount `/tmp` secret files, so restricted task-owned workspace copies were used and later deleted; the first MySQL `_FILE` healthcheck and Nginx writable-temp configuration were corrected; the first browser runs revealed an HTTP/port redirect and a stale CSRF assertion, both corrected. The CUA browser host was unavailable, so the local headless Chrome/CDP harness ran. Maven, build and browser phases were sequential. The lowest recorded available memory was above 5.8 GiB, versus the 3 GiB stop threshold; swap use remained about 179 MiB. No temporary daemon was started. Compose `down -v` removed only Prompt 33 containers, networks and synthetic volume; the original six container IDs matched the final inventory, and images were preserved. Synthetic key/certificate files and the browser profile were deleted. Raw logs, checksums, image/dependency inventories, replay outputs, memory and cleanup evidence remain in `/tmp/queuenexus-prompt33` (mode 0700).

**S06_33_IMPLEMENTED_VERIFICATION_BLOCKED.** Exact-image vulnerability scans, resolution of the two critical Spring advisory matches, target backup/restore and rollback, exact remote CI, and owner hosting/hostname/certificate/secrets/first-admin/operations decisions remain open. Prompt 34 and public deployment were not started. Human productive effort was unmeasured. Wall time from 2026-12-11 17:14:45 to closeout is recorded below.

Measured closeout: 2026-12-11T18:31:36+05:30; elapsed 4611 seconds (76 minutes 51 seconds).

## Official Prompt 33A · Release security assessment and remediation planning

Baseline matched `feature/s06-release-deployment`, HEAD `21c103d6f4a7b4e5602f3729c4d1c61b1e4177f6`, tree `e1b7a3797a18188691fd3b66c658538793a86eae`, and an empty index. Prompt 32/32A/33 worktree changes were preserved. The Prompt 33 app image remained `sha256:b80177cafe89a2b500090fa650e832323bfa5da9ff3e086f19ed56add96ed2ea` (linux/amd64, no registry RepoDigest); the image-extracted and host JARs remained byte-identical at SHA-256 `90162963f1ae64527a7dba35960a4a81f8af896c3c7ceadc4f7f29f5c3224365`. The exact Compose MySQL image was `sha256:33f341bb4280a492e81e481adfb539cfaf0f47e3874bdf8f28f3fcb8fc13fd9a`, `mysql@sha256:dda33f32f0a2dce4cdbf3ffc3ea4db2a99d8f3fa4f22ad41986995f5b9fa46e5`; ingress was `sha256:4e1344beeb5325f610d40944e24a9cdfda2854969343779710cd8bfab9b5b09b`, `nginx@sha256:f0727776f9401cbf050049551a438f4a5343b007220b14c9432af54a0bb9a849`. Both are linux/amd64. No image was substituted.

The host had no Trivy, Grype or Syft executable; prior Docker Scout 1.28.0 required account sign-in. The official Trivy `ghcr.io/aquasecurity/trivy:0.77.0` image was pulled and verified at manifest digest `sha256:6c905f47039ccead7e05e9c452b9a880e02d5a410d7eb6b70fa71fd9f7f54a36`, local image ID `sha256:88680d327125f9f581ab267f8a03047ade36124fa9007baee910cab639405c54`. Vulnerability DB schema 2 was updated `2026-12-11T07:12:25Z`, and Java DB schema 1 at `2026-12-11T01:00:42Z`; both downloaded on the scan day. The exact app, MySQL and Nginx image IDs were exported and scanned sequentially using the existing Docker Desktop daemon. Scanner containers were `--rm`, capped at 2 GiB/2 CPU, non-root, read-only, no-new-privileges and no Docker socket mount. The first 128 MiB and second 512 MiB temporary filesystems filled during DB retrieval; the disk-backed retry completed the Java DB download but hit Trivy's analysis timeout. The successful retry used disk-backed temporary space and `--timeout 20m`. These failed attempts are retained, not counted as clean scans.

| Scan | Critical | High | Medium | Low | Unknown | No fixed version reported |
| --- | ---: | ---: | ---: | ---: | ---: | ---: |
| App OS, Ubuntu 22.04 | 0 | 3 | 148 | 29 | 0 | 56 (34 Medium, 22 Low) |
| App libraries, byte-matched JAR | 2 | 0 | 2 | 0 | 0 | 0 |
| MySQL, Oracle Linux 9.9 plus Python/Go components | 2 | 35 | 61 | 7 | 6 | 0 |
| Nginx, Alpine 3.24.4 | 0 | 3 | 1 | 0 | 0 | 0 |

The two Spring WebMVC 6.2.19 Critical matches are `CVE-2026-47890` and `CVE-2026-47884`. The two MySQL Critical matches are `certifi` 2026.2.25 in MySQL Shell (`CVE-2026-144304`, reported fix 2026.10.18) and Go stdlib v1.24.6 in the `gosu` helper (`CVE-2025-68121`, fixes include 1.24.13). App OS has one glibc High CVE across three installed packages; Nginx has one BusyBox High CVE across three installed packages. All affected package versions, fixes, no-fix entries, severity sources and references are retained in the JSON and TSV. Trivy image mode missed the nested JAR; rootfs mode identified 73 of the 76 extracted packaged libraries and found both Spring plus Log4j API and Spring Web Medium matches. A fresh official OSV `/v1/querybatch` for the three missed Tomcat embed 10.1.63 JARs returned no matches. The two Commons Compress findings in the preserved six-match Maven OSV set are test-scope and absent from the image. Neither scanner silence nor unused functionality was treated as a fix. [Assessment](../../docs/design/RELEASE_SECURITY_ASSESSMENT.md) · [Readiness](../../docs/design/RELEASE_READINESS.md)

Spring's official advisories rate the SSE-view-fragment issue Low and the XsltView issue Medium, whereas GitHub/OSV rates each Critical. Source/configuration inspection found no SSE fragment endpoint or XSLT view plus catch-all implicit view route; current Thymeleaf pages have explicit mappings and view names, and APIs are REST controllers. The installed Spring Framework remains affected. Boot 4.0.10 with Spring Framework 7.0.11 is a supported Java 21 OSS path but requires a coherent Servlet 6.1/Tomcat 11, Security, Jackson, JPA/Hibernate, Flyway, test and packaging migration. No POM/source migration or exploit payload was performed. The owner must choose a supported commercial Spring 6.2 patch, a Boot 4 migration, or an independently verified non-applicability disposition explicitly approved under the unchanged release gate. A patched MySQL image candidate is also required to resolve its two installed Critical matches; app/Nginx High and no-fix findings require review. No major upgrade, license purchase, exception or public deployment occurred.

Private evidence is under `/tmp/queuenexus-prompt33a` (mode 0700). `app.json` SHA-256 `d9a86a19a1bac31bd9c475a09d1cd0006884995a43ce9f67eec694cffdebf013`; `app-libs.json` `a4d05bb803a747bb19e666375066e8e33ad67972784f0134efd71332e902c0c4`; `mysql.json` `1aaef08aad7ef59cbff3e93421272f9d09b40642e9f2357cf37226f74ce8737c`; `nginx.json` `1099f21703829606af0d11857a2966b89054c4e231141fe56ab0efe16bb61200`; fresh Tomcat OSV response `f92d31fff5868cbfbca45e418de325ce33d18753d1abbe65c26b0dbcafd2206a`. `report-sha256.txt` includes all summary and database metadata checksums. Exact commands are preserved in `scan-app.sh`, `scan-base-images.sh`, `tomcat-osv-query.json` and the attempt logs. Key executed commands: `docker --context desktop-linux save -o ... <exact-image-id>`, `docker --context desktop-linux run --rm ... ghcr.io/aquasecurity/trivy@sha256:6c905... image --input /scan/<image>.tar --cache-dir /scan/cache --scanners vuln --format json --output /scan/<image>.json --no-progress --timeout 20m`, the equivalent `rootfs /scan/extracted` for the image JAR libraries, `curl --data-binary @... https://api.osv.dev/v1/querybatch`, `jq` severity/package summaries, and `sha256sum` identity checks. No findings were suppressed.

Memory remained above the 3 GiB stop threshold: roughly 6.1 GiB available during the long Java DB download and 7.1 GiB after cleanup. Swap was about 230 MiB during scanning and 315 MiB at closeout. The six pre-existing container IDs and all pre-existing Docker volumes matched entry inventories; scanner containers exited under `--rm`, no new daemon ran, and temporary image exports, extracted libraries and scanner cache were removed from the worktree. The official Trivy image was retained in Docker's image cache; no global prune occurred. Existing Prompt 33 Maven (44 unit/97 MySQL integration) and 17 browser checks were carried forward without rerun because application source, dependencies and runtime configuration did not change in Prompt 33A. Human productive effort is unmeasured.

**S06_33A_SECURITY_ASSESSMENT_COMPLETE_OWNER_DECISION_REQUIRED.** The security assessment is complete for this exact local candidate; release acceptance is blocked by four Critical findings and unresolved remediation/hosting decisions. Prompt 34, dependency migration, image replacement and public deployment were not started. Measured closeout: 2026-12-11T19:09:55+05:30; elapsed from 18:34:12 was 2143 seconds (35 minutes 43 seconds).

## Official Prompt 33B · Spring Boot 4 dependency compatibility

Owner approvals SD-01–SD-05 were received on 2026-12-12. Prompt 33B implemented only SD-01, Boot 4.0.10. SD-02/03 image changes are deferred to Prompt 33C and integrated scanning to Prompt 33D. Entry matched `feature/s06-release-deployment`, HEAD `21c103d6f4a7b4e5602f3729c4d1c61b1e4177f6`, baseline tree `e1b7a3797a18188691fd3b66c658538793a86eae`, empty index and clean whitespace. The inherited worktree contained 10 modified tracked paths, 173 insertions/10 deletions and six untracked path entries. A private accepted-worktree snapshot was made before editing: `/tmp/queuenexus-prompt33b/accepted-worktree.tar`, SHA-256 `a982f0fd2140a15c7b46612a771de646515c18a4e268acfa8d82c6b26dea8571`. Historical Prompt 32–33A changes were preserved. The [migration record](../../docs/design/FRAMEWORK_MIGRATION_33B.md) details versions and contract checks.

The Boot parent moved 3.5.16 → 4.0.10. The effective runtime graph moved Framework 6.2.19 → 7.0.11, Security 6.5.11 → 7.0.9, Tomcat 10.1.63 → 11.0.27, Hibernate 6.6.53.Final → 7.2.25.Final, Flyway 11.7.2 → 11.14.1 and Testcontainers 1.21.4 → 2.0.5. Boot 4 manages one Connector/J 26.10.0, the same approved security version. Jackson 3.1.8 is present for MVC; Boot's deprecated Jackson 2 bridge and a 2.21.9 BOM preserve the existing stored/replay JSON contract. The POM uses Boot 4 MVC, Flyway and dedicated MVC/Security test starters, and Testcontainers 2's `testcontainers-mysql`; obsolete Tomcat and redundant MySQL overrides were removed. Boot test imports and MySQLContainer API were adapted without removing tests. An explicit staff session ID rotation was added after the original three session-fixation integration assertions failed under Security 7; the assertions were kept. No Flyway V1–V13 file, scheduling/fairness rule or API path was changed.

Official Boot 4 requirements, migration guide and managed coordinates and both Spring advisories were checked before editing. The Boot 4.0.10 parent was available from the configured official Maven repository with strict checksum mode. Initial online `TZ=UTC mvn -C -B -ntp -DskipTests test-compile` resolved the new graph after an in-sandbox cache write failed; a later offline package attempt found the Boot 4 packaging plugin absent, so `TZ=UTC mvn -C -B -ntp -DskipTests package` fetched it before final offline verification. The first complete integration run passed 44 unit and 94 of 97 integration tests; three unchanged fixation assertions failed. A focused FoundationIT run passed all 12 tests after the fix. Final `TZ=UTC mvn -o -B -ntp clean verify` passed **44 unit and 97 real-MySQL integration tests**, zero failures/errors/skips, in **2m18s**. It covered fresh/populated V1–V13, Hibernate validation, restore, rollback, concurrency, idempotency, authorization and credential compatibility. JaCoCo: overall 3869/4196 lines (92.21%) and 2020/2683 branches (75.29%); policy plus queue 1445/1493 lines (96.78%) and 817/1004 branches (81.37%). Core line coverage is unchanged and above 80%.

The packaged JAR reproduced all 24 accepted scenario-policy replay outputs in separate forward English/US and reversed Turkish/TR JVM runs. All deterministic report files matched the accepted baselines byte for byte; `execution.json` metadata alone was excluded by the replay contract. Matrix SHA-256 stayed `d30a2455682d970ddfc90afab144446c458b7a55976fa7bb02a6796d03453e85`; deterministic report manifest SHA-256 was `3570f4fe1244041d483b9886d22496821939f494d265a286bca0712b7cd8783d`.

`docker --context desktop-linux buildx build --platform linux/amd64 --progress=plain --load --tag queuenexus:prompt33b-candidate .` produced application image `sha256:b3e7099e6638f5236099ed359b8461495a2099fd0f460aeb211d09a0182c9bdb`, linux/amd64, 358,648,936 bytes, no registry RepoDigest. The image-extracted JAR matched `target/queuenexus-0.1.0-SNAPSHOT.jar` at SHA-256 `3522396974d901798e934ba7c9e5adb6a397c02518631292ce0f4209475f7289`. The previous pinned Temurin 21 JDK/JRE, MySQL 8.4.13 and Nginx digests were retained. Only loopback HTTPS was published; app/MySQL host ports were not. The production-profile app started from file-backed secrets, private MySQL connectivity, V1–V13 and Hibernate validation. The inherited 17 headless Chrome/CDP checks all passed, covering HTTPS/security headers, staff sign-in/authorization/logout, CSRF, anonymous context/booking/credential delivery, private cache and Secure/HttpOnly/SameSite cookies, restricted Actuator and readiness/liveness. One synthetic reservation and its delivery row survived app restart. Readiness recovered to 200; an immediate 502 during restart was recorded. A client-supplied Forwarded/X-Forwarded spoof did not alter the HTTPS sign-in page.

The first two disposable local seed attempts failed database authentication. The cause was the `local` profile lacking `SPRING_CONFIG_IMPORT=optional:configtree:/run/secrets/`; a newline-only retry was ineffective. The corrected test-only seed imported the existing secret tree. Production profile already imports it. The failed attempts and corrected commands are preserved in `/tmp/queuenexus-prompt33b/deploy-local.sh` and logs. No deployed credential was included in Git.

Trivy 0.77.0 official scanner image at manifest `sha256:6c905f47039ccead7e05e9c452b9a880e02d5a410d7eb6b70fa71fd9f7f54a36` used a DB updated `2026-12-12T01:13:03Z` and Java DB updated `2026-12-12T01:00:02Z`. The image-extracted JAR's 99 runtime libraries were scanned in rootfs mode; all 99 coordinates were identified, with **zero Trivy application-library findings** at all severities, with no filters or suppression. A fresh OSV `/v1/querybatch` of the same 99 Maven coordinates returned 99 results and zero matches. WebMVC 6.2.19 is absent; installed WebMVC 7.0.11 is beyond the 7.0.9 OSS fix for CVE-2026-47890 and CVE-2026-47884. Both previously identified Critical Spring library matches are resolved for this candidate. The app OS base and MySQL/Nginx images were intentionally not changed or rescanned as final release images. Prompt 33A's two Critical MySQL matches, app/Nginx High and other residual rows remain open for Prompts 33C/33D. [Security assessment](../../docs/design/RELEASE_SECURITY_ASSESSMENT.md)

Private evidence: `/tmp/queuenexus-prompt33b` (mode 0700). `maven.log` SHA-256 `d778738f8655a9007c6753f6b96f1708b00f9dc8b5b8a52e03dcc547e5b6ff09`; `replay-check.log` `967b6e8af70fd7827d99204ce4b6c356d04da4d9f411d9dc503e1b56c4231542`; `browser-checks.log` `b828acedd6b4742197ada7609186f2d06d0959d16524359206268e611bb7368f`; complete `application-libraries.json` `40956d79dba3b019a8362905ce921783c1d0f98bdf2c9a00dd20a3d7d42c98b3`; OSV response `7e898d0ce941ad80d8e65d7f4cb85e39a418e2a8710a59fbc57213082ac9c76e`; vulnerability DB metadata `6082988625b993391866dbff883767905559f0e3b42298e9f25d6cb49bb63534`; Java DB metadata `97d11c4c732a941369553ed49cfa74f3eec00cce61c44d6ea09de572335ff4fb`. Before/after dependency trees and effective POMs, scripts, reports, image and JAR identity, memory samples and failure logs are preserved there.

The existing Docker Desktop daemon alone was used. Java/Maven, replay, image build, Compose/browser and scanning phases were sequential. Lowest sampled available host memory was 4,362,876 KiB, above the 3 GiB stop threshold; closeout memory/swap were about 5.5 GiB available/2.1 GiB used. The task-owned Compose containers, networks and synthetic volume were removed; scanner containers used `--rm`; task-owned scan cache and synthetic secrets were deleted. The six pre-existing container IDs matched the final inventory exactly. No global prune, new daemon, Git commit/push/tag, public deployment or remote CI was performed. Human productive effort remains unmeasured. The observed wall interval and final Git inventory are recorded at closeout below.

**S06_33B_FRAMEWORK_MIGRATION_VERIFIED** for the local framework checkpoint only. Prompt 33C image replacement, Prompt 33D integrated security verification, exact remote CI and target environment decisions remain open. Estimated remaining 33C/33D engineering is 1–3 developer days, subject to candidate image availability and any new findings; target deployment and owner decisions are additional unmeasured work.

Closeout review: `git diff --check` passed and the Git index was empty. The working tree has 11 modified tracked paths; Prompt 33B's tracked product changes are `pom.xml`, `SecurityConfiguration.java`, `BookingIT.java` and `FoundationIT.java`, plus appended Stage 03 records. Accepted earlier Dockerfile, credential-delivery, production properties, production Compose, ingress/runbook/release documents and credential tests remain. The untracked Prompt 33B addition is `docs/design/FRAMEWORK_MIGRATION_33B.md`; no secret or scan cache path is present. The full final paths are in `git status --short`. The private `report-sha256.txt` inventories key raw evidence. Six initial and final Docker container IDs matched exactly, and no Prompt 33B volume remained. The first recovery snapshot was timestamped `2026-12-12T11:52:25+05:30`; the observed wall-clock closeout was `2026-12-13T00:15:22+05:30`, a **44,577-second interval (12h 22m 57s)**, including non-execution gaps. This is elapsed wall time, not measured human effort.

## Official Prompt 33C · MySQL image assessment stopped at owner decision

SD-02/03/04/05 were confirmed from the owner prompt. Entry matched `feature/s06-release-deployment`, HEAD `21c103d6f4a7b4e5602f3729c4d1c61b1e4177f6`, tree `e1b7a3797a18188691fd3b66c658538793a86eae`, clean whitespace and empty index. Inherited Prompt 32–33B changes were preserved. A private snapshot of accepted tracked/untracked candidate files was created at `/tmp/queuenexus-prompt33c/accepted-worktree.tar`, SHA-256 `b255575771f4c1576a998db271db3d56e4ba5493f24b11a123b5e905609ad482`. Entry memory was about 5.4 GiB available with 9 GiB swap, disk about 226 GiB available, and the existing Docker Desktop Engine 29.10.1 was the only daemon used. The accepted Prompt 33B app image and JAR identities were read back from image and raw evidence. No source, Dockerfile, POM, Compose or CI image reference was changed.

The historical Prompt 33A exact-image scan had 2 Critical MySQL finding rows: `CVE-2026-144304`, `certifi` 2026.2.25 in MySQL Shell (reported fix 2026.10.18), and `CVE-2025-68121`, Go stdlib v1.24.6 in `gosu` (reported fix v1.24.13 or later compatible line). Historical app OS glibc High and Nginx BusyBox High rows were also inspected. Official Docker Library and Oracle registry documentation and exact manifests were reviewed. Docker Library's current `mysql:8.4` and `mysql:8.4.13.1` both resolved to index digest `sha256:32e5836cf9530d670b55a27114f647c7d6bca27efacb87b47f83b41e7362c378`, linux/amd64 manifest `sha256:d749cff259216c79bc22f77d1f1cbbe8a4673cfa22d9ad810fa4119b03e183e1`, local image ID `sha256:1e675fcd2f5817c01d4f8ec4546d34b4508fe7462e333a93ee9a79ef252e9280`. Oracle OCR `community-server:8.4` and `8.4.13.1` both resolved to digest `sha256:c01dbe11c31f1a0c417eac202afbfba98b2a6fdbfd023eabe4f50c326f1ff55c`, linux/amd64 local image ID `sha256:ae93f087d16bdd2e7aa2f446557f410416f91fd80c061f4fc62f1cd6f15f4bed`. Oracle's older `8.4.13` digest was inspected but not scanned or selected. Tags were never represented as immutable identities.

Official Trivy 0.77.0 at scanner manifest `sha256:6c905f47039ccead7e05e9c452b9a880e02d5a410d7eb6b70fa71fd9f7f54a36` scanned both exact exported candidate images sequentially, without severity filters or suppressed unfixed rows. Vulnerability DB schema 2 was updated `2026-12-12T13:08:19Z` and downloaded `2026-12-12T19:08:30Z`. Current Docker Library 8.4.13.1 reported **2 Critical, 61 High, 48 Medium, 7 Low and 6 Unknown** rows (124 rows, 106 unique IDs). It still installs the same affected `certifi` 2026.2.25 and `gosu` Go stdlib v1.24.6. Oracle OCR 8.4.13.1 reported **0 Critical, 88 High, 62 Medium, 1 Low, 0 Unknown** (151 rows, 111 unique IDs). Oracle has `certifi` 2026.10.19/23 and no detected `gosu`; its MySQL server minimal package is 8.4.13.1, Shell 26.10.0.1, but its Oracle Linux 9.8 OS and Python libraries retain 88 High rows with reported fixes. All rows in both candidate scans had fixed-version hints. These are finding rows, not unique CVE counts. Full unsuppressed JSON, machine-readable pending registers and detailed comparison are preserved in `/tmp/queuenexus-prompt33c/` and [the assessment](../../docs/design/IMAGE_CANDIDATE_ASSESSMENT_33C.md).

This is an essential SD-04 decision boundary. The Docker Library candidate cannot be selected with two unresolved Critical rows. Oracle's supported image clears the known Critical rows but its 88 High rows with reported fixes require compatible remediation or individual owner approval. Oracle documents that altered images lose its support; no derived database image is authorized. The owner must choose whether to await a patched official image, authorize a derivative with explicit support implications, or authorize package-specific review and individual High decisions. The zero-unresolved-Critical gate remains unchanged. No MySQL image was selected and no Java/Nginx image change, application rebuild, MySQL restore, Maven, replay, Compose/browser or final three-image scan was performed; Prompt 33D did not begin. Accepted Prompt 33B results are historical comparison evidence only.

Private evidence directory `/tmp/queuenexus-prompt33c` is mode 0700. Docker Library candidate JSON SHA-256 `f7556a3b95f03ad9501bab6e079bbbdfa1175ae2812113eb142d5a3876275499`; Oracle candidate JSON `b38c47d87daed0fdb9fd97c6730b421044466e7dc1db96830c39c8a43d52c249`; summary `92dcfeecf5f3e5c53339908c27aa7f11ff8ecb37cd139f28b30a9b2a562baa6c`; vulnerability DB metadata `1860f9eaa46896637bb1e21ddca6ac88c2ab077a80ce3b9bd2a89dc5b584b687`. `report-sha256.txt` lists the registers and inventories. Exact key commands are in `scan-mysql-candidate.sh` and `scan-oracle-candidate.sh`: `docker --context desktop-linux buildx imagetools inspect <tag>`, `docker --context desktop-linux pull --platform linux/amd64 <tag>@<manifest>`, `docker --context desktop-linux save -o <task-archive> <digest-ref>`, then capped official Trivy `image --input <archive> --scanners vuln --format json --no-progress --timeout 20m`. The lowest sampled available host memory was 5,406,112 KiB, above the 3 GiB stop threshold; exit memory was about 4.8 GiB available with 2.7 GiB swap used. The task scan cache and image exports were removed; the official pulled candidate images were retained for review. Entry/exit Docker container IDs and volumes matched exactly. No temporary daemon, global prune, Git publication, public deployment or remote CI occurred. Human productive effort is unmeasured.

**S06_33C_REQUIRES_OWNER_DECISION.** No deployable image set was selected and the local release-candidate verification phases remain open. The observed wall interval and final Git inventory are recorded at closeout below.

Closeout at `2026-12-13T00:48:45+05:30` was 786 seconds (13 minutes 6 seconds) after the private snapshot time `2026-12-13T00:35:39+05:30`; no identifiable non-execution gap occurred in this interval. Final `git diff --check` passed, the index remained empty, and Dockerfile, `compose.production.yaml` and `pom.xml` retained their entry SHA-256 values. The only new untracked repository path from Prompt 33C is `docs/design/IMAGE_CANDIDATE_ASSESSMENT_33C.md`; Prompt 33C also appended the four Stage 03 records and updated the release readiness, security assessment and runbook. All other tracked and untracked paths shown by `git status --short` were inherited. No candidate credentials, image archives or scanner cache remain in the working tree.

## Official Prompt 33C-A · Technology freeze and focused disposition

The owner directed SD-06–SD-10 on 2026-12-13, superseding proposed database/base/ingress image replacement and returning to the S06 delivery roadmap. Git branch `feature/s06-release-deployment`, HEAD `21c103d6f4a7b4e5602f3729c4d1c61b1e4177f6`, baseline tree `e1b7a3797a18188691fd3b66c658538793a86eae`, empty index and inherited working-tree changes were verified. The accepted Prompt 33B app image ID `sha256:b3e7099e6638f5236099ed359b8461495a2099fd0f460aeb211d09a0182c9bdb` and packaged JAR SHA-256 `3522396974d901798e934ba7c9e5adb6a397c02518631292ce0f4209475f7289` matched preserved and local evidence. Dockerfile, Compose and POM remained byte-identical to entry. No source, image references, migrations or test assertions were edited.

The focused review of the preserved exact-image Trivy JSON keeps both MySQL Critical rows open. The installed MySQL Shell `certifi` finding has a plausible administrative outbound TLS path that documented Compose/healthcheck non-use does not exclude. The linked `gosu` Go TLS finding appears unrelated to its actual UID-switch/exec use, but exact-binary reachability and owner approval remain pending. App glibc, MySQL and Nginx fixable Highs and six MySQL Unknowns also await SD-04 disposition. The zero-unresolved-Critical release gate remains blocked; Prompt 33D and public deployment were not started. Historical Prompt 33B verification of 44 unit, 97 real-MySQL integration, 96.78% core line coverage, 24 replay outputs and 17 browser checks remains valid as a comparison baseline, not final exact-candidate release acceptance.

The [security assessment](../../docs/design/RELEASE_SECURITY_ASSESSMENT.md#prompt-33c-a-technology-freeze-and-focused-disposition--december-13-2026) and [release readiness record](../../docs/design/RELEASE_READINESS.md#prompt-33c-a-technology-freeze-and-return-to-s06-delivery) map the remaining S06-01/02/03 work to NFR-004/005/007/008, BR-007, AC-21/26/27 and T-19/20/22. Raw unsuppressed row traceability, entry/final inventories, source hashes and limitations are under `/tmp/queuenexus-prompt33ca` (private, mode 0700). The prior three-image reports and current candidate-scan evidence remain in `/tmp/queuenexus-prompt33a`, `/tmp/queuenexus-prompt33b` and `/tmp/queuenexus-prompt33c`. No owner exception or remote CI success is claimed. Human effort is unmeasured. Final elapsed time, evidence checksums and resource closeout follow below.

Closeout at `2026-12-13T01:09:43+05:30` was 582 seconds (9 minutes 42 seconds) after entry at `2026-12-13T01:00:01+05:30`; no identifiable non-execution gap occurred. `git diff --check` passed and the index remained empty. Dockerfile, `compose.production.yaml` and `pom.xml` retained their entry SHA-256 values `0511e9aca966c74fd99c72eb3ecacdf0c3343229995bd825e3b98b5ee66dbd20`, `a1e9ff3c3f8361be86bcc52fa7ccfec84d0ad204428b2dfacd94cef4748248a1`, `9df7a6a60406b87232dde501a9e0c04765f0aadcc320c6ff1dc5fcb9fc816080`. `target/queuenexus-0.1.0-SNAPSHOT.jar` retained the accepted hash. The 295-row exact-image finding register SHA-256 is `9188f6dd87cd88617b6da0ff4f0c705d4e34aa9e293a1458d778d3fda01491d8`; assessment notes `18922bbe4c2f926c8177f2e101984684d56b46e3af543a21eb5e2cd8dd38430b`; prior-report checksum list `f8781c4d391d16c48053e25056475959d923574847bb9242508dc68f7a1b5afb`. Full paths and document checksums are in `/tmp/queuenexus-prompt33ca/closeout-sha256.txt`. Exit available memory was 5.0 GiB, above the 3 GiB stop threshold; swap use 2.6 GiB. A final Docker Desktop inventory showed the same six pre-existing exited containers and no task-owned container. The first inventory attempt hit sandbox socket permissions; approved read-only retry succeeded. No temporary daemon, container, volume or scanner cache was created for this checkpoint. **S06_33CA_ASSESSMENT_COMPLETE_OWNER_DECISION_REQUIRED.**

## Official Prompt 33D · Integrated local engineering candidate

Expected branch/HEAD/tree, empty index and inherited Prompt 32–33C-A working-tree paths were verified; a private recovery snapshot was made before edits. Code review found no directly necessary source defect. Java 21.0.13.1 offline Maven `clean verify` passed 44 unit and 97 real-MySQL integration tests, zero failures/errors/skips, in 2m12s. Overall coverage was 92.23% line/75.33% branch; core policy/queue 96.78% line/81.37% branch. All 24 canonical replay outputs and deterministic reports matched accepted baselines. The existing app image ID `sha256:b3e7099e6638f5236099ed359b8461495a2099fd0f460aeb211d09a0182c9bdb` contained a JAR byte-identical to the Maven artifact at SHA-256 `3522396974d901798e934ba7c9e5adb6a397c02518631292ce0f4209475f7289`; no new image build or registry digest was claimed.

The isolated production-compatible stack passed all 17 established loopback HTTPS browser checks. App restart preserved one synthetic reservation and one delivery; readiness briefly returned 502, then 200 after roughly ten seconds in a focused follow-up. Spoofed forwarding headers did not change the HTTPS login redirect and management returned 404. A protected logical backup was restored into a separate disposable database; source and restore export hashes matched, reservation/delivery/outcome/Flyway counts matched, V13 startup succeeded and two synthetic credential grants decrypted. Pinned Nginx `-t` succeeded. Task-owned database volumes, networks, containers, Chrome profile, backup and secrets were removed.

Official Trivy 0.77.0 with current downloaded OS/Java databases scanned the exact app, MySQL and Nginx IDs and all 99 extracted runtime libraries. OS findings: app 0 Critical/3 High/165 Medium/29 Low; MySQL 2 Critical/61 High/61 Medium/7 Low/6 Unknown; Nginx 0 Critical/3 High/1 Medium. Runtime libraries had zero Trivy findings and current OSV returned 99 results with zero matches. The two MySQL Criticals, fixable Highs and Unknowns remain pending individual disposition. Local engineering verification passed while public deployment remains blocked. See [the integrated record](../../docs/design/INTEGRATED_VERIFICATION_33D.md) and private `/tmp/queuenexus-prompt33d/` for scripts, full scans, test reports and checksums. Human effort is unmeasured. Candidate inventory, elapsed interval, resource minimum and final cleanup are recorded at closeout below.

Closeout at `2026-12-13T01:48:44+05:30` was 2,149 seconds (35 minutes 49 seconds) after the private snapshot time `2026-12-13T01:12:55+05:30`. No identifiable non-execution gap was subtracted. The minimum sampled available memory was 4,813,936 KiB, above the 3 GiB stop threshold; exit available memory was about 6.0 GiB with 2.9 GiB swap in use. The final Docker inventory retained exactly the six pre-existing containers and no task-owned volume or network. The task-only secret directory, browser profile, restore probe mounts, scanner cache and protected dump were removed. `git diff --check` and separate new-file whitespace/sensitive-pattern checks passed; the index was empty. The reviewed candidate contains 11 modified tracked files, 11 intended new files, no deletion and no generated or private evidence path. Exact paths and SHA-256 file hashes are in `/tmp/queuenexus-prompt33d/candidate-manifest.tsv`; full test/scan artifact hashes are in `/tmp/queuenexus-prompt33d/evidence-sha256.txt`. **S06_33D_LOCAL_CANDIDATE_VERIFIED_RELEASE_GATE_BLOCKED.**

## Prompt 34 · Private local deployment readiness

Additional focused smoke results: JavaScript static asset and readiness were HTTP 200; receptionist staff page was 200 and role-forbidden admin page was 403; admin configuration POST without CSRF was 403; random private booking view without a credential was 401 with `no-store, private`; session cookie Secure/HttpOnly/SameSite and HSTS, CSP, Referrer-Policy and nosniff headers were present. The browser host was unavailable, so these checks used the local CA with an HTTP client and do not claim visual browser execution.

Final closeout after those checks showed all three services healthy, Nginx still published only on loopback port 18473, host available RAM 5.7 GiB (swap 815 MiB), and task container usage app/MySQL/Nginx about 422/598/19 MiB. This remains above the mandatory 3 GiB available-memory stop threshold.

Applied Flyway history was verified by reading all successful rows in `installed_rank` order: versions 1–13 each occur once, ending at V13. An initial `MAX(version)` check returned 9 because the version column is textual and that aggregate compares lexicographically; the full ordered history resolved the discrepancy. Synthetic bootstrap produced one establishment, two services, two counters and 14 sessions.

Verified Prompt 34 baseline branch/HEAD/tree matched; initial index and worktree were clean. The owner-approved private acceptance stack uses the exact Prompt 33D application ID and JAR hash plus pinned MySQL 8.4.13 and Nginx digests. Production Compose validated and `queuenexus-local-acceptance` reached healthy MySQL/app/Nginx on 2026-12-14. HTTPS is loopback-only at `https://localhost:18473`; no database/application host ports. Existing named volume `queuenexus-local-acceptance_mysql-data` persists. Synthetic config, seven days of booking inventory and four local staff roles are prepared through supported bootstrap and authenticated administration; no booking journey was created by smoke verification.

Smoke checks using the generated local certificate returned 200 for `/`, `/book` and `/staff/login`, and 404 for `/actuator/env`; Compose health checks passed. Browser host was unavailable, so owner must open the URL and apply the runbook fingerprint guidance if their browser does not accept the self-signed cert. The 20-scenario checklist remains NOT RUN. Existing MySQL Critical and High/Unknown security findings remain public deployment blockers. Docker Desktop entry inventory contained six unrelated stopped containers, 30 existing volumes and preserved networks; final project inventory adds only the three running task containers, its two project networks and one project-scoped persistent MySQL volume, plus one removed one-off seed container. Host available memory at final check was 5.9 GiB (above 3 GiB); swap used 605 MiB; free disk 261 GiB; task container usage app/MySQL/Nginx approximately 410/598/19 MiB. Stack intentionally remains running. No technology/source/config/migration/business-rule changes, test reruns, public exposure or Git integration. Runbook: `docs/design/LOCAL_ACCEPTANCE_RUNBOOK.md`; checklist: `docs/design/MANUAL_ACCEPTANCE_CHECKLIST.md`. Full elapsed task time was not captured reliably; stack-up to final monitoring was about six minutes. Human effort unmeasured.

## Prompt 34C · Booking limit behavior and diagnostics

Read-only inspection of the persistent synthetic DB found one anonymous context and two active unclaimed reservations: Collection and Registration, each one on 2026-12-15. The production application did not set `QUEUENEXUS_BOOKING_ACTIVE_CONTEXT_LIMIT`; the approved default is three. The failed browser request cannot be linked to the observed context, so its exact root cause remains unconfirmed. No owner DB rows were changed.

`BookingService` now distinguishes ordinary duplicate service/date bookings from the maximum-three active unclaimed limit, while preserving the replacement-chain conflict response and all scheduling/quota/idempotency rules. `journey.js` shows safe specific guidance for cap, duplicate, cutoff, quota and uncertain outcomes. `ApiProblems` writes sanitized correlation/status/code/method/route logs with the same response correlation ID and no sensitive request material. Regression coverage verifies 3 allowed/4th rejected, different services on a shared date, duplicate code, cancel and claim capacity release, context isolation/idempotent retry existing coverage, same-code API response and matching log event, route sanitization, and a concurrent two-request race capped at three.

Final Java 21 offline `clean verify` passed 46 unit and 100 real-MySQL integration tests with zero failures, errors or skips in 2m15s. Core policy/queue coverage remained 96.78% line and 81.37% branch, above the 80% gate. Fresh V1–V13 migration validation and Hibernate validation passed as part of the integration suite; migrations were unchanged. Full output is privately preserved at `/tmp/queuenexus-prompt34c/maven-full.log`; JaCoCo report is under `target/site/jacoco/`. A separate `queuenexus:prompt34c-candidate` was built from the pinned Dockerfile and Java base digests, `linux/amd64`, ID `sha256:9691367a079fe64eeadc014201f9817f484593fc63112dbb4a21037d5e79aaa8`, runtime user 10001, no registry digest. Candidate runtime reports Java 21.0.13.1; its packaged JAR matched Maven at SHA-256 `986a4ccf7d3c3ff4cec3447d9eb8b9a1d52fb9e3a8dbfd77c700cd07442bcbf5`. This candidate was not deployed to the owner's persistent stack. The app-only update/rollback procedure is documented in `LOCAL_ACCEPTANCE_RUNBOOK.md`; owner approval is still required before switching.

## Prompt 34C.1 · Local candidate activation

The owner-approved app-only update is active in `queuenexus-local-acceptance` at `https://localhost:18473`. Prompt 34C image ID and packaged JAR hash matched their expected identities. The app is healthy/non-root; existing MySQL and Nginx containers, MySQL named volume, secret/TLS mounts, Flyway V1–V13 and anonymized booking aggregates are unchanged. HTTPS landing/booking/readiness/liveness/static asset checks passed; management environment endpoint remains 404. The Prompt 33B app image remains available for rollback. Owner manual acceptance remains NOT RUN; the public release security gate remains open. Private evidence is in `/tmp/queuenexus-prompt34c1/`; database before/after, container inventories, volume inspections and extracted candidate JAR are retained there.

## Prompt 34D · Customer Experience V2

Java 21 offline `clean verify`: 46 unit + 101 real-MySQL integration tests; zero failures/errors/skips. Coverage 92.38% overall line/75.30% branch and 96.78%/81.37% core policy/queue. Separate US-English forward/Turkish reverse Java 21 runs compared all 24 canonical outputs with accepted matrix `d30a2455682d970ddfc90afab144446c458b7a55976fa7bb02a6796d03453e85`; reports excluding execution metadata matched accepted manifest `3570f4fe1244041d483b9886d22496821939f494d265a286bca0712b7cd8783d`. Migrations V1–V13 unchanged. Candidate `queuenexus:prompt34d-candidate`, ID `sha256:780236532a98bd25c6e912695e2cc2faed1ccf6b383ffc0f23f31c8865636001`, linux/amd64; JAR SHA-256 `c935b7a7926068262131514da679ff0c73418b893f52185cd3af80a930c451d3` matches Maven output; Java 21.0.13.1, UID/GID 10001. Isolated HTTPS/health/security-header/restricted-management/Flyway/non-root checks passed. CUA browser host unavailable; mobile/desktop/keyboard/accessibility checks pending. The P0 staff credential recovery route is specified but not implemented. Owner acceptance stack unchanged; manual acceptance and MA-B02 remain NOT RUN; public security gate open. Previously owner-shared synthetic screenshot credentials are treated as exposed; no values are recorded and no credential/booking was automatically changed. Private evidence `/tmp/queuenexus-prompt34d/`; total elapsed time and human effort not reliably measured.

## Prompt 34D.1 · Private Customer Experience V2 activation

The Prompt 34D image was activated only in the private persistent local stack with the explicit app image override. App health, runtime UID/GID 10001, packaged JAR checksum, HTTPS, customer routes/assets, readiness/liveness, restricted management, private caching, image-only `data:` CSP allowance and HSTS were verified. The app was the only recreated container. MySQL/Nginx container and image IDs, named volume identity, mounted password/delivery/TLS secrets and anonymized database aggregates remained unchanged; V1–V13 history matched. Prompt 34C image remains available for rollback. My Visits without context returned 401 and private status without credentials returned 401; no authenticated existing visit was accessed. No browser or manual acceptance ran; MA-CX-01/02/03 and MA-B02 remain NOT RUN. The historical Prompt 34D manifest was not overwritten; this checkpoint's doc updates are fingerprinted separately in `/tmp/queuenexus-prompt34d1/`. Existing P0 staff credential recovery and Critical MySQL/public release blockers remain open. No source change, Maven rerun, public deployment, credential mutation or Git integration occurred.

## Prompt 34D.A.1 · Customer product and dual-mode booking

Final Java 21 offline verification passed 46 unit and 102 real-MySQL integration tests; zero failures/errors/skips. Overall coverage was 92.38% line/75.27% branch and core scheduling 96.78%/81.37%. Replay matrix and reports matched accepted checksums; V1–V13 remain unchanged. Candidate `queuenexus:prompt34da1-candidate` is `sha256:ef1cbd3b3ba5ee1a55097546746f74477db22b2eaee078879ec17d7f108f227f`, with Maven/image JAR SHA-256 `304a84ceeb497222a29c18c5a3e4dc83066701294d400b52a23708cf2a8f76db`; Java 21.0.13.1, UID/GID 10001, linux/amd64. Candidate not activated. Persistent private stack remains unchanged. Browser host unavailable; manual responsive/accessibility/console/booking journeys and MA-B02 remain NOT RUN. No supported second-business setup procedure exists; the demo seed has no sequence session. P0 staff credential recovery and SD-04 public release blockers remain open. Resource samples never fell below 5.04 GiB available RAM; detailed execution logs and manifest are private under `/tmp/queuenexus-prompt34da1/`. Total elapsed time and human effort were not reliably measured.

## Prompt 34D.A.4 · SaaS architecture amendment

Created the planning-only SaaS architecture, tenant isolation, migration, authorization/configuration, delivery and traceability documents, plus an owner-decision register. All eight detailed Prompt 34D.A.3 assessment artifacts passed SHA-256 verification. The inherited 42-path candidate was preserved except append-only updates to the four Stage 03 evidence files; seven new intended documentation paths were added. Application source, tests, assets, migrations, dependencies, Docker/Nginx configuration, active Prompt 34D candidate, containers, volumes and persistent acceptance data were not changed. The index remains empty. No full test rerun was needed for planning-only documentation. SA-D01–10 direction is documented, but security-sensitive implementation choices and exact migration SQL still require approval. December 20 full SaaS completion is not supported by 38.4h confirmed capacity; the conditional 57.6h plan remains below the 72h realistic estimate. Existing release Critical blockers remain open.

## Prompt 34D.A.5 · SaaS decision consolidation and approval readiness

Consolidated SA-D11–SA-D20 and updated the reduced competition scope, migration proposal, authorization/configuration and delivery planning records. Private artifacts include SQL drafts (V14–V17), pre/post integrity checks, legacy mapping template, rehearsal/recovery plan, lifecycle/auth contract, reduced scope matrix and credential proof decision. SQL is not parser/database verified and was not executed; V14+ remains subject to owner approval and populated isolated V13 rehearsal. The exact recovery proof rule and legacy tenant initial state require owner approval. Owner contact information for a genuine business contact mechanism was not supplied.

Confirmed capacity is 52.8 productive hours through Dec 23; realistic complete scope is 72h, leaving 19.2h before contingency. Current public-release blockers, inactive 34DA1 candidate, browser acceptance, MA-B02 and unresolved MySQL Critical findings remain. App source, executable migrations, dependencies, infrastructure, persistent acceptance data/stack and Git index are unchanged. This is not implementation or release verification.


## Prompt 35A.1 · Corrected migration package ready for approval

Verified branch `feature/s06-local-acceptance`, HEAD `8398e135132ecca6d5946e9828adcb73a3b3a1b5`, committed tree `b477f0bab5c7eda64f009479fa5ea73ae1cb2e04`, empty index, 49-path inherited manifest checksum `d0f70ae832122c1c006b717a35d3497f3f624a5ceb912dc0df72356a1dcc6180`, prior evidence manifest `8ec65062cd5ee0930b3dcfe298dba3bcfbda4b9afaf98a43175794bc62586827`, and V1–V13 checksums. Prompt34DA1 image/JAR and persistent app/MySQL/Nginx/volume identities were retained.

A mode-600 102,961-byte logical backup was restored to an isolated, no-network MySQL 8.4.13 container using a task-owned volume. Restored history was exactly V1–V13; 36 table counts matched; selected `CHECK TABLE` returned OK; corrected read-only preflight returned 25 zero-count results; all 22 proposed FK replacements matched actual names, ordered columns, references and actions. The original draft preflight referenced V13 child `est_id` fields that do not exist; its first execution was stopped without data changes. An initial disposable restore failed due alphabetical table order and foreign keys; the isolated target schema was recreated and the dump imported with session `FOREIGN_KEY_CHECKS=0`, then verified. No persistent DB records were modified.

Corrected artifacts: `/tmp/queuenexus-prompt35a1/proposed-migrations/`; full package manifest and individual SHA-256 values are in the task evidence directory. V14–V17 and mapping UPDATE were not run. The first source-account dump used the app schema account (ALL on the QueueNexus schema); a dedicated dump-only account is not configured and should precede production backup use. The protected dump and schema evidence remain under `/tmp/queuenexus-prompt35a1/private/` for the next authorized checkpoint. Available RAM minimum sampled 5.88 GiB; isolated MySQL peaked at approximately 500 MiB of its 1.5 GiB cap. Only task-owned disposable container/volume were removed; existing acceptance containers, image candidates, secret mounts and persistent volume remain.

Exact elapsed time was not captured by an execution timer; human effort is unmeasured. Existing app/image versions, V1–V13 repository migrations, dependencies, infrastructure and persistent data remain unchanged. **S06_35A1_CORRECTED_MIGRATIONS_READY_FOR_EXECUTION_APPROVAL.** This is not migration execution or verification.


**Sensitive-output note:** One diagnostic command emitted a truncated binary/escaped SQL row excerpt from the protected dump into a tool result after shell backtick substitution. It may contain opaque credential digests or encrypted delivery bytes, but no plaintext credential or key was intentionally retrieved; no such output was added to Git/evidence. Treat that transcript excerpt as sensitive. No database rows or credentials were changed.


## Prompt 35A.3 · Migration integrity rehearsal completed

Verified inherited evidence for successful populated and fresh V14–V17
migrations, 35 unchanged original business projections, and a successful
migrated backup restore. Verified the 41-table restore and rolled back all
synthetic integrity fixtures. The earlier 1062 staff-role fixture error and
the continuation’s separate 1062 claim fixture error are preserved as
diagnostics and excluded from passing case counts.

New results: 26 positive and 39 negative relationship/permission/nullable
cases, covering all 22 replacement FKs and ten additional relationships.
M-13 contributed five valid migration derivations and seven invalid fixture
outcomes. The unchanged runner additionally confirmed the fractional-second
case stops before V14. This checkpoint therefore verified 31 positive and 46
negative unique cases. No inherited case is added to those counts.

The reconciled migration document is adopted. Persistent acceptance
container and volume identities, the inactive 34DA1 candidate, V1–V13,
V14–V17 package bytes, and the empty Git index are preserved. Application
isolation, credential decryption, browser acceptance and public-release
security remain open.


## Prompt 35B.1 · Regression recovered, acceptance gate open

Java 21 verification returned 48 passing unit tests and 106 passing real
MySQL integration tests across separate tenant, foundation and booking
batches. No failures, errors or skips in the completed runs. Combined line
and branch coverage was 92.47% and 74.86% overall, 96.86% and 81.41% for
core scheduler packages, and 90.28% and 68.33% for tenant and staff security
packages. All 24 canonical replay outputs matched the approved matrix.
The current classes started against the disposable migrated V17 database.
Three encrypted envelopes and six digest/scope pairs verified. All three
expired and all three foreign-tenant recovery attempts were denied.
Existing business-column digests were unchanged by the startup check.

Current-class production HTTP staff and visit credential journeys on the
protected migrated backup and the remaining targeted background,
cross-tenant concurrency/fairness and delegation revocation acceptance cases
remain open. The application was not activated in the persistent environment.
Verdict: S06_35B_IMPLEMENTATION_PARTIAL.

## Prompt 35C · Implementation blocked at schema boundary

The owner approved SA-D36–SA-D39 and authorized 35C after the 35B.5C
entry checkpoint. V16 requires a tenant staff identity as the grantor of
every tenant permission grant, while initial administrator grants originate
with a platform administrator. There is no grant-to-platform-actor field or
operation link. An audit-backed sentinel convention would require an owner
decision; presenting the initial administrator as its own grantor would be
misleading. No platform implementation or migration was introduced. The
35G consolidated verification and original migrated-row preservation check
remain pending. Evidence: `/tmp/queuenexus-prompt35c/`.

## Prompt 35C continuation · Partial platform implementation

Implemented protected platform bootstrap, independent bounded platform session
and CSRF, basic platform pages and client, entitlement, lifecycle, ceiling and
audit operations. DRAFT permits delegated administrator configuration while
denying operational routes; delegated administrative read revocation is checked
on each request. Initial client administrator creation remains unavailable.
Targeted isolated MySQL runs passed: bootstrap 1 test, platform/API 1 test and
tenant integration 16 tests, with no failures or skips in the final runs. The
full regression, canonical replay, browser review and candidate build remain
pending. No persistent acceptance environment change or migration change.


## Prompt 35B.2 · Expanded acceptance and remaining gates

48 unit plus 111 real MySQL integration tests passed, with zero failures,
errors or skips. Five new two-tenant tests cover quota races, coordination
lock independence, fairness protection, scheduled processing, and revoked
delegation. Combined coverage: overall 92.74% line / 75.38% branch, core
96.86% / 81.41%, tenant plus staff security 90.28% / 68.33%. All 24 replay
outputs and JavaScript syntax verified against the exact tested source.

The migrated V17 sample passed real HTTP staff login/rotation, scoped
workspace, config, audit and logout. An original VIEW grant exchanged,
status and My Visits worked, and MANAGE was denied. Restart preserved
identity, migration history, and original business digests outside the
intentional context/grant writes. A separate active tenant fixture verified
staff and customer cross-tenant denial. Test-only cookie parsing initially
mistook expired legacy path cookies for deletion of the active tenant cookie.
Path-aware tracking corrected that harness artifact. Three envelopes and
six digest/scope pairs verified, with all three expired and foreign envelope
recovery attempts denied.

Remaining mandatory evidence includes a dedicated two-tenant recovery
progress/gate case, scheduler exception isolation and scoped
retention/reconciliation acceptance, and authenticated migrated business
writes with new credentials and their durability across restart. The
retained backup had no historical ticket or assignment rows for those
read checks. No inactive candidate was built. Persistent identities remain
unchanged. Evidence: `/tmp/queuenexus-prompt35b2/run.DraCpxsA`.
Verdict: S06_35B_IMPLEMENTATION_PARTIAL.
## Prompt 35C.2 · V18 and platform replay

Implemented additive V18, versioned keyed fingerprints, platform outcomes and
retention, and initial administrator creation. Focused real-MySQL fresh and
synthetic V17 upgrade tests ran in disposable internal-network containers.
The original 35B migrated-row comprehensive comparison, full 35G regression,
coverage, replay, browser review, candidate build and public-release gates
remain open. Evidence is under `/tmp/queuenexus-prompt35c2/`.
## Prompt 35C.3 · Targeted platform clearance

Focused real-MySQL tests verified V18 constraints, historical key rotation,
missing-key denial, actor revocation, competing platform onboarding, rollback,
realm logout isolation and application-managed V17 upgrade and restart with
authenticated replay. The acceptance stack remained stopped and unchanged.
Comprehensive migrated-row preservation and integrated 35G/Stage 4 checks
remain open. Evidence: `/tmp/queuenexus-prompt35c3/`.
## Prompt 35D.1 · Partial implementation continuation

Retained the earlier 20-test real-MySQL tenant suite result (20 passed); the
suite initially failed when run without UTC timezone, then passed with the
fixture's intended UTC timezone. Added future session creation with validated
counter staffing intervals and mode-specific inventory, scoped staff,
capability, report and inventory reads, safe same-origin branding CSS, and a
tenant admin workspace connected to these APIs. A focused API test created
time-window and sequence sessions and verified customer bookings in both modes.
V1–V18 remain unchanged. Full two-tenant platform onboarding proof, safe edits
to existing sessions/capacity, full regression, coverage, replay, browser and
candidate gates remain pending. The persistent acceptance stack was not changed.

## Prompt 35D.2 · Configuration completion

Added guarded editing of uncommitted future sessions, staffed intervals and
inventory capacity/suspension; preserved quota, service-duration snapshots,
and customer obligations. Added two-tenant HTTP proof spanning platform
onboarding, DRAFT setup, activation and customer booking in both scheduling
modes. The grouped focused run used Java 21, MySQL 8.4.13 and `TZ=Asia/Kolkata`:
52 unit and 22 real-MySQL integration tests passed with zero failures, errors
or skips. The MySQL migration checksum check confirmed V1–V18 unchanged; both
JavaScript syntax checks passed. Fixed-clock test failures were caused by the
Testcontainers URL not pinning its JDBC connection timezone, while production
application connections already initialize MySQL sessions to UTC. Persistent
acceptance containers remain stopped and unchanged. Full 35G regression,
coverage, canonical replay, Stage 4 browser/accessibility, candidate build and
public-release checks remain pending.

## Prompt 35E · Public customer experience

The homepage now presents QueueNexus as a configurable arrival-aware service
platform and includes a professional business enquiry form. Public featured
profiles require publication consent and an ACTIVE tenant; no automatic
publication or private workspace directory is exposed. A static fictional demo
is distinct from tenant booking journeys. Slug-based client sign-in routes to
the canonical tenant sign-in; the slug itself grants no authority. The enquiry uses fixed-recipient
authenticated SMTP only when explicitly enabled with protected config. Focused
verification: 6 unit and 6 real-MySQL HTTP tests passed, no failures/errors/
skips; JavaScript syntax passed and one headless Chrome homepage smoke check
passed. The pinned Nginx image also passed `nginx -t`; enquiries are limited
by actual ingress peer address to 5/minute with burst 3, with a bounded
application backstop per ingress peer and RFC 9457 rate-limit response. No real email or comprehensive
browser/accessibility acceptance was run.
Persistent acceptance containers were observed stopped and were not started.
V1–V18, infrastructure and dependency pins are preserved except the approved
Boot Mail dependency graph. Full 35G, Stage 4 and public-release gates remain.

## Prompt 35F.1 · Supervisor-assisted recovery

Added `POST /t/{slug}/api/v1/staff/credentials/recovery` and a supervisor-only
workspace form. The server rechecks current supervisor authority, tenant and
exact visit credential binding inside the transaction, restricts replacement
to the presented scope, revokes only that proof, issues and stores the protected
receipt atomically, and records safe audit metadata. Authorized replay returns
the original delivery only for the same request binding and valid delivery
window; a revoked actor cannot replay, and a revoked proof cannot authorize a
new operation. DRAFT recovery is denied; SUSPENDED tenants retain recovery for
existing obligations. Complete-loss digital recovery is explicitly denied under
SA-D51. The 25-test targeted real-MySQL tenant class passed with no failures,
errors or skips; persistent acceptance containers remain stopped and untouched.
Full regression, coverage, replay, candidate build, browser/accessibility and
35G release gates remain pending.

## Prompt 35G · Integrated SaaS Build verification · 2026-12-16

The inherited branch, HEAD, tree, empty index and all 118 candidate paths were
verified. The final source used to build the inactive image matches the saved
build-input manifest (`1aadb6e0cb122ed8b6ff2b2376c0cf10667d992147c7bed837c184923882e5f9`).
V1–V18 matched the approved inherited bytes. Java 21 `TZ=Asia/Kolkata ./mvnw
-B -ntp clean verify` passed 57 unit and 140 real-MySQL integration tests,
with zero failures, errors or skips. The initial run exposed and the correction
run resolved a stale V17 expectation, a missing test-fixture audit permission,
and optional SMTP health affecting readiness. Overall coverage was 92.10% line
and 72.08% branch; policy+queue coverage was 96.99% line and 81.61% branch.
Platform, tenant, customer-identity and staff-web packages combined were
91.18% line and 69.64% branch.

The packaged replay produced all 24 canonical outputs in forward `en_US` and
reverse `tr_TR` runs; the accepted matrix SHA-256 remained
`d30a2455682d970ddfc90afab144446c458b7a55976fa7bb02a6796d03453e85`.
`git diff --check`, both JavaScript syntax checks and pinned Nginx `nginx -t`
passed.

The inactive `queuenexus:prompt35g-candidate` image is
`sha256:d2c69d5f7f962374613137e9cecff5aa00d7b9c4b7652c42e6538000b07bb7a8`;
its embedded JAR SHA-256 is
`f3a86f4e10f7c865163fa47f1bfc3c6dd85acacc87d630ad38c5506bdbae64d5`. It uses
Java 21.0.13.1 as UID/GID 10001:10001, with the existing pinned Temurin 21
JDK/JRE images. An isolated fresh V1–V18 database and synthetic bootstrap passed
readiness, TLS ingress, platform login/home, onboarding, DRAFT setup route,
unauthorized tenant API denial, unknown-slug denial and public homepage. A
controlled restart validated 18 migrations without reapplying them and retained
tenant state. The candidate was not activated.

Trivy 0.77.0 (image digest
`sha256:6c905f47039ccead7e05e9c452b9a880e02d5a410d7eb6b70fa71fd9f7f54a36`)
used OS DB downloaded `2026-12-16T12:15:17Z` and Java DB downloaded
`2026-12-16T12:49:39Z`. App image findings: 3 High, 165 Medium, 29 Low. A
CycloneDX inventory generated from the exact 103 embedded runtime JARs had zero
findings; Trivy warned third-party SBOMs may be inaccurate. MySQL image
`sha256:33f341bb4280a492e81e481adfb539cfaf0f47e3874bdf8f28f3fcb8fc13fd9a`
had 2 Critical, 66 High, 61 Medium, 8 Low, 1 Unknown; the Criticals are
CVE-2026-144304 (`certifi`) and CVE-2025-68121 (`stdlib`). Against the prior
recorded scan of the same digest, Critical count remained 2, High increased
35→66, Medium remained 61, Low 7→8, Unknown 6→1. Nginx image
`sha256:4e1344beeb5325f610d40944e24a9cdfda2854969343779710cd8bfab9b5b09b`
had 3 High and 1 Medium. No suppression was used; SD-04 and public-release
security clearance remain blocked. Exact reports and DB metadata are preserved
under `/tmp/queuenexus-prompt35g/35g-final/security/`.

The required comprehensive migrated-row comparison remains unverified: the
verified protected V13 backup and original-row digest artifacts were not present
in the available checkpoint evidence. Synthetic populated V17→V18 tests and
aggregate historical checks do not replace that proof. The persistent
acceptance app, ingress and MySQL containers remain stopped and unchanged; no
claim of health is made. Tenant staff provisioning replay was inspected:
replaying after the provisioned account password changes returns the controlled
IDEMPOTENCY_KEY_CONFLICT because the current BCrypt check no longer matches.
It persists no password or password-derived fingerprint and creates no second
effect; its limitation remains under the established tenant provisioning
contract, pending owner disposition if SA-D41 is intended to extend to this
operation. Browser/accessibility acceptance, live Gmail delivery, formal later
stages and persistent activation approval remain open.

Verdict: S06_35G_VERIFICATION_PARTIAL.

The 140 Failsafe tests came from BookingIT (90), FoundationIT (14),
TenantCustomerIT (25), PublicEnquiryHttpIT (6), and the platform authentication,
bootstrap, two-tenant configuration workflow, V18 managed-upgrade and V18
fresh-upgrade suites (one each). This ties the final totals to the existing
acceptance inventory without double-counting the earlier focused runs.

## Prompt 35G.1 · Targeted closure investigation

The 35G checkpoint was verified. The protected historical V13 dump and original-row digests were not found in surviving project-specific checkpoint locations. Historical V1–V13 restore evidence exists, but cannot prove a complete row comparison. The stopped acceptance volume is a possible acquisition source only after separate owner authorization and source/version verification. Tenant staff provisioning replay conflicts after password change; SA-D41 and the 35D instruction to preserve legacy replay require owner clarification, including historical outcomes. SD-04 still blocks public release; no persistent resource was touched. Full findings: `/tmp/queuenexus-prompt35g1/investigation.txt`.

## Prompt 35G.2 · Replacement baseline acquisition

SA-D52–SA-D56 were recorded. A task-owned acquisition container mounted the
stopped acceptance MySQL volume read-only, created a protected tar and restored
it into an isolated disposable volume. Tar comparison against the copy passed.
The copied MySQL 8.4.13 server ran with networking disabled and reported
successful V1–V13 history, 36 tables, one establishment and the approved legacy
identity. Before any migration, canonical row-multiset SHA-256 evidence was
created for 35 business tables (316 rows). The acquired baseline does not prove
identity with the missing historic backup. The copied server is stopped; the
protected archive and copied volume are retained for continuation. No migration,
HMAC implementation or final verification was completed in this checkpoint.
The persistent acceptance database and volume were not modified.

## Prompt 35G.2.1 · Migration and tenant replay continuation

The approved replacement V13 copy was upgraded through V18 using the prior
verified candidate and approved mapping. All 35 original business-table row
multisets matched on their original columns (316 original rows), 33 original
tables with tenant ownership had no mismatches, 75 foreign-key orphan checks
and CHECK TABLE on 42 tables passed. Flyway reported 18 successful versions,
the exact mapping matched and the application restarted against V18. This
compares the acquired replacement baseline; historical dump equivalence is not
claimed. A synthetic schema-limited database user was added only to the copy.

Tenant provisioning now uses a domain-separated HMAC in the existing 32-byte
fingerprint and a version/key identifier in its private safe-result envelope.
Historical outcomes use their prior password check. Focused tests passed three
HMAC unit tests and one real-MySQL provisioning test, including replay after
password change, changed request, missing key, unknown version and legacy replay.
The final clean verification passed 58 unit and 140 real-MySQL integration tests
with zero failures/errors/skips; coverage was 92.11% line and 71.98% branch
overall, policy+queue 96.99% and 81.61%. Prior 24 canonical replay outputs
remain applicable because queue/policy code and runtime dependencies did not
change. A subsequent focused real-MySQL case verified two concurrent same-key tenant
provisioning requests produced one account and audit event. Injected rollback
and the complete cross-tenant/authority matrix for this new path remain unverified.

The inactive image `queuenexus:prompt35g21-candidate` is
`sha256:a508af0b66834225474cc81798209b14fb93ba91286e6ef6c5a09ef8ab40accb`;
JAR SHA-256 `24ac886e7c9a60133ff52819431005cc1247a8dbb539893f809b4c1661ba4510`.
Against the migrated copy, readiness, liveness and tenant staff login returned
200 before and after restart; Flyway validated 18 versions. Exact image Trivy
scan reported 3 High, 165 Medium, 29 Low OS findings and no Java findings.
Unchanged MySQL/Nginx scan evidence remains applicable; SD-04 public release
remains blocked by the two MySQL Criticals. Persistent acceptance resources
were not changed. Comprehensive browser/accessibility and live Gmail checks
remain pending. Verdict: S06_35G_VERIFICATION_PARTIAL.

## Prompt 35G.2.2 · Focused provisioning closure

A focused real-MySQL tenant HTTP test passed with zero failures/errors/skips.
It injected audit persistence failure after account and role insertion and
verified rollback, then retried successfully; exercised a second tenant with
the same operation key; revoked staff permission and tenant ceiling, disabled
the actor, and verified replay denial; checked response, audit and captured
logs for synthetic password, HMAC key, digest and private outcome exposure;
and exercised expiry and authorized retention. An expired outcome replays
while retained under the existing tenant outcome contract; after cleanup the
identical provisioning request conflicts on the existing username and leaves
the password and audit unchanged. The new test is additional to, and not
counted in, the prior 58-unit/140-integration full run. Production build inputs
remain byte-identical to the image build input; prior full verification,
coverage, replay, isolated smoke and exact-image scan are reused. Build-level
verification is ready for owner finalization; Stage 4 browser/accessibility,
live Gmail, public-release security disposition, formal stage exit review and
persistent activation remain pending. MySQL Criticals continue to block public
release under SD-04. Verdict: S06_35G_READY_FOR_BUILD_FINALIZATION.

## Prompt 36 · Formal Build finalization review

Verified the Prompt 35G.2.2 checkpoint, 119 inherited paths, branch/HEAD/tree,
empty index and inactive candidate image identity. Production inputs still
match the tested build manifest. Prior evidence remains applicable: 58 unit and
140 real-MySQL integration tests passed with zero failures/errors/skips; overall
coverage 92.11% line/71.98% branch, policy+queue 96.99%/81.61%; 24 canonical
replay outputs; acquired V13 replacement baseline original-column row-multiset
comparison across 35 tables/316 rows, V18 migration and restart; focused
provisioning verification; inactive image smoke and exact-image scan. The
acquired baseline is not represented as the unavailable historical backup.

The tenant outcome expiry review found a 30-day cleanup eligibility rule and
separate access-time expiry for tracking and credential delivery; the explicit
immediate expired-key rule belongs to platform outcomes under SA-D44. A retained
tenant outcome may replay with current authority and available historical HMAC
key; after cleanup the same provisioning request conflicts with existing
username without password mutation. No broader post-cleanup key guarantee is
claimed.

The earlier 35G.2.2 Build readiness verdict did not reconcile the SaaS delivery
baseline's required responsive/browser/staff checks against candidate-era
evidence. The verified evidence includes a homepage browser smoke and HTTP and
template checks; representative client and staff browser checks against the
final candidate remain unverified. Comprehensive browser/accessibility testing
remains separately assigned to Stage 4. Thus Stage 3 Build signoff is blocked
pending the required minimum browser evidence or an explicit owner-approved
revision of that Build gate. No production or test code was changed and no
application test, migration, scan or candidate build was repeated.

The two MySQL Critical findings continue to block public release under SD-04;
SD-06–SD-10, live Gmail delivery, comprehensive browser/accessibility, formal
Test/Review/Document/Ship/Automate and persistent activation approval remain
open. Formal Stage 3 completion remains the owner's decision.

Verdict: STAGE_03_BUILD_FINALIZATION_BLOCKED.

## Prompt 36.1 · Minimum Build browser gate attempt

The inherited manifest, evidence and checkpoint hashes and all candidate paths
verified. The inactive image ID remained
`sha256:a508af0b66834225474cc81798209b14fb93ba91286e6ef6c5a09ef8ab40accb`;
its copied embedded JAR SHA-256 matched
`24ac886e7c9a60133ff52819431005cc1247a8dbb539893f809b4c1661ba4510`.
A task-only stopped image-inspection container was removed after hashing.

Chrome 151.0.7922.108 is installed, but browser inventory and an attempted
blank in-app browser tab both returned `The browser access host is unavailable`.
No interactive rendered session could be established. Therefore the requested
time-window and sequence customer booking/receipt/status workflows, staff
login/check-in/dispatch/start/complete/logout, desktop and mobile rendering,
console checks and sanitized screenshots were not run. SAAS-AC-22 specifies
360/768/desktop; no viewport result is claimed. No isolated deployment was
started because the required browser surface could not be reached. The existing
58-unit/140-integration suite, coverage, replay, acquired V13 row preservation,
provisioning checks and candidate scan remain historical applicable evidence.

The persistent acceptance app, ingress and MySQL containers remain stopped;
no persistent environment data or candidate activation was changed. Stage 4
comprehensive browser/accessibility, live Gmail and public-release security
gates remain open. Verdict: STAGE_03_BUILD_FINALIZATION_BLOCKED.

### Prompt 36.2 · Minimum browser gate closure

The isolated browser run covered both customer booking modes and authorized status, staff authentication, walk-in admission, reservation check-in, Call Next, service start/completion and logout. Chrome 151 showed usable customer/reception views at 360/768/1280 px, no horizontal overflow, zero monitored console errors and visible keyboard focus. A missing reception receipt fragment was corrected; focused real-MySQL test 1/1 passed. New inactive image ID `sha256:a870bb65d763b08a4dc916d3938ae2d46c5c51d3741815ec15b28232b0b5a47c` and embedded JAR SHA-256 `ad6ce9a27f13483c5257d6a0a80999217a855c14ce47f631502a521c15c5170e`. Six base layers and 104 runtime libraries match the prior scanned candidate; the exact rebuilt image was scanned with pinned Trivy 0.77.0 (0 Critical, 3 High, 165 Medium, 29 Low OS findings). The prior 58 unit/140 integration, coverage, 24 replay, row preservation and scan findings remain reused evidence, not newly executed results. Original acceptance containers remained stopped and untouched. Minimum Stage 3 browser requirement is closed for owner review; formal Stage 3 completion is not declared. Stage 4 accessibility/browser, live Gmail, SD-04 and activation remain open.
