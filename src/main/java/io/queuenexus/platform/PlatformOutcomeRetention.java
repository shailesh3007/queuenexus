package io.queuenexus.platform;

import java.sql.Timestamp;
import java.time.Clock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

@Configuration(proxyBeanMethods = false)
@EnableScheduling
@ConditionalOnProperty(name="queuenexus.platform.outcome-maintenance-enabled",matchIfMissing=true)
class PlatformOutcomeRetention {
    private static final Logger LOG=LoggerFactory.getLogger(PlatformOutcomeRetention.class);
    private final JdbcTemplate jdbc;
    private final Clock clock;
    PlatformOutcomeRetention(JdbcTemplate jdbc,Clock clock){this.jdbc=jdbc;this.clock=clock;}
    @Scheduled(fixedDelayString="${queuenexus.platform.outcome-maintenance-delay:60000}",initialDelay=60000)
    void cleanup() {
        try { jdbc.update("DELETE FROM platform_operation_outcome WHERE expires_at<=? ORDER BY expires_at,id LIMIT 500",Timestamp.from(clock.instant())); }
        catch(DataAccessException unavailable) { LOG.warn("Platform outcome cleanup temporarily unavailable"); }
    }
}
