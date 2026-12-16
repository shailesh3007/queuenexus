package io.queuenexus.booking;

import static io.queuenexus.shared.BinaryUuid.bytes;

import io.queuenexus.shared.BusinessProblem;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/** Coordinates the reservation balance with its once-only movement ledger. */
@Component
@Transactional(propagation = Propagation.MANDATORY)
public class QuotaLedger {
    private final JdbcTemplate jdbc;

    public QuotaLedger(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void lock(UUID establishment, UUID inventory) {
        jdbc.queryForObject("SELECT id FROM booking_inventory WHERE est_id=? AND id=? FOR UPDATE", byte[].class, bytes(establishment), bytes(inventory));
    }

    void consume(UUID establishment, UUID inventory, UUID reservation, UUID operation, Instant now) {
        move(establishment, inventory, reservation, operation, true, now);
    }

    public void release(UUID establishment, UUID inventory, UUID reservation, UUID operation, Instant now) {
        move(establishment, inventory, reservation, operation, false, now);
    }

    private void move(UUID establishment, UUID inventoryId, UUID reservationId, UUID operationId, boolean consume, Instant now) {
        int writes = consume ? jdbc.update("""
                UPDATE booking_inventory SET used_units=used_units+1 WHERE est_id=? AND id=? AND used_units<unit_cap
                """, bytes(establishment), bytes(inventoryId)) : jdbc.update("""
                UPDATE booking_inventory SET used_units=used_units-1 WHERE est_id=? AND id=? AND used_units>0
                """, bytes(establishment), bytes(inventoryId));
        if (writes != 1) {
            if (consume) {
                throw BusinessProblem.conflict("BOOKING_QUOTA_EXHAUSTED", "This booking window has no remaining quota.");
            }
            throw new IllegalStateException("Missing reserved quota");
        }
        jdbc.update("""
                INSERT INTO quota_movement (est_id,reservation_id,inventory_id,kind,at,operation_id) VALUES (?,?,?,?,?,?)
                """, bytes(establishment), bytes(reservationId), bytes(inventoryId), consume ? "CONSUME" : "RELEASE",
                Timestamp.from(now), bytes(operationId));
    }
}
