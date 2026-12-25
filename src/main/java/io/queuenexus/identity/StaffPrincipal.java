package io.queuenexus.identity;

import java.util.Collection;
import java.util.Set;
import java.util.UUID;
import org.springframework.security.core.CredentialsContainer;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

public final class StaffPrincipal implements UserDetails, CredentialsContainer {
    private final UUID id;
    private final UUID establishmentId;
    private final String username;
    private transient String passwordHash;
    private final boolean enabled;
    private final long revision;
    private final Set<StaffRole> roles;
    private final boolean mustChangePassword;

    public StaffPrincipal(UUID id, UUID establishmentId, String username, String passwordHash,
                          boolean enabled, long revision, Set<StaffRole> roles) {
        this(id, establishmentId, username, passwordHash, enabled, revision, roles, false);
    }

    public StaffPrincipal(UUID id, UUID establishmentId, String username, String passwordHash,
                          boolean enabled, long revision, Set<StaffRole> roles, boolean mustChangePassword) {
        this.id = id;
        this.establishmentId = establishmentId;
        this.username = username;
        this.passwordHash = passwordHash;
        this.enabled = enabled;
        this.revision = revision;
        this.roles = Set.copyOf(roles);
        this.mustChangePassword = mustChangePassword;
    }

    public UUID id() { return id; }
    public UUID establishmentId() { return establishmentId; }
    public long revision() { return revision; }
    public boolean mustChangePassword() { return mustChangePassword; }

    public boolean hasSameAuthority(StaffPrincipal current) {
        return current.enabled && id.equals(current.id)
                && establishmentId.equals(current.establishmentId)
                && revision == current.revision && roles.equals(current.roles);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return roles.stream().sorted().map(role -> new SimpleGrantedAuthority("ROLE_" + role.name())).toList();
    }

    @Override public String getUsername() { return username; }
    @Override public String getPassword() { return passwordHash; }
    @Override public boolean isEnabled() { return enabled; }
    @Override public void eraseCredentials() { passwordHash = null; }
}
