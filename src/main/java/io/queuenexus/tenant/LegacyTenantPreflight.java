package io.queuenexus.tenant;

import java.util.List;
import java.util.Objects;
import org.springframework.jdbc.core.JdbcTemplate;

/** The approved V13 business preflight, bound as a read-only JDBC query before migration. */
final class LegacyTenantPreflight {
    private static final int EXPECTED_CHECKS = 24;
    private static final String CHECKS = """
            SELECT 'establishment_count' check_name, IF(COUNT(*)=IF(?='FRESH',0,1),0,1) issue_count FROM establishment
            UNION ALL SELECT 'legacy_uuid_and_identity', IF(?='FRESH',IF(COUNT(*)=0,0,1),IF(COUNT(*)=1 AND SUM(BIN_TO_UUID(id,0)=? AND CAST(code AS BINARY)=CAST(? AS BINARY))=1,0,1)) FROM establishment
            UNION ALL SELECT 'staff_role_orphan', COUNT(*) FROM staff_role r LEFT JOIN staff_account a ON a.id=r.staff_id WHERE a.id IS NULL
            UNION ALL SELECT 'staffed_interval_parent_tenant_mismatch', COUNT(*) FROM staffed_interval i LEFT JOIN operating_session s ON s.id=i.session_id LEFT JOIN counter c ON c.id=i.counter_id WHERE s.id IS NULL OR c.id IS NULL OR s.est_id<>c.est_id
            UNION ALL SELECT 'session_service_parent_tenant_mismatch', COUNT(*) FROM session_service x LEFT JOIN operating_session s ON s.id=x.session_id LEFT JOIN service v ON v.id=x.service_id WHERE s.id IS NULL OR v.id IS NULL OR s.est_id<>v.est_id
            UNION ALL SELECT 'inventory_parent_orphan', COUNT(*) FROM booking_inventory i LEFT JOIN session_service x ON x.id=i.session_service_id WHERE x.id IS NULL
            UNION ALL SELECT 'reservation_parent_or_tenant_mismatch', COUNT(*) FROM reservation r LEFT JOIN booking_inventory i ON i.id=r.inventory_id LEFT JOIN session_service ss ON ss.id=i.session_service_id LEFT JOIN operating_session os ON os.id=ss.session_id LEFT JOIN replacement_chain c ON c.id=r.chain_id LEFT JOIN anonymous_context a ON a.id=r.context_id WHERE i.id IS NULL OR os.id IS NULL OR c.id IS NULL OR (r.context_id IS NOT NULL AND a.id IS NULL) OR r.est_id<>os.est_id OR r.est_id<>c.est_id OR (a.id IS NOT NULL AND r.est_id<>a.est_id)
            UNION ALL SELECT 'quota_movement_parent_mismatch', COUNT(*) FROM quota_movement q LEFT JOIN reservation r ON r.id=q.reservation_id WHERE r.id IS NULL OR q.inventory_id<>r.inventory_id
            UNION ALL SELECT 'credential_target_or_parent_inconsistent', COUNT(*) FROM customer_credential c LEFT JOIN reservation r ON r.id=c.reservation_id LEFT JOIN ticket t ON t.id=c.ticket_id WHERE (c.reservation_id IS NULL)=(c.ticket_id IS NULL) OR (c.reservation_id IS NOT NULL AND r.id IS NULL) OR (c.ticket_id IS NOT NULL AND t.id IS NULL) OR (r.id IS NOT NULL AND t.id IS NOT NULL AND r.est_id<>t.est_id)
            UNION ALL SELECT 'context_grant_context_credential_tenant_mismatch', COUNT(*) FROM context_grant g LEFT JOIN anonymous_context a ON a.id=g.context_id LEFT JOIN customer_credential c ON c.id=g.credential_id LEFT JOIN reservation r ON r.id=c.reservation_id LEFT JOIN ticket t ON t.id=c.ticket_id WHERE a.id IS NULL OR c.id IS NULL OR (r.id IS NULL)=(t.id IS NULL) OR (r.id IS NOT NULL AND a.est_id<>r.est_id) OR (t.id IS NOT NULL AND a.est_id<>t.est_id)
            UNION ALL SELECT 'claim_attempt_reservation_ticket_tenant_mismatch', COUNT(*) FROM claim_attempt a LEFT JOIN reservation r ON r.id=a.reservation_id LEFT JOIN ticket t ON t.id=a.ticket_id WHERE r.id IS NULL OR t.id IS NULL OR r.est_id<>t.est_id
            UNION ALL SELECT 'ticket_session_service_tenant_mismatch', COUNT(*) FROM ticket t LEFT JOIN session_service x ON x.id=t.session_service_id LEFT JOIN operating_session os ON os.id=x.session_id WHERE x.id IS NULL OR os.id IS NULL OR t.est_id<>os.est_id
            UNION ALL SELECT 'dispatch_parent_tenant_mismatch', COUNT(*) FROM dispatch_record d LEFT JOIN counter c ON c.id=d.counter_id LEFT JOIN ticket t ON t.id=d.ticket_id WHERE c.id IS NULL OR c.est_id<>d.est_id OR (d.ticket_id IS NOT NULL AND (t.id IS NULL OR t.est_id<>d.est_id))
            UNION ALL SELECT 'assignment_dispatch_ticket_counter_mismatch', COUNT(*) FROM assignment a LEFT JOIN dispatch_record d ON d.id=a.dispatch_id LEFT JOIN ticket t ON t.id=a.ticket_id LEFT JOIN counter c ON c.id=a.counter_id WHERE d.id IS NULL OR t.id IS NULL OR c.id IS NULL OR a.est_id<>d.est_id OR NOT (a.ticket_id <=> d.ticket_id) OR a.counter_id<>d.counter_id OR t.est_id<>a.est_id OR c.est_id<>a.est_id
            UNION ALL SELECT 'observation_assignment_incident_ticket_counter_mismatch', COUNT(*) FROM offline_observation o LEFT JOIN assignment a ON a.id=o.assignment_id LEFT JOIN reconciliation_incident i ON i.id=o.incident_id LEFT JOIN ticket t ON t.id=o.ticket_id LEFT JOIN counter c ON c.id=o.counter_id WHERE (o.assignment_id IS NOT NULL AND (a.id IS NULL OR a.est_id<>o.est_id OR NOT (a.ticket_id <=> o.ticket_id))) OR i.id IS NULL OR i.est_id<>o.est_id OR (o.ticket_id IS NOT NULL AND (t.id IS NULL OR t.est_id<>o.est_id)) OR (o.counter_id IS NOT NULL AND (c.id IS NULL OR c.est_id<>o.est_id))
            UNION ALL SELECT 'offline_observation_actor_tenant_mismatch', COUNT(*) FROM offline_observation o LEFT JOIN staff_account a ON a.id=o.actor_id WHERE a.id IS NULL OR a.est_id<>o.est_id
            UNION ALL SELECT 'reconciliation_actor_tenant_mismatch', COUNT(*) FROM (SELECT est_id,opened_by actor_id FROM reconciliation_incident UNION ALL SELECT est_id,resolved_by FROM reconciliation_incident WHERE resolved_by IS NOT NULL) x LEFT JOIN staff_account a ON a.id=x.actor_id WHERE a.id IS NULL OR a.est_id<>x.est_id
            UNION ALL SELECT 'credential_delivery_outcome_mismatch', COUNT(*) FROM credential_delivery d LEFT JOIN operation_outcome o ON o.id=d.outcome_id WHERE o.id IS NULL OR d.key_id IS NULL
            UNION ALL SELECT 'delivery_grant_target_or_tenant_mismatch', COUNT(*) FROM credential_delivery_grant g LEFT JOIN credential_delivery d ON d.outcome_id=g.outcome_id LEFT JOIN operation_outcome o ON o.id=d.outcome_id LEFT JOIN customer_credential c ON c.id=g.credential_id LEFT JOIN reservation r ON r.id=c.reservation_id LEFT JOIN ticket t ON t.id=c.ticket_id WHERE d.outcome_id IS NULL OR o.id IS NULL OR c.id IS NULL OR (r.id IS NULL)=(t.id IS NULL) OR (r.id IS NOT NULL AND (r.est_id<>o.est_id OR d.outcome_id<>g.outcome_id)) OR (t.id IS NOT NULL AND t.est_id<>o.est_id)
            UNION ALL SELECT 'time_window_inventory_missing', COUNT(*) FROM session_service s LEFT JOIN (SELECT session_service_id,COUNT(*) n FROM booking_inventory GROUP BY session_service_id) i ON i.session_service_id=s.id WHERE s.mode='TIME_WINDOW_BASED' AND i.n IS NULL
            UNION ALL SELECT 'time_window_mixed_interval_lengths', COUNT(*) FROM (SELECT session_service_id,MIN(TIMESTAMPDIFF(MICROSECOND,slot_start,slot_end)) mn,MAX(TIMESTAMPDIFF(MICROSECOND,slot_start,slot_end)) mx FROM booking_inventory GROUP BY session_service_id) x JOIN session_service s ON s.id=x.session_service_id WHERE s.mode='TIME_WINDOW_BASED' AND x.mn<>x.mx
            UNION ALL SELECT 'time_window_nonpositive_inventory_intervals', COUNT(*) FROM booking_inventory i JOIN session_service s ON s.id=i.session_service_id WHERE s.mode='TIME_WINDOW_BASED' AND i.slot_end<=i.slot_start
            UNION ALL SELECT 'time_window_fractional_minute_intervals', COUNT(*) FROM booking_inventory i JOIN session_service s ON s.id=i.session_service_id WHERE s.mode='TIME_WINDOW_BASED' AND MOD(TIMESTAMPDIFF(MICROSECOND,i.slot_start,i.slot_end),60000000)<>0
            UNION ALL SELECT 'time_window_out_of_range_intervals', COUNT(*) FROM booking_inventory i JOIN session_service s ON s.id=i.session_service_id WHERE s.mode='TIME_WINDOW_BASED' AND TIMESTAMPDIFF(MICROSECOND,i.slot_start,i.slot_end) NOT BETWEEN 60000000 AND 14400000000
            """;

    private LegacyTenantPreflight() { }

    static void verify(JdbcTemplate jdbc, String mode, String uuid, String code) {
        List<Long> counts = jdbc.query(CHECKS, (row, index) -> row.getObject("issue_count", Long.class),
                mode, mode, uuid, code);
        if (counts.size() != EXPECTED_CHECKS || counts.stream().anyMatch(count -> !Objects.equals(count, 0L))) {
            throw new IllegalStateException("The V13 tenant migration preflight did not pass");
        }
    }
}
