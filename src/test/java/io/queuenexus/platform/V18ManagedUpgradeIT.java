package io.queuenexus.platform;

import static io.queuenexus.shared.BinaryUuid.bytes;
import static org.assertj.core.api.Assertions.assertThat;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.queuenexus.QueueNexusApplication;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

class V18ManagedUpgradeIT {
 private static final ObjectMapper JSON=new ObjectMapper();
 private static final Pattern CSRF=Pattern.compile("name=\"_csrf\" value=\"([^\"]+)\"");
 record Login(HttpClient client,String token,int port) { }
 @Test void applicationUpgradesV17AndReplaysAfterRestart() throws Exception {
  var db=io.queuenexus.testsupport.IntegrationMySql.create();db.start();
  var vars=Map.of("saas_bootstrap_mode","FRESH","saas_legacy_establishment_uuid","00000000-0000-0000-0000-000000000000","saas_legacy_establishment_code","fresh","saas_legacy_slug","fresh","saas_legacy_lifecycle","DRAFT","saas_legacy_entitlement","INACTIVE");
  Flyway.configure().dataSource(db.getJdbcUrl(),db.getUsername(),db.getPassword()).placeholders(vars).target("17").load().migrate();
  var jdbc=new JdbcTemplate(new DriverManagerDataSource(db.getJdbcUrl(),db.getUsername(),db.getPassword()));
  UUID tenant=UUID.randomUUID(),platform=UUID.randomUUID();String password=UUID.randomUUID().toString();
  jdbc.update("INSERT INTO establishment(id,code,name,zone,policy,tenant_slug,lifecycle_state,manual_entitlement_state) VALUES (?, 'MANAGED','Synthetic managed','UTC','FIFO','managed-v17','DRAFT','INACTIVE')",bytes(tenant));
  jdbc.update("INSERT INTO est_coordination(est_id) VALUES (?)",bytes(tenant));
  UUID service=UUID.randomUUID();
  jdbc.update("INSERT INTO service(id,est_id,code,label,duration_minutes) VALUES (?,?,'ORIGINAL','Original synthetic service',12)",bytes(service),bytes(tenant));
  jdbc.update("INSERT INTO platform_admin_account(id,username,password_hash,created_at) VALUES (?,'managed-admin',?,?)",bytes(platform),new BCryptPasswordEncoder(12).encode(password),Timestamp.from(Instant.now()));
  jdbc.update("INSERT INTO tenant_permission_ceiling(est_id,permission_code,changed_by,changed_at) VALUES (?,'COUNTERS_MANAGE',?,?)",bytes(tenant),bytes(platform),Timestamp.from(Instant.now()));
  String op=UUID.randomUUID().toString();String body="{\"username\":\"client-admin\",\"password\":\"synthetic-client-password\",\"permissions\":[\"COUNTERS_MANAGE\"]}";String result;
  try(var app=launch(db)) {
   assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM flyway_schema_history WHERE version='18' AND success",Integer.class)).isOne();
   var login=login(app,password);assertThat(get(login.client(),login.port(),"/actuator/health/readiness").statusCode()).isEqualTo(200);
   var created=post(login,"/platform/api/v1/clients/"+tenant+"/admin",body,op);assertThat(created.statusCode()).isEqualTo(201);result=JSON.readTree(created.body()).path("staffId").asText();
  }
  try(var app=launch(db)) {
   var login=login(app,password);var replay=post(login,"/platform/api/v1/clients/"+tenant+"/admin",body,op);
   assertThat(replay.statusCode()).isEqualTo(201);assertThat(JSON.readTree(replay.body()).path("staffId").asText()).isEqualTo(result);
   assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM tenant_permission_grant WHERE est_id=? AND granted_by_platform_admin_id=? AND granted_by_staff_id IS NULL",Integer.class,bytes(tenant),bytes(platform))).isOne();
   assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM platform_operation_outcome WHERE client_key=?",Integer.class,bytes(UUID.fromString(op)))).isOne();
   assertThat(jdbc.queryForObject("SELECT name FROM establishment WHERE id=?",String.class,bytes(tenant))).isEqualTo("Synthetic managed");
   assertThat(jdbc.queryForMap("SELECT code,label,duration_minutes FROM service WHERE id=? AND est_id=?",bytes(service),bytes(tenant)))
           .containsEntry("code","ORIGINAL").containsEntry("label","Original synthetic service").containsEntry("duration_minutes",12L);
  }
 }
 private static ConfigurableApplicationContext launch(org.testcontainers.mysql.MySQLContainer db) {
  return new SpringApplicationBuilder(QueueNexusApplication.class).profiles("local").run("--server.port=0","--spring.main.banner-mode=off","--spring.datasource.url="+db.getJdbcUrl(),"--spring.datasource.username="+db.getUsername(),"--spring.datasource.password="+db.getPassword(),"--queuenexus.bootstrap.enabled=false","--queuenexus.booking.seed=false","--queuenexus.booking.maintenance-enabled=false","--queuenexus.queue.maintenance-enabled=false","--queuenexus.platform.outcome-maintenance-enabled=false","--server.servlet.session.cookie.secure=false","--queuenexus.platform.fingerprint.active-key=k1","--queuenexus.platform.fingerprint.keys=k1:"+Base64.getEncoder().encodeToString(new byte[32]));
 }
 private static Login login(ConfigurableApplicationContext app,String password)throws Exception {
  int port=Integer.parseInt(app.getEnvironment().getProperty("local.server.port"));var manager=new CookieManager(null,CookiePolicy.ACCEPT_ALL);var client=HttpClient.newBuilder().cookieHandler(manager).followRedirects(HttpClient.Redirect.NEVER).build();
  var page=get(client,port,"/platform/login");assertThat(page.statusCode()).isEqualTo(200);var matcher=CSRF.matcher(page.body());assertThat(matcher.find()).isTrue();
  String form="username=managed-admin&password="+URLEncoder.encode(password,StandardCharsets.UTF_8)+"&_csrf="+URLEncoder.encode(matcher.group(1),StandardCharsets.UTF_8);
  var request=HttpRequest.newBuilder(URI.create("http://127.0.0.1:"+port+"/platform/login")).header("Content-Type","application/x-www-form-urlencoded").POST(HttpRequest.BodyPublishers.ofString(form)).build();
  assertThat(client.send(request,HttpResponse.BodyHandlers.ofString()).statusCode()).isEqualTo(302);
  var home=get(client,port,"/platform");assertThat(home.statusCode()).isEqualTo(200);matcher=Pattern.compile("name=\"platform-csrf\" content=\"([^\"]+)\"").matcher(home.body());assertThat(matcher.find()).isTrue();return new Login(client,matcher.group(1),port);
 }
 private static HttpResponse<String> get(HttpClient client,int port,String path)throws Exception{return client.send(HttpRequest.newBuilder(URI.create("http://127.0.0.1:"+port+path)).GET().build(),HttpResponse.BodyHandlers.ofString());}
 private static HttpResponse<String> post(Login login,String path,String body,String key)throws Exception{return login.client().send(HttpRequest.newBuilder(URI.create("http://127.0.0.1:"+login.port()+path)).header("Content-Type","application/json").header("X-CSRF-TOKEN",login.token()).header("Idempotency-Key",key).POST(HttpRequest.BodyPublishers.ofString(body)).build(),HttpResponse.BodyHandlers.ofString());}
}
