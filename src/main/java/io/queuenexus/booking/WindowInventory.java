package io.queuenexus.booking;

import static io.queuenexus.shared.BinaryUuid.bytes;
import static io.queuenexus.shared.BinaryUuid.fromBytes;

import io.queuenexus.policy.DispatchPolicy.BookingMode;
import io.queuenexus.shared.BusinessProblem;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class WindowInventory {
    public record Establishment(UUID id, ZoneId zone) { }
    public record Calendar(LocalDate firstDate, LocalDate lastDate, String zone) { }

    public Calendar calendar(Establishment est, Instant now) {
        LocalDate today = now.atZone(est.zone()).toLocalDate();
        return new Calendar(today, today.plusDays(horizon - 1L), est.zone().getId());
    }

    public record CatalogService(String code, String label) { }
    public record Session(UUID id, LocalDate date, Instant opensAt, Instant scheduledEndAt, String mode,
                          boolean capacityReduced) { }
    public record Option(UUID inventoryId, Instant start, Instant end, Instant cutoff, Instant deadline) { }
    public record Window(UUID id, UUID session, UUID service, String serviceCode, LocalDate date, Instant start,
                         Instant end, Instant cutoff, Instant deadline, int cap, int used, int duration,
                         boolean enabled, boolean suspended, Instant opensAt, Instant scheduledEnd,
                         Instant graceUntil, int percentage, BookingMode mode) {
        Option option() { return new Option(id, start, end, cutoff, deadline); }
    }

    private static final String OPTIONS = """
            SELECT i.id,os.id,s.id,s.code,os.business_date,i.slot_start,i.slot_end,
                   IF(ss.mode='SEQUENCE_BASED',COALESCE(ss.sequence_booking_cutoff,os.open_at-INTERVAL 10 MINUTE),i.booking_cutoff),
                   IF(ss.mode='SEQUENCE_BASED',COALESCE(ss.sequence_admission_cutoff,os.scheduled_end_at-INTERVAL 15 MINUTE),i.claim_deadline),
                   i.unit_cap,i.used_units,ss.duration_minutes,s.enabled,(i.suspended OR os.phase IN ('CLOSING','FINALIZED')),
                   os.open_at,os.scheduled_end_at,os.grace_support_until,os.reservation_percent,ss.mode
            FROM booking_inventory i JOIN session_service ss ON ss.id=i.session_service_id
              JOIN operating_session os ON os.id=ss.session_id JOIN service s ON s.id=ss.service_id
            WHERE os.est_id=? AND s.est_id=os.est_id
              AND (ss.mode='TIME_WINDOW_BASED' OR (i.slot_start=os.open_at AND i.slot_end=os.scheduled_end_at))
            """;

    private static final String CAPACITY_REDUCED = """
            EXISTS(SELECT 1 FROM staffed_interval si JOIN counter c ON c.id=si.counter_id
                JOIN counter_service cs ON cs.counter_id=c.id AND cs.est_id=c.est_id
                WHERE si.session_id=os.id AND c.est_id=os.est_id AND cs.service_id=s.id
                  AND c.operational_state<>'OPEN')
            """;

    private final JdbcTemplate jdbc;
    private final String establishmentCode;
    private final int horizon;

    public WindowInventory(JdbcTemplate jdbc,
            @Value("${QUEUENEXUS_ESTABLISHMENT_CODE:demo}") String establishmentCode,
            @Value("${queuenexus.booking.horizon-days:7}") int horizon) {
        if (horizon < 1 || horizon > 365) {
            throw new IllegalArgumentException("Booking horizon must be between one and 365 days");
        }
        this.jdbc = jdbc;
        this.establishmentCode = establishmentCode;
        this.horizon = horizon;
    }

    public Establishment establishment() {
        return jdbc.query("SELECT id,zone FROM establishment WHERE code=?", (rs,row) ->
                new Establishment(fromBytes(rs.getBytes(1)), ZoneId.of(rs.getString(2))), establishmentCode)
                .stream().findFirst().orElseThrow(BusinessProblem::missing);
    }

    public List<CatalogService> services(Establishment est) {
        return jdbc.query("SELECT code,label FROM service WHERE est_id=? AND enabled ORDER BY code",
                (rs,row) -> new CatalogService(rs.getString(1), rs.getString(2)), bytes(est.id()));
    }

    public List<Session> sessions(Establishment est, String service, LocalDate date, Instant now) {
        requireHorizon(est, date, now);
        if (services(est).stream().noneMatch(s -> s.code().equals(service))) {
            throw BusinessProblem.missing();
        }
        return jdbc.query("""
                SELECT os.id,os.business_date,os.open_at,os.scheduled_end_at,ss.mode,
                """ + CAPACITY_REDUCED + """
                FROM operating_session os JOIN session_service ss ON ss.session_id=os.id
                JOIN service s ON s.id=ss.service_id AND s.est_id=os.est_id
                WHERE os.est_id=? AND os.business_date=? AND s.code=? AND s.enabled
                  AND os.phase NOT IN ('CLOSING','FINALIZED') AND os.scheduled_end_at>?
                ORDER BY os.open_at
                """, (rs,row) -> new Session(fromBytes(rs.getBytes(1)), rs.getObject(2, LocalDate.class),
                rs.getTimestamp(3).toInstant(), rs.getTimestamp(4).toInstant(), rs.getString(5), rs.getBoolean(6)),
                bytes(est.id()), date, service, Timestamp.from(now));
    }

    public boolean capacityReduced(UUID establishment, UUID session, UUID service) {
        return Boolean.TRUE.equals(jdbc.queryForObject("SELECT " + CAPACITY_REDUCED + """
                FROM operating_session os JOIN session_service ss ON ss.session_id=os.id
                JOIN service s ON s.id=ss.service_id AND s.est_id=os.est_id
                WHERE os.est_id=? AND os.id=? AND s.id=?
                """, Boolean.class, bytes(establishment), bytes(session), bytes(service)));
    }

    public List<Option> availability(Establishment est, UUID session, String service, LocalDate date, Instant now) {
        requireHorizon(est, date, now);
        List<Window> windows = windows(" AND os.id=? AND s.code=? AND os.business_date=? ORDER BY i.slot_start",
                bytes(est.id()), bytes(session), service, date);
        if (windows.isEmpty()) {
            throw BusinessProblem.missing();
        }
        return bookableOptions(est, windows, now);
    }

    List<Option> recoveryAvailability(Establishment est, UUID session, String service, LocalDate date, Instant now) {
        return bookableOptions(est, windows(" AND os.id=? AND s.code=? AND os.business_date=? ORDER BY i.slot_start",
                bytes(est.id()), bytes(session), service, date), now);
    }

    private List<Option> bookableOptions(Establishment est, List<Window> windows, Instant now) {
        return windows.stream().filter(w -> open(w, now) && hasCapacity(est, w)).map(Window::option).toList();
    }

    public Window window(Establishment est, UUID session, UUID inventory, String service) {
        return windows(" AND os.id=? AND i.id=? AND s.code=? FOR UPDATE", bytes(est.id()), bytes(session),
                bytes(inventory), service).stream().findFirst().orElseThrow(BusinessProblem::missing);
    }

    Window preview(Establishment est, UUID session, UUID inventory, String service) {
        return windows(" AND os.id=? AND i.id=? AND s.code=?", bytes(est.id()), bytes(session),
                bytes(inventory), service).stream().findFirst().orElseThrow(BusinessProblem::missing);
    }

    private List<Window> windows(String condition, Object... parameters) {
        return jdbc.query(OPTIONS + condition, (rs,row) -> new Window(fromBytes(rs.getBytes(1)),
                fromBytes(rs.getBytes(2)), fromBytes(rs.getBytes(3)), rs.getString(4),
                rs.getObject(5, LocalDate.class), rs.getTimestamp(6).toInstant(), rs.getTimestamp(7).toInstant(),
                rs.getTimestamp(8).toInstant(), rs.getTimestamp(9).toInstant(), rs.getInt(10),
                rs.getInt(11), rs.getInt(12), rs.getBoolean(13), rs.getBoolean(14),
                rs.getTimestamp(15).toInstant(), rs.getTimestamp(16).toInstant(), rs.getTimestamp(17).toInstant(),
                rs.getInt(18), BookingMode.valueOf(rs.getString(19))), parameters);
    }

    public void requireBookable(Establishment est, Window window, Instant now) {
        requireHorizon(est, window.date(), now);
        if (!open(window, now)) {
            throw BusinessProblem.conflict("BOOKING_WINDOW_CLOSED", "This booking window is closed.");
        }
        if (!hasCapacity(est, window)) {
            throw BusinessProblem.conflict("BOOKING_QUOTA_EXHAUSTED", "This booking window has no remaining quota.");
        }
    }

    private void requireHorizon(Establishment est, LocalDate date, Instant now) {
        LocalDate today = now.atZone(est.zone()).toLocalDate();
        if (date.isBefore(today) || !date.isBefore(today.plusDays(horizon))) {
            throw new BusinessProblem(400, "VALIDATION_FAILED", "The requested date is outside the booking horizon.");
        }
    }

    private static boolean open(Window window, Instant now) {
        return window.enabled() && !window.suspended() && now.isBefore(window.scheduledEnd())
                && now.isBefore(window.cutoff())
                && !window.start().isBefore(window.opensAt()) && !window.end().isAfter(window.scheduledEnd())
                && !window.deadline().isAfter(window.graceUntil())
                && (window.mode() == BookingMode.TIME_WINDOW_BASED
                    || (!window.cutoff().isAfter(window.opensAt()) && window.deadline().isAfter(window.opensAt())
                        && !window.deadline().isAfter(window.scheduledEnd())));
    }

    private boolean hasCapacity(Establishment est, Window candidate) {
        if (candidate.used() >= candidate.cap()) {
            return false;
        }
        List<Window> overlapping = windows("""
                AND i.slot_start<? AND i.slot_end>? AND (i.used_units>0 OR i.id=?)
                """, bytes(est.id()), Timestamp.from(candidate.end()), Timestamp.from(candidate.start()),
                bytes(candidate.id()));
        boolean mixed = overlapping.stream().anyMatch(w -> w.mode() != candidate.mode());
        if (mixed) {
            // Do not sell a shared counter minute twice across incompatible session envelopes.
            if (overlapping.stream().anyMatch(w -> !w.session().equals(candidate.session()))) {
                return false;
            }
            return hasMixedCapacity(est, candidate, windows("""
                    AND os.id=? AND (i.used_units>0 OR i.id=?)
                    """, bytes(est.id()), bytes(candidate.session()), bytes(candidate.id())));
        }
        if (overlapping.stream().anyMatch(w -> !w.start().equals(candidate.start()) || !w.end().equals(candidate.end())
                || w.percentage() != candidate.percentage())) {
            return false;
        }
        var budget = new Capacity();
        if (candidate.mode() == BookingMode.SEQUENCE_BASED) {
            sequenceBudgets(est, candidate, budget);
        } else if (!windowBudgets(est, candidate, budget)) {
            return false;
        }
        return budget.place(overlapping, candidate);
    }

    private boolean hasMixedCapacity(Establishment est, Window candidate, List<Window> loads) {
        var sequence = loads.stream().filter(w -> w.mode() == BookingMode.SEQUENCE_BASED).toList();
        var session = new Capacity();
        sequenceBudgets(est, sequence.getFirst(), session);
        record Span(Instant start, Instant end) { }
        var fixed = loads.stream().filter(w -> w.mode() == BookingMode.TIME_WINDOW_BASED)
                .collect(java.util.stream.Collectors.groupingBy(w -> new Span(w.start(), w.end())));
        Instant through = null;
        for (var span : fixed.keySet().stream().sorted(Comparator.comparing(Span::start)
                .thenComparing(Span::end)).toList()) {
            if (through != null && span.start().isBefore(through)) {
                return false;
            }
            through = span.end();
            var group = fixed.get(span);
            var representative = group.stream().filter(w -> w.id().equals(candidate.id())).findFirst()
                    .orElse(group.getFirst());
            var slot = new Capacity();
            if (!windowBudgets(est, representative, slot)) {
                return false;
            }
            var original = new LinkedHashMap<>(slot.remaining);
            if (!slot.place(group, candidate)) {
                return false;
            }
            for (var entry : original.entrySet()) {
                UUID counter = entry.getKey();
                int consumed = entry.getValue() - slot.remaining.get(counter);
                int sessionMinutes = session.remaining.getOrDefault(counter, 0);
                if (consumed > sessionMinutes) {
                    return false;
                }
                session.remaining.put(counter, sessionMinutes - consumed);
            }
        }
        return session.place(sequence, candidate);
    }

    private boolean windowBudgets(Establishment est, Window candidate, Capacity budget) {
        record Capability(UUID counter, UUID service, boolean grace) { }
        List<Capability> capabilities = jdbc.query("""
                SELECT DISTINCT c.id, cap.service_id, interval_row.ends_at>=? AS supports_grace
                FROM staffed_interval interval_row
                JOIN counter c ON c.id=interval_row.counter_id
                JOIN counter_service cap ON cap.counter_id=c.id
                WHERE interval_row.session_id=? AND c.est_id=? AND c.operational_state='OPEN'
                  AND interval_row.starts_at<=? AND interval_row.ends_at>=?
                ORDER BY c.id,cap.service_id
                """, (rs,row) -> new Capability(fromBytes(rs.getBytes(1)), fromBytes(rs.getBytes(2)), rs.getBoolean(3)),
                Timestamp.from(candidate.deadline()), bytes(candidate.session()), bytes(est.id()),
                Timestamp.from(candidate.start()), Timestamp.from(candidate.end()));
        if (capabilities.stream().noneMatch(c -> c.service().equals(candidate.service()) && c.grace())) {
            return false;
        }
        int perCounter = budget(Duration.between(candidate.start(), candidate.end()), candidate.percentage());
        for (Capability capability : capabilities) {
            budget.remaining.put(capability.counter(), perCounter);
            var counters = budget.compatible.computeIfAbsent(capability.service(), ignored -> new ArrayList<>());
            if (!counters.contains(capability.counter())) counters.add(capability.counter());
        }
        return true;
    }

    private static final class Capacity {
        private final Map<UUID, Integer> remaining = new LinkedHashMap<>();
        private final Map<UUID, List<UUID>> compatible = new LinkedHashMap<>();

        boolean place(List<Window> loads, Window requested) {
            Map<UUID, Integer> units = new LinkedHashMap<>();
            Map<UUID, Integer> durations = new LinkedHashMap<>();
            for (Window window : loads) {
                Integer oldDuration = durations.putIfAbsent(window.service(), window.duration());
                if (oldDuration != null && oldDuration != window.duration()) {
                    return false;
                }
                units.merge(window.service(), window.used() + (window.id().equals(requested.id()) ? 1 : 0), Math::addExact);
            }
            if (!compatible.keySet().containsAll(units.keySet())) {
                return false;
            }

            // Fit whole reservations into approved staffed budgets, starting with restricted services.
            List<UUID> ordered = units.keySet().stream().sorted(Comparator
                    .comparingInt((UUID service) -> compatible.get(service).size()).thenComparing(UUID::compareTo)).toList();
            for (UUID service : ordered) {
                int unplaced = units.get(service);
                int duration = durations.get(service);
                for (UUID counter : compatible.get(service)) {
                    int available = remaining.get(counter);
                    int placed = Math.min(unplaced, available / duration);
                    remaining.put(counter, available - placed * duration);
                    unplaced -= placed;
                }
                if (unplaced != 0) {
                    return false;
                }
            }
            return true;
        }
    }

    private void sequenceBudgets(Establishment est, Window candidate, Capacity budget) {
        record Staffed(UUID counter, Instant start, Instant end) { }
        var intervals = jdbc.query("""
                SELECT c.id,GREATEST(i.starts_at,?) AS actual_start,LEAST(i.ends_at,?) AS actual_end
                FROM staffed_interval i JOIN counter c ON c.id=i.counter_id
                WHERE i.session_id=? AND c.est_id=? AND c.operational_state='OPEN' AND i.starts_at<? AND i.ends_at>?
                ORDER BY c.id,actual_start
                """, (rs, row) -> new Staffed(fromBytes(rs.getBytes(1)), rs.getTimestamp(2).toInstant(),
                rs.getTimestamp(3).toInstant()), Timestamp.from(candidate.start()), Timestamp.from(candidate.end()),
                bytes(candidate.session()), bytes(est.id()), Timestamp.from(candidate.end()), Timestamp.from(candidate.start()));
        Map<UUID, Instant> through = new LinkedHashMap<>();
        Map<UUID, Duration> staffed = new LinkedHashMap<>();
        for (Staffed interval : intervals) {
            Instant previous = through.get(interval.counter());
            Instant from = previous != null && interval.start().isBefore(previous) ? previous : interval.start();
            if (from.isBefore(interval.end())) {
                staffed.merge(interval.counter(), Duration.between(from, interval.end()), Duration::plus);
                through.put(interval.counter(), interval.end());
            }
        }
        staffed.forEach((counter, duration) -> budget.remaining.put(counter, budget(duration, candidate.percentage())));
        jdbc.query("SELECT counter_id,service_id FROM counter_service WHERE est_id=? ORDER BY counter_id,service_id",
                rs -> {
                    UUID counter = fromBytes(rs.getBytes(1));
                    UUID service = fromBytes(rs.getBytes(2));
                    if (budget.remaining.containsKey(counter)) {
                        budget.compatible.computeIfAbsent(service, ignored -> new ArrayList<>()).add(counter);
                    }
                }, bytes(est.id()));
    }

    private static int budget(Duration staffed, int percent) {
        return Math.toIntExact(staffed.toMinutes() * percent / 100);
    }

}
