package io.queuenexus.replay;

import static io.queuenexus.policy.DispatchPolicy.BookingMode.SEQUENCE_BASED;
import static io.queuenexus.policy.DispatchPolicy.BookingMode.TIME_WINDOW_BASED;
import static io.queuenexus.replay.ReplayEngine.EventType.*;
import static io.queuenexus.replay.ReplayScenario.Action.ADMIT_LATE;
import static io.queuenexus.replay.ReplayScenario.Action.ARRIVE;
import static io.queuenexus.replay.ReplayScenario.Action.CHECK_IN;
import static io.queuenexus.replay.ReplayScenario.Action.CLOSE;
import static io.queuenexus.replay.ReplayScenario.Action.FINALIZE;
import static io.queuenexus.replay.ReplayScenario.Action.OPEN;
import static io.queuenexus.replay.ReplayScenario.Action.PAUSE;
import static io.queuenexus.replay.ReplayScenario.Action.RESUME;
import static io.queuenexus.replay.ReplayScenario.Action.RETURN;
import static io.queuenexus.replay.ReplayScenario.Policy.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.queuenexus.policy.DispatchPolicy;
import io.queuenexus.policy.DispatchPolicy.BookingMode;
import io.queuenexus.policy.DispatchPolicy.Reason;
import io.queuenexus.replay.ReplayEngine.Event;
import io.queuenexus.replay.ReplayEngine.EventType;
import io.queuenexus.replay.ReplayEngine.Outcome;
import io.queuenexus.replay.ReplayEngine.Result;
import io.queuenexus.replay.ReplayScenario.Action;
import io.queuenexus.replay.ReplayScenario.Counter;
import io.queuenexus.replay.ReplayScenario.ExternalEvent;
import io.queuenexus.replay.ReplayScenario.Policy;
import io.queuenexus.replay.ReplayScenario.Reservation;
import io.queuenexus.replay.ReplayScenario.Response;
import io.queuenexus.replay.ReplayScenario.Service;
import io.queuenexus.replay.ReplayScenario.ServiceMode;
import io.queuenexus.replay.ReplayScenario.Session;
import io.queuenexus.replay.ReplayScenario.Staffing;
import io.queuenexus.replay.ReplayScenario.Visit;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class ReplayEngineTest {
    private static final Instant BASE = Instant.parse("2050-01-01T00:00:00Z");
    private static final Response IMMEDIATE = new Response(1, 0L, null);
    private final ReplayEngine engine = new ReplayEngine();

    @Test
    void canonicalJsonIsRepeatableAndCompletionPrecedesSimultaneousBoundaries() throws Exception {
        try (var fixture = getClass().getResourceAsStream("/replay/minimal-v1.json")) {
            var scenario = ReplayJson.read(fixture);
            for (Policy policy : Policy.values()) {
                var first = engine.run(scenario, policy);
                assertThat(ReplayJson.canonical(first)).isEqualTo(ReplayJson.canonical(engine.run(scenario, policy)));
                var sameTime = first.events().stream().filter(event -> event.at().equals(at(10))).toList();
                assertThat(sameTime).extracting(Event::type).startsWith(COMPLETED).contains(COUNTER_CHANGED, SESSION_CLOSING);
                assertThat(first.events()).extracting(Event::phase).doesNotContainNull();
                assertThat(first.visits().getFirst().completedAt()).isEqualTo(at(10));
                assertThat(first.events()).extracting(Event::id)
                        .containsExactlyElementsOf(IntStream.rangeClosed(1, first.events().size()).mapToObj(i -> (long) i).toList());
            }
        }
    }

    @Test
    void leastFlexibleCounterGoesFirstAndCompatibilityMatchesEachAssignment() {
        var fixture = new Fixture(30, 20, TIME_WINDOW_BASED);
        fixture.counter("C1", 5, "A", "B");
        fixture.counter("C2", 5, "A");
        fixture.counter("C3", 5, "A");
        fixture.walk("alpha", "A", false, 1);
        fixture.walk("beta", "B", false, 1);
        for (Policy policy : Policy.values()) {
            var calls = events(engine.run(fixture.scenario(), policy), CALLED);
            assertThat(calls).extracting(Event::counterId).containsExactly("C2", "C1");
            assertThat(calls).extracting(Event::visitId).containsExactly("alpha", "beta");
        }
    }

    @Test
    void fifoUsesSequenceHeadsAndOrdinaryOrderForTimeWindows() {
        for (BookingMode mode : BookingMode.values()) {
            var fixture = new Fixture(30, 25, mode);
            fixture.counter("C1", 5, "A");
            fixture.booked("arrived-first", 2, 1, 10);
            fixture.booked("booked-first", 1, 2, 10);
            var calls = events(engine.run(fixture.scenario(), FIFO), CALLED);
            assertThat(calls).extracting(Event::visitId).containsExactlyElementsOf(mode == SEQUENCE_BASED
                    ? List.of("booked-first", "arrived-first") : List.of("arrived-first", "booked-first"));
            assertThat(calls).extracting(Event::decisionReason).containsOnly(Reason.FIFO_ORDER);
        }
    }

    @Test
    void strictObservesOvertakesWhileLivePolicyEnforcesTwoBypassProtection() {
        var fixture = new Fixture(30, 25, TIME_WINDOW_BASED);
        fixture.counter("C1", 5, "A");
        fixture.walk("ordinary", "A", false, 0);
        fixture.walk("priority-1", "A", true, 1);
        fixture.walk("priority-2", "A", true, 1);
        fixture.walk("priority-3", "A", true, 1);

        var fifo = engine.run(fixture.scenario(), FIFO);
        assertThat(events(fifo, CALLED)).extracting(Event::visitId).startsWith("ordinary");
        assertThat(events(fifo, FAIRNESS_BYPASS)).isEmpty();

        var strict = engine.run(fixture.scenario(), STRICT_PRIORITY);
        assertThat(events(strict, CALLED)).extracting(Event::visitId)
                .containsExactly("priority-1", "priority-2", "priority-3", "ordinary");
        assertThat(events(strict, FAIRNESS_BYPASS)).hasSize(3).allSatisfy(event -> assertThat(event.details()).contains("protected=false"));

        var fair = engine.run(fixture.scenario(), ARRIVAL_AWARE_FAIR);
        assertThat(events(fair, CALLED)).extracting(Event::visitId)
                .containsExactly("priority-1", "priority-2", "ordinary", "priority-3");
        assertThat(events(fair, CALLED).get(2).decisionReason()).isEqualTo(Reason.FAIRNESS_PROTECTION);
        assertThat(events(fair, FAIRNESS_BYPASS)).hasSize(2);
    }

    @Test
    void missedRecoveryProgressFreezesAndRestorationDoesNotInventCredit() {
        var fixture = new Fixture(145, 140, TIME_WINDOW_BASED);
        fixture.counter("C1", 0, "A");
        fixture.walk("missed", "A", false, 0, new Response(1, 120L, 0L), IMMEDIATE);
        for (int index = 1; index <= 3; index++) fixture.walk("ordinary-" + index, "A", false, 120);
        fixture.event(121, CLOSE, "C1");
        fixture.event(125, OPEN, "C1");
        var result = engine.run(fixture.scenario(), ARRIVAL_AWARE_FAIR);
        assertThat(events(result, MISSED)).singleElement().satisfies(event -> assertThat(event.at()).isEqualTo(at(120)));
        assertThat(events(result, CALLED)).extracting(Event::visitId)
                .containsExactly("missed", "ordinary-1", "ordinary-2", "missed", "ordinary-3");
        assertThat(events(result, CALLED).get(3).details()).contains("recovery=PREFERENTIAL");
        assertThat(events(result, RECOVERY_CHANGED).stream().filter(event -> event.at().equals(at(121))))
                .anySatisfy(event -> assertThat(event.details()).contains("missed=1", "frozen=true"));
        assertThat(events(result, RECOVERY_CHANGED).stream().filter(event -> event.at().equals(at(125))))
                .anySatisfy(event -> assertThat(event.details()).contains("missed=1", "frozen=false"));
        assertThat(events(result, RECOVERY_CHANGED))
                .anySatisfy(event -> assertThat(event.details()).contains("missed=0", "gateOpen=false"));
    }

    @Test
    void twoAndFiveThresholdsUseOneGateAndIndependentCredits() {
        var fixture = new Fixture(145, 140, TIME_WINDOW_BASED);
        fixture.counter("C1", 0, "A");
        fixture.walk("missed", "A", false, 0, new Response(1, null, 0L), IMMEDIATE);
        fixture.offer("late", "A", false, new Reservation("R1", 1, at(-80), at(0), at(0), at(-10), at(120)),
                IMMEDIATE);
        fixture.event(120, ARRIVE, "late");
        fixture.event(120, ADMIT_LATE, "late");
        for (int index = 1; index <= 7; index++) fixture.walk("ordinary-" + index, "A", false, 120);
        var result = engine.run(fixture.scenario(), ARRIVAL_AWARE_FAIR);
        var calls = events(result, CALLED);
        assertThat(calls).extracting(Event::visitId).containsExactly(
                "missed", "ordinary-1", "ordinary-2", "missed", "ordinary-3", "ordinary-4", "ordinary-5",
                "late", "ordinary-6", "ordinary-7");
        assertThat(calls.get(3).decisionReason()).isEqualTo(Reason.MISSED_TURN_RECOVERY);
        assertThat(calls.get(7).decisionReason()).isEqualTo(Reason.LATE_ARRIVAL_RECOVERY);
        assertThat(calls.get(7).details()).contains("recovery=PREFERENTIAL");
        assertThat(events(result, RECOVERY_CHANGED).stream().filter(event -> event.at().equals(at(122))))
                .anySatisfy(event -> assertThat(event.details()).contains("missed=0", "late=2", "gateOpen=false"));
        assertThat(events(result, RECOVERY_CHANGED).stream().filter(event -> event.at().equals(at(123))))
                .anySatisfy(event -> assertThat(event.details()).contains("late=3", "gateOpen=true"));
    }

    @Test
    void actualLiveEvaluatorAndReplayChooseTheSamePriorityWithTheSameSnapshot() {
        var fixture = new Fixture(20, 15, TIME_WINDOW_BASED);
        fixture.counter("C1", 5, "A");
        fixture.walk("ordinary", "A", false, 0);
        fixture.walk("priority", "A", true, 1);
        var terms = new DispatchPolicy.ServiceSession(new UUID(0, 1), new UUID(0, 2), TIME_WINDOW_BASED);
        var ordinary = new DispatchPolicy.OrderKey(at(0), 1);
        var priority = new DispatchPolicy.OrderKey(at(1), 2);
        var first = new UUID(0, 3);
        var second = new UUID(0, 4);
        var zero = new DispatchPolicy.Fairness(0, false);
        var input = new DispatchPolicy.Input(DispatchPolicy.Mode.ARRIVAL_AWARE_FAIR, at(5), true, List.of(
                new DispatchPolicy.Candidate(first, terms, 1, ordinary, ordinary, true, true, true, true, false, zero, null, null),
                new DispatchPolicy.Candidate(second, terms, 2, priority, priority, true, true, true, true, false, zero, priority, null)));
        var live = new DispatchPolicy().select(input);
        assertThat(live.ticketId()).isEqualTo(second);
        var result = engine.run(fixture.scenario(), ARRIVAL_AWARE_FAIR);
        assertThat(events(result, CALLED).getFirst().visitId()).isEqualTo("priority");
        assertThat(events(result, CALLED).getFirst().decisionReason()).isEqualTo(live.reason());
        assertThat(events(result, FAIRNESS_BYPASS)).singleElement().satisfies(event -> {
            assertThat(event.visitId()).isEqualTo("ordinary");
            assertThat(event.details()).contains("tally=" + live.bypasses().getFirst().after());
        });
    }

    @Test
    void closingPreservesGraceButExactClaimAndOrdinaryCutoffsRejectAdmission() {
        var fixture = new Fixture(45, 20, TIME_WINDOW_BASED);
        fixture.counter("C1", 0, "A");
        fixture.booked("last-grace", 1, 22, 23);
        fixture.booked("expired", 2, 23, 23);
        fixture.walk("too-late-walk", "A", false, 20);
        fixture.offer("no-show", "A", false, new Reservation("R3", 3, at(-50), at(0), at(0), at(-10), at(23)), IMMEDIATE);
        fixture.event(21, FINALIZE, "day");
        fixture.event(24, FINALIZE, "day");
        var result = engine.run(fixture.scenario(), ARRIVAL_AWARE_FAIR);
        assertThat(events(result, CALLED)).extracting(Event::visitId).containsExactly("last-grace");
        assertThat(events(result, REJECTED)).extracting(Event::visitId).contains("too-late-walk", "expired", null);
        assertThat(events(result, SESSION_FINALIZED)).singleElement().satisfies(event -> assertThat(event.at()).isEqualTo(at(24)));
        assertThat(result.visits()).anySatisfy(visit -> {
            assertThat(visit.visitId()).isEqualTo("no-show");
            assertThat(visit.reservationExpired()).isTrue();
            assertThat(visit.arrivedAt()).isNull();
        });
    }

    @Test
    void lateRecoveryIsInclusiveAtExpiryAndRespectsStaffingAndLateCutoff() {
        var fixture = new Fixture(60, 35, TIME_WINDOW_BASED);
        fixture.counter("C1", 0, "A");
        fixture.offer("eligible", "A", false, new Reservation("R1", 1, at(-80), at(0), at(0), at(-10), at(20)), IMMEDIATE);
        fixture.offer("at-cutoff", "A", false, new Reservation("R2", 2, at(-80), at(0), at(0), at(-10), at(20)), IMMEDIATE);
        fixture.event(20, ARRIVE, "eligible");
        fixture.event(20, ADMIT_LATE, "eligible");
        fixture.event(35, ARRIVE, "at-cutoff");
        fixture.event(35, ADMIT_LATE, "at-cutoff");
        var result = engine.run(fixture.scenario(), ARRIVAL_AWARE_FAIR);
        assertThat(events(result, CALLED)).singleElement().satisfies(event -> {
            assertThat(event.visitId()).isEqualTo("eligible");
            assertThat(event.decisionReason()).isEqualTo(Reason.LATE_ARRIVAL_RECOVERY);
            assertThat(event.details()).contains("recovery=SPARE");
        });
        assertThat(result.visits()).anySatisfy(visit -> {
            assertThat(visit.visitId()).isEqualTo("at-cutoff");
            assertThat(visit.outcome()).isEqualTo(Outcome.PRESENT);
        });
    }

    @Test
    void plannedPauseAllowsExistingStartAndInterruptionDoesNotInventCompletionAtHorizon() {
        var fixture = new Fixture(25, 24, TIME_WINDOW_BASED);
        fixture.counter("C1", 0, "A");
        fixture.walk("work", "A", false, 0, new Response(15, 2L, null));
        fixture.event(1, PAUSE, "C1");
        fixture.event(6, CLOSE, "C1");
        fixture.event(13, OPEN, "C1");
        fixture.event(14, RESUME, "C1");
        var result = engine.run(fixture.scenario(), FIFO);
        assertThat(events(result, STARTED)).singleElement().satisfies(event -> assertThat(event.at()).isEqualTo(at(2)));
        assertThat(events(result, INTERRUPTED)).hasSize(1);
        assertThat(events(result, RESUMED)).extracting(Event::attemptId).containsExactly("work/1");
        assertThat(events(result, COMPLETED)).isEmpty();
        assertThat(result.visits().getFirst().outcome()).isEqualTo(Outcome.IN_SERVICE);
    }

    @Test
    void voluntaryAbsenceEndsEligibilityAndInvoluntaryReleasePreservesEpisode() {
        var fixture = new Fixture(40, 35, TIME_WINDOW_BASED);
        fixture.counter("C1", 5, "A");
        fixture.walk("absent", "A", false, 0);
        fixture.event(1, Action.ABSENT, "absent");
        fixture.walk("released", "A", false, 2, new Response(1, 5L, null), IMMEDIATE);
        fixture.event(6, CLOSE, "C1");
        fixture.event(7, OPEN, "C1");
        fixture.event(8, RETURN, "absent");
        var result = engine.run(fixture.scenario(), FIFO);
        assertThat(events(result, CALLED)).extracting(Event::visitId).containsExactly("released", "released", "absent");
        assertThat(events(result, RELEASED)).singleElement().satisfies(event -> assertThat(event.details()).contains("episode=2"));
        assertThat(events(result, RETURNED)).singleElement().satisfies(event -> assertThat(event.details()).contains("episode=3"));
        assertThat(events(result, MISSED)).isEmpty();
    }

    @Test
    void horizonDoesNotDrainOrIncludeEventsAtItsExactEnd() {
        var fixture = new Fixture(10, 9, TIME_WINDOW_BASED);
        fixture.counter("C1", 0, "A");
        fixture.walk("unfinished", "A", false, 0, new Response(10, 0L, null));
        fixture.walk("waiting", "A", false, 1);
        fixture.event(10, CLOSE, "C1");
        var result = engine.run(fixture.scenario(), FIFO);
        assertThat(result.events()).allSatisfy(event -> assertThat(event.at()).isBefore(at(10)));
        assertThat(events(result, COMPLETED)).isEmpty();
        assertThat(events(result, CALLED)).extracting(Event::visitId).containsExactly("unfinished");
        assertThat(result.visits()).extracting(ReplayEngine.VisitResult::outcome).containsExactly(Outcome.IN_SERVICE, Outcome.WAITING);
    }

    @Test
    void rejectsUnsupportedInvalidAndContradictoryFixtures() {
        var fixture = new Fixture(30, 25, TIME_WINDOW_BASED);
        fixture.counter("C1", 0, "A");
        fixture.walk("person", "A", false, 0);
        fixture.event(2, ARRIVE, "person");
        assertThatThrownBy(fixture::scenario).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("repeated");
        var invalid = new Fixture(30, 25, TIME_WINDOW_BASED);
        invalid.counter("C1", 0, "unknown");
        assertThatThrownBy(invalid::scenario).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("compatibility");
        var omittedOrdinal = new Fixture(30, 25, TIME_WINDOW_BASED);
        omittedOrdinal.counter("C1", 0, "A");
        omittedOrdinal.offer("person", "A", false, null, IMMEDIATE);
        omittedOrdinal.events.add(new ExternalEvent(null, at(0), ARRIVE, "person"));
        assertThatThrownBy(omittedOrdinal::scenario).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("external event");
        var impossibleResponse = new Fixture(30, 25, TIME_WINDOW_BASED);
        impossibleResponse.counter("C1", 0, "A");
        impossibleResponse.offer("person", "A", false, null, new Response(10, 0L, 10L));
        assertThatThrownBy(impossibleResponse::scenario).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("duration");
        String duplicate = "{\"version\":1,\"version\":2}";
        assertThatThrownBy(() -> ReplayJson.read(new ByteArrayInputStream(duplicate.getBytes(StandardCharsets.UTF_8))))
                .isInstanceOf(java.io.IOException.class).hasMessageContaining("Duplicate");
    }

    private static Instant at(long seconds) { return BASE.plusSeconds(seconds); }

    private static List<Event> events(Result result, EventType type) {
        return result.events().stream().filter(event -> event.type() == type).toList();
    }

    private static final class Fixture {
        final long horizon;
        final long closes;
        final BookingMode mode;
        final List<Counter> counters = new ArrayList<>();
        final List<Visit> visits = new ArrayList<>();
        final List<ExternalEvent> events = new ArrayList<>();

        Fixture(long horizon, long closes, BookingMode mode) {
            this.horizon = horizon;
            this.closes = closes;
            this.mode = mode;
        }

        void counter(String id, long starts, String... services) {
            counters.add(new Counter(id, List.of(services), List.of(new Staffing("day", at(starts), at(closes)))));
        }

        void offer(String id, String service, boolean priority, Reservation reservation, Response... responses) {
            visits.add(new Visit(id, service, "day", reservation, priority, List.of(responses)));
        }

        void walk(String id, String service, boolean priority, long arrival, Response... responses) {
            offer(id, service, priority, null, responses.length == 0 ? new Response[] { IMMEDIATE } : responses);
            event(arrival, ARRIVE, id);
            event(arrival, CHECK_IN, id);
        }

        void booked(String id, long sequence, long arrival, long deadline) {
            offer(id, "A", false, new Reservation("R" + sequence, sequence, at(-100), at(0), at(0), at(-10), at(deadline)), IMMEDIATE);
            event(arrival, ARRIVE, id);
            event(arrival, CHECK_IN, id);
        }

        void event(long when, Action action, String target) {
            events.add(new ExternalEvent(events.size() + 1L, at(when), action, target));
        }

        ReplayScenario scenario() {
            var session = new Session("day", at(0), at(closes), at(closes), at(closes),
                    List.of(new ServiceMode("A", mode), new ServiceMode("B", mode)));
            return new ReplayScenario(1, "fixture", "demo", ZoneOffset.UTC, at(0), at(horizon), 0L,
                    List.of(new Service("A"), new Service("B")), List.of(session), counters, visits, events);
        }
    }
}
