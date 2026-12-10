ALTER TABLE reservation
    ADD COLUMN predecessor_id BINARY(16),
    ADD COLUMN recovery_declined_at DATETIME(6),
    ADD UNIQUE KEY uq_reservation_lineage_ref (chain_id,est_id,predecessor_id,id),
    ADD CONSTRAINT fk_reservation_predecessor FOREIGN KEY (chain_id,est_id,predecessor_id)
        REFERENCES reservation(chain_id,est_id,id),
    ADD CONSTRAINT chk_reservation_predecessor CHECK (
        (chain_ordinal=0 AND predecessor_id IS NULL)
        OR (chain_ordinal>0 AND predecessor_id IS NOT NULL AND predecessor_id<>id)),
    ADD CONSTRAINT chk_recovery_decline CHECK (recovery_declined_at IS NULL OR status='EXPIRED');

ALTER TABLE ticket
    DROP CHECK ticket_chk_1,
    DROP CHECK ticket_chk_3,
    DROP INDEX display_issue_id,
    ADD COLUMN claim_invalidated BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN live_display_issue_id BINARY(16) GENERATED ALWAYS AS
        (IF(claim_invalidated,NULL,display_issue_id)) STORED,
    ADD UNIQUE KEY uq_live_display_issue (live_display_issue_id),
    ADD CONSTRAINT chk_ticket_lifecycle_s03 CHECK (
        status IN ('WAITING','CALLED','IN_SERVICE','SKIPPED','COMPLETED','CANCELLED')
        AND ((status IN ('COMPLETED','CANCELLED')) = (terminal_at IS NOT NULL))
        AND (NOT claim_invalidated OR status='CANCELLED'));

ALTER TABLE claim_attempt
    ADD COLUMN attempt_kind VARCHAR(12) NOT NULL DEFAULT 'NORMAL',
    ADD COLUMN invalidated_at DATETIME(6),
    ADD COLUMN live_reservation_id BINARY(16) GENERATED ALWAYS AS
        (IF(invalidated_at IS NULL,reservation_id,NULL)) STORED,
    ADD COLUMN live_ticket_id BINARY(16) GENERATED ALWAYS AS
        (IF(invalidated_at IS NULL,ticket_id,NULL)) STORED,
    ADD UNIQUE KEY uq_claim_attempt_kind (reservation_id,attempt_kind),
    ADD UNIQUE KEY uq_live_claim_reservation (live_reservation_id),
    ADD UNIQUE KEY uq_live_claim_ticket (live_ticket_id),
    ADD CONSTRAINT chk_claim_attempt_kind CHECK (
        (attempt_kind='NORMAL' AND (invalidated_at IS NULL OR invalidated_at>=claimed_at))
        OR (attempt_kind='REMEDIAL' AND invalidated_at IS NULL AND NOT very_early));

ALTER TABLE claim_attempt DROP INDEX reservation_id;

ALTER TABLE missed_visit_recovery
    ADD CONSTRAINT fk_active_replacement_lineage
        FOREIGN KEY (chain_id,est_id,missed_reservation_id,active_replacement_id)
        REFERENCES reservation(chain_id,est_id,predecessor_id,id);
