package io.queuenexus.identity;

import io.queuenexus.shared.BinaryUuid;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StaffDirectory {
    private final StaffAccountRepository accounts;
    private final JdbcTemplate jdbc;

    StaffDirectory(StaffAccountRepository accounts, JdbcTemplate jdbc) {
        this.accounts = accounts;
        this.jdbc = jdbc;
    }

    @Transactional(readOnly = true)
    public StaffPrincipal login(UUID establishment, String username) {
        return accounts.findByEstablishmentIdAndUsername(establishment, normalize(username))
                .map(account -> principal(establishment, account))
                .orElseThrow(() -> new UsernameNotFoundException("Staff account unavailable"));
    }

    @Transactional(readOnly = true)
    public Optional<StaffPrincipal> current(UUID establishment, UUID id) {
        return accounts.findByEstablishmentIdAndId(establishment, id)
                .map(account -> principal(establishment, account));
    }

    private StaffPrincipal principal(UUID establishment, StaffAccount account) {
        var roles = jdbc.query("SELECT role FROM staff_role WHERE est_id=? AND staff_id=?",
                (rs, row) -> StaffRole.valueOf(rs.getString(1)), BinaryUuid.bytes(establishment),
                BinaryUuid.bytes(account.id()));
        return account.principal(java.util.Set.copyOf(roles));
    }

    @Transactional(readOnly = true)
    public boolean mayOperateCounter(StaffPrincipal principal, UUID counterId) {
        return current(principal.establishmentId(), principal.id()).filter(principal::hasSameAuthority)
                .filter(account -> account.getAuthorities().stream().anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_RECEPTIONIST")
                                || authority.getAuthority().equals("ROLE_COUNTER_OPERATOR")))
                .filter(account -> Boolean.TRUE.equals(jdbc.queryForObject("""
                        SELECT EXISTS(SELECT 1 FROM staff_counter
                            WHERE est_id = ? AND staff_id = ? AND counter_id = ?)
                        """, Boolean.class, BinaryUuid.bytes(account.establishmentId()),
                        BinaryUuid.bytes(account.id()), BinaryUuid.bytes(counterId))))
                .isPresent();
    }

    static String normalize(String username) {
        return username.strip().toLowerCase(Locale.ROOT);
    }
}
