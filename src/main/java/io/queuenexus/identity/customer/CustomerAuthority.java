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

    public Credentials issue(UUID reservation, UUID context, Instant now) {
        return new Credentials(List.of(issue(reservation, context, Scope.VIEW, now),
                issue(reservation, context, Scope.MANAGE, now)));
    }

    public Grant issue(UUID reservation, UUID context, Scope scope, Instant now) {
        UUID credential = UUID.randomUUID();
        String secret = secret();
        jdbc.update("""
                INSERT INTO customer_credential (id,reservation_id,authority,secret_digest,created_at)
                VALUES (?,?,?,?,?)
                """, bytes(credential), bytes(reservation), scope.name(), digest(secret), Timestamp.from(now));
        if (context != null) {
            bind(context, credential, now);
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
                LEFT JOIN reservation r ON r.id=c.reservation_id LEFT JOIN ticket t ON t.id=c.ticket_id
                WHERE COALESCE(r.est_id,t.est_id)=? AND c.secret_digest=? AND c.authority=? AND c.revoked_at IS NULL
                  AND ((r.id IS NOT NULL AND (r.status='CLAIMED'
                    OR COALESCE(r.terminal_at,r.claim_deadline)>?))
                    OR (t.id IS NOT NULL AND (t.terminal_at IS NULL OR t.terminal_at>?)))
                """, (rs,row) -> new Match(fromBytes(rs.getBytes(1)), optionalId(rs.getBytes(2)), optionalId(rs.getBytes(3))),
                bytes(establishment), hash, scope.name(),
                trackingCutoff(now), trackingCutoff(now)).stream().findFirst().orElseThrow(BusinessProblem::missing);
        bind(context, match.credential(), now);
        return new Access(scope, match.booking(), match.ticket());
    }

    private static UUID optionalId(byte[] id) { return id == null ? null : fromBytes(id); }

    private void bind(UUID context, UUID credential, Instant now) {
        jdbc.update("""
                INSERT INTO context_grant (context_id,credential_id,bound_at) VALUES (?,?,?)
                ON DUPLICATE KEY UPDATE context_id=context_id
                """, bytes(context), bytes(credential), Timestamp.from(now));
    }

    public void authorize(UUID context, UUID reservation, Scope scope, Instant now) {
        boolean granted = Boolean.TRUE.equals(jdbc.queryForObject("""
                SELECT EXISTS(SELECT 1 FROM context_grant g
                    JOIN customer_credential c ON c.id=g.credential_id
                    JOIN reservation r ON r.id=c.reservation_id
                    WHERE g.context_id=? AND c.reservation_id=? AND c.revoked_at IS NULL
                      AND (c.authority=? OR c.authority='MANAGE')
                      AND (r.status='CLAIMED' OR COALESCE(r.terminal_at,r.claim_deadline)>?))
                """, Boolean.class, bytes(context), bytes(reservation), scope.name(), trackingCutoff(now)));
        if (!granted) {
            throw BusinessProblem.missing();
        }
    }

    public Credentials issueTicketView(UUID ticket, Instant now) {
        UUID credential = UUID.randomUUID();
        String secret = secret();
        jdbc.update("""
                INSERT INTO customer_credential (id,ticket_id,authority,secret_digest,created_at)
                VALUES (?,?,'VIEW',?,?)
                """, bytes(credential), bytes(ticket), digest(secret), Timestamp.from(now));
        return new Credentials(List.of(new Grant(credential, Scope.VIEW.name(), secret)));
    }

    public void authorizeTicket(UUID context, UUID ticket, UUID reservation, Instant now) {
        if (reservation != null) {
            authorize(context, reservation, Scope.VIEW, now);
            return;
        }
        if (!Boolean.TRUE.equals(jdbc.queryForObject("""
                SELECT EXISTS(SELECT 1 FROM context_grant g JOIN customer_credential c ON c.id=g.credential_id
                    JOIN ticket t ON t.id=c.ticket_id WHERE g.context_id=? AND t.id=?
                    AND c.revoked_at IS NULL AND (t.terminal_at IS NULL OR t.terminal_at>?))
                """, Boolean.class, bytes(context), bytes(ticket), trackingCutoff(now)))) {
            throw BusinessProblem.missing();
        }
    }

    public boolean activeTicketGrant(UUID ticket, Grant grant, Instant now) {
        return Boolean.TRUE.equals(jdbc.queryForObject("""
                SELECT EXISTS(SELECT 1 FROM customer_credential c JOIN ticket t ON t.id=c.ticket_id
                    WHERE c.id=? AND t.id=? AND c.authority=? AND c.revoked_at IS NULL
                    AND (t.terminal_at IS NULL OR t.terminal_at>?))
                """, Boolean.class, bytes(grant.credentialId()), bytes(ticket), grant.scope(), trackingCutoff(now)));
    }

    public UUID target(UUID establishment, UUID credential) {
        return jdbc.query("""
                SELECT r.id FROM customer_credential c JOIN reservation r ON r.id=c.reservation_id
                WHERE c.id=? AND r.est_id=?
                """, (rs,row) -> fromBytes(rs.getBytes(1)), bytes(credential), bytes(establishment))
                .stream().findFirst().orElseThrow(BusinessProblem::missing);
    }

    public boolean active(UUID reservation, Grant grant, Instant now) {
        return Boolean.TRUE.equals(jdbc.queryForObject("""
                SELECT EXISTS(SELECT 1 FROM customer_credential c JOIN reservation r ON r.id=c.reservation_id
                    WHERE c.id=? AND c.reservation_id=? AND c.authority=? AND c.revoked_at IS NULL
                      AND (r.status='CLAIMED' OR COALESCE(r.terminal_at,r.claim_deadline)>?))
                """, Boolean.class, bytes(grant.credentialId()), bytes(reservation), grant.scope(), trackingCutoff(now)));
    }

    public void revoke(UUID reservation, UUID credential, Scope scope, Instant now) {
        int changed = jdbc.update("""
                UPDATE customer_credential SET revoked_at=?
                WHERE id=? AND reservation_id=? AND authority=? AND revoked_at IS NULL
                """, Timestamp.from(now), bytes(credential), bytes(reservation), scope.name());
        if (changed != 1) {
            throw BusinessProblem.conflict("CREDENTIAL_VERSION_CONFLICT", "The credential has changed.");
        }
        jdbc.update("""
                DELETE d FROM credential_delivery d JOIN credential_delivery_grant g ON g.outcome_id=d.outcome_id
                WHERE g.credential_id=?
                """, bytes(credential));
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
