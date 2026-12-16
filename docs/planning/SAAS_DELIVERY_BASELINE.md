# SaaS delivery baseline — Prompt 34D.A.4

**Planning amendment only.** SA-D01–SA-D10 are approved architecture direction. Application implementation and V14+ migration SQL are not authorized by this file. All estimates are single-developer planning ranges, not measured Codex throughput.

## 1. Scope and acceptance baseline

Preserve SAAS-01–20 and original FR/BR/NFR/AC/T traceability. Use one establishment per client, shared app and MySQL, `/t/{slug}`, separate platform realm, manual entitlement, tenant-scoped client configuration and operations, and no multi-branch or billing. Core booking/scheduling semantics remain frozen. A SaaS Build is not complete until tenant isolation, onboarding, tenant workflows, P0 credential recovery, original regression/replay, migration/restore and required browser checks pass.

## 2. Dependency-ordered implementation slices

The slices refine the provisional SaaS-00–06 plan based on source dependencies. Estimates include implementation, review and slice-specific tests; the final integrated test/docs allocations are listed separately to prevent omitting them.

| Slice | Scope / requirement links | Dependencies / change areas | Gate, test and stop condition | Optimistic / realistic / pessimistic h |
|---|---|---|---|---:|
| SaaS-00 — Amendment and design lock | SA-D01–10; SAAS-01–20; SAAS-AC baseline | Owner decisions, planning docs, threat model | Approve exact tenant/lifecycle/security decisions. Stop if support, suspension or permission semantics remain ambiguous. No migration. | 1 / 2 / 4 |
| SaaS-01 — Tenant schema and V13 rehearsal | SAAS-02/03/05/19/20; NFR-007; AC-09/21/25/26 | New V14+ design/implementation; service/session/context/booking/identity/queue/reconciliation tables | Exact V14+ approval, backup/restore, preflight for orphan/tenant mismatch, composite FKs/indexes, populated V13 copy. Stop on ambiguous ownership or mismatch; no persistent acceptance DB. | 7 / 9 / 13 |
| SaaS-02 — Trusted tenant context and scoped persistence | SAAS-02/03/07/14/19; FR-002/017; BR-010/014 | Resolver, controllers, services, JDBC/JPA stores, auth filters, throttle, reports, maintenance/retention | MT-01–19/26–30 and concurrent per-tenant operations on real MySQL. Stop on any cross-scope leak or global default fallback. | 10 / 14 / 20 |
| SaaS-03 — Platform admin, onboarding and manual activation | SAAS-04/05/13/20; FR-017/BR-014 | Platform identity/session/audit, provisioning service, idempotency, tenant state and setup flow | Separate role/session; no tenant secret access; repeat-safe setup and platform audit. Stop until bootstrap, MFA and entitlement lifecycle decisions are approved. | 5 / 8 / 12 |
| SaaS-04 — Client admin, permissions and core configuration | SAAS-06/07/08/09/10/11/14; FR-001/017; AC-14/16/26 | Permission catalogue/ceiling, config version/effective dates, services, durations, sessions, windows, modes, capacity, counters, staff | Config validates future terms only; active-commitment locks; tenant A cannot alter B. Demonstrate clinic 30m/window and synthetic bank 10m/sequence. Stop on changed confirmed terms or P0 semantics. | 7 / 11 / 17 |
| SaaS-05 — Tenant portals and marketing essentials | SAAS-12/15/16/17/18; FR-003/009/010; NFR-003/004 | Path-aware templates, links/forms/JS/CSRF/cookies/polling, marketing projection, featured consent, enquiry endpoint | Both tenant customer/staff paths; no marketplace; only approved public fields; contact/data handling approved. Stop if contact details/notice/retention or promotion consent are not supplied. | 7 / 11 / 17 |
| SaaS-06 — Staff-assisted credential recovery | P0 recovery; SAAS-07/19; AC-20/25/26 | Recovery service/API/UI, current tenant verification, credential lifecycle/audit/idempotency | Owner-approved identity verification, authorized role, replacement/revocation, customer notice, safe retry, cross-tenant denial. Stop if identity proof policy absent. | 4 / 6 / 10 |
| SaaS-07 — Integrated verification and Build closeout | All SAAS and original P0; AC-01–27 | Full Java/real-MySQL regression, replay, restore, isolated browser, security scan/current release gate | All 46 unit/102 IT baseline tests or justified equivalent, core coverage, replay checksum, migration restore, MT isolation, both modes, responsive/browser/staff checks. Stop on any security regression. | 8 / 11 / 16 |
| SaaS-08 — Evidence, review and docs | SAAS traceability; eight-stage evidence | Planning/API/ops docs, manifests, evidence hashes, owner review | Actual paths, tests/results, known gaps, human effort unmeasured. No claim of deployment/CI without observation. | 3 / 4 / 6 |
| **Indicative total** | | | Includes credential recovery, migration rehearsal, browser and evidence. | **52 / 72 / 105** |

Ranges are correlated and risks are not additive with certainty; realistic is about 72 hours because of schema/query uncertainty and owner decisions. These estimates exceed the previous 36–52-hour reduced-core estimate. The earlier range covered tenant foundation, minimal onboarding/routes and preserved tests, but did not explicitly budget all requested P0 recovery, exact-candidate browser acceptance, client portal/marketing/promotions/enquiry, and complete documentation under this amendment. Do not present the earlier 36–52h as covering everything now required.

### Excluded from the 52/72/105 estimate

Paid infrastructure, automated billing, multi-branch model, marketing CMS, external email/SMS, promotion scheduling, external assets/CDN, legal/privacy counsel, data migration of a large production corpus, load testing, on-call operation, remote CI setup/repair, vulnerability remediation/exception, public deployment, final submission/publication, and owner response latency. No production traffic/data is assumed. Owner decisions are prerequisites but their elapsed calendar time is not engineering effort.

## 3. Capacity plans

### Confirmed December 15–20 capacity: 38.4 productive hours

Eight hours/day × six days × 80%. This is below the 52-hour optimistic estimate for the complete currently required scope. Do not label a partial foundation as the secure SaaS MVP. If owner approves starting immediately after decisions, planned use is:

| Work block | Hours | Output / explicit remaining work |
|---|---:|---|
| SaaS-00 decision closure and threat model | 2 | Approved implementation boundary, no code before owner resolves blockers. |
| SaaS-01 migration design/implementation and populated V13 copy rehearsal | 7 | Tenant-scope foundation, constraints and preserved data evidence; stop if any orphan/mismatch. |
| SaaS-02 request context, authentication/current authorization and highest-risk query/job scope | 12 | A/B scoped path for critical booking/staff flows; remaining full repository audit if not all paths fit. |
| Tenant security tests | 7 | Highest-risk cross-tenant read/write/FK/credential/idempotency and concurrency gates; full MT matrix remains required. |
| Minimum platform onboarding/manual entitlement | 4 | Separate platform realm and repeat-safe first client provisioning, only if auth model decisions settled. |
| Buffer, review, evidence | 6.4 | Integrate, document and fix defects; not enough to claim all original regression, recovery and browser gates complete. |
| **Total** | **38.4** | **Secure tenant foundation milestone only; not all SAAS-01–20 complete.** |

This plan has no guaranteed feature-complete SaaS endpoint. Customer portals/config editors, staff-assisted credential recovery, marketing enquiry/promotion acceptance, full original regression/replay/restore, browser accessibility and all remaining MT tests may not fit. These cannot be waived; the checkpoint must remain incomplete until passed.

### Conditional extension: December 15–23 capacity 57.6 hours

Assumes three additional days at the same eight gross hours/80% productivity. This is proposed and not a confirmed owner commitment. It adds 19.2 productive hours, but remains below the 72-hour realistic estimate.

| Added/expanded work | Hours | Target and limitation |
|---|---:|---|
| Complete remaining scoped queries/jobs and full MT suite | 4.0 | Still a minimum release-blocking suite, not deferable. |
| Minimal tenant customer/staff routes and two configured demos | 4.0 | Only if tenant foundation passes and owner configuration decisions close. |
| P0 staff-assisted credential recovery | 4.0 | Optimistic floor; identity verification decision required. |
| Original regression/replay/restore + isolated browser acceptance | 4.0 | Insufficient if defects occur; must extend rather than waive checks. |
| Architecture/API/runbook/evidence/review completion | 3.2 | Documentation and evidence; no public launch claim. |
| **Conditional additional capacity** | **19.2** | **Total 57.6; only 52-hour optimistic scope could fit with 5.6h theoretical slack, before owner latency/defects.** |

Full public marketing and working enquiries, promotions, advanced config delegation, all original/manual staff acceptance, vulnerability gate closure and deployment remain outside or uncertain at 57.6h. Since SAAS-15–18 remain canonical requirements, any deferral must be an explicit approved phased release, not silent deletion. If all SAAS-01–20 are required in the December 23 Build completion, obtain more time or formally revise scope/target.

## 4. Revised milestone interpretation

Dates after Dec 20 are planning assumptions only. Proposed Dec 20 is a core SaaS functionality milestone, Dec 23 extended Build target, Dec 24–25 Test, Dec 26 Review, Dec 27 Document, Dec 28–29 Ship, Dec 30 Automate/submission preparation, Dec 31 contingency subject to exact official deadline. Stage 03 cannot be called complete before approved Build scope is integrated and verified. Stage 04–08 activities remain separate evidence gates.

## 5. Critical path and contingency

Owner decisions (tenant path, platform auth, subscription/suspension, permissions, support, enquiry privacy, recovery proof) → migration preflight on restored V13 copy → V14+ approved migration and composite integrity → explicit tenant context/auth/query/job audit → mandatory two-tenant tests → onboarding/config/portal → P0 recovery → original suite/replay/restore/browser → review/docs/evidence. Platform marketing pages must not precede tenant isolation work on the critical path.

Contingency is not currently present in the 38.4h plan; its 6.4h buffer is already needed for review/fixes. The conditional 57.6 plan has at most 5.6 theoretical hours only against the optimistic 52h complete scope, and no margin against realistic effort. Stop after any tenant isolation defect, migration mismatch, weakened business rule, coverage drop below 80% core scheduling, changed replay result, memory/environment failure, or unapproved security decision. Preserve partial work and report scope gap; do not waive tests.

## Prompt 34D.A.5 capacity reconciliation (supersedes prior 38.4/57.6 assumption)

The owner confirmed 66 gross hours at 80% productivity: Dec 15–20 = 38.4 productive hours; Dec 21–23 = 14.4; total **52.8**, target Dec 23. Do not use the prior 57.6 plan. The latest 52/72/105 estimate means optimistic/realistic/pessimistic hours for this reduced competition requirement set. At 52.8 the realistic shortfall is **19.2 hours before contingency**. Reserve 4.8 hours (about 9%) for integration defects/recovery and the available scoped implementation capacity is 48 hours; the realistic shortfall is **24 hours**. Optimistic 52-hour completion consumes nearly all capacity even before a reserve; it is not a responsible promise. No extra owner time is assumed.

| Prompt 35 checkpoint | Realistic hours | Requirements and hard gate |
|---|---:|---|
| 35A Tenant foundation + approved V14–V17 rehearsal | 10 | SAAS-02/03/05/19/20; exact DDL approval, protected V13 copy, backfill/restore, composite integrity. Stop on ambiguous ownership or orphan. |
| 35B Tenant resolution/auth/scoped persistence | 15 | SAAS-02/03/07/14/19; explicit context, current auth, every JDBC/JPA/job/report scope, MT negative tests. Stop on any leak/default fallback. |
| 35C Platform admin/onboarding/activation | 8 | SAAS-04/05/13/20; separate realm, protected bootstrap, audited repeat-safe setup, manual activation. Stop pending bootstrap/lifecycle approval. |
| 35D Client admin/delegation/configuration | 11 | SAAS-06/07/08/09/10/11/14; permission ceiling, future-effective settings, no retroactive terms. Stop if active commitments change. |
| 35E Tenant portals/marketing/promotions/contact | 10 | SAAS-12/15/16/17/18; both booking modes, safe allowlist/consent, owner contact, browser access. |
| 35F Staff-assisted credential recovery | 8 | P0 + SAAS-07/19; approved proof, tenant supervisor, scope/revocation/idempotency/audit/delivery. Stop if proof policy absent. |
| 35G Integrated verification/Stage 03 evidence | 10 | All requirements, real MySQL, 46/102 regression, replay, restore, two-tenant/browser/accessibility, evidence/review. No gate waived. |
| **Realistic total** | **72** | Exceeds confirmed 52.8 by 19.2; with 4.8 reserve, shortfall 24. |

Dependencies: 35A→35B→35C→35D; 35E depends on 35B/35D; 35F depends on 35B and approved identity proof; 35G integrates all. Migration and isolation tests begin in 35A/35B, not at the end. Keep 4.8h contingency outside optimistic implementation. Parallelized/overlapping hours are not assumed for one developer.

The available 52.8h cannot responsibly promise all approved competition scope at realistic effort. Owner must choose additional productive time (at least 24 hours including reserve), a later Build date, or a documented phased scope decision. If scope is reduced, keep tenant isolation, populated migration/restore, security tests, P0 recovery and original verification mandatory; candidates for explicit post-Build deferral are marketing/promotions/contact polish or advanced client self-service config, but they remain SAAS requirements and cannot be silently marked complete. Dec 24–31 milestones remain proposed; post-Dec23 availability and official submission cutoff are unconfirmed.

## Prompt 36 · Build gate reconciliation

The Stage 3 candidate has integrated MySQL regression, coverage, canonical
replay, acquired-baseline preservation, isolated startup/restart and current
scan evidence. The SaaS-07 responsive/browser/staff check remains unverified
for representative tenant journeys against the final candidate. The earlier
35G readiness verdict does not waive that gate. Comprehensive browser and
accessibility acceptance remains in Stage 4; the minimum Build check needs
evidence or an explicit owner-approved gate revision. Formal Test, Review,
Document, Ship and Automate and public-release security gates remain separate.

## Prompt 36.1 · Browser gate status

The browser-control host was unavailable; representative client/staff browser
and responsive checks were not run. SaaS-07's minimum browser gate remains
open. Comprehensive browser/accessibility acceptance remains a later stage.

### Prompt 36.2 closure

The SaaS-07 minimum responsive/browser/staff Build check passed in local Chrome 151 using isolated pinned infrastructure and a rebuilt inactive candidate after a focused reception receipt fix. Both booking modes, staff operational journey, 360/768/1280 px layouts and monitored browser console were exercised. Comprehensive Stage 4 browser/accessibility acceptance remains open.
