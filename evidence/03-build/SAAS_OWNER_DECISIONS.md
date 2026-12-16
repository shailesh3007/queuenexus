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
