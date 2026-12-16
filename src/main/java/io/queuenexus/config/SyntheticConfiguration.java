package io.queuenexus.config;

import io.queuenexus.shared.BinaryUuid;
import java.time.ZoneId;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SyntheticConfiguration {
    private final JdbcTemplate jdbc;

    SyntheticConfiguration(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public UUID seed(ZoneId zone) {
        UUID establishment = UUID.fromString("6714aca1-fa01-4d7f-9ce9-cc5000000001");
        byte[] key = BinaryUuid.bytes(establishment);
        boolean exists = Boolean.TRUE.equals(jdbc.queryForObject(
                "SELECT EXISTS(SELECT 1 FROM establishment WHERE id = ?)", Boolean.class, key));
        if (!exists) {
            jdbc.update("""
                    INSERT INTO establishment (id, code, name, zone, policy, tenant_slug, lifecycle_state,
                        manual_entitlement_state, first_activated_at)
                    VALUES (?, 'demo', 'Synthetic Diagnostic Centre', ?, 'ARRIVAL_AWARE_FAIR',
                        'citycare-diagnostics', 'ACTIVE', 'ACTIVE', CURRENT_TIMESTAMP(6))
                    """, key, zone.getId());
            jdbc.update("INSERT INTO est_coordination (est_id) VALUES (?)", key);
        }
        jdbc.queryForObject("SELECT est_id FROM est_coordination WHERE est_id = ? FOR UPDATE", byte[].class, key);
        if (Long.valueOf(0).equals(jdbc.queryForObject(
                "SELECT config_version FROM establishment WHERE id = ?", Long.class, key))) {
            addService(jdbc, key, "REGISTRATION", "General Registration", 5);
            addService(jdbc, key, "COLLECTION", "Blood Sample Collection", 10);
            addCounter(jdbc, key, "C1", "Counter C1");
            addCounter(jdbc, key, "C2", "Counter C2");
            addCapability(jdbc, key, "C1", "REGISTRATION");
            addCapability(jdbc, key, "C1", "COLLECTION");
            addCapability(jdbc, key, "C2", "REGISTRATION");
            jdbc.update("UPDATE establishment SET config_version = 1 WHERE id = ?", key);
        }
        return establishment;
    }

    private static void addService(JdbcTemplate jdbc, byte[] establishment, String code, String label, int minutes) {
        jdbc.update("""
                INSERT INTO service (id, est_id, code, label, duration_minutes) VALUES (?, ?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE id = id
                """, BinaryUuid.bytes(UUID.randomUUID()), establishment, code, label, minutes);
    }

    private static void addCounter(JdbcTemplate jdbc, byte[] establishment, String code, String label) {
        jdbc.update("""
                INSERT INTO counter (id, est_id, code, label) VALUES (?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE id = id
                """, BinaryUuid.bytes(UUID.randomUUID()), establishment, code, label);
    }

    private static void addCapability(JdbcTemplate jdbc, byte[] establishment, String counter, String service) {
        jdbc.update("""
                INSERT INTO counter_service (est_id, counter_id, service_id)
                SELECT c.est_id, c.id, s.id FROM counter c JOIN service s ON s.est_id = c.est_id
                WHERE c.est_id = ? AND c.code = ? AND s.code = ?
                ON DUPLICATE KEY UPDATE counter_id = counter_service.counter_id
                """, establishment, counter, service);
    }
}
