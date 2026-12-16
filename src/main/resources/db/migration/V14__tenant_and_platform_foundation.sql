-- PROPOSED — NOT APPROVED FOR EXECUTION.
-- Source basis: V1 establishment/service/staff tables; V2 case-sensitive code;
-- V3 session_service/window inventory; owner-approved SA-D11..20.
-- Requires successful preflight and an owner-approved explicit legacy-establishment
-- mapping. Do not infer lifecycle/entitlement state by setting a default.

CREATE TABLE platform_admin_account (
    id BINARY(16) NOT NULL PRIMARY KEY,
    username VARCHAR(100) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    auth_version BIGINT UNSIGNED NOT NULL DEFAULT 0,
    created_at DATETIME(6) NOT NULL,
    UNIQUE KEY uq_platform_admin_username (username),
    CHECK (enabled IN (0,1))
) ENGINE=InnoDB;

CREATE TABLE platform_audit (
    id BINARY(16) NOT NULL PRIMARY KEY,
    actor_id BINARY(16) NOT NULL,
    action VARCHAR(48) NOT NULL,
    target_kind VARCHAR(48) NOT NULL,
    target_id BINARY(16) NOT NULL,
    reason VARCHAR(48) NOT NULL,
    safe_attributes JSON NOT NULL,
    recorded_at DATETIME(6) NOT NULL,
    correlation_id BINARY(16) NOT NULL,
    operation_id BINARY(16),
    FOREIGN KEY (actor_id) REFERENCES platform_admin_account(id),
    UNIQUE KEY uq_platform_audit_operation (actor_id, action, operation_id),
    INDEX ix_platform_audit_time (recorded_at, id),
    INDEX ix_platform_audit_target (target_kind, target_id, recorded_at)
) ENGINE=InnoDB;

ALTER TABLE establishment
    ADD COLUMN tenant_slug VARCHAR(63) CHARACTER SET ascii COLLATE ascii_bin NULL,
    ADD COLUMN lifecycle_state VARCHAR(16) NULL,
    ADD COLUMN first_activated_at DATETIME(6) NULL,
    ADD COLUMN manual_entitlement_state VARCHAR(16) NULL,
    ADD UNIQUE KEY uq_establishment_tenant_slug (tenant_slug),
    ADD UNIQUE KEY uq_establishment_id_slug (id, tenant_slug),
    ADD CONSTRAINT chk_establishment_lifecycle
        CHECK (lifecycle_state IS NULL OR lifecycle_state IN ('DRAFT','ACTIVE','SUSPENDED')),
    ADD CONSTRAINT chk_establishment_entitlement
        CHECK (manual_entitlement_state IS NULL OR manual_entitlement_state IN ('INACTIVE','ACTIVE')),
    ADD CONSTRAINT chk_establishment_tenant_slug CHECK (tenant_slug IS NULL OR (
        CHAR_LENGTH(tenant_slug) BETWEEN 3 AND 63
        AND tenant_slug REGEXP '^[a-z0-9]+(-[a-z0-9]+)*$'
        AND tenant_slug NOT IN ('api','platform','assets','static','staff','admin','actuator',
            'swagger-ui','v3','error','login','logout','t','book','booking','visits','my-visits',
            'access','contact','features','industries','clients','demo','demo-portal','health')));

ALTER TABLE session_service
    ADD COLUMN arrival_window_minutes INT UNSIGNED NULL,
    ADD CONSTRAINT chk_session_service_arrival_window
        CHECK (arrival_window_minutes IS NULL OR arrival_window_minutes BETWEEN 1 AND 240);

-- Derive only from complete, uniform, positive whole-minute inventory intervals.
-- Any missing/mixed/fractional/out-of-range configuration remains NULL and is
-- rejected by chk_session_service_mode_window below; never choose MIN as a fallback.
UPDATE session_service ss
LEFT JOIN (
    SELECT session_service_id, COUNT(*) AS inventory_count,
           MIN(TIMESTAMPDIFF(MICROSECOND,slot_start,slot_end)) AS min_micros,
           MAX(TIMESTAMPDIFF(MICROSECOND,slot_start,slot_end)) AS max_micros,
           SUM(CASE WHEN slot_end<=slot_start
                     OR MOD(TIMESTAMPDIFF(MICROSECOND,slot_start,slot_end),60000000)<>0
                     OR TIMESTAMPDIFF(MICROSECOND,slot_start,slot_end) NOT BETWEEN 60000000 AND 14400000000
                    THEN 1 ELSE 0 END) AS invalid_intervals
    FROM booking_inventory GROUP BY session_service_id
) inv ON inv.session_service_id=ss.id
SET ss.arrival_window_minutes = CASE
    WHEN inv.inventory_count>0 AND inv.invalid_intervals=0 AND inv.min_micros=inv.max_micros
      THEN inv.min_micros DIV 60000000
    ELSE NULL END
WHERE ss.mode='TIME_WINDOW_BASED';

ALTER TABLE session_service
    ADD CONSTRAINT chk_session_service_mode_window
        CHECK ((mode='TIME_WINDOW_BASED' AND arrival_window_minutes IS NOT NULL)
            OR (mode='SEQUENCE_BASED' AND arrival_window_minutes IS NULL));

CREATE TABLE tenant_permission_ceiling (
    est_id BINARY(16) NOT NULL,
    permission_code VARCHAR(48) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    changed_by BINARY(16) NOT NULL,
    changed_at DATETIME(6) NOT NULL,
    PRIMARY KEY (est_id, permission_code),
    FOREIGN KEY (est_id) REFERENCES establishment(id),
    FOREIGN KEY (changed_by) REFERENCES platform_admin_account(id),
    CHECK (permission_code IN (
        'BUSINESS_PROFILE_MANAGE','PORTAL_BRANDING_MANAGE','SERVICES_MANAGE',
        'SERVICE_DURATION_MANAGE','SESSIONS_MANAGE','ARRIVAL_WINDOW_POLICY_MANAGE',
        'BOOKING_MODE_MANAGE','CAPACITY_MANAGE','COUNTERS_MANAGE',
        'COUNTER_SERVICE_COMPATIBILITY_MANAGE','STAFF_ACCOUNTS_MANAGE',
        'STAFF_ROLE_ASSIGN','SCHEDULING_POLICY_MANAGE','OPERATIONAL_REPORTS_VIEW',
        'TENANT_AUDIT_VIEW'))
) ENGINE=InnoDB;

CREATE TABLE featured_client_profile (
    est_id BINARY(16) NOT NULL PRIMARY KEY,
    industry VARCHAR(48) NOT NULL,
    public_description VARCHAR(280) NOT NULL,
    public_website VARCHAR(2048),
    publication_consent_at DATETIME(6),
    consent_reference VARCHAR(160),
    publication_state VARCHAR(16) NOT NULL DEFAULT 'UNPUBLISHED',
    display_order INT NOT NULL DEFAULT 0,
    published_by BINARY(16),
    published_at DATETIME(6),
    FOREIGN KEY (est_id) REFERENCES establishment(id),
    FOREIGN KEY (published_by) REFERENCES platform_admin_account(id),
    CHECK (publication_state IN ('UNPUBLISHED','PUBLISHED')),
    CHECK (publication_state<>'PUBLISHED' OR (published_at IS NOT NULL AND published_by IS NOT NULL
        AND publication_consent_at IS NOT NULL
        AND consent_reference IS NOT NULL AND CHAR_LENGTH(TRIM(consent_reference))>0)),
    CHECK (public_website IS NULL OR public_website LIKE 'https://%')
) ENGINE=InnoDB;

-- tenant_permission_grant is added in V16 after staff_role/staff_account tenant
-- scope is backfilled and validated. Platform bootstrap inserts no credentials;
-- the protected configuration bootstrap is a separate audited application action.
