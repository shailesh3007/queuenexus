package io.queuenexus.identity.customer;

import static io.queuenexus.shared.BinaryUuid.bytes;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/** Conservative, tenant-scoped privacy cleanup under the existing retention command lock. */
@Component
public class CustomerRetention {
    private static final int BATCH=100;
    public record Eligible(int customerProfiles,int commentsOnlyVisits) { }
    private final JdbcTemplate jdbc;
    public CustomerRetention(JdbcTemplate jdbc) { this.jdbc=jdbc; }

    public Eligible process(UUID tenant,Instant now,boolean apply) {
        int days=jdbc.query("SELECT retention_days FROM tenant_customer_policy WHERE est_id=?",
                (r,n)->r.getInt(1),bytes(tenant)).stream().findFirst().orElse(90);
        Timestamp cutoff=Timestamp.from(now.minus(days,ChronoUnit.DAYS));
        byte[] id=bytes(tenant);
        List<byte[]> customers=jdbc.query("""
            SELECT c.id FROM tenant_customer c WHERE c.est_id=? AND c.erased_at IS NULL AND c.created_at<=?
              AND NOT EXISTS(SELECT 1 FROM reservation r WHERE r.est_id=c.est_id AND r.tenant_customer_id=c.id
                AND (r.terminal_at IS NULL OR r.terminal_at>? OR EXISTS(
                  SELECT 1 FROM operation_outcome o WHERE o.est_id=r.est_id AND o.target_id=r.id)
                  OR EXISTS(SELECT 1 FROM claim_attempt ca JOIN ticket t ON t.id=ca.ticket_id AND t.est_id=r.est_id
                    WHERE ca.reservation_id=r.id AND (t.terminal_at IS NULL OR t.terminal_at>?))))
              AND NOT EXISTS(SELECT 1 FROM ticket t WHERE t.est_id=c.est_id AND t.tenant_customer_id=c.id
                AND (t.terminal_at IS NULL OR t.terminal_at>? OR EXISTS(
                  SELECT 1 FROM operation_outcome o WHERE o.est_id=t.est_id AND o.target_id=t.id)))
              AND NOT EXISTS(SELECT 1 FROM credential_delivery_grant g
                JOIN credential_delivery d ON d.outcome_id=g.outcome_id
                JOIN customer_credential cc ON cc.id=g.credential_id
                JOIN reservation r ON r.id=cc.reservation_id AND r.est_id=c.est_id
                WHERE r.tenant_customer_id=c.id AND d.expires_at>?)
              AND NOT EXISTS(SELECT 1 FROM missed_visit_recovery m
                JOIN reservation r ON r.id=m.missed_reservation_id AND r.est_id=c.est_id
                WHERE r.tenant_customer_id=c.id AND
                  (m.active_recovery_ticket_id IS NOT NULL OR m.active_replacement_id IS NOT NULL))
            ORDER BY c.created_at,c.id LIMIT ?
            """,(r,n)->r.getBytes(1),id,cutoff,cutoff,cutoff,cutoff,Timestamp.from(now),BATCH);
        List<byte[]> reservationComments=jdbc.query("""
            SELECT r.id FROM reservation r WHERE r.est_id=? AND r.tenant_customer_id IS NULL
              AND r.visit_comments IS NOT NULL AND r.terminal_at<=?
              AND NOT EXISTS(SELECT 1 FROM operation_outcome o WHERE o.est_id=r.est_id AND o.target_id=r.id)
              AND NOT EXISTS(SELECT 1 FROM claim_attempt ca JOIN ticket t ON t.id=ca.ticket_id AND t.est_id=r.est_id
                WHERE ca.reservation_id=r.id AND (t.terminal_at IS NULL OR t.terminal_at>?))
              AND NOT EXISTS(SELECT 1 FROM missed_visit_recovery m WHERE m.missed_reservation_id=r.id
                AND (m.active_recovery_ticket_id IS NOT NULL OR m.active_replacement_id IS NOT NULL))
            ORDER BY r.terminal_at,r.id LIMIT ?
            """,(r,n)->r.getBytes(1),id,cutoff,cutoff,BATCH);
        List<byte[]> ticketComments=jdbc.query("""
            SELECT t.id FROM ticket t WHERE t.est_id=? AND t.tenant_customer_id IS NULL
              AND t.visit_comments IS NOT NULL AND t.terminal_at<=?
              AND NOT EXISTS(SELECT 1 FROM operation_outcome o WHERE o.est_id=t.est_id AND o.target_id=t.id)
            ORDER BY t.terminal_at,t.id LIMIT ?
            """,(r,n)->r.getBytes(1),id,cutoff,BATCH);
        if(apply) {
            for(byte[] customer:customers) {
                jdbc.update("UPDATE reservation SET visit_comments=NULL WHERE est_id=? AND tenant_customer_id=?",id,customer);
                jdbc.update("UPDATE ticket SET visit_comments=NULL WHERE est_id=? AND tenant_customer_id=?",id,customer);
                jdbc.update("""
                    UPDATE tenant_customer SET full_name=NULL,mobile=NULL,date_of_birth=NULL,gender=NULL,
                      email=NULL,address=NULL,erased_at=? WHERE est_id=? AND id=? AND erased_at IS NULL
                    """,Timestamp.from(now),id,customer);
            }
            for(byte[] visit:reservationComments)
                jdbc.update("UPDATE reservation SET visit_comments=NULL WHERE est_id=? AND id=?",id,visit);
            for(byte[] visit:ticketComments)
                jdbc.update("UPDATE ticket SET visit_comments=NULL WHERE est_id=? AND id=?",id,visit);
        }
        return new Eligible(customers.size(),reservationComments.size()+ticketComments.size());
    }
}
