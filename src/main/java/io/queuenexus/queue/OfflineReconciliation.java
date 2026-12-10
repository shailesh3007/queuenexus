package io.queuenexus.queue;

import static io.queuenexus.shared.BinaryUuid.bytes;
import static io.queuenexus.shared.BinaryUuid.fromBytes;

import io.queuenexus.booking.VisitChains;
import io.queuenexus.identity.StaffPrincipal;
import io.queuenexus.reliability.CommandRecords;
import io.queuenexus.reliability.CommandRecords.Actor;
import io.queuenexus.reliability.CommandRecords.Outcome;
import io.queuenexus.reliability.CommandTransaction;
import io.queuenexus.reliability.ReconciliationGate;
import io.queuenexus.shared.BusinessProblem;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class OfflineReconciliation {
    public enum HoldReason { MANUAL_ACTIVITY_REPORTED, MANUAL_ACTIVITY_SUSPECTED }
    public enum EventOutcome {
        COMPLETED, WAITING, STARTED, INTERRUPTED, OFFLINE_COMPLETED, OFFLINE_NOT_COMPLETED, CONFLICT, CONFLICT_CLEARED, VERIFIED_IN_SERVICE, VERIFIED_INTERRUPTION
    }
    public enum EventReason { OFFLINE_FACT_VERIFIED, CONFLICT_REQUIRES_REVIEW }
    public record Event(String reference, UUID ticketId, UUID counterId, Instant observedAt, EventOutcome outcome,
                        EventReason reason, String resolvesReference) { }
    public record Recorded(UUID observationId, EventOutcome outcome, Instant observedAt, Instant recordedAt) { }
    public record Hold(UUID incidentId, HoldReason reason, Instant openedAt, boolean awaitingDeclaration,
                       int activeAssignments, int unverifiedAssignments, List<String> unresolvedReferences) { }
    public record Released(UUID incidentId, Instant resolvedAt) { }
    private record Incident(UUID id, HoldReason reason, Instant opened) { }
    private record Prior(UUID id, UUID ticket, UUID counter, Instant observed, EventOutcome outcome) { }

    private final JdbcTemplate jdbc;
    private final QueueStore store;
    private final QueueAuthority staff;
    private final CommandTransaction commands;
    private final CommandRecords records;
    private final ReconciliationGate gate;
    private final RecoveryStore recovery;
    private final VisitChains chains;

    OfflineReconciliation(JdbcTemplate jdbc, QueueStore store, QueueAuthority staff, CommandTransaction commands,
                          CommandRecords records, ReconciliationGate gate, RecoveryStore recovery, VisitChains chains) {
        this.jdbc = jdbc;
        this.store = store;
        this.staff = staff;
        this.commands = commands;
        this.records = records;
        this.gate = gate;
        this.recovery = recovery;
        this.chains = chains;
    }

    public Hold status(UUID establishment, StaffPrincipal principal) {
        staff.supervisor(establishment, principal);
        return status(establishment);
    }

    public Hold declare(UUID establishment, StaffPrincipal principal, HoldReason reason, UUID key) {
        return commands.execute(establishment, now -> {
            var actor = staff.supervisor(establishment, principal);
            byte[] fingerprint = records.fingerprint(reason);
            var replay = records.find(actor, "HOLD", key);
            if (replay.isPresent()) return replay(replay.get(), fingerprint, Hold.class);
            if (active(establishment) != null) throw invalid("A reconciliation hold is already active.");
            UUID id = UUID.randomUUID();
            jdbc.update("""
                    INSERT INTO reconciliation_incident (id,est_id,reason,opened_at,opened_by) VALUES (?,?,?,?,?)
                    """, bytes(id), bytes(establishment), reason.name(), Timestamp.from(now), bytes(actor.id()));
            recovery.project(establishment, now);
            var result = status(establishment);
            save(actor, "HOLD", key, id, reason.name(), fingerprint, result, Map.of("state", "HOLD"), now, null);
            return result;
        });
    }

    public Recorded observe(UUID establishment, StaffPrincipal principal, UUID incidentId, Event event, UUID key) {
        return commands.execute(establishment, now -> {
            var actor = staff.supervisor(establishment, principal);
            byte[] fingerprint = records.fingerprint(List.of(incidentId, event));
            var replay = records.find(actor, "OFFLINE_FACT", key);
            if (replay.isPresent()) return replay(replay.get(), fingerprint, Recorded.class);
            requireActive(establishment, incidentId);
            var observed = event.observedAt().truncatedTo(ChronoUnit.MICROS);
            if (observed.isAfter(now) || !reference(event.reference())
                    || (event.resolvesReference() != null && !reference(event.resolvesReference()))
                    || ((event.outcome() == EventOutcome.CONFLICT) != (event.reason() == EventReason.CONFLICT_REQUIRES_REVIEW))) {
                throw invalid("Supply a valid offline reference, observation time and reason.");
            }
            boolean unresolved = unresolved(event.outcome());
            if (event.ticketId() == null && (event.outcome() == EventOutcome.COMPLETED || event.outcome() == EventOutcome.WAITING
                    || ((event.outcome() == EventOutcome.STARTED || event.outcome() == EventOutcome.INTERRUPTED)
                        && event.counterId() == null))) throw invalid("Supply the ticket or applicable offline counter.");
            if (event.ticketId() != null && (event.outcome() == EventOutcome.OFFLINE_COMPLETED
                    || event.outcome() == EventOutcome.OFFLINE_NOT_COMPLETED)) {
                throw invalid("Offline-only service has a separate reference and no digital ticket.");
            }
            if (Boolean.TRUE.equals(jdbc.queryForObject("""
                    SELECT EXISTS(SELECT 1 FROM offline_observation WHERE est_id=? AND offline_reference=?)
                    """, Boolean.class, bytes(establishment), event.reference()))) {
                throw invalid("That offline reference was already recorded.");
            }
            Prior prior = event.resolvesReference() == null ? null : pending(establishment, incidentId, event.resolvesReference());
            boolean continuation = prior != null && prior.outcome() == EventOutcome.STARTED && event.outcome() == EventOutcome.INTERRUPTED;
            if (prior != null && ((unresolved && !continuation) || observed.isBefore(prior.observed())
                    || !Objects.equals(event.ticketId(), prior.ticket()) || !Objects.equals(event.counterId(), prior.counter()))) {
                throw invalid("Resolve the earlier observation with verified facts for the same visit and counter.");
            }
            boolean conflictReport = event.outcome() == EventOutcome.CONFLICT || event.outcome() == EventOutcome.CONFLICT_CLEARED;
            if (!conflictReport && pendingService(incidentId, event, prior)) {
                throw invalid("Link the unresolved service observation before recording another fact for the visit or counter.");
            }
            if (event.outcome() == EventOutcome.CONFLICT_CLEARED && (prior == null || prior.outcome() != EventOutcome.CONFLICT)) {
                throw invalid("Select the unresolved reference whose facts were verified.");
            }
            if (event.outcome() == EventOutcome.OFFLINE_NOT_COMPLETED && prior == null) {
                throw invalid("Select the earlier unresolved offline service reference.");
            }
            if (event.counterId() != null) store.counter(establishment, event.counterId());

            var assignment = event.ticketId() == null ? null : store.activeTicketAssignment(establishment, event.ticketId());
            String verifiedState = switch (event.outcome()) {
                case VERIFIED_IN_SERVICE -> "IN_SERVICE";
                case VERIFIED_INTERRUPTION -> "INTERRUPTED";
                default -> null;
            };
            if (verifiedState != null && (assignment == null || !verifiedState.equals(assignment.state())
                    || !assignment.counter().equals(event.counterId()) || observed.isBefore(active(establishment).opened()))) {
                throw invalid("Verify the current physical occupancy of an existing assignment and its counter.");
            }
            if (event.ticketId() != null) {
                var ticket = store.presenceTarget(establishment, event.ticketId());
                if (observed.isBefore(store.admittedAt(establishment, event.ticketId()))) {
                    throw invalid("The observation precedes the digital admission.");
                }
                if (!conflictReport && !List.of("WAITING", "SKIPPED", "CALLED", "IN_SERVICE", "INTERRUPTED")
                        .contains(ticket.ticket().status())) throw invalid("A terminal visit cannot be changed.");
                if (assignment != null && !conflictReport) {
                    if (event.counterId() != null && !event.counterId().equals(assignment.counter())) {
                        throw invalid("Resolve the different counter as a conflict first.");
                    }
                    Instant recordedStart = assignment.started() == null ? assignment.called() : assignment.started();
                    if (observed.isBefore(recordedStart)) throw invalid("The observation predates the relevant assignment.");
                }
                switch (event.outcome()) {
                    case COMPLETED -> {
                        store.offlineComplete(establishment, ticket.ticket(), assignment, observed, now);
                        if (ticket.ticket().reservation() != null) chains.releaseReplacement(establishment, ticket.ticket().reservation());
                    }
                    case WAITING -> {
                        if (!ticket.presence().equals("PRESENT") || ticket.ticket().status().equals("SKIPPED")) {
                            throw invalid("Use the approved verified return or presence correction first.");
                        }
                        if (assignment != null) {
                            if (!assignment.state().equals("CALLED") && (prior == null || observed.isBefore(assignment.started()))) {
                                throw invalid("Resolve the started service before requeueing.");
                            }
                            store.moveAssignment(assignment, "RELEASED", "WAITING", now);
                        }
                    }
                    case INTERRUPTED -> {
                        if (assignment != null && assignment.state().equals("IN_SERVICE")) {
                            store.moveAssignment(assignment, "INTERRUPTED", "INTERRUPTED", null);
                        }
                    }
                    case STARTED, CONFLICT, CONFLICT_CLEARED, VERIFIED_IN_SERVICE, VERIFIED_INTERRUPTION -> { /* The hold and observation preserve uncertainty and occupancy. */ }
                    default -> throw new IllegalStateException("Unexpected digital ticket outcome.");
                }
            }
            UUID id = UUID.randomUUID();
            jdbc.update("""
                    INSERT INTO offline_observation (id,est_id,incident_id,offline_reference,ticket_id,counter_id,
                        assignment_id,observed_at,recorded_at,actor_id,outcome,reason,resolves_id)
                    VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)
                    """, bytes(id), bytes(establishment), bytes(incidentId), event.reference(), nullableBytes(event.ticketId()),
                    nullableBytes(event.counterId()), assignment == null ? null : bytes(assignment.id()),
                    Timestamp.from(observed), Timestamp.from(now), bytes(actor.id()), event.outcome().name(),
                    event.reason().name(), prior == null ? null : bytes(prior.id()));
            recovery.project(establishment, now);
            var facts = new HashMap<String, Object>(Map.of("incidentId", incidentId, "outcome", event.outcome()));
            if (event.ticketId() != null) facts.put("ticketId", event.ticketId());
            if (event.counterId() != null) facts.put("counterId", event.counterId());
            if (assignment != null) facts.put("assignmentId", assignment.id());
            if (prior != null) facts.put("resolvesObservationId", prior.id());
            var result = new Recorded(id, event.outcome(), observed, now);
            save(actor, "OFFLINE_FACT", key, id, event.reason().name(), fingerprint, result, facts, now, observed);
            return result;
        });
    }

    public Released release(UUID establishment, StaffPrincipal principal, UUID incidentId, boolean verified, UUID key) {
        return commands.execute(establishment, now -> {
            var actor = staff.supervisor(establishment, principal);
            byte[] fingerprint = records.fingerprint(List.of(incidentId, verified));
            var replay = records.find(actor, "CLEAR_HOLD", key);
            if (replay.isPresent()) return replay(replay.get(), fingerprint, Released.class);
            requireActive(establishment, incidentId);
            var status = status(establishment);
            if (!verified || status.unverifiedAssignments() > 0 || !status.unresolvedReferences().isEmpty()) {
                throw invalid("Verify the offline records and verify or resolve active assignments and resolve conflicts before lifting the hold.");
            }
            jdbc.update("""
                    UPDATE reconciliation_incident SET resolved_at=?,resolved_by=?
                    WHERE est_id=? AND id=? AND resolved_at IS NULL
                    """, Timestamp.from(now), bytes(actor.id()), bytes(establishment), bytes(incidentId));
            recovery.project(establishment, now);
            var result = new Released(incidentId, now);
            save(actor, "CLEAR_HOLD", key, incidentId, "RECONCILIATION_VERIFIED", fingerprint, result,
                    Map.of("state", "RESOLVED"), now, null);
            return result;
        });
    }

    private Hold status(UUID establishment) {
        var incident = active(establishment);
        if (incident == null) return new Hold(null, null, null, gate.awaitingDeclaration(establishment), 0, 0, List.of());
        int active = jdbc.queryForObject("SELECT COUNT(*) FROM assignment WHERE est_id=? AND active_ticket_id IS NOT NULL",
                Integer.class, bytes(establishment));
        int unverified = jdbc.queryForObject("""
                SELECT COUNT(*) FROM assignment a WHERE a.est_id=? AND a.active_ticket_id IS NOT NULL
                    AND NOT EXISTS(SELECT 1 FROM offline_observation o
                        WHERE o.incident_id=? AND o.assignment_id=a.id
                          AND ((a.status='IN_SERVICE' AND o.outcome='VERIFIED_IN_SERVICE')
                            OR (a.status='INTERRUPTED' AND o.outcome='VERIFIED_INTERRUPTION')))
                """, Integer.class, bytes(establishment), bytes(incident.id()));
        var references = jdbc.query("""
                SELECT o.offline_reference FROM offline_observation o
                WHERE o.incident_id=? AND o.outcome IN ('STARTED','INTERRUPTED','CONFLICT')
                    AND NOT EXISTS(SELECT 1 FROM offline_observation r WHERE r.resolves_id=o.id)
                ORDER BY o.recorded_at,o.id
                """, (rs, row) -> rs.getString(1), bytes(incident.id()));
        return new Hold(incident.id(), incident.reason(), incident.opened(), false, active, unverified, references);
    }

    private Incident active(UUID establishment) {
        return jdbc.query("SELECT id,reason,opened_at FROM reconciliation_incident WHERE active_est_id=?",
                (rs, i) -> new Incident(fromBytes(rs.getBytes(1)), HoldReason.valueOf(rs.getString(2)),
                        rs.getTimestamp(3).toInstant()), bytes(establishment)).stream().findFirst().orElse(null);
    }

    private void requireActive(UUID establishment, UUID incidentId) {
        var incident = active(establishment);
        if (incident == null || !incident.id().equals(incidentId)) throw invalid("Select the current reconciliation hold.");
    }

    private Prior pending(UUID establishment, UUID incidentId, String ref) {
        return jdbc.query("""
                SELECT o.id,o.ticket_id,o.counter_id,o.observed_at,o.outcome FROM offline_observation o
                WHERE o.est_id=? AND o.incident_id=? AND o.offline_reference=?
                    AND o.outcome IN ('STARTED','INTERRUPTED','CONFLICT')
                    AND NOT EXISTS(SELECT 1 FROM offline_observation r WHERE r.resolves_id=o.id)
                """, (rs,i) -> new Prior(fromBytes(rs.getBytes(1)), nullableUuid(rs, 2), nullableUuid(rs, 3),
                rs.getTimestamp(4).toInstant(), EventOutcome.valueOf(rs.getString(5))), bytes(establishment), bytes(incidentId), ref)
                .stream().findFirst().orElseThrow(() -> invalid("The referenced observation is no longer open."));
    }

    private boolean pendingService(UUID incident, Event event, Prior prior) {
        byte[] ticket = nullableBytes(event.ticketId());
        byte[] counter = nullableBytes(event.counterId());
        byte[] resolution = prior == null ? null : bytes(prior.id());
        return Boolean.TRUE.equals(jdbc.queryForObject("""
                SELECT EXISTS(SELECT 1 FROM offline_observation o
                    WHERE o.incident_id=? AND o.outcome IN ('STARTED','INTERRUPTED')
                      AND (o.ticket_id=? OR (? IS NULL AND o.ticket_id IS NULL AND o.counter_id=?))
                      AND (? IS NULL OR o.id<>?)
                      AND NOT EXISTS(SELECT 1 FROM offline_observation r WHERE r.resolves_id=o.id))
                """, Boolean.class, bytes(incident), ticket, ticket, counter, resolution, resolution));
    }

    private <T> T replay(Outcome outcome, byte[] fingerprint, Class<T> type) {
        CommandRecords.requireSame(outcome, fingerprint);
        return records.deserialize(outcome.safeResult(), type);
    }

    private void save(Actor actor, String action, UUID key, UUID target, String reason, byte[] fingerprint,
                      Object result, Map<String, ?> facts, Instant now, Instant observed) {
        UUID operation = UUID.randomUUID();
        records.audit(actor, action, operation, action.equals("OFFLINE_FACT") ? "OFFLINE_OBSERVATION" : "INCIDENT",
                target, reason, facts, now, observed);
        int status = action.equals("HOLD") ? 201 : 200;
        records.write(actor, action, key, new Outcome(operation, target, fingerprint, records.serialize(result), status), now);
    }

    private static boolean reference(String value) {
        return value != null && value.matches("OFF-[A-Z0-9][A-Z0-9-]{2,35}");
    }

    private static boolean unresolved(EventOutcome outcome) {
        return outcome == EventOutcome.STARTED || outcome == EventOutcome.INTERRUPTED || outcome == EventOutcome.CONFLICT;
    }

    private static UUID nullableUuid(ResultSet rs, int column) throws SQLException {
        byte[] value = rs.getBytes(column);
        return value == null ? null : fromBytes(value);
    }

    private static byte[] nullableBytes(UUID id) {
        return id == null ? null : bytes(id);
    }

    private static BusinessProblem invalid(String detail) {
        return BusinessProblem.conflict("INVALID_STATE_TRANSITION", detail);
    }
}
