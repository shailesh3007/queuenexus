package io.queuenexus.tenant;

import java.util.Map;
import java.util.UUID;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationInfo;
import org.flywaydb.core.api.MigrationState;
import org.flywaydb.core.api.MigrationVersion;
import org.springframework.boot.flyway.autoconfigure.FlywayMigrationStrategy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration(proxyBeanMethods = false)
class TenantSchemaStartup {
    @Bean
    FlywayMigrationStrategy verifiedTenantSchema(Environment environment) {
        return flyway -> migrate(flyway, environment);
    }

    private static void migrate(Flyway configured, Environment environment) {
        var target = configured.getConfiguration().getTarget();
        if (target.compareTo(MigrationVersion.fromVersion("20")) < 0) {
            throw invalid("The tenant-aware application requires schema V20");
        }
        var defaults = inputs("FRESH", "00000000-0000-0000-0000-000000000000",
                "fresh", "fresh", "DRAFT", "INACTIVE");
        var inspection = withInputs(configured, defaults);
        MigrationInfo[] applied = inspection.info().applied();
        requireContiguous(applied);
        if (applied.length == 20) {
            inspection.validate();
            return; // Startup against a migrated schema does not depend on original mapping inputs.
        }
        if (applied.length > 13 && applied.length != 17 && applied.length != 18 && applied.length != 19) {
            throw invalid("An incomplete SaaS migration needs reviewed recovery");
        }
        if (applied.length >= 17) {
            if (inspection.migrate().migrationsExecuted != 20 - applied.length
                    || inspection.info().applied().length != 20) {
                throw invalid("Schema V20 was not reached");
            }
            requireContiguous(inspection.info().applied());
            return;
        }
        var jdbc = new JdbcTemplate(configured.getConfiguration().getDataSource());
        String mode = environment.getProperty("queuenexus.migration.mode", "FRESH");
        Map<String, String> validated = switch (mode) {
            case "FRESH" -> {
                if (applied.length > 0 && establishmentCount(jdbc) != 0) {
                    throw invalid("FRESH requires an empty establishment table");
                }
                yield defaults;
            }
            case "LEGACY_UPGRADE" -> legacyInputs(environment, jdbc, applied.length);
            default -> throw invalid("Choose FRESH or LEGACY_UPGRADE");
        };
        if (applied.length == 13) {
            LegacyTenantPreflight.verify(jdbc, mode, validated.get("saas_legacy_establishment_uuid"),
                    validated.get("saas_legacy_establishment_code"));
        }
        var migrating = withInputs(configured, validated);
        if (migrating.migrate().migrationsExecuted != 20 - applied.length) {
            throw invalid("Unexpected migration count");
        }
        requireContiguous(migrating.info().applied());
        if (migrating.info().applied().length != 20) throw invalid("Schema V20 was not reached");
        verifyMapping(jdbc, validated);
    }

    private static Flyway withInputs(Flyway configured, Map<String, String> values) {
        return Flyway.configure().configuration(configured.getConfiguration())
                .placeholders(values).cleanDisabled(true).target("20").load();
    }

    private static void requireContiguous(MigrationInfo[] applied) {
        if (applied.length > 20) throw invalid("Unexpected schema version");
        for (int i = 0; i < applied.length; i++) {
            if (applied[i].getState() != MigrationState.SUCCESS
                    || !MigrationVersion.fromVersion(Integer.toString(i + 1)).equals(applied[i].getVersion())) {
                throw invalid("Unexpected or unsuccessful Flyway history");
            }
        }
    }

    private static Map<String, String> legacyInputs(Environment env, JdbcTemplate jdbc, int versions) {
        if (versions != 13) throw invalid("Legacy upgrade requires verified V13 history");
        String uuid = env.getProperty("queuenexus.migration.legacy-uuid", "");
        String code = env.getProperty("queuenexus.migration.legacy-code", "");
        String slug = env.getProperty("queuenexus.migration.legacy-slug", "");
        String state = env.getProperty("queuenexus.migration.legacy-lifecycle", "");
        String entitlement = env.getProperty("queuenexus.migration.legacy-entitlement", "");
        if (!uuid.matches("[0-9a-f]{8}(-[0-9a-f]{4}){3}-[0-9a-f]{12}")
                || !UUID.fromString(uuid).toString().equals(uuid)
                || !code.matches("[a-z0-9]+(?:-[a-z0-9]+)*") || code.length() > 48
                || !TenantSlug.valid(slug) || !state.equals("ACTIVE") || !entitlement.equals("ACTIVE")) {
            throw invalid("Legacy mapping inputs are invalid");
        }
        if (establishmentCount(jdbc) != 1 || jdbc.queryForObject("""
                SELECT COUNT(*) FROM establishment
                WHERE id=UUID_TO_BIN(?,0) AND CAST(code AS BINARY)=CAST(? AS BINARY)
                """, Integer.class, uuid, code) != 1) {
            throw invalid("Legacy mapping must identify the only existing establishment");
        }
        return inputs("LEGACY_UPGRADE", uuid, code, slug, state, entitlement);
    }

    private static int establishmentCount(JdbcTemplate jdbc) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM establishment", Integer.class);
    }

    private static void verifyMapping(JdbcTemplate jdbc, Map<String, String> values) {
        if ("FRESH".equals(values.get("saas_bootstrap_mode"))) {
            if (establishmentCount(jdbc) != 0) throw invalid("Fresh migration produced an establishment");
            return;
        }
        if (establishmentCount(jdbc) != 1 || jdbc.queryForObject("""
                SELECT COUNT(*) FROM establishment WHERE id=UUID_TO_BIN(?,0)
                AND CAST(code AS BINARY)=CAST(? AS BINARY) AND tenant_slug=? AND lifecycle_state=?
                AND manual_entitlement_state=? AND first_activated_at IS NOT NULL
                """, Integer.class, values.get("saas_legacy_establishment_uuid"), values.get("saas_legacy_establishment_code"),
                values.get("saas_legacy_slug"), values.get("saas_legacy_lifecycle"), values.get("saas_legacy_entitlement")) != 1) {
            throw invalid("Legacy mapping failed verification");
        }
    }

    private static Map<String, String> inputs(String mode, String uuid, String code, String slug,
                                               String state, String entitlement) {
        return Map.of("saas_bootstrap_mode", mode, "saas_legacy_establishment_uuid", uuid,
                "saas_legacy_establishment_code", code, "saas_legacy_slug", slug,
                "saas_legacy_lifecycle", state, "saas_legacy_entitlement", entitlement);
    }

    private static IllegalStateException invalid(String message) {
        return new IllegalStateException(message);
    }
}
