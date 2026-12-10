ALTER TABLE session_service
    ADD COLUMN sequence_booking_cutoff DATETIME(6),
    ADD COLUMN sequence_admission_cutoff DATETIME(6),
    ADD CONSTRAINT chk_sequence_cutoffs CHECK (
        mode = 'SEQUENCE_BASED' OR (sequence_booking_cutoff IS NULL AND sequence_admission_cutoff IS NULL));

ALTER TABLE display_issue ADD COLUMN retired_at DATETIME(6);

ALTER TABLE reservation
    ADD COLUMN display_issue_id BINARY(16),
    ADD COLUMN verified_early_at DATETIME(6),
    ADD COLUMN verified_early_seq BIGINT UNSIGNED,
    ADD COLUMN converted_ticket_id BINARY(16),
    ADD UNIQUE KEY uq_reservation_display (display_issue_id),
    ADD UNIQUE KEY uq_reservation_early_order (est_id, verified_early_seq),
    ADD UNIQUE KEY uq_reservation_conversion (converted_ticket_id),
    ADD CONSTRAINT fk_reservation_display FOREIGN KEY (est_id, display_issue_id) REFERENCES display_issue(est_id, id),
    ADD CONSTRAINT fk_reservation_conversion FOREIGN KEY (est_id, converted_ticket_id) REFERENCES ticket(est_id, id),
    ADD CONSTRAINT chk_reservation_early_verification CHECK (
        (verified_early_at IS NULL AND verified_early_seq IS NULL)
        OR (verified_early_at IS NOT NULL AND verified_early_seq IS NOT NULL
            AND verified_early_at < early_at AND verified_early_seq > 0)),
    ADD CONSTRAINT chk_reservation_conversion CHECK (converted_ticket_id IS NULL OR status = 'CANCELLED');

ALTER TABLE claim_attempt ADD COLUMN very_early BOOLEAN NOT NULL DEFAULT FALSE;

ALTER TABLE dispatch_record
    DROP CHECK chk_dispatch_policy,
    ADD CONSTRAINT chk_dispatch_arrival_policy CHECK (
        (policy = 'FIFO' AND reason IN ('FIFO_ORDER', 'EARLY_SERVICE_AVAILABLE_CAPACITY', 'NO_ELIGIBLE_CUSTOMER'))
        OR (policy = 'ARRIVAL_AWARE_FAIR'
            AND reason IN ('FIFO_ORDER', 'VERIFIED_PRIORITY', 'RESERVATION_PREFERENCE',
                           'FAIRNESS_PROTECTION', 'EARLY_SERVICE_AVAILABLE_CAPACITY', 'NO_ELIGIBLE_CUSTOMER')));
