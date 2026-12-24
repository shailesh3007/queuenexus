package io.queuenexus.identity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import io.queuenexus.QueueNexusApplication;
import io.queuenexus.shared.BinaryUuid;
import jakarta.persistence.EntityManager;
import jakarta.servlet.ServletContext;
import java.time.Instant;
import java.nio.ByteBuffer;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.web.server.servlet.context.ServletWebServerApplicationContext;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.mysql.MySQLContainer;

@ActiveProfiles("local")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class FoundationIT {
    private static final String ADMIN = "s00-admin";
    private static final String PASSWORD = UUID.randomUUID().toString();
    private static final UUID ESTABLISHMENT = UUID.fromString("6714aca1-fa01-4d7f-9ce9-cc5000000001");

    @Autowired JdbcTemplate jdbc;
    @Autowired EntityManager entityManager;
    @Autowired StaffAccountRepository accounts;
    @Autowired StaffDirectory directory;
    @Autowired TransactionTemplate transactions;
    @Autowired MockMvc mvc;
    @Autowired PasswordEncoder encoder;
    @Autowired ServletContext servletContext;

    @DynamicPropertySource
    static void settings(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", Database::url);
        registry.add("spring.datasource.username", Database::username);
        registry.add("spring.datasource.password", Database::password);
        registry.add("queuenexus.bootstrap.enabled", () -> "true");
        registry.add("queuenexus.bootstrap.admin-username", () -> ADMIN);
        registry.add("QUEUENEXUS_BOOTSTRAP_ADMIN_PASSWORD", () -> PASSWORD);
    }

    @Test
    void migrationsAndSyntheticTopologyArePresent() {
        String version = jdbc.queryForObject("select version()", String.class);
        if (Database.CONTAINER != null) {
            assertThat(version.split("-", 2)[0]).isEqualTo("8.4.13");
        } else {
            assertThat(version).startsWith("8.");
        }
        assertThat(jdbc.queryForObject("select @@transaction_isolation", String.class)).isEqualTo("READ-COMMITTED");
        assertThat(jdbc.queryForObject("select count(*) from flyway_schema_history where version = '1' and success", Integer.class))
                .isEqualTo(1);
        assertThat(jdbc.queryForObject("select count(*) from flyway_schema_history where version = '13' and success", Integer.class))
                .isEqualTo(1);
        assertThat(jdbc.queryForObject("select count(*) from service", Integer.class)).isEqualTo(2);
        assertThat(jdbc.queryForObject("select count(*) from counter_service", Integer.class)).isEqualTo(3);
        assertThat(jdbc.queryForObject("select count(*) from counter_service cs join counter c on c.id=cs.counter_id where c.code='C2'", Integer.class))
                .isEqualTo(1);
    }

    @Test
    void foundationalTablesUseInnoDbAndCodesAreCaseSensitive() {
        assertThat(jdbc.queryForList("""
                select table_name from information_schema.tables
                where table_schema = database() and engine = 'InnoDB'
                """, String.class)).containsExactlyInAnyOrder(
                "establishment", "est_coordination", "service", "counter", "counter_service",
                "staff_account", "staff_role", "staff_counter", "business_audit", "flyway_schema_history",
                "operating_session", "staffed_interval", "session_service", "booking_inventory",
                "anonymous_context", "replacement_chain", "sequence_cursor", "reservation", "quota_movement",
                "customer_credential", "context_grant", "operation_outcome", "credential_nonce_cursor",
                "credential_delivery", "credential_delivery_grant", "display_issue", "ticket",
                "eligibility_episode", "claim_attempt", "dispatch_record", "assignment", "bypass_event", "missed_visit_recovery", "recovery_state",
                "reconciliation_incident", "offline_observation", "platform_admin_account", "platform_audit",
                "tenant_permission_ceiling", "tenant_permission_grant", "featured_client_profile", "platform_operation_outcome",
                "tenant_customer_policy", "tenant_customer");
        assertThat(jdbc.queryForObject("select count(*) from establishment where code='DEMO'", Integer.class)).isZero();
        assertThat(jdbc.queryForObject("select count(*) from service where code='registration'", Integer.class)).isZero();
        assertThat(jdbc.queryForObject("select count(*) from counter where code='c1'", Integer.class)).isZero();
    }

    @Test
    void bcryptAndUuidRoundTripAcrossJpaAndJdbc() {
        StaffPrincipal staff = directory.login(ESTABLISHMENT, ADMIN);
        assertThat(staff.getPassword()).startsWith("$2a$12$").doesNotContain(PASSWORD);
        assertThat(encoder.matches(PASSWORD, staff.getPassword())).isTrue();
        assertThat(jdbc.queryForObject("select hex(id) from staff_account where username=?", String.class, ADMIN))
                .isEqualToIgnoringCase(staff.id().toString().replace("-", ""));
        assertThat(staff.establishmentId()).isEqualTo(ESTABLISHMENT);
    }

    @Test
    void jpaAndJdbcShareVisibilityAndRollback() {
        String username = "rollback-probe";
        transactions.executeWithoutResult(status -> {
            Number jpaConnection = (Number) entityManager.createNativeQuery("select connection_id()").getSingleResult();
            assertThat(jdbc.queryForObject("select connection_id()", Long.class)).isEqualTo(jpaConnection.longValue());
            StaffAccount probe = accounts.saveAndFlush(new StaffAccount(ESTABLISHMENT, username, encoder.encode(PASSWORD)));
            assertThat(jdbc.queryForObject("select count(*) from staff_account where id=?", Integer.class,
                    BinaryUuid.bytes(probe.id()))).isEqualTo(1);
            jdbc.update("update establishment set config_version = config_version + 20 where id=?",
                    BinaryUuid.bytes(ESTABLISHMENT));
            status.setRollbackOnly();
        });
        assertThat(accounts.findByEstablishmentIdAndUsername(ESTABLISHMENT, username)).isEmpty();
        assertThat(jdbc.queryForObject("select config_version from establishment where id=?", Long.class,
                BinaryUuid.bytes(ESTABLISHMENT))).isEqualTo(1L);
    }

    @Test
    void databaseRejectsDuplicateStaffAndMissingCounter() {
        assertThatThrownBy(() -> transactions.executeWithoutResult(status ->
                accounts.saveAndFlush(new StaffAccount(ESTABLISHMENT, ADMIN, encoder.encode(PASSWORD)))))
                .isInstanceOf(DataIntegrityViolationException.class);
        StaffPrincipal staff = directory.login(ESTABLISHMENT, ADMIN);
        assertThatThrownBy(() -> jdbc.update("""
                insert into staff_counter (est_id, staff_id, counter_id) values (?, ?, ?)
                """, BinaryUuid.bytes(ESTABLISHMENT), BinaryUuid.bytes(staff.id()), BinaryUuid.bytes(UUID.randomUUID())))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void loginRendersPagesProtectsCsrfAndInvalidatesOnLogout() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk()).andExpect(content().string(
                org.hamcrest.Matchers.containsString("Less Waiting. Fairer Queues. Smarter Service.")))
                .andExpect(header().exists("Content-Security-Policy"));
        mvc.perform(get("/t/citycare-diagnostics/staff/login")).andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("name=\"_csrf\"")));
        mvc.perform(get("/t/citycare-diagnostics/staff")).andExpect(redirectedUrl("/t/citycare-diagnostics/staff/login"));
        mvc.perform(post("/t/citycare-diagnostics/staff/login").param("username", ADMIN).param("password", PASSWORD))
                .andExpect(status().isForbidden());
        mvc.perform(post("/t/citycare-diagnostics/staff/login").with(csrf()).param("username", ADMIN).param("password", "invalid"))
                .andExpect(redirectedUrl("/t/citycare-diagnostics/staff/login?error"));
        MockHttpSession session = signIn();
        mvc.perform(get("/t/citycare-diagnostics/staff").session(session)).andExpect(status().isOk());
        mvc.perform(get("/t/citycare-diagnostics/staff/admin").session(session)).andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Blood Sample Collection")));
        mvc.perform(post("/t/citycare-diagnostics/staff/logout").session(session)).andExpect(status().isForbidden());
        mvc.perform(post("/t/citycare-diagnostics/staff/logout").session(session).with(csrf()))
                .andExpect(redirectedUrl("/t/citycare-diagnostics/staff/login?logout"));
        assertThat(session.isInvalid()).isTrue();
    }

    @Test
    void checksAbsoluteLifetimeAndCurrentAccountState() throws Exception {
        assertThat(servletContext.getSessionTimeout()).isEqualTo(30);
        MockHttpSession expired = signIn();
        expired.setAttribute("io.queuenexus.web.staff.StaffSessionFilter.authenticatedAt",
                Instant.now().minusSeconds(43_200));
        mvc.perform(get("/t/citycare-diagnostics/staff").session(expired)).andExpect(redirectedUrl("/t/citycare-diagnostics/staff/login"));
        assertThat(expired.isInvalid()).isTrue();
        MockHttpSession revoked = signIn();
        try {
            jdbc.update("update staff_account set enabled=false where username=?", ADMIN);
            mvc.perform(get("/t/citycare-diagnostics/staff").session(revoked)).andExpect(redirectedUrl("/t/citycare-diagnostics/staff/login"));
            mvc.perform(post("/t/citycare-diagnostics/staff/login").with(csrf()).param("username", ADMIN).param("password", PASSWORD))
                    .andExpect(redirectedUrl("/t/citycare-diagnostics/staff/login?error"));
        } finally {
            jdbc.update("update staff_account set enabled=true where username=?", ADMIN);
        }
    }

    @Test
    void realRoleChangeRevokesAccessAndReceptionistCannotViewAdmin() throws Exception {
        byte[] admin = BinaryUuid.bytes(directory.login(ESTABLISHMENT, ADMIN).id());
        MockHttpSession adminSession = signIn();
        try {
            jdbc.update("update staff_role set role='RECEPTIONIST' where staff_id=?", admin);
            mvc.perform(get("/t/citycare-diagnostics/staff/admin").session(adminSession)).andExpect(redirectedUrl("/t/citycare-diagnostics/staff/login"));
            MockHttpSession reception = signIn();
            mvc.perform(get("/t/citycare-diagnostics/staff").session(reception)).andExpect(status().isOk());
            mvc.perform(get("/t/citycare-diagnostics/staff/admin").session(reception)).andExpect(status().isForbidden());
        } finally {
            jdbc.update("update staff_role set role='ADMINISTRATOR' where staff_id=?", admin);
        }
    }

    @Test
    void counterGrantIsScopedAndRequiresAnOperationalRole() {
        StaffPrincipal admin = directory.login(ESTABLISHMENT, ADMIN);
        byte[] counter = jdbc.queryForObject("select id from counter where code='C1'", byte[].class);
        ByteBuffer bytes = ByteBuffer.wrap(counter);
        UUID counterId = new UUID(bytes.getLong(), bytes.getLong());
        byte[] staff = BinaryUuid.bytes(admin.id());
        transactions.executeWithoutResult(status -> {
            jdbc.update("insert into staff_counter (est_id, staff_id, counter_id) values (?, ?, ?)",
                    BinaryUuid.bytes(ESTABLISHMENT), staff, counter);
            assertThat(directory.mayOperateCounter(admin, counterId)).isFalse();
            StaffAccount fixture = accounts.saveAndFlush(new StaffAccount(ESTABLISHMENT, "counter-fixture",
                    encoder.encode(PASSWORD)));
            jdbc.update("insert into staff_counter (est_id, staff_id, counter_id) values (?, ?, ?)",
                    BinaryUuid.bytes(ESTABLISHMENT), BinaryUuid.bytes(fixture.id()), counter);
            jdbc.update("INSERT INTO staff_role(est_id,staff_id,role) VALUES (?,?,'COUNTER_OPERATOR')",
                    BinaryUuid.bytes(ESTABLISHMENT), BinaryUuid.bytes(fixture.id()));
            StaffPrincipal operator = directory.current(ESTABLISHMENT, fixture.id()).orElseThrow();
            assertThat(directory.mayOperateCounter(operator, counterId)).isTrue();
            assertThat(directory.mayOperateCounter(operator, UUID.randomUUID())).isFalse();
            status.setRollbackOnly();
        });
    }

    @Test
    void healthReadinessAndProblemResponsesExposeNoInternalDetails() throws Exception {
        mvc.perform(get("/actuator/health")).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP")).andExpect(jsonPath("$.components").doesNotExist());
        mvc.perform(get("/actuator/health/readiness")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("UP"));
        mvc.perform(get("/actuator/env")).andExpect(status().isForbidden());
        mvc.perform(get("/t/citycare-diagnostics/api/v1/future")).andExpect(status().isUnauthorized())
                .andExpect(content().contentType("application/problem+json"))
                .andExpect(jsonPath("$.code").value("AUTHENTICATION_REQUIRED"));
    }

    @Test
    void restartingContextDoesNotReapplyMigrationOrOverwriteBootstrap() {
        String before = directory.login(ESTABLISHMENT, ADMIN).getPassword();
        try (var restarted = new SpringApplicationBuilder(QueueNexusApplication.class)
                .profiles("local")
                .run("--server.port=0", "--spring.datasource.url=" + Database.url(),
                        "--spring.datasource.username=" + Database.username(),
                        "--spring.datasource.password=" + Database.password(),
                        "--queuenexus.bootstrap.enabled=true", "--queuenexus.bootstrap.admin-username=" + ADMIN,
                        "--QUEUENEXUS_BOOTSTRAP_ADMIN_PASSWORD=" + UUID.randomUUID())) {
            assertThat(restarted.getBean(StaffDirectory.class).login(ESTABLISHMENT, ADMIN).getPassword()).isEqualTo(before);
        }
        assertThat(jdbc.queryForObject("select count(*) from business_audit where action='STAFF_PROVISIONED'", Integer.class))
                .isEqualTo(1);
        assertThat(jdbc.queryForObject("select count(*) from flyway_schema_history where version='1'", Integer.class))
                .isEqualTo(1);
    }

    @Test
    void productionLoginCreatesSecureCookieWithNoPublicRegistration() throws Exception {
        try (var context = new SpringApplicationBuilder(QueueNexusApplication.class)
                .profiles("prod")
                .run("--server.port=0", "--spring.datasource.url=" + Database.url(),
                        "--QUEUENEXUS_DELIVERY_ACTIVE_KEY=foundation-test",
                        "--QUEUENEXUS_DELIVERY_KEYS=foundation-test:" + java.util.Base64.getEncoder().encodeToString(new byte[32]),
                        "--spring.datasource.username=" + Database.username(),
                        "--spring.datasource.password=" + Database.password())) {
            int port = ((ServletWebServerApplicationContext) context).getWebServer().getPort();
            try (HttpClient client = HttpClient.newHttpClient()) {
                URI base = URI.create("http://127.0.0.1:" + port);
                var login = client.send(HttpRequest.newBuilder(base.resolve("/t/citycare-diagnostics/staff/login")).build(),
                        HttpResponse.BodyHandlers.discarding());
                assertThat(login.statusCode()).isEqualTo(200);
                assertThat(login.headers().firstValue("Set-Cookie")).hasValueSatisfying(cookie ->
                        assertThat(cookie).startsWith("JSESSIONID=").contains("; Secure", "; HttpOnly", "; SameSite=Lax"));
                assertThat(login.headers().firstValue("X-Frame-Options")).contains("DENY");
                assertThat(login.headers().firstValue("X-Content-Type-Options")).contains("nosniff");
                var registration = client.send(HttpRequest.newBuilder(base.resolve("/t/citycare-diagnostics/staff/register")).build(),
                        HttpResponse.BodyHandlers.discarding());
                assertThat(registration.statusCode()).isEqualTo(302);
                assertThat(registration.headers().firstValue("Location")).hasValueSatisfying(location ->
                        assertThat(location).endsWith("/t/citycare-diagnostics/staff/login"));
            }
        }
    }

    @Test
    void resolvedTenantControlsCatalogAndCannotBeOverriddenByRequestFields() throws Exception {
        mvc.perform(get("/t/citycare-diagnostics/api/v1/catalog/services")
                        .header("X-Tenant", "unknown").queryParam("establishmentId", UUID.randomUUID().toString()))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].code").value("COLLECTION"));
        for (String route : java.util.List.of("/api/v1/catalog/services", "/t/unknown/api/v1/catalog/services",
                "/t/admin/api/v1/catalog/services", "/t/Citycare-diagnostics/api/v1/catalog/services",
                "/t/citycare--diagnostics/api/v1/catalog/services")) {
            mvc.perform(get(route)).andExpect(status().isNotFound());
        }
        mvc.perform(get("/t/citycare-diagnostics/api/v1/catalog/services"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[1].code").value("REGISTRATION"));
    }

    @Test
    void staffSessionAndCredentialsCannotCrossTenantEvenWithSameUsername() throws Exception {
        byte[] tenantB = BinaryUuid.bytes(UUID.randomUUID());
        byte[] staffB = BinaryUuid.bytes(UUID.randomUUID());
        try {
            jdbc.update("""
                    INSERT INTO establishment(id,code,name,zone,policy,tenant_slug,lifecycle_state,
                        manual_entitlement_state,first_activated_at)
                    VALUES (?,'isolation-probe','Synthetic branch','UTC','FIFO',
                        'isolation-probe','ACTIVE','ACTIVE',CURRENT_TIMESTAMP(6))
                    """, tenantB);
            String passwordB = UUID.randomUUID().toString();
            jdbc.update("INSERT INTO staff_account(id,est_id,username,password_hash) VALUES (?,?,?,?)",
                    staffB,tenantB,ADMIN,encoder.encode(passwordB));
            jdbc.update("INSERT INTO staff_role(est_id,staff_id,role) VALUES (?,?,'COUNTER_OPERATOR')",tenantB,staffB);
            var tenantBLogin = "/t/isolation-probe/staff/login";
            mvc.perform(post(tenantBLogin).with(csrf()).param("username",ADMIN).param("password",PASSWORD))
                    .andExpect(redirectedUrl(tenantBLogin+"?error"));
            var b = (MockHttpSession) mvc.perform(post(tenantBLogin).with(csrf())
                            .param("username",ADMIN).param("password",passwordB))
                    .andExpect(redirectedUrl("/t/isolation-probe/staff"))
                    .andReturn().getRequest().getSession(false);
            mvc.perform(get("/t/isolation-probe/staff").session(b)).andExpect(status().isOk());
            mvc.perform(get("/t/citycare-diagnostics/api/v1/staff/dashboard").session(b))
                    .andExpect(status().isUnauthorized());
            var a = signIn();
            mvc.perform(get("/t/isolation-probe/api/v1/staff/dashboard").session(a))
                    .andExpect(status().isUnauthorized());
            jdbc.update("UPDATE establishment SET lifecycle_state='DRAFT' WHERE id=?",tenantB);
            mvc.perform(post(tenantBLogin).with(csrf()).param("username",ADMIN).param("password",passwordB))
                    .andExpect(redirectedUrl(tenantBLogin+"?error"));
            jdbc.update("UPDATE establishment SET lifecycle_state='SUSPENDED' WHERE id=?",tenantB);
            mvc.perform(get("/t/isolation-probe/api/v1/catalog/services")).andExpect(status().isForbidden());
            mvc.perform(post(tenantBLogin).with(csrf()).param("username",ADMIN).param("password",passwordB))
                    .andExpect(redirectedUrl("/t/isolation-probe/staff"));
        } finally {
            jdbc.update("DELETE FROM staff_role WHERE est_id=?",tenantB);
            jdbc.update("DELETE FROM staff_account WHERE est_id=?",tenantB);
            jdbc.update("DELETE FROM establishment WHERE id=?",tenantB);
        }
    }

    private MockHttpSession signIn() throws Exception {
        MockHttpSession previous = new MockHttpSession();
        String oldId = previous.getId();
        MockHttpSession session = (MockHttpSession) mvc.perform(post("/t/citycare-diagnostics/staff/login").session(previous).with(csrf())
                        .param("username", ADMIN).param("password", PASSWORD))
                .andExpect(redirectedUrl("/t/citycare-diagnostics/staff")).andReturn().getRequest().getSession(false);
        assertThat(session).isNotNull();
        assertThat(session.getId()).isNotEqualTo(oldId);
        return session;
    }

    private static class Database {
        static final String EXTERNAL_URL = verifyExternalUrl(System.getenv("QUEUENEXUS_IT_DB_URL"));
        static final MySQLContainer CONTAINER = EXTERNAL_URL == null ? startContainer() : null;

        private static MySQLContainer startContainer() {
            MySQLContainer container = io.queuenexus.testsupport.IntegrationMySql.create()
                    .withDatabaseName("queuenexus_test")
                    .withUsername("s00_it")
                    .withPassword(UUID.randomUUID().toString());
            container.start();
            Runtime.getRuntime().addShutdownHook(new Thread(container::stop, "s00-mysql-cleanup"));
            return container;
        }

        static String url() { return CONTAINER == null ? EXTERNAL_URL : CONTAINER.getJdbcUrl(); }
        static String username() { return CONTAINER == null ? required("QUEUENEXUS_IT_DB_USER") : CONTAINER.getUsername(); }
        static String password() { return CONTAINER == null ? required("QUEUENEXUS_IT_DB_PASSWORD") : CONTAINER.getPassword(); }

        private static String verifyExternalUrl(String url) {
            if (url != null && !url.matches("jdbc:mysql://127\\.0\\.0\\.1:[0-9]+/queuenexus_it(?:_[a-z0-9_]+)?")) {
                throw new IllegalStateException("External integration database must be a task-owned loopback queuenexus_it schema");
            }
            return url;
        }

        private static String required(String key) {
            String value = System.getenv(key);
            if (value == null || value.isBlank()) throw new IllegalStateException("Missing integration setting " + key);
            return value;
        }
    }
}
