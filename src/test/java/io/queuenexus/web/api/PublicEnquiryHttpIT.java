package io.queuenexus.web.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.mysql.MySQLContainer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.concurrent.TimeUnit;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("local")
@AutoConfigureMockMvc
class PublicEnquiryHttpIT {
    private static final MySQLContainer MYSQL = io.queuenexus.testsupport.IntegrationMySql.create();
    private static final java.nio.file.Path ENQUIRY_JOURNAL = createEnquiryJournal();
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired JdbcTemplate jdbc;
    @Autowired JavaMailSender mail;
    @LocalServerPort int serverPort;

    @TestConfiguration(proxyBeanMethods = false)
    static class FakeTransport {
        @Bean @Primary JavaMailSender fakeJavaMailSender() { return mock(JavaMailSender.class); }
    }

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry p) {
        MYSQL.start();
        p.add("spring.datasource.url", MYSQL::getJdbcUrl);
        p.add("spring.datasource.username", MYSQL::getUsername);
        p.add("spring.datasource.password", MYSQL::getPassword);
        p.add("queuenexus.enquiry.enabled", () -> "true");
        p.add("queuenexus.enquiry.throttle-path", ENQUIRY_JOURNAL::toString);
        p.add("spring.mail.username", () -> "smtp-account@example.com");
        p.add("spring.mail.password", () -> "synthetic-test-only-secret");
        p.add("queuenexus.booking.maintenance-enabled", () -> "false");
        p.add("queuenexus.queue.maintenance-enabled", () -> "false");
        p.add("QUEUENEXUS_DELIVERY_ACTIVE_KEY", () -> "fixture");
        p.add("QUEUENEXUS_DELIVERY_KEYS", () -> "fixture:" + java.util.Base64.getEncoder().encodeToString(new byte[32]));
    }

    private static java.nio.file.Path createEnquiryJournal() {
        try { return Files.createTempDirectory("qn-enquiry-it-").resolve("journal.log"); }
        catch (java.io.IOException failure) { throw new ExceptionInInitializerError(failure); }
    }

    @BeforeEach void resetTransport() { reset(mail); }

    @Test void homepageIsGenericAndShowsOnlyConsentedPublishedProfiles() throws Exception {
        java.util.UUID privateTenant = java.util.UUID.randomUUID();
        jdbc.update("INSERT INTO establishment(id,code,name,zone,policy,tenant_slug,lifecycle_state,manual_entitlement_state) VALUES (?,?,?,?,?,?,?,?)",
                io.queuenexus.shared.BinaryUuid.bytes(privateTenant), "private-fixture", "Private Unpublished Business", "UTC", "FIFO",
                "unpublished-demo", "DRAFT", "INACTIVE");
        jdbc.update("INSERT INTO featured_client_profile(est_id,industry,public_description,public_website,publication_state) VALUES (?,?,?,?,?)",
                io.queuenexus.shared.BinaryUuid.bytes(privateTenant), "retail", "Private profile must remain hidden", "https://example.test", "UNPUBLISHED");
        var response = mvc.perform(get("/")).andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Less Waiting. Fairer Queues. Smarter Service.")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("No businesses have chosen to publish")))
                .andReturn().getResponse().getContentAsString();
        assertThat(response).contains("government", "Time-window booking", "Sequence-based queue", "queuenexus30@gmail.com")
                .doesNotContain("Synthetic Diagnostic Centre", "Private Unpublished Business", "Private profile must remain hidden", "password_hash", "tenant_id");
    }

    @Test void marketingSyntheticDemoDoesNotCallTenantApis() throws Exception {
        mvc.perform(get("/demo")).andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("not connected to a tenant")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Time-window booking")));
    }

    @Test void chromeHeadlessRendersMarketingHomepage() throws Exception {
        var profile = Files.createTempDirectory("qn-35e-chrome-");
        try {
            var output = profile.resolve("browser-output.html");
            var process = new ProcessBuilder("google-chrome", "--headless", "--no-sandbox", "--disable-gpu",
                    "--disable-dev-shm-usage", "--no-first-run", "--no-default-browser-check",
                    "--user-data-dir=" + profile, "--dump-dom", "http://127.0.0.1:" + serverPort + "/")
                    .redirectErrorStream(true).redirectOutput(output.toFile()).start();
            boolean finished = process.waitFor(20, TimeUnit.SECONDS);
            if (!finished) { process.destroyForcibly(); process.waitFor(5, TimeUnit.SECONDS); }
            String rendered = Files.readString(output, StandardCharsets.UTF_8);
            assertThat(finished).as("headless browser completion").isTrue();
            assertThat(process.exitValue()).isZero();
            assertThat(rendered).contains("Less Waiting. Fairer Queues. Smarter Service.",
                    "Let's transform your queues", "queuenexus30@gmail.com", "Staff sign in",
                    "href=\"#client-login\"", "id=\"client-login-form\"", "Continue to sign-in",
                    "href=\"/platform/login\"")
                    .doesNotContain("Private Unpublished Business", "password_hash");
        } finally {
            try (var paths = Files.walk(profile)) {
                paths.sorted(java.util.Comparator.reverseOrder()).forEach(path -> {
                    try { Files.deleteIfExists(path); } catch (java.io.IOException ignored) { }
                });
            }
        }
    }

    @Test void publicEnquiryUsesFixedRecipientAndDoesNotCreateLeadRecords() throws Exception {
        int establishmentsBefore = jdbc.queryForObject("SELECT COUNT(*) FROM establishment", Integer.class);
        int auditsBefore = jdbc.queryForObject("SELECT COUNT(*) FROM platform_audit", Integer.class);
        mvc.perform(post("/api/v1/public/enquiries").with(csrf()).with(request -> { request.setRemoteAddr("192.0.2.50"); return request; })
                        .contentType("application/json").content(json.writeValueAsBytes(enquiry())))
                .andExpect(status().isOk()).andExpect(content().json("{\"outcome\":\"SUBMITTED\"}"));
        ArgumentCaptor<SimpleMailMessage> sent = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mail).send(sent.capture());
        assertThat(sent.getValue().getTo()).containsExactly("queuenexus30@gmail.com");
        assertThat(sent.getValue().getFrom()).isEqualTo("smtp-account@example.com");
        assertThat(sent.getValue().getReplyTo()).isEqualTo("owner@business.example");
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM establishment", Integer.class)).isEqualTo(establishmentsBefore);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM platform_audit", Integer.class)).isEqualTo(auditsBefore);
    }

    @Test void validationAndUnknownRequestOverrideAreRejectedWithoutMail() throws Exception {
        Map<String, Object> invalid = enquiry();
        invalid.put("consent", false);
        mvc.perform(post("/api/v1/public/enquiries").with(csrf()).with(request -> { request.setRemoteAddr("192.0.2.51"); return request; })
                        .contentType("application/json").content(json.writeValueAsBytes(invalid)))
                .andExpect(status().isBadRequest());
        Map<String, Object> override = enquiry();
        override.put("recipient", "attacker@example.com");
        mvc.perform(post("/api/v1/public/enquiries").with(csrf()).with(request -> { request.setRemoteAddr("192.0.2.52"); return request; })
                        .contentType("application/json").content(json.writeValueAsBytes(override)))
                .andExpect(status().isBadRequest());
        org.mockito.Mockito.verifyNoInteractions(mail);
    }

    @Test void requiresCsrfRejectsHoneypotAndBoundsAggregateRequestBody() throws Exception {
        mvc.perform(post("/api/v1/public/enquiries").contentType("application/json").content(json.writeValueAsBytes(enquiry())))
                .andExpect(status().isForbidden());
        Map<String, Object> honeypot = enquiry();
        honeypot.put("honeypot", "filled-by-bot");
        mvc.perform(post("/api/v1/public/enquiries").with(csrf()).with(request -> { request.setRemoteAddr("192.0.2.53"); return request; })
                        .contentType("application/json").content(json.writeValueAsBytes(honeypot)))
                .andExpect(status().isBadRequest());
        byte[] oversized = ("{\"description\":\"" + "x".repeat(17 * 1024) + "\"}").getBytes(java.nio.charset.StandardCharsets.UTF_8);
        mvc.perform(post("/api/v1/public/enquiries").with(csrf()).with(request -> { request.setRemoteAddr("192.0.2.54"); return request; })
                        .contentType("application/json").content(oversized))
                .andExpect(status().isPayloadTooLarge());
        org.mockito.Mockito.verifyNoInteractions(mail);
    }

    private static Map<String, Object> enquiry() {
        return new java.util.HashMap<>(Map.ofEntries(Map.entry("fullName", "Queue Owner"),
                Map.entry("businessName", "Civic Centre"), Map.entry("email", "owner@business.example"),
                Map.entry("industry", "government"), Map.entry("description", "We coordinate walk-ins and appointments."),
                Map.entry("consent", true), Map.entry("contactNumber", ""), Map.entry("location", ""),
                Map.entry("dailyVisitors", ""), Map.entry("bookingPreference", "GUIDANCE"), Map.entry("honeypot", "")));
    }
}
