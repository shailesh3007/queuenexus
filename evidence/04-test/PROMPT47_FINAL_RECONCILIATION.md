# Prompt 47 — final Test evidence reconciliation

**Subsequent decision:** Prompt 47.1 approved SA-D106, including MAN-023 deferral and focused MAN-046/050/051 remediation. This file preserves the Prompt 47 evidence state; [Prompt 47.1](../05-review/PROMPT47_1_TARGETED_REMEDIATION.md) is the current disposition. Its new candidate remains inactive.

**Status: acceptance evidence gaps remain.** This is a read-only/source review of the current uncommitted `main` worktree at `29f790f96fbe9378d887551be29f5e9bf24f70ec`. The owner `qn441` runtime, database, SMTP, TLS and secrets were not touched. Current private candidate is `queuenexus:prompt46-3-final`, image `sha256:3314b0f6e3df2cf9738a74c4ccbed0a63bdf3f533b522c721e445a21fb40e199`, embedded JAR `7faf1fb24766c84d2be1e9b45673576eeebe5a50d8d581275e443f3536a97d52` ([switch record](PROMPT46_4_OWNER_SWITCH.md)).

## Evidence and impact ledger

| Class | Evidence and applicability |
| --- | --- |
| Reused passing | Prompt 46.3 full Java 21/Oracle MySQL run: **66 unit + 150 integration = 216/216**, zero failure/error/skip; fresh JaCoCo overall **90.87% line/70.30% branch** ([record](PROMPT46_3_MANUAL_REMEDIATION.md)). Prompt 46.3 isolated HTTPS/browser/print **69/69**. The current candidate was not rebuilt after these results. |
| Reused historical with scope | **24/24** canonical policy replay comparisons ([T06a.2](T06A2_FRESH_BUILD_AND_AUTOMATED_TESTING.md)); **33/33** approved executable MT cases and **30/30** parents have attributable support in the [case campaign](UNIFIED_ACCEPTANCE_CAMPAIGN.md), including later focused V20 cases. Apply SA-D57 to unaffected policy paths; these are not new runs or proof of all broader MA/release criteria. |
| Newly verified here | Read-only Git/evidence/source review and owner-reported observations in this prompt. **No application tests or runtime checks executed**; the owner environment was not contacted. |
| Invalidated or limited | Prompt 46.3 Java vulnerability DB dated December 17 is stale; zero Java scan rows cannot establish current clearance. Existing local results are not current committed GitHub CI. Prompt 46.4 44-table count continuity does not prove full row identity. New owner observations do not establish internal retries, atomicity, capacity release or competing-demand fairness without linked automated evidence. |
| Avoided duplication | No full suite, replay, browser campaign, migration, scan, Docker or SMTP execution repeated. |
| Open mandatory | Formal MA negatives/edge cases, owner screenshot or redacted evidence where required, current committed CI, final integrated release verification, refreshed Java vulnerability intelligence and SD-04 finding disposition. |

## Owner acceptance reconciliation

The owner reports the selected 20 Prompt 47 scenarios against the protected candidate: G08 exactly one correct inbox delivery; AC-10 phone-free walk-in and complete service; AC-11 registration under 30 seconds **without a stopwatch duration**; customer time-window and sequence booking; staff-assisted booking; ordinary/private receipt printing; My Visits and individual tracking; cancellation with allowance change; private and expired-reservation replacement; reservation check-in; normal counter dispatch/completion; interruption; supervisor reconciliation/requeue; remedial completion; automatic missed turn/counter release; customer return; missed-turn recovery dispatch/completion; and credential security. The five explicitly confirmed credential checks are current management access, repeated legitimate exchanges within SA-D105, revoked old credential denial, unchanged status credential viewing, and exact valid private proof for supervisor-assisted replacement. These are **owner-confirmed**, not agent-executed tests. Clipboard feedback was observed, but pasted-value comparison was not established. Allowance restoration was observed; exact inventory release is not inferred. Missed-turn recovery was demonstrated; fairness with competing demand relies on separately attributable automated evidence. No screenshot alone proves claim-attempt history, uniqueness or atomicity.

Canonical [MA checklist](../../docs/design/MANUAL_ACCEPTANCE_CHECKLIST.md) remains broader than these selected observations. Owner observations newly support MA-01 booking modes, MA-02 tracking, MA-03 cancellation/replacement, MA-04 AC-10/11, MA-05 positive check-in, MA-06 single dispatch, MA-10 missed-turn/return/recovery, MA-12 normal and remedial completion, MA-14 interruption, and MA-15 supervisor reconciliation. They do **not** close MA-01 duplicate/max/cutoff/capacity negatives; MA-05 invalid/duplicate check-in; MA-06/07/09 competing-demand fairness/preference; MA-08 priority/audit; MA-10 late-arrival boundary; MA-11 incompatible counter denial; MA-13 pause/resume; MA-15 all corrections/closing; MA-16 outage hold; MA-17/18 all-role authorization/configuration; MA-19/20 restart; or the remaining CX/SAAS checklist rows merely by being related. Preserve prior result lines as historical step-level evidence. Targeted owner screenshot/notes and existing automated case references should be attached before marking a complete MA row passed.

## Supplemental UrbanGlow

Owner-reported business `URBANGLOW` / `urbanglow-salon` (UUID `da5a59ab-0b6f-42b3-bfea-0e0f438b8bb6`) was created at Asia/Kolkata, ARRIVAL_AWARE_FAIR, DRAFT/INACTIVE, config version 0. Initial tenant establishment/coordination and platform audit/outcome each had one attributable row and zero ceilings. After ceiling configuration: 15 ceiling rows, two audit and two outcomes, creation HTTP 201, ceiling HTTP 200, 30-day outcome expiry; lifecycle and entitlement remained DRAFT/INACTIVE. This is **supplemental owner-reported validation in progress**, not completed tenant lifecycle acceptance. Administrator provisioning, password lifecycle, operations, booking and database inspection await the owner; this supplemental path alone does not block independent documentation work.

## Manual observation register, MAN-001–051

Status below applies to the observed issue, not the whole MA case. Earlier dispositions remain detailed in [Prompt 46](PROMPT46_UI_REVIEW.md), [46.1](PROMPT46_1_OWNER_SWITCH.md) and [46.3](PROMPT46_3_MANUAL_REMEDIATION.md).

| IDs | Current classification and boundary |
| --- | --- |
| 001 | **Resolved with evidence:** G08 one live delivery, owner-confirmed. |
| 002–004, 006–008 | **Resolved with evidence** for the targeted platform layout, trusted browser, selected context, safe feedback, compatibility refresh and navigation checks; complete owner role/accessibility acceptance remains separate. |
| 005 | **Unconfirmed observation:** prior undefined staff dropdown was not reproduced; no speculative fix. |
| 009–013 | **Partially resolved:** definitions recovered in Prompt 46.1, targeted owner-stack UI checks passed; full owner usability judgment remains open. |
| 014–022, 024–034, 036–044 | **Resolved with evidence** at the specific defect/targeted assertion level in Prompt 46.3; MAN-022 populated last-served and MAN-029 issued-token positive paths passed. MAN-024's historical duplicate cause remains unconfirmed despite corrected single-receipt replay. MAN-043/044 apply approved SA-D105. Full formal MA gates remain independent. |
| 023 | **Proposed deferral requiring owner approval:** eligible-demand summary is a new monitoring projection outside SA-D103 freeze; do not silently add or approve it. |
| 035 | **Resolved with evidence:** post-terminal private credential replacement remains legitimate private access, without reinstating the cancelled booking. |
| 045 | **Unconfirmed observation:** intermediate-width homepage concern needs a targeted width/viewport and visible reproduction; prior 360/768/1280 checks alone do not prove every intermediate width. |
| 046 | **Confirmed non-blocking defect:** customer-facing expired-entitlement wording remains technical at `journey.js:854`; underlying expiry/late-recovery state is preserved. |
| 047–049 | **Unconfirmed observations:** replacement control layout, supervisor proof identifier usability and possible time formatting discrepancy need precise viewport/state or timestamp evidence. Do not weaken exact-proof recovery for MAN-048. |
| 050 | **Confirmed non-blocking presentation defect:** fixed journey stages at `journey.js:948` can still label a missed-turn state as waiting, while `friendlyStatus` separately maps `SKIPPED` to missed call. No backend lifecycle failure is inferred. |
| 051 | **Confirmed non-blocking frontend feedback defect:** `platform.js:67` says “selected client” for all `VALIDATION_FAILED`, including business creation with no selection. Owner reported leading-tab timezone rejected HTTP 400 without persisted establishment, then corrected UrbanGlow creation; backend rejection is valid. Field-specific error and optional trim behavior require separate minimal change review. |

## Next decisions and gates

Owner decision: approve/decline MAN-023 scope deferral; approve targeted remediation of confirmed MAN-046/050/051 presentation defects if desired, preserving the current owner candidate until a separately authorized switch. Obtain precise evidence for MAN-045/047–049 before classifying them as defects. Stage 4 remains open on formal acceptance, CI and integrated gates. Stage 5 review findings are in [Prompt 47 review](../05-review/PROMPT47_CONSOLIDATED_REVIEW.md). SD-04 still blocks public release; private testing authorization is separate.
