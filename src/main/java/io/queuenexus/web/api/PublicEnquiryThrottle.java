package io.queuenexus.web.api;

import io.queuenexus.shared.BusinessProblem;
import java.time.Clock;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Small bounded in-process abuse guard; it trusts only the socket peer address. */
@Component
final class PublicEnquiryThrottle {
    private static final int MAX_KEYS = 8192;
    private record Window(Instant until, int count) { }
    private final Map<String, Window> windows = new HashMap<>();
    private final Clock clock;
    private final int limit;

    PublicEnquiryThrottle(Clock clock, @Value("${queuenexus.enquiry.rate-limit:1000000}") int limit) {
        if (limit < 1 || limit > 1000000) throw new IllegalArgumentException("Enquiry rate limit is invalid");
        this.clock = clock;
        this.limit = limit;
    }

    synchronized void check(String address) {
        Instant now = clock.instant();
        String key = address == null || address.isBlank() ? "unknown-peer" : address;
        Window current = windows.get(key);
        if (current != null && !now.isBefore(current.until())) {
            windows.remove(key);
            current = null;
        }
        if (current == null && windows.size() >= MAX_KEYS) {
            windows.values().removeIf(window -> !now.isBefore(window.until()));
        }
        if ((current == null && windows.size() >= MAX_KEYS) || (current != null && current.count() >= limit)) {
            throw new BusinessProblem(429, "RATE_LIMIT_EXCEEDED", "Too many enquiries. Please try again later.");
        }
        windows.put(key, current == null ? new Window(now.plusSeconds(3600), 1)
                : new Window(current.until(), current.count() + 1));
    }
}
