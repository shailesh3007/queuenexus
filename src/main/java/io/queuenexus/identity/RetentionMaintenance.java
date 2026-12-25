package io.queuenexus.identity;

import static io.queuenexus.shared.BinaryUuid.bytes;

import io.queuenexus.reliability.CommandRecords;
import io.queuenexus.reliability.CommandRecords.Outcome;
import io.queuenexus.reliability.CommandTransaction;
import io.queuenexus.reliability.ReconciliationGate;
import io.queuenexus.identity.customer.CustomerRetention;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class RetentionMaintenance {
    private static final int BATCH = 100;
    private static final String DELIVERIES = """
            FROM credential_delivery d JOIN operation_outcome o ON o.id=d.outcome_id
            WHERE o.est_id=? AND (d.expires_at<=? OR o.expires_at<=?)
            """;
    private static final String OUTCOMES = "FROM operation_outcome WHERE est_id=? AND expires_at<=?";
    // Restrict the destructive cohort to standalone terminal visits with no retained cross-visit history.
    private static final String TICKETS = """
            FROM ticket t WHERE t.est_id=? AND t.terminal_at<=? AND t.terminal_at<=?
                AND NOT EXISTS(SELECT 1 FROM offline_observation f WHERE f.ticket_id=t.id)
                AND NOT EXISTS(SELECT 1 FROM claim_attempt c WHERE c.ticket_id=t.id)
                AND NOT EXISTS(SELECT 1 FROM reservation r WHERE r.converted_ticket_id=t.id OR r.corrected_ticket_id=t.id)
                AND NOT EXISTS(SELECT 1 FROM missed_visit_recovery r WHERE r.recovery_ticket_id=t.id OR r.active_recovery_ticket_id=t.id)
                AND NOT EXISTS(SELECT 1 FROM eligibility_episode e WHERE e.ticket_id=t.id AND (e.ended_at IS NULL
                    OR EXISTS(SELECT 1 FROM bypass_event b WHERE b.episode_id=e.id)))
                AND NOT EXISTS(SELECT 1 FROM assignment a WHERE a.ticket_id=t.id AND (a.active_ticket_id IS NOT NULL
                    OR EXISTS(SELECT 1 FROM offline_observation f WHERE f.assignment_id=a.id)))
                AND NOT EXISTS(SELECT 1 FROM dispatch_record d JOIN bypass_event b ON b.dispatch_id=d.id WHERE d.ticket_id=t.id)
                AND NOT EXISTS(SELECT 1 FROM operation_outcome o WHERE o.est_id=t.est_id AND (o.target_id=t.id
                    OR EXISTS(SELECT 1 FROM assignment a WHERE a.ticket_id=t.id AND a.id=o.target_id)
                    OR EXISTS(SELECT 1 FROM dispatch_record d WHERE d.ticket_id=t.id
                        AND (d.id=o.target_id OR d.operation_id=o.id))))
                AND NOT EXISTS(SELECT 1 FROM credential_delivery_grant g JOIN customer_credential c ON c.id=g.credential_id
                    WHERE c.ticket_id=t.id)
            """;
    private static final String AGED_AUDIT = "FROM business_audit WHERE est_id=? AND recorded_at<=?";
    private static final String AUDIT = AGED_AUDIT + """
            AND target_kind='TICKET' AND action='WALK'
            AND NOT EXISTS(SELECT 1 FROM ticket t WHERE t.est_id=business_audit.est_id AND t.id=business_audit.target_id)
            """;

    public record Counts(int deliveries, int outcomes, int standaloneTickets, int retiredVisitAudit,
                         int terminalReservationsForReview, int auditForReview, boolean protectedByHold, int limit,
                         int customerProfilesForErasure,int commentsOnlyVisitsForErasure) { }

    private final JdbcTemplate jdbc;
    private final StaffAdministration staff;
    private final CommandTransaction commands;
    private final CommandRecords records;
    private final ReconciliationGate gate;
    private final CustomerRetention customerRetention;
    private final Duration businessAge;
    private final Duration auditAge;
    private final Duration trackingAge;

    RetentionMaintenance(JdbcTemplate jdbc, StaffAdministration staff, CommandTransaction commands,
                         CommandRecords records, ReconciliationGate gate,CustomerRetention customerRetention,
                         @Value("${queuenexus.retention.business:90d}") Duration businessAge,
                         @Value("${queuenexus.retention.audit:180d}") Duration auditAge,
                         @Value("${queuenexus.retention.tracking:7d}") Duration trackingAge) {
        if (List.of(businessAge, auditAge, trackingAge).stream().anyMatch(age -> age.isNegative() || age.isZero())) {
            throw new IllegalArgumentException("Retention periods must be positive");
        }
        this.jdbc = jdbc;
        this.staff = staff;
        this.commands = commands;
        this.records = records;
        this.gate = gate;
        this.customerRetention=customerRetention;
        this.businessAge = businessAge;
        this.auditAge = auditAge;
        this.trackingAge = trackingAge;
    }

    public Counts preview(UUID establishment, StaffPrincipal principal) {
        return commands.execute(establishment, now -> {
            staff.authorize(establishment, principal, StaffRole.ADMINISTRATOR);
            return process(establishment, now, false);
        });
    }

    public Counts clean(UUID establishment, StaffPrincipal principal, UUID key) {
        return commands.execute(establishment, now -> {
            var actor = staff.authorize(establishment, principal, StaffRole.ADMINISTRATOR);
            var fingerprint = records.fingerprint("RETENTION_VERIFIED");
            var replay = records.find(actor, "RETENTION_CLEAN", key);
            if (replay.isPresent()) {
                CommandRecords.requireSame(replay.get(), fingerprint);
                return records.deserialize(replay.get().safeResult(), Counts.class);
            }
            gate.requireAvailable(establishment);
            var counts = process(establishment, now, true);
            UUID operation = UUID.randomUUID();
            records.audit(actor, "RETENTION_CLEAN", operation, "ESTABLISHMENT", establishment, "RETENTION_VERIFIED",
                    Map.of("deliveries", counts.deliveries(), "outcomes", counts.outcomes(), "tickets", counts.standaloneTickets(),
                            "audit", counts.retiredVisitAudit()), now);
            records.write(actor, "RETENTION_CLEAN", key,
                    new Outcome(operation, establishment, fingerprint, records.serialize(counts), 200), now);
            return counts;
        });
    }

    private Counts process(UUID establishment, Instant now, boolean apply) {
        byte[] id = bytes(establishment);
        Timestamp current = Timestamp.from(now);
        Timestamp oldBusiness = Timestamp.from(now.minus(businessAge));
        Timestamp oldAudit = Timestamp.from(now.minus(auditAge));
        Timestamp expiredTracking = Timestamp.from(now.minus(trackingAge));
        boolean held = gate.blocked(establishment);
        var customerEligible=customerRetention.process(establishment,now,apply);

        var deliveries = batch("d.outcome_id", DELIVERIES, "d.expires_at,d.outcome_id", id, current, current);
        var outcomes = batch("id", OUTCOMES + " AND NOT EXISTS(SELECT 1 FROM credential_delivery d WHERE d.outcome_id=operation_outcome.id)",
                "expires_at,id", id, current);
        var tickets = batch("t.id", TICKETS, "t.terminal_at,t.id", id, oldBusiness, expiredTracking);
        var audit = batch("id", AUDIT, "recorded_at,id", id, oldAudit);
        int reservations = jdbc.queryForObject("""
                SELECT COUNT(*) FROM reservation WHERE est_id=? AND terminal_at<=?
                """, Integer.class, id, oldBusiness);
        int ageMatureAudit = jdbc.queryForObject("SELECT COUNT(*) " + AGED_AUDIT, Integer.class, id, oldAudit);
        if (apply) {
            deliveries.forEach(outcome -> jdbc.update("DELETE FROM credential_delivery WHERE est_id=? AND outcome_id=?", id, outcome));
            outcomes.forEach(outcome -> jdbc.update("DELETE FROM operation_outcome WHERE est_id=? AND id=?", id, outcome));
            tickets.forEach(ticket -> retireTicket(id, ticket));
            audit.forEach(entry -> jdbc.update("DELETE FROM business_audit WHERE est_id=? AND id=?", id, entry));
        }
        return new Counts(deliveries.size(), outcomes.size(), tickets.size(), audit.size(), reservations,
                ageMatureAudit, held, BATCH,customerEligible.customerProfiles(),customerEligible.commentsOnlyVisits());
    }

    private List<byte[]> batch(String identity, String selection, String order, Object... parameters) {
        return jdbc.query("SELECT " + identity + " " + selection + " ORDER BY " + order + " LIMIT " + BATCH,
                (rs, row) -> rs.getBytes(1), parameters);
    }

    private void retireTicket(byte[] establishment, byte[] ticket) {
        jdbc.update("DELETE g FROM context_grant g JOIN customer_credential c ON c.id=g.credential_id AND c.est_id=g.est_id WHERE g.est_id=? AND c.ticket_id=?", establishment, ticket);
        jdbc.update("DELETE FROM customer_credential WHERE est_id=? AND ticket_id=?", establishment, ticket);
        jdbc.update("DELETE FROM assignment WHERE est_id=? AND ticket_id=?", establishment, ticket);
        jdbc.update("DELETE FROM dispatch_record WHERE est_id=? AND ticket_id=?", establishment, ticket);
        jdbc.update("DELETE FROM eligibility_episode WHERE est_id=? AND ticket_id=?", establishment, ticket);
        jdbc.update("DELETE FROM ticket WHERE est_id=? AND id=?", establishment, ticket);
    }
}
