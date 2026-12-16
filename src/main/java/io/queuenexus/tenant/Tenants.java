package io.queuenexus.tenant;

import static io.queuenexus.shared.BinaryUuid.bytes;
import static io.queuenexus.shared.BinaryUuid.fromBytes;

import io.queuenexus.booking.WindowInventory.Establishment;
import io.queuenexus.shared.BusinessProblem;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class Tenants {
    private final JdbcTemplate jdbc;

    public Tenants(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<TenantContext> resolve(String slug) {
        if (!TenantSlug.valid(slug)) return Optional.empty();
        return jdbc.query("""
                SELECT id, tenant_slug, zone, lifecycle_state, manual_entitlement_state FROM establishment
                WHERE tenant_slug=?
                """, (rs, row) -> new TenantContext(fromBytes(rs.getBytes(1)), rs.getString(2),
                ZoneId.of(rs.getString(3)), TenantContext.State.valueOf(rs.getString(4)),
                "ACTIVE".equals(rs.getString(5))), slug).stream().findFirst();
    }

    public List<Establishment> obligationTenants() {
        return jdbc.query("""
                SELECT id,zone FROM establishment
                WHERE lifecycle_state='SUSPENDED' OR (lifecycle_state='ACTIVE' AND manual_entitlement_state='ACTIVE')
                ORDER BY id
                """, (rs, row) -> new Establishment(fromBytes(rs.getBytes(1)), ZoneId.of(rs.getString(2))));
    }

    public void requireIntake(UUID establishment) { requireIntake(jdbc, establishment); }

    public static void requireSetup(JdbcTemplate jdbc, UUID establishment) {
        if (!Boolean.TRUE.equals(jdbc.queryForObject("""
                SELECT EXISTS(SELECT 1 FROM establishment WHERE id=? AND
                    (lifecycle_state='DRAFT' OR (lifecycle_state='ACTIVE' AND manual_entitlement_state='ACTIVE')))
                """, Boolean.class, bytes(establishment)))) {
            throw BusinessProblem.forbidden();
        }
    }

    public static void requireIntake(JdbcTemplate jdbc, UUID establishment) {
        if (!Boolean.TRUE.equals(jdbc.queryForObject("""
                SELECT EXISTS(SELECT 1 FROM establishment
                WHERE id=? AND lifecycle_state='ACTIVE' AND manual_entitlement_state='ACTIVE')
                """, Boolean.class, bytes(establishment)))) {
            throw BusinessProblem.forbidden();
        }
    }
}
