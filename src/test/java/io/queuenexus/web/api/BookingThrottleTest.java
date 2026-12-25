package io.queuenexus.web.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

import io.queuenexus.shared.BusinessProblem;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class BookingThrottleTest {
    private static final Instant START = Instant.parse("2050-01-01T00:00:00Z");

    private static final class AdjustableClock extends Clock {
        private Instant now = START;
        @Override public Instant instant() { return now; }
        @Override public ZoneId getZone() { return ZoneOffset.UTC; }
        @Override public Clock withZone(ZoneId zone) { return Clock.fixed(now, zone); }
        void advance(long seconds) { now = now.plusSeconds(seconds); }
    }

    private BookingThrottle throttle(AdjustableClock clock) {
        return new BookingThrottle(clock, null, 5, 30, 3, 30);
    }

    @Test
    void exchangeContextAllowsTenThenRejectsUntilExactBoundaryWithoutExtendingCooldown() {
        AdjustableClock clock = new AdjustableClock();
        BookingThrottle throttle = throttle(clock);
        UUID context = UUID.randomUUID();
        for (int attempt = 0; attempt < 10; attempt++) {
            throttle.check(BookingThrottle.Limit.EXCHANGE_CONTEXT, context);
        }
        assertThat(catchThrowableOfType(BusinessProblem.class,
                () -> throttle.check(BookingThrottle.Limit.EXCHANGE_CONTEXT, context)).retryAfterSeconds()).isEqualTo(60);
        clock.advance(59);
        assertThat(catchThrowableOfType(BusinessProblem.class,
                () -> throttle.check(BookingThrottle.Limit.EXCHANGE_CONTEXT, context)).retryAfterSeconds()).isEqualTo(1);
        clock.advance(1);
        throttle.check(BookingThrottle.Limit.EXCHANGE_CONTEXT, context);
    }

    @Test
    void replacementAndExchangeBudgetsRemainIndependent() {
        AdjustableClock clock = new AdjustableClock();
        BookingThrottle throttle = throttle(clock);
        UUID context = UUID.randomUUID();
        for (int attempt = 0; attempt < 3; attempt++) throttle.check(BookingThrottle.Limit.RECOVERY, context);
        assertThat(catchThrowableOfType(BusinessProblem.class,
                () -> throttle.check(BookingThrottle.Limit.RECOVERY, context)).retryAfterSeconds()).isEqualTo(900);
        for (int attempt = 0; attempt < 10; attempt++) throttle.check(BookingThrottle.Limit.EXCHANGE_CONTEXT, context);
        assertThat(catchThrowableOfType(BusinessProblem.class,
                () -> throttle.check(BookingThrottle.Limit.EXCHANGE_CONTEXT, context)).retryAfterSeconds()).isEqualTo(60);
        clock.advance(60);
        throttle.check(BookingThrottle.Limit.EXCHANGE_CONTEXT, context);
        assertThat(catchThrowableOfType(BusinessProblem.class,
                () -> throttle.check(BookingThrottle.Limit.RECOVERY, context)).retryAfterSeconds()).isEqualTo(840);
    }

    @Test
    void aggregateIpBudgetCountsAcrossTenantsWhileOtherIpCanContinue() {
        AdjustableClock clock = new AdjustableClock();
        BookingThrottle throttle = throttle(clock);
        UUID first = UUID.randomUUID();
        UUID second = UUID.randomUUID();
        for (int attempt = 0; attempt < 15; attempt++) {
            throttle.checkIp(BookingThrottle.Limit.EXCHANGE_IP, first, "192.0.2.10");
            throttle.checkIp(BookingThrottle.Limit.EXCHANGE_IP, second, "192.0.2.10");
        }
        assertThat(catchThrowableOfType(BusinessProblem.class,
                () -> throttle.checkIp(BookingThrottle.Limit.EXCHANGE_IP, first, "192.0.2.10")).retryAfterSeconds()).isEqualTo(60);
        throttle.checkIp(BookingThrottle.Limit.EXCHANGE_IP, first, "192.0.2.11");
        clock.advance(60);
        throttle.checkIp(BookingThrottle.Limit.EXCHANGE_IP, second, "192.0.2.10");
    }
}
