package io.queuenexus.identity;

import static io.queuenexus.shared.BinaryUuid.bytes;
import static io.queuenexus.shared.BinaryUuid.fromBytes;

import io.queuenexus.reliability.CommandRecords;
import io.queuenexus.reliability.CommandRecords.Actor;
import io.queuenexus.reliability.CommandRecords.Outcome;
import io.queuenexus.reliability.CommandTransaction;
import io.queuenexus.shared.BusinessProblem;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import io.queuenexus.policy.DispatchPolicy.Mode;

@Service
public class StaffAdministration {
    public enum Action { DISABLE, REVOKE_ROLE, REVOKE_COUNTER, GRANT_ROLE, GRANT_COUNTER }
    public enum Reason { ACCOUNT_NO_LONGER_AUTHORIZED, ROLE_NO_LONGER_AUTHORIZED, COUNTER_GRANT_NO_LONGER_AUTHORIZED, ROLE_AUTHORIZED, COUNTER_AUTHORIZED }
    public record Change(Action action, Reason reason, StaffRole role, UUID counterId) { }
    public record Provisioned(UUID staffId, StaffRole role) { }
    public record ConfigChange(Mode policy, UUID counterId, String counterLabel, long expectedVersion) { }
    public record ConfigState(long version, Mode policy) { }
    public record Result(UUID staffId, Action action, boolean enabled) { }
    public record AuditEntry(UUID id, Instant recordedAt, String action, String reason, String actorRole,
                             String targetKind, UUID targetId, UUID correlationId, UUID operationId) { }

    private final StaffDirectory directory;
    private final CommandTransaction commands;
    private final CommandRecords records;
    private final JdbcTemplate jdbc;
    private final StaffAccountRepository accounts;
    private final PasswordEncoder passwords;

    StaffAdministration(StaffDirectory directory, CommandTransaction commands, CommandRecords records, JdbcTemplate jdbc,
                        StaffAccountRepository accounts, PasswordEncoder passwords) {
        this.directory = directory;
        this.commands = commands;
        this.records = records;
        this.jdbc = jdbc;
        this.accounts = accounts;
        this.passwords = passwords;
    }

    public Result change(UUID establishment, StaffPrincipal caller, UUID target, Change change, UUID key) {
        return commands.execute(establishment, now -> {
            var actor = authorize(establishment, caller, StaffRole.ADMINISTRATOR);
            byte[] fingerprint = records.fingerprint(List.of(target, change));
            var replay = records.find(actor, "STAFF_CHANGE", key);
            if (replay.isPresent()) {
                CommandRecords.requireSame(replay.get(), fingerprint);
                return records.deserialize(replay.get().safeResult(), Result.class);
            }
            var account = directory.current(target).filter(value -> value.establishmentId().equals(establishment))
                    .orElseThrow(BusinessProblem::missing);
            boolean compatible = switch (change.action()) {
                case GRANT_ROLE -> change.reason() == Reason.ROLE_AUTHORIZED && change.role() != null && change.counterId() == null;
                case GRANT_COUNTER -> change.reason() == Reason.COUNTER_AUTHORIZED && change.role() == null && change.counterId() != null;
                case DISABLE -> change.reason() == Reason.ACCOUNT_NO_LONGER_AUTHORIZED && change.role() == null && change.counterId() == null;
                case REVOKE_ROLE -> change.reason() == Reason.ROLE_NO_LONGER_AUTHORIZED && change.role() != null && change.counterId() == null;
                case REVOKE_COUNTER -> change.reason() == Reason.COUNTER_GRANT_NO_LONGER_AUTHORIZED && change.role() == null && change.counterId() != null;
            };
            if (!compatible) throw invalid("Choose a matching action, reason and scope.");
            boolean grant = change.action() == Action.GRANT_ROLE || change.action() == Action.GRANT_COUNTER;
            if (grant && (caller.id().equals(target) || !account.isEnabled())) {
                throw invalid("Grant access to a different enabled account.");
            }
            if (change.action() == Action.GRANT_COUNTER && !hasRole(account, StaffRole.RECEPTIONIST)
                    && !hasRole(account, StaffRole.COUNTER_OPERATOR)) {
                throw invalid("Counter grants require a counter-scoped role.");
            }
            if (account.isEnabled() && hasRole(account, StaffRole.ADMINISTRATOR)
                    && (change.action() == Action.DISABLE || (change.action() == Action.REVOKE_ROLE && change.role() == StaffRole.ADMINISTRATOR))) {
                boolean other = Boolean.TRUE.equals(jdbc.queryForObject("""
                        SELECT EXISTS(SELECT 1 FROM staff_account a JOIN staff_role r ON r.staff_id=a.id
                            WHERE a.est_id=? AND a.id<>? AND a.enabled AND r.role='ADMINISTRATOR')
                        """, Boolean.class, bytes(establishment), bytes(target)));
                if (!other) throw invalid("The establishment must retain an active administrator.");
            }
            int changed = switch (change.action()) {
                case GRANT_ROLE -> jdbc.update("""
                        INSERT INTO staff_role (staff_id,role)
                        SELECT ?,? WHERE NOT EXISTS (SELECT 1 FROM staff_role WHERE staff_id=? AND role=?)
                        """, bytes(target), change.role().name(), bytes(target), change.role().name());
                case GRANT_COUNTER -> jdbc.update("""
                        INSERT INTO staff_counter (est_id,staff_id,counter_id)
                        SELECT c.est_id,?,c.id FROM counter c WHERE c.est_id=? AND c.id=?
                        AND NOT EXISTS (SELECT 1 FROM staff_counter g WHERE g.staff_id=? AND g.counter_id=c.id)
                        """, bytes(target), bytes(establishment), bytes(change.counterId()), bytes(target));
                case DISABLE -> jdbc.update("UPDATE staff_account SET enabled=FALSE WHERE id=? AND enabled",
                        bytes(target));
                case REVOKE_ROLE -> jdbc.update("DELETE FROM staff_role WHERE staff_id=? AND role=?",
                        bytes(target), change.role().name());
                case REVOKE_COUNTER -> jdbc.update("DELETE FROM staff_counter WHERE est_id=? AND staff_id=? AND counter_id=?",
                        bytes(establishment), bytes(target), bytes(change.counterId()));
            };
            if (changed != 1) throw invalid("The staff authority is already unavailable.");
            jdbc.update("UPDATE staff_account SET auth_version=auth_version+1 WHERE id=?", bytes(target));
            var result = new Result(target, change.action(), account.isEnabled() && change.action() != Action.DISABLE);
            var details = new java.util.HashMap<String, Object>(Map.of("action", change.action(),
                    "enabledBefore", account.isEnabled(), "enabledAfter", result.enabled()));
            if (change.role() != null) details.put("role", change.role());
            if (change.counterId() != null) details.put("counterId", change.counterId());
            UUID operation = UUID.randomUUID();
            records.audit(actor, "STAFF_CHANGE", operation, "STAFF_ACCOUNT", target, change.reason().name(), details, now);
            records.write(actor, "STAFF_CHANGE", key, new Outcome(operation, target, fingerprint, records.serialize(result), 200), now);
            return result;
        });
    }

    public Provisioned provision(UUID establishment, StaffPrincipal caller, String username, String password,
                                 StaffRole role, UUID key) {
        return commands.execute(establishment, now -> {
            var actor = authorize(establishment, caller, StaffRole.ADMINISTRATOR);
            String normalized = StaffDirectory.normalize(username);
            if (!normalized.matches("[a-z0-9][a-z0-9._-]{2,99}") || password.strip().length() < 12
                    || password.getBytes(StandardCharsets.UTF_8).length > 72) {
                throw new BusinessProblem(400, "VALIDATION_FAILED", "Choose a valid staff username and password.");
            }
            var fingerprint = records.fingerprint(List.of(normalized, role));
            var replay = records.find(actor, "ADMIN_PROVISION", key);
            if (replay.isPresent()) {
                CommandRecords.requireSame(replay.get(), fingerprint);
                var result = records.deserialize(replay.get().safeResult(), Provisioned.class);
                var current = directory.current(result.staffId()).orElseThrow(BusinessProblem::missing);
                if (!passwords.matches(password, current.getPassword())) {
                    throw BusinessProblem.conflict("IDEMPOTENCY_KEY_CONFLICT", "The provisioning request changed.");
                }
                return result;
            }
            if (accounts.findByEstablishmentIdAndUsername(establishment, normalized).isPresent()) {
                throw invalid("That staff username is already in use.");
            }
            var account = accounts.saveAndFlush(new StaffAccount(establishment, normalized, passwords.encode(password), role));
            var result = new Provisioned(account.id(), role);
            UUID operation = UUID.randomUUID();
            records.audit(actor, "ADMIN_PROVISION", operation, "STAFF_ACCOUNT", account.id(), "ACCOUNT_AUTHORIZED",
                    Map.of("role", role), now);
            records.write(actor, "ADMIN_PROVISION", key, new Outcome(operation, account.id(), fingerprint, records.serialize(result), 201), now);
            return result;
        });
    }

    public ConfigState configuration(UUID establishment, StaffPrincipal caller) {
        authorize(establishment, caller, StaffRole.ADMINISTRATOR);
        return configState(establishment);
    }

    public ConfigState configure(UUID establishment, StaffPrincipal caller, ConfigChange change, UUID key) {
        return commands.execute(establishment, now -> {
            var actor = authorize(establishment, caller, StaffRole.ADMINISTRATOR);
            var fingerprint = records.fingerprint(change);
            var replay = records.find(actor, "ADMIN_CONFIG", key);
            if (replay.isPresent()) {
                CommandRecords.requireSame(replay.get(), fingerprint);
                return records.deserialize(replay.get().safeResult(), ConfigState.class);
            }
            boolean policyChange = change.policy() != null && change.counterId() == null && change.counterLabel() == null;
            boolean labelChange = change.policy() == null && change.counterId() != null && change.counterLabel() != null
                    && change.counterLabel().matches("[A-Za-z0-9][A-Za-z0-9 ._-]{0,99}");
            var current = configState(establishment);
            if ((!policyChange && !labelChange) || current.version() != change.expectedVersion()) {
                throw invalid("Choose a permitted structural change using the current configuration version.");
            }
            byte[] id = bytes(establishment);
            if (Boolean.TRUE.equals(jdbc.queryForObject("""
                    SELECT EXISTS(SELECT 1 FROM operating_session WHERE est_id=? AND phase<>'FINALIZED' AND open_at<=?)
                      OR EXISTS(SELECT 1 FROM assignment WHERE est_id=? AND active_ticket_id IS NOT NULL)
                      OR EXISTS(SELECT 1 FROM reservation WHERE est_id=? AND status IN ('CONFIRMED','CLAIMED'))
                    """, Boolean.class, id, Timestamp.from(now), id, id))) {
                throw invalid("Configuration is locked while sessions or commitments remain active.");
            }
            if (labelChange && jdbc.update("UPDATE counter SET label=? WHERE est_id=? AND id=?",
                    change.counterLabel(), id, bytes(change.counterId())) != 1) throw BusinessProblem.missing();
            jdbc.update("UPDATE establishment SET config_version=config_version+1,policy=? WHERE id=?",
                    (policyChange ? change.policy() : current.policy()).name(), id);
            var result = configState(establishment);
            UUID operation = UUID.randomUUID();
            records.audit(actor, "ADMIN_CONFIG", operation, "CONFIGURATION", establishment, "FUTURE_CONFIGURATION",
                    Map.of("change", policyChange ? "POLICY" : "COUNTER_LABEL", "version", result.version(),
                            "targetId", policyChange ? establishment : change.counterId(), "policy", result.policy()), now);
            records.write(actor, "ADMIN_CONFIG", key, new Outcome(operation, establishment, fingerprint, records.serialize(result), 200), now);
            return result;
        });
    }

    private ConfigState configState(UUID establishment) {
        return jdbc.queryForObject("SELECT config_version,policy FROM establishment WHERE id=?",
                (rs, row) -> new ConfigState(rs.getLong(1), Mode.valueOf(rs.getString(2))), bytes(establishment));
    }

    public List<AuditEntry> audit(UUID establishment, StaffPrincipal caller, boolean administration) {
        authorize(establishment, caller, administration ? StaffRole.ADMINISTRATOR : StaffRole.SUPERVISOR);
        return jdbc.query("""
                SELECT id,recorded_at,action,reason,actor_role,target_kind,target_id,correlation_id,operation_id
                FROM business_audit WHERE est_id=?
                  AND (target_kind IN ('STAFF','STAFF_ACCOUNT','ESTABLISHMENT','CONFIGURATION'))=?
                ORDER BY recorded_at DESC,id DESC LIMIT 100
                """, (rs, index) -> new AuditEntry(fromBytes(rs.getBytes(1)), rs.getTimestamp(2).toInstant(),
                rs.getString(3), rs.getString(4), rs.getString(5), rs.getString(6),
                fromBytes(rs.getBytes(7)), fromBytes(rs.getBytes(8)),
                rs.getBytes(9) == null ? null : fromBytes(rs.getBytes(9))), bytes(establishment), administration);
    }

    Actor authorize(UUID establishment, StaffPrincipal caller, StaffRole role) {
        if (caller == null || !establishment.equals(caller.establishmentId())) throw BusinessProblem.forbidden();
        var current = directory.current(caller.id()).filter(caller::hasSameAuthority)
                .filter(value -> hasRole(value, role)).orElseThrow(BusinessProblem::forbidden);
        return new Actor(establishment, current.id(), "STAFF", role.name());
    }

    private static boolean hasRole(StaffPrincipal principal, StaffRole role) {
        return principal.getAuthorities().stream().anyMatch(grant -> grant.getAuthority().equals("ROLE_" + role.name()));
    }

    private static BusinessProblem invalid(String detail) {
        return BusinessProblem.conflict("INVALID_STATE_TRANSITION", detail);
    }
}
