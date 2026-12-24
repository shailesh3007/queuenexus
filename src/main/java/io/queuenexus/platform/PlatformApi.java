package io.queuenexus.platform;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/platform/api/v1")
public class PlatformApi {
    private final PlatformClients clients;
    private final io.queuenexus.identity.PasswordManagement passwords;
    PlatformApi(PlatformClients clients,io.queuenexus.identity.PasswordManagement passwords) { this.clients=clients; this.passwords=passwords; }
    record PasswordChange(String currentPassword,String newPassword,String confirmPassword) {
        @com.fasterxml.jackson.annotation.JsonAnySetter
        public void unknown(String name,Object value) { throw new IllegalArgumentException("Unexpected request field"); }
        @Override public String toString() { return "PasswordChange[private]"; }
    }
    private PlatformSecurity.Principal actor(HttpServletRequest request) { return (PlatformSecurity.Principal)request.getAttribute(PlatformSecurity.PlatformFilter.ACTOR); }
    private static <T> ResponseEntity<T> response(int status,T body) { return ResponseEntity.status(status).cacheControl(CacheControl.noStore().cachePrivate()).body(body); }
    @GetMapping("/clients") ResponseEntity<?> list(HttpServletRequest r) { return response(200,clients.list(actor(r))); }
    @GetMapping("/clients/{id}") ResponseEntity<?> client(HttpServletRequest r,@PathVariable UUID id) { return response(200,clients.detail(actor(r),id)); }
    @GetMapping("/audit") ResponseEntity<?> audit(HttpServletRequest r) { return response(200,clients.audit(actor(r))); }
    @PostMapping("/clients") ResponseEntity<?> create(HttpServletRequest r,@RequestHeader("Idempotency-Key") UUID key,@RequestBody PlatformClients.Create body) { return response(201,clients.create(actor(r),key,body)); }
    @PostMapping("/clients/{id}/entitlement") ResponseEntity<?> entitlement(HttpServletRequest r,@PathVariable UUID id,@RequestHeader("Idempotency-Key") UUID key,@RequestBody PlatformClients.Change body) { return response(200,clients.entitlement(actor(r),key,id,body)); }
    @PostMapping("/clients/{id}/lifecycle") ResponseEntity<?> lifecycle(HttpServletRequest r,@PathVariable UUID id,@RequestHeader("Idempotency-Key") UUID key,@RequestBody PlatformClients.Change body) { return response(200,clients.lifecycle(actor(r),key,id,body)); }
    @GetMapping("/clients/{id}/ceiling") ResponseEntity<?> ceiling(HttpServletRequest r,@PathVariable UUID id) { return response(200,clients.ceiling(actor(r),id)); }
    @PostMapping("/clients/{id}/ceiling") ResponseEntity<?> ceiling(HttpServletRequest r,@PathVariable UUID id,@RequestHeader("Idempotency-Key") UUID key,@RequestBody PlatformClients.Ceiling body) { return response(200,clients.ceiling(actor(r),key,id,body)); }
    @PostMapping("/clients/{id}/admin") ResponseEntity<?> admin(HttpServletRequest r,@PathVariable UUID id,@RequestHeader("Idempotency-Key") UUID key,@RequestBody PlatformClients.InitialAdmin body) { return response(201,clients.initialAdmin(actor(r),key,id,body)); }
    @GetMapping("/clients/{id}/featured") ResponseEntity<?> featured(HttpServletRequest r,@PathVariable UUID id) { return response(200,clients.featured(actor(r),id)); }
    @PostMapping("/clients/{id}/featured") ResponseEntity<?> featured(HttpServletRequest r,@PathVariable UUID id,@RequestHeader("Idempotency-Key") UUID key,@RequestBody PlatformClients.FeaturedChange body) { return response(200,clients.featured(actor(r),key,id,body)); }
    @PostMapping("/account/password") ResponseEntity<?> password(HttpServletRequest r,@RequestBody PasswordChange body) {
        var current=actor(r);
        if(current==null || body==null) throw io.queuenexus.shared.BusinessProblem.forbidden();
        var changed=passwords.platformChange(current.id(),current.version(),body.currentPassword(),body.newPassword(),body.confirmPassword());
        var invalidate=(Runnable)r.getAttribute(PlatformSecurity.PlatformFilter.INVALIDATE);
        if(invalidate!=null) invalidate.run();
        return response(200,changed);
    }
}
