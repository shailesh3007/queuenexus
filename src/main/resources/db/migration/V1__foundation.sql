CREATE TABLE establishment (
    id BINARY(16) NOT NULL PRIMARY KEY,
    code VARCHAR(48) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    zone VARCHAR(64) NOT NULL,
    config_version BIGINT UNSIGNED NOT NULL DEFAULT 0,
    policy VARCHAR(48) NOT NULL,
    CHECK (policy IN ('FIFO', 'ARRIVAL_AWARE_FAIR'))
) ENGINE=InnoDB;

CREATE TABLE est_coordination (
    est_id BINARY(16) NOT NULL PRIMARY KEY,
    FOREIGN KEY (est_id) REFERENCES establishment(id)
) ENGINE=InnoDB;

CREATE TABLE service (
    id BINARY(16) NOT NULL PRIMARY KEY,
    est_id BINARY(16) NOT NULL,
    code VARCHAR(48) NOT NULL,
    label VARCHAR(100) NOT NULL,
    duration_minutes INT UNSIGNED NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    UNIQUE (est_id, code),
    UNIQUE (est_id, id),
    FOREIGN KEY (est_id) REFERENCES establishment(id),
    CHECK (duration_minutes > 0),
    CHECK (enabled IN (0, 1))
) ENGINE=InnoDB;

CREATE TABLE counter (
    id BINARY(16) NOT NULL PRIMARY KEY,
    est_id BINARY(16) NOT NULL,
    code VARCHAR(48) NOT NULL,
    label VARCHAR(100) NOT NULL,
    operational_state VARCHAR(48) NOT NULL DEFAULT 'OPEN',
    UNIQUE (est_id, code),
    UNIQUE (est_id, id),
    FOREIGN KEY (est_id) REFERENCES establishment(id),
    CHECK (operational_state IN ('OPEN', 'PAUSED', 'CLOSED'))
) ENGINE=InnoDB;

CREATE TABLE counter_service (
    est_id BINARY(16) NOT NULL,
    counter_id BINARY(16) NOT NULL,
    service_id BINARY(16) NOT NULL,
    PRIMARY KEY (counter_id, service_id),
    FOREIGN KEY (est_id, counter_id) REFERENCES counter(est_id, id),
    FOREIGN KEY (est_id, service_id) REFERENCES service(est_id, id),
    INDEX ix_counter_service_reverse (service_id, counter_id)
) ENGINE=InnoDB;

CREATE TABLE staff_account (
    id BINARY(16) NOT NULL PRIMARY KEY,
    est_id BINARY(16) NOT NULL,
    username VARCHAR(100) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    auth_version BIGINT UNSIGNED NOT NULL DEFAULT 0,
    UNIQUE (est_id, username),
    UNIQUE (est_id, id),
    FOREIGN KEY (est_id) REFERENCES establishment(id),
    CHECK (enabled IN (0, 1))
) ENGINE=InnoDB;

CREATE TABLE staff_role (
    staff_id BINARY(16) NOT NULL,
    role VARCHAR(48) NOT NULL,
    PRIMARY KEY (staff_id, role),
    FOREIGN KEY (staff_id) REFERENCES staff_account(id),
    CHECK (role IN ('RECEPTIONIST', 'COUNTER_OPERATOR', 'SUPERVISOR', 'ADMINISTRATOR'))
) ENGINE=InnoDB;

CREATE TABLE staff_counter (
    est_id BINARY(16) NOT NULL,
    staff_id BINARY(16) NOT NULL,
    counter_id BINARY(16) NOT NULL,
    PRIMARY KEY (staff_id, counter_id),
    FOREIGN KEY (est_id, staff_id) REFERENCES staff_account(est_id, id),
    FOREIGN KEY (est_id, counter_id) REFERENCES counter(est_id, id)
) ENGINE=InnoDB;

CREATE TABLE business_audit (
    id BINARY(16) NOT NULL PRIMARY KEY,
    est_id BINARY(16) NOT NULL,
    actor_kind VARCHAR(48) NOT NULL,
    actor_id BINARY(16),
    actor_role VARCHAR(48) NOT NULL,
    action VARCHAR(48) NOT NULL,
    target_kind VARCHAR(48) NOT NULL,
    target_id BINARY(16) NOT NULL,
    reason VARCHAR(48) NOT NULL,
    safe_attributes JSON NOT NULL,
    recorded_at DATETIME(6) NOT NULL,
    observed_at DATETIME(6),
    correlation_id BINARY(16) NOT NULL,
    operation_id BINARY(16),
    FOREIGN KEY (est_id) REFERENCES establishment(id),
    INDEX ix_audit_recorded (est_id, recorded_at),
    INDEX ix_audit_target (est_id, target_kind, target_id)
) ENGINE=InnoDB;
