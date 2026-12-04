package io.queuenexus.identity;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class StaffPrincipalTest {
    @Test
    void detectsRevocationAndErasesCredentialMaterial() {
        UUID staff = UUID.randomUUID();
        UUID establishment = UUID.randomUUID();
        StaffPrincipal principal = new StaffPrincipal(staff, establishment, "operator", "fixture-hash",
                true, 0, Set.of(StaffRole.COUNTER_OPERATOR));
        principal.eraseCredentials();
        assertThat(principal.getPassword()).isNull();
        assertThat(principal.hasSameAuthority(new StaffPrincipal(staff, establishment, "operator", null,
                true, 1, Set.of(StaffRole.COUNTER_OPERATOR)))).isFalse();
        assertThat(principal.hasSameAuthority(new StaffPrincipal(staff, establishment, "operator", null,
                false, 0, Set.of(StaffRole.COUNTER_OPERATOR)))).isFalse();
    }
}
