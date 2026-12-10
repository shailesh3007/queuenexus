package io.queuenexus.reliability;

import static io.queuenexus.shared.BinaryUuid.bytes;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class DisplayIssues {
    public record Issue(UUID id, long number) { }

    private final JdbcTemplate jdbc;
    private final SequenceAllocator sequences;

    public DisplayIssues(JdbcTemplate jdbc, SequenceAllocator sequences) {
        this.jdbc = jdbc;
        this.sequences = sequences;
    }

    public Issue issue(UUID establishment, LocalDate date, Instant now) {
        var issue = new Issue(UUID.randomUUID(), sequences.next(establishment, SequenceAllocator.Kind.DISPLAY, date));
        jdbc.update("INSERT INTO display_issue (id,est_id,business_date,number,issued_at) VALUES (?,?,?,?,?)",
                bytes(issue.id()), bytes(establishment), date, issue.number(), Timestamp.from(now));
        return issue;
    }

    public void retireReservationIssue(UUID establishment, UUID reservation, Instant now) {
        jdbc.update("""
                UPDATE display_issue d JOIN reservation r ON r.display_issue_id=d.id AND r.est_id=d.est_id
                SET d.retired_at=? WHERE r.est_id=? AND r.id=? AND d.retired_at IS NULL
                """, Timestamp.from(now), bytes(establishment), bytes(reservation));
    }
    public void restoreForSameReservation(UUID establishment, UUID reservation) {
        jdbc.update("""
                UPDATE display_issue d JOIN reservation r ON r.display_issue_id=d.id AND r.est_id=d.est_id
                SET d.retired_at=NULL WHERE r.est_id=? AND r.id=? AND r.status='EXPIRED'
                """, bytes(establishment), bytes(reservation));
    }

}
