ALTER TABLE eligibility_episode
    ADD COLUMN ordinary_tally INT UNSIGNED NOT NULL DEFAULT 0,
    ADD COLUMN ordinary_archived_at DATETIME(6),
    ADD COLUMN protected_at DATETIME(6),
    ADD UNIQUE KEY uq_episode_est_id (est_id, id),
    ADD CONSTRAINT chk_episode_fairness CHECK (
        ordinary_tally <= 2 AND (ordinary_tally = 2) = (protected_at IS NOT NULL)
        AND (ordinary_archived_at IS NULL OR ordinary_tally = 1));

ALTER TABLE dispatch_record
    DROP CHECK dispatch_record_chk_1,
    DROP CHECK dispatch_record_chk_2,
    DROP INDEX operation_id,
    ADD COLUMN step_no INT UNSIGNED NOT NULL DEFAULT 1,
    ADD COLUMN explanation JSON,
    ADD UNIQUE KEY uq_dispatch_operation_step (est_id, operation_id, step_no),
    ADD UNIQUE KEY uq_dispatch_est_id (est_id, id),
    ADD CONSTRAINT chk_dispatch_policy CHECK (
        (policy = 'FIFO' AND reason IN ('FIFO_ORDER', 'NO_ELIGIBLE_CUSTOMER'))
        OR (policy = 'ARRIVAL_AWARE_FAIR'
            AND reason IN ('FIFO_ORDER', 'VERIFIED_PRIORITY', 'RESERVATION_PREFERENCE',
                           'FAIRNESS_PROTECTION', 'NO_ELIGIBLE_CUSTOMER'))),
    ADD CONSTRAINT chk_dispatch_selection CHECK ((reason = 'NO_ELIGIBLE_CUSTOMER') = (ticket_id IS NULL)),
    ADD CONSTRAINT chk_dispatch_step CHECK (step_no > 0);

CREATE TABLE bypass_event (
    est_id BINARY(16) NOT NULL,
    dispatch_id BINARY(16) NOT NULL,
    episode_id BINARY(16) NOT NULL,
    tally_before INT UNSIGNED NOT NULL,
    tally_after INT UNSIGNED NOT NULL,
    qualified_at DATETIME(6) NOT NULL,
    PRIMARY KEY (dispatch_id, episode_id),
    FOREIGN KEY (est_id, dispatch_id) REFERENCES dispatch_record(est_id, id),
    FOREIGN KEY (est_id, episode_id) REFERENCES eligibility_episode(est_id, id),
    CHECK (tally_after = tally_before + 1 AND tally_after <= 2)
) ENGINE=InnoDB;
