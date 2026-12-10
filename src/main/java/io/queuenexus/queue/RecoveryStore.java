package io.queuenexus.queue;

import static io.queuenexus.shared.BinaryUuid.bytes;
import static io.queuenexus.shared.BinaryUuid.fromBytes;

import io.queuenexus.policy.DispatchPolicy;
import io.queuenexus.policy.Recovery;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
class RecoveryStore {
    private record Row(UUID service, boolean operational, Recovery.State state, boolean stored) { }
    private record Waiting(UUID service, Recovery.Kind kind, boolean eligible, boolean absent) { }

    private final JdbcTemplate jdbc;

    RecoveryStore(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    Map<UUID, Recovery.Service> project(UUID establishment, Instant now) {
        var rows = jdbc.query("""
                SELECT s.id,EXISTS(SELECT 1 FROM counter_service cs JOIN counter c ON c.id=cs.counter_id
                    WHERE cs.est_id=s.est_id AND cs.service_id=s.id AND c.operational_state='OPEN')
                    AND NOT EXISTS(SELECT 1 FROM reconciliation_incident i WHERE i.active_est_id=s.est_id),
                    r.missed_progress,r.late_progress,r.gate_open,r.frozen,r.service_id IS NOT NULL
                FROM service s LEFT JOIN recovery_state r ON r.service_id=s.id
                WHERE s.est_id=? ORDER BY s.id
                """, (rs, row) -> {
                    boolean stored = rs.getBoolean(7);
                    var state = stored ? new Recovery.State(rs.getInt(3), rs.getInt(4), rs.getBoolean(5), rs.getBoolean(6))
                            : Recovery.State.INITIAL;
                    return new Row(fromBytes(rs.getBytes(1)), rs.getBoolean(2), state, stored);
                }, bytes(establishment));
        var waiting = jdbc.query("""
                SELECT ss.service_id,t.recovery_kind,
                    t.status='WAITING' AND t.presence='PRESENT' AND e.started_at<=?
                    AND a.id IS NULL AND EXISTS(
                        SELECT 1 FROM counter_service cs JOIN counter c ON c.id=cs.counter_id
                        JOIN staffed_interval i ON i.counter_id=c.id AND i.session_id=os.id
                        WHERE cs.est_id=t.est_id AND cs.service_id=ss.service_id AND c.operational_state='OPEN'
                         AND i.starts_at<=? AND (i.ends_at>? OR (i.ends_at>=os.scheduled_end_at AND ?>=os.scheduled_end_at))),
                    t.presence='ABSENT' AND t.status='WAITING'
                FROM ticket t JOIN session_service ss ON ss.id=t.session_service_id
                JOIN operating_session os ON os.id=ss.session_id AND os.est_id=t.est_id
                LEFT JOIN eligibility_episode e ON e.active_ticket_id=t.id
                LEFT JOIN assignment a ON a.active_ticket_id=t.id
                LEFT JOIN claim_attempt ca ON ca.live_ticket_id=t.id
                LEFT JOIN reservation r ON r.id=ca.reservation_id AND r.est_id=t.est_id
                LEFT JOIN missed_visit_recovery m ON m.recovery_ticket_id=t.id
                WHERE t.est_id=? AND t.recovery_kind IS NOT NULL AND t.status IN ('WAITING','INTERRUPTED')
                    AND (m.missed_reservation_id IS NULL OR m.active_recovery_ticket_id=t.id)
                    AND (ca.id IS NULL OR (r.status='CLAIMED' AND ca.claimed_at<r.claim_deadline
                         AND (ca.claimed_at>=r.early_at OR (ca.very_early AND r.verified_early_at<=ca.claimed_at))))
                """, (rs, row) -> new Waiting(fromBytes(rs.getBytes(1)), Recovery.Kind.valueOf(rs.getString(2)),
                rs.getBoolean(3), rs.getBoolean(4)), Timestamp.from(now), Timestamp.from(now), Timestamp.from(now), Timestamp.from(now),
                bytes(establishment));
        Map<UUID, EnumSet<Recovery.Kind>> eligible = new LinkedHashMap<>();
        Map<UUID, EnumSet<Recovery.Kind>> retained = new LinkedHashMap<>();
        var absent = new HashSet<UUID>();
        for (Waiting demand : waiting) {
            if (demand.absent()) {
                absent.add(demand.service());
            } else {
                retained.computeIfAbsent(demand.service(), id -> EnumSet.noneOf(Recovery.Kind.class)).add(demand.kind());
            }
            if (demand.eligible()) {
                eligible.computeIfAbsent(demand.service(), id -> EnumSet.noneOf(Recovery.Kind.class)).add(demand.kind());
            }
        }
        var empty = EnumSet.noneOf(Recovery.Kind.class);
        Map<UUID, Recovery.Service> result = new LinkedHashMap<>();
        for (Row row : rows) {
            var demand = new Recovery.Demand(row.operational(), eligible.getOrDefault(row.service(), empty),
                    retained.getOrDefault(row.service(), empty), absent.contains(row.service()));
            var normalized = row.state().normalize(demand);
            if (!normalized.equals(row.state()) && (row.stored() || !demand.retained().isEmpty())) {
                write(establishment, row.service(), normalized);
            }
            result.put(row.service(), new Recovery.Service(normalized, demand));
        }
        return result;
    }

    void afterDispatch(UUID establishment, DispatchPolicy.Input input, DispatchPolicy.Decision decision) {
        var selected = input.candidates().stream().filter(c -> c.ticketId().equals(decision.ticketId()))
                .findFirst().orElse(null);
        if (selected == null) {
            return;
        }
        var use = decision.recoveryUse();
        if (selected.recovery() != null) {
            int changed = jdbc.update("""
                    UPDATE ticket SET recovery_kind=NULL,missed_preference_used=(missed_preference_used OR ?)
                    WHERE est_id=? AND id=? AND recovery_kind=?
                    """, use != null && use.kind() == Recovery.Kind.MISSED, bytes(establishment),
                    bytes(selected.ticketId()), selected.recovery().name());
            if (changed != 1) {
                throw new IllegalStateException("Recovery selection no longer matches the coordinated snapshot.");
            }
        }
        if (input.mode() == DispatchPolicy.Mode.ARRIVAL_AWARE_FAIR) {
            UUID serviceId = selected.serviceSession().serviceId();
            var projection = input.recovery().get(serviceId);
            var state = projection.state();
            var next = state;
            if (use != null) {
                next = state.used(use.kind());
            } else if (decision.reason() == DispatchPolicy.Reason.FIFO_ORDER
                    || decision.reason() == DispatchPolicy.Reason.FAIRNESS_PROTECTION) {
                next = state.ordinary(projection.demand());
            }
            if (!next.equals(state)) {
                write(establishment, serviceId, next);
            }
        }
        if (selected.recovery() != null) {
            project(establishment, input.now());
        }
    }

    private void write(UUID establishment, UUID service, Recovery.State state) {
        jdbc.update("""
                INSERT INTO recovery_state (service_id,est_id,missed_progress,late_progress,gate_open,frozen)
                VALUES (?,?,?,?,?,?) AS incoming
                ON DUPLICATE KEY UPDATE missed_progress=incoming.missed_progress,late_progress=incoming.late_progress,
                    gate_open=incoming.gate_open,frozen=incoming.frozen
                """, bytes(service), bytes(establishment), state.missed(), state.late(), state.gateOpen(), state.frozen());
    }
}
