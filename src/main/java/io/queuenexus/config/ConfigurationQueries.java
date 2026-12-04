package io.queuenexus.config;

import io.queuenexus.shared.BinaryUuid;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class ConfigurationQueries {
    public record Capability(String counter, String service) { }

    private final JdbcTemplate jdbc;

    ConfigurationQueries(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Capability> capabilities(UUID establishmentId) {
        return jdbc.query("""
                SELECT c.code, s.label FROM counter_service cs
                JOIN counter c ON c.id = cs.counter_id
                JOIN service s ON s.id = cs.service_id
                WHERE cs.est_id = ? AND s.enabled = TRUE ORDER BY c.code, s.code
                """, (rs, row) -> new Capability(rs.getString(1), rs.getString(2)),
                BinaryUuid.bytes(establishmentId));
    }
}
