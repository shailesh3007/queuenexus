package io.queuenexus.replay;

import static io.queuenexus.policy.DispatchPolicy.CALL_GRACE_SECONDS;
import static java.util.Comparator.comparing;
import static java.util.Comparator.comparingLong;

import io.queuenexus.policy.DispatchPolicy;
import io.queuenexus.policy.DispatchPolicy.BookingMode;
import io.queuenexus.policy.DispatchPolicy.Candidate;
import io.queuenexus.policy.DispatchPolicy.Decision;
import io.queuenexus.policy.DispatchPolicy.OrderKey;
import io.queuenexus.policy.DispatchPolicy.Reason;
import io.queuenexus.policy.Recovery;
import io.queuenexus.replay.ReplayScenario.Action;
import io.queuenexus.replay.ReplayScenario.Counter;
import io.queuenexus.replay.ReplayScenario.ExternalEvent;
import io.queuenexus.replay.ReplayScenario.Policy;
import io.queuenexus.replay.ReplayScenario.Session;
import io.queuenexus.replay.ReplayScenario.Visit;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.PriorityQueue;
import java.util.TreeMap;
import java.util.UUID;

/** Single-threaded simulation over immutable fixtures and a per-run virtual clock. */
public final class ReplayEngine {
    public enum Outcome { EXPECTED, PRESENT, WAITING, ABSENT, CALLED, MISSED, IN_SERVICE, INTERRUPTED, COMPLETED, WITHDRAWN, ABORTED }
    public enum Operation { OPEN, PAUSED, CLOSED }
    public enum Phase { COMPLETION, BOUNDARY, EXPIRY, CUSTOMER, ELIGIBILITY, DISPATCH, RECORDING }
    public enum EventType {
        CONFIRMED, RESERVATION_EXPIRED, SESSION_OPENED, SESSION_CLOSING, SESSION_FINALIZED, STAFFING_CHANGED,
        ARRIVED, CHECKED_IN, EARLY_VERIFIED, LATE_ADMITTED, ABSENT, RETURNED, WITHDRAWN,
        COUNTER_CHANGED, INTERRUPTED, RESUMED, RELEASED, ABORTED,
        MISSED, PREFERENCE_ACTIVATED, FAIRNESS_BYPASS, FAIRNESS_ARCHIVED, RECOVERY_CHANGED,
        CALLED, STARTED, COMPLETED, REJECTED
    }
    public record Event(long id, Instant at, Phase phase, EventType type, Long inputOrdinal,
                        String visitId, String serviceId, String counterId, String attemptId,
                        String sessionId, Reason decisionReason, List<String> details) {
        public Event { details = List.copyOf(details); }
    }
    public record VisitResult(String visitId, String serviceId, String sessionId, String reservationId,
                              boolean priority, Outcome outcome, boolean reservationExpired,
                              boolean quotaConsumed, boolean quotaReleased,
                              Instant arrivedAt, Instant firstStartedAt, Instant completedAt,
                              int attempts, long episode, int observedBypasses, Recovery.Kind recovery) { }
    public record CounterResult(String counterId, Operation operation, String occupancy, String attemptId) { }
    public record Result(int version, String scenarioId, Policy policy, Instant origin, Instant horizon,
                         List<Event> events, List<VisitResult> visits, List<CounterResult> counters) {
        public Result {
            events = List.copyOf(events);
            visits = List.copyOf(visits);
            counters = List.copyOf(counters);
        }
    }

    public Result run(ReplayScenario scenario, Policy policy) {
        return new Run(Objects.requireNonNull(scenario), Objects.requireNonNull(policy)).execute();
    }

    private enum Internal {
        COMPLETE(Phase.COMPLETION), BOUNDARY(Phase.BOUNDARY), EXPIRY(Phase.EXPIRY),
        CUSTOMER(Phase.CUSTOMER), ELIGIBILITY(Phase.ELIGIBILITY);
        final Phase phase;
        Internal(Phase phase) { this.phase = phase; }
    }
    private record Scheduled(Instant at, Phase phase, Long inputOrdinal, long sequence, Runnable apply) { }

    private static final class Customer {
        final Visit visit;
        final UUID ticket;
        final DispatchPolicy.ServiceSession terms;
        Outcome outcome = Outcome.EXPECTED;
        Instant arrived;
        Instant started;
        Instant completed;
        OrderKey age;
        OrderKey priority;
        OrderKey verifiedEarly;
        DispatchPolicy.Reservation reservation;
        Recovery.Kind recovery;
        long queue;
        int tally;
        int observed;
        int attempts;
        boolean archived;
        boolean confirmed;
        boolean expired;
        boolean quotaReleased;
        boolean initialClaim;
        boolean veryEarlyClaim;
        boolean lateAdmitted;
        boolean missedUsed;

        Customer(Visit visit, BookingMode mode) {
            this.visit = visit;
            this.ticket = key("visit", visit.id());
            terms = new DispatchPolicy.ServiceSession(key("service", visit.serviceId()), key("session", visit.sessionId()), mode);
        }

        ReplayScenario.Response response() {
            return visit.responses().get(Math.min(attempts - 1, visit.responses().size() - 1));
        }

        VisitResult result() {
            return new VisitResult(visit.id(), visit.serviceId(), visit.sessionId(),
                    visit.reservation() == null ? null : visit.reservation().id(), visit.priority(), outcome, expired, confirmed, quotaReleased,
                    arrived, started, completed, attempts, age == null ? 0 : age.sequence(), observed, recovery);
        }
    }

    private static final class Station {
        final Counter counter;
        Operation operation = Operation.OPEN;
        Attempt assignment;

        Station(Counter counter) { this.counter = counter; }

        CounterResult result() {
            return new CounterResult(counter.id(), operation, assignment == null ? "IDLE" : assignment.customer.outcome.name(),
                    assignment == null ? null : assignment.id);
        }
    }

    private static final class Attempt {
        final Customer customer;
        final String id;
        final Instant cutoff;
        Instant completes;
        Duration remaining;

        Attempt(Customer customer, Instant cutoff) {
            this.customer = customer;
            id = customer.visit.id() + "/" + ++customer.attempts;
            this.cutoff = cutoff;
        }
    }

    private static UUID key(String scope, String identity) {
        return UUID.nameUUIDFromBytes((scope + "/" + identity).getBytes(StandardCharsets.US_ASCII));
    }

    private static final class Run {
        private static final Comparator<Station> COUNTER_ORDER = DispatchPolicy.counterOrder(
                station -> station.counter.services().size(), station -> station.counter.id());

        final ReplayScenario scenario;
        final Policy mode;
        final DispatchPolicy policy = new DispatchPolicy();
        final Map<String, Customer> customers = new TreeMap<>();
        final Map<String, Station> stations = new TreeMap<>();
        final Map<String, Session> sessions;
        final Map<String, Boolean> finalized = new HashMap<>();
        final Map<String, Recovery.State> recovery = new TreeMap<>();
        final PriorityQueue<Scheduled> queue = new PriorityQueue<>(comparing(Scheduled::at)
                .thenComparing(Scheduled::phase)
                .thenComparing(Scheduled::inputOrdinal, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparingLong(Scheduled::sequence));
        final List<Event> records = new ArrayList<>();
        final List<Event> pending = new ArrayList<>();
        Instant now;
        Phase phase;
        Long inputOrdinal;
        long nextTask;
        long nextAge;
        long nextQueue;

        Run(ReplayScenario scenario, Policy mode) {
            this.scenario = scenario;
            this.mode = mode;
            now = scenario.origin();
            sessions = new TreeMap<>(ReplayScenario.index(scenario.sessions(), Session::id));
            scenario.services().forEach(service -> recovery.put(service.id(), Recovery.State.INITIAL));
            scenario.counters().forEach(counter -> stations.put(counter.id(), new Station(counter)));
            for (Visit visit : scenario.visits()) {
                var serviceMode = sessions.get(visit.sessionId()).modes().stream()
                        .filter(item -> item.serviceId().equals(visit.serviceId())).findFirst().orElseThrow();
                customers.put(visit.id(), new Customer(visit, serviceMode.mode()));
            }
        }

        Result execute() {
            seed();
            while (!queue.isEmpty()) {
                now = queue.element().at();
                while (!queue.isEmpty() && queue.element().at().equals(now)) {
                    var task = queue.remove();
                    phase = task.phase();
                    inputOrdinal = task.inputOrdinal();
                    task.apply().run();
                }
                inputOrdinal = null;
                phase = Phase.ELIGIBILITY;
                projectRecovery();
                phase = Phase.DISPATCH;
                stations.values().stream().sorted(COUNTER_ORDER).forEach(this::dispatch);
                phase = Phase.RECORDING;
                records.addAll(pending);
                pending.clear();
            }
            return new Result(scenario.version(), scenario.scenarioId(), mode, scenario.origin(), scenario.horizon(),
                    records, customers.values().stream().map(Customer::result).toList(),
                    stations.values().stream().map(Station::result).toList());
        }

        void seed() {
            schedule(now, Internal.BOUNDARY, () -> { });
            sessions.values().forEach(session -> {
                schedule(session.opens(), Internal.BOUNDARY, () -> sessionEvent(EventType.SESSION_OPENED, session));
                schedule(session.closes(), Internal.BOUNDARY, () -> sessionEvent(EventType.SESSION_CLOSING, session));
                schedule(session.ordinaryCutoff(), Internal.BOUNDARY, () -> { });
                schedule(session.lateCutoff(), Internal.BOUNDARY, () -> { });
            });
            stations.values().forEach(station -> station.counter.staffing().stream()
                    .sorted(comparing(ReplayScenario.Staffing::starts).thenComparing(ReplayScenario.Staffing::ends)
                            .thenComparing(ReplayScenario.Staffing::sessionId))
                    .forEach(interval -> {
                        schedule(interval.starts(), Internal.BOUNDARY, () -> log(EventType.STAFFING_CHANGED, null, station, null,
                                interval.sessionId(), "START"));
                        schedule(interval.ends(), Internal.BOUNDARY, () -> log(EventType.STAFFING_CHANGED, null, station, null,
                                interval.sessionId(), "END"));
                    }));
            customers.values().forEach(customer -> {
                var booking = customer.visit.reservation();
                if (booking == null) return;
                if (booking.confirmedAt().isBefore(now)) customer.confirmed = true;
                else schedule(booking.confirmedAt(), Internal.BOUNDARY, () -> {
                    customer.confirmed = true;
                    log(EventType.CONFIRMED, customer, null, null, null, booking.id());
                });
                if (booking.claimDeadline().isBefore(now)) {
                    customer.expired = true;
                    customer.quotaReleased = true;
                }
                else schedule(booking.claimDeadline(), Internal.EXPIRY, () -> {
                    if (customer.confirmed && !customer.initialClaim && customer.outcome != Outcome.WITHDRAWN) {
                        customer.expired = true;
                        customer.quotaReleased = true;
                        log(EventType.RESERVATION_EXPIRED, customer, null, null, null, booking.id(), "quotaReleased=1");
                    }
                });
            });
            for (ExternalEvent event : scenario.events()) {
                Phase eventPhase = switch (event.action()) {
                    case PAUSE, CLOSE, OPEN, RESUME, REQUEUE, ABORT, FINALIZE -> Phase.BOUNDARY;
                    default -> Phase.CUSTOMER;
                };
                if (event.at().isBefore(scenario.horizon())) {
                    queue.add(new Scheduled(event.at(), eventPhase, event.ordinal(), 0, () -> external(event)));
                }
            }
        }

        void schedule(Instant at, Internal kind, Runnable apply) {
            if (phase == null && at.isBefore(now)) return;
            if (at.isBefore(now) || (phase != null && at.equals(now) && kind.phase.compareTo(phase) <= 0)) {
                throw new IllegalStateException("Replay event attempted to re-enter a completed phase");
            }
            if (at.isBefore(scenario.horizon())) queue.add(new Scheduled(at, kind.phase, null, ++nextTask, apply));
        }

        void external(ExternalEvent event) {
            switch (event.action()) {
                case PAUSE, CLOSE, OPEN, RESUME, REQUEUE, ABORT -> counterEvent(stations.get(event.targetId()), event.action());
                case FINALIZE -> finalizeSession(sessions.get(event.targetId()));
                default -> customerEvent(customers.get(event.targetId()), event.action());
            }
        }

        void customerEvent(Customer customer, Action action) {
            switch (action) {
                case ARRIVE -> {
                    if (customer.outcome == Outcome.EXPECTED) {
                        customer.arrived = now;
                        customer.outcome = Outcome.PRESENT;
                        log(EventType.ARRIVED, customer, null, null, null);
                    } else reject(customer, null, action);
                }
                case CHECK_IN, VERIFY_EARLY, ADMIT_LATE -> admit(customer, action);
                case ABSENT -> {
                    if (customer.outcome == Outcome.WAITING) {
                        customer.outcome = Outcome.ABSENT;
                        log(EventType.ABSENT, customer, null, null, null);
                    } else reject(customer, null, action);
                }
                case RETURN -> returnToQueue(customer);
                case WITHDRAW -> {
                    if (List.of(Outcome.EXPECTED, Outcome.PRESENT, Outcome.WAITING, Outcome.ABSENT, Outcome.MISSED)
                            .contains(customer.outcome)) {
                        boolean release = customer.confirmed && !customer.initialClaim && !customer.quotaReleased;
                        customer.quotaReleased |= release;
                        customer.outcome = Outcome.WITHDRAWN;
                        customer.recovery = null;
                        log(EventType.WITHDRAWN, customer, null, null, null, "quotaReleased=" + (release ? 1 : 0));
                    } else reject(customer, null, action);
                }
                default -> throw new IllegalStateException("Expected a visit action");
            }
        }

        void admit(Customer customer, Action action) {
            var session = sessions.get(customer.visit.sessionId());
            if (customer.outcome != Outcome.PRESENT || now.isBefore(session.opens()) || isFinalized(session.id())) {
                reject(customer, null, action);
                return;
            }
            var booking = customer.visit.reservation();
            if (action == Action.ADMIT_LATE && booking != null && customer.expired && !customer.lateAdmitted
                    && now.isBefore(booking.claimDeadline().plus(Recovery.LATE_ADMISSION_LIMIT))
                    && now.isBefore(session.lateCutoff())
                    && stations.values().stream().anyMatch(station -> compatible(station, customer, false))) {
                customer.lateAdmitted = true;
                customer.recovery = Recovery.Kind.LATE;
                activate(customer, EventType.LATE_ADMITTED);
            } else if (action == Action.VERIFY_EARLY && booking != null && customer.confirmed && !customer.expired
                    && customer.terms.mode() == BookingMode.TIME_WINDOW_BASED && now.isBefore(booking.earlyFrom())
                    && customer.verifiedEarly == null) {
                customer.verifiedEarly = new OrderKey(now, ++nextAge);
                log(EventType.EARLY_VERIFIED, customer, null, null, null);
                schedule(booking.earlyFrom(), Internal.ELIGIBILITY, () -> { });
            } else if (action == Action.CHECK_IN && (booking == null ? now.isBefore(session.ordinaryCutoff())
                    : customer.confirmed && !customer.expired && !now.isBefore(booking.earlyFrom()) && now.isBefore(booking.claimDeadline()))) {
                claim(customer, EventType.CHECKED_IN);
            } else reject(customer, null, action);
        }

        void claim(Customer customer, EventType type) {
            activate(customer, type);
            var booking = customer.visit.reservation();
            if (booking == null) return;
            customer.initialClaim = true;
            customer.veryEarlyClaim = now.isBefore(booking.earlyFrom());
            customer.quotaReleased |= customer.veryEarlyClaim;
            if (customer.terms.mode() == BookingMode.SEQUENCE_BASED) {
                customer.reservation = new DispatchPolicy.Reservation(booking.bookingSequence(), true, new OrderKey(now, customer.queue));
            } else {
                customer.reservation = DispatchPolicy.Reservation.windowClaim(booking.bookingSequence(), now,
                        booking.preferenceFrom(), booking.claimDeadline(), customer.queue);
            }
            var preference = customer.reservation.preferenceEntry();
            if (preference != null && preference.enteredAt().isAfter(now)) {
                schedule(preference.enteredAt(), Internal.ELIGIBILITY, () -> {
                    if (customer.outcome == Outcome.WAITING && customer.reservation != null) {
                        log(EventType.PREFERENCE_ACTIVATED, customer, null, null, null);
                    }
                });
            }
        }

        void activate(Customer customer, EventType event) {
            if (customer.queue == 0) customer.queue = ++nextQueue;
            customer.age = new OrderKey(now, ++nextAge);
            customer.tally = 0;
            customer.observed = 0;
            customer.archived = false;
            if (customer.visit.priority() && customer.priority == null) customer.priority = customer.age;
            customer.outcome = Outcome.WAITING;
            log(event, customer, null, null, null, "episode=" + customer.age.sequence(),
                    "category=" + (customer.recovery == null ? "ORDINARY" : customer.recovery.name()));
        }

        void returnToQueue(Customer customer) {
            if (customer.outcome != Outcome.ABSENT && customer.outcome != Outcome.MISSED) {
                reject(customer, null, Action.RETURN);
                return;
            }
            if (customer.outcome == Outcome.MISSED && !customer.missedUsed) customer.recovery = Recovery.Kind.MISSED;
            if (!customer.veryEarlyClaim) customer.reservation = null;
            activate(customer, EventType.RETURNED);
        }

        void finalizeSession(Session session) {
            boolean obligations = customers.values().stream().anyMatch(customer -> customer.visit.sessionId().equals(session.id())
                    && (List.of(Outcome.WAITING, Outcome.ABSENT, Outcome.CALLED, Outcome.MISSED, Outcome.IN_SERVICE,
                               Outcome.INTERRUPTED).contains(customer.outcome)
                        || (customer.confirmed && !customer.expired && !customer.initialClaim && customer.outcome != Outcome.WITHDRAWN
                            && now.isBefore(customer.visit.reservation().claimDeadline()))));
            if (now.isBefore(session.closes()) || isFinalized(session.id()) || obligations) {
                log(EventType.REJECTED, null, null, null, session.id(), Action.FINALIZE.name());
                return;
            }
            finalized.put(session.id(), true);
            sessionEvent(EventType.SESSION_FINALIZED, session);
        }

        boolean isFinalized(String session) {
            return finalized.getOrDefault(session, false);
        }

        void counterEvent(Station station, Action action) {
            Attempt attempt = station.assignment;
            switch (action) {
                case PAUSE, CLOSE, OPEN -> {
                    Operation previous = station.operation;
                    Operation target = switch (action) {
                        case PAUSE -> Operation.PAUSED;
                        case CLOSE -> Operation.CLOSED;
                        default -> Operation.OPEN;
                    };
                    if (previous == target || (previous == Operation.CLOSED && target != Operation.OPEN)) {
                        reject(null, station, action);
                        return;
                    }
                    station.operation = target;
                    log(EventType.COUNTER_CHANGED, null, station, null, null, previous.name(), target.name());
                    if (action == Action.CLOSE && attempt != null) {
                        if (attempt.customer.outcome == Outcome.CALLED) release(station, attempt);
                        else if (attempt.customer.outcome == Outcome.IN_SERVICE) {
                            attempt.remaining = Duration.between(now, attempt.completes);
                            attempt.customer.outcome = Outcome.INTERRUPTED;
                            log(EventType.INTERRUPTED, attempt.customer, station, attempt, null);
                        }
                    }
                }
                case RESUME, REQUEUE, ABORT -> {
                    if (attempt == null || attempt.customer.outcome != Outcome.INTERRUPTED
                            || (action == Action.RESUME && station.operation != Operation.OPEN)) {
                        reject(null, station, action);
                    } else if (action == Action.RESUME) {
                        attempt.customer.outcome = Outcome.IN_SERVICE;
                        log(EventType.RESUMED, attempt.customer, station, attempt, null);
                        planCompletion(station, attempt, attempt.remaining);
                    } else if (action == Action.REQUEUE) release(station, attempt);
                    else {
                        attempt.customer.outcome = Outcome.ABORTED;
                        station.assignment = null;
                        log(EventType.ABORTED, attempt.customer, station, attempt, null);
                    }
                }
                default -> throw new IllegalStateException("Expected a counter action");
            }
        }

        void release(Station station, Attempt attempt) {
            station.assignment = null;
            attempt.customer.outcome = Outcome.WAITING;
            log(EventType.RELEASED, attempt.customer, station, attempt, null, "episode=" + attempt.customer.age.sequence());
        }

        boolean compatible(Station station, Customer customer, boolean closingContinuation) {
            var session = sessions.get(customer.visit.sessionId());
            return station.operation == Operation.OPEN && station.counter.services().contains(customer.visit.serviceId())
                    && !isFinalized(session.id()) && station.counter.staffing().stream().anyMatch(interval ->
                        interval.sessionId().equals(session.id()) && !now.isBefore(interval.starts())
                        && (now.isBefore(interval.ends()) || (closingContinuation && !now.isBefore(session.closes())
                                                               && !interval.ends().isBefore(session.closes()))));
        }

        Candidate candidate(Customer customer, Station station) {
            return new Candidate(customer.ticket, customer.terms, customer.queue, customer.age, customer.age,
                    customer.outcome == Outcome.WAITING, true, compatible(station, customer, true),
                    !isFinalized(customer.visit.sessionId()), false,
                    new DispatchPolicy.Fairness(customer.tally, customer.archived), customer.priority,
                    customer.reservation, customer.recovery);
        }

        Map<UUID, Recovery.Service> projectRecovery() {
            Map<UUID, Recovery.Service> projections = new HashMap<>();
            recovery.replaceAll((service, state) -> {
                boolean operational = stations.values().stream().anyMatch(station -> station.operation == Operation.OPEN
                        && station.counter.services().contains(service));
                boolean absent = false;
                var eligible = EnumSet.noneOf(Recovery.Kind.class);
                var retained = EnumSet.noneOf(Recovery.Kind.class);
                for (Customer customer : customers.values()) {
                    if (customer.recovery == null || !customer.visit.serviceId().equals(service)) continue;
                    if (customer.outcome == Outcome.ABSENT) absent = true;
                    if (customer.outcome != Outcome.WAITING && customer.outcome != Outcome.INTERRUPTED) continue;
                    retained.add(customer.recovery);
                    if (customer.outcome == Outcome.WAITING && stations.values().stream().anyMatch(station -> compatible(station, customer, true))) {
                        eligible.add(customer.recovery);
                    }
                }
                var demand = new Recovery.Demand(operational, eligible, retained, absent);
                var normalized = state.normalize(demand);
                projections.put(key("service", service), new Recovery.Service(normalized, demand));
                recoveryEvent(service, state, normalized);
                return normalized;
            });
            return projections;
        }

        void dispatch(Station station) {
            if (station.operation != Operation.OPEN || station.assignment != null) return;
            var waiting = customers.values().stream().filter(customer -> customer.outcome == Outcome.WAITING).toList();
            var projections = projectRecovery();
            var input = new DispatchPolicy.Input(mode == Policy.FIFO ? DispatchPolicy.Mode.FIFO : DispatchPolicy.Mode.ARRIVAL_AWARE_FAIR,
                    now, true, waiting.stream().map(customer -> candidate(customer, station)).toList(), projections);
            Decision decision = mode == Policy.STRICT_PRIORITY ? policy.selectStrictPriority(input) : policy.select(input);
            if (mode == Policy.ARRIVAL_AWARE_FAIR) {
                for (long episode : decision.archives()) {
                    var customer = episode(waiting, episode);
                    customer.archived = true;
                    log(EventType.FAIRNESS_ARCHIVED, customer, station, null, null, "tally=" + customer.tally);
                }
            }
            if (decision.ticketId() == null) {
                var early = customers.values().stream().filter(customer -> customer.verifiedEarly != null
                        && customer.outcome == Outcome.PRESENT && !customer.expired && compatible(station, customer, false)).toList();
                var opportunities = early.stream().map(customer -> new DispatchPolicy.EarlyOpportunity(customer.ticket,
                        customer.verifiedEarly, customer.visit.reservation().earlyFrom())).toList();
                policy.selectEarly(input, opportunities).ifPresent(selected -> {
                    var customer = early.stream().filter(item -> item.ticket.equals(selected.reservationId())).findFirst().orElseThrow();
                    claim(customer, EventType.CHECKED_IN);
                    call(station, customer, Reason.EARLY_SERVICE_AVAILABLE_CAPACITY);
                });
                return;
            }
            var customer = waiting.stream().filter(item -> item.ticket.equals(decision.ticketId())).findFirst().orElseThrow();
            for (var bypass : decision.bypasses()) {
                var skipped = episode(waiting, bypass.episodeSequence());
                skipped.observed++;
                if (mode == Policy.ARRIVAL_AWARE_FAIR) skipped.tally = bypass.after();
                log(EventType.FAIRNESS_BYPASS, skipped, station, null, null, "episode=" + skipped.age.sequence(),
                        "observed=" + skipped.observed, "tally=" + skipped.tally,
                        "protected=" + (skipped.tally == DispatchPolicy.BYPASS_LIMIT));
            }
            var use = decision.recoveryUse();
            var service = projections.get(customer.terms.serviceId());
            if (mode != Policy.FIFO) {
                var before = service.state();
                var after = service.afterDispatch(decision);
                recovery.put(customer.visit.serviceId(), after);
                recoveryEvent(customer.visit.serviceId(), before, after);
            }
            if (use != null && use.kind() == Recovery.Kind.MISSED) customer.missedUsed = true;
            customer.recovery = null;
            call(station, customer, decision.reason(), use == null ? "recovery=NONE"
                    : "recovery=" + (use.preferential() ? "PREFERENTIAL" : "SPARE"));
            projectRecovery();
        }

        Customer episode(List<Customer> customers, long sequence) {
            return customers.stream().filter(item -> item.age.sequence() == sequence).findFirst().orElseThrow();
        }

        void call(Station station, Customer customer, Reason reason, String... additional) {
            var attempt = new Attempt(customer, now.plusSeconds(CALL_GRACE_SECONDS));
            station.assignment = attempt;
            customer.outcome = Outcome.CALLED;
            var detail = new ArrayList<>(List.of("startBefore=" + attempt.cutoff));
            detail.addAll(List.of(additional));
            pending.add(new Event(records.size() + pending.size() + 1L, now, phase, EventType.CALLED, inputOrdinal,
                    customer.visit.id(), customer.visit.serviceId(), station.counter.id(), attempt.id,
                    customer.visit.sessionId(), reason, detail));
            schedule(attempt.cutoff, Internal.EXPIRY, () -> miss(station, attempt));
            Long delay = customer.response().startDelaySeconds();
            if (delay == null || delay >= CALL_GRACE_SECONDS) return;
            if (delay == 0) start(station, attempt);
            else schedule(now.plusSeconds(delay), Internal.CUSTOMER, () -> start(station, attempt));
        }

        void start(Station station, Attempt attempt) {
            if (station.assignment != attempt || attempt.customer.outcome != Outcome.CALLED
                    || !now.isBefore(attempt.cutoff) || station.operation == Operation.CLOSED) return;
            Customer customer = attempt.customer;
            customer.outcome = Outcome.IN_SERVICE;
            if (customer.started == null) customer.started = now;
            log(EventType.STARTED, customer, station, attempt, null);
            planCompletion(station, attempt, Duration.ofSeconds(customer.response().serviceSeconds()));
        }

        void miss(Station station, Attempt attempt) {
            if (station.assignment != attempt || attempt.customer.outcome != Outcome.CALLED) return;
            station.assignment = null;
            Customer customer = attempt.customer;
            customer.outcome = Outcome.MISSED;
            log(EventType.MISSED, customer, station, attempt, null);
            Long delay = customer.response().missedReturnSeconds();
            int missedAttempt = customer.attempts;
            if (delay != null) schedule(now.plusSeconds(delay), Internal.CUSTOMER, () -> {
                if (customer.outcome == Outcome.MISSED && customer.attempts == missedAttempt) {
                    returnToQueue(customer);
                }
            });
        }

        void planCompletion(Station station, Attempt attempt, Duration duration) {
            Instant expected = now.plus(duration);
            attempt.completes = expected;
            schedule(expected, Internal.COMPLETE, () -> {
                var customer = attempt.customer;
                if (station.assignment != attempt || customer.outcome != Outcome.IN_SERVICE
                        || !expected.equals(attempt.completes)) return;
                customer.outcome = Outcome.COMPLETED;
                customer.completed = now;
                station.assignment = null;
                log(EventType.COMPLETED, customer, station, attempt, null);
            });
        }

        void recoveryEvent(String service, Recovery.State before, Recovery.State after) {
            if (before.equals(after)) return;
            pending.add(new Event(records.size() + pending.size() + 1L, now, phase, EventType.RECOVERY_CHANGED, inputOrdinal,
                    null, service, null, null, null, null, List.of("missed=" + after.missed(), "late=" + after.late(),
                    "gateOpen=" + after.gateOpen(), "frozen=" + after.frozen())));
        }

        void sessionEvent(EventType type, Session session) {
            log(type, null, null, null, session.id());
        }

        void reject(Customer customer, Station station, Action action) {
            log(EventType.REJECTED, customer, station, null, null, action.name());
        }

        void log(EventType type, Customer customer, Station station, Attempt attempt, String session, String... details) {
            pending.add(new Event(records.size() + pending.size() + 1L, now, phase, type, inputOrdinal,
                    customer == null ? null : customer.visit.id(), customer == null ? null : customer.visit.serviceId(),
                    station == null ? null : station.counter.id(), attempt == null ? null : attempt.id,
                    customer == null ? session : customer.visit.sessionId(), null, List.of(details)));
        }
    }
}
