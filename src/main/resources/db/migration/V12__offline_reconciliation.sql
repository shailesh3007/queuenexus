CREATE TABLE reconciliation_incident (
    id BINARY(16) NOT NULL PRIMARY KEY,
    est_id BINARY(16) NOT NULL,
    reason VARCHAR(48) NOT NULL,
    opened_at DATETIME(6) NOT NULL,
    opened_by BINARY(16) NOT NULL,
    resolved_at DATETIME(6),
    resolved_by BINARY(16),
    active_est_id BINARY(16) GENERATED ALWAYS AS (IF(resolved_at IS NULL,est_id,NULL)) STORED,
    UNIQUE KEY uq_active_incident (active_est_id),
    UNIQUE KEY uq_incident_scope (est_id,id),
    FOREIGN KEY (est_id) REFERENCES establishment(id),
    CHECK ((resolved_at IS NULL AND resolved_by IS NULL)
        OR (resolved_at IS NOT NULL AND resolved_by IS NOT NULL AND resolved_at>=opened_at))
) ENGINE=InnoDB;

CREATE TABLE offline_observation (
    id BINARY(16) NOT NULL PRIMARY KEY,
    est_id BINARY(16) NOT NULL,
    incident_id BINARY(16) NOT NULL,
    offline_reference VARCHAR(40) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    ticket_id BINARY(16),
    counter_id BINARY(16),
    assignment_id BINARY(16),
    observed_at DATETIME(6) NOT NULL,
    recorded_at DATETIME(6) NOT NULL,
    actor_id BINARY(16) NOT NULL,
    outcome VARCHAR(24) NOT NULL,
    reason VARCHAR(48) NOT NULL,
    resolves_id BINARY(16),
    UNIQUE KEY uq_offline_reference (est_id,offline_reference),
    UNIQUE KEY uq_observation_scope (incident_id,id),
    UNIQUE KEY uq_observation_resolution (resolves_id),
    FOREIGN KEY (est_id,incident_id) REFERENCES reconciliation_incident(est_id,id),
    FOREIGN KEY (est_id,ticket_id) REFERENCES ticket(est_id,id),
    FOREIGN KEY (est_id,counter_id) REFERENCES counter(est_id,id),
    FOREIGN KEY (assignment_id) REFERENCES assignment(id),
    FOREIGN KEY (incident_id,resolves_id) REFERENCES offline_observation(incident_id,id),
    INDEX ix_observation_incident (incident_id,recorded_at,id),
    CHECK (observed_at<=recorded_at),
    CHECK (outcome IN ('COMPLETED','WAITING','STARTED','INTERRUPTED','OFFLINE_COMPLETED','OFFLINE_NOT_COMPLETED','CONFLICT','CONFLICT_CLEARED')),
    CHECK (resolves_id IS NULL OR (resolves_id<>id
        AND outcome IN ('COMPLETED','WAITING','INTERRUPTED','OFFLINE_COMPLETED','OFFLINE_NOT_COMPLETED','CONFLICT_CLEARED')))
) ENGINE=InnoDB;
