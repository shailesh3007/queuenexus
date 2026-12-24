package io.queuenexus.web.api;

import io.queuenexus.identity.PasswordManagement;
import io.queuenexus.identity.StaffPrincipal;
import io.queuenexus.tenant.TenantContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/staff")
class AccountPasswordApi {
    record Change(@NotBlank String currentPassword,@NotBlank String newPassword,
                  @NotBlank String confirmPassword) implements BookingApi.StrictRequest {
        @Override public String toString() { return "Change[private]"; }
    }
    record Reset(@NotBlank String temporaryPassword,@NotBlank String confirmPassword)
            implements BookingApi.StrictRequest {
        @Override public String toString() { return "Reset[private]"; }
    }
    private final PasswordManagement passwords;
    AccountPasswordApi(PasswordManagement passwords) { this.passwords=passwords; }

    @PostMapping("/account/password")
    ResponseEntity<?> change(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal actor,@RequestBody @Valid Change input,HttpServletRequest request) {
        if (actor==null || !tenant.id().equals(actor.establishmentId()))
            throw io.queuenexus.shared.BusinessProblem.forbidden();
        var changed=passwords.staffChange(actor,input.currentPassword(),input.newPassword(),input.confirmPassword());
        var session=request.getSession(false);
        if(session!=null) session.invalidate();
        org.springframework.security.core.context.SecurityContextHolder.clearContext();
        return BookingApi.privateResponse(200,changed);
    }

    @PostMapping("/admin/accounts/{id}/password-reset")
    ResponseEntity<?> reset(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant,
            @AuthenticationPrincipal StaffPrincipal actor,@PathVariable UUID id,
            @RequestHeader(BookingApi.OPERATION_KEY) UUID key,@RequestBody @Valid Reset input) {
        if(actor==null || !tenant.id().equals(actor.establishmentId()))
            throw io.queuenexus.shared.BusinessProblem.forbidden();
        return BookingApi.privateResponse(200,passwords.reset(actor,id,input.temporaryPassword(),
                input.confirmPassword(),BookingApi.operationKey(key)));
    }
}
