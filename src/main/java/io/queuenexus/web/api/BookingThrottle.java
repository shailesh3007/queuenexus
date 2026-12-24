package io.queuenexus.web.api;

import io.queuenexus.identity.customer.CustomerAuthority;
import io.queuenexus.shared.BusinessProblem;
import java.time.Clock;
import java.time.Instant;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class BookingThrottle {
    private static final int MAX_KEYS = 16_384;
    enum Limit {
        MUTATION(60), STATUS(60), RECOVERY(900), RECOVERY_IP(900), BOOKING_IP(60), CONTEXT_IP(60),
        EXCHANGE_IP(60), EXCHANGE_CONTEXT(60);

        final int seconds;
        Limit(int seconds) { this.seconds = seconds; }
    }

    private record Key(Limit operation, Object subject) { }
    private record Window(Instant until, int count) { }
    private record TenantIp(java.util.UUID tenant, String ip) { }
    private final Map<Key, Window> windows = new HashMap<>();
    private final Clock clock;
    private final Map<Limit, Integer> limits;
    private final CustomerAuthority authority;

    BookingThrottle(Clock clock, CustomerAuthority authority,
            @Value("${queuenexus.booking.rate-mutation:5}") int mutation,
            @Value("${queuenexus.booking.rate-status:30}") int status,
            @Value("${queuenexus.booking.rate-recovery:3}") int recovery,
            @Value("${queuenexus.booking.rate-booking-ip:30}") int bookingIp) {
        this.clock = clock;
        this.authority = authority;
        limits = Map.of(Limit.MUTATION, mutation, Limit.STATUS, status, Limit.RECOVERY, recovery,
                Limit.RECOVERY_IP, 10, Limit.BOOKING_IP, bookingIp, Limit.CONTEXT_IP, 30,
                Limit.EXCHANGE_IP, 30, Limit.EXCHANGE_CONTEXT, 10);
        if (limits.values().stream().anyMatch(value -> value < 1)) {
            throw new IllegalArgumentException("Booking rate limits must be positive");
        }
    }

    public void checkCustomerStatus(java.util.UUID establishment, String cookie) {
        var context = authority.require(establishment, cookie, clock.instant());
        check(Limit.STATUS, context.id());
    }

    synchronized void checkIp(Limit operation, java.util.UUID tenant, String ip) {
        // Reserve both budgets atomically; a rejected tenant request must not consume the aggregate budget.
        checkKeys(List.of(new Key(operation, ip), new Key(operation, new TenantIp(tenant, ip))));
    }

    synchronized void check(Limit operation, Object subject) {
        checkKeys(List.of(new Key(operation, subject)));
    }

    private void checkKeys(List<Key> keys) {
        Instant now = clock.instant();
        if (windows.size() + keys.size() >= MAX_KEYS) {
            windows.values().removeIf(value -> !now.isBefore(value.until()));
        }
        int newKeys = 0;
        int retryAfter = 0;
        for (Key key : keys) {
            Window window = windows.get(key);
            if (window != null && !now.isBefore(window.until())) {
                windows.remove(key);
                window = null;
            }
            if (window == null) newKeys++;
            else if (window.count() >= limits.get(key.operation())) {
                retryAfter = Math.max(retryAfter, secondsUntil(now, window.until()));
            }
        }
        if (windows.size() + newKeys > MAX_KEYS) {
            Instant earliest = windows.values().stream().map(Window::until).min(Instant::compareTo)
                    .orElse(now.plusSeconds(1));
            retryAfter = Math.max(retryAfter, secondsUntil(now, earliest));
        }
        if (retryAfter > 0) {
            throw new BusinessProblem(429, "RATE_LIMIT_EXCEEDED", "Too many requests. Try again later.", retryAfter);
        }
        for (Key key : keys) {
            Window window = windows.get(key);
            windows.put(key, window == null ? new Window(now.plusSeconds(key.operation().seconds), 1)
                    : new Window(window.until(), window.count() + 1));
        }
    }

    private static int secondsUntil(Instant now, Instant until) {
        long millis = Math.max(1, Duration.between(now, until).toMillis());
        return (int) Math.max(1, (millis + 999) / 1000);
    }
}
