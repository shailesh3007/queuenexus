package io.queuenexus.policy;

import static io.queuenexus.policy.DispatchPolicy.BookingMode.SEQUENCE_BASED;
import static io.queuenexus.policy.DispatchPolicy.BookingMode.TIME_WINDOW_BASED;
import static io.queuenexus.policy.DispatchPolicy.Mode.ARRIVAL_AWARE_FAIR;
import static io.queuenexus.policy.DispatchPolicy.Mode.FIFO;
import static io.queuenexus.policy.DispatchPolicy.Reason.*;
import static org.assertj.core.api.Assertions.assertThat;

import io.queuenexus.policy.DispatchPolicy.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class DispatchPolicyTest {
    private static final Instant NOW = Instant.parse("2026-12-05T05:00:00Z");
    private static final ServiceSession WINDOW = session(1, 1, TIME_WINDOW_BASED);
    private static final ServiceSession SEQUENCE = session(1, 2, SEQUENCE_BASED);
    private final DispatchPolicy policy = new DispatchPolicy();

    @Test
    void rejectsUnavailableCounterAndIneligibleCandidatesBeforeRanking() {
        var priority = key(0, 1);
        var candidates = List.of(
                new Candidate(id(1), WINDOW, 1, priority, priority, false, true, true, true, false, new Fairness(0, false), priority, null),
                new Candidate(id(2), WINDOW, 2, priority, priority, true, false, true, true, false, new Fairness(0, false), priority, null),
                new Candidate(id(3), WINDOW, 3, priority, priority, true, true, false, true, false, new Fairness(0, false), priority, null),
                new Candidate(id(4), WINDOW, 4, priority, priority, true, true, true, false, false, new Fairness(0, false), priority, null),
                new Candidate(id(5), WINDOW, 5, priority, priority, true, true, true, true, true, new Fairness(0, false), priority, null),
                candidate(6, WINDOW, 1, null, null, false));
        var empty = new Decision(null, NO_ELIGIBLE_CUSTOMER, 0, List.of(), List.of());
        assertThat(policy.select(new Input(ARRIVAL_AWARE_FAIR, NOW, true, candidates))).isEqualTo(empty);
        assertThat(policy.select(new Input(FIFO, NOW, true, candidates))).isEqualTo(empty);
        var ordinary = candidate(7, WINDOW, -1, null, null, false);
        assertThat(policy.select(new Input(ARRIVAL_AWARE_FAIR, NOW, false, List.of(ordinary)))).isEqualTo(empty);
        assertDecision(ARRIVAL_AWARE_FAIR, NOW, ordinary, FIFO_ORDER, ordinary, candidates.get(2));
    }

    @Test
    void fifoUsesStableEpisodeOrderAndIgnoresPriorityPreferenceAndProtection() {
        var oldest = candidate(90, WINDOW, -30, null, null, false);
        var ageTie = candidate(91, WINDOW, -30, null, null, false);
        var priority = candidate(2, WINDOW, -5, key(-4, 1), null, false);
        var protectedReservation = candidate(3, WINDOW, -10, null, reservation(1, false, -9, 3), true);
        assertDecision(FIFO, NOW, oldest, FIFO_ORDER, oldest, ageTie, priority, protectedReservation);
        assertDecision(ARRIVAL_AWARE_FAIR, NOW, protectedReservation, FAIRNESS_PROTECTION,
                oldest, priority, protectedReservation);
        assertDecision(ARRIVAL_AWARE_FAIR, NOW, priority, VERIFIED_PRIORITY, oldest, priority);
    }

    @Test
    void categoryTransitionsUseCategoryEntryKeysAndRetainCommonAge() {
        var preferred = candidate(8, WINDOW, -30, null, reservation(1, false, 0, 8), false);
        var priority = candidate(8, WINDOW, -30, key(0, 6), preferred.reservation(), false);
        var earlierPriority = candidate(9, WINDOW, -10, key(0, 5), null, false);
        var ordinary = candidate(7, WINDOW, -40, null, null, false);
        assertThat(priority.age()).isEqualTo(preferred.age());
        assertDecision(ARRIVAL_AWARE_FAIR, NOW, earlierPriority, VERIFIED_PRIORITY, priority, earlierPriority, ordinary);
        assertDecision(ARRIVAL_AWARE_FAIR, NOW, priority, VERIFIED_PRIORITY, priority, ordinary);
        assertDecision(ARRIVAL_AWARE_FAIR, NOW, preferred, RESERVATION_PREFERENCE, preferred, ordinary);
        assertDecision(ARRIVAL_AWARE_FAIR, NOW.minusNanos(1_000), ordinary, FIFO_ORDER, priority, ordinary);
        var firstProtected = candidate(8, WINDOW, -30, key(0, 6), preferred.reservation(), true);
        var secondProtected = candidate(7, WINDOW, -20, null, null, true);
        assertDecision(ARRIVAL_AWARE_FAIR, NOW, firstProtected, FAIRNESS_PROTECTION, secondProtected, firstProtected);
    }

    @Test
    void sequenceLaneUsesOriginalBookingOrderAndVoluntaryReentryUsesOrdinaryOrderInFifo() {
        var firstBooked = candidate(4, SEQUENCE, -10, null, reservation(1, true, -10, 4), false);
        var firstAdmitted = candidate(3, SEQUENCE, -30, null, reservation(2, true, -30, 3), false);
        var walk = candidate(2, SEQUENCE, -20, null, null, false);
        assertDecision(FIFO, NOW, walk, FIFO_ORDER, firstAdmitted, firstBooked, walk);
        assertDecision(FIFO, NOW, firstBooked, FIFO_ORDER, firstBooked, firstAdmitted);
        assertDecision(ARRIVAL_AWARE_FAIR, NOW, firstBooked, RESERVATION_PREFERENCE, firstBooked, firstAdmitted, walk);
        // The returned ticket keeps its booking identity but uses its new ordinary order.
        var reentered = candidate(4, SEQUENCE, -5, null, new Reservation(1, false, null), false);
        assertDecision(FIFO, NOW, firstAdmitted, FIFO_ORDER, firstAdmitted, reentered, walk);
    }

    @Test
    void mixesServiceSessionHeadsByPreferenceEntryAndIgnoresWindowBookingOrder() {
        var sequenceHead = candidate(4, SEQUENCE, -10, null, reservation(1, true, -10, 4), false);
        var sequenceSecond = candidate(3, SEQUENCE, -30, null, reservation(2, true, -30, 3), false);
        var windowFirstBooked = candidate(6, WINDOW, -12, null, reservation(3, false, -11, 6), false);
        var windowHead = candidate(5, WINDOW, -13, null, reservation(4, false, -12, 5), false);
        var otherWindow = candidate(8, session(2, 1, TIME_WINDOW_BASED), -12, null,
                reservation(5, false, -12, 8), false);
        assertDecision(ARRIVAL_AWARE_FAIR, NOW, windowHead, RESERVATION_PREFERENCE,
                sequenceHead, sequenceSecond, windowHead, windowFirstBooked, otherWindow);
    }

    @Test
    void inputCopiesCandidatesAndEarnedPreferencePersistsPastAdmissionDeadline() {
        var early = candidate(2, WINDOW, -600, null, reservation(1, false, 0, 2), false);
        var older = candidate(1, WINDOW, -601, null, null, false);
        var candidates = new ArrayList<>(List.of(older, early));
        var input = new Input(ARRIVAL_AWARE_FAIR, NOW, true, candidates);
        candidates.clear();
        assertThat(policy.select(input)).isEqualTo(new Decision(early.ticketId(), RESERVATION_PREFERENCE,
                2, List.of(new Bypass(1, 0, 1)), List.of()));
        assertDecision(ARRIVAL_AWARE_FAIR, NOW.minusNanos(1_000), older, FIFO_ORDER, early, older);
        assertDecision(ARRIVAL_AWARE_FAIR, NOW.plusSeconds(3_600), early, RESERVATION_PREFERENCE, early, older);
    }

    @Test
    void windowClaimUsesActualClaimTimeInWindowAndGraceAndExcludesCutoff() {
        var deadline = NOW.plusSeconds(1_200);
        assertThat(Reservation.windowClaim(1, NOW.minusSeconds(600), NOW, deadline, 1).preferenceEntry())
                .isEqualTo(key(0, 1));
        assertThat(Reservation.windowClaim(1, NOW, NOW, deadline, 1).preferenceEntry()).isEqualTo(key(0, 1));
        assertThat(Reservation.windowClaim(1, NOW.plusSeconds(300), NOW, deadline, 1).preferenceEntry())
                .isEqualTo(key(300, 1));
        Instant lastGraceInstant = deadline.minusNanos(1_000);
        var grace = Reservation.windowClaim(1, lastGraceInstant, NOW, deadline, 1);
        assertThat(grace.preferenceEntry()).isEqualTo(new OrderKey(lastGraceInstant, 1));
        assertThat(Reservation.windowClaim(1, deadline, NOW, deadline, 1).preferenceEntry()).isNull();
    }

    @Test
    void projectsAllOlderOrdinaryRecipientsAndArchivesActivatedPreferenceWithoutTakingProtection() {
        var first = candidate(10, WINDOW, -20, null, null, false);
        var second = withFairness(candidate(9, WINDOW, -11, null, null, false), 1, false);
        var activates = withFairness(candidate(8, WINDOW, -30, null, reservation(3, false, 0, 8), false), 1, false);
        var archived = withFairness(candidate(7, WINDOW, -30, null, reservation(2, false, -2, 7), false), 1, true);
        var olderPriority = candidate(6, WINDOW, -40, key(0, 3), null, false);
        var picked = candidate(5, WINDOW, -10, key(-1, 2), null, false);
        var younger = candidate(3, WINDOW, -9, null, null, false);
        var input = new Input(ARRIVAL_AWARE_FAIR, NOW, true, List.of(second, archived, younger, activates, picked, olderPriority, first));
        assertThat(policy.select(input)).isEqualTo(new Decision(picked.ticketId(), VERIFIED_PRIORITY, 7,
                List.of(new Bypass(10, 0, 1), new Bypass(9, 1, 2)), List.of(8L)));

        var protectedReservation = withFairness(activates, 2, false);
        var protection = policy.select(new Input(ARRIVAL_AWARE_FAIR, NOW, true, List.of(picked, protectedReservation)));
        assertThat(protection).isEqualTo(new Decision(protectedReservation.ticketId(), FAIRNESS_PROTECTION,
                2, List.of(), List.of()));

        var fifo = policy.select(new Input(FIFO, NOW, true, input.candidates()));
        assertThat(fifo.bypasses()).isEmpty();
        assertThat(fifo.archives()).isEmpty();
    }

    @Test
    void earlySelectionUsesVerificationOrderAndNeverDisplacesEligibleDemand() {
        var earliest = new EarlyOpportunity(id(8), key(-10, 4), NOW.plusSeconds(30));
        var tie = new EarlyOpportunity(id(2), key(-10, 5), NOW.plusSeconds(30));
        var normalBoundary = new EarlyOpportunity(id(1), key(-20, 3), NOW);
        var choices = List.of(tie, normalBoundary, earliest);
        var ordinary = candidate(7, WINDOW, -20, null, null, false);
        for (Mode mode : Mode.values()) {
            assertThat(policy.selectEarly(new Input(mode, NOW, true, List.of()), choices)).contains(earliest);
            assertThat(policy.selectEarly(new Input(mode, NOW, true, List.of(ordinary)), choices)).isEmpty();
            assertThat(policy.selectEarly(new Input(mode, NOW, false, List.of()), choices)).isEmpty();
        }
    }

    @Test
    void preferentialRecoveryUsesEarliestEntryGateAndOrdinaryBypassRecipients() {
        var older = candidate(10, WINDOW, -60, null, null, false);
        var younger = candidate(2, WINDOW, -1, null, null, false);
        var late = withRecovery(candidate(5, WINDOW, -40, null, null, false), Recovery.Kind.LATE);
        var missed = withRecovery(candidate(4, WINDOW, -30, null, null, false), Recovery.Kind.MISSED);
        var service = WINDOW.serviceId();
        var demand = new Recovery.Demand(true, Set.of(Recovery.Kind.MISSED, Recovery.Kind.LATE), Set.of());
        var both = new Recovery.Service(new Recovery.State(2, 5, true, false), demand);
        var choices = List.of(younger, missed, older, late);
        var preferred = policy.select(new Input(ARRIVAL_AWARE_FAIR, NOW, true, choices, Map.of(service, both)));
        assertThat(preferred.ticketId()).isEqualTo(late.ticketId());
        assertThat(preferred.reason()).isEqualTo(LATE_ARRIVAL_RECOVERY);
        assertThat(preferred.recoveryUse()).isEqualTo(new RecoveryUse(Recovery.Kind.LATE, true));
        assertThat(preferred.bypasses()).containsExactly(new Bypass(10, 0, 1));
        var reversed = new ArrayList<>(choices);
        Collections.reverse(reversed);
        assertThat(policy.select(new Input(ARRIVAL_AWARE_FAIR, NOW, true, reversed, Map.of(service, both))))
                .isEqualTo(preferred);
        assertThat(policy.select(new Input(FIFO, NOW, true, choices, Map.of(service, both))).ticketId())
                .isEqualTo(older.ticketId());

        var closed = new Recovery.Service(both.state().used(Recovery.Kind.LATE), demand);
        var closedMap = Map.of(service, closed);
        var ordinary = policy.select(new Input(ARRIVAL_AWARE_FAIR, NOW, true, List.of(younger, missed), closedMap));
        assertThat(ordinary.reason()).isEqualTo(FIFO_ORDER);
        var spare = policy.select(new Input(ARRIVAL_AWARE_FAIR, NOW, true, List.of(missed), closedMap));
        assertThat(spare.recoveryUse()).isEqualTo(new RecoveryUse(Recovery.Kind.MISSED, false));
        assertThat(spare.bypasses()).isEmpty();
        var priority = candidate(6, WINDOW, -1, key(-1, 40), null, false);
        var protectedOrdinary = withFairness(older, DispatchPolicy.BYPASS_LIMIT, false);
        for (var head : List.of(priority, protectedOrdinary)) {
            assertThat(policy.select(new Input(ARRIVAL_AWARE_FAIR, NOW, true, List.of(head, missed), Map.of(service, both)))
                    .ticketId()).isEqualTo(head.ticketId());
        }
    }

    @Test
    void recoveryProgressFreezesRetainsAbsentDemandAndResetsOnlyAtGenuineEnd() {
        var demand = new Recovery.Demand(true, Set.of(Recovery.Kind.MISSED, Recovery.Kind.LATE), Set.of());
        var absence = new Recovery.Demand(true, Set.of(), Set.of(), true);
        var anotherLate = new Recovery.Demand(true, Set.of(Recovery.Kind.LATE), Set.of(), true);
        var unavailable = new Recovery.Demand(false, Set.of(), Set.of(Recovery.Kind.LATE));
        var empty = new Recovery.Demand(true, Set.of(), Set.of());
        var state = new Recovery.State(1, 4, false, false);
        assertThat(state.ordinary(demand)).isEqualTo(new Recovery.State(2, 5, true, false));
        assertThat(state.ordinary(demand).ordinary(demand)).isEqualTo(new Recovery.State(2, 5, true, false));
        assertThat(state.normalize(absence).ordinary(absence)).isEqualTo(new Recovery.State(0, 0, false, false));
        assertThat(state.normalize(anotherLate)).isEqualTo(new Recovery.State(0, 4, false, false));
        assertThat(state.ordinary(unavailable)).isEqualTo(new Recovery.State(1, 4, false, true));
        assertThat(state.normalize(empty)).isEqualTo(Recovery.State.INITIAL);
    }

    @Test
    void reopeningKeepsRecoveryGateClosedUntilProtectedOrdinaryDispatch() {
        var kind = Recovery.Kind.MISSED;
        var unavailable = new Recovery.Demand(false, Set.of(), Set.of(kind));
        var restored = new Recovery.Demand(true, Set.of(kind), Set.of(kind));
        var state = new Recovery.State(2, 0, false, false).ordinary(unavailable);
        var protectedTicket = candidate(7, WINDOW, -30, null, null, true);
        var ordinary = candidate(8, WINDOW, -15, null, null, false);
        var returned = withRecovery(candidate(9, WINDOW, -10, null, null, false), kind);
        var candidates = List.of(protectedTicket, ordinary, returned);
        var service = WINDOW.serviceId();
        var duringClosure = Map.of(service, new Recovery.Service(state, unavailable));
        assertThat(policy.select(new Input(ARRIVAL_AWARE_FAIR, NOW, false, candidates, duringClosure)).reason())
                .isEqualTo(NO_ELIGIBLE_CUSTOMER);
        var reopened = state.normalize(restored);
        assertThat(reopened).isEqualTo(new Recovery.State(2, 0, false, false));
        var beforeOrdinary = Map.of(service, new Recovery.Service(reopened, restored));
        var head = policy.select(new Input(ARRIVAL_AWARE_FAIR, NOW, true, candidates, beforeOrdinary));
        assertThat(head.ticketId()).isEqualTo(protectedTicket.ticketId());
        assertThat(head.reason()).isEqualTo(FAIRNESS_PROTECTION);
        assertThat(head.bypasses()).isEmpty();

        var afterOrdinary = Map.of(service, new Recovery.Service(reopened.ordinary(restored), restored));
        var next = policy.select(new Input(ARRIVAL_AWARE_FAIR, NOW, true, List.of(ordinary, returned), afterOrdinary));
        assertThat(next.reason()).isEqualTo(MISSED_TURN_RECOVERY);
        assertThat(next.recoveryUse().preferential()).isTrue();
    }

    private static Candidate withRecovery(Candidate candidate, Recovery.Kind kind) {
        return new Candidate(candidate.ticketId(), candidate.serviceSession(), candidate.queueSequence(), candidate.age(),
                candidate.ordinaryEntry(), candidate.waiting(), candidate.present(), candidate.compatible(),
                candidate.eligibleSession(), candidate.assigned(), candidate.fairness(), candidate.priorityEntry(),
                candidate.reservation(), kind);
    }

    private static Candidate withFairness(Candidate candidate, int tally, boolean archived) {
        return new Candidate(candidate.ticketId(), candidate.serviceSession(), candidate.queueSequence(), candidate.age(),
                candidate.ordinaryEntry(), candidate.waiting(), candidate.present(), candidate.compatible(),
                candidate.eligibleSession(), candidate.assigned(), new Fairness(tally, archived),
                candidate.priorityEntry(), candidate.reservation());
    }

    private void assertDecision(Mode mode, Instant now, Candidate winner, Reason reason, Candidate... candidates) {
        var values = new ArrayList<>(List.of(candidates));
        var expected = policy.select(new Input(mode, now, true, values));
        assertThat(expected.ticketId()).isEqualTo(winner.ticketId());
        assertThat(expected.reason()).isEqualTo(reason);
        Collections.reverse(values);
        assertThat(policy.select(new Input(mode, now, true, values))).isEqualTo(expected);
    }

    private static Candidate candidate(long sequence, ServiceSession group, long admittedSeconds, OrderKey priority,
                                       Reservation reservation, boolean protectedEntitlement) {
        var age = key(admittedSeconds, sequence);
        return new Candidate(id(sequence), group, sequence, age, age, true, true, true, true, false,
                new Fairness(protectedEntitlement ? DispatchPolicy.BYPASS_LIMIT : 0, false), priority, reservation);
    }

    private static Reservation reservation(long booking, boolean initialLane, long seconds, long sequence) {
        return new Reservation(booking, initialLane, key(seconds, sequence));
    }

    private static OrderKey key(long seconds, long sequence) {
        return new OrderKey(NOW.plusSeconds(seconds), sequence);
    }

    private static ServiceSession session(long service, long session, BookingMode mode) {
        return new ServiceSession(id(service), id(session), mode);
    }

    private static UUID id(long sequence) {
        return new UUID(0, sequence);
    }
}
