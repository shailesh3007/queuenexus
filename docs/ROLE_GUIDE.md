# QueueNexus role guide

Use only a business workspace and account supplied by its administrator. The private owner environment is for synthetic testing; this guide does not authorize a public deployment or new acceptance run. Routes below are within `/t/{tenantSlug}` unless marked platform. The [manual acceptance checklist](design/MANUAL_ACCEPTANCE_CHECKLIST.md) remains the detailed verification contract; the [API map](API_V20_REFERENCE.md) covers supported JSON operations.

## Platform administrator

Sign in through `/platform/login` with the protected platform account. Create a DRAFT/INACTIVE business with code, business name, lowercase slug, valid IANA timezone and policy. The latest **inactive** candidate trims surrounding timezone whitespace and gives field-specific creation feedback; the owner environment still uses the prior candidate. Configure the fixed 15-permission ceiling, provision the initial tenant administrator, and activate only after approved prerequisites and entitlement. Suspension blocks new intake while allowing approved handling of existing obligations. Consented featured-client publication is a separate action; audit and durable outcomes are recorded. A business name may include normal punctuation such as `&`. Never use an establishment ID or slug as authentication.

## Tenant administrator

On first login, change a temporary password where required; existing accounts retain their established lifecycle. Configure profile/branding, customer capture policy, services and durations, counters and service compatibility, staff roles/grants, operating sessions and staffed intervals, booking mode, arrival/capacity rules, and tenant reports/audit. Permissions are explicit and bounded by the platform ceiling; lifecycle and entitlement alone grant no staff authority. Effective-date and live-obligation restrictions apply to configuration changes. Keep customer fields minimal; anonymous and phone-free admission remain available where approved.

## Receptionist

Use Reception to create an assisted booking or admit a walk-in after verifying physical presence. A phone is not required for a walk-in. For a reservation, look it up by its private workflow and check in only within the authoritative arrival boundary; the resulting ticket/display token is issued once. Staff can confirm a returned missed customer or ask a supervisor to handle restricted recovery. Do not override a denied check-in through SQL or by changing host time. Print private receipts only for the intended customer and clear workstation print history appropriately.

## Counter operator

Open My counters to see only granted counters and compatible services. Call Next for an eligible customer; read the reason, displayed ticket and start deadline. Start before the server cutoff, perform physical service outside the database transaction, then complete. Report an absent customer or interruption through the approved workflow. An unavailable or incompatible counter cannot be used simply because the operator can see it.

## Supervisor

Use authorized coordinated dispatch, priority/correction, interruption and outage reconciliation only with required reasons and audit attribution. Missed-turn or late-arrival recovery is conditional; it is not a guaranteed automatic second service. Supervisor-assisted private credential replacement requires the **exact visit ID, credential ID and a currently valid private credential** for that visit, plus current permission and customer-request confirmation. A booking reference, display number, name, phone, browser context or supervisor attestation alone is insufficient. A VIEW credential cannot become MANAGE. Complete credential loss does not create a digital bypass.

## Customer

Open the business portal, select the service and date, then choose an authoritative arrival window or a sequence-based session. A sequence token is not an estimated service time. Confirm once and keep the receipt's separate status and management credentials private. My Visits shows visits authorized in that browser; its list can differ from the active unclaimed booking allowance. Use `/access` to open an existing visit in a fresh browser with a private credential. A public reference alone does not reveal status. Arrive inside the displayed check-in window and ask reception to check in. A missed call is shown as missed in the latest inactive candidate; contact staff to confirm return rather than assuming preferential recovery. Eligible cancellation and replacement are limited by state, time and chain rules. Ordinary printing excludes private credentials; explicitly selected private printing includes them only for the intended recipient. Credential replacement revokes the selected prior credential while preserving other valid scoped credentials.

## Common failure guidance

Refresh authoritative inventory after a stale selection; retry an uncertain mutation with the **same** operation key where the interface offers it. Treat 401/403 as missing or revoked authority, 404 as unavailable/foreign resource, 409 as changed state or operation-key conflict, 429 as a bounded wait with `Retry-After` when supplied, and 503 as temporarily unavailable or fail-closed. Do not repeatedly submit with new keys to guess an outcome. Never paste private credentials into screenshots, shared logs or URLs.
