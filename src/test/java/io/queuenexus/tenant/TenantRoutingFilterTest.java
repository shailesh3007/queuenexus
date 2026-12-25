package io.queuenexus.tenant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.queuenexus.web.api.ApiProblems;
import jakarta.servlet.ServletException;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class TenantRoutingFilterTest {
    @Test
    void rejectedSlugNeverReachesDatabaseOrChain() throws Exception {
        var tenants = mock(Tenants.class);
        var filter = new TenantRoutingFilter(tenants, mock(ApiProblems.class));
        for (String slug : new String[] {"Bad", "a--b", "bad-", "a".repeat(64)}) {
            var request = new MockHttpServletRequest("GET", "/t/" + slug + "/book");
            var response = new MockHttpServletResponse();
            filter.doFilter(request, response, (scoped, result) -> { throw new AssertionError("Route was accepted"); });
            assertThat(response.getStatus()).isEqualTo(404);
            assertThat(response.getContentAsString()).contains("QueueNexus", "This tenant or page is not available.").doesNotContain(slug);
            assertThat(response.getContentType()).startsWith("text/html");
        }
        verifyNoInteractions(tenants);
    }

    @Test
    void unknownValidSlugIsResolvedThenReturnsSafeNotFound() throws Exception {
        var tenants = mock(Tenants.class);
        var filter = new TenantRoutingFilter(tenants, mock(ApiProblems.class));
        String slug = "leak-probe-qz739";
        when(tenants.resolve(slug)).thenReturn(Optional.empty());
        var response = new MockHttpServletResponse();
        filter.doFilter(new MockHttpServletRequest("GET", "/t/" + slug + "/book"), response,
                (request, result) -> { throw new AssertionError("Unknown tenant route was accepted"); });
        assertThat(response.getStatus()).isEqualTo(404);
        assertThat(response.getContentType()).startsWith("text/html");
        assertThat(response.getContentAsString()).contains("QueueNexus", "This tenant or page is not available.")
                .doesNotContain(slug, "Whitelabel", "Exception");
        verify(tenants).resolve(slug);
    }

    @Test
    void scopeClearsOnExceptionAndSameThreadCanResolveAnotherTenant() throws Exception {
        var tenants = mock(Tenants.class);
        var filter = new TenantRoutingFilter(tenants, mock(ApiProblems.class));
        var alpha = new TenantContext(UUID.randomUUID(), "alpha-branch", ZoneOffset.UTC, TenantContext.State.ACTIVE, true);
        var bravo = new TenantContext(UUID.randomUUID(), "bravo-branch", ZoneOffset.UTC, TenantContext.State.ACTIVE, true);
        when(tenants.resolve(alpha.slug())).thenReturn(Optional.of(alpha));
        when(tenants.resolve(bravo.slug())).thenReturn(Optional.of(bravo));
        var first = new MockHttpServletRequest("GET", "/t/alpha-branch/book");
        assertThatThrownBy(() -> filter.doFilter(first, new MockHttpServletResponse(), (request, response) -> {
            assertThat(request.getAttribute(TenantContext.ATTRIBUTE)).isSameAs(alpha);
            assertThat(java.util.concurrent.CompletableFuture.supplyAsync(() -> {
                var unscoped = new MockHttpServletRequest("GET", "/book");
                var denied = new MockHttpServletResponse();
                try {
                    filter.doFilter(unscoped, denied, (inner, result) -> {
                        throw new AssertionError("An async request inherited tenant scope");
                    });
                } catch (java.io.IOException | ServletException failure) {
                    throw new AssertionError(failure);
                }
                return denied.getStatus();
            }).join()).isEqualTo(404);
            throw new ServletException("synthetic downstream failure");
        })).isInstanceOf(ServletException.class);
        assertThat(first.getAttribute(TenantContext.ATTRIBUTE)).isNull();
        var second = new MockHttpServletRequest("GET", "/t/bravo-branch/book");
        second.addHeader("X-Tenant", alpha.slug());
        filter.doFilter(second, new MockHttpServletResponse(),
                (request, response) -> assertThat(request.getAttribute(TenantContext.ATTRIBUTE)).isSameAs(bravo));
        assertThat(second.getAttribute(TenantContext.ATTRIBUTE)).isNull();
    }
}
