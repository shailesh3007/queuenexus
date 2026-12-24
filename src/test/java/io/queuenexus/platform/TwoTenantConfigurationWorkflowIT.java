package io.queuenexus.platform;

import static io.queuenexus.shared.BinaryUuid.bytes;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.*;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.mysql.MySQLContainer;

/** Exercises onboarding through customer booking in two independently configured tenants. */
@SpringBootTest
@ActiveProfiles("local")
@AutoConfigureMockMvc
class TwoTenantConfigurationWorkflowIT {
    private static final MySQLContainer MYSQL = io.queuenexus.testsupport.IntegrationMySql.create();
    private static final Instant TEST_NOW=Instant.parse("2051-01-03T10:00:00Z");
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    @Autowired PasswordEncoder passwords;
    @Autowired ObjectMapper json;

    @TestConfiguration(proxyBeanMethods=false)
    static class FixedTime {
        @Bean @Primary Clock fixtureClock() { return Clock.fixed(TEST_NOW,ZoneOffset.UTC); }
    }

    @DynamicPropertySource static void properties(DynamicPropertyRegistry p) {
        MYSQL.start(); p.add("spring.datasource.url", MYSQL::getJdbcUrl); p.add("spring.datasource.username", MYSQL::getUsername);
        p.add("spring.datasource.password", MYSQL::getPassword);
        p.add("queuenexus.booking.maintenance-enabled", () -> "false"); p.add("queuenexus.queue.maintenance-enabled", () -> "false");
        p.add("QUEUENEXUS_DELIVERY_ACTIVE_KEY", () -> "workflow-delivery");
        p.add("QUEUENEXUS_DELIVERY_KEYS", () -> "workflow-delivery:" + Base64.getEncoder().encodeToString(new byte[32]));
        p.add("queuenexus.platform.fingerprint.active-key", () -> "workflow-key");
        p.add("queuenexus.platform.fingerprint.keys", () -> {
            byte[] key = new byte[32]; Arrays.fill(key, (byte) 0x5a);
            return "workflow-key:" + Base64.getEncoder().encodeToString(key);
        });
        p.add("queuenexus.platform.outcome-maintenance-enabled", () -> "false");
    }

    @Test void platformOnboardingDraftConfigurationActivationAndBothBookingModes() throws Exception {
        String platformName="workflow-platform", platformPassword=UUID.randomUUID().toString();
        jdbc.update("INSERT INTO platform_admin_account(id,username,password_hash,created_at) VALUES (?,?,?,CURRENT_TIMESTAMP(6))",
                bytes(UUID.randomUUID()),platformName,passwords.encode(platformPassword));
        var platformPage=mvc.perform(get("/platform/login")).andExpect(status().isOk()).andReturn();
        var anonymous=platformPage.getResponse().getCookie("QN_PLATFORM"); String csrf=csrfToken(platformPage.getResponse().getContentAsString());
        var platformLogin=mvc.perform(post("/platform/login").cookie(anonymous).param("_csrf",csrf)
                .param("username",platformName).param("password",platformPassword)).andExpect(status().is3xxRedirection()).andReturn();
        var platformCookie=platformLogin.getResponse().getCookie("QN_PLATFORM");
        String platformCsrf=csrfToken(mvc.perform(get("/platform").cookie(platformCookie)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString());

        var permissions=new ArrayList<>(PlatformClients.PERMISSIONS); permissions.sort(String::compareTo);
        var tenants=List.of(new TenantSpec("diagnostic", "Diagnostic Centre", "REGISTRATION", "TIME_WINDOW_BASED", 5),
                new TenantSpec("bank", "Bank Service Centre", "ACCOUNT_SERVICE", "SEQUENCE_BASED", 10));
        var inventory=new ArrayList<BookingSpec>();
        for (TenantSpec spec:tenants) {
            String slug=spec.key()+"-"+UUID.randomUUID().toString().substring(0,8), code=spec.key().toUpperCase(Locale.ROOT)+UUID.randomUUID().toString().substring(0,6);
            String create=json.writeValueAsString(Map.of("code",code,"name",spec.name(),"slug",slug,"zone","UTC","policy","FIFO"));
            var created=mvc.perform(post("/platform/api/v1/clients").cookie(platformCookie).header("X-CSRF-TOKEN",platformCsrf)
                    .header("Idempotency-Key",UUID.randomUUID()).contentType("application/json").content(create)).andExpect(status().isCreated()).andReturn();
            UUID tenantId=UUID.fromString(json.readTree(created.getResponse().getContentAsString()).path("id").asText());
            mvc.perform(post("/platform/api/v1/clients/{id}/ceiling",tenantId).cookie(platformCookie).header("X-CSRF-TOKEN",platformCsrf)
                    .header("Idempotency-Key",UUID.randomUUID()).contentType("application/json").content(json.writeValueAsString(Map.of("permissions",permissions))))
                    .andExpect(status().isOk());
            String adminPassword="synthetic-admin-"+UUID.randomUUID()+"-pw";
            mvc.perform(post("/platform/api/v1/clients/{id}/admin",tenantId).cookie(platformCookie).header("X-CSRF-TOKEN",platformCsrf)
                    .header("Idempotency-Key",UUID.randomUUID()).contentType("application/json")
                    .content(json.writeValueAsString(Map.of("username","client-admin","password",adminPassword,"permissions",permissions))))
                    .andExpect(status().isCreated());
            String root="/t/"+slug, api=root+"/api/v1";
            var tenantLogin=mvc.perform(post(root+"/staff/login").with(csrf()).param("username","client-admin").param("password",adminPassword))
                    .andExpect(redirectedUrl(root+"/staff/password")).andReturn();
            MockHttpSession staff=(MockHttpSession)tenantLogin.getRequest().getSession(false);
            assertThat(staff).isNotNull();
            mvc.perform(get(root+"/staff/admin").session(staff)).andExpect(redirectedUrl(root+"/staff/password"));
            String permanentPassword="synthetic-permanent-"+UUID.randomUUID()+"-pw";
            // SA-D122: invalid password requests must use the shared problem contract.
            mvc.perform(post(api+"/staff/account/password").session(staff).with(csrf())
                    .contentType("application/json").content(json.writeValueAsString(Map.of(
                            "currentPassword",adminPassword,"newPassword",permanentPassword,
                            "confirmPassword","synthetic-mismatch-password"))))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                    .andExpect(header().string("Cache-Control","no-store"))
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                    .andExpect(jsonPath("$.type").value("urn:queuenexus:problem:validation-failed"))
                    .andExpect(jsonPath("$.correlationId").isNotEmpty());

            mvc.perform(post(api+"/staff/account/password").session(staff).with(csrf())
                    .contentType("application/json").content(json.writeValueAsString(Map.of(
                            "currentPassword","synthetic-incorrect-password",
                            "newPassword",permanentPassword,
                            "confirmPassword",permanentPassword))))
                    .andExpect(status().isForbidden())
                    .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                    .andExpect(header().string("Cache-Control","no-store"))
                    .andExpect(jsonPath("$.status").value(403))
                    .andExpect(jsonPath("$.code").value("ACCESS_DENIED"))
                    .andExpect(jsonPath("$.correlationId").isNotEmpty());

            mvc.perform(post(api+"/staff/account/password").session(staff).with(csrf())
                    .contentType("application/json").content(json.writeValueAsString(Map.of(
                            "newPassword",permanentPassword,
                            "confirmPassword",permanentPassword))))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                    .andExpect(header().string("Cache-Control","no-store"))
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                    .andExpect(jsonPath("$.correlationId").isNotEmpty());

            mvc.perform(post(api+"/staff/account/password").session(staff).with(csrf())
                    .contentType("application/json").content(json.writeValueAsString(Map.of(
                            "currentPassword",adminPassword,"newPassword",permanentPassword,
                            "confirmPassword",permanentPassword))))
                    .andExpect(status().isOk());
            var freshLogin=mvc.perform(post(root+"/staff/login").with(csrf()).param("username","client-admin")
                    .param("password",permanentPassword)).andExpect(redirectedUrl(root+"/staff")).andReturn();
            staff=(MockHttpSession)freshLogin.getRequest().getSession(false);
            assertThat(jdbc.queryForObject("SELECT lifecycle_state FROM establishment WHERE id=?",String.class,bytes(tenantId))).isEqualTo("DRAFT");

            // SA-D122: an administrator cannot reset their own password.
            UUID administratorId=jdbc.queryForObject(
                    "SELECT id FROM staff_account WHERE est_id=? AND username=?",
                    (rs,n)->io.queuenexus.shared.BinaryUuid.fromBytes(rs.getBytes(1)),
                    bytes(tenantId),"client-admin");
            assertThat(administratorId).isNotNull();

            String rejectedResetPassword="synthetic-reset-"+UUID.randomUUID();
            mvc.perform(post(api+"/staff/admin/accounts/{id}/password-reset",administratorId)
                    .session(staff).with(csrf()).header("Idempotency-Key",UUID.randomUUID())
                    .contentType("application/json").content(json.writeValueAsString(Map.of(
                            "temporaryPassword",rejectedResetPassword,
                            "confirmPassword",rejectedResetPassword))))
                    .andExpect(status().isForbidden())
                    .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                    .andExpect(header().string("Cache-Control","no-store"))
                    .andExpect(jsonPath("$.status").value(403))
                    .andExpect(jsonPath("$.code").value("ACCESS_DENIED"))
                    .andExpect(jsonPath("$.correlationId").isNotEmpty());


            long version=0;
            var serviceResult=mvc.perform(post(api+"/staff/admin/services").session(staff).with(csrf()).header("Idempotency-Key",UUID.randomUUID())
                    .contentType("application/json").content(json.writeValueAsString(Map.of("code",spec.serviceCode(),"label",spec.name()+" service","durationMinutes",spec.durationMinutes(),"enabled",true,"expectedVersion",version))))
                    .andExpect(status().isOk()).andReturn();
            UUID service=UUID.fromString(json.readTree(serviceResult.getResponse().getContentAsString()).path("service").path("id").asText()); version++;
            var counterResult=mvc.perform(post(api+"/staff/admin/counters").session(staff).with(csrf()).header("Idempotency-Key",UUID.randomUUID())
                    .contentType("application/json").content(json.writeValueAsString(Map.of("action","CREATE","code","MAIN","label","Main counter","expectedVersion",version))))
                    .andExpect(status().isOk()).andReturn();
            UUID counter=UUID.fromString(json.readTree(counterResult.getResponse().getContentAsString()).path("counterId").asText()); version++;
            mvc.perform(post(api+"/staff/admin/counters").session(staff).with(csrf()).header("Idempotency-Key",UUID.randomUUID()).contentType("application/json")
                    .content(json.writeValueAsString(Map.of("action","LINK","counterId",counter,"serviceId",service,"expectedVersion",version))))
                    .andExpect(status().isOk()); version++;
            String staffPassword="synthetic-reception-"+UUID.randomUUID()+"-pw";
            var provision=mvc.perform(post(api+"/staff/admin/provision").session(staff).with(csrf()).header("Idempotency-Key",UUID.randomUUID()).contentType("application/json")
                    .content(json.writeValueAsString(Map.of("username","reception","password",staffPassword,"role","RECEPTIONIST"))))
                    .andExpect(status().isCreated()).andReturn();
            UUID receptionist=UUID.fromString(json.readTree(provision.getResponse().getContentAsString()).path("staffId").asText());
            mvc.perform(post(api+"/staff/admin/accounts/{id}/access",receptionist).session(staff).with(csrf()).header("Idempotency-Key",UUID.randomUUID()).contentType("application/json")
                    .content(json.writeValueAsString(Map.of("action","GRANT_COUNTER","reason","COUNTER_AUTHORIZED","counterId",counter))))
                    .andExpect(status().isOk());

            LocalDate day=TEST_NOW.atZone(ZoneOffset.UTC).toLocalDate().plusDays(3); Instant open=day.atTime(9,0).toInstant(ZoneOffset.UTC), end=day.atTime(12,0).toInstant(ZoneOffset.UTC), grace=end.plusSeconds(1800);
            Map<String,Object> modeConfig=spec.mode().equals("TIME_WINDOW_BASED")
                    ?Map.of("serviceId",service,"mode",spec.mode(),"arrivalWindowMinutes",spec.arrivalWindowMinutes(),"bookingCutoffMinutesBeforeSlot",10)
                    :Map.of("serviceId",service,"mode",spec.mode(),"sequenceBookingCutoff",open.minusSeconds(600),"sequenceAdmissionCutoff",end.minusSeconds(900));
            Map<String,Object> sessionBody=new HashMap<>(); sessionBody.put("businessDate",day);sessionBody.put("opensAt",open);sessionBody.put("scheduledEndAt",end);sessionBody.put("graceSupportUntil",grace);
            sessionBody.put("ordinaryCutoffAt",end);sessionBody.put("lateRecoveryCutoffAt",end);sessionBody.put("reservationPercent",60);sessionBody.put("walkInPercent",30);sessionBody.put("bufferPercent",10);
            sessionBody.put("counterIds",List.of(counter));sessionBody.put("staffedIntervals",List.of(Map.of("counterId",counter,"startsAt",open,"endsAt",grace)));
            sessionBody.put("services",List.of(modeConfig));sessionBody.put("expectedVersion",version);
            var configured=mvc.perform(post(api+"/staff/admin/sessions").session(staff).with(csrf()).header("Idempotency-Key",UUID.randomUUID())
                    .contentType("application/json").content(json.writeValueAsString(sessionBody))).andExpect(status().isCreated()).andReturn();
            UUID session=UUID.fromString(json.readTree(configured.getResponse().getContentAsString()).path("sessionId").asText());
            mvc.perform(post("/platform/api/v1/clients/{id}/entitlement",tenantId).cookie(platformCookie).header("X-CSRF-TOKEN",platformCsrf)
                    .header("Idempotency-Key",UUID.randomUUID()).contentType("application/json").content("{\"state\":\"ACTIVE\"}")).andExpect(status().isOk());
            mvc.perform(post("/platform/api/v1/clients/{id}/lifecycle",tenantId).cookie(platformCookie).header("X-CSRF-TOKEN",platformCsrf)
                    .header("Idempotency-Key",UUID.randomUUID()).contentType("application/json").content("{\"state\":\"ACTIVE\"}")).andExpect(status().isOk());
            var customer=mvc.perform(post(api+"/customer/context").with(csrf())).andExpect(status().isOk()).andReturn().getResponse().getCookie("QN_CUSTOMER");
            var listed=mvc.perform(get(api+"/catalog/services/{service}/sessions",spec.serviceCode()).param("date",day.toString())).andExpect(status().isOk()).andReturn();
            assertThat(json.readTree(listed.getResponse().getContentAsString()).findValue("id").asText()).isEqualTo(session.toString());
            UUID inventoryId=jdbc.queryForObject("SELECT i.id FROM booking_inventory i JOIN session_service ss ON ss.est_id=i.est_id AND ss.id=i.session_service_id WHERE i.est_id=? AND ss.session_id=? ORDER BY i.slot_start LIMIT 1",
                    (rs,n)->io.queuenexus.shared.BinaryUuid.fromBytes(rs.getBytes(1)),bytes(tenantId),bytes(session));
            int capacity=jdbc.queryForObject("SELECT unit_cap FROM booking_inventory WHERE est_id=? AND id=?",Integer.class,bytes(tenantId),bytes(inventoryId));
            int staffedCompatible=jdbc.queryForObject("SELECT COUNT(*) FROM staffed_interval si JOIN counter_service cs ON cs.est_id=si.est_id AND cs.counter_id=si.counter_id JOIN session_service ss ON ss.est_id=si.est_id AND ss.session_id=si.session_id AND ss.service_id=cs.service_id WHERE si.est_id=? AND si.session_id=?",Integer.class,bytes(tenantId),bytes(session));
            assertThat(capacity).as("generated tenant inventory capacity").isPositive();
            assertThat(staffedCompatible).as("staffed compatible capacity path").isPositive();
            int serviceable=jdbc.queryForObject("SELECT COUNT(*) FROM booking_inventory i JOIN session_service ss ON ss.est_id=i.est_id AND ss.id=i.session_service_id JOIN staffed_interval si ON si.est_id=ss.est_id AND si.session_id=ss.session_id JOIN counter c ON c.est_id=si.est_id AND c.id=si.counter_id JOIN counter_service cs ON cs.est_id=c.est_id AND cs.counter_id=c.id AND cs.service_id=ss.service_id WHERE i.est_id=? AND i.id=? AND c.operational_state='OPEN' AND si.starts_at<=i.slot_start AND si.ends_at>=i.claim_deadline",Integer.class,bytes(tenantId),bytes(inventoryId));
            assertThat(serviceable).as("staffed interval must cover this inventory claim deadline").isPositive();
            var options=mvc.perform(get(api+"/catalog/sessions/{id}/availability",session).cookie(customer).param("serviceCode",spec.serviceCode()).param("date",day.toString()))
                    .andExpect(status().isOk()).andReturn();
            assertThat(json.readTree(options.getResponse().getContentAsString()).size()).as("bookable options for configured inventory").isPositive();
            String booking=json.writeValueAsString(Map.of("sessionId",session,"inventoryId",inventoryId,"serviceCode",spec.serviceCode(),"businessDate",day));
            mvc.perform(post(api+"/bookings").with(csrf()).cookie(customer).header("Idempotency-Key",UUID.randomUUID()).contentType("application/json").content(booking))
                    .andExpect(status().isCreated());
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM reservation r WHERE r.est_id=? AND r.inventory_id=? AND r.status='CONFIRMED'",Integer.class,bytes(tenantId),bytes(inventoryId))).isOne();
            if(spec.mode().equals("TIME_WINDOW_BASED")) {
                mvc.perform(post(api+"/staff/admin/inventory").session(staff).with(csrf()).header("Idempotency-Key",UUID.randomUUID()).contentType("application/json")
                        .content(json.writeValueAsString(Map.of("inventoryId",inventoryId,"unitCapacity",0,"suspended",true,"expectedVersion",version+1))))
                        .andExpect(status().isConflict());
                assertThat(jdbc.queryForObject("SELECT used_units FROM booking_inventory WHERE est_id=? AND id=?",Integer.class,bytes(tenantId),bytes(inventoryId))).isEqualTo(1);
            }
            inventory.add(new BookingSpec(tenantId,inventoryId,spec.mode()));
        }
        assertThat(inventory).hasSize(2).extracting(BookingSpec::mode).containsExactly("TIME_WINDOW_BASED","SEQUENCE_BASED");
    }

    private String csrfToken(String html) {
        var matcher=Pattern.compile("name=\\\"_csrf\\\" value=\\\"([^\\\"]+)\\\"").matcher(html);
        assertThat(matcher.find()).isTrue(); return matcher.group(1);
    }
    private record TenantSpec(String key,String name,String serviceCode,String mode,int durationMinutes) {
        int arrivalWindowMinutes(){return mode.equals("TIME_WINDOW_BASED")?30:0;}
    }
    private record BookingSpec(UUID tenant,UUID inventory,String mode) { }
}
