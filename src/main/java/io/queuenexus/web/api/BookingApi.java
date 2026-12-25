package io.queuenexus.web.api;

import io.queuenexus.tenant.TenantContext;
import org.springframework.web.bind.annotation.RequestAttribute;
import static io.queuenexus.web.api.BookingThrottle.Limit.*;

import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import io.queuenexus.application.query.WorkspaceQueries;
import io.queuenexus.booking.BookingService;
import io.queuenexus.booking.BookingService.AssistedSelection;
import io.queuenexus.booking.BookingService.CancellationReason;
import io.queuenexus.booking.BookingService.Receipt;
import io.queuenexus.booking.BookingService.ReplacementReason;
import io.queuenexus.booking.BookingService.Selection;
import io.queuenexus.booking.WindowInventory;
import io.queuenexus.booking.WindowInventory.Establishment;
import io.queuenexus.identity.StaffPrincipal;
import io.queuenexus.identity.customer.CredentialDelivery.Credentials;
import io.queuenexus.identity.customer.CustomerAuthority;
import io.queuenexus.identity.customer.CustomerAuthority.Scope;
import io.queuenexus.shared.BusinessProblem;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.HtmlUtils;
import io.queuenexus.identity.customer.CustomerCapturePolicy;

@RestController
@RequestMapping("/api/v1")
class BookingApi {
    static final String CONTEXT = "QN_CUSTOMER";
    static final String OPERATION_KEY = "Idempotency-Key";

    interface StrictRequest {
        @JsonAnySetter
        default void unknown(String name, Object value) {
            throw new IllegalArgumentException("Unexpected request field");
        }
    }

    record Book(@NotNull UUID sessionId, @NotNull UUID inventoryId,
                @NotNull @Pattern(regexp = "[A-Za-z0-9_-]{1,32}") String serviceCode,
                @NotNull LocalDate businessDate, Long customerPolicyVersion,
                CustomerCapturePolicy.Data customer) implements StrictRequest {
        @Override public String toString() { return "Book[private]"; }
        Selection selection() {
            return new Selection(sessionId, inventoryId, serviceCode, businessDate);
        }
    }
    record Assisted(@NotNull @Valid Book booking, @NotNull UUID recipientReference,
                    boolean verifiedPresent, boolean anonymousCustomer) implements StrictRequest {
        @Override public String toString() { return "Assisted[private]"; }
    }
    record Cancel(CancellationReason reason) implements StrictRequest { }
    record Exchange(@NotNull @Pattern(regexp = "[A-Za-z0-9_-]{43}") String secret,
                    @NotNull Scope scope) implements StrictRequest {
        @Override public String toString() { return "Exchange[scope=" + scope + "]"; }
    }
    record Replace(@NotNull UUID expectedCredentialId, @NotNull Scope scope,
                   @NotNull ReplacementReason reason) implements StrictRequest { }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    record DeliveryResponse(UUID bookingId, String bookingReference, String status, Instant deadline,
                            UUID credentialId, String credentialDelivery, Credentials delivery, Long displayNumber) { }

    private final WindowInventory inventory;
    private final BookingService booking;
    private final CustomerAuthority authority;
    private final BookingThrottle throttle;
    private final Clock clock;
    private final boolean secureCookie;
    private final WorkspaceQueries views;
    private final CustomerCapturePolicy customerPolicy;

    BookingApi(WindowInventory inventory, BookingService booking, CustomerAuthority authority,
            BookingThrottle throttle, Clock clock, WorkspaceQueries views, CustomerCapturePolicy customerPolicy,
            @Value("${server.servlet.session.cookie.secure:true}") boolean secureCookie) {
        this.inventory = inventory;
        this.booking = booking;
        this.authority = authority;
        this.throttle = throttle;
        this.clock = clock;
        this.secureCookie = secureCookie;
        this.views = views;
        this.customerPolicy = customerPolicy;
    }

    @GetMapping("/catalog/customer-policy")
    ResponseEntity<CustomerCapturePolicy.Policy> customerPolicy(
            @RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant) {
        return privateResponse(200, customerPolicy.get(tenant.id()));
    }

    @GetMapping("/catalog/services")
    ResponseEntity<List<WindowInventory.CatalogService>> services(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            CsrfToken csrf) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).header(csrf.getHeaderName(), csrf.getToken())
                .body(inventory.services(tenant.establishment()));
    }

    @GetMapping("/catalog/services/{service}/sessions")
    List<WindowInventory.Session> sessions(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @PathVariable String service, @RequestParam LocalDate date) {
        return inventory.sessions(tenant.establishment(), service, date, clock.instant());
    }

    @PostMapping("/customer/context")
    ResponseEntity<Map<String, String>> context(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @CookieValue(name = CONTEXT, required = false) String cookie,
            HttpServletRequest request, CsrfToken csrf) {
        throttle.checkIp(CONTEXT_IP, tenant.id(), request.getRemoteAddr());
        Instant now = clock.instant();
        var context = authority.establish(tenant.establishment().id(), cookie, now);
        var responseCookie = ResponseCookie.from(CONTEXT, context.cookie()).httpOnly(true).secure(secureCookie)
                .sameSite("Lax").path(request.getContextPath() + "/")
                .maxAge(Duration.between(now, context.expiresAt())).build();
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).header(HttpHeaders.SET_COOKIE, responseCookie.toString())
                .header(HttpHeaders.SET_COOKIE, ResponseCookie.from(CONTEXT, "").maxAge(0)
                        .httpOnly(true).secure(secureCookie).sameSite("Lax")
                        .path(request.getContextPath() + "/api/v1").build().toString())
                .header(csrf.getHeaderName(), csrf.getToken()).body(Map.of("outcome", "CONTEXT_READY"));
    }

    @GetMapping("/catalog/sessions/{id}/availability")
    ResponseEntity<List<WindowInventory.Option>> options(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @PathVariable UUID id, @RequestParam String serviceCode,
            @RequestParam LocalDate date, @CookieValue(name = CONTEXT, required = false) String cookie) {
        var establishment = tenant.establishment();
        Instant now = clock.instant();
        authority.require(establishment.id(), cookie, now);
        return privateResponse(200, inventory.availability(establishment, id, serviceCode, date, now));
    }

    @PostMapping("/bookings")
    ResponseEntity<DeliveryResponse> book(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @CookieValue(name = CONTEXT, required = false) String cookie,
            @RequestHeader(OPERATION_KEY) UUID key, @RequestBody @Valid Book request, HttpServletRequest http) {
        Establishment est = tenant.establishment();
        throttle.checkIp(BOOKING_IP, tenant.id(), http.getRemoteAddr());
        customerLimit(est, cookie, MUTATION);
        return delivered(booking.book(est, cookie, request.selection(), request.customerPolicyVersion(),
                request.customer(),operationKey(key)));
    }

    @PostMapping("/staff/bookings")
    ResponseEntity<?> assisted(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal principal,
            @RequestHeader(OPERATION_KEY) UUID key, @RequestBody @Valid Assisted request, HttpServletRequest http,
            @RequestParam(defaultValue = "false") boolean printable) {
        throttle.checkIp(BOOKING_IP, tenant.id(), http.getRemoteAddr());
        throttle.check(MUTATION, requireStaff(principal));
        Receipt receipt = booking.assist(tenant.establishment(), principal,
                new AssistedSelection(request.booking().selection(), request.recipientReference(), request.verifiedPresent()),
                request.booking().customerPolicyVersion(),request.booking().customer(),request.anonymousCustomer(),
                operationKey(key));
        return printable ? privatePaper(receipt) : delivered(receipt);
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    record LinkedBookingStatus(@JsonUnwrapped BookingService.Status booking, UUID ticketId,
                               String service, LocalDate date, Instant start, Instant end, Instant early,
                               boolean manage, WorkspaceQueries.TicketView ticket, boolean lateArrivalWindowOpen,
                               boolean mayReplace, boolean capacityReduced, String mode) { }

    @GetMapping("/bookings/{id}")
    ResponseEntity<LinkedBookingStatus> status(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @PathVariable UUID id,
            @CookieValue(name = CONTEXT, required = false) String cookie) {
        throttle.checkCustomerStatus(tenant.id(), cookie);
        var view = views.booking(tenant.establishment(), id, cookie);
        return privateResponse(200, new LinkedBookingStatus(view.reservation(), view.ticketId(), view.service(),
                view.date(), view.start(), view.end(), view.early(), view.manage(), view.ticket(), view.lateArrivalWindowOpen(),
                view.mayReplace(), view.capacityReduced(), view.mode()));
    }

    @GetMapping("/customer/visits")
    ResponseEntity<WorkspaceQueries.CustomerVisits> myVisits(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,

            @CookieValue(name = CONTEXT, required = false) String cookie) {
        throttle.checkCustomerStatus(tenant.id(), cookie);
        return privateResponse(200, views.customerVisits(tenant.establishment(), cookie));
    }

    @GetMapping("/bookings/{id}/replacement-options")
    ResponseEntity<BookingService.ReplacementOptions> replacementOptions(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @PathVariable UUID id,
            @RequestParam LocalDate date, @CookieValue(name = CONTEXT, required = false) String cookie) {
        throttle.checkCustomerStatus(tenant.id(), cookie);
        return privateResponse(200, booking.replacementOptions(tenant.establishment(), cookie, id, date));
    }

    @PostMapping("/bookings/{id}/replace")
    ResponseEntity<DeliveryResponse> replaceBooking(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @PathVariable UUID id,
            @CookieValue(name = CONTEXT, required = false) String cookie, @RequestHeader(OPERATION_KEY) UUID key,
            @RequestBody @Valid Book request, HttpServletRequest http) {
        Establishment est = tenant.establishment();
        throttle.checkIp(BOOKING_IP, tenant.id(), http.getRemoteAddr());
        customerLimit(est, cookie, MUTATION);
        return delivered(booking.replaceBooking(est, cookie, id, request.selection(), operationKey(key)));
    }

    record Decline() implements StrictRequest { }

    @PostMapping("/bookings/{id}/decline")
    ResponseEntity<BookingService.Status> decline(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @PathVariable UUID id,
            @CookieValue(name = CONTEXT, required = false) String cookie, @RequestHeader(OPERATION_KEY) UUID key,
            @RequestBody(required = false) Decline request) {
        Establishment est = tenant.establishment();
        customerLimit(est, cookie, MUTATION);
        return privateResponse(200, booking.declineRecovery(est, cookie, id, operationKey(key)));
    }

    @PostMapping("/bookings/{id}/cancel")
    ResponseEntity<BookingService.Status> cancel(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @PathVariable UUID id,
            @CookieValue(name = CONTEXT, required = false) String cookie, @RequestHeader(OPERATION_KEY) UUID key,
            @RequestBody(required = false) @Valid Cancel request) {
        Establishment est = tenant.establishment();
        customerLimit(est, cookie, MUTATION);
        return privateResponse(200, booking.cancel(est, cookie, null, id, reason(request), operationKey(key)).booking());
    }

    @PostMapping("/staff/bookings/{id}/cancel")
    ResponseEntity<BookingService.Status> staffCancel(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @PathVariable UUID id,
            @AuthenticationPrincipal StaffPrincipal principal, @RequestHeader(OPERATION_KEY) UUID key,
            @RequestBody @Valid Cancel request) {
        throttle.check(MUTATION, requireStaff(principal));
        if (request.reason() == null) {
            throw new BusinessProblem(400, "VALIDATION_FAILED", "A cancellation reason is required.");
        }
        return privateResponse(200, booking.cancel(tenant.establishment(), null, principal, id,
                reason(request), operationKey(key)).booking());
    }

    @PostMapping("/customer/credentials/exchange")
    ResponseEntity<CustomerAuthority.Access> exchange(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @CookieValue(name = CONTEXT, required = false) String cookie,
            @RequestBody @Valid Exchange request, HttpServletRequest http) {
        Establishment est = tenant.establishment();
        throttle.checkIp(EXCHANGE_IP, tenant.id(), http.getRemoteAddr());
        customerLimit(est, cookie, BookingThrottle.Limit.EXCHANGE_CONTEXT);
        return privateResponse(200, booking.exchange(est, cookie, request.secret(), request.scope()));
    }

    @PostMapping("/customer/credentials/{id}/replace")
    ResponseEntity<DeliveryResponse> replace(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @PathVariable UUID id, @RequestHeader(OPERATION_KEY) UUID key,
            @CookieValue(name = CONTEXT, required = false) String cookie, @RequestBody @Valid Replace request) {
        Establishment est = tenant.establishment();
        customerLimit(est, cookie, RECOVERY);
        return delivered(booking.replace(est, cookie, id, request.expectedCredentialId(), request.scope(),
                request.reason(), operationKey(key)));
    }

    private void customerLimit(Establishment est, String cookie, BookingThrottle.Limit limit) {
        throttle.check(limit, authority.require(est.id(), cookie, clock.instant()).id());
    }

    private static UUID requireStaff(StaffPrincipal principal) {
        if (principal == null) {
            throw new BusinessProblem(401, "AUTHENTICATION_REQUIRED", "Sign-in required.");
        }
        return principal.id();
    }

    static UUID operationKey(UUID key) {
        if (key.version() != 4 || key.variant() != 2) {
            throw new BusinessProblem(400, "VALIDATION_FAILED", "A random UUID operation key is required.");
        }
        return key;
    }

    private static CancellationReason reason(Cancel request) {
        return request == null || request.reason() == null ? CancellationReason.CUSTOMER_REQUEST : request.reason();
    }

    private static ResponseEntity<DeliveryResponse> delivered(Receipt receipt) {
        var result = receipt.booking();
        return privateResponse(receipt.httpStatus(), new DeliveryResponse(result.id(), result.bookingReference(),
                result.status(), result.claimDeadline(), receipt.credentialId(),
                receipt.delivery() == null ? "UNAVAILABLE" : "AVAILABLE", receipt.delivery(), result.displayNumber()));
    }

    private static ResponseEntity<String> privatePaper(Receipt receipt) {
        var booking = receipt.booking();
        StringBuilder page = new StringBuilder("""
                <!doctype html><html lang="en"><meta charset="utf-8">
                <title>Private booking receipt</title><main><h1>Private booking receipt</h1>
                """);
        page.append("<p>Booking reference: ").append(HtmlUtils.htmlEscape(booking.bookingReference())).append("</p>")
                .append("<p>Booking ID: ").append(booking.id()).append("</p>")
                .append("<p>Arrival deadline (UTC): ").append(booking.claimDeadline()).append("</p>");
        if (booking.displayNumber() != null) {
            page.append("<p>Display number: ").append(booking.displayNumber()).append("</p>");
        }
        if (receipt.delivery() == null) {
            page.append("<p>Credential delivery is unavailable.</p>");
        } else {
            page.append("<p>Hand this receipt privately to the verified customer.</p><dl>");
            for (var grant : receipt.delivery().grants()) {
                page.append("<dt>").append(grant.scope().equals("VIEW") ? "Status credential" : "Management credential")
                        .append("</dt><dd><code>").append(HtmlUtils.htmlEscape(grant.secret())).append("</code></dd>");
            }
            page.append("</dl>");
        }
        return ResponseEntity.status(receipt.httpStatus()).cacheControl(CacheControl.noStore().cachePrivate())
                .contentType(new MediaType("text", "html", java.nio.charset.StandardCharsets.UTF_8))
                .header("Referrer-Policy", "no-referrer").body(page.append("</main></html>").toString());
    }

    static <T> ResponseEntity<T> privateResponse(int status, T value) {
        return ResponseEntity.status(status).cacheControl(CacheControl.noStore().cachePrivate()).body(value);
    }
}
