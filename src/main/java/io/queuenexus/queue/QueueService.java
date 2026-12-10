package io.queuenexus.queue;

import io.queuenexus.booking.BookingService;
import io.queuenexus.booking.QuotaLedger;
import io.queuenexus.booking.VisitChains;
import io.queuenexus.identity.StaffPrincipal;
import io.queuenexus.identity.customer.CredentialDelivery;
import io.queuenexus.identity.customer.CredentialDelivery.Credentials;
import io.queuenexus.identity.customer.CustomerAuthority;
import io.queuenexus.policy.DispatchPolicy;
import io.queuenexus.policy.DispatchPolicy.Bypass;
import io.queuenexus.policy.DispatchPolicy.Decision;
import io.queuenexus.policy.DispatchPolicy.EarlyOpportunity;
import io.queuenexus.policy.DispatchPolicy.Reason;
import io.queuenexus.policy.DispatchPolicy.Mode;
import io.queuenexus.policy.Recovery;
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

    private final QueueStore store;
    private final QueueAuthority staff;
    private final CustomerAuthority customer;
    private final CredentialDelivery delivery;
    private final CommandTransaction commands;
    private final CommandRecords records;
    private final Clock clock;
    private final QuotaLedger quota;
    private final BookingService bookings;
    private final RecoveryStore recoveries;
    private final VisitChains chains;
    private final DispatchPolicy policy = new DispatchPolicy();

    QueueService(QueueStore store, QueueAuthority staff, CustomerAuthority customer, CredentialDelivery delivery,
                 CommandTransaction commands, CommandRecords records, Clock clock, QuotaLedger quota,
                 BookingService bookings, RecoveryStore recoveries, VisitChains chains) {
        this.store = store;
        this.staff = staff;
        this.customer = customer;
        this.delivery = delivery;
        this.commands = commands;
        this.records = records;
        this.clock = clock;
        this.quota = quota;
        this.bookings = bookings;
        this.recoveries = recoveries;
        this.chains = chains;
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
            var admitted = store.claim(establishment, reservation, false, now);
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
                return replayTicket(establishment, replay.get(), fingerprint, now);
            }
            var terms = store.session(establishment, input.sessionId(), input.serviceCode());
            requireMatch(terms, input);
            requireWalkAdmission(terms, now);
            var admitted = store.admit(establishment, terms, now);
            TicketStatus receipt = status(admitted);
            Credentials credentials = customer.issueTicketView(admitted.id(), now);
            Outcome outcome = save(actor, "WALK", key, UUID.randomUUID(), "TICKET", admitted.id(), fingerprint,
                    receipt, 201, "PRESENCE_VERIFIED", Map.of("ticketAfter", "WAITING"), now);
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
            quota.lock(reservation.inventory());
            store.lockReservation(establishment, id);
            var ticket = store.admit(establishment, terms, now);
            UUID operation = UUID.randomUUID();
            store.convert(establishment, reservation, ticket.id(), now);
            chains.releaseReplacement(establishment, reservation.id());
            quota.release(reservation.inventory(), id, operation, now);
            TicketStatus result = status(ticket);
            Credentials credentials = customer.issueTicketView(ticket.id(), now);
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
                        .allMatch(grant -> customer.activeTicketGrant(outcome.target(), grant, now))).orElse(null);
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
                quota.lock(reservation.inventory());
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

            var reservation = store.reservation(establishment, id);
            requireMatch(reservation.terms(), input);
            boolean elapsed = !now.isBefore(reservation.deadline());
            boolean expired = reservation.status().equals("EXPIRED")
                    || (reservation.status().equals("CONFIRMED") && elapsed);
            if (!expired || !elapsed || !now.isBefore(reservation.deadline().plus(Recovery.LATE_ADMISSION_LIMIT))
                    || !now.isBefore(reservation.terms().lateCutoff())) {
                throw invalidState("This reservation is outside its late-recovery admission window.");
            }
            requireWalkAdmission(reservation.terms(), now);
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
            UUID assignmentId = store.call(establishment, counterId, decision.ticketId(), dispatch, now, now.plusSeconds(120));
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
            quota.release(earlyReservation.inventory(), earlyReservation.id(), operation, now);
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
