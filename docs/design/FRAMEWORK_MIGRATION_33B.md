# Prompt 33B · Spring Boot 4 migration

Owner approvals SD-01–SD-05 were supplied on 2026-12-12. This checkpoint implements SD-01, the Spring Boot 4.0.10 migration. SD-02/03 image replacements belong to Prompt 33C; integrated release security verification belongs to Prompt 33D. No public deployment was performed. The approved single-instance modular monolith, Java 21, MySQL/InnoDB and Flyway V1–V13 remain in place.

## Dependency graph

| Component | Prompt 33A candidate | Prompt 33B candidate |
| --- | --- | --- |
| Spring Boot | 3.5.16 | 4.0.10 |
| Spring Framework / WebMVC | 6.2.19 | 7.0.11 |
| Spring Security | 6.5.11 | 7.0.9 |
| Embedded Tomcat | 10.1.63 | 11.0.27 |
| Hibernate ORM | 6.6.53.Final | 7.2.25.Final |
| Flyway | 11.7.2 | 11.14.1 |
| Testcontainers | 1.21.4 | 2.0.5 |
| MySQL Connector/J | 26.10.0 | 26.10.0, exactly one runtime copy |
| Jackson | 2.21.9 BOM | Jackson 3.1.8 for Boot MVC; Jackson 2.21.9 for preserved stored/replay contract |
| Java | 21.0.13.1 | 21.0.13.1 |

The Maven parent and MVC, Flyway and test starters were moved as one Boot 4 graph. The old Tomcat 10 override and redundant MySQL version override were removed after confirming the managed versions. The Boot-managed Jackson 2.21.8 line was retained at the earlier security-reviewed 2.21.9 BOM through `jackson-2-bom.version`; Boot 4's Jackson 3 handles MVC while the deprecated `spring-boot-jackson2` bridge keeps the existing Jackson 2 code and stored JSON readable. This is a compatibility bridge requiring a later deliberate Jackson 3 migration and contract verification. No Spring Framework 6 or WebMVC 6.2.19 remains in the packaged runtime.

Spring Security 7's form-login path did not rotate the MockMvc session ID in the inherited fixation test. The successful login handler now rotates an existing session ID before recording staff authentication time. The existing test assertion was preserved, and the focused FoundationIT suite, complete integration suite and container browser login/logout passed. Test infrastructure changed only for Boot 4's `AutoConfigureMockMvc` package, Servlet web-context package, and Testcontainers 2 MySQL class/artifact. No test was removed or weakened.

## Contract and local verification

The final offline Java 21 command `TZ=UTC mvn -o -B -ntp clean verify` passed 44 unit and 97 real-MySQL integration tests with zero failures, errors or skips. The integration suite exercised fresh and populated V1–V13 migrations, Hibernate validation, backup/restore, transactional rollback, idempotency, concurrency, credential record reading and authorization. The unchanged JaCoCo scope reported 92.21% overall line and 75.29% branch; policy plus queue was 96.78% line and 81.37% branch, unchanged at the core line gate.

The migrated package reproduced all 24 deterministic scenario-policy outputs with separate JVMs, forward English/US and reversed Turkish/TR order. Deterministic report artifacts were byte-identical to the accepted S05 and pre-migration S06 baselines; only approved execution metadata was excluded. The matrix SHA-256 remains `d30a2455682d970ddfc90afab144446c458b7a55976fa7bb02a6796d03453e85`.

The exact local application image is `sha256:b3e7099e6638f5236099ed359b8461495a2099fd0f460aeb211d09a0182c9bdb` (linux/amd64, no registry digest). Its JAR matched the clean Maven JAR byte for byte at SHA-256 `3522396974d901798e934ba7c9e5adb6a397c02518631292ce0f4209475f7289`. The pinned Prompt 33 Java, MySQL and Nginx bases were retained for this checkpoint.

An isolated loopback HTTPS Compose stack applied V1–V13 on MySQL 8.4.13, started the production-profile app with private MySQL networking and file-backed secrets, and passed the inherited 17 browser checks. Those checks covered staff login/authorization/logout, CSRF, anonymous context and booking, opaque credential delivery, cache controls, Secure/HttpOnly/SameSite cookies, security headers, management restrictions and readiness/liveness. One synthetic reservation and one credential-delivery record survived an application restart. The app and database published no host port; only Nginx published loopback TLS. After restart readiness recovered to 200; an immediate transient 502 during restart was recorded. Client forwarding spoof headers did not affect the served HTTPS page. The task-owned Compose containers, networks and synthetic volume were removed after these checks.

The first local fixture run failed because `local` profile did not import the production profile's config tree. A second failed attempt tested newline formatting, which was not the cause. The corrected disposable local seed used `SPRING_CONFIG_IMPORT=optional:configtree:/run/secrets/`; production itself already imports this path. Neither attempt changed application source, migration files or the image. The failed logs remain in private evidence.

## Scope and gates

This work maps to approved S06-01, NFR-004/005/007/008, FR-017, BR-007/013/014, AC-21/25/26/27 and T-16/17/19/20/22 as recorded in the [backlog](../planning/IMPLEMENTATION_BACKLOG.md), [requirements](../REQUIREMENTS.md), [acceptance criteria](../ACCEPTANCE_CRITERIA.md) and [test strategy](TEST_STRATEGY.md). The deterministic comparisons follow the [replay contract](../planning/REPLAY_CONTRACT.md). These checks are local; exact remote CI, target deployment backup/restore and final image security gates remain open.

Authoritative references: [Boot 4 requirements](https://docs.spring.io/spring-boot/4.0/system-requirements.html), [Boot 4 migration guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide), [Boot 4 dependency coordinates](https://docs.spring.io/spring-boot/4.0/appendix/dependency-versions/coordinates.html), [CVE-2026-47890](https://spring.io/security/cve-2026-47890/), [CVE-2026-47884](https://spring.io/security/cve-2026-47884/).
