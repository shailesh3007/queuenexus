# Stage 04 decision log

## Prompt 37 — planning decisions and pending owner choices

- Applied approved original and additive SaaS scope and SA-D01–SA-D56. The acquired V13 snapshot is the approved replacement preservation baseline under SA-D52/53; historical-backup equivalence is not claimed.
- Treated the 58/140 suite, coverage, 24 replay, migration and image evidence as reusable only for unchanged inputs. The final reception template correction has separate focused MySQL/browser proof. Comprehensive Stage 4 acceptance remains open.
- Kept SD-04 zero-unresolved-Critical public release gate blocked by the two MySQL findings, with SD-06–SD-10 retained. No exception or new image decision was made.
- Found that the purported MT-01–MT-30 test matrix is not enumerated in either cross-referenced SaaS contract. Treat case definitions as an unresolved traceability gap for T00 owner review, not as thirty already verified tests.
- **Pending owner approval:** proposed SA-D57 wording in `TEST_EXECUTION_PLAN.md`; T00–T07 execution; timeline/capacity extension of at least 6.4 likely productive hours; later separate authorizations for protected SMTP live delivery, MySQL candidate/replacement, persistent activation and target/public deployment. None is recorded as approved by this prompt.

## Prompt 38 — owner decisions and unresolved definition approval

- Owner approved retaining December 20, 2026 as the Stage 4 completion target and replanning within nominal 25.6 productive hours. This does not waive mandatory acceptance or release gates.
- Owner **approved SA-D57** exactly as formalized in canonical `evidence/03-build/SAAS_OWNER_DECISIONS.md`, applicable to Test, Review, Document, Ship and Automate. Prompt 37's pending status is historical.
- Owner directed recovery of original MT definitions first and separate approval for any proposed replacements. Targeted current and historical search recovered partial anchors, no full per-ID definitions; `MT_DEFINITION_RECOVERY.md` is a **proposal, not approved**. MT-23 has conflicting source anchors requiring explicit owner resolution.
- Owner approved investigating both MySQL Criticals during Stage 4, preserving SD-04 and separate remediation authorization. T06a is early; no investigation was performed here.
- Revised 25.0-hour likely forecast identifies 7.0 hours of potential consolidation savings from Prompt 37's 32.0 hours. Nominal contingency is only 0.6 hours before unmeasured Stage 4 effort already consumed. The 23-hour target is not substantiated. No failed or missing verification is treated as passed.

## Prompt 39 — approved specification, closed T00 and T06a disposition pending

- Owner **approved SA-D58–SA-D60** in canonical `evidence/03-build/SAAS_OWNER_DECISIONS.md`. SA-D58 approves the proposed 30-parent/33-executable MT specification; SA-D59 preserves both MT-23 historical anchors as MT-23A/B; SA-D60 approves the 25.0-hour likely estimate and T00 → T06a → T01 → T02 → T03 → T04 → T05 → T06b → T07 sequence. Prompt 38's proposed matrix status is historical. Approval of definitions does not pass cases.
- Applied owner clarifications to MT-02 lifecycle/entitlement/authority, MT-14 complete composite relationships, MT-23 split, MT-27 exact existing throttling contract, and MT-30A/B/C independent obligations. Corrected MT-26 to SAAS-20 requirement, retained Prompt 37 estimates as historical, and separated Test acceptance from public-release readiness without moving gates. **T00 is closed.**
- T06a inspected the pinned image, original protected Trivy findings, exact `gosu` binary and certifi/MySQL Shell path, and current official manifests. `gosu` has evidence supporting non-applicability **pending independent review**; certifi exposure is reduced in normal operation but unresolved for administrative MySQL Shell TLS use. Neither finding is cleared under SD-04. No remediation, exception or replacement is approved.
- **Pending owner/security decision:** review exact-binary gosu non-applicability and a defensible mysqlsh control/disposition, or separately authorize exact-image evaluation of an official 8.4.13.1 candidate. Public release remains blocked if neither succeeds. T01 awaits owner review/next-checkpoint authorization; actual planning effort and remaining capacity are unmeasured.

## Prompt 40 — approved candidate evaluation, preflight blocked

- Owner approved SA-D61–SA-D64 in the canonical owner register: accelerated Stage 4 security work, strict minimum-change remediation, bounded official candidate pulls/scans, and security-first evidence impact. This authorization does not adopt any candidate or clear SD-04.
- T06a.1 stopped at the explicit Docker/scanner preflight gate. The configured `desktop-linux` socket was absent, the daemon was unreachable even through managed escalated access, `trivy` was not installed in this execution environment, and earlier protected `/tmp` artifacts were absent. No candidate was acquired or scanned. The Prompt 39 certifi path concern remains uncorroborated, with no historical evidence overwritten.
- No remediation strategy or new immutable pin can be selected from current artifact evidence. The next decision is provision of the existing working Docker Desktop/Trivy environment; Prompt 40 already authorizes the bounded evaluation when those prerequisites are available. December 20 and all mandatory acceptance/security gates remain unchanged.

## Revised Prompt 40.1 — fresh scope and security candidate outcome

- Owner approved SA-D68–SA-D71 in the canonical register. SA-D68 supersedes obsolete Docker/JAR recovery; SA-D69 allows controlled official refresh after separate pin approval; SA-D70 mandates full current-suite/coverage/replay execution and permits focused verified-defect fixes only in the later authorized checkpoint; SA-D71 supersedes mandatory historical V13 restoration/preservation re-execution while retaining unchanged V1–V18, fresh final-schema verification and final-schema backup/restore/restart. The prior Prompt 40.1 recovery instruction was superseded before execution. SA-D65–SA-D67 wording is not present in the current canonical register and was not invented.
- The Prompt 40 environment block was resolved in this revised execution. Exact official Oracle/Docker Library MySQL, Temurin JRE and Nginx artifacts were pulled and scanned with current Trivy DBs. Oracle MySQL has 0 Critical but 88 fixable High rows and does not support the current Compose `_FILE` secret behavior; Docker Library retains two Critical scanner findings and an additional affected pip-vendored certifi package; Nginx retains fixable BusyBox High rows. Temurin JRE has 0 Critical/High, but no final app exists. No complete safe set is selected and no pin is approved.
- MT-30C identity remains, with SA-D71 amending its required execution to fresh V1–V18 final-schema migration/integrity. MT-30A/B, final-schema backup/restore and every other mandatory acceptance remain. Historical evidence is not a new release pass. SD-04 remains blocked, SD-06–SD-10 remain in force, and Stage 5 is not complete.
- **Owner decision needed:** wait for patched official MySQL/Nginx artifacts or separately authorize an individual High finding and Oracle secret-compatibility investigation; later approve only exact defensible pins and Prompt 40.2. December 20 likely capacity gap is at least 6.4 hours versus original nominal capacity, before unknown consumed time/vendor wait. No test, pin change or deployment was authorized/executed here.

## Prompt 40.2 — provisional execution, release decisions pending

- Owner approved **SA-D72–SA-D74** in canonical `evidence/03-build/SAAS_OWNER_DECISIONS.md`: restricted provisional testing, bounded infrastructure remediation investigation and focused verified-defect fixes with final exact-release verification. These decisions do not grant permanent pins or SD-04 disposition.
- Oracle MySQL, Temurin JRE and exact new app image were used under provisional test-only controls. The clean automated suite, replay, fresh V18 startup and app scan passed as specified in `T06A2_FRESH_BUILD_AND_AUTOMATED_TESTING.md`; no whole MT case passed. Nginx/HTTPS, final integrated restore, owner/manual acceptance and CI remain open.
- **Pending owner/security choices:** choose or authorize an exact supported official MySQL/Nginx release path; review each retained High/Unknown finding under SD-04; authorize final pin changes only after compatibility/security proof; arrange protected Gmail verification and owner manual acceptance; decide the December 20 timeline if remaining capacity cannot cover mandatory work. No exception or final release approval is inferred.
## Prompt 41 — T01 acceptance boundary

Owner acceptance of Prompt 40.2 is recorded as a provisional automated baseline, without a new SA-D number or final-release approval. SA-D57 justified reusing unchanged Java/schema/policy test and replay evidence; the My Visits JavaScript change invalidated prior browser rendering proof for that page, so the affected views were reverified on the rebuilt image. T01 is partial and owner AC-10/11 remain pending. No scope, policy, security disposition, infrastructure pin or stage approval changed. The next sequencing choice is whether to finish all open T01 checks before T02; no mandatory acceptance is waived. See `T01_CUSTOMER_BOOKING_AND_VISIT_ACCEPTANCE.md`.

## Prompt 41.1 — focused remediation decision

Owner-approved SA-D75–SA-D79 authorized focused fixes, external AG04 evidence reuse, one consolidated rebuild/exact scan, synthetic session preparation and retention of the December 20 target. DEF-01/02/03, autofocus and favicon were remediated and focused regression verified. This does not constitute owner acceptance, complete T01 closure, SD-04 clearance or authorization to execute T02.

## Prompt 43.2 — unified campaign authority

The owner authorized combined T01–T05 acceptance execution in Prompt 43.2. **SA-D82 is proposed, not formally approved or entered into the canonical owner register.** This execution authority permits shared synthetic fixtures and assertion reuse under approved SA-D57, while retaining separate requirement/case outcomes and all mandatory gates. The 33-case reconciliation and new batch results are in `UNIFIED_ACCEPTANCE_CAMPAIGN.md`. No owner manual acceptance, production promotion workflow, final infrastructure pin or SD-04 disposition is inferred.

## Prompt 44 — approved final feature and campaign decisions

Prompt 44 explicitly approved SA-D82–SA-D104 and authorized completion of existing SA-D19. Their canonical text is in `evidence/03-build/SAAS_OWNER_DECISIONS.md`; the earlier SA-D82 proposal above is historical. The owner authorized V19 tenant customer capture, V20 essential password lifecycle, secured consented publication and unified T01–T05 acceptance with independent outcomes. SA-D57 controls evidence reuse. No permanent Oracle/Nginx pin, SD-04 finding disposition, persistent owner-stack upgrade, SMTP delivery, public deployment, Git commit or push was authorized. The isolated task-owned V20 verification and remaining gaps are recorded in `PROMPT44_EXECUTION.md` and `UNIFIED_ACCEPTANCE_CAMPAIGN.md`.

## Prompt 44.1 execution note

No new owner decision was inferred. SA-D57 evidence reuse and the approved SA-D82/103/104 feature-freeze and efficient execution boundaries were applied to focused remediation. The original Docker Library MySQL and provisional Oracle/Nginx security findings remain unresolved under SD-04; no exception, pin change or public deployment was approved. `PROMPT44_1_REMEDIATION.md` records executed changes and test provenance.

## Prompt 46.3 — SA-D105 and owner observations

The owner approved SA-D105 in `evidence/03-build/SAAS_OWNER_DECISIONS.md`: separate ordinary credential exchange at 10 attempts per customer context per 60 seconds, preserving 3/15-minute replacement and existing IP/supervisor limits, with accurate Retry-After and fail-closed boundaries. The owner confirmed one G08 inbox message and reported AC-10/AC-11 outcomes; these are evidence observations, not a release decision. `PROMPT46_3_MANUAL_REMEDIATION.md` records the current corrected candidate and remaining gaps. No owner-environment switch, SD-04 exception, feature expansion, or Stage 4/5 completion was approved.
