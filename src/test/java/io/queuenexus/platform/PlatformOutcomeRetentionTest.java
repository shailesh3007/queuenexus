package io.queuenexus.platform;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import java.sql.Timestamp;
import java.time.Clock;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.jdbc.core.JdbcTemplate;

class PlatformOutcomeRetentionTest {
    @Test void unavailableCleanupIsRetriedOnTheNextScheduledInvocation() {
        var jdbc=mock(JdbcTemplate.class);
        when(jdbc.update(anyString(),any(Timestamp.class)))
                .thenThrow(new DataAccessResourceFailureException("synthetic outage")).thenReturn(1);
        var cleanup=new PlatformOutcomeRetention(jdbc,Clock.systemUTC());
        cleanup.cleanup();cleanup.cleanup();
        verify(jdbc,times(2)).update(anyString(),any(Timestamp.class));
    }
}
