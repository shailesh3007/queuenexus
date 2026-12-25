# Prompt 46.1 — owner UI candidate switch and manual acceptance preparation

**Result:** `qn441` is healthy and running on `queuenexus:prompt46-ui-final` over its retained synthetic `qn441_mysql-data` volume at trusted loopback HTTPS. The owner authorized this private switch. No source, schema, dependency or infrastructure pin was changed; no Git state change, live SMTP or public deployment occurred. Stage 4/5 owner acceptance and SD-04 remain open. Prompt 46's 208/208 tests, 24 replay comparisons and exact app scan are **reused**, not rerun.

## Protected backup and continuity

At entry, all `qn441` services were stopped. Resolved Compose selected project `qn441`, named `qn441_mysql-data`, Oracle MySQL digest `sha256:c01dbe11c31f1a0c417eac202afbfba98b2a6fdbfd023eabe4f50c326f1ff55c`, Nginx digest `sha256:e34b30a4e3653605a212b827a52133b54fb40b187547e5899ecd5f0cbe5f9e90`, the approved new app image and loopback port 18475. The retained TLS certificate covers `127.0.0.1`, expires December 27, 2026 UTC, and has SHA-256 fingerprint `43:8B:B4:84:CC:DA:1B:6A:2E:C1:87:77:04:6A:04:25:9A:44:21:FE:DF:01:3B:87:58:DA:55:93:14:07:C8:FA`.

Only qn441 MySQL was started for backup. A first root TCP `mysqldump` attempt was rejected HTTP-independent MySQL error 1045; its empty output and error log are retained under protected `qn46_1/`. The established schema account then created `qn46_1/backup-pre-ui-switch-v2.sql` with `--single-transaction --routines --triggers --events --set-gtid-purged=OFF`. Exit 0, size **399,135 bytes**, completion footer present, SHA-256 **`0703173354ea863e10e4c3754d3cee5c59f4e21b7d53be8c78aed9e323ba58a8`**. The new backup restored with exit 0 into separate `qn461restore_mysql-data`; **all 44 table counts matched** source. The verifier container was stopped and its volume retained. This is a local protected logical backup and restore rehearsal, not an off-host backup claim.

Pre-switch and post-switch owner snapshots matched byte-for-byte: Flyway **20 rows, highest V20, zero failed**; AC11 Clinic Ready **ACTIVE/ACTIVE**, four staff, four role rows, 15 permission grants, one customer policy, three sessions, 126 inventory rows and 22 business audit rows; VisionCare V20 Demo **ACTIVE/ACTIVE**, one staff, one role, 15 grants, no stored policy, no session and two audit rows. No owner password was changed, and no VisionCare configuration was mutated. These counts demonstrate selected continuity, not full row-by-row equivalence; the separate full-table count comparison supports the backup restore.

The switch recreated **only qn441 app and ingress** with the protected `qn46/owner-switch.override.yaml`. MySQL retained its container and named volume. Running app image ID is **`sha256:b59026ba5b2bacbc99836ff810326b88a9288d549ea42ecb94d8a1da696dc564`**, linux/amd64. SHA-256 of the JAR copied read-only from the **running container** is **`27b09db3386bb38c929890047d9467b68341856b987ec9bbda3b4daad2c317cf`**, matching Prompt 46's exact image archive. MySQL, app and ingress report healthy; certificate-validated HTTPS readiness returned `{"status":"UP"}` and homepage HTTP 200. The previous `prompt44-2-final` image and protected `qn44_3/switch.override.yaml` remain available for rollback.

## Owner-supplied MAN definitions and focused results

The definitions below were supplied by the owner in Prompt 46.1; they were unavailable at Prompt 46. They are not described as historically recovered. Focused checks verify the correction, while **owner manual acceptance remains NOT RUN**.

| ID | Owner observation | Actual focused result | Status |
| --- | --- | --- | --- |
| MAN-009 | Unstyled unavailable page with poor navigation/retry. | qn441 private unavailable route rendered a styled panel with Try again, Access a visit and Home; no overflow at 360/768/1280px. | Focused correction verified; owner review pending. |
| MAN-010 | Workspace slug, staff username and platform sign-in confused. | qn441 homepage showed separate staff chooser and platform entry; platform sign-in copy names the platform username; VisionCare and AC11 tenant login routes rendered the distinct workspace explanation. | Focused correction verified; owner review pending. |
| MAN-011 | Feedback too far from operation. | In task-only synthetic `qn46pw`, successful create and entitlement feedback appeared inside the relevant form/action card; lifecycle failure feedback appeared beside its control. | Focused correction verified; other actions remain for owner review. |
| MAN-012 | Safe activation prerequisite suppressed. | Task-only synthetic draft with ACTIVE entitlement and no administrator produced actual HTTP **409 `INVALID_STATE_TRANSITION`**, backend detail `An enabled client administrator is required.` The rendered lifecycle feedback said to create an enabled administrator first; tenant remained DRAFT/ACTIVE. | Focused correction verified; backend gate preserved. |
| MAN-013 | Tenant admin lacks business identity, role and clear navigation. | qn441 AC11 administrator signed in; page showed **AC11 Clinic Ready**, username and ADMINISTRATOR, with all nine administration navigation targets. No overflow at 360/768/1280px. | Focused correction verified; VisionCare admin login requires owner-held password. |

The qn441 trusted-HTTPS browser run passed **27/27** focused checks: home navigation, sign-in separation, selected-client context, 15 permission checkboxes, AC11 admin identity/navigation, unavailable guidance, keyboard first Tab/skip, responsive widths and absence of page/asset errors. Protected `qn46_1/owner-browser.json`. The isolated negative/feedback run passed **8/8**; protected `qn46_1/feedback-isolated.json`. The latter created only a disposable task-volume DRAFT synthetic client; no owner VisionCare/AC11 mutation or credential change was used for that rejection. The NSS helper checksum matched its retained SHA256SUMS; trust was confined to disposable Chrome HOME/NSS storage. No TLS bypass or system trust change occurred.

## AC-10/AC-11 owner handoff

At **12:47 Asia/Kolkata, December 21, 2026**, AC11's December 21 session was **OPEN** from **09:00–21:00 IST**, grace to **21:30 IST**, with 30% walk-in allocation, 49 unsuspended inventory rows with remaining capacity and **32 future bookable rows at that instant**. December 22 has a scheduled **09:00–21:00 IST** session, grace to 21:30, with 49 future rows at the check. Availability must be refreshed at use. The December 20 session is CLOSING and must not be used for new intake. VisionCare has no configured session; none was created or altered. The AC11 live/future session can support both AC-10 smartphone-free reception registration and AC-11 owner-timed token issuance; a separate `ac10-ready` session is unnecessary for these acceptance criteria. The owner must perform the actual walk-in, token handoff, call-through and timing; none is claimed here.

- Homepage: **`https://127.0.0.1:18475/`**.
- VisionCare staff sign-in: **`https://127.0.0.1:18475/t/visioncare-v20/staff/login`**. `visioncare_admin` password remains owner-held; this checkpoint did not use or rotate it.
- AC11 staff sign-in: **`https://127.0.0.1:18475/t/ac11-ready/staff/login`**. Existing protected role credentials: `$HOME/.local/share/queuenexus/protected-evidence/stage-04-test/ag11/owner-ops-creds.txt` (administrator, receptionist, counter operator, supervisor). Do not put passwords in screenshots or public evidence.
- Platform credential remains in protected `qn44v20/QUEUENEXUS_PLATFORM_BOOTSTRAP_PASSWORD`; browser sign-in with it passed. Do not copy it into the repository.
- Start an isolated trusted browser using: `bash "$HOME/.local/share/queuenexus/protected-evidence/stage-04-test/qn46_1/launch-owner-browser.sh"`. The script verifies the NSS helper checksum, imports only the task certificate into a disposable browser profile, launches Chrome at the homepage, and removes the profile when Chrome closes. No certificate warning bypass is used.
- Owner prerequisites: use synthetic data, choose an eligible current session, sign in as the AC11 receptionist, record AC-10 walk-in and token issuance without a smartphone, then use an authorized counter operator to call the token. For AC-11, begin timing **after staff sign-in**, at registration initiation, and stop when the token is issued; record the measured duration and conditions. Use [manual checklist MA-04–MA-06](../../docs/design/MANUAL_ACCEPTANCE_CHECKLIST.md) and record actual outcomes there or in owner-private notes. Do not treat this automated preflight as owner acceptance.

### Safe service control and rollback

These commands are instructions for the owner; the owner stack is **left running**. They preserve the named volume. Never use `down -v` or attach another project's database volume.

```sh
qn_stage4="$HOME/.local/share/queuenexus/protected-evidence/stage-04-test"
# Start or resume the approved UI candidate:
docker compose -p qn441 -f "$qn_stage4/qn44v20/compose.yaml" -f "$qn_stage4/qn44_1/compose.override.yaml" -f "$qn_stage4/qn46/owner-switch.override.yaml" up -d --wait mysql app ingress
# Stop only these services after owner testing; keep volumes:
docker compose -p qn441 -f "$qn_stage4/qn44v20/compose.yaml" -f "$qn_stage4/qn44_1/compose.override.yaml" -f "$qn_stage4/qn46/owner-switch.override.yaml" stop ingress app mysql
```

If a confirmed regression warrants rollback, stop new acceptance actions and preserve the new backup and evidence. The immediately previous app is `queuenexus:prompt44-2-final`, selected by the still-valid protected `qn44_3/switch.override.yaml`. With MySQL healthy, recreate only app and ingress, then verify exact previous image ID, trusted readiness and tenant continuity. The older `qn44_3/rollback.override.yaml` selects v5 and is a separate, deeper fallback; it is not the first rollback for this switch.

```sh
qn_stage4="$HOME/.local/share/queuenexus/protected-evidence/stage-04-test"
docker compose -p qn441 -f "$qn_stage4/qn44v20/compose.yaml" -f "$qn_stage4/qn44_1/compose.override.yaml" -f "$qn_stage4/qn44_3/switch.override.yaml" up -d --wait --no-deps --force-recreate app ingress
```

## Remaining gates

Owner MAN-009–013 and AC-10/AC-11 sign-off, broader manual checklist and independent accessibility/role acceptance, current CI, final integrated release verification, live Gmail under separate authorization and SD-04 infrastructure finding disposition remain open. The final application's 0 Critical/0 High scan does not clear Oracle MySQL's 96 High rows, Nginx's nine High rows, the original Docker Library MySQL Criticals, or the stale Java vulnerability database. No Stage 4/5 completion or public release is claimed.
