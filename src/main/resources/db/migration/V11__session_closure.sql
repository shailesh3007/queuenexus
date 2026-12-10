ALTER TABLE operating_session
    ADD COLUMN ordinary_cutoff_at DATETIME(6),
    ADD COLUMN phase VARCHAR(12) NOT NULL DEFAULT 'SCHEDULED',
    ADD COLUMN finalized_at DATETIME(6),
    ADD COLUMN reconciliation_hold BOOLEAN NOT NULL DEFAULT FALSE,
    ADD CONSTRAINT chk_session_phase CHECK (
        phase IN ('SCHEDULED','OPEN','CLOSING','FINALIZED')
        AND ((phase='FINALIZED') = (finalized_at IS NOT NULL))
        AND (finalized_at IS NULL OR finalized_at>=scheduled_end_at)),
    ADD CONSTRAINT chk_ordinary_cutoff CHECK (ordinary_cutoff_at IS NULL
        OR (ordinary_cutoff_at>=open_at AND ordinary_cutoff_at<=scheduled_end_at));

ALTER TABLE ticket
    DROP CHECK chk_ticket_lifecycle_s04,
    ADD CONSTRAINT chk_ticket_lifecycle_s04_closing CHECK (
        status IN ('WAITING','CALLED','IN_SERVICE','SKIPPED','COMPLETED','CANCELLED','INTERRUPTED','ABORTED','EXPIRED')
        AND ((status IN ('COMPLETED','CANCELLED','ABORTED','EXPIRED')) = (terminal_at IS NOT NULL))
        AND (NOT claim_invalidated OR status='CANCELLED'));

ALTER TABLE reservation
    ADD COLUMN corrected_ticket_id BINARY(16),
    ADD UNIQUE KEY uq_reservation_corrected_ticket (corrected_ticket_id),
    ADD CONSTRAINT fk_reservation_corrected_ticket FOREIGN KEY (est_id,corrected_ticket_id) REFERENCES ticket(est_id,id),
    ADD CONSTRAINT chk_reservation_corrected_ticket CHECK (corrected_ticket_id IS NULL OR status='WITHDRAWN');
