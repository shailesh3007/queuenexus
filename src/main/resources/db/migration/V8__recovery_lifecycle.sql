ALTER TABLE operating_session ADD COLUMN late_recovery_cutoff_at DATETIME(6),
    ADD CONSTRAINT chk_late_session_cutoff CHECK (
        late_recovery_cutoff_at IS NULL OR (late_recovery_cutoff_at >= open_at
                                            AND late_recovery_cutoff_at <= scheduled_end_at));

ALTER TABLE ticket
    ADD COLUMN recovery_kind VARCHAR(12),
    ADD COLUMN missed_preference_used BOOLEAN NOT NULL DEFAULT FALSE,
    ADD CONSTRAINT chk_pending_recovery_kind CHECK (
        recovery_kind IN ('MISSED','LATE') AND (recovery_kind <> 'MISSED' OR NOT missed_preference_used)),
    ADD KEY ix_pending_recovery (est_id,recovery_kind,status);

ALTER TABLE reservation ADD UNIQUE KEY uq_reservation_chain_member (chain_id,est_id,id);

CREATE TABLE missed_visit_recovery (
    missed_reservation_id BINARY(16) NOT NULL PRIMARY KEY,
    est_id BINARY(16) NOT NULL,
    chain_id BINARY(16) NOT NULL,
    recovery_ticket_id BINARY(16) UNIQUE,
    active_recovery_ticket_id BINARY(16) UNIQUE,
    active_replacement_id BINARY(16) UNIQUE,
    late_completed BOOLEAN NOT NULL DEFAULT FALSE,
    active_chain_id BINARY(16) GENERATED ALWAYS AS
        (IF(active_replacement_id IS NOT NULL OR active_recovery_ticket_id IS NOT NULL,chain_id,NULL)) STORED,
    UNIQUE KEY uq_active_chain_recovery (active_chain_id),
    FOREIGN KEY (chain_id,est_id,missed_reservation_id) REFERENCES reservation(chain_id,est_id,id),
    FOREIGN KEY (chain_id,est_id,active_replacement_id) REFERENCES reservation(chain_id,est_id,id),
    FOREIGN KEY (est_id,recovery_ticket_id) REFERENCES ticket(est_id,id),
    FOREIGN KEY (est_id,active_recovery_ticket_id) REFERENCES ticket(est_id,id),
    CHECK (active_recovery_ticket_id IS NULL OR
        (recovery_ticket_id IS NOT NULL AND active_recovery_ticket_id=recovery_ticket_id)),
    CHECK (active_replacement_id IS NULL OR
        (active_recovery_ticket_id IS NULL AND NOT late_completed AND active_replacement_id<>missed_reservation_id)),
    CHECK (NOT late_completed OR (recovery_ticket_id IS NOT NULL AND active_recovery_ticket_id IS NULL))
) ENGINE=InnoDB;

CREATE TABLE recovery_state (
    service_id BINARY(16) NOT NULL PRIMARY KEY,
    est_id BINARY(16) NOT NULL,
    missed_progress INT UNSIGNED NOT NULL DEFAULT 0,
    late_progress INT UNSIGNED NOT NULL DEFAULT 0,
    gate_open BOOLEAN NOT NULL DEFAULT TRUE,
    frozen BOOLEAN NOT NULL DEFAULT FALSE,
    FOREIGN KEY (est_id,service_id) REFERENCES service(est_id,id),
    CHECK (missed_progress <= 2 AND late_progress <= 5)
) ENGINE=InnoDB;

ALTER TABLE dispatch_record
    DROP CHECK chk_dispatch_arrival_policy,
    ADD COLUMN preferential_recovery BOOLEAN NOT NULL DEFAULT FALSE,
    ADD CONSTRAINT chk_dispatch_recovery_policy CHECK (
        (policy='FIFO' AND reason IN ('FIFO_ORDER','EARLY_SERVICE_AVAILABLE_CAPACITY','NO_ELIGIBLE_CUSTOMER'))
        OR (policy='ARRIVAL_AWARE_FAIR' AND reason IN ('FIFO_ORDER','VERIFIED_PRIORITY','RESERVATION_PREFERENCE',
            'FAIRNESS_PROTECTION','EARLY_SERVICE_AVAILABLE_CAPACITY','MISSED_TURN_RECOVERY','LATE_ARRIVAL_RECOVERY',
            'NO_ELIGIBLE_CUSTOMER'))),
    ADD CONSTRAINT chk_dispatch_preferential_recovery CHECK (
        NOT preferential_recovery OR reason IN ('MISSED_TURN_RECOVERY','LATE_ARRIVAL_RECOVERY'));
