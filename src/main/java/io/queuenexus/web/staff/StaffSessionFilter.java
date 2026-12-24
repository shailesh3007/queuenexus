package io.queuenexus.web.staff;

import io.queuenexus.identity.StaffDirectory;
import io.queuenexus.identity.StaffPrincipal;
import io.queuenexus.web.api.ApiProblems;
import io.queuenexus.tenant.TenantContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.CannotCreateTransactionException;
import org.springframework.web.filter.OncePerRequestFilter;

final class StaffSessionFilter extends OncePerRequestFilter {
    static final String AUTHENTICATED_AT = StaffSessionFilter.class.getName() + ".authenticatedAt";
    private final StaffDirectory directory;
    private final Clock clock;
    private final ApiProblems problems;

    StaffSessionFilter(StaffDirectory directory, Clock clock, ApiProblems problems) {
        this.directory = directory;
        this.clock = clock;
        this.problems = problems;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof StaffPrincipal staff
                && request.getAttribute(TenantContext.ATTRIBUTE) instanceof TenantContext tenant) {
            if (!staff.establishmentId().equals(tenant.id())) {
                if ("/staff/logout".equals(request.getServletPath())) {
                    response.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }
                var previous = SecurityContextHolder.getContext();
                SecurityContextHolder.setContext(SecurityContextHolder.createEmptyContext());
                try {
                    chain.doFilter(request, response);
                } finally {
                    SecurityContextHolder.setContext(previous);
                }
                return;
            }
            HttpSession session = request.getSession(false);
            Object startedAt = session == null ? null : session.getAttribute(AUTHENTICATED_AT);
            boolean current;
            StaffPrincipal refreshed = null;
            try {
                refreshed = directory.current(staff.establishmentId(), staff.id()).orElse(null);
                current = (tenant.handlesObligations() || (tenant.state() == TenantContext.State.DRAFT
                        && staff.getAuthorities().stream().anyMatch(role -> role.getAuthority().equals("ROLE_ADMINISTRATOR"))))
                        && startedAt instanceof Instant start
                        && clock.instant().isBefore(start.plus(Duration.ofHours(12)))
                        && refreshed != null && staff.hasSameAuthority(refreshed);
            } catch (DataAccessException | CannotCreateTransactionException unavailable) {
                if (problems.isApi(request)) {
                    problems.write(request, response, HttpStatus.SERVICE_UNAVAILABLE, "SERVICE_UNAVAILABLE",
                            "Staff access could not be verified.");
                } else {
                    response.sendError(503);
                }
                return;
            }
            if (!current) {
                SecurityContextHolder.clearContext();
                if (session != null) {
                    session.invalidate();
                }
            } else if (refreshed.mustChangePassword()) {
                String path=request.getServletPath();
                if (!path.equals("/staff/password") && !path.equals("/staff/logout")
                        && !path.equals("/api/v1/staff/account/password") && !path.startsWith("/assets/")
                        && !path.startsWith("/webjars/bootstrap/")) {
                    if(problems.isApi(request)) problems.write(request,response,HttpStatus.FORBIDDEN,
                            "PASSWORD_CHANGE_REQUIRED","Change your temporary password before continuing.");
                    else response.sendRedirect(request.getContextPath()+"/staff/password");
                    return;
                }
            }
        }
        chain.doFilter(request, response);
    }
}
