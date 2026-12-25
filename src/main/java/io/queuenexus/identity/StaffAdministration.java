package io.queuenexus.identity;

import static io.queuenexus.shared.BinaryUuid.bytes;
import static io.queuenexus.shared.BinaryUuid.fromBytes;

import io.queuenexus.reliability.CommandRecords;
import io.queuenexus.reliability.CommandRecords.Actor;
import io.queuenexus.reliability.CommandRecords.Outcome;
import io.queuenexus.reliability.CommandTransaction;
import io.queuenexus.shared.BusinessProblem;
import io.queuenexus.tenant.Tenants;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import io.queuenexus.policy.DispatchPolicy.Mode;
import io.queuenexus.policy.DispatchPolicy.BookingMode;
import java.time.LocalDate;
import java.time.Duration;
import java.time.temporal.ChronoUnit;

@Service
public class StaffAdministration {
    public enum Action { DISABLE, REVOKE_ROLE, REVOKE_COUNTER, GRANT_ROLE, GRANT_COUNTER }
    public enum Reason { ACCOUNT_NO_LONGER_AUTHORIZED, ROLE_NO_LONGER_AUTHORIZED, COUNTER_GRANT_NO_LONGER_AUTHORIZED, ROLE_AUTHORIZED, COUNTER_AUTHORIZED }
    public record Change(Action action, Reason reason, StaffRole role, UUID counterId) { }
    public record Provisioned(UUID staffId, StaffRole role) { }
    private record ProvisioningOutcome(String format, String keyId, Provisioned result) { }
    public record ConfigChange(Mode policy, UUID counterId, String counterLabel, long expectedVersion) { }
    public record ConfigState(long version, Mode policy) { }
    public record Profile(String name, String slug, String zone, String primaryColor, String accentColor, long version) { }
    public record ProfileChange(String name, String primaryColor, String accentColor, boolean updateBranding, long expectedVersion) { }
    public record PermissionChange(UUID staffId, String permission, boolean grant) { }
    public record PermissionResult(UUID staffId, String permission, boolean granted) { }
    public record ServiceView(UUID id, String code, String label, int durationMinutes, boolean enabled) { }
    public record ServiceChange(UUID id, String code, String label, Integer durationMinutes, Boolean enabled, long expectedVersion) { }
    public record ServiceResult(ServiceView service, long version) { }
    public record CounterView(UUID id, String code, String label, List<String> compatibleServices) { }
    public record CounterChange(String action, UUID counterId, String code, String label, UUID serviceId, long expectedVersion) { }
    public record CounterResult(UUID counterId, long version) { }
    public record SessionServiceConfig(UUID serviceId, BookingMode mode, Integer arrivalWindowMinutes,
                                      Integer bookingCutoffMinutesBeforeSlot,
                                      Instant sequenceBookingCutoff, Instant sequenceAdmissionCutoff) { }
    public record SessionStaffing(UUID counterId, Instant startsAt, Instant endsAt) { }
    public record SessionChange(LocalDate businessDate, Instant opensAt, Instant scheduledEndAt,
                                Instant graceSupportUntil, Instant ordinaryCutoffAt, Instant lateRecoveryCutoffAt,
                                int reservationPercent, int walkInPercent, int bufferPercent,
                                List<UUID> counterIds, List<SessionStaffing> staffedIntervals,
                                List<SessionServiceConfig> services, long expectedVersion) { }
    public record SessionResult(UUID sessionId, long version, int inventoryRows) { }
    public record StaffView(UUID id, String username, boolean enabled, List<String> roles) { }
    public record AdminReport(LocalDate from, LocalDate through, Map<String,Long> sessions,
                              Map<String,Long> reservations, Map<String,Long> tickets) { }
    public record InventoryView(UUID sessionId, UUID inventoryId, String service, String mode, Integer arrivalWindowMinutes,
                                Instant startsAt, Instant endsAt, Instant bookingCutoff, Instant claimDeadline,
                                int unitCapacity, int usedUnits, boolean suspended) { }
    public record InventoryChange(UUID inventoryId, Integer unitCapacity, Boolean suspended, long expectedVersion) { }
    public record InventoryResult(UUID inventoryId, int unitCapacity, int usedUnits, boolean suspended, long version) { }
    public List<String> capabilities(UUID establishment,StaffPrincipal caller) {
        var actor=authorize(establishment,caller,StaffRole.ADMINISTRATOR);Tenants.requireSetup(jdbc,establishment);
        return jdbc.queryForList("SELECT g.permission_code FROM tenant_permission_grant g JOIN tenant_permission_ceiling c ON c.est_id=g.est_id AND c.permission_code=g.permission_code WHERE g.est_id=? AND g.staff_id=? ORDER BY g.permission_code",String.class,bytes(establishment),bytes(actor.id()));
    }
    public record Result(UUID staffId, Action action, boolean enabled) { }
    public record AuditEntry(UUID id, Instant recordedAt, String action, String reason, String actorRole,
                             String targetKind, UUID targetId, UUID correlationId, UUID operationId) { }

    private final StaffDirectory directory;
    private final CommandTransaction commands;
    private final CommandRecords records;
    private final JdbcTemplate jdbc;
    private final StaffAccountRepository accounts;
    private final PasswordEncoder passwords;
    private final io.queuenexus.platform.PlatformFingerprints fingerprints;

    StaffAdministration(StaffDirectory directory, CommandTransaction commands, CommandRecords records, JdbcTemplate jdbc,
                        StaffAccountRepository accounts, PasswordEncoder passwords, io.queuenexus.platform.PlatformFingerprints fingerprints) {
        this.directory = directory;
        this.commands = commands;
        this.records = records;
        this.jdbc = jdbc;
        this.accounts = accounts;
        this.passwords = passwords;
        this.fingerprints = fingerprints;
    }

    public Result change(UUID establishment, StaffPrincipal caller, UUID target, Change change, UUID key) {
        return commands.execute(establishment, now -> {
            var actor = authorize(establishment, caller, StaffRole.ADMINISTRATOR);
            Tenants.requireSetup(jdbc, establishment);
            requirePermission(establishment, actor.id(),
                    change.action() == Action.DISABLE ? "STAFF_ACCOUNTS_MANAGE" : "STAFF_ROLE_ASSIGN");
            byte[] fingerprint = records.fingerprint(List.of(target, change));
            var replay = records.find(actor, "STAFF_CHANGE", key);
            if (replay.isPresent()) {
                CommandRecords.requireSame(replay.get(), fingerprint);
                return records.deserialize(replay.get().safeResult(), Result.class);
            }
            var account = directory.current(establishment, target)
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
                        SELECT EXISTS(SELECT 1 FROM staff_account a JOIN staff_role r ON r.staff_id=a.id AND r.est_id=a.est_id
                            WHERE a.est_id=? AND a.id<>? AND a.enabled AND r.role='ADMINISTRATOR')
                        """, Boolean.class, bytes(establishment), bytes(target)));
                if (!other) throw invalid("The establishment must retain an active administrator.");
            }
            int changed = switch (change.action()) {
                case GRANT_ROLE -> jdbc.update("""
                        INSERT INTO staff_role (est_id,staff_id,role)
                        SELECT ?,?,? WHERE NOT EXISTS (SELECT 1 FROM staff_role WHERE est_id=? AND staff_id=? AND role=?)
                        """, bytes(establishment), bytes(target), change.role().name(), bytes(establishment), bytes(target), change.role().name());
                case GRANT_COUNTER -> jdbc.update("""
                        INSERT INTO staff_counter (est_id,staff_id,counter_id)
                        SELECT c.est_id,?,c.id FROM counter c WHERE c.est_id=? AND c.id=?
                        AND NOT EXISTS (SELECT 1 FROM staff_counter g WHERE g.staff_id=? AND g.counter_id=c.id)
                        """, bytes(target), bytes(establishment), bytes(change.counterId()), bytes(target));
                case DISABLE -> jdbc.update("UPDATE staff_account SET enabled=FALSE WHERE est_id=? AND id=? AND enabled",
                        bytes(establishment), bytes(target));
                case REVOKE_ROLE -> jdbc.update("DELETE FROM staff_role WHERE est_id=? AND staff_id=? AND role=?",
                        bytes(establishment), bytes(target), change.role().name());
                case REVOKE_COUNTER -> jdbc.update("DELETE FROM staff_counter WHERE est_id=? AND staff_id=? AND counter_id=?",
                        bytes(establishment), bytes(target), bytes(change.counterId()));
            };
            if (changed != 1) throw invalid("The staff authority is already unavailable.");
            jdbc.update("UPDATE staff_account SET auth_version=auth_version+1 WHERE est_id=? AND id=?", bytes(establishment), bytes(target));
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
            Tenants.requireSetup(jdbc, establishment);
            requirePermission(establishment, actor.id(), "STAFF_ACCOUNTS_MANAGE");
            requirePermission(establishment, actor.id(), "STAFF_ROLE_ASSIGN");
            String normalized = StaffDirectory.normalize(username);
            if (!normalized.matches("[a-z0-9][a-z0-9._-]{2,99}")) {
                throw new BusinessProblem(400, "VALIDATION_FAILED", "Choose a valid staff username and password.");
            }
            PasswordPolicy.requireNew(null,password,password,passwords);
            var replay = records.find(actor, "ADMIN_PROVISION", key);
            if (replay.isPresent()) {
                var json = records.deserialize(replay.get().safeResult(), com.fasterxml.jackson.databind.JsonNode.class);
                if (!json.isObject()) throw BusinessProblem.unavailable();
                if (json.size() == 2 && json.has("staffId") && json.has("role")) {
                    CommandRecords.requireSame(replay.get(), records.fingerprint(List.of(normalized, role)));
                    var result = records.deserialize(replay.get().safeResult(), Provisioned.class);
                    var current = directory.current(establishment, result.staffId()).orElseThrow(BusinessProblem::missing);
                    if (!passwords.matches(password, current.getPassword())) {
                        throw BusinessProblem.conflict("IDEMPOTENCY_KEY_CONFLICT", "The provisioning request changed.");
                    }
                    return result;
                }
                if (json.size() != 3 || !json.path("format").isTextual()
                        || !"tenant-provision-hmac-v1".equals(json.path("format").textValue())
                        || !json.path("keyId").isTextual()
                        || !json.path("keyId").textValue().matches("[A-Za-z0-9_-]{1,48}")
                        || !json.path("result").isObject() || json.path("result").size() != 2
                        || !json.path("result").hasNonNull("staffId") || !json.path("result").hasNonNull("role")) {
                    throw BusinessProblem.unavailable();
                }
                String keyId = json.path("keyId").textValue();
                CommandRecords.requireSame(replay.get(), fingerprints.tenantProvisioning(keyId, actor.id(), key,
                        establishment, normalized, role.name(), password));
                return records.deserialize(replay.get().safeResult(), ProvisioningOutcome.class).result();
            }
            String keyId = fingerprints.activeKey();
            var fingerprint = fingerprints.tenantProvisioning(keyId, actor.id(), key,
                    establishment, normalized, role.name(), password);
            if (accounts.findByEstablishmentIdAndUsername(establishment, normalized).isPresent()) {
                throw invalid("That staff username is already in use.");
            }
            var account = accounts.saveAndFlush(new StaffAccount(establishment, normalized, passwords.encode(password), true));
            jdbc.update("INSERT INTO staff_role (est_id,staff_id,role) VALUES (?,?,?)",
                bytes(establishment), bytes(account.id()), role.name());
            var result = new Provisioned(account.id(), role);
            UUID operation = UUID.randomUUID();
            records.audit(actor, "ADMIN_PROVISION", operation, "STAFF_ACCOUNT", account.id(), "ACCOUNT_AUTHORIZED",
                    Map.of("role", role), now);
            records.write(actor, "ADMIN_PROVISION", key, new Outcome(operation, account.id(), fingerprint, records.serialize(new ProvisioningOutcome("tenant-provision-hmac-v1", keyId, result)), 201), now);
            return result;
        });
    }

    public ConfigState configuration(UUID establishment, StaffPrincipal caller) {
        var actor = authorize(establishment, caller, StaffRole.ADMINISTRATOR);
        Tenants.requireSetup(jdbc, establishment);
        requireAnyPermission(establishment, actor.id(), "SCHEDULING_POLICY_MANAGE", "COUNTERS_MANAGE");
        return configState(establishment);
    }

    public Profile profile(UUID establishment, StaffPrincipal caller) {
        var actor=authorize(establishment,caller,StaffRole.ADMINISTRATOR);
        Tenants.requireSetup(jdbc,establishment);
        requireAnyPermission(establishment,actor.id(),"BUSINESS_PROFILE_MANAGE","PORTAL_BRANDING_MANAGE");
        return profileState(establishment);
    }

    public Profile configureProfile(UUID establishment, StaffPrincipal caller, ProfileChange change, UUID key) {
        return commands.execute(establishment,now->{
            var actor=authorize(establishment,caller,StaffRole.ADMINISTRATOR);
            Tenants.requireSetup(jdbc,establishment);
            if(change.name()!=null) requirePermission(establishment,actor.id(),"BUSINESS_PROFILE_MANAGE");
            if(change.updateBranding()) requirePermission(establishment,actor.id(),"PORTAL_BRANDING_MANAGE");
            var fingerprint=records.fingerprint(change);
            var replay=records.find(actor,"ADMIN_PROFILE",key);
            if(replay.isPresent()){CommandRecords.requireSame(replay.get(),fingerprint);return records.deserialize(replay.get().safeResult(),Profile.class);}
            if(change.name()==null && !change.updateBranding()) throw invalid("Choose a profile change.");
            String name=change.name()==null?null:change.name().strip();
            if(name!=null && (name.isBlank() || name.length()>100 || name.chars().anyMatch(Character::isISOControl)))
                throw new BusinessProblem(400,"VALIDATION_FAILED","Enter a valid business name.");
            String primary=color(change.primaryColor()),accent=color(change.accentColor());
            if(!change.updateBranding() && (primary!=null || accent!=null)) throw new BusinessProblem(400,"VALIDATION_FAILED","Choose a branding update.");
            var current=profileState(establishment);
            if(current.version()!=change.expectedVersion()) throw invalid("Refresh the configuration before saving.");
            jdbc.update("UPDATE establishment SET name=?,brand_primary_color=?,brand_accent_color=?,config_version=config_version+1 WHERE id=?",
                    name==null?current.name():name,change.updateBranding()?primary:current.primaryColor(),change.updateBranding()?accent:current.accentColor(),bytes(establishment));
            var result=profileState(establishment);UUID operation=UUID.randomUUID();
            records.audit(actor,"ADMIN_PROFILE",operation,"ESTABLISHMENT",establishment,"FUTURE_CONFIGURATION",
                    Map.of("nameChanged",name!=null,"brandingChanged",change.updateBranding(),"version",result.version()),now);
            records.write(actor,"ADMIN_PROFILE",key,new Outcome(operation,establishment,fingerprint,records.serialize(result),200),now);
            return result;
        });
    }

    private static String color(String value) {
        if(value==null)return null;
        if(!value.matches("#[0-9A-Fa-f]{6}")) throw new BusinessProblem(400,"VALIDATION_FAILED","Enter a valid hexadecimal color.");
        return value.toUpperCase(java.util.Locale.ROOT);
    }

    private Profile profileState(UUID establishment) {
        return jdbc.queryForObject("SELECT name,tenant_slug,zone,brand_primary_color,brand_accent_color,config_version FROM establishment WHERE id=?",
                (r,n)->new Profile(r.getString(1),r.getString(2),r.getString(3),r.getString(4),r.getString(5),r.getLong(6)),bytes(establishment));
    }

    public PermissionResult changePermission(UUID establishment, StaffPrincipal caller, PermissionChange change, UUID key) {
        return commands.execute(establishment,now->{
            var actor=authorize(establishment,caller,StaffRole.ADMINISTRATOR);Tenants.requireSetup(jdbc,establishment);
            requirePermission(establishment,actor.id(),"STAFF_ROLE_ASSIGN");
            if(change.staffId()==null || change.permission()==null || !change.permission().matches("[A-Z_]{1,48}"))
                throw new BusinessProblem(400,"VALIDATION_FAILED","Choose a valid permission and staff account.");
            requirePermission(establishment,actor.id(),change.permission());
            var fingerprint=records.fingerprint(change);var replay=records.find(actor,"ADMIN_PERMISSION",key);
            if(replay.isPresent()){CommandRecords.requireSame(replay.get(),fingerprint);return records.deserialize(replay.get().safeResult(),PermissionResult.class);}
            if(actor.id().equals(change.staffId())) throw invalid("Change permissions for a different account.");
            var target=directory.current(establishment,change.staffId()).orElseThrow(BusinessProblem::missing);
            if(!target.isEnabled()) throw invalid("Choose an enabled account.");
            int count;
            if(change.grant()) {
                count=jdbc.update("""
                        INSERT INTO tenant_permission_grant(est_id,staff_id,permission_code,granted_by_staff_id,granted_by_platform_admin_id,granted_at)
                        SELECT ?,?,?,?,NULL,? WHERE NOT EXISTS (SELECT 1 FROM tenant_permission_grant WHERE est_id=? AND staff_id=? AND permission_code=?)
                        """,bytes(establishment),bytes(change.staffId()),change.permission(),bytes(actor.id()),Timestamp.from(now),bytes(establishment),bytes(change.staffId()),change.permission());
            } else count=jdbc.update("DELETE FROM tenant_permission_grant WHERE est_id=? AND staff_id=? AND permission_code=?",bytes(establishment),bytes(change.staffId()),change.permission());
            if(count!=1) throw invalid("The permission is already in that state.");
            var result=new PermissionResult(change.staffId(),change.permission(),change.grant());UUID operation=UUID.randomUUID();
            records.audit(actor,"ADMIN_PERMISSION",operation,"STAFF_ACCOUNT",change.staffId(),"ROLE_AUTHORIZED",
                    Map.of("permission",change.permission(),"granted",change.grant()),now);
            records.write(actor,"ADMIN_PERMISSION",key,new Outcome(operation,change.staffId(),fingerprint,records.serialize(result),200),now);return result;
        });
    }

    public List<StaffView> staff(UUID establishment, StaffPrincipal caller) {
        var actor=authorize(establishment,caller,StaffRole.ADMINISTRATOR);Tenants.requireSetup(jdbc,establishment);
        requirePermission(establishment,actor.id(),"STAFF_ACCOUNTS_MANAGE");
        var base=jdbc.query("SELECT id,username,enabled FROM staff_account WHERE est_id=? ORDER BY username",
                (rs,n)->new Object[]{fromBytes(rs.getBytes(1)),rs.getString(2),rs.getBoolean(3)},bytes(establishment));
        return base.stream().map(row->{UUID id=(UUID)row[0];
            var roles=jdbc.query("SELECT role FROM staff_role WHERE est_id=? AND staff_id=? ORDER BY role",(r,n)->r.getString(1),bytes(establishment),bytes(id));
            return new StaffView(id,(String)row[1],(Boolean)row[2],roles);
        }).toList();
    }

    public AdminReport report(UUID establishment, StaffPrincipal caller, LocalDate from, LocalDate through) {
        var actor=authorize(establishment,caller,StaffRole.ADMINISTRATOR);Tenants.requireSetup(jdbc,establishment);
        requirePermission(establishment,actor.id(),"OPERATIONAL_REPORTS_VIEW");
        if(from==null||through==null||through.isBefore(from)||from.plusDays(92).isBefore(through))
            throw new BusinessProblem(400,"VALIDATION_FAILED","Choose a report range of at most 93 days.");
        var sessions=counts("SELECT phase,COUNT(*) FROM operating_session WHERE est_id=? AND business_date BETWEEN ? AND ? GROUP BY phase",establishment,from,through);
        var reservations=counts("SELECT r.status,COUNT(*) FROM reservation r JOIN booking_inventory i ON i.est_id=r.est_id AND i.id=r.inventory_id JOIN session_service ss ON ss.est_id=i.est_id AND ss.id=i.session_service_id JOIN operating_session os ON os.est_id=ss.est_id AND os.id=ss.session_id WHERE r.est_id=? AND os.business_date BETWEEN ? AND ? GROUP BY r.status",establishment,from,through);
        var tickets=counts("SELECT t.status,COUNT(*) FROM ticket t JOIN session_service ss ON ss.est_id=t.est_id AND ss.id=t.session_service_id JOIN operating_session os ON os.est_id=ss.est_id AND os.id=ss.session_id WHERE t.est_id=? AND os.business_date BETWEEN ? AND ? GROUP BY t.status",establishment,from,through);
        return new AdminReport(from,through,sessions,reservations,tickets);
    }
    public List<InventoryView> inventory(UUID establishment,StaffPrincipal caller,LocalDate from,LocalDate through) {
        var actor=authorize(establishment,caller,StaffRole.ADMINISTRATOR);Tenants.requireSetup(jdbc,establishment);
        requirePermission(establishment,actor.id(),"CAPACITY_MANAGE");
        if(from==null||through==null||through.isBefore(from)||from.plusDays(13).isBefore(through)) throw new BusinessProblem(400,"VALIDATION_FAILED","Choose an inventory range of at most 14 days.");
        return jdbc.query("""
            SELECT os.id,i.id,s.label,ss.mode,ss.arrival_window_minutes,i.slot_start,i.slot_end,
            IF(ss.mode='SEQUENCE_BASED',COALESCE(ss.sequence_booking_cutoff,os.open_at-INTERVAL 10 MINUTE),i.booking_cutoff),
            IF(ss.mode='SEQUENCE_BASED',COALESCE(ss.sequence_admission_cutoff,os.scheduled_end_at-INTERVAL 15 MINUTE),i.claim_deadline),
            i.unit_cap,i.used_units,i.suspended OR os.phase IN ('CLOSING','FINALIZED')
            FROM booking_inventory i JOIN session_service ss ON ss.est_id=i.est_id AND ss.id=i.session_service_id
            JOIN operating_session os ON os.est_id=ss.est_id AND os.id=ss.session_id
            JOIN service s ON s.est_id=ss.est_id AND s.id=ss.service_id
            WHERE i.est_id=? AND os.business_date BETWEEN ? AND ? ORDER BY os.open_at,s.code,i.slot_start
            """,
            (rs,n)->new InventoryView(fromBytes(rs.getBytes(1)),fromBytes(rs.getBytes(2)),rs.getString(3),rs.getString(4),
                    (Integer)rs.getObject(5),rs.getTimestamp(6).toInstant(),rs.getTimestamp(7).toInstant(),rs.getTimestamp(8).toInstant(),rs.getTimestamp(9).toInstant(),
                    rs.getInt(10),rs.getInt(11),rs.getBoolean(12)),bytes(establishment),from,through);
    }

    /** Changes only future, uncommitted quota. Capacity increases must fit the session's shared staffed-minute budget. */
    public InventoryResult configureInventory(UUID establishment, StaffPrincipal caller, InventoryChange change, UUID key) {
        return commands.execute(establishment, now -> {
            var actor=authorize(establishment,caller,StaffRole.ADMINISTRATOR); Tenants.requireSetup(jdbc,establishment);
            requirePermission(establishment,actor.id(),"CAPACITY_MANAGE");
            if(change.inventoryId()==null || (change.unitCapacity()==null && change.suspended()==null) || change.unitCapacity()!=null && change.unitCapacity()<0)
                throw new BusinessProblem(400,"VALIDATION_FAILED","Choose a valid inventory capacity change.");
            var fingerprint=records.fingerprint(change); var replay=records.find(actor,"ADMIN_INVENTORY",key);
            if(replay.isPresent()){CommandRecords.requireSame(replay.get(),fingerprint);return records.deserialize(replay.get().safeResult(),InventoryResult.class);}
            if(profileState(establishment).version()!=change.expectedVersion()) throw invalid("Refresh the configuration before saving.");
            var rows=jdbc.query("""
                SELECT i.unit_cap,i.used_units,i.suspended,ss.duration_minutes,os.id,os.open_at,os.phase,os.reservation_percent
                FROM booking_inventory i JOIN session_service ss ON ss.est_id=i.est_id AND ss.id=i.session_service_id
                JOIN operating_session os ON os.est_id=ss.est_id AND os.id=ss.session_id
                WHERE i.est_id=? AND i.id=? FOR UPDATE
                """,(r,n)->new Object[]{r.getInt(1),r.getInt(2),r.getBoolean(3),r.getInt(4),fromBytes(r.getBytes(5)),r.getTimestamp(6).toInstant(),r.getString(7),r.getInt(8)},bytes(establishment),bytes(change.inventoryId()));
            if(rows.isEmpty()) throw BusinessProblem.missing(); Object[] row=rows.getFirst();
            int oldCap=(Integer)row[0],used=(Integer)row[1],duration=(Integer)row[3];
            if(!"SCHEDULED".equals(row[6]) || !((Instant)row[5]).isAfter(now)) throw invalid("Only future scheduled inventory can be changed.");
            if(change.unitCapacity()!=null && change.unitCapacity()<used) throw invalid("Capacity cannot be lower than already used quota.");
            boolean hasObligations=Boolean.TRUE.equals(jdbc.queryForObject("""
                SELECT EXISTS(SELECT 1 FROM reservation r WHERE r.est_id=? AND r.inventory_id=? AND r.status IN ('CONFIRMED','CLAIMED'))
                  OR EXISTS(SELECT 1 FROM ticket t JOIN session_service ss ON ss.est_id=t.est_id AND ss.id=t.session_service_id
                    JOIN booking_inventory bi ON bi.est_id=ss.est_id AND bi.session_service_id=ss.id WHERE bi.est_id=? AND bi.id=? AND t.status<>'COMPLETED')
                """,Boolean.class,bytes(establishment),bytes(change.inventoryId()),bytes(establishment),bytes(change.inventoryId())));
            if (hasObligations) throw invalid("Resolve customer obligations before changing this inventory.");
            int next=change.unitCapacity()==null?oldCap:change.unitCapacity();
            if(next>oldCap) {
                long usedBudget=jdbc.queryForObject("SELECT COALESCE(SUM(i.unit_cap*ss.duration_minutes),0) FROM booking_inventory i JOIN session_service ss ON ss.est_id=i.est_id AND ss.id=i.session_service_id JOIN operating_session os ON os.est_id=ss.est_id AND os.id=ss.session_id WHERE i.est_id=? AND os.id=?",Long.class,bytes(establishment),bytes((UUID)row[4]));
                long available=jdbc.queryForObject("SELECT COALESCE(SUM(TIMESTAMPDIFF(MINUTE,starts_at,ends_at)),0) FROM staffed_interval WHERE est_id=? AND session_id=?",Long.class,bytes(establishment),bytes((UUID)row[4]));
                long budget=available*(Integer)row[7]/100;
                if(usedBudget+(long)(next-oldCap)*duration>budget) throw invalid("The shared staffed capacity does not support that increase.");
            }
            boolean suspended=change.suspended()==null?(Boolean)row[2]:change.suspended();
            jdbc.update("UPDATE booking_inventory SET unit_cap=?,suspended=? WHERE est_id=? AND id=?",next,suspended,bytes(establishment),bytes(change.inventoryId()));
            jdbc.update("UPDATE establishment SET config_version=config_version+1 WHERE id=?",bytes(establishment));
            long version=change.expectedVersion()+1; var result=new InventoryResult(change.inventoryId(),next,used,suspended,version); UUID op=UUID.randomUUID();
            records.audit(actor,"ADMIN_INVENTORY",op,"BOOKING_INVENTORY",change.inventoryId(),"FUTURE_CONFIGURATION",Map.of("capacity",next,"suspended",suspended,"version",version),now);
            records.write(actor,"ADMIN_INVENTORY",key,new Outcome(op,change.inventoryId(),fingerprint,records.serialize(result),200),now); return result;
        });
    }
    private Map<String,Long> counts(String sql,UUID est,LocalDate from,LocalDate through) {
        var result=new java.util.LinkedHashMap<String,Long>();jdbc.query(sql,rs->{result.put(rs.getString(1),rs.getLong(2));},bytes(est),from,through);return Map.copyOf(result);
    }

    public SessionResult createSession(UUID establishment, StaffPrincipal caller, SessionChange change, UUID key) {
        return saveSession(establishment, caller, null, change, key);
    }

    /** Replace only a future, uncommitted scheduled session. Existing bookings and operational obligations are immutable. */
    public SessionResult updateSession(UUID establishment, StaffPrincipal caller, UUID sessionId, SessionChange change, UUID key) {
        if (sessionId == null) throw BusinessProblem.missing();
        return saveSession(establishment, caller, sessionId, change, key);
    }

    private SessionResult saveSession(UUID establishment, StaffPrincipal caller, UUID existingSession,
                                      SessionChange change, UUID key) {
        return commands.execute(establishment,now->{
            var actor=authorize(establishment,caller,StaffRole.ADMINISTRATOR);Tenants.requireSetup(jdbc,establishment);
            requirePermission(establishment,actor.id(),"SESSIONS_MANAGE");
            requirePermission(establishment,actor.id(),"COUNTERS_MANAGE");
            requirePermission(establishment,actor.id(),"CAPACITY_MANAGE");
            if(change.services()==null || change.services().isEmpty() || (change.counterIds()==null || change.counterIds().isEmpty())
                    && (change.staffedIntervals()==null || change.staffedIntervals().isEmpty()))
                throw new BusinessProblem(400,"VALIDATION_FAILED","Choose at least one service and staffed counter.");
            if(change.services().size()>100 || (change.staffedIntervals()!=null&&change.staffedIntervals().size()>100)
                    || (change.counterIds()!=null&&change.counterIds().size()>100)
                    || change.services().stream().anyMatch(c->c==null||c.serviceId()==null||c.mode()==null))
                throw new BusinessProblem(400,"VALIDATION_FAILED","The session configuration is invalid.");
            var fp=records.fingerprint(existingSession == null ? change : List.of(existingSession, change));var replay=records.find(actor,"ADMIN_SESSION",key);
            if(replay.isPresent()){CommandRecords.requireSame(replay.get(),fp);return records.deserialize(replay.get().safeResult(),SessionResult.class);}
            long version=profileState(establishment).version();
            if(change.expectedVersion()!=version) throw invalid("Refresh the configuration before saving.");
            var zone=java.time.ZoneId.of(profileState(establishment).zone());
            var open=change.opensAt();var end=change.scheduledEndAt();var grace=change.graceSupportUntil();
            if(change.businessDate()==null || open==null || end==null || grace==null || !open.isAfter(now) || !open.isBefore(end) || end.isAfter(grace)
                    || !open.atZone(zone).toLocalDate().equals(change.businessDate()) || !end.atZone(zone).toLocalDate().equals(change.businessDate())
                    || change.reservationPercent()<0 || change.walkInPercent()<0 || change.bufferPercent()<0
                    || change.reservationPercent()+change.walkInPercent()+change.bufferPercent()!=100)
                throw new BusinessProblem(400,"VALIDATION_FAILED","Session times, timezone or capacity allocation are invalid.");
            if(change.ordinaryCutoffAt()!=null && (change.ordinaryCutoffAt().isBefore(open)||change.ordinaryCutoffAt().isAfter(end)))
                throw new BusinessProblem(400,"VALIDATION_FAILED","Ordinary cutoff must fall within the operating session.");
            if(change.lateRecoveryCutoffAt()!=null && (change.lateRecoveryCutoffAt().isBefore(open)||change.lateRecoveryCutoffAt().isAfter(end)))
                throw new BusinessProblem(400,"VALIDATION_FAILED","Recovery cutoff must fall within the operating session.");
            if(change.services().stream().map(SessionServiceConfig::serviceId).distinct().count()!=change.services().size())
                throw new BusinessProblem(400,"VALIDATION_FAILED","A service may appear only once per session.");
            UUID sid=existingSession == null ? UUID.randomUUID() : existingSession;byte[] est=bytes(establishment),session=bytes(sid);
            if (existingSession == null) {
                try {
                    jdbc.update("""
                        INSERT INTO operating_session(id,est_id,business_date,zone,open_at,scheduled_end_at,grace_support_until,
                        reservation_percent,walk_in_percent,buffer_percent,ordinary_cutoff_at,late_recovery_cutoff_at)
                        VALUES (?,?,?,?,?,?,?,?,?,?,?,?)
                        """,session,est,change.businessDate(),zone.getId(),Timestamp.from(open),Timestamp.from(end),Timestamp.from(grace),
                            change.reservationPercent(),change.walkInPercent(),change.bufferPercent(),ts(change.ordinaryCutoffAt()),ts(change.lateRecoveryCutoffAt()));
                } catch(org.springframework.dao.DuplicateKeyException duplicate){throw invalid("An operating session already exists for this date and opening time.");}
            } else {
                var eligible = jdbc.query("""
                    SELECT id FROM operating_session WHERE est_id=? AND id=? AND phase='SCHEDULED' AND open_at>CURRENT_TIMESTAMP(6) FOR UPDATE
                    """, (rs,n)->rs.getBytes(1), est, session);
                if (eligible.isEmpty()) throw invalid("Only a future scheduled session can be edited.");
                boolean committed = Boolean.TRUE.equals(jdbc.queryForObject("""
                    SELECT EXISTS(SELECT 1 FROM reservation r JOIN booking_inventory i ON i.est_id=r.est_id AND i.id=r.inventory_id
                      JOIN session_service ss ON ss.est_id=i.est_id AND ss.id=i.session_service_id WHERE ss.est_id=? AND ss.session_id=?)
                    OR EXISTS(SELECT 1 FROM ticket t JOIN session_service ss ON ss.est_id=t.est_id AND ss.id=t.session_service_id WHERE ss.est_id=? AND ss.session_id=?)
                    OR EXISTS(SELECT 1 FROM assignment a JOIN ticket t ON t.est_id=a.est_id AND t.id=a.ticket_id
                      JOIN session_service ss ON ss.est_id=t.est_id AND ss.id=t.session_service_id WHERE ss.est_id=? AND ss.session_id=?)
                    """, Boolean.class, est, session, est, session, est, session));
                if (committed) throw invalid("Resolve existing customer and service obligations before editing this session.");
                jdbc.update("DELETE i FROM booking_inventory i JOIN session_service ss ON ss.est_id=i.est_id AND ss.id=i.session_service_id WHERE ss.est_id=? AND ss.session_id=?", est, session);
                jdbc.update("DELETE FROM session_service WHERE est_id=? AND session_id=?", est, session);
                jdbc.update("DELETE FROM staffed_interval WHERE est_id=? AND session_id=?", est, session);
                try {
                    jdbc.update("""
                        UPDATE operating_session SET business_date=?,zone=?,open_at=?,scheduled_end_at=?,grace_support_until=?,
                          reservation_percent=?,walk_in_percent=?,buffer_percent=?,ordinary_cutoff_at=?,late_recovery_cutoff_at=?
                        WHERE est_id=? AND id=?
                        """,change.businessDate(),zone.getId(),Timestamp.from(open),Timestamp.from(end),Timestamp.from(grace),
                        change.reservationPercent(),change.walkInPercent(),change.bufferPercent(),ts(change.ordinaryCutoffAt()),ts(change.lateRecoveryCutoffAt()),est,session);
                } catch(org.springframework.dao.DuplicateKeyException duplicate){throw invalid("An operating session already exists for this date and opening time.");}
            }
            List<SessionStaffing> staffing=change.staffedIntervals()==null||change.staffedIntervals().isEmpty()
                    ?change.counterIds().stream().distinct().map(counter->new SessionStaffing(counter,open,grace)).toList():change.staffedIntervals();
            if(staffing.stream().anyMatch(java.util.Objects::isNull)) throw new BusinessProblem(400,"VALIDATION_FAILED","The staffed intervals are invalid.");
            var staffedCounters=staffing.stream().map(SessionStaffing::counterId).distinct().toList();
            if(staffing.stream().anyMatch(i->i.counterId()==null||i.startsAt()==null||i.endsAt()==null||!i.startsAt().isBefore(i.endsAt())||i.startsAt().isBefore(open)||i.endsAt().isAfter(grace)))
                throw new BusinessProblem(400,"VALIDATION_FAILED","Staffed intervals must fit within operating and grace hours.");
            for(int i=0;i<staffing.size();i++) for(int j=i+1;j<staffing.size();j++) {
                var a=staffing.get(i);var b=staffing.get(j);
                if(a.counterId().equals(b.counterId())&&a.startsAt().isBefore(b.endsAt())&&b.startsAt().isBefore(a.endsAt())) throw new BusinessProblem(400,"VALIDATION_FAILED","Staffed intervals for a counter cannot overlap.");
            }
            for(UUID counter:staffedCounters) {
                if(!Boolean.TRUE.equals(jdbc.queryForObject("SELECT EXISTS(SELECT 1 FROM counter WHERE est_id=? AND id=? AND operational_state='OPEN')",Boolean.class,est,bytes(counter)))) throw BusinessProblem.missing();
                if(!Boolean.TRUE.equals(jdbc.queryForObject("SELECT EXISTS(SELECT 1 FROM staff_counter WHERE est_id=? AND counter_id=?)",Boolean.class,est,bytes(counter)))) throw invalid("Staffed counters require an authorized staff assignment.");
            }
            for(var interval:staffing) jdbc.update("INSERT INTO staffed_interval(id,session_id,counter_id,starts_at,ends_at,est_id) VALUES (?,?,?,?,?,?)",bytes(UUID.randomUUID()),session,bytes(interval.counterId()),Timestamp.from(interval.startsAt()),Timestamp.from(interval.endsAt()),est);
            int generated=0;
            for(var cfg:change.services()) {
                if(cfg.mode()==null) throw new BusinessProblem(400,"VALIDATION_FAILED","Choose a supported booking mode.");
                requirePermission(establishment,actor.id(),"BOOKING_MODE_MANAGE");
                var svc=jdbc.query("SELECT duration_minutes FROM service WHERE est_id=? AND id=? AND enabled",(r,n)->r.getInt(1),est,bytes(cfg.serviceId())).stream().findFirst().orElseThrow(BusinessProblem::missing);
                String counterMarks=String.join(",",java.util.Collections.nCopies(staffedCounters.size(),"?"));
                var counterArgs=new java.util.ArrayList<Object>();counterArgs.add(est);counterArgs.add(bytes(cfg.serviceId()));
                staffedCounters.forEach(value->counterArgs.add(bytes(value)));
                if(!Boolean.TRUE.equals(jdbc.queryForObject("SELECT EXISTS(SELECT 1 FROM counter_service WHERE est_id=? AND service_id=? AND counter_id IN ("+counterMarks+"))",Boolean.class,counterArgs.toArray()))) throw invalid("Each service needs a compatible staffed counter.");
                var compatibleCounters=Set.copyOf(jdbc.query("SELECT counter_id FROM counter_service WHERE est_id=? AND service_id=? AND counter_id IN ("+counterMarks+")",
                        (rs,n)->fromBytes(rs.getBytes(1)),counterArgs.toArray()));
                if(cfg.mode()==BookingMode.TIME_WINDOW_BASED) {
                    requirePermission(establishment,actor.id(),"ARRIVAL_WINDOW_POLICY_MANAGE");
                    if(cfg.arrivalWindowMinutes()==null||cfg.arrivalWindowMinutes()<1||cfg.arrivalWindowMinutes()>240||cfg.bookingCutoffMinutesBeforeSlot()==null||cfg.bookingCutoffMinutesBeforeSlot()<0||cfg.bookingCutoffMinutesBeforeSlot()>1440||cfg.sequenceBookingCutoff()!=null||cfg.sequenceAdmissionCutoff()!=null) throw new BusinessProblem(400,"VALIDATION_FAILED","Configure a supported arrival window and booking cutoff.");
                } else if(cfg.arrivalWindowMinutes()!=null || cfg.bookingCutoffMinutesBeforeSlot()!=null || (cfg.sequenceBookingCutoff()!=null && (cfg.sequenceBookingCutoff().isAfter(open)||cfg.sequenceBookingCutoff().isBefore(open.minusSeconds(86400))))
                        || (cfg.sequenceAdmissionCutoff()!=null && (cfg.sequenceAdmissionCutoff().isBefore(open)||cfg.sequenceAdmissionCutoff().isAfter(end)))) throw new BusinessProblem(400,"VALIDATION_FAILED","Sequence cutoffs are invalid.");
                UUID ssid=UUID.randomUUID();
                jdbc.update("""
                    INSERT INTO session_service(id,session_id,service_id,mode,duration_minutes,est_id,arrival_window_minutes,sequence_booking_cutoff,sequence_admission_cutoff)
                    VALUES (?,?,?,?,?,?,?,?,?)
                    """,bytes(ssid),session,bytes(cfg.serviceId()),cfg.mode().name(),svc,est,
                    cfg.arrivalWindowMinutes(),ts(cfg.sequenceBookingCutoff()),ts(cfg.sequenceAdmissionCutoff()));
                if(cfg.mode()==BookingMode.SEQUENCE_BASED) {
                    int cap=capacityFor(staffing,compatibleCounters,open,end,end,change.reservationPercent(),svc,false);
                    if(cap<1) throw invalid("The staffed counter capacity cannot serve this sequence configuration.");
                    jdbc.update("INSERT INTO booking_inventory(id,session_service_id,slot_start,slot_end,booking_cutoff,claim_deadline,unit_cap,est_id) VALUES (?,?,?,?,?,?,?,?)",
                        bytes(UUID.randomUUID()),bytes(ssid),Timestamp.from(open),Timestamp.from(end),Timestamp.from(open),Timestamp.from(grace),cap,est);generated++;
                } else {
                    int width=cfg.arrivalWindowMinutes();
                    for(Instant slot=open;!slot.plus(width,ChronoUnit.MINUTES).isAfter(end);slot=slot.plus(width,ChronoUnit.MINUTES)) {
                        Instant slotEnd=slot.plus(width,ChronoUnit.MINUTES); Instant deadline=slotEnd.plus(svc,ChronoUnit.MINUTES);
                        if(deadline.isAfter(grace)) deadline=grace;
                        int cap=capacityFor(staffing,compatibleCounters,slot,slotEnd,deadline,change.reservationPercent(),svc,true);
                        if(cap<1) throw invalid("Staffed capacity cannot support every configured arrival window and service duration.");
                        Instant cutoff=slot.minusSeconds(cfg.bookingCutoffMinutesBeforeSlot()*60L);
                        if(cutoff.isBefore(open.minusSeconds(86400))) cutoff=open.minusSeconds(86400);
                        jdbc.update("INSERT INTO booking_inventory(id,session_service_id,slot_start,slot_end,booking_cutoff,claim_deadline,unit_cap,est_id) VALUES (?,?,?,?,?,?,?,?)",
                            bytes(UUID.randomUUID()),bytes(ssid),Timestamp.from(slot),Timestamp.from(slotEnd),Timestamp.from(cutoff),Timestamp.from(deadline),cap,est);generated++;
                    }
                    if(generated==0) throw new BusinessProblem(400,"VALIDATION_FAILED","No complete arrival window fits the session.");
                }
            }
            jdbc.update("UPDATE establishment SET config_version=config_version+1 WHERE id=?",est);
            var result=new SessionResult(sid,version+1,generated);UUID op=UUID.randomUUID();
            records.audit(actor,"ADMIN_SESSION",op,"OPERATING_SESSION",sid,"FUTURE_CONFIGURATION",Map.of("inventoryRows",generated,"version",version+1),now);
            records.write(actor,"ADMIN_SESSION",key,new Outcome(op,sid,fp,records.serialize(result),201),now);return result;
        });
    }
    private static Timestamp ts(Instant value){return value==null?null:Timestamp.from(value);}

    /** Mirrors WindowInventory's per-counter reservation allocation for the candidate slot. */
    private static int capacityFor(List<SessionStaffing> intervals, Set<UUID> compatible, Instant start, Instant budgetEnd,
                                   Instant coverageEnd,
                                   int reservationPercent, int serviceDurationMinutes, boolean requireFullCoverage) {
        var minutes=new java.util.HashMap<UUID,Long>();
        for (var interval:intervals) {
            if (!compatible.contains(interval.counterId())) continue;
            if (requireFullCoverage && (interval.startsAt().isAfter(start) || interval.endsAt().isBefore(coverageEnd))) continue;
            Instant actualStart=interval.startsAt().isAfter(start)?interval.startsAt():start;
            Instant actualEnd=interval.endsAt().isBefore(budgetEnd)?interval.endsAt():budgetEnd;
            if (actualStart.isBefore(actualEnd)) minutes.merge(interval.counterId(),Duration.between(actualStart,actualEnd).toMinutes(),Long::sum);
        }
        long units=0;
        for (long staffedMinutes:minutes.values()) units+=staffedMinutes*reservationPercent/100/serviceDurationMinutes;
        return Math.toIntExact(Math.min(Integer.MAX_VALUE,units));
    }

    public List<ServiceView> services(UUID establishment, StaffPrincipal caller) {
        var actor=authorize(establishment,caller,StaffRole.ADMINISTRATOR);Tenants.requireSetup(jdbc,establishment);
        requireAnyPermission(establishment,actor.id(),"SERVICES_MANAGE","SERVICE_DURATION_MANAGE");
        return jdbc.query("SELECT id,code,label,duration_minutes,enabled FROM service WHERE est_id=? ORDER BY code",
                (r,n)->new ServiceView(fromBytes(r.getBytes(1)),r.getString(2),r.getString(3),r.getInt(4),r.getBoolean(5)),bytes(establishment));
    }

    public ServiceResult configureService(UUID establishment, StaffPrincipal caller, ServiceChange change, UUID key) {
        return commands.execute(establishment,now->{
            var actor=authorize(establishment,caller,StaffRole.ADMINISTRATOR);Tenants.requireSetup(jdbc,establishment);
            if(change.id()==null || change.label()!=null || change.enabled()!=null) requirePermission(establishment,actor.id(),"SERVICES_MANAGE");
            if(change.durationMinutes()!=null) requirePermission(establishment,actor.id(),"SERVICE_DURATION_MANAGE");
            var fingerprint=records.fingerprint(change);var replay=records.find(actor,"ADMIN_SERVICE",key);
            if(replay.isPresent()){CommandRecords.requireSame(replay.get(),fingerprint);return records.deserialize(replay.get().safeResult(),ServiceResult.class);}
            if(profileState(establishment).version()!=change.expectedVersion()) throw invalid("Refresh the configuration before saving.");
            if(change.label()!=null && (change.label().isBlank() || change.label().length()>100 || change.label().chars().anyMatch(Character::isISOControl)))
                throw new BusinessProblem(400,"VALIDATION_FAILED","Enter a valid service label.");
            if(change.durationMinutes()!=null && change.durationMinutes()<1) throw new BusinessProblem(400,"VALIDATION_FAILED","Enter a valid service duration.");
            UUID id=change.id();
            if(id==null){
                if(change.code()==null || !change.code().matches("[A-Za-z0-9_-]{1,32}") || change.label()==null || change.durationMinutes()==null || change.enabled()==null)
                    throw new BusinessProblem(400,"VALIDATION_FAILED","Complete the service details.");
                id=UUID.randomUUID();
                try {jdbc.update("INSERT INTO service(id,est_id,code,label,duration_minutes,enabled) VALUES (?,?,?,?,?,?)",bytes(id),bytes(establishment),change.code(),change.label().strip(),change.durationMinutes(),change.enabled());}
                catch(org.springframework.dao.DuplicateKeyException duplicate){throw invalid("That service code is already in use.");}
            } else {
                if(change.code()!=null || (change.label()==null && change.durationMinutes()==null && change.enabled()==null)) throw new BusinessProblem(400,"VALIDATION_FAILED","Choose a supported service change.");
                var current=serviceState(establishment,id);
                if(Boolean.FALSE.equals(change.enabled()) && Boolean.TRUE.equals(jdbc.queryForObject("""
                        SELECT EXISTS(SELECT 1 FROM session_service ss JOIN operating_session os ON os.id=ss.session_id AND os.est_id=ss.est_id
                          WHERE ss.est_id=? AND ss.service_id=? AND os.phase<>'FINALIZED')
                          OR EXISTS(SELECT 1 FROM ticket t JOIN session_service ss ON ss.id=t.session_service_id AND ss.est_id=t.est_id
                          WHERE ss.est_id=? AND ss.service_id=? AND t.status<>'COMPLETED')
                          OR EXISTS(SELECT 1 FROM reservation r JOIN booking_inventory i ON i.id=r.inventory_id AND i.est_id=r.est_id
                          JOIN session_service ss ON ss.id=i.session_service_id AND ss.est_id=i.est_id
                          WHERE ss.est_id=? AND ss.service_id=? AND r.status IN ('CONFIRMED','CLAIMED'))
                          OR EXISTS(SELECT 1 FROM missed_visit_recovery m JOIN reservation r ON r.id=m.missed_reservation_id AND r.est_id=m.est_id
                          JOIN booking_inventory i ON i.id=r.inventory_id AND i.est_id=r.est_id
                          JOIN session_service ss ON ss.id=i.session_service_id AND ss.est_id=i.est_id
                          WHERE ss.est_id=? AND ss.service_id=? AND NOT m.late_completed)
                        """,Boolean.class,bytes(establishment),bytes(id),bytes(establishment),bytes(id),bytes(establishment),bytes(id),bytes(establishment),bytes(id)))) throw invalid("Resolve related visits and sessions before disabling this service.");
                jdbc.update("UPDATE service SET label=?,duration_minutes=?,enabled=? WHERE est_id=? AND id=?",
                        change.label()==null?current.label():change.label().strip(),change.durationMinutes()==null?current.durationMinutes():change.durationMinutes(),
                        change.enabled()==null?current.enabled():change.enabled(),bytes(establishment),bytes(id));
            }
            jdbc.update("UPDATE establishment SET config_version=config_version+1 WHERE id=?",bytes(establishment));
            var result=new ServiceResult(serviceState(establishment,id),change.expectedVersion()+1);UUID operation=UUID.randomUUID();
            records.audit(actor,"ADMIN_SERVICE",operation,"CONFIGURATION",id,"FUTURE_CONFIGURATION",Map.of("version",result.version()),now);
            records.write(actor,"ADMIN_SERVICE",key,new Outcome(operation,id,fingerprint,records.serialize(result),200),now);return result;
        });
    }
    private ServiceView serviceState(UUID establishment, UUID id) {
        return jdbc.query("SELECT id,code,label,duration_minutes,enabled FROM service WHERE est_id=? AND id=?",
                (r,n)->new ServiceView(fromBytes(r.getBytes(1)),r.getString(2),r.getString(3),r.getInt(4),r.getBoolean(5)),bytes(establishment),bytes(id)).stream().findFirst().orElseThrow(BusinessProblem::missing);
    }

    public List<CounterView> counters(UUID establishment, StaffPrincipal caller) {
        var actor=authorize(establishment,caller,StaffRole.ADMINISTRATOR);Tenants.requireSetup(jdbc,establishment);
        requireAnyPermission(establishment,actor.id(),"COUNTERS_MANAGE","COUNTER_SERVICE_COMPATIBILITY_MANAGE");
        return jdbc.query("SELECT id,code,label FROM counter WHERE est_id=? ORDER BY code",
                (r,n)->new CounterView(fromBytes(r.getBytes(1)),r.getString(2),r.getString(3),
                        jdbc.query("SELECT s.label FROM counter_service cs JOIN service s ON s.est_id=cs.est_id AND s.id=cs.service_id WHERE cs.est_id=? AND cs.counter_id=? ORDER BY s.code",
                                (service,row)->service.getString(1),bytes(establishment),r.getBytes(1))),bytes(establishment));
    }

    public CounterResult configureCounter(UUID establishment, StaffPrincipal caller, CounterChange change, UUID key) {
        return commands.execute(establishment,now->{
            var actor=authorize(establishment,caller,StaffRole.ADMINISTRATOR);Tenants.requireSetup(jdbc,establishment);
            if(change.action()==null || !List.of("CREATE","RENAME","LINK","UNLINK").contains(change.action()))
                throw new BusinessProblem(400,"VALIDATION_FAILED","Choose a supported counter change.");
            boolean compatibility=change.action().equals("LINK") || change.action().equals("UNLINK");
            requirePermission(establishment,actor.id(),compatibility?"COUNTER_SERVICE_COMPATIBILITY_MANAGE":"COUNTERS_MANAGE");
            var fingerprint=records.fingerprint(change);var replay=records.find(actor,"ADMIN_COUNTER",key);
            if(replay.isPresent()){CommandRecords.requireSame(replay.get(),fingerprint);return records.deserialize(replay.get().safeResult(),CounterResult.class);}
            if(profileState(establishment).version()!=change.expectedVersion()) throw invalid("Refresh the configuration before saving.");
            UUID id=change.counterId();
            if(change.action().equals("CREATE")) {
                if(id!=null || change.serviceId()!=null || change.code()==null || !change.code().matches("[A-Za-z0-9_-]{1,48}") || !validLabel(change.label()))
                    throw new BusinessProblem(400,"VALIDATION_FAILED","Complete the counter details.");
                id=UUID.randomUUID();
                try { jdbc.update("INSERT INTO counter(id,est_id,code,label) VALUES (?,?,?,?)",bytes(id),bytes(establishment),change.code(),change.label().strip()); }
                catch(org.springframework.dao.DuplicateKeyException duplicate){throw invalid("That counter code is already in use.");}
            } else {
                if(id==null || change.code()!=null || !Boolean.TRUE.equals(jdbc.queryForObject("SELECT EXISTS(SELECT 1 FROM counter WHERE est_id=? AND id=?)",Boolean.class,bytes(establishment),bytes(id)))) throw BusinessProblem.missing();
                if(change.action().equals("RENAME")) {
                    if(change.serviceId()!=null || !validLabel(change.label())) throw new BusinessProblem(400,"VALIDATION_FAILED","Enter a valid counter label.");
                    jdbc.update("UPDATE counter SET label=? WHERE est_id=? AND id=?",change.label().strip(),bytes(establishment),bytes(id));
                } else {
                    if(change.serviceId()==null || change.label()!=null) throw new BusinessProblem(400,"VALIDATION_FAILED","Choose a service.");
                    serviceState(establishment,change.serviceId());
                    if(change.action().equals("UNLINK") && Boolean.TRUE.equals(jdbc.queryForObject("""
                            SELECT EXISTS(SELECT 1 FROM staffed_interval si JOIN operating_session os ON os.est_id=si.est_id AND os.id=si.session_id
                                JOIN session_service ss ON ss.est_id=os.est_id AND ss.session_id=os.id
                                WHERE si.est_id=? AND si.counter_id=? AND ss.service_id=? AND os.phase<>'FINALIZED')
                              OR EXISTS(SELECT 1 FROM assignment a JOIN ticket t ON t.est_id=a.est_id AND t.id=a.ticket_id
                                JOIN session_service ss ON ss.est_id=t.est_id AND ss.id=t.session_service_id
                                WHERE a.est_id=? AND a.counter_id=? AND ss.service_id=? AND a.active_ticket_id IS NOT NULL)
                              OR EXISTS(SELECT 1 FROM staffed_interval si JOIN session_service ss ON ss.est_id=si.est_id AND ss.session_id=si.session_id
                                JOIN booking_inventory i ON i.est_id=ss.est_id AND i.session_service_id=ss.id
                                JOIN reservation r ON r.est_id=i.est_id AND r.inventory_id=i.id
                                WHERE si.est_id=? AND si.counter_id=? AND ss.service_id=? AND r.status IN ('CONFIRMED','CLAIMED'))
                            """,Boolean.class,bytes(establishment),bytes(id),bytes(change.serviceId()),bytes(establishment),bytes(id),bytes(change.serviceId()),bytes(establishment),bytes(id),bytes(change.serviceId()))))
                        throw invalid("Resolve related sessions and assignments before changing compatibility.");
                    int changed=change.action().equals("LINK")
                            ?jdbc.update("INSERT INTO counter_service(est_id,counter_id,service_id) SELECT ?,?,? WHERE NOT EXISTS(SELECT 1 FROM counter_service WHERE est_id=? AND counter_id=? AND service_id=?)",bytes(establishment),bytes(id),bytes(change.serviceId()),bytes(establishment),bytes(id),bytes(change.serviceId()))
                            :jdbc.update("DELETE FROM counter_service WHERE est_id=? AND counter_id=? AND service_id=?",bytes(establishment),bytes(id),bytes(change.serviceId()));
                    if(changed!=1) throw invalid("Compatibility is already in that state.");
                }
            }
            jdbc.update("UPDATE establishment SET config_version=config_version+1 WHERE id=?",bytes(establishment));
            var result=new CounterResult(id,change.expectedVersion()+1);UUID operation=UUID.randomUUID();
            records.audit(actor,"ADMIN_COUNTER",operation,"CONFIGURATION",id,"FUTURE_CONFIGURATION",Map.of("action",change.action(),"version",result.version()),now);
            records.write(actor,"ADMIN_COUNTER",key,new Outcome(operation,id,fingerprint,records.serialize(result),200),now);return result;
        });
    }
    private static boolean validLabel(String value) {
        return value!=null && !value.isBlank() && value.length()<=100 && value.chars().noneMatch(Character::isISOControl);
    }

    public ConfigState configure(UUID establishment, StaffPrincipal caller, ConfigChange change, UUID key) {
        return commands.execute(establishment, now -> {
            var actor = authorize(establishment, caller, StaffRole.ADMINISTRATOR);
            Tenants.requireSetup(jdbc, establishment);
            if (change.policy() != null) requirePermission(establishment, actor.id(), "SCHEDULING_POLICY_MANAGE");
            if (change.counterId() != null) requirePermission(establishment, actor.id(), "COUNTERS_MANAGE");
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
        var actor = authorize(establishment, caller, administration ? StaffRole.ADMINISTRATOR : StaffRole.SUPERVISOR);
        if (administration) requirePermission(establishment, actor.id(), "TENANT_AUDIT_VIEW");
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
        var current = directory.current(establishment, caller.id()).filter(caller::hasSameAuthority)
                .filter(value -> hasRole(value, role)).orElseThrow(BusinessProblem::forbidden);
        return new Actor(establishment, current.id(), "STAFF", role.name());
    }

    private void requirePermission(UUID establishment, UUID staff, String permission) {
        if (!Boolean.TRUE.equals(jdbc.queryForObject("""
                SELECT EXISTS(SELECT 1 FROM tenant_permission_grant grant_row
                    JOIN tenant_permission_ceiling ceiling
                      ON ceiling.est_id=grant_row.est_id AND ceiling.permission_code=grant_row.permission_code
                    WHERE grant_row.est_id=? AND grant_row.staff_id=? AND grant_row.permission_code=?)
                """, Boolean.class, bytes(establishment), bytes(staff), permission))) {
            throw BusinessProblem.forbidden();
        }
    }

    private void requireAnyPermission(UUID establishment, UUID staff, String first, String second) {
        if (!Boolean.TRUE.equals(jdbc.queryForObject("""
                SELECT EXISTS(SELECT 1 FROM tenant_permission_grant g
                    JOIN tenant_permission_ceiling c ON c.est_id=g.est_id AND c.permission_code=g.permission_code
                    WHERE g.est_id=? AND g.staff_id=? AND g.permission_code IN (?,?))
                """, Boolean.class, bytes(establishment), bytes(staff), first, second))) {
            throw BusinessProblem.forbidden();
        }
    }

    private static boolean hasRole(StaffPrincipal principal, StaffRole role) {
        return principal.getAuthorities().stream().anyMatch(grant -> grant.getAuthority().equals("ROLE_" + role.name()));
    }

    private static BusinessProblem invalid(String detail) {
        return BusinessProblem.conflict("INVALID_STATE_TRANSITION", detail);
    }
}
