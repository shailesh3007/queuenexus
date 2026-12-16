-- PROPOSED — NOT APPROVED FOR EXECUTION.
-- PROPOSED — NOT APPROVED FOR EXECUTION. Run only after V13 preflight passes.
-- Source-child ownership is derived from authoritative existing parent relationships.
-- Credentials use an explicit exactly-one-parent CASE, never COALESCE.
-- This is a staged nullable-column/backfill step; do not expose app traffic while
-- any tenant scope is NULL. MySQL DDL commits implicitly; see recovery protocol.

ALTER TABLE staff_role ADD COLUMN est_id BINARY(16) NULL;
ALTER TABLE staffed_interval ADD COLUMN est_id BINARY(16) NULL;
ALTER TABLE session_service ADD COLUMN est_id BINARY(16) NULL;
ALTER TABLE booking_inventory ADD COLUMN est_id BINARY(16) NULL;
ALTER TABLE quota_movement ADD COLUMN est_id BINARY(16) NULL;
ALTER TABLE customer_credential ADD COLUMN est_id BINARY(16) NULL;
ALTER TABLE context_grant ADD COLUMN est_id BINARY(16) NULL;
ALTER TABLE claim_attempt ADD COLUMN est_id BINARY(16) NULL;
ALTER TABLE credential_delivery ADD COLUMN est_id BINARY(16) NULL;
ALTER TABLE credential_delivery_grant ADD COLUMN est_id BINARY(16) NULL;

UPDATE staff_role r JOIN staff_account a ON a.id=r.staff_id SET r.est_id=a.est_id;
UPDATE staffed_interval i JOIN operating_session s ON s.id=i.session_id SET i.est_id=s.est_id;
UPDATE session_service x JOIN operating_session s ON s.id=x.session_id SET x.est_id=s.est_id;
UPDATE booking_inventory i JOIN session_service x ON x.id=i.session_service_id SET i.est_id=x.est_id;
UPDATE quota_movement q JOIN reservation r ON r.id=q.reservation_id SET q.est_id=r.est_id;
UPDATE customer_credential c
LEFT JOIN reservation r ON r.id=c.reservation_id
LEFT JOIN ticket t ON t.id=c.ticket_id
SET c.est_id=CASE WHEN r.id IS NOT NULL AND t.id IS NULL THEN r.est_id WHEN t.id IS NOT NULL AND r.id IS NULL THEN t.est_id ELSE NULL END;
UPDATE context_grant g JOIN anonymous_context c ON c.id=g.context_id SET g.est_id=c.est_id;
UPDATE claim_attempt a JOIN reservation r ON r.id=a.reservation_id SET a.est_id=r.est_id;
UPDATE credential_delivery d JOIN operation_outcome o ON o.id=d.outcome_id SET d.est_id=o.est_id;
UPDATE credential_delivery_grant g
JOIN credential_delivery d ON d.outcome_id=g.outcome_id
JOIN customer_credential c ON c.id=g.credential_id
SET g.est_id=d.est_id;

-- This explicit CASE deliberately returns NULL when the credential has zero or
-- multiple parent targets; the V15 NOT-NULL/fail-closed gate must reject it.
-- credential_delivery_grant scope is copied from its delivery only after preflight
-- proves its referenced credential belongs to that same outcome/establishment.
-- Re-run the complete corrected preflight; stop on any NULL or mismatch before V16.
