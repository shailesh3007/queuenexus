package io.queuenexus.platform;

import static io.queuenexus.shared.BinaryUuid.bytes;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

import java.time.Clock;
import java.util.UUID;
import java.util.regex.Pattern;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.mysql.MySQLContainer;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.MediaType;

@SpringBootTest
@ActiveProfiles("local")
@AutoConfigureMockMvc
class PlatformAuthenticationIT {
    private static final MySQLContainer MYSQL = io.queuenexus.testsupport.IntegrationMySql.create();
    @Autowired MockMvc mvc;
    @org.springframework.test.context.bean.override.mockito.MockitoSpyBean JdbcTemplate jdbc;
    @Autowired DataSource source;
    @Autowired PasswordEncoder passwords;
    @Autowired Clock clock;
    @Autowired ObjectMapper json;
    @Autowired PlatformOutcomeRetention retention;
    @Autowired PlatformClients platformClients;
    @DynamicPropertySource static void settings(DynamicPropertyRegistry p) {
        MYSQL.start(); p.add("spring.datasource.url",MYSQL::getJdbcUrl); p.add("spring.datasource.username",MYSQL::getUsername);
        p.add("spring.datasource.password",MYSQL::getPassword);
        p.add("queuenexus.booking.maintenance-enabled",()->"false"); p.add("queuenexus.queue.maintenance-enabled",()->"false");
        p.add("queuenexus.platform.fingerprint.active-key",()->"synthetic-key");
        p.add("queuenexus.platform.fingerprint.keys",()->"synthetic-key:"+java.util.Base64.getEncoder().encodeToString(new byte[32]));
        p.add("queuenexus.platform.outcome-maintenance-enabled",()->"true");
    }
    private String token(String html) {
        var m=Pattern.compile("name=\"_csrf\" value=\"([^\"]+)\"").matcher(html);
        assertThat(m.find()).isTrue(); return m.group(1);
    }
    @Test void isolatedPlatformLoginRotationCsrfAndRevocation() throws Exception {
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM establishment",Integer.class)).isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM flyway_schema_history WHERE version='18' AND success",Integer.class)).isOne();
        String password=UUID.randomUUID().toString();
        PlatformBootstrap.initialize(source,passwords,clock,"platform-admin",password);
        var login=mvc.perform(get("/platform/login")).andExpect(status().isOk()).andReturn().getResponse();
        var anonymous=login.getCookie("QN_PLATFORM"); assertThat(anonymous).isNotNull();
        assertThat(login.getHeader("Set-Cookie")).contains("HttpOnly", "SameSite=Strict", "Path=/platform");
        String initial=token(login.getContentAsString());
        mvc.perform(post("/platform/login").cookie(anonymous).param("username","platform-admin").param("password",password))
                .andExpect(status().isForbidden());
        var result=mvc.perform(post("/platform/login").cookie(anonymous).param("_csrf",initial)
                .param("username","platform-admin").param("password",password)).andExpect(status().is3xxRedirection()).andReturn().getResponse();
        var logged=result.getCookie("QN_PLATFORM"); assertThat(logged).isNotNull(); assertThat(logged.getValue()).isNotEqualTo(anonymous.getValue());
        mvc.perform(get("/platform").cookie(anonymous)).andExpect(status().is3xxRedirection());
        var home=mvc.perform(get("/platform").cookie(logged)).andExpect(status().isOk()).andReturn().getResponse();
        String current=token(home.getContentAsString()); assertThat(current).isNotEqualTo(initial);
        String create="{\"code\":\"C35\",\"name\":\"Synthetic client\",\"slug\":\"synthetic-c35\",\"zone\":\"UTC\",\"policy\":\"FIFO\"}";
        String op=UUID.randomUUID().toString();
        var first=mvc.perform(post("/platform/api/v1/clients").cookie(logged).header("X-CSRF-TOKEN",current)
                .header("Idempotency-Key",op).contentType(MediaType.APPLICATION_JSON).content(create))
                .andExpect(status().isCreated()).andReturn().getResponse();
        String id=json.readTree(first.getContentAsString()).path("id").asText();
        assertThat(json.readTree(first.getContentAsString()).path("lifecycle").asText()).isEqualTo("DRAFT");
        assertThat(json.readTree(first.getContentAsString()).path("entitlement").asText()).isEqualTo("INACTIVE");
        var replay=mvc.perform(post("/platform/api/v1/clients").cookie(logged).header("X-CSRF-TOKEN",current)
                .header("Idempotency-Key",op).contentType(MediaType.APPLICATION_JSON).content(create))
                .andExpect(status().isCreated()).andReturn().getResponse();
        assertThat(json.readTree(replay.getContentAsString()).path("id").asText()).isEqualTo(id);
        String salon="{\"code\":\"SALON47\",\"name\":\"UrbanGlow Salon & Studio\",\"slug\":\"salon-p47\",\"zone\":\"Asia/Kolkata\",\"policy\":\"ARRIVAL_AWARE_FAIR\"}";
        String salonKey=UUID.randomUUID().toString();
        String padded=salon.replace("Asia/Kolkata","\\tAsia/Kolkata  ");
        var created=mvc.perform(post("/platform/api/v1/clients").cookie(logged).header("X-CSRF-TOKEN",current)
                .header("Idempotency-Key",salonKey).contentType(MediaType.APPLICATION_JSON).content(padded))
                .andExpect(status().isCreated()).andReturn().getResponse();
        assertThat(json.readTree(created.getContentAsString()).path("zone").asText()).isEqualTo("Asia/Kolkata");
        var normalizedReplay=mvc.perform(post("/platform/api/v1/clients").cookie(logged).header("X-CSRF-TOKEN",current)
                .header("Idempotency-Key",salonKey).contentType(MediaType.APPLICATION_JSON).content(salon))
                .andExpect(status().isCreated()).andReturn().getResponse();
        assertThat(json.readTree(normalizedReplay.getContentAsString()).path("id").asText())
                .isEqualTo(json.readTree(created.getContentAsString()).path("id").asText());
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM establishment WHERE tenant_slug='salon-p47'",Integer.class)).isOne();
        String badZone=salon.replace("salon-p47","bad-zone-p47").replace("Asia/Kolkata","Invalid/Timezone");
        mvc.perform(post("/platform/api/v1/clients").cookie(logged).header("X-CSRF-TOKEN",current)
                .header("Idempotency-Key",UUID.randomUUID()).contentType(MediaType.APPLICATION_JSON).content(badZone))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.detail").value("Invalid business timezone."));
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM establishment WHERE tenant_slug='bad-zone-p47'",Integer.class)).isZero();
        String concurrent=create.replace("synthetic-c35","concurrent-c35").replace("C35","C36");
        String concurrentKey=UUID.randomUUID().toString();
        var barrier=new java.util.concurrent.CyclicBarrier(2);
        try(var pool=java.util.concurrent.Executors.newVirtualThreadPerTaskExecutor()) {
            var calls=java.util.stream.IntStream.range(0,2).mapToObj(i->pool.submit(()->{
                barrier.await(8,java.util.concurrent.TimeUnit.SECONDS);
                return mvc.perform(post("/platform/api/v1/clients").cookie(logged).header("X-CSRF-TOKEN",current)
                    .header("Idempotency-Key",concurrentKey).contentType(MediaType.APPLICATION_JSON).content(concurrent))
                    .andReturn().getResponse();
            })).toList();
            var left=calls.get(0).get(15,java.util.concurrent.TimeUnit.SECONDS);
            var right=calls.get(1).get(15,java.util.concurrent.TimeUnit.SECONDS);
            assertThat(left.getStatus()).isEqualTo(201); assertThat(right.getStatus()).isEqualTo(201);
            assertThat(json.readTree(left.getContentAsString()).path("id")).isEqualTo(json.readTree(right.getContentAsString()).path("id"));
        }
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM establishment WHERE tenant_slug='concurrent-c35'",Integer.class)).isEqualTo(1);
        String secondPassword=UUID.randomUUID().toString();
        jdbc.update("INSERT INTO platform_admin_account(id,username,password_hash,created_at) VALUES (?,'second-platform',?,CURRENT_TIMESTAMP(6))",bytes(UUID.randomUUID()),passwords.encode(secondPassword));
        var secondLoginPage=mvc.perform(get("/platform/login")).andExpect(status().isOk()).andReturn().getResponse();
        var secondLogin=mvc.perform(post("/platform/login").cookie(secondLoginPage.getCookie("QN_PLATFORM"))
                .param("_csrf",token(secondLoginPage.getContentAsString())).param("username","second-platform").param("password",secondPassword))
                .andExpect(status().is3xxRedirection()).andReturn().getResponse().getCookie("QN_PLATFORM");
        String secondCsrf=token(mvc.perform(get("/platform").cookie(secondLogin)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
        var raceBarrier=new java.util.concurrent.CyclicBarrier(2);
        try(var pool=java.util.concurrent.Executors.newVirtualThreadPerTaskExecutor()) {
            var left=pool.submit(()->{raceBarrier.await(8,java.util.concurrent.TimeUnit.SECONDS);return mvc.perform(post("/platform/api/v1/clients").cookie(logged).header("X-CSRF-TOKEN",current).header("Idempotency-Key",UUID.randomUUID()).contentType(MediaType.APPLICATION_JSON).content(create.replace("synthetic-c35","same-slug-race").replace("C35","RACE1"))).andReturn().getResponse().getStatus();});
            var right=pool.submit(()->{raceBarrier.await(8,java.util.concurrent.TimeUnit.SECONDS);return mvc.perform(post("/platform/api/v1/clients").cookie(secondLogin).header("X-CSRF-TOKEN",secondCsrf).header("Idempotency-Key",UUID.randomUUID()).contentType(MediaType.APPLICATION_JSON).content(create.replace("synthetic-c35","same-slug-race").replace("C35","RACE2"))).andReturn().getResponse().getStatus();});
            assertThat(java.util.List.of(left.get(15,java.util.concurrent.TimeUnit.SECONDS),right.get(15,java.util.concurrent.TimeUnit.SECONDS))).containsExactlyInAnyOrder(201,409);
        }
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM establishment WHERE tenant_slug='same-slug-race'",Integer.class)).isOne();
        mvc.perform(post("/platform/api/v1/clients").cookie(logged).header("X-CSRF-TOKEN",current)
                .header("Idempotency-Key",op).contentType(MediaType.APPLICATION_JSON).content(create.replace("Synthetic client","Changed client")))
                .andExpect(status().isConflict());
        mvc.perform(post("/platform/api/v1/clients").cookie(logged).header("X-CSRF-TOKEN",current)
                .header("Idempotency-Key",UUID.randomUUID()).contentType(MediaType.APPLICATION_JSON).content(create.replace("C35","C37")))
                .andExpect(status().isConflict());
        mvc.perform(post("/platform/api/v1/clients").cookie(logged).header("X-CSRF-TOKEN",current)
                .header("Idempotency-Key",UUID.randomUUID()).contentType(MediaType.APPLICATION_JSON).content(create.replace("synthetic-c35","INVALID")))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/platform/api/v1/clients/{id}/ceiling",id).cookie(logged).header("X-CSRF-TOKEN",current)
                .header("Idempotency-Key",UUID.randomUUID()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"permissions\":[\"COUNTERS_MANAGE\",\"TENANT_AUDIT_VIEW\"]}")).andExpect(status().isOk());
        mvc.perform(post("/platform/api/v1/clients/{id}/entitlement",id).cookie(logged).header("X-CSRF-TOKEN",current)
                .header("Idempotency-Key",UUID.randomUUID()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"state\":\"ACTIVE\"}")).andExpect(status().isOk());
        mvc.perform(post("/platform/api/v1/clients/{id}/lifecycle",id).cookie(logged).header("X-CSRF-TOKEN",current)
                .header("Idempotency-Key",UUID.randomUUID()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"state\":\"ACTIVE\"}")).andExpect(status().isConflict());
        UUID tenantId=UUID.fromString(id);
        String adminKey=UUID.randomUUID().toString();
        String adminBody="{\"username\":\"synthetic-admin\",\"password\":\"synthetic-password-123\",\"permissions\":[\"COUNTERS_MANAGE\",\"TENANT_AUDIT_VIEW\"]}";
        String deniedKey=UUID.randomUUID().toString();
        mvc.perform(post("/platform/api/v1/clients/{id}/admin",id).cookie(logged).header("X-CSRF-TOKEN",current)
                .header("Idempotency-Key",deniedKey).contentType(MediaType.APPLICATION_JSON)
                .content(adminBody.replace("COUNTERS_MANAGE", "SERVICES_MANAGE"))).andExpect(status().isForbidden());
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM staff_account WHERE est_id=? AND username='synthetic-admin'",Integer.class,bytes(tenantId))).isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM platform_audit WHERE operation_id=?",Integer.class,bytes(UUID.fromString(deniedKey)))).isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM platform_operation_outcome WHERE client_key=?",Integer.class,bytes(UUID.fromString(deniedKey)))).isZero();
        String failedKey=UUID.randomUUID().toString();
        org.mockito.Mockito.doThrow(new org.springframework.dao.DataAccessResourceFailureException("synthetic outcome failure"))
                .when(jdbc).update(org.mockito.ArgumentMatchers.startsWith("INSERT INTO platform_operation_outcome"),org.mockito.ArgumentMatchers.any(Object[].class));
        try {
            mvc.perform(post("/platform/api/v1/clients/{id}/admin",id).cookie(logged).header("X-CSRF-TOKEN",current)
                    .header("Idempotency-Key",failedKey).contentType(MediaType.APPLICATION_JSON).content(adminBody))
                    .andExpect(status().isServiceUnavailable());
        } finally { org.mockito.Mockito.reset(jdbc); }
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM staff_account WHERE est_id=? AND username='synthetic-admin'",Integer.class,bytes(tenantId))).isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM tenant_permission_grant WHERE est_id=?",Integer.class,bytes(tenantId))).isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM platform_audit WHERE operation_id=?",Integer.class,bytes(UUID.fromString(failedKey)))).isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM business_audit WHERE operation_id=?",Integer.class,bytes(UUID.fromString(failedKey)))).isZero();
        org.springframework.mock.web.MockHttpServletResponse admin;
        var adminBarrier=new java.util.concurrent.CyclicBarrier(2);
        try(var pool=java.util.concurrent.Executors.newVirtualThreadPerTaskExecutor()) {
            var calls=java.util.stream.IntStream.range(0,2).mapToObj(i->pool.submit(()->{
                adminBarrier.await(8,java.util.concurrent.TimeUnit.SECONDS);
                return mvc.perform(post("/platform/api/v1/clients/{id}/admin",id).cookie(logged).header("X-CSRF-TOKEN",current)
                        .header("Idempotency-Key",adminKey).contentType(MediaType.APPLICATION_JSON).content(adminBody)).andReturn().getResponse();
            })).toList();
            admin=calls.get(0).get(15,java.util.concurrent.TimeUnit.SECONDS);
            var duplicate=calls.get(1).get(15,java.util.concurrent.TimeUnit.SECONDS);
            assertThat(admin.getStatus()).isEqualTo(201);assertThat(duplicate.getStatus()).isEqualTo(201);
            assertThat(json.readTree(admin.getContentAsString()).path("staffId")).isEqualTo(json.readTree(duplicate.getContentAsString()).path("staffId"));
        }
        UUID tenantAdmin=UUID.fromString(json.readTree(admin.getContentAsString()).path("staffId").asText());
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM tenant_permission_grant WHERE est_id=? AND staff_id=? AND granted_by_staff_id IS NULL AND granted_by_platform_admin_id IS NOT NULL",Integer.class,bytes(tenantId),bytes(tenantAdmin))).isEqualTo(2);
        jdbc.update("UPDATE staff_account SET password_hash=? WHERE est_id=? AND id=?",passwords.encode("new-synthetic-password"),bytes(tenantId),bytes(tenantAdmin));
        mvc.perform(post("/platform/api/v1/clients/{id}/admin",id).cookie(logged).header("X-CSRF-TOKEN",current)
                .header("Idempotency-Key",adminKey).contentType(MediaType.APPLICATION_JSON).content(adminBody)).andExpect(status().isCreated());
        mvc.perform(post("/platform/api/v1/clients/{id}/admin",id).cookie(logged).header("X-CSRF-TOKEN",current)
                .header("Idempotency-Key",adminKey).contentType(MediaType.APPLICATION_JSON)
                .content(adminBody.replace("\"COUNTERS_MANAGE\",\"TENANT_AUDIT_VIEW\"","\"TENANT_AUDIT_VIEW\",\"COUNTERS_MANAGE\""))).andExpect(status().isCreated());
        mvc.perform(post("/platform/api/v1/clients/{id}/admin",UUID.randomUUID()).cookie(logged).header("X-CSRF-TOKEN",current)
                .header("Idempotency-Key",adminKey).contentType(MediaType.APPLICATION_JSON).content(adminBody)).andExpect(status().isConflict());
        mvc.perform(post("/platform/api/v1/clients/{id}/admin",id).cookie(logged).header("X-CSRF-TOKEN",current)
                .header("Idempotency-Key",adminKey).contentType(MediaType.APPLICATION_JSON).content(adminBody.replace("synthetic-password-123","different-password-123"))).andExpect(status().isConflict());
        var originalKeys=org.springframework.test.util.ReflectionTestUtils.getField(platformClients,"fingerprints");
        byte[] secondKey=new byte[32]; java.util.Arrays.fill(secondKey,(byte)1);
        String k1=java.util.Base64.getEncoder().encodeToString(new byte[32]), k2=java.util.Base64.getEncoder().encodeToString(secondKey);
        try {
            org.springframework.test.util.ReflectionTestUtils.setField(platformClients,"fingerprints",new PlatformFingerprints("k2","synthetic-key:"+k1+",k2:"+k2,"",false));
            mvc.perform(post("/platform/api/v1/clients/{id}/admin",id).cookie(logged).header("X-CSRF-TOKEN",current)
                    .header("Idempotency-Key",adminKey).contentType(MediaType.APPLICATION_JSON).content(adminBody)).andExpect(status().isCreated());
            String secondId=jdbc.queryForObject("SELECT BIN_TO_UUID(id,0) FROM establishment WHERE tenant_slug='concurrent-c35'",String.class);
            mvc.perform(post("/platform/api/v1/clients/{id}/admin",secondId).cookie(logged).header("X-CSRF-TOKEN",current)
                    .header("Idempotency-Key",UUID.randomUUID()).contentType(MediaType.APPLICATION_JSON)
                    .content("{\"username\":\"other-admin\",\"password\":\"synthetic-password-456\",\"permissions\":[]}")).andExpect(status().isCreated());
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM platform_operation_outcome WHERE operation='CLIENT_ADMIN_CREATE' AND fingerprint_key_id='k2'",Integer.class)).isOne();
            org.springframework.test.util.ReflectionTestUtils.setField(platformClients,"fingerprints",new PlatformFingerprints("k2","k2:"+k2,"",false));
            mvc.perform(post("/platform/api/v1/clients/{id}/admin",id).cookie(logged).header("X-CSRF-TOKEN",current)
                    .header("Idempotency-Key",adminKey).contentType(MediaType.APPLICATION_JSON).content(adminBody)).andExpect(status().isServiceUnavailable());
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM staff_account WHERE est_id=? AND username='synthetic-admin'",Integer.class,bytes(tenantId))).isOne();
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM platform_audit WHERE operation_id=?",Integer.class,bytes(UUID.fromString(adminKey)))).isOne();
        } finally { org.springframework.test.util.ReflectionTestUtils.setField(platformClients,"fingerprints",originalKeys); }
        jdbc.update("UPDATE platform_operation_outcome SET committed_at=TIMESTAMPADD(DAY,-31,CURRENT_TIMESTAMP(6)),expires_at=TIMESTAMPADD(SECOND,-1,CURRENT_TIMESTAMP(6)) WHERE client_key=?",bytes(UUID.fromString(adminKey)));
        mvc.perform(post("/platform/api/v1/clients/{id}/admin",id).cookie(logged).header("X-CSRF-TOKEN",current)
                .header("Idempotency-Key",adminKey).contentType(MediaType.APPLICATION_JSON).content(adminBody)).andExpect(status().isConflict());
        retention.cleanup();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM platform_operation_outcome WHERE client_key=?",Integer.class,bytes(UUID.fromString(adminKey)))).isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM platform_audit WHERE operation_id=?",Integer.class,bytes(UUID.fromString(adminKey)))).isOne();
        mvc.perform(post("/platform/api/v1/clients/{id}/admin",id).cookie(logged).header("X-CSRF-TOKEN",current)
                .header("Idempotency-Key",adminKey).contentType(MediaType.APPLICATION_JSON).content(adminBody)).andExpect(status().isConflict());
        mvc.perform(post("/platform/api/v1/clients/{id}/ceiling",id).cookie(logged).header("X-CSRF-TOKEN",current)
                .header("Idempotency-Key",UUID.randomUUID()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"permissions\":[]}")).andExpect(status().isOk());
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM tenant_permission_grant WHERE est_id=?",Integer.class,bytes(tenantId))).isZero();
        mvc.perform(post("/platform/api/v1/clients/{id}/lifecycle",id).cookie(logged).header("X-CSRF-TOKEN",current)
                .header("Idempotency-Key",UUID.randomUUID()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"state\":\"ACTIVE\"}")).andExpect(status().isOk());
        String publication="{\"publish\":true,\"withdrawConsent\":false,\"industry\":\"Synthetic services\","
                +"\"description\":\"Synthetic public listing\",\"website\":\"https://example.test\","
                +"\"consentReference\":\"synthetic-consent-001\",\"consentAt\":\""
                +java.time.Instant.now().minusSeconds(60)+"\",\"displayOrder\":1}";
        mvc.perform(post("/platform/api/v1/clients/{id}/featured",id).cookie(logged)
                .header("X-CSRF-TOKEN",current).header("Idempotency-Key",UUID.randomUUID())
                .contentType(MediaType.APPLICATION_JSON).content(publication.replace("synthetic-consent-001","")))
                .andExpect(status().isBadRequest());
        String featureKey=UUID.randomUUID().toString();
        mvc.perform(post("/platform/api/v1/clients/{id}/featured",id).cookie(logged)
                .header("X-CSRF-TOKEN",current).header("Idempotency-Key",featureKey)
                .contentType(MediaType.APPLICATION_JSON).content(publication)).andExpect(status().isOk())
                .andExpect(jsonPath("$.state").value("PUBLISHED"));
        mvc.perform(post("/platform/api/v1/clients/{id}/featured",id).cookie(logged)
                .header("X-CSRF-TOKEN",current).header("Idempotency-Key",featureKey)
                .contentType(MediaType.APPLICATION_JSON).content(publication)).andExpect(status().isOk());
        mvc.perform(post("/platform/api/v1/clients/{id}/featured",id).cookie(logged)
                .header("X-CSRF-TOKEN",current).header("Idempotency-Key",featureKey)
                .contentType(MediaType.APPLICATION_JSON).content(publication.replace("Synthetic public listing","Changed listing")))
                .andExpect(status().isConflict());
        mvc.perform(get("/")).andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Synthetic public listing")));
        var activated=jdbc.queryForObject("SELECT first_activated_at FROM establishment WHERE id=?",java.sql.Timestamp.class,bytes(tenantId));
        mvc.perform(post("/platform/api/v1/clients/{id}/lifecycle",id).cookie(logged).header("X-CSRF-TOKEN",current)
                .header("Idempotency-Key",UUID.randomUUID()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"state\":\"SUSPENDED\"}")).andExpect(status().isOk());
        mvc.perform(get("/")).andExpect(content().string(org.hamcrest.Matchers.not(
                org.hamcrest.Matchers.containsString("Synthetic public listing"))));
        mvc.perform(post("/platform/api/v1/clients/{id}/lifecycle",id).cookie(logged).header("X-CSRF-TOKEN",current)
                .header("Idempotency-Key",UUID.randomUUID()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"state\":\"ACTIVE\"}")).andExpect(status().isOk());
        mvc.perform(get("/")).andExpect(content().string(org.hamcrest.Matchers.containsString("Synthetic public listing")));
        mvc.perform(post("/platform/api/v1/clients/{id}/featured",id).cookie(logged)
                .header("X-CSRF-TOKEN",current).header("Idempotency-Key",UUID.randomUUID())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"publish\":false,\"withdrawConsent\":true}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.consentRecorded").value(false));
        mvc.perform(get("/")).andExpect(content().string(org.hamcrest.Matchers.not(
                org.hamcrest.Matchers.containsString("Synthetic public listing"))));
        assertThat(jdbc.queryForObject("SELECT first_activated_at FROM establishment WHERE id=?",java.sql.Timestamp.class,bytes(tenantId))).isEqualTo(activated);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM establishment WHERE tenant_slug='synthetic-c35'",Integer.class)).isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM platform_audit WHERE JSON_SEARCH(safe_attributes,'one','%synthetic-password%') IS NOT NULL",Integer.class)).isZero();
        var audit=mvc.perform(get("/platform/api/v1/audit").cookie(logged)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertThat(audit).doesNotContain("synthetic-password", "fingerprint", "password_hash");
        var tenantSession=(org.springframework.mock.web.MockHttpSession)mvc.perform(post("/t/synthetic-c35/staff/login").with(csrf())
                .param("username","synthetic-admin").param("password","new-synthetic-password"))
                .andExpect(redirectedUrl("/t/synthetic-c35/staff/password")).andReturn().getRequest().getSession(false);
        mvc.perform(get("/t/synthetic-c35/staff").session(tenantSession))
                .andExpect(redirectedUrl("/t/synthetic-c35/staff/password"));
        mvc.perform(post("/t/synthetic-c35/api/v1/staff/account/password").session(tenantSession).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content("{\"currentPassword\":\"new-synthetic-password\",\"newPassword\":\"final-synthetic-password\",\"confirmPassword\":\"final-synthetic-password\"}"))
                .andExpect(status().isOk());
        tenantSession=(org.springframework.mock.web.MockHttpSession)mvc.perform(post("/t/synthetic-c35/staff/login").with(csrf())
                .param("username","synthetic-admin").param("password","final-synthetic-password"))
                .andExpect(redirectedUrl("/t/synthetic-c35/staff")).andReturn().getRequest().getSession(false);
        mvc.perform(post("/t/synthetic-c35/staff/logout").session(tenantSession).with(csrf())).andExpect(status().is3xxRedirection());
        mvc.perform(get("/platform").cookie(logged)).andExpect(status().isOk());
        tenantSession=(org.springframework.mock.web.MockHttpSession)mvc.perform(post("/t/synthetic-c35/staff/login").with(csrf())
                .param("username","synthetic-admin").param("password","final-synthetic-password"))
                .andExpect(redirectedUrl("/t/synthetic-c35/staff")).andReturn().getRequest().getSession(false);
        mvc.perform(post("/platform/logout").cookie(logged).param("_csrf",initial)).andExpect(status().isForbidden());
        mvc.perform(post("/platform/logout").cookie(logged).param("_csrf",current)).andExpect(status().is3xxRedirection());
        mvc.perform(get("/t/synthetic-c35/staff").session(tenantSession)).andExpect(status().isOk());
        mvc.perform(get("/platform").cookie(logged)).andExpect(status().is3xxRedirection());
        var second=mvc.perform(get("/platform/login")).andReturn().getResponse();
        var reauth=mvc.perform(post("/platform/login").cookie(second.getCookie("QN_PLATFORM")).param("_csrf",token(second.getContentAsString()))
                .param("username","platform-admin").param("password",password)).andReturn().getResponse().getCookie("QN_PLATFORM");
        String reauthCsrf=token(mvc.perform(get("/platform").cookie(reauth)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
        jdbc.update("UPDATE platform_admin_account SET auth_version=auth_version+1 WHERE username='platform-admin'");
        mvc.perform(post("/platform/api/v1/clients/{id}/admin",id).cookie(reauth).header("X-CSRF-TOKEN",reauthCsrf)
                .header("Idempotency-Key",adminKey).contentType(MediaType.APPLICATION_JSON).content(adminBody)).andExpect(status().isUnauthorized());
        mvc.perform(get("/platform").cookie(reauth)).andExpect(status().is3xxRedirection());
        var third=mvc.perform(get("/platform/login")).andReturn().getResponse();
        reauth=mvc.perform(post("/platform/login").cookie(third.getCookie("QN_PLATFORM")).param("_csrf",token(third.getContentAsString()))
                .param("username","platform-admin").param("password",password)).andReturn().getResponse().getCookie("QN_PLATFORM");
        jdbc.update("UPDATE platform_admin_account SET enabled=FALSE WHERE username='platform-admin'");
        mvc.perform(get("/platform").cookie(reauth)).andExpect(status().isUnauthorized());
        UUID tenant=UUID.randomUUID();
        jdbc.update("INSERT INTO establishment(id,code,name,zone,policy,tenant_slug,lifecycle_state,manual_entitlement_state,first_activated_at) VALUES (?, 'realm-a','Synthetic realm','UTC','FIFO','realm-a','ACTIVE','ACTIVE',CURRENT_TIMESTAMP(6))",bytes(tenant));
        mvc.perform(get("/t/realm-a/api/v1/staff/admin/audit").cookie(reauth)).andExpect(status().isUnauthorized());
        mvc.perform(get("/platform/api/v1/clients")).andExpect(status().isUnauthorized());
        mvc.perform(get("/platform/api/v1/clients").with(user("tenant-admin").roles("ADMINISTRATOR")))
                .andExpect(status().isUnauthorized());
    }
}
