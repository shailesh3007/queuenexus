package io.queuenexus.web.api;

import static io.queuenexus.web.api.BookingApi.OPERATION_KEY;
import static io.queuenexus.web.api.BookingApi.operationKey;
import static io.queuenexus.web.api.BookingApi.privateResponse;

import io.queuenexus.booking.WindowInventory;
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
import io.queuenexus.policy.DispatchPolicy.Mode;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/staff")
class StaffOperationsApi {
    record Provision(@NotBlank @Size(max = 100) String username, @NotBlank @Size(max = 72) String password,
                     @NotNull StaffRole role) implements BookingApi.StrictRequest {
        @Override public String toString() { return "Provision[private]"; }
    }
    record Configuration(Mode policy, UUID counterId, @Size(max = 100) String counterLabel,
                         @NotNull @PositiveOrZero Long expectedVersion) implements BookingApi.StrictRequest { }
    record StaffChange(@NotNull StaffAdministration.Action action, @NotNull StaffAdministration.Reason reason,
                       StaffRole role, UUID counterId) implements BookingApi.StrictRequest { }
    record Declaration(@NotNull HoldReason reason) implements BookingApi.StrictRequest { }
    record Observation(@NotBlank String reference, UUID ticketId, UUID counterId, @NotNull Instant observedAt,
                       @NotNull EventOutcome outcome, @NotNull EventReason reason,
                       String resolvesReference) implements BookingApi.StrictRequest { }
    record Verification(@NotNull Boolean verified) implements BookingApi.StrictRequest { }

    private final StaffAdministration administration;
    private final WindowInventory inventory;
    private final OfflineReconciliation reconciliation;
    private final RetentionMaintenance retention;

    StaffOperationsApi(StaffAdministration administration, WindowInventory inventory, OfflineReconciliation reconciliation,
                       RetentionMaintenance retention) {
        this.administration = administration;
        this.inventory = inventory;
        this.reconciliation = reconciliation;
        this.retention = retention;
    }

    @GetMapping("/admin/retention")
    ResponseEntity<RetentionMaintenance.Counts> retentionPreview(@AuthenticationPrincipal StaffPrincipal caller) {
        return privateResponse(200, retention.preview(inventory.establishment().id(), caller));
    }

    @PostMapping("/admin/provision")
    ResponseEntity<StaffAdministration.Provisioned> provision(@AuthenticationPrincipal StaffPrincipal caller,
            @RequestHeader(OPERATION_KEY) UUID key, @RequestBody @Valid Provision request) {
        return privateResponse(201, administration.provision(inventory.establishment().id(), caller, request.username(),
                request.password(), request.role(), operationKey(key)));
    }

    @GetMapping("/admin/config")
    ResponseEntity<StaffAdministration.ConfigState> configuration(@AuthenticationPrincipal StaffPrincipal caller) {
        return privateResponse(200, administration.configuration(inventory.establishment().id(), caller));
    }

    @PostMapping("/admin/config")
    ResponseEntity<StaffAdministration.ConfigState> configure(@AuthenticationPrincipal StaffPrincipal caller,
            @RequestHeader(OPERATION_KEY) UUID key, @RequestBody @Valid Configuration request) {
        return privateResponse(200, administration.configure(inventory.establishment().id(), caller,
                new StaffAdministration.ConfigChange(request.policy(), request.counterId(), request.counterLabel(),
                        request.expectedVersion()), operationKey(key)));
    }

    @PostMapping("/admin/retention")
    ResponseEntity<RetentionMaintenance.Counts> retentionCleanup(@AuthenticationPrincipal StaffPrincipal caller,
            @RequestHeader(OPERATION_KEY) UUID key, @RequestBody @Valid Verification request) {
        if (!request.verified()) throw io.queuenexus.shared.BusinessProblem.conflict(
                "INVALID_STATE_TRANSITION", "Review the retention preview before running a cleanup batch.");
        return privateResponse(200, retention.clean(inventory.establishment().id(), caller, operationKey(key)));
    }

    @GetMapping("/incidents/current")
    ResponseEntity<OfflineReconciliation.Hold> incident(@AuthenticationPrincipal StaffPrincipal caller) {
        return privateResponse(200, reconciliation.status(inventory.establishment().id(), caller));
    }

    @PostMapping("/incidents")
    ResponseEntity<OfflineReconciliation.Hold> declare(@AuthenticationPrincipal StaffPrincipal caller,
            @RequestHeader(OPERATION_KEY) UUID key, @RequestBody @Valid Declaration request) {
        return privateResponse(201, reconciliation.declare(inventory.establishment().id(), caller, request.reason(), operationKey(key)));
    }

    @PostMapping("/incidents/{id}/observe")
    ResponseEntity<OfflineReconciliation.Recorded> observe(@AuthenticationPrincipal StaffPrincipal caller,
            @PathVariable UUID id, @RequestHeader(OPERATION_KEY) UUID key, @RequestBody @Valid Observation request) {
        var event = new OfflineReconciliation.Event(request.reference(), request.ticketId(), request.counterId(),
                request.observedAt(), request.outcome(), request.reason(), request.resolvesReference());
        return privateResponse(200, reconciliation.observe(inventory.establishment().id(), caller, id, event, operationKey(key)));
    }

    @PostMapping("/incidents/{id}/resolve")
    ResponseEntity<OfflineReconciliation.Released> resolve(@AuthenticationPrincipal StaffPrincipal caller,
            @PathVariable UUID id, @RequestHeader(OPERATION_KEY) UUID key, @RequestBody @Valid Verification request) {
        return privateResponse(200, reconciliation.release(inventory.establishment().id(), caller, id, request.verified(), operationKey(key)));
    }

    @PostMapping("/admin/accounts/{id}/access")
    ResponseEntity<StaffAdministration.Result> change(@AuthenticationPrincipal StaffPrincipal caller, @PathVariable UUID id,
            @RequestHeader(OPERATION_KEY) UUID key, @RequestBody @Valid StaffChange request) {
        return privateResponse(200, administration.change(inventory.establishment().id(), caller, id,
                new StaffAdministration.Change(request.action(), request.reason(), request.role(), request.counterId()),
                operationKey(key)));
    }

    @GetMapping("/admin/audit")
    ResponseEntity<List<StaffAdministration.AuditEntry>> administrativeAudit(@AuthenticationPrincipal StaffPrincipal caller) {
        return privateResponse(200, administration.audit(inventory.establishment().id(), caller, true));
    }

    @GetMapping("/operations/audit")
    ResponseEntity<List<StaffAdministration.AuditEntry>> operationalAudit(@AuthenticationPrincipal StaffPrincipal caller) {
        return privateResponse(200, administration.audit(inventory.establishment().id(), caller, false));
    }
}
