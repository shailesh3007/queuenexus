ALTER TABLE ticket
    DROP CHECK chk_ticket_lifecycle_s03,
    ADD CONSTRAINT chk_ticket_lifecycle_s04 CHECK (
        status IN ('WAITING','CALLED','IN_SERVICE','SKIPPED','COMPLETED','CANCELLED','INTERRUPTED','ABORTED')
        AND ((status IN ('COMPLETED','CANCELLED','ABORTED')) = (terminal_at IS NOT NULL))
        AND (NOT claim_invalidated OR status='CANCELLED'));

ALTER TABLE assignment
    DROP CHECK assignment_chk_1,
    DROP CHECK assignment_chk_3,
    DROP CHECK assignment_chk_4,
    DROP CHECK assignment_chk_6,
    ADD CONSTRAINT chk_assignment_lifecycle_s04 CHECK (
        status IN ('CALLED','IN_SERVICE','COMPLETED','MISSED','INTERRUPTED','RELEASED','ABORTED')
        AND (status='RELEASED' OR
             ((status IN ('IN_SERVICE','COMPLETED','INTERRUPTED','ABORTED')) = (started_at IS NOT NULL)))
        AND ((status IN ('COMPLETED','MISSED','RELEASED','ABORTED')) = (ended_at IS NOT NULL))
        AND (ended_at IS NULL OR ended_at >= CASE
            WHEN status='MISSED' THEN start_cutoff_at
            ELSE COALESCE(started_at,called_at) END));
