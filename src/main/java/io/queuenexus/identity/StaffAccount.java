package io.queuenexus.identity;

import jakarta.persistence.*;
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

    @Column(nullable = false)
    private boolean mustChangePassword;

    protected StaffAccount() {
    }

    StaffAccount(UUID establishmentId, String username, String passwordHash) {
        this(establishmentId,username,passwordHash,false);
    }

    StaffAccount(UUID establishmentId, String username, String passwordHash, boolean temporary) {
        this.id = UUID.randomUUID();
        this.establishmentId = establishmentId;
        this.username = username;
        this.passwordHash = passwordHash;
        this.enabled = true;
        this.mustChangePassword = temporary;
    }

    StaffPrincipal principal(Set<StaffRole> roles) {
        return new StaffPrincipal(id, establishmentId, username, passwordHash, enabled, authVersion, roles, mustChangePassword);
    }

    UUID id() {
        return id;
    }
}
