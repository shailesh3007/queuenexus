# V20 physical database constraints

Read-only `information_schema` and `flyway_schema_history` snapshot from a fresh isolated synthetic MySQL 8.4.13 Compose project in Prompt 49. This is the **actual final V20 metadata** for that runtime, not a declaration count or owner database query. The full machine-readable snapshot was kept outside Git. Each FK below is a physical constraint; conceptual arrows in the [eight ER views](DATABASE_V20_REFERENCE.md) are broader explanatory views.

**Inventory:** 44 tables (including Flyway history), 44 primary keys, 75 unique constraints, 79 foreign-key constraints (144 column pairs), 9 generated columns. Flyway applied through V20 with 20 successful rows.

| Table | Primary key | Unique constraints (columns) | Physical foreign keys (columns → table.columns) |
| --- | --- | --- | --- |
| `anonymous_context` | id | `cookie_digest` (cookie_digest); `uq_context_est_id` (est_id, id) | `anonymous_context_ibfk_1` (est_id → establishment.id) |
| `assignment` | id | `active_counter_id` (active_counter_id); `active_ticket_id` (active_ticket_id); `dispatch_id` (dispatch_id); `uq_assignment_est_dispatch_detail` (est_id, dispatch_id, ticket_id, counter_id); `uq_assignment_est_id` (est_id, id); `uq_assignment_est_id_ticket` (est_id, id, ticket_id) | `assignment_ibfk_1` (est_id, ticket_id → ticket.est_id, id); `assignment_ibfk_2` (est_id, counter_id → counter.est_id, id); `fk_assignment_est_dispatch_detail` (est_id, dispatch_id, ticket_id, counter_id → dispatch_record.est_id, id, ticket_id, counter_id) |
| `booking_inventory` | id | `session_service_id` (session_service_id, slot_start); `uq_inventory_est_id` (est_id, id) | `fk_inventory_est_session_service` (est_id, session_service_id → session_service.est_id, id) |
| `business_audit` | id | — | `business_audit_ibfk_1` (est_id → establishment.id) |
| `bypass_event` | dispatch_id, episode_id | — | `bypass_event_ibfk_1` (est_id, dispatch_id → dispatch_record.est_id, id); `bypass_event_ibfk_2` (est_id, episode_id → eligibility_episode.est_id, id) |
| `claim_attempt` | id | `ticket_id` (ticket_id); `uq_claim_attempt_kind` (reservation_id, attempt_kind); `uq_live_claim_reservation` (live_reservation_id); `uq_live_claim_ticket` (live_ticket_id) | `fk_claim_est_reservation` (est_id, reservation_id → reservation.est_id, id); `fk_claim_est_ticket` (est_id, ticket_id → ticket.est_id, id) |
| `context_grant` | context_id, credential_id | — | `fk_context_grant_est_context` (est_id, context_id → anonymous_context.est_id, id); `fk_context_grant_est_credential` (est_id, credential_id → customer_credential.est_id, id) |
| `counter` | id | `est_id` (est_id, code); `est_id_2` (est_id, id) | `counter_ibfk_1` (est_id → establishment.id) |
| `counter_service` | counter_id, service_id | — | `counter_service_ibfk_1` (est_id, counter_id → counter.est_id, id); `counter_service_ibfk_2` (est_id, service_id → service.est_id, id) |
| `credential_delivery` | outcome_id | `key_id` (key_id, nonce); `uq_delivery_est_id` (est_id, outcome_id) | `credential_delivery_ibfk_2` (key_id → credential_nonce_cursor.key_id); `fk_delivery_est_outcome` (est_id, outcome_id → operation_outcome.est_id, id) |
| `credential_delivery_grant` | outcome_id, credential_id | — | `fk_delivery_grant_est_credential` (est_id, credential_id → customer_credential.est_id, id); `fk_delivery_grant_est_delivery` (est_id, outcome_id → credential_delivery.est_id, outcome_id) |
| `credential_nonce_cursor` | key_id | `key_digest` (key_digest) | — |
| `customer_credential` | id | `reservation_id` (reservation_id, active_authority); `secret_digest` (secret_digest); `ticket_id` (ticket_id, active_authority); `uq_credential_est_id` (est_id, id) | `fk_credential_est_reservation` (est_id, reservation_id → reservation.est_id, id); `fk_credential_est_ticket` (est_id, ticket_id → ticket.est_id, id) |
| `dispatch_record` | id | `uq_dispatch_est_id` (est_id, id); `uq_dispatch_est_id_detail` (est_id, id, ticket_id, counter_id); `uq_dispatch_operation_step` (est_id, operation_id, step_no) | `dispatch_record_ibfk_1` (est_id, counter_id → counter.est_id, id); `dispatch_record_ibfk_2` (est_id, ticket_id → ticket.est_id, id) |
| `display_issue` | id | `est_id` (est_id, id); `est_id_2` (est_id, business_date, number) | `display_issue_ibfk_1` (est_id → establishment.id) |
| `eligibility_episode` | id | `active_ticket_id` (active_ticket_id); `est_id_2` (est_id, episode_seq); `uq_episode_est_id` (est_id, id) | `eligibility_episode_ibfk_1` (est_id, ticket_id → ticket.est_id, id) |
| `est_coordination` | est_id | — | `est_coordination_ibfk_1` (est_id → establishment.id) |
| `establishment` | id | `code` (code); `uq_establishment_id_slug` (id, tenant_slug); `uq_establishment_tenant_slug` (tenant_slug) | — |
| `featured_client_profile` | est_id | — | `featured_client_profile_ibfk_1` (est_id → establishment.id); `featured_client_profile_ibfk_2` (published_by → platform_admin_account.id) |
| `flyway_schema_history` | installed_rank | — | — |
| `missed_visit_recovery` | missed_reservation_id | `active_recovery_ticket_id` (active_recovery_ticket_id); `active_replacement_id` (active_replacement_id); `recovery_ticket_id` (recovery_ticket_id); `uq_active_chain_recovery` (active_chain_id) | `fk_active_replacement_lineage` (chain_id, est_id, missed_reservation_id, active_replacement_id → reservation.chain_id, est_id, predecessor_id, id); `missed_visit_recovery_ibfk_1` (chain_id, est_id, missed_reservation_id → reservation.chain_id, est_id, id); `missed_visit_recovery_ibfk_2` (chain_id, est_id, active_replacement_id → reservation.chain_id, est_id, id); `missed_visit_recovery_ibfk_3` (est_id, recovery_ticket_id → ticket.est_id, id); `missed_visit_recovery_ibfk_4` (est_id, active_recovery_ticket_id → ticket.est_id, id) |
| `offline_observation` | id | `uq_observation_resolution` (resolves_id); `uq_observation_scope` (incident_id, id); `uq_offline_reference` (est_id, offline_reference) | `fk_observation_est_actor` (est_id, actor_id → staff_account.est_id, id); `fk_observation_est_assignment_ticket` (est_id, assignment_id, ticket_id → assignment.est_id, id, ticket_id); `offline_observation_ibfk_1` (est_id, incident_id → reconciliation_incident.est_id, id); `offline_observation_ibfk_2` (est_id, ticket_id → ticket.est_id, id); `offline_observation_ibfk_3` (est_id, counter_id → counter.est_id, id); `offline_observation_ibfk_5` (incident_id, resolves_id → offline_observation.incident_id, id) |
| `operating_session` | id | `est_id` (est_id, business_date, open_at); `uq_session_est_id` (est_id, id) | `operating_session_ibfk_1` (est_id → establishment.id) |
| `operation_outcome` | id | `est_id` (est_id, actor_kind, actor_id, operation, client_key); `uq_outcome_est_id` (est_id, id) | `operation_outcome_ibfk_1` (est_id → establishment.id) |
| `platform_admin_account` | id | `uq_platform_admin_username` (username) | — |
| `platform_audit` | id | `uq_platform_audit_operation` (actor_id, action, operation_id) | `platform_audit_ibfk_1` (actor_id → platform_admin_account.id) |
| `platform_operation_outcome` | id | `uq_platform_outcome_actor_operation_key` (actor_id, operation, client_key) | `fk_platform_outcome_actor` (actor_id → platform_admin_account.id) |
| `quota_movement` | reservation_id, kind | — | `fk_quota_est_res_inventory` (est_id, reservation_id, inventory_id → reservation.est_id, id, inventory_id) |
| `reconciliation_incident` | id | `uq_active_incident` (active_est_id); `uq_incident_scope` (est_id, id) | `fk_incident_est_opened_by` (est_id, opened_by → staff_account.est_id, id); `fk_incident_est_resolved_by` (est_id, resolved_by → staff_account.est_id, id); `reconciliation_incident_ibfk_1` (est_id → establishment.id) |
| `recovery_state` | service_id | — | `recovery_state_ibfk_1` (est_id, service_id → service.est_id, id) |
| `replacement_chain` | id | `uq_chain_est_id` (est_id, id) | `replacement_chain_ibfk_1` (est_id → establishment.id) |
| `reservation` | id | `chain_id` (chain_id, chain_ordinal); `est_id` (est_id, booking_sequence); `est_id_2` (est_id, booking_reference); `id` (id, inventory_id); `uq_reservation_chain_member` (chain_id, est_id, id); `uq_reservation_conversion` (converted_ticket_id); `uq_reservation_corrected_ticket` (corrected_ticket_id); `uq_reservation_display` (display_issue_id); `uq_reservation_early_order` (est_id, verified_early_seq); `uq_reservation_est_id` (est_id, id); `uq_reservation_est_id_inventory` (est_id, id, inventory_id); `uq_reservation_lineage_ref` (chain_id, est_id, predecessor_id, id) | `fk_reservation_conversion` (est_id, converted_ticket_id → ticket.est_id, id); `fk_reservation_corrected_ticket` (est_id, corrected_ticket_id → ticket.est_id, id); `fk_reservation_display` (est_id, display_issue_id → display_issue.est_id, id); `fk_reservation_est_chain` (est_id, chain_id → replacement_chain.est_id, id); `fk_reservation_est_context` (est_id, context_id → anonymous_context.est_id, id); `fk_reservation_est_inventory` (est_id, inventory_id → booking_inventory.est_id, id); `fk_reservation_predecessor` (chain_id, est_id, predecessor_id → reservation.chain_id, est_id, id); `fk_reservation_tenant_customer` (est_id, tenant_customer_id → tenant_customer.est_id, id); `reservation_ibfk_1` (est_id → establishment.id) |
| `sequence_cursor` | est_id, kind, scope_day | — | `sequence_cursor_ibfk_1` (est_id → establishment.id) |
| `service` | id | `est_id` (est_id, code); `est_id_2` (est_id, id) | `service_ibfk_1` (est_id → establishment.id) |
| `session_service` | id | `session_id` (session_id, service_id); `uq_session_service_est_id` (est_id, id) | `fk_session_service_est_service` (est_id, service_id → service.est_id, id); `fk_session_service_est_session` (est_id, session_id → operating_session.est_id, id) |
| `staff_account` | id | `est_id` (est_id, username); `est_id_2` (est_id, id) | `staff_account_ibfk_1` (est_id → establishment.id) |
| `staff_counter` | staff_id, counter_id | — | `staff_counter_ibfk_1` (est_id, staff_id → staff_account.est_id, id); `staff_counter_ibfk_2` (est_id, counter_id → counter.est_id, id) |
| `staff_role` | staff_id, role | — | `fk_staff_role_est_account` (est_id, staff_id → staff_account.est_id, id) |
| `staffed_interval` | id | `session_id` (session_id, counter_id, starts_at) | `fk_interval_est_counter` (est_id, counter_id → counter.est_id, id); `fk_interval_est_session` (est_id, session_id → operating_session.est_id, id) |
| `tenant_customer` | id | `uq_tenant_customer_est_id` (est_id, id) | `tenant_customer_ibfk_1` (est_id → establishment.id) |
| `tenant_customer_policy` | est_id | — | `tenant_customer_policy_ibfk_1` (est_id → establishment.id) |
| `tenant_permission_ceiling` | est_id, permission_code | — | `tenant_permission_ceiling_ibfk_1` (est_id → establishment.id); `tenant_permission_ceiling_ibfk_2` (changed_by → platform_admin_account.id) |
| `tenant_permission_grant` | est_id, staff_id, permission_code | — | `fk_tenant_grant_platform_actor` (granted_by_platform_admin_id → platform_admin_account.id); `fk_tenant_grant_staff_actor` (est_id, granted_by_staff_id → staff_account.est_id, id); `tenant_permission_grant_ibfk_1` (est_id, staff_id → staff_account.est_id, id); `tenant_permission_grant_ibfk_3` (est_id, permission_code → tenant_permission_ceiling.est_id, permission_code) |
| `ticket` | id | `est_id_2` (est_id, id); `est_id_3` (est_id, queue_seq); `uq_live_display_issue` (live_display_issue_id); `uq_ticket_priority_seq` (est_id, priority_seq) | `fk_ticket_est_session_service` (est_id, session_service_id → session_service.est_id, id); `fk_ticket_tenant_customer` (est_id, tenant_customer_id → tenant_customer.est_id, id); `ticket_ibfk_1` (est_id, display_issue_id → display_issue.est_id, id) |

## Generated columns

| Table | Column | Expression |
| --- | --- | --- |
| `assignment` | `active_counter_id` | `if((`status` in (_utf8mb4\'CALLED\',_utf8mb4\'IN_SERVICE\',_utf8mb4\'INTERRUPTED\')),`counter_id`,NULL)` |
| `assignment` | `active_ticket_id` | `if((`status` in (_utf8mb4\'CALLED\',_utf8mb4\'IN_SERVICE\',_utf8mb4\'INTERRUPTED\')),`ticket_id`,NULL)` |
| `claim_attempt` | `live_reservation_id` | `if((`invalidated_at` is null),`reservation_id`,NULL)` |
| `claim_attempt` | `live_ticket_id` | `if((`invalidated_at` is null),`ticket_id`,NULL)` |
| `customer_credential` | `active_authority` | `if((`revoked_at` is null),`authority`,NULL)` |
| `eligibility_episode` | `active_ticket_id` | `if((`ended_at` is null),`ticket_id`,NULL)` |
| `missed_visit_recovery` | `active_chain_id` | `if(((`active_replacement_id` is not null) or (`active_recovery_ticket_id` is not null)),`chain_id`,NULL)` |
| `reconciliation_incident` | `active_est_id` | `if((`resolved_at` is null),`est_id`,NULL)` |
| `ticket` | `live_display_issue_id` | `if(`claim_invalidated`,NULL,`display_issue_id`)` |

The prior 75 orphan checks are read-only validation queries; they are **not** a count of physical FKs or proof that every constraint rejects a bad write. For tenant isolation, inspect each composite `(est_id, …)` FK and its independent negative test evidence. This snapshot does not prove a restored database or arbitrary future MySQL image has identical metadata.
