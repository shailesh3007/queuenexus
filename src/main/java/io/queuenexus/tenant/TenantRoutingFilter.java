package io.queuenexus.tenant;

import io.queuenexus.web.api.ApiProblems;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Set;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@Order(-110) // Resolve the tenant before Spring Security matches the tenant-relative path.
public class TenantRoutingFilter extends OncePerRequestFilter {
    private static final Set<String> PLATFORM = Set.of("/", "/actuator/health",
            "/actuator/health/liveness", "/actuator/health/readiness", "/demo", "/api/v1/public/enquiries");
    private final Tenants tenants;
    private final ApiProblems problems;

    public TenantRoutingFilter(Tenants tenants, ApiProblems problems) {
        this.tenants = tenants;
        this.problems = problems;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String containerContext = request.getContextPath();
        String path = request.getRequestURI().substring(containerContext.length());
        if (!path.startsWith("/t/")) {
            if (PLATFORM.contains(path) || path.equals("/platform") || path.startsWith("/platform/")
                    || path.startsWith("/actuator/") || assets(path)) {
                chain.doFilter(request, response);
            } else {
                reject(request, response, path, HttpStatus.NOT_FOUND);
            }
            return;
        }

        int end = path.indexOf('/', 3);
        String slug = path.substring(3, end < 0 ? path.length() : end);
        String tail = end < 0 ? "/" : path.substring(end);
        String prefix = containerContext + "/t/" + slug;
        var scoped = new HttpServletRequestWrapper(request) {
            @Override public String getContextPath() { return prefix; }
            @Override public String getServletPath() { return tail; }
            @Override public String getPathInfo() { return null; }
            @Override public String getRequestURI() { return prefix + tail; }
        };
        if (!TenantSlug.valid(slug)) {
            reject(scoped, response, tail, HttpStatus.NOT_FOUND);
            return;
        }
        TenantContext tenant;
        try {
            tenant = tenants.resolve(slug).orElse(null);
        } catch (DataAccessException failure) {
            reject(scoped, response, tail, HttpStatus.SERVICE_UNAVAILABLE);
            return;
        }
        if (tenant == null || (!tenant.handlesObligations()
                && !(tenant.state() == TenantContext.State.DRAFT && (draftSetupPath(tail) || assets(tail))))) {
            reject(scoped, response, tail, HttpStatus.NOT_FOUND);
            return;
        }
        if (tail.startsWith("/actuator") || tail.startsWith("/platform")) {
            reject(scoped, response, tail, HttpStatus.NOT_FOUND);
            return;
        }
        if (tenant.state() == TenantContext.State.SUSPENDED && intakePath(tail)) {
            reject(scoped, response, tail, HttpStatus.FORBIDDEN);
            return;
        }

        scoped.setAttribute(TenantContext.ATTRIBUTE, tenant);
        try {
            chain.doFilter(scoped, response);
        } finally {
            scoped.removeAttribute(TenantContext.ATTRIBUTE);
        }
    }

    private static boolean assets(String path) {
        return path.equals("/favicon.ico") || path.startsWith("/assets/") || path.startsWith("/webjars/bootstrap/");
    }

    private static boolean draftSetupPath(String path) {
        return path.equals("/staff/login") || path.equals("/staff/logout") || path.equals("/staff")
                || path.equals("/staff/password") || path.equals("/api/v1/staff/account/password")
                || path.equals("/staff/admin") || path.equals("/api/v1/staff/admin/config")
                || path.equals("/api/v1/staff/admin/customer-policy")
                || path.equals("/api/v1/staff/admin/profile") || path.equals("/api/v1/staff/admin/permissions") || path.equals("/api/v1/staff/admin/services") || path.equals("/api/v1/staff/admin/counters")
                || path.equals("/api/v1/staff/admin/staff") || path.equals("/api/v1/staff/admin/sessions") || path.equals("/api/v1/staff/admin/capabilities")
                || path.equals("/api/v1/staff/admin/provision") || path.equals("/api/v1/staff/admin/reports")
                || path.startsWith("/api/v1/staff/admin/accounts/");
    }

    private static boolean intakePath(String path) {
        return path.equals("/book") || path.startsWith("/api/v1/catalog/")
                || path.equals("/api/v1/staff/bookings/availability")
                || path.equals("/api/v1/staff/admin/config") || path.equals("/api/v1/staff/admin/profile");
    }

    private void reject(HttpServletRequest request, HttpServletResponse response, String path, HttpStatus status)
            throws IOException {
        response.setHeader("Cache-Control", "no-store, private");
        if (path.startsWith("/api/")) {
            problems.write(request, response, status,
                    status == HttpStatus.SERVICE_UNAVAILABLE ? "SERVICE_UNAVAILABLE"
                            : status == HttpStatus.FORBIDDEN ? "ACCESS_DENIED" : "RESOURCE_NOT_FOUND",
                    "The requested information is unavailable.");
        } else {
            response.setContentType("text/html;charset=UTF-8");
            response.setHeader("Content-Security-Policy", "default-src 'none'; style-src 'self'; form-action 'self'; base-uri 'none'; frame-ancestors 'none'");
            response.setHeader("Referrer-Policy", "no-referrer");
            response.getWriter().append("<!doctype html><html lang=\"en\"><head><meta charset=\"utf-8\"><meta name=\"viewport\" content=\"width=device-width, initial-scale=1\"><title>Unavailable · QueueNexus</title></head><body><main id=\"main-content\"><p>QueueNexus</p><h1>Service unavailable</h1><p>This tenant or page is not available.</p><a href=\"/\">Return to QueueNexus</a></main></body></html>");
            response.setStatus(status.value());
        }
    }
}
