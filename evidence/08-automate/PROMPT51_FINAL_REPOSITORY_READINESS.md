# Prompt 51 — Final repository readiness and owner Git handoff

**Execution:** December 24, 2026. **Candidate:** dirty, uncommitted `main` at `29f790f96fbe9378d887551be29f5e9bf24f70ec`. This is repository-side and isolated synthetic verification, not a clean committed release, remote CI run, owner manual acceptance or public deployment. Extensive preexisting Stage 4–8 changes were preserved. SA-D114–SA-D121 in the [canonical owner record](../03-build/SAAS_OWNER_DECISIONS.md) approve the eight Prompt 51 work items, including the `qn441` and MAN-052 safeguards.

## Artifact and build

The repository [Dockerfile](../../Dockerfile) runtime was changed only from the older Temurin Java 21 digest to the previously verified linux/amd64 `sha256:48841ca9a17ccf207f8dcdb68fb35032e1994620c3a2458868ffbcd5afe9c3ba`. Build stage, Java 21, non-root UID/GID `10001:10001`, application startup and unrelated dependencies were not repinned. Java was 21.0.13.1; Maven Wrapper was 3.9.14. `docker build --platform linux/amd64 --pull=false -t queuenexus:prompt51-final-candidate .` used the repository Dockerfile and succeeded with cached approved layers. The local application image/index ID is `sha256:91e040471e3bcb3e565c964f2f9c2c4b81abc300fdf8beac289ac04b97ae6a4f`; image config ID is `sha256:6e9859abd767f5ba1a6383dc041622eb7cd0c8e08e349a8ac2e05740d7b3b5d3`. Embedded JAR SHA-256 `2492aa9e0b5a48ba6e26500199921b3480eda92cb3974186a6d896bfd3e1d672` matched the final Maven target and prior corrected artifact. Tomcat core, EL and WebSocket are all 11.0.30. Docker's image Created timestamp predates this build because layers were cached; bit-for-bit index reproducibility or a clean-release build is **not established**. The [sanitized candidate manifest](../07-ship/PROMPT51_CANDIDATE_MANIFEST.json) records the exact identities, evidence hashes and blockers.

## Integrated verification and CI

One `clean verify` used Java 21, the existing Oracle-provisional integration setting, and a resolved Mockito Java agent. It **passed 66 Surefire unit tests and 150 Failsafe real-Oracle-MySQL integration tests**, zero failures/errors/skips (26 report XML files). The normal lifecycle did not duplicate integration classes. JaCoCo overall was **5385/5927 lines (90.86%)** and **3092/4400 branches (70.27%)**. Combined `io.queuenexus.policy` and `io.queuenexus.queue` was **1475/1531 lines (96.34%)** and **836/1036 branches (80.69%)**. [AC-27](../../docs/ACCEPTANCE_CRITERIA.md) and [delivery baseline](../../docs/planning/DELIVERY_BASELINE.md) require **80% combined core scheduling line coverage**; [check_coverage.py](../../deploy/check_coverage.py) enforced it on this report. A synthetic 50% XML fixture was correctly rejected. Overall and branch percentages are measurements, not invented gates.

The [CI workflow](../../.github/workflows/s00-ci.yml) retains one full `clean verify` with Testcontainers and a resolved Mockito agent, adds the approved core coverage gate, and adds a dependent exact-artifact release-security job. A developer can use `./mvnw -Dtest=ClassName test` for a unit class, `./mvnw -DskipTests -Dit.test=ClassName verify` for a selected integration class, and `./mvnw clean verify` for the mandatory complete lifecycle; the selected integration command must avoid also selecting the same class through Surefire. See [operator guidance](../../deploy/README.md). The workflow was YAML parsed locally; **it has not run from a committed branch on GitHub**. GitHub's build, pull, database refresh, cache and artifact-upload behavior remain for remote verification.

## Oracle initialization, isolation and recovery

The official Oracle MySQL 8.4.13.1 linux/amd64 image was retained at `sha256:c01dbe11c31f1a0c417eac202afbfba98b2a6fdbfd023eabe4f50c326f1ff55c`. Its entrypoint uses `MYSQL_ROOT_PASSWORD` as a **file path**, not Docker Library's `_FILE` convention; its stock application-user path expects a literal password. The new [private overlay](../../compose.oracle-private.yaml), sourced [init script](../../deploy/mysql/oracle-app-user.sh), and guarded [ops.py](../../deploy/ops.py) implement file-backed distinct root/application secrets and a database-scoped dedicated account without modifying the official image. The guard rejects absent/invalid secrets and a changed provisional image digest before Compose. Existing volumes are not reinitialized.

On isolated `qn51pack` with task-only `.env.qn51`, 0600 synthetic secret files, loopback port 18496 and fresh volume, the official entrypoint created the dedicated account. Direct database checks showed grants limited to `queuenexus.*`, denied `mysql.user`, **20 successful Flyway migrations through V20**, and 44 tables. Trusted HTTPS smoke passed readiness/liveness, home, platform login, CSS, unknown-tenant 404 and security headers. A missing-secret preflight failed before Compose. A synthetically inserted `QN51SYN` row survived stopping/starting the task stack. The first continuity assertion incorrectly expected an automatically seeded row; production bootstrap creates none, so this was corrected as synthetic test setup, not a production defect. Task logs did not contain the root/application secret byte strings.

An isolated `qn51restore` target used separate credentials, volume and loopback port 18497. Docker reported `all predefined address pools have been fully subnetted`; a task-only Compose overlay reused stopped `qn51pack` networks while keeping target services, credentials and volumes separate. The checked synthetic backup restored into the empty target; V20 metadata, the synthetic row and trusted HTTPS readiness matched. An **app-only** rollback to the schema-compatible Prompt 50.1 application preserved HTTPS and that row; a forward switch to Prompt 51 passed again. This does not prove arbitrary disaster recovery, reverse migrations or owner-data restore. Both task stacks were stopped afterward; no task-owned volume was destroyed. The root `.env`, `qn441`, its endpoints, database, volumes, TLS, SMTP and credentials were not contacted or modified.

The fresh schema snapshot has **44 tables, 44 primary keys, 75 unique constraints, 79 physical foreign keys (144 column pairs), nine generated columns and V1–V20 success**. It matches Prompt 49's applicable schema evidence. The schema itself was not changed in Prompt 51.

## Exact security assessment

Trivy **0.77.0** scanned the exact new app archive unsuppressed on December 24. OS DB was updated December 23 `13:12:32 UTC` (next update December 24 `13:12:32 UTC`); Java DB was updated December 23 `00:58:22 UTC` (next update December 26 `00:58:22 UTC`). Both were within their listed update windows at scan. The result was **0 Critical / 0 High / 81 Medium / 24 Low / 0 Unknown** finding rows, with no `CVE-2026-118028` or prior older-runtime three High rows. Raw JSON SHA-256 is `0719c8870eaad5373f916ac15b3de4dd48ba02b0257b6a1c0716a4ab18085fa4` and is preserved outside the public repository at the protected Stage 4 `qn51` path. Previous unchanged exact-image infra scans were reused under SA-D57 rather than repeated.

The new [security_gate.py](../../deploy/security_gate.py) validates archive/config identity, runtime layer continuity, scanner and DB freshness, Java target presence and all severity counts. It was locally exercised on exact application and applicable existing runtime/infra scan artifacts. It **blocked on findings as designed**: app `0/0/81/24/0`; Temurin runtime `0/0/81/24/0`; Oracle MySQL `0/107/62/4/0` (83 distinct High IDs); Nginx `0/9/7/3/0` (three distinct High IDs). Zero Oracle/Nginx High rows have been remediated, independently cleared or owner accepted. Docker Library MySQL alternatives still retain two Critical findings and are not adopted. The public release security gate **SD-04 remains blocked**; this work grants no vulnerability exception or public infrastructure pin approval. New remote intelligence or changed artifact identity requires a fresh attributable assessment.

## Documentation, hygiene and provenance

The [API source inventory](../../docs/API_V20_SOURCE_DETAILS.md) was recounted against current controllers: **91 method/path routes**. The new [response/error matrix](../../docs/API_V20_CONTRACT_MATRIX.md) gives per-route declared body/response record fields, success and direct controller errors, with shared RFC 9457 and literal business code catalogs. It is source-derived, **not** 91 runtime tests or an exhaustive per-route service/conditional status proof. Further focused service-level contract review is required for a complete machine-readable contract. No new runtime dependency was added.

Static review covered **20 Mermaid diagrams**, including eight V20 ER views. One incorrect direct `establishment`–`ticket` physical edge was corrected to the actual `session_service`–`ticket` FK with an explanation of indirect tenant integrity. All **24 represented physical FK edges** now match captured V20 metadata. No Mermaid renderer was installed or available; **independent rendering/readable-layout validation remains open**. Minimal owner-approved documentation-only requirement: an existing approved renderer endpoint or a pinned Mermaid CLI version with integrity/provenance, run only against the 20 diagrams. Static checks are not claimed as rendering. The local Markdown link/anchor validator result and final diff check are recorded in the final checkpoint section below.

The public-candidate hygiene review covered tracked changes, untracked publish candidates and ignored boundaries. No private-key header, cloud token, JWT, literal credential, DB dump or raw scan was found in reviewed publish candidates; two literal-secret pattern hits were placeholders/file paths. Some historical evidence contains local `/home/stpl` paths and must be understood as provenance, not portable commands; three local acceptance runners are deliberately ignored. Existing public enquiry contact address and synthetic example addresses are expected. No evidence of `.env` in inspected Git history (`git log --all -- .env`); this does **not** prove a full repository-history secret audit. The expanded [.gitignore](../../.gitignore) excludes local env/secrets, build output, dumps, keystores, browser archives, scanner cache and historical private runner scripts without hiding required source. Review any newly generated artifact before owner staging. No credential rotation or history rewrite was performed. Protected backup/scan/log artifacts were copied without overwrite to `/home/stpl/.local/share/queuenexus/protected-evidence/stage-04-test/qn51/`, mode 0700 directory with 0600 scan/schema/backup files.

The [private demo script](../../docs/DEMO_SCRIPT.md), [project guide](../../docs/PROJECT_GUIDE.md), [role guide](../../docs/ROLE_GUIDE.md), [operator guide](../../deploy/README.md), V20 database reference and eight-stage index form the synthetic private package. It shows the queue problem, SaaS configurability, booking/walk-in/check-in, explainable fair dispatch and recovery, tenant security and reliability with attributable Codex evidence. It has **no live public URL** and is not assumed to satisfy official competition submission rules; owner verification of those rules remains necessary.

## Evidence reuse and remaining gates

| Class | Evidence and applicability |
| --- | --- |
| Newly executed | 66+150 complete Java/Oracle tests, coverage, repository Docker build, exact app scan, isolated Oracle initialization/HTTPS, synthetic restart, backup/restore, app-only rollback, schema snapshot, local coverage/security gate behavior and static docs/hygiene checks above. |
| Reused under SA-D57/SA-D82/SA-D104 | Historical 24/24 deterministic replay, 33/33 MT case ledger, 69/69 browser/print assertions, Prompt 47.1 focused presentation/browser checks, unchanged V20 schema design and applicable Oracle/Nginx/runtime exact-image scans. Counts are not added to the new 216 tests or represented as rerun. |
| Changed or uncertain | Repository runtime pin and Oracle init required the new isolated verification. The dirty image/index identity is not a future clean committed build identity. Any new image, DB intelligence or approved infrastructure replacement can invalidate exact-image scan/compatibility evidence. |
| Outstanding | Paused formal owner manual acceptance, complete service-derived API status proof, independent Mermaid rendering, clean committed CI/full security workflow, SD-04 individual infrastructure resolution, final exact-release gate, owner pin/deployment authority and competition submission-rule check. |

## Stage readiness

| Stage | Actual Prompt 51 position |
| --- | --- |
| 01 Understand | Historical approved completion and synthetic research boundary retained. |
| 02 Plan | Historical approved architecture/decisions retained; later SA-D114–121 apply. |
| 03 Build | Historically complete; current later remediation exists only in an uncommitted tree. |
| 04 Test | New 216/216 local integrated run passed; owner manual and committed CI gates remain, so formal completion is open. |
| 05 Review | Prior code/security findings and targeted remediation are recorded; unresolved SD-04 and owner disposition remain. |
| 06 Document | Navigation/API/schema and static diagram checks improved; independent Mermaid rendering and exhaustive route-specific service error proof remain. |
| 07 Ship | Private synthetic package/restore/rollback verified; public Ship is blocked by SD-04, manual/final gates and separate authority. |
| 08 Automate | CI/coverage/security/backup/manifest implemented and locally exercised where stated; remote committed execution and final acceptance remain. |

## Owner-managed Git and draft PR handoff

Suggested branch **`codex/prompt51-release-readiness`**. The owner should review the entire dirty tree and stage **explicit reviewed paths**, in logical commits: (1) `src/main`, `src/test`, `pom.xml`, migrations and necessary decision evidence for the accumulated V19/V20 remediation; (2) `Dockerfile`, Compose files, `deploy/`, CI workflow and example template for delivery/security enforcement; (3) `docs/`, public `evidence/` Markdown/JSON, `README.md` and `.gitignore` for documentation/evidence. In each group use explicit `git add -- <reviewed paths>` after `git diff --check`, `git diff --cached --check` and a staged secret review. Do **not** use `git add .` or force ignored files. Exclude `.env`, `.env.qn51*`, `.local-secrets/`, `target/`, protected raw JSON/backup/logs, private runner scripts, browser artifacts and owner configuration.

Proposed commands, **for owner review only; not executed here**:

```sh
git switch -c codex/prompt51-release-readiness
git status --short
git add -- pom.xml src/main src/test Dockerfile compose.production.yaml compose.oracle-private.yaml compose.bootstrap.yaml compose.production-keys.yaml .env.production.example deploy .github/workflows/s00-ci.yml
git diff --cached --check
git commit -m "Complete V20 application and guarded private delivery"
git add -- README.md docs evidence .gitignore
git diff --cached --check
git commit -m "Document acceptance evidence and release blockers"
git push -u origin codex/prompt51-release-readiness
gh pr create --draft --title "Prepare QueueNexus release candidate and enforce SD-04" --body-file /path/to/owner-reviewed-pr-body.md
```

The staged path groups are a **review checklist**, not a claim every file is safe to publish or that those groups are the only changes. The owner must create the PR body after reviewing exact changes, known documentation limits, isolated test evidence and the SD-04 block. Required checks are full Java/Testcontainers verification, the 80% core gate, and the **blocking** exact-artifact release-security job. Expect the latter to fail while Oracle/Nginx High findings are unresolved. Review/merge requires owner-approved publication, passing applicable checks or formal authorized disposition under existing decisions, and a clean-clone rebuild/manifest/scan of the committed tree. No Git mutation, push, PR, image publication or public deployment was performed in Prompt 51.

## Final checkpoint and next decision

After the final edits, `deploy/validate_docs.py` checked **778 local targets across 125 Markdown files with zero failures**; `git diff --check` passed; the changed deployment/coverage/security/manifest/API tools passed Python syntax compilation. Both task project filters returned no running or retained containers. A final `git ls-files --cached --others --exclude-standard` review covered **324 publish-candidate paths**: no private-key header, cloud-token prefix or JWT pattern, no file over 5 MB, and only the intentional source favicon and preserved secondary research PDF had binary content. Pattern checks do not replace owner review of staged content. Ignored output includes the root `.env`, task env/secret files, historical local browser runners and `target/`; none was staged. Branch and HEAD remained `main` and `29f790f96fbe9378d887551be29f5e9bf24f70ec`.

The owner may review this dirty-tree package for a private draft handoff. Independent Mermaid rendering needs a narrowly approved renderer. Exact public infrastructure vulnerability dispositions and any final pins need separate owner action under SD-04; formal manual acceptance stays paused. After an owner-managed commit, rerun the full committed CI and generate a fresh clean-source candidate manifest, then resolve SD-04 before any public deployment authorization. `qn441` and the repository-root `.env` remain untouched.
