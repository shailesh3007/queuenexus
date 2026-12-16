-- PROPOSED — NOT APPROVED FOR EXECUTION.
-- Precondition: owner-signed per-establishment mapping is loaded and verified;
-- zero NULL/invalid states and slug collisions; V15/V16 passed on restored copy.
-- This transition makes the service fail closed if a tenant lacks lifecycle state.

-- Required Flyway placeholders are validated by the controlled launcher before
-- Flyway starts. FRESH skips mapping; LEGACY_UPGRADE maps the single existing row.
-- Check source and mapped state explicitly before finalizing the schema.
CREATE TEMPORARY TABLE qn_saas_migration_input_gate (
    valid TINYINT NOT NULL,
    CONSTRAINT chk_qn_saas_migration_input_gate CHECK (valid=1)
);
INSERT INTO qn_saas_migration_input_gate(valid)
SELECT CASE '${saas_bootstrap_mode}'
    WHEN 'FRESH' THEN COUNT(*)=0
    WHEN 'LEGACY_UPGRADE' THEN COUNT(*)=1 AND SUM(
        id=UUID_TO_BIN('${saas_legacy_establishment_uuid}',0)
        AND CAST(code AS BINARY)=CAST('${saas_legacy_establishment_code}' AS BINARY)
    )=1
    ELSE 0 END
FROM establishment;

UPDATE establishment
SET tenant_slug='${saas_legacy_slug}',
    lifecycle_state='${saas_legacy_lifecycle}',
    first_activated_at=IF('${saas_legacy_lifecycle}'='ACTIVE',CURRENT_TIMESTAMP(6),NULL),
    manual_entitlement_state='${saas_legacy_entitlement}'
WHERE '${saas_bootstrap_mode}'='LEGACY_UPGRADE'
  AND id=UUID_TO_BIN('${saas_legacy_establishment_uuid}',0)
  AND CAST(code AS BINARY)=CAST('${saas_legacy_establishment_code}' AS BINARY);

INSERT INTO qn_saas_migration_input_gate(valid)
SELECT CASE '${saas_bootstrap_mode}'
    WHEN 'FRESH' THEN COUNT(*)=0
    WHEN 'LEGACY_UPGRADE' THEN COUNT(*)=1 AND SUM(
        id=UUID_TO_BIN('${saas_legacy_establishment_uuid}',0)
        AND CAST(code AS BINARY)=CAST('${saas_legacy_establishment_code}' AS BINARY)
        AND tenant_slug='${saas_legacy_slug}'
        AND lifecycle_state='${saas_legacy_lifecycle}'
        AND manual_entitlement_state='${saas_legacy_entitlement}'
        AND first_activated_at IS NOT NULL
    )=1
    ELSE 0 END
FROM establishment;
DROP TEMPORARY TABLE qn_saas_migration_input_gate;

ALTER TABLE establishment
    MODIFY tenant_slug VARCHAR(63) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    MODIFY lifecycle_state VARCHAR(16) NOT NULL,
    MODIFY manual_entitlement_state VARCHAR(16) NOT NULL,
    ADD CONSTRAINT chk_establishment_active_entitlement
        CHECK (lifecycle_state<>'ACTIVE' OR manual_entitlement_state='ACTIVE'),
    ADD CONSTRAINT chk_establishment_active_timestamp
        CHECK (lifecycle_state<>'ACTIVE' OR first_activated_at IS NOT NULL);

-- `duration_minutes` already means expected service duration on both service and
-- session_service (V1/V3); do not duplicate it. This new value is the generated
-- arrival interval only. Existing TIME_WINDOW_BASED values were derived from
-- inventory in V14; SEQUENCE_BASED is NULL and does not use an arrival window.
-- Confirmed rows keep their immutable booking_inventory slot_start/slot_end.

-- MySQL enforces the static ACTIVE => ACTIVE-entitlement invariant above. The
-- application still authorizes lifecycle transitions and enforces the SA-D13
-- operation-by-state matrix; a CHECK cannot authorize who made a transition.
