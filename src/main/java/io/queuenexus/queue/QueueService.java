package io.queuenexus.queue;

import io.queuenexus.booking.BookingService;
import io.queuenexus.booking.QuotaLedger;
import io.queuenexus.booking.SessionPhase;
import io.queuenexus.booking.VisitChains;
import io.queuenexus.identity.StaffPrincipal;
import io.queuenexus.identity.customer.CredentialDelivery;
import io.queuenexus.identity.customer.CredentialDelivery.Credentials;
import io.queuenexus.identity.customer.CustomerAuthority;
import io.queuenexus.identity.customer.CustomerCapturePolicy;
import io.queuenexus.platform.PlatformFingerprints;
import io.queuenexus.policy.DispatchPolicy;
import io.queuenexus.policy.DispatchPolicy.Bypass;
import io.queuenexus.policy.DispatchPolicy.Decision;
import io.queuenexus.policy.DispatchPolicy.EarlyOpportunity;
import io.queuenexus.policy.DispatchPolicy.Reason;
import io.queuenexus.policy.DispatchPolicy.Mode;
import io.queuenexus.policy.Recovery;
import io.queuenexus.reliability.CommandRecords;
import io.queuenexus.reliability.ReconciliationGate;
import io.queuenexus.reliability.CommandRecords.Actor;
import io.queuenexus.reliability.CommandRecords.Outcome;
import io.queuenexus.reliability.CommandTransaction;
import io.queuenexus.shared.BusinessProblem;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class QueueService {
    private record WalkSafe(TicketStatus ticket,String fingerprintKeyId) { }
    public record Admission(UUID sessionId, String serviceCode, LocalDate businessDate, boolean verifiedPresent) { }
    public record EarlyVerification(UUID reservationId, Instant verifiedAt) { }
    public record TicketStatus(UUID ticketId, long displayNumber, String status) { }
    public record TicketReceipt(TicketStatus ticket, Credentials delivery) { }
    public record AssignmentStatus(UUID assignmentId, UUID counterId, UUID ticketId, long displayNumber,
                                   String status, Instant startBefore) { }
    public record CallResult(String outcome, AssignmentStatus assignment) { }
    public record CoordinatedCall(UUID counterId, String outcome, AssignmentStatus assignment) { }
    private record CoordinatedOutcome(List<CoordinatedCall> calls) { }
    public enum PriorityAction { GRANT, REVOKE }
    public enum PriorityReason { VERIFIED_ADMINISTRATIVE_PRIORITY, PRIORITY_NO_LONGER_APPLIES, ERRONEOUS_PRIORITY }
    public enum RemedyReason { ERRONEOUS_CHECK_IN }
    public enum ExpectedState { CALLED, IN_SERVICE }
    public enum CounterMode { OPEN, PAUSED, CLOSED }
    public enum DisruptionReason {
        PLANNED_PAUSE, OPERATION_RESTORED, OPERATIONAL_DISRUPTION, ERRONEOUS_ASSIGNMENT,
        SAME_ATTEMPT_SAFE, ACTUAL_COMPLETION_VERIFIED, NEW_ATTEMPT_SAFE, SERVICE_ABORTED
    }
    public enum Resolution { RESUME, COMPLETE, REQUEUE, ABORT }
    public record CounterStatus(UUID counterId, CounterMode operational, String occupancy) { }
    public enum SessionReason { SESSION_WORK_RESOLVED, LEFT_BEFORE_SERVICE, SERVICE_UNAVAILABLE }
    public enum CorrectionKind {
        ABSENCE_RECORDED_IN_ERROR, MISSED_TURN_RECORDED_IN_ERROR, WRONG_SERVICE,
        START_RECORDED_IN_ERROR, RECOVERY_WRONGLY_CONSUMED
    }
    public record Correction(CorrectionKind reason, boolean verified, UUID assignmentId, UUID destinationSessionId,
                             String destinationService) { }
    public record SessionStatus(UUID sessionId, LocalDate businessDate, Instant opensAt, Instant scheduledEndAt,
                                SessionPhase phase, Instant finalizedAt, int entitlements, int unresolvedTickets,
                                int activeAssignments, int activeAlternatives, boolean reconciliationHold) { }

    private final io.queuenexus.tenant.Tenants tenants;
    private final QueueStore store;
    private final QueueAuthority staff;
    private final CustomerAuthority customer;
    private final CredentialDelivery delivery;
    private final CommandTransaction commands;
    private final ReconciliationGate gate;
    private final CommandRecords records;
    private final Clock clock;
    private final QuotaLedger quota;
    private final BookingService bookings;
    private final RecoveryStore recoveries;
    private final VisitChains chains;
    private final SessionStore sessions;
    private final CustomerCapturePolicy capture;
    private final PlatformFingerprints protectedFingerprints;
    private final DispatchPolicy policy = new DispatchPolicy();

    QueueService(io.queuenexus.tenant.Tenants tenants, QueueStore store, QueueAuthority staff, CustomerAuthority customer, CredentialDelivery delivery,
                 CommandTransaction commands, CommandRecords records, Clock clock, QuotaLedger quota,
                 BookingService bookings, RecoveryStore recoveries, VisitChains chains, SessionStore sessions, ReconciliationGate gate,
                 CustomerCapturePolicy capture,PlatformFingerprints protectedFingerprints) {
        this.tenants = tenants;
        this.store = store;
        this.staff = staff;
        this.customer = customer;
        this.delivery = delivery;
        this.commands = commands;
        this.gate = gate;
        this.records = records;
        this.clock = clock;
        this.quota = quota;
        this.bookings = bookings;
        this.recoveries = recoveries;
        this.chains = chains;
        this.sessions = sessions;
        this.capture=capture;
        this.protectedFingerprints=protectedFingerprints;
    }

    public List<SessionStatus> sessions(UUID establishment, StaffPrincipal principal, LocalDate date) {
        staff.supervisor(establishment, principal);
        Instant now = clock.instant();
        return sessions.sessions(establishment, date).stream().map(session -> sessionStatus(establishment, session, now)).toList();
    }

    public List<TicketStatus> unservedCandidates(UUID establishment, StaffPrincipal principal, UUID id) {
        staff.supervisor(establishment, principal);
        if (sessions.session(establishment, id).effective(clock.instant()) != SessionPhase.CLOSING) {
            throw invalidState("Only a closing session can resolve unserved tickets.");
        }
        return sessions.unservedCandidates(establishment, id);
    }

    public void reconcileSessions(UUID establishment) {
        commands.execute(establishment, now -> {
            for (var session : sessions.transitions(establishment, now)) {
                advanceSession(establishment, session, now);
            }
            return null;
        });
    }

    private void advanceSession(UUID establishment, SessionStore.Session session, Instant now) {
        var phase = session.effective(now);
        if (phase.ordinal() > session.recorded().ordinal()) {
            sessions.changePhase(establishment, session.id(), phase, now);
            auditSessionClock(establishment, session, phase, now);
        }
    }

    private void auditSessionClock(UUID establishment, SessionStore.Session session, SessionPhase phase, Instant now) {
        var actor = new Actor(establishment, establishment, "SYSTEM", "SYSTEM");
        var operation = UUID.nameUUIDFromBytes((session.id() + "/" + phase).getBytes(StandardCharsets.UTF_8));
        records.audit(actor, "SESSION_CLOCK", operation, "SESSION", session.id(), "SCHEDULE_BOUNDARY",
                Map.of("before", session.recorded(), "after", phase), now);
    }

    public SessionStatus finalizeSession(UUID establishment, StaffPrincipal principal, UUID id, SessionReason reason, UUID key) {
        return commands.execute(establishment, now -> {
            Actor actor = staff.supervisor(establishment, principal);
            byte[] fingerprint = records.fingerprint(List.of(id, reason));
            var replay = records.find(actor, "FINALIZE", key);
            if (replay.isPresent()) return read(replay.get(), fingerprint, SessionStatus.class);
            gate.requireAvailable(establishment);
            var session = sessions.session(establishment, id);
            if (session.effective(now) != SessionPhase.CLOSING || now.isBefore(session.ends())) {
                throw invalidState("Only a closing session can be finalized.");
            }
            if (sessions.guards(establishment, session, now).blocked()) {
                throw invalidState("Resolve outstanding admission, visits, assignments and holds before finalizing.");
            }
            if (reason != SessionReason.SESSION_WORK_RESOLVED) {
                throw invalidState("Confirm that session work is resolved.");
            }
            for (UUID expired : sessions.due(establishment, id, now)) {
                bookings.expireDue(establishment, expired, now);
            }
            sessions.changePhase(establishment, id, SessionPhase.FINALIZED, now);
            if (session.recorded() != SessionPhase.CLOSING) {
                auditSessionClock(establishment, session, SessionPhase.CLOSING, now);
            }
            var result = sessionStatus(establishment, sessions.session(establishment, id), now);
            save(actor, "FINALIZE", key, UUID.randomUUID(), "SESSION", id, fingerprint, result, 200, reason.name(),
                    Map.of("before", SessionPhase.CLOSING, "after", SessionPhase.FINALIZED), now);
            return result;
        });
    }

    public SessionStatus resolveUnserved(UUID establishment, StaffPrincipal principal, UUID id, UUID ticket,
                                         SessionReason reason, UUID key) {
        return commands.execute(establishment, now -> {
            Actor actor = staff.supervisor(establishment, principal);
            byte[] fingerprint = records.fingerprint(List.of(id, ticket, reason));
            var replay = records.find(actor, "UNSERVED", key);
            if (replay.isPresent()) return read(replay.get(), fingerprint, SessionStatus.class);
            var session = sessions.session(establishment, id);
            if (session.effective(now) != SessionPhase.CLOSING || reason == SessionReason.SESSION_WORK_RESOLVED) {
                throw invalidState("Record why a visit in this closing session could not be served.");
            }
            var target = store.presenceTarget(establishment, ticket);
            if (!store.ticketTerms(establishment, ticket).session().equals(id)) throw BusinessProblem.missing();
            if (target.occupied() || !List.of("WAITING", "SKIPPED").contains(target.ticket().status())) {
                throw invalidState("Resolve any active assignment before recording an unserved visit.");
            }
            store.withdraw(establishment, ticket, now, "EXPIRED");
            if (target.ticket().reservation() != null) chains.releaseReplacement(establishment, target.ticket().reservation());
            recoveries.project(establishment, now);
            advanceSession(establishment, session, now);
            var result = sessionStatus(establishment, session, now);
            save(actor, "UNSERVED", key, UUID.randomUUID(), "TICKET", ticket, fingerprint, result, 200, reason.name(),
                    Map.of("sessionId", id, "before", target.ticket().status(), "after", "EXPIRED"), now);
            return result;
        });
    }

    private SessionStatus sessionStatus(UUID establishment, SessionStore.Session session, Instant now) {
        var guards = sessions.guards(establishment, session, now);
        return new SessionStatus(session.id(), session.date(), session.opens(), session.ends(), session.effective(now),
                session.finalized(), guards.confirmed(), guards.unresolvedTickets(), guards.activeAssignments(),
                guards.activeAlternatives(), guards.hold() || gate.blocked(establishment));
    }

    public TicketStatus correct(UUID establishment, StaffPrincipal principal, UUID id, Correction correction, UUID key) {
        return commands.execute(establishment, now -> {
            Actor actor = staff.supervisor(establishment, principal);
            byte[] fingerprint = records.fingerprint(List.of(id, correction));
            var replay = records.find(actor, "CORRECT", key);
            if (replay.isPresent()) return read(replay.get(), fingerprint, TicketStatus.class);
            if (!correction.verified() || correction.reason() == null) {
                throw invalidState("Verify the physical facts and choose the correction reason.");
            }
            boolean serviceChange = correction.reason() == CorrectionKind.WRONG_SERVICE;
            boolean assignmentProof = switch (correction.reason()) {
                case MISSED_TURN_RECORDED_IN_ERROR, START_RECORDED_IN_ERROR, RECOVERY_WRONGLY_CONSUMED -> true;
                default -> false;
            };
            if (assignmentProof != (correction.assignmentId() != null)
                    || serviceChange != (correction.destinationSessionId() != null)
                    || serviceChange != (correction.destinationService() != null)) {
                throw invalidState("Supply only the references required for this correction.");
            }
            var target = store.presenceTarget(establishment, id);
            var terms = store.ticketTerms(establishment, id);
            if (terms.finalized()) throw invalidState("This visit belongs to a finalized session.");
            var assignment = assignmentProof ? store.assignment(establishment, correction.assignmentId()) : null;
            if (assignment != null && !id.equals(assignment.ticket())) throw BusinessProblem.missing();
            var facts = new java.util.HashMap<String, Object>();
            facts.put("ticketId", id);
            facts.put("before", target.ticket().status());
            facts.put("presenceBefore", target.presence());
            if (assignment != null) facts.put("assignmentId", assignment.id());
            QueueStore.Ticket result;
            switch (correction.reason()) {
                case ABSENCE_RECORDED_IN_ERROR, MISSED_TURN_RECORDED_IN_ERROR -> {
                    boolean missed = assignment != null;
                    boolean eligible = missed ? assignment.state().equals("MISSED") && target.ticket().status().equals("SKIPPED")
                            : target.ticket().status().equals("WAITING") && target.presence().equals("ABSENT");
                    if (target.occupied() || !eligible) throw invalidState("This presence or missed-turn error is no longer correctable.");
                    var episode = store.endedEpisode(establishment, id);
                    if (!store.recordedEpisodeEnd(establishment, missed ? assignment.id() : id,
                            missed ? "MISS" : "ABSENCE", episode.ended())) {
                        throw invalidState("The recorded event does not match the ended episode.");
                    }
                    facts.put("priorEpisode", episode);
                    store.restoreEpisode(establishment, id, episode);
                    result = store.ticket(establishment, id);
                }
                case WRONG_SERVICE -> {
                    gate.requireAvailable(establishment);
                    requireCorrectableWaiting(target);
                    if (store.assignedBefore(establishment, id) || target.recovery() != null) {
                        throw invalidState("A service change here requires a never-assigned visit without active recovery preference.");
                    }
                    var destination = store.session(establishment, correction.destinationSessionId(), correction.destinationService());
                    if (!terms.date().equals(destination.date()) || terms.serviceCode().equals(destination.serviceCode())) {
                        throw invalidState("Choose another service on the same business date.");
                    }
                    requireWalkAdmission(destination, now);
                    facts.put("previousSessionId", terms.session());
                    facts.put("previousService", terms.serviceCode());
                    facts.put("destinationSessionId", destination.session());
                    facts.put("destinationService", destination.serviceCode());
                    if (target.ticket().reservation() == null) {
                        store.correctWalkIn(establishment, id, destination, now);
                        result = store.ticket(establishment, id);
                    } else {
                        var reservation = store.reservation(establishment, target.ticket().reservation());
                        if (!reservation.status().equals("CLAIMED")) throw invalidState("Resolve the claimed visit first.");
                        store.lockReservation(establishment, reservation.id());
                        store.withdraw(establishment, id, now);
                        chains.releaseReplacement(establishment, reservation.id());
                        result = store.admit(establishment, destination, now);
                        store.linkCorrection(establishment, reservation.id(), result.id());
                        facts.put("withdrawnReservationId", reservation.id());
                        facts.put("alternativeTicketId", result.id());
                    }
                }
                case START_RECORDED_IN_ERROR -> {
                    requireAssignmentState(assignment, "INTERRUPTED");
                    if (!target.occupied() || !target.presence().equals("PRESENT")) {
                        throw invalidState("The held visit must be present and available to requeue.");
                    }
                    facts.put("invalidRecordedStart", assignment.started());
                    store.moveAssignment(assignment, "RELEASED", "WAITING", now);
                    result = store.ticket(establishment, id);
                }
                case RECOVERY_WRONGLY_CONSUMED -> {
                    requireCorrectableWaiting(target);
                    var kind = store.releasedRecovery(establishment, assignment);
                    store.restoreRecovery(establishment, id, kind);
                    facts.put("restoredRecovery", kind);
                    result = store.ticket(establishment, id);
                }
                default -> throw new IllegalStateException("Unsupported correction.");
            }
            recoveries.project(establishment, now);
            facts.put("after", result.status());
            var receipt = status(result);
            save(actor, "CORRECT", key, UUID.randomUUID(), assignment == null ? "TICKET" : "ASSIGNMENT",
                    assignment == null ? id : assignment.id(), fingerprint, receipt, 200, correction.reason().name(), facts, now);
            return receipt;
        });
    }

    private static void requireCorrectableWaiting(QueueStore.PresenceTarget target) {
        if (target.occupied() || !target.ticket().status().equals("WAITING") || !target.presence().equals("PRESENT")) {
            throw invalidState("The ticket must be present, waiting and unassigned.");
        }
    }

    public TicketReceipt claim(UUID establishment, StaffPrincipal principal, UUID reservationId, Admission input, UUID key) {
        return commands.execute(establishment, now -> {
            Actor actor = staff.reception(establishment, principal);
            requirePresence(input);
            byte[] fingerprint = records.fingerprint(List.of(reservationId, input));
            var replay = records.find(actor, "CLAIM", key);
            if (replay.isPresent()) {
                return new TicketReceipt(read(replay.get(), fingerprint, TicketStatus.class), null);
            }
            gate.requireAvailable(establishment);
            var reservation = store.reservation(establishment, reservationId);
            requireMatch(reservation.terms(), input);
            if (reservation.status().equals("CLAIMED") || reservation.status().equals("FULFILLED")) {
                throw BusinessProblem.conflict("RESERVATION_ALREADY_CLAIMED", "This booking was already claimed.");
            }
            if (reservation.status().equals("EXPIRED") || (reservation.status().equals("CONFIRMED")
                    && !now.isBefore(reservation.deadline()))) {
                throw BusinessProblem.conflict("RESERVATION_EXPIRED", "The reservation admission window has ended.");
            }
            if (reservation.terms().finalized() || !reservation.status().equals("CONFIRMED") || now.isBefore(reservation.early())) {
                throw invalidState("This booking cannot be checked in now.");
            }
            var admitted = store.claim(establishment, reservation, false, now);
            TicketStatus receipt = status(admitted);
            save(actor, "CLAIM", key, UUID.randomUUID(), "TICKET", admitted.id(), fingerprint, receipt, 201,
                    "PRESENCE_VERIFIED", Map.of("reservationId", reservationId, "reservationBefore", "CONFIRMED",
                            "reservationAfter", "CLAIMED", "ticketAfter", "WAITING"), now);
            return new TicketReceipt(receipt, null);
        });
    }

    public TicketReceipt walk(UUID establishment, StaffPrincipal principal, Admission input, UUID key) {
        return walk(establishment,principal,input,null,null,key);
    }

    public TicketReceipt walk(UUID establishment, StaffPrincipal principal, Admission input,Long policyVersion,
            CustomerCapturePolicy.Data customerData,UUID key) {
        return commands.execute(establishment, () -> {
            tenants.requireIntake(establishment);
            Actor actor = staff.reception(establishment, principal);
            requirePresence(input);
            return records.retained(actor, "WALK", key) ? null : delivery.reserve();
        }, (now, allocation) -> {
            tenants.requireIntake(establishment);
            Actor actor = staff.reception(establishment, principal);
            var replay = records.find(actor, "WALK", key);
            boolean protectedRequest=(policyVersion!=null && policyVersion!=0)||customerData!=null;
            String canonical=records.serialize(java.util.Arrays.asList(input,policyVersion,customerData));
            String keyId=null;
            if(replay.isPresent()) {
                var tree=records.deserialize(replay.get().safeResult(),com.fasterxml.jackson.databind.JsonNode.class);
                if(tree.has("fingerprintKeyId")) keyId=tree.path("fingerprintKeyId").asText(null);
                if(keyId==null && protectedRequest)
                    throw BusinessProblem.conflict("IDEMPOTENCY_KEY_CONFLICT","The operation key was used for a different request.");
            } else if(protectedRequest) keyId=protectedFingerprints.activeKey();
            byte[] fingerprint=keyId==null?records.fingerprint(input)
                    :protectedFingerprints.customerIntake(keyId,actor.id(),key,establishment,"WALK",canonical);
            if (replay.isPresent()) {
                if(keyId==null) return replayTicket(establishment,replay.get(),fingerprint,now);
                CommandRecords.requireSame(replay.get(),fingerprint);
                var safe=records.deserialize(replay.get().safeResult(),WalkSafe.class);
                Credentials prior=delivery.recover(establishment,replay.get(),now)
                        .filter(value->value.grants().stream().allMatch(grant->
                                customer.activeTicketGrant(establishment,replay.get().target(),grant,now))).orElse(null);
                return new TicketReceipt(safe.ticket(),prior);
            }
            gate.requireAvailable(establishment);
            var terms = store.session(establishment, input.sessionId(), input.serviceCode());
            requireMatch(terms, input);
            requireWalkAdmission(terms, now);
            var captured=capture.captureWalk(establishment,policyVersion,customerData,now);
            var admitted = store.admit(establishment, terms, now);
            store.attachCustomer(establishment,admitted.id(),captured);
            TicketStatus receipt = status(admitted);
            Credentials credentials = customer.issueTicketView(establishment, admitted.id(), now);
            Outcome outcome = save(actor, "WALK", key, UUID.randomUUID(), "TICKET", admitted.id(), fingerprint,
                    keyId==null?receipt:new WalkSafe(receipt,keyId), 201, "PRESENCE_VERIFIED",
                    Map.of("ticketAfter", "WAITING"), now);
            delivery.store(establishment, outcome, allocation, credentials, now);
            return new TicketReceipt(receipt, credentials);
        });
    }

    public EarlyVerification verifyEarly(UUID establishment, StaffPrincipal principal, UUID id, Admission input, UUID key) {
        return commands.execute(establishment, now -> {
            Actor actor = staff.reception(establishment, principal);
            requirePresence(input);
            byte[] fingerprint = records.fingerprint(List.of(id, input));
            var replay = records.find(actor, "VERIFY_EARLY", key);
            if (replay.isPresent()) {
                return read(replay.get(), fingerprint, EarlyVerification.class);
            }
            gate.requireAvailable(establishment);
            var reservation = requireVeryEarly(establishment, id, input, now);
            if (reservation.verification() != null) {
                throw invalidState("This arrival is already verified.");
            }
            store.verifyEarly(establishment, id, now);
            var result = new EarlyVerification(id, now);
            save(actor, "VERIFY_EARLY", key, UUID.randomUUID(), "RESERVATION", id, fingerprint, result, 200,
                    "PRESENCE_VERIFIED", Map.of("sessionId", reservation.terms().session()), now);
            return result;
        });
    }

    public TicketReceipt convertEarly(UUID establishment, StaffPrincipal principal, UUID id, Admission input,
                                      boolean consent, UUID key) {
        return commands.execute(establishment, () -> {
            Actor actor = staff.reception(establishment, principal);
            requirePresence(input);
            if (!consent) {
                throw new BusinessProblem(400, "VALIDATION_FAILED", "Explicit consent is required to cancel the booking.");
            }
            return records.retained(actor, "CONVERT", key) ? null : delivery.reserve();
        }, (now, allocation) -> {
            Actor actor = staff.reception(establishment, principal);
            byte[] fingerprint = records.fingerprint(List.of(id, input, consent));
            var replay = records.find(actor, "CONVERT", key);
            if (replay.isPresent()) {
                return replayTicket(establishment, replay.get(), fingerprint, now);
            }
            gate.requireAvailable(establishment);
            var reservation = store.reservation(establishment, id);
            if (!reservation.status().equals("CONFIRMED") || !now.isBefore(reservation.early())) {
                throw invalidState("Only an unclaimed reservation before its admission window can be converted.");
            }
            var terms = store.session(establishment, input.sessionId(), input.serviceCode());
            requireMatch(terms, input);
            if (!reservation.terms().serviceCode().equals(terms.serviceCode())) {
                throw BusinessProblem.missing();
            }
            requireWalkAdmission(terms, now);
            quota.lock(establishment, reservation.inventory());
            store.lockReservation(establishment, id);
            var ticket = store.admit(establishment, terms, now);
            store.associateCustomer(establishment,reservation.id(),ticket.id());
            UUID operation = UUID.randomUUID();
            store.convert(establishment, reservation, ticket.id(), now);
            chains.releaseReplacement(establishment, reservation.id());
            quota.release(establishment, reservation.inventory(), id, operation, now);
            TicketStatus result = status(ticket);
            Credentials credentials = customer.issueTicketView(establishment, ticket.id(), now);
            Outcome outcome = save(actor, "CONVERT", key, operation, "TICKET", ticket.id(), fingerprint, result, 201,
                    "CUSTOMER_REQUEST", Map.of("reservationId", id, "reservationAfter", "CANCELLED",
                            "ticketAfter", "WAITING", "quotaReleased", true, "sessionId", terms.session()), now);
            delivery.store(establishment, outcome, allocation, credentials, now);
            return new TicketReceipt(result, credentials);
        });
    }

    private QueueStore.Reservation requireVeryEarly(UUID establishment, UUID id, Admission input, Instant now) {
        var reservation = store.reservation(establishment, id);
        requireMatch(reservation.terms(), input);
        if (!reservation.status().equals("CONFIRMED") || !reservation.veryEarly(now)) {
            throw invalidState("A confirmed very-early arrival in the booked session is required.");
        }
        return reservation;
    }

    private void requireWalkAdmission(QueueStore.Terms terms, Instant now) {
        if (!terms.admitsWalkIn(now) || !store.staffed(terms, now)) {
            throw invalidState("The session is not admitting walk-ins.");
        }
    }

    private TicketReceipt replayTicket(UUID establishment, Outcome outcome, byte[] fingerprint, Instant now) {
        TicketStatus receipt = read(outcome, fingerprint, TicketStatus.class);
        Credentials credentials = delivery.recover(establishment, outcome, now)
                .filter(value -> value.grants().stream()
                        .allMatch(grant -> customer.activeTicketGrant(establishment, outcome.target(), grant, now))).orElse(null);
        return new TicketReceipt(receipt, credentials);
    }

    public CallResult earlyCall(UUID establishment, StaffPrincipal principal, UUID counterId, UUID key) {
        return commands.execute(establishment, now -> {
            Actor actor = staff.counter(establishment, principal, counterId, false);
            byte[] fingerprint = records.fingerprint(counterId);
            var replay = records.find(actor, "EARLY", key);
            if (replay.isPresent()) {
                return read(replay.get(), fingerprint, CallResult.class);
            }
            gate.requireAvailable(establishment);
            var counter = store.counter(establishment, counterId);
            requireAvailable(counter);
            Mode mode = store.policy(establishment);
            // Early service only needs to know whether another eligible ticket can be selected.
            var input = new DispatchPolicy.Input(mode, now, true, store.candidates(establishment, counterId, now));
            var reservations = store.earlyReservations(establishment, counterId, now);
            var opportunities = reservations.stream().map(r -> new EarlyOpportunity(r.id(), r.verification(), r.early())).toList();
            var selected = policy.selectEarly(input, opportunities);
            QueueStore.Reservation reservation = selected
                    .flatMap(value -> reservations.stream().filter(r -> r.id().equals(value.reservationId())).findFirst())
                    .orElse(null);
            UUID ticket = null;
            if (reservation != null) {
                quota.lock(establishment, reservation.inventory());
                store.lockReservation(establishment, reservation.id());
                ticket = store.claim(establishment, reservation, true, now).id();
            }
            Reason reason = ticket == null ? Reason.NO_ELIGIBLE_CUSTOMER : Reason.EARLY_SERVICE_AVAILABLE_CAPACITY;
            var decision = new Decision(ticket, reason, input.candidates().size(), List.of(), List.of());
            UUID operation = UUID.randomUUID();
            var result = persistDispatch(actor, "EARLY", operation, counter, 1, input, decision, reservation);
            records.write(actor, "EARLY", key,
                    new Outcome(operation, result.dispatchId(), fingerprint, records.serialize(result.call()), 200), now);
            return result.call();
        });
    }

    public TicketReceipt admitLate(UUID establishment, StaffPrincipal principal, UUID id, Admission input, UUID key) {
        return commands.execute(establishment, now -> {
            Actor actor = staff.reception(establishment, principal);
            requirePresence(input);
            byte[] fingerprint = records.fingerprint(List.of(id, input));
            var replay = records.find(actor, "LATE", key);
            if (replay.isPresent()) {
                return new TicketReceipt(read(replay.get(), fingerprint, TicketStatus.class), null);
            }
            gate.requireAvailable(establishment);

            var reservation = store.reservation(establishment, id);
            requireMatch(reservation.terms(), input);
            boolean elapsed = !now.isBefore(reservation.deadline());
            boolean expired = reservation.status().equals("EXPIRED")
                    || (reservation.status().equals("CONFIRMED") && elapsed);
            if (!expired || !elapsed || !now.isBefore(reservation.deadline().plus(Recovery.LATE_ADMISSION_LIMIT))
                    || !reservation.terms().admitsLate(now) || !store.staffed(reservation.terms(), now)) {
                throw invalidState("This reservation is outside its late-recovery admission window.");
            }
            // Resolve expired alternatives before checking the durable chain latch.
            bookings.reconcileChainExpiry(establishment, reservation.chain(), null, now);
            store.lockReservation(establishment, id);
            store.requireLateAvailable(establishment, reservation);
            recoveries.project(establishment, now);
            var ticket = store.admitLate(establishment, reservation, now);
            recoveries.project(establishment, now);
            TicketStatus result = status(ticket);
            save(actor, "LATE", key, UUID.randomUUID(), "TICKET", ticket.id(), fingerprint, result, 201,
                    "PRESENCE_VERIFIED", Map.of("reservationId", id, "reservationStatus", "EXPIRED",
                            "recovery", Recovery.Kind.LATE.name()), now);
            return new TicketReceipt(result, null);
        });
    }

    public TicketStatus remedyClaim(UUID establishment, StaffPrincipal principal, UUID reservationId, UUID expectedTicket,
                                    boolean verified, RemedyReason reason, UUID key) {
        return commands.execute(establishment, now -> {
            Actor actor = staff.supervisor(establishment, principal);
            if (!verified || reason == null || expectedTicket == null) {
                throw new BusinessProblem(400, "VALIDATION_FAILED", "Verified presence and a correction reason are required.");
            }
            byte[] fingerprint = records.fingerprint(List.of(reservationId, expectedTicket, verified, reason));
            var replay = records.find(actor, "REMEDY", key);
            if (replay.isPresent()) {
                return read(replay.get(), fingerprint, TicketStatus.class);
            }
            var reservation = store.reservation(establishment, reservationId);
            store.lockReservation(establishment, reservationId);
            if (!reservation.status().equals("CLAIMED") || now.isBefore(reservation.early())
                    || !now.isBefore(reservation.deadline())) {
                throw invalidState("The original admission entitlement is no longer available for correction.");
            }
            var target = store.remedyTarget(establishment, reservationId, expectedTicket);
            if (target.everAssigned()) {
                throw invalidState("A claim with an assignment cannot be corrected here.");
            }
            var ticket = store.remedy(establishment, reservation, target, now);
            var result = status(ticket);
            save(actor, "REMEDY", key, UUID.randomUUID(), "TICKET", ticket.id(), fingerprint, result, 200,
                    reason.name(), Map.of("reservationId", reservationId, "invalidTicketId", target.ticket(),
                            "invalidClaimId", target.attempt(), "displayNumber", result.displayNumber()), now);
            return result;
        });
    }

    public TicketStatus withdraw(UUID establishment, StaffPrincipal principal, UUID id, boolean consent, UUID key) {
        return commands.execute(establishment, now -> {
            Actor actor = staff.reception(establishment, principal);
            if (!consent) {
                throw new BusinessProblem(400, "VALIDATION_FAILED", "Explicit customer consent is required.");
            }
            byte[] fingerprint = records.fingerprint(List.of(id, consent));
            var replay = records.find(actor, "WITHDRAW", key);
            if (replay.isPresent()) {
                return read(replay.get(), fingerprint, TicketStatus.class);
            }
            gate.requireAvailable(establishment);
            var target = store.presenceTarget(establishment, id);
            String state = target.ticket().status();
            if (target.occupied() || !(state.equals("WAITING") || state.equals("SKIPPED"))) {
                throw invalidState("Only a waiting or skipped visit can be withdrawn here.");
            }
            store.withdraw(establishment, id, now);
            if (target.ticket().reservation() != null) {
                chains.releaseReplacement(establishment, target.ticket().reservation());
            }
            recoveries.project(establishment, now);
            var result = new TicketStatus(id, target.ticket().displayNumber(), "CANCELLED");
            save(actor, "WITHDRAW", key, UUID.randomUUID(), "TICKET", id, fingerprint, result, 200,
                    "CUSTOMER_REQUEST", Map.of("before", state, "after", result.status()), now);
            return result;
        });
    }

    public TicketStatus returnTicket(UUID establishment, StaffPrincipal principal, UUID id, boolean verified, UUID key) {
        return changePresence(establishment, principal, id, verified, key, true);
    }

    public TicketStatus markAbsent(UUID establishment, StaffPrincipal principal, UUID id, boolean verified, UUID key) {
        return changePresence(establishment, principal, id, verified, key, false);
    }

    private TicketStatus changePresence(UUID establishment, StaffPrincipal principal, UUID id, boolean verified,
                                        UUID key, boolean returned) {
        return commands.execute(establishment, now -> {
            Actor actor = staff.reception(establishment, principal);
            if (!verified) {
                throw new BusinessProblem(400, "VALIDATION_FAILED", "Staff must verify the change in physical presence.");
            }
            String operation = returned ? "RETURN" : "ABSENCE";
            byte[] fingerprint = records.fingerprint(List.of(id, verified));
            var replay = records.find(actor, operation, key);
            if (replay.isPresent()) {
                return read(replay.get(), fingerprint, TicketStatus.class);
            }
            gate.requireAvailable(establishment);
            var target = store.presenceTarget(establishment, id);
            boolean missed = target.ticket().status().equals("SKIPPED") && target.hadMiss();
            boolean waiting = target.ticket().status().equals("WAITING");
            if (target.occupied() || (returned ? !missed && !(waiting && target.presence().equals("ABSENT"))
                    : !(waiting && target.presence().equals("PRESENT")))) {
                throw invalidState("The ticket is not eligible for this presence change.");
            }
            recoveries.project(establishment, now);
            if (returned) {
                var kind = missed && !target.missedPreferenceUsed() ? Recovery.Kind.MISSED : target.recovery();
                store.returned(establishment, id, kind, now);
            } else {
                store.absent(establishment, id, now);
            }
            recoveries.project(establishment, now);
            var result = new TicketStatus(id, target.ticket().displayNumber(), returned ? "WAITING" : "ABSENT");
            save(actor, operation, key, UUID.randomUUID(), "TICKET", id, fingerprint, result, 200,
                    returned ? "PRESENCE_VERIFIED" : "ABSENCE_VERIFIED",
                    Map.of("before", target.ticket().status(), "after", result.status()), now);
            return result;
        });
    }

    public TicketStatus priority(UUID establishment, StaffPrincipal principal, UUID ticket, PriorityAction action,
                                 PriorityReason reason, UUID key) {
        return commands.execute(establishment, now -> {
            Actor actor = staff.supervisor(establishment, principal);
            boolean grant = action == PriorityAction.GRANT;
            if (action == null || reason == null || grant != (reason == PriorityReason.VERIFIED_ADMINISTRATIVE_PRIORITY)) {
                throw new BusinessProblem(400, "VALIDATION_FAILED", "A valid administrative priority action and reason are required.");
            }
            byte[] fingerprint = records.fingerprint(List.of(ticket, action, reason));
            var replay = records.find(actor, "PRIORITY", key);
            if (replay.isPresent()) {
                return read(replay.get(), fingerprint, TicketStatus.class);
            }

            var target = store.priorityTarget(establishment, ticket, now);
            if (grant == (target.prioritySequence() != null)) {
                throw invalidState("The ticket already has the requested priority state.");
            }
            Long sequence = store.changePriority(establishment, ticket, grant, now);
            TicketStatus result = status(target.ticket());
            save(actor, "PRIORITY", key, UUID.randomUUID(), "TICKET", ticket, fingerprint, result, 200, reason.name(),
                    Map.of("priorityBefore", !grant, "priorityAfter", grant,
                            "prioritySequence", grant ? sequence : target.prioritySequence()), now);
            return result;
        });
    }

    public CallResult callNext(UUID establishment, StaffPrincipal principal, UUID counterId, UUID key) {
        return commands.execute(establishment, now -> {
            Actor actor = staff.counter(establishment, principal, counterId, false);
            byte[] fingerprint = records.fingerprint(counterId);
            var replay = records.find(actor, "CALL", key);
            if (replay.isPresent()) {
                return read(replay.get(), fingerprint, CallResult.class);
            }
            gate.requireAvailable(establishment);
            var counter = store.counter(establishment, counterId);
            requireAvailable(counter);
            UUID operation = UUID.randomUUID();
            var result = dispatch(actor, "CALL", operation, counter, 1, store.policy(establishment), now);
            records.write(actor, "CALL", key,
                    new Outcome(operation, result.dispatchId(), fingerprint, records.serialize(result.call()), 200), now);
            return result.call();
        });
    }

    public List<CoordinatedCall> coordinate(UUID establishment, StaffPrincipal principal, List<UUID> counterIds, UUID key) {
        if (counterIds == null || counterIds.isEmpty() || counterIds.stream().anyMatch(Objects::isNull)
                || new HashSet<>(counterIds).size() != counterIds.size()) {
            throw new BusinessProblem(400, "VALIDATION_FAILED", "Provide distinct counter IDs.");
        }
        List<UUID> canonical = counterIds.stream().sorted().toList();
        return commands.execute(establishment, now -> {
            Actor actor = staff.supervisor(establishment, principal);
            byte[] fingerprint = records.fingerprint(canonical);
            var replay = records.find(actor, "COORDINATE", key);
            if (replay.isPresent()) {
                return read(replay.get(), fingerprint, CoordinatedOutcome.class).calls();
            }
            gate.requireAvailable(establishment);
            var counters = canonical.stream().map(id -> store.counter(establishment, id))
                    .sorted(DispatchPolicy.counterOrder(QueueStore.Counter::flexibility, QueueStore.Counter::code))
                    .toList();
            counters.forEach(this::requireAvailable);

            Mode mode = store.policy(establishment);
            UUID operation = UUID.randomUUID();
            var calls = new ArrayList<CoordinatedCall>(counters.size());
            for (var counter : counters) {
                var call = dispatch(actor, "COORDINATE", operation, counter, calls.size() + 1, mode, now).call();
                calls.add(new CoordinatedCall(counter.id(), call.outcome(), call.assignment()));
            }
            var result = new CoordinatedOutcome(List.copyOf(calls));
            records.write(actor, "COORDINATE", key,
                    new Outcome(operation, operation, fingerprint, records.serialize(result), 200), now);
            return result.calls();
        });
    }

    private void requireAvailable(QueueStore.Counter counter) {
        if (!counter.state().equals("OPEN")) {
            throw BusinessProblem.conflict("COUNTER_UNAVAILABLE", "The counter is unavailable.");
        }
        if (store.occupied(counter.id())) {
            throw BusinessProblem.conflict("COUNTER_NOT_IDLE", "The counter is occupied.");
        }
    }

    private record DispatchStep(UUID dispatchId, CallResult call) { }

    private DispatchStep dispatch(Actor actor, String action, UUID operation, QueueStore.Counter counter,
                                  int step, Mode mode, Instant now) {
        UUID establishment = actor.establishment();
        UUID counterId = counter.id();
        var input = new DispatchPolicy.Input(mode, now, true, store.candidates(establishment, counterId, now),
                recoveries.project(establishment, now));
        return persistDispatch(actor, action, operation, counter, step, input, policy.select(input), null);
    }

    private DispatchStep persistDispatch(Actor actor, String action, UUID operation, QueueStore.Counter counter,
                                         int step, DispatchPolicy.Input input, Decision decision,
                                         QueueStore.Reservation earlyReservation) {
        Instant now = input.now();
        UUID establishment = actor.establishment();
        UUID counterId = counter.id();
        var explanation = Map.of("configuredCompatibleServices", counter.flexibility(),
                "eligibleCandidates", decision.eligibleCount(), "bypasses", decision.bypasses().size(),
                "newlyProtected", decision.bypasses().stream().filter(Bypass::earnsProtection).count(),
                "preferentialRecovery", decision.recoveryUse() != null && decision.recoveryUse().preferential());
        UUID dispatch = store.recordDispatch(establishment, counterId, decision.ticketId(), operation, step,
                input.mode(), decision.reason(), decision.recoveryUse() != null && decision.recoveryUse().preferential(),
                records.serialize(explanation), now);
        AssignmentStatus assignment = null;
        Map<String, ?> facts = Map.of("counterId", counterId, "dispatchId", dispatch, "step", step);
        if (decision.ticketId() != null) {
            UUID assignmentId = store.call(establishment, counterId, decision.ticketId(), dispatch, now,
                    now.plusSeconds(DispatchPolicy.CALL_GRACE_SECONDS));
            assignment = project(store.assignment(establishment, assignmentId));
            facts = Map.of("counterId", counterId, "dispatchId", dispatch, "step", step, "assignmentId", assignmentId,
                    "ticketId", decision.ticketId(), "ticketBefore", "WAITING", "ticketAfter", "CALLED");
        }
        applyFairness(establishment, dispatch, decision, now);
        if (action.equals("EARLY")) {
            recoveries.project(establishment, now);
        } else {
            recoveries.afterDispatch(establishment, input, decision);
        }
        if (earlyReservation != null) {
            quota.release(establishment, earlyReservation.inventory(), earlyReservation.id(), operation, now);
            var earlyFacts = new java.util.HashMap<String, Object>(facts);
            earlyFacts.put("reservationId", earlyReservation.id());
            earlyFacts.put("quotaReleased", true);
            facts = earlyFacts;
        }
        String reason = decision.reason().name();
        records.audit(actor, action, operation, "DISPATCH", dispatch, reason, facts, now);
        return new DispatchStep(dispatch, new CallResult(reason, assignment));
    }

    private void applyFairness(UUID establishment, UUID dispatch, DispatchPolicy.Decision decision, Instant now) {
        // Use coordinated episode sequence for writes. The pure result retains age order for replay.
        var effects = new TreeMap<Long, Bypass>();
        decision.archives().forEach(sequence -> effects.put(sequence, null));
        decision.bypasses().forEach(bypass -> effects.put(bypass.episodeSequence(), bypass));
        effects.forEach((sequence, bypass) -> {
            if (bypass == null) {
                store.archiveOrdinaryTally(establishment, sequence, now);
            } else {
                store.recordBypass(establishment, dispatch, bypass, now);
            }
        });
    }

    public AssignmentStatus start(UUID establishment, StaffPrincipal principal, UUID assignment,
                                  ExpectedState expected, UUID key) {
        return transition(establishment, principal, assignment, expected, key, false);
    }

    public CounterStatus counterMode(UUID establishment, StaffPrincipal principal, UUID id, CounterMode expected,
                                     CounterMode target, DisruptionReason reason, UUID key) {
        return commands.execute(establishment, now -> {
            Actor actor = staff.counterMode(establishment, principal, id,
                    target == CounterMode.CLOSED || expected == CounterMode.CLOSED);
            byte[] fingerprint = records.fingerprint(java.util.Arrays.asList(id, expected, target, reason));
            var replay = records.find(actor, "COUNTER_MODE", key);
            if (replay.isPresent()) {
                return read(replay.get(), fingerprint, CounterStatus.class);
            }
            if (expected == null || target == null || expected == target || reason != switch (target) {
                case OPEN -> DisruptionReason.OPERATION_RESTORED;
                case PAUSED -> DisruptionReason.PLANNED_PAUSE;
                case CLOSED -> DisruptionReason.OPERATIONAL_DISRUPTION;
            }) {
                throw invalidState("Choose a valid counter transition and reason.");
            }
            var counter = store.counter(establishment, id);
            if (!counter.state().equals(expected.name()) || (expected == CounterMode.CLOSED && target != CounterMode.OPEN)) {
                throw invalidState("The counter changed or requires an explicit restore.");
            }
            var active = store.activeAssignment(establishment, id);
            String occupancy = active == null ? "IDLE" : active.state();
            UUID operation = UUID.randomUUID();
            store.counterState(establishment, id, target.name());
            String assignmentAction = target == CounterMode.CLOSED ? switch (occupancy) {
                case "CALLED" -> "RELEASE";
                case "IN_SERVICE" -> "INTERRUPT";
                default -> null;
            } : null;
            boolean released = "RELEASE".equals(assignmentAction);
            String assignmentAfter = released ? "RELEASED" : "INTERRUPTED";
            String ticketAfter = released ? "WAITING" : "INTERRUPTED";
            if (assignmentAction != null) {
                store.moveAssignment(active, assignmentAfter, ticketAfter, released ? now : null);
                occupancy = released ? "IDLE" : "INTERRUPTED";
            }
            recoveries.project(establishment, now);
            if (assignmentAction != null) {
                records.audit(actor, assignmentAction, operation, "ASSIGNMENT", active.id(), reason.name(),
                        transitionFacts(active, assignmentAfter, ticketAfter), now);
            }
            var result = new CounterStatus(id, target, occupancy);
            save(actor, "COUNTER_MODE", key, operation, "COUNTER", id, fingerprint, result, 200, reason.name(),
                    Map.of("before", expected, "after", target, "occupancy", occupancy), now);
            return result;
        });
    }

    public AssignmentStatus interrupt(UUID establishment, StaffPrincipal principal, UUID id,
                                      DisruptionReason reason, UUID key) {
        return operationalAssignment(establishment, principal, id, "INTERRUPT", reason, null, false, null, key);
    }

    public AssignmentStatus release(UUID establishment, StaffPrincipal principal, UUID id,
                                    DisruptionReason reason, UUID key) {
        return operationalAssignment(establishment, principal, id, "RELEASE", reason, null, false, null, key);
    }

    public AssignmentStatus resolve(UUID establishment, StaffPrincipal principal, UUID id, Resolution resolution,
                                    DisruptionReason reason, boolean verified, Instant actualCompletion, UUID key) {
        if (resolution == null) {
            throw invalidState("Choose an interruption resolution.");
        }
        return operationalAssignment(establishment, principal, id, "RESOLVE", reason, resolution, verified,
                actualCompletion, key);
    }

    private AssignmentStatus operationalAssignment(UUID establishment, StaffPrincipal principal, UUID id, String operation,
            DisruptionReason reason, Resolution resolution, boolean verified, Instant actualCompletion, UUID key) {
        return commands.execute(establishment, now -> {
            boolean operatorReport = operation.equals("INTERRUPT");
            Actor supervisor = operatorReport ? null : staff.supervisor(establishment, principal);
            QueueStore.Assignment assignment;
            try {
                assignment = store.assignment(establishment, id);
            } catch (BusinessProblem problem) {
                if (operatorReport && problem.status() == 404) {
                    throw BusinessProblem.forbidden();
                }
                throw problem;
            }
            Actor actor = operatorReport ? staff.counter(establishment, principal, assignment.counter(), true) : supervisor;
            var fingerprint = records.fingerprint(java.util.Arrays.asList(id, reason, resolution, verified, actualCompletion));
            var replay = records.find(actor, operation, key);
            if (replay.isPresent()) {
                return read(replay.get(), fingerprint, AssignmentStatus.class);
            }
            var counter = store.counter(establishment, assignment.counter());
            UUID outcome = UUID.randomUUID();
            var facts = new java.util.HashMap<String, Object>();
            boolean pauseForDisruption = counter.state().equals("OPEN") && reason == DisruptionReason.OPERATIONAL_DISRUPTION
                    && (operation.equals("INTERRUPT") || operation.equals("RELEASE"));
            if (pauseForDisruption) {
                store.counterState(establishment, counter.id(), "PAUSED");
            }
            switch (operation) {
                case "INTERRUPT" -> {
                    requireAssignmentState(assignment, "IN_SERVICE");
                    if (reason != DisruptionReason.OPERATIONAL_DISRUPTION) throw invalidState("Record an operational disruption.");
                    store.moveAssignment(assignment, "INTERRUPTED", "INTERRUPTED", null);
                }
                case "RELEASE" -> {
                    requireAssignmentState(assignment, "CALLED");
                    if (reason != DisruptionReason.OPERATIONAL_DISRUPTION && reason != DisruptionReason.ERRONEOUS_ASSIGNMENT) {
                        throw invalidState("Record the reason for the controlled release.");
                    }
                    store.moveAssignment(assignment, "RELEASED", "WAITING", now);
                }
                case "RESOLVE" -> {
                    requireAssignmentState(assignment, "INTERRUPTED");
                    resolveInterrupted(establishment, assignment, counter, resolution, reason, verified, actualCompletion, now);
                    facts.put("resolution", resolution);
                    if (resolution == Resolution.COMPLETE) {
                        facts.put("actualCompletion", actualCompletion == null ? now : actualCompletion);
                    }
                }
                default -> throw new IllegalStateException("Unsupported operational assignment command");
            }
            recoveries.project(establishment, now);
            if (pauseForDisruption) {
                records.audit(actor, "COUNTER_MODE", outcome, "COUNTER", counter.id(), reason.name(),
                        Map.of("before", "OPEN", "after", "PAUSED", "assignmentId", id), now);
            }
            var after = store.assignment(establishment, id);
            facts.putAll(transitionFacts(assignment, after.state(), after.ticketState()));
            var result = project(after);
            save(actor, operation, key, outcome, "ASSIGNMENT", id, fingerprint, result, 200, reason.name(), facts, now);
            return result;
        });
    }

    private void resolveInterrupted(UUID establishment, QueueStore.Assignment assignment, QueueStore.Counter counter,
            Resolution resolution, DisruptionReason reason, boolean verified, Instant actualCompletion, Instant now) {
        if (!verified || reason != switch (resolution) {
            case RESUME -> DisruptionReason.SAME_ATTEMPT_SAFE;
            case COMPLETE -> DisruptionReason.ACTUAL_COMPLETION_VERIFIED;
            case REQUEUE -> DisruptionReason.NEW_ATTEMPT_SAFE;
            case ABORT -> DisruptionReason.SERVICE_ABORTED;
        } || (resolution != Resolution.COMPLETE && actualCompletion != null)) {
            throw invalidState("Confirm the physical facts and give the reason for the resolution.");
        }
        switch (resolution) {
            case RESUME -> {
                gate.requireAvailable(establishment);
                if (!counter.state().equals("OPEN") || !assignment.presence().equals("PRESENT")) {
                    throw invalidState("Restore the counter and verify presence before resuming.");
                }
                store.moveAssignment(assignment, "IN_SERVICE", "IN_SERVICE", null);
            }
            case COMPLETE -> {
                Instant completed = actualCompletion == null ? now : actualCompletion;
                if (completed.isBefore(assignment.started()) || completed.isAfter(now)) {
                    throw invalidState("The verified completion must be between the original start and the present.");
                }
                store.finish(assignment, now, true, completed);
            }
            case REQUEUE -> {
                if (!assignment.presence().equals("PRESENT")) throw invalidState("Verify presence before requeueing.");
                store.moveAssignment(assignment, "RELEASED", "WAITING", now);
            }
            case ABORT -> store.abort(assignment, now);
        }
        if (assignment.reservation() != null && (resolution == Resolution.COMPLETE || resolution == Resolution.ABORT)) {
            chains.releaseReplacement(establishment, assignment.reservation());
        }
    }

    private static void requireAssignmentState(QueueStore.Assignment assignment, String expected) {
        if (!expected.equals(assignment.state()) || !expected.equals(assignment.ticketState())) {
            throw invalidState("The assignment is not in the required state.");
        }
    }

    public AssignmentStatus complete(UUID establishment, StaffPrincipal principal, UUID assignment,
                                     ExpectedState expected, UUID key) {
        return transition(establishment, principal, assignment, expected, key, true);
    }

    private AssignmentStatus transition(UUID establishment, StaffPrincipal principal, UUID id,
                                        ExpectedState expected, UUID key, boolean completed) {
        return commands.execute(establishment, now -> {
            var assignment = store.assignment(establishment, id);
            Actor actor = staff.counter(establishment, principal, assignment.counter(), true);
            String operation = completed ? "COMPLETE" : "START";
            byte[] fingerprint = records.fingerprint(List.of(id, expected));
            var replay = records.find(actor, operation, key);
            if (replay.isPresent()) {
                return read(replay.get(), fingerprint, AssignmentStatus.class);
            }
            gate.requireAvailable(establishment);
            String required = completed ? "IN_SERVICE" : "CALLED";
            if (!required.equals(expected.name()) || !required.equals(assignment.state())
                    || !required.equals(assignment.ticketState())) {
                throw invalidState("The assignment is not in the required state.");
            }
            if (completed) {
                store.finish(assignment, now, true);
                if (assignment.reservation() != null) {
                    chains.releaseReplacement(establishment, assignment.reservation());
                }
                recoveries.project(establishment, now);
            } else {
                if (!now.isBefore(assignment.deadline()) || !assignment.presence().equals("PRESENT")) {
                    throw invalidState("The assignment can no longer be started.");
                }
                if (store.counter(establishment, assignment.counter()).state().equals("CLOSED")) {
                    throw BusinessProblem.conflict("COUNTER_UNAVAILABLE", "The counter is closed.");
                }
                store.start(assignment, now);
            }
            AssignmentStatus result = project(store.assignment(establishment, id));
            save(actor, operation, key, UUID.randomUUID(), "ASSIGNMENT", id, fingerprint, result, 200,
                    operation, transitionFacts(assignment, result.status(), result.status()), now);
            return result;
        });
    }

    public void reconcile(UUID establishment, UUID id) {
        commands.execute(establishment, now -> {
            if (gate.blocked(establishment)) return null;
            var assignment = store.assignment(establishment, id);
            if (!assignment.state().equals("CALLED") || !assignment.ticketState().equals("CALLED")
                    || now.isBefore(assignment.deadline())
                    || store.counter(establishment, assignment.counter()).state().equals("CLOSED")) {
                return null;
            }
            Actor system = new Actor(establishment, establishment, "SYSTEM", "SYSTEM");
            UUID key = UUID.nameUUIDFromBytes((id + "/" + assignment.deadline()).getBytes(StandardCharsets.UTF_8));
            if (records.find(system, "MISS", key).isPresent()) {
                return null;
            }
            store.finish(assignment, now, false);
            recoveries.project(establishment, now);
            AssignmentStatus result = project(store.assignment(establishment, id));
            save(system, "MISS", key, UUID.randomUUID(), "ASSIGNMENT", id,
                    records.fingerprint(List.of(id, assignment.deadline())), result, 200,
                    "CALL_DEADLINE_REACHED", transitionFacts(assignment, "MISSED", "SKIPPED"), now);
            return null;
        });
    }

    public void reconcileDue(UUID establishment) {
        for (UUID assignment : store.due(establishment, clock.instant())) {
            reconcile(establishment, assignment);
        }
    }

    public TicketStatus status(UUID establishment, String cookie, UUID ticketId) {
        Instant now = clock.instant();
        UUID context = customer.require(establishment, cookie, now).id();
        var ticket = store.ticket(establishment, ticketId);
        customer.authorizeTicket(establishment, context, ticketId, ticket.reservation(), now);
        return status(ticket);
    }

    public UUID ticketForAuthorizedReservation(UUID establishment, UUID reservation) {
        return store.claimedTicket(establishment, reservation);
    }

    private Outcome save(Actor actor, String operation, UUID key, UUID operationId, String targetKind,
                         UUID target, byte[] fingerprint, Object result, int status,
                         String reason, Map<String, ?> facts, Instant now) {
        Outcome outcome = new Outcome(operationId, target, fingerprint, records.serialize(result), status);
        records.audit(actor, operation, operationId, targetKind, target, reason, facts, now);
        records.write(actor, operation, key, outcome, now);
        return outcome;
    }

    private <T> T read(Outcome outcome, byte[] fingerprint, Class<T> type) {
        CommandRecords.requireSame(outcome, fingerprint);
        return records.deserialize(outcome.safeResult(), type);
    }

    private static void requirePresence(Admission input) {
        if (!input.verifiedPresent()) {
            throw new BusinessProblem(400, "VALIDATION_FAILED", "Verified physical presence is required.");
        }
    }

    private static void requireMatch(QueueStore.Terms terms, Admission input) {
        if (!terms.date().equals(input.businessDate()) || !terms.session().equals(input.sessionId())
                || !terms.serviceCode().equals(input.serviceCode())) {
            throw BusinessProblem.missing();
        }
    }

    private static Map<String, ?> transitionFacts(QueueStore.Assignment assignment, String state, String ticketState) {
        var facts = new java.util.HashMap<String, Object>(Map.of(
                "counterId", assignment.counter(), "assignmentId", assignment.id(), "ticketId", assignment.ticket(),
                "before", assignment.state(), "after", state, "ticketBefore", assignment.ticketState(), "ticketAfter", ticketState));
        if (assignment.started() != null) facts.put("startedAt", assignment.started());
        return facts;
    }

    private static TicketStatus status(QueueStore.Ticket ticket) {
        return new TicketStatus(ticket.id(), ticket.displayNumber(), ticket.status());
    }

    private static AssignmentStatus project(QueueStore.Assignment assignment) {
        return new AssignmentStatus(assignment.id(), assignment.counter(), assignment.ticket(),
                assignment.displayNumber(), assignment.state(), assignment.deadline());
    }

    private static BusinessProblem invalidState(String detail) {
        return BusinessProblem.conflict("INVALID_STATE_TRANSITION", detail);
    }
}
