-- Tenant policy is absent until explicitly configured; absence means every field HIDDEN.
CREATE TABLE tenant_customer_policy (
    est_id BINARY(16) NOT NULL PRIMARY KEY,
    policy_version BIGINT UNSIGNED NOT NULL DEFAULT 0,
    full_name_mode VARCHAR(8) NOT NULL DEFAULT 'HIDDEN',
    mobile_mode VARCHAR(8) NOT NULL DEFAULT 'HIDDEN',
    date_of_birth_mode VARCHAR(8) NOT NULL DEFAULT 'HIDDEN',
    gender_mode VARCHAR(8) NOT NULL DEFAULT 'HIDDEN',
    email_mode VARCHAR(8) NOT NULL DEFAULT 'HIDDEN',
    address_mode VARCHAR(8) NOT NULL DEFAULT 'HIDDEN',
    visit_comments_mode VARCHAR(8) NOT NULL DEFAULT 'HIDDEN',
    anonymous_assisted_booking BOOLEAN NOT NULL DEFAULT FALSE,
    privacy_notice_version VARCHAR(32) NOT NULL DEFAULT 'v1',
    retention_days SMALLINT UNSIGNED NOT NULL DEFAULT 90,
    FOREIGN KEY (est_id) REFERENCES establishment(id),
    CHECK (full_name_mode IN ('REQUIRED','OPTIONAL','HIDDEN')),
    CHECK (mobile_mode IN ('REQUIRED','OPTIONAL','HIDDEN')),
    CHECK (date_of_birth_mode IN ('REQUIRED','OPTIONAL','HIDDEN')),
    CHECK (gender_mode IN ('REQUIRED','OPTIONAL','HIDDEN')),
    CHECK (email_mode IN ('REQUIRED','OPTIONAL','HIDDEN')),
    CHECK (address_mode IN ('REQUIRED','OPTIONAL','HIDDEN')),
    CHECK (visit_comments_mode IN ('REQUIRED','OPTIONAL','HIDDEN')),
    CHECK (anonymous_assisted_booking IN (0,1)),
    CHECK (retention_days BETWEEN 1 AND 3650)
) ENGINE=InnoDB;

CREATE TABLE tenant_customer (
    id BINARY(16) NOT NULL PRIMARY KEY,
    est_id BINARY(16) NOT NULL,
    full_name VARCHAR(120),
    mobile VARCHAR(20),
    date_of_birth DATE,
    gender VARCHAR(24),
    email VARCHAR(254),
    address VARCHAR(300),
    created_at DATETIME(6) NOT NULL,
    erased_at DATETIME(6),
    privacy_notice_version VARCHAR(32) NOT NULL,
    UNIQUE KEY uq_tenant_customer_est_id (est_id,id),
    KEY ix_tenant_customer_erasure (est_id,erased_at,created_at),
    FOREIGN KEY (est_id) REFERENCES establishment(id)
) ENGINE=InnoDB;

ALTER TABLE reservation
    ADD COLUMN tenant_customer_id BINARY(16) NULL,
    ADD COLUMN visit_comments VARCHAR(500) NULL,
    ADD COLUMN privacy_notice_version VARCHAR(32) NULL,
    ADD KEY ix_reservation_customer (est_id,tenant_customer_id),
    ADD CONSTRAINT fk_reservation_tenant_customer FOREIGN KEY (est_id,tenant_customer_id)
        REFERENCES tenant_customer(est_id,id);

ALTER TABLE ticket
    ADD COLUMN tenant_customer_id BINARY(16) NULL,
    ADD COLUMN visit_comments VARCHAR(500) NULL,
    ADD COLUMN privacy_notice_version VARCHAR(32) NULL,
    ADD KEY ix_ticket_customer (est_id,tenant_customer_id),
    ADD CONSTRAINT fk_ticket_tenant_customer FOREIGN KEY (est_id,tenant_customer_id)
        REFERENCES tenant_customer(est_id,id);
