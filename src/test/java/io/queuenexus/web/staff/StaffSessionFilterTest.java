package io.queuenexus.web.staff;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

import io.queuenexus.identity.StaffDirectory;
import io.queuenexus.identity.StaffPrincipal;
import io.queuenexus.identity.StaffRole;
import io.queuenexus.web.api.ApiProblems;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.CannotCreateTransactionException;

class StaffSessionFilterTest {
    @Test
    void unavailableAuthorizationTransactionStopsTheCommandAndRetainsTheSession() throws Exception {
        var now = Instant.parse("2026-12-05T00:00:00Z");
        var directory = mock(StaffDirectory.class);
        var problems = mock(ApiProblems.class);
        var principal = new StaffPrincipal(UUID.randomUUID(), UUID.randomUUID(), "synthetic-reception", null,
                true, 0, Set.of(StaffRole.RECEPTIONIST));
        var authentication = UsernamePasswordAuthenticationToken.authenticated(
                principal, null, principal.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);
        try {
            var request = new MockHttpServletRequest("POST", "/api/v1/staff/walk-ins");
            request.setAttribute(io.queuenexus.tenant.TenantContext.ATTRIBUTE,
                    new io.queuenexus.tenant.TenantContext(principal.establishmentId(), "synthetic",
                            ZoneOffset.UTC, io.queuenexus.tenant.TenantContext.State.ACTIVE, true));
            var response = new MockHttpServletResponse();
            var chain = new MockFilterChain();
            var session = request.getSession();
            session.setAttribute(StaffSessionFilter.AUTHENTICATED_AT, now);
            when(directory.current(principal.establishmentId(), principal.id())).thenThrow(new CannotCreateTransactionException("Synthetic outage"));
            when(problems.isApi(request)).thenReturn(true);

            new StaffSessionFilter(directory, Clock.fixed(now, ZoneOffset.UTC), problems)
                    .doFilter(request, response, chain);

            verify(problems).write(request, response, HttpStatus.SERVICE_UNAVAILABLE, "SERVICE_UNAVAILABLE",
                    "Staff access could not be verified.");
            assertThat(chain.getRequest()).isNull();
            assertThat(request.getSession(false)).isSameAs(session);
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
