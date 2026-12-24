# Stage 04 acceptance traceability — Prompt 37

Planning classification, not a pass declaration. Source codes: R=`docs/REQUIREMENTS.md` (and `USER_STORIES.md`/`MVP_SCOPE.md`); A=`docs/ACCEPTANCE_CRITERIA.md`; S=`docs/planning/SAAS_TRACEABILITY_AND_ACCEPTANCE.md`; M=`docs/design/MANUAL_ACCEPTANCE_CHECKLIST.md`. Binding refinements are in D/P/C/ED and SA-D01–56. Evidence codes: U=Prompt 35G.2.1 full 58/140 + coverage (`/tmp/queuenexus-prompt35g21/final-verify.log`); F=35G.2.1/2.2 focused provisioning (`/tmp/queuenexus-prompt35g22/focused-test.log`); R24=35G canonical replay; V=35G fresh and 35G.2.1 acquired V13→V18 proof; B=36.2 rendered/focused/scanned final candidate (`/tmp/queuenexus-prompt362/`); C=owner-reported passing PR #13 CI, not independently rechecked; S33=release security assessment. These are historical Build results, not Stage 4 executions.

`P` means partial, `R` reusable for the stated subcheck, `N` no direct acceptance result, `D` approved deferral, `X` blocked. All rows have **acceptance outcome OPEN** until the stated method is executed/reviewed at its checkpoint; `R` never means an entire requirement is accepted. Effort is incremental planning hours for that row's **grouped checkpoint work**, not additive across rows that share a checkpoint. Dependencies: I=isolated two-tenant fixture; O=owner manual participation; H=protected SMTP config/authorization; Q=security owner disposition; Dp=target deployment decision. Priorities: 0 mandatory release/P0, 1 important usability, 2 approved deferral.

## Original functional and nonfunctional requirements

| ID | Source | Existing evidence / applicability | Missing scenario; method | Priority | Depends | Effort group | Checkpoint | Outcome |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| FR-001 | R | U,V P | Two config fixtures, safe edits; MySQL/API/browser | 0 | I | T02 | T02 | OPEN |
| FR-002 | R | U,F P | Cross-role/current revocation; API/browser | 0 | I | T03 | T03 | OPEN |
| FR-003 | R | U,B P | Both modes, inventory authority, limits/errors; browser/API | 0 | I,O | T01 | T01 | OPEN |
| FR-004 | R | U,B P | Phone-free timing and boundary arrival; owner/browser | 0 | I,O | T01 | T01 | OPEN |
| FR-005 | R | U P | Cancel/rebook/once-only quota; browser/API | 0 | I | T01 | T01 | OPEN |
| FR-006 | R | U,R24,B P | Mixed fairness and concurrency; fixture/API | 0 | I | T04 | T04 | OPEN |
| FR-007 | R | U,B P | Miss/start deadlines and return; fixture/API/browser | 0 | I | T04 | T04 | OPEN |
| FR-008 | R | U P | Pause/outage/interruption recovery; API/browser | 0 | I | T04 | T04 | OPEN |
| FR-009 | R | U,B P | My Visits/loss/replacement/denial; browser | 0 | I,O | T01 | T01 | OPEN |
| FR-010 | R | U,B P | All staff dashboards and reasons; browser | 0 | I,O | T02 | T02 | OPEN |
| FR-011 | R | U,F P | Sensitive audit rollback and correction; API | 0 | I | T03 | T03 | OPEN |
| FR-012 | R | R24 R | Three-policy report review/reproducibility; evidence review | 0 | — | T05 | T05 | OPEN |
| FR-013 | R | U P | Missed visit choice/exclusivity; browser/API | 0 | I | T01 | T01 | OPEN |
| FR-014 | R | U,B P | Shared quota and both modes; MySQL/browser | 0 | I | T01 | T01 | OPEN |
| FR-015 | R | U P | Closing blockers, corrections; API/browser | 0 | I | T04 | T04 | OPEN |
| FR-016 | R | U,V P | Outage/fallback/reconciliation/restart; isolated failure drill | 0 | I,O | T05 | T05 | OPEN |
| FR-017 | R | U,F P | Tenant admin/report/audit delegation; browser/API | 0 | I | T02 | T02 | OPEN |
| NFR-001 | R | U,F P | Concurrent contention/rollback workloads; MySQL | 0 | I | T04 | T04 | OPEN |
| NFR-002 | R | U,V P | Committed in-service durability in integrated restart; isolated drill | 0 | I | T05 | T05 | OPEN |
| NFR-003 | R | U,R24,B P | Explanation, public privacy and accessible UI; browser/review | 0 | I | T03 | T03 | OPEN |
| NFR-004 | R | U,S33 P | Synthetic/config/evidence secret audit; static review | 0 | — | T06 | T06 | OPEN |
| NFR-005 | R | U,C P | Clean-checkout Compose and current CI proof; integrated/CI | 0 | Dp | T07 | T07 | OPEN |
| NFR-006 | R | B P | AC-11 timed assisted registration; owner measurement | 0 | O | T01 | T01 | OPEN |
| NFR-007 | R | V P | Independent restore/runbook and full stack persistence; drill | 0 | I,O | T05 | T05 | OPEN |
| NFR-008 | R | U,F,S33 P/X | Current security/CI/deployment gate; assessment | 0 | Q,Dp | T06/07 | T06/07 | OPEN |

### Original business rules (binding through the AC method)

| ID | Source | Existing evidence / applicability | Missing scenario; required method | Priority | Depends | Effort group | Checkpoint | Outcome |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| BR-001 | R | U,B P | Half-open admission and preserved closing grace; AC-14 fixture/browser | 0 | I | T01/04 | T01/04 | OPEN |
| BR-002 | R | U P | Shared quota/once-only release; AC-14/16 MySQL | 0 | I | T01/04 | T01/04 | OPEN |
| BR-003 | R | U,R24 P | Precedence/compatibility/reason; AC-02/07 API | 0 | I | T04 | T04 | OPEN |
| BR-004 | R | U,R24 P | Episode age and cap; AC-06 fixture | 0 | I | T04 | T04 | OPEN |
| BR-005 | R | U P | Exact miss deadline/return; AC-13/17 fixture | 0 | I | T04 | T04 | OPEN |
| BR-006 | R | U P | Pause/interruption occupancy; AC-19/24 drill | 0 | I | T04/05 | T04/05 | OPEN |
| BR-007 | R | Docs P | Synthetic/config/evidence review; NFR-004/AC-27 | 0 | — | T06 | T06 | OPEN |
| BR-008 | R | U P | Replacement/decline exclusivity; AC-15 browser/MySQL | 0 | I | T01 | T01 | OPEN |
| BR-009 | R | U,R24 P | Recovery thresholds/gap; AC-17 fixture | 0 | I | T04 | T04 | OPEN |
| BR-010 | R | U P | Coordinated atomic dispatch; AC-04/18 contention | 0 | I | T04 | T04 | OPEN |
| BR-011 | R | U P | Claim/correction/finalization; AC-19 MySQL/API | 0 | I | T04 | T04 | OPEN |
| BR-012 | R | U,B P | Token/credential separation; AC-03/20 browser/MySQL | 0 | I | T01/03 | T01/03 | OPEN |
| BR-013 | R | U,F P | Replay/retention/unavailable DB; AC-18/21 drill | 0 | I | T04/05 | T04/05 | OPEN |
| BR-014 | R | U,F P | Current authority/audit/retention; AC-12/26 API | 0 | I | T03 | T03 | OPEN |
| BR-015 | R | U P | Early claim/remedy rollback/cutoff; AC-23 MySQL | 0 | I | T04 | T04 | OPEN |

US-01–US-16 trace through the corresponding FR, BR and AC rows.

## Original acceptance criteria

| ID | Source | Existing evidence / applicability | Missing scenario; required method | Priority | Depends | Effort group | Checkpoint | Outcome |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| AC-01 | A | U,B P | Live unarrived reservation versus walk-in; integrated API | 0 | I | T04 | T04 | OPEN |
| AC-02 | A | U,B P | All counter states/capabilities; integrated/browser | 0 | I | T04 | T04 | OPEN |
| AC-03 | A | U P | Last-slot/token race, no midnight reset; MySQL contention | 0 | I | T04 | T04 | OPEN |
| AC-04 | A | U P | Same/multiple counter dispatch race; MySQL contention | 0 | I | T04 | T04 | OPEN |
| AC-05 | A | U,F P | Every unauthorized priority role; API/browser | 0 | I | T03 | T03 | OPEN |
| AC-06 | A | U,R24 R/P | Mixed episode/bypass and rollback proof; fixture/replay review | 0 | I | T04 | T04 | OPEN |
| AC-07 | A | U,R24,B P | Reason text across precedence classes; API/browser | 0 | I | T04 | T04 | OPEN |
| AC-08 | A | R24 R | Artifact/input/policy reproducibility review; evidence | 0 | — | T05 | T05 | OPEN |
| AC-09 | A | U,V P | Booking/claim/dispatch/in-service restart snapshot; isolated drill | 0 | I | T05 | T05 | OPEN |
| AC-10 | A | B P | Owner phone-free end-to-end; browser | 0 | O,I | T01 | T01 | OPEN |
| AC-11 | A | B P | Timed after-sign-in target, conditions; owner measurement | 0 | O | T01 | T01 | OPEN |
| AC-12 | A | U,F P | Priority/correction/recovery actor/action/reason; API/audit | 0 | I | T03 | T03 | OPEN |
| AC-13 | A | U P | Exact deadline and start/miss race; controlled clock/MySQL | 0 | I | T04 | T04 | OPEN |
| AC-14 | A | U,B P | Boundaries, early/grace/late, closure, quota/cancel; API/browser | 0 | I | T01/04 | T01/04 | OPEN |
| AC-15 | A | U P | Recovery last-slot race, chain limits; MySQL/browser | 0 | I | T01/04 | T01/04 | OPEN |
| AC-16 | A | U,B P | Both modes and shared live quota; MySQL/browser | 0 | I | T01 | T01 | OPEN |
| AC-17 | A | U,R24 P | Thresholds/freeze/gap/category reset; fixture/API | 0 | I | T04 | T04 | OPEN |
| AC-18 | A | U,F P | Lost response, rollback, coordinated race and retention; MySQL | 0 | I | T04 | T04 | OPEN |
| AC-19 | A | U,F P | Closing blockers/late grace/audit rollback; API/browser | 0 | I | T04 | T04 | OPEN |
| AC-20 | A | U,B P | View/manage split, expiry/revocation/logs; browser/security | 0 | I | T03 | T03 | OPEN |
| AC-21 | A | U,V P | Actual backup restore plus outage/fallback; isolated drill | 0 | I,O | T05 | T05 | OPEN |
| AC-22 | A | R24 R | Metric definitions/report and repeated-input proof; evidence review | 0 | — | T05 | T05 | OPEN |
| AC-23 | A | U P | Very-early assignment rollback/remedy cutoffs; MySQL | 0 | I | T04 | T04 | OPEN |
| AC-24 | A | U P | Held interruption/offline attribution/no duplicate work; drill | 0 | I,O | T05 | T05 | OPEN |
| AC-25 | A | U,F P | Post-lock time/contention and credential loss; MySQL/security | 0 | I | T04 | T04 | OPEN |
| AC-26 | A | U,F,B P | Role revocation, CSRF/session/rate, retention; browser/API | 0 | I | T03 | T03 | OPEN |
| AC-27 | A | U,V,B,C,S33 P/X | Current CI, restore, secure target and zero Critical; release gate | 0 | Q,Dp | T06/07 | T06/07 | OPEN |

## SaaS amendment acceptance (additive)

| ID | Source | Existing evidence / applicability | Missing scenario; required method | Priority | Depends | Effort group | Checkpoint | Outcome |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| SAAS-01 / SAAS-AC-01 | S | Docs,B P | B2B wording/entitlement and no marketplace claims; review | 0 | O | T02 | T02 | OPEN |
| SAAS-02 / SAAS-AC-02 | S | U,V P | Two clients one running app/DB; integrated observation | 0 | I | T02 | T02 | OPEN |
| SAAS-03 / SAAS-AC-03 | S | U,V P | MT-01–30 inventory and negative FK attempts; MySQL | 0 | I | T03 | T03 | OPEN |
| SAAS-04 / SAAS-AC-04 | S | U P | Platform/tenant realm crossing, logout; browser/API | 0 | I | T02/03 | T02/03 | OPEN |
| SAAS-05 / SAAS-AC-05 | S | U,F P | Repeat-safe onboarding to configured tenant; API/browser | 0 | I | T02 | T02 | OPEN |
| SAAS-06 / SAAS-AC-06 | S | U,F P | Tenant admin A cannot alter B; browser/API | 0 | I | T02/03 | T02/03 | OPEN |
| SAAS-07 | S | U,F P | Tenant staff roles/counter grants; API/browser | 0 | I | T03 | T03 | OPEN |
| SAAS-08 / SAAS-AC-08 | S | U,F P | Fixed ceilings/current revocation and replay; API | 0 | I | T03 | T03 | OPEN |
| SAAS-09 / SAAS-AC-09 | S | U P | 10/30 minute duration and immutable terms; MySQL/browser | 0 | I | T02 | T02 | OPEN |
| SAAS-10 / SAAS-AC-10 | S | U P | Service/session/counter/capacity edits and locks; API/browser | 0 | I | T02 | T02 | OPEN |
| SAAS-11 / SAAS-AC-11 | S | U,B P | Both tenant portal booking modes/CSRF/no-store; browser | 0 | I | T01/03 | T01/03 | OPEN |
| SAAS-12 / SAAS-AC-12 | S | U,B P | Tenant branding/private portal/status scope; browser | 0 | I | T01/03 | T01/03 | OPEN |
| SAAS-13 / SAAS-AC-13 | S | U P | DRAFT/ACTIVE/SUSPENDED, manual entitlement/audit; API/browser | 0 | I | T02 | T02 | OPEN |
| SAAS-14 / SAAS-AC-14 | S | U P | Tenant report/audit denial and projection; browser/API | 0 | I | T02/03 | T02/03 | OPEN |
| SAAS-15 / SAAS-AC-15 | S | B P | Marketing truth, accessible/keyboard review; browser | 0 | O | T03 | T03 | OPEN |
| SAAS-16 / SAAS-AC-16 | S | Docs P | Industry claims vs implemented capability; content review | 0 | O | T03 | T03 | OPEN |
| SAAS-17 / SAAS-AC-17 | S | U P | Consent withdrawal and allowlist; API/browser | 0 | I | T02/03 | T02/03 | OPEN |
| SAAS-18 / SAAS-AC-18 | S, SA-D47/48, Prompt 46.2 owner approval | 10 focused unit + 6 fake-SMTP real-MySQL P; one live HTTPS API/UI P | Approved durable limits and one live synthetic submission verified; owner inbox receipt, displayed sender/subject/body/Reply-To and final security gates remain. See PROMPT46_2_SMTP_ACCEPTANCE.md. | 0 | O | Prompt 46.2 | Owner confirmation | OPEN |
| SAAS-19 / SAAS-AC-19 | S | U,F,R24 P | All original P0 plus MT negative suite/recovery; integrated | 0 | I | T03/04/05 | T05 | OPEN |
| SAAS-20 / SAAS-AC-20 | S | U,V P | Two tenant onboarding on one artifact; integrated | 0 | I | T02 | T02 | OPEN |
| SAAS-AC-21 | S, SA-D71 amendment | Historical V P | Fresh V1–V18 final-schema migration/integrity, final-schema backup/restore and restart; historical V13 restoration/preservation re-execution superseded, archive/evidence retained | 0 | I,O | fresh build/T05 | T05 | OPEN |
| SAAS-AC-22 | S | B P | All roles, both modes, 360/768/1280, accessibility/CSP/print | 0 | I,O | T03 | T03 | OPEN |

`SAAS-AC-07` and `SAAS-AC-20` are not separately worded in the approved acceptance list; their corresponding SAAS-07/20 requirements remain mapped above. The original per-ID MT definitions were not recovered. [Prompt 38 recovery and Prompt 39 approved case ledger](MT_DEFINITION_RECOVERY.md) preserves partial historical anchors; SA-D58 approves the newly defined cases and SA-D59 resolves MT-23 into A/B subcases. There are 30 parent and 33 executable case entries, all currently NOT_VERIFIED. T03 must review assertions and execute missing verification before certifying them. Approved deferrals: multi-branch, automated billing, logo upload, payments, SMS/WhatsApp, Redis absent measured need, native apps and other P1/P2 items (`MVP_SCOPE.md`, SA-D08/43). No approved acceptance criterion is deferred by this table. SA-D57 governs reuse for every row: historical U/F/V/B results remain reusable only where source/runtime/contract impact supports them; no Prompt 39 application result is newly executed.

## Prompt 39 acceptance boundary

**Revised Prompt 40.1 scope overlay:** SA-D71 preserves SAAS-AC-21 and MT-30C IDs while replacing mandatory historical V13 archive restoration/V13→V18 synthetic-data preservation re-execution with fresh V1–V18 final-schema migration and integrity verification. The historical V result remains cited with its original provenance but cannot pass the newly constructed release candidate. Final-schema backup/restore and restart are separately mandatory. SA-D70 requires the complete current unit/real-MySQL suite, coverage and replay in the subsequent authorized checkpoint; other original/SaaS acceptance IDs, all 30 MT parents and 33 executable entries remain OPEN/NOT_VERIFIED. Security candidate scans do not satisfy functional acceptance.

**Stage 4 Test acceptance:** original AC-01–27, applicable SAAS-AC and the approved MT case ledger, owner browser/accessibility, actual restore, integrated results and current CI remain open until their checkpoint results are recorded. **Public-release readiness:** SD-04's zero-unresolved-Critical gate, final target security/deployment evidence and separately authorized live Gmail remain independent release obligations. No gate is moved or waived by this separation; a Test result cannot clear public release security by implication.

## Prompt 40.2 provisional assertion evidence

The newly built image and final clean 58-unit/141-real-MySQL suite, coverage, 24 canonical replay comparisons, fresh V1–V18 runtime, schema metadata and app/DB restarts are documented in `T06A2_FRESH_BUILD_AND_AUTOMATED_TESTING.md`. They supply current candidate evidence for applicable original and SaaS functional, tenant integrity and reliability rows. In particular, SAAS-AC-21/MT-30C now have a fresh V18 migration history and schema inventory; MT-14 has attributable FK metadata; MT-30B has an empty-schema restart observation. **No complete MT entry or parent is passed by these partial assertions.** Negative FK enforcement across all required relationships, representative two-tenant fixture continuity, integrated final-schema restore/retention, owner browser/accessibility, HTTPS, workload, CI and final approved infrastructure remain assigned to their existing checkpoints. Historical Prompt 40.1 `NOT_BUILT` and `REEXECUTION_REQUIRED` entries above are preserved as prior-state evidence; this paragraph is the current provisional overlay, not final release acceptance.
## Prompt 41 T01 traceability delta

The original requirement IDs and full matrix above remain binding. For FR-003/004/005/009/013/014, AC-10/11/14/15/16/20/25/26 and SAAS-AC-11/12/19, Prompt 41 produced the case-level evidence in [T01 execution](T01_CUSTOMER_BOOKING_AND_VISIT_ACCEPTANCE.md); requirement outcomes remain **OPEN/PARTIALLY_VERIFIED** where wider assertions or owner review remain. MT-06/07 are `VERIFIED` through inspected Prompt 40.2 BookingIT/TenantCustomerIT assertions plus current two-tenant rendered My Visits; MT-08/23A/25 are `PARTIALLY_VERIFIED`; the other 28 executable entries are `NOT_VERIFIED`. No parent requiring multiple subcases was closed. This delta does not turn a reused suite result into a newly executed test or alter T04 contention, T05 recovery, T06b security or T07 final integrated gates.

## Prompt 43.2 current case overlay

[Unified acceptance campaign](UNIFIED_ACCEPTANCE_CAMPAIGN.md) maps each of the 33 approved executable MT entries to actual passing XML methods, inspected assertions, subsequent HTTP/browser checks and its residual predicate. Prompt 43.2 MT outcomes superseded the historical Prompt 41 delta: **23 supported, 10 partial; MT-23 parent supported, MT-30 open**. The original FR/AC and SAAS/SAAS-AC rows above remain open where their broader scenario, owner observation, CI, exact infrastructure or security gate is outstanding. Specifically SAAS-17/SAAS-AC-17 has a confirmed missing platform publish/unpublish implementation under SA-D19; SAAS-14/SAAS-AC-14 still needs nonzero A/B report isolation; SAAS-AC-21 still needs final-schema representative restore and restart. SA-D82 is proposed only. No accepted business requirement was removed or renumbered.

## Prompt 44 V20 candidate delta

SA-D82–SA-D104 and completion of SA-D19 are approved in the canonical owner register. The current 59-unit/144-real-MySQL suite, 24 replay comparisons, V20 migration, focused HTTPS/browser evidence, exact image scan and restore/restart observations are in `PROMPT44_EXECUTION.md`. The case-level reconciliation in `UNIFIED_ACCEPTANCE_CAMPAIGN.md` now reports **33 supported / 0 partial** MT executable entries. SAAS-17/SAAS-AC-17/MT-20/21 gained positive and negative consented-publication evidence; V19/V20 customer capture and password obligations gained current focused/integrated verification. MT-14 and MT-29 gained complete V20 FK/orphan inventory and rollback-only direct enforcement/natural-key negatives. All 33 MT executable cases have attributable case-level support; broader original FR/AC, SAAS/SAAS-AC, rendered workflow, owner, CI and release gates remain open as specified in the gap register. This delta does not alter approved IDs or imply complete Stage 4 Test acceptance.

## Prompt 46.3 acceptance overlay

G08 private live Gmail delivery is **owner-confirmed** for one synthetic message (reference `G08-20261221-21BF6ECA`) with matching sender, subject, Reply-To and body; the prior one-shot backend/browser evidence remains separately attributable. AC-10 is **owner-reported end-to-end** for a phone-free walk-in, token, call, start, completion and idle counter on December 21. AC-11 is **owner-reported under 30 seconds**, without an exact stopwatch duration; formal measured sign-off remains a distinct decision. FR-003/004/005/009 and relevant receipt/credential/usability subchecks gained the current 66+150 suite and 61 isolated HTTPS assertions in [Prompt 46.3](PROMPT46_3_MANUAL_REMEDIATION.md). This does not change the 33 MT case definitions or relabel reused evidence as newly run. remaining MA checklist, current CI/final integrated environment and SD-04 retain their open outcomes.
