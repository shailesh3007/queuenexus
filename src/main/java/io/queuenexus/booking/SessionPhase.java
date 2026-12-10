package io.queuenexus.booking;

import java.time.Instant;

public enum SessionPhase {
    SCHEDULED, OPEN, CLOSING, FINALIZED;

    public static SessionPhase at(Instant opens, Instant scheduledEnd, Instant finalized, Instant now) {
        if (finalized != null) return FINALIZED;
        if (now.isBefore(opens)) return SCHEDULED;
        return now.isBefore(scheduledEnd) ? OPEN : CLOSING;
    }
}
