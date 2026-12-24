package io.queuenexus.web.api;

import io.queuenexus.tenant.TenantContext;
import org.springframework.web.bind.annotation.RequestAttribute;
import static io.queuenexus.web.api.BookingApi.CONTEXT;
import static io.queuenexus.web.api.BookingApi.OPERATION_KEY;
import static io.queuenexus.web.api.BookingApi.operationKey;
import static io.queuenexus.web.api.BookingApi.privateResponse;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.queuenexus.booking.WindowInventory;
import io.queuenexus.application.query.WorkspaceQueries;
import io.queuenexus.identity.StaffPrincipal;
import io.queuenexus.identity.customer.CredentialDelivery.Credentials;
import io.queuenexus.queue.QueueService;
import io.queuenexus.queue.QueueService.Admission;
import io.queuenexus.queue.QueueService.AssignmentStatus;
import io.queuenexus.queue.QueueService.CallResult;
import io.queuenexus.queue.QueueService.CoordinatedCall;
import io.queuenexus.queue.QueueService.CounterMode;
import io.queuenexus.queue.QueueService.CounterStatus;
import io.queuenexus.queue.QueueService.Correction;
import io.queuenexus.queue.QueueService.CorrectionKind;
import io.queuenexus.queue.QueueService.DisruptionReason;
import io.queuenexus.queue.QueueService.ExpectedState;
import io.queuenexus.queue.QueueService.RemedyReason;
import io.queuenexus.queue.QueueService.EarlyVerification;
import io.queuenexus.queue.QueueService.PriorityAction;
import io.queuenexus.queue.QueueService.PriorityReason;
import io.queuenexus.queue.QueueService.Resolution;
import io.queuenexus.queue.QueueService.SessionReason;
import io.queuenexus.queue.QueueService.SessionStatus;
import io.queuenexus.queue.QueueService.TicketStatus;
import io.queuenexus.queue.QueueService.TicketReceipt;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.time.LocalDate;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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

@RestController
@RequestMapping("/api/v1")
class QueueApi {
    record AdmissionRequest(@NotNull UUID sessionId, @NotNull LocalDate businessDate,
                            @NotNull @Pattern(regexp = "[A-Za-z0-9_-]{1,32}") String serviceCode,
                            boolean verifiedPresent, Long customerPolicyVersion,
                            io.queuenexus.identity.customer.CustomerCapturePolicy.Data customer)
            implements BookingApi.StrictRequest {
        @Override public String toString() { return "AdmissionRequest[private]"; }
        Admission admission() {
            return new Admission(sessionId, serviceCode, businessDate, verifiedPresent);
        }
    }

    record ConversionRequest(@NotNull UUID sessionId, @NotNull LocalDate businessDate,
                             @NotNull @Pattern(regexp = "[A-Za-z0-9_-]{1,32}") String serviceCode,
                             boolean verifiedPresent, boolean consent) implements BookingApi.StrictRequest {
        Admission admission() {
            return new Admission(sessionId, serviceCode, businessDate, verifiedPresent);
        }
    }

    record CoordinateRequest(@NotEmpty List<@NotNull UUID> counterIds) implements BookingApi.StrictRequest { }

    enum CorrectionAction { REMEDY }
    record RemedyRequest(@NotNull CorrectionAction action, @NotNull UUID reservationId,
                         @NotNull UUID expectedTicketId, boolean verifiedPresent, @NotNull RemedyReason reason)
            implements BookingApi.StrictRequest { }
    record Withdrawal(boolean consent) implements BookingApi.StrictRequest { }

    record VerifiedPresence(boolean verified) implements BookingApi.StrictRequest { }

    record EmptyCall() implements BookingApi.StrictRequest { }
    record Transition(@NotNull ExpectedState expectedState) implements BookingApi.StrictRequest { }
    record CounterChange(@NotNull CounterMode expectedState, @NotNull CounterMode state,
                         @NotNull DisruptionReason reason) implements BookingApi.StrictRequest { }
    record Disruption(@NotNull DisruptionReason reason) implements BookingApi.StrictRequest { }
    record InterruptionResolution(@NotNull Resolution resolution, @NotNull DisruptionReason reason,
                                  boolean verified, Instant actualCompletion) implements BookingApi.StrictRequest { }
    record VerifiedCorrection(@NotNull CorrectionKind reason, boolean verified, UUID assignmentId,
                              UUID destinationSessionId, @Pattern(regexp = "[A-Za-z0-9_-]{1,32}") String destinationService)
            implements BookingApi.StrictRequest { }
    record Finalization(@NotNull SessionReason reason) implements BookingApi.StrictRequest { }
    record Unserved(@NotNull UUID ticketId, @NotNull SessionReason reason) implements BookingApi.StrictRequest { }

    record PriorityRequest(@NotNull PriorityAction action, @NotNull PriorityReason reason)
            implements BookingApi.StrictRequest { }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    record TicketResponse(UUID ticketId, long displayNumber, String status, Credentials delivery) { }

    private final QueueService queue;
    private final WindowInventory inventory;
    private final BookingThrottle throttle;
    private final WorkspaceQueries views;

    QueueApi(QueueService queue, WindowInventory inventory, BookingThrottle throttle, WorkspaceQueries views) {
        this.queue = queue;
        this.inventory = inventory;
        this.throttle = throttle;
        this.views = views;
    }

    @PostMapping("/staff/bookings/{id}/check-in")
    ResponseEntity<TicketResponse> claim(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal caller, @PathVariable UUID id,
            @RequestHeader(OPERATION_KEY) UUID key, @RequestBody @Valid AdmissionRequest request) {
        return privateResponse(201, response(queue.claim(tenant.id(), caller, id, request.admission(), operationKey(key))));
    }

    @PostMapping("/staff/bookings/{id}/verify-early")
    ResponseEntity<EarlyVerification> verifyEarly(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal caller, @PathVariable UUID id,
            @RequestHeader(OPERATION_KEY) UUID key, @RequestBody @Valid AdmissionRequest request) {
        return privateResponse(200, queue.verifyEarly(tenant.id(), caller, id, request.admission(), operationKey(key)));
    }

    @PostMapping("/staff/bookings/{id}/convert-early")
    ResponseEntity<TicketResponse> convertEarly(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal caller, @PathVariable UUID id,
            @RequestHeader(OPERATION_KEY) UUID key, @RequestBody @Valid ConversionRequest request) {
        return privateResponse(201, response(queue.convertEarly(tenant.id(), caller, id, request.admission(),
                request.consent(), operationKey(key))));
    }

    @PostMapping("/staff/bookings/{id}/admit-late")
    ResponseEntity<TicketResponse> admitLate(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal caller, @PathVariable UUID id,
            @RequestHeader(OPERATION_KEY) UUID key, @RequestBody @Valid AdmissionRequest request) {
        return privateResponse(201, response(queue.admitLate(tenant.id(), caller, id, request.admission(), operationKey(key))));
    }

    @GetMapping("/staff/tickets/lookup")
    ResponseEntity<WorkspaceQueries.ReceptionTicket> lookupTicket(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal caller,
            @RequestParam LocalDate date, @RequestParam long displayNumber) {
        return privateResponse(200, views.lookupTicket(tenant.establishment(), caller, date, displayNumber));
    }

    @PostMapping("/staff/tickets/{id}/return")
    ResponseEntity<TicketStatus> returnTicket(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal caller, @PathVariable UUID id,
            @RequestHeader(OPERATION_KEY) UUID key, @RequestBody VerifiedPresence request) {
        return privateResponse(200, queue.returnTicket(tenant.id(), caller, id, request.verified(), operationKey(key)));
    }

    @PostMapping("/staff/tickets/{id}/absence")
    ResponseEntity<TicketStatus> markAbsent(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal caller, @PathVariable UUID id,
            @RequestHeader(OPERATION_KEY) UUID key, @RequestBody VerifiedPresence request) {
        return privateResponse(200, queue.markAbsent(tenant.id(), caller, id, request.verified(), operationKey(key)));
    }

    @PostMapping("/staff/tickets/{id}/withdraw")
    ResponseEntity<TicketStatus> withdraw(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal caller, @PathVariable UUID id,
            @RequestHeader(OPERATION_KEY) UUID key, @RequestBody Withdrawal request) {
        return privateResponse(200, queue.withdraw(tenant.id(), caller, id, request.consent(), operationKey(key)));
    }

    @PostMapping("/staff/corrections")
    ResponseEntity<TicketStatus> remedyClaim(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal caller,
            @RequestHeader(OPERATION_KEY) UUID key, @RequestBody @Valid RemedyRequest request) {
        return privateResponse(200, queue.remedyClaim(tenant.id(), caller, request.reservationId(),
                request.expectedTicketId(), request.verifiedPresent(), request.reason(), operationKey(key)));
    }

    @PostMapping("/staff/corrections/{id}")
    ResponseEntity<TicketStatus> correct(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal caller, @PathVariable UUID id,
            @RequestHeader(OPERATION_KEY) UUID key, @RequestBody @Valid VerifiedCorrection request) {
        return privateResponse(200, queue.correct(tenant.id(), caller, id, new Correction(request.reason(),
                request.verified(), request.assignmentId(), request.destinationSessionId(), request.destinationService()),
                operationKey(key)));
    }

    @GetMapping("/staff/sessions")
    ResponseEntity<List<SessionStatus>> sessions(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal caller, @RequestParam LocalDate date) {
        return privateResponse(200, queue.sessions(tenant.id(), caller, date));
    }

    @PostMapping("/staff/sessions/{id}/finalize")
    ResponseEntity<SessionStatus> finalizeSession(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal caller, @PathVariable UUID id,
            @RequestHeader(OPERATION_KEY) UUID key, @RequestBody @Valid Finalization request) {
        return privateResponse(200, queue.finalizeSession(tenant.id(), caller, id, request.reason(), operationKey(key)));
    }

    @GetMapping("/staff/sessions/{id}/unserved-candidates")
    ResponseEntity<List<TicketStatus>> unservedCandidates(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal caller, @PathVariable UUID id) {
        return privateResponse(200, queue.unservedCandidates(tenant.id(), caller, id));
    }

    @PostMapping("/staff/sessions/{id}/resolve-unserved")
    ResponseEntity<SessionStatus> resolveUnserved(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal caller, @PathVariable UUID id,
            @RequestHeader(OPERATION_KEY) UUID key, @RequestBody @Valid Unserved request) {
        return privateResponse(200, queue.resolveUnserved(tenant.id(), caller, id, request.ticketId(),
                request.reason(), operationKey(key)));
    }

    @PostMapping("/staff/walk-ins")
    ResponseEntity<?> walk(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal caller, @RequestHeader(OPERATION_KEY) UUID key,
            @RequestBody @Valid AdmissionRequest request, @RequestParam(defaultValue = "false") boolean printable) {
        var receipt = queue.walk(tenant.id(), caller, request.admission(),request.customerPolicyVersion(),
                request.customer(),operationKey(key));
        return printable ? paper(receipt) : privateResponse(201, response(receipt));
    }

    record PrivateTicket(UUID ticketId, long displayNumber, String status, String service, LocalDate date, String counter,
                         boolean capacityReduced) { }

    @GetMapping("/tickets/{id}")
    ResponseEntity<PrivateTicket> status(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @PathVariable UUID id, @CookieValue(name = CONTEXT, required = false) String cookie) {
        throttle.checkCustomerStatus(tenant.id(), cookie);
        var view = views.ticket(tenant.establishment(), id, cookie);
        return privateResponse(200, new PrivateTicket(id, view.displayNumber(), view.status(), view.service(),
                view.date(), view.counter(), view.capacityReduced()));
    }

    @PostMapping("/staff/tickets/{id}/priority")
    ResponseEntity<TicketStatus> priority(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal caller, @PathVariable UUID id,
            @RequestHeader(OPERATION_KEY) UUID key, @RequestBody @Valid PriorityRequest request) {
        return privateResponse(200, queue.priority(tenant.id(), caller, id, request.action(),
                request.reason(), operationKey(key)));
    }

    @PostMapping("/staff/counters/{id}/call-next")
    ResponseEntity<CallResult> call(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal caller, @PathVariable UUID id,
            @RequestHeader(OPERATION_KEY) UUID key, @RequestBody(required = false) EmptyCall empty) {
        return privateResponse(200, queue.callNext(tenant.id(), caller, id, operationKey(key)));
    }

    @PostMapping("/staff/counters/{id}/early-call")
    ResponseEntity<CallResult> earlyCall(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal caller, @PathVariable UUID id,
            @RequestHeader(OPERATION_KEY) UUID key, @RequestBody(required = false) EmptyCall empty) {
        return privateResponse(200, queue.earlyCall(tenant.id(), caller, id, operationKey(key)));
    }

    @PostMapping("/staff/counters/{id}/state")
    ResponseEntity<CounterStatus> counterMode(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal caller, @PathVariable UUID id,
            @RequestHeader(OPERATION_KEY) UUID key, @RequestBody @Valid CounterChange request) {
        return privateResponse(200, queue.counterMode(tenant.id(), caller, id, request.expectedState(),
                request.state(), request.reason(), operationKey(key)));
    }

    @PostMapping("/staff/assignments/{id}/interrupt")
    ResponseEntity<AssignmentStatus> interrupt(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal caller, @PathVariable UUID id,
            @RequestHeader(OPERATION_KEY) UUID key, @RequestBody @Valid Disruption request) {
        return privateResponse(200, queue.interrupt(tenant.id(), caller, id, request.reason(), operationKey(key)));
    }

    @PostMapping("/staff/assignments/{id}/release")
    ResponseEntity<AssignmentStatus> release(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal caller, @PathVariable UUID id,
            @RequestHeader(OPERATION_KEY) UUID key, @RequestBody @Valid Disruption request) {
        return privateResponse(200, queue.release(tenant.id(), caller, id, request.reason(), operationKey(key)));
    }

    @PostMapping("/staff/assignments/{id}/resolve")
    ResponseEntity<AssignmentStatus> resolve(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal caller, @PathVariable UUID id,
            @RequestHeader(OPERATION_KEY) UUID key, @RequestBody @Valid InterruptionResolution request) {
        return privateResponse(200, queue.resolve(tenant.id(), caller, id, request.resolution(),
                request.reason(), request.verified(), request.actualCompletion(), operationKey(key)));
    }

    @PostMapping("/staff/dispatch/coordinated")
    ResponseEntity<List<CoordinatedCall>> coordinate(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal caller,
            @RequestHeader(OPERATION_KEY) UUID key, @RequestBody @Valid CoordinateRequest request) {
        return privateResponse(200, queue.coordinate(tenant.id(), caller, request.counterIds(), operationKey(key)));
    }

    @PostMapping("/staff/assignments/{id}/start")
    ResponseEntity<AssignmentStatus> start(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal caller, @PathVariable UUID id,
            @RequestHeader(OPERATION_KEY) UUID key, @RequestBody @Valid Transition request) {
        return privateResponse(200, queue.start(tenant.id(), caller, id, request.expectedState(), operationKey(key)));
    }

    @PostMapping("/staff/assignments/{id}/complete")
    ResponseEntity<AssignmentStatus> complete(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal caller, @PathVariable UUID id,
            @RequestHeader(OPERATION_KEY) UUID key, @RequestBody @Valid Transition request) {
        return privateResponse(200, queue.complete(tenant.id(), caller, id, request.expectedState(), operationKey(key)));
    }


    private static TicketResponse response(TicketReceipt receipt) {
        var ticket = receipt.ticket();
        return new TicketResponse(ticket.ticketId(), ticket.displayNumber(), ticket.status(), receipt.delivery());
    }

    private static ResponseEntity<String> paper(TicketReceipt receipt) {
        var ticket = receipt.ticket();
        String credential = receipt.delivery() == null ? "<p>Credential delivery is unavailable.</p>"
                : "<p>Status credential <code>" + HtmlUtils.htmlEscape(receipt.delivery().grants().getFirst().secret())
                        + "</code></p>";
        String page = """
                <!doctype html><html lang="en"><meta charset="utf-8"><title>Private walk-in receipt</title>
                <main><h1>Private walk-in receipt</h1><p>Display number %d</p><p>Ticket ID %s</p>%s</main></html>
                """.formatted(ticket.displayNumber(), ticket.ticketId(), credential);
        return ResponseEntity.status(201).cacheControl(CacheControl.noStore().cachePrivate())
                .contentType(new MediaType("text", "html", java.nio.charset.StandardCharsets.UTF_8))
                .header("Referrer-Policy", "no-referrer").body(page);
    }
}
