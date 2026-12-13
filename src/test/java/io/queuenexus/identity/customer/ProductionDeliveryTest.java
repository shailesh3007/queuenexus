package io.queuenexus.identity.customer;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;

import io.queuenexus.reliability.CommandRecords;
import java.time.Duration;
import java.util.Base64;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.transaction.PlatformTransactionManager;

class ProductionDeliveryTest {
    private static final String KEY = Base64.getEncoder().encodeToString(new byte[32]);

    @Test
    void onlyProductionRequiresAnActiveKeyAtStartup() {
        assertThatThrownBy(() -> configure("prod", "", ""))
                .hasMessage("Production requires an active delivery key");
        assertThatCode(() -> configure("local", "", "")).doesNotThrowAnyException();
    }

    @Test
    void productionRejectsInvalidKeyringsAndAcceptsDistinctRotationKeys() {
        assertThatThrownBy(() -> configure("prod", "missing", "current:" + KEY))
                .hasMessage("Active delivery key is missing from the keyring");
        assertThatThrownBy(() -> configure("prod", "current", "current:" + KEY + ",retired:" + KEY))
                .hasMessage("Delivery key material must be distinct across identifiers");
        assertThatThrownBy(() -> configure("prod", "current", "current:" + KEY + ","))
                .hasMessage("Invalid delivery key configuration");
        byte[] previous = new byte[32];
        previous[0] = 1;
        assertThatCode(() -> configure("prod", "current",
                "current:" + KEY + ",retired:" + Base64.getEncoder().encodeToString(previous)))
                .doesNotThrowAnyException();
    }

    private static void configure(String profile, String active, String keyring) {
        var environment = new MockEnvironment();
        environment.setActiveProfiles(profile);
        new CredentialDelivery(mock(JdbcTemplate.class), mock(CommandRecords.class),
                mock(PlatformTransactionManager.class), active, keyring, Duration.ofMinutes(15), environment);
    }
}
