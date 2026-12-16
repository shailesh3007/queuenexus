# Codex usage · S00

On December 4, 2026, Codex inspected Git, AGENTS.md, the approved backlog/design and environment, read the actual remote reference, and created the S00 branch. It used shell, file edits, official compatibility references, Maven and MySQL commands, and loopback HTTP probes. Exact model identifier is unverified. [Official Prompt 10](CODEX_PROMPTS.md)

- Used `git ls-remote --exit-code origin refs/heads/main`, Git inspection and SHA-256 checks. Confirmed the published Stage 2 hash and preserved unrelated IDE files.
- Inspected OS, default/JDK 21 runtime and compiler, Maven, Docker CLI, Compose, MySQL binaries, sockets and free space. Both local Docker daemon checks failed. Queried official GitHub Action refs for immutable CI pins. Verified Maven 3.9.14 distribution using published SHA-512 and pinned SHA-256 for the wrapper. The wrapper archive matched Central's available checksum.
- Created `pom.xml`, wrapper scripts, Java source in `src/main/java/io/queuenexus`, profiles/templates/Flyway migration under `src/main/resources`, unit/integration tests under `src/test/java`, Docker and Compose configuration, environment example, CI and documentation. No S01 application operations were added.
- Ran `./mvnw --version`, `./mvnw -B -ntp test` and `./mvnw -B -ntp clean verify`. The final run explicitly used a freshly created schema in isolated MySQL 8.0.46. During development a grant test fixture mixed JDBC role updates with already-managed JPA state. The fixture changed to use JPA-owned staff roles and JDBC grants, and the fresh-schema rerun passed all 13 tests.
- Ran the packaged JAR, exercised loopback pages, bundled stylesheet, sign-in/redirect, admin configuration, restart, production cookie flags and database outage probes, and stopped only task-owned processes. Ran `docker compose --env-file .env.example config --quiet` without starting containers. No remote CI, benchmark, deployment or later-slice verification was executed.

Completion evidence is in the [stage summary](STAGE_SUMMARY.md). No S00 files were staged, committed or pushed.

Final review ran `git diff --check`, wrapper shell syntax validation, Compose configuration parsing, common secret-pattern screening, changed Markdown link checks, exact prompt comparison, PDF checksum and index checks, and confirmed the temporary MySQL PID file was gone. The final working change set was 8 tracked modifications and 43 new files. There were no staged changes. The secret-pattern screen is not a security audit.

## Official Prompt 11 · December 4, 2026

- Used repository and Git inspection, shell execution, source edits, Maven, Docker Desktop and Compose through the approved execution path. Recorded the verbatim user prompt from the local session and compared it with the Markdown evidence. The exact model identifier was unavailable.
- Ran `java -version`, `javac -version`, `./mvnw --version`, `docker context ls`, `docker version`, `docker info`, and an inventory of container names and ports. The sandbox rejected the Desktop socket connection. The approved path reached Docker Desktop. The owner had already run the successful `hello-world` check.
- Ran `./mvnw -B -ntp test` and attempted `./mvnw -B -ntp clean verify` with the three `QUEUENEXUS_IT_DB_*` overrides unset. The initial container run reported 3 successful unit tests, then 10 integration-context errors after the Ryuk pull repeatedly made no progress for 30 seconds and exhausted Testcontainers' wait. Ran `docker pull testcontainers/ryuk:0.12.0`, inspected the official manifest, retried its official amd64 digest, and ran `docker pull mysql:8.4.13`. Both required tags downloaded.
- Ran `docker compose --env-file .env.example config --quiet` and `docker compose -p queuenexus-p11 --env-file .env.example build`. Initial builds failed Maven Wrapper ZIP checksum validation because the builder selected the tarball without `unzip`. Preserved the checksum and added `unzip` to the builder stage. The final outcomes appear in the stage summary.
- Inspected Surefire, Failsafe and JaCoCo XML. Ran the isolated Compose smoke against ephemeral loopback ports and generated synthetic credentials using a temporary Python driver with HTTP and SQL assertions. The driver ran Compose `config`, `up`, `ps`, `port`, `logs`, `exec`, `restart app`, `up --force-recreate app`, `stop mysql`, `start mysql` and `down`. Captured sanitized status, version and persistence evidence. The project volume was preserved.
- Compared the Docker and host JARs using SHA-256 and ZIP entry inspection. Their contents matched, but the first host build used IST and emitted different ZIP timestamp metadata. Reran the full container-backed Maven verification with `TZ=UTC`. Both JARs then matched byte for byte at SHA-256 `ef04d162368af0b8f70bf9fe8dde601536f9db50712002d1f75da8aebf8c10a5`.

## Official Prompt 12 · December 4, 2026

- The owner accepted Prompt 11 and authorized final S00 review, one commit, feature-branch publication and read-only remote CI verification. Recorded and compared the verbatim Prompt 12 body against the local session. The exact model identifier was unavailable.
- Used Git inspection and `git ls-remote --heads origin` for the approved main and feature refs. Reviewed source, migrations, current-authority checks, test reports, dependency tree and packaged JAR, Compose and CI. Fetched the pinned Actions metadata from official repositories and consulted upstream compatibility and advisory documentation.
- Ran the Java 21 Maven Wrapper's full verification lifecycle against Docker Desktop and separately exercised a populated V1-to-V2 upgrade on temporary MySQL. Reviewed Surefire, Failsafe and JaCoCo XML. See the stage summary for actual results.
- Held staging, the commit and the push after confirming the JDBC driver advisory. Remote CI could not be observed for an unpublished commit.

## Official Prompt 12A · December 4, 2026

- Recorded and compared the verbatim owner-approved SEC-01 prompt. Used repository and Git inspection, primary advisory and release-note lookup, Maven effective POM and dependency-tree comparison, the Java 21 wrapper, Docker Desktop, and archive and image inspection. Exact model identifier and measured effort were unavailable.
- Ran `help:effective-pom` and `dependency:tree` before and after the override. Ran `clean verify` on the mandatory Testcontainers path with UTC and without the native DB overrides. Read Surefire, Failsafe and JaCoCo reports, inspected the host JAR inventory, and compared its SHA-256 with a checksum computed inside the rebuilt image.
- Ran Docker manifest inspection for the configured MySQL tag and the vendor's patch tag. Checked package ownership and versions of the actual server and client binaries. The patch alias explained the 8.4.13 SQL version string.
- The isolated Compose build passed. A follow-up image copy stalled at 32 MiB during a Docker Desktop VM routing failure. Verified HTTP 500 from the Desktop API, inspected its backend logs, and terminated the task-owned copy client. The command's cleanup removed the temporary credential directory. The unavailable API prevented confirming removal of the stopped extraction container. Compose startup and later operational checks remain pending.

## Official Prompt 12A.1 · December 5, 2026

- The owner reproduced the original HTTP 500, restarted Docker Desktop with `systemctl --user restart docker-desktop`, checked the image and prior volumes, removed the stopped extraction container, and ran `hello-world`. These were owner actions. The original failure's root cause remains undiagnosed.
- Used Git and filesystem inspection, official advisory and image metadata review, Maven effective POM and tree, Surefire, Failsafe and JaCoCo, and Docker Desktop through the approved execution path. Copied and verified the verbatim Prompt 12A.1 body. The exact model identifier and measured effort were unavailable.
- Ran fresh `TZ=UTC ./mvnw -B -ntp clean verify` with Java 21, all three external integration overrides unset, and Ryuk enabled. Compared the new JAR's complete inventory and SHA-256 with the preserved image JAR checksum computed inside a short-lived container. Reused the prior image through a temporary Compose override with pulls disabled.
- The first isolated Compose run passed the populated migration. The smoke harness expected the root health endpoint to return only `status`, but it also returned the built-in `liveness` and `readiness` group names. The assertion was corrected to check scope and absence of component details. The first cleanup wrapper called an external command with the same name as a shell function. Both issues were in the temporary harness. Cleaned up the first project's containers and network explicitly and preserved its volume. Retried on another fresh volume.

## Official Prompt 12B · December 5, 2026

- The owner accepted Prompt 12A.1, closed SEC-01 local verification and authorized explicit allowlist staging, one S00 commit, normal feature-branch publication and exact-SHA CI observation. Recorded Prompt 12B verbatim. The exact model identifier and actual effort were unavailable.
- Independently read the approved origin's main and feature refs with `git ls-remote`. Main matched local Stage 2 and the feature ref was absent. Inspected the current source and the P0 traceability, official advisory and registry data, resolved Maven dependencies, archive inventory, and the Actions workflow. All three pinned action references resolved upstream.
- Ran Maven `help:effective-pom`, `dependency:tree` and `TZ=UTC ./mvnw -B -ntp clean verify` with Java 21, Docker Desktop and all three external integration database overrides unset. Reviewed test and coverage reports and checked JAR hashes in the host build and the preserved app image. Checked MySQL image provenance and package ownership. The populated upgrade and operational results are retained from Prompt 12A.1.
- Reviewed a 52-path pre-staging allowlist. The reviewed state contains S00 implementation, SEC-01, documentation and evidence. The index was empty at review. Commit, push and remote CI outcomes belong in the post-publication execution report.
- The initial staged whitespace check flagged the Windows Maven Wrapper's CRLF endings. Verified the full staged diff with the ordinary whitespace rules for all other files and with `cr-at-eol` for `mvnw.cmd`. The Windows wrapper bytes were preserved.

## Official Prompt 12C · December 5, 2026

- The owner approved temporary S00 CI deferral and stacked planning, with mandatory CI before integration. Recorded the verbatim prompt from the session. Used read-only Git refs, GitHub REST PR, run, job and annotation endpoints, and local inspection of committed implementation, reports and design documents. The exact model identifier and productive effort were unavailable.
- Verified PR #1, both failed pre-execution runs and their billing annotations. Preserved owner-reported billing/support details with attribution. Prepared the requirement-traceable schema, command, credentials, test and effort proposal in the planning tree.
- Retained existing local S00 evidence on the exact commit. No application code, migration, test source, CI, dependency, approved scope or delivery baseline changed. No tests reran. The five planning/evidence paths remain unstaged and uncommitted for carry-forward upon separate S01 authorization.

## Official Prompt 12D · December 5, 2026

- Recorded Prompt 12D verbatim and reconciled the approved owner decisions into the uncommitted S01 plan. Used read-only Git and remote refs, local source and design inspection, and arithmetic checks of capacity, work packages and calendar. The exact model identifier and actual productive effort were unavailable.
- Cross-checked S00 reuse against the transaction, clock, configuration, staff, template, Maven, Compose and real-MySQL test code. Estimated savings only in repeated presentation, fixture setup and evidence recopies. Left application, migrations, tests, dependency and hosting configuration untouched. No test or CI run was triggered.

## Official Prompt 13R · S00 repository reconciliation

- Recovered and recorded verbatim Prompts 12B.1, 12B.2 and 13R. Used local Git inspection and checksums, GitHub's read-only PR, commit, comparison, run-attempt, job and artifact metadata, and git ls-remote. The exact model identifier and reasoning effort were unavailable.
- Confirmed the PR #1 merge, revert and restoration timeline, exact tree equivalence, five successful verify jobs and report uploads. Attempted artifact and job log access and recorded the HTTP limitations. No workflow was rerun and no local tests were repeated.
- Fetched only the verified commit object with no ref mapping or FETCH_HEAD write. After checking that main was not checked out, validating the old-main and S00 ancestors, and reconfirming remote main, advanced local main by a compare-and-swap ref update. Verified all five pending file hashes before appending evidence. No branch switch, staging, commit, or push occurred.

## Official Prompt 14A · booking and secure customer authority

- Recovered the exact owner prompt from the available session message and checked the appended body. Inspected Git, local instructions, approved decisions and design contracts, S00 source, and operational evidence. Queried live GitHub refs read-only. The exact model identifier, reasoning effort and active human effort were unavailable.
- Created the authorized S01 branch at restored main after checking tree equality and the five pending file hashes, then verified the hashes again. Implemented and reviewed additive SQL, Java and local setup documentation. No dependency, workflow, V1 or V2 migration changed.
- Used Java 21, Maven Wrapper with Docker Desktop, real MySQL Testcontainers and Ryuk, Surefire, Failsafe and JaCoCo. Used isolated Compose resources, loopback HTTP, staff login, restart, database stop/start and archive inspection to verify the runnable artifact. A first integration run reached MySQL but could not create the audit failure trigger with the non-admin test user. Replaced that fixture with an isolated CHECK failure to exercise genuine database rollback. A later test compilation exposed ambiguous Java generic inference in a unit assertion. Assigned the result to a typed local variable and reran verification.
- Retained verified source and test activities separately from wait time, including the Maven build duration and Docker verification elapsed time shown in the stage summary. No remote CI run was initiated for the uncommitted changes.

## Official Prompt 14A.1 · Verification resumption

- Checked the 26 pending paths, recorded their entry hashes, compared live Git refs, and recorded the prompt verbatim. Used the shell, Git, Java, Maven Wrapper, real MySQL Testcontainers with Ryuk, JaCoCo XML, JDBC archive inspection, and sequential Docker Compose with loopback HTTP and isolated database queries. Exact deployed model and active human effort were unavailable.
- Independently confirmed the reported Docker recovery, then inspected labels and removed only the two stopped 14A containers and their empty network. Preserved all pre-existing images and volumes. The earlier HTTP 500 and root-cause limitation remain historical evidence.
- Reconciled P-06, the lifecycle, API, security matrix and S01-D02. Production application, schema and authorization code were unchanged. Extended integration assertions for operator denial, establishment scope, multi-role replay, revoked role replay and lack of private access with the public booking reference.

## Official Prompt 14B · Service lifecycle

- Inspected the pending 14A worktree, product baseline, policy, role matrix, lifecycle, locking, storage, API and tests. Independently queried GitHub refs. Captured all 26 entry paths with Git status and SHA-256 before source edits. Appended the supplied prompt, including the ending supplied in the chat beyond the local transcript cutoff.
- Used the shell, Git, Java 21, Maven Wrapper, Spring/JDBC, MySQL Testcontainers with Ryuk, Docker Desktop Compose, HTTP and SQL probes, artifact hashing and JaCoCo XML. Used deterministic domain input and integration clocks and actual runtime call grace. Exact deployed Codex model, reasoning effort and human active effort were unavailable.
- Extended the existing booking suite to preserve prior assertions and exercise populated upgrade, concurrency, audit faults, scope, durable replay and restart. Applied V4 only, without modifying V1–V3. Ran focused FIFO tests, then full Maven runs before Compose.

## Official Prompt 14C · Integrated browser interfaces

- The owner accepted the final 14B report and authorized local 14C implementation and verification. Inspected the 38 pending paths, recorded the entry manifest and live refs, and read the approved interfaces, authorization, delivery and test contracts. Recorded the supplied 40-section prompt, including the tail provided beyond the local transcript cutoff.
- Implemented Thymeleaf and local Bootstrap pages, a same-origin vanilla-JavaScript client, and scoped read projections over the verified booking and queue command services. Used the shell, Git, Java/Maven, real MySQL Testcontainers, reports, Docker Desktop and installed Chrome through its local DevTools protocol. No browser dependency was added. Exact model, reasoning setting and active human effort were unavailable.
- Actual browser execution identified the absence of a CSP connection directive. Added only same-origin connection permission, retaining local-only scripts, frame denial and existing CSRF controls. Reran the required Maven gate before image verification.
- The final Chrome run exercised real page actions, JavaScript, private receipts, same-key recovery after a lost response, a full call deadline, application restart, and isolated database outage and recovery. The browser harness needed a longer observation window for the original two-minute deadline. No timing rules changed. Removed temporary verification credentials and browser profiles after the run.

## Official Prompt 15 · Final engineering acceptance and publication review

- The owner authorized consolidated review and in-scope remediation on the existing S01 branch with four productive hours allocated. Reviewed source and contracts, captured the 55-path entry manifest and used read-only GitHub ref lookup. Recorded the supplied 43-section prompt. Exact model identifier, reasoning setting and active human effort were unavailable.
- Inspected the web security filters, P-05 status request budget, private page and REST adapters, MySQL state and command boundary, test source and disposable browser harness. Found missing HTML enforcement of the shared request budget and added a role-neutral cross-surface regression with real MySQL.
- Ran a focused Maven verification and then the clean full regression using Java 21, real MySQL Testcontainers and Ryuk. Used JaCoCo, archive comparison and local Docker and Chrome verification for the reviewed artifact.
- The final real Chrome/Compose run passed booking, scope, service and same-key replay journeys, and added exact restart snapshots and network capture of repeat-safe recovery after database outage. Compared the local and running JAR hashes and checked MySQL package provenance. Removed the task-owned containers, network, browser profile and verification credentials with baseline resources preserved.

## Official Prompt 16A · Controlled S01 publication and CI verification

- Inspected the repository and candidate, staged the exact approved 55 paths and created the S01 commit. Attempted the authorized feature push through Git. GitHub authentication was unavailable to the non-interactive Git process, so the commit remained local at this checkpoint. Verified remote refs and queried exact-SHA workflow metadata.
- Reported execution duration was approximately two minutes. CI polling wait was zero. Human productive effort was unmeasured.

## Official Prompt 16A.1 · Post-push verification

- After the owner's manual push, verified the remote branch, exact commit and tree, 55-path inventory, Actions run and artifact metadata through read-only Git and GitHub requests. Discovered the existing PR #6 merge. Raw logs and report archives were inaccessible through the available endpoints.
- Reported execution duration was approximately 75 seconds. CI polling wait was zero. Human productive effort was unmeasured.

## Owner-supplied archive inspection through ChatGPT

- The owner supplied the feature and integrated-main archives to ChatGPT for inspection and accepted its report. This was a ChatGPT inspection, separate from Codex usage. Codex reconciled public artifact metadata and did not open the supplied archive copies.

## Official Prompt 16B-R · Final reconciliation and local main synchronization

- Inspected the repository, publication fingerprints, exact-SHA CI and artifact digests, source, tests, and retained local JaCoCo XML. Fetched only remote main, switched to local main, fast-forwarded to the verified PR #6 merge and checked the final refs, working tree, index and research checksum.
- Reported verification and synchronization took approximately 70 seconds from initial preflight to final checks. CI polling wait was zero. Human productive effort was unmeasured.

## Official Prompt 16C · S01 evidence finalization

- Read repository instructions and approved evidence, used read-only Git and GitHub ref inspection, and appended only to the four approved Stage 03 Markdown documents. Checked the complete Git diff, unchanged original byte prefixes, file and manifest fingerprints, relative links, whitespace, and the empty index. No new product verification or CI run was needed for these documentation-only additions.
- Observed Codex wall-clock intervals were about 257 seconds from initial preflight through initial candidate verification setup and 35 seconds from the first resumed verification command to the final checkpoint. The full timer spanned 14627 seconds, including the between-turn pause. Final response generation was outside the measurement. Human productive effort was unmeasured. Current Codex version and model were not established in this execution.

## Official Prompt 17 · S02-A and S02-B

- Codex checked the local branch, commit, tree and empty index, traced approved scheduling rules into Java and Flyway, edited the single evaluator and transactional priority path, and ran Java 21 regressions with a local MySQL Testcontainers instance. An explicit test JVM agent resolved the sandbox's Mockito attach error. The MySQL runs exposed migration and establishment fixture assumptions, which were corrected before the final successful verification. No coverage measurement or GitHub verification is claimed.
- Codex appended the Stage 03 evidence and reviewed the final diff without staging. S01 publication and integration were owner operations. Human productive effort remains unmeasured.

## Official Prompt 18 · S02-C and S02-D

- Codex read the approved policy and transaction rules, extended the shared evaluator and MySQL command path, added V6 and the supervisor operations control, and ran offline Java 21 verification with real MySQL Testcontainers. The initial compile exposed a test constant reference and the initial MySQL run exposed a stale exact InnoDB table inventory. Codex corrected the assertions and reran verification. JavaScript syntax and the final working diff were also checked.
- Observed execution was approximately 12 minutes of wall time. Human productive effort remains unmeasured. Work stayed local and unstaged.

## Official Prompt 19 · Final S02 acceptance

- Codex reviewed the full local candidate and transaction entry points, added a real MySQL post-lock scheduling test, ran offline Java 21 clean Maven verification with Ryuk and JaCoCo, resolved the local Connector/J dependency, and drove Chrome DevTools against a task-owned Docker Compose environment. A stopped Maven run had no final result and was restarted. Browser harness retries corrected Chrome loopback navigation and the expected role-revocation response after session invalidation.
- Codex compared the local and container JAR hashes, inspected the container user and owner RPMs for the client and server binaries, checked local logs for configured fixture secrets, and removed only task-owned runtime resources. Observed execution was approximately 14 minutes of wall time. Human productive effort remains unmeasured. No GitHub request or publication operation was performed.

## Official Prompt 20 · Arrival implementation and verification

- Codex traced the approved arrival and quota rules, inspected the S02 baseline and local ancestry, extended the shared policy and coordinated transactions, and added staff API and interface controls. Offline Java 21 and real MySQL Testcontainers exercised new and regression cases. The early-call fault injection was narrowed to reject successful early assignments while preserving existing no-selection audit rows. The upgrade fixture constructed version-appropriate historical rows and verified preserved data and authorized replay after V7.
- JavaScript syntax, the final diff and all historical Stage 03 byte prefixes were checked. Observed execution was about 17 minutes of wall time. Human productive effort remains unmeasured. No GitHub access, staging or publication occurred.

## Official Prompt 21 · Recovery implementation and verification

- Codex traced the approved lifecycle and ED-14 gate, extended the pure policy and the existing coordinated transaction, added V8 and scoped staff/customer projections, and ran focused policy and clean Java 21 verification with real MySQL Testcontainers and Ryuk. The tests exercised the migrated schema, contention, audit failure and replay. JavaScript syntax and historical evidence prefixes were checked.
- Observed execution took about 15 minutes of wall time. Human productive effort remains unmeasured. Work stayed local and unstaged.

## Official Prompt 22 · Replacement and remedial implementation

- Codex traced P-02/P-04 and ED-14, separated category-credit reset from gate retention, added the linked lifecycle and scoped controls, and ran targeted Java 21 and real MySQL verification. The enforced predecessor foreign key exposed a legacy bulk-delete assumption in the test fixture. Codex corrected the fixture to delete children before parents and reran the clean and focused suites with the constraint intact.
- Codex checked JavaScript syntax, historical Stage 03 byte prefixes, and the final unstaged diff. Observed execution was about 15 minutes of wall time. Human productive effort remains unmeasured. GitHub and publication operations were outside this execution.

## Official Prompt 23 · S03 engineering acceptance

- Codex inspected local Git and approval records, reviewed the Java/JDBC, SQL and JavaScript paths, edited the receipt handler and early-call transaction, and extended the early-call MySQL regression. Codex ran Maven, JavaScript syntax checks, JaCoCo analysis, Docker rootless, Docker Compose and Chrome DevTools. It used separate synthetic fixture data for sequence booking and role tests, and captured exact mutation requests for restart replay without recording credentials in evidence.
- The replacement receipt test reproduced the unhandled Clear button on the pre-fix image. The corrected fresh Dockerfile image was used to verify clearing and the remaining durability tests. Rootless Docker initially failed to stop the MySQL process by signal. MySQL's TCP administration interface provided graceful shutdown and the service was restarted after the container exited. The outage browser probe observed 503 for readiness and mutation.
- Codex used a temporary Git object directory to generate and test the exact patch without staging. Publication remains owner-managed. Human productive effort was unmeasured. [Results and wall time](STAGE_SUMMARY.md#official-prompt-23--s03-final-engineering-acceptance)

## Official Prompt 24 · S04 disruption implementation and verification

- Codex inspected the approved decisions and coordinated mutations, implemented the Java/JDBC, Flyway and staff browser changes, and wrote MySQL concurrency, authorization, rollback, replay and lifecycle tests. It used Java 21 Maven, Testcontainers, Ryuk, JaCoCo, JavaScript syntax checks and Git working-tree inspection.
- A headless Chrome DevTools smoke drove the packaged app using task-owned Compose MySQL and synthetic accounts, including the disruption warning, capacity suspension, closure and release, held interruption after restore, supervisor resume and verified completion. The first full suite exposed the old exact nine-version migration assertion. Codex extended it for V10 and reran clean verification. [Results and effort](STAGE_SUMMARY.md#official-prompt-24--s04-counter-disruption-and-interruption)

## Official Prompt 25 · Corrections and session closure implementation

- Codex reviewed the approved lifecycle and authorization contracts, extended the Java/JDBC command paths and Flyway schema, added supervisor controls and focused regressions, and ran Java 21 Maven with real MySQL Testcontainers, Ryuk, JaCoCo, JavaScript syntax and Git checks. It corrected a V3 fixture that queried the modern session projection and moved audit fault injection ahead of successful events of the same kind.
- The IDE-bundled Chrome DevTools CLI drove the actual supervisor forms on a host-built JAR and isolated Compose MySQL. A stopped verification daemon and a loopback reset required recovery. The successful browser run used a fresh disposable database, a synthetic visit and an adjusted scheduled-end fixture. The approved default demo and the independent workflow skill were left untouched. [Results and effort](STAGE_SUMMARY.md#official-prompt-25--s04-supervisor-corrections-and-session-closure)

## Official Prompt 26 · Outage recovery and durability implementation

- Codex inspected local Git and approved requirements, implemented Java/JDBC, additive Flyway and browser changes, wrote real MySQL regressions, and ran Maven, Testcontainers, Ryuk, JaCoCo, Node syntax, and repository checks. It used an isolated rootless Docker daemon, MySQL Compose and the IDE-bundled Chrome DevTools CLI for synthetic browser and outage work. It performed a logical backup and restore in the Testcontainers fixture, using the packaged application separately for the browser checks.
- Earlier verification exposed fixture issues in the concurrency result assertion, audit fault-injection order and dump comparison ordering. Codex corrected the fixture and reran. The editor interruption stopped an in-flight clean run and local runtime. Codex recovered the isolated daemon and restarted verification. Human productive effort was unmeasured. [Results and effort](STAGE_SUMMARY.md#official-prompt-26--s04-offline-reconciliation-retention-and-durability)

## Official Prompt 27 · Integrated resilience acceptance

- Codex inspected the approved decisions, actual Java/JDBC and Flyway implementations, test specifications, and prior local evidence. It corrected hold release and retained-dispatch dependencies, added administrator capabilities, and ran Java 21 Maven, real MySQL Testcontainers, Ryuk, JaCoCo, Node and read-only Git checks.
- Codex used the IDE-bundled Chrome DevTools CLI with a throwaway profile, synthetic browser users and isolated Compose MySQL. It recovered task-owned resources after an IDE interruption and repeated verification. The exact candidate uses temporary Git objects and binary diff serialization without writing the index. No remote Git operation occurred. Human productive effort was unmeasured. [Acceptance record](STAGE_SUMMARY.md#official-prompt-27--s04-final-engineering-acceptance)

## Official Prompt 28 · Pure replay and scheduling regression

- Codex inspected the approved replay contract and the actual live scheduling, recovery, admission, disruption and session projections. It implemented versioned JSON input, a Java virtual-clock event queue, immutable canonical results and hand-verifiable JUnit fixtures. It reused the live ranking evaluator and extracted a shared recovery accounting transition. Strict priority is callable only by the replay adapter.
- Codex ran focused Java 21 replay and policy tests without starting Spring, MySQL or Docker. It used local Git inspection, Maven, JaCoCo and an isolated rootless Docker daemon for live MySQL Testcontainers regression verification. The owner retains publication control. Human productive effort was unmeasured. [Verification](STAGE_SUMMARY.md#official-prompt-28--s05-deterministic-replay-engine)

## Official Prompt 29 · Fixed suite execution

Codex implemented versioned synthetic fixtures, a standalone Java suite runner, and an independent event-ledger test. It executed all outcomes twice in separate Java processes with reversed scheduling of the scenario-policy matrix. It used local Java 21 Maven, Docker Testcontainers for live regressions, JaCoCo, Node syntax checks and read-only Git inspection. Canonical outputs and Maven logs live outside the repository. Human productive effort was unmeasured.

## Official Prompt 30 · Metrics and report verification

Codex reviewed the approved metric definitions, implemented and independently tested an event-ledger calculation, generated the comparison suite in separate Java processes, and checked package hashes and canonical replay identity. It used local Git inspection, Java 21 Maven, Testcontainers with MySQL and Ryuk, JaCoCo and a Node syntax check. Generated reports and Maven logs are outside Git. Human productive effort was unmeasured.

## Official Prompt 31 · Integrated S05 acceptance

Codex reviewed the implementation and approved contract, added two independent fairness measurement regressions, and reran the complete matrix and reports using separate Java processes with reversed order and US English and Turkish locales. A separate event reconstruction checked the reported P90, sample size, ordinary arrived-unserved count and completed visits. Docker Desktop's socket was absent, so the clean Maven verification used a task-scoped rootless daemon with cached real MySQL and Ryuk images. Human productive effort was unmeasured.

## Official Prompt 31A · Verification and publication evidence

Codex used local read-only Git inspection, Surefire and Failsafe XML and logs, JaCoCo counters, Node syntax validation, byte comparison of existing packaged replay artifacts, and Python for independent event statistics and candidate fingerprinting. The Prompt 31 clean verification used Java 21, Maven and Testcontainers on isolated rootless Docker, including real MySQL and Ryuk. Prompt 31A reused the successful run and historical S01–S04 browser and operational evidence with its original limitations. Prompt 31A ran no new live application, browser or MySQL checks. The final fingerprint was regenerated independently and verified without staging.

## Official Prompt 32 · Local security review and verification

Codex inspected repository policy, source, configuration, tests and local Git history. It queried vendor advisories and public OSV using resolved Maven package coordinates only, inspected Maven and JAR inventories, and ran Java 21 Maven, real MySQL Testcontainers with Ryuk, JaCoCo, Node syntax validation, standalone replay and Chrome DevTools against local synthetic HTTPS. Logs and scan responses were saved outside Git. The editor interruption required restarting the isolated rootless Docker daemon and restarting clean verification. Human productive effort was unmeasured.

## Prompt 32A · Final-candidate verification

Codex used the existing Docker Desktop daemon for sequential Java 21 Maven and headless Chrome checks. It read Surefire, Failsafe and JaCoCo reports, compared the rebuilt JAR with the preserved Prompt 32 replay package, checked JavaScript syntax, and compared pre-run and post-run container inventories. The browser harness used disposable MySQL, synthetic credentials and a loopback TLS certificate. The first browser attempt and the successful rerun are preserved in the local evidence directory.

## Official Prompt 33 · Production packaging and deployment preparation

Codex inspected the approved S06 decisions, release evidence, requirements, acceptance criteria, Docker and Compose files, and operational guidance. It added digest-pinned Java 21 image bases, external config-tree secrets, a separate production Compose topology, an Nginx HTTPS boundary, and a deployment runbook. It built the linux/amd64 application image with Docker Buildx on the existing Docker Desktop daemon, checked its identity and packaged libraries, validated Compose, and attempted Docker Scout scanning. Scout 1.28.0 required Docker account sign-in before analysis. The image scan gate remains incomplete. Maven, Docker deployment and headless Chrome verification ran sequentially. Browser checks covered production-profile sign-in, role limits, CSRF, anonymous booking, credential delivery, cache and cookie controls, restricted health endpoints and logout. Container health, port/network isolation, body-size rejection, forwarded-header spoofing, restart durability, memory and cleanup were inspected. The CUA browser host was unavailable, so the existing task-local headless Chrome/CDP harness ran the local browser checks. Available model identities were gpt-6-luna before the interruption and gpt-6-sol on resumption. Human effort is unmeasured.

## Official Prompt 33A · Exact-image assessment

Codex used read-only Git and repository/source inspection, Docker Desktop image inspection/export, the official digest-pinned Trivy 0.77.0 container, current Trivy OS and Java databases, `jq` summaries, the preserved Prompt 32 Maven OSV responses, and a fresh OSV API query for three Tomcat 10.1.63 coordinates. It used web research against Spring's advisories, GitHub's reviewed advisories, Spring Boot's requirements and the official migration guide. App, MySQL and Nginx scans ran sequentially with task-only, capped scanner containers. Trivy image mode did not identify the nested Spring Boot JAR; a rootfs scan of 76 libraries extracted from the byte-verified image JAR identified 73 coordinates and four packaged-library matches. The three Tomcat JARs absent from its inventory had no fresh OSV match. Scanner failures caused by too-small temporary filesystems and an analysis timeout are preserved as failed attempts; no findings were suppressed. No new Maven, browser, database or public-deployment test was run because source and dependencies were unchanged. The available model identity for this resumption was gpt-6-sol. Human productive effort remains unmeasured.

## Official Prompt 33B · Framework migration execution

Codex used repository/Git and approved-document inspection, authoritative Spring documentation and advisory browsing, Maven dependency tree/effective POM analysis, strict-checksum Maven resolution, source edits, Java 21 compilation and complete offline Maven verification, Surefire/Failsafe XML and JaCoCo inspection, separate-JVM deterministic replay comparison, Docker Desktop Buildx and isolated Compose, a synthetic headless Chrome/CDP harness, official digest-pinned Trivy 0.77.0 with fresh OS/Java databases, an OSV batch query of all 99 packaged Maven coordinates, `jq` report review and SHA-256 identity checks. No subagent, external application connector, remote CI or public endpoint was used. Human productive effort is unmeasured; the developer context identified GPT-6 but did not expose a more precise runtime model identifier.

Key commands and exact argument-bearing scripts are preserved in `/tmp/queuenexus-prompt33b/`: `TZ=UTC mvn -C -B -ntp -DskipTests test-compile` for initial dependency resolution, `TZ=UTC mvn -C -B -ntp -DskipTests package` for the packaging plugin, `TZ=UTC mvn -o -B -ntp clean verify` via `maven-monitored.sh`, `docker --context desktop-linux buildx build --platform linux/amd64 --progress=plain --load --tag queuenexus:prompt33b-candidate .` via `build-monitored.sh`, `replay-check.sh`, `deploy-local.sh`, `browser-run.sh`, `post-browser.sh`, `scan-application.sh`, the Trivy JSON/metadata and OSV request/response. `TZ=UTC mvn -C -B -ntp help:effective-pom -Doutput=/tmp/queuenexus-prompt33b/effective-pom-after.xml` succeeded after an offline attempt found the Boot 4 help plugin missing from cache. The initial full Maven run found three session-fixation assertions failing; the existing assertions were kept, explicit session rotation was added, the focused and full suites then passed. The first two local fixture runs failed database authentication because the `local` profile did not import the production config tree; a newline-only retry did not solve it. Supplying `SPRING_CONFIG_IMPORT=optional:configtree:/run/secrets/` to the disposable seed corrected the fixture. The production-profile stack and browser checks then passed. All failed logs remain private evidence.

## Official Prompt 33C · Candidate assessment stopped at policy boundary

Codex used read-only Git/repository inspection, official MySQL and Oracle documentation browsing, the existing Docker Desktop daemon, immutable registry manifest inspection, digest-pinned image pulls, exact image export, official pinned Trivy 0.77.0 with a current vulnerability DB, `jq` analysis and private evidence checksums. The local command scripts `scan-mysql-candidate.sh` and `scan-oracle-candidate.sh` preserve the exact exports, scanner options, resource limits and memory monitor. The Docker Library 8.4.13.1 candidate retained two Critical findings. Oracle's supported OCR 8.4.13.1 candidate removed those two matches but had 88 High rows with reported fixes. SD-04 requires remediation or individual approval; neither was available. Codex stopped without changing Dockerfile, Compose, test image, application source or dependencies, and did not run Maven, restore, replay, browser or Java/Nginx image scans. This is a failed remediation checkpoint, not a passing integrated scan. No new daemon, public endpoint, subagent, external app connector or remote CI was used. The developer context identifies GPT-6 but no more precise runtime model identifier; human productive effort is unmeasured.

## Official Prompt 33C-A · Focused applicability and delivery assessment

Codex used local read-only Git, file, image and Docker Desktop inventory inspection; `jq` over preserved Prompt 33A/B/C Trivy and OSV outputs; `rg` over Compose, runbook, CI, requirements, backlog and test strategy; SHA-256 checks; and authoritative web sources for the certifi and Go advisories, gosu source/security policy and MySQL startup path. A network-isolated, disposable image inspection confirmed installed `gosu` and `mysqlsh`. One read-only Docker inventory call failed under sandbox socket permissions; the same command succeeded with approved escalation. No image was changed or pulled, and no fresh scan, Maven, replay, browser, MySQL restore, public endpoint, remote CI, subagent or external application connector was run. Exact original scan rows are preserved at `/tmp/queuenexus-prompt33ca/all-finding-rows.tsv`, with command/limitation notes in the same private directory. The developer context identifies GPT-6, without a more precise runtime model identifier. Human productive effort is unmeasured.

## Official Prompt 33D · Local engineering verification

Codex used local Git/diff and approved-document review, a private tracked/untracked snapshot, Java 21 offline Maven with Testcontainers on the existing Docker Desktop daemon, Surefire/Failsafe XML and JaCoCo inspection, the established separate-JVM replay scripts, SHA-256 and byte comparison of the image-extracted JAR, task-scoped Compose, the existing headless Chrome/CDP browser harness, a protected `mysqldump`/isolated database restore, a temporary Java application probe for encrypted-delivery readability, pinned Nginx `-t`, official digest-pinned Trivy 0.77.0 with newly downloaded OS/Java databases, and a current OSV querybatch for 99 packaged Maven coordinates. Resource-intensive phases ran sequentially with 3 GiB stop monitoring and task-only cleanup traps. No subagent, external app connector, public endpoint, remote CI or Git integration was used. The developer context identifies GPT-6, without a more precise runtime model identifier. Human effort is unmeasured.

Exact arguments and outputs are in `/tmp/queuenexus-prompt33d/`: `maven-monitored.sh` (`TZ=UTC mvn -o -B -ntp clean verify`), `replay-check.sh`, `image-verify.sh`, `local-stack-check.sh` and its deploy/browser/restart/restore scripts, `restart-boundary-check.sh`, `nginx-config-check.sh`, and `scan-current.sh` (`image --input` and extracted-library `rootfs` with no severity filters). OSV used `curl --fail --silent --show-error --max-time 60 -H 'Content-Type: application/json' --data-binary @/tmp/queuenexus-prompt33d/runtime-osv-query.json https://api.osv.dev/v1/querybatch -o /tmp/queuenexus-prompt33d/runtime-osv-response.json`. A separate build-base digest was unavailable for local `image inspect`; exact app and release image IDs were verified. The first Compose run failed because Docker Desktop could not bind-mount `/tmp` secrets and was cleaned; task-only workspace mounts resolved it. Immediate post-restart probes returned 502; a focused wait verified recovery and redirect integrity. Failures and corrections remain in private evidence.

## Official Prompt 34 · Private persistent local acceptance

Codex verified the exact requested branch/HEAD/tree and clean worktree/index, inspected approved deployment/bootstrap sources, host RAM/swap/disk and Docker Desktop inventory/context, port availability, existing image/JAR identities and Compose configuration. Existing Docker Desktop had been stopped; `docker desktop start` started that existing daemon. It did not create another daemon. A protected owner directory was created outside the repository. OpenSSL generated random local-only secrets and a self-signed localhost certificate. Compose ran as the named `queuenexus-local-acceptance` project with existing pinned images. The app's supported local bootstrap ran as a one-off container and was removed; staff account provisioning for the remaining roles used the authenticated admin API with CSRF and idempotency. A read-only curl smoke check used `--cacert`, not disabled certificate validation. The browser access host was unavailable (`cua.getState` inventory error); actual owner browser acceptance remains pending. No Maven suite, full browser suite or source build was run because the candidate was byte-identical to Prompt 33D.

Commands executed included `docker desktop status/start`, `docker --context desktop-linux compose ... config --quiet`, `... up -d --wait`, project-scoped `ps`, `image inspect`, `stats --no-stream`, `inspect`, and `curl --cacert ...` checks for `/`, `/book`, `/staff/login` and `/actuator/env`. Temporary helper scripts `/tmp/create-local-acceptance-config.sh`, `/tmp/seed-local-acceptance.sh` and `/tmp/provision-local-staff.py` used only protected local paths and were not added to Git. Private credentials are not reproduced here. At final resource sample Docker Desktop showed ~5.9 GiB host available, 605 MiB swap used, 261 GiB free disk, and app/MySQL/Nginx usage of about 410/598/19 MiB. The task-only acceptance stack remains running by design. The complete Prompt 34 wall-clock interval was not captured reliably; the stack had been healthy about 6 minutes at its final resource check. Human effort is unmeasured. The developer context identifies GPT-6, without a more precise runtime model identifier.

### Focused smoke check follow-up

A protected-script HTTPS smoke used the local certificate and private receptionist account. Landing, booking, staff login, JavaScript asset, and readiness endpoints returned 200. Reception access returned 200; receptionist access to `/staff/admin` returned 403. An administrative POST without a CSRF token returned 403. A random private booking lookup without credentials returned 401 with `Cache-Control: no-store, private`. The session cookie was Secure, HttpOnly and SameSite; HSTS, Content-Security-Policy, Referrer-Policy and X-Content-Type-Options were present. These checks do not constitute the previous 17-case browser suite or owner manual acceptance.

The first `MAX(version)` SQL query returned `9` because Flyway's version column is textual and lexicographic maximum orders `9` above `13`. I inspected the full successful history ordered by `installed_rank`; it contains each version 1 through 13 exactly once, latest V13. Bootstrap counts were one establishment, two services, two counters and 14 sessions.

Final closeout sample after the last smoke run: 5.7 GiB available host RAM, 815 MiB swap used, and task container use approximately 422 MiB app, 598 MiB MySQL, 19 MiB Nginx; all three remained healthy and Nginx remained on `127.0.0.1:18473`.

## Prompt 34C · Focused verification and candidate build

Baseline verified at branch `feature/s06-local-acceptance`, HEAD `8398e135132ecca6d5946e9828adcb73a3b3a1b5`, tree `b477f0bab5c7eda64f009479fa5ea73ae1cb2e04`; inherited Prompt 34 docs were preserved and the Git index remained empty. Read-only application-database inspection reported one context and two active unclaimed bookings, service/date aggregates were Registration and Collection on 2026-12-15, and the active cap override was not set in the production runtime (default 3). No customer identifiers or credentials were retained. The browser correlation could not be tied to that context.

Commands included `free -h`, `df -h .`, Java 21 version, Docker Desktop context/health/stats/image inspection, and a read-only MySQL aggregate query for total contexts plus active confirmed reservation counts grouped by service/business date/status; no identifiers were selected. A container shell check reported the active-limit environment override as unset without printing values. Other commands: `node --check src/main/resources/static/assets/journey.js`; focused `TZ=UTC ./mvnw -o -B -ntp -Dtest=ApiProblemsTest,StaffSessionFilterTest '-Dit.test=BookingIT#bookingApiReturnsDistinctDuplicateCodeAndLogsMatchingCorrelation+cancelledAndClaimedReservationsReleaseUnclaimedContextCapacity' verify`; final `TZ=UTC ./mvnw -o -B -ntp clean verify`; `docker --context desktop-linux build --memory=1536m --memory-swap=1536m --pull=false --tag queuenexus:prompt34c-candidate .`; candidate `java -version`; image inspect/create/copy/remove for JAR identity. Initial test attempts exposed a `StaffSessionFilterTest` mock signature compile error, a direct ProblemDetail test missing Spring's ProblemDetail Jackson mixin, an existing replacement-flow code expectation, and a test helper overload typo. Each was corrected without weakening behavior/assertions; final verification and the affected cap test passed. Dockerfile build and JRE digests are recorded in source; JDK base digest was verified from build output but its base image ID was not separately inspectable under a local tag. No Docker resources other than the named temporary JAR-inspection container and Testcontainers-owned isolated test containers were removed.

Prompt 34C evidence is held privately in `/tmp/queuenexus-prompt34c/`; Maven output is `maven-full.log`. `SHA256SUMS` covers the Maven log, candidate JAR and JaCoCo CSV; `candidate-files.sha256` fingerprints the 18 intended changed paths. The candidate image is local `linux/amd64`, ID `sha256:9691367a079fe64eeadc014201f9817f484593fc63112dbb4a21037d5e79aaa8`, user `10001:10001`, with no registry digest. The image-contained JAR and `target/queuenexus-0.1.0-SNAPSHOT.jar` both hash to `986a4ccf7d3c3ff4cec3447d9eb8b9a1d52fb9e3a8dbfd77c700cd07442bcbf5`. Current verified memory samples ranged from 4.4 to 6.4 GiB available, above the 3 GiB stop threshold; host disk remained 260 GiB free. Docker Desktop reports 3,761 MB total. The persistent owner stack remained healthy on its original image at `https://localhost:18473`; no DB writes or application switch were made. Measured phases: final Maven 2m15s; image build 1m44s; focused Maven checks included 31.8s, 22.6s and 6.5s. First timestamped Maven activity was 08:56:51 UTC and final verification/cleanup sampling was 09:34:27 UTC, an observed interval of 37m36s; preflight before the first timestamp is not included. Human effort is unmeasured. Actual tools used were shell/Maven, Docker Desktop, Node syntax check, and repository editing; developer context identifies GPT-6, no more precise runtime model ID available.

## Prompt 34C.1 · App-only activation evidence

Entry baseline was branch `feature/s06-local-acceptance`, HEAD `8398e135132ecca6d5946e9828adcb73a3b3a1b5`, tree `b477f0bab5c7eda64f009479fa5ea73ae1cb2e04`; inherited Prompt 34C changes were preserved and the Git index was empty. The 18-path manifest `/tmp/queuenexus-prompt34c/candidate-files.sha256` (SHA-256 `c6a2ffa0a049a486246b359ddea637051b7123ee451cb9f42b986c7eb6c24f94`) was checked before the runbook deployment record was appended; all entries matched at that point. The manifest's runbook entry now differs because the runbook records activation. `/tmp/queuenexus-prompt34c/SHA256SUMS` verified the accepted Maven log, candidate JAR and JaCoCo CSV.

Using the existing `desktop-linux` Docker Desktop context, the documented Compose override replaced only the app container. Candidate image ID/JAR hash matched. App container `2f826e6659d24bf7a17a6f558fc0309634d7bfecce17f32b1432947ae97e8653` is healthy as UID 10001. MySQL and Nginx container IDs/image IDs, `queuenexus-local-acceptance_mysql-data` volume inspect data, secret/TLS source paths, database aggregate output and Flyway V1–V13 history were unchanged. Reservation aggregate: one anonymized context, two confirmed active unclaimed records (Collection and Registration, 2026-12-15). HTTPS verified landing, booking, readiness, liveness and actual template asset paths returned 200; `/actuator/env` returned 404. The initial wrong asset URL probe returned 404 and was corrected after template inspection. Previous app image remains locally available. No Maven suite was rerun, no owner booking was modified, and the stack remains healthy at `https://localhost:18473`.

First Docker status probe was denied access to the Docker Desktop socket in the workspace sandbox; an approved read-only retry succeeded. Final observed host availability was 5.4 GiB RAM, 2.4 GiB swap used, and 260 GiB disk free. Approximate task interval from first private evidence snapshot to final check was seven minutes. Codex used shell, Docker Compose/inspect, HTTPS curl with the local CA, SHA-256 manifests, and repository documentation editing. No browser UI, Maven, scanner, public endpoint, or Git integration was used in this checkpoint. Human effort is unmeasured.

## Prompt 34D · Customer Experience V2

Tools used: repository shell/read/write, Maven Wrapper, Surefire/Failsafe/JaCoCo, ReplaySuite, Node syntax check, Docker Desktop/Compose, HTTPS `curl` with the isolated local certificate, CUA attempt, Git status/diff checks, and SHA-256. The first full run caught one stale tagline assertion; it was updated and clean full verification passed. A first standalone replay invocation used the host default Java 17 and exited before running because the JAR requires classfile version 65; rerunning with `/usr/lib/jvm/java-21-openjdk-amd64/bin/java` completed the matrix/report comparison successfully. CUA reported `Browsers: The browser access host is unavailable`, so there is no visual, responsive, keyboard or accessibility browser result. A narrowly scoped CSP image allowance followed inspection of locally hosted Bootstrap SVG data URIs. Private evidence is under `/tmp/queuenexus-prompt34d/`. Model identity, human effort and total elapsed time are unmeasured.

## Prompt 34D.1 · Private Customer Experience V2 activation

Used repository inspection, SHA-256 manifest verification, existing Docker Desktop context, read-only database aggregate queries, image/JAR/container/volume inspection, one Compose `up -d --no-deps --wait app` with the explicit Prompt 34D tag, certificate-validated `curl`, Docker health/identity checks and post-update read-only aggregates. A first aggregate query failed due to MySQL `ONLY_FULL_GROUP_BY`; the corrected aggregate grouped by the raw revocation timestamp and ran read-only. No full Maven suite, browser automation, authenticated customer request, database mutation, credential action or public endpoint was used. Available RAM was 5.9–6.0 GiB, swap used about 2.1 GiB, disk free about 260 GiB. The app transition took about 21 seconds; full checkpoint elapsed time was not captured reliably; human effort is unmeasured.

## Prompt 34D.A.1 · Product identity and booking modes

Used repository source/document review, Git status/diff/whitespace checks, Java 21 Maven Wrapper, Surefire/Failsafe/JaCoCo reports, MySQL Testcontainers, Node `--check`, separate-JVM replay comparison, Docker Desktop image build/inspect, SHA-256, and CUA browser inventory. CUA returned `Browsers: Error: The browser access host is unavailable`; no visual/browser/manual acceptance was run. Final Maven command: `TZ=UTC JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 PATH=/usr/lib/jvm/java-21-openjdk-amd64/bin:$PATH ./mvnw -o -B -ntp clean verify` (46 unit, 102 integration passed). Replay used Java 21 forward en-US and reversed tr-TR processes; canonical outputs/reports matched. Image built from the unchanged pinned Dockerfile; persistent stack not switched. Docker base digest references were not independently present as local image objects, so no local base image IDs are claimed. Resource samples ranged 5.04–6.61 GiB available RAM, above 3 GiB; no global prune or unrelated resource cleanup. Detailed logs are private under `/tmp/queuenexus-prompt34da1/`. Full wall elapsed time and human effort were not captured reliably.

## Prompt 34D.A.4 · SaaS architecture amendment

Used shell/repository inspection to verify branch, HEAD/tree, empty index, inherited Prompt 34D.A.1 candidate manifest and all eight private Prompt 34D.A.3 assessment checksums. Reviewed source-grounded assessment and existing architecture/planning/evidence; authored six planning amendments plus `SAAS_OWNER_DECISIONS.md`. Ran Git status, whitespace and checksum checks. No agents, browser, Maven, Docker mutation, SQL, migration or external service was used. Resource samples stayed above the 3 GiB threshold; no container/image/volume or persistent acceptance data changed. This was documentation-only; human effort and exact total wall elapsed time were not independently measured.

## Prompt 34D.A.5 · SaaS approval package

Used repository/source inspection, `sha256sum -c` for the inherited candidate and assessment evidence, `git status`, `git diff --check`, read-only container inventory and host memory/disk samples. Reviewed V1–V13 DDL plus D-06, P-05–P-07, ED-09/10 and credential/authorization/maintenance code. Authored planning-only appendices and private SQL design drafts. No database connection, SQL parser, Maven, browser, container mutation, or network call was used; drafts are explicitly untested and non-executable by repository location. No credentials/private data captured. Persistent stack and candidate image remain unchanged; available RAM stayed above 3 GiB. Exact wall elapsed time and human effort were not measured.


## Prompt 35A.1 · Tools and verification actually used

Used repository shell tools for Git baseline/checksum checks, source and migration inspection, and protected evidence generation. Used existing Docker Desktop `desktop-linux`; inspected pinned image/container/volume identities; performed a schema-scoped consistent logical dump, restored it to one task-owned MySQL 8.4.13 container on `--network none` with a 1.5 GiB memory cap, and ran only read-only metadata, preflight, logical-count, `CHECK TABLE` and Flyway-history queries on that copy. The app schema credential was not root and the dump command was read-only, but its grant is ALL on the QueueNexus schema; a dedicated dump-only account was not present. No Maven suite, scanner, browser, migration DDL, application update, network call, agent or persistent data mutation was used. Host available RAM stayed above 3 GiB; the disposable container/volume were explicitly cleaned. Actual model identity and exact task elapsed time were not available from the execution timer; human effort is unmeasured.


**Sensitive-output note — Prompt 35A.1:** A malformed shell grep pattern involving backticks caused a truncated binary/escaped SQL INSERT excerpt from the private dump to appear in an internal tool result. It may include opaque digests or encrypted delivery bytes; no plaintext credential, password, cookie or encryption key was intentionally retrieved. Treat that transcript excerpt as sensitive; it was not copied to repository or evidence files. No customer record or key was changed. The exact dump remains mode 0600 in the mode-0700 private task directory.


## Prompt 35A.3 · Tools and evidence

Used source and checksum verification, Python fixture and result tooling,
Docker Desktop, MySQL 8.4.13, Java 21, Flyway 11.14.1 and Connector/J 26.10.0.
Restored protected backups in FK dependency order with checks enabled.
Tests used schema-scoped credentials and private disposable Docker resources.
Ran the unchanged MigrationRunner for the separate V13 arrival-window
fixture. Captured only counts, constraint names and protected logical
digests. Removed the task-owned resources and ephemeral credentials.
No Maven, remote CI, browser, deployment or application changes occurred.
Model: GPT-6.2-sol. Human effort: unmeasured.


## Prompt 35B.1 · Exact-source verification evidence

Used protected worktree archive and SHA-256 manifests, source and Git
inspection, Java 21 Maven wrapper, existing pinned MySQL Testcontainers,
the JUnit launcher, JaCoCo, Node syntax validation, deterministic replay
and isolated migrated credential checks. During the first full run,
Docker Desktop timed out. Preserved the incomplete log and recovered by
running three sequential isolated batches. The foundation batch reported
all tests green before its launcher remained alive during shutdown. Its
JUnit summary and termination coverage were collected, and the subsequent
booking launcher exits explicitly on success. One compatibility restart
had overlapped the initial integration run and was interrupted. The final
compatibility check ran after the sequential integration batches.
Evidence is protected under `/tmp/queuenexus-prompt35b1/run.xl4KEOHO`.
Model GPT-6.2-sol. Human effort unmeasured.

## Prompt 35C · Source and baseline review

Codex checked the inherited fingerprints, approved migration bytes, persistent
container identities and grant/audit source definitions. No tests were run and
no application implementation was added. Model and reasoning effort were not
independently observable in this checkpoint.

## Prompt 35C continuation

Codex implemented and reviewed the independent platform components and ran
focused Java 21, pinned real-MySQL integration and JavaScript syntax checks.
Full project regression and browser checks were not run. Model and reasoning
effort were not independently observable.


## Prompt 35B.2 · Verification tools

Used Java 21 Maven wrapper, pinned MySQL Testcontainers, sequential JUnit
lanes, JaCoCo, Node and the deterministic replay tool. The retained
compatibility containers were verified by full identity, private network and
database provenance before the HTTP run. HTTP fixture credentials and
delivery keys remained protected. Evidence directory: `/tmp/queuenexus-prompt35b2/run.DraCpxsA`.
Model GPT-6.2-sol. Human effort unmeasured.
## Prompt 35C.2

Codex implemented V18 and platform changes, then used Java 21 and pinned MySQL
in disposable internal-network containers for focused verification. The first
negative constraint assertion expected the wrong Spring exception class; the
fixture assertion was corrected without changing SQL. Full 35G verification
was not run. Model and reasoning effort were not independently observable.
## Prompt 35C.3

Codex used pinned MySQL in disposable internal-network containers and exercised
real HTTP for application-managed upgrade and restart. Two fixture assertions
were corrected after failures: a MySQL trigger required unavailable SUPER
privilege, and a numeric JDBC value was a long. The final tests passed; earlier
private evidence lost during a host restart was not recreated as original.
## Prompt 35D · Partial tenant configuration

Codex implemented profile, service, counter and delegated permission APIs and ran
focused Java 21 and isolated real-MySQL tenant tests. The remaining configuration
modules and end-to-end proof have not been completed.

## Prompt 35D.1 · Session and administration continuation

Codex added future session and inventory creation, staff/capability/report reads,
same-origin branding stylesheet, and an administration workspace connected to
the available tenant APIs. The focused real-MySQL dual-mode API test passed for
time-window and sequence customer bookings. The existing 20-test tenant suite
passed under UTC in this continuation; one non-UTC run failed its fixed-clock
walk-in fixtures and was not counted as a code pass. Model and reasoning effort
were not independently observable.

## Prompt 35D.2 · Configuration completion

Codex added future-session replacement and future inventory capacity/suspension
updates with current tenant authorization, configuration versions, transactional
audit/outcomes, obligation checks and a shared staffed-capacity guard. It added
the two-tenant platform-onboarding-to-booking HTTP test and corrected the
synthetic platform fingerprint key so it is distinct from the delivery key.
The final focused Java 21/Testcontainers run passed 52 unit tests and 22 real
MySQL integration tests (zero failures, errors or skips) under `TZ=Asia/Kolkata`.
`node --check` passed for both JavaScript assets. The fixed-clock mismatch was
in the Testcontainers JDBC timezone fixture: explicitly setting
`connectionTimeZone=UTC` made the tests pass with the host in Asia/Kolkata;
application datasource sessions already set MySQL `time_zone` to UTC. No full
regression, browser accessibility pass, candidate build or activation was run.
Model and reasoning effort were not independently observable.

## Prompt 35E

The focused Java 21 run passed 6 unit tests and 6 pinned-MySQL HTTP integration
tests with zero failures, errors or skips. JavaScript syntax and `git diff
--check` passed. Real browser acceptance, live SMTP delivery, full regression,
coverage, canonical replay and candidate build were not run. Model identifier
and reasoning effort were not independently observable.

The pinned Nginx image passed `nginx -t` after adding ingress peer-based
enquiry limiting. A subsequent unit rerun passed 6/6 after the in-process
backstop was raised so visitors behind the proxy are not treated as one
low-volume client.

## Prompt 35F.1 · Focused recovery implementation

Java 21 `test-compile` succeeded. The focused real-MySQL tenant integration
class passed 25 tests with zero failures, errors or skips. It covers supervisor
authority, reservation and ticket proof, expiration, receptionist and foreign
tenant denial, VIEW scope preservation and MANAGE denial, context-only and
complete-loss denial, current authorization before replay, protected same-key
delivery replay, changed-request conflict, audit-secret exclusion, concurrent
replacement and rollback when audit persistence throws. An initial direct
Failsafe attempt used stale test classes; the final run compiled first. The
audit rollback test uses a scoped JdbcTemplate spy because the pinned MySQL
container disallows trigger creation under binary logging. Recovery uses a
separate bounded IP throttle from ordinary credential exchanges. Full suite,
coverage, replay, browser acceptance and candidate build were not run.

## Prompt 35G · Integrated verification

Ran `TZ=Asia/Kolkata ./mvnw -B -ntp clean verify` on Java 21 after fixing
three directly relevant issues found by the initial run: a stale V17 test
expectation, missing TENANT_AUDIT_VIEW in a test administrator fixture, and
optional SMTP health incorrectly participating in core readiness. Final
Surefire/Failsafe totals were 57/140, zero failures/errors/skips. JaCoCo: 92.10%
line/72.08% branch overall; policy+queue 96.99%/81.61%. All 24 replay outputs
matched in forward en_US and reverse tr_TR runs. Built and smoke-tested the
inactive pinned candidate. Trivy 0.77.0 scanned the exact app/MySQL/Nginx image
archives and a CycloneDX inventory of all 103 packaged runtime JARs; no
findings were suppressed. The SBOM scan emitted Trivy's third-party SBOM
accuracy warning. MySQL retained two Criticals. Original protected V13 backup
and row digests were not available, so comprehensive original-row preservation
was not claimed. Exact reports are under `/tmp/queuenexus-prompt35g/35g-final/`.

## Prompt 35G.2.1 · Actual continuation

Executed a protected acquired-baseline V13→V18 migration, original-column
row-digest comparison, metadata-derived orphan and table checks, and restart.
Focused verification: 3 HMAC unit + 1 real-MySQL provisioning integration test
passed; one first invocation used stale compiled tests and is excluded. Final
Java 21 clean verify: 58 unit + 140 real-MySQL tests, zero failures/errors/skips.
Built and scanned one inactive candidate and performed isolated health and tenant
login startup/restart checks. Prior replay evidence was reused after checking
that queue/policy code and dependency versions were unchanged.

## Prompt 35G.2.2 · Focused verification

Added one real-MySQL tenant HTTP test and ran its final focused execution:
1 test, zero failures/errors/skips. The test covers injected audit failure,
retry, two tenants, revoked grants and ceiling, disabled staff, retention and
response/audit/log disclosure checks. Test-only fixture configuration and
documentation changed. The prior 58-unit/140-integration clean verify and
coverage, 24 replay outputs, exact image scan and isolated smoke were reused
after production build-input checksum comparison.

## Prompt 36 · Build finalization review

Verified the inherited candidate, evidence and recoverable checkpoint SHA-256
values and current worktree files. Inspected approved retention, authorization,
SaaS delivery and security records, Git status/diff summary and candidate image
identity. Performed a limited candidate-file signature check for private-key
headers and common AWS/GitHub token patterns; no matches. No app test, browser
test, migration, build, scan, Git mutation or persistent environment start was
performed. A missing required candidate-era responsive/staff browser check was
identified in the delivery baseline; no browser success was inferred.

## Prompt 36.1 · Browser access unavailable

Verified prior candidate, evidence and archive checksums, the branch/index and
exact image identity. A stopped task-only container was created solely to copy
and hash the image JAR, then removed; the embedded JAR matched the expected
checksum. Chrome 151.0.7922.108 is installed. The browser-control inventory
returned `The browser access host is unavailable`; an attempted blank in-app
browser tab returned the same error. No interactive rendered browser journey,
viewport or console verification was run. No application test, migration,
rebuild, scan or persistent acceptance stack start was performed.

### Prompt 36.2 · Actual execution

Used shell, Docker, installed Chrome 151/CDP via existing Node.js, a dedicated sandboxed browser profile, and task-local TLS trust. Tested real customer and staff browser interactions. Found and fixed the reception receipt template omission; ran one focused Java 21 real-MySQL integration test (1 passed, zero failures/errors/skips), built one replacement inactive image, and checked its browser receipt/check-in/status behavior. Measured six responsive viewports and captured sanitized screenshots. Compared six unchanged base layers and 104 unchanged embedded runtime JARs to the previously scanned image; one exact rebuilt-image OS scan was run with pinned Trivy 0.77.0 (0 Critical, 3 High, 165 Medium, 29 Low); prior extracted-library scan was reused because all 104 libraries are byte-identical. No full regression, replay or migration rehearsal was run. The original browser-host failure remains historical evidence.
