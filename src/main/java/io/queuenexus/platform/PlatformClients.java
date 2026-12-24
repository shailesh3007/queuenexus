package io.queuenexus.platform;

import static io.queuenexus.shared.BinaryUuid.bytes;
import static io.queuenexus.shared.BinaryUuid.fromBytes;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.queuenexus.reliability.CommandRecords;
import io.queuenexus.shared.BusinessProblem;
import io.queuenexus.tenant.TenantSlug;
import java.time.Clock;
import java.time.ZoneId;
import java.sql.Timestamp;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Service
class PlatformClients {
    interface StrictRequest {
        @com.fasterxml.jackson.annotation.JsonAnySetter
        default void unknown(String name, Object value) { throw new IllegalArgumentException("Unexpected request field"); }
    }
    record Create(String code, String name, String slug, String zone, String policy) implements StrictRequest { }
    record Client(UUID id, String code, String name, String slug, String zone, String policy, String lifecycle, String entitlement) { }
    record Change(String state) implements StrictRequest { }
    record Ceiling(Set<String> permissions) implements StrictRequest { }
    record InitialAdmin(String username, String password, List<String> permissions) implements StrictRequest {
        @Override public String toString() { return "InitialAdmin[private]"; }
    }
    record AdminCreated(UUID staffId, String username) { }
    record FeaturedChange(boolean publish, boolean withdrawConsent, String industry,
                          String description, String website, String consentReference,
                          java.time.Instant consentAt, Integer displayOrder) implements StrictRequest {
        @Override public String toString() { return "FeaturedChange[private]"; }
    }
    record Featured(UUID clientId, String state, String industry, String description,
                    String website, boolean consentRecorded, Integer displayOrder) { }
    record Audit(UUID id, UUID actorId, String action, String targetKind, UUID targetId, String reason, java.time.Instant recordedAt) { }
    static final Set<String> PERMISSIONS=Set.of("BUSINESS_PROFILE_MANAGE","PORTAL_BRANDING_MANAGE","SERVICES_MANAGE",
        "SERVICE_DURATION_MANAGE","SESSIONS_MANAGE","ARRIVAL_WINDOW_POLICY_MANAGE","BOOKING_MODE_MANAGE",
        "CAPACITY_MANAGE","COUNTERS_MANAGE","COUNTER_SERVICE_COMPATIBILITY_MANAGE","STAFF_ACCOUNTS_MANAGE",
        "STAFF_ROLE_ASSIGN","SCHEDULING_POLICY_MANAGE","OPERATIONAL_REPORTS_VIEW","TENANT_AUDIT_VIEW");
    private final JdbcTemplate jdbc; private final TransactionTemplate tx; private final Clock clock; private final CommandRecords records; private final ObjectMapper json; private final PlatformFingerprints fingerprints; private final PasswordEncoder passwords;
    PlatformClients(JdbcTemplate jdbc,TransactionTemplate tx,Clock clock,CommandRecords records,ObjectMapper json, PlatformFingerprints fingerprints, PasswordEncoder passwords) {
        this.jdbc=jdbc;this.tx=tx;this.clock=clock;this.records=records;this.json=json;this.fingerprints=fingerprints;this.passwords=passwords;
    }
    private void current(PlatformSecurity.Principal actor) {
        if (actor==null || jdbc.query("SELECT id FROM platform_admin_account WHERE id=? AND enabled AND auth_version=? FOR UPDATE",
                (r,n)->r.getBytes(1),bytes(actor.id()),actor.version()).isEmpty()) throw BusinessProblem.forbidden();
    }
    private void coordination(UUID id) {
        if(jdbc.query("SELECT est_id FROM est_coordination WHERE est_id=? FOR UPDATE",(r,n)->r.getBytes(1),bytes(id)).isEmpty()) throw BusinessProblem.missing();
    }
    private record Prior(byte[] fingerprint, String keyId, String result, java.time.Instant expires) { }
    private <T> T mutation(PlatformSecurity.Principal actor, String action, UUID key, Object input, Class<T> type, Supplier<T> apply, java.util.function.Function<T,UUID> target) {
        return mutation(actor,action,key,ignored -> records.fingerprint(input),() -> null,action.equals("CLIENT_CREATE") ? 201 : 200,type,apply,target);
    }
    private <T> T mutation(PlatformSecurity.Principal actor, String action, UUID key,
            java.util.function.Function<String,byte[]> fingerprint, Supplier<String> keySupplier, int statusCode,
            Class<T> type, Supplier<T> apply, java.util.function.Function<T,UUID> target) {
        if(key==null || key.version()!=4 || key.variant()!=2)
            throw new BusinessProblem(400,"VALIDATION_FAILED","A random UUID operation key is required.");
        for (int attempt=1;;attempt++) try { return tx.execute(status->{
            current(actor);
            var now=clock.instant();
            var old=jdbc.query("SELECT fingerprint,fingerprint_key_id,safe_result,expires_at FROM platform_operation_outcome WHERE actor_id=? AND operation=? AND client_key=? FOR UPDATE",
                    (rs,n)->new Prior(rs.getBytes(1),rs.getString(2),rs.getString(3),rs.getTimestamp(4).toInstant()),bytes(actor.id()),action,bytes(key));
            if(!old.isEmpty()) {
                var previous=old.getFirst();
                if(!now.isBefore(previous.expires())) throw BusinessProblem.conflict("IDEMPOTENCY_KEY_EXPIRED","The operation key has expired.");
                if(!MessageDigest.isEqual(previous.fingerprint(),fingerprint.apply(previous.keyId()))) throw BusinessProblem.conflict("IDEMPOTENCY_KEY_CONFLICT","The operation key was used for a different request.");
                return records.deserialize(previous.result(),type);
            }
            if(Boolean.TRUE.equals(jdbc.queryForObject("SELECT EXISTS(SELECT 1 FROM platform_audit WHERE actor_id=? AND action=? AND operation_id=?)",Boolean.class,bytes(actor.id()),action,bytes(key))))
                throw BusinessProblem.conflict("IDEMPOTENCY_KEY_EXPIRED","The operation key has expired.");
            String activeKey=keySupplier.get(); byte[] digest=fingerprint.apply(activeKey);
            T result=apply.get(); UUID resultId=target.apply(result);
            jdbc.update("INSERT INTO platform_audit(id,actor_id,action,target_kind,target_id,reason,safe_attributes,recorded_at,correlation_id,operation_id) VALUES (?,?,?,'ESTABLISHMENT',?,'PLATFORM_AUTHORIZED',JSON_OBJECT(),?,?,?)",
                    bytes(UUID.randomUUID()),bytes(actor.id()),action,bytes(resultId),Timestamp.from(now),bytes(UUID.randomUUID()),bytes(key));
            jdbc.update("INSERT INTO platform_operation_outcome(id,actor_id,operation,client_key,fingerprint,fingerprint_key_id,target_kind,target_id,safe_result,http_status,committed_at,expires_at) VALUES (?,?,?,?,?,?,'ESTABLISHMENT',?,CAST(? AS JSON),?,?,?)",
                    bytes(UUID.randomUUID()),bytes(actor.id()),action,bytes(key),digest,activeKey,bytes(resultId),records.serialize(result),statusCode,Timestamp.from(now),Timestamp.from(now.plus(java.time.Duration.ofDays(30))));
            return result;
        }); } catch(DataIntegrityViolationException duplicate) { throw BusinessProblem.conflict("INVALID_STATE_TRANSITION","The requested client change conflicts with existing data."); }
        catch(org.springframework.dao.DataAccessException failure) {
            if (attempt>=3 || !io.queuenexus.reliability.CommandTransaction.retryable(failure)) throw failure;
        }
    }
    List<Client> list(PlatformSecurity.Principal actor) {
        return tx.execute(status->{ current(actor); return jdbc.query("SELECT id,code,name,tenant_slug,zone,policy,lifecycle_state,manual_entitlement_state FROM establishment ORDER BY name,id",
            (r,n)->new Client(fromBytes(r.getBytes(1)),r.getString(2),r.getString(3),r.getString(4),r.getString(5),r.getString(6),r.getString(7),r.getString(8))); });
    }
    List<Audit> audit(PlatformSecurity.Principal actor) {
        return tx.execute(status->{ current(actor); return jdbc.query("SELECT id,actor_id,action,target_kind,target_id,reason,recorded_at FROM platform_audit ORDER BY recorded_at DESC,id DESC LIMIT 100",
                (r,n)->new Audit(fromBytes(r.getBytes(1)),fromBytes(r.getBytes(2)),r.getString(3),r.getString(4),fromBytes(r.getBytes(5)),r.getString(6),r.getTimestamp(7).toInstant())); });
    }
    Client detail(PlatformSecurity.Principal actor, UUID id) {
        return tx.execute(status->{current(actor);coordination(id);return get(id);});
    }
    Client get(UUID id) {
        return jdbc.query("SELECT id,code,name,tenant_slug,zone,policy,lifecycle_state,manual_entitlement_state FROM establishment WHERE id=?",
            (r,n)->new Client(fromBytes(r.getBytes(1)),r.getString(2),r.getString(3),r.getString(4),r.getString(5),r.getString(6),r.getString(7),r.getString(8)),bytes(id)).stream().findFirst().orElseThrow(BusinessProblem::missing);
    }
    Client create(PlatformSecurity.Principal actor, UUID key, Create input) {
        if(input==null) throw new BusinessProblem(400,"VALIDATION_FAILED","Invalid business details.");
        if(input.code()==null || !input.code().matches("[A-Za-z0-9][A-Za-z0-9_-]{2,47}")) throw new BusinessProblem(400,"VALIDATION_FAILED","Invalid client code.");
        if(input.name()==null || input.name().isBlank() || input.name().length()>100) throw new BusinessProblem(400,"VALIDATION_FAILED","Invalid business name.");
        if(!TenantSlug.valid(input.slug())) throw new BusinessProblem(400,"VALIDATION_FAILED","Invalid workspace slug.");
        if(input.policy()==null || !Set.of("FIFO","ARRIVAL_AWARE_FAIR").contains(input.policy())) throw new BusinessProblem(400,"VALIDATION_FAILED","Invalid scheduling policy.");
        String zone=input.zone()==null ? null : input.zone().strip();
        try {ZoneId.of(zone);} catch(Exception invalid) {throw new BusinessProblem(400,"VALIDATION_FAILED","Invalid business timezone.");}
        Create normalized=new Create(input.code(),input.name(),input.slug(),zone,input.policy());
        return mutation(actor,"CLIENT_CREATE",key,normalized,Client.class,()->{
            UUID id=UUID.randomUUID();jdbc.update("INSERT INTO establishment(id,code,name,tenant_slug,zone,policy,lifecycle_state,manual_entitlement_state) VALUES (?,?,?,?,?,?,'DRAFT','INACTIVE')",bytes(id),normalized.code(),normalized.name(),normalized.slug(),normalized.zone(),normalized.policy());
            jdbc.update("INSERT INTO est_coordination(est_id) VALUES (?)",bytes(id));return get(id);
        },Client::id);
    }
    Client entitlement(PlatformSecurity.Principal actor,UUID key,UUID id,Change change) {
        if(change==null || change.state()==null || !Set.of("ACTIVE","INACTIVE").contains(change.state()))throw new BusinessProblem(400,"VALIDATION_FAILED","Invalid entitlement.");
        return mutation(actor,"CLIENT_ENTITLEMENT",key,List.of(id,change),Client.class,()->{
            coordination(id);Client c=get(id);if(c.lifecycle().equals("ACTIVE") && change.state().equals("INACTIVE"))throw BusinessProblem.conflict("INVALID_STATE_TRANSITION","Suspend the client first.");
            jdbc.update("UPDATE establishment SET manual_entitlement_state=? WHERE id=?",change.state(),bytes(id));return get(id);
        },Client::id);
    }
    Client lifecycle(PlatformSecurity.Principal actor,UUID key,UUID id,Change change) {
        if(change==null || change.state()==null || !Set.of("ACTIVE","SUSPENDED").contains(change.state()))throw new BusinessProblem(400,"VALIDATION_FAILED","Invalid lifecycle.");
        return mutation(actor,"CLIENT_LIFECYCLE",key,List.of(id,change),Client.class,()->{
            coordination(id);Client c=get(id);boolean active=change.state().equals("ACTIVE");
            if(active && (!c.entitlement().equals("ACTIVE") || !(c.lifecycle().equals("DRAFT")||c.lifecycle().equals("SUSPENDED"))))throw BusinessProblem.conflict("INVALID_STATE_TRANSITION","Client cannot be activated.");
            if(!active && !c.lifecycle().equals("ACTIVE"))throw BusinessProblem.conflict("INVALID_STATE_TRANSITION","Client cannot be suspended.");
            if(active && !Boolean.TRUE.equals(jdbc.queryForObject("SELECT EXISTS(SELECT 1 FROM staff_account a JOIN staff_role r ON a.id=r.staff_id AND a.est_id=r.est_id WHERE a.est_id=? AND a.enabled AND r.role='ADMINISTRATOR')",Boolean.class,bytes(id))))throw BusinessProblem.conflict("INVALID_STATE_TRANSITION","An enabled client administrator is required.");
            jdbc.update("UPDATE establishment SET lifecycle_state=?,first_activated_at=IF(?='ACTIVE',COALESCE(first_activated_at,?),first_activated_at) WHERE id=?",change.state(),change.state(),Timestamp.from(clock.instant()),bytes(id));return get(id);
        },Client::id);
    }
    Ceiling ceiling(PlatformSecurity.Principal actor,UUID id) {
        return tx.execute(status->{current(actor);coordination(id);return new Ceiling(Set.copyOf(jdbc.queryForList("SELECT permission_code FROM tenant_permission_ceiling WHERE est_id=?",String.class,bytes(id))));});
    }

    Featured featured(PlatformSecurity.Principal actor, UUID id) {
        return tx.execute(status -> { current(actor); coordination(id); get(id); return featuredState(id); });
    }

    private Featured featuredState(UUID id) {
        return jdbc.query("""
                SELECT industry,public_description,public_website,publication_state,
                       publication_consent_at,consent_reference,display_order
                FROM featured_client_profile WHERE est_id=?
                """, (r,n) -> new Featured(id,r.getString(4),r.getString(1),r.getString(2),
                r.getString(3),r.getTimestamp(5)!=null && r.getString(6)!=null
                        && !r.getString(6).isBlank(),r.getInt(7)),bytes(id))
                .stream().findFirst().orElse(new Featured(id,"UNPUBLISHED",null,null,null,false,null));
    }

    Featured featured(PlatformSecurity.Principal actor, UUID key, UUID id, FeaturedChange change) {
        if (change == null || (change.publish() && change.withdrawConsent()))
            throw new BusinessProblem(400,"VALIDATION_FAILED","Invalid publication request.");
        if (change.publish()) {
            if (change.industry()==null || !change.industry().matches("[A-Za-z0-9][A-Za-z0-9 _-]{0,47}")
                    || change.description()==null || change.description().isBlank()
                    || change.description().length()>280 || change.description().chars().anyMatch(Character::isISOControl)
                    || change.consentReference()==null || change.consentReference().isBlank()
                    || change.consentReference().length()>160 || change.consentReference().chars().anyMatch(Character::isISOControl)
                    || change.consentAt()==null || change.consentAt().isAfter(clock.instant())
                    || change.displayOrder()==null || change.displayOrder()<0 || change.displayOrder()>10000
                    || !safeWebsite(change.website()))
                throw new BusinessProblem(400,"VALIDATION_FAILED","Valid public fields and recorded publication consent are required.");
        }
        return mutation(actor,"CLIENT_FEATURE",key,java.util.List.of(id,change),Featured.class,()->{
            coordination(id);
            var client=get(id);
            if (change.publish() && (!"ACTIVE".equals(client.lifecycle()) || !"ACTIVE".equals(client.entitlement())))
                throw BusinessProblem.forbidden();
            if (change.publish()) {
                jdbc.update("""
                    INSERT INTO featured_client_profile
                    (est_id,industry,public_description,public_website,publication_consent_at,consent_reference,
                     publication_state,display_order,published_by,published_at)
                    VALUES (?,?,?,?,?,?,'PUBLISHED',?,?,?)
                    ON DUPLICATE KEY UPDATE industry=VALUES(industry),public_description=VALUES(public_description),
                     public_website=VALUES(public_website),publication_consent_at=VALUES(publication_consent_at),
                     consent_reference=VALUES(consent_reference),publication_state='PUBLISHED',
                     display_order=VALUES(display_order),published_by=VALUES(published_by),published_at=VALUES(published_at)
                    """,bytes(id),change.industry(),change.description().strip(),change.website(),
                    java.sql.Timestamp.from(change.consentAt()),change.consentReference().strip(),
                    change.displayOrder(),bytes(actor.id()),java.sql.Timestamp.from(clock.instant()));
            } else if (change.withdrawConsent()) {
                jdbc.update("""
                    UPDATE featured_client_profile SET publication_state='UNPUBLISHED',
                    publication_consent_at=NULL,consent_reference=NULL WHERE est_id=?
                    """,bytes(id));
            } else {
                jdbc.update("UPDATE featured_client_profile SET publication_state='UNPUBLISHED' WHERE est_id=?",bytes(id));
            }
            return featuredState(id);
        },Featured::clientId);
    }

    private static boolean safeWebsite(String value) {
        if (value==null) return true;
        if (value.length()>2048 || value.chars().anyMatch(Character::isISOControl)) return false;
        try { var uri=java.net.URI.create(value); return "https".equalsIgnoreCase(uri.getScheme())
                && uri.getHost()!=null && uri.getUserInfo()==null; }
        catch (IllegalArgumentException invalid) { return false; }
    }
    Ceiling ceiling(PlatformSecurity.Principal actor,UUID key,UUID id,Ceiling change) {
        if(change==null||change.permissions()==null||change.permissions().stream().anyMatch(java.util.Objects::isNull)||!PERMISSIONS.containsAll(change.permissions()))throw new BusinessProblem(400,"VALIDATION_FAILED","Invalid permissions.");
        var sorted=change.permissions().stream().sorted().toList();
        return mutation(actor,"CLIENT_CEILING",key,List.of(id,sorted),Ceiling.class,()->{
            coordination(id);get(id);var existing=jdbc.queryForList("SELECT permission_code FROM tenant_permission_ceiling WHERE est_id=?",String.class,bytes(id));
            for(String p:existing)if(!change.permissions().contains(p)){jdbc.update("DELETE FROM tenant_permission_grant WHERE est_id=? AND permission_code=?",bytes(id),p);jdbc.update("DELETE FROM tenant_permission_ceiling WHERE est_id=? AND permission_code=?",bytes(id),p);}
            for(String p:sorted)if(!existing.contains(p))jdbc.update("INSERT INTO tenant_permission_ceiling(est_id,permission_code,changed_by,changed_at) VALUES (?,?,?,?)",bytes(id),p,bytes(actor.id()),Timestamp.from(clock.instant()));
            return new Ceiling(Set.copyOf(sorted));
        },ignored->id);
    }

    AdminCreated initialAdmin(PlatformSecurity.Principal actor, UUID key, UUID id, InitialAdmin input) {
        if (input==null || input.username()==null || input.password()==null || input.permissions()==null)
            throw new BusinessProblem(400,"VALIDATION_FAILED","Invalid administrator configuration.");
        String username=input.username().strip().toLowerCase(java.util.Locale.ROOT);
        var permissions=input.permissions();
        if (!username.matches("[a-z0-9][a-z0-9._-]{2,99}")
                || permissions.stream().anyMatch(java.util.Objects::isNull)
                || !PERMISSIONS.containsAll(permissions) || Set.copyOf(permissions).size()!=permissions.size())
            throw new BusinessProblem(400,"VALIDATION_FAILED","Invalid administrator configuration.");
        io.queuenexus.identity.PasswordPolicy.requireNew(null,input.password(),input.password(),passwords);
        var sorted=permissions.stream().sorted().toList();
        return mutation(actor,"CLIENT_ADMIN_CREATE",key,
                keyId -> fingerprints.hmac(keyId,actor.id(),"CLIENT_ADMIN_CREATE",key,id,username,sorted,input.password()),
                fingerprints::activeKey,201,AdminCreated.class,()->{
                    coordination(id); var client=get(id);
                    if (!client.lifecycle().equals("DRAFT")) throw BusinessProblem.conflict("INVALID_STATE_TRANSITION","Client setup is unavailable.");
                    if (Boolean.TRUE.equals(jdbc.queryForObject("SELECT EXISTS(SELECT 1 FROM staff_role WHERE est_id=? AND role='ADMINISTRATOR')",Boolean.class,bytes(id))))
                        throw BusinessProblem.conflict("INVALID_STATE_TRANSITION","An initial administrator already exists.");
                    var ceiling=Set.copyOf(jdbc.queryForList("SELECT permission_code FROM tenant_permission_ceiling WHERE est_id=?",String.class,bytes(id)));
                    if(!ceiling.containsAll(sorted)) throw BusinessProblem.forbidden();
                    UUID staff=UUID.randomUUID(); var now=Timestamp.from(clock.instant());
                    jdbc.update("INSERT INTO staff_account(id,est_id,username,password_hash,must_change_password) VALUES (?,?,?,?,TRUE)",bytes(staff),bytes(id),username,passwords.encode(input.password()));
                    jdbc.update("INSERT INTO staff_role(est_id,staff_id,role) VALUES (?,?,'ADMINISTRATOR')",bytes(id),bytes(staff));
                    for(String permission:sorted) jdbc.update("INSERT INTO tenant_permission_grant(est_id,staff_id,permission_code,granted_by_staff_id,granted_by_platform_admin_id,granted_at) VALUES (?,?,?,NULL,?,?)",bytes(id),bytes(staff),permission,bytes(actor.id()),now);
                    jdbc.update("""
                        INSERT INTO business_audit(id,est_id,actor_kind,actor_id,actor_role,action,target_kind,target_id,reason,safe_attributes,recorded_at,correlation_id,operation_id)
                        VALUES (?,?,'PLATFORM',?,'PLATFORM_ADMIN','INITIAL_ADMIN_CREATE','STAFF_ACCOUNT',?,'PLATFORM_AUTHORIZED',JSON_OBJECT('origin','PLATFORM'),?,?,?)
                        """,bytes(UUID.randomUUID()),bytes(id),bytes(actor.id()),bytes(staff),now,bytes(UUID.randomUUID()),bytes(key));
                    return new AdminCreated(staff,username);
                },ignored -> id);
    }
}
