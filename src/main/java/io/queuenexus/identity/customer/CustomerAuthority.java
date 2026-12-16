package io.queuenexus.identity.customer;

import static io.queuenexus.shared.BinaryUuid.bytes;
import static io.queuenexus.shared.BinaryUuid.fromBytes;

import io.queuenexus.identity.customer.CredentialDelivery.Credentials;
import io.queuenexus.identity.customer.CredentialDelivery.Grant;
import io.queuenexus.reliability.CommandRecords;
import io.queuenexus.shared.BusinessProblem;
import java.security.SecureRandom;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class CustomerAuthority {
    public enum Scope { VIEW, MANAGE }

    public record Context(UUID id, String cookie, Instant expiresAt) {
        @Override public String toString() { return "Context[private]"; }
    }

    private static final Duration CONTEXT_LIFETIME = Duration.ofDays(30);
    private static final SecureRandom RANDOM = new SecureRandom();
    private final JdbcTemplate jdbc;

    private final Duration trackingRetention;

    public CustomerAuthority(JdbcTemplate jdbc, @Value("${queuenexus.retention.tracking:7d}") Duration trackingRetention) {
        this.jdbc = jdbc;
        if (trackingRetention.isZero() || trackingRetention.isNegative()) {
            throw new IllegalArgumentException("Tracking retention must be positive");
        }
        this.trackingRetention = trackingRetention;
    }

    private Timestamp trackingCutoff(Instant now) {
        return Timestamp.from(now.minus(trackingRetention));
    }

    public Context establish(UUID establishment, String cookie, Instant now) {
        Optional<Context> context = find(establishment, cookie, now);
        if (context.isPresent()) {
            return context.get();
        }
        UUID id = UUID.randomUUID();
        String secret = secret();
        Instant expiry = now.plus(CONTEXT_LIFETIME);
        jdbc.update("INSERT INTO anonymous_context (id,est_id,cookie_digest,issued_at,expires_at) VALUES (?,?,?,?,?)",
                bytes(id), bytes(establishment), digest(secret), Timestamp.from(now), Timestamp.from(expiry));
        return new Context(id, secret, expiry);
    }

    public Context require(UUID establishment, String cookie, Instant now) {
        return find(establishment, cookie, now).orElseThrow(() ->
                new BusinessProblem(401, "AUTHENTICATION_REQUIRED", "A current customer context is required."));
    }

    private Optional<Context> find(UUID establishment, String cookie, Instant now) {
        byte[] digest = digest(cookie);
        if (digest == null) {
            return Optional.empty();
        }
        return jdbc.query("""
                SELECT id, expires_at FROM anonymous_context WHERE est_id=? AND cookie_digest=?
                 AND revoked_at IS NULL AND expires_at>?
                """, (rs,row) -> new Context(fromBytes(rs.getBytes(1)), cookie, rs.getTimestamp(2).toInstant()),
                bytes(establishment), digest, Timestamp.from(now)).stream().findFirst();
    }

    public Credentials issue(UUID establishment, UUID reservation, UUID context, Instant now) {
        return new Credentials(List.of(issue(establishment, reservation, context, Scope.VIEW, now),
                issue(establishment, reservation, context, Scope.MANAGE, now)));
    }

    public Grant issue(UUID establishment, UUID reservation, UUID context, Scope scope, Instant now) {
        UUID credential = UUID.randomUUID();
        String secret = secret();
        jdbc.update("""
                INSERT INTO customer_credential (est_id,id,reservation_id,authority,secret_digest,created_at)
                VALUES (?,?,?,?,?,?)
                """, bytes(establishment), bytes(credential), bytes(reservation), scope.name(), digest(secret), Timestamp.from(now));
        if (context != null) {
            bind(establishment, context, credential, now);
        }
        return new Grant(credential, scope.name(), secret);
    }

    public record Access(Scope scope, UUID bookingId, UUID ticketId) { }

    public Access exchange(UUID establishment, UUID context, String supplied, Scope scope, Instant now) {
        byte[] hash = digest(supplied);
        if (hash == null) {
            throw BusinessProblem.missing();
        }
        record Match(UUID credential, UUID booking, UUID ticket) { }
        Match match = jdbc.query("""
                SELECT c.id,c.reservation_id,c.ticket_id FROM customer_credential c
                LEFT JOIN reservation r ON r.id=c.reservation_id AND r.est_id=c.est_id LEFT JOIN ticket t ON t.id=c.ticket_id AND t.est_id=c.est_id
                WHERE c.est_id=? AND c.secret_digest=? AND c.authority=? AND c.revoked_at IS NULL
                  AND ((r.id IS NOT NULL AND (r.status='CLAIMED'
                    OR COALESCE(r.terminal_at,r.claim_deadline)>?))
                    OR (t.id IS NOT NULL AND (t.terminal_at IS NULL OR t.terminal_at>?)))
                """, (rs,row) -> new Match(fromBytes(rs.getBytes(1)), optionalId(rs.getBytes(2)), optionalId(rs.getBytes(3))),
                bytes(establishment), hash, scope.name(),
                trackingCutoff(now), trackingCutoff(now)).stream().findFirst().orElseThrow(BusinessProblem::missing);
        bind(establishment, context, match.credential(), now);
        return new Access(scope, match.booking(), match.ticket());
    }

    private static UUID optionalId(byte[] id) { return id == null ? null : fromBytes(id); }

    private void bind(UUID establishment, UUID context, UUID credential, Instant now) {
        jdbc.update("""
                INSERT INTO context_grant (est_id,context_id,credential_id,bound_at) VALUES (?,?,?,?)
                ON DUPLICATE KEY UPDATE context_id=context_id
                """, bytes(establishment), bytes(context), bytes(credential), Timestamp.from(now));
    }

    public void authorize(UUID establishment, UUID context, UUID reservation, Scope scope, Instant now) {
        boolean granted = Boolean.TRUE.equals(jdbc.queryForObject("""
                SELECT EXISTS(SELECT 1 FROM context_grant g
                    JOIN customer_credential c ON c.id=g.credential_id AND c.est_id=g.est_id
                    JOIN reservation r ON r.id=c.reservation_id AND r.est_id=c.est_id
                    WHERE g.est_id=? AND g.context_id=? AND c.reservation_id=? AND c.revoked_at IS NULL
                      AND (c.authority=? OR c.authority='MANAGE')
                      AND (r.status='CLAIMED' OR COALESCE(r.terminal_at,r.claim_deadline)>?))
                """, Boolean.class, bytes(establishment), bytes(context), bytes(reservation), scope.name(), trackingCutoff(now)));
        if (!granted) {
            throw BusinessProblem.missing();
        }
    }

    public List<UUID> visibleReservations(UUID establishment, UUID context, Instant now) {
        return jdbc.query("""
                SELECT DISTINCT r.id,r.booked_at FROM context_grant g
                JOIN customer_credential c ON c.id=g.credential_id AND c.est_id=g.est_id
                JOIN reservation r ON r.id=c.reservation_id AND r.est_id=c.est_id
                WHERE g.context_id=? AND r.est_id=? AND c.revoked_at IS NULL
                  AND c.authority IN ('VIEW','MANAGE')
                  AND (r.status='CLAIMED' OR COALESCE(r.terminal_at,r.claim_deadline)>?)
                ORDER BY r.booked_at DESC,r.id DESC
                """, (rs,row) -> fromBytes(rs.getBytes(1)), bytes(context), bytes(establishment), trackingCutoff(now));
    }

    public record BoundCredential(UUID id, Scope scope) { }

    /** Verifies that a secret is bound to exactly one tenant visit. Revoked proof is allowed only for a bound replay. */
    public Scope verifyRecoveryProof(UUID establishment, String targetKind, UUID target, UUID credential,
                                     String secret, Instant now, boolean allowRevoked) {
        byte[] secretDigest = digest(secret);
        if (secretDigest == null) throw BusinessProblem.missing();
        String sql;
        Object[] args;
        if ("RESERVATION".equals(targetKind)) {
            sql = """
                SELECT c.authority,c.revoked_at,
                       (r.status='CLAIMED' OR COALESCE(r.terminal_at,r.claim_deadline)>?)
                FROM customer_credential c JOIN reservation r ON r.id=c.reservation_id AND r.est_id=c.est_id
                WHERE c.est_id=? AND c.id=? AND c.reservation_id=? AND c.ticket_id IS NULL AND c.secret_digest=?
                FOR UPDATE
                """;
            args = new Object[] { trackingCutoff(now), bytes(establishment), bytes(credential),
                    bytes(target), secretDigest };
        } else if ("TICKET".equals(targetKind)) {
            sql = """
                SELECT c.authority,c.revoked_at,(t.terminal_at IS NULL OR t.terminal_at>?)
                FROM customer_credential c JOIN ticket t ON t.id=c.ticket_id AND t.est_id=c.est_id
                WHERE c.est_id=? AND c.id=? AND c.ticket_id=? AND c.reservation_id IS NULL AND c.secret_digest=?
                FOR UPDATE
                """;
            args = new Object[] { trackingCutoff(now), bytes(establishment), bytes(credential),
                    bytes(target), secretDigest };
        } else {
            throw BusinessProblem.missing();
        }
        record Proof(Scope scope, boolean revoked, boolean withinRetention) { }
        Proof proof = jdbc.query(sql, (rs, row) -> new Proof(Scope.valueOf(rs.getString(1)),
                rs.getTimestamp(2) != null, rs.getBoolean(3)), args).stream().findFirst()
                .orElseThrow(BusinessProblem::missing);
        if (!allowRevoked && (proof.revoked() || !proof.withinRetention())) throw BusinessProblem.missing();
        return proof.scope();
    }

    /** Digest for an opaque high-entropy credential, used only as a non-reversible operation fingerprint field. */
    public byte[] recoveryProofDigest(String secret) {
        return digest(secret);
    }

    public List<BoundCredential> boundCredentials(UUID establishment, UUID context, UUID reservation, Instant now) {
        return jdbc.query("""
                SELECT c.id,c.authority FROM context_grant g JOIN customer_credential c ON c.id=g.credential_id AND c.est_id=g.est_id
                JOIN reservation r ON r.id=c.reservation_id AND r.est_id=c.est_id
                WHERE g.est_id=? AND g.context_id=? AND c.reservation_id=? AND c.revoked_at IS NULL
                  AND (r.status='CLAIMED' OR COALESCE(r.terminal_at,r.claim_deadline)>?)
                ORDER BY c.created_at DESC,c.id DESC
                """, (rs,row) -> new BoundCredential(fromBytes(rs.getBytes(1)),Scope.valueOf(rs.getString(2))),
                bytes(establishment), bytes(context), bytes(reservation), trackingCutoff(now));
    }

    public Credentials issueTicketView(UUID establishment, UUID ticket, Instant now) {
        UUID credential = UUID.randomUUID();
        String secret = secret();
        jdbc.update("""
                INSERT INTO customer_credential (est_id,id,ticket_id,authority,secret_digest,created_at)
                VALUES (?,?,?,'VIEW',?,?)
                """, bytes(establishment), bytes(credential), bytes(ticket), digest(secret), Timestamp.from(now));
        return new Credentials(List.of(new Grant(credential, Scope.VIEW.name(), secret)));
    }

    public void authorizeTicket(UUID establishment, UUID context, UUID ticket, UUID reservation, Instant now) {
        if (reservation != null) {
            authorize(establishment, context, reservation, Scope.VIEW, now);
            return;
        }
        if (!Boolean.TRUE.equals(jdbc.queryForObject("""
                SELECT EXISTS(SELECT 1 FROM context_grant g JOIN customer_credential c ON c.id=g.credential_id AND c.est_id=g.est_id
                    JOIN ticket t ON t.id=c.ticket_id AND t.est_id=c.est_id WHERE g.est_id=? AND g.context_id=? AND t.id=?
                    AND c.revoked_at IS NULL AND (t.terminal_at IS NULL OR t.terminal_at>?))
                """, Boolean.class, bytes(establishment), bytes(context), bytes(ticket), trackingCutoff(now)))) {
            throw BusinessProblem.missing();
        }
    }

    public boolean activeTicketGrant(UUID establishment, UUID ticket, Grant grant, Instant now) {
        return Boolean.TRUE.equals(jdbc.queryForObject("""
                SELECT EXISTS(SELECT 1 FROM customer_credential c JOIN ticket t ON t.id=c.ticket_id AND t.est_id=c.est_id
                    WHERE c.est_id=? AND c.id=? AND t.id=? AND c.authority=? AND c.revoked_at IS NULL
                    AND (t.terminal_at IS NULL OR t.terminal_at>?))
                """, Boolean.class, bytes(establishment), bytes(grant.credentialId()), bytes(ticket), grant.scope(), trackingCutoff(now)));
    }

    public UUID target(UUID establishment, UUID credential) {
        return jdbc.query("""
                SELECT r.id FROM customer_credential c JOIN reservation r ON r.id=c.reservation_id AND r.est_id=c.est_id
                WHERE c.id=? AND r.est_id=?
                """, (rs,row) -> fromBytes(rs.getBytes(1)), bytes(credential), bytes(establishment))
                .stream().findFirst().orElseThrow(BusinessProblem::missing);
    }

    public boolean active(UUID establishment, UUID reservation, Grant grant, Instant now) {
        return Boolean.TRUE.equals(jdbc.queryForObject("""
                SELECT EXISTS(SELECT 1 FROM customer_credential c JOIN reservation r ON r.id=c.reservation_id AND r.est_id=c.est_id
                    WHERE c.est_id=? AND c.id=? AND c.reservation_id=? AND c.authority=? AND c.revoked_at IS NULL
                      AND (r.status='CLAIMED' OR COALESCE(r.terminal_at,r.claim_deadline)>?))
                """, Boolean.class, bytes(establishment), bytes(grant.credentialId()), bytes(reservation), grant.scope(), trackingCutoff(now)));
    }

    public void revoke(UUID establishment, UUID reservation, UUID credential, Scope scope, Instant now) {
        revokeRecoveryCredential(establishment, "RESERVATION", reservation, credential, scope, now);
    }

    public void revokeRecoveryCredential(UUID establishment, String targetKind, UUID target, UUID credential,
                                         Scope scope, Instant now) {
        String column = "RESERVATION".equals(targetKind) ? "reservation_id"
                : "TICKET".equals(targetKind) ? "ticket_id" : null;
        if (column == null) throw BusinessProblem.missing();
        int changed = jdbc.update("UPDATE customer_credential SET revoked_at=? WHERE est_id=? AND id=? AND "
                        + column + "=? AND authority=? AND revoked_at IS NULL",
                Timestamp.from(now), bytes(establishment), bytes(credential), bytes(target), scope.name());
        if (changed != 1) {
            throw BusinessProblem.conflict("CREDENTIAL_VERSION_CONFLICT", "The credential has changed.");
        }
        jdbc.update("""
                DELETE d FROM credential_delivery d JOIN credential_delivery_grant g ON g.outcome_id=d.outcome_id AND g.est_id=d.est_id
                WHERE g.est_id=? AND g.credential_id=?
                """, bytes(establishment), bytes(credential));
    }

    private static String secret() {
        byte[] value = new byte[32];
        RANDOM.nextBytes(value);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(value);
    }

    private static byte[] digest(String token) {
        if (token == null || !token.matches("[A-Za-z0-9_-]{43}")) {
            return null;
        }
        byte[] raw = Base64.getUrlDecoder().decode(token);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(raw).equals(token)
                ? CommandRecords.digest(raw) : null;
    }
}
