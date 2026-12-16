package io.queuenexus.web.staff;

import io.queuenexus.web.api.ApiProblems;
import io.queuenexus.tenant.TenantContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.filter.OncePerRequestFilter;

final class LoginThrottle extends OncePerRequestFilter {
    private record Window(Instant expiry, int attempts) { }

    private final Clock clock;
    private final ApiProblems problems;
    private final Map<String, Window> windows = new HashMap<>();

    LoginThrottle(Clock clock, ApiProblems problems) {
        this.clock = clock;
        this.problems = problems;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !"POST".equals(request.getMethod()) || !"/staff/login".equals(request.getRequestURI().substring(request.getContextPath().length()));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        if (username == null || username.length() > 100 || password == null
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            response.sendRedirect(request.getContextPath() + "/staff/login?error");
            return;
        }
        if (!(request.getAttribute(TenantContext.ATTRIBUTE) instanceof TenantContext tenant)
                || !tryLogin(request.getRemoteAddr(), tenant.id() + ":" + username.strip().toLowerCase(Locale.ROOT))) {
            problems.write(request, response, HttpStatus.TOO_MANY_REQUESTS, "RATE_LIMIT_EXCEEDED",
                    "Too many sign-in attempts. Try again later.");
            return;
        }
        chain.doFilter(request, response);
    }

    private synchronized boolean tryLogin(String ip, String username) {
        Instant now = clock.instant();
        windows.values().removeIf(window -> !now.isBefore(window.expiry()));
        String ipKey = "ip:" + ip;
        String accountKey = "account:" + username;
        if (windows.size() >= 4094 || exceeded(ipKey, 30) || exceeded(accountKey, 10)) {
            return false;
        }
        count(ipKey, now);
        count(accountKey, now);
        return true;
    }

    private boolean exceeded(String key, int limit) {
        Window window = windows.get(key);
        return window != null && window.attempts() >= limit;
    }

    private void count(String key, Instant now) {
        windows.compute(key, (ignored, window) -> window == null ? new Window(now.plusSeconds(60), 1)
                : new Window(window.expiry(), window.attempts() + 1));
    }
}
