CREATE TABLE operating_session (
    id BINARY(16) NOT NULL PRIMARY KEY,
    est_id BINARY(16) NOT NULL,
    business_date DATE NOT NULL,
    zone VARCHAR(64) NOT NULL,
    open_at DATETIME(6) NOT NULL,
    scheduled_end_at DATETIME(6) NOT NULL,
    grace_support_until DATETIME(6) NOT NULL,
    reservation_percent INT UNSIGNED NOT NULL DEFAULT 60,
    walk_in_percent INT UNSIGNED NOT NULL DEFAULT 30,
    buffer_percent INT UNSIGNED NOT NULL DEFAULT 10,
    FOREIGN KEY (est_id) REFERENCES establishment(id),
    UNIQUE (est_id, business_date, open_at),
    CHECK (open_at < scheduled_end_at AND scheduled_end_at <= grace_support_until),
    CHECK (reservation_percent + walk_in_percent + buffer_percent = 100)
) ENGINE=InnoDB;

CREATE TABLE staffed_interval (
    id BINARY(16) NOT NULL PRIMARY KEY,
    session_id BINARY(16) NOT NULL,
    counter_id BINARY(16) NOT NULL,
    starts_at DATETIME(6) NOT NULL,
    ends_at DATETIME(6) NOT NULL,
    FOREIGN KEY (session_id) REFERENCES operating_session(id),
    FOREIGN KEY (counter_id) REFERENCES counter(id),
    UNIQUE (session_id, counter_id, starts_at),
    CHECK (starts_at < ends_at)
) ENGINE=InnoDB;

CREATE TABLE session_service (
    id BINARY(16) NOT NULL PRIMARY KEY,
    session_id BINARY(16) NOT NULL,
    service_id BINARY(16) NOT NULL,
    mode VARCHAR(48) NOT NULL,
    duration_minutes INT UNSIGNED NOT NULL,
    FOREIGN KEY (session_id) REFERENCES operating_session(id),
    FOREIGN KEY (service_id) REFERENCES service(id),
    UNIQUE (session_id, service_id),
    CHECK (mode IN ('TIME_WINDOW_BASED', 'SEQUENCE_BASED')),
    CHECK (duration_minutes > 0)
) ENGINE=InnoDB;

CREATE TABLE booking_inventory (
    id BINARY(16) NOT NULL PRIMARY KEY,
    session_service_id BINARY(16) NOT NULL,
    slot_start DATETIME(6) NOT NULL,
    slot_end DATETIME(6) NOT NULL,
    booking_cutoff DATETIME(6) NOT NULL,
    claim_deadline DATETIME(6) NOT NULL,
    unit_cap INT UNSIGNED NOT NULL,
    used_units INT UNSIGNED NOT NULL DEFAULT 0,
    suspended BOOLEAN NOT NULL DEFAULT FALSE,
    FOREIGN KEY (session_service_id) REFERENCES session_service(id),
    UNIQUE (session_service_id, slot_start),
    CHECK (booking_cutoff <= slot_start AND slot_start < slot_end AND slot_end <= claim_deadline),
    CHECK (used_units <= unit_cap)
) ENGINE=InnoDB;

CREATE TABLE anonymous_context (
    id BINARY(16) NOT NULL PRIMARY KEY,
    est_id BINARY(16) NOT NULL,
    cookie_digest BINARY(32) NOT NULL UNIQUE,
    issued_at DATETIME(6) NOT NULL,
    expires_at DATETIME(6) NOT NULL,
    revoked_at DATETIME(6),
    FOREIGN KEY (est_id) REFERENCES establishment(id)
) ENGINE=InnoDB;

CREATE TABLE replacement_chain (
    id BINARY(16) NOT NULL PRIMARY KEY,
    est_id BINARY(16) NOT NULL,
    confirmed_replacements INT UNSIGNED NOT NULL DEFAULT 0,
    FOREIGN KEY (est_id) REFERENCES establishment(id),
    CHECK (confirmed_replacements <= 2)
) ENGINE=InnoDB;

CREATE TABLE sequence_cursor (
    est_id BINARY(16) NOT NULL,
    kind VARCHAR(48) NOT NULL,
    scope_day DATE NOT NULL,
    next_value BIGINT UNSIGNED NOT NULL,
    PRIMARY KEY (est_id, kind, scope_day),
    FOREIGN KEY (est_id) REFERENCES establishment(id)
) ENGINE=InnoDB;

CREATE TABLE reservation (
    id BINARY(16) NOT NULL PRIMARY KEY,
    est_id BINARY(16) NOT NULL,
    inventory_id BINARY(16) NOT NULL,
    chain_id BINARY(16) NOT NULL,
    chain_ordinal INT UNSIGNED NOT NULL DEFAULT 0,
    context_id BINARY(16),
    booking_sequence BIGINT UNSIGNED NOT NULL,
    booking_reference BINARY(16) NOT NULL,
    status VARCHAR(48) NOT NULL,
    booked_at DATETIME(6) NOT NULL,
    early_at DATETIME(6) NOT NULL,
    preference_at DATETIME(6) NOT NULL,
    claim_deadline DATETIME(6) NOT NULL,
    terminal_at DATETIME(6),
    FOREIGN KEY (est_id) REFERENCES establishment(id),
    FOREIGN KEY (inventory_id) REFERENCES booking_inventory(id),
    FOREIGN KEY (chain_id) REFERENCES replacement_chain(id),
    FOREIGN KEY (context_id) REFERENCES anonymous_context(id),
    UNIQUE (id, inventory_id),
    UNIQUE (chain_id, chain_ordinal),
    UNIQUE (est_id, booking_sequence),
    UNIQUE (est_id, booking_reference),
    INDEX ix_reservation_deadline (est_id, status, claim_deadline),
    INDEX ix_reservation_context (context_id, status, claim_deadline),
    INDEX ix_reservation_inventory (inventory_id, status),
    CHECK (chain_ordinal <= 2),
    CHECK (status IN ('CONFIRMED','CLAIMED','FULFILLED','CANCELLED','EXPIRED','WITHDRAWN')),
    CHECK ((status IN ('CONFIRMED','CLAIMED')) = (terminal_at IS NULL))
) ENGINE=InnoDB;

CREATE TABLE quota_movement (
    reservation_id BINARY(16) NOT NULL,
    inventory_id BINARY(16) NOT NULL,
    kind VARCHAR(48) NOT NULL,
    units INT UNSIGNED NOT NULL DEFAULT 1,
    at DATETIME(6) NOT NULL,
    operation_id BINARY(16) NOT NULL,
    PRIMARY KEY (reservation_id, kind),
    FOREIGN KEY (reservation_id, inventory_id) REFERENCES reservation(id, inventory_id),
    CHECK (kind IN ('CONSUME','RELEASE') AND units = 1)
) ENGINE=InnoDB;

CREATE TABLE customer_credential (
    id BINARY(16) NOT NULL PRIMARY KEY,
    reservation_id BINARY(16) NOT NULL,
    authority VARCHAR(48) NOT NULL,
    secret_digest BINARY(32) NOT NULL UNIQUE,
    created_at DATETIME(6) NOT NULL,
    revoked_at DATETIME(6),
    active_authority VARCHAR(48) GENERATED ALWAYS AS (IF(revoked_at IS NULL, authority, NULL)) STORED,
    FOREIGN KEY (reservation_id) REFERENCES reservation(id),
    UNIQUE (reservation_id, active_authority),
    CHECK (authority IN ('VIEW','MANAGE'))
) ENGINE=InnoDB;

CREATE TABLE context_grant (
    context_id BINARY(16) NOT NULL,
    credential_id BINARY(16) NOT NULL,
    bound_at DATETIME(6) NOT NULL,
    PRIMARY KEY (context_id, credential_id),
    FOREIGN KEY (context_id) REFERENCES anonymous_context(id),
    FOREIGN KEY (credential_id) REFERENCES customer_credential(id)
) ENGINE=InnoDB;

CREATE TABLE operation_outcome (
    id BINARY(16) NOT NULL PRIMARY KEY,
    est_id BINARY(16) NOT NULL,
    actor_kind VARCHAR(48) NOT NULL,
    actor_id BINARY(16) NOT NULL,
    operation VARCHAR(48) NOT NULL,
    client_key BINARY(16) NOT NULL,
    fingerprint BINARY(32) NOT NULL,
    target_id BINARY(16) NOT NULL,
    safe_result JSON NOT NULL,
    http_status INT NOT NULL,
    committed_at DATETIME(6) NOT NULL,
    expires_at DATETIME(6) NOT NULL,
    FOREIGN KEY (est_id) REFERENCES establishment(id),
    UNIQUE (est_id, actor_kind, actor_id, operation, client_key),
    INDEX ix_outcome_expiry (est_id, expires_at)
) ENGINE=InnoDB;

CREATE TABLE credential_nonce_cursor (
    key_id VARCHAR(48) CHARACTER SET ascii COLLATE ascii_bin NOT NULL PRIMARY KEY,
    key_digest BINARY(32) NOT NULL UNIQUE,
    reserved_count BIGINT UNSIGNED NOT NULL DEFAULT 0
) ENGINE=InnoDB;

CREATE TABLE credential_delivery (
    outcome_id BINARY(16) NOT NULL PRIMARY KEY,
    key_id VARCHAR(48) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    nonce BINARY(12) NOT NULL,
    delivery_scope VARCHAR(48) NOT NULL,
    ciphertext VARBINARY(2048) NOT NULL,
    expires_at DATETIME(6) NOT NULL,
    FOREIGN KEY (outcome_id) REFERENCES operation_outcome(id),
    FOREIGN KEY (key_id) REFERENCES credential_nonce_cursor(key_id),
    UNIQUE (key_id, nonce),
    INDEX ix_delivery_expiry (expires_at),
    CHECK (delivery_scope IN ('VIEW', 'MANAGE', 'VIEW+MANAGE'))
) ENGINE=InnoDB;

CREATE TABLE credential_delivery_grant (
    outcome_id BINARY(16) NOT NULL,
    credential_id BINARY(16) NOT NULL,
    PRIMARY KEY (outcome_id, credential_id),
    FOREIGN KEY (outcome_id) REFERENCES credential_delivery(outcome_id) ON DELETE CASCADE,
    FOREIGN KEY (credential_id) REFERENCES customer_credential(id),
    INDEX ix_delivery_grant_credential (credential_id)
) ENGINE=InnoDB;
