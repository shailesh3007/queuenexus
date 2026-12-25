package io.queuenexus.web.api;

import io.queuenexus.tenant.TenantContext;
import org.springframework.web.bind.annotation.RequestAttribute;
import static io.queuenexus.web.api.BookingApi.OPERATION_KEY;
import static io.queuenexus.web.api.BookingApi.operationKey;
import static io.queuenexus.web.api.BookingApi.privateResponse;

import io.queuenexus.booking.WindowInventory;
import io.queuenexus.booking.BookingService;
import io.queuenexus.booking.BookingService.AssistedCredentialReceipt;
import io.queuenexus.booking.BookingService.ReplacementReason;
import io.queuenexus.identity.customer.CustomerAuthority.Scope;
import io.queuenexus.identity.customer.CustomerCapturePolicy;
import io.queuenexus.identity.RetentionMaintenance;
import io.queuenexus.identity.StaffAdministration;
import io.queuenexus.identity.StaffPrincipal;
import io.queuenexus.identity.StaffRole;
import io.queuenexus.queue.OfflineReconciliation;
import io.queuenexus.queue.OfflineReconciliation.EventOutcome;
import io.queuenexus.queue.OfflineReconciliation.EventReason;
import io.queuenexus.queue.OfflineReconciliation.HoldReason;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Pattern;
import io.queuenexus.policy.DispatchPolicy.Mode;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import jakarta.servlet.http.HttpServletRequest;
import io.queuenexus.shared.BusinessProblem;
import static io.queuenexus.web.api.BookingThrottle.Limit.RECOVERY;
import static io.queuenexus.web.api.BookingThrottle.Limit.RECOVERY_IP;

@RestController
@RequestMapping("/api/v1/staff")
class StaffOperationsApi {
    record Provision(@NotBlank @Size(max = 100) String username, @NotBlank @Size(max = 72) String password,
                     @NotNull StaffRole role) implements BookingApi.StrictRequest {
        @Override public String toString() { return "Provision[private]"; }
    }
    record Configuration(Mode policy, UUID counterId, @Size(max = 100) String counterLabel,
                         @NotNull @PositiveOrZero Long expectedVersion) implements BookingApi.StrictRequest { }
    record ProfileChange(@Size(max=100) String name, String primaryColor, String accentColor,
                         boolean updateBranding, @NotNull @PositiveOrZero Long expectedVersion) implements BookingApi.StrictRequest { }
    record PermissionChange(@NotNull UUID staffId, @NotBlank String permission, boolean grant) implements BookingApi.StrictRequest { }
    record ServiceChange(UUID id, String code, String label, Integer durationMinutes, Boolean enabled,
                         @NotNull @PositiveOrZero Long expectedVersion) implements BookingApi.StrictRequest { }
    record CounterChange(@NotBlank String action, UUID counterId, String code, String label, UUID serviceId,
                         @NotNull @PositiveOrZero Long expectedVersion) implements BookingApi.StrictRequest { }
    record SessionService(UUID serviceId, io.queuenexus.policy.DispatchPolicy.BookingMode mode, Integer arrivalWindowMinutes,
                          Integer bookingCutoffMinutesBeforeSlot,
                          Instant sequenceBookingCutoff, Instant sequenceAdmissionCutoff) { }
    record SessionStaffing(UUID counterId, Instant startsAt, Instant endsAt) { }
    record SessionChange(@NotNull java.time.LocalDate businessDate, @NotNull Instant opensAt, @NotNull Instant scheduledEndAt,
                         @NotNull Instant graceSupportUntil, Instant ordinaryCutoffAt, Instant lateRecoveryCutoffAt,
                         int reservationPercent, int walkInPercent, int bufferPercent, List<UUID> counterIds,
                         @Size(max=100) List<SessionStaffing> staffedIntervals,
                         @NotNull @Size(min=1,max=100) List<SessionService> services, @NotNull @PositiveOrZero Long expectedVersion)
            implements BookingApi.StrictRequest { }
    record InventoryChange(@NotNull UUID inventoryId, @PositiveOrZero Integer unitCapacity, Boolean suspended,
                           @NotNull @PositiveOrZero Long expectedVersion) implements BookingApi.StrictRequest { }
    record StaffChange(@NotNull StaffAdministration.Action action, @NotNull StaffAdministration.Reason reason,
                       StaffRole role, UUID counterId) implements BookingApi.StrictRequest { }
    record Declaration(@NotNull HoldReason reason) implements BookingApi.StrictRequest { }
    record Observation(@NotBlank String reference, UUID ticketId, UUID counterId, @NotNull Instant observedAt,
                       @NotNull EventOutcome outcome, @NotNull EventReason reason,
                       String resolvesReference) implements BookingApi.StrictRequest { }
    record Verification(@NotNull Boolean verified) implements BookingApi.StrictRequest { }
    record CredentialRecovery(@NotNull @Pattern(regexp="RESERVATION|TICKET") String targetKind,
            @NotNull UUID visitId, @NotNull UUID proofCredentialId,
            @NotBlank @Size(min=43,max=43) @Pattern(regexp="[A-Za-z0-9_-]{43}") String privateCredential,
            @NotNull Scope replacementScope, @NotNull ReplacementReason reason,
            @NotNull Boolean customerRequested, @NotNull Boolean confirmed) implements BookingApi.StrictRequest {
        @Override public String toString() { return "CredentialRecovery[private]"; }
    }

    private final StaffAdministration administration;
    private final WindowInventory inventory;
    private final OfflineReconciliation reconciliation;
    private final RetentionMaintenance retention;
    private final BookingService booking;
    private final BookingThrottle throttle;
    private final CustomerCapturePolicy customerPolicy;

    StaffOperationsApi(StaffAdministration administration, WindowInventory inventory, OfflineReconciliation reconciliation,
                       RetentionMaintenance retention, BookingService booking, BookingThrottle throttle,
                       CustomerCapturePolicy customerPolicy) {
        this.administration = administration;
        this.inventory = inventory;
        this.reconciliation = reconciliation;
        this.retention = retention;
        this.booking = booking;
        this.throttle = throttle;
        this.customerPolicy = customerPolicy;
    }

    @GetMapping("/admin/customer-policy")
    ResponseEntity<CustomerCapturePolicy.Policy> customerPolicy(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal caller) {
        return privateResponse(200, customerPolicy.getManaged(tenant.id(),caller));
    }

    @PostMapping("/admin/customer-policy")
    ResponseEntity<CustomerCapturePolicy.Policy> customerPolicy(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal caller, @RequestHeader(OPERATION_KEY) UUID key,
            @RequestBody @Valid CustomerCapturePolicy.Change change) {
        return privateResponse(200, customerPolicy.update(tenant.id(),caller,change,operationKey(key)));
    }

    @PostMapping("/credentials/recovery")
    ResponseEntity<AssistedCredentialReceipt> recoverCredential(
            @RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal caller, @RequestHeader(OPERATION_KEY) UUID key,
            @RequestBody @Valid CredentialRecovery request, HttpServletRequest http) {
        if (caller == null) throw new BusinessProblem(401, "AUTHENTICATION_REQUIRED", "Sign-in required.");
        throttle.check(RECOVERY, caller.id());
        throttle.checkIp(RECOVERY_IP, tenant.id(), http.getRemoteAddr());
        return privateResponse(200, booking.recoverCredential(tenant.establishment(), caller,
                request.targetKind(), request.visitId(), request.proofCredentialId(), request.privateCredential(),
                request.replacementScope(), request.reason(), request.customerRequested(), request.confirmed(),
                operationKey(key)));
    }

    @GetMapping("/admin/retention")
    ResponseEntity<RetentionMaintenance.Counts> retentionPreview(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal caller) {
        return privateResponse(200, retention.preview(tenant.establishment().id(), caller));
    }

    @PostMapping("/admin/provision")
    ResponseEntity<StaffAdministration.Provisioned> provision(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal caller,
            @RequestHeader(OPERATION_KEY) UUID key, @RequestBody @Valid Provision request) {
        return privateResponse(201, administration.provision(tenant.establishment().id(), caller, request.username(),
                request.password(), request.role(), operationKey(key)));
    }

    @GetMapping("/admin/config")
    ResponseEntity<StaffAdministration.ConfigState> configuration(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal caller) {
        return privateResponse(200, administration.configuration(tenant.establishment().id(), caller));
    }

    @GetMapping("/admin/profile")
    ResponseEntity<StaffAdministration.Profile> profile(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal caller) {
        return privateResponse(200,administration.profile(tenant.id(),caller));
    }

    @PostMapping("/admin/profile")
    ResponseEntity<StaffAdministration.Profile> profile(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal caller,@RequestHeader(OPERATION_KEY) UUID key,@RequestBody @Valid ProfileChange request) {
        return privateResponse(200,administration.configureProfile(tenant.id(),caller,
                new StaffAdministration.ProfileChange(request.name(),request.primaryColor(),request.accentColor(),request.updateBranding(),request.expectedVersion()),operationKey(key)));
    }

    @PostMapping("/admin/permissions")
    ResponseEntity<StaffAdministration.PermissionResult> permission(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal caller,@RequestHeader(OPERATION_KEY) UUID key,@RequestBody @Valid PermissionChange request) {
        return privateResponse(200,administration.changePermission(tenant.id(),caller,
                new StaffAdministration.PermissionChange(request.staffId(),request.permission(),request.grant()),operationKey(key)));
    }

    @GetMapping("/admin/services")
    ResponseEntity<List<StaffAdministration.ServiceView>> services(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal caller) { return privateResponse(200,administration.services(tenant.id(),caller)); }

    @PostMapping("/admin/services")
    ResponseEntity<StaffAdministration.ServiceResult> service(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal caller,@RequestHeader(OPERATION_KEY) UUID key,@RequestBody @Valid ServiceChange request) {
        return privateResponse(200,administration.configureService(tenant.id(),caller,new StaffAdministration.ServiceChange(
                request.id(),request.code(),request.label(),request.durationMinutes(),request.enabled(),request.expectedVersion()),operationKey(key)));
    }

    @GetMapping("/admin/counters")
    ResponseEntity<List<StaffAdministration.CounterView>> counters(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal caller) { return privateResponse(200,administration.counters(tenant.id(),caller)); }

    @PostMapping("/admin/counters")
    ResponseEntity<StaffAdministration.CounterResult> counter(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal caller,@RequestHeader(OPERATION_KEY) UUID key,@RequestBody @Valid CounterChange request) {
        return privateResponse(200,administration.configureCounter(tenant.id(),caller,new StaffAdministration.CounterChange(
                request.action(),request.counterId(),request.code(),request.label(),request.serviceId(),request.expectedVersion()),operationKey(key)));
    }

    @GetMapping("/admin/staff")
    ResponseEntity<List<StaffAdministration.StaffView>> staff(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal caller) { return privateResponse(200,administration.staff(tenant.id(),caller)); }

    @GetMapping("/admin/capabilities")
    ResponseEntity<List<String>> capabilities(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal caller) { return privateResponse(200,administration.capabilities(tenant.id(),caller)); }

    @GetMapping("/admin/reports")
    ResponseEntity<StaffAdministration.AdminReport> reports(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal caller,@RequestParam java.time.LocalDate from,@RequestParam java.time.LocalDate through) {
        return privateResponse(200,administration.report(tenant.id(),caller,from,through));
    }

    @GetMapping("/admin/inventory")
    ResponseEntity<List<StaffAdministration.InventoryView>> inventory(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal caller,@RequestParam java.time.LocalDate from,@RequestParam java.time.LocalDate through) {
        return privateResponse(200,administration.inventory(tenant.id(),caller,from,through));
    }

    @PostMapping("/admin/sessions")
    ResponseEntity<StaffAdministration.SessionResult> session(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal caller,@RequestHeader(OPERATION_KEY) UUID key,@RequestBody @Valid SessionChange request) {
        var services=request.services().stream().map(s->new StaffAdministration.SessionServiceConfig(s.serviceId(),s.mode(),s.arrivalWindowMinutes(),s.bookingCutoffMinutesBeforeSlot(),s.sequenceBookingCutoff(),s.sequenceAdmissionCutoff())).toList();
        var staffing=request.staffedIntervals()==null?null:request.staffedIntervals().stream().map(i->new StaffAdministration.SessionStaffing(i.counterId(),i.startsAt(),i.endsAt())).toList();
        return privateResponse(201,administration.createSession(tenant.id(),caller,new StaffAdministration.SessionChange(request.businessDate(),request.opensAt(),request.scheduledEndAt(),request.graceSupportUntil(),request.ordinaryCutoffAt(),request.lateRecoveryCutoffAt(),request.reservationPercent(),request.walkInPercent(),request.bufferPercent(),request.counterIds(),staffing,services,request.expectedVersion()),operationKey(key)));
    }

    @RequestMapping(path="/admin/sessions/{sessionId}", method={RequestMethod.PUT,RequestMethod.POST})
    ResponseEntity<StaffAdministration.SessionResult> updateSession(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal caller,@PathVariable UUID sessionId,@RequestHeader(OPERATION_KEY) UUID key,
            @RequestBody @Valid SessionChange request) {
        var services=request.services().stream().map(s->new StaffAdministration.SessionServiceConfig(s.serviceId(),s.mode(),s.arrivalWindowMinutes(),s.bookingCutoffMinutesBeforeSlot(),s.sequenceBookingCutoff(),s.sequenceAdmissionCutoff())).toList();
        var staffing=request.staffedIntervals()==null?null:request.staffedIntervals().stream().map(i->new StaffAdministration.SessionStaffing(i.counterId(),i.startsAt(),i.endsAt())).toList();
        return privateResponse(200,administration.updateSession(tenant.id(),caller,sessionId,new StaffAdministration.SessionChange(request.businessDate(),request.opensAt(),request.scheduledEndAt(),request.graceSupportUntil(),request.ordinaryCutoffAt(),request.lateRecoveryCutoffAt(),request.reservationPercent(),request.walkInPercent(),request.bufferPercent(),request.counterIds(),staffing,services,request.expectedVersion()),operationKey(key)));
    }

    @PostMapping("/admin/inventory")
    ResponseEntity<StaffAdministration.InventoryResult> configureInventory(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal caller,@RequestHeader(OPERATION_KEY) UUID key,@RequestBody @Valid InventoryChange request) {
        return privateResponse(200,administration.configureInventory(tenant.id(),caller,
                new StaffAdministration.InventoryChange(request.inventoryId(),request.unitCapacity(),request.suspended(),request.expectedVersion()),operationKey(key)));
    }

    @PostMapping("/admin/config")
    ResponseEntity<StaffAdministration.ConfigState> configure(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal caller,
            @RequestHeader(OPERATION_KEY) UUID key, @RequestBody @Valid Configuration request) {
        return privateResponse(200, administration.configure(tenant.establishment().id(), caller,
                new StaffAdministration.ConfigChange(request.policy(), request.counterId(), request.counterLabel(),
                        request.expectedVersion()), operationKey(key)));
    }

    @PostMapping("/admin/retention")
    ResponseEntity<RetentionMaintenance.Counts> retentionCleanup(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal caller,
            @RequestHeader(OPERATION_KEY) UUID key, @RequestBody @Valid Verification request) {
        if (!request.verified()) throw io.queuenexus.shared.BusinessProblem.conflict(
                "INVALID_STATE_TRANSITION", "Review the retention preview before running a cleanup batch.");
        return privateResponse(200, retention.clean(tenant.establishment().id(), caller, operationKey(key)));
    }

    @GetMapping("/incidents/current")
    ResponseEntity<OfflineReconciliation.Hold> incident(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal caller) {
        return privateResponse(200, reconciliation.status(tenant.establishment().id(), caller));
    }

    @PostMapping("/incidents")
    ResponseEntity<OfflineReconciliation.Hold> declare(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal caller,
            @RequestHeader(OPERATION_KEY) UUID key, @RequestBody @Valid Declaration request) {
        return privateResponse(201, reconciliation.declare(tenant.establishment().id(), caller, request.reason(), operationKey(key)));
    }

    @PostMapping("/incidents/{id}/observe")
    ResponseEntity<OfflineReconciliation.Recorded> observe(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal caller,
            @PathVariable UUID id, @RequestHeader(OPERATION_KEY) UUID key, @RequestBody @Valid Observation request) {
        var event = new OfflineReconciliation.Event(request.reference(), request.ticketId(), request.counterId(),
                request.observedAt(), request.outcome(), request.reason(), request.resolvesReference());
        return privateResponse(200, reconciliation.observe(tenant.establishment().id(), caller, id, event, operationKey(key)));
    }

    @PostMapping("/incidents/{id}/resolve")
    ResponseEntity<OfflineReconciliation.Released> resolve(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal caller,
            @PathVariable UUID id, @RequestHeader(OPERATION_KEY) UUID key, @RequestBody @Valid Verification request) {
        return privateResponse(200, reconciliation.release(tenant.establishment().id(), caller, id, request.verified(), operationKey(key)));
    }

    @PostMapping("/admin/accounts/{id}/access")
    ResponseEntity<StaffAdministration.Result> change(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal caller, @PathVariable UUID id,
            @RequestHeader(OPERATION_KEY) UUID key, @RequestBody @Valid StaffChange request) {
        return privateResponse(200, administration.change(tenant.establishment().id(), caller, id,
                new StaffAdministration.Change(request.action(), request.reason(), request.role(), request.counterId()),
                operationKey(key)));
    }

    @GetMapping("/admin/audit")
    ResponseEntity<List<StaffAdministration.AuditEntry>> administrativeAudit(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal caller) {
        return privateResponse(200, administration.audit(tenant.establishment().id(), caller, true));
    }

    @GetMapping("/operations/audit")
    ResponseEntity<List<StaffAdministration.AuditEntry>> operationalAudit(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal caller) {
        return privateResponse(200, administration.audit(tenant.establishment().id(), caller, false));
    }
}
