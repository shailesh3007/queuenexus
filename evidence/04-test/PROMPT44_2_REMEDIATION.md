# Prompt 44.2 — final targeted V20 remediation

**Result:** targeted remediation verified on the isolated `qn442` synthetic stack. This is not Stage 4 Test or public-release acceptance. Branch `main`, HEAD `29f790f96fbe9378d887551be29f5e9bf24f70ec`; authorized work remains unstaged and uncommitted.

## Corrections and attributable checks

| Finding | Correction | Verification |
|---|---|---|
| AG11 obsolete homepage assertion | `PublicEnquiryHttpIT` now checks the rendered staff chooser anchor/form, platform sign-in destination, marketing copy and non-disclosure assertions. | Current full suite: `PublicEnquiryHttpIT` 6/6; final HTTPS chooser reached the synthetic tenant sign-in. |
| Capacity asymmetry | `StaffAdministration.capacityFor` budgets only `slot_start` to `slot_end`, while requiring one compatible staffed interval through the claim deadline. This matches `WindowInventory.windowBudgets` and P-01's floor of staffed reservation minutes. No grace minutes are credited as booking capacity. Zero-unit configurations reject inside the transactional command before version/audit/outcome commit. Sequence-mode calculation is unchanged. | New `TenantCustomerIT.arrivalWindowCapacityUsesOnlyWindowMinutesAndRollsBackInvalidSessions`: 2-minute duration/window with one counter and 60% reservation rejects, leaves no session/config change; at 100%, partial deadline staffing rejects; full deadline staffing creates five 1-unit rows and offers customer availability. Final full suite 31/31 in that class; focused stricter case 1/1 before final full run. Final HTTPS invalid/valid form and actual availability passed. |
| MAN-006 | The admin UI uses an exact allowlist of safe capacity and session-state `problem.detail` strings for `VALIDATION_FAILED` and `INVALID_STATE_TRANSITION`. Unknown, security-sensitive and arbitrary details remain generic; correlation IDs remain visible. | Final HTTPS rejected capacity form rendered whole-service staffing guidance. |
| JaCoCo override | Surefire/Failsafe now use Maven late evaluation `@{argLine}` plus optional `${mockito.agent}`. The command below no longer overrides JaCoCo. | Final `clean verify` log contains both JaCoCo 0.8.14 and Mockito 5.20.0 `-javaagent` paths; fresh `target/jacoco.exec` was created after `clean`, 1,113,623 bytes, with a current XML report. |
| Home skip link | Home `<main>` is programmatically focusable with `tabindex="-1"`. | Final Chrome: first Tab on skip link, Enter focuses `#main-content`. |
| Favicon 404 | Added a small static ICO and allowed only `/favicon.ico` through tenant routing and Spring Security. | Final HTTPS GET 200 with certificate verification; browser recorded no page errors or failed assets. |

Portable reproduction of the final suite command (Java 21; retained official Oracle MySQL Testcontainers image). The protected Maven log records the actual execution:

```bash
JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 QUEUENEXUS_IT_USE_ORACLE_PROVISIONAL=true mvn -o -B -Dmockito.agent=-javaagent:${HOME}/.m2/repository/org/mockito/mockito-core/5.20.0/mockito-core-5.20.0.jar clean verify
```

**Final full suite:** 59 unit + 149 real-MySQL integration = **208/208 passing**, 0 failures, 0 errors, 0 skips. Fresh JaCoCo: overall **5,228/5,756 lines (90.83%)**, **2,996/4,260 branches (70.33%)**; policy plus queue **1,475/1,531 lines (96.34%)**, **836/1,036 branches (80.69%)**. `node --check` and `git diff --check` passed. Protected source: `stage-04-test/qn44_2/maven-full-final.log`, `jacoco-final.exec`, `jacoco-final.xml`. The earlier AG11 206/207 result and preliminary focused/browser failures remain historical, not relabeled.

## Exact corrected artifact and rendered result

- `queuenexus:prompt44-2-final`, linux/amd64 image ID **`sha256:f4478991d2ac88a09ad86b60441090f89d0a95d0edf2ab634447b98447a7182e`**, config ID `sha256:a570be366b0a1da9a0dcec0b79b071ed4c45261e60227237f58d5a39932219ca`, runtime UID/GID `10001:10001`. The image uses the retained pinned Temurin runtime `sha256:48841ca9a17ccf207f8dcdb68fb35032e1994620c3a2458868ffbcd5afe9c3ba`.
- Image-extracted and Maven JAR SHA-256 both **`a52e1ea59974c25b93d1772c5188357df83fdd5898bb4a6da4f5825f1293b457`**.
- Offline unsuppressed Trivy 0.77.0 exact-image scan, retained December 17 OS/Java databases: **0 Critical, 0 High, 45 Medium, 24 Low, 0 Unknown** finding rows; Java target zero rows. Protected `stage-04-test/qn44_2/scan-final/app.json` and `trivy.log`. The first `/tmp` mount scan did not run because Docker Desktop denied its bind mount; the next scan used copied databases under protected `qn44_2`. Preliminary image/scan evidence remains preserved and superseded.
- Isolated `qn442` HTTPS stack used the final image, Oracle MySQL and Nginx with a new task-only loopback certificate, temporary NSS HOME and no TLS bypass. **12/12 focused browser checks passed**: navigation, first Tab and skip activation, staff login, valid/invalid capacity form, actionable feedback, customer context and nonempty availability, favicon, no page/asset errors. Protected `stage-04-test/qn44_2/browser-final.json` and log. Task-owned containers are stopped; volume is retained.

SA-D57 reuse: policy dispatch and 24 canonical replay comparisons remain applicable because no policy or replay implementation changed. The complete final suite newly exercised booking, tenant, security and current migration tests; prior MT case-level evidence remains attributed to Prompt 44. The changed configuration capacity path and public asset route received new regression; no MT case is newly marked passed merely from this source correction. The prior 33/33 executable MT support remains a case-level assessment, while broader rendered T01–T05 and owner acceptance remain separate.

**Environment observation:** `qn441` was healthy at the start and later observed stopped during this run; no command in this checkpoint targeted it. `qn41t01` and `qn44v20` were not activated or modified. Do not infer why `qn441` stopped. The `qn442` synthetic volume and protected certificate/key remain local and separate.

## Safe candidate switch and open gates

For a later owner-authorized switch, first confirm owner testing has finished and take the approved backup/snapshot. Preserve the existing `qn441` volume and its current `prompt44-1-v5` override for rollback. Provide a valid task-specific HTTPS certificate (the inherited certificate was expired on December 20), apply a separate app-image override selecting `queuenexus:prompt44-2-final`, then start/recreate **only the approved project's** MySQL, app and ingress in dependency order. Verify exact app image ID, readiness, trusted HTTPS, migration state and key synthetic journeys; rollback the app-image override to v5 if acceptance fails. Do not point `qn441` at `qn442`'s volume or credentials. No owner stack switch was performed here.

Outstanding: owner AC-10/AC-11 and remaining manual/rendered acceptance, current CI and final integrated release verification, separately authorized live Gmail, and SD-04 infrastructure security disposition. Oracle MySQL's 88 High rows, Nginx's three High rows, and the original Docker Library MySQL Criticals are unchanged; the application scan does not clear them. No public release is authorized.
