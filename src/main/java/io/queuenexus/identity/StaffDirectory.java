package io.queuenexus.identity;

import io.queuenexus.shared.BinaryUuid;
import java.nio.ByteBuffer;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StaffDirectory implements UserDetailsService {
    private final StaffAccountRepository accounts;
    private final JdbcTemplate jdbc;
    private final String establishmentCode;

    StaffDirectory(StaffAccountRepository accounts, JdbcTemplate jdbc,
                   @Value("${QUEUENEXUS_ESTABLISHMENT_CODE:demo}") String establishmentCode) {
        this.accounts = accounts;
        this.jdbc = jdbc;
        this.establishmentCode = establishmentCode;
    }

    @Override
    @Transactional(readOnly = true)
    public StaffPrincipal loadUserByUsername(String username) {
        return jdbc.query("SELECT id FROM establishment WHERE code = ?",
                        (rs, row) -> ByteBuffer.wrap(rs.getBytes(1)), establishmentCode)
                .stream().findFirst()
                .map(bytes -> new UUID(bytes.getLong(), bytes.getLong()))
                .flatMap(id -> accounts.findByEstablishmentIdAndUsername(id, normalize(username)))
                .map(StaffAccount::principal)
                .orElseThrow(() -> new UsernameNotFoundException("Staff account unavailable"));
    }

    @Transactional(readOnly = true)
    public Optional<StaffPrincipal> current(UUID id) {
        return accounts.findById(id).map(StaffAccount::principal);
    }

    @Transactional(readOnly = true)
    public boolean mayOperateCounter(StaffPrincipal principal, UUID counterId) {
        return current(principal.id()).filter(principal::hasSameAuthority)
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
