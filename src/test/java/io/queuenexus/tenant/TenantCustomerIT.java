package io.queuenexus.tenant;

import static io.queuenexus.shared.BinaryUuid.bytes;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import java.time.LocalDate;
import java.time.Instant;
import java.time.Clock;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import io.queuenexus.booking.BookingService;
import io.queuenexus.QueueNexusApplication;
import io.queuenexus.booking.WindowInventory.Establishment;
import io.queuenexus.identity.StaffDirectory;
import io.queuenexus.identity.StaffAdministration;
import io.queuenexus.booking.BookingService.ReplacementReason;
import io.queuenexus.identity.customer.CustomerAuthority.Scope;
import io.queuenexus.identity.customer.CustomerAuthority;
import io.queuenexus.queue.QueueService;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.mysql.MySQLContainer;

@SpringBootTest
@ActiveProfiles("local")
@AutoConfigureMockMvc
class TenantCustomerIT {
    private static final MySQLContainer MYSQL = io.queuenexus.testsupport.IntegrationMySql.create();
    private static final String A = "/t/customer-alpha/api/v1";
    private static final String B = "/t/customer-bravo/api/v1";
    @Autowired MockMvc mvc;
    @org.springframework.test.context.bean.override.mockito.MockitoSpyBean JdbcTemplate jdbc;
    @Autowired ObjectMapper json;
    @Autowired PasswordEncoder passwords;
    @Autowired Tenants tenants;
    @Autowired QueueService queue;
    @Autowired BookingService bookings;
    @Autowired StaffDirectory staffDirectory;
    @Autowired StaffAdministration administration;
    @Autowired CustomerAuthority customerAuthority;
    @Autowired Clock clock;
    @Autowired PlatformTransactionManager transactions;
    private static final Instant NOW = Instant.parse("2051-01-03T10:00:00Z");

    private static final AtomicReference<Instant> TIME = new AtomicReference<>(NOW);

    private static final java.util.concurrent.atomic.AtomicInteger LOGIN_CASE = new java.util.concurrent.atomic.AtomicInteger();
    private String loginAddress;
    @BeforeEach void resetFixtureClock() { TIME.set(NOW); loginAddress = "192.0.2." + LOGIN_CASE.incrementAndGet(); }
    @AfterEach void restoreFixtureClock() { TIME.set(NOW); }

    @TestConfiguration(proxyBeanMethods = false)
    static class Time {
        @Bean @Primary Clock fixtureClock() {
            return new Clock() {
                @Override public ZoneOffset getZone() { return ZoneOffset.UTC; }
                @Override public Clock withZone(java.time.ZoneId zone) {
                    return Clock.fixed(instant(), zone);
                }
                @Override public Instant instant() { return TIME.get(); }
            };
        }
    }

    @DynamicPropertySource
    static void configure(DynamicPropertyRegistry properties) {
        MYSQL.start();
        properties.add("spring.datasource.url", MYSQL::getJdbcUrl);
        properties.add("spring.datasource.username", MYSQL::getUsername);
        properties.add("spring.datasource.password", MYSQL::getPassword);
        properties.add("queuenexus.booking.maintenance-enabled", () -> "false");
        properties.add("queuenexus.booking.rate-recovery", () -> "10");
        properties.add("queuenexus.queue.maintenance-enabled", () -> "false");
        properties.add("QUEUENEXUS_DELIVERY_ACTIVE_KEY", () -> "fixture");
        properties.add("QUEUENEXUS_DELIVERY_KEYS", () -> "fixture:" + java.util.Base64.getEncoder().encodeToString(new byte[32]));
        properties.add("queuenexus.platform.fingerprint.active-key", () -> "replay-test");
        properties.add("queuenexus.platform.fingerprint.keys", () -> "replay-test:" + java.util.Base64.getEncoder().encodeToString(new byte[] {1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1}));
    }

    private record TenantFixture(UUID id, UUID session, UUID inventory, LocalDate date, UUID counter) {
        Map<String, Object> request() {
            return Map.of("sessionId", session, "inventoryId", inventory, "serviceCode", "REGISTRATION", "businessDate", date);
        }
    }

    @Test
    void bookingAndCredentialsRespectTenantAndSuspensionWithoutCrossTenantReplay() throws Exception {
        var a = seed("customer-alpha", "Synthetic A");
        var b = seed("customer-bravo", "Synthetic B");
        var cookieA = context(A);
        var cookieB = context(B);
        assertThat(cookieA.getPath()).isEqualTo("/t/customer-alpha/");
        assertThat(cookieB.getPath()).isEqualTo("/t/customer-bravo/");
        var key = UUID.randomUUID();
        mvc.perform(post(A + "/bookings").with(csrf()).cookie(cookieA).header("Idempotency-Key", key)
                        .contentType("application/json").content(json.writeValueAsString(b.request())))
                .andExpect(status().isNotFound());
        var override = new HashMap<>(a.request());
        override.put("establishmentId", b.id());
        mvc.perform(post(A + "/bookings").with(csrf()).cookie(cookieA).header("Idempotency-Key", key)
                        .contentType("application/json").content(json.writeValueAsString(override)))
                .andExpect(status().isBadRequest());

        var receiptA = book(A,a,cookieA,key);
        var receiptB = book(B,b,cookieB,key);
        var idA = UUID.fromString(receiptA.path("bookingId").asText());
        var idB = UUID.fromString(receiptB.path("bookingId").asText());
        assertThat(idA).isNotEqualTo(idB);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM operation_outcome WHERE client_key=?", Integer.class,
                bytes(key))).isEqualTo(2);
        mvc.perform(get(B + "/bookings/{id}", idA).cookie(cookieB)).andExpect(status().isNotFound());
        mvc.perform(get(B + "/customer/visits").cookie(cookieA)).andExpect(status().isUnauthorized());
        mvc.perform(get(B + "/customer/visits").cookie(cookieB))
                .andExpect(status().isOk()).andExpect(jsonPath("$.visits[0].bookingId").value(idB.toString()));
        mvc.perform(post(B + "/bookings/{id}/cancel", idA).with(csrf()).cookie(cookieB)
                        .header("Idempotency-Key", UUID.randomUUID())).andExpect(status().isNotFound());
        var grant = receiptA.path("delivery").path("grants").get(1);
        String exchange = json.writeValueAsString(Map.of("secret", grant.path("secret").asText(), "scope", "MANAGE"));
        mvc.perform(post(B + "/customer/credentials/exchange").with(csrf()).cookie(cookieB)
                        .contentType("application/json").content(exchange)).andExpect(status().isNotFound());
        var credential = grant.path("credentialId").asText();
        mvc.perform(post(B + "/customer/credentials/{id}/replace", credential).with(csrf()).cookie(cookieB)
                        .header("Idempotency-Key", UUID.randomUUID()).contentType("application/json")
                        .content(json.writeValueAsString(Map.of("expectedCredentialId", credential, "scope", "MANAGE",
                                "reason", "COMPROMISED")))).andExpect(status().isNotFound());
        mvc.perform(post(B + "/bookings").with(csrf()).cookie(cookieA).header("Idempotency-Key", key)
                        .contentType("application/json").content(json.writeValueAsString(b.request())))
                .andExpect(status().isUnauthorized());
        assertThat(jdbc.queryForObject("SELECT status FROM reservation WHERE est_id=? AND id=?", String.class,
                bytes(a.id()),bytes(idA))).isEqualTo("CONFIRMED");

        jdbc.update("UPDATE establishment SET lifecycle_state='SUSPENDED' WHERE id=?",bytes(a.id()));
        mvc.perform(post(A + "/bookings").with(csrf()).cookie(cookieA).header("Idempotency-Key", UUID.randomUUID())
                        .contentType("application/json").content(json.writeValueAsString(a.request())))
                .andExpect(status().isForbidden());
        mvc.perform(get(A + "/bookings/{id}", idA).cookie(cookieA))
                .andExpect(status().isOk()).andExpect(jsonPath("$.manage").value(true));
        mvc.perform(post(A + "/bookings/{id}/cancel", idA).with(csrf()).cookie(cookieA)
                        .header("Idempotency-Key", UUID.randomUUID())).andExpect(status().isOk());
        assertThat(jdbc.queryForObject("SELECT status FROM reservation WHERE est_id=? AND id=?", String.class,
                bytes(b.id()),bytes(idB))).isEqualTo("CONFIRMED");
    }

    @Test
    void supervisorRecoveryPreservesScopeRevokesOldCredentialAndReplaysDeliveredOutcome() throws Exception {
        var tenant = seed("recovery-supervisor", "Synthetic recovery tenant");
        String path = "/t/recovery-supervisor";
        var context = context(path + "/api/v1");
        var booking = book(path + "/api/v1", tenant, context, UUID.randomUUID());
        var visit = UUID.fromString(booking.path("bookingId").asText());
        var proof = booking.path("delivery").path("grants").get(0);
        assertThat(proof.path("scope").asText()).isEqualTo("VIEW");
        String proofSecret = proof.path("secret").asText();
        UUID proofId = UUID.fromString(proof.path("credentialId").asText());
        var supervisor = operator(tenant, path);
        UUID operation = UUID.randomUUID();
        String requestBody = json.writeValueAsString(Map.of("targetKind", "RESERVATION", "visitId", visit,
                "proofCredentialId", proofId, "privateCredential", proofSecret, "replacementScope", "VIEW",
                "reason", "COMPROMISED", "customerRequested", true, "confirmed", true));

        // DRAFT forbids staff recovery, while SUSPENDED preserves resolution rights for this existing obligation.
        jdbc.update("UPDATE establishment SET lifecycle_state='DRAFT' WHERE id=?", bytes(tenant.id()));
        mvc.perform(post(path + "/api/v1/staff/credentials/recovery").session(supervisor).with(csrf())
                        .with(request -> { request.setRemoteAddr("192.0.2.80"); return request; })
                        .header("Idempotency-Key", UUID.randomUUID()).contentType("application/json").content(requestBody))
                .andExpect(status().isNotFound());
        assertThat(jdbc.queryForObject("SELECT revoked_at IS NULL FROM customer_credential WHERE est_id=? AND id=?",
                Boolean.class, bytes(tenant.id()), bytes(proofId))).isTrue();
        jdbc.update("UPDATE establishment SET lifecycle_state='SUSPENDED' WHERE id=?", bytes(tenant.id()));
        mvc.perform(get(path + "/staff/operations").session(supervisor))
                .andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("staff-credential-recovery")));

        var first = mvc.perform(post(path + "/api/v1/staff/credentials/recovery").session(supervisor).with(csrf()).with(request -> { request.setRemoteAddr("192.0.2.80"); return request; })
                        .header("Idempotency-Key", operation).contentType("application/json").content(requestBody))
                .andExpect(status().isOk()).andExpect(header().string("Cache-Control", org.hamcrest.Matchers.containsString("no-store")))
                .andReturn();
        var result = json.readTree(first.getResponse().getContentAsString());
        UUID replacementId = UUID.fromString(result.path("credentialId").asText());
        String replacementSecret = result.path("delivery").path("grants").get(0).path("secret").asText();
        assertThat(result.path("scope").asText()).isEqualTo("VIEW");
        assertThat(replacementId).isNotEqualTo(proofId);
        assertThat(jdbc.queryForObject("SELECT revoked_at IS NOT NULL FROM customer_credential WHERE est_id=? AND id=?",
                Boolean.class, bytes(tenant.id()), bytes(proofId))).isTrue();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM customer_credential WHERE est_id=? AND reservation_id=? AND authority='MANAGE' AND revoked_at IS NULL",
                Integer.class, bytes(tenant.id()), bytes(visit))).isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM customer_credential WHERE est_id=? AND reservation_id=? AND authority='VIEW' AND revoked_at IS NULL",
                Integer.class, bytes(tenant.id()), bytes(visit))).isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT status FROM reservation WHERE est_id=? AND id=?", String.class,
                bytes(tenant.id()), bytes(visit))).isEqualTo("CONFIRMED");

        var replay = mvc.perform(post(path + "/api/v1/staff/credentials/recovery").session(supervisor).with(csrf()).with(request -> { request.setRemoteAddr("192.0.2.80"); return request; })
                        .header("Idempotency-Key", operation).contentType("application/json").content(requestBody))
                .andExpect(status().isOk()).andReturn();
        var repeated = json.readTree(replay.getResponse().getContentAsString());
        assertThat(repeated.path("credentialId").asText()).isEqualTo(replacementId.toString());
        assertThat(repeated.path("delivery").path("grants").get(0).path("secret").asText()).isEqualTo(replacementSecret);
        mvc.perform(post(path + "/api/v1/staff/credentials/recovery").session(supervisor).with(csrf())
                        .with(request -> { request.setRemoteAddr("192.0.2.80"); return request; })
                        .header("Idempotency-Key", operation).contentType("application/json")
                        .content(requestBody.replace("COMPROMISED", "LOST")))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("IDEMPOTENCY_KEY_CONFLICT"));
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM operation_outcome WHERE est_id=? AND actor_kind='STAFF' AND operation='STAFF_CREDENTIAL_RECOVERY' AND client_key=?",
                Integer.class, bytes(tenant.id()), bytes(operation))).isEqualTo(1);
        String safe = jdbc.queryForObject("SELECT safe_attributes FROM business_audit WHERE est_id=? AND action='STAFF_CREDENTIAL_RECOVERY'",
                String.class, bytes(tenant.id()));
        assertThat(safe).contains("VISIT_BOUND_PRIVATE_CREDENTIAL", "VIEW", "SUCCESS").doesNotContain(proofSecret, replacementSecret);

        mvc.perform(post(path + "/api/v1/staff/credentials/recovery").session(supervisor).with(csrf()).with(request -> { request.setRemoteAddr("192.0.2.80"); return request; })
                        .header("Idempotency-Key", UUID.randomUUID()).contentType("application/json").content(requestBody))
                .andExpect(status().isNotFound());

        mvc.perform(post(path + "/api/v1/customer/credentials/exchange").with(csrf()).cookie(context)
                        .contentType("application/json").content(json.writeValueAsString(Map.of("secret", replacementSecret, "scope", "VIEW"))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.scope").value("VIEW"));
        mvc.perform(post(path + "/api/v1/customer/credentials/exchange").with(csrf()).cookie(context)
                        .contentType("application/json").content(json.writeValueAsString(Map.of("secret", replacementSecret, "scope", "MANAGE"))))
                .andExpect(status().isNotFound());
        mvc.perform(post(path + "/api/v1/customer/credentials/exchange").with(csrf()).cookie(context)
                        .contentType("application/json").content(json.writeValueAsString(Map.of("secret", proofSecret, "scope", "VIEW"))))
                .andExpect(status().isNotFound());
        UUID supervisorId = jdbc.query("SELECT id FROM staff_account WHERE est_id=? AND username='operator'",
                (rs, row) -> io.queuenexus.shared.BinaryUuid.fromBytes(rs.getBytes(1)), bytes(tenant.id())).getFirst();
        UUID auditActor = jdbc.query("SELECT actor_id FROM business_audit WHERE est_id=? AND action='STAFF_CREDENTIAL_RECOVERY'",
                (rs, row) -> io.queuenexus.shared.BinaryUuid.fromBytes(rs.getBytes(1)), bytes(tenant.id())).getFirst();
        assertThat(auditActor).isEqualTo(supervisorId);
        jdbc.update("DELETE FROM staff_role WHERE est_id=? AND staff_id=? AND role='SUPERVISOR'", bytes(tenant.id()), bytes(supervisorId));
        mvc.perform(post(path + "/api/v1/staff/credentials/recovery").session(supervisor).with(csrf()).with(request -> { request.setRemoteAddr("192.0.2.80"); return request; })
                        .header("Idempotency-Key", operation).contentType("application/json").content(requestBody))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void supervisorCanReplaceExactWalkInTicketCredentialWithoutChangingQueueState() throws Exception {
        var tenant = seed("recovery-ticket", "Synthetic ticket recovery", NOW.atZone(ZoneOffset.UTC).toLocalDate());
        String path = "/t/recovery-ticket";
        var supervisor = operator(tenant, path);
        UUID walkInKey = UUID.randomUUID();
        var walkIn = mvc.perform(post(path + "/api/v1/staff/walk-ins").session(supervisor).with(csrf())
                        .header("Idempotency-Key", walkInKey).contentType("application/json")
                        .content(json.writeValueAsString(Map.of("sessionId", tenant.session(), "businessDate", tenant.date(),
                                "serviceCode", "REGISTRATION", "verifiedPresent", true))))
                .andExpect(status().isCreated()).andReturn();
        var ticketReceipt = json.readTree(walkIn.getResponse().getContentAsString());
        UUID ticket = UUID.fromString(ticketReceipt.path("ticketId").asText());
        var proof = ticketReceipt.path("delivery").path("grants").get(0);
        UUID credentialId = UUID.fromString(proof.path("credentialId").asText());
        String secret = proof.path("secret").asText();
        String request = json.writeValueAsString(Map.of("targetKind", "TICKET", "visitId", ticket,
                "proofCredentialId", credentialId, "privateCredential", secret, "replacementScope", "VIEW",
                "reason", "COMPROMISED", "customerRequested", true, "confirmed", true));

        var recovered = mvc.perform(post(path + "/api/v1/staff/credentials/recovery").session(supervisor).with(csrf())
                        .with(r -> { r.setRemoteAddr("192.0.2.90"); return r; })
                        .header("Idempotency-Key", UUID.randomUUID()).contentType("application/json").content(request))
                .andExpect(status().isOk()).andReturn();
        var receipt = json.readTree(recovered.getResponse().getContentAsString());
        UUID replacement = UUID.fromString(receipt.path("credentialId").asText());
        assertThat(receipt.path("targetKind").asText()).isEqualTo("TICKET");
        assertThat(receipt.path("scope").asText()).isEqualTo("VIEW");
        assertThat(jdbc.queryForObject("SELECT revoked_at IS NOT NULL FROM customer_credential WHERE est_id=? AND id=?",
                Boolean.class, bytes(tenant.id()), bytes(credentialId))).isTrue();
        assertThat(jdbc.queryForObject("SELECT authority FROM customer_credential WHERE est_id=? AND id=? AND ticket_id=?",
                String.class, bytes(tenant.id()), bytes(replacement), bytes(ticket))).isEqualTo("VIEW");
        assertThat(jdbc.queryForObject("SELECT status FROM ticket WHERE est_id=? AND id=?", String.class,
                bytes(tenant.id()), bytes(ticket))).isEqualTo("WAITING");
        assertThat(assignments(tenant)).isZero();
    }

    @Test
    void recoveryRejectsEscalationForeignAndLostProofAndRollsBackAuditFailure() throws Exception {
        var a = seed("recovery-deny-alpha", "Synthetic A");
        var b = seed("recovery-deny-bravo", "Synthetic B");
        String pathA = "/t/recovery-deny-alpha", pathB = "/t/recovery-deny-bravo";
        var context = context(pathA + "/api/v1");
        var booking = book(pathA + "/api/v1", a, context, UUID.randomUUID());
        UUID visit = UUID.fromString(booking.path("bookingId").asText());
        var view = booking.path("delivery").path("grants").get(0);
        UUID credential = UUID.fromString(view.path("credentialId").asText());
        String secret = view.path("secret").asText();
        var supervisorA = operator(a, pathA);
        var supervisorB = operator(b, pathB);

        UUID receptionistId = UUID.randomUUID();
        String receptionistPassword = UUID.randomUUID().toString();
        jdbc.update("INSERT INTO staff_account(id,est_id,username,password_hash) VALUES (?,?,'recovery-receptionist',?)",
                bytes(receptionistId), bytes(a.id()), passwords.encode(receptionistPassword));
        jdbc.update("INSERT INTO staff_role(est_id,staff_id,role) VALUES (?,?,'RECEPTIONIST')",
                bytes(a.id()), bytes(receptionistId));
        jdbc.update("INSERT INTO staff_counter(est_id,staff_id,counter_id) VALUES (?,?,?)",
                bytes(a.id()), bytes(receptionistId), bytes(a.counter()));
        var receptionist = (MockHttpSession) mvc.perform(post(pathA + "/staff/login").with(csrf()).with(request -> { request.setRemoteAddr(loginAddress); return request; })
                        .param("username", "recovery-receptionist").param("password", receptionistPassword))
                .andExpect(redirectedUrl(pathA + "/staff")).andReturn().getRequest().getSession(false);
        mvc.perform(post(pathA + "/api/v1/staff/credentials/recovery").session(receptionist).with(csrf())
                        .with(request -> { request.setRemoteAddr("192.0.2.84"); return request; })
                        .header("Idempotency-Key", UUID.randomUUID()).contentType("application/json")
                        .content(json.writeValueAsString(Map.of("targetKind", "RESERVATION", "visitId", visit,
                                "proofCredentialId", credential, "privateCredential", secret, "replacementScope", "VIEW",
                                "reason", "LOST", "customerRequested", true, "confirmed", true))))
                .andExpect(status().isForbidden());

        org.assertj.core.api.Assertions.assertThatThrownBy(() -> customerAuthority.verifyRecoveryProof(a.id(),
                        "RESERVATION", visit, credential, secret, NOW.plus(java.time.Duration.ofDays(8)), false))
                .isInstanceOf(io.queuenexus.shared.BusinessProblem.class);

        String escalation = json.writeValueAsString(Map.of("targetKind", "RESERVATION", "visitId", visit,
                "proofCredentialId", credential, "privateCredential", secret, "replacementScope", "MANAGE",
                "reason", "LOST", "customerRequested", true, "confirmed", true));
        mvc.perform(post(pathA + "/api/v1/staff/credentials/recovery").session(supervisorA).with(csrf()).with(request -> { request.setRemoteAddr("192.0.2.81"); return request; })
                        .header("Idempotency-Key", UUID.randomUUID()).contentType("application/json").content(escalation))
                .andExpect(status().isForbidden());
        assertThat(jdbc.queryForObject("SELECT revoked_at IS NULL FROM customer_credential WHERE est_id=? AND id=?",
                Boolean.class, bytes(a.id()), bytes(credential))).isTrue();

        String crossTenant = json.writeValueAsString(Map.of("targetKind", "RESERVATION", "visitId", visit,
                "proofCredentialId", credential, "privateCredential", secret, "replacementScope", "VIEW",
                "reason", "LOST", "customerRequested", true, "confirmed", true));
        mvc.perform(post(pathB + "/api/v1/staff/credentials/recovery").session(supervisorB).with(csrf()).with(request -> { request.setRemoteAddr("192.0.2.82"); return request; })
                        .header("Idempotency-Key", UUID.randomUUID()).contentType("application/json").content(crossTenant))
                .andExpect(status().isNotFound());
        mvc.perform(post(pathA + "/api/v1/staff/credentials/recovery").session(supervisorA).with(csrf()).with(request -> { request.setRemoteAddr("192.0.2.81"); return request; }).cookie(context)
                        .header("Idempotency-Key", UUID.randomUUID()).contentType("application/json")
                        .content(crossTenant.replace(secret, "A".repeat(43))))
                .andExpect(status().isNotFound());
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM operation_outcome WHERE est_id=? AND operation='STAFF_CREDENTIAL_RECOVERY'",
                Integer.class, bytes(a.id()))).isZero();
        assertThat(jdbc.queryForObject("SELECT status FROM reservation WHERE est_id=? AND id=?", String.class,
                bytes(a.id()), bytes(visit))).isEqualTo("CONFIRMED");

        // An audit persistence failure after credential revocation must roll the operation back.
        org.mockito.Mockito.doThrow(new org.springframework.dao.DataAccessResourceFailureException("synthetic audit failure"))
                .when(jdbc).update(org.mockito.ArgumentMatchers.startsWith("INSERT INTO business_audit"),
                        org.mockito.ArgumentMatchers.any(Object[].class));
        UUID failedKey = UUID.randomUUID();
        String valid = json.writeValueAsString(Map.of("targetKind", "RESERVATION", "visitId", visit,
                "proofCredentialId", credential, "privateCredential", secret, "replacementScope", "VIEW",
                "reason", "COMPROMISED", "customerRequested", true, "confirmed", true));
        try {
            var failed = mvc.perform(post(pathA + "/api/v1/staff/credentials/recovery").session(supervisorA).with(csrf()).with(request -> { request.setRemoteAddr("192.0.2.81"); return request; })
                    .header("Idempotency-Key", failedKey).contentType("application/json").content(valid)).andReturn();
            assertThat(failed.getResponse().getStatus()).isBetween(400, 599);
            assertThat(jdbc.queryForObject("SELECT revoked_at IS NULL FROM customer_credential WHERE est_id=? AND id=?",
                    Boolean.class, bytes(a.id()), bytes(credential))).isTrue();
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM operation_outcome WHERE est_id=? AND operation='STAFF_CREDENTIAL_RECOVERY'",
                    Integer.class, bytes(a.id()))).isZero();
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM customer_credential WHERE est_id=? AND reservation_id=? AND authority='VIEW' AND revoked_at IS NULL",
                    Integer.class, bytes(a.id()), bytes(visit))).isEqualTo(1);
        } finally { org.mockito.Mockito.reset(jdbc); }

        // Complete credential loss is not recoverable from a browser context or booking details.
        jdbc.update("UPDATE customer_credential SET revoked_at=CURRENT_TIMESTAMP(6) WHERE est_id=? AND reservation_id=?",
                bytes(a.id()), bytes(visit));
        mvc.perform(post(pathA + "/api/v1/staff/credentials/recovery").session(supervisorA).with(csrf())
                        .with(request -> { request.setRemoteAddr("192.0.2.83"); return request; }).cookie(context)
                        .header("Idempotency-Key", UUID.randomUUID()).contentType("application/json").content(valid))
                .andExpect(status().isNotFound());
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM customer_credential WHERE est_id=? AND reservation_id=? AND revoked_at IS NULL",
                Integer.class, bytes(a.id()), bytes(visit))).isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM operation_outcome WHERE est_id=? AND operation='STAFF_CREDENTIAL_RECOVERY'",
                Integer.class, bytes(a.id()))).isZero();
    }

    @Test
    void concurrentRecoveryCannotReplaceOneProofTwice() throws Exception {
        var tenant = seed("recovery-concurrent", "Synthetic concurrent recovery");
        String path = "/t/recovery-concurrent";
        var context = context(path + "/api/v1");
        var booking = book(path + "/api/v1", tenant, context, UUID.randomUUID());
        UUID visit = UUID.fromString(booking.path("bookingId").asText());
        var proof = booking.path("delivery").path("grants").get(0);
        UUID proofId = UUID.fromString(proof.path("credentialId").asText());
        String secret = proof.path("secret").asText();
        var session = operator(tenant, path);
        UUID staffId = jdbc.query("SELECT id FROM staff_account WHERE est_id=? AND username='operator'",
                (rs, row) -> io.queuenexus.shared.BinaryUuid.fromBytes(rs.getBytes(1)), bytes(tenant.id())).getFirst();
        var principal = staffDirectory.current(tenant.id(), staffId).orElseThrow();
        var start = new java.util.concurrent.CountDownLatch(1);
        try (var pool = Executors.newFixedThreadPool(2)) {
            java.util.List<Callable<Boolean>> calls = java.util.stream.IntStream.range(0, 2).<Callable<Boolean>>mapToObj(i -> () -> {
                start.await(10, TimeUnit.SECONDS);
                try {
                    bookings.recoverCredential(new Establishment(tenant.id(), ZoneOffset.UTC), principal,
                            "RESERVATION", visit, proofId, secret, Scope.VIEW, ReplacementReason.COMPROMISED,
                            true, true, UUID.randomUUID());
                    return true;
                } catch (RuntimeException rejected) {
                    return false;
                }
            }).toList();
            var futures = calls.stream().map(pool::submit).toList();
            start.countDown();
            var results = futures.stream().map(future -> {
                try { return future.get(15, TimeUnit.SECONDS); }
                catch (Exception failure) { throw new AssertionError(failure); }
            }).toList();
            assertThat(results).containsExactlyInAnyOrder(true, false);
        }
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM operation_outcome WHERE est_id=? AND operation='STAFF_CREDENTIAL_RECOVERY'",
                Integer.class, bytes(tenant.id()))).isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM customer_credential WHERE est_id=? AND reservation_id=? AND authority='VIEW' AND revoked_at IS NULL",
                Integer.class, bytes(tenant.id()), bytes(visit))).isEqualTo(1);
    }

    @Test
    void operationalReferencesAndWorkspacesCannotCrossTenants() throws Exception {
        var today = NOW.atZone(ZoneOffset.UTC).toLocalDate();
        var a = seed("operations-alpha", "Synthetic ops A", today);
        var b = seed("operations-bravo", "Synthetic ops B", today);
        String aPath = "/t/operations-alpha";
        String bPath = "/t/operations-bravo";
        var staffA = operator(a, aPath);
        var staffB = operator(b, bPath);
        var operation = UUID.randomUUID();
        for (var path : java.util.List.of(aPath,bPath)) {
            var fixture = path.equals(aPath) ? a : b;
            var staff = path.equals(aPath) ? staffA : staffB;
            mvc.perform(post(path + "/api/v1/staff/walk-ins").session(staff).with(csrf())
                            .header("Idempotency-Key",operation).contentType("application/json")
                            .content(json.writeValueAsString(Map.of("sessionId",fixture.session(),
                                    "businessDate",today,"serviceCode","REGISTRATION","verifiedPresent",true))))
                    .andExpect(status().isCreated());
        }
        var key = UUID.randomUUID();
        mvc.perform(post(aPath + "/api/v1/staff/counters/{id}/call-next", b.counter())
                        .session(staffA).with(csrf()).header("Idempotency-Key",key))
                .andExpect(status().isForbidden());
        var bAssignment = json.readTree(mvc.perform(post(bPath + "/api/v1/staff/counters/{id}/call-next", b.counter())
                        .session(staffB).with(csrf()).header("Idempotency-Key",key))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString())
                .path("assignment").path("assignmentId").asText();
        assertThat(bAssignment).isNotBlank();
        mvc.perform(get(aPath + "/api/v1/staff/dashboard").session(staffA).param("counter",b.counter().toString()))
                .andExpect(status().isForbidden());
        mvc.perform(get(aPath + "/api/v1/staff/sessions/{id}/unserved-candidates", b.session()).session(staffA))
                .andExpect(status().isNotFound());
        var deniedKey = UUID.randomUUID();
        var foreignAssignment = mvc.perform(post(aPath + "/api/v1/staff/assignments/{id}/start",bAssignment)
                        .session(staffA).with(csrf()).header("Idempotency-Key", deniedKey)
                        .contentType("application/json").content("{\"expectedState\":\"CALLED\"}"))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"))
                .andReturn().getResponse().getContentAsString();
        var missingAssignment = mvc.perform(post(aPath + "/api/v1/staff/assignments/{id}/start",UUID.randomUUID())
                        .session(staffA).with(csrf()).header("Idempotency-Key", UUID.randomUUID())
                        .contentType("application/json").content("{\"expectedState\":\"CALLED\"}"))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"))
                .andReturn().getResponse().getContentAsString();
        for (String field : java.util.List.of("type", "title", "status", "detail", "code")) {
            assertThat(json.readTree(foreignAssignment).path(field))
                    .isEqualTo(json.readTree(missingAssignment).path(field));
        }
        assertThat(jdbc.queryForObject("SELECT status FROM assignment WHERE est_id=? AND id=?",
                String.class, bytes(b.id()), bytes(UUID.fromString(bAssignment)))).isEqualTo("CALLED");
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM operation_outcome WHERE est_id=? AND client_key=?",
                Integer.class, bytes(a.id()), bytes(deniedKey))).isZero();
        mvc.perform(post(bPath + "/api/v1/staff/assignments/{id}/start",bAssignment)
                        .session(staffB).with(csrf()).header("Idempotency-Key", UUID.randomUUID())
                        .contentType("application/json").content("{\"expectedState\":\"CALLED\"}"))
                .andExpect(status().isOk());
        mvc.perform(get(bPath + "/api/v1/staff/operations/audit").session(staffA))
                .andExpect(status().isUnauthorized());
        mvc.perform(get(aPath + "/api/v1/staff/operations/audit").session(staffA))
                .andExpect(status().isOk());
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM operation_outcome WHERE client_key=?", Integer.class,
                bytes(operation))).isEqualTo(2);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM dispatch_record WHERE est_id=?",Integer.class,
                bytes(a.id()))).isZero();
    }

    @Test
    void concurrentQuotaIsCommittedAndReleasedOnlyWithinTheOwningTenant() throws Exception {
        var a = seed("quota-alpha", "Quota A");
        var b = seed("quota-bravo", "Quota B");
        String pathA = "/t/quota-alpha/api/v1";
        String pathB = "/t/quota-bravo/api/v1";
        jdbc.update("UPDATE booking_inventory SET unit_cap=1 WHERE id IN (?,?)", bytes(a.inventory()), bytes(b.inventory()));
        var firstA = context(pathA);
        var secondA = context(pathA);
        var firstB = context(pathB);
        var secondB = context(pathB);
        var key = UUID.randomUUID();
        var results = together(List.<Callable<MvcResult>>of(
                () -> bookingRequest(pathA, a, firstA, key),
                () -> bookingRequest(pathA, a, secondA, key),
                () -> bookingRequest(pathB, b, firstB, key),
                () -> bookingRequest(pathB, b, secondB, key)));
        var idA = committedBooking(results.subList(0, 2));
        var idB = committedBooking(results.subList(2, 4));
        assertThat(idA).isNotEqualTo(idB);
        assertThat(units(a)).isOne();
        assertThat(units(b)).isOne();
        assertThat(outcomes(a, key)).isOne();
        assertThat(outcomes(b, key)).isOne();
        assertThat(movements(a, idA)).containsExactly("CONSUME");
        assertThat(movements(b, idB)).containsExactly("CONSUME");
        assertThat(movements(a, idB)).isEmpty();

        var owner = results.getFirst().getResponse().getStatus() == 201 ? firstA : secondA;
        mvc.perform(post(pathA + "/bookings/{id}/cancel", idA).with(csrf()).cookie(owner)
                        .header("Idempotency-Key", UUID.randomUUID())).andExpect(status().isOk());
        assertThat(units(a)).isZero();
        assertThat(units(b)).isOne();
        assertThat(movements(a, idA)).containsExactly("CONSUME", "RELEASE");
        assertThat(movements(b, idB)).containsExactly("CONSUME");
    }

    @Test
    void concurrentSequenceBookingsAndCheckInsKeepTenantDateNumbersSeparate() throws Exception {
        var day=NOW.atZone(ZoneOffset.UTC).toLocalDate().plusDays(1);
        var a=seed("sequence-alpha", "Sequence A",day);
        var b=seed("sequence-bravo", "Sequence B",day);
        for(var fixture:List.of(a,b)) {
            jdbc.update("UPDATE session_service SET mode='SEQUENCE_BASED',arrival_window_minutes=NULL WHERE est_id=? AND session_id=?",
                    bytes(fixture.id()),bytes(fixture.session()));
            jdbc.update("UPDATE booking_inventory SET slot_end=?,claim_deadline=?,unit_cap=6 WHERE est_id=? AND id=?",
                    day.atTime(12,0),day.atTime(12,0),bytes(fixture.id()),bytes(fixture.inventory()));
        }
        String pathA="/t/sequence-alpha",pathB="/t/sequence-bravo";
        var customerA=context(pathA+"/api/v1");var customerB=context(pathB+"/api/v1");
        var sameKey=UUID.randomUUID();
        var confirmations=together(List.<Callable<MvcResult>>of(
                ()->bookingRequest(pathA+"/api/v1",a,customerA,sameKey),
                ()->bookingRequest(pathB+"/api/v1",b,customerB,sameKey)));
        for(var result:confirmations) assertThat(result.getResponse().getStatus()).isEqualTo(201);
        var bookedA=json.readTree(confirmations.get(0).getResponse().getContentAsString());
        var bookedB=json.readTree(confirmations.get(1).getResponse().getContentAsString());
        var idA=UUID.fromString(bookedA.path("bookingId").asText());
        var idB=UUID.fromString(bookedB.path("bookingId").asText());
        assertThat(idA).isNotEqualTo(idB);
        assertThat(bookedA.path("displayNumber").asLong()).isEqualTo(1);
        assertThat(bookedB.path("displayNumber").asLong()).isEqualTo(1);
        assertThat(units(a)).isOne();assertThat(units(b)).isOne();
        TIME.set(day.atTime(9,1).toInstant(ZoneOffset.UTC));
        var staffA=operator(a,pathA);var staffB=operator(b,pathB);
        var admissions=together(List.<Callable<MvcResult>>of(
                ()->mvc.perform(post(pathA+"/api/v1/staff/bookings/{id}/check-in",idA).session(staffA).with(csrf())
                        .header("Idempotency-Key",UUID.randomUUID()).contentType("application/json")
                        .content(json.writeValueAsString(Map.of("sessionId",a.session(),"businessDate",day,
                                "serviceCode","REGISTRATION","verifiedPresent",true)))).andReturn(),
                ()->mvc.perform(post(pathB+"/api/v1/staff/bookings/{id}/check-in",idB).session(staffB).with(csrf())
                        .header("Idempotency-Key",UUID.randomUUID()).contentType("application/json")
                        .content(json.writeValueAsString(Map.of("sessionId",b.session(),"businessDate",day,
                                "serviceCode","REGISTRATION","verifiedPresent",true)))).andReturn()));
        for(var result:admissions) assertThat(result.getResponse().getStatus()).isEqualTo(201);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM reservation WHERE est_id=? AND id=? AND status='CLAIMED'",Integer.class,bytes(a.id()),bytes(idA))).isOne();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM reservation WHERE est_id=? AND id=? AND status='CLAIMED'",Integer.class,bytes(b.id()),bytes(idB))).isOne();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM ticket WHERE est_id=?",Integer.class,bytes(a.id()))).isOne();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM ticket WHERE est_id=?",Integer.class,bytes(b.id()))).isOne();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM operation_outcome WHERE est_id=? AND client_key=?",Integer.class,bytes(a.id()),bytes(sameKey))).isOne();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM operation_outcome WHERE est_id=? AND client_key=?",Integer.class,bytes(b.id()),bytes(sameKey))).isOne();
    }

    @Test
    void nonzeroTenantReportsAndAuditNeverProjectForeignRows() throws Exception {
        var a=seed("report-alpha","Report A");var b=seed("report-bravo","Report B");
        book("/t/report-alpha/api/v1",a,context("/t/report-alpha/api/v1"),UUID.randomUUID());
        book("/t/report-alpha/api/v1",a,context("/t/report-alpha/api/v1"),UUID.randomUUID());
        book("/t/report-bravo/api/v1",b,context("/t/report-bravo/api/v1"),UUID.randomUUID());
        UUID platform=UUID.randomUUID();
        jdbc.update("INSERT INTO platform_admin_account(id,username,password_hash,created_at) VALUES (?,?,'INVALID-FIXTURE',?)",
                bytes(platform),"report-platform-"+platform,java.sql.Timestamp.from(NOW));
        var admins=new HashMap<UUID,UUID>();
        for(var fixture:List.of(a,b)) {
            UUID id=UUID.randomUUID();admins.put(fixture.id(),id);
            jdbc.update("INSERT INTO staff_account(id,est_id,username,password_hash) VALUES (?,?,?,'INVALID-FIXTURE')",
                    bytes(id),bytes(fixture.id()),"report-admin-"+id);
            jdbc.update("INSERT INTO staff_role(est_id,staff_id,role) VALUES (?,?,'ADMINISTRATOR')",
                    bytes(fixture.id()),bytes(id));
            grant(fixture,id,platform,"OPERATIONAL_REPORTS_VIEW");
            grant(fixture,id,platform,"TENANT_AUDIT_VIEW");
            jdbc.update("""
                    INSERT INTO business_audit(id,est_id,actor_kind,actor_id,actor_role,action,target_kind,
                                               target_id,reason,safe_attributes,recorded_at,correlation_id)
                    VALUES (?,?,'STAFF',?,'ADMINISTRATOR',?,'CONFIGURATION',?,'FIXTURE','{}',?,?)
                    """,bytes(UUID.randomUUID()),bytes(fixture.id()),bytes(id),
                    fixture.id().equals(a.id())?"REPORT_A":"REPORT_B",bytes(fixture.id()),
                    java.sql.Timestamp.from(NOW),bytes(UUID.randomUUID()));
        }
        var actorA=staffDirectory.current(a.id(),admins.get(a.id())).orElseThrow();
        var actorB=staffDirectory.current(b.id(),admins.get(b.id())).orElseThrow();
        var reportA=administration.report(a.id(),actorA,a.date(),a.date());
        var reportB=administration.report(b.id(),actorB,b.date(),b.date());
        assertThat(reportA.sessions().values().stream().mapToLong(Long::longValue).sum()).isOne();
        assertThat(reportB.sessions().values().stream().mapToLong(Long::longValue).sum()).isOne();
        assertThat(reportA.reservations().get("CONFIRMED")).isEqualTo(2);
        assertThat(reportB.reservations().get("CONFIRMED")).isEqualTo(1);
        assertThat(administration.audit(a.id(),actorA,true)).extracting(StaffAdministration.AuditEntry::action)
                .contains("REPORT_A").doesNotContain("REPORT_B");
        assertThat(administration.audit(b.id(),actorB,true)).extracting(StaffAdministration.AuditEntry::action)
                .contains("REPORT_B").doesNotContain("REPORT_A");
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM reservation WHERE est_id=?",Integer.class,bytes(a.id()))).isEqualTo(2);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM reservation WHERE est_id=?",Integer.class,bytes(b.id()))).isOne();
    }

    @Test
    void approvedAggregateIpCapAndSeparateRealmRemainExplicitAcrossTenantRoutes() throws Exception {
        seed("throttle-alpha","Throttle A");seed("throttle-bravo","Throttle B");
        var sharedIp="192.0.2.27";
        for(int i=0;i<30;i++)
            mvc.perform(post("/t/throttle-alpha/api/v1/customer/context").with(csrf())
                    .with(request->{request.setRemoteAddr(sharedIp);return request;}))
                    .andExpect(status().isOk());
        mvc.perform(post("/t/throttle-bravo/api/v1/customer/context").with(csrf())
                .with(request->{request.setRemoteAddr(sharedIp);return request;}))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.code").value("RATE_LIMIT_EXCEEDED"));
        mvc.perform(post("/t/throttle-bravo/api/v1/customer/context").with(csrf())
                .with(request->{request.setRemoteAddr("192.0.2.28");return request;}))
                .andExpect(status().isOk());
        mvc.perform(get("/platform/login").with(request->{request.setRemoteAddr(sharedIp);return request;}))
                .andExpect(status().isOk());
        mvc.perform(get("/t/throttle-bravo/staff/login").with(request->{request.setRemoteAddr(sharedIp);return request;}))
                .andExpect(status().isOk());
    }

    @Test
    void restartedApplicationRetainsBothTenantsCommittedQueueAndBookingState() throws Exception {
        var day=NOW.atZone(ZoneOffset.UTC).toLocalDate();
        var a=seed("restart-alpha","Restart A",day);
        var b=seed("restart-bravo","Restart B",day);
        TIME.set(NOW.minusSeconds(86400));
        var bookingA=book("/t/restart-alpha/api/v1",a,context("/t/restart-alpha/api/v1"),UUID.randomUUID());
        var bookingB=book("/t/restart-bravo/api/v1",b,context("/t/restart-bravo/api/v1"),UUID.randomUUID());
        assertThat(bookingA.path("bookingId").asText()).isNotEqualTo(bookingB.path("bookingId").asText());
        TIME.set(NOW);
        var staffA=operator(a,"/t/restart-alpha");var staffB=operator(b,"/t/restart-bravo");
        UUID ticketA=walkIn(a,"/t/restart-alpha",staffA);
        UUID ticketB=walkIn(b,"/t/restart-bravo",staffB);
        assertThat(dispatch(a,"/t/restart-alpha",staffA,UUID.randomUUID()).getResponse().getStatus()).isEqualTo(200);
        assertThat(dispatch(b,"/t/restart-bravo",staffB,UUID.randomUUID()).getResponse().getStatus()).isEqualTo(200);
        UUID assignmentA=jdbc.query("SELECT id FROM assignment WHERE est_id=?",
                rs->{rs.next();return io.queuenexus.shared.BinaryUuid.fromBytes(rs.getBytes(1));},bytes(a.id()));
        mvc.perform(post("/t/restart-alpha/api/v1/staff/assignments/{id}/start",assignmentA)
                .session(staffA).with(csrf()).header("Idempotency-Key",UUID.randomUUID())
                .contentType("application/json").content("{\"expectedState\":\"CALLED\"}"))
                .andExpect(status().isOk());
        var beforeA=durableTenantState(jdbc,a.id());var beforeB=durableTenantState(jdbc,b.id());
        var idsA=durableTenantIds(jdbc,a.id());var idsB=durableTenantIds(jdbc,b.id());
        for(var before:List.of(beforeA,beforeB)) {
            assertThat(before.get("reservation")).isEqualTo(1);
            assertThat(before.get("ticket")).isEqualTo(1);
            assertThat(before.get("assignment")).isEqualTo(1);
            assertThat(before.get("dispatch_record")).isGreaterThanOrEqualTo(1);
            assertThat(before.get("operation_outcome")).isGreaterThanOrEqualTo(3);
            assertThat(before.get("business_audit")).isGreaterThanOrEqualTo(3);
            assertThat(before.get("used_units")).isEqualTo(1);
            assertThat(before.get("eligibility_episode")).isGreaterThanOrEqualTo(1);
        }
        assertThat(jdbc.queryForObject("SELECT status FROM assignment WHERE est_id=? AND id=?",String.class,
                bytes(a.id()),bytes(assignmentA))).isEqualTo("IN_SERVICE");
        try(var restarted=new SpringApplicationBuilder(QueueNexusApplication.class,Time.class).profiles("local")
                .run("--server.port=0","--spring.main.banner-mode=off","--queuenexus.bootstrap.enabled=false",
                        "--queuenexus.booking.seed=false","--queuenexus.booking.maintenance-enabled=false",
                        "--queuenexus.queue.maintenance-enabled=false",
                        "--spring.datasource.url="+MYSQL.getJdbcUrl(),
                        "--spring.datasource.username="+MYSQL.getUsername(),
                        "--spring.datasource.password="+MYSQL.getPassword(),
                        "--QUEUENEXUS_DELIVERY_ACTIVE_KEY=fixture",
                        "--QUEUENEXUS_DELIVERY_KEYS=fixture:"+java.util.Base64.getEncoder().encodeToString(new byte[32]))) {
            var fresh=restarted.getBean(JdbcTemplate.class);
            assertThat(durableTenantState(fresh,a.id())).isEqualTo(beforeA);
            assertThat(durableTenantState(fresh,b.id())).isEqualTo(beforeB);
            assertThat(durableTenantIds(fresh,a.id())).isEqualTo(idsA);
            assertThat(durableTenantIds(fresh,b.id())).isEqualTo(idsB);
            assertThat(fresh.queryForObject("SELECT status FROM assignment WHERE est_id=? AND id=?",String.class,
                    bytes(a.id()),bytes(assignmentA))).isEqualTo("IN_SERVICE");
            assertThat(fresh.queryForObject("SELECT status FROM ticket WHERE est_id=? AND id=?",String.class,
                    bytes(a.id()),bytes(ticketA))).isEqualTo("IN_SERVICE");
            assertThat(fresh.queryForObject("SELECT status FROM ticket WHERE est_id=? AND id=?",String.class,
                    bytes(b.id()),bytes(ticketB))).isEqualTo("CALLED");
            assertThat(restarted.getBean(org.flywaydb.core.Flyway.class).info().pending()).isEmpty();
        }
    }

    private static Map<String,Long> durableTenantState(JdbcTemplate source,UUID tenant) {
        var result=new HashMap<String,Long>();
        for(String table:List.of("reservation","ticket","assignment","dispatch_record","bypass_event",
                "operation_outcome","business_audit","eligibility_episode"))
            result.put(table,source.queryForObject("SELECT COUNT(*) FROM "+table+" WHERE est_id=?",Long.class,bytes(tenant)));
        result.put("used_units",source.queryForObject("SELECT COALESCE(SUM(used_units),0) FROM booking_inventory WHERE est_id=?",Long.class,bytes(tenant)));
        return result;
    }

    private static Map<String,String> durableTenantIds(JdbcTemplate source,UUID tenant) {
        var result=new HashMap<String,String>();
        for(String table:List.of("reservation","ticket","assignment","dispatch_record",
                "operation_outcome","business_audit","eligibility_episode"))
            result.put(table,source.queryForObject("SELECT COALESCE(GROUP_CONCAT(HEX(id) ORDER BY id SEPARATOR ','),'') FROM "+table+" WHERE est_id=?",String.class,bytes(tenant)));
        return result;
    }

    @Test
    void concurrentDispatchAndCoordinationLocksStayIndependent() throws Exception {
        var today = NOW.atZone(ZoneOffset.UTC).toLocalDate();
        var a = seed("dispatch-alpha", "Dispatch A", today);
        var b = seed("dispatch-bravo", "Dispatch B", today);
        String pathA = "/t/dispatch-alpha";
        String pathB = "/t/dispatch-bravo";
        var staffA = operator(a, pathA);
        var staffB = operator(b, pathB);
        walkIn(a, pathA, staffA);
        walkIn(b, pathB, staffB);
        var holding = new java.util.concurrent.CountDownLatch(1);
        var release = new java.util.concurrent.CountDownLatch(1);
        var key = UUID.randomUUID();
        try (var pool = Executors.newVirtualThreadPerTaskExecutor()) {
            var lock = pool.submit(() -> new TransactionTemplate(transactions).executeWithoutResult(status -> {
                jdbc.queryForList("SELECT est_id FROM est_coordination WHERE est_id=? FOR UPDATE", bytes(a.id()));
                holding.countDown();
                try {
                    if (!release.await(15, TimeUnit.SECONDS)) throw new AssertionError("Tenant lock was not released");
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    throw new AssertionError(interrupted);
                }
            }));
            try {
                assertThat(holding.await(5, TimeUnit.SECONDS)).isTrue();
                var pendingA = pool.submit(() -> dispatch(a, pathA, staffA, key));
                var independentB = pool.submit(() -> dispatch(b, pathB, staffB, key));
                assertThat(independentB.get(8, TimeUnit.SECONDS).getResponse().getStatus()).isEqualTo(200);
                assertThat(assignments(a)).isZero();
                assertThat(assignments(b)).isOne();
                release.countDown();
                assertThat(pendingA.get(8, TimeUnit.SECONDS).getResponse().getStatus()).isEqualTo(200);
                lock.get(8, TimeUnit.SECONDS);
            } finally {
                release.countDown();
            }
        }
        for (var fixture : List.of(a, b)) {
            assertThat(assignments(fixture)).isOne();
            assertThat(outcomes(fixture, key)).isOne();
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM assignment WHERE est_id=? AND counter_id=?",
                    Integer.class, bytes(fixture.id()), bytes(fixture.counter()))).isOne();
            assertThat(jdbc.queryForObject("SELECT number FROM display_issue WHERE est_id=?",
                    Long.class, bytes(fixture.id()))).isEqualTo(1L);
        }
    }

    @Test
    void protectedOrdinaryPriorityAndBypassHistoryAreIndependentByTenant() throws Exception {
        var today = NOW.atZone(ZoneOffset.UTC).toLocalDate();
        var a = seed("fairness-alpha", "Fairness A", today);
        var b = seed("fairness-bravo", "Fairness B", today);
        String pathA = "/t/fairness-alpha", pathB = "/t/fairness-bravo";
        jdbc.update("UPDATE establishment SET policy='ARRIVAL_AWARE_FAIR' WHERE id IN (?,?)", bytes(a.id()), bytes(b.id()));
        var staffA = operator(a, pathA);
        var staffB = operator(b, pathB);
        UUID ordinaryA = walkIn(a, pathA, staffA);
        UUID ordinaryB = walkIn(b, pathB, staffB);
        for (int n = 0; n < 3; n++) {
            prioritize(walkIn(a, pathA, staffA), pathA, staffA);
            prioritize(walkIn(b, pathB, staffB), pathB, staffB);
        }
        for (int n = 0; n < 2; n++) {
            var result = dispatchBody(a, pathA, staffA);
            assertThat(result.path("outcome").asText()).isEqualTo("VERIFIED_PRIORITY");
            finish(result, pathA, staffA);
        }
        assertThat(bypasses(a, ordinaryA)).isEqualTo(2);
        assertThat(bypasses(b, ordinaryB)).isZero();
        assertThat(assignments(b)).isZero();
        var protectedCall = dispatchBody(a, pathA, staffA);
        assertThat(protectedCall.path("outcome").asText()).isEqualTo("FAIRNESS_PROTECTION");
        assertThat(protectedCall.path("assignment").path("ticketId").asText()).isEqualTo(ordinaryA.toString());
        var firstB = dispatchBody(b, pathB, staffB);
        assertThat(firstB.path("outcome").asText()).isEqualTo("VERIFIED_PRIORITY");
        assertThat(bypasses(b, ordinaryB)).isOne();
    }

    private void prioritize(UUID ticket, String path, MockHttpSession session) throws Exception {
        mvc.perform(post(path + "/api/v1/staff/tickets/{id}/priority", ticket).session(session).with(csrf())
                .header("Idempotency-Key", UUID.randomUUID()).contentType("application/json")
                .content("{\"action\":\"GRANT\",\"reason\":\"VERIFIED_ADMINISTRATIVE_PRIORITY\"}"))
                .andExpect(status().isOk());
    }

    private com.fasterxml.jackson.databind.JsonNode dispatchBody(TenantFixture fixture, String path, MockHttpSession staff)
            throws Exception {
        var result = dispatch(fixture, path, staff, UUID.randomUUID()).getResponse();
        assertThat(result.getStatus()).isEqualTo(200);
        return json.readTree(result.getContentAsString());
    }

    private void finish(com.fasterxml.jackson.databind.JsonNode result, String path, MockHttpSession staff) throws Exception {
        String assignment = result.path("assignment").path("assignmentId").asText();
        for (var entry : List.of(Map.entry("start", "CALLED"), Map.entry("complete", "IN_SERVICE"))) {
            mvc.perform(post(path + "/api/v1/staff/assignments/{id}/" + entry.getKey(), assignment)
                    .session(staff).with(csrf()).header("Idempotency-Key", UUID.randomUUID())
                    .contentType("application/json").content(json.writeValueAsString(Map.of("expectedState", entry.getValue()))))
                    .andExpect(status().isOk());
        }
    }

    private int bypasses(TenantFixture fixture, UUID ticket) {
        return jdbc.queryForObject("""
                SELECT COUNT(*) FROM bypass_event b JOIN eligibility_episode e
                ON e.est_id=b.est_id AND e.id=b.episode_id WHERE b.est_id=? AND e.ticket_id=?
                """, Integer.class, bytes(fixture.id()), bytes(ticket));
    }

    @Test
    void scheduledWorkersReconcileOnlyDueObligationsAndAllowSuspendedTenants() throws Exception {
        var today = NOW.atZone(ZoneOffset.UTC).toLocalDate();
        var a = seed("worker-alpha", "Worker A", today);
        var b = seed("worker-bravo", "Worker B", today.plusDays(1));
        var bookA = seed("expiry-alpha", "Expiry A", today.plusDays(1));
        var bookB = seed("expiry-bravo", "Expiry B", today.plusDays(2));
        var staffA = operator(a, "/t/worker-alpha");
        walkIn(a, "/t/worker-alpha", staffA);
        assertThat(dispatch(a, "/t/worker-alpha", staffA, UUID.randomUUID()).getResponse().getStatus()).isEqualTo(200);
        for (var fixture : List.of(bookA, bookB)) {
            String path = fixture.equals(bookA) ? "/t/expiry-alpha/api/v1" : "/t/expiry-bravo/api/v1";
            book(path, fixture, context(path), UUID.randomUUID());
        }
        jdbc.update("UPDATE establishment SET lifecycle_state='SUSPENDED' WHERE id IN (?,?)", bytes(a.id()), bytes(bookA.id()));
        Object bookingWorker = worker("io.queuenexus.booking.BookingMaintenance", tenants, bookings, jdbc, clock, queue);
        Object queueWorker = worker("io.queuenexus.queue.QueueMaintenance", tenants, queue);
        try {
            TIME.set(NOW.plusSeconds(4 * 3600));
            ReflectionTestUtils.invokeMethod(queueWorker, "reconcile");
            ReflectionTestUtils.invokeMethod(bookingWorker, "run");
            assertThat(assignmentStatus(a)).isEqualTo("MISSED");
            assertThat(assignments(b)).isZero();
            assertThat(sessionPhase(a)).isEqualTo("CLOSING");
            assertThat(sessionPhase(b)).isEqualTo("SCHEDULED");

            TIME.set(NOW.plusSeconds(24 * 3600));
            var staffB = operator(b, "/t/worker-bravo");
            walkIn(b, "/t/worker-bravo", staffB);
            assertThat(dispatch(b, "/t/worker-bravo", staffB, UUID.randomUUID()).getResponse().getStatus()).isEqualTo(200);
            TIME.set(NOW.plusSeconds(28 * 3600));
            ReflectionTestUtils.invokeMethod(queueWorker, "reconcile");
            ReflectionTestUtils.invokeMethod(bookingWorker, "run");
            assertThat(assignmentStatus(b)).isEqualTo("MISSED");
            assertThat(reservationStatus(bookA)).isEqualTo("EXPIRED");
            assertThat(reservationStatus(bookB)).isEqualTo("CONFIRMED");
            assertThat(units(bookA)).isZero();
            assertThat(units(bookB)).isOne();

            TIME.set(NOW.plusSeconds(52 * 3600));
            ReflectionTestUtils.invokeMethod(bookingWorker, "run");
            assertThat(reservationStatus(bookB)).isEqualTo("EXPIRED");
            var audit = jdbc.queryForObject("SELECT COUNT(*) FROM business_audit WHERE est_id IN (?,?,?,?)",
                    Integer.class, bytes(a.id()), bytes(b.id()), bytes(bookA.id()), bytes(bookB.id()));
            ReflectionTestUtils.invokeMethod(queueWorker, "reconcile");
            ReflectionTestUtils.invokeMethod(bookingWorker, "run");
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM business_audit WHERE est_id IN (?,?,?,?)",
                    Integer.class, bytes(a.id()), bytes(b.id()), bytes(bookA.id()), bytes(bookB.id()))).isEqualTo(audit);
        } finally {
            TIME.set(NOW);
        }
    }

    @Test
    void missedRecoveryProgressAndGateAreScopedToEachTenant() throws Exception {
        var today = NOW.atZone(ZoneOffset.UTC).toLocalDate();
        var a = seed("recovery-alpha", "Recovery A", today);
        var b = seed("recovery-bravo", "Recovery B", today);
        String pathA = "/t/recovery-alpha", pathB = "/t/recovery-bravo";
        jdbc.update("UPDATE establishment SET policy='ARRIVAL_AWARE_FAIR' WHERE id IN (?,?)", bytes(a.id()), bytes(b.id()));
        var staffA = operator(a, pathA);
        var staffB = operator(b, pathB);
        UUID ticketA = walkIn(a, pathA, staffA);
        UUID ticketB = walkIn(b, pathB, staffB);
        var callA = dispatchBody(a, pathA, staffA);
        var callB = dispatchBody(b, pathB, staffB);
        try {
            TIME.set(NOW.plusSeconds(121));
            queue.reconcileDue(a.id());
            queue.reconcileDue(b.id());
            UUID secondMissA = walkIn(a, pathA, staffA);
            dispatchBody(a, pathA, staffA);
            TIME.set(NOW.plusSeconds(242));
            queue.reconcileDue(a.id());
            for (var target : List.of(Map.entry(pathA, Map.entry(staffA, ticketA)),
                    Map.entry(pathA, Map.entry(staffA, secondMissA)), Map.entry(pathB, Map.entry(staffB, ticketB)))) {
                mvc.perform(post(target.getKey() + "/api/v1/staff/tickets/{id}/return", target.getValue().getValue())
                        .session(target.getValue().getKey()).with(csrf()).header("Idempotency-Key", UUID.randomUUID())
                        .contentType("application/json").content("{\"verified\":true}"))
                        .andExpect(status().isOk());
            }
            for (int n = 0; n < 2; n++) {
                var ordinary = walkIn(a, pathA, staffA);
                var selected = dispatchBody(a, pathA, staffA);
                assertThat(selected.path("outcome").asText()).isEqualTo("FIFO_ORDER");
                assertThat(selected.path("assignment").path("ticketId").asText()).isEqualTo(ordinary.toString());
                finish(selected, pathA, staffA);
            }
            assertThat(recoveryProgress(a)).isEqualTo(2);
            assertThat(recoveryProgress(b)).isZero();
            var key = UUID.randomUUID();
            var chosen = dispatch(a, pathA, staffA, key);
            assertThat(chosen.getResponse().getStatus()).isEqualTo(200);
            var body = json.readTree(chosen.getResponse().getContentAsString());
            assertThat(body.path("outcome").asText()).isEqualTo("MISSED_TURN_RECOVERY");
            assertThat(body.path("assignment").path("ticketId").asText()).isEqualTo(ticketA.toString());
            var retry = dispatch(a, pathA, staffA, key);
            assertThat(json.readTree(retry.getResponse().getContentAsString())).isEqualTo(body);
            assertThat(recoveryProgress(b)).isZero();
            assertThat(jdbc.queryForObject("SELECT gate_open FROM recovery_state WHERE est_id=?", Boolean.class,
                    bytes(a.id()))).isFalse();
            var ordinaryB = walkIn(b, pathB, staffB);
            var selectedB = dispatchBody(b, pathB, staffB);
            assertThat(selectedB.path("outcome").asText()).isEqualTo("FIFO_ORDER");
            assertThat(selectedB.path("assignment").path("ticketId").asText()).isEqualTo(ordinaryB.toString());
            assertThat(recoveryProgress(b)).isOne();
            assertThat(jdbc.queryForObject("SELECT gate_open FROM recovery_state WHERE est_id=?", Boolean.class,
                    bytes(b.id()))).isTrue();
        } finally {
            TIME.set(NOW);
        }
    }

    @Test
    void lateRecoveryProgressAndSharedGateRemainIndependentAcrossTenants() throws Exception {
        var a = seed("late-alpha", "Late A");
        var b = seed("late-bravo", "Late B");
        String pathA = "/t/late-alpha", pathB = "/t/late-bravo";
        jdbc.update("UPDATE establishment SET policy='ARRIVAL_AWARE_FAIR' WHERE id IN (?,?)", bytes(a.id()), bytes(b.id()));
        var firstA = UUID.fromString(book(pathA + "/api/v1", a, context(pathA + "/api/v1"), UUID.randomUUID()).path("bookingId").asText());
        var secondA = UUID.fromString(book(pathA + "/api/v1", a, context(pathA + "/api/v1"), UUID.randomUUID()).path("bookingId").asText());
        var firstB = UUID.fromString(book(pathB + "/api/v1", b, context(pathB + "/api/v1"), UUID.randomUUID()).path("bookingId").asText());
        try {
            TIME.set(a.date().atTime(9, 40).toInstant(ZoneOffset.UTC));
            var staffA = operator(a, pathA);
            var staffB = operator(b, pathB);
            var foreignKey = UUID.randomUUID();
            mvc.perform(post(pathB + "/api/v1/staff/bookings/{id}/admit-late", firstA)
                    .session(staffB).with(csrf()).header("Idempotency-Key", foreignKey)
                    .contentType("application/json").content(json.writeValueAsString(Map.of("sessionId", b.session(),
                            "businessDate", b.date(), "serviceCode", "REGISTRATION", "verifiedPresent", true))))
                    .andExpect(status().isNotFound());
            assertThat(outcomes(b, foreignKey)).isZero();
            assertThat(reservationStatus(b)).isEqualTo("CONFIRMED");
            UUID lateA = lateAdmission(a, pathA, staffA, firstA);
            lateAdmission(a, pathA, staffA, secondA);
            lateAdmission(b, pathB, staffB, firstB);
            for (int n = 1; n <= 5; n++) {
                UUID ordinary = walkIn(a, pathA, staffA);
                var called = dispatchBody(a, pathA, staffA);
                assertThat(called.path("outcome").asText()).isEqualTo("FIFO_ORDER");
                assertThat(called.path("assignment").path("ticketId").asText()).isEqualTo(ordinary.toString());
                finish(called, pathA, staffA);
                assertThat(lateProgress(a)).isEqualTo(n);
                assertThat(lateProgress(b)).isZero();
            }
            UUID key = UUID.randomUUID();
            var chosen = dispatch(a, pathA, staffA, key);
            assertThat(chosen.getResponse().getStatus()).isEqualTo(200);
            var body = json.readTree(chosen.getResponse().getContentAsString());
            assertThat(body.path("outcome").asText()).isEqualTo("LATE_ARRIVAL_RECOVERY");
            assertThat(body.path("assignment").path("ticketId").asText()).isEqualTo(lateA.toString());
            assertThat(json.readTree(dispatch(a, pathA, staffA, key).getResponse().getContentAsString())).isEqualTo(body);
            assertThat(lateProgress(a)).isZero();
            assertThat(lateProgress(b)).isZero();
            assertThat(jdbc.queryForObject("SELECT gate_open FROM recovery_state WHERE est_id=?", Boolean.class, bytes(a.id()))).isFalse();
            UUID ordinaryB = walkIn(b, pathB, staffB);
            var selectedB = dispatchBody(b, pathB, staffB);
            assertThat(selectedB.path("outcome").asText()).isEqualTo("FIFO_ORDER");
            assertThat(selectedB.path("assignment").path("ticketId").asText()).isEqualTo(ordinaryB.toString());
            assertThat(lateProgress(b)).isOne();
            assertThat(jdbc.queryForObject("SELECT gate_open FROM recovery_state WHERE est_id=?", Boolean.class, bytes(b.id()))).isTrue();
        } finally { TIME.set(NOW); }
    }

    private UUID lateAdmission(TenantFixture tenant, String path, MockHttpSession staff, UUID booking) throws Exception {
        var response = mvc.perform(post(path + "/api/v1/staff/bookings/{id}/admit-late", booking)
                .session(staff).with(csrf()).header("Idempotency-Key", UUID.randomUUID())
                .contentType("application/json").content(json.writeValueAsString(Map.of("sessionId", tenant.session(),
                        "businessDate", tenant.date(), "serviceCode", "REGISTRATION", "verifiedPresent", true))))
                .andExpect(status().isCreated()).andReturn().getResponse();
        return UUID.fromString(json.readTree(response.getContentAsString()).path("ticketId").asText());
    }

    private int lateProgress(TenantFixture tenant) {
        var values = jdbc.queryForList("SELECT late_progress FROM recovery_state WHERE est_id=?", Integer.class, bytes(tenant.id()));
        return values.isEmpty() ? 0 : values.getFirst();
    }

    private int recoveryProgress(TenantFixture fixture) {
        var rows = jdbc.queryForList("SELECT missed_progress FROM recovery_state WHERE est_id=?", Integer.class, bytes(fixture.id()));
        return rows.isEmpty() ? 0 : rows.getFirst();
    }

    @Test
    void retentionRemovesOnlyExpiredDeliveryForAuthorizedTenant() throws Exception {
        var a = seed("retention-alpha", "Retention A");
        var b = seed("retention-bravo", "Retention B");
        String pathA = "/t/retention-alpha", pathB = "/t/retention-bravo";
        for (var fixture : List.of(a, b)) {
            String path = fixture == a ? pathA : pathB;
            String api = path + "/api/v1";
            book(api, fixture, context(api), UUID.randomUUID());
        }
        UUID admin = UUID.randomUUID();
        String password = UUID.randomUUID().toString();
        jdbc.update("INSERT INTO staff_account(id,est_id,username,password_hash) VALUES (?,?,'retention-admin',?)",
                bytes(admin), bytes(a.id()), passwords.encode(password));
        jdbc.update("INSERT INTO staff_role(est_id,staff_id,role) VALUES (?,?,'ADMINISTRATOR')", bytes(a.id()), bytes(admin));
        var session = (MockHttpSession) mvc.perform(post(pathA + "/staff/login").with(csrf()).with(request -> { request.setRemoteAddr(loginAddress); return request; })
                        .param("username", "retention-admin").param("password", password))
                .andExpect(redirectedUrl(pathA + "/staff")).andReturn().getRequest().getSession(false);
        UUID key = UUID.randomUUID();
        try {
            TIME.set(NOW.plusSeconds(16 * 60));
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM credential_delivery WHERE est_id=?", Integer.class, bytes(a.id()))).isOne();
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM credential_delivery WHERE est_id=?", Integer.class, bytes(b.id()))).isOne();
            // A second authorized context supplies an unexpired delivery in the same tenant.
            book(pathA + "/api/v1", a, context(pathA + "/api/v1"), UUID.randomUUID());
            int outcomesBefore = jdbc.queryForObject("SELECT COUNT(*) FROM operation_outcome WHERE est_id=?", Integer.class, bytes(a.id()));
            for (int n = 0; n < 2; n++) {
                mvc.perform(post(pathA + "/api/v1/staff/admin/retention").session(session).with(csrf())
                        .header("Idempotency-Key", key).contentType("application/json").content("{\"verified\":true}"))
                        .andExpect(status().isOk());
            }
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM credential_delivery WHERE est_id=?", Integer.class, bytes(a.id()))).isOne();
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM credential_delivery WHERE est_id=?", Integer.class, bytes(b.id()))).isOne();
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM operation_outcome WHERE est_id=?", Integer.class, bytes(a.id()))).isEqualTo(outcomesBefore + 1);
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM credential_delivery d LEFT JOIN operation_outcome o ON o.est_id=d.est_id AND o.id=d.outcome_id WHERE d.est_id IN (?,?) AND o.id IS NULL", Integer.class, bytes(a.id()), bytes(b.id()))).isZero();
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM reservation WHERE est_id IN (?,?) AND status='CONFIRMED'",
                    Integer.class, bytes(a.id()), bytes(b.id()))).isEqualTo(3);
            assertThat(outcomes(a, key)).isOne();
        } finally {
            TIME.set(NOW);
        }
    }

    @Test
    void schedulerContinuesAfterTenantAuditFailureWithoutCommittingFailedWork() throws Exception {
        var today = NOW.atZone(ZoneOffset.UTC).toLocalDate();
        var first = seed("failure-alpha", "Failure A", today);
        var second = seed("failure-bravo", "Failure B", today);
        var a = first.id().toString().compareTo(second.id().toString()) < 0 ? first : second;
        var b = a == first ? second : first;
        String pathA = a == first ? "/t/failure-alpha" : "/t/failure-bravo";
        String pathB = b == first ? "/t/failure-alpha" : "/t/failure-bravo";
        var staffA = operator(a, pathA);
        var staffB = operator(b, pathB);
        walkIn(a, pathA, staffA);
        walkIn(b, pathB, staffB);
        assertThat(dispatch(a, pathA, staffA, UUID.randomUUID()).getResponse().getStatus()).isEqualTo(200);
        assertThat(dispatch(b, pathB, staffB, UUID.randomUUID()).getResponse().getStatus()).isEqualTo(200);
        String hex = a.id().toString().replace("-", "");
        jdbc.execute("ALTER TABLE business_audit ADD CONSTRAINT reject_fixture_miss CHECK "
                + "(NOT (est_id=UNHEX('" + hex + "') AND action='MISS'))");
        Object worker = worker("io.queuenexus.queue.QueueMaintenance", tenants, queue);
        try {
            TIME.set(NOW.plusSeconds(180));
            ReflectionTestUtils.invokeMethod(worker, "reconcile");
            assertThat(assignmentStatus(a)).isEqualTo("CALLED");
            assertThat(assignmentStatus(b)).isEqualTo("MISSED");
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM operation_outcome WHERE est_id=? AND operation='MISS'",
                    Integer.class, bytes(a.id()))).isZero();
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM operation_outcome WHERE est_id=? AND operation='MISS'",
                    Integer.class, bytes(b.id()))).isOne();
        } finally {
            jdbc.execute("ALTER TABLE business_audit DROP CHECK reject_fixture_miss");
            TIME.set(NOW);
        }
        try {
            TIME.set(NOW.plusSeconds(180));
            ReflectionTestUtils.invokeMethod(worker, "reconcile");
            assertThat(assignmentStatus(a)).isEqualTo("MISSED");
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM operation_outcome WHERE est_id=? AND operation='MISS'",
                    Integer.class, bytes(b.id()))).isOne();
        } finally {
            TIME.set(NOW);
        }
    }

    @Test
    void reconciliationHoldAndIncidentAuthorityAreTenantScoped() throws Exception {
        var today = NOW.atZone(ZoneOffset.UTC).toLocalDate();
        var a = seed("hold-alpha", "Hold A", today);
        var b = seed("hold-bravo", "Hold B", today);
        String pathA = "/t/hold-alpha", pathB = "/t/hold-bravo";
        var staffA = operator(a, pathA);
        var staffB = operator(b, pathB);
        walkIn(a, pathA, staffA);
        walkIn(b, pathB, staffB);
        var declared = mvc.perform(post(pathA + "/api/v1/staff/incidents").session(staffA).with(csrf())
                        .header("Idempotency-Key", UUID.randomUUID()).contentType("application/json")
                        .content("{\"reason\":\"MANUAL_ACTIVITY_SUSPECTED\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        var incident = UUID.fromString(json.readTree(declared).path("incidentId").asText());
        var deniedKey = UUID.randomUUID();
        mvc.perform(post(pathB + "/api/v1/staff/incidents/{id}/resolve", incident).session(staffB).with(csrf())
                        .header("Idempotency-Key", deniedKey).contentType("application/json")
                        .content("{\"verified\":true}"))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("INVALID_STATE_TRANSITION"));
        assertThat(outcomes(b, deniedKey)).isZero();
        assertThat(dispatch(a, pathA, staffA, UUID.randomUUID()).getResponse().getStatus()).isEqualTo(409);
        var callB = dispatchBody(b, pathB, staffB);
        assertThat(callB.path("assignment").path("ticketId").asText()).isNotBlank();
        assertThat(assignments(a)).isZero();
        assertThat(assignments(b)).isOne();
        mvc.perform(post(pathA + "/api/v1/staff/incidents/{id}/resolve", incident).session(staffA).with(csrf())
                        .header("Idempotency-Key", UUID.randomUUID()).contentType("application/json")
                        .content("{\"verified\":true}"))
                .andExpect(status().isOk());
        assertThat(dispatchBody(a, pathA, staffA).path("assignment").path("ticketId").asText()).isNotBlank();
    }

    @Test
    void retentionProtectsReplayableAndObservedStandaloneTicketsAcrossTenants() throws Exception {
        var today = NOW.atZone(ZoneOffset.UTC).toLocalDate();
        var a = seed("retained-alpha", "Retention A", today);
        var b = seed("retained-bravo", "Retention B", today);
        String pathA = "/t/retained-alpha", pathB = "/t/retained-bravo";
        var staffA = operator(a, pathA);
        var staffB = operator(b, pathB);
        UUID ticketA = walkIn(a, pathA, staffA);
        UUID ticketB = walkIn(b, pathB, staffB);
        UUID replayKey = UUID.randomUUID();
        var calledA = dispatch(a, pathA, staffA, replayKey);
        var bodyA = json.readTree(calledA.getResponse().getContentAsString());
        finish(bodyA, pathA, staffA);
        UUID observedA = walkIn(a, pathA, staffA);
        finish(dispatchBody(a, pathA, staffA), pathA, staffA);
        var holdA = mvc.perform(post(pathA + "/api/v1/staff/incidents").session(staffA).with(csrf())
                        .header("Idempotency-Key", UUID.randomUUID()).contentType("application/json")
                        .content("{\"reason\":\"MANUAL_ACTIVITY_SUSPECTED\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        UUID incidentA = UUID.fromString(json.readTree(holdA).path("incidentId").asText());
        mvc.perform(post(pathA + "/api/v1/staff/incidents/{id}/observe", incidentA).session(staffA).with(csrf())
                        .header("Idempotency-Key", UUID.randomUUID()).contentType("application/json")
                        .content(json.writeValueAsString(Map.of("reference", "OFF-A-KEEP", "ticketId", observedA,
                                "observedAt", NOW, "outcome", "CONFLICT", "reason", "CONFLICT_REQUIRES_REVIEW"))))
                .andExpect(status().isOk());
        mvc.perform(post(pathA + "/api/v1/staff/incidents/{id}/observe", incidentA).session(staffA).with(csrf())
                        .header("Idempotency-Key", UUID.randomUUID()).contentType("application/json")
                        .content(json.writeValueAsString(Map.of("reference", "OFF-A-CLEAR", "ticketId", observedA,
                                "observedAt", NOW, "outcome", "CONFLICT_CLEARED", "reason", "OFFLINE_FACT_VERIFIED",
                                "resolvesReference", "OFF-A-KEEP"))))
                .andExpect(status().isOk());
        mvc.perform(post(pathA + "/api/v1/staff/incidents/{id}/resolve", incidentA).session(staffA).with(csrf())
                        .header("Idempotency-Key", UUID.randomUUID()).contentType("application/json")
                        .content("{\"verified\":true}"))
                .andExpect(status().isOk());
        var calledB = dispatchBody(b, pathB, staffB);
        finish(calledB, pathB, staffB);
        var holdB = mvc.perform(post(pathB + "/api/v1/staff/incidents").session(staffB).with(csrf())
                        .header("Idempotency-Key", UUID.randomUUID()).contentType("application/json")
                        .content("{\"reason\":\"MANUAL_ACTIVITY_SUSPECTED\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        UUID incidentB = UUID.fromString(json.readTree(holdB).path("incidentId").asText());
        mvc.perform(post(pathB + "/api/v1/staff/incidents/{id}/observe", incidentB).session(staffB).with(csrf())
                        .header("Idempotency-Key", UUID.randomUUID()).contentType("application/json")
                        .content(json.writeValueAsString(Map.of("reference", "OFF-KEEP", "ticketId", ticketB,
                                "observedAt", NOW, "outcome", "CONFLICT", "reason", "CONFLICT_REQUIRES_REVIEW"))))
                .andExpect(status().isOk());
        UUID admin = UUID.randomUUID();
        String password = UUID.randomUUID().toString();
        jdbc.update("INSERT INTO staff_account(id,est_id,username,password_hash) VALUES (?,?,'retain-admin',?)",
                bytes(admin), bytes(a.id()), passwords.encode(password));
        jdbc.update("INSERT INTO staff_role(est_id,staff_id,role) VALUES (?,?,'ADMINISTRATOR')", bytes(a.id()), bytes(admin));
        try {
            TIME.set(NOW.plusSeconds(100L * 24 * 3600));
            jdbc.update("UPDATE operation_outcome SET expires_at=? WHERE est_id=? AND client_key=?",
                    java.sql.Timestamp.from(TIME.get().plusSeconds(60)), bytes(a.id()), bytes(replayKey));
            var adminSession = (MockHttpSession) mvc.perform(post(pathA + "/staff/login").with(csrf()).with(request -> { request.setRemoteAddr(loginAddress); return request; })
                    .param("username", "retain-admin").param("password", password))
                    .andExpect(redirectedUrl(pathA + "/staff")).andReturn().getRequest().getSession(false);
            for (int n = 0; n < 2; n++) {
                mvc.perform(post(pathA + "/api/v1/staff/admin/retention").session(adminSession).with(csrf())
                        .header("Idempotency-Key", UUID.randomUUID()).contentType("application/json").content("{\"verified\":true}"))
                        .andExpect(status().isOk());
            }
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM ticket WHERE (est_id=? AND id=?) OR (est_id=? AND id=?)",
                    Integer.class, bytes(a.id()), bytes(ticketA), bytes(b.id()), bytes(ticketB))).isEqualTo(2);
            assertThat(outcomes(a, replayKey)).isOne();
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM ticket WHERE est_id=? AND id=?",
                    Integer.class, bytes(a.id()), bytes(observedA))).isOne();
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM offline_observation WHERE est_id=? AND ticket_id=?",
                    Integer.class, bytes(a.id()), bytes(observedA))).isEqualTo(2);
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM offline_observation WHERE est_id=? AND ticket_id=?",
                    Integer.class, bytes(b.id()), bytes(ticketB))).isOne();
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM assignment WHERE est_id=? AND ticket_id=?",
                    Integer.class, bytes(a.id()), bytes(ticketA))).isOne();
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM assignment WHERE est_id=? AND ticket_id=?",
                    Integer.class, bytes(b.id()), bytes(ticketB))).isOne();
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM offline_observation o LEFT JOIN ticket t ON t.est_id=o.est_id AND t.id=o.ticket_id WHERE o.est_id=? AND o.ticket_id IS NOT NULL AND t.id IS NULL",
                    Integer.class, bytes(b.id()))).isZero();
        } finally { TIME.set(NOW); }
    }

    @Test
    void outageObservationsRejectForeignReferencesAndPreserveOccupancy() throws Exception {
        var today = NOW.atZone(ZoneOffset.UTC).toLocalDate();
        var a = seed("outage-alpha", "Outage A", today);
        var b = seed("outage-bravo", "Outage B", today);
        String pathA = "/t/outage-alpha", pathB = "/t/outage-bravo";
        var staffA = operator(a, pathA);
        var staffB = operator(b, pathB);
        UUID ticketB = walkIn(b, pathB, staffB);
        var callB = dispatchBody(b, pathB, staffB);
        UUID assignmentB = UUID.fromString(callB.path("assignment").path("assignmentId").asText());
        String holdA = mvc.perform(post(pathA + "/api/v1/staff/incidents").session(staffA).with(csrf())
                .header("Idempotency-Key", UUID.randomUUID()).contentType("application/json")
                .content("{\"reason\":\"MANUAL_ACTIVITY_SUSPECTED\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        UUID incidentA = UUID.fromString(json.readTree(holdA).path("incidentId").asText());
        UUID denied = UUID.randomUUID();
        mvc.perform(post(pathA + "/api/v1/staff/incidents/{id}/observe", incidentA).session(staffB).with(csrf())
                .header("Idempotency-Key", denied).contentType("application/json")
                .content(json.writeValueAsString(Map.of("reference","OFF-FOREIGN-STAFF", "observedAt", NOW,
                        "outcome","CONFLICT", "reason","CONFLICT_REQUIRES_REVIEW"))))
                .andExpect(status().isUnauthorized());
        assertThat(outcomes(a, denied)).isZero();
        UUID directAssignment = UUID.randomUUID();
        mvc.perform(post(pathA + "/api/v1/staff/incidents/{id}/observe", incidentA).session(staffA).with(csrf())
                .header("Idempotency-Key", directAssignment).contentType("application/json")
                .content(json.writeValueAsString(Map.of("reference","OFF-DIRECT", "assignmentId",assignmentB,
                        "observedAt",NOW,"outcome","CONFLICT", "reason","CONFLICT_REQUIRES_REVIEW"))))
                .andExpect(status().isBadRequest());
        assertThat(outcomes(a, directAssignment)).isZero();
        for (var body : List.of(
                Map.of("reference","OFF-FOREIGN-COUNTER", "counterId",b.counter(), "observedAt",NOW,
                        "outcome","CONFLICT", "reason","CONFLICT_REQUIRES_REVIEW"),
                Map.of("reference","OFF-FOREIGN-TICKET", "ticketId",ticketB, "observedAt",NOW,
                        "outcome","COMPLETED", "reason","OFFLINE_FACT_VERIFIED"),
                Map.of("reference","OFF-FOREIGN-ASSIGNMENT", "ticketId",ticketB, "counterId",b.counter(),
                        "observedAt",NOW,"outcome","VERIFIED_IN_SERVICE", "reason","OFFLINE_FACT_VERIFIED"))) {
            UUID key = UUID.randomUUID();
            var result = mvc.perform(post(pathA + "/api/v1/staff/incidents/{id}/observe", incidentA)
                    .session(staffA).with(csrf()).header("Idempotency-Key",key)
                    .contentType("application/json").content(json.writeValueAsString(body))).andReturn();
            assertThat(result.getResponse().getStatus()).isEqualTo(404);
            assertThat(json.readTree(result.getResponse().getContentAsString()).path("code").asText()).isEqualTo("RESOURCE_NOT_FOUND");
            assertThat(outcomes(a, key)).isZero();
        }
        String holdB = mvc.perform(post(pathB + "/api/v1/staff/incidents").session(staffB).with(csrf())
                .header("Idempotency-Key", UUID.randomUUID()).contentType("application/json")
                .content("{\"reason\":\"MANUAL_ACTIVITY_SUSPECTED\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        UUID incidentB = UUID.fromString(json.readTree(holdB).path("incidentId").asText());
        mvc.perform(post(pathB + "/api/v1/staff/incidents/{id}/observe", incidentB).session(staffB).with(csrf())
                .header("Idempotency-Key", UUID.randomUUID()).contentType("application/json")
                .content(json.writeValueAsString(Map.of("reference","OFF-ONLY-B", "observedAt",NOW,
                        "outcome","CONFLICT", "reason","CONFLICT_REQUIRES_REVIEW"))))
                .andExpect(status().isOk());
        UUID foreignReference = UUID.randomUUID();
        mvc.perform(post(pathA + "/api/v1/staff/incidents/{id}/observe", incidentA).session(staffA).with(csrf())
                .header("Idempotency-Key",foreignReference).contentType("application/json")
                .content(json.writeValueAsString(Map.of("reference","OFF-ONLY-A", "observedAt",NOW,
                        "outcome","CONFLICT_CLEARED", "reason","OFFLINE_FACT_VERIFIED", "resolvesReference","OFF-ONLY-B"))))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("INVALID_STATE_TRANSITION"));
        assertThat(outcomes(a, foreignReference)).isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM offline_observation WHERE est_id=? AND incident_id=?", Integer.class,
                bytes(b.id()),bytes(incidentB))).isOne();
        assertThat(jdbc.queryForObject("SELECT status FROM assignment WHERE est_id=? AND id=?", String.class,
                bytes(b.id()),bytes(assignmentB))).isEqualTo("CALLED");
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM offline_observation WHERE est_id=?", Integer.class, bytes(a.id()))).isZero();
    }

    @Test
    void delegatedRevocationAppliesBeforeReplayingAnExistingOutcome() throws Exception {
        var a = seed("delegation-alpha", "Delegation A");
        var b = seed("delegation-bravo", "Delegation B");
        String pathA = "/t/delegation-alpha";
        String pathB = "/t/delegation-bravo";
        var adminId = UUID.randomUUID();
        var platform = UUID.randomUUID();
        String password = UUID.randomUUID().toString();
        jdbc.update("INSERT INTO staff_account(id,est_id,username,password_hash) VALUES (?,?,'admin',?)",
                bytes(adminId), bytes(a.id()), passwords.encode(password));
        jdbc.update("INSERT INTO staff_role(est_id,staff_id,role) VALUES (?,?,'ADMINISTRATOR')", bytes(a.id()), bytes(adminId));
        jdbc.update("INSERT INTO platform_admin_account(id,username,password_hash,created_at) VALUES (?,'delegation-fixture','INVALID-FIXTURE',?)",
                bytes(platform), java.sql.Timestamp.from(NOW));
        var session = (MockHttpSession) mvc.perform(post(pathA + "/staff/login").with(csrf()).with(request -> { request.setRemoteAddr(loginAddress); return request; })
                        .param("username","admin").param("password",password))
                .andExpect(redirectedUrl(pathA + "/staff")).andReturn().getRequest().getSession(false);
        String permission = "COUNTERS_MANAGE";
        grant(a, adminId, platform, permission);
        long version = jdbc.queryForObject("SELECT config_version FROM establishment WHERE id=?", Long.class, bytes(a.id()));
        String change = json.writeValueAsString(Map.of("counterId", a.counter(), "counterLabel", "Approved A", "expectedVersion", version));
        var key = UUID.randomUUID();
        mvc.perform(configure(pathB, session, key, change)).andExpect(status().isUnauthorized());
        mvc.perform(configure(pathA, session, key, change)).andExpect(status().isOk());
        mvc.perform(configure(pathA, session, UUID.randomUUID(), json.writeValueAsString(
                Map.of("policy", "ARRIVAL_AWARE_FAIR", "expectedVersion", version + 1)))).andExpect(status().isForbidden());
        jdbc.update("DELETE FROM tenant_permission_grant WHERE est_id=? AND staff_id=? AND permission_code=?",
                bytes(a.id()), bytes(adminId), permission);
        mvc.perform(configure(pathA, session, key, change)).andExpect(status().isForbidden());
        grantExistingCeiling(a, adminId, permission);
        new TransactionTemplate(transactions).executeWithoutResult(ignored -> {
            jdbc.update("DELETE FROM tenant_permission_grant WHERE est_id=? AND permission_code=?", bytes(a.id()), permission);
            jdbc.update("DELETE FROM tenant_permission_ceiling WHERE est_id=? AND permission_code=?", bytes(a.id()), permission);
        });
        mvc.perform(configure(pathA, session, key, change)).andExpect(status().isForbidden());
        grant(a, adminId, platform, "STAFF_ROLE_ASSIGN");
        for (var request : List.of(Map.of("action", "GRANT_ROLE", "reason", "ROLE_AUTHORIZED", "role", "SUPERVISOR"),
                Map.of("action", "REVOKE_ROLE", "reason", "ROLE_NO_LONGER_AUTHORIZED", "role", "ADMINISTRATOR"))) {
            var result = mvc.perform(post(pathA + "/api/v1/staff/admin/accounts/{id}/access", adminId)
                    .session(session).with(csrf()).header("Idempotency-Key", UUID.randomUUID())
                    .contentType("application/json").content(json.writeValueAsString(request))).andReturn();
            assertThat(result.getResponse().getStatus()).isEqualTo(409);
        }
        assertThat(jdbc.queryForList("SELECT role FROM staff_role WHERE est_id=? AND staff_id=?", String.class,
                bytes(a.id()), bytes(adminId))).containsExactly("ADMINISTRATOR");
        assertThat(outcomes(a, key)).isOne();
        assertThat(outcomes(b, key)).isZero();
        assertThat(jdbc.queryForObject("SELECT label FROM counter WHERE id=?", String.class, bytes(a.counter()))).isEqualTo("Approved A");
        assertThat(jdbc.queryForObject("SELECT label FROM counter WHERE id=?", String.class, bytes(b.counter()))).isEqualTo("Delegation B");
    }

    @Test
    @org.junit.jupiter.api.extension.ExtendWith(org.springframework.boot.test.system.OutputCaptureExtension.class)
    void tenantProvisioningReplayRollbackExpiryAndAuthorization(org.springframework.boot.test.system.CapturedOutput captured) throws Exception {
        var a = seed("provision-replay-a", "Provision A");
        var b = seed("provision-replay-b", "Provision B");
        UUID admin = UUID.randomUUID(), platform = UUID.randomUUID();
        String loginPassword = "synthetic-supervisor-password", newPassword = "synthetic-provision-password";
        jdbc.update("INSERT INTO staff_account(id,est_id,username,password_hash) VALUES (?,?,'provision-admin',?)", bytes(admin), bytes(a.id()), passwords.encode(loginPassword));
        jdbc.update("INSERT INTO staff_role(est_id,staff_id,role) VALUES (?,?,'ADMINISTRATOR')", bytes(a.id()), bytes(admin));
        jdbc.update("INSERT INTO platform_admin_account(id,username,password_hash,created_at) VALUES (?,'provision-test-platform','INVALID-FIXTURE',?)", bytes(platform), java.sql.Timestamp.from(NOW));
        grant(a, admin, platform, "STAFF_ACCOUNTS_MANAGE");
        grant(a, admin, platform, "STAFF_ROLE_ASSIGN");
        String path = "/t/provision-replay-a", foreignPath = "/t/provision-replay-b";
        var session = (MockHttpSession) mvc.perform(post(path + "/staff/login").with(csrf()).with(request -> { request.setRemoteAddr(loginAddress); return request; }).param("username", "provision-admin").param("password", loginPassword))
                .andExpect(redirectedUrl(path + "/staff")).andReturn().getRequest().getSession(false);
        UUID key = UUID.randomUUID(); String username = "provision-target";
        String body = json.writeValueAsString(Map.of("username", username, "password", newPassword, "role", "RECEPTIONIST"));
        org.mockito.Mockito.doThrow(new org.springframework.dao.DataAccessResourceFailureException("synthetic failure"))
                .when(jdbc).update(org.mockito.ArgumentMatchers.startsWith("INSERT INTO business_audit"), org.mockito.ArgumentMatchers.any(Object[].class));
        try {
            try { mvc.perform(post(path + "/api/v1/staff/admin/provision").session(session).with(csrf()).header("Idempotency-Key", key).contentType("application/json").content(body)).andReturn(); }
            catch (Exception expected) { /* Failure is verified by committed state below. */ }
        } finally { org.mockito.Mockito.reset(jdbc); }
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM staff_account WHERE est_id=? AND username=?", Integer.class, bytes(a.id()), username)).isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM operation_outcome WHERE est_id=? AND client_key=?", Integer.class, bytes(a.id()), bytes(key))).isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM business_audit WHERE est_id=? AND action='ADMIN_PROVISION'", Integer.class, bytes(a.id()))).isZero();
        var response = mvc.perform(post(path + "/api/v1/staff/admin/provision").session(session).with(csrf()).header("Idempotency-Key", key).contentType("application/json").content(body)).andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        var staff = UUID.fromString(json.readTree(response).get("staffId").asText());
        byte[] digest = jdbc.queryForObject("SELECT fingerprint FROM operation_outcome WHERE est_id=? AND actor_id=? AND operation='ADMIN_PROVISION' AND client_key=?", byte[].class, bytes(a.id()), bytes(admin), bytes(key));
        String privateResult = jdbc.queryForObject("SELECT safe_result FROM operation_outcome WHERE est_id=? AND actor_id=? AND operation='ADMIN_PROVISION' AND client_key=?", String.class, bytes(a.id()), bytes(admin), bytes(key));
        String audit = jdbc.queryForObject("SELECT safe_attributes FROM business_audit WHERE est_id=? AND action='ADMIN_PROVISION' AND target_id=?", String.class, bytes(a.id()), bytes(staff));
        assertThat(response + audit).doesNotContain(newPassword, "replay-test", "tenant-provision-hmac-v1", java.util.HexFormat.of().formatHex(digest), java.util.Base64.getEncoder().encodeToString(digest), privateResult);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM staff_role WHERE est_id=? AND staff_id=?", Integer.class, bytes(a.id()), bytes(staff))).isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM tenant_permission_grant WHERE est_id=? AND staff_id=?", Integer.class, bytes(a.id()), bytes(staff))).isZero();
        mvc.perform(post(foreignPath + "/api/v1/staff/admin/provision").session(session).with(csrf()).header("Idempotency-Key", key).contentType("application/json").content(body)).andExpect(status().isUnauthorized());
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM operation_outcome WHERE est_id=? AND client_key=?", Integer.class, bytes(b.id()), bytes(key))).isZero();
        UUID adminB = UUID.randomUUID();
        jdbc.update("INSERT INTO staff_account(id,est_id,username,password_hash) VALUES (?,?,'provision-admin',?)", bytes(adminB), bytes(b.id()), passwords.encode(loginPassword));
        jdbc.update("INSERT INTO staff_role(est_id,staff_id,role) VALUES (?,?,'ADMINISTRATOR')", bytes(b.id()), bytes(adminB));
        grant(b, adminB, platform, "STAFF_ACCOUNTS_MANAGE"); grant(b, adminB, platform, "STAFF_ROLE_ASSIGN");
        var sessionB = (MockHttpSession) mvc.perform(post(foreignPath + "/staff/login").with(csrf()).with(request -> { request.setRemoteAddr(loginAddress); return request; }).param("username", "provision-admin").param("password", loginPassword)).andExpect(redirectedUrl(foreignPath + "/staff")).andReturn().getRequest().getSession(false);
        String foreignResponse = mvc.perform(post(foreignPath + "/api/v1/staff/admin/provision").session(sessionB).with(csrf()).header("Idempotency-Key", key).contentType("application/json").content(body)).andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        assertThat(UUID.fromString(json.readTree(foreignResponse).get("staffId").asText())).isNotEqualTo(staff);
        assertThat(foreignResponse).doesNotContain(staff.toString(), newPassword, "tenant-provision-hmac-v1");
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM operation_outcome WHERE est_id=? AND actor_id=? AND client_key=?", Integer.class, bytes(a.id()), bytes(admin), bytes(key))).isEqualTo(1);
        jdbc.update("DELETE FROM tenant_permission_grant WHERE est_id=? AND staff_id=? AND permission_code='STAFF_ACCOUNTS_MANAGE'", bytes(a.id()), bytes(admin));
        String denial = mvc.perform(post(path + "/api/v1/staff/admin/provision").session(session).with(csrf()).header("Idempotency-Key", key).contentType("application/json").content(body)).andExpect(status().isForbidden()).andReturn().getResponse().getContentAsString();
        assertThat(denial).doesNotContain(newPassword, "replay-test", "tenant-provision-hmac-v1", java.util.HexFormat.of().formatHex(digest), java.util.Base64.getEncoder().encodeToString(digest), privateResult);
        grantExistingCeiling(a, admin, "STAFF_ACCOUNTS_MANAGE");
        jdbc.update("DELETE FROM tenant_permission_grant WHERE est_id=? AND permission_code='STAFF_ROLE_ASSIGN'", bytes(a.id()));
        jdbc.update("DELETE FROM tenant_permission_ceiling WHERE est_id=? AND permission_code='STAFF_ROLE_ASSIGN'", bytes(a.id()));
        mvc.perform(post(path + "/api/v1/staff/admin/provision").session(session).with(csrf()).header("Idempotency-Key", key).contentType("application/json").content(body)).andExpect(status().isForbidden());
        grant(a, admin, platform, "STAFF_ROLE_ASSIGN");
        jdbc.update("UPDATE staff_account SET enabled=FALSE WHERE est_id=? AND id=?", bytes(a.id()), bytes(admin));
        mvc.perform(post(path + "/api/v1/staff/admin/provision").session(session).with(csrf()).header("Idempotency-Key", key).contentType("application/json").content(body)).andExpect(status().isUnauthorized());
        jdbc.update("UPDATE staff_account SET enabled=TRUE WHERE est_id=? AND id=?", bytes(a.id()), bytes(admin));
        var relogin = (MockHttpSession) mvc.perform(post(path + "/staff/login").with(csrf()).with(request -> { request.setRemoteAddr(loginAddress); return request; }).param("username", "provision-admin").param("password", loginPassword)).andExpect(redirectedUrl(path + "/staff")).andReturn().getRequest().getSession(false);
        jdbc.update("UPDATE operation_outcome SET expires_at=? WHERE est_id=? AND actor_id=? AND operation='ADMIN_PROVISION' AND client_key=?", java.sql.Timestamp.from(NOW.minusSeconds(1)), bytes(a.id()), bytes(admin), bytes(key));
        mvc.perform(post(path + "/api/v1/staff/admin/provision").session(relogin).with(csrf()).header("Idempotency-Key", key).contentType("application/json").content(body)).andExpect(status().isCreated());
        mvc.perform(post(path + "/api/v1/staff/admin/retention").session(relogin).with(csrf()).header("Idempotency-Key", UUID.randomUUID()).contentType("application/json").content("{\"verified\":true}")).andExpect(status().isOk());
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM operation_outcome WHERE est_id=? AND actor_id=? AND operation='ADMIN_PROVISION' AND client_key=?", Integer.class, bytes(a.id()), bytes(admin), bytes(key))).isZero();
        mvc.perform(post(path + "/api/v1/staff/admin/provision").session(relogin).with(csrf()).header("Idempotency-Key", key).contentType("application/json").content(body)).andExpect(status().isConflict());
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM staff_account WHERE est_id=? AND username=?", Integer.class, bytes(a.id()), username)).isEqualTo(1);
        assertThat(passwords.matches(newPassword, jdbc.queryForObject("SELECT password_hash FROM staff_account WHERE est_id=? AND id=?", String.class, bytes(a.id()), bytes(staff)))).isTrue();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM business_audit WHERE est_id=? AND action='ADMIN_PROVISION' AND target_id=?", Integer.class, bytes(a.id()), bytes(staff))).isEqualTo(1);
        assertThat(captured.getAll()).doesNotContain(newPassword, loginPassword, "AQEBAQEBAQEBAQEBAQEBAQEBAQEBAQEBAQEBAQEBAQE=", java.util.HexFormat.of().formatHex(digest), java.util.Base64.getEncoder().encodeToString(digest), privateResult);
    }

    private void grant(TenantFixture tenant, UUID admin, UUID platform, String permission) {
        jdbc.update("INSERT INTO tenant_permission_ceiling VALUES (?,?,?,?)", bytes(tenant.id()), permission,
                bytes(platform), java.sql.Timestamp.from(NOW));
        grantExistingCeiling(tenant, admin, permission);
    }

    @Test
    void delegatedReadRevocationAppliesWithoutLoggingOutOperationalStaff() throws Exception {
        var tenant = seed("read-revocation", "Read revocation");
        String path = "/t/read-revocation";
        UUID admin = UUID.randomUUID(), platform = UUID.randomUUID();
        String password = UUID.randomUUID().toString();
        jdbc.update("INSERT INTO staff_account(id,est_id,username,password_hash) VALUES (?,?,'read-admin',?)",
                bytes(admin), bytes(tenant.id()), passwords.encode(password));
        for (String role : List.of("ADMINISTRATOR", "RECEPTIONIST")) {
            jdbc.update("INSERT INTO staff_role(est_id,staff_id,role) VALUES (?,?,?)", bytes(tenant.id()), bytes(admin), role);
        }
        jdbc.update("INSERT INTO platform_admin_account(id,username,password_hash,created_at) VALUES (?,?,'INVALID-FIXTURE',?)",
                bytes(platform), "read-platform-" + platform, java.sql.Timestamp.from(NOW));
        grant(tenant, admin, platform, "COUNTERS_MANAGE");
        grant(tenant, admin, platform, "TENANT_AUDIT_VIEW");
        var session = (MockHttpSession) mvc.perform(post(path + "/staff/login").with(csrf()).with(request -> { request.setRemoteAddr(loginAddress); return request; })
                .param("username", "read-admin").param("password", password))
                .andExpect(redirectedUrl(path + "/staff")).andReturn().getRequest().getSession(false);
        mvc.perform(get(path + "/api/v1/staff/admin/config").session(session)).andExpect(status().isOk());
        mvc.perform(get(path + "/api/v1/staff/admin/audit").session(session)).andExpect(status().isOk());
        jdbc.update("DELETE FROM tenant_permission_grant WHERE est_id=? AND staff_id=? AND permission_code=?",
                bytes(tenant.id()), bytes(admin), "COUNTERS_MANAGE");
        jdbc.update("DELETE FROM tenant_permission_grant WHERE est_id=? AND staff_id=? AND permission_code=?",
                bytes(tenant.id()), bytes(admin), "TENANT_AUDIT_VIEW");
        mvc.perform(get(path + "/api/v1/staff/admin/config").session(session)).andExpect(status().isForbidden());
        mvc.perform(get(path + "/api/v1/staff/admin/audit").session(session)).andExpect(status().isForbidden());
        mvc.perform(get(path + "/staff/reception").session(session)).andExpect(status().isOk());
    }

    @Test
    void draftAllowsDelegatedSetupButNotOperationalAccessEvenForDualRole() throws Exception {
        var tenant = seed("draft-setup", "Draft setup");
        String path = "/t/draft-setup";
        UUID admin = UUID.randomUUID(), platform = UUID.randomUUID();
        String password = UUID.randomUUID().toString();
        jdbc.update("UPDATE establishment SET lifecycle_state='DRAFT',manual_entitlement_state='INACTIVE',first_activated_at=NULL WHERE id=?", bytes(tenant.id()));
        jdbc.update("INSERT INTO staff_account(id,est_id,username,password_hash) VALUES (?,?,'draft-admin',?)",
                bytes(admin), bytes(tenant.id()), passwords.encode(password));
        for (String role : List.of("ADMINISTRATOR", "RECEPTIONIST")) {
            jdbc.update("INSERT INTO staff_role(est_id,staff_id,role) VALUES (?,?,?)", bytes(tenant.id()), bytes(admin), role);
        }
        jdbc.update("INSERT INTO platform_admin_account(id,username,password_hash,created_at) VALUES (?,?,'INVALID-FIXTURE',?)",
                bytes(platform), "draft-platform-" + platform, java.sql.Timestamp.from(NOW));
        grant(tenant, admin, platform, "SCHEDULING_POLICY_MANAGE");
        var session = (MockHttpSession) mvc.perform(post(path + "/staff/login").with(csrf()).with(request -> { request.setRemoteAddr(loginAddress); return request; })
                .param("username", "draft-admin").param("password", password))
                .andExpect(redirectedUrl(path + "/staff")).andReturn().getRequest().getSession(false);
        mvc.perform(get(path + "/api/v1/staff/admin/config").session(session)).andExpect(status().isOk());
        mvc.perform(configure(path, session, UUID.randomUUID(), json.writeValueAsString(
                Map.of("policy", "ARRIVAL_AWARE_FAIR", "expectedVersion", 0)))).andExpect(status().isOk());
        mvc.perform(get(path + "/staff/reception").session(session)).andExpect(status().isNotFound());
        mvc.perform(post(path + "/api/v1/staff/walk-ins").session(session).with(csrf())
                .header("Idempotency-Key", UUID.randomUUID()).contentType("application/json").content("{}"))
                .andExpect(status().isNotFound());
        mvc.perform(post(path + "/api/v1/bookings").with(csrf()).header("Idempotency-Key", UUID.randomUUID())
                .contentType("application/json").content("{}")).andExpect(status().isNotFound());
    }

    @Test
    void profileChangesRequireTenantPermissionAndPreserveIdempotency() throws Exception {
        var a=seed("profile-alpha","Profile A");var b=seed("profile-bravo","Profile B");String path="/t/profile-alpha";
        UUID admin=UUID.randomUUID(),platform=UUID.randomUUID();String password=UUID.randomUUID().toString();
        jdbc.update("INSERT INTO staff_account(id,est_id,username,password_hash) VALUES (?,?,'profile-admin',?)",bytes(admin),bytes(a.id()),passwords.encode(password));
        jdbc.update("INSERT INTO staff_role(est_id,staff_id,role) VALUES (?,?,'ADMINISTRATOR')",bytes(a.id()),bytes(admin));
        jdbc.update("INSERT INTO platform_admin_account(id,username,password_hash,created_at) VALUES (?,?,'INVALID-FIXTURE',?)",bytes(platform),"profile-platform-"+platform,java.sql.Timestamp.from(NOW));
        grant(a,admin,platform,"BUSINESS_PROFILE_MANAGE");grant(a,admin,platform,"PORTAL_BRANDING_MANAGE");
        var session=(MockHttpSession)mvc.perform(post(path+"/staff/login").with(csrf()).with(request -> { request.setRemoteAddr(loginAddress); return request; }).param("username","profile-admin").param("password",password))
                .andExpect(redirectedUrl(path+"/staff")).andReturn().getRequest().getSession(false);
        mvc.perform(get(path+"/api/v1/staff/admin/profile").session(session)).andExpect(status().isOk());
        String body="{\"name\":\"Synthetic New Name\",\"primaryColor\":\"#aabbcc\",\"accentColor\":null,\"updateBranding\":true,\"expectedVersion\":0}";
        UUID key=UUID.randomUUID();
        for(int i=0;i<2;i++) mvc.perform(post(path+"/api/v1/staff/admin/profile").session(session).with(csrf()).header("Idempotency-Key",key).contentType("application/json").content(body))
                .andExpect(status().isOk()).andExpect(jsonPath("$.primaryColor").value("#AABBCC"));
        assertThat(jdbc.queryForObject("SELECT config_version FROM establishment WHERE id=?",Long.class,bytes(a.id()))).isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT name FROM establishment WHERE id=?",String.class,bytes(b.id()))).isEqualTo("Profile B");
        mvc.perform(get("/t/profile-bravo/api/v1/staff/admin/profile").session(session)).andExpect(status().isUnauthorized());
        mvc.perform(post(path+"/api/v1/staff/admin/profile").session(session).with(csrf()).header("Idempotency-Key",UUID.randomUUID()).contentType("application/json")
                .content("{\"primaryColor\":\"url(evil)\",\"updateBranding\":true,\"expectedVersion\":1}")).andExpect(status().isBadRequest());
        jdbc.update("DELETE FROM tenant_permission_grant WHERE est_id=? AND staff_id=? AND permission_code='PORTAL_BRANDING_MANAGE'",bytes(a.id()),bytes(admin));
        mvc.perform(post(path+"/api/v1/staff/admin/profile").session(session).with(csrf()).header("Idempotency-Key",key).contentType("application/json").content(body)).andExpect(status().isForbidden());
    }

    @Test
    void staffPermissionDelegationPreservesCeilingAndTruthfulGrantor() throws Exception {
        var a=seed("permission-alpha","Permission A");var b=seed("permission-bravo","Permission B");String path="/t/permission-alpha";
        UUID admin=UUID.randomUUID(),target=UUID.randomUUID(),foreign=UUID.randomUUID(),platform=UUID.randomUUID();String password=UUID.randomUUID().toString();
        for(var row:List.of(Map.entry(admin,a),Map.entry(target,a),Map.entry(foreign,b)))
            jdbc.update("INSERT INTO staff_account(id,est_id,username,password_hash) VALUES (?,?,?,?)",bytes(row.getKey()),bytes(row.getValue().id()),"p-"+row.getKey(),passwords.encode(password));
        jdbc.update("INSERT INTO staff_role(est_id,staff_id,role) VALUES (?,?,'ADMINISTRATOR')",bytes(a.id()),bytes(admin));
        jdbc.update("INSERT INTO platform_admin_account(id,username,password_hash,created_at) VALUES (?,?,'INVALID-FIXTURE',?)",bytes(platform),"permission-platform-"+platform,java.sql.Timestamp.from(NOW));
        grant(a,admin,platform,"STAFF_ROLE_ASSIGN");grant(a,admin,platform,"COUNTERS_MANAGE");
        var session=(MockHttpSession)mvc.perform(post(path+"/staff/login").with(csrf()).with(request -> { request.setRemoteAddr(loginAddress); return request; }).param("username","p-"+admin).param("password",password)).andExpect(redirectedUrl(path+"/staff")).andReturn().getRequest().getSession(false);
        String body=json.writeValueAsString(Map.of("staffId",target,"permission","COUNTERS_MANAGE","grant",true));UUID key=UUID.randomUUID();
        for(int i=0;i<2;i++)mvc.perform(post(path+"/api/v1/staff/admin/permissions").session(session).with(csrf()).header("Idempotency-Key",key).contentType("application/json").content(body)).andExpect(status().isOk());
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM tenant_permission_grant WHERE est_id=? AND staff_id=? AND granted_by_staff_id=? AND granted_by_platform_admin_id IS NULL",Integer.class,bytes(a.id()),bytes(target),bytes(admin))).isOne();
        for(var other:List.of(admin,foreign))mvc.perform(post(path+"/api/v1/staff/admin/permissions").session(session).with(csrf()).header("Idempotency-Key",UUID.randomUUID()).contentType("application/json")
                .content(json.writeValueAsString(Map.of("staffId",other,"permission","COUNTERS_MANAGE","grant",true)))).andExpect(other.equals(admin)?status().isConflict():status().isNotFound());
        jdbc.update("DELETE FROM tenant_permission_grant WHERE est_id=? AND staff_id=? AND permission_code='COUNTERS_MANAGE'",bytes(a.id()),bytes(admin));
        mvc.perform(post(path+"/api/v1/staff/admin/permissions").session(session).with(csrf()).header("Idempotency-Key",key).contentType("application/json").content(body)).andExpect(status().isForbidden());
    }

    @Test
    void serviceDurationUpdatesLeaveExistingSessionSnapshotsAndOtherTenantsUntouched() throws Exception {
        var a=seed("service-admin-a","Service A");var b=seed("service-admin-b","Service B");String path="/t/service-admin-a";
        UUID admin=UUID.randomUUID(),platform=UUID.randomUUID();String password=UUID.randomUUID().toString();
        jdbc.update("INSERT INTO staff_account(id,est_id,username,password_hash) VALUES (?,?,'service-admin',?)",bytes(admin),bytes(a.id()),passwords.encode(password));
        jdbc.update("INSERT INTO staff_role(est_id,staff_id,role) VALUES (?,?,'ADMINISTRATOR')",bytes(a.id()),bytes(admin));
        jdbc.update("INSERT INTO platform_admin_account(id,username,password_hash,created_at) VALUES (?,?,'INVALID-FIXTURE',?)",bytes(platform),"service-platform-"+platform,java.sql.Timestamp.from(NOW));
        grant(a,admin,platform,"SERVICES_MANAGE");grant(a,admin,platform,"SERVICE_DURATION_MANAGE");
        var session=(MockHttpSession)mvc.perform(post(path+"/staff/login").with(csrf()).with(request -> { request.setRemoteAddr(loginAddress); return request; }).param("username","service-admin").param("password",password)).andExpect(redirectedUrl(path+"/staff")).andReturn().getRequest().getSession(false);
        UUID service=jdbc.queryForObject("SELECT id FROM service WHERE est_id=? AND code='REGISTRATION'",(r,n)->io.queuenexus.shared.BinaryUuid.fromBytes(r.getBytes(1)),bytes(a.id()));
        UUID foreign=jdbc.queryForObject("SELECT id FROM service WHERE est_id=? AND code='REGISTRATION'",(r,n)->io.queuenexus.shared.BinaryUuid.fromBytes(r.getBytes(1)),bytes(b.id()));
        String body=json.writeValueAsString(Map.of("id",service,"durationMinutes",10,"expectedVersion",0));UUID key=UUID.randomUUID();
        for(int i=0;i<2;i++)mvc.perform(post(path+"/api/v1/staff/admin/services").session(session).with(csrf()).header("Idempotency-Key",key).contentType("application/json").content(body)).andExpect(status().isOk());
        assertThat(jdbc.queryForObject("SELECT duration_minutes FROM session_service WHERE est_id=?",Integer.class,bytes(a.id()))).isEqualTo(5);
        assertThat(jdbc.queryForObject("SELECT duration_minutes FROM service WHERE id=?",Integer.class,bytes(foreign))).isEqualTo(5);
        mvc.perform(post(path+"/api/v1/staff/admin/services").session(session).with(csrf()).header("Idempotency-Key",UUID.randomUUID()).contentType("application/json")
                .content(json.writeValueAsString(Map.of("id",service,"enabled",false,"expectedVersion",1)))).andExpect(status().isConflict());
        mvc.perform(post(path+"/api/v1/staff/admin/services").session(session).with(csrf()).header("Idempotency-Key",UUID.randomUUID()).contentType("application/json")
                .content(json.writeValueAsString(Map.of("id",foreign,"durationMinutes",10,"expectedVersion",1)))).andExpect(status().isNotFound());
    }

    @Test
    void counterCompatibilityProtectsStaffedSessionsAndTenantBoundaries() throws Exception {
        var a=seed("counter-admin-a","Counter A");var b=seed("counter-admin-b","Counter B");String path="/t/counter-admin-a";
        UUID admin=UUID.randomUUID(),platform=UUID.randomUUID();String password=UUID.randomUUID().toString();
        jdbc.update("INSERT INTO staff_account(id,est_id,username,password_hash) VALUES (?,?,'counter-admin',?)",bytes(admin),bytes(a.id()),passwords.encode(password));
        jdbc.update("INSERT INTO staff_role(est_id,staff_id,role) VALUES (?,?,'ADMINISTRATOR')",bytes(a.id()),bytes(admin));
        jdbc.update("INSERT INTO platform_admin_account(id,username,password_hash,created_at) VALUES (?,?,'INVALID-FIXTURE',?)",bytes(platform),"counter-platform-"+platform,java.sql.Timestamp.from(NOW));
        grant(a,admin,platform,"COUNTERS_MANAGE");grant(a,admin,platform,"COUNTER_SERVICE_COMPATIBILITY_MANAGE");
        var session=(MockHttpSession)mvc.perform(post(path+"/staff/login").with(csrf()).with(request -> { request.setRemoteAddr(loginAddress); return request; }).param("username","counter-admin").param("password",password)).andExpect(redirectedUrl(path+"/staff")).andReturn().getRequest().getSession(false);
        UUID service=jdbc.queryForObject("SELECT id FROM service WHERE est_id=? AND code='REGISTRATION'",(r,n)->io.queuenexus.shared.BinaryUuid.fromBytes(r.getBytes(1)),bytes(a.id()));
        String unlink=json.writeValueAsString(Map.of("action","UNLINK","counterId",a.counter(),"serviceId",service,"expectedVersion",0));
        mvc.perform(post(path+"/api/v1/staff/admin/counters").session(session).with(csrf()).header("Idempotency-Key",UUID.randomUUID()).contentType("application/json").content(unlink)).andExpect(status().isConflict());
        mvc.perform(post(path+"/api/v1/staff/admin/counters").session(session).with(csrf()).header("Idempotency-Key",UUID.randomUUID()).contentType("application/json")
                .content(json.writeValueAsString(Map.of("action","LINK","counterId",b.counter(),"serviceId",service,"expectedVersion",0)))).andExpect(status().isNotFound());
        String create=json.writeValueAsString(Map.of("action","CREATE","code","C2","label","Counter 2","expectedVersion",0));UUID key=UUID.randomUUID();
        for(int i=0;i<2;i++)mvc.perform(post(path+"/api/v1/staff/admin/counters").session(session).with(csrf()).header("Idempotency-Key",key).contentType("application/json").content(create)).andExpect(status().isOk());
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM counter WHERE est_id=? AND code='C2'",Integer.class,bytes(a.id()))).isOne();
    }

    @Test
    void administratorCanCreateFutureTimeWindowAndSequenceInventoryThroughApi() throws Exception {
        var tenant=seed("session-config","Session config");String path="/t/session-config";
        UUID admin=UUID.randomUUID(),platform=UUID.randomUUID();String password=UUID.randomUUID().toString();
        jdbc.update("INSERT INTO staff_account(id,est_id,username,password_hash) VALUES (?,?,'session-admin',?)",bytes(admin),bytes(tenant.id()),passwords.encode(password));
        jdbc.update("INSERT INTO staff_role(est_id,staff_id,role) VALUES (?,?,'ADMINISTRATOR')",bytes(tenant.id()),bytes(admin));
        jdbc.update("INSERT INTO staff_counter(est_id,staff_id,counter_id) VALUES (?,?,?)",bytes(tenant.id()),bytes(admin),bytes(tenant.counter()));
        jdbc.update("INSERT INTO platform_admin_account(id,username,password_hash,created_at) VALUES (?,?,'INVALID-FIXTURE',?)",bytes(platform),"session-platform-"+platform,java.sql.Timestamp.from(NOW));
        for(String permission:List.of("SESSIONS_MANAGE","COUNTERS_MANAGE","CAPACITY_MANAGE","BOOKING_MODE_MANAGE","ARRIVAL_WINDOW_POLICY_MANAGE")) grant(tenant,admin,platform,permission);
        var session=(MockHttpSession)mvc.perform(post(path+"/staff/login").with(csrf()).with(request -> { request.setRemoteAddr(loginAddress); return request; }).param("username","session-admin").param("password",password)).andExpect(redirectedUrl(path+"/staff")).andReturn().getRequest().getSession(false);
        var service=jdbc.queryForObject("SELECT id FROM service WHERE est_id=?",(r,n)->io.queuenexus.shared.BinaryUuid.fromBytes(r.getBytes(1)),bytes(tenant.id()));
        var day=NOW.atZone(ZoneOffset.UTC).toLocalDate().plusDays(2);var open=day.atTime(9,0).toInstant(ZoneOffset.UTC);var end=day.atTime(12,0).toInstant(ZoneOffset.UTC);var grace=end.plusSeconds(1800);
        var common=new HashMap<String,Object>();common.put("businessDate",day);common.put("opensAt",open);common.put("scheduledEndAt",end);common.put("graceSupportUntil",grace);common.put("reservationPercent",60);common.put("walkInPercent",30);common.put("bufferPercent",10);common.put("counterIds",List.of(tenant.counter()));common.put("staffedIntervals",List.of(Map.of("counterId",tenant.counter(),"startsAt",open,"endsAt",grace)));common.put("expectedVersion",0);
        common.put("services",List.of(Map.of("serviceId",service,"mode","TIME_WINDOW_BASED","arrivalWindowMinutes",30,"bookingCutoffMinutesBeforeSlot",10)));
        var window=mvc.perform(post(path+"/api/v1/staff/admin/sessions").session(session).with(csrf()).header("Idempotency-Key",UUID.randomUUID()).contentType("application/json").content(json.writeValueAsString(common)))
                .andExpect(status().isCreated()).andReturn();
        assertThat(json.readTree(window.getResponse().getContentAsString()).path("inventoryRows").asInt()).isEqualTo(6);
        UUID windowSession=UUID.fromString(json.readTree(window.getResponse().getContentAsString()).path("sessionId").asText());
        common.put("expectedVersion",1);
        mvc.perform(put(path+"/api/v1/staff/admin/sessions/{id}",windowSession).session(session).with(csrf()).header("Idempotency-Key",UUID.randomUUID()).contentType("application/json").content(json.writeValueAsString(common)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.inventoryRows").value(6));
        UUID windowInventory=jdbc.queryForObject("SELECT id FROM booking_inventory WHERE est_id=? AND session_service_id=(SELECT id FROM session_service WHERE est_id=? AND session_id=?) ORDER BY slot_start LIMIT 1",
                (r,n)->io.queuenexus.shared.BinaryUuid.fromBytes(r.getBytes(1)),bytes(tenant.id()),bytes(tenant.id()),bytes(windowSession));
        int beforeCapacity=jdbc.queryForObject("SELECT unit_cap FROM booking_inventory WHERE est_id=? AND id=?",Integer.class,bytes(tenant.id()),bytes(windowInventory));
        mvc.perform(post(path+"/api/v1/staff/admin/inventory").session(session).with(csrf()).header("Idempotency-Key",UUID.randomUUID()).contentType("application/json")
                .content(json.writeValueAsString(Map.of("inventoryId",windowInventory,"unitCapacity",beforeCapacity-1,"suspended",false,"expectedVersion",2))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.unitCapacity").value(beforeCapacity-1));
        mvc.perform(post(path+"/api/v1/staff/admin/inventory").session(session).with(csrf()).header("Idempotency-Key",UUID.randomUUID()).contentType("application/json")
                .content(json.writeValueAsString(Map.of("inventoryId",windowInventory,"unitCapacity",beforeCapacity,"suspended",false,"expectedVersion",3))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.unitCapacity").value(beforeCapacity));
        mvc.perform(post(path+"/api/v1/staff/admin/inventory").session(session).with(csrf()).header("Idempotency-Key",UUID.randomUUID()).contentType("application/json")
                .content(json.writeValueAsString(Map.of("inventoryId",windowInventory,"unitCapacity",beforeCapacity,"suspended",true,"expectedVersion",4))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.suspended").value(true));
        var customer=context(path+"/api/v1");
        mvc.perform(post(path+"/api/v1/bookings").with(csrf()).cookie(customer).header("Idempotency-Key",UUID.randomUUID()).contentType("application/json")
                        .content(json.writeValueAsString(Map.of("sessionId",windowSession,"inventoryId",windowInventory,"serviceCode","REGISTRATION","businessDate",day))))
                .andExpect(status().isConflict());
        mvc.perform(post(path+"/api/v1/staff/admin/inventory").session(session).with(csrf()).header("Idempotency-Key",UUID.randomUUID()).contentType("application/json")
                .content(json.writeValueAsString(Map.of("inventoryId",windowInventory,"unitCapacity",beforeCapacity,"suspended",false,"expectedVersion",5))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.suspended").value(false));
        var windowBooking=mvc.perform(post(path+"/api/v1/bookings").with(csrf()).cookie(customer).header("Idempotency-Key",UUID.randomUUID()).contentType("application/json")
                        .content(json.writeValueAsString(Map.of("sessionId",windowSession,"inventoryId",windowInventory,"serviceCode","REGISTRATION","businessDate",day))))
                .andExpect(status().isCreated()).andReturn();
        assertThat(json.readTree(windowBooking.getResponse().getContentAsString()).path("bookingId").asText()).isNotBlank();
        common.put("expectedVersion",6);
        mvc.perform(put(path+"/api/v1/staff/admin/sessions/{id}",windowSession).session(session).with(csrf()).header("Idempotency-Key",UUID.randomUUID()).contentType("application/json").content(json.writeValueAsString(common)))
                .andExpect(status().isConflict());
        var next=new HashMap<>(common);next.put("businessDate",day.plusDays(1));next.put("opensAt",open.plusSeconds(86400));next.put("scheduledEndAt",end.plusSeconds(86400));next.put("graceSupportUntil",grace.plusSeconds(86400));next.put("expectedVersion",6);
        next.put("staffedIntervals",List.of(Map.of("counterId",tenant.counter(),"startsAt",open.plusSeconds(86400),"endsAt",grace.plusSeconds(86400))));
        next.put("services",List.of(Map.of("serviceId",service,"mode","SEQUENCE_BASED","sequenceBookingCutoff",open.plusSeconds(86400).minusSeconds(600),"sequenceAdmissionCutoff",end.plusSeconds(86400).minusSeconds(900))));
        var sequence=mvc.perform(post(path+"/api/v1/staff/admin/sessions").session(session).with(csrf()).header("Idempotency-Key",UUID.randomUUID()).contentType("application/json").content(json.writeValueAsString(next)))
                .andExpect(status().isCreated()).andReturn();
        assertThat(json.readTree(sequence.getResponse().getContentAsString()).path("inventoryRows").asInt()).isOne();
        UUID sequenceSession=UUID.fromString(json.readTree(sequence.getResponse().getContentAsString()).path("sessionId").asText());
        UUID sequenceInventory=jdbc.queryForObject("SELECT id FROM booking_inventory WHERE est_id=? AND session_service_id=(SELECT id FROM session_service WHERE est_id=? AND session_id=?)",
                (r,n)->io.queuenexus.shared.BinaryUuid.fromBytes(r.getBytes(1)),bytes(tenant.id()),bytes(tenant.id()),bytes(sequenceSession));
        TIME.set(open.plusSeconds(86400).minusSeconds(900));
        mvc.perform(post(path+"/api/v1/bookings").with(csrf()).cookie(customer).header("Idempotency-Key",UUID.randomUUID()).contentType("application/json")
                        .content(json.writeValueAsString(Map.of("sessionId",sequenceSession,"inventoryId",sequenceInventory,"serviceCode","REGISTRATION","businessDate",day.plusDays(1)))))
                .andExpect(status().isCreated());
    }

    @Test
    void arrivalWindowCapacityUsesOnlyWindowMinutesAndRollsBackInvalidSessions() throws Exception {
        var tenant=seed("capacity-boundary-"+UUID.randomUUID().toString().substring(0,8),"Capacity boundary");
        String root="/t/"+jdbc.queryForObject("SELECT tenant_slug FROM establishment WHERE id=?",String.class,bytes(tenant.id()));
        UUID admin=UUID.randomUUID(),platform=UUID.randomUUID();String password=UUID.randomUUID().toString();
        jdbc.update("UPDATE service SET duration_minutes=2 WHERE est_id=? AND code='REGISTRATION'",bytes(tenant.id()));
        jdbc.update("INSERT INTO staff_account(id,est_id,username,password_hash) VALUES (?,?,'capacity-admin',?)",bytes(admin),bytes(tenant.id()),passwords.encode(password));
        jdbc.update("INSERT INTO staff_role(est_id,staff_id,role) VALUES (?,?,'ADMINISTRATOR')",bytes(tenant.id()),bytes(admin));
        jdbc.update("INSERT INTO staff_counter(est_id,staff_id,counter_id) VALUES (?,?,?)",bytes(tenant.id()),bytes(admin),bytes(tenant.counter()));
        jdbc.update("INSERT INTO platform_admin_account(id,username,password_hash,created_at) VALUES (?,?,'INVALID-FIXTURE',?)",bytes(platform),"capacity-platform-"+platform,java.sql.Timestamp.from(NOW));
        for(String permission:List.of("SESSIONS_MANAGE","COUNTERS_MANAGE","CAPACITY_MANAGE","BOOKING_MODE_MANAGE","ARRIVAL_WINDOW_POLICY_MANAGE")) grant(tenant,admin,platform,permission);
        var staff=(MockHttpSession)mvc.perform(post(root+"/staff/login").with(csrf()).with(request -> {request.setRemoteAddr(loginAddress);return request;})
                .param("username","capacity-admin").param("password",password)).andExpect(redirectedUrl(root+"/staff")).andReturn().getRequest().getSession(false);
        UUID service=jdbc.queryForObject("SELECT id FROM service WHERE est_id=? AND code='REGISTRATION'",(r,n)->io.queuenexus.shared.BinaryUuid.fromBytes(r.getBytes(1)),bytes(tenant.id()));
        LocalDate day=NOW.atZone(ZoneOffset.UTC).toLocalDate().plusDays(3);
        Instant open=day.atTime(9,0).toInstant(ZoneOffset.UTC),end=open.plusSeconds(600),grace=end.plusSeconds(120);
        var body=new HashMap<String,Object>();body.put("businessDate",day);body.put("opensAt",open);body.put("scheduledEndAt",end);body.put("graceSupportUntil",grace);
        body.put("reservationPercent",60);body.put("walkInPercent",30);body.put("bufferPercent",10);body.put("counterIds",List.of(tenant.counter()));
        body.put("staffedIntervals",List.of(Map.of("counterId",tenant.counter(),"startsAt",open,"endsAt",grace)));
        body.put("services",List.of(Map.of("serviceId",service,"mode","TIME_WINDOW_BASED","arrivalWindowMinutes",2,"bookingCutoffMinutesBeforeSlot",10)));
        body.put("expectedVersion",0);
        var invalid=mvc.perform(post(root+"/api/v1/staff/admin/sessions").session(staff).with(csrf()).header("Idempotency-Key",UUID.randomUUID())
                .contentType("application/json").content(json.writeValueAsString(body))).andExpect(status().isConflict()).andReturn();
        assertThat(json.readTree(invalid.getResponse().getContentAsString()).path("detail").asText()).contains("arrival window and service duration");
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM operating_session WHERE est_id=? AND business_date=?",Integer.class,bytes(tenant.id()),day)).isZero();
        assertThat(jdbc.queryForObject("SELECT config_version FROM establishment WHERE id=?",Long.class,bytes(tenant.id()))).isZero();
        body.put("reservationPercent",100);body.put("walkInPercent",0);body.put("bufferPercent",0);
        body.put("staffedIntervals",List.of(Map.of("counterId",tenant.counter(),"startsAt",open,"endsAt",open.plusSeconds(180))));
        mvc.perform(post(root+"/api/v1/staff/admin/sessions").session(staff).with(csrf()).header("Idempotency-Key",UUID.randomUUID())
                .contentType("application/json").content(json.writeValueAsString(body))).andExpect(status().isConflict());
        body.put("staffedIntervals",List.of(Map.of("counterId",tenant.counter(),"startsAt",open,"endsAt",grace)));
        var valid=mvc.perform(post(root+"/api/v1/staff/admin/sessions").session(staff).with(csrf()).header("Idempotency-Key",UUID.randomUUID())
                .contentType("application/json").content(json.writeValueAsString(body))).andExpect(status().isCreated()).andReturn();
        UUID session=UUID.fromString(json.readTree(valid.getResponse().getContentAsString()).path("sessionId").asText());
        assertThat(json.readTree(valid.getResponse().getContentAsString()).path("inventoryRows").asInt()).isEqualTo(5);
        assertThat(jdbc.queryForList("SELECT unit_cap FROM booking_inventory WHERE est_id=? AND session_service_id=(SELECT id FROM session_service WHERE est_id=? AND session_id=?)",Integer.class,bytes(tenant.id()),bytes(tenant.id()),bytes(session)))
                .containsOnly(1);
        var customer=context(root+"/api/v1");
        var availability=mvc.perform(get(root+"/api/v1/catalog/sessions/{id}/availability",session).cookie(customer)
                .param("serviceCode","REGISTRATION").param("date",day.toString())).andExpect(status().isOk()).andReturn();
        assertThat(json.readTree(availability.getResponse().getContentAsString()).size()).isPositive();
    }

    private void grantExistingCeiling(TenantFixture tenant, UUID admin, String permission) {
        jdbc.update("INSERT INTO tenant_permission_grant(est_id,staff_id,permission_code,granted_by_staff_id,granted_at) VALUES (?,?,?,?,?)", bytes(tenant.id()), bytes(admin),
                permission, bytes(admin), java.sql.Timestamp.from(NOW));
    }

    private org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder configure(
            String path, MockHttpSession session, UUID key, String body) {
        return post(path + "/api/v1/staff/admin/config").session(session).with(csrf())
                .header("Idempotency-Key", key).contentType("application/json").content(body);
    }

    private MvcResult bookingRequest(String path, TenantFixture fixture, Cookie cookie, UUID key) throws Exception {
        return mvc.perform(post(path + "/bookings").with(csrf()).cookie(cookie).header("Idempotency-Key", key)
                .contentType("application/json").content(json.writeValueAsString(fixture.request()))).andReturn();
    }

    private static <T> List<T> together(List<Callable<T>> calls) throws Exception {
        var barrier = new CyclicBarrier(calls.size());
        try (var pool = Executors.newVirtualThreadPerTaskExecutor()) {
            var futures = calls.stream().map(task -> pool.submit(() -> {
                barrier.await(8, TimeUnit.SECONDS);
                return task.call();
            })).toList();
            var values = new java.util.ArrayList<T>();
            for (var f : futures) values.add(f.get(15, TimeUnit.SECONDS));
            return values;
        }
    }

    private UUID committedBooking(List<MvcResult> results) throws Exception {
        assertThat(results.stream().map(r -> r.getResponse().getStatus())).containsExactlyInAnyOrder(201, 409);
        UUID booked = null;
        for (var result : results) {
            var body = json.readTree(result.getResponse().getContentAsString());
            if (result.getResponse().getStatus() == 201) booked = UUID.fromString(body.path("bookingId").asText());
            else assertThat(body.path("code").asText()).isEqualTo("BOOKING_QUOTA_EXHAUSTED");
        }
        return java.util.Objects.requireNonNull(booked);
    }

    private static Object worker(String className, Object... dependencies) throws ReflectiveOperationException {
        var constructor = Class.forName(className).getDeclaredConstructors()[0];
        constructor.setAccessible(true);
        return constructor.newInstance(dependencies);
    }

    private int units(TenantFixture fixture) {
        return jdbc.queryForObject("SELECT used_units FROM booking_inventory WHERE est_id=? AND id=?",
                Integer.class, bytes(fixture.id()), bytes(fixture.inventory()));
    }

    private int outcomes(TenantFixture fixture, UUID key) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM operation_outcome WHERE est_id=? AND client_key=?",
                Integer.class, bytes(fixture.id()), bytes(key));
    }

    private List<String> movements(TenantFixture fixture, UUID booking) {
        return jdbc.queryForList("SELECT kind FROM quota_movement WHERE est_id=? AND reservation_id=? ORDER BY kind",
                String.class, bytes(fixture.id()), bytes(booking));
    }

    private UUID walkIn(TenantFixture fixture, String path, MockHttpSession staff) throws Exception {
        var response = mvc.perform(post(path + "/api/v1/staff/walk-ins").session(staff).with(csrf())
                .header("Idempotency-Key",UUID.randomUUID()).contentType("application/json")
                .content(json.writeValueAsString(Map.of("sessionId",fixture.session(),
                        "businessDate",fixture.date(),"serviceCode","REGISTRATION","verifiedPresent",true))))
                .andExpect(status().isCreated()).andReturn().getResponse();
        return UUID.fromString(json.readTree(response.getContentAsString()).path("ticketId").asText());
    }

    private MvcResult dispatch(TenantFixture fixture, String path, MockHttpSession staff, UUID key) throws Exception {
        return mvc.perform(post(path + "/api/v1/staff/counters/{id}/call-next",fixture.counter())
                .session(staff).with(csrf()).header("Idempotency-Key",key)).andReturn();
    }

    private int assignments(TenantFixture fixture) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM assignment WHERE est_id=?", Integer.class, bytes(fixture.id()));
    }

    private String assignmentStatus(TenantFixture fixture) {
        return jdbc.queryForObject("SELECT status FROM assignment WHERE est_id=?", String.class, bytes(fixture.id()));
    }

    private String reservationStatus(TenantFixture fixture) {
        return jdbc.queryForObject("SELECT status FROM reservation WHERE est_id=?", String.class, bytes(fixture.id()));
    }

    private String sessionPhase(TenantFixture fixture) {
        return jdbc.queryForObject("SELECT phase FROM operating_session WHERE est_id=? AND id=?", String.class,
                bytes(fixture.id()), bytes(fixture.session()));
    }

    private MockHttpSession operator(TenantFixture tenant, String path) throws Exception {
        UUID id = UUID.randomUUID();
        String password = UUID.randomUUID().toString();
        jdbc.update("INSERT INTO staff_account(id,est_id,username,password_hash) VALUES (?,?,'operator',?)",
                bytes(id),bytes(tenant.id()),passwords.encode(password));
        for (String role : java.util.List.of("RECEPTIONIST","COUNTER_OPERATOR","SUPERVISOR")) {
            jdbc.update("INSERT INTO staff_role(est_id,staff_id,role) VALUES (?,?,?)",bytes(tenant.id()),bytes(id),role);
        }
        jdbc.update("INSERT INTO staff_counter(est_id,staff_id,counter_id) VALUES (?,?,?)",
                bytes(tenant.id()),bytes(id),bytes(tenant.counter()));
        return (MockHttpSession) mvc.perform(post(path + "/staff/login").with(csrf()).with(request -> { request.setRemoteAddr(loginAddress); return request; })
                        .param("username","operator").param("password",password))
                .andExpect(redirectedUrl(path + "/staff")).andReturn().getRequest().getSession(false);
    }

    private Cookie context(String path) throws Exception {
        return mvc.perform(post(path + "/customer/context").with(csrf())).andExpect(status().isOk())
                .andReturn().getResponse().getCookie("QN_CUSTOMER");
    }

    private com.fasterxml.jackson.databind.JsonNode book(String path, TenantFixture tenant, Cookie cookie, UUID key)
            throws Exception {
        return json.readTree(mvc.perform(post(path + "/bookings").with(csrf()).cookie(cookie)
                        .header("Idempotency-Key", key).contentType("application/json")
                        .content(json.writeValueAsString(tenant.request())))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString());
    }

    private TenantFixture seed(String slug, String label) {
        return seed(slug, label, NOW.atZone(ZoneOffset.UTC).toLocalDate().plusDays(1));
    }

    private TenantFixture seed(String slug, String label, LocalDate tomorrow) {
        UUID tenant=UUID.randomUUID(), session=UUID.randomUUID(), service=UUID.randomUUID(),
                config=UUID.randomUUID(), inventory=UUID.randomUUID(), counter=UUID.randomUUID();
        var open = tomorrow.atTime(9, 0);
        var end = open.plusHours(3);
        jdbc.update("""
                INSERT INTO establishment(id,code,name,zone,policy,tenant_slug,lifecycle_state,manual_entitlement_state,first_activated_at)
                VALUES (?,?,?,'UTC','FIFO',?,'ACTIVE','ACTIVE',CURRENT_TIMESTAMP(6))
                """, bytes(tenant),slug,label,slug);
        jdbc.update("INSERT INTO est_coordination(est_id) VALUES (?)", bytes(tenant));
        jdbc.update("INSERT INTO service(id,est_id,code,label,duration_minutes) VALUES (?,?,'REGISTRATION',?,5)",
                bytes(service),bytes(tenant),label);
        jdbc.update("INSERT INTO counter(id,est_id,code,label) VALUES (?,?,'C1',?)",bytes(counter),bytes(tenant),label);
        jdbc.update("INSERT INTO counter_service(est_id,counter_id,service_id) VALUES (?,?,?)",bytes(tenant),bytes(counter),bytes(service));
        jdbc.update("""
                INSERT INTO operating_session(id,est_id,business_date,zone,open_at,scheduled_end_at,grace_support_until)
                VALUES (?,?,?,'UTC',?,?,?)
                """,bytes(session),bytes(tenant),tomorrow,open,end,end);
        jdbc.update("INSERT INTO staffed_interval(id,est_id,session_id,counter_id,starts_at,ends_at) VALUES (?,?,?,?,?,?)",
                bytes(UUID.randomUUID()),bytes(tenant),bytes(session),bytes(counter),open,end);
        jdbc.update("""
                INSERT INTO session_service(id,est_id,session_id,service_id,mode,duration_minutes,arrival_window_minutes)
                VALUES (?,?,?,?,'TIME_WINDOW_BASED',5,30)
                """,bytes(config),bytes(tenant),bytes(session),bytes(service));
        jdbc.update("""
                INSERT INTO booking_inventory(id,est_id,session_service_id,slot_start,slot_end,booking_cutoff,claim_deadline,unit_cap)
                VALUES (?,?,?,?,?,?,?,3)
                """,bytes(inventory),bytes(tenant),bytes(config),open,open.plusMinutes(30),open.minusMinutes(10),open.plusMinutes(40));
        return new TenantFixture(tenant,session,inventory,tomorrow,counter);
    }
}
