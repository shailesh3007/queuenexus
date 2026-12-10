package io.queuenexus.reliability;

import static io.queuenexus.shared.BinaryUuid.bytes;

import io.queuenexus.shared.BusinessProblem;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class ReconciliationGate {
    private final JdbcTemplate jdbc;
    private final Instant startup;
    private final boolean requireDeclaration;

    ReconciliationGate(JdbcTemplate jdbc, Clock clock,
                       @Value("${QUEUENEXUS_RECOVERY_REQUIRE_DECLARATION:false}") boolean requireDeclaration) {
        this.jdbc = jdbc;
        this.startup = clock.instant().truncatedTo(ChronoUnit.MICROS);
        this.requireDeclaration = requireDeclaration;
    }

    public boolean held(UUID establishment) {
        return Boolean.TRUE.equals(jdbc.queryForObject("""
                SELECT EXISTS(SELECT 1 FROM reconciliation_incident WHERE active_est_id=?)
                """, Boolean.class, bytes(establishment)));
    }

    public boolean awaitingDeclaration(UUID establishment) {
        return requireDeclaration && !Boolean.TRUE.equals(jdbc.queryForObject("""
                SELECT EXISTS(SELECT 1 FROM reconciliation_incident
                    WHERE est_id=? AND (opened_at>=? OR resolved_at>=?))
                """, Boolean.class, bytes(establishment), Timestamp.from(startup), Timestamp.from(startup)));
    }

    public boolean blocked(UUID establishment) {
        return held(establishment) || awaitingDeclaration(establishment);
    }

    public void requireAvailable(UUID establishment) {
        if (blocked(establishment)) {
            throw BusinessProblem.conflict("RECONCILIATION_REQUIRED", "Normal operations are suspended pending supervisor reconciliation.");
        }
    }
}
