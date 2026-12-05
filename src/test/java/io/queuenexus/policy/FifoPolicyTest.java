package io.queuenexus.policy;

import static org.assertj.core.api.Assertions.assertThat;

import io.queuenexus.policy.DispatchPolicy.Candidate;
import io.queuenexus.policy.DispatchPolicy.Decision;
import io.queuenexus.policy.DispatchPolicy.Reason;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class FifoPolicyTest {
    private final Instant now = Instant.parse("2026-12-05T05:00:00Z");
    private final FifoPolicy fifo = new FifoPolicy();

    @Test
    void emptyAndFilteredQueuesHaveNoSelection() {
        Decision empty = new Decision(null, Reason.NO_ELIGIBLE_CUSTOMER);
        assertThat(fifo.select(List.of(), now)).isEqualTo(empty);
        assertThat(fifo.select(List.of(
                candidate(1, true, true, false, true, false),
                candidate(2, false, true, true, true, false),
                candidate(3, true, false, true, true, false),
                candidate(4, true, true, true, false, false),
                candidate(5, true, true, true, true, true)), now)).isEqualTo(empty);
    }

    @Test
    void oldestEligibleEpisodeWinsRegardlessOfInputOrder() {
        Candidate oldest = new Candidate(UUID.fromString("ffffffff-ffff-4fff-8fff-ffffffffffff"),
                now.minusSeconds(2), 10, true, true, true, true, false);
        Candidate tie = new Candidate(UUID.fromString("00000000-0000-4000-8000-000000000001"),
                oldest.episodeStartedAt(), 11, true, true, true, true, false);
        Candidate younger = candidate(2, true, true, true, true, false);
        Candidate incompatible = new Candidate(UUID.randomUUID(), now.minusSeconds(20), 1, true, true, false, true, false);
        var input = new ArrayList<>(List.of(tie, younger, incompatible, oldest));
        assertThat(fifo.select(input, now)).isEqualTo(new Decision(oldest.ticketId(), Reason.FIFO_ORDER));
        Collections.reverse(input);
        assertThat(fifo.select(input, now)).isEqualTo(new Decision(oldest.ticketId(), Reason.FIFO_ORDER));
        assertThat(fifo.select(List.of(younger), now)).isEqualTo(new Decision(younger.ticketId(), Reason.FIFO_ORDER));
        assertThat(fifo.select(List.of(younger), now.minusSeconds(1)).reason()).isEqualTo(Reason.NO_ELIGIBLE_CUSTOMER);
    }

    private Candidate candidate(long sequence, boolean waiting, boolean present, boolean compatible,
                                boolean sessionEligible, boolean assigned) {
        return new Candidate(new UUID(0, sequence), now, sequence, waiting, present, compatible, sessionEligible, assigned);
    }
}
