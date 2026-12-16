package io.queuenexus.platform;

import static io.queuenexus.shared.BinaryUuid.bytes;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.testcontainers.mysql.MySQLContainer;

class V18UpgradeIT {
 @Test void populatedUpgradePreservesStaffGrantAndEnforcesProvenance() {
  MySQLContainer db=io.queuenexus.testsupport.IntegrationMySql.create();db.start();
  Map<String,String> vars=Map.of("saas_bootstrap_mode","FRESH","saas_legacy_establishment_uuid","00000000-0000-0000-0000-000000000000","saas_legacy_establishment_code","fresh","saas_legacy_slug","fresh","saas_legacy_lifecycle","DRAFT","saas_legacy_entitlement","INACTIVE");
  var f=Flyway.configure().dataSource(db.getJdbcUrl(),db.getUsername(),db.getPassword()).placeholders(vars).target("17").load();
  assertThat(f.migrate().migrationsExecuted).isEqualTo(17);
  var jdbc=new JdbcTemplate(new DriverManagerDataSource(db.getJdbcUrl(),db.getUsername(),db.getPassword()));
  assertThat(jdbc.queryForList("SELECT CONSTRAINT_NAME FROM INFORMATION_SCHEMA.KEY_COLUMN_USAGE WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='tenant_permission_grant' AND COLUMN_NAME='granted_by_staff_id' AND REFERENCED_TABLE_NAME='staff_account'",String.class)).containsExactly("tenant_permission_grant_ibfk_2");
  assertThat(jdbc.queryForList("SELECT COLUMN_NAME FROM INFORMATION_SCHEMA.KEY_COLUMN_USAGE WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='tenant_permission_grant' AND CONSTRAINT_NAME='tenant_permission_grant_ibfk_2' ORDER BY ORDINAL_POSITION",String.class)).containsExactly("est_id","granted_by_staff_id");
  var priorRules=jdbc.queryForMap("SELECT DELETE_RULE,UPDATE_RULE FROM INFORMATION_SCHEMA.REFERENTIAL_CONSTRAINTS WHERE CONSTRAINT_SCHEMA=DATABASE() AND CONSTRAINT_NAME='tenant_permission_grant_ibfk_2'");
  assertThat(priorRules).containsEntry("DELETE_RULE","NO ACTION").containsEntry("UPDATE_RULE","NO ACTION");
  UUID tenant=UUID.randomUUID(),staff=UUID.randomUUID(),platform=UUID.randomUUID();
  jdbc.update("INSERT INTO establishment(id,code,name,zone,policy,tenant_slug,lifecycle_state,manual_entitlement_state) VALUES (?, 'SYN','Synthetic','UTC','FIFO','synthetic-v18','DRAFT','INACTIVE')",bytes(tenant));
  jdbc.update("INSERT INTO platform_admin_account(id,username,password_hash,created_at) VALUES (?, 'synthetic-platform','invalid-fixture',?)",bytes(platform),Timestamp.from(Instant.now()));
  jdbc.update("INSERT INTO staff_account(id,est_id,username,password_hash) VALUES (?,?,'synthetic','invalid-fixture')",bytes(staff),bytes(tenant));
  jdbc.update("INSERT INTO tenant_permission_ceiling(est_id,permission_code,changed_by,changed_at) VALUES (?,'COUNTERS_MANAGE',?,?)",bytes(tenant),bytes(platform),Timestamp.from(Instant.now()));
  jdbc.update("INSERT INTO tenant_permission_grant(est_id,staff_id,permission_code,granted_by_staff_id,granted_at) VALUES (?,?,'COUNTERS_MANAGE',?,?)",bytes(tenant),bytes(staff),bytes(staff),Timestamp.from(Instant.now()));
  UUID service=UUID.randomUUID(),session=UUID.randomUUID(),ss=UUID.randomUUID(),inventory=UUID.randomUUID(),chain=UUID.randomUUID(),reservation=UUID.randomUUID();
  jdbc.update("INSERT INTO service(id,est_id,code,label,duration_minutes) VALUES (?,?,'REG','Synthetic service',5)",bytes(service),bytes(tenant));
  jdbc.update("INSERT INTO operating_session(id,est_id,business_date,zone,open_at,scheduled_end_at,grace_support_until) VALUES (?,?,'2030-01-02','UTC','2030-01-02 09:00:00','2030-01-02 12:00:00','2030-01-02 12:00:00')",bytes(session),bytes(tenant));
  jdbc.update("INSERT INTO session_service(id,est_id,session_id,service_id,mode,duration_minutes,arrival_window_minutes) VALUES (?,?,?,?,'TIME_WINDOW_BASED',5,30)",bytes(ss),bytes(tenant),bytes(session),bytes(service));
  jdbc.update("INSERT INTO booking_inventory(id,est_id,session_service_id,slot_start,slot_end,booking_cutoff,claim_deadline,unit_cap,used_units) VALUES (?,?,?,'2030-01-02 09:00:00','2030-01-02 09:30:00','2030-01-02 08:50:00','2030-01-02 09:40:00',3,1)",bytes(inventory),bytes(tenant),bytes(ss));
  jdbc.update("INSERT INTO replacement_chain(id,est_id) VALUES (?,?)",bytes(chain),bytes(tenant));
  jdbc.update("INSERT INTO reservation(id,est_id,inventory_id,chain_id,booking_sequence,booking_reference,status,booked_at,early_at,preference_at,claim_deadline) VALUES (?,?,?,?,1,?,'CONFIRMED','2030-01-01 09:00:00','2030-01-02 08:45:00','2030-01-02 09:00:00','2030-01-02 09:40:00')",bytes(reservation),bytes(tenant),bytes(inventory),bytes(chain),bytes(UUID.randomUUID()));
  var beforeReservation=jdbc.queryForMap("SELECT HEX(id) id,HEX(est_id) est,HEX(inventory_id) inv,HEX(chain_id) chain_id,booking_sequence,status,booked_at,early_at,preference_at,claim_deadline FROM reservation WHERE id=?",bytes(reservation));
  var g=jdbc.queryForMap("SELECT HEX(est_id) e,HEX(staff_id) s,permission_code p,HEX(granted_by_staff_id) a,granted_at t FROM tenant_permission_grant");
  var v18=Flyway.configure().dataSource(db.getJdbcUrl(),db.getUsername(),db.getPassword()).placeholders(vars).target("18").load();assertThat(v18.migrate().migrationsExecuted).isEqualTo(1);
  assertThat(jdbc.queryForMap("SELECT DELETE_RULE,UPDATE_RULE FROM INFORMATION_SCHEMA.REFERENTIAL_CONSTRAINTS WHERE CONSTRAINT_SCHEMA=DATABASE() AND CONSTRAINT_NAME='fk_tenant_grant_staff_actor'")).isEqualTo(priorRules);
  assertThat(jdbc.queryForMap("SELECT HEX(est_id) e,HEX(staff_id) s,permission_code p,HEX(granted_by_staff_id) a,granted_at t FROM tenant_permission_grant")).isEqualTo(g);
  assertThat(jdbc.queryForMap("SELECT HEX(id) id,HEX(est_id) est,HEX(inventory_id) inv,HEX(chain_id) chain_id,booking_sequence,status,booked_at,early_at,preference_at,claim_deadline FROM reservation WHERE id=?",bytes(reservation))).isEqualTo(beforeReservation);
  assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM establishment WHERE brand_primary_color IS NULL AND brand_accent_color IS NULL",Integer.class)).isOne();
  assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM platform_operation_outcome",Integer.class)).isZero();
  assertThatThrownBy(()->jdbc.update("INSERT INTO platform_operation_outcome(id,actor_id,operation,client_key,fingerprint,target_kind,target_id,safe_result,http_status,committed_at,expires_at) VALUES (?,?,'CLIENT_ADMIN_CREATE',?,?,'ESTABLISHMENT',?,JSON_OBJECT(),201,CURRENT_TIMESTAMP(6),TIMESTAMPADD(DAY,30,CURRENT_TIMESTAMP(6)))",bytes(UUID.randomUUID()),bytes(platform),bytes(UUID.randomUUID()),new byte[32],bytes(tenant))).rootCause().isInstanceOf(java.sql.SQLException.class).hasMessageContaining("chk_platform_outcome_admin_key");
  assertThatThrownBy(()->jdbc.update("INSERT INTO platform_operation_outcome(id,actor_id,operation,client_key,fingerprint,target_kind,target_id,safe_result,http_status,committed_at,expires_at) VALUES (?,?,'CLIENT_CREATE',?,?,'ESTABLISHMENT',?,JSON_OBJECT(),201,'2030-01-01','2030-01-01')",bytes(UUID.randomUUID()),bytes(platform),bytes(UUID.randomUUID()),new byte[32],bytes(tenant))).rootCause().isInstanceOf(java.sql.SQLException.class).hasMessageContaining("chk_platform_outcome_expiry");
  assertThatThrownBy(()->jdbc.update("INSERT INTO platform_operation_outcome(id,actor_id,operation,client_key,fingerprint,target_kind,target_id,safe_result,http_status,committed_at,expires_at) VALUES (?,?,'CLIENT_CREATE',?,?,'ESTABLISHMENT',?,JSON_OBJECT(),500,'2030-01-01','2030-02-01')",bytes(UUID.randomUUID()),bytes(platform),bytes(UUID.randomUUID()),new byte[32],bytes(tenant))).rootCause().isInstanceOf(java.sql.SQLException.class).hasMessageContaining("chk_platform_outcome_status");
  assertThatThrownBy(()->jdbc.update("INSERT INTO platform_operation_outcome(id,actor_id,operation,client_key,fingerprint,target_kind,target_id,safe_result,http_status,committed_at,expires_at) VALUES (?,?,'client_create',?,?,'ESTABLISHMENT',?,JSON_OBJECT(),201,'2030-01-01','2030-02-01')",bytes(UUID.randomUUID()),bytes(platform),bytes(UUID.randomUUID()),new byte[32],bytes(tenant))).rootCause().isInstanceOf(java.sql.SQLException.class).hasMessageContaining("chk_platform_outcome_operation");
  jdbc.update("DELETE FROM tenant_permission_grant WHERE est_id=?",bytes(tenant));
  jdbc.update("INSERT INTO tenant_permission_grant(est_id,staff_id,permission_code,granted_by_platform_admin_id,granted_at) VALUES (?,?,'COUNTERS_MANAGE',?,?)",bytes(tenant),bytes(staff),bytes(platform),Timestamp.from(Instant.now()));
  assertThatThrownBy(()->jdbc.update("UPDATE tenant_permission_grant SET granted_by_platform_admin_id=NULL WHERE est_id=?",bytes(tenant))).rootCause().isInstanceOf(java.sql.SQLException.class).hasMessageContaining("chk_tenant_grant_one_actor");
  assertThatThrownBy(()->jdbc.update("UPDATE tenant_permission_grant SET granted_by_staff_id=? WHERE est_id=?",bytes(staff),bytes(tenant))).rootCause().isInstanceOf(java.sql.SQLException.class).hasMessageContaining("chk_tenant_grant_one_actor");
  assertThatThrownBy(()->jdbc.update("UPDATE tenant_permission_grant SET granted_by_platform_admin_id=? WHERE est_id=?",bytes(UUID.randomUUID()),bytes(tenant))).rootCause().isInstanceOf(java.sql.SQLException.class).hasMessageContaining("fk_tenant_grant_platform_actor");
  UUID other=UUID.randomUUID(),otherStaff=UUID.randomUUID();
  jdbc.update("INSERT INTO establishment(id,code,name,zone,policy,tenant_slug,lifecycle_state,manual_entitlement_state) VALUES (?, 'OTHER','Other','UTC','FIFO','other-v18','DRAFT','INACTIVE')",bytes(other));
  jdbc.update("INSERT INTO staff_account(id,est_id,username,password_hash) VALUES (?,?,'other','invalid-fixture')",bytes(otherStaff),bytes(other));
  assertThatThrownBy(()->jdbc.update("UPDATE tenant_permission_grant SET granted_by_staff_id=?,granted_by_platform_admin_id=NULL WHERE est_id=?",bytes(otherStaff),bytes(tenant))).rootCause().isInstanceOf(java.sql.SQLException.class).hasMessageContaining("fk_tenant_grant_staff_actor");
  assertThatThrownBy(()->jdbc.update("UPDATE tenant_permission_grant SET permission_code='SERVICES_MANAGE' WHERE est_id=?",bytes(tenant))).rootCause().isInstanceOf(java.sql.SQLException.class);
  assertThatThrownBy(()->jdbc.update("UPDATE establishment SET brand_primary_color='#abcdef' WHERE id=?",bytes(tenant))).rootCause().isInstanceOf(java.sql.SQLException.class).hasMessageContaining("chk_establishment_brand_primary");
  assertThat(jdbc.update("UPDATE establishment SET brand_primary_color='#A1B2C3',brand_accent_color='#FFFFFF' WHERE id=?",bytes(tenant))).isOne();
 }
}
