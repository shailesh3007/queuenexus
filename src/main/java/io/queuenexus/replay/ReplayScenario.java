package io.queuenexus.replay;

import io.queuenexus.policy.DispatchPolicy;
import io.queuenexus.policy.DispatchPolicy.BookingMode;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Versioned fixed workload. All instants are UTC and all durations are whole seconds. */
public record ReplayScenario(int version, String scenarioId, String establishmentId, ZoneId zone,
                             Instant origin, Instant horizon, Long seed, List<Service> services,
                             List<Session> sessions, List<Counter> counters, List<Visit> visits,
                             List<ExternalEvent> events) {
    public enum Policy { FIFO, STRICT_PRIORITY, ARRIVAL_AWARE_FAIR }
    public enum Action {
        ARRIVE, CHECK_IN, VERIFY_EARLY, ADMIT_LATE, ABSENT, RETURN, WITHDRAW,
        PAUSE, CLOSE, OPEN, RESUME, REQUEUE, ABORT, FINALIZE
    }
    public record Service(String id) { }
    public record ServiceMode(String serviceId, BookingMode mode) { }
    public record Session(String id, Instant opens, Instant ordinaryCutoff, Instant lateCutoff, Instant closes,
                          List<ServiceMode> modes) {
        public Session { modes = List.copyOf(modes); }
    }
    public record Staffing(String sessionId, Instant starts, Instant ends) { }
    public record Counter(String id, List<String> services, List<Staffing> staffing) {
        public Counter {
            services = List.copyOf(services);
            staffing = List.copyOf(staffing);
        }
    }
    /** A fixed confirmed entitlement, possibly carried into the observation period. */
    public record Reservation(String id, long bookingSequence, Instant confirmedAt, Instant earlyFrom,
                              Instant preferenceFrom, Instant bookingCutoff, Instant claimDeadline) { }
    /** The last response rule repeats for later attempts. Null start delay represents no response. */
    public record Response(long serviceSeconds, Long startDelaySeconds, Long missedReturnSeconds) { }
    public record Visit(String id, String serviceId, String sessionId, Reservation reservation,
                        boolean priority, List<Response> responses) {
        public Visit { responses = List.copyOf(responses); }
    }
    public record ExternalEvent(Long ordinal, Instant at, Action action, String targetId) { }

    public ReplayScenario {
        require(version == 1, "Unsupported replay fixture version");
        id(scenarioId);
        id(establishmentId);
        require(zone != null && time(origin).isBefore(time(horizon)), "Invalid observation horizon or establishment zone");
        services = List.copyOf(services);
        sessions = List.copyOf(sessions);
        counters = List.copyOf(counters);
        visits = List.copyOf(visits);
        events = List.copyOf(events);
        var knownServices = index(services, Service::id);
        var knownSessions = index(sessions, Session::id);
        var knownCounters = index(counters, Counter::id);
        var knownVisits = index(visits, Visit::id);
        require(!services.isEmpty() && !sessions.isEmpty() && !counters.isEmpty(), "The topology must have services, sessions and counters");

        for (Session session : sessions) {
            Instant opens = time(session.opens());
            Instant closes = time(session.closes());
            require(opens.isBefore(closes) && between(time(session.ordinaryCutoff()), opens, closes)
                    && between(time(session.lateCutoff()), opens, closes), "Invalid session boundaries: " + session.id());
            var modes = index(session.modes(), ServiceMode::serviceId);
            require(!modes.isEmpty() && knownServices.keySet().containsAll(modes.keySet())
                    && modes.values().stream().allMatch(mode -> mode.mode() != null), "Invalid service modes: " + session.id());
        }
        for (Counter counter : counters) {
            require(!counter.services().isEmpty() && !counter.staffing().isEmpty()
                    && knownServices.keySet().containsAll(counter.services())
                    && new HashSet<>(counter.services()).size() == counter.services().size(), "Invalid counter compatibility: " + counter.id());
            for (Staffing interval : counter.staffing()) {
                require(knownSessions.containsKey(interval.sessionId()) && time(interval.starts()).isBefore(time(interval.ends())),
                        "Invalid staffed interval: " + counter.id());
            }
            Map<String, Instant> previousEnd = new HashMap<>();
            for (Staffing interval : counter.staffing().stream().sorted(Comparator.comparing(Staffing::starts)).toList()) {
                Instant previous = previousEnd.put(interval.sessionId(), interval.ends());
                require(previous == null || !interval.starts().isBefore(previous), "Overlapping staffed intervals: " + counter.id());
            }
        }
        var reservations = new HashSet<String>();
        var bookingSequences = new HashSet<Long>();
        for (Visit visit : visits) {
            Session session = knownSessions.get(visit.sessionId());
            require(session != null && session.modes().stream().anyMatch(mode -> mode.serviceId().equals(visit.serviceId())),
                    "Invalid visit service/session: " + visit.id());
            require(!visit.responses().isEmpty(), "A visit requires at least one response rule: " + visit.id());
            for (Response response : visit.responses()) {
                require(response.serviceSeconds() > 0 && response.serviceSeconds() <= Integer.MAX_VALUE
                        && delay(response.startDelaySeconds()) && delay(response.missedReturnSeconds())
                        && (response.missedReturnSeconds() == null || response.startDelaySeconds() == null
                            || response.startDelaySeconds() >= DispatchPolicy.CALL_GRACE_SECONDS),
                        "Invalid response durations: " + visit.id());
            }
            var reservation = visit.reservation();
            if (reservation != null) {
                var mode = session.modes().stream().filter(item -> item.serviceId().equals(visit.serviceId())).findFirst().orElseThrow();
                require(reservations.add(id(reservation.id())) && reservation.bookingSequence() > 0
                        && bookingSequences.add(reservation.bookingSequence())
                        && time(reservation.confirmedAt()).isBefore(time(reservation.bookingCutoff()))
                        && reservation.confirmedAt().isBefore(session.closes())
                        && !time(reservation.earlyFrom()).isBefore(session.opens())
                        && !time(reservation.preferenceFrom()).isBefore(reservation.earlyFrom())
                        && !reservation.bookingCutoff().isAfter(reservation.preferenceFrom())
                        && reservation.preferenceFrom().isBefore(time(reservation.claimDeadline()))
                        && (mode.mode() != BookingMode.SEQUENCE_BASED
                            || (!reservation.bookingCutoff().isAfter(session.opens())
                                && !reservation.claimDeadline().isAfter(session.closes()))),
                        "Invalid reservation terms: " + visit.id());
            }
        }
        var ordinals = new HashSet<Long>();
        var arrivals = new HashMap<String, ExternalEvent>();
        for (ExternalEvent event : events) {
            require(event.ordinal() != null && event.ordinal() >= 0 && ordinals.add(event.ordinal()) && event.action() != null
                    && between(time(event.at()), origin, horizon), "Invalid external event: " + event.ordinal());
            boolean targetExists = switch (event.action()) {
                case PAUSE, CLOSE, OPEN, RESUME, REQUEUE, ABORT -> knownCounters.containsKey(event.targetId());
                case FINALIZE -> knownSessions.containsKey(event.targetId());
                case ARRIVE -> knownVisits.containsKey(event.targetId()) && arrivals.putIfAbsent(event.targetId(), event) == null;
                case VERIFY_EARLY, ADMIT_LATE -> knownVisits.containsKey(event.targetId())
                        && knownVisits.get(event.targetId()).reservation() != null;
                default -> knownVisits.containsKey(event.targetId());
            };
            require(targetExists, "Invalid or repeated event target at ordinal " + event.ordinal());
        }
        var chronology = Comparator.comparing(ExternalEvent::at).thenComparingLong(ExternalEvent::ordinal);
        for (ExternalEvent event : events) {
            switch (event.action()) {
                case CHECK_IN, VERIFY_EARLY, ADMIT_LATE -> {
                    var arrival = arrivals.get(event.targetId());
                    require(arrival != null && chronology.compare(arrival, event) < 0,
                            "Admission requires an earlier physical arrival at ordinal " + event.ordinal());
                }
                default -> { }
            }
        }
    }

    static boolean between(Instant value, Instant lower, Instant upper) {
        return !value.isBefore(lower) && !value.isAfter(upper);
    }

    static <T> Map<String, T> index(List<T> items, Function<T, String> key) {
        return items.stream().collect(Collectors.toUnmodifiableMap(item -> id(key.apply(item)), Function.identity(),
                (first, second) -> { throw new IllegalArgumentException("Duplicate fixture identity: " + key.apply(first)); }));
    }

    private static String id(String value) {
        require(value != null && value.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,63}"), "Invalid fixture identifier");
        return value;
    }

    private static Instant time(Instant instant) {
        require(instant != null && instant.getNano() % 1000 == 0
                && !instant.isAfter(Instant.MAX.minusSeconds(Integer.MAX_VALUE + 3600L)),
                "Replay requires a microsecond-resolution instant with room to schedule responses");
        return instant;
    }

    private static boolean delay(Long seconds) {
        return seconds == null || (seconds >= 0 && seconds <= Integer.MAX_VALUE);
    }

    static void require(boolean condition, String message) {
        if (!condition) throw new IllegalArgumentException(message);
    }
}
