package io.queuenexus.reliability;

import static io.queuenexus.shared.BinaryUuid.bytes;
import static io.queuenexus.shared.BinaryUuid.fromBytes;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.queuenexus.shared.BusinessProblem;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class CommandRecords {
    public record Actor(UUID establishment, UUID id, String kind, String role) { }
    public record Outcome(UUID id, UUID target, byte[] fingerprint, String safeResult, int status) { }

    private final JdbcTemplate jdbc;
    private final ObjectMapper json;
    private final Duration retention;

    public CommandRecords(JdbcTemplate jdbc, ObjectMapper json,
            @Value("${queuenexus.booking.outcome-retention:30d}") Duration retention) {
        if (retention.isNegative() || retention.isZero()) {
            throw new IllegalArgumentException("Outcome retention must be positive");
        }
        this.jdbc = jdbc;
        this.json = json;
        this.retention = retention;
    }

    public Optional<Outcome> find(Actor actor, String operation, UUID key) {
        return jdbc.query("""
                SELECT id,target_id,fingerprint,safe_result,http_status FROM operation_outcome
                WHERE est_id=? AND actor_kind=? AND actor_id=? AND operation=? AND client_key=?
                FOR UPDATE
                """, (rs, row) -> new Outcome(fromBytes(rs.getBytes(1)), fromBytes(rs.getBytes(2)),
                rs.getBytes(3), rs.getString(4), rs.getInt(5)), bytes(actor.establishment()), actor.kind(),
                bytes(actor.id()), operation, bytes(key)).stream().findFirst();
    }

    public boolean retained(Actor actor, String operation, UUID key) {
        return Boolean.TRUE.equals(jdbc.queryForObject("""
                SELECT EXISTS(SELECT 1 FROM operation_outcome
                WHERE est_id=? AND actor_kind=? AND actor_id=? AND operation=? AND client_key=?)
                """, Boolean.class, bytes(actor.establishment()), actor.kind(), bytes(actor.id()),
                operation, bytes(key)));
    }

    public void write(Actor actor, String operation, UUID key, Outcome outcome, Instant now) {
        jdbc.update("""
                INSERT INTO operation_outcome (id,est_id,actor_kind,actor_id,operation,client_key,fingerprint,
                    target_id,safe_result,http_status,committed_at,expires_at)
                VALUES (?,?,?,?,?,?,?,?,?,?,?,?)
                """, bytes(outcome.id()), bytes(actor.establishment()), actor.kind(), bytes(actor.id()),
                operation, bytes(key), outcome.fingerprint(), bytes(outcome.target()), outcome.safeResult(),
                outcome.status(), Timestamp.from(now), Timestamp.from(now.plus(retention)));
    }

    public void audit(Actor actor, String operation, UUID outcome, UUID target, String reason, String bookingStatus, Instant now) {
        audit(actor, operation, outcome, "RESERVATION", target, reason,
                java.util.Map.of("bookingStatus", bookingStatus), now);
    }

    public void audit(Actor actor, String operation, UUID outcome, String targetKind, UUID target, String reason,
                      java.util.Map<String, ?> safeAttributes, Instant now) {
        audit(actor, operation, outcome, targetKind, target, reason, safeAttributes, now, null);
    }

    public void audit(Actor actor, String operation, UUID outcome, String targetKind, UUID target, String reason,
                      java.util.Map<String, ?> safeAttributes, Instant now, Instant observed) {
        jdbc.update("""
                INSERT INTO business_audit (id,est_id,actor_kind,actor_id,actor_role,action,target_kind,
                    target_id,reason,safe_attributes,recorded_at,observed_at,correlation_id,operation_id)
                VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)
                """, bytes(UUID.randomUUID()), bytes(actor.establishment()), actor.kind(), bytes(actor.id()),
                actor.role(), operation, targetKind, bytes(target), reason, serialize(safeAttributes), Timestamp.from(now),
                observed == null ? null : Timestamp.from(observed), bytes(UUID.randomUUID()), bytes(outcome));
    }

    public String serialize(Object value) {
        try {
            return json.writeValueAsString(value);
        } catch (JsonProcessingException failure) {
            throw new IllegalStateException("Could not encode command result", failure);
        }
    }

    public <T> T deserialize(String value, Class<T> type) {
        try {
            return json.readValue(value, type);
        } catch (JsonProcessingException failure) {
            throw new IllegalStateException("Could not decode command result", failure);
        }
    }

    public byte[] fingerprint(Object request) {
        return digest(serialize(request).getBytes(StandardCharsets.UTF_8));
    }

    public static void requireSame(Outcome outcome, byte[] fingerprint) {
        if (!MessageDigest.isEqual(outcome.fingerprint(), fingerprint)) {
            throw BusinessProblem.conflict("IDEMPOTENCY_KEY_CONFLICT", "The operation key was used for a different request.");
        }
    }

    public static byte[] digest(byte[] value) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(value);
        } catch (NoSuchAlgorithmException failure) {
            throw new IllegalStateException("SHA-256 is unavailable", failure);
        }
    }
}
