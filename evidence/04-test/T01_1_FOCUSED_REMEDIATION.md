# Stage 04 / T01.1 — Focused remediation and regression

## Scope and authority

Prompt 41.1 authorized focused remediation of the three AG04 customer findings, autofocus inspection, a trivial favicon improvement, one consolidated application rebuild and focused regression. The retained synthetic HTTPS environment was reused; no live SMTP, public deployment, persistent-environment reset, candidate pin change or owner acceptance was performed.

Owner decisions SA-D75–SA-D79 are recorded in `evidence/03-build/SAAS_OWNER_DECISIONS.md`. The external AG04 browser package was validated read-only from `$HOME/.local/share/queuenexus/protected-evidence/stage-04-test/ag04/`; its `SHA256SUMS` passed for all 38 hashed files and 29 screenshots. AG04 remains externally executed/reusable evidence under SA-D57, not Codex-executed evidence.

## Changes verified

- **DEF-01:** unknown tenant HTML now returns a branded 404 response with QueueNexus title, generic unavailable text, strict response headers and no tenant-slug disclosure. API behavior remains unchanged.
- **DEF-02:** duplicate `EXPIRED` message keys in `journey.js` were separated into reservation and ticket status keys; the tracking message now preserves late-recovery guidance.
- **DEF-03:** My Visits now loads calendar and visits independently. A visits failure renders an in-page retry action; a calendar failure preserves visits while withholding false timezone conversion and offers timezone retry.
- Booking start autofocus is restored only when no reception context is present. A data-URI SVG favicon was added as a trivial browser polish.

## Verification

- Java 21 `TenantRoutingFilterTest`: 2 tests, 0 failures/errors/skips.
- `node --check src/main/resources/static/assets/journey.js`: passed.
- `git diff --check`: passed.
- One rebuilt image: `queuenexus:prompt41-fix2`, image `sha256:55c1dd332ba58d5cd14738494394d7cb1e8485e2ebad7823e6d3193a057d230d`.
- Embedded JAR SHA-256: `5af4c712a26481b5116d22852d35f50e4cd94ef6478b85fd95a4a2bacf711413`.
- Exact offline Trivy scan of the rebuilt application image: 0 Critical, 0 High, 45 Medium, 24 Low, 0 Unknown finding rows. This is application-image evidence only and does not clear SD-04 or the pinned MySQL findings.
- Retained MySQL/app/HTTPS ingress stack started with only `mysql`, `app` and `ingress`; the orphan browser-app container was not started. Certificate-validated HTTPS `/` returned 200. Certificate-validated unknown-tenant booking returned 404, branded QueueNexus HTML, and no requested slug disclosure.

## Acceptance status

The focused remediation is verified. AG04 remains reusable for its recorded browser journeys, including responsive/error-state observations, subject to its external executor provenance. Owner AC-10/AC-11, complete rendered browser acceptance, full keyboard/accessibility review, and comprehensive customer journey acceptance remain pending. No case is marked passed merely because its definition or related test exists. MT-06/MT-07 remain the only previously verified executable MT entries; all other open statuses are preserved.

## Owner-ready synthetic setup

The retained synthetic tenant/date namespaces and protected credentials are available for later owner AC-10/AC-11 observation through the normal HTTPS workflows. This checkpoint prepared no owner acceptance and made no direct SQL writes. Fixture cleanup and any further state transitions require the authorized T01/T02 execution window.

## Release boundary

SD-04 remains blocked for public release. The application scan is clean for Critical/High rows, but infrastructure findings, final integrated gates, CI, owner acceptance and live Gmail remain open. Recommended next checkpoint: owner review of this report and then T02 only after explicit authorization; T01 browser/manual acceptance may be scheduled separately if the owner elects to close the remaining customer gaps first.
