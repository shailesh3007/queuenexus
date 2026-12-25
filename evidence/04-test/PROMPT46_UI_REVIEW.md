# Prompt 46 — consolidated application UI review and remediation

**Status:** implemented candidate verified in a separate synthetic stack; formal Stage 4 and Stage 5 acceptance remains open. Branch `main`, HEAD `29f790f96fbe9378d887551be29f5e9bf24f70ec`. This checkpoint preserved prior unstaged work and did not stage, commit, push, activate `qn441`, change dependency or infrastructure pins, send SMTP, or clear SD-04.

## Design and changes

Shared `journey.css` now gives administration and authentication pages consistent navigation, cards, controls, status chips, spacing and focus treatment, with narrow viewport constraints. The platform page now has section navigation, readable client rows, persistent selected-client context, separate entitlement and lifecycle actions, grouped labelled permission checkboxes, Select all/Clear all, local feedback, featured publication and audit. Exact server permission codes and backend enforcement remain unchanged. The JavaScript displays only allowlisted safe recovery guidance for recognized API errors.

Tenant administration now presents existing forms in navigable sections for overview, business and customer policy, services, counters, staff and delegated access, scheduling, sessions and capacity, reporting, audit and retention. The heading includes the current business name, authenticated username and all current roles, read from existing authenticated context and tenant data. Staff workspace navigation names business administration accurately. Staff sign-in distinguishes the organization workspace from the username. Platform sign-in and account security use the same local Bootstrap and shared style assets. The unavailable page provides retry and safe return links. Existing reception, counter, customer booking, My Visits, tracking and credential flows were inspected and preserved; this was not a new business workflow implementation.

Changed in this checkpoint: `src/main/resources/static/assets/{journey.css,platform.js}`, `src/main/resources/templates/{platform-home,platform-login,platform-password,admin,login,staff,journey-error}.html`, and `src/main/java/io/queuenexus/web/staff/Pages.java`. Other preexisting Prompt 44 source, tests and evidence were retained.

## Manual observation reconciliation

| Observation | Current assessment |
| --- | --- |
| MAN-001 | SMTP remains deliberately disabled; no live Gmail verification or delivery was performed. |
| MAN-002 | Platform and tenant administration layout was redesigned and rendered at 360/768/1280px. Owner usability acceptance remains open. |
| MAN-003 | Browser used the existing isolated NSS trust helper and verified HTTPS; no bypass or host trust change. |
| MAN-004 | Platform selected-client context, lifecycle/entitlement separation and prerequisite guidance were rendered and exercised. |
| MAN-005 | Historical undefined staff dropdown was not reproduced in V20; no speculative backend fix. |
| MAN-006 | Existing safe error handling was preserved; platform now also allows exact recognized activation prerequisite guidance. No arbitrary server detail is rendered. |
| MAN-007 | Existing authoritative compatibility refresh from Prompt 44.1 was reused under SA-D57; no capacity or compatibility backend rule changed. |
| MAN-008 | Earlier homepage navigation correction was reused; home rendered with no horizontal overflow at all three widths. |
| MAN-009–MAN-013 | Prompt 46 names these IDs but does not supply their original definitions. Targeted current evidence and prior prompt searches did not recover exact source text. Authentication, platform and tenant areas named in Prompt 46 were improved, but those IDs are **not individually closed** without their approved definitions and owner acceptance. |

No confirmed new application defect remained after the focused password-page assertion correction. The initial browser script's expectation that the password submit button would stay disabled was incorrect: `password.js` intentionally enables it only after installing the safe JavaScript submit handler. Its original 77/78 check result is retained; a separate authenticated HTTPS run verified the actual button, form method, realm, first Tab and skip target with no page or asset errors.

## Verification and exact candidate

- JavaScript syntax (`journey.js`, `platform.js`, `password.js`), `git diff --check`, Java 21 compilation: passed.
- Final Java 21 `clean verify` using corrected Mockito/JaCoCo setup and real Oracle MySQL Testcontainers: **59/59 unit + 149/149 integration = 208/208**, zero failures/errors/skips. Current JaCoCo: 5,234/5,762 lines (**90.84%**) and 2,997/4,260 branches (**70.35%**). Protected `qn46/maven-full-final.log`; a prior passing run is retained as `qn46/maven-full.log`. The second run was required after a confirmed multi-role presentation edge case was corrected. Policy replay's prior 24/24 evidence remains reused under SA-D57, not rerun.
- Final candidate `queuenexus:prompt46-ui-final`, linux/amd64, image ID `sha256:b59026ba5b2bacbc99836ff810326b88a9288d549ea42ecb94d8a1da696dc564`, UID/GID `10001:10001`, retained pinned Temurin runtime digest `sha256:48841ca9a17ccf207f8dcdb68fb35032e1994620c3a2458868ffbcd5afe9c3ba`. SHA-256 of JAR extracted read-only from the exact final image archive matches the final Maven JAR: `27b09db3386bb38c929890047d9467b68341856b987ec9bbda3b4daad2c317cf`. All 20 embedded migration SQL hashes match the prior `prompt44-2-final` image. The earlier `queuenexus:prompt46-ui` image is retained as preliminary, not the handoff candidate.
- Final unsuppressed offline Trivy 0.77.0 scan of that exact final archive: **0 Critical / 0 High / 81 Medium / 24 Low / 0 Unknown** finding rows, Ubuntu target 105 rows and Java target zero. OS DB updated December 20 at 13:09:48Z and remains within its listed December 21 next-update time at scan; Java DB updated December 17 and is stale. This does **not** establish current Java vulnerability clearance. Protected `qn46/image-final.tar`, `qn46/app-scan-final.json`, `qn46/trivy-final.log`; preliminary archive and scan are retained separately.
- Isolated trusted-HTTPS `qn46` browser run: **77/78 script assertions passed**. The single failure was the invalid password-button expectation described above. The rendered client creation, permission ceiling, initial administrator, entitlement and lifecycle actions all passed; selected-client context and state chip updated. At 360, 768 and 1280 pixels, home, platform login/admin/password, staff login/workspace, tenant admin/home, booking and My Visits each had no document overflow, no visible unlabelled control and exactly one visible H1. No browser page exception or failed asset was recorded. Separate focused `qn46pw` run passed authenticated password form readiness, platform first Tab and skip navigation, with no page or asset errors. Protected `qn46/browser.json`, `qn46/password-focused.json` and 30 after screenshots. Earlier before screenshots remain in protected `ag10/screenshots/ag10-platform-home.png` and `ag10-staff-admin.png`. After examples: `qn46/platform-admin-360.png`, `qn46/platform-admin-1280.png`, `qn46/tenant-admin-360.png`, `qn46/tenant-admin-1280.png`. Static contrast calculations for six shared text/background token pairs ranged from 5.47:1 to 14.55:1; this is not a complete page-level WCAG audit.
- After the final model-only role change, a focused trusted-HTTPS check on `prompt46-ui-final` rendered **`ADMINISTRATOR, RECEPTIONIST`** for a synthetic multi-role account, with no overflow at 360/768/1280px and no page/asset errors. The first attempt to self-grant a role was correctly rejected HTTP 409 under the existing authorization rule; a separate synthetic account was used for the successful check. Protected `qn46/browser-final-role.json`. Other prior browser results are reused only for unaffected frontend paths under SA-D57.
- The two task-only Compose projects and containers are **stopped**, with `qn46_mysql-data` and `qn46pw_mysql-data` retained. Existing `qn441_mysql-data` and `qn442_mysql-data` remain present; `qn441` was observed stopped, and this checkpoint did not start or switch it.

## Owner handoff and open gates

The existing owner candidate remains `queuenexus:prompt44-2-final` on `qn441`; the new UI image has **not** been applied to that environment. To resume existing owner acceptance after confirming the retained volume and protected certificate, use the established base Compose file plus protected `qn44_1/compose.override.yaml` and `qn44_3/switch.override.yaml`, project `qn441`, then `up -d mysql app ingress`. Verify image ID, MySQL/app/ingress health, trusted `https://127.0.0.1:18475` and AC11 continuity before manual actions. Do not use `down -v` or attach `qn46` data to `qn441`.

```sh
QN_STAGE4="$HOME/.local/share/queuenexus/protected-evidence/stage-04-test"
docker compose -p qn441 -f "$QN_STAGE4/qn44v20/compose.yaml" -f "$QN_STAGE4/qn44_1/compose.override.yaml" -f "$QN_STAGE4/qn44_3/switch.override.yaml" up -d mysql app ingress
```

An **inactive** protected `qn46/owner-switch.override.yaml` selects `queuenexus:prompt46-ui-final` and the current `qn44_3` certificate. A later separately authorized owner switch requires: finish current owner testing, take/verify a fresh protected logical backup and restore rehearsal, validate the resolved `qn441` Compose image/volume/port, start MySQL if needed, then recreate only app and ingress with the base file, `qn44_1` override and `qn46` owner-switch override. Verify exact new image ID, readiness, trusted HTTPS, V20 schema and key synthetic tenant journeys; retain `qn44_3/switch.override.yaml` as the prior-image rollback selector. No switch command was executed in this checkpoint. The protected runbook and [Prompt 44.3 owner continuity](PROMPT44_3_OWNER_SWITCH.md) retain the actual credentials and prior backup path; none are copied here.

```sh
# Only after separate owner switch authorization and verified backup/restore rehearsal:
QN_STAGE4="$HOME/.local/share/queuenexus/protected-evidence/stage-04-test"
docker compose -p qn441 -f "$QN_STAGE4/qn44v20/compose.yaml" -f "$QN_STAGE4/qn44_1/compose.override.yaml" -f "$QN_STAGE4/qn46/owner-switch.override.yaml" config --images
docker compose -p qn441 -f "$QN_STAGE4/qn44v20/compose.yaml" -f "$QN_STAGE4/qn44_1/compose.override.yaml" -f "$QN_STAGE4/qn46/owner-switch.override.yaml" up -d --no-deps --force-recreate app ingress
```

Owner AC-10/AC-11, full independent role and accessibility acceptance, missing exact MAN-009–MAN-013 definitions, current CI/final integrated release gates and separately authorized live Gmail remain open. The retained December 20 Stage 4 target has passed without formal acceptance. SD-04 remains blocked by unresolved MySQL/Nginx infrastructure findings and stale Java scan data; private UI verification grants no public deployment clearance.

**Subsequent owner checkpoint:** Prompt 46.1 supplied the original MAN-009–MAN-013 observations and authorized the private owner candidate switch. Its independent results and owner handoff are recorded in [Prompt 46.1 owner switch](PROMPT46_1_OWNER_SWITCH.md). The missing-definition statement above describes the Prompt 46 evidence state, not the current one.
