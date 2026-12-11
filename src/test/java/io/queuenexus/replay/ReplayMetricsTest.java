package io.queuenexus.replay;

import static io.queuenexus.policy.DispatchPolicy.BookingMode.SEQUENCE_BASED;
import static io.queuenexus.policy.DispatchPolicy.BookingMode.TIME_WINDOW_BASED;
import static io.queuenexus.replay.ReplayScenario.Action.*;
import static io.queuenexus.replay.ReplayScenario.Policy.*;
import static org.assertj.core.api.Assertions.assertThat;

import io.queuenexus.replay.ReplayEngine.EventType;
import io.queuenexus.replay.ReplayMetrics.Metrics;
import io.queuenexus.replay.ReplayScenario.Counter;
import io.queuenexus.replay.ReplayScenario.ExternalEvent;
import io.queuenexus.replay.ReplayScenario.Policy;
import io.queuenexus.replay.ReplayScenario.Response;
import io.queuenexus.replay.ReplayScenario.Service;
import io.queuenexus.replay.ReplayScenario.ServiceMode;
import io.queuenexus.replay.ReplayScenario.Session;
import io.queuenexus.replay.ReplayScenario.Staffing;
import io.queuenexus.replay.ReplayScenario.Visit;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ReplayMetricsTest {
    private static final Instant ORIGIN = Instant.parse("2050-01-01T00:00:00Z");

    @Test
    void statisticsUseNearestRankAndExcludeEmptySamples() {
        var four = ReplayMetrics.stats(List.of(10L, 1L, 5L, 2L));
        assertThat(four.n()).isEqualTo(4);
        assertThat(four.mean()).isEqualByComparingTo("4.5");
        assertThat(four.median()).isEqualByComparingTo("3.5");
        assertThat(four.p90()).isEqualTo(10);
        assertThat(four.max()).isEqualTo(10);
        var ten = ReplayMetrics.stats(List.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L));
        assertThat(ten.p90()).isEqualTo(9);
        var one = ReplayMetrics.stats(List.of(17L));
        assertThat(one.median()).isEqualByComparingTo("17");
        assertThat(one.p90()).isEqualTo(17);
        assertThat(ReplayMetrics.stats(List.of())).isEqualTo(new ReplayMetrics.Stats(0, null, null, null, null));
    }

    @Test
    void plannedPauseAndInterruptedOccupancyConserveExactCounterTime() {
        var scenario = scenario(30, List.of(visit("first", new Response(10, 2L, null)),
                        visit("waiting", new Response(4, 0L, null)), visit("left", new Response(4, 0L, null))),
                List.of(event(1, 0, ARRIVE, "first"), event(2, 0, CHECK_IN, "first"), event(3, 1, PAUSE, "C1"),
                        event(4, 3, ARRIVE, "waiting"), event(5, 3, CHECK_IN, "waiting"),
                        event(6, 4, ARRIVE, "left"), event(7, 4, CHECK_IN, "left"), event(8, 6, CLOSE, "C1"),
                        event(9, 10, OPEN, "C1"), event(10, 12, RESUME, "C1"), event(11, 15, WITHDRAW, "left")));
        var m = calculate(scenario, FIFO);
        var c = m.counters().get("C1");
        assertThat(List.of(c.active(), c.interrupted(), c.called(), c.idle(), c.unavailable(), c.horizon()))
                .containsExactly(us(14), us(6), us(2), us(8), 0L, us(30));
        assertThat(m.counters().get("never-staffed").utilizationPercent()).isNull();
        assertThat(m.counters().get("never-staffed").unavailable()).isEqualTo(us(30));
        assertThat(m.establishment().utilizationPercent()).isEqualByComparingTo("46.666667");
        assertThat(m.establishment().horizonUtilizationPercent()).isEqualByComparingTo("23.333333");
        assertThat(m.establishment().unavailablePercent()).isEqualByComparingTo("50.000000");
        assertThat(m.waits().get("all").physical().n()).isEqualTo(2);
        var waiting = m.visits().stream().filter(v -> v.id().equals("waiting")).findFirst().orElseThrow();
        assertThat(waiting.physicalWait()).isEqualTo(us(15));
        assertThat(waiting.eligibleWait()).isEqualTo(us(6));
        assertThat(m.waits().get("all").unserved().max()).isEqualTo(us(11));
        assertThat(m.waits().get("all").outstanding().n()).isZero();
        assertThat(m.outcomes()).containsEntry("completed", 2L).containsEntry("withdrawn", 1L);
    }

    @Test
    void multipleEpisodesAndAttemptsPreserveOneFirstStartAndOneCompletion() {
        var scenario = scenario(145, List.of(visit("holder", new Response(10, 0L, null)),
                        visit("returning", new Response(1, null, 5L), new Response(2, 0L, null))),
                List.of(event(1, 0, ARRIVE, "holder"), event(2, 0, CHECK_IN, "holder"),
                        event(3, 1, ARRIVE, "returning"), event(4, 1, CHECK_IN, "returning"),
                        event(5, 5, ABSENT, "returning"), event(6, 7, RETURN, "returning")));
        var m = calculate(scenario, ARRIVAL_AWARE_FAIR);
        var v = m.visits().stream().filter(row -> row.id().equals("returning")).findFirst().orElseThrow();
        assertThat(v.physicalWait()).isEqualTo(us(134));
        assertThat(v.eligibleWait()).isEqualTo(us(7));
        assertThat(v.callToStart()).isZero();
        assertThat(m.attempts()).filteredOn(a -> a.visit().equals("returning")).extracting(ReplayMetrics.AttemptMetric::disposition)
                .containsExactly("MISSED", "COMPLETED");
        assertThat(m.reservationRecovery()).containsEntry("missedCalls", 1L).containsEntry("verifiedReturns", 2L)
                .containsEntry("spareRecoveryDispatches", 1L).containsEntry("recoveryServiceCompletions", 1L);
        assertThat(m.recoveryEpisodes()).singleElement().satisfies(e -> {
            assertThat(e.enteredAt()).isEqualTo(at(135));
            assertThat(e.observedWait()).isZero();
            assertThat(e.unresolved()).isFalse();
        });
        assertThat(m.counts()).containsEntry("completed", 2L).containsEntry("started", 2L);
    }

    @Test
    void observesHalfOpenHorizonWithoutCompletingOrDraining() {
        var scenario = scenario(20, List.of(visit("active", new Response(20, 0L, null)), visit("waiting", new Response(1, 0L, null))),
                List.of(event(1, 0, ARRIVE, "active"), event(2, 0, CHECK_IN, "active"),
                        event(3, 1, ARRIVE, "waiting"), event(4, 1, CHECK_IN, "waiting")));
        var m = calculate(scenario, FIFO);
        assertThat(m.outcomes()).containsOnly(entry("unfinished/IN_SERVICE"), entry("unfinished/WAITING"));
        assertThat(m.counts()).containsEntry("completed", 0L).containsEntry("unfinished", 2L).containsEntry("neverStarted", 1L);
        assertThat(m.waits().get("all").physical().n()).isEqualTo(1);
        assertThat(m.waits().get("all").outstanding().max()).isEqualTo(us(19));
        assertThat(m.counters().get("C1").active()).isEqualTo(us(20));
    }

    @Test
    void comparesAllScenariosAndChecksBypassTotalsAgainstRecordedEffects() throws IOException {
        for (String id : ReplaySuite.SCENARIOS) {
            var fixture = fixture(id);
            for (Policy policy : Policy.values()) {
                var result = new ReplayEngine().run(fixture, policy);
                var m = ReplayMetrics.calculate(fixture, result);
                assertThat(m.outcomes().values().stream().mapToLong(Long::longValue).sum()).isEqualTo(fixture.visits().size());
                var distribution = m.fairness().distribution();
                assertThat(distribution.entrySet().stream().mapToInt(e -> e.getKey() * e.getValue()).sum())
                        .isEqualTo(result.events().stream().filter(e -> e.type() == EventType.FAIRNESS_BYPASS).count());
                if (policy == ARRIVAL_AWARE_FAIR) assertThat(m.fairness().violations()).isZero();
                else assertThat(m.fairness().violations()).isNull();
                if (id.equals("S05")) assertThat(m.outcomes()).containsEntry("admission-rejected", 1L).containsEntry("completed", 8L);
                if (id.equals("S07")) assertThat(m.outcomes()).containsEntry("no-show", 1L).containsEntry("admission-rejected", 1L);
                if (id.equals("S08")) assertThat(m.counts()).containsEntry("unfinished", 3L).containsEntry("neverStarted", 4L);
            }
        }
        var strict = calculate(fixture("S03"), STRICT_PRIORITY);
        assertThat(strict.fairness().maximum()).isEqualTo(5);
        assertThat(strict.fairness().thresholdReached()).isOne();
        var fair = calculate(fixture("S03"), ARRIVAL_AWARE_FAIR);
        assertThat(fair.fairness().maximum()).isEqualTo(2);
        assertThat(fair.fairness().protectedDispatches()).isOne();
    }

    @Test
    void independentFairnessAuditReportsAnObservedThirdBypass() throws IOException {
        var fixture = fixture("S03");
        var strict = new ReplayEngine().run(fixture, STRICT_PRIORITY);
        var faultyFair = new ReplayEngine.Result(strict.version(), strict.scenarioId(), ARRIVAL_AWARE_FAIR,
                strict.origin(), strict.horizon(), strict.events(), strict.visits(), strict.counters());
        var fairness = ReplayMetrics.calculate(fixture, faultyFair).fairness();
        assertThat(fairness.maximum()).isEqualTo(5);
        assertThat(fairness.violations()).isOne();
    }

    @Test
    void sequenceClaimIsPreferredAtCheckInEvenBeforeWindowPreferenceTime() {
        var booking = new ReplayScenario.Reservation("R1", 1, at(-2), at(0), at(20), at(-1), at(25));
        var starting = scenario(30, List.of(visit("holder", new Response(10, 0L, null)),
                        new Visit("booked", "service", "day", booking, false, List.of(new Response(1, 0L, null))),
                        new Visit("priority", "service", "day", null, true, List.of(new Response(1, 0L, null)))),
                List.of(event(1, 0, ARRIVE, "holder"), event(2, 0, CHECK_IN, "holder"),
                        event(3, 1, ARRIVE, "booked"), event(4, 1, CHECK_IN, "booked"),
                        event(5, 2, ARRIVE, "priority"), event(6, 2, CHECK_IN, "priority")));
        var sequence = new ReplayScenario(1, "hand", "synthetic", ZoneOffset.UTC, ORIGIN, at(30), null,
                starting.services(), List.of(new Session("day", at(0), at(30), at(30), at(30),
                        List.of(new ServiceMode("service", SEQUENCE_BASED)))), starting.counters(),
                starting.visits(), starting.events());
        var metrics = calculate(sequence, ARRIVAL_AWARE_FAIR);
        assertThat(metrics.fairness().maximum()).isZero();
        assertThat(metrics.fairness().episodes()).isOne();
        assertThat(metrics.waits().get("origin/reservation").physical().p90()).isEqualTo(us(10));
    }

    @Test
    void reportSerializationAndComparisonsHandleZeroAndReverseExecution(@TempDir Path directory) throws IOException {
        assertThat(ReplayReports.change(5L, 0L)).isNull();
        assertThat(ReplayReports.change(null, 2L)).isNull();
        assertThat(ReplayReports.change(1L, 2L)).isEqualByComparingTo("-50");
        assertThat(ReplayReports.difference(new BigDecimal("42.5"), new BigDecimal("40"))).isEqualByComparingTo("2.5");
        Path forward = directory.resolve("forward");
        Path reverse = directory.resolve("reverse");
        ReplayReports.write(forward, false);
        ReplayReports.write(reverse, true);
        try (var files = Files.list(forward)) {
            var all = files.toList();
            assertThat(all).hasSize(29);
            for (Path file : all) assertThat(Files.mismatch(file, reverse.resolve(file.getFileName()))).isEqualTo(-1);
        }
        assertThat(Files.readString(forward.resolve("report.md"))).contains("S08", "statistical significance", "N/A");
    }

    private static java.util.Map.Entry<String, Long> entry(String key) { return java.util.Map.entry(key, 1L); }

    private static ReplayScenario fixture(String id) throws IOException {
        try (var in = ReplaySuite.fixture(id)) { return ReplayJson.read(in); }
    }

    private static Metrics calculate(ReplayScenario scenario, Policy policy) {
        return ReplayMetrics.calculate(scenario, new ReplayEngine().run(scenario, policy));
    }

    private static long us(long seconds) { return seconds * 1_000_000; }
    private static Instant at(long seconds) { return ORIGIN.plusSeconds(seconds); }
    private static ExternalEvent event(long ordinal, long second, ReplayScenario.Action action, String id) {
        return new ExternalEvent(ordinal, at(second), action, id);
    }
    private static Visit visit(String id, Response... responses) {
        return new Visit(id, "service", "day", null, false, List.of(responses));
    }
    private static ReplayScenario scenario(long horizon, List<Visit> visits, List<ExternalEvent> events) {
        var session = new Session("day", at(0), at(horizon), at(horizon), at(horizon),
                List.of(new ServiceMode("service", TIME_WINDOW_BASED)));
        var counters = List.of(new Counter("C1", List.of("service"), List.of(new Staffing("day", at(0), at(horizon)))),
                new Counter("never-staffed", List.of("service"), List.of(new Staffing("day", at(horizon + 1), at(horizon + 2)))));
        return new ReplayScenario(1, "hand", "synthetic", ZoneOffset.UTC, ORIGIN, at(horizon), null,
                List.of(new Service("service")), List.of(session), counters, visits, events);
    }
}
