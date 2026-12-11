package io.queuenexus.replay;

import static io.queuenexus.replay.ReplayEngine.EventType.*;
import static io.queuenexus.replay.ReplayScenario.Policy.*;
import static org.assertj.core.api.Assertions.assertThat;

import io.queuenexus.policy.DispatchPolicy.Reason;
import io.queuenexus.replay.ReplayEngine.Event;
import io.queuenexus.replay.ReplayEngine.EventType;
import io.queuenexus.replay.ReplayEngine.Outcome;
import io.queuenexus.replay.ReplayEngine.Result;
import io.queuenexus.replay.ReplayScenario.Policy;
import io.queuenexus.replay.ReplayScenario.Visit;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ReplaySuiteTest {
    private final ReplayEngine engine = new ReplayEngine();

    @Test
    void entireSuiteIsDeterministicInReverseOrder(@TempDir Path output) throws IOException {
        Path first = output.resolve("first");
        Path reverse = output.resolve("reverse");
        ReplaySuite.main(new String[] {first.toString()});
        ReplaySuite.main(new String[] {reverse.toString(), "--reverse"});
        try (var files = Files.list(first)) {
            var outputs = files.sorted().toList();
            assertThat(outputs).hasSize(25);
            for (Path file : outputs) {
                assertThat(Files.mismatch(file, reverse.resolve(file.getFileName()))).as(file.getFileName().toString()).isEqualTo(-1);
            }
        }
    }

    @Test
    void independentlyChecksPhysicalLifecycleAndFairnessAcrossTheMatrix() throws IOException {
        for (String id : ReplaySuite.SCENARIOS) {
            var fixture = fixture(id);
            for (Policy policy : Policy.values()) {
                var result = engine.run(fixture, policy);
                new Ledger(fixture, policy).verify(result);
            }
        }
    }

    @Test
    void approvedReferenceAndTargetedScenarioOutcomes() throws IOException {
        var reference = fixture("S01");
        assertThat(reference.visits()).hasSize(100);
        assertThat(reference.visits().stream().filter(visit -> visit.serviceId().equals("REGISTRATION"))).hasSize(60);
        assertThat(reference.visits().stream().flatMap(visit -> visit.responses().stream()).mapToLong(ReplayScenario.Response::serviceSeconds).sum())
                .isEqualTo(700 * 60);
        for (Policy policy : Policy.values()) {
            assertThat(run("S01", policy).visits()).allMatch(item -> item.outcome() == Outcome.COMPLETED);
            var noShows = run("S02", policy);
            assertThat(calls(noShows)).extracting(Event::visitId).containsExactly("present", "walk");
            assertThat(noShows.visits()).filteredOn(item -> item.arrivedAt() == null).hasSize(2)
                    .allMatch(item -> item.reservationExpired() && item.quotaConsumed() && item.quotaReleased() && item.firstStartedAt() == null);
            assertThat(calls(run("S07", policy))).extracting(Event::visitId).containsExactly("initial", "number-2", "number-3");
            assertThat(events(noShows, RESERVATION_EXPIRED)).extracting(Event::visitId)
                    .containsExactly("absent-1", "absent-2");
            assertThat(noShows.visits()).anyMatch(item -> item.visitId().equals("present") && item.quotaConsumed() && !item.quotaReleased());
            var closing = run("S08", policy);
            assertThat(events(closing, CHECKED_IN)).extracting(Event::visitId).contains("grace");
            assertThat(closing.visits()).anyMatch(item -> item.outcome() == Outcome.IN_SERVICE);
            assertThat(events(closing, SESSION_FINALIZED)).isEmpty();
            assertThat(calls(closing)).extracting(Event::visitId).doesNotContain("walk-at-close", "at-grace-end");
        }
        assertThat(calls(run("S03", ARRIVAL_AWARE_FAIR))).extracting(Event::visitId)
                .startsWith("initial", "priority-1", "priority-2", "ordinary");
        assertThat(calls(run("S03", STRICT_PRIORITY))).extracting(Event::visitId).endsWith("ordinary");
        assertThat(calls(run("S03", FIFO))).extracting(Event::visitId).startsWith("initial", "ordinary");
        var missed = run("S04", ARRIVAL_AWARE_FAIR);
        assertThat(events(missed, MISSED)).hasSize(2);
        assertThat(calls(missed).stream().filter(event -> event.visitId().equals("returning")))
                .extracting(Event::decisionReason).containsExactly(Reason.FIFO_ORDER, Reason.MISSED_TURN_RECOVERY, Reason.FIFO_ORDER);
        assertThat(events(missed, RECOVERY_CHANGED)).anyMatch(event -> event.details().contains("gateOpen=false"));
        var late = run("S05", ARRIVAL_AWARE_FAIR);
        assertThat(calls(late)).anyMatch(event -> event.visitId().equals("late") && event.details().contains("recovery=PREFERENTIAL"))
                .anyMatch(event -> event.visitId().equals("spare") && event.details().contains("recovery=SPARE"))
                .noneMatch(event -> event.visitId().equals("too-late"));
        assertThat(events(late, RESERVATION_EXPIRED)).hasSize(3);
        var disruption = run("S06", ARRIVAL_AWARE_FAIR);
        assertThat(events(disruption, RELEASED)).extracting(Event::attemptId).containsExactly("released/1");
        assertThat(events(disruption, MISSED)).isEmpty();
        assertThat(events(disruption, INTERRUPTED)).hasSize(2);
        assertThat(events(disruption, RESUMED)).hasSize(2);
        assertThat(events(disruption, RECOVERY_CHANGED)).anyMatch(event -> event.serviceId().equals("COLLECTION")
                && event.details().containsAll(List.of("late=1", "frozen=true")));
    }

    private Result run(String id, Policy policy) throws IOException {
        return engine.run(fixture(id), policy);
    }

    private static ReplayScenario fixture(String id) throws IOException {
        try (var input = ReplaySuite.fixture(id)) {
            return ReplayJson.read(input);
        }
    }

    private static List<Event> calls(Result result) {
        return events(result, CALLED);
    }

    private static List<Event> events(Result result, EventType type) {
        return result.events().stream().filter(event -> event.type() == type).toList();
    }

    private static final class Ledger {
        final ReplayScenario fixture;
        final Policy policy;
        final Map<String, Visit> visits;
        final Map<String, ReplayScenario.Counter> counters;
        final Map<String, ReplayScenario.Session> sessions;
        final Set<String> arrived = new HashSet<>();
        final Set<String> eligible = new HashSet<>();
        final Set<String> expired = new HashSet<>();
        final Set<String> late = new HashSet<>();
        final Set<String> initialClaim = new HashSet<>();
        final Set<String> recovery = new HashSet<>();
        final Set<String> notOpen = new HashSet<>();
        final Set<String> started = new HashSet<>();
        final Map<String, Event> active = new HashMap<>();
        final Map<String, Long> ages = new HashMap<>();
        final Map<String, Integer> bypasses = new HashMap<>();
        final List<String> observedBypasses = new ArrayList<>();

        Ledger(ReplayScenario fixture, Policy policy) {
            this.fixture = fixture;
            this.policy = policy;
            visits = ReplayScenario.index(fixture.visits(), Visit::id);
            counters = ReplayScenario.index(fixture.counters(), ReplayScenario.Counter::id);
            sessions = ReplayScenario.index(fixture.sessions(), ReplayScenario.Session::id);
        }

        void verify(Result result) {
            long identity = 0;
            Instant previous = fixture.origin();
            for (Event event : result.events()) {
                assertThat(event.id()).isEqualTo(++identity);
                assertThat(event.at()).isAfterOrEqualTo(previous).isBefore(fixture.horizon());
                previous = event.at();
                String id = event.visitId();
                switch (event.type()) {
                    case ARRIVED -> assertThat(arrived.add(id)).isTrue();
                    case RESERVATION_EXPIRED -> expired.add(id);
                    case CHECKED_IN, LATE_ADMITTED, RETURNED -> {
                        assertThat(arrived).contains(id);
                        eligible.add(id);
                        ages.put(id, event.id());
                        bypasses.remove(id);
                        if (event.type() == CHECKED_IN) initialClaim.add(id);
                        if (event.type() == LATE_ADMITTED) late.add(id);
                        if (event.details().contains("category=MISSED") || event.details().contains("category=LATE")) recovery.add(id);
                        if (event.type() == RETURNED) initialClaim.remove(id);
                        var reservation = visits.get(id).reservation();
                        if (event.type() == CHECKED_IN && reservation != null) assertThat(event.at()).isBefore(reservation.claimDeadline());
                        if (event.type() == LATE_ADMITTED) assertThat(event.at()).isAfterOrEqualTo(reservation.claimDeadline())
                                .isBefore(reservation.claimDeadline().plus(Duration.ofHours(1)));
                    }
                    case ABSENT, WITHDRAWN -> eligible.remove(id);
                    case COUNTER_CHANGED -> {
                        if (event.details().getLast().equals("OPEN")) notOpen.remove(event.counterId());
                        else notOpen.add(event.counterId());
                    }
                    case FAIRNESS_BYPASS -> observedBypasses.add(id);
                    case CALLED -> call(event);
                    case STARTED -> {
                        var call = requireActive(event);
                        assertThat(event.at()).isBefore(call.at().plus(Duration.ofMinutes(2)));
                        assertThat(started.add(event.attemptId())).isTrue();
                    }
                    case RELEASED, MISSED, COMPLETED, ABORTED -> {
                        var call = requireActive(event);
                        if (event.type() == COMPLETED) assertThat(started).contains(event.attemptId());
                        if (event.type() == MISSED) {
                            assertThat(started).doesNotContain(event.attemptId());
                            assertThat(event.at()).isEqualTo(call.at().plus(Duration.ofMinutes(2)));
                        }
                        active.remove(event.counterId());
                        if (event.type() == RELEASED) eligible.add(id);
                    }
                    case INTERRUPTED, RESUMED -> {
                        requireActive(event);
                        assertThat(started).contains(event.attemptId());
                    }
                    default -> { }
                }
            }
            assertThat(observedBypasses).isEmpty();
        }

        Event requireActive(Event event) {
            Event call = active.get(event.counterId());
            assertThat(call).isNotNull();
            assertThat(event.attemptId()).isEqualTo(call.attemptId());
            return call;
        }

        void call(Event event) {
            String id = event.visitId();
            assertThat(arrived).contains(id);
            assertThat(eligible).contains(id);
            assertThat(expired.contains(id) && !late.contains(id)).isFalse();
            assertThat(notOpen).doesNotContain(event.counterId());
            assertThat(compatible(visits.get(id), event)).isTrue();
            assertThat(active).doesNotContainKey(event.counterId());
            assertThat(active.values()).noneMatch(call -> call.visitId().equals(id));
            boolean preferred = event.decisionReason() == Reason.VERIFIED_PRIORITY
                    || event.decisionReason() == Reason.RESERVATION_PREFERENCE || event.details().contains("recovery=PREFERENTIAL");
            var ordinaryOlder = eligible.stream().filter(other -> ages.get(other) < ages.get(id))
                    .filter(other -> compatible(visits.get(other), event) && ordinary(other, event.at())).toList();
            if (policy == ARRIVAL_AWARE_FAIR && event.decisionReason() != Reason.FAIRNESS_PROTECTION) {
                assertThat(eligible.stream().filter(other -> compatible(visits.get(other), event)))
                        .noneMatch(other -> bypasses.getOrDefault(other, 0) >= 2);
            }
            if (preferred) {
                assertThat(observedBypasses).containsExactlyInAnyOrderElementsOf(ordinaryOlder);
                ordinaryOlder.forEach(other -> bypasses.merge(other, 1, Integer::sum));
                if (policy == ARRIVAL_AWARE_FAIR) assertThat(bypasses.values()).allMatch(count -> count <= 2);
            } else assertThat(observedBypasses).isEmpty();
            observedBypasses.clear();
            eligible.remove(id);
            recovery.remove(id);
            active.put(event.counterId(), event);
        }

        boolean ordinary(String id, Instant now) {
            var visit = visits.get(id);
            return !visit.priority() && !recovery.contains(id) && (!initialClaim.contains(id) || visit.reservation() == null
                    || now.isBefore(visit.reservation().preferenceFrom()));
        }

        boolean compatible(Visit visit, Event call) {
            var counter = counters.get(call.counterId());
            var session = sessions.get(visit.sessionId());
            return counter.services().contains(visit.serviceId()) && counter.staffing().stream()
                    .anyMatch(interval -> interval.sessionId().equals(visit.sessionId())
                            && !call.at().isBefore(interval.starts()) && (call.at().isBefore(interval.ends())
                            || (!call.at().isBefore(session.closes()) && !interval.ends().isBefore(session.closes()))));
        }
    }
}
