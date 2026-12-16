# Customer Experience V2

## Scope and design decisions

This owner-authorized checkpoint improves customer presentation and navigation while keeping the approved Spring/Thymeleaf/Bootstrap/vanilla JavaScript stack, the anonymous customer context, current credential authority, and all booking/scheduling rules. Traceability uses the prompt's CX-01–CX-12 work labels; these are not new repository requirement identifiers. Product acceptance continues to map to FR-003/005/009/013, NFR-003/004/007, BR-002/008/012/013, AC-14/15/20/25 and tests T-03/T-19/T-20/T-22 as relevant.

The landing page and booking flow reuse `GET /api/v1/catalog/services`, `/catalog/calendar`, `/catalog/services/{service}/sessions`, `/catalog/sessions/{id}/availability`, `POST /customer/context`, and `POST /bookings`. Booking confirmation remains server authoritative and carries only the actual booking receipt and short-lived delivery response. A failed subsequent intent is rendered separately from a prior successful receipt; the prior receipt is retained until the customer deliberately clears it.

My Visits is scoped to the existing HttpOnly anonymous context cookie and the resource grants that were explicitly bound to that context through the existing credential exchange. The server accepts no customer/context ID from the browser. A context cookie without a bound visit credential returns an empty list and never creates VIEW or MANAGE grants. Visit rows contain safe business status only. Management actions still call the resource-scoped `BookingService` authorization. Active booking allowance is context metadata from the same confirmed, unclaimed, non-expired reservation count used by `BookingService`; it does not alter the limit (default three).

Credential replacement reuses `POST /customer/credentials/{id}/replace`: the current context must already have MANAGE authority on the reservation; the request carries the expected current credential ID, scope, structured replacement reason, and random idempotency key. Existing transactional revocation, issuance, encrypted delivery and retry semantics remain authoritative. The page never exposes credential hashes, keys, or delivery ciphertext. A status-only grant cannot replace credentials. The approved staff-assisted recovery API is specified but is absent from application source; this remains a P0 requirement gap and no new staff verification flow is introduced here.

Private pages and APIs remain `no-store, private`, CSRF applies to mutations, secrets are never placed in URLs or browser storage, and CSP remains self-hosted for scripts/styles. Bootstrap is served from the local WebJar. Inspection found embedded SVG `data:image` references in the locally served Bootstrap 5.3.8 CSS, and the former `img-src 'self'` policy blocked those resources. The policy now permits `data:` only for images (`img-src 'self' data:`); script, style, connect, form, base and frame restrictions are unchanged. The CUA browser host was unavailable, so Chrome console attribution and visual checks could not be repeated in this checkpoint.

## Existing journey inventory

| Surface | Existing capability | V2 treatment |
| --- | --- | --- |
| `/` | Minimal title and links | Product landing, service cards from catalog, synthetic-demo notice, clear customer actions |
| `/book` | Flat selectors and one-step confirmation | Four visible stages, real session/window data, review state, preserve immutable intent on uncertain response |
| `/booking/{id}` and `/ticket/{id}` | Credential-gated polling status | Customer lifecycle wording/timeline from existing status DTO; no queue position or wait promise |
| `/access` | Credential exchange form | Clear VIEW/MANAGE purpose; recovery and replacement guidance |
| New `/my-visits` | No listing | Only visits with explicitly exchanged context-bound grants; count and max from existing limit semantics |
| Booking receipt | Raw details and credentials in one panel | Clear success summary; separately collapsed private details and explicit private print action |

## Design system and accessibility

Use the approved navy `#14243B`, teal `#0F766E`, page `#F5F7FB`, white surface, success `#15803D`, warning `#D97706`, error `#DC2626`, and muted `#64748B`; select darker text combinations when contrast requires it. Shared tokens, responsive containers/cards, text-labeled status, semantic headings, associated form labels, visible focus, keyboard-operable native controls, live status/error announcements, and reduced-motion-aware transitions are used. No external fonts/CDNs, tracking or frontend framework are added.

## CX work matrix

| Label | Deliverable | Existing requirement trace | Verification |
| --- | --- | --- | --- |
| CX-01 | Consistent QueueNexus visual system and shared navigation | NFR-003, P-07 | Implemented; template and CSS review. Keyboard/viewport browser verification pending |
| CX-02 | Responsive customer landing and service cards | FR-003, AC-14 | Implemented; catalog-derived; HTTP smoke passed; responsive browser verification pending |
| CX-03 | Guided service/date/session/window/review/confirm flow | FR-003, BR-002, AC-14/16 | Implemented; full Maven suite passed; browser workflow verification pending |
| CX-04 | Authoritative availability, cutoff and actionable errors | BR-002, AC-14 | Implemented; existing error codes preserved; full Maven suite passed |
| CX-05 | Preserve uncertain booking intent and separate old receipt | NFR-001, BR-013 | Implemented by review; browser ambiguity/prior receipt sequence pending |
| CX-06 | Context-scoped My Visits listing | FR-009, NFR-003, AC-20 | Implemented; real-MySQL context isolation/cache tests passed; current no-context API response is 401; valid context without grants returns no visits |
| CX-07 | Active count / remaining allowance | BR-012, AC-20 | Implemented using shared booking-limit query; integration coverage passed |
| CX-08 | Friendly private status timeline | FR-009, AC-20 | Implemented using supported states; browser verification pending |
| CX-09 | Collapsible credential reveal and deliberate private print | NFR-004, AC-20/25 | Implemented; source review confirms in-memory only; browser control verification pending |
| CX-10 | Secure credential replacement UI | FR-009, BR-012/013, AC-25 | Implemented; scope/version/revocation/idempotency real-MySQL tests passed |
| CX-11 | Error, loading, empty, stale and mobile/accessibility states | NFR-003/004 | Implemented by source review; keyboard, contrast, viewport and browser-console checks pending |
| CX-12 | Bootstrap data URI resource diagnosis | P-07 security constraints | Cause confirmed from local CSS/CSP; image-only CSP allowance implemented; Chrome console verification pending |

## Prompt 34D implementation and verification status

Implemented backend, customer templates, shared styles and vanilla JavaScript changes are reflected in the table above. `GET /api/v1/customer/visits` is added to the API contract. Integration coverage exercises missing/empty context, cross-context isolation, explicitly bound VIEW versus MANAGE scope, allowance counts, private cache headers, CSRF, replacement authorization, stale credentials, replacement/revocation, and cancellation count release. JavaScript syntax validation passed. The complete Java 21 Maven run passed 46 unit and 101 real-MySQL integration tests, with zero failures, errors or skips. Coverage was 92.38% line/75.30% branch overall and 96.78% line/81.37% branch for core policy and queue code. V1–V13 migrations are unchanged. Separate Java 21 US-English forward and Turkish reverse JVM runs regenerated all 24 canonical scenario-policy outputs and matched the accepted matrix hash `d30a2455682d970ddfc90afab144446c458b7a55976fa7bb02a6796d03453e85`. Deterministic report outputs excluding approved `execution.json` metadata matched the accepted report manifest hash `3570f4fe1244041d483b9886d22496821939f494d265a286bca0712b7cd8783d`. The Maven `ReplaySuiteTest` also compared normal/reverse output sets.

Candidate image `queuenexus:prompt34d-candidate` is local image ID `sha256:780236532a98bd25c6e912695e2cc2faed1ccf6b383ffc0f23f31c8865636001`, linux/amd64; it has no registry digest. It uses the pinned build base `eclipse-temurin:21-jdk-jammy@sha256:d8f38a1b0dd10ea48bfdd161614157d29ef6154ca86371446dcd54cadcda8faf` and runtime base `eclipse-temurin:21-jre-jammy@sha256:a1f290685211bdddc1bae17d9de360807e6e2c21db84111d9420416786905e9c`. Runtime Java is 21.0.13.1, UID/GID 10001. Its packaged JAR is byte-identical to the Maven artifact (`c935b7a7926068262131514da679ff0c73418b893f52185cd3af80a930c451d3`). A disposable synthetic Compose project passed readiness, HTTPS landing/booking/My Visits route, security-header, Nginx health and non-root checks; `/actuator/env` remained unavailable. It returned the expected neutral 404 for My Visits without an anonymous context. The project's database was fresh synthetic data, not owner data. CUA reported that the browser access host was unavailable, so 360/768/1440 viewport, keyboard, contrast, screen-reader announcements, customer credential reveal, and end-to-end browser journey checks remain pending. The persistent `queuenexus-local-acceptance` stack was not changed. MA-B02 and all owner manual acceptance remain **NOT RUN**.

The accepted API contract includes `POST /staff/credentials/recovery`, but no implementation exists under the staff web/API source. Lost management authority therefore still needs the separately approved staff-assisted recovery implementation; this checkpoint only supports replacement by a context already holding MANAGE authority. Public deployment remains blocked by the existing unresolved Critical MySQL findings. The refreshed 40-path candidate manifest is `/tmp/queuenexus-prompt34d/candidate-manifest.sha256`; its checksum and private evidence checksums are recorded outside Git in `/tmp/queuenexus-prompt34d/evidence-sha256.txt`.

The owner previously shared synthetic receipt screenshots that contained raw access credentials. Those values are treated as exposed and are not repeated in this record, source, or ordinary verification evidence. No credential was automatically revoked and no owner booking was changed. While the customer still has authorized MANAGE access, use the new replacement flow to rotate a credential and retain the newly delivered value privately. If that authority is lost, there is no implemented staff-assisted recovery path; do not improvise one, and request the separately authorized P0 recovery work.

## Prompt 35F.1 implementation update

The preceding checkpoint notes above are historical. Supervisor-assisted
replacement is now implemented at the tenant-scoped recovery route documented
in `API_CONTRACT.md`. Under SA-D49–D51 it requires the customer's active exact
visit credential and current supervisor authority, preserves the presented
scope, and uses protected idempotent delivery. If all valid credentials are
lost, digital recovery remains intentionally unavailable; browser context or
public booking details do not replace proof. Existing obligations remain
unchanged. Targeted real-MySQL HTTP acceptance is recorded in
`SAAS_TRACEABILITY_AND_ACCEPTANCE.md`; full browser acceptance remains pending.

Prompt 34D.1's persistent deployment smoke returned `401 AUTHENTICATION_REQUIRED` for `/api/v1/customer/visits` without a context cookie. The prior disposable Prompt 34D smoke record described that request as 404. The API contract now records the actual current source/runtime behavior: 401 without a context; an authenticated context with no bound visit grants receives an empty list. Both unauthenticated observations denied access; the prior status difference is retained as historical evidence and no source behavior was changed in Prompt 34D.1.

## Prompt 34D.A.1 — product identity and dual booking modes

The `/` page now presents QueueNexus as an industry-independent queue and appointment platform, with the approved product descriptor and tagline. The synthetic customer demonstration has its own `/demo` route; its catalog cards are still sourced from `GET /api/v1/catalog/services`, not hardcoded. The common navigation links to the customer demo, booking, My Visits, existing visit access and staff workspace. The one-establishment architecture and diagnostic-specific bootstrap remain explicit; no multi-tenant or SaaS capability is claimed.

Source review confirmed CX-BUG-03/04: `bookingSelection()` attempted to bind the receipt close handler to the nonexistent `#receipt-close` element, while the template uses `#receipt-clear`. The resulting null-element exception occurs before `start()` and aborts initialization of both service and calendar requests. The handler now targets the existing clear control, so initialization reaches the existing authoritative catalog/calendar loading. The initialization path also exposes a retry control on failure, the landing catalog has retry and empty states, and session/availability loading now explains no-session/no-option outcomes.

Dark-hero text and CTA contrast were incorrect because general dark foreground styles on `.eyebrow` and outline buttons also applied inside the navy card. Scoped pale-teal/white foregrounds and light-background secondary actions now apply only within the hero; focus has a pale-teal indicator. Measured text/control contrast: `#99F6E4` on the lighter hero gradient endpoint `#203D5A` is 8.88:1; white on `#203D5A` is 11.19:1; navy `#14243B` on white is 15.61:1; white on teal hover `#0F766E` is 5.47:1; white on active teal `#0B5D57` is 7.73:1. These exceed WCAG AA text (4.5:1) and control contrast (3:1). Browser visual verification of hover/focus/disabled states remains required because the CUA browser host is unavailable.

Backend review confirmed `WindowInventory.Session` exposes the authoritative per-session `mode`; `WindowInventory.OPTIONS` selects the full-session inventory row for sequence sessions; `BookingService` assigns a durable display number at sequence confirmation; and the existing API accepts the authoritative inventory ID for either mode. Customer booking now makes a configured sequence session skip the arrival-window chooser, automatically selects the sole returned full-session inventory ID, and still requires that ID before review/confirmation. Time-window sessions continue to require a customer-selected available window. Both modes remain subject to the existing server-side cutoff, quota, idempotency, active-booking and duplicate-service/date validation. `GET /bookings/{id}` and context-scoped `GET /customer/visits` now return the configured booking mode so a time-window visit does not get mislabeled as sequence merely because a display number is issued after check-in. Mode-aware receipts and private status projections display actual session/window data and issued tokens only.

The current synthetic bootstrap (`WindowFixture.seed`) creates time-window sessions only. Sequence behavior therefore uses isolated real-MySQL test fixtures and is not added to the owner's persistent configuration. See [Product Configuration Audit](PRODUCT_CONFIGURATION_AUDIT_34DA1.md) for the actual configuration surfaces, diagnostic-specific bootstrap, and the currently unsupported second-establishment provisioning workflow.

The CUA inventory reported `Browsers: Error: The browser access host is unavailable`; no browser console messages or certificate-warning UI could be observed. The previously recorded Bootstrap embedded SVG/CSP issue is still scoped to `img-src 'self' data:`; this checkpoint did not weaken script/style/connect policy or change TLS trust. Console and certificate status remain browser-pending.

### Prompt 34D.A.1 final verification · December 14, 2026

The final Java 21 `TZ=UTC ./mvnw -o -B -ntp clean verify` passed 46 unit tests and 102 real-MySQL integration tests, zero failures/errors/skips. Overall coverage is 92.38% line/75.27% branch; core scheduling coverage is 96.78% line/81.37% branch. One earlier run exposed two outdated test expectations (the previous product tagline and public `/demo` access); both expectations/configuration were corrected, and the final full run passed. `node --check src/main/resources/static/assets/journey.js` passed. V1–V13 migration files are unchanged. Separate Java 21 forward/reverse-locale replay runs matched all 24 accepted outputs (`d30a2455682d970ddfc90afab144446c458b7a55976fa7bb02a6796d03453e85`) and the deterministic report manifest (`3570f4fe1244041d483b9886d22496821939f494d265a286bca0712b7cd8783d`).

The local candidate is `queuenexus:prompt34da1-candidate`, image ID `sha256:ef1cbd3b3ba5ee1a55097546746f74477db22b2eaee078879ec17d7f108f227f`, linux/amd64, with no registry digest. Its packaged JAR SHA-256 is `304a84ceeb497222a29c18c5a3e4dc83066701294d400b52a23708cf2a8f76db`, byte-identical to the Maven artifact. Runtime Java is 21.0.13.1 and UID/GID is 10001. This candidate was built for review and was not activated; the persistent acceptance stack remains on Prompt 34D.

| Work label | Final status |
| --- | --- |
| CX-01–CX-04 | Implemented and covered by source/integration verification; visual browser verification pending. |
| CX-05 | Prior receipt separation and retry intent retained; browser journey verification pending. |
| CX-06–CX-10 | Implemented with real-MySQL context, authorization, allowance and credential lifecycle regressions passing. |
| CX-11 | Loading/error/empty states implemented; mobile, keyboard, focus and assistive-technology verification pending. |
| CX-12 | Bootstrap SVG data URI cause confirmed from local CSS and image-only CSP allowance applied; Chrome console verification pending. |

No browser host was available, so no claim is made for rendered desktop/mobile workflows, browser console, keyboard, or accessibility checks. The exact owner-reported two console messages and certificate warning could not be inspected. The demonstration bootstrap still has only time-window sessions; sequence booking is verified with isolated integration fixtures, not in the persistent owner configuration. The product remains single-establishment: a supported audited workflow for provisioning a second synthetic establishment is absent and is reserved for later administration work. MA-B02 remains NOT RUN, as does owner manual acceptance. The staff-assisted credential recovery endpoint remains an unimplemented P0 gap. The unresolved MySQL Critical findings continue to block public release under SD-04.

## Explicit non-goals and limits

No customer login/account, OTP, notification integration, queue position, wait estimate, new reservation rule, status authority from context ownership, custom credential recovery workflow, staff workspace redesign, simulation dashboard, database migration, dependency upgrade, public exposure or deployment switch. Owner manual MA-B02 remains NOT RUN unless the owner performs and records it.
