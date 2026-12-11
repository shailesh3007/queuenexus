package io.queuenexus.replay;

import static io.queuenexus.replay.ReplayEngine.EventType.*;

import io.queuenexus.policy.DispatchPolicy.BookingMode;
import io.queuenexus.policy.DispatchPolicy.Reason;
import io.queuenexus.replay.ReplayEngine.Event;
import io.queuenexus.replay.ReplayEngine.Outcome;
import io.queuenexus.replay.ReplayEngine.Result;
import io.queuenexus.replay.ReplayScenario.Visit;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** An independent reconstruction of observed, half-open intervals and committed selections. */
public final class ReplayMetrics {
    public static final int SCHEMA = 1;

    public record Stats(int n, BigDecimal mean, BigDecimal median, Long p90, Long max) { }
    public record Waits(Stats physical, Stats eligible, Stats callToStart, Stats unserved, Stats outstanding) { }
    public record Rate(long numerator, long denominator, BigDecimal percent) { }
    public record CounterTime(long active, long interrupted, long called, long idle, long unavailable,
                              long idleCompatible, long effective, long horizon, BigDecimal utilizationPercent,
                              BigDecimal horizonUtilizationPercent, BigDecimal unavailablePercent) { }
    public record Fairness(boolean enforced, int episodes, Map<Integer, Integer> distribution, int maximum,
                           int thresholdReached, int protectedDispatches, Integer violations) { }
    public record VisitMetric(String id, String service, String origin, boolean priority, Outcome state, String disposition,
                              boolean arrived, boolean admitted, boolean started, boolean completed, Reason firstReason,
                              boolean recoveryParticipant, Long physicalWait, Long eligibleWait, Long callToStart,
                              Long unservedWait, Long outstandingWait, boolean quotaConsumed, boolean quotaReleased) { }
    public record AttemptMetric(String attempt, String visit, String counter, Reason reason, Instant calledAt,
                                Instant startedAt, Instant endedAt, String disposition, String recoveryUse) { }
    public record RecoveryEpisode(String visit, long eligibilityEpisode, String kind, Instant enteredAt,
                                  Instant endedAt, String disposition, boolean unresolved, long observedWait) { }
    public record Metrics(int schema, String scenario, String policy, Instant origin, Instant horizon,
                          long observationMicros, Map<String, Long> outcomes, Map<String, Long> counts,
                          Rate completedOffered, Rate completedAdmitted, BigDecimal completionsPerHour,
                          Map<String, Waits> waits, Fairness fairness, Map<String, CounterTime> counters,
                          CounterTime establishment, Map<String, Long> reservationRecovery, Stats recoveryWait,
                          List<RecoveryEpisode> recoveryEpisodes, List<VisitMetric> visits, List<AttemptMetric> attempts) { }

    private ReplayMetrics() { }

    public static Metrics calculate(ReplayScenario scenario, Result result) {
        if (!scenario.scenarioId().equals(result.scenarioId()) || scenario.version() != result.version()
                || !scenario.origin().equals(result.origin()) || !scenario.horizon().equals(result.horizon())) {
            throw new IllegalArgumentException("Replay and fixture identities differ");
        }
        return new Ledger(scenario, result).calculate();
    }

    static Stats stats(List<Long> values) {
        var sorted = values.stream().sorted().toList();
        int n = sorted.size();
        if (n == 0) return new Stats(0, null, null, null, null);
        var sum = sorted.stream().map(BigDecimal::valueOf).reduce(BigDecimal.ZERO, BigDecimal::add);
        var median = BigDecimal.valueOf(sorted.get((n - 1) / 2)).add(BigDecimal.valueOf(sorted.get(n / 2)))
                .divide(BigDecimal.valueOf(2));
        return new Stats(n, sum.divide(BigDecimal.valueOf(n), 3, RoundingMode.HALF_UP), median,
                sorted.get((int) ((9L * n + 9) / 10 - 1)), sorted.getLast());
    }

    private static long micros(Instant from, Instant to) {
        var duration = Duration.between(from, to);
        return Math.addExact(Math.multiplyExact(duration.getSeconds(), 1_000_000L), duration.getNano() / 1_000);
    }

    private static BigDecimal ratio(long numerator, long denominator, long scale) {
        return denominator == 0 ? null : BigDecimal.valueOf(numerator).multiply(BigDecimal.valueOf(scale))
                .divide(BigDecimal.valueOf(denominator), 6, RoundingMode.HALF_UP);
    }

    private static final class Episode {
        final long number;
        final Instant entered;
        final String kind;
        int bypasses;
        boolean ordinary;
        boolean displaced;
        Instant ended;
        String disposition;

        Episode(long number, Instant entered, String kind) {
            this.number = number;
            this.entered = entered;
            this.kind = kind;
        }
    }

    private static final class Customer {
        final Visit fixture;
        final List<Episode> episodes = new ArrayList<>();
        Instant arrival, firstStart, terminal, claim;
        Reason firstReason;
        Long callToStart;
        long eligibleWait;
        boolean admitted, rejected, waiting, recoveryEligible, earlyClaim;
        Instant preferenceAt;
        Episode current;

        Customer(Visit fixture) { this.fixture = fixture; }
    }

    private static final class Attempt {
        final Event call;
        Instant start, end;
        String state = "CALLED";
        Attempt(Event call) { this.call = call; }
        AttemptMetric metric() {
            return new AttemptMetric(call.attemptId(), call.visitId(), call.counterId(), call.decisionReason(),
                    call.at(), start, end, state, field(call, "recovery"));
        }
    }

    private static final class Counter {
        final ReplayScenario.Counter fixture;
        final long[] time = new long[6];
        boolean open = true;
        Attempt active;

        Counter(ReplayScenario.Counter fixture) { this.fixture = fixture; }

        CounterTime metric() { return counterTime(time); }
    }

    private static CounterTime counterTime(long[] t) {
        long effective = t[0] + t[1] + t[2] + t[3];
        long total = effective + t[4];
        return new CounterTime(t[0], t[1], t[2], t[3], t[4], t[5], effective, total,
                ratio(t[0], effective, 100), ratio(t[0], total, 100), ratio(t[4], total, 100));
    }

    private static final class Ledger {
        final ReplayScenario scenario;
        final Result result;
        final Map<String, Customer> customers = new TreeMap<>();
        final Map<String, Counter> counters = new TreeMap<>();
        final Map<String, ReplayScenario.Session> sessions;
        final Map<String, Attempt> attempts = new TreeMap<>();
        final Map<String, Long> recovery = new TreeMap<>();
        final List<Attempt> orderedAttempts = new ArrayList<>();
        final boolean enforced;
        Instant confirmedThrough;
        int protectedCalls;

        Ledger(ReplayScenario scenario, Result result) {
            this.scenario = scenario;
            this.result = result;
            enforced = result.policy() == ReplayScenario.Policy.ARRIVAL_AWARE_FAIR;
            sessions = ReplayScenario.index(scenario.sessions(), ReplayScenario.Session::id);
            scenario.visits().forEach(v -> customers.put(v.id(), new Customer(v)));
            scenario.counters().forEach(c -> counters.put(c.id(), new Counter(c)));
            confirmedThrough = scenario.origin();
        }

        Metrics calculate() {
            for (Event event : result.events()) {
                if (event.at().isBefore(confirmedThrough) || !event.at().isBefore(scenario.horizon())) {
                    throw new IllegalArgumentException("Event outside the ordered observation interval");
                }
                accountUntil(event.at());
                update(event);
            }
            accountUntil(scenario.horizon());
            var visits = result.visits().stream().map(this::visitMetric).toList();
            var groups = new TreeMap<String, List<VisitMetric>>();
            groups.put("all", visits);
            groups.put("fixed-ordinary", visits.stream().filter(v -> !v.priority() && v.origin().equals("walk-in")).toList());
            for (VisitMetric v : visits) {
                group(groups, "origin/" + v.origin(), v);
                group(groups, "service/" + v.service(), v);
                group(groups, "priority/" + v.priority(), v);
                group(groups, "first-reason/" + (v.firstReason() == null ? "never-started" : v.firstReason()), v);
                group(groups, "recovery/" + v.recoveryParticipant(), v);
            }
            var waits = new TreeMap<String, Waits>();
            groups.forEach((key, group) -> waits.put(key, waits(group)));
            var outcomes = new TreeMap<String, Long>();
            visits.forEach(v -> count(outcomes, v.disposition()));
            long completed = visits.stream().filter(VisitMetric::completed).count();
            long admitted = visits.stream().filter(VisitMetric::admitted).count();
            long horizon = micros(scenario.origin(), scenario.horizon());
            var counts = new TreeMap<String, Long>();
            counts.put("offered", (long) visits.size());
            counts.put("arrived", visits.stream().filter(VisitMetric::arrived).count());
            counts.put("admitted", admitted);
            counts.put("started", visits.stream().filter(VisitMetric::started).count());
            counts.put("completed", completed);
            counts.put("neverStarted", visits.stream().filter(v -> !v.started()).count());
            counts.put("arrivedUnserved", visits.stream().filter(v -> v.arrived() && !v.started()).count());
            counts.put("unfinished", visits.stream().filter(v -> v.disposition().startsWith("unfinished/")).count());
            counts.put("unfinishedStarted", visits.stream().filter(v -> v.started() && v.disposition().startsWith("unfinished/")).count());
            counts.put("noShows", outcomes.getOrDefault("no-show", 0L));
            var times = new TreeMap<String, CounterTime>();
            var combined = new long[6];
            counters.forEach((id, counter) -> {
                var time = counter.metric();
                if (time.horizon() != horizon) throw new IllegalStateException("Counter time did not conserve the horizon");
                times.put(id, time);
                for (int i = 0; i < combined.length; i++) combined[i] += counter.time[i];
            });
            for (String key : List.of("verifiedReturns", "lateAdmissions", "earlyServiceStarts", "recoveryServiceStarts",
                    "missedCalls", "reservationPreferenceDispatches", "earlyAssignments", "preferentialRecoveryDispatches",
                    "spareRecoveryDispatches", "recoveryServiceCompletions")) recovery.putIfAbsent(key, 0L);
            var episodes = customers.values().stream().flatMap(c -> c.episodes.stream()
                    .filter(e -> !e.kind.equals("ORDINARY")).map(e -> recoveryEpisode(c, e))).toList();
            recovery.put("recoveryEpisodes", (long) episodes.size());
            recovery.put("unresolvedRecoveryEpisodes", episodes.stream().filter(RecoveryEpisode::unresolved).count());
            recovery.put("recoveryVisits", visits.stream().filter(VisitMetric::recoveryParticipant).count());
            recovery.put("missedRecoveryEpisodes", episodes.stream().filter(e -> e.kind().equals("MISSED")).count());
            recovery.put("lateRecoveryEpisodes", episodes.stream().filter(e -> e.kind().equals("LATE")).count());
            recovery.put("unfinishedRecoveryVisits", visits.stream().filter(v -> v.recoveryParticipant()
                    && v.disposition().startsWith("unfinished/")).count());
            recovery.put("confirmedReservations", result.visits().stream().filter(ReplayEngine.VisitResult::quotaConsumed).count());
            recovery.put("expiredReservations", result.visits().stream().filter(ReplayEngine.VisitResult::reservationExpired).count());
            recovery.put("claimedReservations", customers.values().stream().filter(c -> c.claim != null).count());
            recovery.put("onTimeArrivals", customers.values().stream().filter(Ledger::onTime).count());
            recovery.put("quotaReleased", result.visits().stream().filter(ReplayEngine.VisitResult::quotaReleased).count());
            return new Metrics(SCHEMA, scenario.scenarioId(), result.policy().name(), scenario.origin(), scenario.horizon(),
                    horizon, outcomes, counts, new Rate(completed, visits.size(), ratio(completed, visits.size(), 100)),
                    new Rate(completed, admitted, ratio(completed, admitted, 100)), ratio(completed, horizon, 3_600_000_000L),
                    waits, fairness(), times, counterTime(combined), recovery,
                    stats(episodes.stream().map(RecoveryEpisode::observedWait).toList()), episodes, visits,
                    orderedAttempts.stream().map(Attempt::metric).toList());
        }

        void accountUntil(Instant end) {
            long elapsed = micros(confirmedThrough, end);
            if (elapsed == 0) return;
            for (Counter c : counters.values()) {
                boolean compatibleWaiting = c.open && customers.values().stream().anyMatch(v ->
                        v.waiting && compatible(c, v, confirmedThrough));
                boolean staffed = c.fixture.staffing().stream().anyMatch(s ->
                        !confirmedThrough.isBefore(s.starts()) && confirmedThrough.isBefore(s.ends()));
                int state = c.active == null ? (c.open && (staffed || compatibleWaiting) ? 3 : 4)
                        : switch (c.active.state) {
                            case "STARTED", "RESUMED" -> 0;
                            case "INTERRUPTED" -> 1;
                            case "CALLED" -> 2;
                            default -> throw new IllegalStateException("Terminal attempt still occupies a counter");
                        };
                c.time[state] += elapsed;
                if (state == 3 && compatibleWaiting) c.time[5] += elapsed;
            }
            for (Customer c : customers.values()) {
                if (c.waiting && c.firstStart == null && counters.values().stream()
                        .anyMatch(counter -> counter.open && (counter.active == null || !counter.active.state.equals("INTERRUPTED"))
                                && compatible(counter, c, confirmedThrough))) c.eligibleWait += elapsed;
            }
            confirmedThrough = end;
        }

        boolean compatible(Counter counter, Customer customer, Instant at) {
            var visit = customer.fixture;
            var session = sessions.get(visit.sessionId());
            return counter.fixture.services().contains(visit.serviceId()) && counter.fixture.staffing().stream()
                    .anyMatch(s -> s.sessionId().equals(session.id()) && !at.isBefore(s.starts())
                            && (at.isBefore(s.ends()) || (!at.isBefore(session.closes()) && !s.ends().isBefore(session.closes()))));
        }

        void update(Event e) {
            var c = customers.get(e.visitId() == null ? "" : e.visitId());
            switch (e.type()) {
                case ARRIVED -> c.arrival = e.at();
                case CHECKED_IN, RETURNED, LATE_ADMITTED -> {
                    String kind = field(e, "category");
                    c.current = new Episode(Long.parseLong(field(e, "episode")), e.at(), kind);
                    c.episodes.add(c.current);
                    c.admitted = true;
                    c.waiting = true;
                    c.recoveryEligible = !kind.equals("ORDINARY");
                    if (e.type() == CHECKED_IN && c.fixture.reservation() != null) {
                        c.claim = e.at();
                        var mode = sessions.get(c.fixture.sessionId()).modes().stream()
                                .filter(service -> service.serviceId().equals(c.fixture.serviceId()))
                                .findFirst().orElseThrow().mode();
                        c.preferenceAt = c.fixture.reservation().preferenceFrom();
                        if (mode == BookingMode.SEQUENCE_BASED
                                || e.at().isAfter(c.preferenceAt)) c.preferenceAt = e.at();
                    }
                    if (e.type() == RETURNED && !c.earlyClaim) c.preferenceAt = null;
                    c.current.ordinary = ordinary(c, e.at());
                    if (e.type() == RETURNED) count(recovery, "verifiedReturns");
                    if (e.type() == LATE_ADMITTED) count(recovery, "lateAdmissions");
                }
                case ABSENT, WITHDRAWN -> {
                    c.waiting = false;
                    closeRecovery(c, e.at(), e.type().name());
                    if (e.type() == WITHDRAWN) c.terminal = e.at();
                }
                case REJECTED -> {
                    if (c != null && (e.details().contains("CHECK_IN") || e.details().contains("ADMIT_LATE"))) {
                        c.rejected = true;
                    }
                }
                case COUNTER_CHANGED -> counters.get(e.counterId()).open = e.details().getLast().equals("OPEN");
                case CALLED -> call(e, c);
                case STARTED -> {
                    var a = attempts.get(e.attemptId());
                    a.start = e.at();
                    a.state = "STARTED";
                    if (c.firstStart == null) {
                        c.firstStart = e.at();
                        c.firstReason = a.call.decisionReason();
                        c.callToStart = micros(a.call.at(), e.at());
                    }
                    if (a.call.decisionReason() == Reason.EARLY_SERVICE_AVAILABLE_CAPACITY) count(recovery, "earlyServiceStarts");
                    String use = field(a.call, "recovery");
                    if ("PREFERENTIAL".equals(use) || "SPARE".equals(use)) count(recovery, "recoveryServiceStarts");
                    closeRecovery(c, e.at(), "STARTED");
                }
                case INTERRUPTED, RESUMED -> attempts.get(e.attemptId()).state = e.type().name();
                case RELEASED, MISSED, COMPLETED, ABORTED -> {
                    var a = attempts.get(e.attemptId());
                    a.state = e.type().name();
                    a.end = e.at();
                    counters.get(e.counterId()).active = null;
                    c.waiting = e.type() == RELEASED;
                    if (c.waiting && ordinary(c, e.at())) c.current.ordinary = true;
                    if (!c.waiting) closeRecovery(c, e.at(), e.type().name());
                    if (e.type() == MISSED) count(recovery, "missedCalls");
                    if (e.type() == COMPLETED || e.type() == ABORTED) c.terminal = e.at();
                    String use = field(a.call, "recovery");
                    if (e.type() == COMPLETED && ("PREFERENTIAL".equals(use) || "SPARE".equals(use))) {
                        count(recovery, "recoveryServiceCompletions");
                    }
                }
                default -> { }
            }
        }

        void call(Event e, Customer selected) {
            var counter = counters.get(e.counterId());
            var reason = e.decisionReason();
            var use = field(e, "recovery");
            boolean preferred = reason == Reason.VERIFIED_PRIORITY || reason == Reason.RESERVATION_PREFERENCE
                    || "PREFERENTIAL".equals(use);
            for (Customer waiting : customers.values()) {
                if (waiting == selected || !waiting.waiting || !compatible(counter, waiting, e.at())) continue;
                var episode = waiting.current;
                if (episode.bypasses >= 2 && enforced && (reason != Reason.FAIRNESS_PROTECTION
                        || episode.number < selected.current.number)) episode.displaced = true;
                if (preferred && episode.number < selected.current.number && ordinary(waiting, e.at())) {
                    episode.ordinary = true;
                    episode.bypasses++;
                }
            }
            if (selected.current.bypasses >= 2 && enforced && reason == Reason.FAIRNESS_PROTECTION) protectedCalls++;
            if (reason == Reason.RESERVATION_PREFERENCE) count(recovery, "reservationPreferenceDispatches");
            if (reason == Reason.EARLY_SERVICE_AVAILABLE_CAPACITY) {
                selected.earlyClaim = true;
                count(recovery, "earlyAssignments");
            }
            if ("PREFERENTIAL".equals(use)) count(recovery, "preferentialRecoveryDispatches");
            if ("SPARE".equals(use)) count(recovery, "spareRecoveryDispatches");
            selected.waiting = false;
            selected.recoveryEligible = false;
            var attempt = new Attempt(e);
            attempts.put(e.attemptId(), attempt);
            orderedAttempts.add(attempt);
            counter.active = attempt;
        }

        boolean ordinary(Customer c, Instant at) {
            return !c.fixture.priority() && !c.recoveryEligible
                    && (c.preferenceAt == null || at.isBefore(c.preferenceAt));
        }

        static boolean onTime(Customer c) {
            var booking = c.fixture.reservation();
            return booking != null && c.arrival != null && !c.arrival.isBefore(booking.preferenceFrom())
                    && c.arrival.isBefore(booking.claimDeadline());
        }

        Fairness fairness() {
            var distribution = new TreeMap<Integer, Integer>();
            var episodes = customers.values().stream().flatMap(c -> c.episodes.stream()).filter(e -> e.ordinary).toList();
            for (Episode ep : episodes) distribution.merge(ep.bypasses, 1, Integer::sum);
            return new Fairness(enforced, episodes.size(), distribution, distribution.isEmpty() ? 0 : distribution.lastKey(),
                    (int) episodes.stream().filter(e -> e.bypasses >= 2).count(), protectedCalls,
                    enforced ? (int) episodes.stream().filter(e -> e.displaced || e.bypasses > 2).count() : null);
        }

        VisitMetric visitMetric(ReplayEngine.VisitResult v) {
            var c = customers.get(v.visitId());
            boolean outstanding = switch (v.outcome()) {
                case WAITING, ABSENT, MISSED, CALLED, IN_SERVICE, INTERRUPTED -> true;
                default -> false;
            };
            String disposition = outstanding ? "unfinished/" + v.outcome() : switch (v.outcome()) {
                case COMPLETED, ABORTED -> v.outcome().name().toLowerCase(java.util.Locale.ROOT);
                case WITHDRAWN -> !c.admitted && v.quotaConsumed() && !v.reservationExpired() ? "cancelled" : "withdrawn";
                default -> c.arrival == null ? (v.quotaConsumed() && v.reservationExpired() ? "no-show" : "not-arrived")
                        : c.rejected ? "admission-rejected" : v.reservationExpired() ? "expired-unadmitted" : "arrived-unadmitted";
            };
            Long unserved = c.arrival != null && c.firstStart == null
                    ? micros(c.arrival, c.terminal == null ? scenario.horizon() : c.terminal) : null;
            if (!java.util.Objects.equals(c.arrival, v.arrivedAt()) || !java.util.Objects.equals(c.firstStart, v.firstStartedAt())) {
                throw new IllegalStateException("Canonical event and visit timestamps differ: " + v.visitId());
            }
            return new VisitMetric(v.visitId(), v.serviceId(), v.reservationId() == null ? "walk-in" : "reservation",
                    v.priority(), v.outcome(), disposition, c.arrival != null, c.admitted, c.firstStart != null,
                    v.outcome() == Outcome.COMPLETED, c.firstReason, c.episodes.stream().anyMatch(e -> !e.kind.equals("ORDINARY")),
                    c.firstStart == null ? null : micros(c.arrival, c.firstStart),
                    c.firstStart == null ? null : c.eligibleWait, c.callToStart, unserved, outstanding ? unserved : null,
                    v.quotaConsumed(), v.quotaReleased());
        }

        RecoveryEpisode recoveryEpisode(Customer c, Episode e) {
            Instant end = e.ended == null ? scenario.horizon() : e.ended;
            return new RecoveryEpisode(c.fixture.id(), e.number, e.kind, e.entered, end,
                    e.ended == null ? "HORIZON" : e.disposition, e.ended == null, micros(e.entered, end));
        }
    }

    private static void closeRecovery(Customer customer, Instant at, String reason) {
        if (customer.current != null && !customer.current.kind.equals("ORDINARY") && customer.current.ended == null) {
            customer.current.ended = at;
            customer.current.disposition = reason;
        }
    }

    private static void count(Map<String, Long> map, String name) {
        map.merge(name, 1L, Long::sum);
    }

    private static void group(Map<String, List<VisitMetric>> groups, String key, VisitMetric v) {
        groups.computeIfAbsent(key, ignored -> new ArrayList<>()).add(v);
    }

    private static Waits waits(List<VisitMetric> visits) {
        return new Waits(sample(visits, VisitMetric::physicalWait), sample(visits, VisitMetric::eligibleWait),
                sample(visits, VisitMetric::callToStart), sample(visits, VisitMetric::unservedWait),
                sample(visits, VisitMetric::outstandingWait));
    }

    private static Stats sample(List<VisitMetric> visits, java.util.function.Function<VisitMetric, Long> get) {
        return stats(visits.stream().map(get).filter(java.util.Objects::nonNull).toList());
    }

    private static String field(Event e, String name) {
        String prefix = name + "=";
        return e.details().stream().filter(s -> s.startsWith(prefix)).map(s -> s.substring(prefix.length()))
                .findFirst().orElse(null);
    }
}
