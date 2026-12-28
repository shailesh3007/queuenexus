# SaaS owner decisions and open gates — Prompt 34D.A.4

## Approved architecture direction (2026-12-14)

The owner approved the following canonical decision IDs. These authorize architecture documentation and planning only; no migration SQL or application implementation is approved here.

| ID | Approved decision |
|---|---|
| SA-D01 | One client business is one existing establishment. No parent tenant/multi-branch MVP. |
| SA-D02 | Shared Spring Boot application infrastructure and shared MySQL. |
| SA-D03 | Same-origin `/t/{slug}` routing; slug is context selector, never authority. |
| SA-D04 | Separate Platform Super Admin authority from client admin/operational staff. |
| SA-D05 | Isolation requires trusted resolution, auth, scoped queries, service validation, DB constraints and mandatory integration tests. |
| SA-D06 | Platform admin manually activates client entitlement; automated billing deferred. |
| SA-D07 | V1–V13 remain byte/checksum immutable; propose new migrations for separate approval. |
| SA-D08 | Defer multi-branch and automated billing. |
| SA-D09 | Freeze all current technologies, dependency versions and image identities. |
| SA-D10 | Preserve existing booking/scheduling/fairness/recovery/quota/concurrency/idempotency/audit semantics. |

### Identifier reconciliation

SA-D identifiers are new canonical SaaS amendment IDs. Prompt 34D.A.3 used SAAS-01–SAAS-20 for requirements, not decisions. Historical SD-04 (zero unresolved Critical release gate) is not SA-D04. Historical SD-06–SD-10 retain their prior image/security/delivery meanings; they are not renamed SA-D06–10. Historical D/P/C/ED decisions and Stage 1/2 evidence remain unchanged. The architecture amendment explicitly records which old single-establishment assumptions are extended.

## Open owner decisions before dependent implementation

1. Confirm that December 20 means core milestone and December 23 is an acceptable proposed Build target; confirm effort beyond Dec 20 (current availability assumption yields 57.6 productive hours through Dec 23).
2. Resolve platform administrator bootstrap, MFA, session duration, recovery and platform audit retention.
3. Define client lifecycle and manual entitlement states. In particular define suspension effects on confirmed bookings, check-in, dispatch, active service, cancellation/rescheduling, customer view/recovery, staff sign-in, promotion visibility, retention and reactivation. Automatic expiry remains deferred.
4. Approve tenant slug normalization/reserved names/rename policy and unknown/disabled response.
5. Approve exact permission catalogue, platform delegation ceiling and which client settings are in MVP.
6. Approve effective-date rules for timezone, services/durations, sessions, windows, modes, capacity/cutoffs and policy, including immutable confirmed terms.
7. Decide whether support access is required; if so approve JIT scope, reason, expiry, notification/audit and no-secret-read rule.
8. Approve proof and authorized staff roles for staff-assisted credential recovery, replacement/revocation behavior, customer notice and dual-control needs. Do not implement before this decision.
9. Provide public business contact mechanism or approve enquiry fields, privacy notice, retention, platform-only access and truthful no-email-delivery behavior.
10. Decide whether featured businesses are synthetic-only for challenge or real; real promotions require explicit publication consent and approved assets.
11. Approve staged deferral if all SAAS-01–20, including promotions/enquiries and browser gates, cannot fit. Do not remove those requirements silently.
12. Approve exact V14+ migration design and populated V13 rehearsal before SQL implementation/execution.
13. Confirm existing MySQL Critical findings remain a public release blocker under SD-04; no exception is authorized.

## Separate gates

- Architecture direction: approved as above.
- Detailed lifecycle, platform security bootstrap, recovery proof, public contact/privacy and V14+ migration SQL: open owner decisions.
- Implementation authorization: not granted by this architecture documentation checkpoint.
- Public deployment: not authorized; unresolved Critical MySQL findings remain.

## Approved decisions SA-D11–SA-D20 (owner-approved 2026-12-14)

| ID | Approved direction |
|---|---|
| SA-D11 | Protected-configuration platform bootstrap; no public registration or hardcoded credentials; reuse existing hashing/session/rate-limit/audit capabilities. MFA deferred only for local competition MVP; public exposure requires separate security review. |
| SA-D12 | Stable, unique, validated lowercase slug; reserved/invalid rejected; restrict changes after activation; slug is context only. |
| SA-D13 | DRAFT/ACTIVE/SUSPENDED; suspension blocks new intake while preserving bookings, active work, records, valid credentials and existing cancellation/recovery rights. |
| SA-D14 | Fixed permission catalogue; platform-set per-tenant ceiling; tenant admin cannot exceed it, self-escalate to platform, or modify another tenant. Recheck revocation. |
| SA-D15 | Effective-date configuration at safe lifecycle boundaries; preserve confirmed terms/active work and validate capacity against commitments; audit writes. |
| SA-D16 | Defer operational impersonation; platform admin has no automatic private-record/raw-credential access. |
| SA-D17 | Recovery is tenant-scoped and supervisor-controlled; exact proof needs separate owner approval. Never disclose current raw credentials. |
| SA-D18 | Simple working contact; defer CRM/lead workflow and unnecessary mail infrastructure; no invented address. |
| SA-D19 | Featured publication requires explicit consent, platform publish/unpublish and allowlisted public fields; fictional demos labeled. |
| SA-D20 | Migration direction approved, but exact V14+ SQL, backfills, constraints, order and failure handling require separate approval; V1–V13 immutable. |

These decisions approve architecture direction, not code, schema execution, public internet exposure, a specific recovery identity-proof procedure, or unconfirmed legacy entitlement state.

## Remaining approval inputs before SaaS-01/35A

1. Approve or amend the exact reviewed V14–V17 SQL package and rehearsal criteria; verify generated FK names on an isolated exact V13 restore. Approve explicit legacy establishment UUID→slug→lifecycle→manual entitlement mapping. The draft recommends ACTIVE/ACTIVE only to preserve the existing synthetic tenant, but does not assume it.
2. Approve/revise slug regex, reserved list, case handling and immutable-after-activation rule in `CLIENT_LIFECYCLE_AND_AUTHORIZATION.md`.
3. Approve exact staff recovery procedure in `CREDENTIAL_RECOVERY_DECISION.md`, especially whether a context already bound to a visit plus supervisor in-person attestation is sufficient. All-context-and-credential-lost remains fail-closed.
4. Supply a real owner-approved public business contact address/URL or approve a minimal contact form's fields, privacy notice, retention, authorized readers and no-delivery behavior. No contact address is present in source/docs.
5. Clarify DRAFT/SUSPENDED staff login and narrowly scoped resolution of existing obligations where the matrix marks an edge ambiguous.
6. Resolve capacity: 52.8 productive hours are confirmed; full reduced scope is estimated at 72 realistic hours. Choose additional time, a later completion date, or explicit deferral of at least 19.2 engineering hours (and contingency). Do not cut tenant isolation, P0 recovery, migration rehearsal, or mandatory acceptance gates.
7. Reconfirm public exposure is not being authorized by the local-MVP MFA deferral; MFA/platform-auth public review and the unresolved MySQL Criticals remain release gates.


## SA-D21–SA-D26 — owner-approved update (2026-12-14)

| ID | Approved decision |
|---|---|
| SA-D21 | Preserve the existing establishment UUID. Proposed slug `citycare-diagnostics`, lifecycle ACTIVE and manual entitlement ACTIVE, subject to restored-V13 identity verification and exact migration approval. |
| SA-D22 | Stable lowercase ASCII slug length 3–63; letters/digits/hyphen separators only, no leading/trailing/consecutive hyphens, reserved names rejected, unique, immutable after first activation. |
| SA-D23 | DRAFT permits authorized setup; ACTIVE permits normal operations; SUSPENDED blocks new business intake while preserving authorized resolution of existing customer obligations. |
| SA-D24 | Conditional supervisor-controlled recovery only with exact visit-bound entitlement proof; fail closed when insufficient. Anonymous context alone does not authorize automatic MANAGE credential issuance. |
| SA-D25 | Business contact mechanism remains pending. No invented public contact address or unapproved enquiry form. |
| SA-D26 | Retain December 23 Build target; prioritize core SaaS and reassess secondary scope after Prompt 35B. |

The existing establishment identity was verified on the isolated V13 restore as UUID `6714aca1-fa01-4d7f-9ce9-cc5000000001`, code `demo`, synthetic name `Synthetic Diagnostic Centre`. The UUID is retained in the private migration approval package only. SA-D20 still requires explicit approval of the corrected SQL checksums, mapping input, order and failure plan before any V14–V17 execution. The prior 34DA5 proposed mapping UPDATE is superseded by the validated Flyway-placeholder proposal; no migration or mapping UPDATE was executed.

The owner-confirmed productive capacity is 52.8 hours through Dec 23; the 72-hour realistic complete-scope estimate remains 19.2 hours over capacity before contingency. SA-D26 changes prioritization, not the estimate or security/test gates.

### Remaining gates

- Exact corrected migration package and legacy mapping approval under SA-D20.
- Approval of the platform audit point for the legacy activation after a real Platform Super Admin exists.
- Exact human verification procedure for SA-D24; context-bound visit grants do not prove identity by themselves, and all-context/all-credential-lost recovery remains fail-closed.
- SA-D25 contact details remain owner-supplied/pending.
- Secure multi-tenancy remains unimplemented; Prompt 34DA1 browser checks and MA-B02 remain pending; MySQL Criticals remain public-release blockers under SD-04.


## SA-D27–SA-D34 · Approved isolated migration and fixture continuation

The owner explicitly approved SA-D27–SA-D33 in Prompt 35A.2 Phase B. The
approval covers the locally verified V14–V17 package, exact legacy mapping,
isolated populated and fresh execution, and reconciliation after successful
verification. The authorization records those IDs as a group.

The owner separately approved **SA-D34** in Prompt 35A.3. It authorizes
fixture-only corrections, restoration of the verified migrated backup,
a synthetic platform administrator inside the disposable database,
completion of tenant-composite, delegated-permission, M-13 and M-15 tests,
and documentation adoption after the integrity gate passes.

The gate passed in Prompt 35A.3. The package manifest SHA-256 is
`9026697633dd167f762b86e6ee18ebfc9bf1ab502d64ea5069ddbad5cd905cf5`.
The isolated-only approval does not authorize persistent migration, public
release, or deployment of a tenant-aware application.


## SA-D35 · Conditional continuation of the existing 35B candidate

The owner explicitly approved conditional reconciliation and continuation.
The protected 35B snapshot, exact path checksums, comparison with Git HEAD
and the 35A.3 hash differences were preserved. Approval covers continuing
the existing implementation and ordinary corrections within Prompt 35B.
It does not certify unrecovered historical file bytes or supersede approved
business, security, migration or deployment contracts.

## SA-D36–SA-D39 · Approved in Prompt 35C

- **SA-D36:** Isolate platform authentication with its own `QN_PLATFORM`
  cookie, security context, CSRF state, lifetime, rotation and logout.
- **SA-D37:** Permit authorized client administrator setup in DRAFT while
  denying customer intake and operational staff activities.
- **SA-D38:** Grant the initial client administrator only the explicitly
  selected subset of the platform-approved fixed permission ceiling.
- **SA-D39:** Apply delegated-permission revocation on the next protected
  read, write or authorized replay without unnecessarily terminating an
  otherwise valid operational staff session.

These decisions do not authorize a schema migration or false grant attribution.
The 35C source review found that V16 requires every tenant permission grant's
grantor to be a tenant staff account. The owner requested a resolution if
platform-origin initial grants cannot be represented truthfully; that design
decision remains open. The consolidated 35G checks, including row-level
preservation of original migrated records, remain pending.

## SA-D40–SA-D46 · Approved in Prompt 35C.2

- **SA-D40:** Record truthful platform-origin and tenant-staff-origin grant provenance.
- **SA-D41:** Use versioned keyed HMAC-SHA-256 for password-bearing durable idempotency, independent of later password changes.
- **SA-D42:** Add minimal persistent tenant branding configuration.
- **SA-D43:** Defer custom logo uploads; support business name and validated primary/accent colors.
- **SA-D44:** Retain platform outcomes for 30 days with bounded cleanup and explicit expired-key handling.
- **SA-D45:** Lock platform actor first and recheck current authorization before replay.
- **SA-D46:** Implement the corrected additive V18 migration and verify it in isolation.

These decisions supersede the prior pending grant-provenance and password-replay
design decisions. Persistent deployment remains separately unauthorized.

## SA-D25 amendment and SA-D47–SA-D48 · Approved in Prompt 35E amendment

- **SA-D25 amendment:** The official public QueueNexus contact email is
  `queuenexus30@gmail.com`; this supersedes the earlier pending-contact status.
- **SA-D47:** Provide an unauthenticated public business enquiry form for
  business identity, queue requirements and explicit contact consent.
- **SA-D48:** Deliver enquiries through authenticated, encrypted server-side
  SMTP to the fixed official inbox. Do not persist leads or introduce a CRM.
  A Boot-managed Spring Mail dependency is permitted when needed.

The form implementation uses no database lead table, file or browser storage.
SMTP is disabled by default. Real credentials must be supplied through
protected external configuration. Automated tests use a mocked transport only;
live Gmail delivery has not been authorized or verified. Public internet
deployment remains separately blocked by the existing release gates.

## SA-D49–SA-D51 · Approved recovery authorization (Prompt 35F.1)

- **SA-D49:** Require an active, unexpired, unrevoked private credential bound
  to the exact visit and tenant, plus current supervisor authority. Replacement
  preserves the presented credential's scope; VIEW can never become MANAGE.
  Possession proves an existing authorization capability, not real-world identity.
- **SA-D50:** The supervisor authenticates as themself, identifies the visit,
  confirms the customer's request, verifies the presented credential server-side,
  reviews scope/revocation consequences, selects an approved reason and confirms.
  Audit stores safe proof type/scope and actor/target/reason/outcome metadata only.
- **SA-D51:** With no valid private credential, digital recovery is denied even
  if browser context or public booking details remain. Existing obligations are
  preserved; ordinary on-site assistance remains under existing operational
  rules and grants no customer management authority. No OTP or identity-document
  flow is introduced.

These decisions replace the earlier pending SA-D24 procedure. They do not
authorize recovery after complete credential loss. That scenario is explicitly
fail-closed and is not an accepted recovery success case.

## SA-D52–SA-D56 · Approved in Prompt 35G.2

- **SA-D52:** Authorize read-only acquisition of the stopped persistent acceptance MySQL volume into a protected isolated copy; never start or write to the source.
- **SA-D53:** Accept the verified acquired V13 snapshot as the replacement migration-preservation baseline, without asserting identity to the missing historical backup.
- **SA-D54:** Extend versioned keyed password-bearing durable replay to new tenant staff provisioning outcomes, bound to tenant, actor and full request.
- **SA-D55:** Permit a strictly versioned HMAC encoding in compatible existing outcome fields only after security and compatibility verification; no V19.
- **SA-D56:** Preserve controlled legacy replay behavior for historical outcomes; never reconstruct historic password fingerprints.

## SA-D57 · Approved in Prompt 38 (2026-12-17)

**SA-D57 — Change-impact-based verification and evidence reuse.** Previously passing verification evidence may be reused when its relevant implementation, dependencies, configuration, schema, fixtures, runtime environment and acceptance contract remain unchanged.

Required behavior:

- Assess direct and indirect change impact.
- Reuse applicable passing evidence instead of repeating unchanged verification.
- Execute focused regression for localized changes.
- Verify affected dependent functionality when shared components change.
- Reexecute verification where evidence is missing, invalidated or uncertain.
- Preserve mandatory integrated, CI and release gates.
- Distinguish reused, newly executed, invalidated and outstanding evidence.
- Do not reduce or waive approved acceptance criteria.
- Resolve failed verification or formally disposition it under existing approved rules.
- Avoid unnecessary application regression for documentation-only changes.
- Preserve evidence traceability to the relevant source and runtime baseline.

This decision applies to all remaining competition stages: Test, Review, Document, Ship and Automate. Do not retroactively describe earlier reused results as newly executed.

Prompt 38 also approves retaining December 20, 2026 as the Stage 4 target and replanning against 25.6 productive hours; recovering original MT-01–MT-30 definitions first, with any necessary source-grounded proposal requiring **separate** approval; and investigating both MySQL Criticals during Stage 4 while preserving SD-04 and separate remediation authorization. These are owner directions, not approval of a proposed MT matrix, infrastructure change or release exception.

## SA-D58–SA-D60 · Approved in Prompt 39 (2026-12-17)

- **SA-D58 — Multi-tenant test specification:** Approve the proposed MT-01–MT-30 definitions in `evidence/04-test/MT_DEFINITION_RECOVERY.md` as the canonical Stage 4 specification, subject to five approved clarifications: MT-02 separates lifecycle, manual entitlement and current staff authority; MT-14 retains all mandatory composite relationships and distinguishes orphan checks from constraint-enforcement negatives; MT-23 follows SA-D59; MT-27 verifies tenant-aware/realm throttling and only approved global protections; MT-30 is a parent with independent retention, restart and migration subcases. Approval defines tests, not passing results. Historical topic anchors and original requirement IDs remain unchanged; newly approved wording is not represented as historically recovered.
- **SA-D59 — MT-23 conflict resolution:** Preserve MT-23 as parent. MT-23A covers tenant portal, branding and catalog isolation at T01/T03; MT-23B covers tenant fairness, dispatch and recovery isolation at T04. Both must pass for MT-23 to pass. Retain both historical anchors and independent MT-24. Shared valid assertions may be reused under SA-D57. Do not renumber parents. Specification has 30 parent cases and 33 executable entries before individual assertions.
- **SA-D60 — Stage 4 execution baseline:** Approve the revised checkpoint sequence T00 → T06a → T01 → T02 → T03 → T04 → T05 → T06b → T07, the 25-hour likely forecast as an estimate, early T06a, safe reuse of isolated synthetic fixtures in later authorized work, and the December 20 target. Mandatory acceptance remains unchanged. Persistent activation, live SMTP, infrastructure replacement and public deployment require separate authority. Prompt 39 authorizes T00 closure and bounded read-only T06a only; it does not authorize T01 or later execution.

Prompt 39 also corrects MT-26 to the approved SAAS-20 requirement (there is no separately defined SAAS-AC-20), retains Prompt 37 estimates as historical and Prompt 38/39 revision as active, and requires Stage 4 Test acceptance and public-release readiness to be reported separately without moving or waiving a gate.

## SA-D61–SA-D64 · Approved in Prompt 40 (2026-12-17)

- **SA-D61 — Accelerated security resolution:** Bring forward applicable Stage 5 security investigation, remediation and disposition activities into Stage 4. Preserve formal stage boundaries and SA-D57 evidence reuse. Stage 4 security evidence may contribute to Stage 5 where validity and applicability are demonstrated; Stage 5 is not thereby complete.
- **SA-D62 — Strict minimum-change security remediation:** Prefer compatible official patched infrastructure and technically substantiated individual non-applicability dispositions. Preserve SD-04. Unresolved Critical findings, scanner suppression, blanket exceptions and compensating controls are not automatic vulnerability resolution. Minimize changes without weakening security requirements.
- **SA-D63 — Bounded official candidate evaluation:** Authorize resolving immutable digests and pulling/scanning selected official MySQL, Temurin and Nginx candidates, within two productive hours or at most three if justified. Candidate pulls and scanner database refreshes are authorized local Docker/cache mutations. This does not authorize repository pin changes, replacement application builds, container startup, persistent activation, infrastructure deployment or security exceptions.
- **SA-D64 — Security-first verification baseline:** Select the minimum safe remediation scope after reviewing exact candidate results. Integrate affected compatibility and regression checks into existing Stage 4 checkpoints under SA-D57. Preserve individual finding traceability, mandatory gates, approved acceptance and separate owner authorization for remediation.

No specific replacement image or pin change is approved. The December 20 Stage 4 target and existing acceptance scope remain unchanged.

## SA-D68–SA-D71 · Approved in revised Prompt 40.1 (2026-12-17)

- **SA-D68 — Fresh release baseline reconstruction:** Prefer fresh application images, containers, networks and database volumes over historical Docker recovery. Do not recover obsolete application/infrastructure images or reproduce historical JAR checksums solely for comparison; acquire historical artifacts only when a remaining mandatory verification needs them. Preserve source, approved decisions and historical evidence, and establish a newly verified release baseline.
- **SA-D69 — Controlled official infrastructure refresh:** Evaluate compatible official MySQL 8.4 LTS, Temurin Java 21 and Nginx images; prefer the smallest compatible security refresh and select exact immutable digests from security and compatibility evidence. Pin changes need separate explicit owner approval. Preserve SD-04, freeze the final verified infrastructure, and avoid uncontrolled dependency, major-version or architecture changes.
- **SA-D70 — Complete testing and iterative defect remediation:** In the subsequent authorized implementation checkpoint, run the complete current automated suite against the reconstructed environment, including unit, real-MySQL integration, coverage, deterministic replay and applicable acceptance. Focused application/test/configuration fixes for verified defects are permitted within approved contracts in that later checkpoint, followed by focused regression and final integrated verification. Do not weaken tests, coverage, security or acceptance. Resume SA-D57 focused reuse after the new baseline is verified.
- **SA-D71 — Final schema verification and historical evidence preservation:** V18 is the current complete schema. Run unchanged Flyway V1–V18 on a fresh database and comprehensively verify the final product with new synthetic fixtures. Preserve the surviving V13 archive and historical migration evidence, but **remove mandatory re-execution of historical V13 archive restoration and V13→V18 synthetic-data preservation** from competition release scope. Do not recover old synthetic data or claim historical verification was rerun. Final-schema backup, restore and restart remain mandatory; new migration verification is required if later schema changes introduce upgrade risk.

These decisions supersede conflicting historical recovery requirements in SA-D53, SA-D63–SA-D67 and Stage 4 records **only to the extent expressly stated above**. The current canonical register contains SA-D63 but does not contain separate SA-D65–SA-D67 entries; no wording or approval provenance for those numbers is invented here. All unrelated requirements, the December 20 target, separate persistent activation and public deployment authority remain unchanged. Revised Prompt 40.1 supersedes the earlier Prompt 40.1 recovery instruction; that earlier instruction was not executed in this workspace.

## SA-D72–SA-D74 · Approved in Prompt 40.2 (2026-12-17)

- **SA-D72 — Separate isolated testing from release security clearance:** Permit fresh application construction and complete testing on explicitly authorized provisional official infrastructure in a restricted local environment using synthetic data and disposable credentials. No public exposure or control weakening. SD-04 remains mandatory for final Stage 4 acceptance and public release; provisional test success is not security clearance.
- **SA-D73 — Targeted infrastructure remediation:** Authorize bounded investigation of Oracle MySQL's 88 High rows and secure file-secret compatibility, Temurin Medium/Low rows, Nginx BusyBox/zlib rows and compatible official patched alternatives where needed. Do not authorize derived infrastructure images, unsafe plaintext secret storage, suppression, unsupported dispositions, security exceptions or uncontrolled dependency changes.
- **SA-D74 — Integrated testing and remediation workflow:** Allow complete product testing before every final release finding is dispositioned. Permit focused application, test and configuration fixes for verified defects within approved contracts, with SA-D57 impact analysis and regression. Require final integrated verification on the exact owner-approved release infrastructure. Tests and acceptance criteria may not be weakened.

These decisions amend earlier sequencing only to the extent expressly stated. They do not approve permanent release pins, unresolved Critical fallback, persistent activation or public deployment; all final security and acceptance gates remain binding.

## SA-D75–SA-D79 · Approved in Prompt 41.1 (2026-12-18)

- **SA-D75 — T01 focused optimization:** Adopt OPT-01–OPT-14 from Prompt 41.1, preserving actual evidence attribution, efficient checkpoint execution and all mandatory acceptance, CI and release gates.
- **SA-D76 — Approved defect remediation:** Remediate verified AG04-DEF-01–03 and applicable accessibility defects within the approved contracts. Preserve tenant isolation, lifecycle semantics, privacy, security headers and fail-closed behavior. Do not invent business rules or weaken acceptance.
- **SA-D77 — External browser evidence reuse:** Validate and reuse applicable protected AG-04 browser evidence under SA-D57, distinguishing Antigravity execution, Codex execution, simulated or hybrid observations, reused evidence and owner-observed acceptance. Do not attribute external execution to Codex.
- **SA-D78 — One consolidated application rebuild:** Permit one planned corrected application rebuild, exact-image scan and reuse of the retained provisional Oracle MySQL/Nginx environment. This does not approve permanent infrastructure pins, security exceptions, persistent activation or public deployment.
- **SA-D79 — Owner acceptance fixture preparation:** Prepare eligible synthetic sessions through approved platform/tenant administration workflows for owner AC-10/AC-11 and subsequent lifecycle verification. Do not use direct SQL writes, host-clock changes, live SMTP or weakened business rules; owner-only acceptance remains pending owner execution.

December 20 remains the Stage 4 target. SA-D75–SA-D79 do not authorize T02, waive open T01 requirements, or clear SD-04.

## SA-D80 · Approved in Prompt 42 (2026-12-18)

**SA-D80 — Integrated T01/T02 execution.** Execute overlapping customer lifecycle and staff operations acceptance together using shared synthetic workflows, while maintaining separate T01 and T02 acceptance records. Reuse applicable evidence under SA-D57. This does not constitute owner acceptance or waive remaining security, release or stage gates.

## SA-D81 · Approved in Prompt 43 (2026-12-18)

**SA-D81 — Consolidated T01–T03 execution.** Execute remaining customer, staff and SaaS acceptance using shared synthetic workflows while recording T01, T02, T03 and MT outcomes separately. Reuse applicable passing evidence under SA-D57. Owner manual acceptance, security and release gates remain unchanged.

## SA-D82–SA-D104 · Approved in final Prompt 44 (2026-12-18)

- **SA-D82 — Unified acceptance:** Consolidate T01–T05 using one campaign, retaining separate requirement/MT outcomes, SA-D57 applicability review and every mandatory integrated, CI, security and owner gate.
- **SA-D83 — Customer capture:** Tenant-specific REQUIRED/OPTIONAL/HIDDEN policy for full name, mobile, date of birth, gender, email, address and visit comments; no customer login or verified identity claim.
- **SA-D84 — Tenant persistence:** V19 `tenant_customer`, nullable tenant-composite reservation/ticket associations, visit-specific comments, approved field bounds, privacy notice and erasure metadata; no empty fabricated customer records.
- **SA-D85 — No matching:** Contacts are unverified; shared/third-party numbers allowed; no unique-contact rule, merge or cross-tenant lookup; retain association through authorized visit lifecycle.
- **SA-D86 — Anonymous admission:** Preserve phone-free walk-in and approved anonymous assisted booking, without bypassing ordinary configured online capture.
- **SA-D87 — Deferred customer features:** No CRM, deduplication, accounts, campaigns, analytics, OTP or automatic identity matching.
- **SA-D88 — Impact regression:** Apply SA-D57 to schema, policy, authorization, replay, retention and affected UI; keep mandatory gates.
- **SA-D89 — Configuration authority:** Reuse `BUSINESS_PROFILE_MANAGE`, tenant staff administration, current authority and establishment coordination; preserve the 15-permission ceiling.
- **SA-D90 — Defaults:** All fields HIDDEN by default. Only an explicitly configured synthetic demo may use REQUIRED name/mobile/DOB/gender and OPTIONAL email/address/comments; do not alter retained VisionCare.
- **SA-D91 — Policy version:** Dedicated version; expected-version update/intake, safe `409 CUSTOMER_POLICY_CHANGED`, authoritative refresh and hidden-field clearing; unrelated config changes do not invalidate it.
- **SA-D92 — Protected replay:** Versioned domain-separated HMAC-SHA-256 for personal-data operations with protected file-backed keys, constant-time comparison, exact pre-V19 compatibility, current authorization before replay, safe committed replay and fail-closed unavailable keys.
- **SA-D93 — Privacy:** Enforce policy and notice; reject hidden/missing required values, keep personal data out of public/status/audit/log/outcome/replay/platform projections, and use synthetic data only.
- **SA-D94 — Retention:** Configurable provisional 90-day post-terminal erasure, preserving active/recovery/delivery/replay dependencies and audit integrity; backup copies are separate.
- **SA-D95 — Combined password implementation:** V20 follows V19 without editing V1–V19.
- **SA-D96 — Temporary credentials:** Newly provisioned tenant owners/staff must change operator-supplied temporary passwords; no plaintext persistence or API response.
- **SA-D97 — Self change:** Platform and every existing tenant staff role may change its own password after current-password verification.
- **SA-D98 — Conservative reset:** Tenant admin with current `STAFF_ACCOUNTS_MANAGE` may reset enabled same-tenant non-admin staff only; self, peer admin, foreign, disabled and unauthorized targets denied.
- **SA-D99 — Owner recovery deferred:** No platform-assisted tenant-owner reset, impersonation or unverified support-reference recovery.
- **SA-D100 — Revocation:** Successful change/reset atomically advances `auth_version`; self-change invalidates current session and requires fresh login; do not overclaim in-flight transaction cancellation.
- **SA-D101 — Compatibility:** Existing accounts keep credentials and are not forced to change; synthetic bootstrap remains valid; new ordinary provisioning uses temporary-password lifecycle.
- **SA-D102 — Account features deferred:** No email/OTP forgot-password, peer platform reset, periodic expiry or additional account features.
- **SA-D103 — Feature freeze:** Customer capture, essential passwords and completion of existing SA-D19 are the final features before competition submission.
- **SA-D104 — Credit-efficient execution:** One compact checklist, targeted reads, batched edits/tests, SA-D57 reuse and durable interruption checkpoints without weakening verification.

Prompt 44 explicitly authorizes completing existing **SA-D19 platform publish/unpublish**. It does not approve permanent infrastructure pins, security exceptions, live SMTP, persistent owner-environment upgrade, public deployment or Git delivery. The retained `qn41t01` owner environment must not be used for V19/V20 migration experiments.

## Prompt 46.2 · Owner-approved private enquiry delivery and abuse limits

On December 21, 2026, the owner authorized protected Gmail App Password configuration for the dedicated QueueNexus inbox and exactly one controlled synthetic live enquiry in the private `qn441` owner environment. After inspection of the prior ineffective application limit and ingress guard, the owner separately approved the proposed limits of **3 accepted enquiries/source IP/hour, 20 accepted enquiries/application/hour and 100 accepted enquiries/application/day**, plus bounded attempts and restart-safe counters. The implementation uses rolling 60-minute/24-hour windows and stricter attempt caps as documented in [Prompt 46.2 evidence](../../evidence/04-test/PROMPT46_2_SMTP_ACCEPTANCE.md). No new SA-D identifier was assigned. This later authorization does not approve extra live messages, public deployment, security exceptions, infrastructure pin changes or Stage 4 acceptance; SD-04 remains open.

## SA-D105 · Customer credential exchange throttle (approved in Prompt 46.3)

The owner approves a separate customer-context credential exchange bucket of **10 attempts per 60 seconds**, counting successful and unsuccessful exchanges. Preserve the aggregate and tenant-scoped exchange IP limits, the **3 attempts per 15 minutes** customer credential replacement bucket, and all supervisor recovery protections. Return an accurate Retry-After on a known throttle window with actionable frontend guidance. Rejected attempts must not extend the window. Preserve tenant isolation, bounded limiter memory, revoked/invalid credential denial and fail-closed behavior. Verify deterministic exhaustion/reset boundaries and independent buckets. This corrects legitimate repeated exchanges sharing the recovery allowance; it does not authorize weakening other security controls.

## SA-D106 · Final targeted presentation decisions (approved December 23, 2026)

The owner approved the six Prompt 47.1 dispositions: **D1** defer MAN-023 queue-demand monitoring until after competition submission, with no new dashboard, API, table or job; **D2** correct MAN-046 customer-facing expired-entitlement wording without changing eligibility; **D3** correct MAN-050 missed-turn journey presentation without changing queue or recovery semantics; **D4** provide field-specific MAN-051 business-creation feedback and safe timezone whitespace normalization before canonical idempotency fingerprinting, preserving server validation and all creation invariants; **D5** investigate MAN-045/047–049 precisely and remediate only confirmed material usability, correctness or accessibility defects, deferring cosmetic polish; **D6** leave the owner `qn441` environment unchanged, use isolated verification, and require separate authorization for any candidate switch. This is approval to remediate within the stated bounds, not approval of a test outcome or release gate.

## SA-D107–SA-D113 · Prompt 50.1 security remediation (approved December 23, 2026)

- **SA-D107 — Tomcat Critical correction:** Authorize the minimum supported dependency correction for `CVE-2026-118028`, preserving Spring Boot compatibility and unrelated dependency versions. This is a narrow exception to the dependency freeze, not general modernization.
- **SA-D108 — Oracle MySQL assessment:** Retain official Oracle MySQL as the provisional private candidate and assess its unresolved High findings individually. No risk acceptance is approved.
- **SA-D109 — Nginx assessment:** Assess all nine High finding rows and their BusyBox contexts individually. No risk acceptance is approved.
- **SA-D110 — Docker Library MySQL disposition:** Do not adopt either assessed Docker Library MySQL candidate while its two Critical findings remain unresolved. Retain historical evidence and avoid redundant investigation without material change.
- **SA-D111 — Efficient security verification:** Authorize the necessary dependency correction, affected compile/regression checks, one new application candidate build, exact identity verification and one unsuppressed exact-image scan. Avoid unrelated or duplicate runs.
- **SA-D112 — Independent delivery preparation:** Documentation, CI enforcement and repository preparation may continue with a precise Prompt 51 handoff, without waiving SD-04.
- **SA-D113 — Owner environment protection:** Keep `qn441` unchanged, manual acceptance paused and public deployment prohibited until all mandatory release gates pass. Preserve MAN-052 file and secret safeguards.

These seven approvals define work and boundaries; they do not approve vulnerability dispositions, an infrastructure pin, an owner-candidate switch, acceptance outcomes or public release. SD-04 and SD-06–SD-10 remain effective.

## SA-D114–SA-D121 · Prompt 51 repository readiness (approved December 24, 2026)

- **SA-D114 — Permanent Temurin runtime pin:** Replace the outdated repository Dockerfile JRE digest with the exact previously verified Temurin Java 21 artifact. This is a narrow security/reproducibility correction; preserve the build stage and unrelated images/dependencies.
- **SA-D115 — Oracle MySQL initialization:** Formalize the previously verified secure file-backed dedicated application-user initialization contract and verify it in an isolated synthetic environment. Do not modify the official image, expose credentials or weaken database authorization.
- **SA-D116 — Infrastructure disposition:** Retain Oracle MySQL and Nginx as provisional private candidates. No individual or blanket vulnerability acceptance is approved; SD-04 remains blocked.
- **SA-D117 — Final CI enforcement:** Implement the approved numeric core coverage gate and exact-artifact security enforcement while preserving complete unit and real-MySQL verification, evidence and correct test selection.
- **SA-D118 — Documentation closure:** Complete the controller-derived API response/error reference, Mermaid validation and consistency/portability checks without new runtime dependencies or invented contracts.
- **SA-D119 — Repository preparation:** Review public safety and generated artifacts, assess repository-based reproducibility, prepare an identity manifest and owner-managed Git/draft-PR handoff. No Git publication is authorized.
- **SA-D120 — Private delivery contingency:** Prepare a reproducible synthetic private demonstration and evidence package while public release is blocked; do not claim competition acceptance without authoritative verification.
- **SA-D121 — Owner environment protection:** Leave `qn441`, its database, volumes, credentials, TLS and SMTP configuration unchanged. Manual acceptance remains paused. Preserve MAN-052 environment-file safeguards; no public deployment.

These decisions approve work, not test outcomes, a vulnerability exception, infrastructure pin adoption beyond SA-D114, owner-candidate switching, Git publication or public release. SD-04 and SD-06–SD-10 remain binding.


## SA-D122 · Staff password API error-contract correction (approved December 24, 2026)

The owner approved adding `AccountPasswordApi.class` to the existing
`BookingErrors` controller advice allowlist and extending the existing
`TwoTenantConfigurationWorkflowIT` with focused HTTP regression assertions.

Preserve password business rules, current authorization, tenant isolation,
CSRF, session revocation and existing password storage. No dependency,
database migration or permission changes are authorized.

Use targeted RED-GREEN verification and retain mandatory full committed
CI verification. Preserve historical test evidence and exclude raw
synthetic credentials, cookies and CSRF tokens from public evidence.

The focused remediation passed on December 24, 2026.
See [SA-D122 remediation evidence](../05-review/SA-D122_PASSWORD_API_ERROR_CONTRACT.md).

This decision does not authorize an owner environment switch,
vulnerability acceptance, infrastructure changes or public deployment.
SD-04 and SD-06–SD-10 remain binding.


## SA-D123 · Evaluate refreshed official Nginx artifacts.

Owner-authorized scope. Permanent release and public deployment remain subject to final verification.


## SA-D124 · Evaluate refreshed official MySQL 8.4 artifacts.

Owner-authorized scope. Permanent release and public deployment remain subject to final verification.


## SA-D125 · Permit isolated candidate pulls, scans and focused verification.

Owner-authorized scope. Permanent release and public deployment remain subject to final verification.


## SA-D126 · Preserve security gates, owner environments and protected data.

Owner-authorized scope. Permanent release and public deployment remain subject to final verification.


## SA-D127 · Prepare cloud deployment using a security-cleared release.

Owner-authorized scope. Permanent release and public deployment remain subject to final verification.


## SA-D128 · Permit narrowly scoped derived Nginx security candidates.

Owner-authorized scope. Permanent release and public deployment remain subject to final verification.


## SA-D129 · Permit narrowly scoped derived Oracle MySQL security candidates.

Owner-authorized scope. Permanent release and public deployment remain subject to final verification.


## SA-D130 · Investigate embedded Python dependencies before modification.

Owner-authorized scope. Permanent release and public deployment remain subject to final verification.


## SA-D131 · Preserve application architecture and infrastructure server versions.

Owner-authorized scope. Permanent release and public deployment remain subject to final verification.


## SA-D132 · Require exact-artifact scanning and compatibility verification.

Owner-authorized scope. Permanent release and public deployment remain subject to final verification.


## SA-D133 · Remove unused mysql-shell RPM from the isolated derived candidate.

Owner-authorized scope. Permanent release and public deployment remain subject to final verification.


## SA-D134 · Attempt targeted remaining Medium/Low infrastructure remediation.

Owner-authorized scope. Permanent release and public deployment remain subject to final verification.


## SA-D135 · Integrate hardened infrastructure, evidence and final CI while preserving existing security gates.

Owner-authorized scope. Permanent release and public deployment remain subject to final verification.

See [Prompt 52 remediation evidence](../07-ship/PROMPT52_INFRASTRUCTURE_REMEDIATION.md).

## Prompt 52.9 · Owner approvals, December 26, 2026

- **SA-D136** Retain verified CI #32 as the selected release baseline.
- **SA-D137** Authorize a fresh exact-artifact assessment and focused residual review under unchanged SD-04. Individual acceptance remains with the owner.
- **SA-D138** Preserve attributed historical manual results and identify unexecuted checks.
- **SA-D139** Authorize an isolated clean installation and exact RC restore with synthetic data.
- **SA-D140** Review third-party redistribution, source and notice obligations before any public binary proposal.
- **SA-D141** Begin competition evidence preparation independently of cloud billing.

Promotion, distribution and public activation remain separate decisions. See [closure evidence](../07-ship/PROMPT52_8_EXECUTION.md).


## SA-D142–SA-D151 — AWS competition deployment

Owner approved on December 28, 2026 (IST).

- SA-D142: AWS Mumbai, Free plan only; no paid-plan upgrade.
- SA-D143: Two t3.small instances, conditional on independent
  host resource, secure transport and recovery verification.
- SA-D144: USD 100 gross hosting ceiling and USD 100 learning
  reserve. Retain USD 90 monthly budget. Require live pricing
  confirmation and separate spending authorization.
- SA-D145: Ten simultaneous synthetic demonstration users.
  No production capacity warranty.
- SA-D146: Preserve exact CI32 and RC1 artifact identities.
  Document deployment overlays separately.
- SA-D147: Authorize bounded deployment-only configuration
  changes and publication of the locally verified split setup.
- SA-D148: Preserve fresh SD-04 assessment and individual
  residual-risk dispositions. No vulnerability accepted.
- SA-D149: Private AWS rehearsal and public exposure require
  separate authorization.
- SA-D150: Encrypted daily backups with seven-day retention.
  RPO target 24 hours and RTO target four hours, subject to
  verification.
- SA-D151: Hosting ends February 28, 2027 IST unless explicitly
  extended. Remove cost-bearing resources and verify billing.

References:
- [AWS deployment plan](../../docs/design/AWS_DEPLOYMENT_PLAN.md)
- [Prompt 54 assessment](../07-ship/PROMPT54_AWS_DEPLOYMENT_READINESS.md)
- [Prompt 54.1 verification](../07-ship/PROMPT54_1_SPLIT.md)

Publication of the verified deployment configuration is approved.
AWS provisioning, expenditure and public exposure are not yet
authorized. All previous owner environment safeguards remain.

## SA-D152–SA-D155 — storage and operational log retention

**Approved by the owner following Prompt 54.2.1**, with the revised
15/20 GiB allocation. These decisions supplement SA-D142–151.
See the [private checklist](../../docs/design/AWS_PRIVATE_CHECKLIST.md).

- SA-D152: Two t3.small instances with encrypted gp3 roots.
  Allocate 15 GiB to the application host and 20 GiB to the database
  host. Verify available space on each host independently.
- SA-D153: Rotate operational logs daily at midnight UTC. Retain
  three days with bounded storage. Preserve business audit records,
  security evidence, existing data retention and recovery policies,
  48-hour MySQL binary-log expiry and seven encrypted daily off-host
  backups. Do not infer days from the count of rotated files.
- SA-D154: Monitor disk utilization during deployment and operation.
  Expand only when measured headroom or projected recovery needs
  justify growth, subject to cost review and spending authorization.
- SA-D155: Preserve the USD 100 gross hosting ceiling and USD 100
  learning reserve, contingency and account budget. Retain exact
  CI32 identities, SD-04 and all owner environment safeguards.
  Spending, individual residual-risk decisions and public exposure
  each require separate authorization. No Git publication implied.
