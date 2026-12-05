package io.queuenexus.application.command;

import io.queuenexus.booking.WindowFixture;
import io.queuenexus.config.SyntheticConfiguration;
import io.queuenexus.identity.StaffBootstrap;
import java.time.Clock;
import java.time.ZoneId;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.transaction.support.TransactionTemplate;

@Configuration(proxyBeanMethods = false)
@Profile("(local | demo) & !prod")
@ConditionalOnProperty(name = "queuenexus.bootstrap.enabled", havingValue = "true")
public class DemoBootstrap {
    @Bean
    ApplicationRunner seedSyntheticConfiguration(SyntheticConfiguration configuration, TransactionTemplate transaction,
            StaffBootstrap staff, Environment environment, WindowFixture windows, Clock clock,
            @Value("${queuenexus.booking.seed:false}") boolean seedWindows,
            @Value("${queuenexus.establishment-zone}") ZoneId zone,
            @Value("${queuenexus.bootstrap.admin-username}") String username) {
        return args -> transaction.executeWithoutResult(status -> {
            UUID establishment = configuration.seed(zone);
            if (seedWindows) {
                windows.seed(establishment, zone, clock.instant());
                String receptionist = environment.getProperty("QUEUENEXUS_DEMO_RECEPTIONIST_USERNAME", "");
                if (!receptionist.isBlank()) {
                    staff.ensureDemoReceptionist(establishment, receptionist,
                            environment.getProperty("QUEUENEXUS_DEMO_RECEPTIONIST_PASSWORD"));
                }
            }
            if (!username.isBlank()) {
                staff.ensureAdministrator(establishment, username,
                        environment.getProperty("QUEUENEXUS_BOOTSTRAP_ADMIN_PASSWORD"));
            }
        });
    }
}
