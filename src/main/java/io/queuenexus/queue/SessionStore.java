package io.queuenexus.queue;

import static io.queuenexus.shared.BinaryUuid.bytes;
import static io.queuenexus.shared.BinaryUuid.fromBytes;

import io.queuenexus.booking.SessionPhase;
import io.queuenexus.shared.BusinessProblem;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
class SessionStore {
    record Session(UUID id, LocalDate date, Instant opens, Instant ends, SessionPhase recorded,
                   Instant finalized, boolean hold) {
        SessionPhase effective(Instant now) {
            if (recorded == SessionPhase.CLOSING) return recorded;
            return SessionPhase.at(opens, ends, finalized, now);
        }
    }

    record Guards(int confirmed, int unresolvedTickets, int activeAssignments, int activeAlternatives, boolean hold) {
        boolean blocked() {
            return confirmed > 0 || unresolvedTickets > 0 || activeAssignments > 0 || activeAlternatives > 0 || hold;
        }
    }

    private static final String SELECT = """
            SELECT id,business_date,open_at,scheduled_end_at,phase,finalized_at,reconciliation_hold
            FROM operating_session WHERE est_id=?
            """;
    private static final RowMapper<Session> ROW = (rs, index) -> {
        Timestamp finalized = rs.getTimestamp(6);
        return new Session(fromBytes(rs.getBytes(1)), rs.getObject(2, LocalDate.class),
                rs.getTimestamp(3).toInstant(), rs.getTimestamp(4).toInstant(), SessionPhase.valueOf(rs.getString(5)),
                finalized == null ? null : finalized.toInstant(), rs.getBoolean(7));
    };

    private final JdbcTemplate jdbc;

    SessionStore(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    Session session(UUID establishment, UUID id) {
        return jdbc.query(SELECT + " AND id=?", ROW, bytes(establishment), bytes(id))
                .stream().findFirst().orElseThrow(BusinessProblem::missing);
    }

    List<Session> sessions(UUID establishment, LocalDate date) {
        return jdbc.query(SELECT + " AND business_date=? ORDER BY open_at,id", ROW, bytes(establishment), date);
    }

    List<Session> transitions(UUID establishment, Instant now) {
        return jdbc.query(SELECT + """
                  AND ((phase='SCHEDULED' AND open_at<=?) OR (phase='OPEN' AND scheduled_end_at<=?))
                ORDER BY open_at,id
                """, ROW, bytes(establishment), Timestamp.from(now), Timestamp.from(now));
    }

    void changePhase(UUID establishment, UUID id, SessionPhase phase, Instant now) {
        jdbc.update("UPDATE operating_session SET phase=?,finalized_at=? WHERE est_id=? AND id=?",
                phase.name(), phase == SessionPhase.FINALIZED ? Timestamp.from(now) : null, bytes(establishment), bytes(id));
    }

    List<UUID> due(UUID establishment, UUID session, Instant now) {
        return jdbc.query("""
                SELECT r.id FROM reservation r JOIN booking_inventory i ON i.id=r.inventory_id
                JOIN session_service ss ON ss.id=i.session_service_id
                WHERE r.est_id=? AND ss.session_id=? AND r.status='CONFIRMED' AND r.claim_deadline<=?
                ORDER BY r.inventory_id,r.id
                """, (rs, index) -> fromBytes(rs.getBytes(1)), bytes(establishment), bytes(session), Timestamp.from(now));
    }

    List<QueueService.TicketStatus> unservedCandidates(UUID establishment, UUID session) {
        return jdbc.query("""
                SELECT t.id,d.number,IF(t.status='WAITING' AND t.presence='ABSENT','ABSENT',t.status)
                FROM ticket t JOIN session_service ss ON ss.id=t.session_service_id
                JOIN display_issue d ON d.id=t.display_issue_id
                WHERE t.est_id=? AND ss.session_id=? AND t.status IN ('WAITING','SKIPPED')
                  AND NOT EXISTS(SELECT 1 FROM assignment a WHERE a.active_ticket_id=t.id)
                ORDER BY d.number
                """, (rs, index) -> new QueueService.TicketStatus(fromBytes(rs.getBytes(1)), rs.getLong(2), rs.getString(3)),
                bytes(establishment), bytes(session));
    }

    Guards guards(UUID establishment, Session session, Instant now) {
        byte[] est = bytes(establishment);
        byte[] id = bytes(session.id());
        return jdbc.queryForObject("""
                SELECT
                  (SELECT COUNT(*) FROM reservation r JOIN booking_inventory i ON i.id=r.inventory_id
                    JOIN session_service ss ON ss.id=i.session_service_id WHERE r.est_id=? AND ss.session_id=?
                    AND (r.status='CLAIMED' OR (r.status='CONFIRMED' AND r.claim_deadline>?))),
                  (SELECT COUNT(*) FROM ticket t JOIN session_service ss ON ss.id=t.session_service_id
                    WHERE t.est_id=? AND ss.session_id=? AND t.status IN ('WAITING','SKIPPED')),
                  (SELECT COUNT(*) FROM assignment a JOIN ticket t ON t.id=a.ticket_id
                    JOIN session_service ss ON ss.id=t.session_service_id
                    WHERE a.est_id=? AND ss.session_id=? AND a.active_ticket_id IS NOT NULL),
                  (SELECT COUNT(*) FROM missed_visit_recovery m
                    LEFT JOIN ticket t ON t.id=m.active_recovery_ticket_id
                    LEFT JOIN reservation r ON r.id=m.active_replacement_id
                    LEFT JOIN booking_inventory i ON i.id=r.inventory_id
                    JOIN session_service ss ON ss.id=COALESCE(t.session_service_id,i.session_service_id)
                    WHERE m.est_id=? AND ss.session_id=?
                      AND (t.id IS NOT NULL OR r.status='CLAIMED' OR (r.status='CONFIRMED' AND r.claim_deadline>?)))
                """, (rs,index) -> new Guards(rs.getInt(1), rs.getInt(2), rs.getInt(3), rs.getInt(4), session.hold()),
                est, id, Timestamp.from(now), est, id, est, id, est, id, Timestamp.from(now));
    }
}
