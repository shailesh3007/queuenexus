-- Preserve existing staff-origin grants while recording platform-origin grants truthfully.
ALTER TABLE tenant_permission_grant
    DROP FOREIGN KEY tenant_permission_grant_ibfk_2,
    MODIFY granted_by_staff_id BINARY(16) NULL,
    ADD COLUMN granted_by_platform_admin_id BINARY(16) NULL,
    ADD INDEX ix_tenant_grant_platform_actor (granted_by_platform_admin_id),
    ADD CONSTRAINT fk_tenant_grant_staff_actor FOREIGN KEY (est_id, granted_by_staff_id)
        REFERENCES staff_account(est_id, id),
    ADD CONSTRAINT fk_tenant_grant_platform_actor FOREIGN KEY (granted_by_platform_admin_id)
        REFERENCES platform_admin_account(id),
    ADD CONSTRAINT chk_tenant_grant_one_actor CHECK (
        (granted_by_staff_id IS NOT NULL AND granted_by_platform_admin_id IS NULL) OR
        (granted_by_staff_id IS NULL AND granted_by_platform_admin_id IS NOT NULL)
    );

CREATE TABLE platform_operation_outcome (
    id BINARY(16) NOT NULL PRIMARY KEY,
    actor_id BINARY(16) NOT NULL,
    operation VARCHAR(48) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    client_key BINARY(16) NOT NULL,
    fingerprint BINARY(32) NOT NULL,
    fingerprint_key_id VARCHAR(48) CHARACTER SET ascii COLLATE ascii_bin NULL,
    target_kind VARCHAR(48) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    target_id BINARY(16) NOT NULL,
    safe_result JSON NOT NULL,
    http_status INT NOT NULL,
    committed_at DATETIME(6) NOT NULL,
    expires_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_platform_outcome_actor FOREIGN KEY (actor_id) REFERENCES platform_admin_account(id),
    UNIQUE KEY uq_platform_outcome_actor_operation_key (actor_id, operation, client_key),
    INDEX ix_platform_outcome_expiry (expires_at, id),
    CONSTRAINT chk_platform_outcome_operation CHECK (operation REGEXP '^[A-Z0-9_]{1,48}$'),
    CONSTRAINT chk_platform_outcome_key_id CHECK (fingerprint_key_id IS NULL OR fingerprint_key_id REGEXP '^[A-Za-z0-9_-]{1,48}$'),
    CONSTRAINT chk_platform_outcome_admin_key CHECK (operation <> 'CLIENT_ADMIN_CREATE' OR fingerprint_key_id IS NOT NULL),
    CONSTRAINT chk_platform_outcome_status CHECK (http_status BETWEEN 200 AND 299),
    CONSTRAINT chk_platform_outcome_expiry CHECK (expires_at > committed_at)
) ENGINE=InnoDB;

ALTER TABLE establishment
    ADD COLUMN brand_primary_color CHAR(7) CHARACTER SET ascii COLLATE ascii_bin NULL,
    ADD COLUMN brand_accent_color CHAR(7) CHARACTER SET ascii COLLATE ascii_bin NULL,
    ADD CONSTRAINT chk_establishment_brand_primary CHECK (brand_primary_color IS NULL OR brand_primary_color REGEXP '^#[0-9A-F]{6}$'),
    ADD CONSTRAINT chk_establishment_brand_accent CHECK (brand_accent_color IS NULL OR brand_accent_color REGEXP '^#[0-9A-F]{6}$');
