package io.queuenexus.reliability;

import static io.queuenexus.shared.BinaryUuid.bytes;

import java.time.LocalDate;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
public class SequenceAllocator {
    private static final LocalDate ESTABLISHMENT_SCOPE = LocalDate.of(1000, 1, 1);
    private final JdbcTemplate jdbc;

    public SequenceAllocator(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public enum Kind { BOOKING, DISPLAY, QUEUE, EPISODE, PRIORITY, EARLY_VERIFICATION }

    @Transactional(propagation = Propagation.MANDATORY)
    public long next(UUID establishment, Kind kind, LocalDate businessDate) {
        LocalDate scope = kind == Kind.DISPLAY ? java.util.Objects.requireNonNull(businessDate) : ESTABLISHMENT_SCOPE;
        byte[] establishmentId = bytes(establishment);
        jdbc.update("""
                INSERT INTO sequence_cursor (est_id,kind,scope_day,next_value) VALUES (?,?,?,1)
                ON DUPLICATE KEY UPDATE next_value=next_value
                """, establishmentId, kind.name(), scope);
        Long next = jdbc.queryForObject("""
                SELECT next_value FROM sequence_cursor WHERE est_id=? AND kind=? AND scope_day=? FOR UPDATE
                """, Long.class, establishmentId, kind.name(), scope);
        jdbc.update("UPDATE sequence_cursor SET next_value=? WHERE est_id=? AND kind=? AND scope_day=?",
                Math.incrementExact(next), establishmentId, kind.name(), scope);
        return next;
    }
}
