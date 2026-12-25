# Current V20 API route inventory

The [source-derived request/status supplement](API_V20_SOURCE_DETAILS.md) lists each mapped controller's declared body DTO, path/query/header inputs, return type and literal success status. The [response and error matrix](API_V20_CONTRACT_MATRIX.md) reconciles all 91 route rows with record fields, controller-local failures and the shared problem contract. Conditional service-level failures remain explicitly source-dependent.

**Source:** Controller annotations in the committed V20 implementation at `cdbd716a97d22f672a86fe9da6995c04a0eb58cb`. Tenant routes below are normally addressed under `/t/{tenantSlug}`; the tenant filter resolves the slug and never falls back to a default tenant. Platform routes use a separate authentication realm. The optional public enquiry route is global. The [approved design contract](design/API_CONTRACT.md) and controller DTOs define request/response details; this inventory is a statically checked route map, **not** a generated OpenAPI specification or a claim of runtime probing in Prompt 48.

## Cross-cutting contract

- Protected mutations require same-origin CSRF and, where defined, an `Idempotency-Key` UUID. Current backend authorization is checked before durable replay. Do not assume every GET is public. Customer private status uses scoped credentials and no-store responses; booking references/display numbers alone grant no access.
- Validation and business failures use safe RFC 9457 problem responses with stable application codes; common statuses include 400 (validation), 401/403 (authentication/authorization), 404 (absent or cross-tenant), 409 (state or idempotency conflict), 429 (throttled with `Retry-After` when known), and 503 (unavailable/fail-closed). Actual conditions vary by endpoint.
- Platform client creation accepts `code`, `name`, `slug`, `zone`, `policy`; Prompt 47.1 safely trims surrounding `zone` whitespace before validation/fingerprint/persistence and maps invalid fields without exposing internals. Other identifiers and private values are not normalized.
- Never place private credentials in URLs or logs. Use browser workflows or protected local request tools; examples below are synthetic and omit secret values.

## Route map

| Method | Route (append tenant prefix where applicable) | Authority boundary | Source |
| --- | --- | --- | --- |
| `GET` | `/platform/api/v1/clients` | Platform session | `PlatformApi.java:23` |
| `GET` | `/platform/api/v1/clients/{id}` | Platform session | `PlatformApi.java:24` |
| `GET` | `/platform/api/v1/audit` | Platform session | `PlatformApi.java:25` |
| `POST` | `/platform/api/v1/clients` | Platform session | `PlatformApi.java:26` |
| `POST` | `/platform/api/v1/clients/{id}/entitlement` | Platform session | `PlatformApi.java:27` |
| `POST` | `/platform/api/v1/clients/{id}/lifecycle` | Platform session | `PlatformApi.java:28` |
| `GET` | `/platform/api/v1/clients/{id}/ceiling` | Platform session | `PlatformApi.java:29` |
| `POST` | `/platform/api/v1/clients/{id}/ceiling` | Platform session | `PlatformApi.java:30` |
| `POST` | `/platform/api/v1/clients/{id}/admin` | Platform session | `PlatformApi.java:31` |
| `GET` | `/platform/api/v1/clients/{id}/featured` | Platform session | `PlatformApi.java:32` |
| `POST` | `/platform/api/v1/clients/{id}/featured` | Platform session | `PlatformApi.java:33` |
| `POST` | `/platform/api/v1/account/password` | Platform session | `PlatformApi.java:34` |
| `POST` | `/api/v1/staff/account/password` | Tenant staff; current role/grant | `AccountPasswordApi.java:34` |
| `POST` | `/api/v1/staff/admin/accounts/{id}/password-reset` | Tenant staff; current role/grant | `AccountPasswordApi.java:46` |
| `GET` | `/api/v1/catalog/customer-policy` | Tenant public or browser context | `BookingApi.java:115` |
| `GET` | `/api/v1/catalog/services` | Tenant public or browser context | `BookingApi.java:121` |
| `GET` | `/api/v1/catalog/services/{service}/sessions` | Tenant public or browser context | `BookingApi.java:128` |
| `POST` | `/api/v1/customer/context` | Tenant public or browser context | `BookingApi.java:134` |
| `GET` | `/api/v1/catalog/sessions/{id}/availability` | Current tenant customer context required | `BookingApi.java:151` |
| `POST` | `/api/v1/bookings` | Current tenant customer context | `BookingApi.java:161` |
| `POST` | `/api/v1/staff/bookings` | Tenant staff; current role/grant | `BookingApi.java:172` |
| `GET` | `/api/v1/bookings/{id}` | Tenant private context/grant | `BookingApi.java:192` |
| `GET` | `/api/v1/customer/visits` | Current tenant customer context; visible visits require bound grants | `BookingApi.java:203` |
| `GET` | `/api/v1/bookings/{id}/replacement-options` | Tenant private context/grant | `BookingApi.java:211` |
| `POST` | `/api/v1/bookings/{id}/replace` | Tenant private context/grant | `BookingApi.java:219` |
| `POST` | `/api/v1/bookings/{id}/decline` | Tenant private context/grant | `BookingApi.java:232` |
| `POST` | `/api/v1/bookings/{id}/cancel` | Tenant private context/grant | `BookingApi.java:242` |
| `POST` | `/api/v1/staff/bookings/{id}/cancel` | Tenant staff; current role/grant | `BookingApi.java:252` |
| `POST` | `/api/v1/customer/credentials/exchange` | Current customer context and valid private credential for requested scope | `BookingApi.java:265` |
| `POST` | `/api/v1/customer/credentials/{id}/replace` | Tenant private context/grant | `BookingApi.java:275` |
| `POST` | `/api/v1/public/enquiries` | Public, consent + throttle | `PublicEnquiryApi.java:64` |
| `POST` | `/api/v1/staff/bookings/{id}/check-in` | Tenant staff; current role/grant | `QueueApi.java:121` |
| `POST` | `/api/v1/staff/bookings/{id}/verify-early` | Tenant staff; current role/grant | `QueueApi.java:128` |
| `POST` | `/api/v1/staff/bookings/{id}/convert-early` | Tenant staff; current role/grant | `QueueApi.java:135` |
| `POST` | `/api/v1/staff/bookings/{id}/admit-late` | Tenant staff; current role/grant | `QueueApi.java:143` |
| `GET` | `/api/v1/staff/tickets/lookup` | Tenant staff; current role/grant | `QueueApi.java:150` |
| `POST` | `/api/v1/staff/tickets/{id}/return` | Tenant staff; current role/grant | `QueueApi.java:157` |
| `POST` | `/api/v1/staff/tickets/{id}/absence` | Tenant staff; current role/grant | `QueueApi.java:164` |
| `POST` | `/api/v1/staff/tickets/{id}/withdraw` | Tenant staff; current role/grant | `QueueApi.java:171` |
| `POST` | `/api/v1/staff/corrections` | Tenant staff; current role/grant | `QueueApi.java:178` |
| `POST` | `/api/v1/staff/corrections/{id}` | Tenant staff; current role/grant | `QueueApi.java:186` |
| `GET` | `/api/v1/staff/sessions` | Tenant staff; current role/grant | `QueueApi.java:195` |
| `POST` | `/api/v1/staff/sessions/{id}/finalize` | Tenant staff; current role/grant | `QueueApi.java:201` |
| `GET` | `/api/v1/staff/sessions/{id}/unserved-candidates` | Tenant staff; current role/grant | `QueueApi.java:208` |
| `POST` | `/api/v1/staff/sessions/{id}/resolve-unserved` | Tenant staff; current role/grant | `QueueApi.java:214` |
| `POST` | `/api/v1/staff/walk-ins` | Tenant staff; current role/grant | `QueueApi.java:222` |
| `GET` | `/api/v1/tickets/{id}` | Tenant private context/grant | `QueueApi.java:234` |
| `POST` | `/api/v1/staff/tickets/{id}/priority` | Tenant staff; current role/grant | `QueueApi.java:243` |
| `POST` | `/api/v1/staff/counters/{id}/call-next` | Tenant staff; current role/grant | `QueueApi.java:251` |
| `POST` | `/api/v1/staff/counters/{id}/early-call` | Tenant staff; current role/grant | `QueueApi.java:258` |
| `POST` | `/api/v1/staff/counters/{id}/state` | Tenant staff; current role/grant | `QueueApi.java:265` |
| `POST` | `/api/v1/staff/assignments/{id}/interrupt` | Tenant staff; current role/grant | `QueueApi.java:273` |
| `POST` | `/api/v1/staff/assignments/{id}/release` | Tenant staff; current role/grant | `QueueApi.java:280` |
| `POST` | `/api/v1/staff/assignments/{id}/resolve` | Tenant staff; current role/grant | `QueueApi.java:287` |
| `POST` | `/api/v1/staff/dispatch/coordinated` | Tenant staff; current role/grant | `QueueApi.java:295` |
| `POST` | `/api/v1/staff/assignments/{id}/start` | Tenant staff; current role/grant | `QueueApi.java:302` |
| `POST` | `/api/v1/staff/assignments/{id}/complete` | Tenant staff; current role/grant | `QueueApi.java:309` |
| `GET` | `/api/v1/staff/admin/customer-policy` | Tenant staff; current role/grant | `StaffOperationsApi.java:112` |
| `POST` | `/api/v1/staff/admin/customer-policy` | Tenant staff; current role/grant | `StaffOperationsApi.java:118` |
| `POST` | `/api/v1/staff/credentials/recovery` | Tenant staff; current role/grant | `StaffOperationsApi.java:125` |
| `GET` | `/api/v1/staff/admin/retention` | Tenant staff; current role/grant | `StaffOperationsApi.java:139` |
| `POST` | `/api/v1/staff/admin/provision` | Tenant staff; current role/grant | `StaffOperationsApi.java:145` |
| `GET` | `/api/v1/staff/admin/config` | Tenant staff; current role/grant | `StaffOperationsApi.java:153` |
| `GET` | `/api/v1/staff/admin/profile` | Tenant staff; current role/grant | `StaffOperationsApi.java:159` |
| `POST` | `/api/v1/staff/admin/profile` | Tenant staff; current role/grant | `StaffOperationsApi.java:165` |
| `POST` | `/api/v1/staff/admin/permissions` | Tenant staff; current role/grant | `StaffOperationsApi.java:172` |
| `GET` | `/api/v1/staff/admin/services` | Tenant staff; current role/grant | `StaffOperationsApi.java:179` |
| `POST` | `/api/v1/staff/admin/services` | Tenant staff; current role/grant | `StaffOperationsApi.java:183` |
| `GET` | `/api/v1/staff/admin/counters` | Tenant staff; current role/grant | `StaffOperationsApi.java:190` |
| `POST` | `/api/v1/staff/admin/counters` | Tenant staff; current role/grant | `StaffOperationsApi.java:194` |
| `GET` | `/api/v1/staff/admin/staff` | Tenant staff; current role/grant | `StaffOperationsApi.java:201` |
| `GET` | `/api/v1/staff/admin/capabilities` | Tenant staff; current role/grant | `StaffOperationsApi.java:205` |
| `GET` | `/api/v1/staff/admin/reports` | Tenant staff; current role/grant | `StaffOperationsApi.java:209` |
| `GET` | `/api/v1/staff/admin/inventory` | Tenant staff; current role/grant | `StaffOperationsApi.java:215` |
| `POST` | `/api/v1/staff/admin/sessions` | Tenant staff; current role/grant | `StaffOperationsApi.java:221` |
| `POST` | `/api/v1/staff/admin/inventory` | Tenant staff; current role/grant | `StaffOperationsApi.java:238` |
| `POST` | `/api/v1/staff/admin/config` | Tenant staff; current role/grant | `StaffOperationsApi.java:245` |
| `POST` | `/api/v1/staff/admin/retention` | Tenant staff; current role/grant | `StaffOperationsApi.java:254` |
| `GET` | `/api/v1/staff/incidents/current` | Tenant staff; current role/grant | `StaffOperationsApi.java:263` |
| `POST` | `/api/v1/staff/incidents` | Tenant staff; current role/grant | `StaffOperationsApi.java:269` |
| `POST` | `/api/v1/staff/incidents/{id}/observe` | Tenant staff; current role/grant | `StaffOperationsApi.java:276` |
| `POST` | `/api/v1/staff/incidents/{id}/resolve` | Tenant staff; current role/grant | `StaffOperationsApi.java:285` |
| `POST` | `/api/v1/staff/admin/accounts/{id}/access` | Tenant staff; current role/grant | `StaffOperationsApi.java:292` |
| `GET` | `/api/v1/staff/admin/audit` | Tenant staff; current role/grant | `StaffOperationsApi.java:301` |
| `GET` | `/api/v1/staff/operations/audit` | Tenant staff; current role/grant | `StaffOperationsApi.java:307` |
| `GET` | `/api/v1/catalog/calendar` | Tenant public or browser context | `WorkspaceApi.java:35` |
| `GET` | `/api/v1/staff/bookings/availability` | Tenant staff; current role/grant | `WorkspaceApi.java:40` |
| `GET` | `/api/v1/staff/bookings/lookup` | Tenant staff; current role/grant | `WorkspaceApi.java:48` |
| `GET` | `/api/v1/staff/dashboard` | Tenant staff; current role/grant | `WorkspaceApi.java:59` |
| `PUT` | `/api/v1/staff/admin/sessions/{sessionId}` | Tenant staff; current role/grant | `StaffOperationsApi.java:229` |
| `POST` | `/api/v1/staff/admin/sessions/{sessionId}` | Tenant staff; current role/grant | `StaffOperationsApi.java:229` |

## Safe examples and reader guidance

```http
POST /platform/api/v1/clients HTTP/1.1
Content-Type: application/json
X-CSRF-TOKEN: <session-csrf>
Idempotency-Key: <new-uuid>

{"code":"SYNTHETIC01","name":"Example Service Studio","slug":"example-studio","zone":"Asia/Kolkata","policy":"FIFO"}
```

This operation requires a current platform administrator. A successful first creation is 201 and initially DRAFT/INACTIVE; safe invalid-field errors are 400, and conflicts retain their distinct status. The same key with a semantically equivalent trimmed timezone replays the same outcome; a changed canonical request conflicts. Business onboarding then uses separate ceiling/admin/entitlement/lifecycle commands. For customer and staff request fields, responses and reason codes, consult the linked [API contract](design/API_CONTRACT.md), [tenant authorization](../docs/planning/SAAS_AUTHORIZATION_AND_CONFIGURATION.md), and the source DTO next to each mapped method. Some historical design examples predate V19/V20; compare them with this map before scripting.

## Documentation limit

The response/error matrix is a static source inventory, not an OpenAPI specification or exhaustive runtime proof of every conditional service error. Recheck route count, response variants and service-level validation after source changes; do not infer unsupported endpoints from examples.

See [focused service-error review](API_V20_SERVICE_ERRORS.md) for conditional service errors and known mapping limitations.
