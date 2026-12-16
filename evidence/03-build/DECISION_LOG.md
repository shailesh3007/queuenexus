# S00 decision log

| Decision | Rationale and verification |
| --- | --- |
| Start `feature/s00-engineering-foundation` at `36e47012f96f8db756f7e0272a409caeb63a2b25` | Queried actual GitHub main and confirmed it matches the Stage 2 baseline. Owner authorized branch creation and S00 implementation, with staging, commits, push and S01 held for separate approval. |
| Java 21, Spring Boot 3.5.16, Maven 3.9.14 and only-script Wrapper 3.3.4 | Use repository-approved `io.queuenexus` and one Maven project. Boot manages Spring Security 6.5.11, Hibernate 6.6.53.Final, Flyway 11.7.2, Connector/J 9.7.0, Thymeleaf 3.1.5.RELEASE and Testcontainers 1.21.4. Bootstrap 5.3.8 is an offline WebJar. JaCoCo 0.8.14 reports verification coverage. OpenAPI is not needed for future endpoints in S00. |
| V1 owned schema and bootstrap | JDBC owns configuration and audits, JPA owns staff and roles, both share one transaction and data source. Explicit local/demo bootstrap locks the coordination row, seeds generic topology once, and optionally creates an externally configured admin with atomic audit. The version guards retained edits on restart. |
| Security foundation | BCrypt cost 12, local session cookies for loopback HTTP, secure defaults for deployed profiles, current authority on requests, no customer credential or dispatch implementations. Read-only config view provides an admin boundary without provisioning workflows. |
| Docker and real database verification | Keep MySQL 8.4.13 in Compose and mandatory Testcontainers path in CI. With both local Docker sockets unavailable, ran the same integration tests on temporary MySQL 8.0.46 via an explicit loopback-only override. This validates real MySQL foundation behavior but does not verify the container path. |
| Accelerated calendar | Owner approved 150.4 productive hours against 148 forecast. S00 target Dec 6 and allocation 12 hours. Preserve Dec 31 submission, 135-hour unvalidated target, capacity uncertainty and S01 checkpoint. |

## Prompt 11 · Verification and corrective decisions

| Decision | Rationale |
| --- | --- |
| Verify on Docker Desktop with session-local settings | The owner confirmed Docker Desktop 28.0.4, Compose v2.34.0-desktop.1 and a successful `docker run --rm hello-world`. Codex confirmed the Desktop server through the approved execution path. Keep the native socket issue undiagnosed. |
| Keep the MySQL target and Ryuk cleanup | The first Maven run timed out pulling `testcontainers/ryuk:0.12.0`. Pre-pull the approved MySQL tag and the unchanged official Ryuk image. Keep the external integration database variables unset during container verification. |
| Preserve the V1 migration checksum | V1 relied on MySQL's default collation for unique establishment, service and counter codes. V2 applies explicit case-sensitive identifier comparisons in line with the approved database design and P-07. The integration suite checks these comparisons and the InnoDB table set. |
| Install ZIP extraction in the builder stage | The Temurin JDK image lacked `unzip`, and Maven Wrapper selected a tarball whose bytes did not match the pinned ZIP checksum. Install `unzip` in the build stage and retain checksum validation. This supports S00-01 and NFR-005. |
| Limit the Docker context and stabilize JAR entry times | The previous exclusion list allowed unrelated paths into build context. Allow only the Dockerfile's source and build inputs. Set the Maven output timestamp to a fixed project value. The build stage installs tools, and the runtime stage copies the application JAR. |

## Prompt 12 · Publication gate review

| Finding | Decision and evidence |
| --- | --- |
| Publication blocker · Connector/J 9.7.0 is in Oracle's affected range for CVE-2026-61082. | S00-01 / NFR-008 packages the affected JDBC driver and uses the MySQL protocol named by Oracle. A significant driver change requires owner approval. Consider the supported Connector/J 26.x line and repeat the full MySQL, Docker and Compose verification before publication. Oracle lists CVE-2026-60624 separately for the X Protocol, which S00 does not configure. [Oracle July advisory](https://www.oracle.com/security-alerts/cpujul2026.html) |
| Residual compatibility risk · Flyway 11.7.2 warns that its MySQL module has not tested MySQL 8.4 and reports 8.1 as its latest supported version. | Fresh migration, populated V1-to-V2 upgrade, schema validation and a no-op migration check passed on MySQL 8.4.13. Redgate's current support matrix is not version-specific evidence for this old Flyway module. No Flyway-specific security finding or migration defect was confirmed by this review. [Redgate support matrix](https://documentation.red-gate.com/flyway/getting-started-with-flyway/system-requirements/supported-databases-and-versions) |
| Residual dependency review · The current versions have upstream advisories with configuration-dependent scope. | Boot 3.5.16 is in the affected range of CVE-2026-59413. S00 exposes only shallow health and keeps details disabled. Review selector handling before broadening actuator exposure. The checked Spring Security advisories cover features outside the configured form-login flow. The Tomcat HTTP/2 findings concern a protocol S00 does not enable. Thymeleaf resolves the patched 3.1.5 release. This targeted review did not establish advisory coverage for every transitive dependency or base-image package. [Spring advisories](https://spring.io/security/) · [Apache Tomcat advisories](https://tomcat.apache.org/security-10.html) · [Thymeleaf advisory](https://github.com/thymeleaf/thymeleaf/security/advisories/GHSA-c9ph-gxww-7744) |

## Prompt 12A · SEC-01 and advisory dispositions

The owner approved a Connector/J 26.10.0 override and repeat verification. The Boot parent manages `com.mysql:mysql-connector-j` through `mysql.version`. Keep the override while the parent manages an affected version. The effective dependency tree changed only the runtime driver coordinate's version. Boot's existing protobuf exclusion remains effective. No driver-specific code, authentication, TLS, JDBC URL, migration or CI change was needed.

### MySQL

Oracle's July CPU was published July 21, 2026. The November CSPU was published November 17, and the Community Edition advisory and MySQL Server 8.4.13.1 release notes were published November 24. Sources were accessed December 4, 2026. The reviewed October CPU listed Connector/J 26.7.0 for CVE-2026-101768, CVE-2026-101677 and CVE-2026-101678. The November MySQL matrix contains no Connector/J row. The targeted review found no later vendor advisory listing 26.10.0.

For the November server rows below, Oracle lists the unpatched 8.4.0–8.4.13 builds. Both official tags `mysql:8.4.13` and `mysql:8.4.13.1` resolved to image index `sha256:dda33f32f0a2dce4cdbf3ffc3ea4db2a99d8f3fa4f22ad41986995f5b9fa46e5`. The local image used for regression has both `mysqld` and the `mysql` client owned by `mysql-community-server-minimal-8.4.13.1-1.el9.x86_64`. The binaries and SQL report 8.4.13. The package build and image digest establish the patch level. Preserve the approved configured tag, and confirm the same patched build for publication and release because tags and cached images can differ. No server version change is requested for this observed build.

| Finding and vendor severity | Access, impact and QueueNexus exposure | Disposition |
| --- | --- | --- |
| CVE-2026-61082 · Connector/J 9.7.0–9.7.1 · 6.5 | MySQL protocol, network, no privileges, user interaction required, high confidentiality impact. S00 uses JDBC and had packaged 9.7.0. Oracle lists 26.10.0 as GA and production-recommended. It supersedes 26.7, which superseded the affected series and included a local-data fix. | Remediated by SEC-01. Effective Maven resolution and both final JARs use 26.10.0 alone. Exact exploitability of the old loopback deployment was unverified. |
| CVE-2026-60624 · Connector/J 9.7.0–9.7.1 · 6.5 | X Protocol, network, no privileges, user interaction required, high availability impact. S00 uses JDBC over the MySQL protocol. | NOT_APPLICABLE_WITH_EVIDENCE to the configured protocol. The replacement also falls outside the affected range. |
| CVE-2026-114952 · client programs · 9.1 | MySQL protocol, network, no privileges or interaction, high confidentiality and integrity impacts. The database container uses its bundled native client in the health check against its own loopback listener. Java uses a separate driver. | NOT_APPLICABLE_WITH_EVIDENCE to the tested patched client package. An older cached build requires replacement before publication or deployment. |
| CVE-2026-92392 · curl packaging · 8.1 | HTTP/2, network, high complexity, no privileges or interaction, high confidentiality, integrity and availability impacts. The advisory concerns HTTP/2 uploads. S00 uses SQL health checks and configures no such uploads in the MySQL container. | NOT_APPLICABLE_WITH_EVIDENCE to the reviewed MySQL packaging path on the patched build. The image has EL9 curl and libcurl 7.76.1-44.el9_9.1. Separate OS package vulnerability coverage is incomplete. |
| CVE-2026-114951 and CVE-2026-114950 · logging and optimizer · 7.2 each | MySQL protocol, network, high privileges, no interaction, high confidentiality, integrity and availability impacts. S00 uses ordinary SQL and the app account is separate from root. Local privileged maintenance or future internal credentials remain relevant on an unpatched image. Exact operations are unspecified in the risk matrix. | NOT_APPLICABLE_WITH_EVIDENCE to the tested patched build. Verify deployment provenance and privilege scope. |
| CVE-2026-114949 · replication · 7.2 | MySQL protocol, network, high privileges, no interaction, high confidentiality, integrity and availability impacts. S00 has one database and configures no replication peers. | NOT_APPLICABLE_WITH_EVIDENCE to the tested patched build. Reassess if deployment introduces replication. |
| CVE-2026-127428 · GIS · 7.1 | MySQL protocol, network, low privileges, no interaction, low confidentiality and high availability impacts. S00 uses no spatial schema or GIS queries, but authenticated database access could matter on an unpatched build. | NOT_APPLICABLE_WITH_EVIDENCE to the tested patched build. Private networking alone would not dispose of the finding. |
| CVE-2026-114953 · replication · 6.5 | MySQL protocol, network, low privileges, no interaction, high availability impact. No configured peers. Reachability of affected operations on an unpatched standalone server was not established. | NOT_APPLICABLE_WITH_EVIDENCE to the tested patched build. |

[July CPU](https://www.oracle.com/security-alerts/cpujul2026.html) · [October CPU](https://www.oracle.com/security-alerts/cpuoct2026.html) · [November CSPU](https://www.oracle.com/security-alerts/cspunov2026.html) · [Community matrix](https://dev.mysql.com/community/security/advisories/2026-11-24/) · [Server patch notes](https://dev.mysql.com/doc/relnotes/mysql/8.4/en/news-8-4-13-1.html) · [Official image tags](https://hub.docker.com/_/mysql) · [Connector/J 26.10 release](https://dev.mysql.com/doc/relnotes/connector-j/en/news-26-10-0.html) · [Connector/J compatibility](https://dev.mysql.com/doc/connector-j/en/connector-j-versions.html)

### Application and environment

| Finding | Disposition |
| --- | --- |
| Boot 3.5.16, CVE-2026-59413 | NON_BLOCKING_WITH_DOCUMENTED_RISK for current S00. Public health is exposed on three exact paths and Boot's affected health functionality is present. A selector override could matter if groups carried different authorization or detail. Current endpoints use shallow statuses, details are disabled, and there are no custom protected health groups or additional paths. The smoke check verifies the default responses. Selector behavior was assessed from advisory and configuration, without exploit testing. Fix or re-evaluate before adding differentiated management exposure. [Spring advisory](https://spring.io/security/cve-2026-59413/) |
| Boot CVE-2026-59378 and CVE-2026-59414 | NOT_APPLICABLE_WITH_EVIDENCE to the reported Jersey and matcher paths. S00 uses MVC, defines its own filter chain with explicit request matchers and uses neither Jersey nor `EndpointRequest` or `PathRequest` in authorization. [Spring advisories](https://spring.io/security/) |
| Spring Framework 6.2.19 and Spring Security 6.5.11 | The reviewed advisories depend on features such as untrusted SpEL, RSocket, DPoP, WebAuthn, embedded LDAP or specialized legacy authentication. These paths are absent from the S00 form-login and Thymeleaf implementation. NON_BLOCKING_WITH_DOCUMENTED_RISK for the rest of the upstream advisory surface. [Spring advisories](https://spring.io/security/) |
| Tomcat 10.1.55 and Jackson 2.21.4 | Reviewed Tomcat findings concern features such as HTTP/2, container-managed authentication and auxiliary servlets absent from S00. Reviewed Jackson deserialization findings require input mappings such as polymorphic or object-ID deserialization. S00 uses Jackson for outbound problem responses and defines no JSON request DTO endpoints. Re-evaluate before adding those paths. NON_BLOCKING_WITH_DOCUMENTED_RISK. [Tomcat advisories](https://tomcat.apache.org/security-10.html) · [Jackson release notes](https://github.com/FasterXML/jackson-databind/blob/3.x/release-notes/VERSION-2.x) |
| Thymeleaf CVE-2026-41901 | NOT_APPLICABLE_WITH_EVIDENCE by version. 3.1.5.RELEASE is the upstream fixed version. [Project advisory](https://github.com/thymeleaf/thymeleaf/security/advisories/GHSA-c9ph-gxww-7744) |
| Hibernate 6.6.53.Final | NOT_APPLICABLE_WITH_EVIDENCE for CVE-2026-133442. The vendor excludes 6.x. The reviewed CVE-2026-0603 path requires an old inline ID strategy and does not apply to this configuration. [Hibernate advisory](https://github.com/hibernate/hibernate-orm/security/advisories/GHSA-v5mr-59hq-7mvm) · [Broadcom applicability note](https://knowledge.broadcom.com/external/article/452429/impact-of-hibernate-cve20260603-on-sprin.html) |
| Flyway 11.7.2 and MySQL 8.4 | NON_BLOCKING_WITH_DOCUMENTED_RISK. The same untested-version warning recurred after the driver change. The fresh and populated migrations passed. Redgate's current compatibility matrix does not certify this historical module. A targeted advisory search identified no specific Flyway blocker. [Redgate support matrix](https://documentation.red-gate.com/flyway/getting-started-with-flyway/system-requirements/supported-databases-and-versions) |
| Temurin, Docker Desktop and incomplete advisory coverage | The built runtime uses Temurin 21.0.13.1+2, which Adoptium lists as fixed for CVE-2026-114938. The host Java used for tests is a separate older Ubuntu build. The existing unconfined seccomp, internal insecure registry proxy and `DOCKER_INSECURE_NO_IPTABLES_RAW` limitations remain. Full OS and transitive-coverage status is APPLICABILITY_UNVERIFIED. Treat production runtime hardening and deployment verification as release gates. [Adoptium advisory](https://adoptium.net/en-GB/news/2026/11/temurin-november-2026-cspu-java4shell) |

## Prompt 12A.1 · Final SEC-01 disposition

| Finding | Evidence and disposition |
| --- | --- |
| CVE-2026-61082 · Connector/J | Remediated. The sole JDBC runtime driver is 26.10.0, outside Oracle's affected 9.7.0–9.7.1 range. The fresh host package matched the preserved image JAR byte for byte. [Oracle July advisory](https://www.oracle.com/security-alerts/cpujul2026.html) |
| November MySQL server and client findings | The 8.4.13 and 8.4.13.1 tags again returned the same official index and amd64 manifest. Both binaries in the actual database container are owned by the 8.4.13.1 RPM, the vendor's November fix. This resolves the listed MySQL findings for that build. Confirm provenance at publication and deployment because configured tags and cached images can differ. [Oracle November advisory](https://www.oracle.com/security-alerts/cspunov2026.html) · [Patch release notes](https://dev.mysql.com/doc/relnotes/mysql/8.4/en/news-8-4-13-1.html) |
| CVE-2026-59413 · Spring Boot 3.5.16 health selector | Configuration limits impact in S00. The permitted root endpoint returns status and the names of the two already-public groups. Application configuration disables details, defines no additional health paths or protected custom groups, and uses exact allowlisted health routes. Boot remains in the affected range. Reassess or remediate before introducing differentiated health exposure. [Spring advisory](https://spring.io/security/cve-2026-59413/) |
| CVE-2026-41901 and CVE-2026-114938 · Thymeleaf and Java | Thymeleaf 3.1.5.RELEASE and the preserved image's Temurin 21.0.13.1+2 are the upstream fixed versions for the respective findings. This runtime result does not cover the older host test JDK. [Thymeleaf advisory](https://github.com/thymeleaf/thymeleaf/security/advisories/GHSA-c9ph-gxww-7744) · [Adoptium guidance](https://adoptium.net/en-GB/news/2026/11/temurin-november-2026-cspu-java4shell) |
| Flyway 11.7.2 and MySQL 8.4 | Local migration evidence supports keeping the approved versions. The historical MySQL 8.4 warning remains. Exact vendor certification for the deployed pairing is unconfirmed. [Redgate support matrix](https://documentation.red-gate.com/flyway/getting-started-with-flyway/system-requirements/supported-databases-and-versions) |
| Docker Desktop and advisory coverage | Daemon warnings for non-default seccomp and insecure iptables settings recurred. The earlier insecure internal registry proxy and native socket limitations remain recorded. This review is targeted. Full transitive and OS package coverage remains unverified. Production hardening, TLS, backup restoration and remote CI remain open release gates. |

## Prompt 12B · Publication review

The owner accepted SEC-01 local verification closure and approved one S00 implementation commit plus publication of the feature branch. Confirmed the Connector/J 26.10.0 runtime override and packaging, reviewed the cited advisory dispositions again on December 5, 2026, and checked the official MySQL registry manifest against the previously tested patched server and client. No new material publication blocker was found. The shallow health exposure and Flyway warning remain documented residual risks. Deployment image provenance, production TLS, backup restoration and broader package security review remain release gates. [Oracle July advisory](https://www.oracle.com/security-alerts/cpujul2026.html) · [MySQL November patch](https://dev.mysql.com/doc/relnotes/mysql/8.4/en/news-8-4-13-1.html) · [Spring Boot advisory](https://spring.io/security/cve-2026-59413/)

## Prompt 12C · Deferral and stack

| Decision | Disposition |
| --- | --- |
| Temporary CI deferral | The owner accepted S00 and SEC-01 locally and reports a support ticket. Both GitHub workflow jobs failed before any step with the billing-lock annotation. The automated push failure from Prompt 12B remains historical. The current exact remote feature SHA and open PR were independently verified. CI remains mandatory before integration. Require separate authorization for rerun and integration. |
| Stacked development | Base a future S01 branch on the exact S00 SHA after explicit implementation approval. Preserve the published S00 branch and PR, and prefer ancestry-preserving eventual integration if repository policy permits. Inspect actual history after integration and obtain separate approval for any required reconciliation. |
| Planning proposal | Keep P0, baseline and December 31 deadline. Seek owner confirmation of the minimum MISS boundary, assisted credential handoff, isolated FIFO fixture and a feasible allocation/calendar. [Readiness plan](../../docs/planning/S01_READINESS_PLAN.md) |

## Prompt 12D · S01 decisions and effort optimization

- **S01-D01 approved.** Include minimum audited and repeat-safe MISS in S01, with the two-minute exclusive start boundary. Atomically mark the assignment MISSED and ticket SKIPPED and release occupancy. Preserve the CLAIMED reservation, original identities, quota and authorization. Return and preferential recovery remain S03.
- **S01-D02 approved.** Include verified private credential handoff for receptionist-assisted booking. Preserve separate status and management credentials, secure temporary delivery, current-authority replay, and phone-free access. Receipt presentation is proposed in the readiness plan. Customer accounts, mandatory OTP and mobile numbers remain outside this flow.
- **S01-D03 approved.** Use an isolated FIFO fixture and reusable pure Java evaluation, while preserving eligibility, compatibility, atomicity, reasons, audit and the final advanced policy.
- **S01-D04 optimization approach approved.** Keep the original work-hour assumptions and all mandatory gates. Optimize only duplicated work and separate implementation into gated 14A/14B/14C packages. The 53-hour S01 and 163-hour remaining allocations are proposals; the upper bound is 144.8 productive hours. Separate allocation and implementation approvals are still required. [Current plan](../../docs/planning/S01_READINESS_PLAN.md)

## Prompt 13R · Restored baseline accepted for local reconciliation

The authorized restored main revision has the exact approved S00 tree and retains S00 ancestry. Five remotely observed successful Maven verification steps satisfy the execution gate for this ref synchronization. Archive contents remain uninspected and remote test totals and coverage remain unreported. No new material security blocker was observed from the unchanged tree and available metadata. The locally checked-out S00 branch and pending plan were preserved. Use the restored main SHA, rather than the remote S00 feature tip with the reverted tree, for future S01 branch preparation after separate owner approval. Preserve SEC-01 residual risks, release verification, and the approved S01 decisions and pending allocation. [Exact reconciliation evidence](STAGE_SUMMARY.md#prompt-13r--s00-restored-and-local-main-reconciled)

## Prompt 14A · S01-D04 allocation and booking boundary

- The owner approved 25/13/15 productive hours for 14A/14B/14C, 53 total, and the 163-hour risk-bearing forecast. The December 31 deadline, prior 144.8-hour ceiling, 18.2-hour shortfall and all P0 IDs remain in the planning record. Re-estimate after each package. Authorization covers 14A and the verified-main branch transition.
- BOOK requires an anonymous browser context or current scoped reception authority. The approved API and role matrix give supervisors operational viewing and verified recovery, with no implicit BOOK grant. A dual-role supervisor can use BOOK as a receptionist. The handoff uses the same booking command and quota. It is bound to the originating staff actor, operation key and verified recipient reference. Any paper print or screen handling belongs to the local operator.
- Booking cutoff controls new sales. The approved unclaimed cancellation remains valid before the original claim deadline, and an after-cutoff release cannot reopen inventory. Expiry is logically effective at the original deadline and independently reconciled. Later recovery and booking-replacement workflows remain assigned to their approved slice.
- Use whole-unit staffed capacity checks for the nested C1/C2 compatibility fixture, with the 60/30/10 planning shares intact. Keep ordered internal booking sequences and separately generated opaque booking references. This package leaves live policy and dispatch untouched.
- Persist immutable outcomes and one-time quota movements with audit, and guard the separate nonce allocations across rollback. Keys and restored counter state require the operational controls in the security design. Keep the accepted SEC-01 disposition and remaining release gates. [Security design](../../docs/design/SECURITY_DESIGN.md) · [14A traceability](../../docs/planning/S01_READINESS_PLAN.md#prompt-14a--implementation-checkpoint)

## Prompt 14A.1 · Assisted BOOK role boundary

The prompt raised supervisor-only assisted booking and conditioned the expected result on P-06. P-06 assigns ordinary booking creation to receptionists and limits supervisors to approved booking exceptions in this area. The lifecycle, API and security matrix specify reception for ordinary BOOK and scoped operational viewing for a supervisor. S01-D02 supplies the receptionist's private handoff and does not define ordinary BOOK as a supervisor exception. A supervisor with an explicitly assigned receptionist role may book and replay while that authority is current. A supervisor-only grant for ordinary assisted BOOK requires a separate policy decision covering initial issuance and replay. [P-06](../../docs/planning/APPROVED_REMAINING_DECISIONS.md#p-06--roles-configuration-and-audit) · [API contract](../../docs/design/API_CONTRACT.md) · [Security matrix](../../docs/design/SECURITY_DESIGN.md#identity-and-authorization)

## Prompt 14B · S01-D01 and S01-D03

- The owner accepted 14A.1, including the ordinary assisted BOOK role boundary, and authorized implementation and verification of 14B on the existing S01 branch with 13 allocated productive hours.
- Use the approved local FIFO policy only after explicit fixture selection. Retain ARRIVAL_AWARE_FAIR as configured by S00. An unsupported policy cannot silently fall back to FIFO. Dispatch stores the policy decision and reason for selections and no-selection outcomes.
- Staff attest physical presence. Reception owns CLAIM and WALK, scoped reception/operators own CALL, and the assigned counter operator owns START/COMPLETE. Supervisor and administrator authority grant no normal operational role. Only the internal system job owns MISS in 14B.
- Walk-ins receive an optional printable, no-store handoff carrying an exact VIEW credential through existing encrypted delivery. A claim uses the linked reservation authority. Neither ticket number nor reservation reference grants private access.
- MISS preserves the claimed booking, consumed quota, and display, ticket and assignment identities. Counter closure already present in the current model prevents automatic miss classification. Recovery, disruption commands, and the integrated UI remain in their approved later packages. [B1–B8 checklist](../../docs/planning/S01_READINESS_PLAN.md#prompt-14b--implementation-checklist)
- The first accepted-date runtime run exposed a 500 on an authenticated staff mutation during the isolated database outage. Normalize Spring transaction creation failure in StaffSessionFilter to the existing 503/no-store authorization response. Preserve the current staff session for recovery and stop the command before dispatch on failed verification.

## Prompt 14C · S01 browser integration

- The owner accepted 14B and authorized 14C on the existing branch at a 15-hour working allocation. Preserve approved P0 scope, the 53-hour S01 allocation and the 163-hour overall forecast. Prompt 15 and later slices remain separate.
- Use local Thymeleaf, Bootstrap and a vanilla-JavaScript client. Mutations use the existing APIs and commands. Scoped query projections support exact private visit details, receptionist reference lookup, and authorized counter reads. Supervisors have counter oversight, and the administrator keeps the existing read-only configuration page. S04-04 remains responsible for expanded audit and administration.
- Extend the credential exchange acknowledgment with the authorized visit identifier. Scope the HttpOnly customer cookie to the app root for private MVC checks and remove the prior API-path cookie on context renewal. VIEW and MANAGE still use the original authorization and cancellation commands.
- Preserve the accepted FIFO fixture mechanism and the original two-minute deadline. Browser actions retain their UUIDv4 key for uncertain requests, while polling performs read-only requests. [C1–C8 checklist](../../docs/planning/S01_READINESS_PLAN.md#prompt-14c--browser-implementation-checklist)
- Actual browser execution required an explicit same-origin connection directive under the existing CSP. The final Chrome run validated it with the existing local assets, CSRF protection and private status rules.
- The local Package 14C verification checkpoint passed. Prompt 15 owns separate engineering acceptance and publication authorization. [Final verification](STAGE_SUMMARY.md#integrated-chrome-and-compose-verification)

## Prompt 15 · Engineering review

- Accepted authorization covers engineering review, in-scope remediation and final local verification only. No Git publication authority was granted.
- P15-01, medium severity. Private HTML booking and ticket handlers read scoped status directly while REST charged the P-05 per-context status budget. Apply the same existing limiter to all four status routes. A test mixes page and REST traffic and verifies HTTP 429 after 30 requests and reopening at the exact fixed-window boundary.
- Preserve receptionist-only ordinary assisted BOOK, scoped counter grants, read-only supervisor/admin views and system-only MISS. Preserve the explicit FIFO fixture and the ARRIVAL_AWARE_FAIR default. The production TLS, restore, remote CI and later behavior gates remain recorded.
- Propose one atomic S01 commit after separate authorization. Revalidate its tree and exact changed-path allowlist against the reviewed candidate, verify its actual SHA in feature-push and pull-request CI, then seek separate merge authorization.
- The corrected 55-path candidate passed engineering acceptance, including new clean MySQL verification, artifact equality, Chrome and outage recovery. Publication remains a separate owner decision. [Prompt 15 final gate](STAGE_SUMMARY.md#final-runtime-result-and-repository-state)

## Prompts 16A through 16C · S01 evidence closeout decisions

- **Engineering acceptance.** The owner accepted the Prompt 15 engineering completion and reviewed product candidate. Preserve the historical 44-test real-MySQL run, local JaCoCo counters, browser journeys, deadline and outage verification, and local artifact inspection. [Prompt 15 evidence](STAGE_SUMMARY.md#final-runtime-result-and-repository-state)
- **Publication manifest distinction.** The Prompt 15 manifest was `97a323b73b560dd8a31de7ca01caf5b1ba95bf6adf77811097a5e4879e18afe2`. The published manifest was `d42d4ec506de53e8b7f67618c34be8353f82d492f53e894799f806d7eda115a3`. The original review approved staging the candidate. Prompt 16A permitted the specific append-only publication metadata within existing evidence paths. Prompt 16B-R verified that only CODEX_PROMPTS.md and STAGE_SUMMARY.md gained metadata and that the accepted product, test and configuration fingerprints were unchanged. The owner subsequently accepted the reconciliation.
- **Intentional PR #6 integration.** PR #6 merged before the separately planned integration checkpoint. The owner confirmed it was intentional and accepted the existing remote integration subject to reconciliation. Prompt 16B-R verified the ordered merge parents and identical feature and integrated trees. No further merge or revert was required. [PR #6](https://github.com/shailesh3007/queuenexus/pull/6)
- **S01-CI-E01 · Accepted for S01 only.** The accepted combination is successful exact-SHA feature and main workflow and mandatory Maven-step metadata, matching GitHub artifact digests, the owner-accepted ChatGPT archive report, historical Prompt 15 local verification, and exact integrated product tree identity. Complete remote workflow logs were inaccessible. Codex did not open the owner-supplied copies or establish authenticated download provenance for them. Matching digests strengthen association with the GitHub artifacts. Exact remote patched MySQL RPM inventory and packaged JAR driver exclusivity were not inspected. Product, security, testing, concurrency, audit, durability and release requirements remain in force. Revalidate dependencies, runtime, packaging and release security at the appropriate release checkpoint. Future CI exceptions require separate approval.
- **CI-01 · Non-blocking.** Prompt 16B-R directly read retained local JaCoCo XML showing 404/544 covered branches. The owner-accepted report shows 402/544 for both remote runs. All three report 1295/1443 covered lines. The two-branch difference is approximately 0.3676 percentage points. The reviewed claim lines account for one net branch. The other could not be localized with the available evidence, and the cause remains unestablished.
- **CI-02 · Non-blocking.** For `QueueService.claim` at the accepted tree, line 67 was 4/4 locally, 3/4 in the feature report, and 2/4 in the main report. Line 68 was 1/2 locally, 1/2 in the feature report, and 2/2 in the main report. Both remote reports cover 4/6 across these lines. The source and tests covered authorized claim, same-key replay, early rejection, cancellation races, exact-deadline rejection, absence of an invalid claim row and expected quota accounting. The review found no uncovered material invariant blocking acceptance. The cause of the execution variation remains unestablished. [Claim guard](../../src/main/java/io/queuenexus/queue/QueueService.java#L67) · [Race and deadline tests](../../src/test/java/io/queuenexus/booking/BookingIT.java#L647)
- **Final reconciliation.** The owner accepted Prompt 16B-R. Local main was fast-forwarded to the existing verified PR #6 merge. The S01 and historical S00 refs and research PDF were preserved. The reconciliation created no commit and changed no remote ref. S01 engineering, publication and integration are closed. Exact-diff review and controlled documentation publication remain separate.
- **Delivery forecast.** The owner approved 78.5 / 107 / 156 optimistic / likely / pessimistic productive hours. Six gross hours daily at 80% efficiency retains the 115.2-hour December 6–29 baseline, with December 30–31 reserved for submission. The 53-hour S01 and 163-hour overall allocations and all P0 requirements remain unchanged. The 8.2-hour likely contingency is nominal against the original capacity. Human productive effort was unmeasured, so actual remaining contingency is undetermined.

## Official Prompt 17 · Scheduling and priority implementation

- S02-A implements the applicable S02-01 ordering for FR-006/012, NFR-003, BR-003/004 and AC-06/07/08. One immutable snapshot and pure evaluator serve live FIFO and advanced policy fixtures. Common episode age, ordinary order, and category and booking keys are distinct. The advanced evaluator accepts existing protection as input. Persisted bypasses, protection updates, coordinated dispatch, and recovery effects remain future work. The live FIFO guard stays in force. [P-02](../../docs/planning/APPROVED_REMAINING_DECISIONS.md#p-02--ordering-and-recovery) · [C-02](../../docs/planning/APPROVED_CONFLICT_RESOLUTIONS.md#c-02--cross-category-age-and-bypasses)
- S02-B implements the priority portion of S02-02 and the reservation ordering portion of S02-03. The approved supervisor command uses bounded administrative reason codes, current establishment authority, a verified waiting ticket, post-lock time and a coordinated priority entry sequence. V5 adds nullable priority entry fields to the existing ticket. Mutation, audit and repeat-safe outcome share the command transaction. Existing window claims derive preference from the later of verified claim and slot start using the original exclusive cutoff and a stable admission sequence. Preference and priority preserve common age. [FR-006/011 and BR-003](../../docs/REQUIREMENTS.md) · [AC-05/07/12/14](../../docs/ACCEPTANCE_CRITERIA.md) · [Scheduling design](../../docs/design/SCHEDULING_ENGINE.md)

## Official Prompt 18 · Fairness effects and coordinated dispatch

- S02-C implements FR-006, BR-003/004 and applicable AC-06/07/18 via D-03, P-02, C-02 and ED-05. The pure evaluator returns ordered episode-level effects. V6 stores the capped tally, protection timestamp, reservation activation archive and immutable per-dispatch bypass history. A compatible advanced dispatch records any already-effective partial-tally archive it encounters. Episode age and earned protection survive category changes. Return, recovery allowance and correction restoration remain with their approved slices.
- S02-D implements FR-006/010/011, BR-010 and applicable AC-02/04/07/12/18 via D-04, P-05/06 and ED-03/06/07. The establishment barrier covers all ordered dispatch steps, required audit and one replay outcome. Counter order uses configured service count and the unique stable counter code specified in the scheduling design. The requested counter set is canonical for replay. The currently configured policy is read after coordination, and configuration values were preserved. [Transaction protocol](../../docs/design/TRANSACTION_PROTOCOL.md) · [Scheduling design](../../docs/design/SCHEDULING_ENGINE.md)

## Official Prompt 19 · Scheduling acceptance review

- Traced all production assignment creation to the shared dispatch step used by both Call Next and coordinated dispatch. D-03/D-04, P-02/P-05/P-06/P-08, C-02 and ED-03/05/06/07 govern the implemented S02 behavior. The pure evaluator checks compatibility, current eligibility and common age before projecting every qualifying older ordinary recipient. Verified that newly earned protection affects the next coordinated step and that a later-step audit failure rolls back the earlier assignments, tallies, history and operation outcome.
- Added a regression for a waiting Call Next crossing the reservation activation boundary at the establishment lock. It verifies the selected reason, the bypass and the two-minute start deadline from post-lock time. Browser probes used an isolated synthetic session, an ephemeral server build context, and existing configured FIFO and advanced modes. No product code or deployed configuration changed in this acceptance prompt. S03/S04 lifecycle and S05 scenario acceptance remain with their approved work packages.

## Official Prompt 20 · Arrival and quota integration

- FR-003/004/014, BR-001/002/012 and AC-03/14/16 follow D-01/D-02, P-01 and C-01. Sequence confirmation allocates a display issue on the booked business date and snapshots the admission interval. Verified claim reuses the number and ranks by booking sequence among present eligible customers. Mixed-mode booking in the same session deducts allocated window demand from the shared session budget. Overlapping envelopes remain fail-closed when the allocator cannot establish safe capacity.
- FR-004/006/014, BR-003/015 and AC-14/16/18 follow D-05, P-02/P-03/P-05 and C-02. Reception verification creates an ordered opportunity. The existing policy checks regular compatible demand before selecting a very-early claim. The establishment transaction commits the claim, assignment, release, audit and replay outcome. Conversion requires explicit consent and a valid nominated walk-in session for the same service. It retires any unused sequence number and gives the walk-in a new episode. Assigned early claims retain original reservation terms and the release ledger when service fails, leaving controlled return and restoration to later S03 work. [Lifecycle](../../docs/design/LIFECYCLE_SPECIFICATION.md) · [Transaction protocol](../../docs/design/TRANSACTION_PROTOCOL.md)

## Official Prompt 21 · Recovery eligibility and progress

- Implemented FR-004/006/007/009/011 and applicable FR-013, BR-003/004/005/008/009/010/015 and AC-06/07/13/15/17/18/25. D-01/D-03/D-04/D-05/D-06, P-01 through P-06, C-01/C-02 and ED-14 govern the transaction and precedence. The policy uses recovery entry order, classifies preferential and spare outcomes, and provides deterministic episode-level bypass effects. FIFO keeps returned and late visits in ordinary admission order. The future P-08 replay can reuse the pure state and policy.
- Recovery admission checks the original exclusive deadline, the 60-minute late limit and the session cutoff using post-lock time. If the expiry job lags, admission invokes the existing expiry transition atomically. Late admission consumes its durable latch and never restores quota or reservation preference. The visit chain permits one active alternative. A verified missed return creates a new episode on the same ticket and can consume the missed allowance once. An early claim retains its expressly approved original-window entitlement.
- ED-14 accounting counts same-service ordinary and protected ordinary dispatches only with eligible demand. Temporary absence retains the unused category without accruing progress. No compatible OPEN counter freezes state, while an occupied OPEN counter still counts as operational. Selection resets the chosen category and closes the gate, with independent reset at genuine exhaustion. Full disruption commands remain in S04. [Scheduling design](../../docs/design/SCHEDULING_ENGINE.md) · [Lifecycle](../../docs/design/LIFECYCLE_SPECIFICATION.md)

## Official Prompt 22 · Recovery clarification and persistence

- Voluntary absence removes eligible demand under P-02/P-04. When no qualifying demand remains in that category, unused credits reset unless operational disruption freezes them. ED-14 still prevents temporary absence alone from opening a closed shared gate. Genuine exhaustion with no preserved entitlement reinitializes the gate. The allowance for a verified returning ticket is independent of accrued service credits.
- Replacement follows FR-003/009/013 and BR-001/002/008/012/013/015 under D-01/D-02/D-06 and P-01/P-03/P-05. The existing owner management grant is checked before replay, with current authority over the replacement checked before redelivery. Expiry reconciliation, sorted inventory locks, once-only quota movements, lineage, confirmation count and encrypted new credentials share the establishment transaction. Confirmed children count even when cancelled, withdrawn or expired. Decline records a choice without taking quota or clearing an active alternative.
- Remedial correction follows FR-011/015, BR-015, P-03/P-06 and ED-04. It requires supervisor authority, verified presence, a structured reason, the expected normal ticket, no assignment history and a valid original deadline. V9 retains the invalid attempt and terminal ticket, allows one remedial attempt and one live claim, and reuses the original display and booking order without new quota. [Lifecycle](../../docs/design/LIFECYCLE_SPECIFICATION.md) · [Transaction protocol](../../docs/design/TRANSACTION_PROTOCOL.md)

## Official Prompt 23 · Acceptance findings and boundaries

- Medium, private replacement receipt. The tracking page exposed a Clear receipt button with no click listener, leaving newly issued tracking and management credentials visible after the customer tried to clear the receipt. Wired the control to the existing DOM cleanup and verified in Chrome that both credentials and the receipt link were cleared.
- Medium, early-call recovery write order. The early selection path normalized and could persist recovery state before acquiring inventory and reservation locks. Selection now checks for other eligible tickets before acquiring those locks, and recovery normalization runs after assignment/fairness effects and before accounting, audit and outcome. The MySQL audit failure case asserts rollback of normalization followed by successful normalization on same-key retry. No policy outcome changed. [ED-06](../../docs/design/ENGINEERING_DECISIONS.md) · [Transaction protocol](../../docs/design/TRANSACTION_PROTOCOL.md)
- Prompt 22 resolves the Prompt 21 accounting clarification. When operational, a voluntarily absent category loses unused credits at the end of its eligible demand. Pending demand in the other category preserves that category's progress. A service with no compatible operational counter freezes applicable progress. Temporary absence alone does not reopen a closed gate. The qualifying ordinary dispatch and genuine end-of-demand cases remain distinct. [P-02/P-04](../../docs/planning/APPROVED_REMAINING_DECISIONS.md) · [ED-14](../../docs/design/ENGINEERING_DECISIONS.md)
- Original grace and remedial claim treatment, recovery freeze projections, and readiness are S03 foundations. Controlled operational interruption, preserved-entitlement correction outside the narrow remedy, authoritative outage reconciliation and finalization remain S04 work. Replay scenarios and metrics remain S05 work. Release dependency and image security checks, packaging, secure deployment and verified backup/restore remain mandatory before release. [Backlog](../../docs/planning/IMPLEMENTATION_BACKLOG.md)

## Official Prompt 24 · Counter operation and physical work

- Keep OPEN, PAUSED and CLOSED independent from occupancy. Planned pause retains a valid existing attempt and blocks new assignments. Supervisor closure releases an unstarted call or holds started service. A scoped operator can report an interruption and suspend new calls. Reopening preserves unresolved occupancy. An explicit supervisor resolution checks physical facts and either resumes the same attempt, records verified completion, requeues for a distinct future attempt or records an abort. [P-04 and P-06](../../docs/planning/APPROVED_REMAINING_DECISIONS.md) · [Lifecycle](../../docs/design/LIFECYCLE_SPECIFICATION.md)
- Retain ticket identity, the original reservation and episode on involuntary requeue. Retain original start time, previous assignment and dispatch history, consumed quota and committed bypass/recovery effects. Abort withdraws a linked claim and ends the episode without refunding quota or restoring a consumed late-admission latch. Capacity derives from persisted counter mode and staffing through the existing shared allocator, so advisory availability and authoritative confirmation reflect the same source without a second suspension flag. Confirmed admission uses the original deadline. [C-01 and C-02](../../docs/planning/APPROVED_CONFLICT_RESOLUTIONS.md) · [ED-03, ED-06, ED-07 and ED-14](../../docs/design/ENGINEERING_DECISIONS.md)

## Official Prompt 25 · Compensation, closure and authority

- Reuse remedial check-in and controlled release. A false absence or miss restores the demonstrably ended episode from the recorded event, with a compensating snapshot of the prior end, age, tally, archive and protection. A mistaken start requires an interrupted attempt and verified absence of physical service. It releases the attempt while preserving the original recorded start and dispatch. Recovery restoration requires an erroneous-release record and a dispatch that actually consumed a preference. It restores the individual opportunity without rewriting other recipients' bypasses, service credits or the late-admission latch. [P-03/P-04](../../docs/planning/APPROVED_REMAINING_DECISIONS.md) · [C-02](../../docs/planning/APPROVED_CONFLICT_RESOLUTIONS.md)
- A never-assigned wrong-service walk-in retains display identity and starts a fresh eligibility episode under the destination admission rules. A claimed wrong-service visit is explicitly withdrawn before a separate ordinary admission. The original authorized private status links the alternative, while the original claim, history and consumed quota remain attributable. [Lifecycle](../../docs/design/LIFECYCLE_SPECIFICATION.md)
- Closing uses authoritative scheduled boundaries and separate ordinary, reservation and late-admission cutoffs. Finalization checks live obligations under establishment coordination and reconciles due bookings with the existing quota and expiry path in the same transaction. Explicit unserved disposition preserves the original claim and consumed quota. The persisted session hold is an integration guard for Prompt 26. [C-01](../../docs/planning/APPROVED_CONFLICT_RESOLUTIONS.md) · [ED-06/ED-07/ED-12](../../docs/design/ENGINEERING_DECISIONS.md)
- Staff changes support scoped disablement and revocation with revision changes, the last-active-administrator guard and atomic audit. Supervisor operational audit and administrative audit are separate bounded, allowlisted projections. Structural and scheduling settings remain read-only in the existing administrative surface. [P-05/P-06](../../docs/planning/APPROVED_REMAINING_DECISIONS.md)

## Official Prompt 26 · Offline facts, retention and restoration

- Use one durable establishment hold under the existing command lock. For reported or suspected manual work, isolate normal traffic and restart with the declaration interlock, then explicitly declare and later release the hold. Routine restart retains its original deadline behavior. Valid existing hold, booking, and reconciliation outcomes remain repeat-safe for authorized actors. [P-04/P-05](../../docs/planning/APPROVED_REMAINING_DECISIONS.md) · [ED-06/ED-07/ED-14](../../docs/design/ENGINEERING_DECISIONS.md)
- Record each offline fact with a unique reference and separate observed and recording times. Link interruption and resolution to prior facts, preserve real digital start and completion times, and retain unresolved occupancy until verified. A digital visit completed without a digital start closes without a new assignment or dispatch. Returning a called visit to wait preserves its episode. [C-01/C-02](../../docs/planning/APPROVED_CONFLICT_RESOLUTIONS.md) · [Operations and recovery](../../docs/design/OPERATIONS_AND_RECOVERY.md)
- Use administrator-only dry-run and bounded, explicit cleanup. Protect incident evidence, active work, quota anchors and linked scheduling facts. Expire tracking and encrypted delivery independently of physical deletion. Restore to an isolated schema and use a fresh active encryption key and key ID for writes after restoring a nonce cursor. [P-06/P-07](../../docs/planning/APPROVED_REMAINING_DECISIONS.md) · [ED-12/ED-15](../../docs/design/ENGINEERING_DECISIONS.md)

## Official Prompt 27 · Integrated resilience review

- High, outage hold release blocked every active assignment. A supervisor can now explicitly verify current IN_SERVICE or INTERRUPTED occupancy on the original assignment using an incident observation. V13 extends the allowed observation values. A CALLED, unverified, or conflicting assignment remains a blocker. Successful release leaves existing occupancy and service timestamps intact. [P-04](../../docs/planning/APPROVED_REMAINING_DECISIONS.md) · [Operations and recovery](../../docs/design/OPERATIONS_AND_RECOVERY.md)
- Medium, eligibility for standalone ticket cleanup missed retained CALL and COORDINATE result references. Check both dispatch identity and operation identity before removing associated assignments or dispatch rows. A real MySQL test runs cleanup before and after a retained dispatch outcome expires. [ED-12](../../docs/design/ENGINEERING_DECISIONS.md)
- Medium, the administration surface originally supported disablement and revocation only. Added authorized provisioning and explicit role/counter grants, self-promotion rejection, and revision-checked policy or counter label changes guarded by existing commitments and live work. Provisioning compares a repeated password to the account hash without writing its raw value or a separate password-derived fingerprint to outcomes. Mode, staffing and quota topology use the existing controlled configuration path. [P-06](../../docs/planning/APPROVED_REMAINING_DECISIONS.md)
- The outage interlock is enabled by an operator for known or suspected physical activity. Operators first isolate normal traffic. There is no automatic detection of physical service. The persisted hold gates fresh operations and deadline reconciliation and survives restoration of connectivity. [Operations and recovery](../../docs/design/OPERATIONS_AND_RECOVERY.md)

## Official Prompt 28 · Shared replay decisions and observation boundaries

- Use immutable version 1 workload input and a fresh, deterministic virtual-clock run per policy. Exogenous ties use explicit fixture ordinals and generated tasks use stable allocation order from their causal event. Process completion, boundaries, expiry, customer events, eligibility and recovery, dispatch and recording in that order. An immediate response starts after its call inside dispatch and successful service duration is positive. The horizon is half-open and leaves unfinished assignments and never-started visits visible. [Replay contract](../../docs/planning/REPLAY_CONTRACT.md) · [Replay design](../../docs/design/REPLAY_DESIGN.md)
- Reuse FIFO and ARRIVAL_AWARE_FAIR from DispatchPolicy, including common age and service heads. Strict priority reuses preferred selection and bypass observation without enforcing protection. Recovery uses the shared demand, freeze, two/five progress and gate logic, with its post-dispatch transition also called by live persistence. Re-evaluate each compatible counter after assignment in least-flexible order, breaking ties by stable counter identity. No live mode was added. [C-02](../../docs/planning/APPROVED_CONFLICT_RESOLUTIONS.md) · [ED-05/ED-14](../../docs/design/ENGINEERING_DECISIONS.md)
- Replay projects verified admission and operating facts from the fixture. It preserves original reservation and call deadlines, ends an eligibility episode on voluntary absence, preserves its age on involuntary release, and holds interrupted occupancy until explicit disposition. The event stream captures the source facts for ED-11 interval accounting. Metric aggregation and the complete eight-scenario suite remain separate work. [C-01](../../docs/planning/APPROVED_CONFLICT_RESOLUTIONS.md) · [ED-11](../../docs/design/ENGINEERING_DECISIONS.md)

## Official Prompt 29 · Scenario mapping and comparison

- Use the approved S01 normal mixed, S02 no-shows, S03 priority, S04 missed turn, S05 late arrival, S06 disruption, S07 sequence clinic and S08 closing definitions. Apply the 100-visit reference to S01 and use hand-verifiable cohorts for the others. Hold fixture bytes constant across policies and let assignments and responses drive endogenous time. [Approved contract](../../docs/planning/REPLAY_CONTRACT.md) · [Fixture assumptions](../../docs/design/REPLAY_SUITE.md)
- Preserve the live policy evaluator and recovery transition. The test reconstructs eligibility, qualifying older ordinary bypasses, exclusive timing and active occupancy from recorded events independently of policy selection. Replay reports nominal consumption and release on fixed reservation entitlements for subsequent metrics. Live quota writes and scheduling behavior were untouched.

## Official Prompt 30 · Metric identity and denominators

- Clip all duration intervals to the half-open observation horizon and use integer microseconds. First-start samples require a recorded start, with separate observed unserved and unresolved wait. Use stable visit/attempt identities and fixed origin, service and priority cohorts. Preserve dynamic scheduling reason and recovery participation as distinct breakdowns. Null in JSON represents N/A.
- Apply ED-11 precedence over exclusive counter durations and compute establishment utilization from summed durations. Effective time includes interrupted and called occupancy. Pause does not erase active physical service. Use both offered and admitted completion denominators, and reconcile mutually exclusive outcome categories independently from overlapping never-started attributes.
- Reconstruct qualifying ordinary bypasses from observed eligibility and committed calls. Strict Priority reports observed thresholds without an enforced guarantee. Keep stable fixture, canonical output and metrics hashes in the manifest, and keep runtime, package and dirty-baseline context in separate execution metadata. [Report design](../../docs/design/REPLAY_REPORTS.md)

## Official Prompt 31 · Independent fairness measurement

- Count observed qualifying overtakes without clipping to the enforced two-bypass limit. Reconstruct sequence reservation preference from check-in and time-window preference from the later of check-in and window activation. The tests include a deliberately mislabeled Strict Priority trace to exercise the Fair violation detector and a sequence claim with a later fixture window timestamp.
- Keep the fixed ordinary comparison cohort as non-priority walk-ins. Report reservation origin, service, preassigned priority and actual first-start reason separately. Preserve the event-based ordinary eligibility episode distribution used for the fairness invariant. [Synthetic results](../../docs/design/REPLAY_RESULTS.md)

## Official Prompt 31A · S05 acceptance closeout

- Accepted S05-01 and S05-02 against P-08, the approved backlog, AC-08/17/22 and T-21. The two Prompt 31 findings affect only independent reporting of bypass counts and sequence preference eligibility. Targeted tests and byte-identical suite outputs support their resolution. No critical or high S05 findings remain open.
- Reused the existing clean verification and separate packaged runner executions. P-09 scope and the approved allocations carry forward. Retain S01–S04 CI limitations, Flyway's MySQL 8.4 support warning and mandatory S06 release gates.
- Fingerprint only the approved product and evidence paths. Distinguish the approved baseline, the dirty package identity and the exact publication diff. Preserve accepted Prompt 28–31 evidence as byte prefixes and exclude the unrelated workflow skill.

## Official Prompt 32 · Production startup and same-line security patches

- Reject absent production delivery keys, invalid keyring syntax and reuse of the same AES material under multiple IDs. Keep local startup without delivery enabled. Preserve database allocation, associated data, conditional redelivery and authorized replay behavior.
- Explicitly ignore forwarded headers by default in production. Final ingress verification includes TLS, trusted proxy hops, body limits and client-address behavior. A private external datasource and an externally provisioned initial administrator remain part of the S06 deployment procedure.
- Pin Tomcat 10.1.63 and Jackson 2.21.9 within their existing lines. Leave Connector/J 26.10.0 in place as the sole packaged JDBC driver. Preserve the Flyway MySQL 8.4 support warning and validate clean and populated schemas. [Release readiness inventory](../../docs/design/RELEASE_READINESS.md)

## Official Prompt 33 · Local deployment preparation

- Keep the approved one-application, authoritative MySQL, Docker Compose architecture. Add Nginx as the HTTPS ingress boundary, leave the existing development Compose file intact, publish no app or database port, and keep MySQL on an internal network.
- Pin the Java 21 build/runtime bases by their recorded OCI manifest digests and enforce Maven artifact checksums in the container build. Run the application as UID/GID 10001 with a read-only root filesystem, bounded heap, graceful shutdown and external file-backed secret inputs.
- Preserve production's default forwarded-header ignore setting. The ingress overwrites forwarding headers and access logs omit paths and referers. An eventual hosting trust policy, certificate lifecycle, log retention system and first administrator provisioning flow require owner decisions.
- Keep the app on `server.forward-headers-strategy=none` for this boundary. Nginx overwrites inbound forwarding metadata and rewrites absolute upstream HTTP redirects to HTTPS using the incoming authority. This avoids enabling broad forwarded-header trust and was exercised with spoofed headers through loopback TLS. The public Host allowlist and certificate name remain target-specific owner decisions.
- Docker Scout 1.28.0 was available but refused vulnerability analysis until the operator signs in. No credential was provided. Keep the application, MySQL and ingress image-scan gate incomplete until a current scanner and vulnerability database can assess the exact image digests. Do not infer zero findings from the earlier Maven OSV dispositions.

## Official Prompt 33A · Security decision boundary

- Keep the exact Prompt 33 candidate and immutable MySQL/Nginx references unchanged during assessment. Official Trivy 0.77.0 with fresh OS/Java databases found two Critical Spring WebMVC matches in the packaged application libraries and two Critical matches in the MySQL image (`certifi` inside MySQL Shell and Go stdlib inside `gosu`). No Critical was reported in app OS or Nginx packages. All findings, including entries without a fixed version, remain in the complete JSON reports. [Assessment](../../docs/design/RELEASE_SECURITY_ASSESSMENT.md)
- Spring's CVE-2026-47890 requires SSE view fragments and attacker control of streamed data; CVE-2026-47884 requires XsltView and a catch-all implicit-name view route. Current controllers/configuration do not supply those paths. Treat this as current-configuration applicability evidence, not a patch or automatic exception. Spring rates the issues Low/Medium while GitHub/OSV rates both Critical; retain the Critical release blocker until a supported remediation or approved formal non-applicability decision satisfies AC-27.
- Do not overlay Spring Framework 7 on the Boot 3.5 dependency graph. A supported Boot 4.0.10 migration requires coherent MVC, Security, Servlet 6.1/Tomcat 11, Jackson, JPA/Hibernate, Flyway and test-stack work. The owner must choose between a supported commercial 6.2 patch, an open-source Boot 4 migration, or an explicitly reviewed non-applicability disposition under the existing release gate. No migration, purchase or exception was authorized in Prompt 33A.
- The pinned MySQL digest has two separate Critical component findings with reported fixes. A newer MySQL image must be selected and scanned as a new candidate, then real-MySQL migration/restore and deployment checks repeated. App base glibc and Nginx BusyBox High findings also require reviewed patched base/ingress candidates. No image was replaced silently.

## Official Prompt 33B · Owner-approved Spring migration

- On 2026-12-12 the owner explicitly approved SD-01, Spring Boot 4.0.10 migration; SD-02, a patched MySQL 8.4 LTS image; SD-03, patched Java and Nginx images; SD-04, the stated residual vulnerability policy; and SD-05, separate remediation and verification checkpoints. Prompt 33B implements **SD-01 only**. SD-02/03 implementation remains in Prompt 33C; final integrated image verification remains in Prompt 33D. These approvals do not authorize a public deployment or individual security exception.
- The coherent Boot 4.0.10 graph manages Framework 7.0.11, Security 7.0.9, Tomcat 11.0.27, Hibernate 7.2.25.Final, Flyway 11.14.1 and the already approved Connector/J 26.10.0. Remove the old Tomcat 10 override and redundant MySQL override. Retain Jackson 2.21.9 for stored/replay JSON through Boot's deprecated Jackson 2 bridge while MVC uses Jackson 3.1.8; plan a separate deliberate bridge removal with contract verification. Do not overlay Framework 7 on Boot 3.5.
- Preserve the existing session-fixation test and explicitly rotate an existing staff session ID in the Security 7 login success handler. The full integration suite and the container browser login/logout checks passed after this change. Flyway V1–V13, approved queue rules, security controls and replay fixtures were not changed.
- The two previous Critical Spring WebMVC matches are resolved for the Prompt 33B application library inventory by installed Framework 7.0.11, beyond the upstream 7.0.9 fixed line. Current Trivy and OSV returned no application-library matches across 99 packaged coordinates. The unchanged MySQL image's two Critical findings and base/ingress findings remain open; SD-04 requires individual later review and grants no blanket acceptance.

## Official Prompt 33C · MySQL image selection blocked

- SD-02 authorizes a patched MySQL 8.4 LTS image, not a change to the zero-unresolved-Critical gate. Current Docker Library 8.4.13.1 (`mysql:8.4`) still contains `certifi` 2026.2.25 and `gosu` Go stdlib v1.24.6; Trivy reported two Critical rows. It cannot be selected.
- Oracle Container Registry's supported Community Server 8.4.13.1 image has patched `certifi` versions and no detected `gosu`, so its exact scan has zero Critical rows. It also has 88 High rows with reported fixes, principally older Oracle Linux 9.8 packages and Python libraries. SD-04 requires compatible supported remediation or individual owner approval; it does not automatically accept these findings. Oracle warns that altered images lose its support. Do not silently derive a custom updated database image or accept the High rows.
- The owner must select a path: wait for a patched official 8.4 image, authorize investigation of a derived image with explicit support trade-offs, or authorize package-specific applicability review and individual High exceptions. No path is approved here. The previous Dockerfile/Compose references remain in place. SD-03 Java/Nginx image work and all candidate verification are deferred until database image selection is resolved; Prompt 33D is not started.

## Prompt 34 · Owner direction for private product acceptance

- The owner approved a persistent private local deployment before manual product acceptance. Public deployment is not approved; free or temporary external hosting will be evaluated separately during release preparation. Full manual acceptance follows local deployment.
- SD-06 through SD-10 remain effective; keep Java 21, Spring Boot 4.0.10, MySQL 8.4.13, Nginx and existing image pins frozen. SD-04 and its zero-unresolved-Critical public deployment gate remain effective. No security exception is granted.
- The accepted Prompt 33D artifact and existing production Compose architecture are reused without source, application, dependency, image, migration or business-rule change. Local use is synthetic and loopback-only; this is not a public release or a security-gate disposition.

## Official Prompt 33C-A · Revised owner direction and pending dispositions

- **SD-06:** retain the existing digest-pinned MySQL 8.4.13 image for assessment. **SD-07:** do not pursue custom or derived MySQL images. These supersede Prompt 33C's proposed candidate replacement/derived-image paths, but do not retroactively change its observed scans or accept the old image for release.
- **SD-08:** assess exact installed vulnerabilities against actual deployment and maintenance paths. The `certifi` Critical in installed MySQL Shell is **insufficiently assessed for a non-applicability disposition** because administrative outbound TLS use remains possible; the `gosu` Go TLS Critical has a **proposed** non-applicability based on upstream UID-switch/exec source and the vulnerability's TLS session-resumption prerequisite, pending exact-binary reachability confirmation and owner acceptance. Both scan rows and the Critical gate remain open.
- **SD-09:** freeze the currently pinned Java and Nginx images. Their fixable High findings remain pending individual SD-04 decisions; the freeze is not a vulnerability exception. **SD-10:** resume S06-01/02/03 delivery, carrying forward Prompt 33B tests, replay and browser evidence with its original scope. Prompt 33D exact-candidate verification and later public deployment require separate authorization and gate completion.
- Owner decisions before release: approve or reject each evidenced Critical non-applicability proposal after the missing maintenance/binary evidence is supplied; select compliant treatment for fixable app/MySQL/Nginx Highs and classified Unknowns under SD-04; decide hosting, certificate/hostname, secrets, backups, operations and publication. No individual exception or public release was approved by this record. [Assessment](../../docs/design/RELEASE_SECURITY_ASSESSMENT.md#prompt-33c-a-technology-freeze-and-focused-disposition--december-13-2026)

## Official Prompt 33D · Local pass and public gate hold

- Preserve SD-06–SD-10 and the exact Prompt 33B app image/JAR identity. Fresh Maven, replay, packaged-image, loopback browser, restart and isolated restore verification passed without application source, dependency, Dockerfile, Compose or migration change. The frozen candidate is ready for owner-managed Git review, not public deployment.
- Current pinned Trivy still reports `CVE-2026-144304` (`certifi` in MySQL Shell) and `CVE-2025-68121` (Go stdlib in `gosu`) as two MySQL Critical rows. The 33C-A non-applicability proposals remain unapproved. Current data also adds 26 fixable MySQL OpenSSL High rows and 17 app OS Medium rows. SD-04 requires individual disposition; neither local tests nor the freeze grant an exception.
- A single-instance restart caused approximately ten seconds of HTTP 502 before readiness recovered. The runbook now calls for a maintenance window and post-restart health verification. The local isolated restore preserved logical bytes/V13 and decrypted a retained delivery; it is not target-host recovery or availability proof.
- **Local engineering gate passed; public deployment gate remains blocked.** Remote CI, target-host prerequisites, security dispositions, first-administrator/operations decisions, demo/submission and final owner acceptance remain open. No Git integration occurred. [Record](../../docs/design/INTEGRATED_VERIFICATION_33D.md)

## Prompt 34C · Booking limit and diagnostic response

- The owner supplied a 409 `INVALID_STATE_TRANSITION` response with active-limit detail and authorized focused verification/fixes. D-02/D-06/P-03/P-05 booking, quota, idempotency, claim and maximum-three active-unclaimed semantics remain unchanged.
- The persistent database aggregate was two active reservations across one anonymous context, one each for Collection and Registration on 2026-12-15. Without the browser cookie, the captured request cannot be tied to that inspected context or exact state at request time; no root cause is claimed for that request.
- Confirmed contract defect: ordinary duplicate service/date and active-cap rejection shared one error code/detail. Ordinary bookings now return distinct stable `DUPLICATE_SERVICE_DATE` and `ACTIVE_BOOKING_LIMIT_REACHED`; replacement same-chain conflicts retain their prior code. Customer messages map the codes to safe actions. API responses now log sanitized matching correlation/status/code/method/route, without body, credentials, details, or a stack for expected rejection.
- Build a separate local app candidate only. The owner acceptance deployment remains on Prompt 33D until explicit owner approval to switch; the documented app-only procedure preserves MySQL data, secrets and TLS material. No vulnerability exception is granted and the SD-04 public release gate is unchanged.

## Prompt 34C.1 · Owner authorization to activate verified app candidate

The owner authorized switching only the app service to the verified Prompt 34C local image. The update retained the existing MySQL 8.4.13 image/container/volume and data, Nginx image/container/TLS configuration, secrets and local loopback boundary. This authorization is specific to private local manual acceptance and does not grant an SD-04 vulnerability exception or authorize public release. The prior app image remains the documented rollback target.

## Prompt 34D · Customer Experience V2

Owner-authorized scope preserved the technology freeze and business rules. My Visits derives identity from the existing anonymous cookie and requires explicitly bound VIEW/MANAGE resource grants; possession of context alone gives no visit authority. The allowance uses the same count query as booking enforcement. Credential replacement retains current MANAGE scope, expected credential ID, reason, CSRF, idempotency and revocation. The approved `/staff/credentials/recovery` design endpoint remains absent from application source and is an unresolved P0 gap; no substitute recovery mechanism was invented. Only CSP `img-src` gained `data:` after identifying embedded images in local Bootstrap CSS. Public security status is unchanged.

## Prompt 34D.1 · Private Customer Experience V2 activation

Applied only the explicitly authorized application image override. MySQL/Nginx identities and existing volume/secrets/TLS were retained. The database's anonymized pre/post counts for contexts, reservations, credential scopes, staff accounts, audit events, operation outcomes, delivery records and Flyway V1–V13 matched byte-for-byte. No new migration or business-rule decision was made. The Prompt 34D image remains local rollback-independent and the Prompt 34C app image remains the rollback target. Public deployment remains blocked under SD-04. A previous isolated no-context My Visits smoke recorded 404 while this persistent deployment returned 401 `AUTHENTICATION_REQUIRED`; both denied access, the API contract documents current source behavior, and no authenticated visit access is claimed.

## Prompt 34D.A.1 · Product positioning and configuration boundary

The owner-approved industry-independent product identity is reflected in the generic QueueNexus landing page; diagnostic-centre services remain synthetic demonstration data. Deployment remains single-establishment under the approved architecture: no SaaS or multi-tenant capability is implied. Booking mode derives from authoritative session configuration; customers cannot override it. Sequence booking uses the server-provided session inventory option and displays only actual server-issued token/session data. Scheduling policies remain separate from booking mode. Existing limits, duplicate rules, quota, cutoffs, idempotency and recovery semantics are unchanged.

The configuration audit found no supported product workflow to provision a second synthetic establishment and the existing seed creates only time-window sessions. These are documented capability gaps for later administration work; no persistent DB mutation or new schema was introduced. Browser checks remain pending due unavailable browser host. Staff-assisted credential recovery P0 and SD-04 public-release security blockers remain open; this checkpoint grants no exception.

## Prompt 34D.A.4 · Approved SaaS architecture amendment

Recorded owner approvals SA-D01–SA-D10 with their canonical meanings. SA-D04 (separate platform authority) is distinct from historical SD-04 (zero unresolved Critical release policy); SA-D06 (manual activation) and SA-D09 (technology freeze) do not rename historical SD-06–SD-10. SAAS-01–20 remain requirements, not decision IDs. Reuse establishment as the one-client tenant, shared app/MySQL, same-origin `/t/{slug}`, separate platform realm, layered isolation, manual entitlement, unchanged V1–V13 and preserved scheduling rules are approved as architecture direction. Exact V14+ SQL, bootstrap/MFA/recovery, slug policy, suspension effects, permission ceiling, config effective dates, support access, credential recovery proof, enquiry privacy/contact, promotion consent and delivery dates remain open. No implementation or migration authorization is inferred. The complete stated scope exceeds confirmed 38.4h and realistic 72h estimate exceeds conditional 57.6h; scope/date reassessment is required. No security exception or public release approval is made.

## Prompt 34D.A.5 · SA-D11–SA-D20 and remaining approval gates

Recorded owner decisions SA-D11–SA-D20 as approved direction. MFA deferral is limited to local competition MVP; internet exposure still requires separate platform-auth review. Migration direction is approved but exact DDL/backfill is not. Recommends slug regex/deny-list, tenant state matrix and separate platform/session realms for implementation review. Lifecycle preserves all existing customer obligations during suspension. No platform impersonation.

Proposed supervised credential recovery requires a current anonymous context already bound to the visit plus same-tenant enabled supervisor attestation under an owner-approved human verification procedure; no raw credential retrieval, no PII/document/OTP. Existing MANAGE+context uses existing self-service route; all credentials and context lost fails closed. The context+supervisor proof is NOT approved yet.

The owner confirmed 52.8 productive hours through Dec 23. At a realistic 72-hour reduced competition estimate, capacity gap is 19.2h before contingency or 24h with 4.8h reserved. The date/scope must be revisited; do not weaken isolation, P0 recovery or verification. No application or SQL migration executed.


## Prompt 35A.1 · SA-D21–SA-D26 and migration review disposition

Recorded the owner-approved SA-D21–SA-D26 direction in `SAAS_OWNER_DECISIONS.md`. SA-D21’s existing-establishment identity was verified from the isolated V13 copy; the existing UUID is retained, and the proposed `citycare-diagnostics`/ACTIVE/ACTIVE mapping remains pending exact SA-D20 package approval. SA-D22 requires 3–63 lowercase stable slugs; corrected V14/V17 definitions use `VARCHAR(63)` and V17 tracks first activation. SA-D23 preserves existing customer obligations during suspension. SA-D24 remains conditional; source provides bound VIEW/MANAGE grants, but no independently verified human identity proof for lost-all-authority recovery. SA-D25 remains pending; SA-D26 retains Dec 23 while the realistic estimate remains above 52.8 productive hours.

The 34DA5 auto-`LOWER(code)` update and `COALESCE`-based ownership derivations are superseded by explicit validated placeholder mapping and exactly-one-parent CASE/backfill. Strict time-window intervals, consent reference, exact FK metadata/actions, atomic ceiling revocation, relation coverage and ACTIVE-entitlement/timestamp checks are documented. Owner approval is still required before any migration execution.


## Prompt 35A.3 · SA-D27–SA-D34 execution disposition

The owner approved the exact package and mapping for isolated rehearsal and
subsequently approved the fixture-only continuation. The inherited staff-role
fixture was corrected by choosing an unused permitted role, and a claim test
fixture was corrected by removing an unrelated existing claim so the intended
constraint could be reached. Neither change touched the approved SQL.

Adopted the reconciled planning document from approved artifact SHA-256
`2f2fea640bff2d1513b4988118bf720c4ab52e86392baf8621f77b5f625489bb`. Only status and execution wording were updated at
adoption. The former repository document SHA-256 was `29e97db453c9a12a5e7f33caa8c497a3844658973bc0fff34d5c0771fc9eea42`.
The distinct missing A.5 checksum remains in the reconciled document.
This adoption is a documented replacement baseline, with no claim of
byte-for-byte recovery of A.5.


## Prompt 35B.1 · Assignment disclosure and adoption scope

The actual scoped assignment lookup deliberately maps a foreign UUID to the
existing missing-resource response. The failing historical test expected
403. The continuation reproduced 404 on the fingerprinted source and
corrected the test to assert equivalence with a nonexistent UUID and no
database mutation. Production authorization behavior remains as implemented.

SA-D35 adopts the fingerprinted continuation work within the existing
approved boundaries. It does not certify every required two-tenant case.
The prior 35A.3 mismatch evidence remains part of the checkpoint record.


## Prompt 35B.2 · Test fixture and gate disposition

The real scheduler methods are invoked directly with controlled test time
and production service dependencies. Administrative permissions are
seeded and revoked through disposable SQL fixtures, while actual authority,
current-grant replay checks and administrator protections are exercised
through the application API. No approved product semantics were changed.
The inactive build stays gated by outstanding mandatory evidence.

## Prompt 35C · Grant provenance boundary

SA-D36–SA-D39 are approved. V16 requires a tenant staff grantor for each
permission grant; platform-origin initial grants have no direct platform-actor
reference. No self-grant attribution convention or migration exception has
been approved. No platform implementation was introduced in this checkpoint.

## Prompt 35C continuation · Independent work authorized

The owner authorized platform components that do not depend on the unresolved
initial-grant provenance or password-bearing idempotency contracts. Those
operations remain pending; no migration exception or grant-attribution
convention was introduced.
## Prompt 35C.2

SA-D40–SA-D46 approve platform/staff grant origins, versioned HMAC fingerprints,
minimal branding, 30-day outcome retention, actor-first locking and V18.
The earlier 35C provenance and replay design blockers are superseded by these
decisions; final integrated verification remains open.
## Prompt 35C.3

No new owner decision was needed. Platform mutation source locks the current
actor, checks outcome/audit state, then locks the target establishment; cleanup
locks outcomes without acquiring actors, so it adds no reverse actor lock order.
Full release gates remain unchanged.
## Prompt 35D · Configuration safeguards

Profile, service and permission mutations use tenant coordination, current
delegated authority, idempotency and transactional audit. Service duration
changes do not rewrite session snapshots; disabling rejects unresolved sessions
or visits. No migration or new scheduling semantics were introduced.

## Prompt 35D.1 · Session configuration boundary

Future sessions are created through the tenant admin API with resolved tenant
identity, current delegated permissions, a configuration-version check and
transactional audit/idempotency. Session-service duration is snapshotted from
the current service configuration. Time-window and sequence inventory use the
existing booking semantics; no new scheduling policy or migration was added.
Per-counter staffed intervals are constrained to session/grace bounds and
overlap is rejected. Existing-session edits and mutable quota changes remain
open for implementation rather than being inferred from this creation API.

## Prompt 35D.2 · Session and capacity edits

Session edits are limited to future SCHEDULED sessions and are rejected once
any reservation, ticket or assignment exists; replacement of session service,
staffing and inventory rows remains atomic. Future inventory capacity changes
cannot go below used quota, cannot proceed when customer obligations exist, and
capacity increases must fit the session's shared staffed-minute reservation
budget. The fixed-clock non-UTC test failure was isolated to test JDBC timezone
configuration, not application time handling: Testcontainers URLs now specify
UTC, matching the application datasource's UTC session initialization.

## Prompt 35E · Customer-facing public experience

Implemented a generic marketing homepage, a static synthetic demo, and a
consent/lifecycle-filtered featured profile projection. Added the public
business enquiry API with fixed recipient, protected opt-in SMTP configuration,
CSRF, validation, a 16 KiB aggregate body cap, honeypot, bounded peer rate limit,
and no lead persistence. Unit tests use only a mocked mail transport. Live
Gmail delivery and real browser accessibility remain unverified.
Ingress abuse limiting uses Nginx `$binary_remote_addr` at five requests per
minute with a burst of three; application peer throttling is a bounded
backstop and does not trust forwarded headers. Ingress throttling returns a
no-store RFC 9457 problem response.

## Prompt 35F.1 · Recovery authorization and complete loss

SA-D49–SA-D51 are approved and recorded in the owner register. Recovery accepts
only a live exact-visit credential plus current supervisor authority. A VIEW
credential can replace VIEW only; unrelated scopes and existing visit state are
preserved. A revoked credential is proof only for the identical, already
committed operation binding and only while its encrypted delivery remains
available. Complete credential loss remains a fail-closed digital recovery case
under SA-D51; it is not credited as a passed recovery capability.

## Prompt 35G · Integrated Build result

The final 57-unit/140-real-MySQL suite and all 24 canonical replay outputs
passed. The inactive candidate built and passed isolated V18 readiness, HTTPS,
platform and tenant-routing smoke. No persistent container was started.

Build closure remains partial because the verified original populated V13
backup and row-level digests are unavailable, so migrated-row preservation
cannot be established. The exact current MySQL image scan retains two Critical
findings under SD-04; app and Nginx image results and the 103-JAR scan are in the
security assessment. Tenant staff provisioning still uses the approved legacy
replay behavior: after account password change, an otherwise same-key retry
conflicts because the stored BCrypt verifier no longer matches; no password,
password hash or unkeyed password fingerprint is persisted. A broader SA-D41
application to tenant staff provisioning has not been approved.

## Prompt 35G.2.1 · Applied decisions and verification gaps

SA-D52–SA-D56 are recorded in the owner register. New tenant provisioning
uses versioned keyed HMAC in existing outcome fields; the historic replay path
is retained. The acquired V13 baseline row comparison passed. Final regression
passed; same-key concurrency passed in a subsequent targeted test; injected rollback
and the full authorization matrix specific to the new replay path remain pending. No release
security exception or persistent activation was authorized.

## Prompt 35G.2.2 · Tenant replay verification

The remaining requested targeted checks passed. Existing tenant outcome
retention permits replay while an expired outcome remains stored; following
cleanup, the identical staff provisioning request conflicts on the existing
tenant username without changing the password or audit. SA-D44 applies to
platform outcomes and was not silently extended. Build verification is ready
for owner finalization; SD-04 public-release blocking and other release gates
remain open.

## Prompt 36 · Outcome expiry and Build exit reconciliation

P-06 and SECURITY_DESIGN set 30-day operation-outcome retention and protected
cleanup. OPERATIONS_AND_RECOVERY explicitly requires access-time expiration of
tracking authority and encrypted delivery; it does not state that a retained
tenant business outcome stops replaying at its cleanup eligibility boundary.
SA-D44 imposes an explicit immediate expired-key conflict for platform outcomes.
The focused tenant test's retained replay and post-cleanup username conflict
therefore do not establish an observed conflict with a mandatory tenant
expiry-at-access rule. Current authentication and authorization, HMAC key
availability and separate credential/delivery expiry remain required. This
conclusion does not create permanent tenant idempotency keys after cleanup.

The 35G.2.2 readiness verdict is preserved as historical evidence. Prompt 36
found that SaaS delivery baseline section 2/SaaS-07 explicitly requires
responsive/browser/staff checks. Existing candidate-era evidence supports a
homepage browser smoke and HTTP/template checks, not a completed representative
client and staff browser check against the final candidate. Comprehensive
browser/accessibility acceptance is separately retained for Stage 4; this
missing minimum Build check is not claimed passed or waived.

## Prompt 36.1 · Minimum browser gate remains open

The available browser control host could not create a browser session.
Installed Chrome alone does not establish that the authorized interactive
customer/staff scenarios or responsive checks were executed. The owner has
not waived the Build gate; retry with an available browser-control host.

### Prompt 36.2 · Build browser evidence disposition

The installed Chrome provided a safe alternative to the unavailable browser host: sandboxing and TLS verification remained enabled, with a temporary profile and loopback CDP. The reception page omitted the shared receipt template, so a successful walk-in had no visible receipt. Adding that existing fragment was a scoped UI correction; a rendered-page real-MySQL assertion and a browser recheck passed. The minimum Build browser gate can proceed to owner signoff. No scope, scheduling, migration or security decision changed. Full Stage 4 browser/accessibility and SD-04 remain open.

The rebuilt image received an exact pinned-Trivy OS scan with unchanged findings; the nested-library scan applies by byte identity. The MySQL SD-04 blocker remains unchanged.
