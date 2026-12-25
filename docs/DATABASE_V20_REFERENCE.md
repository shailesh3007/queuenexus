# V20 database reference

The [physical V20 constraint inventory](DATABASE_V20_PHYSICAL_CONSTRAINTS.md) was independently read from a fresh isolated MySQL schema in Prompt 49. It records actual primary, unique, composite foreign-key and generated-column metadata; the diagrams below summarize logical relationships and should be read alongside that inventory.

**Source:** Flyway `src/main/resources/db/migration/V1__*.sql` through `V20__*.sql`, inspected statically. The owner previously verified 44 tables including `flyway_schema_history`; 43 are application-defined here. `est_id` denotes tenant ownership where present. This document does not claim a fresh live metadata comparison. Later migrations replace some earlier foreign keys; the abbreviated FK column below is a navigation aid to declarations, not a substitute for final `information_schema` export. The final exact FK inventory is a documentation verification gap for Prompt 49.

## Table catalog

| Table / first migration | Purpose and module | Declared primary key; tenant column | Declared FK targets; notable uniqueness/lifecycle |
| --- | --- | --- | --- |
| `anonymous_context` / V3 | Browser-scoped customer context (Visits) | `see migration`; est_id | FK: establishment; UNIQUE: 1 declaration(s); Lifecycle: expires_at, revoked_at |
| `assignment` / V4 | Counter call and service attempt (Dispatch) | `see migration`; est_id | FK: counter, dispatch_record, ticket; UNIQUE: 5 declaration(s); Lifecycle: status, ended_at |
| `booking_inventory` / V3 | Bookable capacity and claim windows (Sessions) | `see migration`; est_id | FK: session_service; UNIQUE: 2 declaration(s) |
| `business_audit` / V1 | Tenant-sensitive action attribution (Staff) | `see migration`; est_id | FK: establishment |
| `bypass_event` / V6 | Committed ordinary bypass accounting (Dispatch) | `dispatch_id, episode_id`; est_id | FK: dispatch_record, eligibility_episode |
| `claim_attempt` / V4 | Reservation check-in attempts (Visits) | `see migration`; est_id | FK: reservation, ticket; UNIQUE: 3 declaration(s) |
| `context_grant` / V3 | Credential-authorized browser context grant (Private access) | `context_id, credential_id`; est_id | FK: anonymous_context, customer_credential |
| `counter` / V1 | Service workstation and operational state (Catalog) | `see migration`; est_id | FK: establishment; UNIQUE: 2 declaration(s) |
| `counter_service` / V1 | Service compatibility at a counter (Catalog) | `counter_id, service_id`; est_id | FK: counter, service |
| `credential_delivery` / V3 | Encrypted one-time credential delivery (Private access) | `see migration`; est_id | FK: credential_nonce_cursor, operation_outcome; UNIQUE: 2 declaration(s); Lifecycle: expires_at |
| `credential_delivery_grant` / V3 | Grant association for delivery (Private access) | `outcome_id, credential_id`; est_id | FK: credential_delivery, customer_credential |
| `credential_nonce_cursor` / V3 | Private delivery nonce sequencing (Private access) | `see migration`; none / platform or global | FK: none |
| `customer_credential` / V3 | Scoped private visit credential digest (Private access) | `see migration`; est_id | FK: reservation, ticket; UNIQUE: 3 declaration(s); Lifecycle: revoked_at |
| `dispatch_record` / V4 | Explainable dispatch choice (Dispatch) | `see migration`; est_id | FK: counter, ticket; UNIQUE: 3 declaration(s) |
| `display_issue` / V4 | Issued customer-facing number (Visits) | `see migration`; est_id | FK: establishment; UNIQUE: 2 declaration(s) |
| `eligibility_episode` / V4 | Ordinary eligibility age and protection (Dispatch) | `see migration`; est_id | FK: ticket; UNIQUE: 3 declaration(s); Lifecycle: ended_at |
| `est_coordination` / V1 | Per-business command serialization lock (Platform) | `see migration`; est_id | FK: establishment |
| `establishment` / V1 | Business identity, lifecycle, entitlement and policy (Platform) | `see migration`; none / platform or global | FK: none; UNIQUE: 2 declaration(s) |
| `featured_client_profile` / V14 | Consented public business promotion (Platform) | `see migration`; est_id | FK: establishment, platform_admin_account |
| `missed_visit_recovery` / V8 | Missed-turn return and recovery state (Dispatch) | `see migration`; est_id | FK: reservation, ticket; UNIQUE: 1 declaration(s) |
| `offline_observation` / V12 | Verified offline fact for reconciliation (Reliability) | `see migration`; est_id | FK: assignment, counter, offline_observation, reconciliation_incident, staff_account, ticket; UNIQUE: 3 declaration(s) |
| `operating_session` / V3 | Business-date operating window and phase (Sessions) | `see migration`; est_id | FK: establishment; UNIQUE: 2 declaration(s); Lifecycle: phase |
| `operation_outcome` / V3 | Tenant command replay outcome (Reliability) | `see migration`; est_id | FK: establishment; UNIQUE: 2 declaration(s); Lifecycle: expires_at |
| `platform_admin_account` / V14 | Platform administrator identity (Platform) | `see migration`; none / platform or global | FK: none; UNIQUE: 1 declaration(s); Lifecycle: state, auth_version |
| `platform_audit` / V14 | Platform-sensitive action attribution (Platform) | `see migration`; none / platform or global | FK: platform_admin_account; UNIQUE: 1 declaration(s) |
| `platform_operation_outcome` / V18 | Platform command replay outcome (Platform) | `see migration`; none / platform or global | FK: platform_admin_account; UNIQUE: 1 declaration(s); Lifecycle: expires_at |
| `quota_movement` / V3 | Recorded capacity movement (Visits) | `reservation_id, kind`; est_id | FK: reservation |
| `reconciliation_incident` / V12 | Outage/reconciliation incident (Reliability) | `see migration`; est_id | FK: establishment, staff_account; UNIQUE: 2 declaration(s) |
| `recovery_state` / V8 | Per-service preferential recovery gates (Dispatch) | `see migration`; est_id | FK: service |
| `replacement_chain` / V3 | Bounded reservation replacement history (Visits) | `see migration`; est_id | FK: establishment; UNIQUE: 1 declaration(s) |
| `reservation` / V3 | Remote or assisted reservation (Visits) | `see migration`; est_id | FK: anonymous_context, booking_inventory, display_issue, establishment, replacement_chain, reservation, tenant_customer, ticket; UNIQUE: 12 declaration(s); Lifecycle: status, terminal_at |
| `sequence_cursor` / V3 | Monotonic display/booking sequences (Visits) | `est_id, kind, scope_day`; est_id | FK: establishment |
| `service` / V1 | Business service and default duration (Catalog) | `see migration`; est_id | FK: establishment; UNIQUE: 2 declaration(s) |
| `session_service` / V3 | Service scheduling mode within a session (Sessions) | `see migration`; est_id | FK: operating_session, service; UNIQUE: 2 declaration(s) |
| `staff_account` / V1 | Tenant staff identity and password state (Staff) | `see migration`; est_id | FK: establishment; UNIQUE: 2 declaration(s); Lifecycle: auth_version |
| `staff_counter` / V1 | Staff counter authorization (Staff) | `staff_id, counter_id`; est_id | FK: counter, staff_account |
| `staff_role` / V1 | Staff role assignment (Staff) | `staff_id, role`; est_id | FK: staff_account |
| `staffed_interval` / V3 | Staffed counter coverage (Sessions) | `see migration`; est_id | FK: counter, operating_session; UNIQUE: 1 declaration(s) |
| `tenant_customer` / V19 | Stored visit-linked customer details (Visits) | `see migration`; est_id | FK: establishment; UNIQUE: 1 declaration(s) |
| `tenant_customer_policy` / V19 | Tenant customer capture rules (Visits) | `see migration`; est_id | FK: establishment |
| `tenant_permission_ceiling` / V14 | Platform-defined permission maximum (Platform) | `est_id, permission_code`; est_id | FK: establishment, platform_admin_account |
| `tenant_permission_grant` / V16 | Explicit delegated tenant permission (Platform) | `est_id,staff_id,permission_code`; est_id | FK: platform_admin_account, staff_account, tenant_permission_ceiling |
| `ticket` / V4 | Admitted queue visit (Visits) | `see migration`; est_id | FK: display_issue, session_service, tenant_customer; UNIQUE: 4 declaration(s); Lifecycle: status, terminal_at |
| `flyway_schema_history` / Flyway | Migration version/checksum/success history (infrastructure) | Flyway-managed | Inspect failed versions before startup; never edit directly. |

**Constraint note:** The catalog lists FK target tables and counts of declared uniqueness rules, not a validated final constraint-name list. Use the cited migration files, including V14–V20 composite tenant-key changes, before depending on a particular relationship. Customer-retention cleanup is governed by V19/V20 code and policy; credentials, replay, audit and backups have separate preservation requirements. Do not treat all rows as erasable on the same date.

## Read-only synthetic inspection

Use a dedicated read-only account in an isolated or approved environment. Set tenant identity from an authorized business record; never omit the tenant predicate on private tables. Do not print hashes, credential envelopes or personal fields. These examples are **illustrative SQL, not executed in Prompt 48**.

```sql
START TRANSACTION READ ONLY;
SELECT HEX(id) AS business_id, code, tenant_slug, lifecycle_state, manual_entitlement_state
  FROM establishment WHERE tenant_slug = :synthetic_slug;
SELECT HEX(id) AS service_id, code, label FROM service WHERE est_id = UNHEX(:business_id_hex);
SELECT HEX(id) AS counter_id, code FROM counter WHERE est_id = UNHEX(:business_id_hex);
SELECT role, COUNT(*) AS assignments FROM staff_role WHERE est_id = UNHEX(:business_id_hex) GROUP BY role;
SELECT status, COUNT(*) AS reservations FROM reservation WHERE est_id = UNHEX(:business_id_hex) GROUP BY status;
SELECT status, COUNT(*) AS tickets FROM ticket WHERE est_id = UNHEX(:business_id_hex) GROUP BY status;
SELECT status, COUNT(*) AS assignments FROM assignment WHERE est_id = UNHEX(:business_id_hex) GROUP BY status;
SELECT action, COUNT(*) AS actions FROM business_audit WHERE est_id = UNHEX(:business_id_hex) GROUP BY action;
COMMIT;
```

Use supported application commands for all mutations. `HEX`/`UNHEX` are for binary UUID inspection only; opaque booking references and private credentials should stay out of shared output.

## Modular ER views

These diagrams show selected verified relationships; they are intentionally smaller than the full schema. Solid relationships correspond to FK declarations in migrations; no logical-only edge is presented as a physical FK. For example, `ticket` carries `est_id` but has no direct FK to `establishment`; its tenant integrity is enforced through composite relationships including `session_service` and `display_issue`.

### Platform and tenant

```mermaid
erDiagram
  establishment ||--|| est_coordination : coordinates
  establishment ||--o{ tenant_permission_ceiling : limits
  establishment ||--o{ featured_client_profile : promotes
```

### Staff and roles

```mermaid
erDiagram
  establishment ||--o{ staff_account : owns
  staff_account ||--o{ staff_role : receives
  staff_account ||--o{ staff_counter : assigned
```

### Services and counters

```mermaid
erDiagram
  establishment ||--o{ service : offers
  establishment ||--o{ counter : operates
  counter ||--o{ counter_service : supports
```

### Sessions and inventory

```mermaid
erDiagram
  operating_session ||--o{ session_service : offers
  operating_session ||--o{ staffed_interval : staffed
  session_service ||--o{ booking_inventory : allocates
```

### Customers and visits

```mermaid
erDiagram
  establishment ||--o{ reservation : books
  session_service ||--o{ ticket : admits
  establishment ||--o{ tenant_customer : captures
```

### Assignments and fairness

```mermaid
erDiagram
  ticket ||--o{ assignment : served
  dispatch_record ||--o{ bypass_event : accounts
  eligibility_episode ||--o{ bypass_event : protects
```

### Credentials and contexts

```mermaid
erDiagram
  anonymous_context ||--o{ context_grant : authorizes
  reservation ||--o{ customer_credential : secured
  credential_delivery ||--o{ credential_delivery_grant : grants
```

### Audit and reconciliation

```mermaid
erDiagram
  establishment ||--o{ business_audit : records
  establishment ||--o{ operation_outcome : replays
  establishment ||--o{ reconciliation_incident : investigates
```

## Persistence walkthrough

Platform creation inserts `establishment` and `est_coordination` atomically, then `platform_audit` and `platform_operation_outcome`. Permission ceilings and initial administrator provisioning are separate authorized commands; V20 password change advances account `auth_version`. Tenant setup writes services, counters/compatibility, sessions, staffing and booking inventory under tenant coordination. Activation requires its approved prerequisites. Booking writes reservation, quota movement, context/credential delivery and durable operation outcome as applicable. Check-in links reservation to a ticket and display issue; dispatch records a decision, assignment and any qualifying bypass events. Service start/completion changes assignment/ticket state with required audit and replay outcome. Interrupted service and outage reconciliation use dedicated incident/observation state. Reports read tenant-scoped rows. Conditional writes depend on mode, credentials and action; consult [transaction protocol](design/TRANSACTION_PROTOCOL.md) and [V20 source migrations](../src/main/resources/db/migration/) for exact command boundaries.
