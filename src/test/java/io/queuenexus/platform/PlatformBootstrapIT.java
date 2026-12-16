package io.queuenexus.platform;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.util.List;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.mysql.MySQLContainer;

@SpringBootTest
@ActiveProfiles("local")
class PlatformBootstrapIT {
    private static final MySQLContainer MYSQL = io.queuenexus.testsupport.IntegrationMySql.create();
    @Autowired DataSource source;
    @Autowired JdbcTemplate jdbc;
    @Autowired PasswordEncoder encoder;
    @Autowired Clock clock;

    @DynamicPropertySource
    static void settings(DynamicPropertyRegistry p) {
        MYSQL.start();
        p.add("spring.datasource.url", MYSQL::getJdbcUrl);
        p.add("spring.datasource.username", MYSQL::getUsername);
        p.add("spring.datasource.password", MYSQL::getPassword);
        p.add("queuenexus.booking.maintenance-enabled", () -> "false");
        p.add("queuenexus.queue.maintenance-enabled", () -> "false");
    }

    @Test
    void protectedBootstrapValidatesSerializesAndDoesNotOverwrite() throws Exception {
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM platform_admin_account", Integer.class)).isZero();
        assertThatThrownBy(() -> PlatformBootstrap.initialize(source, encoder, clock, "bad name", "a valid synthetic password"))
                .isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> PlatformBootstrap.initialize(source, encoder, clock, "valid-admin", "short"))
                .isInstanceOf(IllegalStateException.class);
        var barrier = new CyclicBarrier(2);
        try (var pool = Executors.newVirtualThreadPerTaskExecutor()) {
            var attempts = List.of("first-admin", "second-admin").stream().map(name -> pool.submit(() -> {
                barrier.await(10, TimeUnit.SECONDS);
                PlatformBootstrap.initialize(source, encoder, clock, name, "synthetic-password-123");
                return true;
            })).toList();
            for (var attempt : attempts) assertThat(attempt.get(30, TimeUnit.SECONDS)).isTrue();
        }
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM platform_admin_account", Integer.class)).isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM platform_audit WHERE action='PLATFORM_BOOTSTRAP'", Integer.class)).isEqualTo(1);
        String encoded = jdbc.queryForObject("SELECT password_hash FROM platform_admin_account", String.class);
        assertThat(encoder.matches("synthetic-password-123", encoded)).isTrue();
        PlatformBootstrap.initialize(source, encoder, clock, "other-admin", "different-password-123");
        assertThat(jdbc.queryForObject("SELECT password_hash FROM platform_admin_account", String.class)).isEqualTo(encoded);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM platform_audit", Integer.class)).isEqualTo(1);
    }
}
