package io.queuenexus.booking;

import static io.queuenexus.shared.BinaryUuid.bytes;
import static io.queuenexus.shared.BinaryUuid.fromBytes;

import io.queuenexus.shared.BusinessProblem;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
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
    public record Session(UUID id, LocalDate date, Instant opensAt, Instant scheduledEndAt, String mode) { }
    public record Option(UUID inventoryId, Instant start, Instant end, Instant cutoff, Instant deadline) { }
    public record Window(UUID id, UUID session, UUID service, String serviceCode, LocalDate date, Instant start,
                         Instant end, Instant cutoff, Instant deadline, int cap, int used, int duration,
                         boolean enabled, boolean suspended, Instant opensAt, Instant scheduledEnd,
                         Instant graceUntil, int percentage) {
        Option option() { return new Option(id, start, end, cutoff, deadline); }
    }

    private static final String OPTIONS = """
            SELECT i.id,os.id,s.id,s.code,os.business_date,i.slot_start,i.slot_end,i.booking_cutoff,
                   i.claim_deadline,i.unit_cap,i.used_units,ss.duration_minutes,s.enabled,i.suspended,
                   os.open_at,os.scheduled_end_at,os.grace_support_until,os.reservation_percent
            FROM booking_inventory i JOIN session_service ss ON ss.id=i.session_service_id
              JOIN operating_session os ON os.id=ss.session_id JOIN service s ON s.id=ss.service_id
            WHERE os.est_id=? AND s.est_id=os.est_id AND ss.mode='TIME_WINDOW_BASED'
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
                SELECT os.id,os.business_date,os.open_at,os.scheduled_end_at,ss.mode
                FROM operating_session os JOIN session_service ss ON ss.session_id=os.id
                JOIN service s ON s.id=ss.service_id AND s.est_id=os.est_id
                WHERE os.est_id=? AND os.business_date=? AND s.code=? AND s.enabled
                  AND ss.mode='TIME_WINDOW_BASED' AND os.scheduled_end_at>?
                ORDER BY os.open_at
                """, (rs,row) -> new Session(fromBytes(rs.getBytes(1)), rs.getObject(2, LocalDate.class),
                rs.getTimestamp(3).toInstant(), rs.getTimestamp(4).toInstant(), rs.getString(5)),
                bytes(est.id()), date, service, Timestamp.from(now));
    }

    public List<Option> availability(Establishment est, UUID session, String service, LocalDate date, Instant now) {
        requireHorizon(est, date, now);
        List<Window> windows = windows(" AND os.id=? AND s.code=? AND os.business_date=? ORDER BY i.slot_start",
                bytes(est.id()), bytes(session), service, date);
        if (windows.isEmpty()) {
            throw BusinessProblem.missing();
        }
        return windows.stream().filter(w -> open(w, now) && hasCapacity(est, w)).map(Window::option).toList();
    }

    public Window window(Establishment est, UUID session, UUID inventory, String service) {
        return windows(" AND os.id=? AND i.id=? AND s.code=? FOR UPDATE", bytes(est.id()), bytes(session),
                bytes(inventory), service).stream().findFirst().orElseThrow(BusinessProblem::missing);
    }

    private List<Window> windows(String condition, Object... parameters) {
        return jdbc.query(OPTIONS + condition, (rs,row) -> new Window(fromBytes(rs.getBytes(1)),
                fromBytes(rs.getBytes(2)), fromBytes(rs.getBytes(3)), rs.getString(4),
                rs.getObject(5, LocalDate.class), rs.getTimestamp(6).toInstant(), rs.getTimestamp(7).toInstant(),
                rs.getTimestamp(8).toInstant(), rs.getTimestamp(9).toInstant(), rs.getInt(10),
                rs.getInt(11), rs.getInt(12), rs.getBoolean(13), rs.getBoolean(14),
                rs.getTimestamp(15).toInstant(), rs.getTimestamp(16).toInstant(), rs.getTimestamp(17).toInstant(),
                rs.getInt(18)), parameters);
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
        return window.enabled() && !window.suspended() && now.isBefore(window.cutoff())
                && !window.start().isBefore(window.opensAt()) && !window.end().isAfter(window.scheduledEnd())
                && !window.deadline().isAfter(window.graceUntil());
    }

    private boolean hasCapacity(Establishment est, Window candidate) {
        if (candidate.used() >= candidate.cap()) {
            return false;
        }
        List<Window> overlapping = windows("""
                AND i.slot_start<? AND i.slot_end>? AND (i.used_units>0 OR i.id=?)
                """, bytes(est.id()), Timestamp.from(candidate.end()), Timestamp.from(candidate.start()),
                bytes(candidate.id()));
        Map<UUID, Integer> units = new LinkedHashMap<>();
        Map<UUID, Integer> durations = new LinkedHashMap<>();
        for (Window window : overlapping) {
            // An unaligned overlapping commitment cannot be conservatively assigned to this slot.
            if (!window.start().equals(candidate.start()) || !window.end().equals(candidate.end())
                    || window.percentage() != candidate.percentage()) {
                return false;
            }
            Integer duration = durations.putIfAbsent(window.service(), window.duration());
            if (duration != null && duration != window.duration()) {
                return false;
            }
            units.merge(window.service(), window.used(), Math::addExact);
        }
        units.merge(candidate.service(), 1, Math::addExact);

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
        int perCounter = Math.toIntExact(java.time.Duration.between(candidate.start(), candidate.end()).toMinutes()
                * candidate.percentage() / 100);
        Map<UUID, Integer> remaining = new LinkedHashMap<>();
        Map<UUID, List<UUID>> compatible = new LinkedHashMap<>();
        for (UUID service : units.keySet()) {
            compatible.put(service, capabilities.stream().filter(c -> c.service().equals(service))
                    .map(Capability::counter).distinct().toList());
        }
        for (Capability capability : capabilities) {
            remaining.put(capability.counter(), perCounter);
        }

        // Fit whole reservations inside each counter budget, starting with restricted services.
        // For the demo's nested compatibility sets this preserves capacity for flexible work.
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
