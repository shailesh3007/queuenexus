package io.queuenexus.identity.customer;

import static io.queuenexus.shared.BinaryUuid.bytes;

import io.queuenexus.identity.StaffDirectory;
import io.queuenexus.identity.StaffPrincipal;
import io.queuenexus.reliability.CommandRecords;
import io.queuenexus.reliability.CommandTransaction;
import io.queuenexus.shared.BusinessProblem;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class CustomerCapturePolicy {
    public enum Mode { REQUIRED, OPTIONAL, HIDDEN }
    public record Policy(long version, Mode fullName,Mode mobile,Mode dateOfBirth,Mode gender,
                         Mode email,Mode address,Mode visitComments,boolean anonymousAssistedBooking,
                         String privacyNoticeVersion,int retentionDays) { }
    public record Change(long expectedVersion,Mode fullName,Mode mobile,Mode dateOfBirth,Mode gender,
                         Mode email,Mode address,Mode visitComments,boolean anonymousAssistedBooking,
                         String privacyNoticeVersion,int retentionDays) { }
    public record Data(String fullName,String mobile,LocalDate dateOfBirth,String gender,
                       String email,String address,String visitComments,boolean noticeAcknowledged) {
        @Override public String toString() { return "CustomerData[private]"; }
        public boolean hasIdentity() { return fullName!=null || mobile!=null || dateOfBirth!=null
                || gender!=null || email!=null || address!=null; }
    }
    public record Captured(UUID customerId,String comments,String noticeVersion) { }
    private final JdbcTemplate jdbc;
    private final CommandTransaction commands;
    private final CommandRecords records;
    private final StaffDirectory directory;
    CustomerCapturePolicy(JdbcTemplate jdbc,CommandTransaction commands,CommandRecords records,
                          StaffDirectory directory) {
        this.jdbc=jdbc;this.commands=commands;this.records=records;this.directory=directory;
    }
    public Policy get(UUID tenant) {
        return jdbc.query("""
            SELECT policy_version,full_name_mode,mobile_mode,date_of_birth_mode,gender_mode,
                   email_mode,address_mode,visit_comments_mode,anonymous_assisted_booking,
                   privacy_notice_version,retention_days FROM tenant_customer_policy WHERE est_id=?
            """,(r,n)->new Policy(r.getLong(1),Mode.valueOf(r.getString(2)),Mode.valueOf(r.getString(3)),
                Mode.valueOf(r.getString(4)),Mode.valueOf(r.getString(5)),Mode.valueOf(r.getString(6)),
                Mode.valueOf(r.getString(7)),Mode.valueOf(r.getString(8)),r.getBoolean(9),r.getString(10),r.getInt(11)),
                bytes(tenant)).stream().findFirst().orElse(new Policy(0,Mode.HIDDEN,Mode.HIDDEN,Mode.HIDDEN,
                        Mode.HIDDEN,Mode.HIDDEN,Mode.HIDDEN,Mode.HIDDEN,false,"v1",90));
    }
    public Policy getManaged(UUID tenant,StaffPrincipal actor) {
        requireManage(tenant,actor);
        return get(tenant);
    }
    private void requireManage(UUID tenant,StaffPrincipal actor) {
        if(actor==null) throw BusinessProblem.forbidden();
        var current=directory.current(tenant,actor.id()).orElseThrow(BusinessProblem::forbidden);
        if(!actor.hasSameAuthority(current) || current.getAuthorities().stream().noneMatch(
                role->role.getAuthority().equals("ROLE_ADMINISTRATOR"))) throw BusinessProblem.forbidden();
        Boolean grant=jdbc.queryForObject("""
            SELECT EXISTS(SELECT 1 FROM tenant_permission_grant g JOIN tenant_permission_ceiling c
              ON c.est_id=g.est_id AND c.permission_code=g.permission_code
              WHERE g.est_id=? AND g.staff_id=? AND g.permission_code='BUSINESS_PROFILE_MANAGE')
            """,Boolean.class,bytes(tenant),bytes(actor.id()));
        if(!Boolean.TRUE.equals(grant)) throw BusinessProblem.forbidden();
    }
    public Policy update(UUID tenant,StaffPrincipal actor,Change change,UUID key) {
        if(key==null || key.version()!=4 || change==null || change.fullName()==null || change.mobile()==null || change.dateOfBirth()==null
                || change.gender()==null || change.email()==null || change.address()==null
                || change.visitComments()==null || change.expectedVersion()<0
                || change.privacyNoticeVersion()==null || !change.privacyNoticeVersion().matches("[A-Za-z0-9._-]{1,32}")
                || change.retentionDays()<1 || change.retentionDays()>3650)
            throw new BusinessProblem(400,"VALIDATION_FAILED","Invalid customer policy.");
        return commands.execute(tenant,now->{
            io.queuenexus.tenant.Tenants.requireSetup(jdbc,tenant);
            requireManage(tenant,actor);
            var commandActor=new CommandRecords.Actor(tenant,actor.id(),"STAFF","ADMINISTRATOR");
            byte[] fingerprint=records.fingerprint(change);
            var prior=records.find(commandActor,"CUSTOMER_POLICY",key);
            if(prior.isPresent()) {
                CommandRecords.requireSame(prior.get(),fingerprint);
                return records.deserialize(prior.get().safeResult(),Policy.class);
            }
            Policy old=get(tenant);
            if(old.version()!=change.expectedVersion())
                throw BusinessProblem.conflict("CUSTOMER_POLICY_CHANGED","Refresh the customer policy before saving.");
            jdbc.update("""
                INSERT INTO tenant_customer_policy
                (est_id,policy_version,full_name_mode,mobile_mode,date_of_birth_mode,gender_mode,email_mode,
                 address_mode,visit_comments_mode,anonymous_assisted_booking,privacy_notice_version,retention_days)
                VALUES (?,?,?,?,?,?,?,?,?,?,?,?)
                ON DUPLICATE KEY UPDATE policy_version=VALUES(policy_version),full_name_mode=VALUES(full_name_mode),
                 mobile_mode=VALUES(mobile_mode),date_of_birth_mode=VALUES(date_of_birth_mode),
                 gender_mode=VALUES(gender_mode),email_mode=VALUES(email_mode),address_mode=VALUES(address_mode),
                 visit_comments_mode=VALUES(visit_comments_mode),anonymous_assisted_booking=VALUES(anonymous_assisted_booking),
                 privacy_notice_version=VALUES(privacy_notice_version),retention_days=VALUES(retention_days)
                """,bytes(tenant),old.version()+1,change.fullName().name(),change.mobile().name(),
                change.dateOfBirth().name(),change.gender().name(),change.email().name(),change.address().name(),
                change.visitComments().name(),change.anonymousAssistedBooking(),change.privacyNoticeVersion(),change.retentionDays());
            Policy updated=get(tenant);
            UUID operation=UUID.randomUUID();
            records.audit(commandActor,"CUSTOMER_POLICY",operation,"CONFIGURATION",tenant,
                    "FUTURE_CONFIGURATION",Map.of("version",updated.version()),now);
            records.write(commandActor,"CUSTOMER_POLICY",key,new CommandRecords.Outcome(operation,tenant,
                    fingerprint,records.serialize(updated),200),now);
            return updated;
        });
    }

    public Captured capture(UUID tenant,Long version,Data input,boolean assistedAnonymous,Instant now) {
        Policy policy=get(tenant);
        if((version==null && policy.version()!=0) || (version!=null && version!=policy.version()))
            throw BusinessProblem.conflict("CUSTOMER_POLICY_CHANGED","Customer details policy changed. Refresh and try again.");
        if(assistedAnonymous) {
            if(!policy.anonymousAssistedBooking() || input!=null)
                throw new BusinessProblem(400,"VALIDATION_FAILED","Anonymous assisted booking is unavailable.");
            return new Captured(null,null,null);
        }
        Data data=input==null?new Data(null,null,null,null,null,null,null,false):input;
        field(policy.fullName(),data.fullName(),120);
        field(policy.mobile(),data.mobile(),20);
        if(policy.dateOfBirth()==Mode.HIDDEN && data.dateOfBirth()!=null) hidden();
        if(policy.dateOfBirth()==Mode.REQUIRED && data.dateOfBirth()==null) required();
        if(data.dateOfBirth()!=null && data.dateOfBirth().isAfter(LocalDate.ofInstant(now,java.time.ZoneOffset.UTC)))
            throw new BusinessProblem(400,"VALIDATION_FAILED","Choose a valid date of birth.");
        field(policy.gender(),data.gender(),24);
        field(policy.email(),data.email(),254);
        if(data.email()!=null && !data.email().matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+"))
            throw new BusinessProblem(400,"VALIDATION_FAILED","Choose a valid email address.");
        field(policy.address(),data.address(),300);
        field(policy.visitComments(),data.visitComments(),500);
        if((data.hasIdentity() || data.visitComments()!=null) && !data.noticeAcknowledged())
            throw new BusinessProblem(400,"VALIDATION_FAILED","Acknowledge the privacy notice before submitting details.");
        UUID customer=null;
        if(data.hasIdentity()) {
            customer=UUID.randomUUID();
            jdbc.update("""
                INSERT INTO tenant_customer(id,est_id,full_name,mobile,date_of_birth,gender,email,address,created_at,privacy_notice_version)
                VALUES (?,?,?,?,?,?,?,?,?,?)
                """,bytes(customer),bytes(tenant),data.fullName(),data.mobile(),data.dateOfBirth(),
                data.gender(),data.email(),data.address(),Timestamp.from(now),policy.privacyNoticeVersion());
        }
        return new Captured(customer,data.visitComments(),
                customer==null && data.visitComments()==null?null:policy.privacyNoticeVersion());
    }
    public Captured captureWalk(UUID tenant,Long version,Data input,Instant now) {
        Policy policy=get(tenant);
        if((version==null && policy.version()!=0) || (version!=null && version!=policy.version()))
            throw BusinessProblem.conflict("CUSTOMER_POLICY_CHANGED","Customer details policy changed. Refresh and try again.");
        // Physical walk-in admission remains phone-free and can omit a customer profile.
        return input==null ? new Captured(null,null,null) : capture(tenant,version,input,false,now);
    }
    private static void field(Mode mode,String value,int max) {
        if(mode==Mode.HIDDEN && value!=null) hidden();
        if(mode==Mode.REQUIRED && (value==null || value.isBlank())) required();
        if(value!=null && (value.isBlank() || value.length()>max || value.codePoints().anyMatch(Character::isISOControl)))
            throw new BusinessProblem(400,"VALIDATION_FAILED","Enter valid customer details.");
    }
    private static void hidden() { throw new BusinessProblem(400,"VALIDATION_FAILED","Customer details do not match the current policy."); }
    private static void required() { throw new BusinessProblem(400,"VALIDATION_FAILED","Required customer details are missing."); }
}
