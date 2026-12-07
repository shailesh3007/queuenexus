ALTER TABLE ticket
    ADD COLUMN priority_at DATETIME(6),
    ADD COLUMN priority_seq BIGINT UNSIGNED,
    ADD CONSTRAINT chk_ticket_priority_entry CHECK (
        (priority_at IS NULL AND priority_seq IS NULL)
        OR (priority_at IS NOT NULL AND priority_seq IS NOT NULL AND priority_seq > 0)),
    ADD UNIQUE KEY uq_ticket_priority_seq (est_id, priority_seq);
