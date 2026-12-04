package io.queuenexus.identity;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "staff_account")
class StaffAccount {
    @Id
    @JdbcTypeCode(SqlTypes.BINARY)
    @Column(columnDefinition = "BINARY(16)")
    private UUID id;

    @JdbcTypeCode(SqlTypes.BINARY)
    @Column(name = "est_id", nullable = false, columnDefinition = "BINARY(16)")
    private UUID establishmentId;

    @Column(nullable = false, length = 100)
    private String username;

    @Column(nullable = false, length = 100)
    private String passwordHash;

    @Column(nullable = false)
    private boolean enabled;

    @Column(nullable = false)
    private long authVersion;

    @ElementCollection
    @CollectionTable(name = "staff_role", joinColumns = @JoinColumn(name = "staff_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 48)
    private Set<StaffRole> roles = new HashSet<>();

    protected StaffAccount() {
    }

    StaffAccount(UUID establishmentId, String username, String passwordHash, StaffRole initialRole) {
        this.id = UUID.randomUUID();
        this.establishmentId = establishmentId;
        this.username = username;
        this.passwordHash = passwordHash;
        this.enabled = true;
        this.roles.add(initialRole);
    }

    StaffPrincipal principal() {
        return new StaffPrincipal(id, establishmentId, username, passwordHash, enabled, authVersion, roles);
    }

    UUID id() {
        return id;
    }
}
