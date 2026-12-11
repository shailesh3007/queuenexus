package io.queuenexus.policy;

import static java.util.Comparator.comparing;
import static java.util.Comparator.comparingLong;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.partitioningBy;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.ToIntFunction;
import java.util.stream.Stream;

/** Deterministic ranking of one counter's snapshot, shared by live dispatch and replay. */
public final class DispatchPolicy {
    public static final int BYPASS_LIMIT = 2;
    public static final long CALL_GRACE_SECONDS = 120;

    public static <T> Comparator<T> counterOrder(ToIntFunction<T> compatibilityCount, Function<T, String> stableId) {
        return Comparator.comparingInt(compatibilityCount).thenComparing(stableId);
    }

    public enum Mode { FIFO, ARRIVAL_AWARE_FAIR }
    public enum BookingMode { TIME_WINDOW_BASED, SEQUENCE_BASED }
    public enum Reason {
        FIFO_ORDER, FAIRNESS_PROTECTION, VERIFIED_PRIORITY, RESERVATION_PREFERENCE,
        EARLY_SERVICE_AVAILABLE_CAPACITY, MISSED_TURN_RECOVERY, LATE_ARRIVAL_RECOVERY, NO_ELIGIBLE_CUSTOMER
    }

    public record OrderKey(Instant enteredAt, long sequence) implements Comparable<OrderKey> {
        @Override
        public int compareTo(OrderKey other) {
            int timeOrder = enteredAt.compareTo(other.enteredAt);
            return timeOrder == 0 ? Long.compare(sequence, other.sequence) : timeOrder;
        }
    }

    public record ServiceSession(UUID serviceId, UUID sessionId, BookingMode mode) { }

    /** A valid claimed reservation in this episode. Preference may start after ordinary admission. */
    public record Reservation(long bookingSequence, boolean initialSequenceLane, OrderKey preferenceEntry) {
        /** Derive the preference of a verified claim using its original, exclusive admission cutoff. */
        public static Reservation windowClaim(long bookingSequence, Instant claimedAt, Instant windowStart,
                                              Instant claimDeadline, long sequence) {
            OrderKey entry = null;
            if (claimedAt.isBefore(claimDeadline)) {
                Instant activation = claimedAt.isBefore(windowStart) ? windowStart : claimedAt;
                entry = new OrderKey(activation, sequence);
            }
            return new Reservation(bookingSequence, false, entry);
        }
    }

    public record Fairness(int tally, boolean archived) {
        public Fairness {
            if (tally < 0 || tally > BYPASS_LIMIT || (archived && (tally == 0 || tally == BYPASS_LIMIT))) {
                throw new IllegalArgumentException("Invalid ordinary bypass tally.");
            }
        }

        public boolean protectedEntitlement() {
            return tally == BYPASS_LIMIT;
        }
    }

    public record Bypass(long episodeSequence, int before, int after) {
        public boolean earnsProtection() {
            return after == BYPASS_LIMIT;
        }
    }

    /** Sequences are coordinated within one establishment. Operational facts are snapshot projections. */
    public record Candidate(UUID ticketId, ServiceSession serviceSession, long queueSequence,
                            OrderKey age, OrderKey ordinaryEntry, boolean waiting, boolean present,
                            boolean compatible, boolean eligibleSession, boolean assigned,
                            Fairness fairness, OrderKey priorityEntry, Reservation reservation, Recovery.Kind recovery) {
        public Candidate(UUID ticketId, ServiceSession serviceSession, long queueSequence,
                         OrderKey age, OrderKey ordinaryEntry, boolean waiting, boolean present,
                         boolean compatible, boolean eligibleSession, boolean assigned,
                         Fairness fairness, OrderKey priorityEntry, Reservation reservation) {
            this(ticketId, serviceSession, queueSequence, age, ordinaryEntry, waiting, present, compatible,
                    eligibleSession, assigned, fairness, priorityEntry, reservation, null);
        }
    }

    public record Input(Mode mode, Instant now, boolean counterAvailable, List<Candidate> candidates,
                        Map<UUID, Recovery.Service> recovery) {
        public Input {
            candidates = List.copyOf(candidates);
            recovery = Map.copyOf(recovery);
        }

        public Input(Mode mode, Instant now, boolean counterAvailable, List<Candidate> candidates) {
            this(mode, now, counterAvailable, candidates, Map.of());
        }
    }

    public record RecoveryUse(Recovery.Kind kind, boolean preferential) { }

    public record Decision(UUID ticketId, Reason reason, int eligibleCount, List<Bypass> bypasses,
                           List<Long> archives, RecoveryUse recoveryUse) {
        public Decision {
            bypasses = List.copyOf(bypasses);
            archives = List.copyOf(archives);
        }

        public Decision(UUID ticketId, Reason reason, int eligibleCount, List<Bypass> bypasses, List<Long> archives) {
            this(ticketId, reason, eligibleCount, bypasses, archives, null);
        }
    }

    /** Opportunities have already been scoped to a compatible counter and valid booked session. */
    public record EarlyOpportunity(UUID reservationId, OrderKey verified, Instant ordinaryFrom) { }

    public Optional<EarlyOpportunity> selectEarly(Input input, List<EarlyOpportunity> opportunities) {
        if (!input.counterAvailable() || select(input).ticketId() != null) {
            return Optional.empty();
        }
        return opportunities.stream()
                .filter(o -> reached(o.verified(), input.now()) && input.now().isBefore(o.ordinaryFrom()))
                .min(comparing(EarlyOpportunity::verified));
    }

    private static final Comparator<Candidate> QUEUE = comparingLong(Candidate::queueSequence);
    private static final Comparator<Candidate> ORDINARY = comparing(Candidate::ordinaryEntry).thenComparing(QUEUE);
    private static final Comparator<Candidate> AGE = comparing(Candidate::age).thenComparing(QUEUE);
    private static final Comparator<Candidate> PREFERENCE = comparing(
            (Candidate candidate) -> candidate.reservation().preferenceEntry()).thenComparing(QUEUE);
    private static final Comparator<Candidate> BOOKING = comparingLong(
            (Candidate candidate) -> candidate.reservation().bookingSequence()).thenComparing(QUEUE);

    public Decision select(Input input) {
        return select(input, true);
    }

    /** Simulation comparator. The live policy mode remains unchanged. */
    public Decision selectStrictPriority(Input input) {
        return select(input, false);
    }

    private Decision select(Input input, boolean enforceProtection) {
        if (!input.counterAvailable()) {
            return noSelection();
        }
        var eligible = input.candidates().stream()
                .filter(c -> c.waiting() && c.present() && c.compatible() && c.eligibleSession() && !c.assigned())
                .filter(c -> reached(c.age(), input.now()) && reached(c.ordinaryEntry(), input.now()))
                .toList();
        if (enforceProtection && input.mode() == Mode.FIFO) {
            return fifo(eligible).map(c -> new Decision(c.ticketId(), Reason.FIFO_ORDER, eligible.size(), List.of(), List.of()))
                    .orElseGet(DispatchPolicy::noSelection);
        }

        if (eligible.isEmpty()) {
            return noSelection();
        }
        Instant now = input.now();
        var orderedByAge = eligible.stream().sorted(AGE).toList();
        var archives = orderedByAge.stream()
                .filter(c -> hasPreference(c, now) && !c.fairness().archived()
                        && c.fairness().tally() > 0 && !c.fairness().protectedEntitlement())
                .map(c -> c.age().sequence())
                .toList();

        var protectedHead = orderedByAge.stream().filter(c -> c.fairness().protectedEntitlement()).findFirst();
        if (enforceProtection && protectedHead.isPresent()) {
            return new Decision(protectedHead.get().ticketId(), Reason.FAIRNESS_PROTECTION,
                    eligible.size(), List.of(), archives);
        }
        var priority = eligible.stream().filter(c -> reached(c.priorityEntry(), now))
                .min(comparing(Candidate::priorityEntry).thenComparing(QUEUE));
        if (priority.isPresent()) {
            return preferredDecision(priority.get(), Reason.VERIFIED_PRIORITY, now, orderedByAge, archives);
        }
        var preferred = eligible.stream().filter(c -> hasPreference(c, now))
                .collect(groupingBy(c -> c.serviceSession().serviceId()));
        var reservation = preferred.values().stream().map(DispatchPolicy::reservationHead).min(PREFERENCE);
        if (reservation.isPresent()) {
            return preferredDecision(reservation.get(), Reason.RESERVATION_PREFERENCE, now, orderedByAge, archives);
        }
        var recovery = orderedByAge.stream().filter(c -> c.recovery() != null).toList();
        var preferential = recovery.stream().filter(c -> {
            var service = input.recovery().get(c.serviceSession().serviceId());
            return service != null && service.effective().qualifies(c.recovery());
        }).findFirst();
        if (preferential.isPresent()) {
            Candidate candidate = preferential.get();
            var selected = preferredDecision(candidate, recoveryReason(candidate.recovery()), now, orderedByAge, archives);
            return new Decision(candidate.ticketId(), selected.reason(), selected.eligibleCount(), selected.bypasses(),
                    archives, new RecoveryUse(candidate.recovery(), true));
        }
        var ordinary = eligible.stream().filter(c -> c.recovery() == null).min(ORDINARY);
        if (ordinary.isPresent()) {
            return new Decision(ordinary.get().ticketId(), Reason.FIFO_ORDER, eligible.size(), List.of(), archives);
        }
        Candidate spare = recovery.getFirst();
        return new Decision(spare.ticketId(), recoveryReason(spare.recovery()), eligible.size(), List.of(),
                archives, new RecoveryUse(spare.recovery(), false));
    }

    private static Reason recoveryReason(Recovery.Kind kind) {
        return kind == Recovery.Kind.MISSED ? Reason.MISSED_TURN_RECOVERY : Reason.LATE_ARRIVAL_RECOVERY;
    }

    private static Decision preferredDecision(Candidate selected, Reason reason, Instant now,
                                              List<Candidate> orderedByAge, List<Long> archives) {
        var bypasses = orderedByAge.stream()
                .filter(c -> c.age().compareTo(selected.age()) < 0 && !c.fairness().archived()
                        && !c.fairness().protectedEntitlement() && !reached(c.priorityEntry(), now)
                        && !hasPreference(c, now) && c.recovery() == null)
                .map(c -> new Bypass(c.age().sequence(), c.fairness().tally(), c.fairness().tally() + 1))
                .toList();
        return new Decision(selected.ticketId(), reason, orderedByAge.size(), bypasses, archives);
    }

    private static boolean hasPreference(Candidate candidate, Instant now) {
        return candidate.reservation() != null && reached(candidate.reservation().preferenceEntry(), now);
    }

    private static Optional<Candidate> fifo(List<Candidate> eligible) {
        return eligible.stream().collect(groupingBy(Candidate::serviceSession)).values().stream()
                .map(DispatchPolicy::fifoHead).min(ORDINARY);
    }

    private static Candidate fifoHead(List<Candidate> group) {
        var lanes = group.stream().collect(partitioningBy(
                c -> c.serviceSession().mode() == BookingMode.SEQUENCE_BASED && c.reservation() != null
                        && c.reservation().initialSequenceLane()));
        var sequence = lanes.get(true).stream().min(BOOKING);
        var ordinary = lanes.get(false).stream().min(ORDINARY);
        return Stream.concat(sequence.stream(), ordinary.stream()).min(ORDINARY).orElseThrow();
    }

    private static Candidate reservationHead(List<Candidate> group) {
        if (group.stream().map(c -> c.serviceSession().mode()).distinct().count() == 1) {
            return modeHead(group);
        }
        return group.stream().collect(groupingBy(Candidate::serviceSession)).values().stream()
                .map(DispatchPolicy::modeHead).min(PREFERENCE).orElseThrow();
    }

    private static Candidate modeHead(List<Candidate> group) {
        return group.stream().min(group.getFirst().serviceSession().mode() == BookingMode.SEQUENCE_BASED
                ? BOOKING : PREFERENCE).orElseThrow();
    }

    private static boolean reached(OrderKey key, Instant now) {
        return key != null && !key.enteredAt().isAfter(now);
    }

    private static Decision noSelection() {
        return new Decision(null, Reason.NO_ELIGIBLE_CUSTOMER, 0, List.of(), List.of());
    }
}
