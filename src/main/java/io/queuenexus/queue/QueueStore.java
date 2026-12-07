package io.queuenexus.queue;

import static io.queuenexus.shared.BinaryUuid.bytes;
import static io.queuenexus.shared.BinaryUuid.fromBytes;

import io.queuenexus.policy.DispatchPolicy.BookingMode;
import io.queuenexus.policy.DispatchPolicy.Bypass;
import io.queuenexus.policy.DispatchPolicy.Candidate;
import io.queuenexus.policy.DispatchPolicy.Fairness;
import io.queuenexus.policy.DispatchPolicy.Mode;
import io.queuenexus.policy.DispatchPolicy.OrderKey;
import io.queuenexus.policy.DispatchPolicy.Reason;
import io.queuenexus.policy.DispatchPolicy.ServiceSession;
import io.queuenexus.reliability.SequenceAllocator;
import io.queuenexus.reliability.SequenceAllocator.Kind;
import io.queuenexus.shared.BusinessProblem;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
class QueueStore {
    record Terms(UUID session, UUID sessionService, String serviceCode, LocalDate date, Instant opens, Instant ends) { }
    record Reservation(UUID id, Terms terms, String status, Instant early, Instant preference, Instant deadline) { }
    record Ticket(UUID id, UUID reservation, long displayNumber, String status) { }
    record PriorityTarget(Ticket ticket, Long prioritySequence) { }
    record Counter(UUID id, String code, String state, int flexibility) { }
    record Assignment(UUID id, UUID counter, UUID ticket, UUID reservation, long displayNumber,
                      String state, String ticketState, String presence, Instant deadline) { }

    private static final String TERMS = """
            SELECT os.id,ss.id,s.code,os.business_date,os.open_at,os.scheduled_end_at
            """;
    private static final String WAITING_TICKET = """
            FROM ticket t JOIN eligibility_episode e ON e.active_ticket_id=t.id AND e.est_id=t.est_id
            JOIN session_service ss ON ss.id=t.session_service_id
            JOIN operating_session os ON os.id=ss.session_id AND os.est_id=t.est_id
            JOIN service s ON s.id=ss.service_id AND s.est_id=t.est_id
            LEFT JOIN assignment a ON a.active_ticket_id=t.id
            LEFT JOIN claim_attempt ca ON ca.ticket_id=t.id
            LEFT JOIN reservation r ON r.id=ca.reservation_id AND r.est_id=t.est_id
            """;
    private static final String ELIGIBLE_WAITING = """
            WHERE t.est_id=? AND t.status='WAITING' AND t.presence='PRESENT' AND a.id IS NULL
              AND (ca.id IS NULL OR (r.status='CLAIMED' AND ca.claimed_at>=r.early_at
                                    AND ca.claimed_at<r.claim_deadline))
            """;
    private final JdbcTemplate jdbc;
    private final SequenceAllocator sequences;

    QueueStore(JdbcTemplate jdbc, SequenceAllocator sequences) {
        this.jdbc = jdbc;
        this.sequences = sequences;
    }

    Mode policy(UUID establishment) {
        return Mode.valueOf(jdbc.queryForObject("SELECT policy FROM establishment WHERE id=?",
                String.class, bytes(establishment)));
    }

    Terms session(UUID establishment, UUID session, String service) {
        return jdbc.query(TERMS + """
                FROM operating_session os JOIN session_service ss ON ss.session_id=os.id
                JOIN service s ON s.id=ss.service_id AND s.est_id=os.est_id
                WHERE os.est_id=? AND os.id=? AND s.code=? AND s.enabled AND ss.mode='TIME_WINDOW_BASED'
                """, (rs, row) -> terms(rs), bytes(establishment), bytes(session), service)
                .stream().findFirst().orElseThrow(BusinessProblem::missing);
    }

    Reservation reservation(UUID establishment, UUID reservation) {
        return jdbc.query(TERMS + """
                ,r.status,r.early_at,r.preference_at,r.claim_deadline
                FROM reservation r JOIN booking_inventory i ON i.id=r.inventory_id
                JOIN session_service ss ON ss.id=i.session_service_id
                JOIN operating_session os ON os.id=ss.session_id AND os.est_id=r.est_id
                JOIN service s ON s.id=ss.service_id AND s.est_id=os.est_id
                WHERE r.est_id=? AND r.id=? AND ss.mode='TIME_WINDOW_BASED'
                """, (rs, row) -> new Reservation(reservation, terms(rs), rs.getString(7),
                instant(rs, 8), instant(rs, 9), instant(rs, 10)), bytes(establishment), bytes(reservation))
                .stream().findFirst().orElseThrow(BusinessProblem::missing);
    }

    boolean staffed(Terms terms, Instant now) {
        return exists("""
                SELECT EXISTS(SELECT 1 FROM session_service ss
                JOIN counter_service cs ON cs.service_id=ss.service_id
                JOIN counter c ON c.id=cs.counter_id AND c.est_id=cs.est_id
                JOIN staffed_interval si ON si.counter_id=c.id AND si.session_id=ss.session_id
                WHERE ss.id=? AND c.operational_state='OPEN' AND si.starts_at<=? AND si.ends_at>?)
                """, bytes(terms.sessionService()), ts(now), ts(now));
    }

    Ticket admit(UUID establishment, Terms terms, UUID reservation, Instant preference, Instant now) {
        UUID ticket = UUID.randomUUID();
        UUID display = UUID.randomUUID();
        long displayNumber = sequences.next(establishment, Kind.DISPLAY, terms.date());
        long queueSequence = sequences.next(establishment, Kind.QUEUE, null);
        long episodeSequence = sequences.next(establishment, Kind.EPISODE, null);
        jdbc.update("INSERT INTO display_issue (id,est_id,business_date,number,issued_at) VALUES (?,?,?,?,?)",
                bytes(display), bytes(establishment), terms.date(), displayNumber, ts(now));
        jdbc.update("""
                INSERT INTO ticket (id,est_id,session_service_id,display_issue_id,status,presence,queue_seq,admitted_at,preference_at)
                VALUES (?,?,?,?,'WAITING','PRESENT',?,?,?)
                """, bytes(ticket), bytes(establishment), bytes(terms.sessionService()), bytes(display),
                queueSequence, ts(now), preference == null ? null : ts(preference));
        jdbc.update("""
                INSERT INTO eligibility_episode (id,est_id,ticket_id,episode_seq,started_at) VALUES (?,?,?,?,?)
                """, bytes(UUID.randomUUID()), bytes(establishment), bytes(ticket), episodeSequence, ts(now));
        if (reservation != null) {
            jdbc.update("UPDATE reservation SET status='CLAIMED' WHERE id=?", bytes(reservation));
            jdbc.update("INSERT INTO claim_attempt (id,reservation_id,ticket_id,claimed_at) VALUES (?,?,?,?)",
                    bytes(UUID.randomUUID()), bytes(reservation), bytes(ticket), ts(now));
        }
        return new Ticket(ticket, reservation, displayNumber, "WAITING");
    }

    Ticket ticket(UUID establishment, UUID ticket) {
        return jdbc.query("""
                SELECT ca.reservation_id,d.number,t.status FROM ticket t JOIN display_issue d ON d.id=t.display_issue_id
                LEFT JOIN claim_attempt ca ON ca.ticket_id=t.id WHERE t.est_id=? AND t.id=?
                """, (rs,row) -> new Ticket(ticket, nullableUuid(rs, 1), rs.getLong(2), rs.getString(3)),
                bytes(establishment), bytes(ticket)).stream().findFirst().orElseThrow(BusinessProblem::missing);
    }

    UUID claimedTicket(UUID establishment, UUID reservation) {
        return jdbc.query("""
                SELECT t.id FROM claim_attempt ca JOIN ticket t ON t.id=ca.ticket_id
                WHERE ca.reservation_id=? AND t.est_id=?
                """, (rs,row) -> fromBytes(rs.getBytes(1)), bytes(reservation), bytes(establishment))
                .stream().findFirst().orElse(null);
    }

    Counter counter(UUID establishment, UUID id) {
        return jdbc.query("""
                SELECT c.code,c.operational_state,(SELECT COUNT(*) FROM counter_service cs
                    WHERE cs.est_id=c.est_id AND cs.counter_id=c.id)
                FROM counter c WHERE c.est_id=? AND c.id=?
                """, (rs, row) -> new Counter(id, rs.getString(1), rs.getString(2), rs.getInt(3)),
                bytes(establishment), bytes(id)).stream().findFirst().orElseThrow(BusinessProblem::missing);
    }

    boolean occupied(UUID counter) {
        return exists("SELECT EXISTS(SELECT 1 FROM assignment WHERE active_counter_id=?)", bytes(counter));
    }

    List<Candidate> candidates(UUID establishment, UUID counter, Instant now) {
        return jdbc.query("""
                SELECT t.id,e.started_at,e.episode_seq,t.queue_seq,ss.service_id,ss.session_id,ss.mode,
                       t.priority_at,t.priority_seq,r.booking_sequence,
                       ca.claimed_at,t.preference_at,r.claim_deadline,e.ordinary_tally,e.ordinary_archived_at
                """ + WAITING_TICKET + """
                JOIN counter_service cs ON cs.est_id=t.est_id AND cs.counter_id=? AND cs.service_id=ss.service_id
                """ + ELIGIBLE_WAITING + """
                  AND EXISTS(SELECT 1 FROM staffed_interval i WHERE i.session_id=os.id AND i.counter_id=cs.counter_id
                    AND i.starts_at<=? AND (i.ends_at>? OR (i.ends_at>=os.scheduled_end_at AND ?>=os.scheduled_end_at)))
                """, (rs, row) -> candidate(rs), bytes(counter), bytes(establishment), ts(now), ts(now), ts(now));
    }

    private static Candidate candidate(ResultSet rs) throws SQLException {
        var age = new OrderKey(instant(rs, 2), rs.getLong(3));
        long queueSequence = rs.getLong(4);
        var serviceSession = new ServiceSession(fromBytes(rs.getBytes(5)), fromBytes(rs.getBytes(6)),
                BookingMode.valueOf(rs.getString(7)));
        var priority = orderKey(rs.getTimestamp(8), rs.getLong(9));
        var reservation = reservationForEpisode(rs, age, queueSequence);
        var fairness = new Fairness(rs.getInt(14), rs.getTimestamp(15) != null);
        return new Candidate(fromBytes(rs.getBytes(1)), serviceSession, queueSequence, age, age,
                true, true, true, true, false, fairness, priority, reservation);
    }

    private static io.queuenexus.policy.DispatchPolicy.Reservation reservationForEpisode(
            ResultSet rs, OrderKey age, long queueSequence) throws SQLException {
        long bookingSequence = rs.getLong(10);
        Timestamp claimedAt = rs.getTimestamp(11);
        Timestamp windowStart = rs.getTimestamp(12);
        if (claimedAt == null || claimedAt.toInstant().isBefore(age.enteredAt())) {
            return null;
        }
        // The current booking workflow only persists verified time-window claims.
        if (windowStart == null) {
            return null;
        }
        // Admission order provides the stable tie when early claims activate together.
        return io.queuenexus.policy.DispatchPolicy.Reservation.windowClaim(bookingSequence, claimedAt.toInstant(),
                windowStart.toInstant(), instant(rs, 13), queueSequence);
    }

    private static OrderKey orderKey(Timestamp entered, long sequence) {
        return entered == null ? null : new OrderKey(entered.toInstant(), sequence);
    }

    PriorityTarget priorityTarget(UUID establishment, UUID id, Instant now) {
        Ticket ticket = ticket(establishment, id);
        return jdbc.query("""
                SELECT t.priority_seq
                """ + WAITING_TICKET + ELIGIBLE_WAITING + """
                  AND t.id=? AND e.started_at<=?
                """, (rs, row) -> new PriorityTarget(ticket, rs.getObject(1, Long.class)),
                bytes(establishment), bytes(id), ts(now))
                .stream().findFirst().orElseThrow(() -> BusinessProblem.conflict(
                        "INVALID_STATE_TRANSITION", "Priority requires an eligible, present waiting ticket."));
    }

    Long changePriority(UUID establishment, UUID ticket, boolean grant, Instant now) {
        Long sequence = grant ? sequences.next(establishment, Kind.PRIORITY, null) : null;
        jdbc.update("UPDATE ticket SET priority_at=?, priority_seq=? WHERE est_id=? AND id=?",
                grant ? ts(now) : null, sequence, bytes(establishment), bytes(ticket));
        return sequence;
    }

    UUID recordDispatch(UUID establishment, UUID counter, UUID ticket, UUID operation, int step,
                        Mode mode, Reason reason, String explanation, Instant now) {
        UUID dispatch = UUID.randomUUID();
        jdbc.update("""
                INSERT INTO dispatch_record
                    (id,est_id,counter_id,ticket_id,operation_id,step_no,policy,reason,explanation,decided_at)
                VALUES (?,?,?,?,?,?,?,?,?,?)
                """, bytes(dispatch), bytes(establishment), bytes(counter), ticket == null ? null : bytes(ticket),
                bytes(operation), step, mode.name(), reason.name(), explanation, ts(now));
        return dispatch;
    }

    void archiveOrdinaryTally(UUID establishment, long sequence, Instant now) {
        requireChanged(jdbc.update("""
                UPDATE eligibility_episode SET ordinary_archived_at=?
                WHERE est_id=? AND episode_seq=? AND ended_at IS NULL
                  AND ordinary_tally=1 AND ordinary_archived_at IS NULL
                """, ts(now), bytes(establishment), sequence));
    }

    void recordBypass(UUID establishment, UUID dispatch, Bypass bypass, Instant now) {
        byte[] est = bytes(establishment);
        requireChanged(jdbc.update("""
                UPDATE eligibility_episode SET ordinary_tally=?,protected_at=?
                WHERE est_id=? AND episode_seq=? AND ended_at IS NULL
                  AND ordinary_tally=? AND ordinary_archived_at IS NULL
                """, bypass.after(), bypass.earnsProtection() ? ts(now) : null,
                est, bypass.episodeSequence(), bypass.before()));
        requireChanged(jdbc.update("""
                INSERT INTO bypass_event (est_id,dispatch_id,episode_id,tally_before,tally_after,qualified_at)
                SELECT est_id,?,id,?,?,? FROM eligibility_episode WHERE est_id=? AND episode_seq=?
                """, bytes(dispatch), bypass.before(), bypass.after(), ts(now), est, bypass.episodeSequence()));
    }

    private static void requireChanged(int changed) {
        if (changed != 1) {
            throw new IllegalStateException("Dispatch snapshot no longer matches the coordinated state.");
        }
    }

    UUID call(UUID establishment, UUID counter, UUID ticket, UUID dispatch, Instant now, Instant deadline) {
        UUID id = UUID.randomUUID();
        requireChanged(jdbc.update("UPDATE ticket SET status='CALLED' WHERE est_id=? AND id=? AND status='WAITING'",
                bytes(establishment), bytes(ticket)));
        jdbc.update("""
                INSERT INTO assignment (id,est_id,ticket_id,counter_id,dispatch_id,status,called_at,start_cutoff_at)
                VALUES (?,?,?,?,?,'CALLED',?,?)
                """, bytes(id), bytes(establishment), bytes(ticket), bytes(counter), bytes(dispatch), ts(now), ts(deadline));
        return id;
    }

    Assignment assignment(UUID establishment, UUID id) {
        return jdbc.query("""
                SELECT a.counter_id,a.ticket_id,ca.reservation_id,d.number,a.status,t.status,t.presence,a.start_cutoff_at
                FROM assignment a JOIN ticket t ON t.id=a.ticket_id JOIN display_issue d ON d.id=t.display_issue_id
                LEFT JOIN claim_attempt ca ON ca.ticket_id=t.id WHERE a.est_id=? AND a.id=?
                """, (rs,row) -> new Assignment(id, fromBytes(rs.getBytes(1)), fromBytes(rs.getBytes(2)),
                nullableUuid(rs, 3), rs.getLong(4), rs.getString(5), rs.getString(6), rs.getString(7), instant(rs, 8)),
                bytes(establishment), bytes(id)).stream().findFirst().orElseThrow(BusinessProblem::missing);
    }

    void start(Assignment assignment, Instant now) {
        jdbc.update("UPDATE ticket SET status='IN_SERVICE' WHERE id=?", bytes(assignment.ticket()));
        jdbc.update("UPDATE assignment SET status='IN_SERVICE',started_at=? WHERE id=?", ts(now), bytes(assignment.id()));
    }

    void finish(Assignment assignment, Instant now, boolean completed) {
        if (completed && assignment.reservation() != null) {
            int changed = jdbc.update("UPDATE reservation SET status='FULFILLED',terminal_at=? WHERE id=? AND status='CLAIMED'",
                    ts(now), bytes(assignment.reservation()));
            if (changed != 1) {
                throw BusinessProblem.conflict("INVALID_STATE_TRANSITION", "The linked reservation is not claimed.");
            }
        }
        jdbc.update("UPDATE ticket SET status=?,terminal_at=? WHERE id=?", completed ? "COMPLETED" : "SKIPPED",
                completed ? ts(now) : null, bytes(assignment.ticket()));
        jdbc.update("UPDATE assignment SET status=?,ended_at=? WHERE id=?", completed ? "COMPLETED" : "MISSED",
                ts(now), bytes(assignment.id()));
        jdbc.update("UPDATE eligibility_episode SET ended_at=? WHERE active_ticket_id=?", ts(now), bytes(assignment.ticket()));
    }

    List<UUID> due(UUID establishment, Instant now) {
        return jdbc.query("""
                SELECT a.id FROM assignment a JOIN counter c ON c.id=a.counter_id
                WHERE a.est_id=? AND a.status='CALLED' AND a.start_cutoff_at<=? AND c.operational_state<>'CLOSED'
                ORDER BY a.start_cutoff_at,a.id LIMIT 100
                """, (rs,row) -> fromBytes(rs.getBytes(1)), bytes(establishment), ts(now));
    }

    private boolean exists(String sql, Object... parameters) {
        return Boolean.TRUE.equals(jdbc.queryForObject(sql, Boolean.class, parameters));
    }

    private static Terms terms(ResultSet rs) throws SQLException {
        return new Terms(fromBytes(rs.getBytes(1)), fromBytes(rs.getBytes(2)), rs.getString(3),
                rs.getObject(4, LocalDate.class), instant(rs, 5), instant(rs, 6));
    }

    private static UUID nullableUuid(ResultSet rs, int column) throws SQLException {
        byte[] value = rs.getBytes(column);
        return value == null ? null : fromBytes(value);
    }

    private static Instant instant(ResultSet rs, int column) throws SQLException {
        return rs.getTimestamp(column).toInstant();
    }

    private static Timestamp ts(Instant time) { return Timestamp.from(time); }
}
