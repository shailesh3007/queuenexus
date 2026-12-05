package io.queuenexus.policy;

import java.time.Instant;
import java.util.Collection;
import java.util.Comparator;

public final class FifoPolicy implements DispatchPolicy {
    @Override
    public Decision select(Collection<Candidate> candidates, Instant now) {
        return candidates.stream()
                .filter(c -> c.waiting() && c.present() && c.compatible() && c.eligibleSession() && !c.assigned())
                .filter(c -> !c.episodeStartedAt().isAfter(now))
                .min(Comparator.comparing(Candidate::episodeStartedAt).thenComparingLong(Candidate::episodeSequence))
                .map(c -> new Decision(c.ticketId(), Reason.FIFO_ORDER))
                .orElseGet(() -> new Decision(null, Reason.NO_ELIGIBLE_CUSTOMER));
    }
}
