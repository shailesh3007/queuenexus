# Prompt 44.1 — consolidated V20 remediation

**Status:** implementation and focused verification complete; independent AG11, owner acceptance, current CI and SD-04 remain open. Branch `main`, HEAD `29f790f96fbe9378d887551be29f5e9bf24f70ec`; all authorized changes remain unstaged and uncommitted. No owner stack, protected volume, credential or infrastructure pin was replaced.

## Change and impact ledger

| Issue | Correction | Focused result | Remaining limit |
|---|---|---|---|
| AG10-DEF-02 password URL exposure | Staff/platform password forms now use POST to their own page with disabled submit until the handler is installed. `password.js` sends only the three password fields to the JSON API, excluding Thymeleaf's hidden CSRF field; it uses the existing CSRF header. Safe errors replace arbitrary server detail. Other credential-bearing admin provision/reset and platform initial-admin forms also have POST fallback. | Corrected HTTPS browser: staff first-login change and relogin, no-script/delayed-script safe form, keyboard mismatch validation, platform no-script POST fallback. Actual strict-JSON 400 exposed by the first browser pass was fixed before the final image. | Rotate any credential actually entered through old GET-capable forms; revoke its sessions; review protected URL/history/access-log evidence without deleting it. This checkpoint did not assert exposure occurred or rotate owner credentials. AG11 should verify normal platform change and session invalidation independently. |
| AG10-DEF-01 admin form submit | Explicit submit buttons on five reported forms and equivalent controls; defensive submit handler uses `event.submitter` and handles missing buttons. | Final HTTPS browser submitted service edit, counter edit, staff provision (201), delegation and policy; corresponding API results and refreshed mutations passed. | AG11 independent rendered regression remains. |
| AG10-TEST-01 shared-clock collisions | Each `TenantCustomerIT` method uses a distinct synthetic remote IP for login; repeated attempts within a method retain the same IP. Production throttling is unchanged. | Whole class 30/30 on Java 21 and provisional Oracle real MySQL; final HTTPS 10 invalid staff logins redirected and the 11th returned 429. | AG11 must run the complete clean suite; AG10's earlier 199/207 result remains historical. |
| MAN-008 navigation | Public home navigation links to featured businesses, customer entry, enquiry and prominent staff workspace chooser; discreet platform sign-in; tenant and platform back links. Slug guidance and generic tenant 404 remain non-enumerating. | Final HTTPS home destination, keyboard first focus, workspace chooser and 360/768/1280 checks passed. | No customer account or public tenant discovery was added. |
| MAN-004/006/007/002 | Platform client selector uses authoritative listed IDs; safe code-based messages and actionable tenant-admin validation guidance; counter API includes authoritative compatible service names and refreshes after mutation; narrow admin/platform layout constraints. | Final HTTPS selector, compatibility LINK and refreshed names, safe browser requests, 360/768/1280 platform/admin checks passed. | Broader accessibility and full role acceptance remain with AG11. |
| Platform favicon | Data SVG icon on platform home, login and password pages. | Final browser had zero failed assets and zero page script errors. | — |
| AG10-LOGIC-NOTE-01 | No capacity arithmetic change. Per-counter whole-unit calculation can yield zero with a one-minute arrival window, 60% reservation allocation and a longer service. Existing configuration validation rejects windows with fewer than one reservable unit; the form now explains this. | Source contract and `StaffAdministration.capacityFor` inspected; current form guidance verified in package build. | AG11 may independently test boundary values; no artificial capacity was added. |

## Exact candidate and verification

- Final candidate: `queuenexus:prompt44-1-v5`, linux/amd64 image ID `sha256:c4042171eeb5c0247cdb56a9d38d74c44ec3db9d22f0041da4b967aefc1d9e36`. Scan JSON reports platform image config ID `sha256:a99e2c7e500b33c14934ff1bc7fd8519a9013b46505e448bc63ec40e4e901507`. The image uses the **same locally retained Temurin runtime layers** as `prompt44-v20`, rooted at `sha256:48841ca9a17ccf207f8dcdb68fb35032e1994620c3a2458868ffbcd5afe9c3ba`; no runtime upgrade was adopted.
- Maven and read-only extracted embedded JAR SHA-256 both equal `eefcebb71f3cc08aafe1771e6e542fb40c4ef7ddefc0aa657b21b650c188bfbd`.
- Unsuppressed offline Trivy 0.77.0 exact-image scan using retained December 17 OS/Java DB: **0 Critical, 0 High, 45 Medium, 24 Low, 0 Unknown** finding rows; Java target zero rows. Raw JSON: protected `stage-04-test/qn44_1/final-v5/app.json`. An earlier exploratory candidate built with the older repository Dockerfile base produced three High rows; it was not selected. Its protected result was retained, and the final candidate was rebuilt on the original V20 runtime layers and scanned separately.
- `TenantCustomerIT`: 30 tests, 0 failures/errors/skips. Protected `stage-04-test/qn44_1/tenantcustomer-it.log` and current Failsafe XML. AG10 independently ran 207 tests (199 pass, 8 shared-clock failures) before this correction; those results were not relabeled as passing.
- Final isolated NSS Chrome HTTPS batch on `qn441`: **36/36 pass**, including five reported admin forms, responsive widths, first keyboard focus, staff first-login change, disabled-JS POST fallback, keyboard validation, client selector, compatibility refresh, login rate limit and no failed assets/page errors. Protected `stage-04-test/qn44_1/browser-v5.json` and `browser-v5.log`. Initial browser passes found the strict-JSON password defect and test-fixture/timing errors; all earlier outcomes remain preserved and are superseded by this exact final batch.
- JavaScript syntax, Java 21 compilation/package and `git diff --check` passed. No full suite, replay, migration, backup/restore or infrastructure scan was repeated. SA-D57 reuses unchanged 24 canonical replay comparisons, V20 migration/restore and 33/33 MT case-level evidence from Prompt 44. The changed admin API projection, rendered forms, CSS, password transport and homepage navigation received focused new verification. AG11 must independently reassess this applicability.

## AG11 executable handoff

Run from the repository with Docker Desktop available and Java 21:

```bash
JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 QUEUENEXUS_IT_USE_ORACLE_PROVISIONAL=true mvn -o -B -DargLine=-javaagent:/home/stpl/.m2/repository/org/mockito/mockito-core/5.20.0/mockito-core-5.20.0.jar verify
```

For independent browser work, start **only the isolated `qn441` project** using the two protected Compose files below; it retains a separate synthetic volume, exposes loopback HTTPS `https://127.0.0.1:18475`, and does not touch `qn41t01` or `qn44v20`:

```bash
docker compose -p qn441 -f "$HOME/.local/share/queuenexus/protected-evidence/stage-04-test/qn44v20/compose.yaml" -f "$HOME/.local/share/queuenexus/protected-evidence/stage-04-test/qn44_1/compose.override.yaml" up -d app ingress
QN_BROWSER_RESULT="$HOME/.local/share/queuenexus/protected-evidence/stage-04-test/qn44_1/ag11-browser.json" python3 evidence/04-test/prompt44_1_browser.py
docker compose -p qn441 -f "$HOME/.local/share/queuenexus/protected-evidence/stage-04-test/qn44v20/compose.yaml" -f "$HOME/.local/share/queuenexus/protected-evidence/stage-04-test/qn44_1/compose.override.yaml" stop
```

AG11 should independently check normal platform password change and session revocation; actual rendered customer/staff journeys, negative/empty/error states, 360/768/1280 accessibility and privacy; owner AC-10/11; current full automated suite and CI. The browser script is a focused regression aid, not a substitute for independent acceptance. Do not switch the owner `qn44v20` app to this image or activate `qn41t01` without the separate owner procedure/authorization. The `qn441` task-owned app, ingress and MySQL are stopped; its synthetic volume and protected credentials are retained. No live SMTP was sent.

**Release boundary:** application scan clearance does not clear SD-04. Oracle MySQL's 88 High scanner rows, Nginx's three High rows and the original Docker Library MySQL Criticals still require the approved infrastructure/security disposition; current CI, owner/manual and live Gmail gates also remain open.
