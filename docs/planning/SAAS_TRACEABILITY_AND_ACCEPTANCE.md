# SaaS requirement traceability and acceptance amendment

SAAS IDs are additive amendment requirements, not replacements for original FR/US/BR/NFR/AC/test IDs. The owner approved SA-D01–SA-D10. Existing FR-001–FR-017, BR-001–BR-015, AC-01–AC-27, all original traceability and historic test results remain intact. Proposed new work stories use `SAAS-US-*`; proposed acceptance checks use `SAAS-AC-*`; detailed security tests are MT-01–MT-30 in the [test matrix](SAAS_TENANT_ISOLATION_CONTRACT.md). Do not overwrite the accepted replay matrix or expected outputs.

## SAAS-01–SAAS-20 mapping

| Requirement | Existing trace | Amendment story / acceptance | Slice |
|---|---|---|---|
| SAAS-01 B2B subscription SaaS, not marketplace | Product vision; FR-001/017, NFR-005 | SAAS-US-01; SAAS-AC-01 product/entitlement model, no marketplace | SaaS-00/03/05 |
| SAAS-02 Shared application/infrastructure | NFR-005/007/008; AC-21/27 | SAAS-US-02; AC-02 all clients share one runtime/DB | SaaS-01/02 |
| SAAS-03 Shared MySQL logical isolation | FR-002/017; BR-010/014; AC-05/26 | SAAS-US-03; MT-01–30, populated migration rehearsal | SaaS-01/02/06 |
| SAAS-04 Platform Super Admin | FR-017; BR-014; AC-26 | SAAS-US-04; SAAS-AC-04 separate realm/no tenant escalation | SaaS-03 |
| SAAS-05 Configuration-driven onboarding | FR-001/017; US-08 | SAAS-US-05; SAAS-AC-05 repeat-safe onboarding | SaaS-03/04 |
| SAAS-06 Independent client administration | FR-017; BR-014; AC-12/26 | SAAS-US-06; SAAS-AC-06 own-tenant admin only | SaaS-04 |
| SAAS-07 Tenant staff accounts/permissions | FR-002; BR-014; AC-05/26; US-14 | SAAS-US-07; MT-03/04/12/13 | SaaS-02/04 |
| SAAS-08 Delegated permissions | FR-017; BR-014; AC-26 | SAAS-US-08; MT-10/11, permission ceiling and revocation | SaaS-04 |
| SAAS-09 Configurable window/service duration | FR-001/014; BR-001/002; AC-14/16 | SAAS-US-09; SAAS-AC-09 10/30 minute generated inventory and immutable existing terms | SaaS-04 |
| SAAS-10 Configurable services/sessions/counters/capacity | FR-001/008/017; US-08; AC-02/14 | SAAS-US-10; tenant CRUD + lifecycle/quotas tests | SaaS-04 |
| SAAS-11 Window and sequence booking | FR-003/014; BR-002/012; AC-03/14/16; US-01/11 | SAAS-US-11; both modes configured and end-to-end, replay unchanged | SaaS-04/05/06 |
| SAAS-12 Independent branded portals | FR-003/009; NFR-003/004; AC-20 | SAAS-US-12; MT-07/23; tenant-only catalog and branding | SaaS-05 |
| SAAS-13 Manual subscription activation | NFR-004/008; SA-D06 | SAAS-US-13; SAAS-AC-13 audited manual activation; lifecycle semantics owner-approved | SaaS-03 |
| SAAS-14 Tenant dashboards/reports | FR-010/017; BR-014; AC-07/26 | SAAS-US-14; MT-19 report isolation | SaaS-02/04 |
| SAAS-15 Public marketing website | PRODUCT_VISION; NFR-005/008 | SAAS-US-15; SAAS-AC-15 product homepage/content accuracy | SaaS-05 |
| SAAS-16 Features/industries | FR-001 generic-engine intent; BR-007 | SAAS-US-16; synthetic vs actual capability wording review | SaaS-05 |
| SAAS-17 Featured-client promotions | No existing requirement/API; owner SaaS addition | SAAS-US-17; MT-20/21 consent and allowlisted projection | SaaS-05 |
| SAAS-18 Business enquiries/demo | No existing form/service; owner SaaS addition | SAAS-US-18; validation, rate, privacy, authorized access/contact behavior | SaaS-05 |
| SAAS-19 Cross-tenant prevention | FR-002/017; BR-014; AC-05/26; NFR-004 | SAAS-US-19; MT-01–19/22/26–30 all mandatory | SaaS-01/02/06 |
| SAAS-20 Onboarding without rebuild/dedicated infra | NFR-005/007/008; SA-D02 | SAAS-US-20; SAAS-AC-20 onboard distinct config on same artifact/runtime | SaaS-03/04/06 |

## Proposed user stories

- SAAS-US-01: A business owner obtains an independently configured workspace under an active manual entitlement.
- SAAS-US-02: Multiple clients use one shared application and database without sharing private data.
- SAAS-US-03: Tenant users and customer authority cannot cross establishment boundaries.
- SAAS-US-04: A platform administrator onboards and manages client access separately from tenant operations.
- SAAS-US-05: Client configuration is provisioned without per-client source changes or rebuilds.
- SAAS-US-06/07/08: Tenant admin manages own staff and only platform-delegated settings; operational role scope remains intact.
- SAAS-US-09/10/11: Client config defines services, durations, sessions, modes, counters, availability and capacity; customer uses the configured booking mode.
- SAAS-US-12/14: Customers and staff receive independent portal/workspace projections and tenant-scoped reports.
- SAAS-US-15/16/17/18: Public marketing presents verified features/industries and only approved promotions; business enquiries follow approved contact/data handling.
- SAAS-US-19: Tenant isolation remains effective under forged slug/UUID, cross-tenant SQL relationships, retries, jobs and concurrency.
- SAAS-US-20: The same artifact/schema serves multiple client establishments.

## Proposed acceptance gates

- SAAS-AC-01: Product wording describes B2B workspace SaaS and does not imply marketplace, real customers, live wait metrics or unsupported branches.
- SAAS-AC-02: Two establishments share the same running app and MySQL instance; no tenant-specific build/DB server.
- SAAS-AC-03: Tenant A/B row relationships and reads/writes pass MT-01–30 against real MySQL; cross-tenant FK insert fails.
- SAAS-AC-04: Platform login/session cannot be mistaken for tenant authority; tenant admin cannot create platform admin.
- SAAS-AC-05/20: Platform onboarding creates tenant-scoped config/admin repeat-safely; both clients operate under one image.
- SAAS-AC-06/08: Tenant admin can only exercise/delegate granted permissions and cannot affect B.
- SAAS-AC-09/10: Configured 10-minute sequence-mode bank fixture and 30-minute time-window clinic fixture serve from config, without source edits; confirmed terms do not change after config updates.
- SAAS-AC-11/12: Both portal flows preserve credential scope, authorization, CSRF, no-store and mode-specific confirmation/status.
- SAAS-AC-13: Manual entitlement and state transition are audited; no automatic billing or undefined suspension effect.
- SAAS-AC-14: Dashboard/report/audit data is tenant-only.
- SAAS-AC-15/16: Marketing is accurate and accessible; no invented contact or client claims.
- SAAS-AC-17/18: Promotional content has recorded consent and safe allowlist; enquiry is validated/rate-limited and handled exactly as disclosed.
- SAAS-AC-19: All original P0/business-rule ACs, 24 replay outputs, recovery/correction and outage semantics remain passing.
- SAAS-AC-21: V13 populated backup/migration/restore preserves logical data, credential usability, outcomes, audits and migrations; recovery runbook tested.
- SAAS-AC-22: Browser acceptance for both modes at 360/768/desktop, keyboard/accessibility/CSP/credential controls and staff paths; actual candidate isolated from persistent owner DB.

## Challenge evidence update

Stage 01 Understand and Stage 02 Plan remain historically completed under the former single-establishment scope. This amendment is new planning evidence. Build is authorized only as a future separately checkpointed implementation; Test, Review, Document, Ship and Automate remain future stages/checkpoints. For every future slice record actual commands/results, tests, replay, evidence checksums, human effort unmeasured unless owner supplies it, and no claim of public CI/deployment unless observed. Retain all original stage records and secondary research PDF.

## SA-D11–SA-D20 decisions and reduced competition scope

The decision register in `evidence/03-build/SAAS_OWNER_DECISIONS.md` is canonical for SA-D01–SA-D20. SAAS-01–20 remain stable product requirements. `/tmp/queuenexus-prompt34da5/REDUCED_SCOPE_MATRIX.md` classifies each requirement without removing it: the accepted competition scope retains shared-infrastructure isolation, essential separate platform administration/onboarding/activation, tenant staff/admin, fixed delegation, essential configuration, both booking modes, basic portals, existing scoped summaries, professional single-page marketing, consent-based profiles, simple contact, P0 recovery and all security/migration/regression/browser gates. Multi-branch, billing, custom domains, advanced white-label/analytics, role builders, rich editors, campaigns, CRM, CMS, impersonation and technology expansion are deferred.

Prompt 35A security acceptance must include migration pre/post integrity, tenant A/B negative reads/writes/foreign keys, forged slug/UUID/resource IDs, staff/admin/platform boundaries, current permission revocation, credential/context isolation, tenant-scoped idempotency/token sequence, job/report isolation and actual candidate browser journey. These are not deferred to Stage 04. Original 40 P0 requirement/business-rule IDs, 27 acceptance checks, and accepted replay checksum remain unchanged. New SAAS-AC/MT checks are additive.


## Prompt 35B.2 database and HTTP verification

MT-15–18 now have additional real MySQL application evidence for parallel
tenant quota contention, tenant lock independence, isolated first tokens and
fairness bypass state, protected ordinary dispatch, and scheduled obligations
with independent deadlines. The delegated permission cases cover same-tenant
configuration, denial outside the grant, scope, revocation and replay. The
checkpoint records remaining evidence separately from these executed cases.

## Prompt 35D.2 tenant configuration acceptance

| Acceptance area | Status | Evidence boundary |
|---|---|---|
| Eligible session edit | Implemented and targeted verified | Real MySQL API edit succeeds for a future uncommitted session; edit after booking is rejected without replacing committed terms. |
| Mutable capacity and suspension | Implemented and targeted verified | Real MySQL API reduction/increase and suspension/reactivation succeed within shared staffed capacity; booking is denied while suspended; changes conflicting with used quota or existing obligations are rejected. |
| Multiple counter staffing intervals | Implemented | Administration UI supports independently selected counter and interval rows. JavaScript syntax passed; rendered browser and accessibility checks remain in Stage 4. |
| Two-tenant onboarding/configuration | Implemented and targeted verified | Platform HTTP creates each establishment, ceiling and initial admin; tenant HTTP configures while DRAFT, then entitlement/lifecycle activation proceeds. |
| Both booking modes | Targeted verified | Customer HTTP booking succeeds for TIME_WINDOW_BASED with 30-minute windows and SEQUENCE_BASED with independent service duration, on separate tenants. |
| Fixed-clock non-UTC execution | Corrected and targeted verified | Tests passed with host `TZ=Asia/Kolkata` and Testcontainers JDBC pinned to UTC; production datasource already sets MySQL session timezone to UTC. |
| Consolidated regression and release | Pending | Full suite, coverage, canonical replay, browser acceptance, packaged candidate and public-release gates remain tracked for 35G/Stage 4. |

The grouped final focused run passed 52 unit tests and 22 real-MySQL integration
tests with zero failures, errors or skips. This development clearance does not
certify full browser acceptance or release readiness.

## Prompt 35E · Customer portals and public enquiry

| Acceptance area | Status | Evidence boundary |
|---|---|---|
| Public marketing | Implemented and browser smoke verified | Generic QueueNexus product page with canonical slug-based client sign-in; no claims of customer counts, testimonials or deployments. Root synthetic demo is static and does not call tenant APIs. |
| Featured profiles | Consent and lifecycle filtered | Public query requires PUBLISHED state, consent timestamp/reference and ACTIVE tenant; only name, industry, approved description and safe HTTPS website are projected. No profiles are auto-published. |
| Customer journeys | Existing implementation retained | Tenant V2 booking, visit, cancellation, replacement and credential scope flows remain on canonical tenant routes; prior focused configuration and isolation evidence was reused. |
| Public business enquiry | Implemented; fake transport verified | `POST /api/v1/public/enquiries`, bounded to 16 KiB, fixed recipient, validated Reply-To, ingress rate limited to 5/minute per actual peer with burst 3, bounded application backstop, honeypot and CSRF. No lead persistence. |
| SMTP operation | Configuration implemented; live delivery pending | Disabled by default. Optional protected Compose overlay mounts mail account secrets. Mock transport only; no real email was sent. |
| Browser/accessibility | Pending Stage 4 | JavaScript syntax checked. MockMvc rendered the homepage and static demo; no real browser session was run. |
| Consolidated gates | Pending 35G/release | Full regression, coverage, replay, candidate build, vulnerability review and public-release blockers remain open. |

The final focused Prompt 35E run passed 6 unit tests and 6 real-MySQL HTTP tests
(zero failures, errors or skips). V1–V18 were unchanged. SMTP transport
acceptance means provider acceptance only; this checkpoint does not claim
inbox delivery. One headless Chrome render of the homepage completed against
the isolated test server; this is a smoke check, not comprehensive browser or
accessibility acceptance.

## Prompt 35F.1 · Staff-assisted credential replacement

| Acceptance area | Status | Evidence boundary |
|---|---|---|
| Visit-bound proof and supervisor authority | Implemented and targeted verified | Real-MySQL tenant HTTP requires current supervisor authority and an active, unexpired, unrevoked credential bound to the exact tenant and reservation/ticket; expired visit-bound authority is rejected. |
| Scope preservation | Implemented and targeted verified | Replacement scope must equal proof scope; VIEW cannot become MANAGE, and a separate MANAGE credential remains intact after VIEW replacement. |
| Lifecycle | Implemented and targeted verified | DRAFT recovery is concealed/denied without mutation; an existing reservation remains eligible for supervisor recovery while SUSPENDED. |
| Atomic replacement and delivery | Implemented and targeted verified | Audit-failure injection verified rollback of proof revocation, new credential, outcome and delivery; successful receipt uses existing encrypted delivery and no-store handling. |
| Replay and revocation | Implemented and targeted verified | Same authorized key returns original protected delivery; revoked proof cannot start a new operation; revoked supervisor cannot replay. |
| Cross-tenant and complete credential loss | Denied and targeted verified | Foreign-tenant proof, random/context-only proof, and all-credentials-revoked scenarios return private-resource denial without changing reservation obligations. Complete-loss digital recovery is deliberately denied under SA-D51, not counted as a successful recovery path. |
| Browser and complete security review | Pending | Supervisor operations page and recovery form rendered through MockMvc; real-browser/accessibility and 35G security gates remain pending. |

The final focused Java 21/Testcontainers run executed 25 `TenantCustomerIT`
tests with zero failures, errors or skips. The test-specific recovery throttle
was raised to ten requests per staff actor so the multi-denial fixture can
exercise each authorization case; production defaults remain three per actor
per 15 minutes, plus a separate bounded recovery IP budget. One earlier Failsafe
attempt reused stale compiled test classes; it is not counted. No full suite,
coverage, replay, candidate build or release scan was run.

## Prompt 35G · Integrated Build evidence

| Area | Result | Evidence boundary |
|---|---|---|
| Full regression and coverage | Passed | 57 unit + 140 real-MySQL tests, zero failures/errors/skips; 92.10% line/72.08% branch overall; policy+queue 96.99%/81.61%. |
| Canonical replay | Passed | All 24 outputs match accepted forward/reverse baseline; matrix SHA-256 `d30a2455682d970ddfc90afab144446c458b7a55976fa7bb02a6796d03453e85`. |
| Fresh migration and candidate smoke | Passed | Isolated fresh V1–V18 and packaged restart smoke; no persistent database use. |
| Original migrated-row preservation | Blocked | Verified protected predecessor backup and row-digest artifacts unavailable; aggregate counts and synthetic V17 fixtures are insufficient. |
| Vulnerability gates | Blocked for release | Current exact MySQL image scan has two Critical findings under SD-04; full results in `docs/design/RELEASE_SECURITY_ASSESSMENT.md`. |
| Tenant staff provisioning replay | Tracked limitation | Same-key replay after current account password changes returns controlled conflict; no secret fingerprint is stored. No decision extended SA-D41 to tenant provisioning. |
| Browser, accessibility and live email | Pending | No comprehensive browser/accessibility review or live Gmail delivery was performed. |

This Build checkpoint does not complete formal later stages or authorize
persistent activation/public release.

### Full-regression suite mapping

The 140 Failsafe integration cases in the final clean run are attributable to
these suites: `BookingIT` 90; `FoundationIT` 14; `TenantCustomerIT` 25;
`PublicEnquiryHttpIT` 6; and one each in `PlatformAuthenticationIT`,
`PlatformBootstrapIT`, `TwoTenantConfigurationWorkflowIT`,
`V18ManagedUpgradeIT`, and `V18UpgradeIT`. Together these exercise the existing
booking/queue contracts, foundation, tenant/customer authorization and
credential recovery, public enquiry, platform realm/bootstrap, two-mode
configuration workflow, and fresh/populated V18 migration paths. This is the
single final full-suite count, not an addition to earlier focused runs.

## Prompt 35G.2.1 · Updated verification boundary

The owner-approved acquired V13 snapshot upgraded to V18; original-column
row-multiset digests matched for all 35 business tables (316 rows), 33 tenant
ownership checks and 75 foreign-key orphan checks returned no failures, and
42 CHECK TABLE results passed. An isolated application restart validated V18.
Historical backup equivalence remains unknown. New tenant provisioning HMAC
replay passed targeted password-change, changed-request, missing-key, unknown
version and legacy tests. A subsequent focused same-key concurrency case passed; injected rollback and
complete cross-tenant/authority tests of the new path remain pending; do not mark Build
closure complete. Final suite: 58 unit and 140 MySQL integration tests passed.

## Prompt 35G.2.2 · Provisioning verification closure

The focused real-MySQL provisioning HTTP test passed injected audit-failure
rollback and retry, two-tenant same-key isolation, revoked permission and
ceiling, disabled actor, expiry/retention and response/audit/log disclosure
checks. The retained-outcome expiry behavior is replay until cleanup; after
cleanup an identical request conflicts on the existing account. Previous
58-unit/140-integration regression, coverage, 24 replay comparisons, original
row-preservation evidence, candidate smoke and exact-image scan remain
applicable because application build inputs are unchanged. Build verification
is ready for owner finalization. Stage 4 and public-release gates remain open.

## Prompt 36 · Build exit reconciliation

The implemented SaaS scope and SA-D01–SA-D56 remain traced through this
inventory and the owner decision register. The prior integrated and focused
results remain applicable to the unchanged candidate. Tenant outcome expiry is
a retention/cleanup eligibility boundary in the applicable tenant records;
tracking and encrypted delivery have separate access-time expiry. The explicit
platform expired-key denial is SA-D44 and does not establish a tenant rule.

**Unresolved Build evidence:** SaaS delivery baseline SaaS-07 requires
responsive/browser/staff checks. Current evidence has a homepage browser
smoke and server-side HTTP/template checks, but does not establish a
representative final-candidate tenant customer and staff browser check. The
prior 35G.2.2 readiness verdict is superseded for formal Build signoff by this
evidence gap. Comprehensive browser/accessibility acceptance remains in Stage
4; owner review may clarify the minimum Build check or explicitly revise it.
Public release and activation remain unauthorized.

## Prompt 36.1 · Minimum browser gate attempt

The browser-control host was unavailable, including for a blank tab. Chrome
151.0.7922.108 is installed, but no interactive tenant customer/staff browser
journey, console check or 360/768/desktop viewport verification was executed.
SAAS-AC-22 and the SaaS-07 minimum responsive/browser/staff Build check remain
open. Prior candidate identities and non-browser verification remain applicable.

### Prompt 36.2 browser gate update

SAAS-AC-22 minimum Build slice: Chrome 151 rendered both customer modes through confirmed receipt and authorized visit status, and staff login, walk-in, reservation check-in, Call Next, start, complete and logout. The sequence flow hid the arrival-window selector. The reception receipt defect was corrected and verified on a rebuilt inactive image. Customer and staff pages at 360/768/1280 px had visible controls and no horizontal document overflow; monitored console error count was zero. Keyboard focus was visibly styled. Synthetic setup used an isolated disposable V18 database; the additional sequence and live-session fixtures were explicitly synthetic SQL setup, not a claim of administration API configuration. Full cross-browser/accessibility permutations remain Stage 4. See `/tmp/queuenexus-prompt362/` and the Build readiness report.
