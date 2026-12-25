package io.queuenexus.queue;

import static io.queuenexus.shared.BinaryUuid.bytes;
import static io.queuenexus.shared.BinaryUuid.fromBytes;

import io.queuenexus.policy.DispatchPolicy.BookingMode;
import io.queuenexus.policy.DispatchPolicy.Bypass;
import io.queuenexus.policy.DispatchPolicy.Candidate;
import io.queuenexus.policy.DispatchPolicy.Fairness;
import io.queuenexus.reliability.DisplayIssues;
import io.queuenexus.policy.DispatchPolicy.Mode;
import io.queuenexus.policy.DispatchPolicy.OrderKey;
import io.queuenexus.policy.DispatchPolicy.Reason;
import io.queuenexus.policy.DispatchPolicy.ServiceSession;
import io.queuenexus.policy.Recovery;
import io.queuenexus.reliability.SequenceAllocator;
import io.queuenexus.reliability.SequenceAllocator.Kind;
import io.queuenexus.shared.BusinessProblem;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
class QueueStore {
    record Terms(UUID session, UUID sessionService, String serviceCode, LocalDate date, Instant opens, Instant ends,
                 BookingMode mode, ZoneId zone, Instant lateCutoff, Instant ordinaryCutoff, boolean finalized, boolean closing) {
        boolean admitsWalkIn(Instant now) {
            return admitsOnsite(now) && now.isBefore(ordinaryCutoff);
        }
        boolean admitsLate(Instant now) {
            return admitsOnsite(now) && now.isBefore(lateCutoff);
        }
        private boolean admitsOnsite(Instant now) {
            return !finalized && !closing && date.equals(now.atZone(zone).toLocalDate())
                    && !now.isBefore(opens) && now.isBefore(ends);
        }
    }
    record Reservation(UUID id, Terms terms, String status, Instant early, Instant preference, Instant deadline,
                       UUID inventory, DisplayIssues.Issue display, OrderKey verification, UUID chain) {
        boolean veryEarly(Instant now) {
            return terms.mode() == BookingMode.TIME_WINDOW_BASED && terms.admitsOnsite(now) && now.isBefore(early);
        }
    }
    record Ticket(UUID id, UUID reservation, long displayNumber, String status) { }
    record PresenceTarget(Ticket ticket, String presence, boolean hadMiss, boolean occupied,
                          boolean missedPreferenceUsed, Recovery.Kind recovery) { }
    record RemedyTarget(UUID attempt, UUID ticket, DisplayIssues.Issue display, boolean everAssigned) { }
    record PriorityTarget(Ticket ticket, Long prioritySequence) { }
    record EndedEpisode(UUID id, Instant started, long sequence, Instant ended, int tally, Instant protectedAt,
                        Instant archivedAt) { }
    record Counter(UUID id, String code, String state, int flexibility) { }
    record Assignment(UUID establishment, UUID id, UUID counter, UUID ticket, UUID reservation, long displayNumber,
                      String state, String ticketState, String presence, Instant deadline, Instant started, Instant called) { }

    private static final String TERMS = """
            SELECT os.id,ss.id,s.code,os.business_date,os.open_at,os.scheduled_end_at,ss.mode,os.zone,
                   COALESCE(os.late_recovery_cutoff_at,os.scheduled_end_at),
                   COALESCE(os.ordinary_cutoff_at,os.scheduled_end_at) AS ordinary_cutoff,
                   os.finalized_at IS NOT NULL AS is_finalized, os.phase='CLOSING' AS is_closing
            """;
    private static final String RESERVATION_TERMS = TERMS + """
            ,r.id,r.status,r.early_at,r.preference_at,r.claim_deadline,r.inventory_id,r.display_issue_id,
             d.number,r.verified_early_at,r.verified_early_seq,r.chain_id
            FROM reservation r JOIN booking_inventory i ON i.id=r.inventory_id
            JOIN session_service ss ON ss.id=i.session_service_id
            JOIN operating_session os ON os.id=ss.session_id AND os.est_id=r.est_id
            JOIN service s ON s.id=ss.service_id AND s.est_id=os.est_id
            LEFT JOIN display_issue d ON d.id=r.display_issue_id
            """;
    private static final String WAITING_TICKET = """
            FROM ticket t JOIN eligibility_episode e ON e.active_ticket_id=t.id AND e.est_id=t.est_id
            JOIN session_service ss ON ss.id=t.session_service_id
            JOIN operating_session os ON os.id=ss.session_id AND os.est_id=t.est_id
            JOIN service s ON s.id=ss.service_id AND s.est_id=t.est_id
            LEFT JOIN assignment a ON a.active_ticket_id=t.id
            LEFT JOIN claim_attempt ca ON ca.live_ticket_id=t.id
            LEFT JOIN reservation r ON r.id=ca.reservation_id AND r.est_id=t.est_id
            """;
    private static final String ELIGIBLE_WAITING = """
            WHERE t.est_id=? AND os.finalized_at IS NULL AND t.status='WAITING' AND t.presence='PRESENT' AND a.id IS NULL
              AND (ca.id IS NULL OR (r.status='CLAIMED' AND ca.claimed_at<r.claim_deadline
                  AND (ca.claimed_at>=r.early_at OR (ca.very_early AND r.verified_early_at<=ca.claimed_at))))
            """;
    private final JdbcTemplate jdbc;
    private final SequenceAllocator sequences;
    private final DisplayIssues displays;

    QueueStore(JdbcTemplate jdbc, SequenceAllocator sequences, DisplayIssues displays) {
        this.jdbc = jdbc;
        this.sequences = sequences;
        this.displays = displays;
    }

    Mode policy(UUID establishment) {
        return Mode.valueOf(jdbc.queryForObject("SELECT policy FROM establishment WHERE id=?",
                String.class, bytes(establishment)));
    }

    Terms session(UUID establishment, UUID session, String service) {
        return jdbc.query(TERMS + """
                FROM operating_session os JOIN session_service ss ON ss.session_id=os.id
                JOIN service s ON s.id=ss.service_id AND s.est_id=os.est_id
                WHERE os.est_id=? AND os.id=? AND s.code=? AND s.enabled
                """, (rs, row) -> terms(rs), bytes(establishment), bytes(session), service)
                .stream().findFirst().orElseThrow(BusinessProblem::missing);
    }

    Terms ticketTerms(UUID establishment, UUID ticket) {
        return jdbc.query(TERMS + """
                FROM ticket t JOIN session_service ss ON ss.id=t.session_service_id
                JOIN operating_session os ON os.id=ss.session_id AND os.est_id=t.est_id
                JOIN service s ON s.id=ss.service_id AND s.est_id=os.est_id
                WHERE t.est_id=? AND t.id=?
                """, (rs, row) -> terms(rs), bytes(establishment), bytes(ticket))
                .stream().findFirst().orElseThrow(BusinessProblem::missing);
    }

    Reservation reservation(UUID establishment, UUID reservation) {
        return jdbc.query(RESERVATION_TERMS + "WHERE r.est_id=? AND r.id=?",
                (rs, row) -> reservation(rs), bytes(establishment), bytes(reservation))
                .stream().findFirst().orElseThrow(BusinessProblem::missing);
    }

    void lockReservation(UUID establishment, UUID reservation) {
        jdbc.queryForObject("SELECT id FROM reservation WHERE est_id=? AND id=? FOR UPDATE", byte[].class,
                bytes(establishment), bytes(reservation));
    }

    List<Reservation> earlyReservations(UUID establishment, UUID counter, Instant now) {
        return jdbc.query(RESERVATION_TERMS + """
                JOIN counter_service cs ON cs.est_id=r.est_id AND cs.service_id=ss.service_id AND cs.counter_id=?
                WHERE r.est_id=? AND r.status='CONFIRMED' AND ss.mode='TIME_WINDOW_BASED'
                  AND r.verified_early_at<=? AND r.early_at>? AND r.claim_deadline>?
                  AND EXISTS(SELECT 1 FROM staffed_interval si WHERE si.session_id=os.id AND si.counter_id=cs.counter_id
                             AND si.starts_at<=? AND si.ends_at>?)
                """, (rs, row) -> reservation(rs), bytes(counter), bytes(establishment),
                ts(now), ts(now), ts(now), ts(now), ts(now))
                .stream().filter(r -> r.veryEarly(now)).toList();
    }

    private static Reservation reservation(ResultSet rs) throws SQLException {
        UUID displayId = nullableUuid(rs, 19);
        var display = displayId == null ? null : new DisplayIssues.Issue(displayId, rs.getLong(20));
        return new Reservation(fromBytes(rs.getBytes(13)), terms(rs), rs.getString(14), instant(rs, 15),
                instant(rs, 16), instant(rs, 17), fromBytes(rs.getBytes(18)), display,
                orderKey(rs.getTimestamp(21), rs.getLong(22)), fromBytes(rs.getBytes(23)));
    }

    void verifyEarly(UUID establishment, UUID reservation, Instant now) {
        long sequence = sequences.next(establishment, Kind.EARLY_VERIFICATION, null);
        requireChanged(jdbc.update("""
                UPDATE reservation SET verified_early_at=?,verified_early_seq=? WHERE est_id=? AND id=?
                  AND status='CONFIRMED' AND verified_early_at IS NULL
                """, ts(now), sequence, bytes(establishment), bytes(reservation)));
    }

    void convert(UUID establishment, Reservation reservation, UUID ticket, Instant now) {
        requireChanged(jdbc.update("""
                UPDATE reservation SET status='CANCELLED',terminal_at=?,converted_ticket_id=?
                WHERE est_id=? AND id=? AND status='CONFIRMED' AND converted_ticket_id IS NULL
                  AND NOT EXISTS(SELECT 1 FROM claim_attempt WHERE reservation_id=?)
                """, ts(now), bytes(ticket), bytes(establishment), bytes(reservation.id()), bytes(reservation.id())));
        displays.retireReservationIssue(establishment, reservation.id(), now);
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

    Ticket admit(UUID establishment, Terms terms, Instant now) {
        return admit(establishment, terms, null, null, false, false, null, now);
    }

    Ticket claim(UUID establishment, Reservation reservation, boolean veryEarly, Instant now) {
        return admit(establishment, reservation.terms(), reservation, reservation.display(), veryEarly, false, null, now);
    }

    private Ticket admit(UUID establishment, Terms terms, Reservation reservation, DisplayIssues.Issue reservedDisplay,
                         boolean veryEarly, boolean remedial, Recovery.Kind recovery, Instant now) {
        UUID ticket = UUID.randomUUID();
        UUID reservationId = reservation == null ? null : reservation.id();
        var display = reservedDisplay == null ? displays.issue(establishment, terms.date(), now) : reservedDisplay;
        long queueSequence = sequences.next(establishment, Kind.QUEUE, null);
        if (reservation != null && !remedial) {
            requireChanged(jdbc.update("UPDATE reservation SET status='CLAIMED' WHERE est_id=? AND id=? AND status='CONFIRMED'",
                    bytes(establishment), bytes(reservationId)));
        }
        jdbc.update("""
                INSERT INTO ticket (id,est_id,session_service_id,display_issue_id,status,presence,queue_seq,admitted_at,preference_at,recovery_kind)
                VALUES (?,?,?,?,'WAITING','PRESENT',?,?,?,?)
                """, bytes(ticket), bytes(establishment), bytes(terms.sessionService()), bytes(display.id()),
                queueSequence, ts(now), reservation == null ? null : ts(reservation.preference()), recovery == null ? null : recovery.name());
        if(reservationId!=null) associateCustomer(establishment,reservationId,ticket);
        startEpisode(establishment, ticket, now);
        if (reservationId != null) {
            jdbc.update("""
                    INSERT INTO claim_attempt (id,reservation_id,ticket_id,claimed_at,very_early,attempt_kind,est_id) VALUES (?,?,?,?,?,?,?)
                    """, bytes(UUID.randomUUID()), bytes(reservationId), bytes(ticket), ts(now), veryEarly,
                    remedial ? "REMEDIAL" : "NORMAL", bytes(establishment));
        }
        return new Ticket(ticket, reservationId, display.number(), "WAITING");
    }

    private void startEpisode(UUID establishment, UUID ticket, Instant now) {
        long sequence = sequences.next(establishment, Kind.EPISODE, null);
        jdbc.update("""
                INSERT INTO eligibility_episode (id,est_id,ticket_id,episode_seq,started_at) VALUES (?,?,?,?,?)
                """, bytes(UUID.randomUUID()), bytes(establishment), bytes(ticket), sequence, ts(now));
    }

    void requireLateAvailable(UUID establishment, Reservation reservation) {
        if (exists("""
                SELECT EXISTS(
                    SELECT 1 FROM missed_visit_recovery m WHERE m.missed_reservation_id=?
                      AND m.recovery_ticket_id IS NOT NULL
                    UNION ALL SELECT 1 FROM missed_visit_recovery m WHERE m.est_id=? AND m.chain_id=?
                      AND (m.active_chain_id IS NOT NULL OR m.late_completed)
                    UNION ALL SELECT 1 FROM reservation r WHERE r.est_id=? AND r.chain_id=? AND r.id<>?
                      AND r.status IN ('CONFIRMED','CLAIMED','FULFILLED')
                    UNION ALL SELECT 1 FROM claim_attempt WHERE reservation_id=?)
                """, bytes(reservation.id()), bytes(establishment), bytes(reservation.chain()), bytes(establishment),
                bytes(reservation.chain()), bytes(reservation.id()), bytes(reservation.id()))) {
            throw BusinessProblem.conflict("INVALID_STATE_TRANSITION", "This visit already has a claim or another admission.");
        }
    }

    Ticket admitLate(UUID establishment, Reservation reservation, Instant now) {
        if (reservation.display() != null) {
            displays.restoreForSameReservation(establishment, reservation.id());
        }
        var ticket = admit(establishment, reservation.terms(), null, reservation.display(), false, false, Recovery.Kind.LATE, now);
        associateCustomer(establishment,reservation.id(),ticket.id());
        int linked = jdbc.update("""
                UPDATE missed_visit_recovery SET recovery_ticket_id=?,active_recovery_ticket_id=?
                WHERE missed_reservation_id=? AND est_id=? AND recovery_ticket_id IS NULL AND active_replacement_id IS NULL
                """, bytes(ticket.id()), bytes(ticket.id()), bytes(reservation.id()), bytes(establishment));
        if (linked == 0) {
            jdbc.update("""
                    INSERT INTO missed_visit_recovery (missed_reservation_id,est_id,chain_id,recovery_ticket_id,active_recovery_ticket_id)
                    VALUES (?,?,?,?,?)
                    """, bytes(reservation.id()), bytes(establishment), bytes(reservation.chain()), bytes(ticket.id()), bytes(ticket.id()));
        }
        return ticket;
    }

    void associateCustomer(UUID establishment,UUID reservation,UUID ticket) {
        jdbc.update("""
                UPDATE ticket t JOIN reservation r ON r.est_id=t.est_id AND r.id=?
                SET t.tenant_customer_id=r.tenant_customer_id,t.visit_comments=r.visit_comments,
                    t.privacy_notice_version=r.privacy_notice_version
                WHERE t.est_id=? AND t.id=?
                """,bytes(reservation),bytes(establishment),bytes(ticket));
    }

    void attachCustomer(UUID establishment,UUID ticket,
            io.queuenexus.identity.customer.CustomerCapturePolicy.Captured captured) {
        if(captured.customerId()!=null || captured.comments()!=null)
            jdbc.update("UPDATE ticket SET tenant_customer_id=?,visit_comments=?,privacy_notice_version=? WHERE est_id=? AND id=?",
                    captured.customerId()==null?null:bytes(captured.customerId()),captured.comments(),captured.noticeVersion(),
                    bytes(establishment),bytes(ticket));
    }

    PresenceTarget presenceTarget(UUID establishment, UUID ticket) {
        var target = ticket(establishment, ticket);
        return jdbc.queryForObject("""
                SELECT t.presence,EXISTS(SELECT 1 FROM assignment a WHERE a.ticket_id=t.id AND a.status='MISSED'),
                       EXISTS(SELECT 1 FROM assignment a WHERE a.active_ticket_id=t.id),
                       t.missed_preference_used,t.recovery_kind
                FROM ticket t WHERE t.est_id=? AND t.id=?
                """, (rs,row) -> new PresenceTarget(target, rs.getString(1), rs.getBoolean(2), rs.getBoolean(3),
                rs.getBoolean(4), recoveryKind(rs.getString(5))), bytes(establishment), bytes(ticket));
    }

    void returned(UUID establishment, UUID ticket, Recovery.Kind kind, Instant now) {
        requireChanged(jdbc.update("""
                UPDATE ticket SET status='WAITING',presence='PRESENT',recovery_kind=?
                WHERE est_id=? AND id=? AND (status='SKIPPED' OR (status='WAITING' AND presence='ABSENT'))
                """, kind == null ? null : kind.name(), bytes(establishment), bytes(ticket)));
        startEpisode(establishment, ticket, now);
    }

    void absent(UUID establishment, UUID ticket, Instant now) {
        requireChanged(jdbc.update("UPDATE ticket SET presence='ABSENT' WHERE est_id=? AND id=? AND status='WAITING' AND presence='PRESENT'",
                bytes(establishment), bytes(ticket)));
        endEpisode(establishment, ticket, now);
    }

    EndedEpisode endedEpisode(UUID establishment, UUID ticket) {
        return jdbc.query("""
                SELECT id,started_at,episode_seq,ended_at,ordinary_tally,protected_at,ordinary_archived_at
                FROM eligibility_episode WHERE est_id=? AND ticket_id=? ORDER BY episode_seq DESC LIMIT 1
                """, (rs, row) -> new EndedEpisode(fromBytes(rs.getBytes(1)), instant(rs, 2), rs.getLong(3),
                nullableInstant(rs, 4), rs.getInt(5), nullableInstant(rs, 6), nullableInstant(rs, 7)),
                bytes(establishment), bytes(ticket)).stream().filter(episode -> episode.ended() != null)
                .findFirst().orElseThrow(() -> BusinessProblem.conflict("INVALID_STATE_TRANSITION",
                        "There is no verifiable ended eligibility episode."));
    }

    boolean recordedEpisodeEnd(UUID establishment, UUID target, String action, Instant ended) {
        return exists("""
                SELECT EXISTS(SELECT 1 FROM business_audit
                    WHERE est_id=? AND target_id=? AND action=? AND recorded_at=?)
                """, bytes(establishment), bytes(target), action, ts(ended));
    }

    void restoreEpisode(UUID establishment, UUID ticket, EndedEpisode episode) {
        requireChanged(jdbc.update("""
                UPDATE ticket SET presence='PRESENT',status='WAITING'
                WHERE est_id=? AND id=? AND (status='SKIPPED' OR (status='WAITING' AND presence='ABSENT'))
                """, bytes(establishment), bytes(ticket)));
        requireChanged(jdbc.update("UPDATE eligibility_episode SET ended_at=NULL WHERE est_id=? AND id=? AND ended_at=?",
                bytes(establishment), bytes(episode.id()), ts(episode.ended())));
    }

    boolean assignedBefore(UUID establishment, UUID ticket) {
        return exists("SELECT EXISTS(SELECT 1 FROM assignment WHERE est_id=? AND ticket_id=?)",
                bytes(establishment), bytes(ticket));
    }

    void correctWalkIn(UUID establishment, UUID ticket, Terms destination, Instant now) {
        requireChanged(jdbc.update("""
                UPDATE ticket SET session_service_id=?,preference_at=NULL,priority_at=NULL,priority_seq=NULL
                WHERE est_id=? AND id=? AND status='WAITING' AND recovery_kind IS NULL
                """, bytes(destination.sessionService()), bytes(establishment), bytes(ticket)));
        endEpisode(establishment, ticket, now);
        startEpisode(establishment, ticket, now);
    }

    Recovery.Kind releasedRecovery(UUID establishment, Assignment assignment) {
        return jdbc.query("""
                SELECT d.reason FROM assignment a JOIN dispatch_record d ON d.id=a.dispatch_id
                WHERE a.id=? AND a.est_id=? AND a.status='RELEASED' AND a.started_at IS NULL
                  AND d.reason IN ('MISSED_TURN_RECOVERY','LATE_ARRIVAL_RECOVERY')
                  AND NOT EXISTS(SELECT 1 FROM assignment newer WHERE newer.ticket_id=a.ticket_id
                      AND newer.id<>a.id AND newer.called_at>=a.called_at)
                  AND EXISTS(SELECT 1 FROM business_audit e WHERE e.est_id=a.est_id AND e.target_id=a.id
                      AND e.action='RELEASE' AND e.reason='ERRONEOUS_ASSIGNMENT')
                  AND NOT EXISTS(SELECT 1 FROM business_audit e WHERE e.est_id=a.est_id AND e.target_id=a.id
                      AND e.action='CORRECT' AND e.reason='RECOVERY_WRONGLY_CONSUMED')
                """, (rs, row) -> rs.getString(1).equals("MISSED_TURN_RECOVERY") ? Recovery.Kind.MISSED : Recovery.Kind.LATE,
                bytes(assignment.id()), bytes(establishment)).stream().findFirst().orElseThrow(() ->
                BusinessProblem.conflict("INVALID_STATE_TRANSITION", "The recorded release does not support restoration."));
    }

    void restoreRecovery(UUID establishment, UUID ticket, Recovery.Kind kind) {
        requireChanged(jdbc.update("""
                UPDATE ticket SET recovery_kind=?,missed_preference_used=IF(?='MISSED',FALSE,missed_preference_used)
                WHERE est_id=? AND id=? AND recovery_kind IS NULL
                  AND ((?='MISSED' AND missed_preference_used) OR (?='LATE' AND EXISTS(
                      SELECT 1 FROM missed_visit_recovery WHERE active_recovery_ticket_id=ticket.id)))
                """, kind.name(), kind.name(), bytes(establishment), bytes(ticket), kind.name(), kind.name()));
    }

    private static Recovery.Kind recoveryKind(String kind) {
        return kind == null ? null : Recovery.Kind.valueOf(kind);
    }

    RemedyTarget remedyTarget(UUID establishment, UUID reservation, UUID expectedTicket) {
        return jdbc.query("""
                SELECT ca.id,t.id,t.display_issue_id,d.number,
                       EXISTS(SELECT 1 FROM assignment a WHERE a.est_id=t.est_id AND a.ticket_id=t.id)
                FROM claim_attempt ca JOIN ticket t ON t.id=ca.live_ticket_id
                JOIN display_issue d ON d.id=t.display_issue_id AND d.est_id=t.est_id
                WHERE ca.live_reservation_id=? AND ca.attempt_kind='NORMAL' AND NOT ca.very_early
                  AND t.est_id=? AND t.id=? AND t.status='WAITING'
                """, (rs,row) -> new RemedyTarget(fromBytes(rs.getBytes(1)), fromBytes(rs.getBytes(2)),
                new DisplayIssues.Issue(fromBytes(rs.getBytes(3)), rs.getLong(4)), rs.getBoolean(5)),
                bytes(reservation), bytes(establishment), bytes(expectedTicket))
                .stream().findFirst().orElseThrow(() -> BusinessProblem.conflict(
                        "INVALID_STATE_TRANSITION", "The expected normal claim is no longer eligible for correction."));
    }

    Ticket remedy(UUID establishment, Reservation reservation, RemedyTarget target, Instant now) {
        requireChanged(jdbc.update("UPDATE claim_attempt SET invalidated_at=? WHERE est_id=? AND id=? AND invalidated_at IS NULL",
                ts(now), bytes(establishment), bytes(target.attempt())));
        requireChanged(jdbc.update("UPDATE ticket SET status='CANCELLED', terminal_at=?, claim_invalidated=TRUE WHERE est_id=? AND id=?",
                ts(now), bytes(establishment), bytes(target.ticket())));
        endEpisode(establishment, target.ticket(), now);
        return admit(establishment, reservation.terms(), reservation, target.display(), false, true, null, now);
    }

    void withdraw(UUID establishment, UUID ticket, Instant now) {
        withdraw(establishment, ticket, now, "CANCELLED");
    }

    void withdraw(UUID establishment, UUID ticket, Instant now, String outcome) {
        jdbc.update("""
                UPDATE reservation r JOIN claim_attempt ca ON ca.live_reservation_id=r.id
                SET r.status='WITHDRAWN',r.terminal_at=?
                WHERE r.est_id=? AND ca.live_ticket_id=? AND r.status='CLAIMED'
                """, ts(now), bytes(establishment), bytes(ticket));
        requireChanged(jdbc.update("""
                UPDATE ticket SET status=?,terminal_at=?,recovery_kind=NULL
                WHERE est_id=? AND id=? AND status IN ('WAITING','SKIPPED')
                """, outcome, ts(now), bytes(establishment), bytes(ticket)));
        jdbc.update("""
                UPDATE missed_visit_recovery SET active_recovery_ticket_id=NULL WHERE est_id=? AND active_recovery_ticket_id=?
                """, bytes(establishment), bytes(ticket));
        endEpisode(establishment, ticket, now);
    }

    Ticket ticket(UUID establishment, UUID ticket) {
        return jdbc.query("""
                SELECT COALESCE(ca.reservation_id,m.missed_reservation_id),d.number,t.status
                FROM ticket t JOIN display_issue d ON d.id=t.display_issue_id
                LEFT JOIN claim_attempt ca ON ca.live_ticket_id=t.id
                LEFT JOIN missed_visit_recovery m ON m.recovery_ticket_id=t.id
                WHERE t.est_id=? AND t.id=?
                """, (rs,row) -> new Ticket(ticket, nullableUuid(rs, 1), rs.getLong(2), rs.getString(3)),
                bytes(establishment), bytes(ticket)).stream().findFirst().orElseThrow(BusinessProblem::missing);
    }

    UUID claimedTicket(UUID establishment, UUID reservation) {
        return jdbc.query("""
                SELECT COALESCE(r.corrected_ticket_id,ca.live_ticket_id,m.recovery_ticket_id)
                FROM reservation r LEFT JOIN claim_attempt ca ON ca.live_reservation_id=r.id
                LEFT JOIN missed_visit_recovery m ON m.missed_reservation_id=r.id
                WHERE r.id=? AND r.est_id=?
                  AND COALESCE(r.corrected_ticket_id,ca.live_ticket_id,m.recovery_ticket_id) IS NOT NULL
                """, (rs,row) -> fromBytes(rs.getBytes(1)), bytes(reservation), bytes(establishment))
                .stream().findFirst().orElse(null);
    }

    void linkCorrection(UUID establishment, UUID reservation, UUID alternative) {
        requireChanged(jdbc.update("""
                UPDATE reservation SET corrected_ticket_id=? WHERE est_id=? AND id=?
                    AND status='WITHDRAWN' AND corrected_ticket_id IS NULL
                """, bytes(alternative), bytes(establishment), bytes(reservation)));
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
                       ca.claimed_at,t.preference_at,r.claim_deadline,e.ordinary_tally,e.ordinary_archived_at,
                       t.recovery_kind,ca.very_early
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
        var reservation = reservationForEpisode(rs, serviceSession.mode(), age, queueSequence);
        var fairness = new Fairness(rs.getInt(14), rs.getTimestamp(15) != null);
        return new Candidate(fromBytes(rs.getBytes(1)), serviceSession, queueSequence, age, age,
                true, true, true, true, false, fairness, priority, reservation, recoveryKind(rs.getString(16)));
    }

    private static io.queuenexus.policy.DispatchPolicy.Reservation reservationForEpisode(
            ResultSet rs, BookingMode mode, OrderKey age, long queueSequence) throws SQLException {
        long bookingSequence = rs.getLong(10);
        Timestamp claimedAt = rs.getTimestamp(11);
        Timestamp windowStart = rs.getTimestamp(12);
        if (claimedAt == null || (claimedAt.toInstant().isBefore(age.enteredAt()) && !rs.getBoolean(17))) {
            return null;
        }
        if (mode == BookingMode.SEQUENCE_BASED) {
            return new io.queuenexus.policy.DispatchPolicy.Reservation(bookingSequence, true,
                    new OrderKey(claimedAt.toInstant(), queueSequence));
        }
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
                        Mode mode, Reason reason, boolean preferentialRecovery, String explanation, Instant now) {
        UUID dispatch = UUID.randomUUID();
        jdbc.update("""
                INSERT INTO dispatch_record
                    (id,est_id,counter_id,ticket_id,operation_id,step_no,policy,reason,preferential_recovery,explanation,decided_at)
                VALUES (?,?,?,?,?,?,?,?,?,?,?)
                """, bytes(dispatch), bytes(establishment), bytes(counter), ticket == null ? null : bytes(ticket),
                bytes(operation), step, mode.name(), reason.name(), preferentialRecovery, explanation, ts(now));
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
                SELECT a.counter_id,a.ticket_id,ca.reservation_id,d.number,a.status,t.status,t.presence,
                       a.start_cutoff_at,a.started_at,a.called_at
                FROM assignment a JOIN ticket t ON t.id=a.ticket_id JOIN display_issue d ON d.id=t.display_issue_id
                LEFT JOIN claim_attempt ca ON ca.est_id=t.est_id AND ca.live_ticket_id=t.id WHERE a.est_id=? AND a.id=?
                """, (rs,row) -> new Assignment(establishment, id, fromBytes(rs.getBytes(1)), fromBytes(rs.getBytes(2)),
                nullableUuid(rs, 3), rs.getLong(4), rs.getString(5), rs.getString(6), rs.getString(7), instant(rs, 8),
                rs.getTimestamp(9) == null ? null : instant(rs, 9), instant(rs, 10)),
                bytes(establishment), bytes(id)).stream().findFirst().orElseThrow(BusinessProblem::missing);
    }

    Assignment activeAssignment(UUID establishment, UUID counter) {
        return jdbc.query("SELECT id FROM assignment WHERE est_id=? AND active_counter_id=?",
                (rs,row) -> fromBytes(rs.getBytes(1)), bytes(establishment), bytes(counter)).stream()
                .findFirst().map(id -> assignment(establishment, id)).orElse(null);
    }

    Assignment activeTicketAssignment(UUID establishment, UUID ticket) {
        return jdbc.query("SELECT id FROM assignment WHERE est_id=? AND active_ticket_id=?",
                (rs,row) -> fromBytes(rs.getBytes(1)), bytes(establishment), bytes(ticket)).stream()
                .findFirst().map(id -> assignment(establishment, id)).orElse(null);
    }

    Instant admittedAt(UUID establishment, UUID ticket) {
        return jdbc.queryForObject("SELECT admitted_at FROM ticket WHERE est_id=? AND id=?",
                Timestamp.class, bytes(establishment), bytes(ticket)).toInstant();
    }

    void offlineComplete(UUID establishment, Ticket ticket, Assignment assignment, Instant observed, Instant now) {
        if (assignment != null && assignment.started() != null) {
            if (observed.isBefore(assignment.started())) {
                throw BusinessProblem.conflict("INVALID_STATE_TRANSITION", "The observation precedes the recorded service start.");
            }
            finish(assignment, now, true, observed);
            return;
        }
        // Without a recorded live start, there is no completed digital attempt to reconstruct.
        jdbc.update("""
                UPDATE reservation r JOIN claim_attempt ca ON ca.live_reservation_id=r.id
                SET r.status='FULFILLED',r.terminal_at=?
                WHERE r.est_id=? AND ca.live_ticket_id=? AND r.status='CLAIMED'
                """, ts(now), bytes(establishment), bytes(ticket.id()));
        if (assignment != null) moveAssignment(assignment, "RELEASED", "WAITING", now);
        requireChanged(jdbc.update("""
                UPDATE ticket SET status='COMPLETED',terminal_at=?,recovery_kind=NULL
                WHERE est_id=? AND id=? AND status IN ('WAITING','SKIPPED')
                """, ts(now), bytes(establishment), bytes(ticket.id())));
        jdbc.update("""
                UPDATE missed_visit_recovery SET active_recovery_ticket_id=NULL,late_completed=TRUE
                WHERE est_id=? AND active_recovery_ticket_id=?
                """, bytes(establishment), bytes(ticket.id()));
        endEpisode(establishment, ticket.id(), now);
    }

    void counterState(UUID establishment, UUID counter, String state) {
        requireChanged(jdbc.update("UPDATE counter SET operational_state=? WHERE est_id=? AND id=?",
                state, bytes(establishment), bytes(counter)));
    }

    void moveAssignment(Assignment assignment, String assignmentState, String ticketState, Instant ended) {
        requireChanged(jdbc.update("UPDATE ticket SET status=? WHERE est_id=? AND id=?", ticketState, bytes(assignment.establishment()), bytes(assignment.ticket())));
        requireChanged(jdbc.update("UPDATE assignment SET status=?,ended_at=? WHERE est_id=? AND id=?",
                assignmentState, ended == null ? null : ts(ended), bytes(assignment.establishment()), bytes(assignment.id())));
    }

    void abort(Assignment assignment, Instant now) {
        if (assignment.reservation() != null) {
            requireChanged(jdbc.update("""
                    UPDATE reservation SET status='WITHDRAWN',terminal_at=? WHERE est_id=? AND id=? AND status='CLAIMED'
                    """, ts(now), bytes(assignment.establishment()), bytes(assignment.reservation())));
        }
        requireChanged(jdbc.update("""
                UPDATE ticket SET status='ABORTED',terminal_at=?,recovery_kind=NULL WHERE est_id=? AND id=?
                """, ts(now), bytes(assignment.establishment()), bytes(assignment.ticket())));
        requireChanged(jdbc.update("UPDATE assignment SET status='ABORTED',ended_at=? WHERE est_id=? AND id=?",
                ts(now), bytes(assignment.establishment()), bytes(assignment.id())));
        jdbc.update("UPDATE missed_visit_recovery SET active_recovery_ticket_id=NULL WHERE est_id=? AND active_recovery_ticket_id=?",
                bytes(assignment.establishment()), bytes(assignment.ticket()));
        endEpisode(assignment.establishment(), assignment.ticket(), now);
    }

    void start(Assignment assignment, Instant now) {
        jdbc.update("UPDATE ticket SET status='IN_SERVICE' WHERE est_id=? AND id=?", bytes(assignment.establishment()), bytes(assignment.ticket()));
        jdbc.update("UPDATE assignment SET status='IN_SERVICE',started_at=? WHERE est_id=? AND id=?", ts(now), bytes(assignment.establishment()), bytes(assignment.id()));
    }

    void finish(Assignment assignment, Instant now, boolean completed) {
        finish(assignment, now, completed, now);
    }

    void finish(Assignment assignment, Instant now, boolean completed, Instant ended) {
        if (completed && assignment.reservation() != null) {
            int changed = jdbc.update("UPDATE reservation SET status='FULFILLED',terminal_at=? WHERE est_id=? AND id=? AND status='CLAIMED'",
                    ts(now), bytes(assignment.establishment()), bytes(assignment.reservation()));
            if (changed != 1) {
                throw BusinessProblem.conflict("INVALID_STATE_TRANSITION", "The linked reservation is not claimed.");
            }
        }
        jdbc.update("UPDATE ticket SET status=?,terminal_at=? WHERE est_id=? AND id=?", completed ? "COMPLETED" : "SKIPPED",
                completed ? ts(now) : null, bytes(assignment.establishment()), bytes(assignment.ticket()));
        jdbc.update("UPDATE assignment SET status=?,ended_at=? WHERE est_id=? AND id=?", completed ? "COMPLETED" : "MISSED",
                ts(ended), bytes(assignment.establishment()), bytes(assignment.id()));
        endEpisode(assignment.establishment(), assignment.ticket(), now);
        if (completed) {
            jdbc.update("""
                    UPDATE missed_visit_recovery SET active_recovery_ticket_id=NULL,late_completed=TRUE
                    WHERE est_id=? AND active_recovery_ticket_id=?
                    """, bytes(assignment.establishment()), bytes(assignment.ticket()));
        }
    }

    private void endEpisode(UUID establishment, UUID ticket, Instant now) {
        jdbc.update("UPDATE eligibility_episode SET ended_at=? WHERE est_id=? AND active_ticket_id=?", ts(now), bytes(establishment), bytes(ticket));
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
                rs.getObject(4, LocalDate.class), instant(rs, 5), instant(rs, 6), BookingMode.valueOf(rs.getString(7)), ZoneId.of(rs.getString(8)),
                instant(rs, 9), instant(rs, 10), rs.getBoolean(11), rs.getBoolean(12));
    }

    private static UUID nullableUuid(ResultSet rs, int column) throws SQLException {
        byte[] value = rs.getBytes(column);
        return value == null ? null : fromBytes(value);
    }

    private static Instant instant(ResultSet rs, int column) throws SQLException {
        return rs.getTimestamp(column).toInstant();
    }

    private static Instant nullableInstant(ResultSet rs, int column) throws SQLException {
        Timestamp value = rs.getTimestamp(column);
        return value == null ? null : value.toInstant();
    }

    private static Timestamp ts(Instant time) { return Timestamp.from(time); }
}
