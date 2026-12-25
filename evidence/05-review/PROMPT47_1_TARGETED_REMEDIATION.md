# Prompt 47.1 — targeted remediation and focused regression

**Result:** approved MAN-046/050/051 corrections verified on a new isolated candidate. The owner `qn441` application, endpoints, database, containers, ports, secrets and configuration were **not contacted or changed**. It remains on `queuenexus:prompt46-3-final` for UrbanGlow testing; switching candidates requires separate owner authorization. Git remains uncommitted on `main` at `29f790f96fbe9378d887551be29f5e9bf24f70ec` with existing Stage 4/5 edits preserved.

## Owner decision and scope

The December 23, 2026 approval is [SA-D106](../03-build/SAAS_OWNER_DECISIONS.md): MAN-023 demand monitoring is **approved deferred until after competition submission**; MAN-046/050/051 are approved narrow fixes; MAN-045/047–049 warrant precise investigation and only material confirmed corrections; `qn441` protection and separate switch approval remain binding. No new business feature, migration, dependency, infrastructure pin or scheduling/recovery rule was introduced.

## Source changes and impact

| File | Change | Direct/indirect impact |
| --- | --- | --- |
| `src/main/resources/static/assets/journey.js` | Replaced internal expired-entitlement wording with arrival-window/preference guidance and a conditional invitation to ask reception; renders `SKIPPED` as “Missed call — contact staff” in the journey stage. | Customer tracking only; authoritative expiry, replacement, ticket and recovery states unchanged. Waiting after staff-confirmed return resumes normal waiting stage; completed state remains complete. |
| `src/main/java/io/queuenexus/platform/PlatformClients.java` | Safe field-specific creation validation; `zone.strip()` before `ZoneId` validation, canonical command fingerprint and insertion. Other identifiers/name/policy are not normalized. | Platform create API, error detail and idempotency. Existing server-side constraints, current platform authority, audit, coordination and durable outcomes retained. |
| `src/main/resources/static/assets/platform.js` | Creation-specific safe error map, field-associated feedback and `aria-invalid`; trims timezone before submit, preserves entered values, blocks duplicate submission. | Platform creation form only; safe text rendering, CSRF and idempotency key handling retained. |
| `src/test/java/io/queuenexus/platform/PlatformAuthenticationIT.java` | Focused real-MySQL checks for tab/space-padded valid zone, canonical same-key replay, ampersand business name, invalid zone 400 and no partial establishment. | Platform creation regression. Existing slug/code/realm tests reused under SA-D57. |

## Actual focused verification

- JavaScript syntax and `git diff --check` passed. A Node DOM-state harness exercised ordinary waiting, missed call, return to waiting, call, completion, expired guidance and late-recovery guidance: **7/7**. This is presentation-function evidence, not a full rendered lifecycle.
- Java 21 isolated Oracle real-MySQL `PlatformAuthenticationIT` passed **1/1** in Surefire and **1/1** in Failsafe, zero failures/errors/skips; Maven `BUILD SUCCESS`. The command selector caused the **same class to execute twice unintentionally**; this is one distinct test class and is not counted as two independent cases. No further rerun was made. The test verifies normalized fingerprint replay, accepted ampersand name and malformed-zone non-persistence. Previously passing code/slug restrictions remain supported by existing assertions.
- One new application-only image `queuenexus:prompt47-1-candidate` was built on the retained runtime: linux/amd64, UID/GID 10001:10001, ID `sha256:bbf6cfa14259096c87b6cbfc2ef4560b1846092286ae1493424944bde02aac31`. JAR copied from the running isolated container matched packaged SHA-256 `fe087d154c5abde63022b3f458aff4cdeb394bef674b5f3fb6635289f19ee023`.
- Isolated `qn471` used its own MySQL volume, port **18477**, retained valid test certificate and checksum-verified NSS helper; no TLS bypass. App/MySQL/ingress became healthy and trusted HTTPS readiness returned `UP`. A rendered 1000 px homepage screenshot showed the reported three-plus-one card arrangement without visible clipping or unusable controls; its asymmetry is cosmetic. A focused signed-in platform browser run passed **4/4**: invalid-zone field association, valid-name retention, timezone trimming and successful synthetic creation, with no page/asset errors. The task-only services were stopped; its volume remains isolated.

The prior **216/216** full suite, **69/69** prior browser/print checks, **24/24** replay and **33/33** MT case support were not relabeled as newly executed. Their unchanged queue, booking, security and SaaS assertions remain reusable under SA-D57; changed Java create validation and changed JS presentation received the focused evidence above. The new image has **not** received a current exact-image vulnerability scan; Java vulnerability intelligence remains stale. Mandatory final committed CI and integrated release gates remain separate.

## MAN-045 and MAN-047–049 investigation

- **MAN-045:** At 1000 px, the responsive auto-fit grid produced three cards plus one, as reported. No visible clipping, horizontal issue or unusable action appeared in the isolated screenshot; classify as cosmetic polish deferred under SA-D106, without redesign.
- **MAN-047:** Replacement controls use block-level form elements; existing Prompt 46.3 responsive checks at 360/768/1280 passed. No exact viewport/state showing overlap or inaccessible controls was supplied or reproduced; observation remains unconfirmed, no speculative edit.
- **MAN-048:** Current supervisor form explicitly requests exact visit ID, credential ID and current private credential, and explains that a booking reference alone is insufficient and VIEW cannot become MANAGE. No material accessibility defect was established. Exact-proof SA-D49–51 protections remain unchanged; a lookup/alternate-proof workflow would require separate approval.
- **MAN-049:** Last-served is projected from the completed assignment's `ended_at` and rendered through tenant-zone-aware `format()`. The counter list and individual counter can describe different events; the exact reported pair of source fields/values was unavailable. No timestamp or timezone defect is established, and stored UTC was not changed. A precise paired example is needed to close the observation.

## Handoff

The active owner candidate remains valid for unaffected UrbanGlow checks. The changed customer expiry/missed-turn and platform creation feedback need owner review **only after** a separately authorized candidate switch; unaffected owner workflows need no repeat solely for this localized change. Formal MA gaps, current committed CI, final integrated release verification, fresh Java vulnerability intelligence and [SD-04](../04-test/PROMPT45_SD04_ASSESSMENT.md) remain open. Stage 6 documentation may describe this inactive candidate and the open gates accurately. No commit, push, PR, public deployment or owner switch occurred.
