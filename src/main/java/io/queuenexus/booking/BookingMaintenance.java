package io.queuenexus.booking;

import io.queuenexus.tenant.Tenants;
import static io.queuenexus.shared.BinaryUuid.bytes;
import static io.queuenexus.shared.BinaryUuid.fromBytes;

import io.queuenexus.queue.QueueService;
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
import org.springframework.transaction.CannotCreateTransactionException;

@Configuration(proxyBeanMethods = false)
@EnableScheduling
@ConditionalOnProperty(name = "queuenexus.booking.maintenance-enabled", matchIfMissing = true)
class BookingMaintenance {
    private static final Logger LOG = LoggerFactory.getLogger(BookingMaintenance.class);
    private final Tenants tenants;
    private final BookingService bookings;
    private final JdbcTemplate jdbc;
    private final Clock clock;
    private final QueueService queue;

    BookingMaintenance(Tenants tenants, BookingService bookings,
            JdbcTemplate jdbc, Clock clock, QueueService queue) {
        this.tenants = tenants;
        this.bookings = bookings;
        this.jdbc = jdbc;
        this.clock = clock;
        this.queue = queue;
    }

    @Scheduled(fixedDelayString = "${queuenexus.booking.maintenance-delay:60000}", initialDelay = 60000)
    void run() {
        for (var establishment : tenants.obligationTenants()) {
            try {
                queue.reconcileSessions(establishment.id());
                for (var id : jdbc.query("""
                        SELECT id FROM reservation WHERE est_id=? AND status='CONFIRMED' AND claim_deadline<=?
                        ORDER BY claim_deadline,id LIMIT 100
                        """, (rs, row) -> fromBytes(rs.getBytes(1)), bytes(establishment.id()), Timestamp.from(clock.instant()))) {
                    bookings.reconcile(establishment, id);
                }
            } catch (BusinessProblem failure) {
                if (failure.status() != 404) LOG.warn("Booking maintenance unavailable ({})", failure.code());
            } catch (DataAccessException | CannotCreateTransactionException failure) {
                LOG.warn("Booking maintenance temporarily unavailable");
            }
        }
    }
}
