package io.queuenexus.booking;

import static io.queuenexus.booking.SessionPhase.*;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import org.junit.jupiter.api.Test;

class SessionPhaseTest {
    @Test
    void computesHalfOpenPhasesAndKeepsFinalizationSeparateFromTime() {
        Instant opening = Instant.parse("2050-01-01T09:00:00Z");
        Instant end = opening.plusSeconds(3600);
        assertThat(at(opening, end, null, opening.minusNanos(1))).isEqualTo(SCHEDULED);
        assertThat(at(opening, end, null, opening)).isEqualTo(OPEN);
        assertThat(at(opening, end, null, end.minusNanos(1))).isEqualTo(OPEN);
        assertThat(at(opening, end, null, end)).isEqualTo(CLOSING);
        assertThat(at(opening, end, null, end.plusSeconds(86400))).isEqualTo(CLOSING);
        assertThat(at(opening, end, end, end.plusSeconds(1))).isEqualTo(FINALIZED);
    }
}
