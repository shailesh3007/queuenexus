package io.queuenexus.identity;

import io.queuenexus.shared.BinaryUuid;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.time.Clock;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StaffBootstrap {
    private final StaffAccountRepository accounts;
    private final JdbcTemplate jdbc;
    private final PasswordEncoder encoder;
    private final Clock clock;

    StaffBootstrap(StaffAccountRepository accounts, JdbcTemplate jdbc, PasswordEncoder encoder, Clock clock) {
        this.accounts = accounts;
        this.jdbc = jdbc;
        this.encoder = encoder;
        this.clock = clock;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void ensureAdministrator(UUID establishment, String username, String password) {
        ensureAccount(establishment, username, password, StaffRole.ADMINISTRATOR);
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void ensureDemoReceptionist(UUID establishment, String username, String password) {
        ensureAccount(establishment, username, password, StaffRole.RECEPTIONIST);
    }

    private void ensureAccount(UUID establishment, String username, String password, StaffRole role) {
        String normalized = StaffDirectory.normalize(username);
        if (!normalized.matches("[a-z0-9][a-z0-9._-]{2,99}")) {
            throw new IllegalStateException("Bootstrap staff username must be 3–100 permitted characters");
        }
        if (accounts.findByEstablishmentIdAndUsername(establishment, normalized).isPresent()) {
            return;
        }
        if (password == null || password.startsWith("replace-with-") || password.strip().length() < 12
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalStateException("Configure a bootstrap password of at least 12 characters and at most 72 UTF-8 bytes");
        }
        StaffAccount account = accounts.saveAndFlush(new StaffAccount(establishment, normalized, encoder.encode(password)));
        jdbc.update("INSERT INTO staff_role (est_id,staff_id,role) VALUES (?,?,?)",
                BinaryUuid.bytes(establishment), BinaryUuid.bytes(account.id()), role.name());
        jdbc.update("""
                INSERT INTO business_audit (id, est_id, actor_kind, actor_role, action, target_kind,
                    target_id, reason, safe_attributes, recorded_at, correlation_id)
                VALUES (?, ?, 'SYSTEM', 'SYSTEM', 'STAFF_PROVISIONED', 'STAFF_ACCOUNT',
                    ?, 'DEMO_BOOTSTRAP', JSON_OBJECT('role',?), ?, ?)
                """, BinaryUuid.bytes(UUID.randomUUID()), BinaryUuid.bytes(establishment),
                BinaryUuid.bytes(account.id()), role.name(), Timestamp.from(clock.instant()), BinaryUuid.bytes(UUID.randomUUID()));
    }
}
