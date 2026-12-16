package io.queuenexus.booking;

import static io.queuenexus.shared.BinaryUuid.bytes;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class WindowFixture {
    private final JdbcTemplate jdbc;

    public WindowFixture(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // Called inside synthetic bootstrap's coordinated transaction.
    public void seed(UUID establishment, java.time.ZoneId zone, Instant now) {
        LocalDate today = now.atZone(zone).toLocalDate();
        for (int day = 0; day < 7; day++) {
            LocalDate date = today.plusDays(day);
            seedSession(establishment, date, zone, 9, 13);
            seedSession(establishment, date, zone, 16, 19);
        }
    }

    private void seedSession(UUID est, LocalDate date, java.time.ZoneId zone, int startHour, int endHour) {
        Instant start = date.atTime(LocalTime.of(startHour, 0)).atZone(zone).toInstant();
        Instant end = date.atTime(LocalTime.of(endHour, 0)).atZone(zone).toInstant();
        byte[] estId = bytes(est);
        byte[] session = bytes(UUID.randomUUID());
        int inserted = jdbc.update("""
                INSERT INTO operating_session (id,est_id,business_date,zone,open_at,scheduled_end_at,grace_support_until)
                VALUES (?,?,?,?,?,?,?) ON DUPLICATE KEY UPDATE id=id
                """, session, estId, date, zone.getId(), Timestamp.from(start), Timestamp.from(end), Timestamp.from(end));
        if (inserted == 0 || !Boolean.TRUE.equals(jdbc.queryForObject(
                "SELECT EXISTS(SELECT 1 FROM operating_session WHERE id=?)", Boolean.class, session))) {
            return;
        }
        jdbc.update("""
                INSERT INTO staffed_interval (id,session_id,counter_id,starts_at,ends_at,est_id)
                SELECT UUID_TO_BIN(UUID()),?,id,?,?,est_id FROM counter
                WHERE est_id=? AND code IN ('C1','C2')
                """, session, Timestamp.from(start), Timestamp.from(end), estId);
        record Service(byte[] id, int minutes, int counters) { }
        var services = jdbc.query("""
                SELECT s.id,s.duration_minutes,COUNT(DISTINCT cap.counter_id)
                FROM service s JOIN counter_service cap ON cap.service_id=s.id AND cap.est_id=s.est_id
                JOIN staffed_interval i ON i.counter_id=cap.counter_id AND i.session_id=?
                WHERE s.est_id=? AND s.code IN ('REGISTRATION','COLLECTION') AND s.enabled
                GROUP BY s.id,s.duration_minutes
                """, (rs,row) -> new Service(rs.getBytes(1), rs.getInt(2), rs.getInt(3)), session, estId);
        for (Service service : services) {
            byte[] config = bytes(UUID.randomUUID());
            jdbc.update("""
                    INSERT INTO session_service (id,session_id,service_id,mode,duration_minutes,est_id,arrival_window_minutes)
                    VALUES (?,?,?,'TIME_WINDOW_BASED',?,?,30)
                    """, config, session, service.id(), service.minutes(), estId);
            for (Instant slot = start; !slot.plus(40, ChronoUnit.MINUTES).isAfter(end);
                    slot = slot.plus(30, ChronoUnit.MINUTES)) {
                jdbc.update("""
                        INSERT INTO booking_inventory (id,session_service_id,slot_start,slot_end,booking_cutoff,claim_deadline,unit_cap,est_id)
                        VALUES (?,?,?,?,?,?,?,?)
                        """, bytes(UUID.randomUUID()), config, Timestamp.from(slot),
                        Timestamp.from(slot.plus(30, ChronoUnit.MINUTES)), Timestamp.from(slot.minus(10, ChronoUnit.MINUTES)),
                        Timestamp.from(slot.plus(40, ChronoUnit.MINUTES)), service.counters() * (18 / service.minutes()), estId);
            }
        }
    }
}
