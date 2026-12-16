package io.queuenexus.web.api;

import io.queuenexus.tenant.TenantContext;
import org.springframework.web.bind.annotation.RequestAttribute;
import static io.queuenexus.web.api.BookingApi.privateResponse;

import io.queuenexus.application.query.WorkspaceQueries;
import io.queuenexus.booking.WindowInventory;
import io.queuenexus.identity.StaffPrincipal;
import io.queuenexus.shared.BusinessProblem;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
class WorkspaceApi {
    private final WorkspaceQueries views;
    private final WindowInventory inventory;
    private final Clock clock;

    WorkspaceApi(WorkspaceQueries views, WindowInventory inventory, Clock clock) {
        this.views = views;
        this.inventory = inventory;
        this.clock = clock;
    }

    @GetMapping("/catalog/calendar")
    ResponseEntity<WindowInventory.Calendar> calendar(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant) {
        return privateResponse(200, inventory.calendar(tenant.establishment(), clock.instant()));
    }

    @GetMapping("/staff/bookings/availability")
    ResponseEntity<List<WindowInventory.Option>> receptionAvailability(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal principal,
            @RequestParam UUID sessionId, @RequestParam String serviceCode, @RequestParam LocalDate date) {
        var est = views.reception(tenant.establishment(), principal);
        return privateResponse(200, inventory.availability(est, sessionId, serviceCode, date, clock.instant()));
    }

    @GetMapping("/staff/bookings/lookup")
    ResponseEntity<WorkspaceQueries.ReceptionBooking> lookup(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal principal,
            @RequestParam String reference) {
        views.reception(tenant.establishment(), principal);
        if (!reference.matches("B-[0-9a-fA-F]{8}(?:-[0-9a-fA-F]{4}){3}-[0-9a-fA-F]{12}")) {
            throw new BusinessProblem(400, "VALIDATION_FAILED", "Enter the complete booking reference.");
        }
        return privateResponse(200, views.lookup(tenant.establishment(), principal, UUID.fromString(reference.substring(2))));
    }

    @GetMapping("/staff/dashboard")
    ResponseEntity<WorkspaceQueries.Dashboard> dashboard(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal principal,
            @RequestParam(required = false) UUID counter) {
        return privateResponse(200, views.dashboard(tenant.establishment(), principal, counter));
    }
}
