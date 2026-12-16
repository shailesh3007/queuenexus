package io.queuenexus.platform;

import static io.queuenexus.shared.BinaryUuid.bytes;

import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Clock;
import java.util.UUID;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;
import org.springframework.security.crypto.password.PasswordEncoder;

/** Explicit, one-time platform bootstrap. The server-side lock also covers an empty account table. */
@Configuration(proxyBeanMethods = false)
public class PlatformBootstrap {
    @Bean
    ApplicationRunner bootstrapPlatformAdministrator(DataSource dataSource, PasswordEncoder encoder, Clock clock,
            @Value("${queuenexus.platform.bootstrap.enabled:false}") boolean enabled,
            @Value("${queuenexus.platform.bootstrap.username:}") String username,
            @Value("${queuenexus.platform.bootstrap.password:}") String password) {
        return ignored -> {
            if (enabled) initialize(dataSource, encoder, clock, username, password);
        };
    }

    public static void initialize(DataSource source, PasswordEncoder encoder, Clock clock, String username, String password) {
        if (username == null || !username.matches("[a-z0-9][a-z0-9._-]{2,99}") || password == null
                || password.startsWith("replace-with-") || password.strip().length() < 12
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalStateException("Invalid platform bootstrap configuration");
        }
        try (Connection connection = source.getConnection()) {
            var jdbc = new JdbcTemplate(new SingleConnectionDataSource(connection, true));
            if (!Integer.valueOf(1).equals(jdbc.queryForObject("SELECT GET_LOCK('queuenexus.platform.bootstrap', 10)", Integer.class))) {
                throw new IllegalStateException("Platform bootstrap coordination unavailable");
            }
            try {
                connection.setAutoCommit(false);
                try {
                    Integer existing = jdbc.queryForObject("SELECT COUNT(*) FROM platform_admin_account", Integer.class);
                    if (existing != null && existing == 0) {
                        UUID actor = UUID.randomUUID();
                        var now = Timestamp.from(clock.instant());
                        jdbc.update("INSERT INTO platform_admin_account(id,username,password_hash,created_at) VALUES (?,?,?,?)",
                                bytes(actor), username, encoder.encode(password), now);
                        jdbc.update("""
                                INSERT INTO platform_audit(id,actor_id,action,target_kind,target_id,reason,safe_attributes,recorded_at,correlation_id)
                                VALUES (?,?, 'PLATFORM_BOOTSTRAP','PLATFORM_ADMIN',?,'PROTECTED_BOOTSTRAP',JSON_OBJECT(),?,?)
                                """, bytes(UUID.randomUUID()), bytes(actor), bytes(actor), now, bytes(UUID.randomUUID()));
                    }
                    connection.commit();
                } catch (RuntimeException | SQLException failure) {
                    connection.rollback();
                    throw failure;
                }
            } finally {
                jdbc.queryForObject("SELECT RELEASE_LOCK('queuenexus.platform.bootstrap')", Integer.class);
            }
        } catch (SQLException failure) {
            throw new IllegalStateException("Platform bootstrap unavailable", failure);
        }
    }
}
