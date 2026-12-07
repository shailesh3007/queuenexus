package io.queuenexus.queue;

import io.queuenexus.identity.StaffPrincipal;
import io.queuenexus.identity.customer.CredentialDelivery;
import io.queuenexus.identity.customer.CredentialDelivery.Credentials;
import io.queuenexus.identity.customer.CustomerAuthority;
import io.queuenexus.policy.DispatchPolicy;
import io.queuenexus.policy.DispatchPolicy.Bypass;
import io.queuenexus.policy.DispatchPolicy.Mode;
import io.queuenexus.reliability.CommandRecords;
import io.queuenexus.reliability.CommandRecords.Actor;
import io.queuenexus.reliability.CommandRecords.Outcome;
import io.queuenexus.reliability.CommandTransaction;
import io.queuenexus.shared.BusinessProblem;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class QueueService {
    public record Admission(UUID sessionId, String serviceCode, LocalDate businessDate, boolean verifiedPresent) { }
    public record TicketStatus(UUID ticketId, long displayNumber, String status) { }
    public record TicketReceipt(TicketStatus ticket, Credentials delivery) { }
    public record AssignmentStatus(UUID assignmentId, UUID counterId, UUID ticketId, long displayNumber,
                                   String status, Instant startBefore) { }
    public record CallResult(String outcome, AssignmentStatus assignment) { }
    public record CoordinatedCall(UUID counterId, String outcome, AssignmentStatus assignment) { }
    private record CoordinatedOutcome(List<CoordinatedCall> calls) { }
    public enum PriorityAction { GRANT, REVOKE }
    public enum PriorityReason { VERIFIED_ADMINISTRATIVE_PRIORITY, PRIORITY_NO_LONGER_APPLIES, ERRONEOUS_PRIORITY }
    public enum ExpectedState { CALLED, IN_SERVICE }

    private final QueueStore store;
    private final QueueAuthority staff;
    private final CustomerAuthority customer;
    private final CredentialDelivery delivery;
    private final CommandTransaction commands;
    private final CommandRecords records;
    private final Clock clock;
    private final DispatchPolicy policy = new DispatchPolicy();

    QueueService(QueueStore store, QueueAuthority staff, CustomerAuthority customer, CredentialDelivery delivery,
                 CommandTransaction commands, CommandRecords records, Clock clock) {
        this.store = store;
        this.staff = staff;
        this.customer = customer;
        this.delivery = delivery;
        this.commands = commands;
        this.records = records;
        this.clock = clock;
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
            var reservation = store.reservation(establishment, reservationId);
            requireMatch(reservation.terms(), input);
            if (reservation.status().equals("CLAIMED") || reservation.status().equals("FULFILLED")) {
                throw BusinessProblem.conflict("RESERVATION_ALREADY_CLAIMED", "This booking was already claimed.");
            }
            if (reservation.status().equals("EXPIRED") || (reservation.status().equals("CONFIRMED")
                    && !now.isBefore(reservation.deadline()))) {
                throw BusinessProblem.conflict("RESERVATION_EXPIRED", "The reservation admission window has ended.");
            }
            if (!reservation.status().equals("CONFIRMED") || now.isBefore(reservation.early())) {
                throw invalidState("This booking cannot be checked in now.");
            }
            var admitted = store.admit(establishment, reservation.terms(), reservationId, reservation.preference(), now);
            TicketStatus receipt = status(admitted);
            save(actor, "CLAIM", key, UUID.randomUUID(), "TICKET", admitted.id(), fingerprint, receipt, 201,
                    "PRESENCE_VERIFIED", Map.of("reservationId", reservationId, "reservationBefore", "CONFIRMED",
                            "reservationAfter", "CLAIMED", "ticketAfter", "WAITING"), now);
            return new TicketReceipt(receipt, null);
        });
    }

    public TicketReceipt walk(UUID establishment, StaffPrincipal principal, Admission input, UUID key) {
        return commands.execute(establishment, () -> {
            Actor actor = staff.reception(establishment, principal);
            requirePresence(input);
            return records.retained(actor, "WALK", key) ? null : delivery.reserve();
        }, (now, allocation) -> {
            Actor actor = staff.reception(establishment, principal);
            byte[] fingerprint = records.fingerprint(input);
            var replay = records.find(actor, "WALK", key);
            if (replay.isPresent()) {
                Outcome outcome = replay.get();
                TicketStatus receipt = read(outcome, fingerprint, TicketStatus.class);
                Credentials credentials = delivery.recover(establishment, outcome, now)
                        .filter(value -> value.grants().stream()
                                .allMatch(grant -> customer.activeTicketGrant(outcome.target(), grant, now))).orElse(null);
                return new TicketReceipt(receipt, credentials);
            }
            var terms = store.session(establishment, input.sessionId(), input.serviceCode());
            requireMatch(terms, input);
            if (now.isBefore(terms.opens()) || !now.isBefore(terms.ends()) || !store.staffed(terms, now)) {
                throw invalidState("The session is not admitting walk-ins.");
            }
            var admitted = store.admit(establishment, terms, null, null, now);
            TicketStatus receipt = status(admitted);
            Credentials credentials = customer.issueTicketView(admitted.id(), now);
            Outcome outcome = save(actor, "WALK", key, UUID.randomUUID(), "TICKET", admitted.id(), fingerprint,
                    receipt, 201, "PRESENCE_VERIFIED", Map.of("ticketAfter", "WAITING"), now);
            delivery.store(establishment, outcome, allocation, credentials, now);
            return new TicketReceipt(receipt, credentials);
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
            var counters = canonical.stream().map(id -> store.counter(establishment, id))
                    .sorted(Comparator.comparingInt(QueueStore.Counter::flexibility)
                            .thenComparing(QueueStore.Counter::code))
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
        var decision = policy.select(new DispatchPolicy.Input(mode, now, true, store.candidates(establishment, counterId, now)));
        var explanation = Map.of("configuredCompatibleServices", counter.flexibility(),
                "eligibleCandidates", decision.eligibleCount(), "bypasses", decision.bypasses().size(),
                "newlyProtected", decision.bypasses().stream().filter(Bypass::earnsProtection).count());
        UUID dispatch = store.recordDispatch(establishment, counterId, decision.ticketId(), operation, step,
                mode, decision.reason(), records.serialize(explanation), now);
        AssignmentStatus assignment = null;
        Map<String, ?> facts = Map.of("counterId", counterId, "dispatchId", dispatch, "step", step);
        if (decision.ticketId() != null) {
            UUID assignmentId = store.call(establishment, counterId, decision.ticketId(), dispatch, now, now.plusSeconds(120));
            assignment = project(store.assignment(establishment, assignmentId));
            facts = Map.of("counterId", counterId, "dispatchId", dispatch, "step", step, "assignmentId", assignmentId,
                    "ticketId", decision.ticketId(), "ticketBefore", "WAITING", "ticketAfter", "CALLED");
        }
        applyFairness(establishment, dispatch, decision, now);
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
            String required = completed ? "IN_SERVICE" : "CALLED";
            if (!required.equals(expected.name()) || !required.equals(assignment.state())
                    || !required.equals(assignment.ticketState())) {
                throw invalidState("The assignment is not in the required state.");
            }
            if (completed) {
                store.finish(assignment, now, true);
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
        customer.authorizeTicket(context, ticketId, ticket.reservation(), now);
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
        return Map.of("counterId", assignment.counter(), "assignmentId", assignment.id(), "ticketId", assignment.ticket(),
                "before", assignment.state(), "after", state, "ticketBefore", assignment.ticketState(), "ticketAfter", ticketState);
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
