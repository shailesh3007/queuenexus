# Security, idempotency and credential design

Proposed implementation of P-05–P-07, FR-002/009/011/017 and NFR-004/008. No formal security certification. [API](API_CONTRACT.md) · [Transaction protocol](TRANSACTION_PROTOCOL.md)

## Identity and authorization

- Staff use username/password, server-side Spring Security session and BCrypt initial cost 12 subject to performance checks. Rotate session ID on login, expire after 30 minutes idle or 12 hours absolute, and invalidate on logout. In-memory sessions are acceptable for one instance. Keep staff and customer authentication contexts separate. Re-check enabled account and current role, establishment and counter grants on each protected request, before returning replayed results and after the write lock. Committed disablement or revocation applies to subsequent requests. JWT is not needed in P0. Increment authorization version on revocation. Disablement does not release physical work.
- Anonymous context uses a durable MySQL context with a secure opaque cookie and stored digest. VIEW and MANAGE bind to one resource via HTTPS POST credential exchange. Revoked or expired credentials invalidate bound grants. Display, UUID, booking reference and operation identity supply no authority. Keep assisted use, no mandatory account or OTP, no public staff signup, self-promotion, last-admin removal or scheduling override.

| Capability | Customer | Reception | Counter operator | Supervisor | Administrator |
| --- | --- | --- | --- | --- | --- |
| Booking and status | Context and own V/M | Assisted booking/read | Assigned operational view | Scoped operational view | Config/admin only |
| Walk/claim/late/return/absence/withdraw/cancel | Own permitted unclaimed cancellation | Verify and act with scope | — | Approved corrections | — |
| Call Next and early call | — | Authorized counter | Assigned counter, reception-verified admission facts | Coordinated dispatch | Separate operational role required |
| Start/complete/interrupt | — | — | Assigned counter | Explicit resolution | — |
| Counter mode | — | — | Own pause/open | Closure and authorized restore | — |
| Priority, correction, finalization and outage | — | — | Report interruption | Authorized structured and audited action | — |
| Credential management | Scoped management proof | Assisted presentation only | — | Verified recovery/revocation | — |
| Audit, roles and configuration | Own safe status | — | — | Operational audit | Admin/security audit and validated staff/config controls |

Internal maintenance authenticates as system. No implicit grants from hierarchy or subject visibility.

## Idempotency and temporary delivery

Require a client-generated UUID in Idempotency-Key on designated mutations. Namespace is establishment, authenticated staff/anonymous-context UUID, and stable operation name. Canonical fingerprint is SHA-256 over typed normalized business input and target identifiers, service/date/window/counter where applicable, and canonical action options. Preserve semantically ordered lists, sort set inputs, normalize dates and enums, include explicit defaults and exclude headers, credentials and transient metadata. Changed input conflicts. Authentication, current authorization and scope checks precede replay. Keep outcome 30 days. A rollback leaves no outcome. Concurrent requests serialize or return retryable unavailability. Durable uniqueness and lifecycle checks remain after cleanup.

Use 256 random bits from SecureRandom for private secrets, base64url without padding for transport, and SHA-256 digests for verification. Use AES-256-GCM with a 96-bit nonce, a 128-bit authentication tag and an exclusive 15-minute delivery expiry. Inject versioned encryption keys externally, separate from unrelated keys. Authenticate immutable outcome and reservation/target identity, scope, format version, establishment, key ID and delivery deadline as canonical associated data. Fail closed on tag or key failure.

The nonce allocation design reserves disjoint monotonic ranges for each actual key in a separate committed allocator transaction before any business locks. Never return a range on rollback or restart. Range reservation changes only allocator state. It does not issue a credential or commit a booking. Document and enforce a conservative proposed ceiling of 2^24 reserved nonces per key, subject to security verification. Stop issuance at the ceiling and rotate. Retired keys are decrypt-only for outstanding valid delivery; restore or rollback of allocator state requires a fresh active key and never reactivation of a prior key with an earlier cursor. Protect the keyring and cursor, verify uniqueness across failures, and require reliable key identity/version mapping so the same key material cannot be reintroduced under a different ID. Remove expired or revoked delivery with coordinated cleanup. No raw secret in stable outcome JSON, logs, URL, or backup plaintext.

Generate the initial credentials, store hashes/envelope, apply quota, audit and persist the operation outcome in the same booking transaction. Generation or encryption failure rolls back the entire business transaction.

On retry reauthorize actor and target and match original operation identity and fingerprint. If the business result remains authorized, return the original committed business status and safe receipt. Include delivery only when the envelope is decryptable, within its original cutoff and every issued credential remains authorized and unrevoked. If only delivery changed, omit it and provide safe availability metadata. If business authority has been lost, deny replay without disclosing existence. In-flight credentials remain subject to revocation. Key failure neither undoes booking nor rotates credentials. Replay never delivers a newer replacement credential via the original booking operation. Replacement requires current management or verified recovery authority, its own idempotency key and expected current credential ID as the version guard. Re-read the active target and scope under the establishment barrier. A conflicting replacement fails with CREDENTIAL_VERSION_CONFLICT. Atomically supersede/revoke the prior scope, issue the intended scope and audit. Fail closed if assisted recovery cannot establish authority. No change to booking, quota, or queue position. Tracking authority defaults to seven days after terminal state. Redelivery after restart depends on authorized keyring and current data. No unlimited exactly-once guarantee.

## Browser, deployment and abuse

Use HTTPS when deployed, HttpOnly/Secure cookies as applicable, SameSite=Lax, session fixation protection, CSRF, restrictive same-origin CSP, frame denial, output escaping, private no-store, DTO allowlists and prepared binds. Keep raw secrets out of localStorage and URL queries. Never log sensitive request bodies. Restrict management, metrics and OpenAPI detail. Inject keys and database credentials externally.

Configurable defaults: three active unclaimed bookings per context, one per service/date/context, five booking/cancellation attempts per minute, 30 status requests per minute, three credential recovery attempts per 15 minutes, 30 booking attempts per minute per IP. Return 429 with retry guidance. Context recreation, shared IPs and in-memory throttle resets limit protection. Validate trusted proxy IP handling. Use bounded staff login throttling by account/IP with configurable thresholds and generic responses. Durable quota and customer limits remain authoritative. Approved exceptions require scoped staff and reason.

| Threat | Control and proposed verification |
| --- | --- |
| Unauthorized booking or guessed token | Per-resource grants and non-disclosing lookup. T-17, T-19. |
| Credential leakage or replay | Hashed secrets, AES-GCM, HTTPS, no log/cache/URL exposure, current revocation. T-15, T-19. |
| Privilege escalation, counter scope and stale roles | Current checks after coordination, separate A/S powers, no self-promotion, audit. T-16, T-17. |
| Repeated booking and quota abuse | Scoped retry keys and durable quota/limits. T-03, T-07, T-18. |
| CSRF, script injection and SQL input | CSRF, typed DTOs, parameterized binds, CSP and escaping. T-19. |
| Sensitive logging/history | Data allowlists, read scopes and retention. T-17, T-20. |
