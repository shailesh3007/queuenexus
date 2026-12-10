package io.queuenexus.booking;

import static io.queuenexus.shared.BinaryUuid.bytes;
import static io.queuenexus.shared.BinaryUuid.fromBytes;

import io.queuenexus.shared.BusinessProblem;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class VisitChains {
    record Member(UUID id, UUID chain, UUID service, String serviceCode) { }
    record Due(UUID reservation, UUID inventory) { }

    private final JdbcTemplate jdbc;

    public VisitChains(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    Member member(UUID establishment, UUID reservation) {
        return jdbc.query("""
                SELECT r.id,r.chain_id,ss.service_id,s.code FROM reservation r
                JOIN booking_inventory i ON i.id=r.inventory_id JOIN session_service ss ON ss.id=i.session_service_id
                JOIN service s ON s.id=ss.service_id AND s.est_id=r.est_id
                WHERE r.est_id=? AND r.id=?
                """, (rs,row) -> new Member(fromBytes(rs.getBytes(1)), fromBytes(rs.getBytes(2)),
                        fromBytes(rs.getBytes(3)), rs.getString(4)), bytes(establishment), bytes(reservation))
                .stream().findFirst().orElseThrow(BusinessProblem::missing);
    }

    List<Due> expiredUnreconciled(UUID establishment, UUID chain, Instant now) {
        return jdbc.query("""
                SELECT id,inventory_id FROM reservation WHERE est_id=? AND chain_id=?
                  AND status='CONFIRMED' AND claim_deadline<=? ORDER BY id
                """, (rs, row) -> new Due(fromBytes(rs.getBytes(1)), fromBytes(rs.getBytes(2))),
                bytes(establishment), bytes(chain), Timestamp.from(now));
    }

    boolean mayReplace(UUID establishment, UUID chain, Instant now) {
        return Boolean.TRUE.equals(jdbc.queryForObject("""
                SELECT EXISTS(SELECT 1 FROM replacement_chain c WHERE c.est_id=? AND c.id=?
                    AND c.confirmed_replacements<2
                    AND NOT EXISTS(SELECT 1 FROM reservation r WHERE r.est_id=c.est_id AND r.chain_id=c.id
                        AND (r.status IN ('CLAIMED','FULFILLED') OR (r.status='CONFIRMED' AND r.claim_deadline>?)))
                    AND NOT EXISTS(SELECT 1 FROM missed_visit_recovery m WHERE m.chain_id=c.id AND m.est_id=c.est_id
                        AND (m.active_recovery_ticket_id IS NOT NULL OR m.late_completed)))
                """, Boolean.class, bytes(establishment), bytes(chain), Timestamp.from(now)));
    }

    int allocateReplacement(UUID establishment, UUID chain) {
        int changed = jdbc.update("""
                UPDATE replacement_chain SET confirmed_replacements=confirmed_replacements+1
                WHERE est_id=? AND id=? AND confirmed_replacements<2
                """, bytes(establishment), bytes(chain));
        if (changed != 1) {
            throw unavailable();
        }
        return jdbc.queryForObject("SELECT confirmed_replacements FROM replacement_chain WHERE est_id=? AND id=?",
                Integer.class, bytes(establishment), bytes(chain));
    }

    void linkReplacement(UUID establishment, Member source, UUID created) {
        int updated = jdbc.update("""
                UPDATE missed_visit_recovery SET active_replacement_id=?
                WHERE est_id=? AND missed_reservation_id=? AND active_chain_id IS NULL AND NOT late_completed
                """, bytes(created), bytes(establishment), bytes(source.id()));
        if (updated == 0) {
            jdbc.update("""
                    INSERT INTO missed_visit_recovery (missed_reservation_id,est_id,chain_id,active_replacement_id)
                    VALUES (?,?,?,?)
                    """, bytes(source.id()), bytes(establishment), bytes(source.chain()), bytes(created));
        }
    }

    public void releaseReplacement(UUID establishment, UUID reservation) {
        jdbc.update("""
                UPDATE missed_visit_recovery SET active_replacement_id=NULL
                WHERE est_id=? AND active_replacement_id=?
                """, bytes(establishment), bytes(reservation));
    }

    static BusinessProblem unavailable() {
        return BusinessProblem.conflict("INVALID_STATE_TRANSITION", "This visit currently has no replacement allowance.");
    }
}
