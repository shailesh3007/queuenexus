package io.queuenexus.identity;

import static io.queuenexus.shared.BinaryUuid.bytes;

import io.queuenexus.platform.PlatformFingerprints;
import io.queuenexus.reliability.CommandRecords;
import io.queuenexus.reliability.CommandTransaction;
import io.queuenexus.shared.BusinessProblem;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class PasswordManagement {
    public record Changed(String outcome) { }
    public record Reset(UUID staffId, boolean mustChangePassword) { }
    private record Account(String hash, boolean enabled, long version) { }
    private record Attempt(Instant until, int count) { }

    private final JdbcTemplate jdbc;
    private final PasswordEncoder passwords;
    private final Clock clock;
    private final CommandTransaction commands;
    private final CommandRecords records;
    private final PlatformFingerprints fingerprints;
    private final StaffDirectory directory;
    private final TransactionTemplate transactions;
    private final Map<String,Attempt> attempts = new HashMap<>();

    PasswordManagement(JdbcTemplate jdbc, PasswordEncoder passwords, Clock clock,
            CommandTransaction commands, CommandRecords records, PlatformFingerprints fingerprints,
            StaffDirectory directory, PlatformTransactionManager manager) {
        this.jdbc=jdbc; this.passwords=passwords; this.clock=clock; this.commands=commands;
        this.records=records; this.fingerprints=fingerprints; this.directory=directory;
        transactions=new TransactionTemplate(manager);
    }

    private synchronized void limit(String subject) {
        Instant now=clock.instant();
        attempts.values().removeIf(value -> !now.isBefore(value.until()));
        if (attempts.size()>=4096) throw new BusinessProblem(429,"RATE_LIMIT_EXCEEDED","Try again later.");
        Attempt prior=attempts.get(subject);
        if (prior!=null && prior.count()>=5) throw new BusinessProblem(429,"RATE_LIMIT_EXCEEDED","Try again later.");
        attempts.put(subject,prior==null?new Attempt(now.plusSeconds(60),1):new Attempt(prior.until(),prior.count()+1));
    }

    private Account staffAccount(UUID est,UUID id) {
        return jdbc.query("SELECT password_hash,enabled,auth_version FROM staff_account WHERE est_id=? AND id=? FOR UPDATE",
                (r,n)->new Account(r.getString(1),r.getBoolean(2),r.getLong(3)),bytes(est),bytes(id))
                .stream().findFirst().orElseThrow(BusinessProblem::forbidden);
    }

    public Changed staffChange(StaffPrincipal actor,String current,String chosen,String confirmation) {
        limit("staff:"+actor.establishmentId()+":"+actor.id());
        return commands.execute(actor.establishmentId(),now->{
            var account=staffAccount(actor.establishmentId(),actor.id());
            var currentActor=directory.current(actor.establishmentId(),actor.id()).orElseThrow(BusinessProblem::forbidden);
            if(!account.enabled() || account.version()!=actor.revision() || !actor.hasSameAuthority(currentActor))
                throw BusinessProblem.forbidden();
            if(current==null || !passwords.matches(current,account.hash())) throw BusinessProblem.forbidden();
            PasswordPolicy.requireNew(account.hash(),chosen,confirmation,passwords);
            jdbc.update("UPDATE staff_account SET password_hash=?,must_change_password=FALSE,password_changed_at=?,auth_version=auth_version+1 WHERE est_id=? AND id=?",
                    passwords.encode(chosen),Timestamp.from(now),bytes(actor.establishmentId()),bytes(actor.id()));
            records.audit(new CommandRecords.Actor(actor.establishmentId(),actor.id(),"STAFF","STAFF"),
                    "STAFF_PASSWORD_CHANGE",UUID.randomUUID(),"STAFF_ACCOUNT",actor.id(),
                    "SELF_SERVICE",Map.of("passwordChanged",true),now);
            return new Changed("PASSWORD_CHANGED");
        });
    }

    public Changed platformChange(UUID id,long version,String current,String chosen,String confirmation) {
        limit("platform:"+id);
        return transactions.execute(status->{
            var account=jdbc.query("SELECT password_hash,enabled,auth_version FROM platform_admin_account WHERE id=? FOR UPDATE",
                    (r,n)->new Account(r.getString(1),r.getBoolean(2),r.getLong(3)),bytes(id))
                    .stream().findFirst().orElseThrow(BusinessProblem::forbidden);
            if(!account.enabled() || account.version()!=version) throw BusinessProblem.forbidden();
            if(current==null || !passwords.matches(current,account.hash())) throw BusinessProblem.forbidden();
            PasswordPolicy.requireNew(account.hash(),chosen,confirmation,passwords);
            var now=clock.instant();
            jdbc.update("UPDATE platform_admin_account SET password_hash=?,must_change_password=FALSE,password_changed_at=?,auth_version=auth_version+1 WHERE id=?",
                    passwords.encode(chosen),Timestamp.from(now),bytes(id));
            jdbc.update("""
                INSERT INTO platform_audit(id,actor_id,action,target_kind,target_id,reason,safe_attributes,recorded_at,correlation_id,operation_id)
                VALUES (?,?,'PLATFORM_PASSWORD_CHANGE','PLATFORM_ACCOUNT',?,'SELF_SERVICE',JSON_OBJECT('passwordChanged',true),?,?,?)
                """,bytes(UUID.randomUUID()),bytes(id),bytes(id),Timestamp.from(now),bytes(UUID.randomUUID()),bytes(UUID.randomUUID()));
            return new Changed("PASSWORD_CHANGED");
        });
    }

    public Reset reset(StaffPrincipal actor,UUID target,String temporary,String confirmation,UUID key) {
        if(key==null || key.version()!=4 || target==null || temporary==null || confirmation==null)
            throw new BusinessProblem(400,"VALIDATION_FAILED","Invalid operation key or target.");
        return commands.execute(actor.establishmentId(),now->{
            if (actor.id().equals(target)) throw BusinessProblem.forbidden();
            var current=directory.current(actor.establishmentId(),actor.id()).orElseThrow(BusinessProblem::forbidden);
            if(!actor.hasSameAuthority(current) || current.getAuthorities().stream().noneMatch(
                    role->role.getAuthority().equals("ROLE_ADMINISTRATOR"))) throw BusinessProblem.forbidden();
            boolean delegated=Boolean.TRUE.equals(jdbc.queryForObject("""
                SELECT EXISTS(SELECT 1 FROM tenant_permission_grant g JOIN tenant_permission_ceiling c
                  ON c.est_id=g.est_id AND c.permission_code=g.permission_code
                  WHERE g.est_id=? AND g.staff_id=? AND g.permission_code='STAFF_ACCOUNTS_MANAGE')
                """,Boolean.class,bytes(actor.establishmentId()),bytes(actor.id())));
            if(!delegated) throw BusinessProblem.forbidden();
            var targetAccount=staffAccount(actor.establishmentId(),target);
            if(!targetAccount.enabled() || Boolean.TRUE.equals(jdbc.queryForObject("""
                SELECT EXISTS(SELECT 1 FROM staff_role WHERE est_id=? AND staff_id=? AND role='ADMINISTRATOR')
                """,Boolean.class,bytes(actor.establishmentId()),bytes(target)))) throw BusinessProblem.forbidden();
            var commandActor=new CommandRecords.Actor(actor.establishmentId(),actor.id(),"STAFF","ADMINISTRATOR");
            var previous=records.find(commandActor,"STAFF_PASSWORD_RESET",key);
            if(previous.isPresent()) {
                var envelope=records.deserialize(previous.get().safeResult(),ResetEnvelope.class);
                if(!"staff-reset-hmac-v1".equals(envelope.format()) || envelope.keyId()==null)
                    throw BusinessProblem.unavailable();
                CommandRecords.requireSame(previous.get(),fingerprints.staffPasswordReset(envelope.keyId(),actor.id(),key,
                        actor.establishmentId(),target,temporary,confirmation));
                return envelope.result();
            }
            PasswordPolicy.requireNew(targetAccount.hash(),temporary,confirmation,passwords);
            String keyId=fingerprints.activeKey();
            byte[] fingerprint=fingerprints.staffPasswordReset(keyId,actor.id(),key,actor.establishmentId(),target,temporary,confirmation);
            jdbc.update("UPDATE staff_account SET password_hash=?,must_change_password=TRUE,auth_version=auth_version+1 WHERE est_id=? AND id=?",
                    passwords.encode(temporary),bytes(actor.establishmentId()),bytes(target));
            var result=new Reset(target,true);
            UUID operation=UUID.randomUUID();
            records.audit(commandActor,"STAFF_PASSWORD_RESET",operation,"STAFF_ACCOUNT",target,
                    "ACCOUNT_RECOVERY",Map.of("mustChangePassword",true),now);
            records.write(commandActor,"STAFF_PASSWORD_RESET",key,new CommandRecords.Outcome(operation,target,
                    fingerprint,records.serialize(new ResetEnvelope("staff-reset-hmac-v1",keyId,result)),200),now);
            return result;
        });
    }

    private record ResetEnvelope(String format,String keyId,Reset result) { }
}
