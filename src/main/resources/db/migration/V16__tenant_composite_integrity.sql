-- PROPOSED — NOT APPROVED FOR EXECUTION.
-- Constraint names marked by source creation order must be verified from
-- INFORMATION_SCHEMA.KEY_COLUMN_USAGE on a restored exact V13 image before use.
-- Stop if names/definitions differ. This draft intentionally keeps generated
-- global active_ticket_id/active_counter_id unique keys unchanged.

-- Install checked replacement constraints before dropping predecessors.
-- MySQL 8.4 requires COPY for FK additions with foreign_key_checks enabled.
ALTER TABLE operating_session ADD UNIQUE KEY uq_session_est_id (est_id,id);
ALTER TABLE replacement_chain ADD UNIQUE KEY uq_chain_est_id (est_id,id);
ALTER TABLE anonymous_context ADD UNIQUE KEY uq_context_est_id (est_id,id);
ALTER TABLE session_service ADD UNIQUE KEY uq_session_service_est_id (est_id,id);
ALTER TABLE booking_inventory ADD UNIQUE KEY uq_inventory_est_id (est_id,id);
ALTER TABLE reservation ADD UNIQUE KEY uq_reservation_est_id (est_id,id);
ALTER TABLE reservation ADD UNIQUE KEY uq_reservation_est_id_inventory (est_id,id,inventory_id);
ALTER TABLE operation_outcome ADD UNIQUE KEY uq_outcome_est_id (est_id,id);
ALTER TABLE customer_credential ADD UNIQUE KEY uq_credential_est_id (est_id,id);
ALTER TABLE dispatch_record ADD UNIQUE KEY uq_dispatch_est_id_detail (est_id,id,ticket_id,counter_id);
ALTER TABLE assignment ADD UNIQUE KEY uq_assignment_est_id (est_id,id);
ALTER TABLE assignment ADD UNIQUE KEY uq_assignment_est_id_ticket (est_id,id,ticket_id);
ALTER TABLE assignment ADD UNIQUE KEY uq_assignment_est_dispatch_detail
    (est_id,dispatch_id,ticket_id,counter_id);
ALTER TABLE credential_delivery ADD UNIQUE KEY uq_delivery_est_id (est_id,outcome_id);

ALTER TABLE staff_role MODIFY est_id BINARY(16) NOT NULL,
    ADD CONSTRAINT fk_staff_role_est_account FOREIGN KEY (est_id,staff_id)
        REFERENCES staff_account(est_id,id);
ALTER TABLE staff_role
    DROP FOREIGN KEY staff_role_ibfk_1;
ALTER TABLE staffed_interval MODIFY est_id BINARY(16) NOT NULL,
    ADD CONSTRAINT fk_interval_est_session FOREIGN KEY (est_id,session_id)
        REFERENCES operating_session(est_id,id),
    ADD CONSTRAINT fk_interval_est_counter FOREIGN KEY (est_id,counter_id)
        REFERENCES counter(est_id,id);
ALTER TABLE staffed_interval
    DROP FOREIGN KEY staffed_interval_ibfk_1,
    DROP FOREIGN KEY staffed_interval_ibfk_2;
ALTER TABLE session_service MODIFY est_id BINARY(16) NOT NULL,
    ADD CONSTRAINT fk_session_service_est_session FOREIGN KEY (est_id,session_id)
        REFERENCES operating_session(est_id,id),
    ADD CONSTRAINT fk_session_service_est_service FOREIGN KEY (est_id,service_id)
        REFERENCES service(est_id,id);
ALTER TABLE session_service
    DROP FOREIGN KEY session_service_ibfk_1,
    DROP FOREIGN KEY session_service_ibfk_2;
ALTER TABLE booking_inventory MODIFY est_id BINARY(16) NOT NULL,
    ADD CONSTRAINT fk_inventory_est_session_service FOREIGN KEY (est_id,session_service_id)
        REFERENCES session_service(est_id,id);
ALTER TABLE booking_inventory
    DROP FOREIGN KEY booking_inventory_ibfk_1;
ALTER TABLE quota_movement MODIFY est_id BINARY(16) NOT NULL,
    ADD CONSTRAINT fk_quota_est_res_inventory FOREIGN KEY (est_id,reservation_id,inventory_id)
        REFERENCES reservation(est_id,id,inventory_id);
ALTER TABLE quota_movement
    DROP FOREIGN KEY quota_movement_ibfk_1;
ALTER TABLE customer_credential MODIFY est_id BINARY(16) NOT NULL,
    ADD CONSTRAINT fk_credential_est_reservation FOREIGN KEY (est_id,reservation_id)
        REFERENCES reservation(est_id,id),
    ADD CONSTRAINT fk_credential_est_ticket FOREIGN KEY (est_id,ticket_id)
        REFERENCES ticket(est_id,id);
ALTER TABLE customer_credential
    DROP FOREIGN KEY customer_credential_ibfk_1,
    DROP FOREIGN KEY fk_credential_ticket;
ALTER TABLE context_grant MODIFY est_id BINARY(16) NOT NULL,
    ADD CONSTRAINT fk_context_grant_est_context FOREIGN KEY (est_id,context_id)
        REFERENCES anonymous_context(est_id,id),
    ADD CONSTRAINT fk_context_grant_est_credential FOREIGN KEY (est_id,credential_id)
        REFERENCES customer_credential(est_id,id);
ALTER TABLE context_grant
    DROP FOREIGN KEY context_grant_ibfk_1,
    DROP FOREIGN KEY context_grant_ibfk_2;
ALTER TABLE claim_attempt MODIFY est_id BINARY(16) NOT NULL,
    ADD CONSTRAINT fk_claim_est_reservation FOREIGN KEY (est_id,reservation_id)
        REFERENCES reservation(est_id,id),
    ADD CONSTRAINT fk_claim_est_ticket FOREIGN KEY (est_id,ticket_id)
        REFERENCES ticket(est_id,id);
ALTER TABLE claim_attempt
    DROP FOREIGN KEY claim_attempt_ibfk_1,
    DROP FOREIGN KEY claim_attempt_ibfk_2;
ALTER TABLE credential_delivery MODIFY est_id BINARY(16) NOT NULL,
    ADD CONSTRAINT fk_delivery_est_outcome FOREIGN KEY (est_id,outcome_id)
        REFERENCES operation_outcome(est_id,id);
ALTER TABLE credential_delivery
    DROP FOREIGN KEY credential_delivery_ibfk_1;
ALTER TABLE credential_delivery_grant MODIFY est_id BINARY(16) NOT NULL,
    ADD CONSTRAINT fk_delivery_grant_est_delivery FOREIGN KEY (est_id,outcome_id)
        REFERENCES credential_delivery(est_id,outcome_id) ON DELETE CASCADE,
    ADD CONSTRAINT fk_delivery_grant_est_credential FOREIGN KEY (est_id,credential_id)
        REFERENCES customer_credential(est_id,id);
ALTER TABLE credential_delivery_grant
    DROP FOREIGN KEY credential_delivery_grant_ibfk_1,
    DROP FOREIGN KEY credential_delivery_grant_ibfk_2;

ALTER TABLE reservation
    ADD CONSTRAINT fk_reservation_est_inventory FOREIGN KEY (est_id,inventory_id)
        REFERENCES booking_inventory(est_id,id),
    ADD CONSTRAINT fk_reservation_est_chain FOREIGN KEY (est_id,chain_id)
        REFERENCES replacement_chain(est_id,id),
    ADD CONSTRAINT fk_reservation_est_context FOREIGN KEY (est_id,context_id)
        REFERENCES anonymous_context(est_id,id);
ALTER TABLE reservation
    DROP FOREIGN KEY reservation_ibfk_2,
    DROP FOREIGN KEY reservation_ibfk_3,
    DROP FOREIGN KEY reservation_ibfk_4;
ALTER TABLE ticket
    ADD CONSTRAINT fk_ticket_est_session_service FOREIGN KEY (est_id,session_service_id)
        REFERENCES session_service(est_id,id);
ALTER TABLE ticket
    DROP FOREIGN KEY ticket_ibfk_2;
ALTER TABLE assignment
    ADD CONSTRAINT fk_assignment_est_dispatch_detail FOREIGN KEY (est_id,dispatch_id,ticket_id,counter_id)
        REFERENCES dispatch_record(est_id,id,ticket_id,counter_id);
ALTER TABLE assignment
    DROP FOREIGN KEY assignment_ibfk_3;
ALTER TABLE offline_observation
    ADD CONSTRAINT chk_observation_assignment_has_ticket
        CHECK (assignment_id IS NULL OR ticket_id IS NOT NULL),
    ADD CONSTRAINT fk_observation_est_assignment_ticket FOREIGN KEY (est_id,assignment_id,ticket_id)
        REFERENCES assignment(est_id,id,ticket_id),
    ADD CONSTRAINT fk_observation_est_actor FOREIGN KEY (est_id,actor_id)
        REFERENCES staff_account(est_id,id);
ALTER TABLE offline_observation
    DROP FOREIGN KEY offline_observation_ibfk_4;
ALTER TABLE reconciliation_incident
    ADD CONSTRAINT fk_incident_est_opened_by FOREIGN KEY (est_id,opened_by)
        REFERENCES staff_account(est_id,id),
    ADD CONSTRAINT fk_incident_est_resolved_by FOREIGN KEY (est_id,resolved_by)
        REFERENCES staff_account(est_id,id);

CREATE TABLE tenant_permission_grant (
    est_id BINARY(16) NOT NULL,
    staff_id BINARY(16) NOT NULL,
    permission_code VARCHAR(48) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    granted_by_staff_id BINARY(16) NOT NULL,
    granted_at DATETIME(6) NOT NULL,
    PRIMARY KEY (est_id,staff_id,permission_code),
    FOREIGN KEY (est_id,staff_id) REFERENCES staff_account(est_id,id),
    FOREIGN KEY (est_id,granted_by_staff_id) REFERENCES staff_account(est_id,id),
    FOREIGN KEY (est_id,permission_code) REFERENCES tenant_permission_ceiling(est_id,permission_code)
) ENGINE=InnoDB;

-- Verify all generated constraint names above against INFORMATION_SCHEMA on the
-- exact restored V13 database. MySQL-generated names can differ after previous
-- DDL/provider builds; replace only after a reviewed name-to-definition mapping.
