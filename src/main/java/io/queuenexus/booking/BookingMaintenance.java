package io.queuenexus.booking;

import static io.queuenexus.shared.BinaryUuid.bytes;
import static io.queuenexus.shared.BinaryUuid.fromBytes;

import io.queuenexus.reliability.CommandTransaction;
import io.queuenexus.shared.BusinessProblem;
import java.sql.Timestamp;
import java.time.Clock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

@Configuration(proxyBeanMethods = false)
@EnableScheduling
@ConditionalOnProperty(name = "queuenexus.booking.maintenance-enabled", matchIfMissing = true)
class BookingMaintenance {
    private static final Logger LOG = LoggerFactory.getLogger(BookingMaintenance.class);
    private final WindowInventory inventory;
    private final BookingService bookings;
    private final CommandTransaction commands;
    private final JdbcTemplate jdbc;
    private final Clock clock;

    BookingMaintenance(WindowInventory inventory, BookingService bookings, CommandTransaction commands,
            JdbcTemplate jdbc, Clock clock) {
        this.inventory = inventory;
        this.bookings = bookings;
        this.commands = commands;
        this.jdbc = jdbc;
        this.clock = clock;
    }

    @Scheduled(fixedDelayString = "${queuenexus.booking.maintenance-delay:60000}", initialDelay = 60000)
    void run() {
        try {
            var establishment = inventory.establishment();
            for (var id : jdbc.query("""
                    SELECT id FROM reservation WHERE est_id=? AND status='CONFIRMED' AND claim_deadline<=?
                    ORDER BY claim_deadline,id LIMIT 100
                    """, (rs, row) -> fromBytes(rs.getBytes(1)), bytes(establishment.id()), Timestamp.from(clock.instant()))) {
                bookings.reconcile(establishment, id);
            }
            commands.execute(establishment.id(), now -> {
                jdbc.update("""
                        DELETE d FROM credential_delivery d JOIN operation_outcome o ON o.id=d.outcome_id
                        WHERE o.est_id=? AND (d.expires_at<=? OR o.expires_at<=?)
                        """, bytes(establishment.id()), Timestamp.from(now), Timestamp.from(now));
                jdbc.update("DELETE FROM operation_outcome WHERE est_id=? AND expires_at<=?",
                        bytes(establishment.id()), Timestamp.from(now));
                return null;
            });
        } catch (BusinessProblem failure) {
            if (failure.status() != 404) {
                LOG.warn("Booking maintenance unavailable ({})", failure.code());
            }
        } catch (DataAccessException failure) {
            LOG.warn("Booking maintenance temporarily unavailable");
        }
    }
}
