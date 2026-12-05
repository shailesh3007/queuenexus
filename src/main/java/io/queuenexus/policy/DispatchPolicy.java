package io.queuenexus.policy;

import java.time.Instant;
import java.util.Collection;
import java.util.UUID;

public interface DispatchPolicy {
    record Candidate(UUID ticketId, Instant episodeStartedAt, long episodeSequence, boolean waiting,
                     boolean present, boolean compatible, boolean eligibleSession, boolean assigned) { }

    enum Reason { FIFO_ORDER, NO_ELIGIBLE_CUSTOMER }

    record Decision(UUID ticketId, Reason reason) { }

    Decision select(Collection<Candidate> candidates, Instant now);
}
