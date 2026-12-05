CREATE TABLE display_issue (
    id BINARY(16) NOT NULL PRIMARY KEY,
    est_id BINARY(16) NOT NULL,
    business_date DATE NOT NULL,
    number BIGINT UNSIGNED NOT NULL,
    issued_at DATETIME(6) NOT NULL,
    FOREIGN KEY (est_id) REFERENCES establishment(id),
    UNIQUE (est_id, id),
    UNIQUE (est_id, business_date, number),
    CHECK (number > 0)
) ENGINE=InnoDB;

CREATE TABLE ticket (
    id BINARY(16) NOT NULL PRIMARY KEY,
    est_id BINARY(16) NOT NULL,
    session_service_id BINARY(16) NOT NULL,
    display_issue_id BINARY(16) NOT NULL UNIQUE,
    status VARCHAR(48) NOT NULL,
    presence VARCHAR(48) NOT NULL,
    queue_seq BIGINT UNSIGNED NOT NULL,
    admitted_at DATETIME(6) NOT NULL,
    preference_at DATETIME(6),
    terminal_at DATETIME(6),
    FOREIGN KEY (est_id, display_issue_id) REFERENCES display_issue(est_id, id),
    FOREIGN KEY (session_service_id) REFERENCES session_service(id),
    UNIQUE (est_id, id),
    UNIQUE (est_id, queue_seq),
    INDEX ix_ticket_dispatch (est_id, status, presence, session_service_id),
    CHECK (status IN ('WAITING','CALLED','IN_SERVICE','SKIPPED','COMPLETED')),
    CHECK (presence IN ('PRESENT','ABSENT')),
    CHECK ((status = 'COMPLETED') = (terminal_at IS NOT NULL))
) ENGINE=InnoDB;

CREATE TABLE eligibility_episode (
    id BINARY(16) NOT NULL PRIMARY KEY,
    est_id BINARY(16) NOT NULL,
    ticket_id BINARY(16) NOT NULL,
    episode_seq BIGINT UNSIGNED NOT NULL,
    started_at DATETIME(6) NOT NULL,
    ended_at DATETIME(6),
    active_ticket_id BINARY(16) GENERATED ALWAYS AS (IF(ended_at IS NULL, ticket_id, NULL)) STORED,
    FOREIGN KEY (est_id, ticket_id) REFERENCES ticket(est_id, id),
    UNIQUE (est_id, episode_seq),
    UNIQUE (active_ticket_id),
    INDEX ix_episode_ticket (ticket_id, ended_at),
    CHECK (ended_at IS NULL OR ended_at >= started_at)
) ENGINE=InnoDB;

CREATE TABLE claim_attempt (
    id BINARY(16) NOT NULL PRIMARY KEY,
    reservation_id BINARY(16) NOT NULL UNIQUE,
    ticket_id BINARY(16) NOT NULL UNIQUE,
    claimed_at DATETIME(6) NOT NULL,
    FOREIGN KEY (reservation_id) REFERENCES reservation(id),
    FOREIGN KEY (ticket_id) REFERENCES ticket(id)
) ENGINE=InnoDB;

CREATE TABLE dispatch_record (
    id BINARY(16) NOT NULL PRIMARY KEY,
    est_id BINARY(16) NOT NULL,
    counter_id BINARY(16) NOT NULL,
    ticket_id BINARY(16),
    operation_id BINARY(16) NOT NULL UNIQUE,
    policy VARCHAR(48) NOT NULL,
    reason VARCHAR(48) NOT NULL,
    decided_at DATETIME(6) NOT NULL,
    FOREIGN KEY (est_id, counter_id) REFERENCES counter(est_id, id),
    FOREIGN KEY (est_id, ticket_id) REFERENCES ticket(est_id, id),
    CHECK (policy = 'FIFO'),
    CHECK ((reason = 'FIFO_ORDER' AND ticket_id IS NOT NULL)
        OR (reason = 'NO_ELIGIBLE_CUSTOMER' AND ticket_id IS NULL))
) ENGINE=InnoDB;

CREATE TABLE assignment (
    id BINARY(16) NOT NULL PRIMARY KEY,
    est_id BINARY(16) NOT NULL,
    ticket_id BINARY(16) NOT NULL,
    counter_id BINARY(16) NOT NULL,
    dispatch_id BINARY(16) NOT NULL UNIQUE,
    status VARCHAR(48) NOT NULL,
    called_at DATETIME(6) NOT NULL,
    start_cutoff_at DATETIME(6) NOT NULL,
    started_at DATETIME(6),
    ended_at DATETIME(6),
    active_ticket_id BINARY(16) GENERATED ALWAYS AS
        (IF(status IN ('CALLED','IN_SERVICE','INTERRUPTED'), ticket_id, NULL)) STORED,
    active_counter_id BINARY(16) GENERATED ALWAYS AS
        (IF(status IN ('CALLED','IN_SERVICE','INTERRUPTED'), counter_id, NULL)) STORED,
    FOREIGN KEY (est_id, ticket_id) REFERENCES ticket(est_id, id),
    FOREIGN KEY (est_id, counter_id) REFERENCES counter(est_id, id),
    FOREIGN KEY (dispatch_id) REFERENCES dispatch_record(id),
    UNIQUE (active_ticket_id),
    UNIQUE (active_counter_id),
    INDEX ix_assignment_due (est_id, status, start_cutoff_at, id),
    CHECK (status IN ('CALLED','IN_SERVICE','COMPLETED','MISSED','INTERRUPTED')),
    CHECK (start_cutoff_at = DATE_ADD(called_at, INTERVAL 2 MINUTE)),
    CHECK ((status IN ('IN_SERVICE','COMPLETED','INTERRUPTED')) = (started_at IS NOT NULL)),
    CHECK ((status IN ('COMPLETED','MISSED')) = (ended_at IS NOT NULL)),
    CHECK (started_at IS NULL OR (started_at >= called_at AND started_at < start_cutoff_at)),
    CHECK (ended_at IS NULL OR ended_at >= COALESCE(started_at, start_cutoff_at))
) ENGINE=InnoDB;

ALTER TABLE customer_credential
    MODIFY reservation_id BINARY(16) NULL,
    ADD COLUMN ticket_id BINARY(16) NULL,
    ADD CONSTRAINT fk_credential_ticket FOREIGN KEY (ticket_id) REFERENCES ticket(id),
    ADD UNIQUE (ticket_id, active_authority),
    ADD CONSTRAINT ck_credential_target CHECK (
        (reservation_id IS NOT NULL AND ticket_id IS NULL)
        OR (reservation_id IS NULL AND ticket_id IS NOT NULL AND authority = 'VIEW'));
