package io.queuenexus.web.staff;

import io.queuenexus.identity.StaffDirectory;
import io.queuenexus.identity.StaffPrincipal;
import io.queuenexus.tenant.TenantContext;
import java.util.UUID;
import org.springframework.dao.DataAccessException;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.CannotCreateTransactionException;

final class TenantStaffAuthentication implements AuthenticationProvider {
    private final StaffDirectory directory;
    private final PasswordEncoder passwords;
    private final String unavailableHash;

    TenantStaffAuthentication(StaffDirectory directory, PasswordEncoder passwords) {
        this.directory = directory;
        this.passwords = passwords;
        this.unavailableHash = passwords.encode(UUID.randomUUID().toString());
    }

    @Override
    public Authentication authenticate(Authentication request) {
        if (!(request.getDetails() instanceof TenantContext tenant)
                || (!tenant.handlesObligations() && tenant.state() != TenantContext.State.DRAFT)
                || !(request.getCredentials() instanceof String password)) {
            throw badCredentials();
        }
        StaffPrincipal staff = null;
        try {
            staff = directory.login(tenant.id(), request.getName());
        } catch (UsernameNotFoundException ignored) {
            // Still verify a BCrypt hash so an absent account takes the same expensive path.
        } catch (DataAccessException | CannotCreateTransactionException unavailable) {
            throw new InternalAuthenticationServiceException("Staff authentication unavailable", unavailable);
        }
        if (!passwords.matches(password, staff == null ? unavailableHash : staff.getPassword())
                || staff == null || !staff.isEnabled() || staff.getAuthorities().isEmpty()
                || (tenant.state() == TenantContext.State.DRAFT && staff.getAuthorities().stream()
                    .noneMatch(role -> role.getAuthority().equals("ROLE_ADMINISTRATOR")))) {
            throw badCredentials();
        }
        return UsernamePasswordAuthenticationToken.authenticated(staff, null, staff.getAuthorities());
    }

    private static BadCredentialsException badCredentials() {
        return new BadCredentialsException("Staff account unavailable");
    }

    @Override
    public boolean supports(Class<?> type) {
        return UsernamePasswordAuthenticationToken.class.equals(type);
    }
}
