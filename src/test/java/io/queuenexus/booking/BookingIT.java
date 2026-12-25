package io.queuenexus.booking;

import static io.queuenexus.shared.BinaryUuid.bytes;
import static io.queuenexus.queue.OfflineReconciliation.EventOutcome.*;
import static io.queuenexus.queue.OfflineReconciliation.EventReason.*;
import static io.queuenexus.queue.OfflineReconciliation.HoldReason.*;
import static io.queuenexus.queue.QueueService.CounterMode.*;
import static io.queuenexus.queue.QueueService.DisruptionReason.*;
import static io.queuenexus.queue.QueueService.Resolution.*;
import static io.queuenexus.queue.QueueService.CorrectionKind.*;
import static io.queuenexus.queue.QueueService.SessionReason.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.queuenexus.QueueNexusApplication;
import io.queuenexus.application.query.WorkspaceQueries;
import io.queuenexus.identity.StaffPrincipal;
import io.queuenexus.identity.StaffAdministration;
import io.queuenexus.identity.StaffRole;
import io.queuenexus.queue.QueueService.Correction;
import io.queuenexus.queue.QueueService;
import io.queuenexus.queue.QueueService.Admission;
import io.queuenexus.queue.QueueService.AssignmentStatus;
import io.queuenexus.queue.QueueService.CallResult;
import io.queuenexus.queue.QueueService.CoordinatedCall;
import io.queuenexus.queue.QueueService.ExpectedState;
import io.queuenexus.queue.QueueService.PriorityAction;
import io.queuenexus.queue.QueueService.PriorityReason;
import io.queuenexus.queue.QueueService.RemedyReason;
import io.queuenexus.queue.QueueService.TicketReceipt;
import io.queuenexus.booking.BookingService.*;
import io.queuenexus.identity.customer.CredentialDelivery;
import io.queuenexus.reliability.CommandRecords;
import io.queuenexus.reliability.DisplayIssues;
import io.queuenexus.reliability.SequenceAllocator;
import io.queuenexus.reliability.CommandTransaction;
import io.queuenexus.identity.StaffDirectory;
import io.queuenexus.identity.customer.CustomerAuthority;
import io.queuenexus.identity.customer.CustomerAuthority.Scope;
import io.queuenexus.shared.BusinessProblem;
import jakarta.servlet.http.Cookie;
import io.queuenexus.identity.RetentionMaintenance;
import io.queuenexus.queue.OfflineReconciliation;
import io.queuenexus.queue.OfflineReconciliation.Event;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Base64;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.PlatformTransactionManager;
import org.testcontainers.mysql.MySQLContainer;

@SpringBootTest
@AutoConfigureMockMvc
@ExtendWith(OutputCaptureExtension.class)
@ActiveProfiles("local")
class BookingIT {
    private static final UUID DEMO_ID = UUID.fromString("6714aca1-fa01-4d7f-9ce9-cc5000000001");
    private static final UUID ARRIVAL_FIXTURE_SESSION = UUID.fromString("7414aca1-fa01-4d7f-9ce9-cc5000000101");
    private static final LocalDate DAY = LocalDate.of(2050, 1, 2);
    private static final Instant BASE = Instant.parse("2050-01-02T02:00:00Z");
    private static final ZoneId DEMO_ZONE = ZoneId.of("Asia/Kolkata");
    private static final String KEY = "test:" + Base64.getEncoder().encodeToString(new byte[32]);

    @Autowired JdbcTemplate jdbc;
    @Autowired io.queuenexus.reliability.ReconciliationGate reconciliationGate;
    @Autowired ObjectMapper json;
    @Autowired TestClock clock;
    @Autowired WindowInventory inventory;
    @Autowired BookingService booking;
    @Autowired QueueService queue;
    @Autowired OfflineReconciliation offline;
    @Autowired RetentionMaintenance retention;
    @Autowired io.queuenexus.identity.customer.CustomerCapturePolicy customerCapture;
    @Autowired io.queuenexus.identity.customer.CustomerRetention customerRetention;
    @Autowired io.queuenexus.identity.PasswordManagement passwordManagement;
    @Autowired io.queuenexus.platform.PlatformFingerprints protectedFingerprints;
    @Autowired WorkspaceQueries workspace;
    @Autowired CustomerAuthority authority;
    @Autowired StaffDirectory staff;
    @Autowired StaffAdministration staffAdmin;
    @Autowired PasswordEncoder passwords;
    @Autowired MockMvc mvc;
    @Autowired CommandRecords records;
    @Autowired CommandTransaction commands;
    @Autowired io.queuenexus.reliability.SequenceAllocator sequences;
    @Autowired PlatformTransactionManager transactionManager;

    private WindowInventory.Establishment est;

    @TestConfiguration(proxyBeanMethods = false)
    static class Time {
        @Bean @Primary TestClock bookingClock() { return new TestClock(); }
    }

    static class TestClock extends Clock {
        private volatile Instant instant = BASE;
        @Override public Instant instant() { return instant; }
        @Override public ZoneId getZone() { return ZoneOffset.UTC; }
        @Override public Clock withZone(ZoneId zone) { return Clock.fixed(instant(), zone); }
        void set(Instant value) { instant = value; }
    }

    private static class Database {
        static final MySQLContainer CONTAINER = start();

        static MySQLContainer start() {
            var mysql = io.queuenexus.testsupport.IntegrationMySql.create().withUrlParam("connectionTimeZone", "UTC");
            mysql.start();
            Flyway.configure().dataSource(mysql.getJdbcUrl(), mysql.getUsername(), mysql.getPassword())
                    .target("2").load().migrate();
            try (var connection = java.sql.DriverManager.getConnection(mysql.getJdbcUrl(), mysql.getUsername(), mysql.getPassword());
                    var sql = connection.createStatement()) {
                sql.executeUpdate("""
                        INSERT INTO establishment (id,code,name,zone,policy) VALUES
                        (UUID_TO_BIN('6714aca1-fa01-4d7f-9ce9-cc5000000001'),'demo','Synthetic Diagnostic Centre',
                        'Asia/Kolkata','ARRIVAL_AWARE_FAIR')
                        """);
                sql.executeUpdate("INSERT INTO est_coordination (est_id) SELECT id FROM establishment WHERE code='demo'");
                sql.executeUpdate("""
                        INSERT INTO staff_account (id,est_id,username,password_hash)
                        SELECT UUID_TO_BIN('6714aca1-fa01-4d7f-9ce9-cc5000000010'),id,'upgrade-probe','disabled-fixture'
                        FROM establishment WHERE code='demo'
                        """);
                sql.executeUpdate("UPDATE staff_account SET enabled=FALSE WHERE username='upgrade-probe'");
            } catch (java.sql.SQLException failure) {
                throw new IllegalStateException("Could not prepare populated migration fixture", failure);
            }
            verifyV3Upgrade(mysql);
            return mysql;
        }

        private static void verifyV3Upgrade(MySQLContainer mysql) {
            Flyway.configure().dataSource(mysql.getJdbcUrl(), mysql.getUsername(), mysql.getPassword())
                    .target("3").load().migrate();
            var source = new org.springframework.jdbc.datasource.DriverManagerDataSource(
                    mysql.getJdbcUrl(), mysql.getUsername(), mysql.getPassword());
            var jdbc = new JdbcTemplate(source);
            var transactions = new org.springframework.jdbc.datasource.DataSourceTransactionManager(source);
            var commands = new CommandTransaction(jdbc, Clock.fixed(BASE, ZoneOffset.UTC), transactions);
            var records = new CommandRecords(jdbc, new ObjectMapper().findAndRegisterModules().disable(com.fasterxml.jackson.databind.SerializationFeature.WRITE_DATES_AS_TIMESTAMPS), Duration.ofDays(30));
            var sequences = new SequenceAllocator(jdbc);
            var displays = new DisplayIssues(jdbc, sequences);
            var credentials = new CustomerAuthority(jdbc, Duration.ofDays(7));
            var delivery = new CredentialDelivery(jdbc, records, transactions, "test", KEY,
                    Duration.ofMinutes(15), new org.springframework.core.env.StandardEnvironment());
            var est = new WindowInventory.Establishment(DEMO_ID, DEMO_ZONE);
            seedLegacyWindows(jdbc);
            {
                record LegacySession(UUID id, Instant opensAt) { }
                var session = jdbc.query("""
                        SELECT id,open_at FROM operating_session WHERE est_id=? AND business_date=? ORDER BY open_at LIMIT 1
                        """, (rs, row) -> new LegacySession(io.queuenexus.shared.BinaryUuid.fromBytes(rs.getBytes(1)),
                        rs.getTimestamp(2).toInstant()), bytes(est.id()), DAY).getFirst();
                var slots = jdbc.query("""
                        SELECT i.id FROM booking_inventory i JOIN session_service ss ON ss.id=i.session_service_id
                        JOIN service s ON s.id=ss.service_id WHERE ss.session_id=? AND s.code='REGISTRATION'
                        ORDER BY i.slot_start
                        """, (rs, row) -> io.queuenexus.shared.BinaryUuid.fromBytes(rs.getBytes(1)), bytes(session.id()));
                UUID intent = UUID.randomUUID();
                var owner = credentials.establish(est.id(), null, BASE);
                var selection = new Selection(session.id(), slots.getFirst(), "REGISTRATION", DAY);
                Receipt confirmed = legacyBooking(jdbc, commands, records, sequences, delivery, est.id(), owner.id(), selection, intent);
                var other = credentials.establish(est.id(), null, BASE);
                var secondSelection = new Selection(session.id(), slots.get(1), "REGISTRATION", DAY);
                Receipt second = legacyBooking(jdbc, commands, records, sequences, delivery, est.id(), other.id(), secondSelection, UUID.randomUUID());
                commands.execute(est.id(), now -> {
                    jdbc.update("UPDATE reservation SET status='CANCELLED',terminal_at=? WHERE id=?",
                            java.sql.Timestamp.from(now), bytes(second.booking().id()));
                    legacyMovement(jdbc, secondSelection.inventoryId(), second.booking().id(), UUID.randomUUID(),
                            "RELEASE", -1, now);
                    return null;
                });
                var snapshot = upgradeSnapshot(jdbc);
                assertThat(snapshot).hasSize(2).allSatisfy(row -> assertThat(row).doesNotContainValue(null));

                var upgraded = Flyway.configure().dataSource(mysql.getJdbcUrl(), mysql.getUsername(), mysql.getPassword())
                        .target("4").load().migrate();
                assertThat(upgraded.migrationsExecuted).isOne();
                assertThat(upgradeSnapshot(jdbc)).isEqualTo(snapshot);

                UUID ticket = commands.execute(est.id(), now -> {
                    var admittedAt = java.sql.Timestamp.from(session.opensAt());
                    var display = displays.issue(est.id(), DAY, session.opensAt());
                    UUID id = UUID.randomUUID();
                    jdbc.update("""
                            INSERT INTO ticket (id,est_id,session_service_id,display_issue_id,status,presence,
                                                queue_seq,admitted_at,preference_at)
                            SELECT ?,?,i.session_service_id,?,'WAITING','PRESENT',?,?,i.slot_start
                            FROM booking_inventory i WHERE i.id=?
                            """, bytes(id), bytes(est.id()), bytes(display.id()), sequences.next(est.id(), SequenceAllocator.Kind.QUEUE, null),
                            admittedAt, bytes(selection.inventoryId()));
                    jdbc.update("INSERT INTO eligibility_episode (id,est_id,ticket_id,episode_seq,started_at) VALUES (?,?,?,?,?)",
                            bytes(UUID.randomUUID()), bytes(est.id()), bytes(id),
                            sequences.next(est.id(), SequenceAllocator.Kind.EPISODE, null), admittedAt);
                    jdbc.update("UPDATE reservation SET status='CLAIMED' WHERE id=?", bytes(confirmed.booking().id()));
                    jdbc.update("INSERT INTO claim_attempt (id,reservation_id,ticket_id,claimed_at) VALUES (?,?,?,?)",
                            bytes(UUID.randomUUID()), bytes(confirmed.booking().id()), bytes(id), admittedAt);
                    return id;
                });
                var age = jdbc.queryForMap("SELECT started_at,episode_seq FROM eligibility_episode WHERE active_ticket_id=?",
                        bytes(ticket));
                var prePriority = upgradeSnapshot(jdbc);
                var priorityUpgrade = Flyway.configure().dataSource(mysql.getJdbcUrl(), mysql.getUsername(),
                        mysql.getPassword()).target("5").load().migrate();
                assertThat(priorityUpgrade.migrationsExecuted).isOne();
                assertThat(upgradeSnapshot(jdbc)).isEqualTo(prePriority);
                assertThat(jdbc.queryForMap("SELECT started_at,episode_seq FROM eligibility_episode WHERE active_ticket_id=?",
                        bytes(ticket))).isEqualTo(age);
                assertThat(jdbc.queryForObject("""
                        SELECT COUNT(*) FROM ticket WHERE id=? AND status='WAITING'
                          AND priority_at IS NULL AND priority_seq IS NULL
                        """, Integer.class, bytes(ticket))).isOne();

                UUID dispatch = UUID.randomUUID();
                UUID operation = UUID.randomUUID();
                jdbc.update("""
                        INSERT INTO dispatch_record (id,est_id,counter_id,operation_id,policy,reason,decided_at)
                        SELECT ?,est_id,id,?,'FIFO','NO_ELIGIBLE_CUSTOMER',? FROM counter WHERE est_id=? AND code='C1'
                        """, bytes(dispatch), bytes(operation), java.sql.Timestamp.from(BASE), bytes(est.id()));
                var fairnessUpgrade = Flyway.configure().dataSource(mysql.getJdbcUrl(), mysql.getUsername(),
                        mysql.getPassword()).target("6").load().migrate();
                assertThat(fairnessUpgrade.migrationsExecuted).isOne();
                assertThat(jdbc.queryForObject("""
                        SELECT COUNT(*) FROM dispatch_record WHERE id=? AND operation_id=? AND step_no=1
                          AND policy='FIFO' AND reason='NO_ELIGIBLE_CUSTOMER'
                        """, Integer.class, bytes(dispatch), bytes(operation))).isOne();
                assertThat(jdbc.queryForObject("""
                        SELECT COUNT(*) FROM eligibility_episode WHERE active_ticket_id=?
                            AND ordinary_tally=0 AND protected_at IS NULL AND ordinary_archived_at IS NULL
                        """, Integer.class, bytes(ticket))).isOne();
                var previous = upgradeSnapshot(jdbc);
                assertThat(Flyway.configure().dataSource(mysql.getJdbcUrl(), mysql.getUsername(), mysql.getPassword())
                        .target("7").load().migrate().migrationsExecuted).isOne();
                assertThat(upgradeSnapshot(jdbc)).isEqualTo(previous);
                assertThat(Flyway.configure().dataSource(mysql.getJdbcUrl(), mysql.getUsername(), mysql.getPassword())
                        .target("8").load().migrate().migrationsExecuted).isOne();
                assertThat(upgradeSnapshot(jdbc)).isEqualTo(previous);
                assertThat(Flyway.configure().dataSource(mysql.getJdbcUrl(), mysql.getUsername(), mysql.getPassword())
                        .target("9").load().migrate().migrationsExecuted).isOne();
                assertThat(upgradeSnapshot(jdbc)).isEqualTo(previous);
                assertThat(Flyway.configure().dataSource(mysql.getJdbcUrl(), mysql.getUsername(), mysql.getPassword())
                        .target("10").load().migrate().migrationsExecuted).isOne();
                assertThat(upgradeSnapshot(jdbc)).isEqualTo(previous);
                assertThat(Flyway.configure().dataSource(mysql.getJdbcUrl(), mysql.getUsername(), mysql.getPassword())
                        .target("11").load().migrate().migrationsExecuted).isOne();
                assertThat(upgradeSnapshot(jdbc)).isEqualTo(previous);
                assertThat(Flyway.configure().dataSource(mysql.getJdbcUrl(), mysql.getUsername(), mysql.getPassword())
                        .target("12").load().migrate().migrationsExecuted).isOne();
                assertThat(upgradeSnapshot(jdbc)).isEqualTo(previous);
                assertThat(Flyway.configure().dataSource(mysql.getJdbcUrl(), mysql.getUsername(), mysql.getPassword())
                        .target("13").load().migrate().migrationsExecuted).isOne();
                assertThat(upgradeSnapshot(jdbc)).isEqualTo(previous);
                try (var migrated = launch(mysql, "--queuenexus.migration.mode=LEGACY_UPGRADE",
                        "--queuenexus.migration.legacy-uuid=" + DEMO_ID,
                        "--queuenexus.migration.legacy-code=demo", "--queuenexus.migration.legacy-slug=citycare-diagnostics",
                        "--queuenexus.migration.legacy-lifecycle=ACTIVE", "--queuenexus.migration.legacy-entitlement=ACTIVE")) {
                    var booking = migrated.getBean(BookingService.class);
                    assertThat(booking.book(est, owner.cookie(), selection, intent)).isEqualTo(confirmed);
                    assertThat(booking.status(est, other.cookie(), second.booking().id(), BASE).status()).isEqualTo("CANCELLED");
                }
                assertThat(jdbc.queryForObject("SELECT very_early FROM claim_attempt WHERE ticket_id=?", Boolean.class,
                        bytes(ticket))).isFalse();
            }
        }

        private static void seedLegacyWindows(JdbcTemplate jdbc) {
            Instant open = DAY.atTime(9, 0).atZone(DEMO_ZONE).toInstant();
            Instant end = open.plusSeconds(14400);
            byte[] session = bytes(UUID.randomUUID());
            byte[] registration = bytes(UUID.randomUUID());
            byte[] collection = bytes(UUID.randomUUID());
            byte[] counterOne = bytes(UUID.randomUUID());
            byte[] counterTwo = bytes(UUID.randomUUID());
            byte[] establishment = bytes(DEMO_ID);
            jdbc.update("INSERT INTO service (id,est_id,code,label,duration_minutes) VALUES (?,?,'REGISTRATION','General Registration',5)", registration, establishment);
            jdbc.update("INSERT INTO service (id,est_id,code,label,duration_minutes) VALUES (?,?,'COLLECTION','Blood Sample Collection',10)", collection, establishment);
            jdbc.update("INSERT INTO counter (id,est_id,code,label) VALUES (?,?,'C1','Counter C1')", counterOne, establishment);
            jdbc.update("INSERT INTO counter (id,est_id,code,label) VALUES (?,?,'C2','Counter C2')", counterTwo, establishment);
            for (var counter : List.of(counterOne, counterTwo)) {
                jdbc.update("INSERT INTO counter_service (est_id,counter_id,service_id) VALUES (?,?,?)", establishment,counter, registration);
            }
            jdbc.update("INSERT INTO counter_service (est_id,counter_id,service_id) VALUES (?,?,?)", establishment,counterOne, collection);
            jdbc.update("""
                    INSERT INTO operating_session(id,est_id,business_date,zone,open_at,scheduled_end_at,grace_support_until)
                    VALUES (?,?,?,?,?,?,?)
                    """,session, establishment, DAY, DEMO_ZONE.getId(), java.sql.Timestamp.from(open),
                    java.sql.Timestamp.from(end), java.sql.Timestamp.from(end));
            for (var counter : List.of(counterOne, counterTwo)) {
                jdbc.update("""
                        INSERT INTO staffed_interval(id,session_id,counter_id,starts_at,ends_at) VALUES (?,?,?,?,?)
                        """,bytes(UUID.randomUUID()),session,counter,java.sql.Timestamp.from(open),java.sql.Timestamp.from(end));
            }
            legacySlotGroup(jdbc, session, registration, open, end, 5, 6);
            legacySlotGroup(jdbc, session, collection, open, end, 10, 1);
        }

        private static void legacySlotGroup(JdbcTemplate jdbc, byte[] session, byte[] service,
                                            Instant open, Instant end, int duration, int capacity) {
            byte[] group = bytes(UUID.randomUUID());
            jdbc.update("INSERT INTO session_service(id,session_id,service_id,mode,duration_minutes) VALUES (?,?,?,'TIME_WINDOW_BASED',?)",
                    group,session,service,duration);
            for (Instant slot = open; !slot.plusSeconds(2400).isAfter(end); slot = slot.plusSeconds(1800)) {
                jdbc.update("""
                        INSERT INTO booking_inventory(id,session_service_id,slot_start,slot_end,booking_cutoff,claim_deadline,unit_cap)
                        VALUES (?,?,?,?,?,?,?)
                        """,bytes(UUID.randomUUID()),group,java.sql.Timestamp.from(slot),java.sql.Timestamp.from(slot.plusSeconds(1800)),
                        java.sql.Timestamp.from(slot.minusSeconds(600)),java.sql.Timestamp.from(slot.plusSeconds(2400)),capacity);
            }
        }

        private static void legacyMovement(JdbcTemplate jdbc, UUID inventory, UUID reservation, UUID operation,
                                           String kind, int delta, Instant now) {
            jdbc.update("UPDATE booking_inventory SET used_units=used_units+? WHERE id=?",delta,bytes(inventory));
            jdbc.update("INSERT INTO quota_movement(reservation_id,inventory_id,kind,at,operation_id) VALUES (?,?,?,?,?)",
                    bytes(reservation),bytes(inventory),kind,java.sql.Timestamp.from(now),bytes(operation));
        }

        // Build only V3 fixture rows, then prove replay with the V17 application.
        private static Receipt legacyBooking(JdbcTemplate jdbc, CommandTransaction commands, CommandRecords records,
                                             SequenceAllocator sequences, CredentialDelivery delivery,
                                             UUID est, UUID context, Selection input, UUID key) {
            var allocation = delivery.reserve();
            return commands.execute(est, now -> {
                var actor = new CommandRecords.Actor(est, context, "CUSTOMER", "ANONYMOUS_CUSTOMER");
                UUID reservation = UUID.randomUUID();
                UUID chain = UUID.randomUUID();
                UUID reference = UUID.randomUUID();
                UUID operation = UUID.randomUUID();
                var sequence = sequences.next(est, SequenceAllocator.Kind.BOOKING, null);
                jdbc.update("INSERT INTO replacement_chain (id,est_id) VALUES (?,?)", bytes(chain), bytes(est));
                jdbc.update("""
                        INSERT INTO reservation (id,est_id,inventory_id,chain_id,context_id,booking_sequence,
                            booking_reference,status,booked_at,early_at,preference_at,claim_deadline)
                        SELECT ?,?,i.id,?,?,?,?,'CONFIRMED',?,i.slot_start-INTERVAL 10 MINUTE,i.slot_start,i.claim_deadline
                        FROM booking_inventory i WHERE i.id=?
                        """, bytes(reservation), bytes(est), bytes(chain), bytes(context), sequence, bytes(reference),
                        java.sql.Timestamp.from(now), bytes(input.inventoryId()));
                legacyMovement(jdbc, input.inventoryId(), reservation, operation, "CONSUME", 1, now);
                var grants = new java.util.ArrayList<CredentialDelivery.Grant>();
                for (String scope : List.of("VIEW", "MANAGE")) {
                    UUID id = UUID.randomUUID();
                    byte[] raw = new byte[32];
                    new java.security.SecureRandom().nextBytes(raw);
                    String secret = Base64.getUrlEncoder().withoutPadding().encodeToString(raw);
                    try {
                        byte[] digest = java.security.MessageDigest.getInstance("SHA-256").digest(raw);
                        jdbc.update("INSERT INTO customer_credential(id,reservation_id,authority,secret_digest,created_at) VALUES (?,?,?,?,?)",
                                bytes(id), bytes(reservation), scope, digest, java.sql.Timestamp.from(now));
                    } catch (java.security.GeneralSecurityException failure) { throw new IllegalStateException(failure); }
                    jdbc.update("INSERT INTO context_grant(context_id,credential_id,bound_at) VALUES (?,?,?)",
                            bytes(context),bytes(id),java.sql.Timestamp.from(now));
                    grants.add(new CredentialDelivery.Grant(id,scope,secret));
                }
                var credentials = new CredentialDelivery.Credentials(grants);
                var deadline = jdbc.queryForObject("SELECT claim_deadline FROM reservation WHERE id=?",
                        (rs, row) -> rs.getTimestamp(1).toInstant(), bytes(reservation));
                var status = new BookingService.Status(reservation, "B-" + reference, "CONFIRMED", deadline,
                        "ARRIVE_FOR_BOOKING", null);
                var outcome = new CommandRecords.Outcome(operation, reservation, records.fingerprint(input),
                        records.serialize(java.util.Map.of("booking", status)), 201);
                records.audit(actor, "BOOK", operation, reservation, "SELF_SERVICE", "CONFIRMED", now);
                records.write(actor, "BOOK", key, outcome, now);
                try {
                    var expiry = now.plus(Duration.ofMinutes(15));
                    var aad = records.serialize(List.of("queue-nexus-delivery-v1", est.toString(), operation.toString(),
                            reservation.toString(), "VIEW+MANAGE", allocation.keyId(), expiry.toString()));
                    var cipher = javax.crypto.Cipher.getInstance("AES/GCM/NoPadding");
                    cipher.init(javax.crypto.Cipher.ENCRYPT_MODE, new javax.crypto.spec.SecretKeySpec(new byte[32], "AES"),
                            new javax.crypto.spec.GCMParameterSpec(128, allocation.nonce()));
                    cipher.updateAAD(aad.getBytes(java.nio.charset.StandardCharsets.UTF_8));
                    byte[] encrypted = cipher.doFinal(records.serialize(credentials).getBytes(java.nio.charset.StandardCharsets.UTF_8));
                    jdbc.update("INSERT INTO credential_delivery(outcome_id,key_id,nonce,delivery_scope,ciphertext,expires_at) VALUES (?,?,?,'VIEW+MANAGE',?,?)",
                            bytes(operation), allocation.keyId(), allocation.nonce(), encrypted, java.sql.Timestamp.from(expiry));
                    for (var grant : grants) jdbc.update("INSERT INTO credential_delivery_grant(outcome_id,credential_id) VALUES (?,?)",
                            bytes(operation),bytes(grant.credentialId()));
                } catch (java.security.GeneralSecurityException failure) { throw new IllegalStateException(failure); }
                return new Receipt(status, null, credentials, 201);
            });
        }

        private static List<java.util.Map<String, Object>> upgradeSnapshot(JdbcTemplate jdbc) {
            return jdbc.queryForList("""
                    SELECT HEX(r.id) id,r.status,SUM(CASE q.kind WHEN 'CONSUME' THEN q.units ELSE -q.units END) net,
                           COUNT(DISTINCT q.kind) movements,HEX(c.cookie_digest) context_hash,
                           GROUP_CONCAT(DISTINCT HEX(g.secret_digest) ORDER BY HEX(g.secret_digest)) credential_hashes,
                           HEX(d.ciphertext) ciphertext,HEX(o.id) operation_id,
                           GROUP_CONCAT(DISTINCT a.action ORDER BY a.action) audit_actions
                      FROM reservation r JOIN quota_movement q ON q.reservation_id=r.id
                      JOIN anonymous_context c ON c.id=r.context_id JOIN customer_credential g ON g.reservation_id=r.id
                      JOIN operation_outcome o ON o.target_id=r.id AND o.operation='BOOK'
                      JOIN credential_delivery d ON d.outcome_id=o.id JOIN business_audit a ON a.target_id=r.id
                      GROUP BY r.id,r.status,c.cookie_digest,d.ciphertext,o.id ORDER BY r.id
                    """);
        }
    }

    private static org.springframework.context.ConfigurableApplicationContext launch(MySQLContainer mysql, String... extras) {
        var arguments = new java.util.ArrayList<>(List.of(
                "--server.port=0", "--spring.main.banner-mode=off", "--queuenexus.bootstrap.enabled=true",
                "--queuenexus.booking.seed=true", "--queuenexus.booking.maintenance-enabled=false",
                "--queuenexus.queue.maintenance-enabled=false", "--spring.datasource.url=" + mysql.getJdbcUrl(),
                "--spring.datasource.username=" + mysql.getUsername(), "--spring.datasource.password=" + mysql.getPassword(),
                "--QUEUENEXUS_DELIVERY_ACTIVE_KEY=test", "--QUEUENEXUS_DELIVERY_KEYS=" + KEY));
        for (String option : extras) {
            String prefix = option.substring(0, option.indexOf('=') + 1);
            arguments.removeIf(argument -> argument.startsWith(prefix));
            arguments.add(option);
        }
        return new SpringApplicationBuilder(QueueNexusApplication.class, Time.class).profiles("local")
                .run(arguments.toArray(String[]::new));
    }

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry props) {
        props.add("spring.datasource.url", Database.CONTAINER::getJdbcUrl);
        props.add("spring.datasource.username", Database.CONTAINER::getUsername);
        props.add("spring.datasource.password", Database.CONTAINER::getPassword);
        props.add("queuenexus.bootstrap.enabled", () -> true);
        props.add("queuenexus.booking.seed", () -> true);
        props.add("queuenexus.booking.maintenance-enabled", () -> false);
        props.add("queuenexus.queue.maintenance-enabled", () -> false);
        props.add("QUEUENEXUS_DELIVERY_ACTIVE_KEY", () -> "test");
        props.add("QUEUENEXUS_DELIVERY_KEYS", () -> KEY);
        props.add("queuenexus.platform.fingerprint.active-key", () -> "tenant-test");
        props.add("queuenexus.platform.fingerprint.keys", () -> "tenant-test:" + Base64.getEncoder().encodeToString(new byte[] {1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1}));
    }

    @BeforeEach
    void reset() {
        clock.set(BASE);
        est = inventory.establishment(DEMO_ID);
        jdbc.update("DELETE FROM business_audit WHERE target_kind IN ('RESERVATION','TICKET','ASSIGNMENT','DISPATCH','COUNTER','SESSION','INCIDENT','OFFLINE_OBSERVATION')");
        jdbc.update("DELETE FROM credential_delivery");
        jdbc.update("DELETE FROM operation_outcome");
        jdbc.update("DELETE FROM quota_movement");
        jdbc.update("DELETE FROM context_grant");
        jdbc.update("DELETE FROM customer_credential");
        while (jdbc.update("""
                DELETE o FROM offline_observation o LEFT JOIN offline_observation successor ON successor.resolves_id=o.id
                WHERE successor.id IS NULL
                """) > 0) {
            // Remove dependent fixture observations before their earlier observations.
        }
        jdbc.update("DELETE FROM reconciliation_incident");
        jdbc.update("DELETE FROM assignment");
        jdbc.update("DELETE FROM bypass_event");
        jdbc.update("DELETE FROM dispatch_record");
        jdbc.update("DELETE FROM claim_attempt");
        jdbc.update("DELETE FROM eligibility_episode");
        jdbc.update("DELETE FROM missed_visit_recovery");
        jdbc.update("DELETE FROM recovery_state");
        jdbc.update("DELETE FROM reservation WHERE chain_ordinal=2");
        jdbc.update("DELETE FROM reservation WHERE chain_ordinal=1");
        jdbc.update("DELETE FROM reservation");
        jdbc.update("DELETE FROM ticket");
        jdbc.update("DELETE FROM tenant_customer");
        jdbc.update("DELETE FROM tenant_customer_policy");
        jdbc.update("DELETE FROM display_issue");
        jdbc.update("UPDATE establishment SET policy='ARRIVAL_AWARE_FAIR'");
        jdbc.update("DELETE FROM replacement_chain");
        jdbc.update("DELETE FROM anonymous_context");
        jdbc.update("""
                DELETE i FROM booking_inventory i JOIN session_service ss ON i.session_service_id=ss.id WHERE ss.session_id=?
                """, bytes(ARRIVAL_FIXTURE_SESSION));
        jdbc.update("DELETE FROM session_service WHERE session_id=?", bytes(ARRIVAL_FIXTURE_SESSION));
        jdbc.update("DELETE FROM staffed_interval WHERE session_id=?", bytes(ARRIVAL_FIXTURE_SESSION));
        jdbc.update("DELETE FROM operating_session WHERE id=?", bytes(ARRIVAL_FIXTURE_SESSION));
        jdbc.update("UPDATE booking_inventory SET used_units=0, suspended=false");
        jdbc.update("UPDATE counter SET operational_state='OPEN'");
        jdbc.update("UPDATE operating_session SET phase='SCHEDULED',finalized_at=NULL,reconciliation_hold=FALSE,ordinary_cutoff_at=NULL");
    }

    @Test
    void populatedUpgradeRetainsFoundationAndAlignedWindowsHaveGraceSupport() {
        assertThat(jdbc.queryForObject("SELECT VERSION()", String.class)).startsWith("8.4.13");
        assertThat(jdbc.queryForObject("SELECT @@transaction_isolation", String.class)).isEqualTo("READ-COMMITTED");
        assertThat(jdbc.queryForList("SELECT version FROM flyway_schema_history WHERE success ORDER BY installed_rank", String.class))
                .containsExactly("1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20");
        assertThat(jdbc.queryForObject("SELECT HEX(id) FROM staff_account WHERE username='upgrade-probe'", String.class))
                .isEqualTo("6714ACA1FA014D7F9CE9CC5000000010");
        assertThat(jdbc.queryForObject("SELECT enabled FROM staff_account WHERE username='upgrade-probe'", Boolean.class)).isFalse();
        assertThat(jdbc.queryForObject("SELECT zone FROM establishment WHERE code='demo'", String.class)).isEqualTo(DEMO_ZONE.getId());
        assertThat(inventory.sessions(est, "REGISTRATION", DAY.plusDays(6), BASE)).hasSize(2);
        assertProblem(400, () -> inventory.sessions(est, "REGISTRATION", DAY.plusDays(7), BASE));
        assertProblem(404, () -> inventory.sessions(est, "UNKNOWN", DAY, BASE));
        var session = inventory.sessions(est, "REGISTRATION", DAY, BASE).getFirst();
        var options = inventory.availability(est, session.id(), "REGISTRATION", DAY, BASE);
        assertThat(options).hasSize(7);
        assertThat(options.getLast().deadline().atZone(DEMO_ZONE).toLocalTime().toString()).isEqualTo("12:40");
        assertThat(jdbc.queryForObject("SELECT SUM(used_units) FROM booking_inventory", Integer.class)).isZero();
    }

    @Test
    void customerCaptureIsPolicyBoundTenantScopedAndProtectedOnReplay() {
        assertThat(customerCapture.get(est.id()).version()).isZero();
        assertThat(customerCapture.get(est.id()).fullName())
                .isEqualTo(io.queuenexus.identity.customer.CustomerCapturePolicy.Mode.HIDDEN);
        jdbc.update("""
            INSERT INTO tenant_customer_policy(est_id,policy_version,full_name_mode,mobile_mode)
            VALUES (?,1,'REQUIRED','OPTIONAL')
            """,bytes(est.id()));
        var data=new io.queuenexus.identity.customer.CustomerCapturePolicy.Data(
                "Synthetic Visitor","555-0101",null,null,null,null,null,true);
        var selected=option("COLLECTION",0);
        String owner=customer();UUID key=UUID.randomUUID();
        assertProblem(409,()->booking.book(est,owner,selected,0L,data,UUID.randomUUID()));
        assertProblem(400,()->booking.book(est,owner,selected,1L,
                new io.queuenexus.identity.customer.CustomerCapturePolicy.Data(null,null,null,null,null,null,null,true),UUID.randomUUID()));
        assertProblem(400,()->booking.book(est,owner,selected,1L,
                new io.queuenexus.identity.customer.CustomerCapturePolicy.Data("Synthetic Visitor",null,null,null,"hidden@example.test",null,null,true),UUID.randomUUID()));
        var first=booking.book(est,owner,selected,1L,data,key);
        assertThat(booking.book(est,owner,selected,1L,data,key)).isEqualTo(first);
        assertProblem(409,()->booking.book(est,owner,selected,1L,
                new io.queuenexus.identity.customer.CustomerCapturePolicy.Data("Different Synthetic", "555-0101",null,null,null,null,null,true),key));
        assertThat(jdbc.queryForObject("""
            SELECT c.full_name FROM reservation r JOIN tenant_customer c ON c.id=r.tenant_customer_id AND c.est_id=r.est_id
            WHERE r.est_id=? AND r.id=?
            """,String.class,bytes(est.id()),bytes(first.booking().id()))).isEqualTo("Synthetic Visitor");
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM tenant_customer WHERE est_id=?",Integer.class,bytes(est.id()))).isOne();
        assertThat(jdbc.queryForObject("SELECT JSON_EXTRACT(safe_result,'$.fingerprintKeyId') FROM operation_outcome WHERE est_id=? AND target_id=?",
                String.class,bytes(est.id()),bytes(first.booking().id()))).isNotNull();
    }

    @Test
    void passwordChangeAndAuthorizedResetRevokePriorAuthenticationVersion() {
        var administrator=staff.login(est.id(),seedStaff("ADMINISTRATOR"));
        var member=staff.login(est.id(),seedStaff("RECEPTIONIST"));
        String old="synthetic-old-pass-123",chosen="synthetic-new-pass-456",temporary="synthetic-temp-pass-789";
        jdbc.update("UPDATE staff_account SET password_hash=? WHERE est_id=? AND id=?",
                passwords.encode(old),bytes(est.id()),bytes(member.id()));
        assertProblem(403,()->passwordManagement.staffChange(member,"incorrect",chosen,chosen));
        assertProblem(400,()->passwordManagement.staffChange(member,old,chosen,"mismatch"));
        assertThat(passwordManagement.staffChange(member,old,chosen,chosen).outcome()).isEqualTo("PASSWORD_CHANGED");
        assertThat(jdbc.queryForObject("SELECT auth_version FROM staff_account WHERE id=?",Long.class,bytes(member.id())))
                .isEqualTo(member.revision()+1);
        assertProblem(403,()->passwordManagement.staffChange(member,old,"another-pass-123","another-pass-123"));
        UUID key=UUID.randomUUID();
        assertThat(passwordManagement.reset(administrator,member.id(),temporary,temporary,key).mustChangePassword()).isTrue();
        assertThat(passwordManagement.reset(administrator,member.id(),temporary,temporary,key).staffId()).isEqualTo(member.id());
        assertProblem(409,()->passwordManagement.reset(administrator,member.id(),"changed-temp-pass-123",
                "changed-temp-pass-123",key));
        assertProblem(403,()->passwordManagement.reset(administrator,administrator.id(),temporary,temporary,UUID.randomUUID()));
        assertThat(jdbc.queryForObject("SELECT must_change_password FROM staff_account WHERE id=?",Boolean.class,
                bytes(member.id()))).isTrue();
    }

    @Test
    void terminalCustomerDetailsWaitForReplayExpiryThenEraseWithoutRemovingVisit() {
        jdbc.update("""
            INSERT INTO tenant_customer_policy(est_id,policy_version,full_name_mode,visit_comments_mode)
            VALUES (?,1,'OPTIONAL','OPTIONAL')
            """,bytes(est.id()));
        var data=new io.queuenexus.identity.customer.CustomerCapturePolicy.Data(
                "Synthetic Retention Visitor",null,null,null,null,null,"Synthetic visit note",true);
        String owner=customer();
        var receipt=booking.book(est,owner,option("COLLECTION",0),1L,data,UUID.randomUUID());
        booking.cancel(est,owner,null,receipt.booking().id(),BookingService.CancellationReason.CUSTOMER_REQUEST,UUID.randomUUID());
        var later=BASE.plus(91,java.time.temporal.ChronoUnit.DAYS);
        assertThat(customerRetention.process(est.id(),later,false).customerProfiles()).isZero();
        jdbc.update("DELETE FROM credential_delivery");
        jdbc.update("DELETE FROM operation_outcome");
        assertThat(customerRetention.process(est.id(),later,false).customerProfiles()).isOne();
        assertThat(customerRetention.process(est.id(),later,true).customerProfiles()).isOne();
        assertThat(jdbc.queryForObject("SELECT full_name FROM tenant_customer WHERE est_id=?",String.class,bytes(est.id())))
                .isNull();
        assertThat(jdbc.queryForObject("SELECT visit_comments FROM reservation WHERE id=?",String.class,
                bytes(receipt.booking().id()))).isNull();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM reservation WHERE id=?",Integer.class,
                bytes(receipt.booking().id()))).isOne();
    }

    @Test
    void authenticatedReplayIsDurableAndDeliveryEndsAtExclusiveBoundary() {
        Selection option = option("REGISTRATION", 0);
        String customer = customer();
        UUID key = UUID.randomUUID();
        Receipt created = booking.book(est, customer, option, key);
        assertThat(created.httpStatus()).isEqualTo(201);
        assertThat(UUID.fromString(created.booking().bookingReference().substring(2)).version()).isEqualTo(4);
        assertThat(created.booking().bookingReference()).isNotEqualTo("B-" + created.booking().id());
        String visitor = customer();
        UUID publicReference = UUID.fromString(created.booking().bookingReference().substring(2));
        assertProblem(404, () -> booking.status(est, visitor, publicReference, BASE));
        assertProblem(404, () -> booking.cancel(est, visitor, null, publicReference,
                CancellationReason.CUSTOMER_REQUEST, UUID.randomUUID()));
        assertProblem(404, () -> booking.exchange(est, visitor, created.booking().bookingReference(), Scope.VIEW));
        assertThat(created.delivery().grants()).hasSize(2);
        assertThat(booking.book(est, customer, option, key)).isEqualTo(created);
        assertProblem(409, () -> booking.book(est, customer, option("REGISTRATION", 1), key));
        assertProblem(404, () -> booking.status(est, customer(), created.booking().id(), BASE));
        assertThat(used(option)).isOne();
        clock.set(BASE.plus(Duration.ofMinutes(15)));
        Receipt replay = booking.book(est, customer, option, key);
        assertThat(replay.booking()).isEqualTo(created.booking());
        assertThat(replay.delivery()).isNull();
        assertThat(audits(created, "BOOK")).isOne();
        var stored = jdbc.queryForObject("SELECT safe_result FROM operation_outcome WHERE target_id=?", String.class,
                bytes(created.booking().id()));
        for (var grant : created.delivery().grants()) {
            assertThat(stored).doesNotContain(grant.secret());
            assertThat(jdbc.queryForObject("SELECT LENGTH(secret_digest) FROM customer_credential WHERE id=?",
                    Integer.class, bytes(grant.credentialId()))).isEqualTo(32);
        }
    }

    @Test
    void customerAuthoritySeparatesScopesReplacementAndRevocation() {
        Selection option = option("REGISTRATION", 0);
        String owner = customer();
        String other = customer();
        UUID key = UUID.randomUUID();
        Receipt booked = booking.book(est, owner, option, key);
        var view = booked.delivery().grants().getFirst();
        booking.exchange(est, other, view.secret(), Scope.VIEW);
        assertThat(booking.status(est, other, booked.booking().id(), BASE).status()).isEqualTo("CONFIRMED");
        assertProblem(404, () -> booking.exchange(est, other, view.secret(), Scope.MANAGE));
        assertProblem(404, () -> booking.cancel(est, other, null, booked.booking().id(),
                CancellationReason.CUSTOMER_REQUEST, UUID.randomUUID()));
        UUID replaceKey = UUID.randomUUID();
        Receipt replacement = booking.replace(est, owner, view.credentialId(), view.credentialId(),
                Scope.VIEW, ReplacementReason.LOST, replaceKey);
        assertThat(booking.replace(est, owner, view.credentialId(), view.credentialId(), Scope.VIEW,
                ReplacementReason.LOST, replaceKey)).isEqualTo(replacement);
        assertProblem(409, () -> booking.replace(est, owner, view.credentialId(), view.credentialId(),
                Scope.VIEW, ReplacementReason.LOST, UUID.randomUUID()));
        assertProblem(404, () -> booking.exchange(est, customer(), view.secret(), Scope.VIEW));
        assertProblem(404, () -> booking.status(est, other, booked.booking().id(), BASE));
        assertThat(booking.book(est, owner, option, key).delivery()).isNull();
        assertThat(used(option)).isOne();
    }

    @Test
    void concurrentFinalUnitAndDuplicateCommandCannotConsumeTwice() throws Exception {
        Selection option = option("COLLECTION", 0);
        String first = customer();
        String second = customer();
        List<Object> finalUnit = race(() -> booking.book(est, first, option, UUID.randomUUID()),
                () -> booking.book(est, second, option, UUID.randomUUID()));
        assertThat(finalUnit).filteredOn(Receipt.class::isInstance).hasSize(1);
        assertThat(finalUnit).contains("BOOKING_QUOTA_EXHAUSTED");
        assertThat(used(option)).isOne();

        Selection otherWindow = option("REGISTRATION", 1);
        String owner = customer();
        UUID key = UUID.randomUUID();
        List<Object> duplicates = race(() -> booking.book(est, owner, otherWindow, key),
                () -> booking.book(est, owner, otherWindow, key));
        assertThat(duplicates.getFirst()).isInstanceOf(Receipt.class).isEqualTo(duplicates.getLast());
        assertThat(used(otherWindow)).isOne();
    }

    @Test
    void sharedCompatibilityBudgetsAndGraceCannotBeBypassed() {
        Selection collection = option("COLLECTION", 0);
        Selection registration = option("REGISTRATION", 0);
        booking.book(est, customer(), collection, UUID.randomUUID());
        for (int i = 0; i < 4; i++) {
            booking.book(est, customer(), registration, UUID.randomUUID());
        }
        assertProblem(409, () -> booking.book(est, customer(), registration, UUID.randomUUID()));
        assertThat(used(registration)).isEqualTo(4);
        Selection later = option("COLLECTION", 1);
        jdbc.update("UPDATE counter SET operational_state='CLOSED' WHERE code='C1'");
        assertProblem(409, () -> booking.book(est, customer(), later, UUID.randomUUID()));
        assertThat(used(later)).isZero();
    }

    @Test
    void cancellationAtOrAfterBookingCutoffDoesNotReopenAndExpiryWinsAtDeadline() throws Exception {
        Selection first = option("REGISTRATION", 0);
        Selection second = option("REGISTRATION", 1);
        String owner = customer();
        Receipt one = booking.book(est, owner, first, UUID.randomUUID());
        Receipt two = booking.book(est, customer(), second, UUID.randomUUID());
        WindowInventory.Window window = inventory.window(est, first.sessionId(), first.inventoryId(), first.service());
        clock.set(window.cutoff());
        assertProblem(409, () -> booking.book(est, customer(), first, UUID.randomUUID()));
        UUID cancelKey = UUID.randomUUID();
        Receipt cancelled = booking.cancel(est, owner, null, one.booking().id(), CancellationReason.CUSTOMER_REQUEST, cancelKey);
        assertThat(booking.cancel(est, owner, null, one.booking().id(), CancellationReason.CUSTOMER_REQUEST, cancelKey))
                .isEqualTo(cancelled);
        assertThat(used(first)).isZero();
        assertProblem(409, () -> booking.book(est, customer(), first, UUID.randomUUID()));

        clock.set(two.booking().claimDeadline());
        String recovered = customer();
        booking.exchange(est, recovered, two.delivery().grants().getLast().secret(), Scope.MANAGE);
        assertThat(booking.status(est, recovered, two.booking().id(), clock.instant()).status()).isEqualTo("EXPIRED");
        var results = race(() -> booking.cancel(est, recovered, null, two.booking().id(),
                        CancellationReason.CUSTOMER_REQUEST, UUID.randomUUID()),
                () -> { booking.reconcile(est, two.booking().id()); return "RECONCILED"; });
        assertThat(results).contains("RECONCILED");
        assertThat(results.getFirst()).isIn("RESERVATION_EXPIRED", "INVALID_STATE_TRANSITION");
        booking.reconcile(est, two.booking().id());
        assertThat(used(second)).isZero();
        assertThat(audits(two, "EXPIRE")).isOne();
        clock.set(two.booking().claimDeadline().plus(Duration.ofDays(7)));
        assertProblem(404, () -> booking.status(est, customerWith(two, Scope.VIEW), two.booking().id(), clock.instant()));
    }

    @Test
    void commandEvaluatesCutoffAfterEstablishmentLockWait() throws Exception {
        Selection selected = option("REGISTRATION", 0);
        String owner = customer();
        Instant cutoff = inventory.window(est, selected.sessionId(), selected.inventoryId(), selected.service()).cutoff();
        clock.set(cutoff.minusSeconds(1));

        var holding = new CountDownLatch(1);
        var proceed = new CountDownLatch(1);
        var waiting = new CountDownLatch(1);
        try (var executor = Executors.newFixedThreadPool(2)) {
            var blocker = executor.submit(() -> commands.execute(est.id(), now -> {
                holding.countDown();
                await(proceed);
                return now;
            }));
            assertThat(holding.await(5, TimeUnit.SECONDS)).isTrue();
            var waiter = executor.submit(() -> {
                waiting.countDown();
                try {
                    booking.book(est, owner, selected, UUID.randomUUID());
                    return "BOOKED";
                } catch (BusinessProblem failure) {
                    return failure.code();
                }
            });
            try {
                assertThat(waiting.await(5, TimeUnit.SECONDS)).isTrue();
                // A held coordination lock must prevent either outcome until the test releases it.
                assertThatThrownBy(() -> waiter.get(100, TimeUnit.MILLISECONDS))
                        .isInstanceOf(java.util.concurrent.TimeoutException.class);
                clock.set(cutoff);
            } finally {
                proceed.countDown();
            }
            assertThat(blocker.get(5, TimeUnit.SECONDS)).isEqualTo(cutoff.minusSeconds(1));
            assertThat(waiter.get(10, TimeUnit.SECONDS)).isEqualTo("BOOKING_WINDOW_CLOSED");
        }
        assertThat(used(selected)).isZero();
    }

    @Test
    void tamperedEnvelopeDegradesToSafeReceiptWithoutMutation() {
        Selection option = option("REGISTRATION", 0);
        String owner = customer();
        UUID operation = UUID.randomUUID();
        Receipt receipt = booking.book(est, owner, option, operation);
        jdbc.update("UPDATE credential_delivery SET delivery_scope='VIEW'");
        assertThat(booking.book(est, owner, option, operation).delivery()).isNull();
        jdbc.update("UPDATE credential_delivery SET delivery_scope='VIEW+MANAGE'");
        assertThat(booking.book(est, owner, option, operation)).isEqualTo(receipt);
        jdbc.update("UPDATE credential_delivery SET ciphertext=CONCAT(SUBSTRING(ciphertext,2),0x00)");
        assertThat(booking.book(est, owner, option, operation).delivery()).isNull();
        assertThat(used(option)).isOne();
        assertThat(audits(receipt, "BOOK")).isOne();
    }

    @Test
    void requiredAuditFailureRollsBackAndAllowsSafeRetryWithFreshNonce() {
        Selection option = option("REGISTRATION", 0);
        String owner = customer();
        UUID operation = UUID.randomUUID();
        long nonceBefore = jdbc.queryForObject("SELECT COALESCE(SUM(reserved_count),0) FROM credential_nonce_cursor", Long.class);
        jdbc.execute("""
                ALTER TABLE business_audit ADD CONSTRAINT test_reject_booking_audit CHECK (action <> 'BOOK')
                """);
        try {
            assertThatThrownBy(() -> booking.book(est, owner, option, operation))
                    .isInstanceOf(org.springframework.dao.DataAccessException.class);
        } finally {
            jdbc.execute("ALTER TABLE business_audit DROP CHECK test_reject_booking_audit");
        }
        assertThat(used(option)).isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM reservation", Integer.class)).isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM operation_outcome", Integer.class)).isZero();
        assertThat(booking.book(est, owner, option, operation).delivery()).isNotNull();
        assertThat(jdbc.queryForObject("SELECT reserved_count FROM credential_nonce_cursor WHERE key_id='test'", Long.class))
                .isEqualTo(nonceBefore + 2);
    }

    @Test
    void assistedBookingEnforcesCurrentReceptionAuthorityAndPrivateReplay() {
        Selection option = option("COLLECTION", 0);
        var request = new AssistedSelection(option, UUID.randomUUID(), true);
        String reception = seedStaff("RECEPTIONIST");
        String supervisor = seedStaff("SUPERVISOR");
        String administrator = seedStaff("ADMINISTRATOR");
        String operator = seedStaff("COUNTER_OPERATOR");
        var receptionist = staff.login(est.id(), reception);
        var supervisorOnly = staff.login(est.id(), supervisor);
        assertProblem(403, () -> booking.assist(est, supervisorOnly, request, UUID.randomUUID()));
        assertProblem(403, () -> booking.assist(est, staff.login(est.id(), administrator), request, UUID.randomUUID()));
        assertProblem(403, () -> booking.assist(est, staff.login(est.id(), operator), request, UUID.randomUUID()));
        var outsideEstablishment = new WindowInventory.Establishment(UUID.randomUUID(), est.zone());
        assertProblem(403, () -> booking.assist(outsideEstablishment, receptionist, request, UUID.randomUUID()));
        jdbc.update("INSERT INTO staff_role (est_id,staff_id,role) VALUES (?,?,'RECEPTIONIST')", bytes(est.id()), bytes(supervisorOnly.id()));

        UUID key = UUID.randomUUID();
        Receipt assisted = booking.assist(est, receptionist, request, key);
        assertThat(assisted.delivery().grants()).hasSize(2);
        assertThat(booking.assist(est, receptionist, request, key)).isEqualTo(assisted);
        assertProblem(409, () -> booking.assist(est, receptionist,
                new AssistedSelection(option, UUID.randomUUID(), true), key));
        assertThat(booking.status(est, customerWith(assisted, Scope.VIEW), assisted.booking().id(), BASE).status())
                .isEqualTo("CONFIRMED");
        var multiRole = staff.login(est.id(), supervisor);
        var secondRequest = new AssistedSelection(option("COLLECTION", 1), UUID.randomUUID(), true);
        UUID secondKey = UUID.randomUUID();
        Receipt second = booking.assist(est, multiRole, secondRequest, secondKey);
        assertThat(second.delivery()).isNotNull();
        assertThat(booking.assist(est, multiRole, secondRequest, secondKey)).isEqualTo(second);
        jdbc.update("DELETE FROM staff_role WHERE staff_id=? AND role='RECEPTIONIST'", bytes(multiRole.id()));
        jdbc.update("UPDATE staff_account SET auth_version=auth_version+1 WHERE id=?", bytes(multiRole.id()));
        assertProblem(403, () -> booking.assist(est, multiRole, secondRequest, secondKey));
        assertProblem(403, () -> booking.assist(est, staff.login(est.id(), supervisor), secondRequest, secondKey));
        assertProblem(403, () -> booking.assist(est, staff.login(est.id(), operator), request, key));
        assertThat(audits(second, "BOOK")).isOne();
        jdbc.update("UPDATE staff_account SET enabled=FALSE,auth_version=auth_version+1 WHERE id=?", bytes(receptionist.id()));
        assertProblem(403, () -> booking.assist(est, receptionist, request, key));
        assertThat(used(option)).isOne();
    }

    @Test
    void mvcContextCsrfNoStoreStrictInputAndThrottle() throws Exception {
        mvc.perform(post("/t/citycare-diagnostics/api/v1/customer/context")).andExpect(status().isForbidden());
        MvcResult established = mvc.perform(post("/t/citycare-diagnostics/api/v1/customer/context").with(csrf())).andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "no-store")).andReturn();
        Cookie cookie = established.getResponse().getCookie("QN_CUSTOMER");
        assertThat(cookie).isNotNull();
        assertThat(cookie.isHttpOnly()).isTrue();
        Selection option = option("REGISTRATION", 0);
        String body = json.writeValueAsString(java.util.Map.of("sessionId", option.sessionId(), "inventoryId", option.inventoryId(),
                "serviceCode", option.service(), "businessDate", option.date()));
        mvc.perform(post("/t/citycare-diagnostics/api/v1/bookings").cookie(cookie).with(csrf()).contentType("application/json")
                .header("Idempotency-Key", UUID.randomUUID()).content(body.replaceFirst("\\{", "{\"unexpected\":0,")))
                .andExpect(status().isBadRequest());
        var key = UUID.randomUUID();
        for (int i = 0; i < 5; i++) {
            mvc.perform(post("/t/citycare-diagnostics/api/v1/bookings").cookie(cookie).with(csrf()).contentType("application/json")
                    .header("Idempotency-Key", key).content(body))
                    .andExpect(status().isCreated()).andExpect(jsonPath("$.delivery.grants.length()").value(2))
                    .andExpect(header().string("Cache-Control", org.hamcrest.Matchers.containsString("no-store")));
        }
        mvc.perform(post("/t/citycare-diagnostics/api/v1/bookings").cookie(cookie).with(csrf()).contentType("application/json")
                .header("Idempotency-Key", key).content(body))
                .andExpect(status().isTooManyRequests()).andExpect(jsonPath("$.code").value("RATE_LIMIT_EXCEEDED"));
        assertThat(used(option)).isOne();
    }

    @Test
    void contextCapsAreDurableAndScopedByServiceAndDate() {
        String owner = customer();
        booking.book(est, owner, option("REGISTRATION", 0), UUID.randomUUID());
        assertProblemCode(409, "DUPLICATE_SERVICE_DATE",
                () -> booking.book(est, owner, option("REGISTRATION", 1), UUID.randomUUID()));
        booking.book(est, owner, option("COLLECTION", 0), UUID.randomUUID());
        var dayTwo = inventory.sessions(est, "REGISTRATION", DAY.plusDays(1), BASE).getFirst();
        var choice = inventory.availability(est, dayTwo.id(), "REGISTRATION", DAY.plusDays(1), BASE).getFirst();
        booking.book(est, owner, new Selection(dayTwo.id(), choice.inventoryId(), "REGISTRATION", DAY.plusDays(1)),
                UUID.randomUUID());
        var dayThree = inventory.sessions(est, "REGISTRATION", DAY.plusDays(2), BASE).getFirst();
        var next = inventory.availability(est, dayThree.id(), "REGISTRATION", DAY.plusDays(2), BASE).getFirst();
        Selection fourth = new Selection(dayThree.id(), next.inventoryId(), "REGISTRATION", DAY.plusDays(2));
        assertProblemCode(409, "ACTIVE_BOOKING_LIMIT_REACHED",
                () -> booking.book(est, owner, fourth, UUID.randomUUID()));
        assertThat(booking.book(est, customer(), fourth, UUID.randomUUID())).isNotNull();
    }

    @Test
    void bookingApiReturnsDistinctDuplicateCodeAndLogsMatchingCorrelation(CapturedOutput output) throws Exception {
        String context = customer();
        Selection first = option("REGISTRATION", 0);
        String payload = json.writeValueAsString(java.util.Map.of("sessionId", first.sessionId(),
                "inventoryId", first.inventoryId(), "serviceCode", first.service(), "businessDate", first.date()));
        mvc.perform(post("/t/citycare-diagnostics/api/v1/bookings").cookie(new Cookie("QN_CUSTOMER", context)).with(csrf())
                .contentType("application/json").header("Idempotency-Key", UUID.randomUUID()).content(payload))
                .andExpect(status().isCreated());

        Selection duplicate = option("REGISTRATION", 1);
        String duplicatePayload = json.writeValueAsString(java.util.Map.of("sessionId", duplicate.sessionId(),
                "inventoryId", duplicate.inventoryId(), "serviceCode", duplicate.service(), "businessDate", duplicate.date()));
        var result = mvc.perform(post("/t/citycare-diagnostics/api/v1/bookings").cookie(new Cookie("QN_CUSTOMER", context)).with(csrf())
                .contentType("application/json").header("Idempotency-Key", UUID.randomUUID()).content(duplicatePayload))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("DUPLICATE_SERVICE_DATE"))
                .andExpect(jsonPath("$.detail").value("A booking already exists for this service and date."))
                .andExpect(header().string("Cache-Control", org.hamcrest.Matchers.containsString("no-store")))
                .andReturn();

        String correlation = json.readTree(result.getResponse().getContentAsByteArray()).path("correlationId").asText();
        assertThat(UUID.fromString(correlation)).isNotNull();
        assertThat(output.getOut() + output.getErr()).contains("correlation=" + correlation,
                "status=409", "code=DUPLICATE_SERVICE_DATE", "method=POST", "endpoint=/api/v1/bookings")
                .doesNotContain(context, duplicatePayload, "A booking already exists for this service and date.");
    }

    @Test
    void cancelledAndClaimedReservationsReleaseUnclaimedContextCapacity() {
        String cancelledOwner = customer();
        Selection registration = option("REGISTRATION", DAY, 0);
        Selection collection = option("COLLECTION", DAY, 0);
        Selection nextDayRegistration = option("REGISTRATION", DAY.plusDays(1), 0);
        booking.book(est, cancelledOwner, registration, UUID.randomUUID());
        Receipt cancelled = booking.book(est, cancelledOwner, collection, UUID.randomUUID());
        booking.book(est, cancelledOwner, nextDayRegistration, UUID.randomUUID());
        booking.cancel(est, cancelledOwner, null, cancelled.booking().id(),
                CancellationReason.CUSTOMER_REQUEST, UUID.randomUUID());
        assertThat(booking.book(est, cancelledOwner, option("COLLECTION", DAY.plusDays(1), 0), UUID.randomUUID()))
                .isNotNull();

        String claimedOwner = customer();
        Selection claimedSelection = option("REGISTRATION", DAY, 1);
        Receipt claimedBooking = booking.book(est, claimedOwner, claimedSelection, UUID.randomUUID());
        booking.book(est, claimedOwner, option("COLLECTION", DAY, 1), UUID.randomUUID());
        booking.book(est, claimedOwner, option("REGISTRATION", DAY.plusDays(1), 1), UUID.randomUUID());
        WindowInventory.Window window = inventory.window(est, claimedSelection.sessionId(),
                claimedSelection.inventoryId(), claimedSelection.service());
        clock.set(window.start());
        queue.claim(est.id(), principal("RECEPTIONIST"), claimedBooking.booking().id(),
                admission(claimedSelection), UUID.randomUUID());
        assertThat(booking.book(est, claimedOwner, option("REGISTRATION", DAY.plusDays(2), 1), UUID.randomUUID()))
                .isNotNull();
    }

    @Test
    void concurrentDistinctBookingsCannotExceedContextActiveLimit() throws Exception {
        String owner = customer();
        booking.book(est, owner, option("REGISTRATION", 0), UUID.randomUUID());
        booking.book(est, owner, option("COLLECTION", 0), UUID.randomUUID());
        Selection registration = option("REGISTRATION", DAY.plusDays(1), 0);
        Selection collection = option("COLLECTION", DAY.plusDays(1), 0);

        List<Object> outcomes = race(
                () -> booking.book(est, owner, registration, UUID.randomUUID()),
                () -> booking.book(est, owner, collection, UUID.randomUUID()));

        assertThat(outcomes).filteredOn(Receipt.class::isInstance).hasSize(1);
        assertThat(outcomes).contains("ACTIVE_BOOKING_LIMIT_REACHED");
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM reservation WHERE status='CONFIRMED'", Integer.class))
                .isEqualTo(3);
    }

    @Test
    void missingOrWrongKeyCannotCommitOrDiscloseCredential(CapturedOutput output) {
        Selection option = option("REGISTRATION", 0);
        String context = customer();
        UUID key = UUID.randomUUID();
        var environment = new org.springframework.mock.env.MockEnvironment();
        var absentDelivery = new CredentialDelivery(jdbc, records, transactionManager, "", "", Duration.ofMinutes(15), environment);
        var unavailable = new BookingService(jdbc, inventory, authority, absentDelivery, staff, records, commands, clock, sequences, new DisplayIssues(jdbc, sequences), new QuotaLedger(jdbc), new VisitChains(jdbc), reconciliationGate, 3,customerCapture,protectedFingerprints);
        assertProblem(503, () -> unavailable.book(est, context, option, key));
        assertThat(used(option)).isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM customer_credential", Integer.class)).isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM operation_outcome", Integer.class)).isZero();

        Receipt committed = booking.book(est, context, option, key);
        byte[] other = new byte[32];
        other[0] = 1;
        var wrongDelivery = new CredentialDelivery(jdbc, records, transactionManager, "test",
                "test:" + Base64.getEncoder().encodeToString(other), Duration.ofMinutes(15), environment);
        var wrongKey = new BookingService(jdbc, inventory, authority, wrongDelivery, staff, records, commands, clock, sequences, new DisplayIssues(jdbc, sequences), new QuotaLedger(jdbc), new VisitChains(jdbc), reconciliationGate, 3,customerCapture,protectedFingerprints);
        assertThat(wrongKey.book(est, context, option, key).delivery()).isNull();
        assertThat(used(option)).isOne();
        String audit = jdbc.queryForObject("SELECT safe_attributes FROM business_audit WHERE target_id=?",
                String.class, bytes(committed.booking().id()));
        for (var grant : committed.delivery().grants()) {
            assertThat(output.getAll()).doesNotContain(grant.secret());
            assertThat(audit).doesNotContain(grant.secret());
        }
    }

    @Test
    void applicationRestartRetainsReservationLedgerOutcomeAndAuthorizedDelivery() {
        String owner = customer();
        Selection selected = option("REGISTRATION", 0);
        UUID key = UUID.randomUUID();
        Receipt committed = booking.book(est, owner, selected, key);
        try (var restarted = new SpringApplicationBuilder(QueueNexusApplication.class, Time.class).profiles("local")
                .run("--server.port=0", "--spring.main.banner-mode=off", "--queuenexus.bootstrap.enabled=true",
                        "--queuenexus.booking.seed=true", "--queuenexus.booking.maintenance-enabled=false",
                        "--spring.datasource.url=" + Database.CONTAINER.getJdbcUrl(),
                        "--spring.datasource.username=" + Database.CONTAINER.getUsername(),
                        "--spring.datasource.password=" + Database.CONTAINER.getPassword(),
                        "--QUEUENEXUS_DELIVERY_ACTIVE_KEY=test", "--QUEUENEXUS_DELIVERY_KEYS=" + KEY)) {
            var reloaded = restarted.getBean(BookingService.class);
            assertThat(reloaded.book(est, owner, selected, key)).isEqualTo(committed);
            assertThat(reloaded.status(est, owner, committed.booking().id(), BASE)).isEqualTo(committed.booking());
            assertThat(used(selected)).isOne();
            assertThat(audits(committed, "BOOK")).isOne();
            assertThat(restarted.getBean(Flyway.class).info().pending()).isEmpty();
        }
    }

    @Test
    void claimAndFulfillAReservationWithoutChangingQuota() {
        var selected = option("REGISTRATION", 0);
        String owner = customer();
        Receipt bookingReceipt = booking.book(est, owner, selected, UUID.randomUUID());
        UUID bookingId = bookingReceipt.booking().id();
        Admission input = admission(selected);
        StaffPrincipal reception = principal("RECEPTIONIST");
        UUID claimKey = UUID.randomUUID();
        var window = inventory.window(est, selected.sessionId(), selected.inventoryId(), selected.service());
        clock.set(window.start().minusSeconds(601));
        assertProblem(409, () -> queue.claim(est.id(), reception, bookingId, input, claimKey));
        clock.set(window.start().minusSeconds(600));
        assertProblem(400, () -> queue.claim(est.id(), reception, bookingId,
                new Admission(input.sessionId(), input.serviceCode(), input.businessDate(), false), claimKey));
        assertProblem(404, () -> queue.claim(est.id(), reception, bookingId,
                new Admission(input.sessionId(), "COLLECTION", input.businessDate(), true), claimKey));
        TicketReceipt claimed = queue.claim(est.id(), reception, bookingId, input, claimKey);
        assertThat(queue.claim(est.id(), reception, bookingId, input, claimKey)).isEqualTo(claimed);
        assertProblem(409, () -> queue.claim(est.id(), reception, bookingId, input, UUID.randomUUID()));
        assertThat(used(selected)).isOne();
        assertThat(queue.status(est.id(), owner, claimed.ticket().ticketId()).status()).isEqualTo("WAITING");
        assertProblem(404, () -> queue.status(est.id(), customer(), claimed.ticket().ticketId()));
        assertProblem(404, () -> queue.status(est.id(), owner, new UUID(0, claimed.ticket().displayNumber())));
        assertThat(booking.status(est, owner, bookingId, clock.instant()).status()).isEqualTo("CLAIMED");
        assertProblem(409, () -> booking.cancel(est, owner, null, bookingId, CancellationReason.CUSTOMER_REQUEST, UUID.randomUUID()));

        UUID counter = counter("C1");
        StaffPrincipal operator = principal("COUNTER_OPERATOR", counter);
        clock.set(window.start());
        fifo();
        var called = queue.callNext(est.id(), operator, counter, UUID.randomUUID()).assignment();
        assertThat(called.ticketId()).isEqualTo(claimed.ticket().ticketId());
        assertProblem(409, () -> queue.complete(est.id(), operator, called.assignmentId(), ExpectedState.IN_SERVICE, UUID.randomUUID()));
        assertProblem(403, () -> queue.start(est.id(), reception, called.assignmentId(), ExpectedState.CALLED, UUID.randomUUID()));
        clock.set(called.startBefore().minusNanos(1_000));
        assertThat(queue.start(est.id(), operator, called.assignmentId(), ExpectedState.CALLED, UUID.randomUUID()).status())
                .isEqualTo("IN_SERVICE");
        UUID completeKey = UUID.randomUUID();
        var completed = queue.complete(est.id(), operator, called.assignmentId(), ExpectedState.IN_SERVICE, completeKey);
        assertThat(completed.status()).isEqualTo("COMPLETED");
        assertThat(queue.complete(est.id(), operator, called.assignmentId(), ExpectedState.IN_SERVICE, completeKey))
                .isEqualTo(completed);
        assertProblem(409, () -> queue.complete(est.id(), operator, called.assignmentId(), ExpectedState.IN_SERVICE, UUID.randomUUID()));
        assertThat(booking.status(est, owner, bookingId, clock.instant()).status()).isEqualTo("FULFILLED");
        assertThat(used(selected)).isOne();
        assertThat(count("SELECT COUNT(*) FROM assignment WHERE active_counter_id IS NOT NULL")).isZero();
        assertThat(count("SELECT COUNT(*) FROM business_audit WHERE action='COMPLETE' AND target_id=?",
                bytes(called.assignmentId()))).isOne();
        jdbc.update("DELETE FROM staff_counter WHERE staff_id=?", bytes(operator.id()));
        assertProblem(403, () -> queue.complete(est.id(), operator, called.assignmentId(), ExpectedState.IN_SERVICE, completeKey));
    }

    @Test
    void priorityChangesAreScopedRepeatSafeAndLeaveFifoAndEpisodeIntact() {
        var selected = option("REGISTRATION", 0);
        clock.set(inventory.window(est, selected.sessionId(), selected.inventoryId(), selected.service()).start());
        UUID counter = counter("C1");
        var reception = principal("RECEPTIONIST", counter);
        var operator = principal("COUNTER_OPERATOR", counter);
        var supervisor = principal("SUPERVISOR");
        UUID older = queue.walk(est.id(), reception, admission(selected), UUID.randomUUID()).ticket().ticketId();
        UUID ticket = queue.walk(est.id(), reception, admission(selected), UUID.randomUUID()).ticket().ticketId();
        var age = jdbc.queryForMap("SELECT started_at,episode_seq FROM eligibility_episode WHERE active_ticket_id=?", bytes(ticket));
        var grant = PriorityReason.VERIFIED_ADMINISTRATIVE_PRIORITY;
        UUID grantKey = UUID.randomUUID();
        assertProblem(403, () -> queue.priority(est.id(), reception, ticket, PriorityAction.GRANT, grant, grantKey));
        assertProblem(403, () -> queue.priority(est.id(), operator, ticket, PriorityAction.GRANT, grant, grantKey));
        UUID other = UUID.randomUUID();
        jdbc.update("INSERT INTO establishment (id,code,name,zone,policy,tenant_slug,lifecycle_state,manual_entitlement_state,first_activated_at) "
                        + "VALUES (?,?,?,?,?,'priority-scope','ACTIVE','ACTIVE',CURRENT_TIMESTAMP(6))",
                bytes(other), "priority-scope", "Synthetic scope fixture", "UTC", "FIFO");
        jdbc.update("INSERT INTO est_coordination (est_id) VALUES (?)", bytes(other));
        try {
            assertProblem(403, () -> queue.priority(other, supervisor, ticket, PriorityAction.GRANT, grant, grantKey));
        } finally {
            jdbc.update("DELETE FROM est_coordination WHERE est_id=?", bytes(other));
            jdbc.update("DELETE FROM establishment WHERE id=?", bytes(other));
        }
        jdbc.update("UPDATE ticket SET presence='ABSENT' WHERE id=?", bytes(ticket));
        assertProblem(409, () -> queue.priority(est.id(), supervisor, ticket, PriorityAction.GRANT, grant, grantKey));
        jdbc.update("UPDATE ticket SET presence='PRESENT' WHERE id=?", bytes(ticket));

        var granted = queue.priority(est.id(), supervisor, ticket, PriorityAction.GRANT, grant, grantKey);
        assertThat(queue.priority(est.id(), supervisor, ticket, PriorityAction.GRANT, grant, grantKey)).isEqualTo(granted);
        assertProblem(409, () -> queue.priority(est.id(), supervisor, ticket, PriorityAction.GRANT, grant, UUID.randomUUID()));
        assertProblem(409, () -> queue.priority(est.id(), supervisor, ticket, PriorityAction.REVOKE,
                PriorityReason.ERRONEOUS_PRIORITY, grantKey));
        var enteredAt = jdbc.queryForObject("SELECT priority_at FROM ticket WHERE id=?",
                (row, index) -> row.getTimestamp(1).toInstant(), bytes(ticket));
        assertThat(enteredAt).isEqualTo(clock.instant());
        long firstSequence = jdbc.queryForObject("SELECT priority_seq FROM ticket WHERE id=?", Long.class, bytes(ticket));

        fifo();
        assertThat(queue.callNext(est.id(), operator, counter, UUID.randomUUID()).assignment().ticketId()).isEqualTo(older);
        queue.priority(est.id(), supervisor, ticket, PriorityAction.REVOKE, PriorityReason.ERRONEOUS_PRIORITY, UUID.randomUUID());
        assertThat(count("SELECT COUNT(*) FROM ticket WHERE id=? AND priority_at IS NULL AND priority_seq IS NULL",
                bytes(ticket))).isOne();
        queue.priority(est.id(), supervisor, ticket, PriorityAction.GRANT, grant, UUID.randomUUID());
        assertThat(jdbc.queryForObject("SELECT priority_seq FROM ticket WHERE id=?", Long.class, bytes(ticket)))
                .isGreaterThan(firstSequence);
        assertThat(jdbc.queryForMap("SELECT started_at,episode_seq FROM eligibility_episode WHERE active_ticket_id=?",
                bytes(ticket))).isEqualTo(age);
        assertThat(count("""
                SELECT COUNT(*) FROM business_audit a JOIN operation_outcome o ON a.operation_id=o.id
                WHERE a.action='PRIORITY' AND a.target_id=? AND a.est_id=? AND a.actor_id=?
                  AND a.actor_role='SUPERVISOR' AND o.operation='PRIORITY'
                """, bytes(ticket), bytes(est.id()), bytes(supervisor.id()))).isEqualTo(3);

        jdbc.update("DELETE FROM staff_role WHERE staff_id=? AND role='SUPERVISOR'", bytes(supervisor.id()));
        assertProblem(403, () -> queue.priority(est.id(), supervisor, ticket, PriorityAction.GRANT, grant, grantKey));
    }

    @Test
    void priorityAuditFailureRollsBackMutationAndReplayOutcome() {
        var selected = option("REGISTRATION", 0);
        clock.set(inventory.window(est, selected.sessionId(), selected.inventoryId(), selected.service()).start());
        UUID ticket = queue.walk(est.id(), principal("RECEPTIONIST"), admission(selected), UUID.randomUUID()).ticket().ticketId();
        var supervisor = principal("SUPERVISOR");
        UUID key = UUID.randomUUID();
        Runnable grant = () -> queue.priority(est.id(), supervisor, ticket, PriorityAction.GRANT,
                PriorityReason.VERIFIED_ADMINISTRATIVE_PRIORITY, key);
        auditFailure("PRIORITY", grant);
        assertThat(count("SELECT COUNT(*) FROM ticket WHERE id=? AND priority_at IS NOT NULL", bytes(ticket))).isZero();
        assertThat(count("SELECT COUNT(*) FROM operation_outcome WHERE target_id=? AND operation='PRIORITY'",
                bytes(ticket))).isZero();
        grant.run();
        assertThat(count("SELECT COUNT(*) FROM business_audit WHERE target_id=? AND action='PRIORITY'", bytes(ticket))).isOne();
    }

    @Test
    void priorityEndpointRequiresSupervisorCsrfAndStructuredReason() throws Exception {
        var selected = option("REGISTRATION", 0);
        clock.set(inventory.window(est, selected.sessionId(), selected.inventoryId(), selected.service()).start());
        var reception = principal("RECEPTIONIST");
        var supervisor = principal("SUPERVISOR");
        UUID ticket = queue.walk(est.id(), reception, admission(selected), UUID.randomUUID()).ticket().ticketId();
        String password = UUID.randomUUID().toString();
        for (var user : List.of(reception, supervisor)) {
            jdbc.update("UPDATE staff_account SET password_hash=? WHERE id=?", passwords.encode(password), bytes(user.id()));
        }
        var receptionSession = signIn(reception.getUsername(), password);
        var supervisorSession = signIn(supervisor.getUsername(), password);
        String route = "/t/citycare-diagnostics/api/v1/staff/tickets/{id}/priority";
        String valid = """
                {"action":"GRANT","reason":"VERIFIED_ADMINISTRATIVE_PRIORITY"}
                """;
        UUID key = UUID.randomUUID();
        mvc.perform(post(route, ticket).with(csrf()).header("Idempotency-Key", key)
                .contentType("application/json").content(valid)).andExpect(status().isUnauthorized());
        mvc.perform(post(route, ticket).with(csrf()).session(receptionSession).header("Idempotency-Key", key)
                .contentType("application/json").content(valid)).andExpect(status().isForbidden());
        mvc.perform(post(route, ticket).session(supervisorSession).header("Idempotency-Key", key)
                .contentType("application/json").content(valid)).andExpect(status().isForbidden());
        mvc.perform(post(route, ticket).with(csrf()).session(supervisorSession).header("Idempotency-Key", key)
                .contentType("application/json").content("""
                        {"action":"GRANT","reason":"ERRONEOUS_PRIORITY"}
                        """)).andExpect(status().isBadRequest());
        mvc.perform(post(route, ticket).with(csrf()).session(supervisorSession).header("Idempotency-Key", key)
                .contentType("application/json").content(valid)).andExpect(status().isOk())
                .andExpect(jsonPath("$.ticketId").value(ticket.toString())).andExpect(jsonPath("$.priorityAt").doesNotExist())
                .andExpect(jsonPath("$.reason").doesNotExist());
    }

    @Test
    void confirmedWindowClaimKeepsExclusiveGraceDuringControlledClosing() {
        var selection = arrivalFixture("TIME_WINDOW_BASED", 30, 10);
        var window = inventory.window(est, selection.sessionId(), selection.inventoryId(), selection.service());
        UUID grace = booking.book(est, customer(), selection, UUID.randomUUID()).booking().id();
        UUID atCutoff = booking.book(est, customer(), selection, UUID.randomUUID()).booking().id();
        UUID counter = counter("C1");
        var operator = principal("COUNTER_OPERATOR", counter);
        var reception = principal("RECEPTIONIST");
        clock.set(window.end().plusSeconds(1));
        assertProblem(409, () -> queue.walk(est.id(), reception, admission(selection), UUID.randomUUID()));
        var ticket = queue.claim(est.id(), reception, grace, admission(selection), UUID.randomUUID()).ticket();
        var call = queue.callNext(est.id(), operator, counter, UUID.randomUUID());
        assertThat(call.outcome()).isEqualTo("RESERVATION_PREFERENCE");
        assertThat(call.assignment().ticketId()).isEqualTo(ticket.ticketId());
        clock.set(window.deadline());
        assertProblem(409, () -> queue.claim(est.id(), reception, atCutoff, admission(selection), UUID.randomUUID()));
        assertThat(used(selection)).isEqualTo(2);
    }

    @Test
    void sequenceBookingUsesBookedDateNumbersAndSelectsPresentCustomersByOriginalBookingOrder() {
        var selection = sequenceFixture();
        var window = inventory.window(est, selection.sessionId(), selection.inventoryId(), selection.service());
        clock.set(window.cutoff().minusNanos(1_000));
        var absent = booking.book(est, customer(), selection, UUID.randomUUID());
        var earlier = booking.book(est, customer(), selection, UUID.randomUUID());
        var later = booking.book(est, customer(), selection, UUID.randomUUID());
        String cancelledOwner = customer();
        var cancelled = booking.book(est, cancelledOwner, selection, UUID.randomUUID());
        assertThat(earlier.booking().displayNumber()).isGreaterThan(absent.booking().displayNumber());
        assertThat(later.booking().displayNumber()).isGreaterThan(earlier.booking().displayNumber());
        booking.cancel(est, cancelledOwner, null, cancelled.booking().id(), CancellationReason.CUSTOMER_REQUEST,
                UUID.randomUUID());
        assertThat(count("""
                SELECT COUNT(*) FROM display_issue d JOIN reservation r ON r.display_issue_id=d.id
                WHERE r.id=? AND d.business_date=? AND d.retired_at IS NOT NULL
                """, bytes(cancelled.booking().id()), DAY)).isOne();
        assertThat(used(selection)).isEqualTo(3);
        String afterCutoff = customer();
        clock.set(window.cutoff());
        assertProblem(409, () -> booking.book(est, afterCutoff, selection, UUID.randomUUID()));

        var reception = principal("RECEPTIONIST");
        UUID counter = counter("C1");
        UUID other = counter("C2");
        var operator = principal("COUNTER_OPERATOR", counter, other);
        clock.set(window.start().minusNanos(1_000));
        assertProblem(409, () -> queue.claim(est.id(), reception, later.booking().id(), admission(selection), UUID.randomUUID()));
        clock.set(window.start());
        var lateInLine = queue.claim(est.id(), reception, later.booking().id(), admission(selection), UUID.randomUUID()).ticket();
        clock.set(window.start().plusSeconds(1));
        var earlyInLine = queue.claim(est.id(), reception, earlier.booking().id(), admission(selection), UUID.randomUUID()).ticket();
        assertThat(earlyInLine.displayNumber()).isEqualTo(earlier.booking().displayNumber());
        assertThat(lateInLine.displayNumber()).isEqualTo(later.booking().displayNumber());
        fifo();
        assertThat(queue.callNext(est.id(), operator, counter, UUID.randomUUID()).assignment().ticketId())
                .isEqualTo(earlyInLine.ticketId());
        assertThat(queue.callNext(est.id(), operator, other, UUID.randomUUID()).assignment().ticketId())
                .isEqualTo(lateInLine.ticketId());
        assertThat(count("SELECT COUNT(*) FROM reservation WHERE id=? AND status='CONFIRMED'", bytes(absent.booking().id())))
                .isOne();
        clock.set(window.deadline());
        assertProblem(409, () -> queue.claim(est.id(), reception, absent.booking().id(), admission(selection), UUID.randomUUID()));
        booking.reconcile(est, absent.booking().id());
        assertThat(used(selection)).isEqualTo(2);
    }

    @Test
    void mixedBookingModesShareCounterBudgetWithoutDoubleCounting() {
        var sequence = sequenceFixture();
        var session = inventory.window(est, sequence.sessionId(), sequence.inventoryId(), sequence.service());
        UUID group = UUID.randomUUID();
        UUID windowId = UUID.randomUUID();
        jdbc.update("""
                INSERT INTO session_service (id,session_id,service_id,mode,duration_minutes,est_id,arrival_window_minutes)
                SELECT ?,?,id,'TIME_WINDOW_BASED',duration_minutes,est_id,30 FROM service WHERE est_id=? AND code='COLLECTION'
                """, bytes(group), bytes(sequence.sessionId()), bytes(est.id()));
        Instant start = session.start();
        jdbc.update("""
                INSERT INTO booking_inventory (id,session_service_id,slot_start,slot_end,booking_cutoff,claim_deadline,unit_cap,est_id)
                VALUES (?,?,?,?,?,?,1,?)
                """, bytes(windowId), bytes(group), java.sql.Timestamp.from(start), java.sql.Timestamp.from(start.plusSeconds(1800)),
                java.sql.Timestamp.from(start.minusSeconds(600)), java.sql.Timestamp.from(start.plusSeconds(2400)), bytes(est.id()));
        var window = new Selection(sequence.sessionId(), windowId, "COLLECTION", DAY);
        jdbc.update("UPDATE counter SET operational_state='PAUSED' WHERE code='C2'");
        booking.book(est, customer(), window, UUID.randomUUID());
        for (int i = 0; i < 5; i++) {
            booking.book(est, customer(), sequence, UUID.randomUUID());
        }
        assertProblem(409, () -> booking.book(est, customer(), sequence, UUID.randomUUID()));
        assertThat(used(sequence)).isEqualTo(5);
        assertThat(used(window)).isOne();
    }

    @Test
    void sequenceConversionRetiresNumberAndUsesAnExplicitlyOpenWalkInSession() {
        var sequence = sequenceFixture();
        var target = option("REGISTRATION", 0);
        var targetWindow = inventory.window(est, target.sessionId(), target.inventoryId(), target.service());
        String owner = customer();
        var booked = booking.book(est, owner, sequence, UUID.randomUUID()).booking();
        var reception = principal("RECEPTIONIST");
        clock.set(targetWindow.start());
        assertProblem(409, () -> queue.convertEarly(est.id(), reception, booked.id(), admission(sequence), true, UUID.randomUUID()));
        var result = queue.convertEarly(est.id(), reception, booked.id(), admission(target), true, UUID.randomUUID());
        assertThat(result.ticket().displayNumber()).isGreaterThan(booked.displayNumber());
        assertThat(used(sequence)).isZero();
        assertThat(used(target)).isZero();
        assertThat(count("""
                SELECT COUNT(*) FROM reservation r JOIN display_issue d ON d.id=r.display_issue_id
                JOIN ticket t ON t.id=r.converted_ticket_id JOIN session_service ss ON ss.id=t.session_service_id
                WHERE r.id=? AND d.retired_at IS NOT NULL AND ss.session_id=? AND t.preference_at IS NULL
                """, bytes(booked.id()), bytes(target.sessionId()))).isOne();
    }

    @Test
    void earlyCallRespectsVerificationOrderCompatibilityAndDemandAndReleasesQuotaOnce() {
        var selection = option("COLLECTION", 2);
        var window = inventory.window(est, selection.sessionId(), selection.inventoryId(), selection.service());
        UUID secondVerified = booking.book(est, customer(), selection, UUID.randomUUID()).booking().id();
        // The restricted-service window has one unit. Use a later window for the second verified opportunity.
        var later = option("COLLECTION", 3);
        UUID firstVerified = booking.book(est, customer(), later, UUID.randomUUID()).booking().id();
        var reception = principal("RECEPTIONIST");
        UUID flexible = counter("C1");
        UUID narrow = counter("C2");
        var operator = principal("COUNTER_OPERATOR", flexible, narrow);
        clock.set(window.start().minusSeconds(1_200));
        UUID verifyKey = UUID.randomUUID();
        assertProblem(403, () -> queue.verifyEarly(est.id(), operator, firstVerified, admission(later), verifyKey));
        var verified = queue.verifyEarly(est.id(), reception, firstVerified, admission(later), verifyKey);
        assertThat(queue.verifyEarly(est.id(), reception, firstVerified, admission(later), verifyKey)).isEqualTo(verified);
        queue.verifyEarly(est.id(), reception, secondVerified, admission(selection), UUID.randomUUID());
        assertThat(count("SELECT COUNT(*) FROM ticket")).isZero();
        assertThat(used(later)).isOne();
        assertThat(queue.earlyCall(est.id(), operator, narrow, UUID.randomUUID()).outcome()).isEqualTo("NO_ELIGIBLE_CUSTOMER");

        UUID ordinary = walkTicket(reception, selection);
        assertThat(queue.earlyCall(est.id(), operator, flexible, UUID.randomUUID()).outcome()).isEqualTo("NO_ELIGIBLE_CUSTOMER");
        var normal = queue.callNext(est.id(), operator, flexible, UUID.randomUUID());
        assertThat(normal.assignment().ticketId()).isEqualTo(ordinary);
        assertProblem(409, () -> queue.earlyCall(est.id(), operator, flexible, UUID.randomUUID()));
        finishCall(operator, normal.assignment());

        UUID earlyKey = UUID.randomUUID();
        // Model progress awaiting normalization after its last demand ended.
        jdbc.update("""
                INSERT INTO recovery_state (service_id,est_id,missed_progress,gate_open)
                SELECT id,est_id,1,FALSE FROM service WHERE est_id=? AND code='COLLECTION'
                """, bytes(est.id()));
        jdbc.execute("""
                ALTER TABLE business_audit ADD CONSTRAINT test_reject_early_selection
                CHECK (action <> 'EARLY' OR reason <> 'EARLY_SERVICE_AVAILABLE_CAPACITY')
                """);
        try {
            assertThatThrownBy(() -> queue.earlyCall(est.id(), operator, flexible, earlyKey))
                    .isInstanceOf(org.springframework.dao.DataAccessException.class);
        } finally {
            jdbc.execute("ALTER TABLE business_audit DROP CHECK test_reject_early_selection");
        }
        assertThat(used(later)).isOne();
        assertThat(count("SELECT COUNT(*) FROM claim_attempt")).isZero();
        assertThat(count("SELECT COUNT(*) FROM assignment WHERE active_counter_id IS NOT NULL")).isZero();
        assertRecovery("COLLECTION", 1, 0, false, false);
        var early = queue.earlyCall(est.id(), operator, flexible, earlyKey);
        assertThat(early.outcome()).isEqualTo("EARLY_SERVICE_AVAILABLE_CAPACITY");
        assertRecovery("COLLECTION", 0, 0, true, false);
        assertThat(queue.earlyCall(est.id(), operator, flexible, earlyKey)).isEqualTo(early);
        assertThat(count("SELECT COUNT(*) FROM claim_attempt WHERE reservation_id=? AND very_early", bytes(firstVerified)))
                .isOne();
        assertThat(count("SELECT COUNT(*) FROM quota_movement WHERE reservation_id=? AND kind='RELEASE'", bytes(firstVerified)))
                .isOne();
        assertThat(used(later)).isZero();
        assertThat(used(selection)).isOne();
        assertThat(count("SELECT COUNT(*) FROM bypass_event")).isZero();
        clock.set(early.assignment().startBefore());
        queue.reconcile(est.id(), early.assignment().assignmentId());
        clock.set(window.start().minusSeconds(600));
        assertThat(queue.earlyCall(est.id(), operator, flexible, UUID.randomUUID()).outcome()).isEqualTo("NO_ELIGIBLE_CUSTOMER");
        assertProblem(409, () -> queue.claim(est.id(), reception, firstVerified, admission(later), UUID.randomUUID()));
        assertThat(queue.claim(est.id(), reception, secondVerified, admission(selection), UUID.randomUUID()).ticket().status())
                .isEqualTo("WAITING");
        assertThat(count("SELECT COUNT(*) FROM reservation WHERE id=? AND status='CLAIMED'", bytes(firstVerified))).isOne();
        assertThat(used(later)).isZero();
    }

    @Test
    void earlyAndOrdinaryAssignmentsSerializeWithOneClaimAndRelease() throws Exception {
        var selection = option("REGISTRATION", 2);
        var window = inventory.window(est, selection.sessionId(), selection.inventoryId(), selection.service());
        UUID id = booking.book(est, customer(), selection, UUID.randomUUID()).booking().id();
        var reception = principal("RECEPTIONIST");
        UUID counter = counter("C1");
        var operator = principal("COUNTER_OPERATOR", counter);
        clock.set(window.start().minusSeconds(1_200));
        queue.verifyEarly(est.id(), reception, id, admission(selection), UUID.randomUUID());
        var results = race(() -> queue.earlyCall(est.id(), operator, counter, UUID.randomUUID()),
                () -> queue.callNext(est.id(), operator, counter, UUID.randomUUID()));
        assertThat(results).anySatisfy(result -> assertThat(result).isInstanceOfSatisfying(CallResult.class,
                call -> assertThat(call.outcome()).isEqualTo("EARLY_SERVICE_AVAILABLE_CAPACITY")));
        assertThat(count("SELECT COUNT(*) FROM assignment WHERE active_counter_id IS NOT NULL")).isOne();
        assertThat(count("SELECT COUNT(*) FROM claim_attempt")).isOne();
        assertThat(count("SELECT COUNT(*) FROM quota_movement WHERE kind='RELEASE'")).isOne();
    }

    @Test
    void voluntaryConversionRequiresConsentAndCreatesLinkedOrdinaryVisitWithRollbackAndReplay() {
        var selection = option("REGISTRATION", 2);
        var window = inventory.window(est, selection.sessionId(), selection.inventoryId(), selection.service());
        String owner = customer();
        UUID id = booking.book(est, owner, selection, UUID.randomUUID()).booking().id();
        var reception = principal("RECEPTIONIST");
        var operator = principal("COUNTER_OPERATOR");
        clock.set(window.start().minusSeconds(1_200));
        UUID key = UUID.randomUUID();
        assertProblem(403, () -> queue.convertEarly(est.id(), operator, id, admission(selection), true, key));
        assertProblem(400, () -> queue.convertEarly(est.id(), reception, id, admission(selection), false, key));
        auditFailure("CONVERT", () -> queue.convertEarly(est.id(), reception, id, admission(selection), true, key));
        assertThat(booking.status(est, owner, id, clock.instant()).status()).isEqualTo("CONFIRMED");
        assertThat(used(selection)).isOne();
        assertThat(count("SELECT COUNT(*) FROM ticket")).isZero();

        var receipt = queue.convertEarly(est.id(), reception, id, admission(selection), true, key);
        assertThat(receipt.delivery()).isNotNull();
        assertThat(queue.convertEarly(est.id(), reception, id, admission(selection), true, key)).isEqualTo(receipt);
        UUID ticket = receipt.ticket().ticketId();
        assertThat(count("""
                SELECT COUNT(*) FROM reservation r JOIN ticket t ON t.id=r.converted_ticket_id
                JOIN eligibility_episode e ON e.active_ticket_id=t.id WHERE r.id=? AND r.status='CANCELLED'
                  AND t.id=? AND t.preference_at IS NULL AND e.ordinary_tally=0
                """, bytes(id), bytes(ticket))).isOne();
        assertThat(count("SELECT COUNT(*) FROM claim_attempt")).isZero();
        assertThat(used(selection)).isZero();
        assertProblem(404, () -> queue.status(est.id(), owner, ticket));
        assertProblem(409, () -> queue.convertEarly(est.id(), reception, id, admission(selection), true, UUID.randomUUID()));
        clock.set(window.start());
        assertProblem(409, () -> queue.claim(est.id(), reception, id, admission(selection), UUID.randomUUID()));
    }

    @Test
    void arrivalRoutesRequireCsrfAndCurrentStaffScope() throws Exception {
        var selection = option("REGISTRATION", 2);
        var window = inventory.window(est, selection.sessionId(), selection.inventoryId(), selection.service());
        UUID id = booking.book(est, customer(), selection, UUID.randomUUID()).booking().id();
        UUID counter = counter("C2");
        var reception = principal("RECEPTIONIST");
        var operator = principal("COUNTER_OPERATOR", counter);
        String password = UUID.randomUUID().toString();
        for (var member : List.of(reception, operator)) {
            jdbc.update("UPDATE staff_account SET password_hash=? WHERE id=?", passwords.encode(password), bytes(member.id()));
        }
        clock.set(window.start().minusSeconds(1_200));
        var staffSession = signIn(reception.getUsername(), password);
        var operatorSession = signIn(operator.getUsername(), password);
        String payload = json.writeValueAsString(admission(selection));
        UUID key = UUID.randomUUID();
        String verifyRoute = "/t/citycare-diagnostics/api/v1/staff/bookings/{id}/verify-early";
        mvc.perform(post(verifyRoute, id).session(staffSession).header("Idempotency-Key", key)
                .contentType("application/json").content(payload)).andExpect(status().isForbidden());
        mvc.perform(post(verifyRoute, id).session(operatorSession).with(csrf()).header("Idempotency-Key", key)
                .contentType("application/json").content(payload)).andExpect(status().isForbidden());
        mvc.perform(post(verifyRoute, id).session(staffSession).with(csrf()).header("Idempotency-Key", key)
                .contentType("application/json").content(payload)).andExpect(status().isOk())
                .andExpect(jsonPath("$.reservationId").value(id.toString()));
        mvc.perform(post("/t/citycare-diagnostics/api/v1/staff/counters/{id}/early-call", counter).session(operatorSession).with(csrf())
                .header("Idempotency-Key", UUID.randomUUID()).contentType("application/json").content("{}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.outcome").value("EARLY_SERVICE_AVAILABLE_CAPACITY"));
    }

    private Selection sequenceFixture() {
        return arrivalFixture("SEQUENCE_BASED", 60, 0);
    }

    private Selection arrivalFixture(String mode, long minutes, long graceMinutes) {
        Instant open = DAY.atTime(14, 0).atZone(DEMO_ZONE).toInstant();
        Instant end = open.plusSeconds(minutes * 60);
        var supportUntil = java.sql.Timestamp.from(end.plusSeconds(graceMinutes * 60));
        var startAt = java.sql.Timestamp.from(open);
        var endAt = java.sql.Timestamp.from(end);
        UUID group = UUID.randomUUID();
        UUID inventoryId = UUID.randomUUID();
        jdbc.update("""
                INSERT INTO operating_session (id,est_id,business_date,zone,open_at,scheduled_end_at,grace_support_until)
                VALUES (?,?,?,?,?,?,?)
                """, bytes(ARRIVAL_FIXTURE_SESSION), bytes(est.id()), DAY, DEMO_ZONE.getId(), startAt, endAt, supportUntil);
        jdbc.update("""
                INSERT INTO session_service (id,session_id,service_id,mode,duration_minutes,est_id,arrival_window_minutes)
                SELECT ?,?,id,?,duration_minutes,est_id,? FROM service WHERE est_id=? AND code='REGISTRATION'
                """, bytes(group), bytes(ARRIVAL_FIXTURE_SESSION), mode, mode.equals("TIME_WINDOW_BASED") ? (int) Duration.between(open, end).toMinutes() : null, bytes(est.id()));
        jdbc.update("""
                INSERT INTO staffed_interval (id,session_id,counter_id,starts_at,ends_at,est_id)
                SELECT UUID_TO_BIN(UUID()),?,id,?,?,est_id FROM counter WHERE est_id=?
                """, bytes(ARRIVAL_FIXTURE_SESSION), startAt, supportUntil, bytes(est.id()));
        jdbc.update("""
                INSERT INTO booking_inventory (id,session_service_id,slot_start,slot_end,booking_cutoff,claim_deadline,unit_cap,est_id)
                VALUES (?,?,?,?,?,?,?,?)
                """, bytes(inventoryId), bytes(group), startAt, endAt, java.sql.Timestamp.from(open.minusSeconds(600)), supportUntil, 6, bytes(est.id()));
        return new Selection(ARRIVAL_FIXTURE_SESSION, inventoryId, "REGISTRATION", DAY);
    }

    @Test
    void claimRacesWithCancellationAndExpiry() throws Exception {
        var selected = option("REGISTRATION", 0);
        String owner = customer();
        UUID booked = booking.book(est, owner, selected, UUID.randomUUID()).booking().id();
        var window = inventory.window(est, selected.sessionId(), selected.inventoryId(), selected.service());
        StaffPrincipal reception = principal("RECEPTIONIST");
        StaffPrincipal supervisor = principal("SUPERVISOR");
        clock.set(window.start());
        assertProblem(403, () -> queue.claim(est.id(), supervisor, booked, admission(selected), UUID.randomUUID()));
        var results = race(() -> queue.claim(est.id(), reception, booked, admission(selected), UUID.randomUUID()),
                () -> booking.cancel(est, owner, null, booked, CancellationReason.CUSTOMER_REQUEST, UUID.randomUUID()));
        assertThat(results).filteredOn(result -> result instanceof TicketReceipt || result instanceof Receipt).hasSize(1);
        String result = booking.status(est, owner, booked, clock.instant()).status();
        if (result.equals("CANCELLED")) {
            assertProblem(409, () -> queue.claim(est.id(), reception, booked, admission(selected), UUID.randomUUID()));
            assertThat(used(selected)).isZero();
        } else {
            assertThat(result).isEqualTo("CLAIMED");
            assertThat(used(selected)).isOne();
        }

        Selection second = option("REGISTRATION", 2);
        UUID secondId = booking.book(est, customer(), second, UUID.randomUUID()).booking().id();
        Instant deadline = inventory.window(est, second.sessionId(), second.inventoryId(), second.service()).deadline();
        clock.set(deadline);
        var expiry = race(() -> queue.claim(est.id(), reception, secondId, admission(second), UUID.randomUUID()),
                () -> { booking.reconcile(est, secondId); return "RECONCILED"; });
        assertThat(expiry).containsExactly("RESERVATION_EXPIRED", "RECONCILED");
        assertThat(count("SELECT COUNT(*) FROM claim_attempt WHERE reservation_id=?", bytes(secondId))).isZero();
        assertThat(used(second)).isZero();
    }

    @Test
    void walkInScopesAdmissionTokensAndPrivateView() throws Exception {
        Selection selected = option("REGISTRATION", 0);
        var window = inventory.window(est, selected.sessionId(), selected.inventoryId(), selected.service());
        clock.set(window.start());
        StaffPrincipal reception = principal("RECEPTIONIST");
        Admission input = admission(selected);
        UUID key = UUID.randomUUID();
        assertProblem(404, () -> queue.walk(est.id(), reception,
                new Admission(UUID.randomUUID(), input.serviceCode(), DAY, true), key));
        assertProblem(404, () -> queue.walk(est.id(), reception,
                new Admission(input.sessionId(), "UNKNOWN", DAY, true), key));
        assertProblem(403, () -> queue.walk(est.id(), principal("ADMINISTRATOR"), input, key));
        var results = race(() -> queue.walk(est.id(), reception, input, key),
                () -> queue.walk(est.id(), reception, input, key));
        assertThat(results.getFirst()).isInstanceOf(TicketReceipt.class).isEqualTo(results.getLast());
        TicketReceipt first = (TicketReceipt) results.getFirst();
        assertThat(count("SELECT COUNT(*) FROM ticket")).isOne();
        assertProblem(409, () -> queue.walk(est.id(), reception,
                admission(option("COLLECTION", 0)), key));
        String viewer = customer();
        String secret = first.delivery().grants().getFirst().secret();
        booking.exchange(est, viewer, secret, Scope.VIEW);
        assertThat(queue.status(est.id(), viewer, first.ticket().ticketId())).isEqualTo(first.ticket());
        assertProblem(404, () -> booking.exchange(est, viewer, secret, Scope.MANAGE));
        assertProblem(404, () -> queue.status(est.id(), customer(), first.ticket().ticketId()));
        var concurrent = race(() -> queue.walk(est.id(), reception, input, UUID.randomUUID()),
                () -> queue.walk(est.id(), reception, input, UUID.randomUUID()));
        assertThat(concurrent.stream().map(TicketReceipt.class::cast).map(TicketReceipt::ticket)
                .map(QueueService.TicketStatus::displayNumber)).doesNotHaveDuplicates();
        assertThat(count("SELECT COUNT(DISTINCT queue_seq) FROM ticket")).isEqualTo(3);
        assertThat(count("SELECT COUNT(DISTINCT episode_seq) FROM eligibility_episode")).isEqualTo(3);
        assertThat(used(selected)).isZero();
        Instant end = jdbc.queryForObject("SELECT scheduled_end_at FROM operating_session WHERE id=?",
                java.sql.Timestamp.class, bytes(input.sessionId())).toInstant();
        clock.set(end);
        assertProblem(409, () -> queue.walk(est.id(), reception, input, UUID.randomUUID()));
    }

    @Test
    void callsRespectCompatibilityAndCounterOccupancyConcurrently() throws Exception {
        Selection registration = option("REGISTRATION", 0);
        clock.set(inventory.window(est, registration.sessionId(), registration.inventoryId(), registration.service()).start());
        fifo();
        UUID c1 = counter("C1");
        UUID c2 = counter("C2");
        StaffPrincipal reception = principal("RECEPTIONIST", c1, c2);
        StaffPrincipal operator = principal("COUNTER_OPERATOR", c1);
        var older = queue.walk(est.id(), reception, admission(option("COLLECTION", 0)), UUID.randomUUID());
        var younger = queue.walk(est.id(), reception, admission(registration), UUID.randomUUID());
        assertProblem(403, () -> queue.callNext(est.id(), operator, c2, UUID.randomUUID()));
        assertProblem(403, () -> queue.callNext(est.id(), principal("SUPERVISOR", c1), c1, UUID.randomUUID()));
        UUID key = UUID.randomUUID();
        var sameCounter = race(() -> queue.callNext(est.id(), reception, c2, key),
                () -> queue.callNext(est.id(), reception, c2, UUID.randomUUID()));
        assertThat(sameCounter).contains("COUNTER_NOT_IDLE");
        assertThat(sameCounter).filteredOn(CallResult.class::isInstance).singleElement().satisfies(result ->
                assertThat(((CallResult) result).assignment().ticketId()).isEqualTo(younger.ticket().ticketId()));
        var waiting = queue.callNext(est.id(), operator, c1, UUID.randomUUID()).assignment();
        assertThat(waiting.ticketId()).isEqualTo(older.ticket().ticketId());
        assertProblem(409, () -> queue.callNext(est.id(), operator, c1, UUID.randomUUID()));
        assertProblem(403, () -> queue.start(est.id(), reception, waiting.assignmentId(), ExpectedState.CALLED, UUID.randomUUID()));
        queue.start(est.id(), operator, waiting.assignmentId(), ExpectedState.CALLED, UUID.randomUUID());
        queue.complete(est.id(), operator, waiting.assignmentId(), ExpectedState.IN_SERVICE, UUID.randomUUID());
        var empty = queue.callNext(est.id(), operator, c1, UUID.randomUUID());
        assertThat(empty).isEqualTo(new CallResult("NO_ELIGIBLE_CUSTOMER", null));
        jdbc.update("UPDATE counter SET operational_state='PAUSED' WHERE id=?", bytes(c1));
        assertProblem(409, () -> queue.callNext(est.id(), operator, c1, UUID.randomUUID()));
    }

    @Test
    void competingCountersAndTimeoutPreserveClaimAndReleaseOccupancy() throws Exception {
        Selection selected = option("REGISTRATION", 0);
        var window = inventory.window(est, selected.sessionId(), selected.inventoryId(), selected.service());
        UUID reservation = booking.book(est, customer(), selected, UUID.randomUUID()).booking().id();
        clock.set(window.start());
        fifo();
        UUID c1 = counter("C1");
        UUID c2 = counter("C2");
        StaffPrincipal reception = principal("RECEPTIONIST", c1, c2);
        StaffPrincipal operator = principal("COUNTER_OPERATOR", c1, c2);
        var claimed = queue.claim(est.id(), reception, reservation, admission(selected), UUID.randomUUID());
        List<Object> calls = race(() -> queue.callNext(est.id(), operator, c1, UUID.randomUUID()),
                () -> queue.callNext(est.id(), operator, c2, UUID.randomUUID()));
        assertThat(calls).contains(new CallResult("NO_ELIGIBLE_CUSTOMER", null));
        var call = calls.stream().map(CallResult.class::cast).map(CallResult::assignment)
                .filter(java.util.Objects::nonNull).findFirst().orElseThrow();
        assertThat(call.ticketId()).isEqualTo(claimed.ticket().ticketId());
        queue.reconcile(est.id(), call.assignmentId());
        assertThat(count("SELECT COUNT(*) FROM assignment WHERE status='MISSED'")).isZero();

        clock.set(call.startBefore());
        var timeout = race(() -> queue.start(est.id(), operator, call.assignmentId(), ExpectedState.CALLED, UUID.randomUUID()),
                () -> { queue.reconcile(est.id(), call.assignmentId()); return "RECONCILED"; });
        assertThat(timeout).containsExactly("INVALID_STATE_TRANSITION", "RECONCILED");
        race(() -> { queue.reconcile(est.id(), call.assignmentId()); return true; },
                () -> { queue.reconcile(est.id(), call.assignmentId()); return true; });
        assertThat(count("SELECT COUNT(*) FROM assignment WHERE status='MISSED' AND active_counter_id IS NULL")).isOne();
        assertThat(count("SELECT COUNT(*) FROM ticket WHERE status='SKIPPED' AND id=?", bytes(call.ticketId()))).isOne();
        assertThat(count("SELECT COUNT(*) FROM reservation WHERE status='CLAIMED' AND id=?", bytes(reservation))).isOne();
        assertThat(count("SELECT COUNT(*) FROM business_audit WHERE action='MISS' AND actor_kind='SYSTEM'")).isOne();
        assertThat(used(selected)).isOne();
        assertThat(queue.callNext(est.id(), operator, call.counterId(), UUID.randomUUID()).assignment()).isNull();
    }

    @Test
    void verifiedMissedReturnRetainsClaimAndTokenThenConsumesExactlyOnePreference() {
        var selection = option("REGISTRATION", 0);
        var window = inventory.window(est, selection.sessionId(), selection.inventoryId(), selection.service());
        String owner = customer();
        UUID bookingId = booking.book(est, owner, selection, UUID.randomUUID()).booking().id();
        UUID counter = counter("C1");
        var reception = principal("RECEPTIONIST");
        var operator = principal("COUNTER_OPERATOR", counter);
        clock.set(window.start());
        var claimed = queue.claim(est.id(), reception, bookingId, admission(selection), UUID.randomUUID()).ticket();
        UUID ticket = claimed.ticketId();
        var first = queue.callNext(est.id(), operator, counter, UUID.randomUUID()).assignment();
        var oldAge = episodeSequence(ticket);
        for (int i = 0; i < 3; i++) {
            walkTicket(reception, selection);
        }
        clock.set(first.startBefore().minusNanos(1_000));
        queue.reconcile(est.id(), first.assignmentId());
        assertProblem(409, () -> queue.returnTicket(est.id(), reception, ticket, true, UUID.randomUUID()));
        clock.set(first.startBefore());
        assertProblem(409, () -> queue.start(est.id(), operator, first.assignmentId(), ExpectedState.CALLED, UUID.randomUUID()));
        queue.reconcile(est.id(), first.assignmentId());
        queue.reconcile(est.id(), first.assignmentId());
        assertProblem(403, () -> queue.returnTicket(est.id(), operator, ticket, true, UUID.randomUUID()));
        assertProblem(400, () -> queue.returnTicket(est.id(), reception, ticket, false, UUID.randomUUID()));
        UUID key = UUID.randomUUID();
        var returned = queue.returnTicket(est.id(), reception, ticket, true, key);
        assertThat(queue.returnTicket(est.id(), reception, ticket, true, key)).isEqualTo(returned);
        assertThat(returned.displayNumber()).isEqualTo(claimed.displayNumber());
        assertThat(episodeSequence(ticket)).isGreaterThan(oldAge);
        assertThat(booking.status(est, owner, bookingId, clock.instant()).status()).isEqualTo("CLAIMED");

        for (int progress = 1; progress <= 2; progress++) {
            var ordinary = queue.callNext(est.id(), operator, counter, UUID.randomUUID());
            assertThat(ordinary.outcome()).isEqualTo("FIFO_ORDER");
            assertRecovery("REGISTRATION", progress, 0, true, false);
            finishCall(operator, ordinary.assignment());
        }
        var recovery = queue.callNext(est.id(), operator, counter, UUID.randomUUID());
        assertThat(recovery.outcome()).isEqualTo("MISSED_TURN_RECOVERY");
        assertThat(recovery.assignment().ticketId()).isEqualTo(ticket);
        assertThat(count("SELECT COUNT(*) FROM dispatch_record WHERE preferential_recovery AND ticket_id=?", bytes(ticket))).isOne();
        assertThat(count("SELECT COUNT(*) FROM bypass_event")).isOne();
        clock.set(recovery.assignment().startBefore());
        queue.reconcile(est.id(), recovery.assignment().assignmentId());
        queue.returnTicket(est.id(), reception, ticket, true, UUID.randomUUID());
        assertThat(count("SELECT COUNT(*) FROM ticket WHERE id=? AND missed_preference_used AND recovery_kind IS NULL",
                bytes(ticket))).isOne();
        var older = queue.callNext(est.id(), operator, counter, UUID.randomUUID());
        assertThat(older.assignment().ticketId()).isNotEqualTo(ticket);
        finishCall(operator, older.assignment());
        var backInLine = queue.callNext(est.id(), operator, counter, UUID.randomUUID());
        assertThat(backInLine.outcome()).isEqualTo("FIFO_ORDER");
        assertThat(backInLine.assignment().ticketId()).isEqualTo(ticket);
        finishCall(operator, backInLine.assignment());
        assertThat(booking.status(est, owner, bookingId, clock.instant()).status()).isEqualTo("FULFILLED");
        assertThat(used(selection)).isOne();
    }

    @Test
    void missedEarlyClaimKeepsItsOriginalWindowPreferenceAndReleasedQuota() {
        var selection = option("REGISTRATION", 2);
        var window = inventory.window(est, selection.sessionId(), selection.inventoryId(), selection.service());
        String owner = customer();
        UUID id = booking.book(est, owner, selection, UUID.randomUUID()).booking().id();
        var reception = principal("RECEPTIONIST");
        UUID counter = counter("C1");
        var operator = principal("COUNTER_OPERATOR", counter);
        clock.set(window.start().minusSeconds(1_200));
        queue.verifyEarly(est.id(), reception, id, admission(selection), UUID.randomUUID());
        var early = queue.earlyCall(est.id(), operator, counter, UUID.randomUUID()).assignment();
        clock.set(early.startBefore());
        queue.reconcile(est.id(), early.assignmentId());
        assertThat(queue.returnTicket(est.id(), reception, early.ticketId(), true, UUID.randomUUID()).displayNumber())
                .isEqualTo(early.displayNumber());
        clock.set(window.start());
        var call = queue.callNext(est.id(), operator, counter, UUID.randomUUID());
        assertThat(call.outcome()).isEqualTo("RESERVATION_PREFERENCE");
        assertThat(call.assignment().ticketId()).isEqualTo(early.ticketId());
        assertThat(count("SELECT COUNT(*) FROM ticket WHERE id=? AND NOT missed_preference_used",
                bytes(early.ticketId()))).isOne();
        finishCall(operator, call.assignment());
        assertThat(booking.status(est, owner, id, clock.instant()).status()).isEqualTo("FULFILLED");
        assertThat(used(selection)).isZero();
        assertThat(count("SELECT COUNT(*) FROM quota_movement WHERE kind='RELEASE' AND reservation_id=?", bytes(id))).isOne();
    }

    @Test
    void lateAdmissionUsesExclusiveCutoffsAndAtomicExpiryAndCannotRepeat() {
        var select = option("REGISTRATION", 0);
        var window = inventory.window(est, select.sessionId(), select.inventoryId(), select.service());
        String owner = customer();
        UUID late = booking.book(est, owner, select, UUID.randomUUID()).booking().id();
        UUID tooLate = booking.book(est, customer(), select, UUID.randomUUID()).booking().id();
        var reception = principal("RECEPTIONIST");
        var operator = principal("COUNTER_OPERATOR");
        UUID key = UUID.randomUUID();
        clock.set(window.deadline().minusNanos(1_000));
        assertProblem(409, () -> queue.admitLate(est.id(), reception, late, admission(select), key));
        clock.set(window.deadline());
        assertProblem(403, () -> queue.admitLate(est.id(), operator, late, admission(select), key));
        auditFailure("LATE", () -> queue.admitLate(est.id(), reception, late, admission(select), key));
        assertThat(used(select)).isEqualTo(2);
        assertThat(count("SELECT COUNT(*) FROM reservation WHERE id=? AND status='CONFIRMED'", bytes(late))).isOne();
        assertThat(count("SELECT COUNT(*) FROM missed_visit_recovery")).isZero();
        var receipt = queue.admitLate(est.id(), reception, late, admission(select), key);
        assertThat(queue.admitLate(est.id(), reception, late, admission(select), key)).isEqualTo(receipt);
        assertThat(queue.status(est.id(), owner, receipt.ticket().ticketId())).isEqualTo(receipt.ticket());
        assertProblem(404, () -> queue.status(est.id(), customer(), receipt.ticket().ticketId()));
        assertProblem(409, () -> queue.admitLate(est.id(), reception, late, admission(select), UUID.randomUUID()));
        assertProblem(409, () -> queue.claim(est.id(), reception, late, admission(select), UUID.randomUUID()));
        assertThat(booking.status(est, owner, late, clock.instant()).status()).isEqualTo("EXPIRED");
        assertThat(count("SELECT COUNT(*) FROM quota_movement WHERE reservation_id=? AND kind='RELEASE'", bytes(late))).isOne();
        assertThat(count("SELECT COUNT(*) FROM ticket WHERE id=? AND preference_at IS NULL", bytes(receipt.ticket().ticketId())))
                .isOne();
        clock.set(window.deadline().plusSeconds(3600));
        assertProblem(409, () -> queue.admitLate(est.id(), reception, tooLate, admission(select), UUID.randomUUID()));
        jdbc.update("UPDATE operating_session SET late_recovery_cutoff_at=? WHERE id=?",
                java.sql.Timestamp.from(window.deadline().plusSeconds(60)), bytes(select.sessionId()));
        try {
            clock.set(window.deadline().plusSeconds(60));
            assertProblem(409, () -> queue.admitLate(est.id(), reception, tooLate, admission(select), UUID.randomUUID()));
        } finally {
            jdbc.update("UPDATE operating_session SET late_recovery_cutoff_at=NULL WHERE id=?", bytes(select.sessionId()));
        }
    }

    @Test
    void concurrentLateAdmissionAndCallHaveOneVisitAndNoRestoredQuota() throws Exception {
        var select = option("REGISTRATION", 0);
        var window = inventory.window(est, select.sessionId(), select.inventoryId(), select.service());
        UUID id = booking.book(est, customer(), select, UUID.randomUUID()).booking().id();
        UUID concurrentId = booking.book(est, customer(), select, UUID.randomUUID()).booking().id();
        var first = principal("RECEPTIONIST");
        var second = principal("RECEPTIONIST");
        UUID counter = counter("C1");
        var operator = principal("COUNTER_OPERATOR", counter);
        clock.set(window.deadline());
        var admissions = race(() -> queue.admitLate(est.id(), first, id, admission(select), UUID.randomUUID()),
                () -> queue.admitLate(est.id(), second, id, admission(select), UUID.randomUUID()));
        assertThat(admissions).contains("INVALID_STATE_TRANSITION");
        assertThat(admissions.stream().filter(TicketReceipt.class::isInstance)).hasSize(1);
        assertThat(count("SELECT COUNT(*) FROM missed_visit_recovery")).isOne();
        assertThat(used(select)).isOne();

        var calls = race(() -> queue.callNext(est.id(), operator, counter, UUID.randomUUID()),
                () -> queue.admitLate(est.id(), second, id, admission(select), UUID.randomUUID()));
        assertThat(calls).contains("INVALID_STATE_TRANSITION");
        var called = (CallResult) calls.getFirst();
        assertThat(called.outcome()).isEqualTo("LATE_ARRIVAL_RECOVERY");
        assertThat(count("SELECT COUNT(*) FROM assignment WHERE active_ticket_id IS NOT NULL")).isOne();
        assertThat(count("SELECT COUNT(*) FROM bypass_event")).isZero();
        finishCall(operator, called.assignment());
        assertThat(count("SELECT COUNT(*) FROM missed_visit_recovery WHERE late_completed AND active_recovery_ticket_id IS NULL"))
                .isOne();
        assertThat(count("SELECT COUNT(*) FROM reservation WHERE id=? AND status='EXPIRED'", bytes(id))).isOne();
        assertThat(used(select)).isOne();

        var concurrent = race(() -> queue.callNext(est.id(), operator, counter, UUID.randomUUID()),
                () -> queue.admitLate(est.id(), first, concurrentId, admission(select), UUID.randomUUID()));
        var bookedDuringCall = (TicketReceipt) concurrent.getLast();
        var callDuringAdmission = (CallResult) concurrent.getFirst();
        if (callDuringAdmission.assignment() == null) {
            assertThat(callDuringAdmission.outcome()).isEqualTo("NO_ELIGIBLE_CUSTOMER");
            callDuringAdmission = queue.callNext(est.id(), operator, counter, UUID.randomUUID());
        }
        assertThat(callDuringAdmission.assignment().ticketId()).isEqualTo(bookedDuringCall.ticket().ticketId());
        assertThat(count("SELECT COUNT(*) FROM assignment WHERE active_counter_id IS NOT NULL")).isOne();
        assertThat(count("SELECT COUNT(*) FROM missed_visit_recovery")).isEqualTo(2);
        assertThat(used(select)).isZero();
    }

    @Test
    void coordinatedRecoverySharesGateRespectsServiceIsolationAndRollsBackEveryEffect() {
        var registration = option("REGISTRATION", 0);
        var collection = option("COLLECTION", 0);
        var window = inventory.window(est, registration.sessionId(), registration.inventoryId(), registration.service());
        UUID booked = booking.book(est, customer(), registration, UUID.randomUUID()).booking().id();
        var reception = principal("RECEPTIONIST");
        var supervisor = principal("SUPERVISOR");
        UUID c1 = counter("C1");
        UUID c2 = counter("C2");
        var operator = principal("COUNTER_OPERATOR", c1, c2);
        clock.set(window.deadline().minusSeconds(100));
        UUID missed = walkTicket(reception, registration);
        var original = queue.callNext(est.id(), operator, c2, UUID.randomUUID());
        clock.set(window.deadline());
        UUID late = queue.admitLate(est.id(), reception, booked, admission(registration), UUID.randomUUID()).ticket().ticketId();

        // Collection's strictly older ordinary ticket can only be served by the flexible counter.
        walkTicket(reception, collection);
        finishCall(operator, queue.callNext(est.id(), operator, c1, UUID.randomUUID()).assignment());
        assertThat(count("""
                SELECT COUNT(*) FROM recovery_state r JOIN service s ON s.id=r.service_id
                WHERE s.code='REGISTRATION' AND r.late_progress>0
                """)).isZero();
        for (int i = 1; i <= 3; i++) {
            UUID ordinary = walkTicket(reception, registration);
            var call = queue.callNext(est.id(), operator, c1, UUID.randomUUID());
            assertThat(call.assignment().ticketId()).isEqualTo(ordinary);
            finishCall(operator, call.assignment());
            assertRecovery("REGISTRATION", 0, i, true, false);
        }
        clock.set(original.assignment().startBefore());
        queue.reconcile(est.id(), original.assignment().assignmentId());
        queue.returnTicket(est.id(), reception, missed, true, UUID.randomUUID());
        UUID protectedOrdinary = walkTicket(reception, registration);
        clock.set(clock.instant().plusSeconds(1));
        for (int i = 0; i < 2; i++) {
            grantPriority(supervisor, walkTicket(reception, registration));
            var preferred = queue.callNext(est.id(), operator, c1, UUID.randomUUID());
            assertThat(preferred.outcome()).isEqualTo("VERIFIED_PRIORITY");
            finishCall(operator, preferred.assignment());
            assertRecovery("REGISTRATION", 0, 3, true, false);
        }
        var protection = queue.callNext(est.id(), operator, c1, UUID.randomUUID());
        assertThat(protection.outcome()).isEqualTo("FAIRNESS_PROTECTION");
        assertThat(protection.assignment().ticketId()).isEqualTo(protectedOrdinary);
        finishCall(operator, protection.assignment());
        assertRecovery("REGISTRATION", 1, 4, true, false);
        UUID countedOrdinary = walkTicket(reception, registration);
        var next = queue.callNext(est.id(), operator, c1, UUID.randomUUID());
        assertThat(next.assignment().ticketId()).isEqualTo(countedOrdinary);
        finishCall(operator, next.assignment());
        assertRecovery("REGISTRATION", 2, 5, true, false);
        UUID ordinary = walkTicket(reception, registration);
        UUID key = UUID.randomUUID();
        var counters = List.of(c1, c2);
        jdbc.execute("""
                ALTER TABLE business_audit ADD CONSTRAINT test_reject_recovery_step
                CHECK (action <> 'COORDINATE' OR reason <> 'FIFO_ORDER')
                """);
        try {
            assertThatThrownBy(() -> queue.coordinate(est.id(), supervisor, counters, key))
                    .isInstanceOf(org.springframework.dao.DataAccessException.class);
        } finally {
            jdbc.execute("ALTER TABLE business_audit DROP CHECK test_reject_recovery_step");
        }
        assertRecovery("REGISTRATION", 2, 5, true, false);
        assertThat(count("SELECT COUNT(*) FROM assignment WHERE active_counter_id IS NOT NULL")).isZero();
        assertThat(count("SELECT COUNT(*) FROM operation_outcome WHERE operation='COORDINATE'")).isZero();

        var coordinated = queue.coordinate(est.id(), supervisor, counters, key);
        assertThat(coordinated).extracting(CoordinatedCall::outcome)
                .containsExactly("LATE_ARRIVAL_RECOVERY", "FIFO_ORDER");
        assertThat(coordinated).extracting(call -> call.assignment().ticketId()).containsExactly(late, ordinary);
        assertRecovery("REGISTRATION", 2, 0, true, false);
        assertThat(queue.coordinate(est.id(), supervisor, counters.reversed(), key)).isEqualTo(coordinated);
        assertRecovery("REGISTRATION", 2, 0, true, false);
        finishCall(operator, coordinated.getLast().assignment());
        var last = queue.callNext(est.id(), operator, c1, UUID.randomUUID());
        assertThat(last.outcome()).isEqualTo("MISSED_TURN_RECOVERY");
        assertThat(last.assignment().ticketId()).isEqualTo(missed);
        assertRecovery("REGISTRATION", 0, 0, true, false);
        assertThat(count("SELECT COUNT(*) FROM dispatch_record WHERE preferential_recovery")).isEqualTo(2);
    }

    @Test
    void voluntaryAbsenceResetsUnusedProgressUnlessTheServiceIsFrozen() {
        var select = option("REGISTRATION", 0);
        var window = inventory.window(est, select.sessionId(), select.inventoryId(), select.service());
        UUID id = booking.book(est, customer(), select, UUID.randomUUID()).booking().id();
        var reception = principal("RECEPTIONIST");
        UUID counter = counter("C1");
        var operator = principal("COUNTER_OPERATOR", counter);
        clock.set(window.deadline());
        UUID late = queue.admitLate(est.id(), reception, id, admission(select), UUID.randomUUID()).ticket().ticketId();
        walkTicket(reception, select);
        finishCall(operator, queue.callNext(est.id(), operator, counter, UUID.randomUUID()).assignment());
        assertRecovery("REGISTRATION", 0, 1, true, false);

        queue.markAbsent(est.id(), reception, late, true, UUID.randomUUID());
        assertRecovery("REGISTRATION", 0, 0, true, false);
        walkTicket(reception, select);
        finishCall(operator, queue.callNext(est.id(), operator, counter, UUID.randomUUID()).assignment());
        assertRecovery("REGISTRATION", 0, 0, true, false);
        queue.returnTicket(est.id(), reception, late, true, UUID.randomUUID());
        walkTicket(reception, select);
        finishCall(operator, queue.callNext(est.id(), operator, counter, UUID.randomUUID()).assignment());
        assertRecovery("REGISTRATION", 0, 1, true, false);
        jdbc.update("UPDATE counter SET operational_state='PAUSED'");
        try {
            queue.markAbsent(est.id(), reception, late, true, UUID.randomUUID());
            queue.returnTicket(est.id(), reception, late, true, UUID.randomUUID());
            assertRecovery("REGISTRATION", 0, 1, true, true);
            assertProblem(409, () -> queue.callNext(est.id(), operator, counter, UUID.randomUUID()));
        } finally {
            jdbc.update("UPDATE counter SET operational_state='OPEN'");
        jdbc.update("UPDATE operating_session SET phase='SCHEDULED',finalized_at=NULL,reconciliation_hold=FALSE,ordinary_cutoff_at=NULL");
        }
        var spare = queue.callNext(est.id(), operator, counter, UUID.randomUUID());
        assertThat(spare.outcome()).isEqualTo("LATE_ARRIVAL_RECOVERY");
        assertThat(spare.assignment().ticketId()).isEqualTo(late);
        assertThat(count("SELECT COUNT(*) FROM dispatch_record WHERE preferential_recovery")).isZero();
        assertRecovery("REGISTRATION", 0, 0, true, false);
    }

    @Test
    void sequenceLateRecoveryReusesItsDisplayAndLinksPrivateStatusAfterExpiry() throws Exception {
        var selection = sequenceFixture();
        var window = inventory.window(est, selection.sessionId(), selection.inventoryId(), selection.service());
        String owner = customer();
        var bookingReceipt = booking.book(est, owner, selection, UUID.randomUUID()).booking();
        var reception = principal("RECEPTIONIST");
        clock.set(window.deadline());
        mvc.perform(get("/t/citycare-diagnostics/api/v1/bookings/{id}", bookingReceipt.id()).cookie(new Cookie("QN_CUSTOMER", owner)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.lateArrivalWindowOpen").value(true));
        var late = queue.admitLate(est.id(), reception, bookingReceipt.id(), admission(selection), UUID.randomUUID()).ticket();
        assertThat(late.displayNumber()).isEqualTo(bookingReceipt.displayNumber());
        assertThat(used(selection)).isZero();
        mvc.perform(get("/t/citycare-diagnostics/api/v1/bookings/{id}", bookingReceipt.id()).cookie(new Cookie("QN_CUSTOMER", owner)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("EXPIRED"))
                .andExpect(jsonPath("$.ticketId").value(late.ticketId().toString()))
                .andExpect(jsonPath("$.ticket.status").value("WAITING"))
                .andExpect(jsonPath("$.lateArrivalWindowOpen").value(false));
    }

    @Test
    void sameServiceOrdinaryDispatchAcrossAnotherSessionAdvancesDrainingRecoveryDemand() {
        var later = sequenceFixture();
        var earlier = option("REGISTRATION", 0);
        var earlyWindow = inventory.window(est, earlier.sessionId(), earlier.inventoryId(), earlier.service());
        var laterWindow = inventory.window(est, later.sessionId(), later.inventoryId(), later.service());
        UUID id = booking.book(est, customer(), earlier, UUID.randomUUID()).booking().id();
        var reception = principal("RECEPTIONIST");
        UUID c1 = counter("C1");
        var operator = principal("COUNTER_OPERATOR", c1);
        clock.set(earlyWindow.deadline());
        UUID late = queue.admitLate(est.id(), reception, id, admission(earlier), UUID.randomUUID()).ticket().ticketId();
        clock.set(laterWindow.start());
        UUID ordinary = walkTicket(reception, later);
        var call = queue.callNext(est.id(), operator, c1, UUID.randomUUID());
        assertThat(call.assignment().ticketId()).isEqualTo(ordinary);
        assertRecovery("REGISTRATION", 0, 1, true, false);
        finishCall(operator, call.assignment());
        assertThat(queue.callNext(est.id(), operator, c1, UUID.randomUUID()).assignment().ticketId()).isEqualTo(late);
    }

    @Test
    void recoveryHttpUsesReceptionCsrfAndFifoPreservesOrdinaryOrder() throws Exception {
        var select = option("REGISTRATION", 0);
        var window = inventory.window(est, select.sessionId(), select.inventoryId(), select.service());
        UUID id = booking.book(est, customer(), select, UUID.randomUUID()).booking().id();
        var reception = principal("RECEPTIONIST");
        UUID counter = counter("C1");
        var operator = principal("COUNTER_OPERATOR", counter);
        String password = UUID.randomUUID().toString();
        for (var member : List.of(reception, operator)) {
            jdbc.update("UPDATE staff_account SET password_hash=? WHERE id=?", passwords.encode(password), bytes(member.id()));
        }
        clock.set(window.deadline());
        var staffSession = signIn(reception.getUsername(), password);
        var operatorSession = signIn(operator.getUsername(), password);
        var lateRoute = "/t/citycare-diagnostics/api/v1/staff/bookings/{id}/admit-late";
        String body = json.writeValueAsString(admission(select));
        mvc.perform(post(lateRoute, id).session(staffSession).header("Idempotency-Key", UUID.randomUUID())
                .contentType("application/json").content(body)).andExpect(status().isForbidden());
        mvc.perform(post(lateRoute, id).session(operatorSession).with(csrf()).header("Idempotency-Key", UUID.randomUUID())
                .contentType("application/json").content(body)).andExpect(status().isForbidden());
        var result = mvc.perform(post(lateRoute, id).session(staffSession).with(csrf()).header("Idempotency-Key", UUID.randomUUID())
                .contentType("application/json").content(body)).andExpect(status().isCreated()).andReturn();
        UUID late = UUID.fromString(json.readTree(result.getResponse().getContentAsString()).get("ticketId").asText());
        fifo();
        UUID ordinary = walkTicket(reception, select);
        var first = queue.callNext(est.id(), operator, counter, UUID.randomUUID());
        assertThat(first.outcome()).isEqualTo("FIFO_ORDER");
        assertThat(first.assignment().ticketId()).isEqualTo(late);
        var absenceRoute = "/t/citycare-diagnostics/api/v1/staff/tickets/{id}/absence";
        mvc.perform(post(absenceRoute, ordinary).session(staffSession).header("Idempotency-Key", UUID.randomUUID())
                .contentType("application/json").content("{\"verified\":true}")).andExpect(status().isForbidden());
        mvc.perform(post(absenceRoute, ordinary).session(staffSession).header("Idempotency-Key", UUID.randomUUID()).with(csrf())
                .contentType("application/json").content("{\"verified\":true}")).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ABSENT"));
        mvc.perform(post("/t/citycare-diagnostics/api/v1/staff/tickets/{id}/return", ordinary).session(staffSession)
                .header("Idempotency-Key", UUID.randomUUID()).with(csrf())
                .contentType("application/json").content("{\"verified\":true}")).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("WAITING"));
        assertThat(count("SELECT COUNT(*) FROM ticket WHERE id=? AND recovery_kind IS NULL", bytes(ordinary))).isOne();
        assertThat(count("SELECT COUNT(*) FROM dispatch_record WHERE preferential_recovery")).isZero();
    }

    private long episodeSequence(UUID ticket) {
        return jdbc.queryForObject("SELECT episode_seq FROM eligibility_episode WHERE active_ticket_id=?",
                Long.class, bytes(ticket));
    }

    private void assertRecovery(String service, int missed, int late, boolean gate, boolean frozen) {
        var state = jdbc.queryForObject("""
                SELECT r.missed_progress,r.late_progress,r.gate_open,r.frozen FROM recovery_state r
                JOIN service s ON s.id=r.service_id WHERE r.est_id=? AND s.code=?
                """, (rs, row) -> new io.queuenexus.policy.Recovery.State(rs.getInt(1), rs.getInt(2),
                rs.getBoolean(3), rs.getBoolean(4)), bytes(est.id()), service);
        assertThat(state).isEqualTo(new io.queuenexus.policy.Recovery.State(missed, late, gate, frozen));
    }

    @Test
    void lastVoluntaryAbsenceResetsCategoryCreditsButOnlyGenuineEndReopensTheGate() {
        var selection = option("REGISTRATION", 0);
        var window = inventory.window(est, selection.sessionId(), selection.inventoryId(), selection.service());
        UUID firstReservation = booking.book(est, customer(), selection, UUID.randomUUID()).booking().id();
        UUID secondReservation = booking.book(est, customer(), selection, UUID.randomUUID()).booking().id();
        var reception = principal("RECEPTIONIST");
        UUID counter = counter("C1");
        var operator = principal("COUNTER_OPERATOR", counter);
        clock.set(window.deadline().minusSeconds(130));
        UUID missed = walkTicket(reception, selection);
        var first = queue.callNext(est.id(), operator, counter, UUID.randomUUID()).assignment();
        clock.set(first.startBefore());
        queue.reconcile(est.id(), first.assignmentId());
        queue.returnTicket(est.id(), reception, missed, true, UUID.randomUUID());
        clock.set(window.deadline());
        UUID firstLate = queue.admitLate(est.id(), reception, firstReservation, admission(selection), UUID.randomUUID())
                .ticket().ticketId();
        UUID secondLate = queue.admitLate(est.id(), reception, secondReservation, admission(selection), UUID.randomUUID())
                .ticket().ticketId();
        walkTicket(reception, selection);
        finishCall(operator, queue.callNext(est.id(), operator, counter, UUID.randomUUID()).assignment());
        assertRecovery("REGISTRATION", 1, 1, true, false);
        var spare = queue.callNext(est.id(), operator, counter, UUID.randomUUID());
        assertThat(spare.assignment().ticketId()).isEqualTo(missed);
        assertThat(spare.outcome()).isEqualTo("MISSED_TURN_RECOVERY");
        finishCall(operator, spare.assignment());
        assertRecovery("REGISTRATION", 0, 1, false, false);
        queue.markAbsent(est.id(), reception, firstLate, true, UUID.randomUUID());
        assertRecovery("REGISTRATION", 0, 1, false, false);
        queue.markAbsent(est.id(), reception, secondLate, true, UUID.randomUUID());
        assertRecovery("REGISTRATION", 0, 0, false, false);
        queue.withdraw(est.id(), reception, firstLate, true, UUID.randomUUID());
        assertRecovery("REGISTRATION", 0, 0, false, false);
        queue.withdraw(est.id(), reception, secondLate, true, UUID.randomUUID());
        assertRecovery("REGISTRATION", 0, 0, true, false);
    }

    @Test
    void expiredOptionsAreReadOnlyAndReplacementLimitSurvivesCancellationAndExpiry() {
        var original = option("REGISTRATION", 0);
        var sameDay = option("REGISTRATION", 3);
        var nextDay = option("REGISTRATION", DAY.plusDays(1), 0);
        var thirdDay = option("REGISTRATION", DAY.plusDays(2), 0);
        var oldWindow = inventory.window(est, original.sessionId(), original.inventoryId(), original.service());
        String owner = customer();
        var booked = booking.book(est, owner, original, UUID.randomUUID()).booking();
        UUID id = booked.id();
        assertProblem(409, () -> booking.replacementOptions(est, owner, id, DAY));
        clock.set(oldWindow.deadline());
        var options = booking.replacementOptions(est, owner, id, DAY);
        assertThat(options.sessions().stream().flatMap(group -> group.options().stream())
                .map(WindowInventory.Option::inventoryId)).contains(sameDay.inventoryId());
        assertProblem(400, () -> booking.replacementOptions(est, owner, id, DAY.plusDays(7)));
        assertProblem(404, () -> booking.replacementOptions(est, customer(), id, DAY));
        assertThat(used(original)).isOne(); // The read did not run the due expiry.
        assertThat(used(sameDay)).isZero();
        assertThat(count("SELECT COUNT(*) FROM reservation")).isOne();
        assertThat(count("SELECT COUNT(*) FROM ticket")).isZero();

        UUID firstKey = UUID.randomUUID();
        auditFailure("REPLACE", () -> booking.replaceBooking(est, owner, id, sameDay, firstKey));
        assertThat(used(original)).isOne();
        assertThat(used(sameDay)).isZero();
        assertThat(chainCount(id)).isZero();
        assertThat(count("SELECT COUNT(*) FROM reservation WHERE id=? AND status='CONFIRMED'", bytes(id))).isOne();

        var first = booking.replaceBooking(est, owner, id, sameDay, firstKey);
        assertThat(first.booking().id()).isNotEqualTo(id);
        assertThat(first.delivery().grants()).hasSize(2);
        assertThat(booking.replaceBooking(est, owner, id, sameDay, firstKey)).isEqualTo(first);
        assertProblem(409, () -> booking.replaceBooking(est, owner, id, nextDay, firstKey));
        assertThat(used(original)).isZero();
        assertThat(used(sameDay)).isOne();
        assertThat(chainCount(id)).isOne();
        assertThat(count("""
                SELECT COUNT(*) FROM reservation r JOIN missed_visit_recovery m ON m.active_replacement_id=r.id
                WHERE r.id=? AND r.predecessor_id=? AND r.chain_ordinal=1 AND m.missed_reservation_id=r.predecessor_id
                """, bytes(first.booking().id()), bytes(id))).isOne();

        booking.cancel(est, owner, null, first.booking().id(), CancellationReason.CUSTOMER_REQUEST, UUID.randomUUID());
        assertThat(used(sameDay)).isZero();
        assertThat(chainCount(id)).isOne();
        assertThat(count("SELECT COUNT(*) FROM missed_visit_recovery WHERE active_replacement_id IS NOT NULL")).isZero();
        var second = booking.replaceBooking(est, owner, id, nextDay, UUID.randomUUID());
        assertThat(chainCount(id)).isEqualTo(2);
        clock.set(second.booking().claimDeadline());
        booking.reconcile(est, second.booking().id());
        assertThat(used(nextDay)).isZero();
        assertThat(chainCount(id)).isEqualTo(2);
        assertThat(booking.status(est, owner, first.booking().id(), clock.instant()).status()).isEqualTo("CANCELLED");
        assertThat(booking.status(est, owner, second.booking().id(), clock.instant()).status()).isEqualTo("EXPIRED");
        assertProblem(409, () -> booking.replaceBooking(est, owner, id, thirdDay, UUID.randomUUID()));
        assertThat(used(thirdDay)).isZero();
    }

    @Test
    void replacementRejectsExactCutoffAndHorizonAndDeclineNeverReservesAnything() {
        var original = option("REGISTRATION", 0);
        var candidate = option("REGISTRATION", 3);
        var oldWindow = inventory.window(est, original.sessionId(), original.inventoryId(), original.service());
        var nextWindow = inventory.window(est, candidate.sessionId(), candidate.inventoryId(), candidate.service());
        String owner = customer();
        UUID id = booking.book(est, owner, original, UUID.randomUUID()).booking().id();
        clock.set(oldWindow.deadline());
        booking.reconcile(est, id);
        UUID key = UUID.randomUUID();
        var declined = booking.declineRecovery(est, owner, id, key);
        assertThat(declined.status()).isEqualTo("EXPIRED");
        assertThat(declined.nextAction()).isEqualTo("RECOVERY_DECLINED");
        assertThat(booking.declineRecovery(est, owner, id, key)).isEqualTo(declined);
        assertThat(count("SELECT COUNT(*) FROM reservation")).isOne();
        assertThat(chainCount(id)).isZero();
        assertThat(used(original)).isZero();
        assertThat(used(candidate)).isZero();

        clock.set(nextWindow.cutoff());
        assertProblem(409, () -> booking.replaceBooking(est, owner, id, candidate, UUID.randomUUID()));
        assertProblem(400, () -> booking.replacementOptions(est, owner, id, DAY.plusDays(7)));
        assertThat(chainCount(id)).isZero();
        var lastDay = option("REGISTRATION", DAY.plusDays(6), 0);
        assertThat(booking.replaceBooking(est, owner, id, lastDay, UUID.randomUUID()).booking().status()).isEqualTo("CONFIRMED");
    }

    @Test
    void concurrentReplacementVersusOnsiteAdmissionLeavesOneLiveAlternative() throws Exception {
        var original = option("REGISTRATION", 0);
        var target = option("REGISTRATION", 3);
        var expiry = inventory.window(est, original.sessionId(), original.inventoryId(), original.service()).deadline();
        String owner = customer();
        UUID id = booking.book(est, owner, original, UUID.randomUUID()).booking().id();
        var reception = principal("RECEPTIONIST");
        clock.set(expiry);
        var claims = race(() -> booking.replaceBooking(est, owner, id, target, UUID.randomUUID()),
                () -> queue.admitLate(est.id(), reception, id, admission(original), UUID.randomUUID()));
        assertThat(claims).contains("INVALID_STATE_TRANSITION");
        assertThat(count("SELECT COUNT(*) FROM missed_visit_recovery WHERE active_chain_id IS NOT NULL")).isOne();
        assertThat(count("""
                SELECT COUNT(*) FROM missed_visit_recovery
                WHERE active_replacement_id IS NOT NULL AND active_recovery_ticket_id IS NOT NULL
                """)).isZero();
        assertThat(used(original)).isZero();

        if (claims.getFirst() instanceof Receipt replacement) {
            assertThat(chainCount(id)).isOne();
            booking.cancel(est, owner, null, replacement.booking().id(), CancellationReason.CUSTOMER_REQUEST, UUID.randomUUID());
            assertThat(queue.admitLate(est.id(), reception, id, admission(original), UUID.randomUUID()).ticket().status())
                    .isEqualTo("WAITING");
        } else {
            assertThat(chainCount(id)).isZero();
            var onsite = (TicketReceipt) claims.getLast();
            queue.withdraw(est.id(), reception, onsite.ticket().ticketId(), true, UUID.randomUUID());
            assertThat(booking.replaceBooking(est, owner, id, target, UUID.randomUUID()).booking().status()).isEqualTo("CONFIRMED");
        }
        assertThat(count("SELECT COUNT(*) FROM missed_visit_recovery WHERE active_chain_id IS NOT NULL")).isOne();
    }

    @Test
    void differentChainsRaceForAReplacementQuotaUnitAndSameChainCannotDuplicate() throws Exception {
        var original = option("REGISTRATION", 0);
        var target = option("REGISTRATION", 3);
        var expiry = inventory.window(est, original.sessionId(), original.inventoryId(), original.service()).deadline();
        String firstOwner = customer();
        String secondOwner = customer();
        UUID first = booking.book(est, firstOwner, original, UUID.randomUUID()).booking().id();
        UUID second = booking.book(est, secondOwner, original, UUID.randomUUID()).booking().id();
        int cap = jdbc.queryForObject("SELECT unit_cap FROM booking_inventory WHERE id=?", Integer.class, bytes(target.inventoryId()));
        jdbc.update("UPDATE booking_inventory SET unit_cap=1 WHERE id=?", bytes(target.inventoryId()));
        try {
            clock.set(expiry);
            var results = race(() -> booking.replaceBooking(est, firstOwner, first, target, UUID.randomUUID()),
                    () -> booking.replaceBooking(est, secondOwner, second, target, UUID.randomUUID()));
            assertThat(results).contains("BOOKING_QUOTA_EXHAUSTED");
            assertThat(results.stream().filter(Receipt.class::isInstance)).hasSize(1);
            assertThat(chainCount(first) + chainCount(second)).isOne();
            assertThat(used(target)).isOne();

            UUID winner = results.getFirst() instanceof Receipt ? first : second;
            String winnerOwner = winner.equals(first) ? firstOwner : secondOwner;
            var other = option("REGISTRATION", 4);
            var another = option("REGISTRATION", 5);
            var attempts = race(() -> booking.replaceBooking(est, winnerOwner, winner, other, UUID.randomUUID()),
                    () -> booking.replaceBooking(est, winnerOwner, winner, another, UUID.randomUUID()));
            assertThat(attempts).containsExactly("INVALID_STATE_TRANSITION", "INVALID_STATE_TRANSITION");
            assertThat(chainCount(winner)).isOne();
        } finally {
            jdbc.update("UPDATE booking_inventory SET unit_cap=? WHERE id=?", cap, bytes(target.inventoryId()));
        }
    }

    @Test
    void withdrawingAnOnsiteVisitDoesNotRestoreAdmissionAndCompletionBarsReplacement() {
        var original = option("REGISTRATION", 0);
        var target = option("REGISTRATION", 3);
        var expiry = inventory.window(est, original.sessionId(), original.inventoryId(), original.service()).deadline();
        String owner = customer();
        String secondOwner = customer();
        UUID withdrawn = booking.book(est, owner, original, UUID.randomUUID()).booking().id();
        UUID completed = booking.book(est, secondOwner, original, UUID.randomUUID()).booking().id();
        var reception = principal("RECEPTIONIST");
        UUID counter = counter("C1");
        var operator = principal("COUNTER_OPERATOR", counter);
        clock.set(expiry);
        var ticket = queue.admitLate(est.id(), reception, withdrawn, admission(original), UUID.randomUUID()).ticket();
        var key = UUID.randomUUID();
        assertProblem(400, () -> queue.withdraw(est.id(), reception, ticket.ticketId(), false, key));
        auditFailure("WITHDRAW", () -> queue.withdraw(est.id(), reception, ticket.ticketId(), true, key));
        assertThat(count("SELECT COUNT(*) FROM missed_visit_recovery WHERE active_recovery_ticket_id=?", bytes(ticket.ticketId())))
                .isOne();
        var terminal = queue.withdraw(est.id(), reception, ticket.ticketId(), true, key);
        assertThat(queue.withdraw(est.id(), reception, ticket.ticketId(), true, key)).isEqualTo(terminal);
        assertThat(queue.status(est.id(), owner, ticket.ticketId()).status()).isEqualTo("CANCELLED");
        assertProblem(409, () -> queue.admitLate(est.id(), reception, withdrawn, admission(original), UUID.randomUUID()));
        assertThat(booking.replaceBooking(est, owner, withdrawn, target, UUID.randomUUID()).booking().status())
                .isEqualTo("CONFIRMED");

        var done = queue.admitLate(est.id(), reception, completed, admission(original), UUID.randomUUID()).ticket();
        var call = queue.callNext(est.id(), operator, counter, UUID.randomUUID());
        assertThat(call.assignment().ticketId()).isEqualTo(done.ticketId());
        finishCall(operator, call.assignment());
        assertProblem(409, () -> booking.replaceBooking(est, secondOwner, completed, target, UUID.randomUUID()));
        assertThat(booking.status(est, secondOwner, completed, clock.instant()).status()).isEqualTo("EXPIRED");
        assertThat(used(original)).isZero();
    }

    @Test
    void withdrawingAClaimedReplacementKeepsItsQuotaAndConsumedChainOrdinal() {
        var original = option("REGISTRATION", 0);
        var target = option("REGISTRATION", 3);
        var next = option("REGISTRATION", 5);
        var expiry = inventory.window(est, original.sessionId(), original.inventoryId(), original.service()).deadline();
        String owner = customer();
        UUID originalId = booking.book(est, owner, original, UUID.randomUUID()).booking().id();
        var reception = principal("RECEPTIONIST");
        clock.set(expiry);
        var child = booking.replaceBooking(est, owner, originalId, target, UUID.randomUUID()).booking();
        clock.set(inventory.window(est, target.sessionId(), target.inventoryId(), target.service()).start());
        var claimed = queue.claim(est.id(), reception, child.id(), admission(target), UUID.randomUUID()).ticket();
        queue.withdraw(est.id(), reception, claimed.ticketId(), true, UUID.randomUUID());
        assertThat(booking.status(est, owner, child.id(), clock.instant()).status()).isEqualTo("WITHDRAWN");
        assertThat(used(target)).isOne();
        assertThat(chainCount(originalId)).isOne();
        assertThat(count("SELECT COUNT(*) FROM missed_visit_recovery WHERE active_chain_id IS NOT NULL")).isZero();
        assertThat(booking.replaceBooking(est, owner, originalId, next, UUID.randomUUID()).booking().status())
                .isEqualTo("CONFIRMED");
        assertThat(chainCount(originalId)).isEqualTo(2);
    }

    @Test
    void remedialClaimPreservesDisplayAndQuotaAndKeepsOneValidAttempt() {
        var selection = sequenceFixture();
        var window = inventory.window(est, selection.sessionId(), selection.inventoryId(), selection.service());
        String owner = customer();
        var booked = booking.book(est, owner, selection, UUID.randomUUID()).booking();
        var reception = principal("RECEPTIONIST");
        var supervisor = principal("SUPERVISOR");
        clock.set(window.start());
        UUID id = booked.id();
        var original = queue.claim(est.id(), reception, id, admission(selection), UUID.randomUUID()).ticket();
        UUID key = UUID.randomUUID();
        var reason = RemedyReason.ERRONEOUS_CHECK_IN;
        assertProblem(403, () -> queue.remedyClaim(est.id(), reception, id, original.ticketId(), true, reason, key));
        assertProblem(400, () -> queue.remedyClaim(est.id(), supervisor, id, original.ticketId(), false, reason, key));
        auditFailure("REMEDY", () -> queue.remedyClaim(est.id(), supervisor, id, original.ticketId(), true, reason, key));
        assertThat(queue.ticketForAuthorizedReservation(est.id(), id)).isEqualTo(original.ticketId());
        assertThat(count("SELECT COUNT(*) FROM claim_attempt WHERE reservation_id=?", bytes(id))).isOne();

        clock.set(window.start().plusSeconds(1));
        var corrected = queue.remedyClaim(est.id(), supervisor, id, original.ticketId(), true, reason, key);
        assertThat(corrected.ticketId()).isNotEqualTo(original.ticketId());
        assertThat(corrected.displayNumber()).isEqualTo(booked.displayNumber());
        assertThat(queue.remedyClaim(est.id(), supervisor, id, original.ticketId(), true, reason, key)).isEqualTo(corrected);
        assertThat(queue.status(est.id(), owner, corrected.ticketId()).status()).isEqualTo("WAITING");
        assertThat(queue.ticketForAuthorizedReservation(est.id(), id)).isEqualTo(corrected.ticketId());
        assertThat(count("""
                SELECT COUNT(*) FROM ticket old_ticket JOIN ticket new_ticket ON new_ticket.display_issue_id=old_ticket.display_issue_id
                JOIN claim_attempt ca ON ca.ticket_id=old_ticket.id
                WHERE old_ticket.id=? AND old_ticket.status='CANCELLED' AND ca.invalidated_at IS NOT NULL AND new_ticket.id=?
                """, bytes(original.ticketId()), bytes(corrected.ticketId()))).isOne();
        assertThat(count("SELECT COUNT(*) FROM claim_attempt WHERE live_reservation_id=? AND attempt_kind='REMEDIAL'", bytes(id)))
                .isOne();
        assertThat(count("SELECT COUNT(*) FROM quota_movement WHERE reservation_id=?", bytes(id))).isOne();
        assertThat(used(selection)).isOne();
        assertProblem(409, () -> queue.remedyClaim(est.id(), supervisor, id, corrected.ticketId(), true, reason, UUID.randomUUID()));
        jdbc.update("DELETE FROM staff_role WHERE staff_id=? AND role='SUPERVISOR'", bytes(supervisor.id()));
        assertProblem(403, () -> queue.remedyClaim(est.id(), supervisor, id, original.ticketId(), true, reason, key));
    }

    @Test
    void remedialClaimRejectsAssignedStartedAndExpiredClaims() {
        var selection = option("REGISTRATION", 0);
        var window = inventory.window(est, selection.sessionId(), selection.inventoryId(), selection.service());
        UUID first = booking.book(est, customer(), selection, UUID.randomUUID()).booking().id();
        UUID second = booking.book(est, customer(), selection, UUID.randomUUID()).booking().id();
        var reception = principal("RECEPTIONIST");
        var supervisor = principal("SUPERVISOR");
        UUID counter = counter("C1");
        var operator = principal("COUNTER_OPERATOR", counter);
        clock.set(window.start());
        UUID assigned = queue.claim(est.id(), reception, first, admission(selection), UUID.randomUUID()).ticket().ticketId();
        UUID unassigned = queue.claim(est.id(), reception, second, admission(selection), UUID.randomUUID()).ticket().ticketId();
        var call = queue.callNext(est.id(), operator, counter, UUID.randomUUID()).assignment();
        var reason = RemedyReason.ERRONEOUS_CHECK_IN;
        assertThat(call.ticketId()).isEqualTo(assigned);
        assertProblem(409, () -> queue.remedyClaim(est.id(), supervisor, first, assigned, true, reason, UUID.randomUUID()));
        queue.start(est.id(), operator, call.assignmentId(), ExpectedState.CALLED, UUID.randomUUID());
        assertProblem(409, () -> queue.remedyClaim(est.id(), supervisor, first, assigned, true, reason, UUID.randomUUID()));
        clock.set(window.deadline());
        assertProblem(409, () -> queue.remedyClaim(est.id(), supervisor, second, unassigned, true, reason, UUID.randomUUID()));
        assertThat(count("SELECT COUNT(*) FROM claim_attempt WHERE invalidated_at IS NOT NULL")).isZero();
    }

    @Test
    void recoveryHttpRequiresCurrentManagementCsrfAndScopedSupervisor() throws Exception {
        var selection = option("REGISTRATION", 0);
        var destination = option("REGISTRATION", 3);
        var window = inventory.window(est, selection.sessionId(), selection.inventoryId(), selection.service());
        String owner = customer();
        var original = booking.book(est, owner, selection, UUID.randomUUID());
        String viewOnly = customerWith(original, Scope.VIEW);
        UUID id = original.booking().id();
        var reception = principal("RECEPTIONIST");
        var supervisor = principal("SUPERVISOR");
        String password = UUID.randomUUID().toString();
        for (var member : List.of(reception, supervisor)) {
            jdbc.update("UPDATE staff_account SET password_hash=? WHERE id=?", passwords.encode(password), bytes(member.id()));
        }
        clock.set(window.deadline());
        var lookup = "/t/citycare-diagnostics/api/v1/bookings/{id}/replacement-options";
        mvc.perform(get(lookup, id).cookie(new Cookie("QN_CUSTOMER", viewOnly)).param("date", DAY.toString()))
                .andExpect(status().isNotFound());
        mvc.perform(get(lookup, id).cookie(new Cookie("QN_CUSTOMER", owner)).param("date", DAY.toString()))
                .andExpect(status().isOk()).andExpect(header().string("Cache-Control", org.hamcrest.Matchers.containsString("no-store")))
                .andExpect(jsonPath("$.sessions[0].options").isArray());
        String selectionJson = json.writeValueAsString(new BookingApiPayload(destination));
        String route = "/t/citycare-diagnostics/api/v1/bookings/{id}/replace";
        UUID key = UUID.randomUUID();
        mvc.perform(post(route, id).cookie(new Cookie("QN_CUSTOMER", owner)).header("Idempotency-Key", key)
                .contentType("application/json").content(selectionJson)).andExpect(status().isForbidden());
        var response = mvc.perform(post(route, id).cookie(new Cookie("QN_CUSTOMER", owner)).with(csrf())
                .header("Idempotency-Key", key).contentType("application/json").content(selectionJson))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.delivery.grants.length()").value(2)).andReturn();
        UUID replacement = UUID.fromString(json.readTree(response.getResponse().getContentAsString()).get("bookingId").asText());
        UUID ownerContext = authority.require(est.id(), owner, clock.instant()).id();
        jdbc.update("""
                DELETE g FROM context_grant g JOIN customer_credential c ON c.id=g.credential_id
                WHERE g.context_id=? AND c.reservation_id=? AND c.authority='MANAGE'
                """, bytes(ownerContext), bytes(replacement));
        assertProblem(404, () -> booking.replaceBooking(est, owner, id, destination, key));
        assertThat(chainCount(id)).isOne();

        var next = inventory.window(est, destination.sessionId(), destination.inventoryId(), destination.service());
        clock.set(next.start());
        var staffSession = signIn(reception.getUsername(), password);
        var supervisorSession = signIn(supervisor.getUsername(), password);
        UUID ticket = queue.claim(est.id(), reception, replacement, admission(destination), UUID.randomUUID()).ticket().ticketId();
        String repair = json.writeValueAsString(java.util.Map.of("action", "REMEDY", "reservationId", replacement,
                "expectedTicketId", ticket, "verifiedPresent", true, "reason", "ERRONEOUS_CHECK_IN"));
        mvc.perform(post("/t/citycare-diagnostics/api/v1/staff/corrections").session(supervisorSession).header("Idempotency-Key", UUID.randomUUID())
                .contentType("application/json").content(repair)).andExpect(status().isForbidden());
        mvc.perform(post("/t/citycare-diagnostics/api/v1/staff/corrections").session(staffSession).with(csrf()).header("Idempotency-Key", UUID.randomUUID())
                .contentType("application/json").content(repair)).andExpect(status().isForbidden());
        mvc.perform(post("/t/citycare-diagnostics/api/v1/staff/corrections").session(supervisorSession).with(csrf()).header("Idempotency-Key", UUID.randomUUID())
                .contentType("application/json").content(repair)).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("WAITING"));
    }

    private record BookingApiPayload(UUID sessionId, UUID inventoryId, String serviceCode, LocalDate businessDate) {
        BookingApiPayload(Selection selection) {
            this(selection.sessionId(), selection.inventoryId(), selection.service(), selection.date());
        }
    }

    private int chainCount(UUID reservation) {
        return jdbc.queryForObject("""
                SELECT c.confirmed_replacements FROM replacement_chain c JOIN reservation r ON r.chain_id=c.id WHERE r.id=?
                """, Integer.class, bytes(reservation));
    }

    @Test
    void coordinatedDispatchSharesBypassesAcrossCountersAndRollsBackASecondStepAuditFailure() {
        var registration = option("REGISTRATION", 0);
        var collection = option("COLLECTION", 0);
        UUID reservation = booking.book(est, customer(), registration, UUID.randomUUID()).booking().id();
        clock.set(inventory.window(est, registration.sessionId(), registration.inventoryId(), registration.service()).start());
        UUID flexible = counter("C1");
        UUID narrow = counter("C2");
        var operator = principal("COUNTER_OPERATOR", flexible, narrow);
        var reception = principal("RECEPTIONIST");
        var supervisor = principal("SUPERVISOR");
        UUID oldest = walkTicket(reception, registration);
        UUID ageTie = walkTicket(reception, registration);
        UUID absent = walkTicket(reception, registration);
        UUID skipped = walkTicket(reception, registration);
        jdbc.update("UPDATE ticket SET presence='ABSENT' WHERE id=?", bytes(absent));
        jdbc.update("UPDATE ticket SET status='SKIPPED' WHERE id=?", bytes(skipped));
        clock.set(clock.instant().plusSeconds(1));
        UUID firstPriority = walkTicket(reception, registration);
        grantPriority(supervisor, firstPriority);
        UUID firstKey = UUID.randomUUID();
        var first = queue.callNext(est.id(), operator, flexible, firstKey);
        assertThat(first.assignment().ticketId()).isEqualTo(firstPriority);
        assertThat(first.outcome()).isEqualTo("VERIFIED_PRIORITY");
        assertThat(queue.callNext(est.id(), operator, flexible, firstKey)).isEqualTo(first);
        assertThat(tally(oldest)).isOne();
        assertThat(tally(ageTie)).isOne();
        assertThat(tally(absent)).isZero();
        assertThat(tally(skipped)).isZero();
        finishCall(operator, first.assignment());

        clock.set(clock.instant().plusSeconds(1));
        UUID incompatible = walkTicket(reception, collection);
        clock.set(clock.instant().plusSeconds(1));
        UUID preferredReservation = queue.claim(est.id(), reception, reservation, admission(registration), UUID.randomUUID())
                .ticket().ticketId();
        grantPriority(supervisor, walkTicket(reception, collection));
        UUID batchKey = UUID.randomUUID();
        var requested = List.of(flexible, narrow);

        jdbc.execute("""
                ALTER TABLE business_audit ADD CONSTRAINT test_reject_second_step
                    CHECK (action <> 'COORDINATE' OR reason <> 'FAIRNESS_PROTECTION')
                """);
        try {
            assertThatThrownBy(() -> queue.coordinate(est.id(), supervisor, requested, batchKey))
                    .isInstanceOf(org.springframework.dao.DataAccessException.class);
        } finally {
            jdbc.execute("ALTER TABLE business_audit DROP CHECK test_reject_second_step");
        }
        assertThat(count("SELECT COUNT(*) FROM assignment WHERE active_counter_id IS NOT NULL")).isZero();
        assertThat(tally(oldest)).isOne();
        assertThat(tally(ageTie)).isOne();
        assertThat(count("SELECT COUNT(*) FROM bypass_event")).isEqualTo(2);
        assertThat(count("SELECT COUNT(*) FROM dispatch_record")).isOne();
        assertThat(count("SELECT COUNT(*) FROM operation_outcome WHERE operation='COORDINATE'")).isZero();
        assertThat(count("SELECT COUNT(*) FROM business_audit WHERE action='COORDINATE'")).isZero();

        var calls = queue.coordinate(est.id(), supervisor, requested, batchKey);
        assertThat(calls).extracting(CoordinatedCall::counterId).containsExactly(narrow, flexible);
        assertThat(calls).extracting(CoordinatedCall::outcome).containsExactly("RESERVATION_PREFERENCE", "FAIRNESS_PROTECTION");
        assertThat(calls).extracting(call -> call.assignment().ticketId()).containsExactly(preferredReservation, oldest);
        assertThat(workspace.dashboard(est, operator, flexible).lastDispatchReason()).isEqualTo("FAIRNESS_PROTECTION");
        assertProblem(403, () -> workspace.dashboard(est, reception, flexible));
        assertThat(tally(oldest)).isEqualTo(2);
        assertThat(tally(ageTie)).isEqualTo(2);
        assertThat(tally(incompatible)).isZero();
        assertThat(count("SELECT COUNT(*) FROM bypass_event WHERE tally_before=1 AND tally_after=2")).isEqualTo(2);
        assertThat(count("""
                SELECT COUNT(*) FROM dispatch_record d JOIN operation_outcome o ON o.id=d.operation_id
                WHERE o.operation='COORDINATE' AND d.policy='ARRIVAL_AWARE_FAIR'
                  AND JSON_EXTRACT(d.explanation,'$.newlyProtected')=2 AND d.step_no=1
                """)).isOne();
        assertThat(queue.coordinate(est.id(), supervisor, List.of(narrow, flexible), batchKey)).isEqualTo(calls);
        assertProblem(409, () -> queue.coordinate(est.id(), supervisor, List.of(flexible), batchKey));
        assertProblem(403, () -> queue.coordinate(est.id(), operator, requested, batchKey));
        jdbc.update("DELETE FROM staff_role WHERE staff_id=? AND role='SUPERVISOR'", bytes(supervisor.id()));
        assertProblem(403, () -> queue.coordinate(est.id(), supervisor, requested, batchKey));
        assertThat(count("SELECT COUNT(*) FROM dispatch_record")).isEqualTo(3);
        assertThat(count("SELECT COUNT(*) FROM bypass_event")).isEqualTo(4);
    }

    @Test
    void reservationActivationArchivesPartialTallyAndPreservesEarnedProtection() {
        var selection = option("REGISTRATION", 1);
        var window = inventory.window(est, selection.sessionId(), selection.inventoryId(), selection.service());
        UUID first = booking.book(est, customer(), selection, UUID.randomUUID()).booking().id();
        UUID second = booking.book(est, customer(), selection, UUID.randomUUID()).booking().id();
        UUID counter = counter("C1");
        UUID other = counter("C2");
        var reception = principal("RECEPTIONIST");
        var operator = principal("COUNTER_OPERATOR", counter);
        var supervisor = principal("SUPERVISOR");
        clock.set(window.start().minusSeconds(590));
        UUID protectedTicket = queue.claim(est.id(), reception, first, admission(selection), UUID.randomUUID()).ticket().ticketId();
        var beforeAge = jdbc.queryForMap("SELECT started_at,episode_seq FROM eligibility_episode WHERE active_ticket_id=?",
                bytes(protectedTicket));
        clock.set(window.start().minusSeconds(580));
        grantPriority(supervisor, walkTicket(reception, selection));
        finishCall(operator, queue.callNext(est.id(), operator, counter, UUID.randomUUID()).assignment());

        clock.set(window.start().minusSeconds(570));
        UUID preferred = queue.claim(est.id(), reception, second, admission(selection), UUID.randomUUID()).ticket().ticketId();
        clock.set(window.start().minusSeconds(560));
        grantPriority(supervisor, walkTicket(reception, selection));
        finishCall(operator, queue.callNext(est.id(), operator, counter, UUID.randomUUID()).assignment());
        assertThat(tally(protectedTicket)).isEqualTo(2);
        assertThat(tally(preferred)).isOne();

        grantPriority(supervisor, protectedTicket);
        queue.priority(est.id(), supervisor, protectedTicket, PriorityAction.REVOKE,
                PriorityReason.PRIORITY_NO_LONGER_APPLIES, UUID.randomUUID());
        clock.set(window.start());
        var calls = queue.coordinate(est.id(), supervisor, List.of(counter, other), UUID.randomUUID());
        assertThat(calls).extracting(CoordinatedCall::outcome).containsExactly("FAIRNESS_PROTECTION", "RESERVATION_PREFERENCE");
        assertThat(calls).extracting(call -> call.assignment().ticketId()).containsExactly(protectedTicket, preferred);
        assertThat(jdbc.queryForMap("SELECT started_at,episode_seq FROM eligibility_episode WHERE active_ticket_id=?",
                bytes(protectedTicket))).isEqualTo(beforeAge);
        assertThat(count("""
                SELECT COUNT(*) FROM eligibility_episode WHERE ticket_id=? AND ordinary_tally=2
                  AND protected_at IS NOT NULL AND ordinary_archived_at IS NULL
                """, bytes(protectedTicket))).isOne();
        assertThat(count("""
                SELECT COUNT(*) FROM eligibility_episode WHERE ticket_id=? AND ordinary_tally=1
                  AND protected_at IS NULL AND ordinary_archived_at IS NOT NULL
                """, bytes(preferred))).isOne();
        assertThat(count("SELECT COUNT(*) FROM bypass_event")).isEqualTo(3);
    }

    @Test
    void dispatchUsesPreferenceActivationAndAssignmentDeadlineAfterWaitingForCoordination() throws Exception {
        var selection = option("REGISTRATION", 1);
        var window = inventory.window(est, selection.sessionId(), selection.inventoryId(), selection.service());
        UUID reservation = booking.book(est, customer(), selection, UUID.randomUUID()).booking().id();
        UUID counter = counter("C2");
        var reception = principal("RECEPTIONIST");
        var operator = principal("COUNTER_OPERATOR", counter);
        clock.set(window.start().minusSeconds(2));
        UUID ordinary = walkTicket(reception, selection);
        clock.set(window.start().minusSeconds(1));
        UUID preferred = queue.claim(est.id(), reception, reservation, admission(selection), UUID.randomUUID())
                .ticket().ticketId();

        var holding = new CountDownLatch(1);
        var proceed = new CountDownLatch(1);
        var waiting = new CountDownLatch(1);
        try (var executor = Executors.newFixedThreadPool(2)) {
            var blocker = executor.submit(() -> commands.execute(est.id(), now -> {
                holding.countDown();
                await(proceed);
                return now;
            }));
            try {
                assertThat(holding.await(5, TimeUnit.SECONDS)).isTrue();
                var waiter = executor.submit(() -> {
                    waiting.countDown();
                    return queue.callNext(est.id(), operator, counter, UUID.randomUUID());
                });
                assertThat(waiting.await(5, TimeUnit.SECONDS)).isTrue();
                assertThatThrownBy(() -> waiter.get(100, TimeUnit.MILLISECONDS))
                        .isInstanceOf(java.util.concurrent.TimeoutException.class);
                clock.set(window.start());
                proceed.countDown();
                assertThat(blocker.get(5, TimeUnit.SECONDS)).isEqualTo(window.start().minusSeconds(1));
                var result = waiter.get(10, TimeUnit.SECONDS);
                assertThat(result.outcome()).isEqualTo("RESERVATION_PREFERENCE");
                assertThat(result.assignment().ticketId()).isEqualTo(preferred);
                assertThat(result.assignment().startBefore()).isEqualTo(window.start().plusSeconds(120));
                assertThat(tally(ordinary)).isOne();
            } finally {
                proceed.countDown();
            }
        }
    }

    @Test
    void concurrentAdvancedCallsAssignDistinctTicketsAndRecordOneBypass() throws Exception {
        var selection = option("REGISTRATION", 0);
        clock.set(inventory.window(est, selection.sessionId(), selection.inventoryId(), selection.service()).start());
        UUID first = counter("C1");
        UUID second = counter("C2");
        var reception = principal("RECEPTIONIST");
        var operator = principal("COUNTER_OPERATOR", first, second);
        var supervisor = principal("SUPERVISOR");
        UUID ordinary = walkTicket(reception, selection);
        UUID priority = walkTicket(reception, selection);
        grantPriority(supervisor, priority);
        var results = race(() -> queue.callNext(est.id(), operator, first, UUID.randomUUID()),
                () -> queue.callNext(est.id(), operator, second, UUID.randomUUID()));
        assertThat(results).allSatisfy(result -> assertThat(result).isInstanceOf(CallResult.class));
        assertThat(results.stream().map(CallResult.class::cast).map(result -> result.assignment().ticketId()))
                .containsExactlyInAnyOrder(ordinary, priority);
        assertThat(count("SELECT COUNT(DISTINCT active_counter_id) FROM assignment")).isEqualTo(2);
        assertThat(count("SELECT COUNT(DISTINCT active_ticket_id) FROM assignment")).isEqualTo(2);
        assertThat(count("SELECT COUNT(*) FROM bypass_event")).isOne();
        assertThat(tally(ordinary)).isOne();
    }

    @Test
    void coordinatedHttpUsesSupervisorScopeRejectsUnavailableCountersAndReturnsOrderedNoSelections() throws Exception {
        var supervisor = principal("SUPERVISOR");
        var reception = principal("RECEPTIONIST");
        UUID flexible = counter("C1");
        UUID narrow = counter("C2");
        String password = UUID.randomUUID().toString();
        for (var user : List.of(reception, supervisor)) {
            jdbc.update("UPDATE staff_account SET password_hash=? WHERE id=?", passwords.encode(password), bytes(user.id()));
        }
        var supervisorSession = signIn(supervisor.getUsername(), password);
        var receptionSession = signIn(reception.getUsername(), password);
        String route = "/t/citycare-diagnostics/api/v1/staff/dispatch/coordinated";
        String content = json.writeValueAsString(java.util.Map.of("counterIds", List.of(narrow, flexible)));
        UUID key = UUID.randomUUID();
        mvc.perform(get("/t/citycare-diagnostics/staff/operations").session(supervisorSession))
                .andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("coordinate-form")));
        mvc.perform(post(route).session(supervisorSession).header("Idempotency-Key", key)
                .contentType("application/json").content(content)).andExpect(status().isForbidden());
        mvc.perform(post(route).session(receptionSession).with(csrf()).header("Idempotency-Key", key)
                .contentType("application/json").content(content)).andExpect(status().isForbidden());
        mvc.perform(post(route).session(supervisorSession).with(csrf()).header("Idempotency-Key", key)
                .contentType("application/json").content(json.writeValueAsString(java.util.Map.of("counterIds", List.of(narrow, narrow)))))
                .andExpect(status().isBadRequest());

        jdbc.update("UPDATE counter SET operational_state='PAUSED' WHERE id=?", bytes(flexible));
        try {
            mvc.perform(post(route).session(supervisorSession).with(csrf()).header("Idempotency-Key", key)
                    .contentType("application/json").content(content)).andExpect(status().isConflict());
            assertThat(count("SELECT COUNT(*) FROM dispatch_record")).isZero();
        } finally {
            jdbc.update("UPDATE counter SET operational_state='OPEN' WHERE id=?", bytes(flexible));
        }
        UUID collection = jdbc.queryForObject("SELECT id FROM service WHERE est_id=? AND code='COLLECTION'",
                (rs, row) -> io.queuenexus.shared.BinaryUuid.fromBytes(rs.getBytes(1)), bytes(est.id()));
        jdbc.update("DELETE FROM counter_service WHERE counter_id=? AND service_id=?", bytes(flexible), bytes(collection));
        try {
            mvc.perform(post(route).session(supervisorSession).with(csrf()).header("Idempotency-Key", key)
                    .contentType("application/json").content(content)).andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].counterId").value(flexible.toString()))
                    .andExpect(jsonPath("$[0].outcome").value("NO_ELIGIBLE_CUSTOMER"))
                    .andExpect(jsonPath("$[1].counterId").value(narrow.toString()))
                    .andExpect(jsonPath("$[1].outcome").value("NO_ELIGIBLE_CUSTOMER"));
            assertThat(count("SELECT COUNT(*) FROM assignment")).isZero();
            assertThat(count("SELECT COUNT(*) FROM dispatch_record")).isEqualTo(2);
        } finally {
            jdbc.update("INSERT INTO counter_service (est_id,counter_id,service_id) VALUES (?,?,?)",
                    bytes(est.id()), bytes(flexible), bytes(collection));
        }
    }

    @Test
    void auditFailureRollsBackOperationalWritesAndDurableConstraintsHold() {
        Selection selected = option("REGISTRATION", 0);
        UUID reservation = booking.book(est, customer(), selected, UUID.randomUUID()).booking().id();
        clock.set(inventory.window(est, selected.sessionId(), selected.inventoryId(), selected.service()).start());
        fifo();
        UUID counter = counter("C1");
        UUID other = counter("C2");
        StaffPrincipal reception = principal("RECEPTIONIST");
        StaffPrincipal operator = principal("COUNTER_OPERATOR", counter);
        UUID claimKey = UUID.randomUUID();
        auditFailure("CLAIM", () -> queue.claim(est.id(), reception, reservation, admission(selected), claimKey));
        auditFailure("WALK", () -> queue.walk(est.id(), reception, admission(selected), UUID.randomUUID()));
        assertThat(count("SELECT COUNT(*) FROM ticket")).isZero();
        assertThat(count("SELECT COUNT(*) FROM reservation WHERE status='CONFIRMED'")).isOne();
        var claimed = queue.claim(est.id(), reception, reservation, admission(selected), claimKey);
        UUID callKey = UUID.randomUUID();
        auditFailure("CALL", () -> queue.callNext(est.id(), operator, counter, callKey));
        assertThat(count("SELECT COUNT(*) FROM assignment")).isZero();
        assertThat(count("SELECT COUNT(*) FROM dispatch_record")).isZero();
        AssignmentStatus call = queue.callNext(est.id(), operator, counter, callKey).assignment();
        assertThat(queue.callNext(est.id(), operator, counter, callKey).assignment()).isEqualTo(call);
        assertThatThrownBy(() -> jdbc.update("""
                INSERT INTO display_issue (id,est_id,business_date,number,issued_at)
                SELECT ?,est_id,business_date,number,issued_at FROM display_issue WHERE number=?
                """, bytes(UUID.randomUUID()), claimed.ticket().displayNumber()))
                .isInstanceOf(org.springframework.dao.DuplicateKeyException.class);
        UUID dispatch = UUID.randomUUID();
        jdbc.update("""
                INSERT INTO dispatch_record (id,est_id,counter_id,ticket_id,operation_id,policy,reason,decided_at)
                SELECT ?,est_id,?,ticket_id,?,'FIFO','FIFO_ORDER',called_at FROM assignment WHERE id=?
                """, bytes(dispatch), bytes(other), bytes(UUID.randomUUID()), bytes(call.assignmentId()));
        assertThatThrownBy(() -> jdbc.update("""
                INSERT INTO assignment (id,est_id,ticket_id,counter_id,dispatch_id,status,called_at,start_cutoff_at)
                SELECT ?,est_id,ticket_id,?,?,'CALLED',called_at,start_cutoff_at FROM assignment WHERE id=?
                """, bytes(UUID.randomUUID()), bytes(other), bytes(dispatch), bytes(call.assignmentId())))
                .isInstanceOf(org.springframework.dao.DuplicateKeyException.class);
        auditFailure("START", () -> queue.start(est.id(), operator, call.assignmentId(), ExpectedState.CALLED, UUID.randomUUID()));
        assertThat(count("SELECT COUNT(*) FROM assignment WHERE status='CALLED'")).isOne();
        queue.start(est.id(), operator, call.assignmentId(), ExpectedState.CALLED, UUID.randomUUID());
        clock.set(call.startBefore().plusSeconds(1));
        queue.reconcile(est.id(), call.assignmentId());
        auditFailure("COMPLETE", () -> queue.complete(est.id(), operator, call.assignmentId(), ExpectedState.IN_SERVICE, UUID.randomUUID()));
        assertThat(count("SELECT COUNT(*) FROM assignment WHERE status='IN_SERVICE'")).isOne();
        assertThat(count("SELECT COUNT(*) FROM reservation WHERE status='CLAIMED'")).isOne();
    }

    @Test
    void missedDeadlineAuditRollbackAndRestartDoNotExtendAssignments() {
        Selection selected = option("REGISTRATION", 0);
        Admission input = admission(selected);
        clock.set(inventory.window(est, selected.sessionId(), selected.inventoryId(), selected.service()).start());
        fifo();
        UUID firstCounter = counter("C1");
        UUID secondCounter = counter("C2");
        StaffPrincipal reception = principal("RECEPTIONIST");
        StaffPrincipal operator = principal("COUNTER_OPERATOR", firstCounter, secondCounter);
        var ticketOne = queue.walk(est.id(), reception, input, UUID.randomUUID()).ticket();
        var ticketTwo = queue.walk(est.id(), reception, input, UUID.randomUUID()).ticket();
        UUID callKey = UUID.randomUUID();
        AssignmentStatus first = queue.callNext(est.id(), operator, firstCounter, callKey).assignment();
        AssignmentStatus second = queue.callNext(est.id(), operator, secondCounter, UUID.randomUUID()).assignment();
        queue.start(est.id(), operator, second.assignmentId(), ExpectedState.CALLED, UUID.randomUUID());
        clock.set(first.startBefore().plusSeconds(1));
        auditFailure("MISS", () -> queue.reconcile(est.id(), first.assignmentId()));
        assertThat(count("SELECT COUNT(*) FROM assignment WHERE status='CALLED'")).isOne();
        try (var restarted = launch(Database.CONTAINER)) {
            restarted.getBean(TestClock.class).set(clock.instant());
            var recovered = restarted.getBean(QueueService.class);
            assertThat(recovered.callNext(est.id(), operator, firstCounter, callKey).assignment()).isEqualTo(first);
            assertProblem(409, () -> recovered.start(est.id(), operator, first.assignmentId(),
                    ExpectedState.CALLED, UUID.randomUUID()));
            recovered.reconcileDue(est.id());
            assertThat(count("SELECT COUNT(*) FROM assignment WHERE status='MISSED'")).isOne();
            assertThat(count("SELECT COUNT(*) FROM assignment WHERE status='IN_SERVICE'")).isOne();
            var next = recovered.walk(est.id(), reception, input, UUID.randomUUID()).ticket();
            assertThat(next.displayNumber()).isGreaterThan(Math.max(ticketOne.displayNumber(), ticketTwo.displayNumber()));
        }
    }

    @Test
    void queueHttpRoutesEnforceCsrfRolesAndPrivateStatus() throws Exception {
        Selection selected = option("REGISTRATION", 0);
        clock.set(inventory.window(est, selected.sessionId(), selected.inventoryId(), selected.service()).start());
        fifo();
        UUID counter = counter("C1");
        UUID operator = principal("COUNTER_OPERATOR", counter).id();
        String rolePassword = UUID.randomUUID().toString();
        StaffPrincipal receptionist = principal("RECEPTIONIST", counter);
        jdbc.update("UPDATE staff_account SET password_hash=? WHERE id IN (?,?)", passwords.encode(rolePassword),
                bytes(receptionist.id()), bytes(operator));
        var session = signIn(receptionist.getUsername(), rolePassword);
        String admission = json.writeValueAsString(admission(selected));
        mvc.perform(post("/t/citycare-diagnostics/api/v1/staff/walk-ins").header("Idempotency-Key", UUID.randomUUID())
                .contentType("application/json").content(admission).with(csrf())).andExpect(status().isUnauthorized());
        mvc.perform(post("/t/citycare-diagnostics/api/v1/staff/walk-ins").session(session).header("Idempotency-Key", UUID.randomUUID())
                .contentType("application/json").content(admission)).andExpect(status().isForbidden());
        var response = mvc.perform(post("/t/citycare-diagnostics/api/v1/staff/walk-ins").session(session).with(csrf())
                .header("Idempotency-Key", UUID.randomUUID()).contentType("application/json").content(admission))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.status").value("WAITING"))
                .andExpect(header().string("Cache-Control", org.hamcrest.Matchers.containsString("no-store")))
                .andReturn().getResponse();
        String ticket = json.readTree(response.getContentAsString()).get("ticketId").asText();
        mvc.perform(get("/t/citycare-diagnostics/api/v1/tickets/" + ticket).cookie(new Cookie("QN_CUSTOMER", customer())))
                .andExpect(status().isNotFound());
        mvc.perform(post("/t/citycare-diagnostics/api/v1/staff/counters/{id}/call-next", counter).session(session).with(csrf())
                .header("Idempotency-Key", UUID.randomUUID()).contentType("application/json")
                .content("{\"ticketId\":\"" + ticket + "\"}")).andExpect(status().isBadRequest());
        var called = mvc.perform(post("/t/citycare-diagnostics/api/v1/staff/counters/{id}/call-next", counter).session(session).with(csrf())
                .header("Idempotency-Key", UUID.randomUUID()).contentType("application/json").content("{}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.outcome").value("FIFO_ORDER"))
                .andReturn().getResponse();
        String assignment = json.readTree(called.getContentAsString()).get("assignment").get("assignmentId").asText();
        mvc.perform(post("/t/citycare-diagnostics/api/v1/staff/assignments/{id}/start", assignment).session(session).with(csrf())
                .header("Idempotency-Key", UUID.randomUUID()).contentType("application/json")
                .content("{\"expectedState\":\"CALLED\"}")).andExpect(status().isForbidden());
    }

    @Test
    void customerPagesRenderAndPrivateProjectionKeepsAuthoritySeparate() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk()).andExpect(view().name("home"));
        mvc.perform(get("/t/citycare-diagnostics/demo")).andExpect(status().isOk()).andExpect(view().name("demo"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Synthetic demonstration")));
        mvc.perform(get("/t/citycare-diagnostics/book")).andExpect(status().isOk()).andExpect(view().name("book"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("/assets/journey.js")))
                .andExpect(header().string("Content-Security-Policy",
                        org.hamcrest.Matchers.allOf(org.hamcrest.Matchers.containsString("connect-src 'self'"),
                                org.hamcrest.Matchers.containsString("img-src 'self' data:"))));
        mvc.perform(get("/t/citycare-diagnostics/access")).andExpect(status().isOk()).andExpect(view().name("access"));
        mvc.perform(get("/t/citycare-diagnostics/my-visits")).andExpect(status().isOk()).andExpect(view().name("my-visits"))
                .andExpect(header().string("Cache-Control", org.hamcrest.Matchers.containsString("no-store")));
        mvc.perform(get("/assets/journey.js")).andExpect(status().isOk());
        mvc.perform(get("/t/citycare-diagnostics/api/v1/catalog/calendar")).andExpect(status().isOk())
                .andExpect(jsonPath("$.firstDate").value(DAY.toString()));
        var htmlServices = mvc.perform(get("/t/citycare-diagnostics/api/v1/catalog/services")).andExpect(status().isOk()).andReturn();
        assertThat(htmlServices.getResponse().getContentAsString()).contains("General Registration");

        var selected = option("REGISTRATION", 0);
        String owner = customer();
        var booked = booking.book(est, owner, selected, UUID.randomUUID());
        UUID id = booked.booking().id();
        String secret = booked.delivery().grants().getFirst().secret();
        mvc.perform(get("/t/citycare-diagnostics/booking/{id}", id)).andExpect(status().isUnauthorized());
        mvc.perform(get("/t/citycare-diagnostics/booking/{id}", id).cookie(new Cookie("QN_CUSTOMER", customer())))
                .andExpect(status().isNotFound());
        Cookie viewer = new Cookie("QN_CUSTOMER", customer());
        String exchange = json.writeValueAsString(java.util.Map.of("secret", secret, "scope", "VIEW"));
        mvc.perform(post("/t/citycare-diagnostics/api/v1/customer/credentials/exchange").cookie(viewer).with(csrf())
                .contentType("application/json").content(exchange)).andExpect(status().isOk())
                .andExpect(jsonPath("$.bookingId").value(id.toString()));
        var page = mvc.perform(get("/t/citycare-diagnostics/booking/{id}", id).cookie(viewer)).andExpect(status().isOk())
                .andExpect(view().name("tracking"))
                .andExpect(header().string("Cache-Control", org.hamcrest.Matchers.containsString("no-store")))
                .andReturn().getResponse().getContentAsString();
        assertThat(page).doesNotContain(secret);
        long outcomes = count("SELECT COUNT(*) FROM operation_outcome");
        mvc.perform(get("/t/citycare-diagnostics/api/v1/bookings/{id}", id).cookie(viewer)).andExpect(status().isOk())
                .andExpect(jsonPath("$.manage").value(false)).andExpect(jsonPath("$.status").value("CONFIRMED"))
                .andExpect(jsonPath("$.service").value("General Registration"))
                .andExpect(jsonPath("$.mode").value("TIME_WINDOW_BASED"));
        mvc.perform(post("/t/citycare-diagnostics/api/v1/bookings/{id}/cancel", id).cookie(viewer).with(csrf())
                .header("Idempotency-Key", UUID.randomUUID())).andExpect(status().isNotFound());
        assertThat(count("SELECT COUNT(*) FROM operation_outcome")).isEqualTo(outcomes);
        mvc.perform(get("/t/citycare-diagnostics/api/v1/bookings/{id}", id).cookie(new Cookie("QN_CUSTOMER", owner)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.manage").value(true));
    }

    @Test
    void customerCatalogExposesAuthoritativeModeForBothBookingJourneys() throws Exception {
        var timeSessions = mvc.perform(get("/t/citycare-diagnostics/api/v1/catalog/services/{service}/sessions", "REGISTRATION")
                .param("date", DAY.toString())).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertThat(timeSessions).contains("TIME_WINDOW_BASED");
        Selection sequence = sequenceFixture();
        var sequenceSessions = mvc.perform(get("/t/citycare-diagnostics/api/v1/catalog/services/{service}/sessions", sequence.service())
                .param("date", DAY.toString())).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertThat(sequenceSessions).contains(sequence.sessionId().toString(), "SEQUENCE_BASED");
        var availability = inventory.availability(est, sequence.sessionId(), sequence.service(), sequence.date(), clock.instant());
        assertThat(availability).hasSize(1);
        String sequenceOwner = customer();
        var receipt = booking.book(est, sequenceOwner, sequence, UUID.randomUUID());
        assertThat(receipt.booking().displayNumber()).isNotNull();
        mvc.perform(get("/t/citycare-diagnostics/api/v1/bookings/{id}", receipt.booking().id()).cookie(new Cookie("QN_CUSTOMER", sequenceOwner)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.mode").value("SEQUENCE_BASED"))
                .andExpect(jsonPath("$.displayNumber").value(receipt.booking().displayNumber()));
    }

    @Test
    void myVisitsListsOnlyExplicitlyBoundResourcesAndReportsAuthoritativeAllowance() throws Exception {
        Selection selected = option("REGISTRATION",0);
        String owner = customer();
        Receipt receipt = booking.book(est, owner, selected, UUID.randomUUID());
        Cookie ownerCookie = new Cookie("QN_CUSTOMER",owner);
        Cookie viewerCookie = new Cookie("QN_CUSTOMER",customer());
        booking.exchange(est,viewerCookie.getValue(),receipt.delivery().grants().getFirst().secret(),Scope.VIEW);
        Cookie unrelatedCookie = new Cookie("QN_CUSTOMER",customer());

        mvc.perform(get("/t/citycare-diagnostics/api/v1/customer/visits"))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/t/citycare-diagnostics/api/v1/customer/visits").cookie(unrelatedCookie))
                .andExpect(status().isOk()).andExpect(header().string("Cache-Control",org.hamcrest.Matchers.containsString("no-store")))
                .andExpect(jsonPath("$.allowance.active").value(0)).andExpect(jsonPath("$.allowance.maximum").value(3))
                .andExpect(jsonPath("$.visits").isEmpty());
        mvc.perform(get("/t/citycare-diagnostics/api/v1/customer/visits").cookie(viewerCookie))
                .andExpect(status().isOk()).andExpect(jsonPath("$.allowance.active").value(0))
                .andExpect(jsonPath("$.visits.length()").value(1))
                .andExpect(jsonPath("$.visits[0].manage").value(false))
                .andExpect(jsonPath("$.visits[0].mode").value("TIME_WINDOW_BASED"))
                .andExpect(jsonPath("$.visits[0].viewCredentialId").doesNotExist())
                .andExpect(jsonPath("$.visits[0].manageCredentialId").doesNotExist());
        String ownerVisits = mvc.perform(get("/t/citycare-diagnostics/api/v1/customer/visits").cookie(ownerCookie))
                .andExpect(status().isOk()).andExpect(jsonPath("$.allowance.active").value(1))
                .andExpect(jsonPath("$.allowance.maximum").value(3)).andExpect(jsonPath("$.visits.length()").value(1))
                .andExpect(jsonPath("$.visits[0].bookingId").value(receipt.booking().id().toString()))
                .andExpect(jsonPath("$.visits[0].manage").value(true))
                .andExpect(jsonPath("$.visits[0].viewCredentialId").isNotEmpty())
                .andExpect(jsonPath("$.visits[0].manageCredentialId").isNotEmpty())
                .andReturn().getResponse().getContentAsString();

        var viewGrant = receipt.delivery().grants().getFirst();
        assertThat(ownerVisits).doesNotContain(viewGrant.secret(),receipt.delivery().grants().get(1).secret());
        var replacementBody = java.util.Map.of("expectedCredentialId",viewGrant.credentialId(),"scope","VIEW","reason","LOST");
        mvc.perform(post("/t/citycare-diagnostics/api/v1/customer/credentials/{id}/replace",viewGrant.credentialId()).cookie(ownerCookie)
                .header("Idempotency-Key",UUID.randomUUID()).contentType("application/json")
                .content(json.writeValueAsString(replacementBody))).andExpect(status().isForbidden());
        mvc.perform(post("/t/citycare-diagnostics/api/v1/customer/credentials/{id}/replace",viewGrant.credentialId()).cookie(viewerCookie).with(csrf())
                .header("Idempotency-Key",UUID.randomUUID()).contentType("application/json")
                .content(json.writeValueAsString(replacementBody))).andExpect(status().isNotFound());
        UUID replacementKey = UUID.randomUUID();
        var replaced = mvc.perform(post("/t/citycare-diagnostics/api/v1/customer/credentials/{id}/replace",viewGrant.credentialId()).cookie(ownerCookie).with(csrf())
                .header("Idempotency-Key",replacementKey).contentType("application/json")
                .content(json.writeValueAsString(replacementBody))).andExpect(status().isOk())
                .andExpect(jsonPath("$.credentialDelivery").value("AVAILABLE"))
                .andExpect(jsonPath("$.credentialId").isNotEmpty()).andReturn().getResponse();
        UUID newCredential = UUID.fromString(json.readTree(replaced.getContentAsString()).get("credentialId").asText());
        assertThat(newCredential).isNotEqualTo(viewGrant.credentialId());
        mvc.perform(get("/t/citycare-diagnostics/api/v1/customer/visits").cookie(ownerCookie))
                .andExpect(status().isOk()).andExpect(jsonPath("$.visits[0].viewCredentialId").value(newCredential.toString()));
        mvc.perform(post("/t/citycare-diagnostics/api/v1/customer/credentials/{id}/replace",viewGrant.credentialId()).cookie(ownerCookie).with(csrf())
                .header("Idempotency-Key",UUID.randomUUID()).contentType("application/json")
                .content(json.writeValueAsString(replacementBody))).andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CREDENTIAL_VERSION_CONFLICT"));
        booking.cancel(est,owner,null,receipt.booking().id(),CancellationReason.CUSTOMER_REQUEST,UUID.randomUUID());
        mvc.perform(get("/t/citycare-diagnostics/api/v1/customer/visits").cookie(ownerCookie))
                .andExpect(status().isOk()).andExpect(jsonPath("$.allowance.active").value(0))
                .andExpect(jsonPath("$.visits[0].reservationStatus").value("CANCELLED"));
    }

    @Test
    void privateHtmlAndJsonStatusShareTheApprovedCustomerBudget() throws Exception {
        var selected = option("REGISTRATION", 0);
        Cookie customer = new Cookie("QN_CUSTOMER", customer());
        UUID bookingId = booking.book(est, customer.getValue(), selected, UUID.randomUUID()).booking().id();
        clock.set(inventory.window(est, selected.sessionId(), selected.inventoryId(), selected.service()).start());
        var walkIn = queue.walk(est.id(), principal("RECEPTIONIST"), admission(selected), UUID.randomUUID());
        booking.exchange(est, customer.getValue(), walkIn.delivery().grants().getFirst().secret(), Scope.VIEW);
        UUID ticketId = walkIn.ticket().ticketId();

        for (int i = 0; i < 14; i++) {
            mvc.perform(get("/t/citycare-diagnostics/booking/{id}", bookingId).cookie(customer)).andExpect(status().isOk());
            mvc.perform(get("/t/citycare-diagnostics/api/v1/bookings/{id}", bookingId).cookie(customer)).andExpect(status().isOk());
        }
        mvc.perform(get("/t/citycare-diagnostics/ticket/{id}", ticketId).cookie(customer)).andExpect(status().isOk());
        mvc.perform(get("/t/citycare-diagnostics/api/v1/tickets/{id}", ticketId).cookie(customer)).andExpect(status().isOk());
        mvc.perform(get("/t/citycare-diagnostics/booking/{id}", bookingId).cookie(customer)).andExpect(status().isTooManyRequests())
                .andExpect(header().string("Cache-Control", org.hamcrest.Matchers.containsString("no-store")));
        mvc.perform(get("/t/citycare-diagnostics/ticket/{id}", ticketId).cookie(customer)).andExpect(status().isTooManyRequests());
        mvc.perform(get("/t/citycare-diagnostics/api/v1/bookings/{id}", bookingId).cookie(customer)).andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.code").value("RATE_LIMIT_EXCEEDED"));
        mvc.perform(get("/t/citycare-diagnostics/api/v1/tickets/{id}", ticketId).cookie(customer)).andExpect(status().isTooManyRequests());

        clock.set(clock.instant().plusSeconds(60));
        mvc.perform(get("/t/citycare-diagnostics/ticket/{id}", ticketId).cookie(customer)).andExpect(status().isOk());
    }

    @Test
    void repeatedCredentialExchangeHasIndependentBudgetAndExactRetryAfter() throws Exception {
        var selected = option("REGISTRATION", 0);
        Cookie customer = new Cookie("QN_CUSTOMER", customer());
        var receipt = booking.book(est, customer.getValue(), selected, UUID.randomUUID());
        String secret = receipt.delivery().grants().getFirst().secret();
        String body = json.writeValueAsString(java.util.Map.of("secret", secret, "scope", "VIEW"));
        String route = "/t/citycare-diagnostics/api/v1/customer/credentials/exchange";
        for (int attempt = 0; attempt < 10; attempt++) {
            mvc.perform(post(route).cookie(customer).with(csrf()).with(req -> { req.setRemoteAddr("192.0.2.43"); return req; })
                    .contentType("application/json").content(body)).andExpect(status().isOk());
        }
        mvc.perform(post(route).cookie(customer).with(csrf()).with(req -> { req.setRemoteAddr("192.0.2.43"); return req; })
                .contentType("application/json").content(body)).andExpect(status().isTooManyRequests())
                .andExpect(header().string("Retry-After", "60"))
                .andExpect(jsonPath("$.code").value("RATE_LIMIT_EXCEEDED"))
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString(secret))));
        clock.set(clock.instant().plusSeconds(59));
        mvc.perform(post(route).cookie(customer).with(csrf()).with(req -> { req.setRemoteAddr("192.0.2.43"); return req; })
                .contentType("application/json").content(body)).andExpect(status().isTooManyRequests())
                .andExpect(header().string("Retry-After", "1"));
        clock.set(clock.instant().plusSeconds(1));
        mvc.perform(post(route).cookie(customer).with(csrf()).with(req -> { req.setRemoteAddr("192.0.2.43"); return req; })
                .contentType("application/json").content(body)).andExpect(status().isOk());
    }

    @Test
    void scopedStaffPagesLookupAndPollingDoNotMutateQueue() throws Exception {
        mvc.perform(get("/t/citycare-diagnostics/staff/reception")).andExpect(redirectedUrl("/t/citycare-diagnostics/staff/login"));
        UUID counter = counter("C1");
        UUID other = counter("C2");
        String password = UUID.randomUUID().toString();
        var reception = principal("RECEPTIONIST", counter);
        var supervisor = principal("SUPERVISOR");
        var admin = principal("ADMINISTRATOR");
        for (var user : List.of(reception, supervisor, admin)) {
            jdbc.update("UPDATE staff_account SET password_hash=? WHERE id=?", passwords.encode(password), bytes(user.id()));
        }
        var receptionSession = signIn(reception.getUsername(), password);
        var supervisorSession = signIn(supervisor.getUsername(), password);
        var adminSession = signIn(admin.getUsername(), password);
        mvc.perform(get("/t/citycare-diagnostics/staff/reception").session(receptionSession)).andExpect(status().isOk())
                .andExpect(view().name("reception"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("id=\"receipt-card-template\"")));
        mvc.perform(get("/t/citycare-diagnostics/staff/reception").session(supervisorSession)).andExpect(status().isForbidden());
        mvc.perform(get("/t/citycare-diagnostics/staff/counters/{id}", other).session(receptionSession)).andExpect(status().isForbidden());
        mvc.perform(get("/t/citycare-diagnostics/staff/operations").session(supervisorSession)).andExpect(status().isOk());
        mvc.perform(get("/t/citycare-diagnostics/staff/operations").session(adminSession)).andExpect(status().isForbidden());
        mvc.perform(get("/t/citycare-diagnostics/staff/admin").session(adminSession)).andExpect(status().isOk());
        var selected = option("REGISTRATION", 0);
        Receipt booked = booking.book(est, customer(), selected, UUID.randomUUID());
        mvc.perform(get("/t/citycare-diagnostics/api/v1/staff/bookings/lookup").session(receptionSession)
                .param("reference", booked.booking().bookingReference())).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED")).andExpect(jsonPath("$.delivery").doesNotExist());
        mvc.perform(get("/t/citycare-diagnostics/api/v1/staff/dashboard").session(receptionSession).param("counter", counter.toString()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.counters[0].occupancy").value("IDLE"))
                .andExpect(jsonPath("$.mayServe").value(false));
        mvc.perform(get("/t/citycare-diagnostics/api/v1/staff/dashboard").session(supervisorSession).param("counter", other.toString()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.mayCall").value(false));
        assertThat(count("SELECT COUNT(*) FROM ticket")).isZero();
        assertThat(count("SELECT COUNT(*) FROM dispatch_record")).isZero();
        jdbc.update("DELETE FROM staff_counter WHERE staff_id=?", bytes(reception.id()));
        mvc.perform(get("/t/citycare-diagnostics/api/v1/staff/dashboard").session(receptionSession).param("counter", counter.toString()))
                .andExpect(status().isForbidden());
    }

    @Test
    void disruptionPlannedPausePreservesExistingWorkAndExcludesSingleAndCoordinatedDispatch() {
        var selected = option("REGISTRATION", 0);
        clock.set(inventory.window(est, selected.sessionId(), selected.inventoryId(), selected.service()).start());
        UUID c1 = counter("C1");
        UUID c2 = counter("C2");
        var operator = principal("COUNTER_OPERATOR", c1, c2);
        var supervisor = principal("SUPERVISOR");
        var reception = principal("RECEPTIONIST", c1);
        assertProblem(403, () -> queue.counterMode(est.id(), reception, c1, OPEN, PAUSED, PLANNED_PAUSE, UUID.randomUUID()));
        assertProblem(403, () -> queue.counterMode(est.id(), operator, c1, OPEN, CLOSED, OPERATIONAL_DISRUPTION, UUID.randomUUID()));
        assertThat(queue.counterMode(est.id(), operator, c2, OPEN, PAUSED, PLANNED_PAUSE, UUID.randomUUID()).occupancy()).isEqualTo("IDLE");
        UUID ticket = walkTicket(reception, selected);
        assertProblem(409, () -> queue.callNext(est.id(), operator, c2, UUID.randomUUID()));
        assertProblem(409, () -> queue.coordinate(est.id(), supervisor, List.of(c1, c2), UUID.randomUUID()));
        assertThat(count("SELECT COUNT(*) FROM dispatch_record")).isZero();

        var call = queue.callNext(est.id(), operator, c1, UUID.randomUUID()).assignment();
        UUID future = option("REGISTRATION", 1).inventoryId();
        assertThat(inventory.availability(est, selected.sessionId(), selected.service(), selected.date(), clock.instant()))
                .anyMatch(option -> option.inventoryId().equals(future));
        UUID pauseKey = UUID.randomUUID();
        var paused = queue.counterMode(est.id(), operator, c1, OPEN, PAUSED, PLANNED_PAUSE, pauseKey);
        assertThat(paused.occupancy()).isEqualTo("CALLED");
        assertThat(queue.counterMode(est.id(), operator, c1, OPEN, PAUSED, PLANNED_PAUSE, pauseKey)).isEqualTo(paused);
        assertProblem(409, () -> queue.counterMode(est.id(), operator, c1, PAUSED, OPEN, OPERATION_RESTORED, pauseKey));
        assertThat(count("SELECT COUNT(*) FROM business_audit WHERE action='COUNTER_MODE' AND target_id=?", bytes(c1))).isOne();
        assertProblem(409, () -> queue.coordinate(est.id(), supervisor, List.of(c1), UUID.randomUUID()));
        finishCall(operator, call);
        assertThat(count("SELECT COUNT(*) FROM ticket WHERE id=? AND status='COMPLETED'", bytes(ticket))).isOne();
        assertThat(queue.counterMode(est.id(), operator, c1, PAUSED, OPEN, OPERATION_RESTORED, UUID.randomUUID()).occupancy())
                .isEqualTo("IDLE");
    }

    @Test
    void disruptionControlledReleasePreservesEpisodeAndHistoricalBypasses() {
        var selected = option("REGISTRATION", 0);
        clock.set(inventory.window(est, selected.sessionId(), selected.inventoryId(), selected.service()).start());
        UUID c1 = counter("C1");
        UUID c2 = counter("C2");
        var operator = principal("COUNTER_OPERATOR", c1, c2);
        var supervisor = principal("SUPERVISOR");
        var reception = principal("RECEPTIONIST");
        UUID ticket = walkTicket(reception, selected);
        for (int i = 0; i < 2; i++) {
            grantPriority(supervisor, walkTicket(reception, selected));
            finishCall(operator, queue.callNext(est.id(), operator, c1, UUID.randomUUID()).assignment());
        }
        var episode = jdbc.queryForMap("SELECT episode_seq,started_at,ordinary_tally,protected_at FROM eligibility_episode WHERE active_ticket_id=?", bytes(ticket));
        var call = queue.callNext(est.id(), operator, c1, UUID.randomUUID());
        assertThat(call.outcome()).isEqualTo("FAIRNESS_PROTECTION");
        clock.set(clock.instant().plusSeconds(10));
        UUID close = UUID.randomUUID();
        auditFailure("RELEASE", () -> queue.counterMode(est.id(), supervisor, c1, OPEN, CLOSED, OPERATIONAL_DISRUPTION, close));
        assertThat(count("SELECT COUNT(*) FROM counter WHERE id=? AND operational_state='OPEN'", bytes(c1))).isOne();
        assertThat(count("SELECT COUNT(*) FROM assignment WHERE id=? AND status='CALLED'", bytes(call.assignment().assignmentId()))).isOne();
        assertThat(queue.counterMode(est.id(), supervisor, c1, OPEN, CLOSED, OPERATIONAL_DISRUPTION, close).occupancy())
                .isEqualTo("IDLE");
        assertThat(jdbc.queryForMap("SELECT episode_seq,started_at,ordinary_tally,protected_at FROM eligibility_episode WHERE active_ticket_id=?", bytes(ticket))).isEqualTo(episode);
        clock.set(call.assignment().startBefore());
        queue.reconcile(est.id(), call.assignment().assignmentId());
        assertThat(count("SELECT COUNT(*) FROM assignment WHERE status='RELEASED' AND started_at IS NULL")).isOne();
        assertThat(count("SELECT COUNT(*) FROM business_audit WHERE action='MISS'")).isZero();
        assertThat(count("SELECT COUNT(*) FROM bypass_event")).isEqualTo(2);
        var next = queue.callNext(est.id(), operator, c2, UUID.randomUUID());
        assertThat(next.outcome()).isEqualTo("FAIRNESS_PROTECTION");
        assertThat(next.assignment().ticketId()).isEqualTo(ticket);
        assertThat(next.assignment().displayNumber()).isEqualTo(call.assignment().displayNumber());
        assertThat(next.assignment().assignmentId()).isNotEqualTo(call.assignment().assignmentId());
    }

    @Test
    void disruptionHeldAssignmentNeedsSupervisorAndPreservesObservedServiceTimes() {
        var selected = option("REGISTRATION", 0);
        clock.set(inventory.window(est, selected.sessionId(), selected.inventoryId(), selected.service()).start());
        UUID c1 = counter("C1");
        UUID c2 = counter("C2");
        var operator = principal("COUNTER_OPERATOR", c1, c2);
        var supervisor = principal("SUPERVISOR");
        var reception = principal("RECEPTIONIST");
        walkTicket(reception, selected);
        var call = queue.callNext(est.id(), operator, c1, UUID.randomUUID()).assignment();
        queue.start(est.id(), operator, call.assignmentId(), ExpectedState.CALLED, UUID.randomUUID());
        Instant started = clock.instant();
        clock.set(started.plusSeconds(5));
        UUID interruptKey = UUID.randomUUID();
        assertProblem(403, () -> queue.interrupt(est.id(), reception, call.assignmentId(), OPERATIONAL_DISRUPTION, interruptKey));
        var held = queue.interrupt(est.id(), operator, call.assignmentId(), OPERATIONAL_DISRUPTION, interruptKey);
        assertThat(held.status()).isEqualTo("INTERRUPTED");
        assertThat(queue.interrupt(est.id(), operator, call.assignmentId(), OPERATIONAL_DISRUPTION, interruptKey)).isEqualTo(held);
        assertProblem(409, () -> queue.resolve(est.id(), supervisor, call.assignmentId(), RESUME, SAME_ATTEMPT_SAFE, true, null, UUID.randomUUID()));
        assertThat(queue.counterMode(est.id(), operator, c1, PAUSED, OPEN, OPERATION_RESTORED, UUID.randomUUID()).occupancy())
                .isEqualTo("INTERRUPTED");
        assertProblem(409, () -> queue.callNext(est.id(), operator, c1, UUID.randomUUID()));
        assertProblem(409, () -> queue.coordinate(est.id(), supervisor, List.of(c1, c2), UUID.randomUUID()));
        assertThat(queue.callNext(est.id(), operator, c2, UUID.randomUUID()).assignment()).isNull();
        assertProblem(403, () -> queue.resolve(est.id(), operator, call.assignmentId(), RESUME, SAME_ATTEMPT_SAFE, true, null, UUID.randomUUID()));
        assertProblem(409, () -> queue.resolve(est.id(), supervisor, call.assignmentId(), RESUME, SAME_ATTEMPT_SAFE, false, null, UUID.randomUUID()));

        UUID resumeKey = UUID.randomUUID();
        var resumed = queue.resolve(est.id(), supervisor, call.assignmentId(), RESUME, SAME_ATTEMPT_SAFE, true, null, resumeKey);
        assertThat(resumed.assignmentId()).isEqualTo(call.assignmentId());
        assertThat(resumed.status()).isEqualTo("IN_SERVICE");
        assertThat(queue.resolve(est.id(), supervisor, call.assignmentId(), RESUME, SAME_ATTEMPT_SAFE, true, null, resumeKey)).isEqualTo(resumed);
        assertProblem(409, () -> queue.resolve(est.id(), supervisor, call.assignmentId(), ABORT, SERVICE_ABORTED, true, null, resumeKey));

        clock.set(started.plusSeconds(10));
        queue.counterMode(est.id(), supervisor, c1, OPEN, CLOSED, OPERATIONAL_DISRUPTION, UUID.randomUUID());
        clock.set(started.plusSeconds(20));
        assertProblem(409, () -> queue.resolve(est.id(), supervisor, call.assignmentId(), COMPLETE,
                ACTUAL_COMPLETION_VERIFIED, true, started.minusSeconds(1), UUID.randomUUID()));
        assertThat(queue.resolve(est.id(), supervisor, call.assignmentId(), COMPLETE, ACTUAL_COMPLETION_VERIFIED,
                true, started.plusSeconds(12), UUID.randomUUID()).status()).isEqualTo("COMPLETED");
        assertThat(jdbc.queryForObject("SELECT started_at FROM assignment WHERE id=?", java.sql.Timestamp.class,
                bytes(call.assignmentId())).toInstant()).isEqualTo(started);
        assertThat(jdbc.queryForObject("SELECT ended_at FROM assignment WHERE id=?", java.sql.Timestamp.class,
                bytes(call.assignmentId())).toInstant()).isEqualTo(started.plusSeconds(12));
        assertThat(count("SELECT COUNT(*) FROM assignment WHERE active_ticket_id IS NOT NULL")).isZero();
        assertThat(count("SELECT COUNT(*) FROM business_audit WHERE action='INTERRUPT' AND target_id=?", bytes(call.assignmentId()))).isEqualTo(2);
    }

    @Test
    void disruptionRequeueAndAbortPreserveClaimQuotaAndRequireNewAttempt() {
        var selected = option("REGISTRATION", 0);
        var window = inventory.window(est, selected.sessionId(), selected.inventoryId(), selected.service());
        UUID reservation = booking.book(est, customer(), selected, UUID.randomUUID()).booking().id();
        clock.set(window.start());
        UUID c1 = counter("C1");
        UUID c2 = counter("C2");
        var operator = principal("COUNTER_OPERATOR", c1, c2);
        var supervisor = principal("SUPERVISOR");
        UUID ticket = queue.claim(est.id(), principal("RECEPTIONIST"), reservation, admission(selected), UUID.randomUUID()).ticket().ticketId();
        var first = queue.callNext(est.id(), operator, c1, UUID.randomUUID()).assignment();
        queue.start(est.id(), operator, first.assignmentId(), ExpectedState.CALLED, UUID.randomUUID());
        queue.interrupt(est.id(), operator, first.assignmentId(), OPERATIONAL_DISRUPTION, UUID.randomUUID());
        long episode = jdbc.queryForObject("SELECT episode_seq FROM eligibility_episode WHERE active_ticket_id=?", Long.class, bytes(ticket));
        UUID requeueKey = UUID.randomUUID();
        auditFailure("RESOLVE", () -> queue.resolve(est.id(), supervisor, first.assignmentId(), REQUEUE, NEW_ATTEMPT_SAFE, true, null, requeueKey));
        assertThat(count("SELECT COUNT(*) FROM assignment WHERE active_ticket_id=? AND status='INTERRUPTED'", bytes(ticket))).isOne();
        assertThat(queue.resolve(est.id(), supervisor, first.assignmentId(), REQUEUE, NEW_ATTEMPT_SAFE, true, null, requeueKey).status()).isEqualTo("RELEASED");
        assertThat(jdbc.queryForObject("SELECT episode_seq FROM eligibility_episode WHERE active_ticket_id=?", Long.class, bytes(ticket))).isEqualTo(episode);
        var second = queue.callNext(est.id(), operator, c2, UUID.randomUUID()).assignment();
        assertThat(second.ticketId()).isEqualTo(ticket);
        assertThat(second.displayNumber()).isEqualTo(first.displayNumber());
        assertThat(second.assignmentId()).isNotEqualTo(first.assignmentId());
        queue.start(est.id(), operator, second.assignmentId(), ExpectedState.CALLED, UUID.randomUUID());
        queue.interrupt(est.id(), operator, second.assignmentId(), OPERATIONAL_DISRUPTION, UUID.randomUUID());
        assertThat(queue.resolve(est.id(), supervisor, second.assignmentId(), ABORT, SERVICE_ABORTED, true, null, UUID.randomUUID()).status())
                .isEqualTo("ABORTED");
        assertThat(count("SELECT COUNT(*) FROM reservation WHERE id=? AND status='WITHDRAWN'", bytes(reservation))).isOne();
        assertThat(count("SELECT COUNT(*) FROM eligibility_episode WHERE active_ticket_id=?", bytes(ticket))).isZero();
        assertThat(count("SELECT COUNT(*) FROM quota_movement WHERE reservation_id=? AND kind='RELEASE'", bytes(reservation))).isZero();
        assertThat(used(selected)).isOne();
    }

    @Test
    void disruptionRevalidatesStaffedCapacityAndPreservesConfirmedGrace() {
        var selected = option("COLLECTION", 0);
        var window = inventory.window(est, selected.sessionId(), selected.inventoryId(), selected.service());
        var future = option("COLLECTION", 1);
        String customer = customer();
        var booked = booking.book(est, customer, selected, UUID.randomUUID()).booking();
        UUID c1 = counter("C1");
        var supervisor = principal("SUPERVISOR");
        var operator = principal("COUNTER_OPERATOR", c1);
        queue.counterMode(est.id(), operator, c1, OPEN, PAUSED, PLANNED_PAUSE, UUID.randomUUID());
        assertThat(inventory.sessions(est, selected.service(), selected.date(), clock.instant()).getFirst().capacityReduced()).isTrue();
        assertThat(inventory.availability(est, selected.sessionId(), selected.service(), selected.date(), clock.instant())).isEmpty();
        assertProblem(409, () -> booking.book(est, customer(), future, UUID.randomUUID()));
        var registration = option("REGISTRATION", 1);
        for (int i = 0; i < 3; i++) {
            booking.book(est, customer(), registration, UUID.randomUUID());
        }
        assertProblem(409, () -> booking.book(est, customer(), registration, UUID.randomUUID()));
        assertThat(booking.status(est, customer, booked.id(), clock.instant()).claimDeadline()).isEqualTo(booked.claimDeadline());
        assertThat(workspace.booking(est, booked.id(), customer).capacityReduced()).isTrue();
        queue.counterMode(est.id(), operator, c1, PAUSED, OPEN, OPERATION_RESTORED, UUID.randomUUID());
        assertThat(inventory.availability(est, selected.sessionId(), selected.service(), selected.date(), clock.instant()))
                .anyMatch(option -> option.inventoryId().equals(future.inventoryId()));
        booking.book(est, customer(), registration, UUID.randomUUID());
        assertThat(workspace.booking(est, booked.id(), customer).capacityReduced()).isFalse();

        queue.counterMode(est.id(), supervisor, c1, OPEN, CLOSED, OPERATIONAL_DISRUPTION, UUID.randomUUID());
        clock.set(window.deadline().minusSeconds(1));
        assertThat(queue.claim(est.id(), principal("RECEPTIONIST"), booked.id(), admission(selected), UUID.randomUUID()).ticket().status())
                .isEqualTo("WAITING");
        assertThat(used(selected)).isOne();
        queue.counterMode(est.id(), supervisor, c1, CLOSED, OPEN, OPERATION_RESTORED, UUID.randomUUID());
        assertProblem(409, () -> booking.book(est, customer(), selected, UUID.randomUUID()));
    }

    @Test
    void disruptionFreezesAndRestoresPerServiceRecoveryWithoutExtraCredits() {
        var selected = option("COLLECTION", 0);
        var window = inventory.window(est, selected.sessionId(), selected.inventoryId(), selected.service());
        clock.set(window.start());
        UUID c1 = counter("C1");
        var operator = principal("COUNTER_OPERATOR", c1);
        var reception = principal("RECEPTIONIST");
        UUID missed = walkTicket(reception, selected);
        var call = queue.callNext(est.id(), operator, c1, UUID.randomUUID()).assignment();
        clock.set(call.startBefore());
        queue.reconcile(est.id(), call.assignmentId());
        queue.returnTicket(est.id(), reception, missed, true, UUID.randomUUID());
        walkTicket(reception, selected);
        finishCall(operator, queue.callNext(est.id(), operator, c1, UUID.randomUUID()).assignment());
        assertRecovery("COLLECTION", 1, 0, true, false);
        UUID pause = UUID.randomUUID();
        queue.counterMode(est.id(), operator, c1, OPEN, PAUSED, PLANNED_PAUSE, pause);
        assertRecovery("COLLECTION", 1, 0, true, true);
        queue.counterMode(est.id(), operator, c1, PAUSED, OPEN, OPERATION_RESTORED, UUID.randomUUID());
        queue.counterMode(est.id(), operator, c1, OPEN, PAUSED, PLANNED_PAUSE, pause);
        assertRecovery("COLLECTION", 1, 0, true, false);
        assertThat(count("SELECT COUNT(*) FROM ticket WHERE id=? AND recovery_kind='MISSED' AND NOT missed_preference_used", bytes(missed))).isOne();
    }

    @Test
    void disruptionRacesWithCallStartAndCompleteWithoutDuplicateService() throws Exception {
        var selected = option("REGISTRATION", 0);
        clock.set(inventory.window(est, selected.sessionId(), selected.inventoryId(), selected.service()).start());
        UUID c1 = counter("C1");
        var operator = principal("COUNTER_OPERATOR", c1);
        var supervisor = principal("SUPERVISOR");
        UUID ticket = walkTicket(principal("RECEPTIONIST"), selected);
        var closingCall = (Callable<Object>) () -> queue.counterMode(est.id(), supervisor, c1, OPEN, CLOSED,
                OPERATIONAL_DISRUPTION, UUID.randomUUID());
        race(closingCall, () -> queue.callNext(est.id(), operator, c1, UUID.randomUUID()));
        assertThat(count("SELECT COUNT(*) FROM assignment WHERE active_counter_id=?", bytes(c1))).isZero();
        assertThat(count("SELECT COUNT(*) FROM ticket WHERE id=? AND status='WAITING'", bytes(ticket))).isOne();

        queue.counterMode(est.id(), supervisor, c1, CLOSED, OPEN, OPERATION_RESTORED, UUID.randomUUID());
        var second = queue.callNext(est.id(), operator, c1, UUID.randomUUID()).assignment();
        race(closingCall, () -> queue.start(est.id(), operator, second.assignmentId(), ExpectedState.CALLED, UUID.randomUUID()));
        String state = jdbc.queryForObject("SELECT status FROM assignment WHERE id=?", String.class, bytes(second.assignmentId()));
        assertThat(state).isIn("RELEASED", "INTERRUPTED");
        queue.counterMode(est.id(), supervisor, c1, CLOSED, OPEN, OPERATION_RESTORED, UUID.randomUUID());
        UUID serving;
        if (state.equals("RELEASED")) {
            serving = queue.callNext(est.id(), operator, c1, UUID.randomUUID()).assignment().assignmentId();
            queue.start(est.id(), operator, serving, ExpectedState.CALLED, UUID.randomUUID());
        } else {
            serving = second.assignmentId();
            queue.resolve(est.id(), supervisor, serving, RESUME, SAME_ATTEMPT_SAFE, true, null, UUID.randomUUID());
        }
        race(closingCall, () -> queue.complete(est.id(), operator, serving, ExpectedState.IN_SERVICE, UUID.randomUUID()));
        assertThat(jdbc.queryForObject("SELECT status FROM assignment WHERE id=?", String.class, bytes(serving)))
                .isIn("COMPLETED", "INTERRUPTED");
        assertThat(count("SELECT COUNT(*) FROM assignment WHERE ticket_id=? AND status IN ('COMPLETED','INTERRUPTED')", bytes(ticket))).isOne();
        assertThat(count("SELECT COUNT(*) FROM assignment WHERE status='MISSED'")).isZero();
    }

    @Test
    void disruptionHttpEnforcesCsrfCurrentRolesAndCounterScope() throws Exception {
        var selected = option("REGISTRATION", 0);
        clock.set(inventory.window(est, selected.sessionId(), selected.inventoryId(), selected.service()).start());
        UUID c1 = counter("C1");
        UUID c2 = counter("C2");
        var operator = principal("COUNTER_OPERATOR", c1);
        var supervisor = principal("SUPERVISOR");
        var reception = principal("RECEPTIONIST", c1);
        jdbc.update("UPDATE staff_account SET password_hash=? WHERE id IN (?,?)", passwords.encode("synthetic-http-only"),
                bytes(operator.id()), bytes(supervisor.id()));
        var operatorSession = signIn(operator.getUsername(), "synthetic-http-only");
        var supervisorSession = signIn(supervisor.getUsername(), "synthetic-http-only");
        var mode = """
                {"expectedState":"OPEN","state":"PAUSED","reason":"PLANNED_PAUSE"}
                """;
        mvc.perform(post("/t/citycare-diagnostics/api/v1/staff/counters/{id}/state", c1).session(operatorSession)
                        .header("Idempotency-Key", UUID.randomUUID()).contentType("application/json").content(mode))
                .andExpect(status().isForbidden());
        mvc.perform(post("/t/citycare-diagnostics/api/v1/staff/counters/{id}/state", c2).session(operatorSession).with(csrf())
                        .header("Idempotency-Key", UUID.randomUUID()).contentType("application/json").content(mode))
                .andExpect(status().isForbidden());
        walkTicket(reception, selected);
        var call = queue.callNext(est.id(), operator, c1, UUID.randomUUID()).assignment();
        var release = """
                {"reason":"ERRONEOUS_ASSIGNMENT"}
                """;
        var key = UUID.randomUUID();
        mvc.perform(post("/t/citycare-diagnostics/api/v1/staff/assignments/{id}/release", call.assignmentId()).session(operatorSession).with(csrf())
                        .header("Idempotency-Key", key).contentType("application/json").content(release))
                .andExpect(status().isForbidden());
        mvc.perform(post("/t/citycare-diagnostics/api/v1/staff/assignments/{id}/release", UUID.randomUUID()).session(operatorSession).with(csrf())
                        .header("Idempotency-Key", key).contentType("application/json").content(release))
                .andExpect(status().isForbidden());
        mvc.perform(post("/t/citycare-diagnostics/api/v1/staff/assignments/{id}/interrupt", UUID.randomUUID()).session(operatorSession).with(csrf())
                        .header("Idempotency-Key", UUID.randomUUID()).contentType("application/json")
                        .content("{\"reason\":\"OPERATIONAL_DISRUPTION\"}"))
                .andExpect(status().isForbidden());
        mvc.perform(post("/t/citycare-diagnostics/api/v1/staff/assignments/{id}/release", call.assignmentId()).session(supervisorSession).with(csrf())
                        .header("Idempotency-Key", key).contentType("application/json").content(release))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("RELEASED"));
        jdbc.update("DELETE FROM staff_role WHERE staff_id=? AND role='SUPERVISOR'", bytes(supervisor.id()));
        mvc.perform(post("/t/citycare-diagnostics/api/v1/staff/assignments/{id}/release", call.assignmentId()).session(supervisorSession).with(csrf())
                        .header("Idempotency-Key", key).contentType("application/json").content(release))
                .andExpect(status().isUnauthorized());
        assertThat(count("SELECT COUNT(*) FROM business_audit WHERE action='RELEASE'")).isOne();
    }

    @Test
    void closure25PreservesGraceAndCompletesExistingServiceBeforeFinalization() {
        var selected = arrivalFixture("TIME_WINDOW_BASED", 30, 10);
        var window = inventory.window(est, selected.sessionId(), selected.inventoryId(), selected.service());
        var confirmed = booking.book(est, customer(), selected, UUID.randomUUID()).booking();
        var expiring = booking.book(est, customer(), selected, UUID.randomUUID()).booking();
        UUID c1 = counter("C1");
        var supervisor = principal("SUPERVISOR");
        var reception = principal("RECEPTIONIST");
        var operator = principal("COUNTER_OPERATOR", c1);
        assertThat(queue.sessions(est.id(), supervisor, DAY).stream()
                .filter(s -> s.sessionId().equals(selected.sessionId())).findFirst().orElseThrow().phase())
                .isEqualTo(SessionPhase.SCHEDULED);
        clock.set(window.start());
        queue.reconcileSessions(est.id());
        jdbc.update("UPDATE operating_session SET ordinary_cutoff_at=? WHERE id=?",
                java.sql.Timestamp.from(window.start().plusSeconds(60)), bytes(selected.sessionId()));
        clock.set(window.start().plusSeconds(60));
        assertProblem(409, () -> queue.walk(est.id(), reception, admission(selected), UUID.randomUUID()));
        clock.set(window.end());
        queue.reconcileSessions(est.id());
        assertProblem(409, () -> queue.finalizeSession(est.id(), supervisor, selected.sessionId(), SESSION_WORK_RESOLVED, UUID.randomUUID()));
        var ticket = queue.claim(est.id(), reception, confirmed.id(), admission(selected), UUID.randomUUID()).ticket();
        var assignment = queue.callNext(est.id(), operator, c1, UUID.randomUUID()).assignment();
        assertThat(assignment.ticketId()).isEqualTo(ticket.ticketId());
        finishCall(operator, assignment);
        clock.set(window.deadline());
        UUID finalizeKey = UUID.randomUUID();
        auditFailure("FINALIZE", () -> queue.finalizeSession(est.id(), supervisor, selected.sessionId(), SESSION_WORK_RESOLVED, finalizeKey));
        assertThat(count("SELECT COUNT(*) FROM reservation WHERE id=? AND status='CONFIRMED'", bytes(expiring.id()))).isOne();
        assertThat(used(selected)).isEqualTo(2);
        var finalized = queue.finalizeSession(est.id(), supervisor, selected.sessionId(), SESSION_WORK_RESOLVED, finalizeKey);
        assertThat(finalized.phase()).isEqualTo(SessionPhase.FINALIZED);
        assertThat(finalized.finalizedAt()).isEqualTo(window.deadline());
        assertThat(queue.finalizeSession(est.id(), supervisor, selected.sessionId(), SESSION_WORK_RESOLVED, finalizeKey)).isEqualTo(finalized);
        assertProblem(409, () -> queue.finalizeSession(est.id(), supervisor, selected.sessionId(), SERVICE_UNAVAILABLE, finalizeKey));
        assertThat(count("SELECT COUNT(*) FROM reservation WHERE id=? AND status='EXPIRED' AND claim_deadline=?", bytes(expiring.id()),
                java.sql.Timestamp.from(window.deadline()))).isOne();
        assertThat(used(selected)).isOne();
        assertThat(count("SELECT COUNT(*) FROM business_audit WHERE action='FINALIZE' AND target_id=?", bytes(selected.sessionId()))).isOne();
    }

    @Test
    void closure25UnservedAndHeldWorkRequireExplicitDisposition() {
        var selected = arrivalFixture("TIME_WINDOW_BASED", 30, 10);
        var window = inventory.window(est, selected.sessionId(), selected.inventoryId(), selected.service());
        UUID booked = booking.book(est, customer(), selected, UUID.randomUUID()).booking().id();
        clock.set(window.start());
        var reception = principal("RECEPTIONIST");
        var supervisor = principal("SUPERVISOR");
        UUID c1 = counter("C1");
        var operator = principal("COUNTER_OPERATOR", c1);
        var active = walkTicket(reception, selected);
        var call = queue.callNext(est.id(), operator, c1, UUID.randomUUID()).assignment();
        assertThat(call.ticketId()).isEqualTo(active);
        queue.start(est.id(), operator, call.assignmentId(), ExpectedState.CALLED, UUID.randomUUID());
        queue.interrupt(est.id(), operator, call.assignmentId(), OPERATIONAL_DISRUPTION, UUID.randomUUID());
        UUID absent = queue.claim(est.id(), reception, booked, admission(selected), UUID.randomUUID()).ticket().ticketId();
        queue.markAbsent(est.id(), reception, absent, true, UUID.randomUUID());
        clock.set(window.end());
        assertThat(queue.unservedCandidates(est.id(), supervisor, selected.sessionId())).singleElement()
                .satisfies(candidate -> assertThat(candidate.status()).isEqualTo("ABSENT"));
        assertProblem(403, () -> queue.resolveUnserved(est.id(), reception, selected.sessionId(), absent, SERVICE_UNAVAILABLE, UUID.randomUUID()));
        assertProblem(409, () -> queue.resolveUnserved(est.id(), supervisor, selected.sessionId(), active, SERVICE_UNAVAILABLE, UUID.randomUUID()));
        queue.resolveUnserved(est.id(), supervisor, selected.sessionId(), absent, SERVICE_UNAVAILABLE, UUID.randomUUID());
        assertThat(count("SELECT COUNT(*) FROM reservation WHERE id=? AND status='WITHDRAWN'", bytes(booked))).isOne();
        assertThat(used(selected)).isOne();
        assertProblem(409, () -> queue.finalizeSession(est.id(), supervisor, selected.sessionId(), SESSION_WORK_RESOLVED, UUID.randomUUID()));
        queue.resolve(est.id(), supervisor, call.assignmentId(), ABORT, SERVICE_ABORTED, true, null, UUID.randomUUID());
        jdbc.update("UPDATE operating_session SET reconciliation_hold=TRUE WHERE id=?", bytes(selected.sessionId()));
        assertProblem(409, () -> queue.finalizeSession(est.id(), supervisor, selected.sessionId(), SESSION_WORK_RESOLVED, UUID.randomUUID()));
        jdbc.update("UPDATE operating_session SET reconciliation_hold=FALSE WHERE id=?", bytes(selected.sessionId()));
        assertThat(queue.finalizeSession(est.id(), supervisor, selected.sessionId(), SESSION_WORK_RESOLVED, UUID.randomUUID()).phase())
                .isEqualTo(SessionPhase.FINALIZED);
    }

    @Test
    void closure25SerializesFinalizationWithClaimDispatchAndCompletion() throws Exception {
        var selected = arrivalFixture("TIME_WINDOW_BASED", 30, 10);
        var window = inventory.window(est, selected.sessionId(), selected.inventoryId(), selected.service());
        UUID booked = booking.book(est, customer(), selected, UUID.randomUUID()).booking().id();
        var supervisor = principal("SUPERVISOR");
        var reception = principal("RECEPTIONIST");
        UUID c1 = counter("C1");
        var operator = principal("COUNTER_OPERATOR", c1);
        var finalize = (Callable<Object>) () -> queue.finalizeSession(est.id(), supervisor, selected.sessionId(), SESSION_WORK_RESOLVED, UUID.randomUUID());
        clock.set(window.end());
        var claim = race(finalize, () -> queue.claim(est.id(), reception, booked, admission(selected), UUID.randomUUID()));
        assertThat(claim.getFirst()).isEqualTo("INVALID_STATE_TRANSITION");
        assertThat(claim.get(1)).isInstanceOf(TicketReceipt.class);
        var dispatched = race(finalize, () -> queue.callNext(est.id(), operator, c1, UUID.randomUUID()));
        assertThat(dispatched.getFirst()).isEqualTo("INVALID_STATE_TRANSITION");
        var call = ((CallResult) dispatched.get(1)).assignment();
        queue.start(est.id(), operator, call.assignmentId(), ExpectedState.CALLED, UUID.randomUUID());
        var completion = race(finalize, () -> queue.complete(est.id(), operator, call.assignmentId(), ExpectedState.IN_SERVICE, UUID.randomUUID()));
        assertThat(completion.get(1)).isInstanceOf(AssignmentStatus.class);
        if (completion.getFirst().equals("INVALID_STATE_TRANSITION")) {
            assertThat(queue.finalizeSession(est.id(), supervisor, selected.sessionId(), SESSION_WORK_RESOLVED, UUID.randomUUID()).phase())
                    .isEqualTo(SessionPhase.FINALIZED);
        }
        assertThat(count("SELECT COUNT(*) FROM assignment WHERE ticket_id=? AND status='COMPLETED'", bytes(call.ticketId()))).isOne();
        assertThat(count("SELECT COUNT(*) FROM business_audit WHERE action='FINALIZE' AND target_id=?", bytes(selected.sessionId()))).isOne();
    }

    @Test
    void closure25CorrectsWrongServiceWithNewAgeAndNoQuotaTransfer() {
        var selected = option("REGISTRATION", 0);
        var window = inventory.window(est, selected.sessionId(), selected.inventoryId(), selected.service());
        String owner = customer();
        UUID reservation = booking.book(est, owner, selected, UUID.randomUUID()).booking().id();
        var reception = principal("RECEPTIONIST");
        var supervisor = principal("SUPERVISOR");
        clock.set(window.start());
        UUID walk = walkTicket(reception, selected);
        var claimed = queue.claim(est.id(), reception, reservation, admission(selected), UUID.randomUUID()).ticket();
        long oldEpisode = jdbc.queryForObject("SELECT episode_seq FROM eligibility_episode WHERE active_ticket_id=?", Long.class, bytes(walk));
        clock.set(window.start().plusSeconds(5));
        var correction = new Correction(WRONG_SERVICE, true, null, selected.sessionId(), "COLLECTION");
        assertProblem(403, () -> queue.correct(est.id(), reception, walk, correction, UUID.randomUUID()));
        UUID key = UUID.randomUUID();
        auditFailure("CORRECT", () -> queue.correct(est.id(), supervisor, claimed.ticketId(), correction, key));
        assertThat(count("SELECT COUNT(*) FROM reservation WHERE id=? AND status='CLAIMED'", bytes(reservation))).isOne();
        assertThat(queue.correct(est.id(), supervisor, walk, correction, UUID.randomUUID()).ticketId()).isEqualTo(walk);
        assertThat(jdbc.queryForObject("SELECT episode_seq FROM eligibility_episode WHERE active_ticket_id=?", Long.class, bytes(walk)))
                .isGreaterThan(oldEpisode);
        assertProblem(409, () -> queue.correct(est.id(), supervisor, walk, correction, UUID.randomUUID()));
        var alternative = queue.correct(est.id(), supervisor, claimed.ticketId(), correction, key);
        assertThat(alternative.ticketId()).isNotEqualTo(claimed.ticketId());
        assertThat(workspace.booking(est, reservation, owner).ticketId()).isEqualTo(alternative.ticketId());
        assertThat(used(selected)).isOne();
        assertThat(used(option("COLLECTION", 0))).isZero();
        assertThat(queue.correct(est.id(), supervisor, claimed.ticketId(), correction, key)).isEqualTo(alternative);
        assertProblem(409, () -> queue.correct(est.id(), supervisor, claimed.ticketId(),
                new Correction(WRONG_SERVICE, false, null, selected.sessionId(), "COLLECTION"), key));
    }

    @Test
    void closure25RepairsErroneousAbsenceAndMissUsingRecordedEpisode() {
        var selected = option("REGISTRATION", 0);
        var window = inventory.window(est, selected.sessionId(), selected.inventoryId(), selected.service());
        var reception = principal("RECEPTIONIST");
        var supervisor = principal("SUPERVISOR");
        UUID c1 = counter("C1");
        var operator = principal("COUNTER_OPERATOR", c1);
        clock.set(window.start());
        UUID ticket = walkTicket(reception, selected);
        for (int i = 0; i < 2; i++) {
            grantPriority(supervisor, walkTicket(reception, selected));
            finishCall(operator, queue.callNext(est.id(), operator, c1, UUID.randomUUID()).assignment());
        }
        String episodeQuery = "SELECT started_at,episode_seq,ordinary_tally,protected_at FROM eligibility_episode WHERE active_ticket_id=?";
        var episode = jdbc.queryForMap(episodeQuery, bytes(ticket));
        clock.set(window.start().plusSeconds(10));
        queue.markAbsent(est.id(), reception, ticket, true, UUID.randomUUID());
        queue.correct(est.id(), supervisor, ticket, new Correction(ABSENCE_RECORDED_IN_ERROR, true, null, null, null), UUID.randomUUID());
        assertThat(jdbc.queryForMap(episodeQuery, bytes(ticket))).isEqualTo(episode);
        var call = queue.callNext(est.id(), operator, c1, UUID.randomUUID());
        assertThat(call.outcome()).isEqualTo("FAIRNESS_PROTECTION");
        clock.set(call.assignment().startBefore());
        queue.reconcile(est.id(), call.assignment().assignmentId());
        queue.correct(est.id(), supervisor, ticket, new Correction(MISSED_TURN_RECORDED_IN_ERROR,
                true, call.assignment().assignmentId(), null, null), UUID.randomUUID());
        assertThat(jdbc.queryForMap(episodeQuery, bytes(ticket))).isEqualTo(episode);
        assertThat(count("SELECT COUNT(*) FROM assignment WHERE id=? AND status='MISSED'", bytes(call.assignment().assignmentId()))).isOne();
        assertThat(count("SELECT COUNT(*) FROM bypass_event")).isEqualTo(2);
        assertThat(count("SELECT COUNT(*) FROM ticket WHERE id=? AND recovery_kind IS NULL", bytes(ticket))).isOne();
    }

    @Test
    void closure25RestoresOnlyProvenRecoveryAndRetainsMistakenStartRecord() {
        var selected = option("REGISTRATION", 0);
        var window = inventory.window(est, selected.sessionId(), selected.inventoryId(), selected.service());
        var reception = principal("RECEPTIONIST");
        var supervisor = principal("SUPERVISOR");
        UUID c1 = counter("C1");
        var operator = principal("COUNTER_OPERATOR", c1);
        clock.set(window.start());
        UUID ticket = walkTicket(reception, selected);
        var ordinary = queue.callNext(est.id(), operator, c1, UUID.randomUUID()).assignment();
        clock.set(ordinary.startBefore());
        queue.reconcile(est.id(), ordinary.assignmentId());
        queue.returnTicket(est.id(), reception, ticket, true, UUID.randomUUID());
        var recovery = queue.callNext(est.id(), operator, c1, UUID.randomUUID()).assignment();
        queue.release(est.id(), supervisor, recovery.assignmentId(), ERRONEOUS_ASSIGNMENT, UUID.randomUUID());
        var restore = new Correction(RECOVERY_WRONGLY_CONSUMED, true, recovery.assignmentId(), null, null);
        queue.correct(est.id(), supervisor, ticket, restore, UUID.randomUUID());
        assertThat(count("SELECT COUNT(*) FROM ticket WHERE id=? AND recovery_kind='MISSED' AND NOT missed_preference_used", bytes(ticket))).isOne();
        assertProblem(409, () -> queue.correct(est.id(), supervisor, ticket, restore, UUID.randomUUID()));
        clock.set(clock.instant().plusSeconds(1));
        var mistaken = queue.callNext(est.id(), operator, c1, UUID.randomUUID()).assignment();
        queue.start(est.id(), operator, mistaken.assignmentId(), ExpectedState.CALLED, UUID.randomUUID());
        var proof = new Correction(START_RECORDED_IN_ERROR, true, mistaken.assignmentId(), null, null);
        assertProblem(409, () -> queue.correct(est.id(), supervisor, ticket, proof, UUID.randomUUID()));
        queue.interrupt(est.id(), operator, mistaken.assignmentId(), OPERATIONAL_DISRUPTION, UUID.randomUUID());
        queue.correct(est.id(), supervisor, ticket, proof, UUID.randomUUID());
        assertThat(count("SELECT COUNT(*) FROM assignment WHERE id=? AND status='RELEASED' AND started_at IS NOT NULL",
                bytes(mistaken.assignmentId()))).isOne();
        assertThat(count("SELECT COUNT(*) FROM dispatch_record WHERE ticket_id=?", bytes(ticket))).isEqualTo(3);
    }

    @Test
    void closure25AdministratorRevocationProtectsLastAdminAndPhysicalWork() {
        var administrator = principal("ADMINISTRATOR");
        var supervisor = principal("SUPERVISOR");
        UUID c1 = counter("C1");
        var operator = principal("COUNTER_OPERATOR", c1);
        var selected = option("REGISTRATION", 0);
        clock.set(inventory.window(est, selected.sessionId(), selected.inventoryId(), selected.service()).start());
        UUID ticket = walkTicket(principal("RECEPTIONIST"), selected);
        var assignment = queue.callNext(est.id(), operator, c1, UUID.randomUUID()).assignment();
        assertProblem(403, () -> queue.start(est.id(), administrator, assignment.assignmentId(), ExpectedState.CALLED, UUID.randomUUID()));
        var change = new StaffAdministration.Change(StaffAdministration.Action.REVOKE_COUNTER,
                StaffAdministration.Reason.COUNTER_GRANT_NO_LONGER_AUTHORIZED, null, c1);
        UUID operation = UUID.randomUUID();
        auditFailure("STAFF_CHANGE", () -> staffAdmin.change(est.id(), administrator, operator.id(), change, operation));
        assertThat(staff.mayOperateCounter(operator, c1)).isTrue();
        staffAdmin.change(est.id(), administrator, operator.id(), change, operation);
        assertProblem(403, () -> queue.start(est.id(), operator, assignment.assignmentId(), ExpectedState.CALLED, UUID.randomUUID()));
        assertThat(count("SELECT COUNT(*) FROM assignment WHERE active_ticket_id=?", bytes(ticket))).isOne();
        assertThat(staffAdmin.audit(est.id(), administrator, true)).anyMatch(e -> e.targetId().equals(operator.id()));
        assertThat(staffAdmin.audit(est.id(), supervisor, false)).noneMatch(e -> e.targetKind().equals("STAFF_ACCOUNT"));
        assertProblem(403, () -> staffAdmin.audit(est.id(), supervisor, true));

        var otherAdmins = jdbc.query("""
                SELECT a.id FROM staff_account a JOIN staff_role r ON r.staff_id=a.id
                WHERE a.est_id=? AND a.id<>? AND a.enabled AND r.role='ADMINISTRATOR'
                """, (rs, row) -> rs.getBytes(1), bytes(est.id()), bytes(administrator.id()));
        otherAdmins.forEach(id -> jdbc.update("UPDATE staff_account SET enabled=FALSE WHERE id=?", id));
        try {
            var remove = new StaffAdministration.Change(StaffAdministration.Action.REVOKE_ROLE, StaffAdministration.Reason.ROLE_NO_LONGER_AUTHORIZED,
                    StaffRole.ADMINISTRATOR, null);
            assertProblem(409, () -> staffAdmin.change(est.id(), administrator, administrator.id(), remove, UUID.randomUUID()));
        } finally {
            otherAdmins.forEach(id -> jdbc.update("UPDATE staff_account SET enabled=TRUE WHERE id=?", id));
        }
    }

    @Test
    void acceptance27AdministratorsProvisionAndGrantScopedAuthority() {
        var admin = principal("ADMINISTRATOR");
        var supervisor = principal("SUPERVISOR");
        String username = "acceptance-" + UUID.randomUUID();
        String password = "synthetic-password-only";
        UUID key = UUID.randomUUID();
        assertProblem(403, () -> staffAdmin.provision(est.id(), supervisor, username, password, StaffRole.RECEPTIONIST, key));
        var account = staffAdmin.provision(est.id(), admin, username, password, StaffRole.RECEPTIONIST, key);
        assertThat(staffAdmin.provision(est.id(), admin, username, password, StaffRole.RECEPTIONIST, key)).isEqualTo(account);
        assertProblem(409, () -> staffAdmin.provision(est.id(), admin, username, "different-test-password", StaffRole.RECEPTIONIST, key));
        String originalOutcome = jdbc.queryForObject("SELECT safe_result FROM operation_outcome WHERE est_id=? AND actor_id=? AND operation='ADMIN_PROVISION' AND client_key=?", String.class, bytes(est.id()), bytes(admin.id()), bytes(key));
        byte[] originalFingerprint = jdbc.queryForObject("SELECT fingerprint FROM operation_outcome WHERE est_id=? AND actor_id=? AND operation='ADMIN_PROVISION' AND client_key=?", byte[].class, bytes(est.id()), bytes(admin.id()), bytes(key));
        jdbc.update("UPDATE operation_outcome SET safe_result=JSON_SET(safe_result,'$.keyId','unavailable-key') WHERE est_id=? AND actor_id=? AND operation='ADMIN_PROVISION' AND client_key=?", bytes(est.id()), bytes(admin.id()), bytes(key));
        assertProblem(503, () -> staffAdmin.provision(est.id(), admin, username, password, StaffRole.RECEPTIONIST, key));
        jdbc.update("UPDATE operation_outcome SET safe_result=JSON_SET(CAST(? AS JSON),'$.format','tenant-provision-hmac-v9') WHERE est_id=? AND actor_id=? AND operation='ADMIN_PROVISION' AND client_key=?", originalOutcome, bytes(est.id()), bytes(admin.id()), bytes(key));
        assertProblem(503, () -> staffAdmin.provision(est.id(), admin, username, password, StaffRole.RECEPTIONIST, key));
        jdbc.update("UPDATE operation_outcome SET safe_result=CAST(? AS JSON), fingerprint=? WHERE est_id=? AND actor_id=? AND operation='ADMIN_PROVISION' AND client_key=?", records.serialize(account), records.fingerprint(List.of(username, StaffRole.RECEPTIONIST)), bytes(est.id()), bytes(admin.id()), bytes(key));
        assertThat(staffAdmin.provision(est.id(), admin, username, password, StaffRole.RECEPTIONIST, key)).isEqualTo(account);
        jdbc.update("UPDATE operation_outcome SET safe_result=CAST(? AS JSON), fingerprint=? WHERE est_id=? AND actor_id=? AND operation='ADMIN_PROVISION' AND client_key=?", originalOutcome, originalFingerprint, bytes(est.id()), bytes(admin.id()), bytes(key));
        jdbc.update("UPDATE staff_account SET password_hash=? WHERE id=?", new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder().encode("new-synthetic-password"), bytes(account.staffId()));
        assertThat(staffAdmin.provision(est.id(), admin, username, password, StaffRole.RECEPTIONIST, key)).isEqualTo(account);
        assertProblem(409, () -> staffAdmin.provision(est.id(), admin, username, password, StaffRole.COUNTER_OPERATOR, key));
        assertThat(count("SELECT COUNT(*) FROM business_audit WHERE est_id=? AND action='ADMIN_PROVISION' AND target_id=?", bytes(est.id()), bytes(account.staffId()))).isOne();
        var grant = new StaffAdministration.Change(StaffAdministration.Action.GRANT_ROLE,
                StaffAdministration.Reason.ROLE_AUTHORIZED, StaffRole.COUNTER_OPERATOR, null);
        assertProblem(409, () -> staffAdmin.change(est.id(), admin, admin.id(), grant, UUID.randomUUID()));
        staffAdmin.change(est.id(), admin, account.staffId(), grant, UUID.randomUUID());
        UUID counter = counter("C1");
        staffAdmin.change(est.id(), admin, account.staffId(), new StaffAdministration.Change(StaffAdministration.Action.GRANT_COUNTER,
                StaffAdministration.Reason.COUNTER_AUTHORIZED, null, counter), UUID.randomUUID());
        assertThat(count("SELECT COUNT(*) FROM staff_counter WHERE staff_id=? AND counter_id=?",
                bytes(account.staffId()), bytes(counter))).isOne();
        assertThat(count("SELECT COUNT(*) FROM business_audit WHERE target_id=? AND action IN ('ADMIN_PROVISION','STAFF_CHANGE')",
                bytes(account.staffId()))).isEqualTo(3);
        String concurrentUsername = "concurrent-" + UUID.randomUUID();
        UUID concurrentKey = UUID.randomUUID();
        var gate = new java.util.concurrent.CountDownLatch(1);
        var pool = java.util.concurrent.Executors.newFixedThreadPool(2);
        try {
            java.util.concurrent.Callable<StaffAdministration.Provisioned> attempt = () -> {
                if (!gate.await(10, java.util.concurrent.TimeUnit.SECONDS)) throw new AssertionError("start barrier timed out");
                return staffAdmin.provision(est.id(), admin, concurrentUsername, password, StaffRole.RECEPTIONIST, concurrentKey);
            };
            var first = pool.submit(attempt);
            var second = pool.submit(attempt);
            gate.countDown();
            var firstResult = first.get(30, java.util.concurrent.TimeUnit.SECONDS);
            assertThat(second.get(30, java.util.concurrent.TimeUnit.SECONDS)).isEqualTo(firstResult);
            assertThat(count("SELECT COUNT(*) FROM staff_account WHERE est_id=? AND username=?", bytes(est.id()), concurrentUsername)).isOne();
            assertThat(count("SELECT COUNT(*) FROM business_audit WHERE target_id=? AND action='ADMIN_PROVISION'", bytes(firstResult.staffId()))).isOne();
        } catch (InterruptedException failure) {
            Thread.currentThread().interrupt();
            throw new AssertionError(failure);
        } catch (java.util.concurrent.ExecutionException | java.util.concurrent.TimeoutException failure) {
            throw new AssertionError(failure);
        } finally {
            pool.shutdownNow();
        }

    }

    @Test
    void acceptance27RetentionProtectsStillReplayableDispatchAttempts() {
        var selected = option("REGISTRATION", 0);
        clock.set(inventory.window(est, selected.sessionId(), selected.inventoryId(), selected.service()).start());
        var admin = principal("ADMINISTRATOR");
        var supervisor = principal("SUPERVISOR");
        var reception = principal("RECEPTIONIST");
        UUID counter = counter("C1");
        var operator = principal("COUNTER_OPERATOR", counter);
        UUID first = walkTicket(reception, selected);
        UUID callKey = UUID.randomUUID();
        var called = queue.callNext(est.id(), operator, counter, callKey);
        finishCall(operator, called.assignment());
        UUID second = walkTicket(reception, selected);
        UUID coordinateKey = UUID.randomUUID();
        var coordinated = queue.coordinate(est.id(), supervisor, List.of(counter), coordinateKey);
        finishCall(operator, coordinated.getFirst().assignment());

        clock.set(clock.instant().plus(Duration.ofDays(100)));
        // A longer configured idempotency lifetime can outlast the operational retention limit.
        jdbc.update("UPDATE operation_outcome SET expires_at=? WHERE operation IN ('CALL','COORDINATE')",
                java.sql.Timestamp.from(clock.instant().plusSeconds(1)));
        retention.clean(est.id(), admin, UUID.randomUUID());
        retention.clean(est.id(), admin, UUID.randomUUID());
        assertThat(retention.preview(est.id(), admin).standaloneTickets()).isZero();
        assertThat(queue.callNext(est.id(), operator, counter, callKey)).isEqualTo(called);
        assertThat(queue.coordinate(est.id(), supervisor, List.of(counter), coordinateKey)).isEqualTo(coordinated);
        assertThat(count("SELECT COUNT(*) FROM assignment WHERE ticket_id IN (?,?)", bytes(first), bytes(second))).isEqualTo(2);

        clock.set(clock.instant().plusSeconds(1));
        retention.clean(est.id(), admin, UUID.randomUUID());
        assertThat(retention.preview(est.id(), admin).standaloneTickets()).isEqualTo(2);
    }

    @Test
    void acceptance27ConfigurationHonorsVersionAndCommitments() {
        var admin = principal("ADMINISTRATOR");
        var config = staffAdmin.configuration(est.id(), admin);
        var update = new StaffAdministration.ConfigChange(io.queuenexus.policy.DispatchPolicy.Mode.FIFO, null, null, config.version());
        clock.set(BASE.minus(Duration.ofDays(20)));
        UUID key = UUID.randomUUID();
        var next = staffAdmin.configure(est.id(), admin, update, key);
        assertThat(next.version()).isEqualTo(config.version() + 1);
        assertThat(staffAdmin.configure(est.id(), admin, update, key)).isEqualTo(next);
        assertProblem(409, () -> staffAdmin.configure(est.id(), admin, update, UUID.randomUUID()));
        clock.set(BASE);
        booking.book(est, customer(), option("REGISTRATION", 0), UUID.randomUUID());
        var blocked = new StaffAdministration.ConfigChange(io.queuenexus.policy.DispatchPolicy.Mode.ARRIVAL_AWARE_FAIR, null, null, next.version());
        assertProblem(409, () -> staffAdmin.configure(est.id(), admin, blocked, UUID.randomUUID()));
    }

    @Test
    void acceptance27VerifiedOngoingServiceRemainsAssignedAfterHoldRelease() {
        var selected = option("REGISTRATION", 0);
        clock.set(inventory.window(est, selected.sessionId(), selected.inventoryId(), selected.service()).start());
        var supervisor = principal("SUPERVISOR");
        UUID counter = counter("C1");
        var operator = principal("COUNTER_OPERATOR", counter);
        UUID ticket = walkTicket(principal("RECEPTIONIST"), selected);
        var called = queue.callNext(est.id(), operator, counter, UUID.randomUUID()).assignment();
        queue.start(est.id(), operator, called.assignmentId(), ExpectedState.CALLED, UUID.randomUUID());
        var hold = offline.declare(est.id(), supervisor, MANUAL_ACTIVITY_REPORTED, UUID.randomUUID());
        assertProblem(409, () -> offline.release(est.id(), supervisor, hold.incidentId(), true, UUID.randomUUID()));
        offline.observe(est.id(), supervisor, hold.incidentId(),
                new Event("OFF-CONTINUE", ticket, counter, clock.instant(), VERIFIED_IN_SERVICE, OFFLINE_FACT_VERIFIED, null),
                UUID.randomUUID());
        assertThat(offline.status(est.id(), supervisor).unverifiedAssignments()).isZero();
        offline.release(est.id(), supervisor, hold.incidentId(), true, UUID.randomUUID());
        assertThat(count("SELECT COUNT(*) FROM assignment WHERE id=? AND status='IN_SERVICE' AND ended_at IS NULL",
                bytes(called.assignmentId()))).isOne();
        assertProblem(409, () -> queue.callNext(est.id(), operator, counter, UUID.randomUUID()));
        queue.complete(est.id(), operator, called.assignmentId(), ExpectedState.IN_SERVICE, UUID.randomUUID());
    }

    @Test
    void resilience26HoldSerializesAndPreservesOriginalCallsUntilExplicitRelease() throws Exception {
        var selected = option("REGISTRATION", 0);
        String owner = customer();
        var window = inventory.window(est, selected.sessionId(), selected.inventoryId(), selected.service());
        var existing = booking.book(est, owner, selected, UUID.randomUUID()).booking();
        clock.set(window.start());
        var supervisor = principal("SUPERVISOR");
        var reception = principal("RECEPTIONIST");
        UUID c1 = counter("C1");
        var operator = principal("COUNTER_OPERATOR", c1);
        UUID ticket = walkTicket(reception, selected);
        var assignment = queue.callNext(est.id(), operator, c1, UUID.randomUUID()).assignment();
        UUID holdKey = UUID.randomUUID();
        auditFailure("HOLD", () -> offline.declare(est.id(), supervisor, MANUAL_ACTIVITY_REPORTED, holdKey));
        assertThat(offline.status(est.id(), supervisor).incidentId()).isNull();
        var concurrent = race(() -> offline.declare(est.id(), supervisor, MANUAL_ACTIVITY_REPORTED, holdKey),
                () -> queue.walk(est.id(), reception, admission(selected), UUID.randomUUID()));
        var hold = (OfflineReconciliation.Hold) concurrent.getFirst();
        assertThat(concurrent.getLast()).satisfiesAnyOf(
                result -> assertThat(result).isEqualTo("RECONCILIATION_REQUIRED"),
                result -> assertThat(result).isInstanceOf(TicketReceipt.class));
        assertThat(offline.declare(est.id(), supervisor, MANUAL_ACTIVITY_REPORTED, holdKey)).isEqualTo(hold);
        assertProblem(409, () -> offline.declare(est.id(), supervisor, MANUAL_ACTIVITY_SUSPECTED, holdKey));
        assertProblem(403, () -> offline.status(est.id(), operator));
        assertProblem(409, () -> booking.book(est, owner, selected, UUID.randomUUID()));
        assertProblem(409, () -> queue.claim(est.id(), reception, existing.id(), admission(selected), UUID.randomUUID()));
        assertProblem(409, () -> queue.callNext(est.id(), operator, c1, UUID.randomUUID()));
        assertProblem(409, () -> queue.coordinate(est.id(), supervisor, List.of(c1), UUID.randomUUID()));
        assertProblem(409, () -> queue.start(est.id(), operator, assignment.assignmentId(), ExpectedState.CALLED, UUID.randomUUID()));
        assertProblem(409, () -> queue.finalizeSession(est.id(), supervisor, selected.sessionId(), SESSION_WORK_RESOLVED, UUID.randomUUID()));
        assertProblem(409, () -> offline.release(est.id(), supervisor, hold.incidentId(), true, UUID.randomUUID()));
        assertThat(booking.status(est, owner, existing.id(), clock.instant()).claimDeadline()).isEqualTo(existing.claimDeadline());

        clock.set(assignment.startBefore());
        queue.reconcileDue(est.id());
        assertThat(count("SELECT COUNT(*) FROM assignment WHERE id=? AND status='CALLED' AND start_cutoff_at=?",
                bytes(assignment.assignmentId()), java.sql.Timestamp.from(assignment.startBefore()))).isOne();
        var waiting = new Event("OFF-WAIT", ticket, c1, window.start().plusSeconds(10), WAITING, OFFLINE_FACT_VERIFIED, null);
        offline.observe(est.id(), supervisor, hold.incidentId(), waiting, UUID.randomUUID());
        assertThat(count("SELECT COUNT(*) FROM assignment WHERE id=? AND status='RELEASED' AND started_at IS NULL",
                bytes(assignment.assignmentId()))).isOne();
        UUID releaseKey = UUID.randomUUID();
        auditFailure("CLEAR_HOLD", () -> offline.release(est.id(), supervisor, hold.incidentId(), true, releaseKey));
        assertThat(offline.status(est.id(), supervisor).incidentId()).isEqualTo(hold.incidentId());
        var released = offline.release(est.id(), supervisor, hold.incidentId(), true, releaseKey);
        assertThat(offline.release(est.id(), supervisor, hold.incidentId(), true, releaseKey)).isEqualTo(released);
        queue.reconcileDue(est.id());
        assertThat(count("SELECT COUNT(*) FROM business_audit WHERE action='MISS'")).isZero();
        assertThat(used(selected)).isOne();
    }

    @Test
    void resilience26RecordsOfflineFactsWithoutInventingHistoryOrDoubleService() {
        var selected = option("REGISTRATION", 0);
        var window = inventory.window(est, selected.sessionId(), selected.inventoryId(), selected.service());
        clock.set(window.start());
        var supervisor = principal("SUPERVISOR");
        var reception = principal("RECEPTIONIST");
        UUID counter = counter("C1");
        var operator = principal("COUNTER_OPERATOR", counter);
        UUID digital = walkTicket(reception, selected);
        var assigned = queue.callNext(est.id(), operator, counter, UUID.randomUUID()).assignment();
        queue.start(est.id(), operator, assigned.assignmentId(), ExpectedState.CALLED, UUID.randomUUID());
        UUID queued = walkTicket(reception, selected);
        var before = jdbc.queryForList("SELECT missed_progress,late_progress,gate_open FROM recovery_state ORDER BY service_id");
        var incident = offline.declare(est.id(), supervisor, MANUAL_ACTIVITY_SUSPECTED, UUID.randomUUID()).incidentId();
        clock.set(window.start().plusSeconds(200));
        var started = new Event("OFF-START", digital, counter, window.start().plusSeconds(10), STARTED, OFFLINE_FACT_VERIFIED, null);
        UUID interruptedKey = UUID.randomUUID();
        auditFailure("OFFLINE_FACT", () -> offline.observe(est.id(), supervisor, incident, started, interruptedKey));
        assertThat(count("SELECT COUNT(*) FROM assignment WHERE id=? AND status='IN_SERVICE'", bytes(assigned.assignmentId()))).isOne();
        offline.observe(est.id(), supervisor, incident, started, interruptedKey);
        assertProblem(409, () -> offline.observe(est.id(), supervisor, incident,
                new Event("OFF-NOLINK", digital, counter, window.start().plusSeconds(20), INTERRUPTED,
                        OFFLINE_FACT_VERIFIED, null), UUID.randomUUID()));
        offline.observe(est.id(), supervisor, incident, new Event("OFF-STOP", digital, counter,
                window.start().plusSeconds(20), INTERRUPTED, OFFLINE_FACT_VERIFIED, "OFF-START"), UUID.randomUUID());
        assertThat(offline.status(est.id(), supervisor).unresolvedReferences()).containsExactly("OFF-STOP");
        assertThat(count("SELECT COUNT(*) FROM assignment WHERE id=? AND status='INTERRUPTED' AND active_ticket_id=?",
                bytes(assigned.assignmentId()), bytes(digital))).isOne();
        assertProblem(409, () -> queue.complete(est.id(), operator, assigned.assignmentId(), ExpectedState.IN_SERVICE, UUID.randomUUID()));
        var completed = new Event("OFF-DONE", digital, counter, window.start().plusSeconds(25), COMPLETED, OFFLINE_FACT_VERIFIED, "OFF-STOP");
        UUID key = UUID.randomUUID();
        var recorded = offline.observe(est.id(), supervisor, incident, completed, key);
        assertThat(offline.observe(est.id(), supervisor, incident, completed, key)).isEqualTo(recorded);
        assertProblem(409, () -> offline.observe(est.id(), supervisor, incident, completed, UUID.randomUUID()));
        assertThat(count("""
                SELECT COUNT(*) FROM business_audit WHERE target_id=? AND observed_at=? AND recorded_at=?
                """, bytes(recorded.observationId()), java.sql.Timestamp.from(completed.observedAt()),
                java.sql.Timestamp.from(clock.instant()))).isOne();
        assertThat(count("SELECT COUNT(*) FROM assignment WHERE id=? AND status='COMPLETED' AND ended_at=?",
                bytes(assigned.assignmentId()), java.sql.Timestamp.from(completed.observedAt()))).isOne();

        offline.observe(est.id(), supervisor, incident,
                new Event("OFF-QUEUE", queued, null, clock.instant(), COMPLETED, OFFLINE_FACT_VERIFIED, null), UUID.randomUUID());
        assertThat(count("SELECT COUNT(*) FROM assignment WHERE ticket_id=?", bytes(queued))).isZero();
        offline.observe(est.id(), supervisor, incident,
                new Event("OFF-ONLY", null, counter, clock.instant(), OFFLINE_COMPLETED, OFFLINE_FACT_VERIFIED, null), UUID.randomUUID());
        var conflict = new Event("OFF-MAYBE", null, counter, clock.instant(), CONFLICT, CONFLICT_REQUIRES_REVIEW, null);
        assertProblem(409, () -> offline.observe(est.id(), supervisor, incident, conflict, key));
        offline.observe(est.id(), supervisor, incident, conflict, UUID.randomUUID());
        assertProblem(403, () -> offline.release(est.id(), reception, incident, true, UUID.randomUUID()));
        assertProblem(409, () -> offline.release(est.id(), supervisor, incident, true, UUID.randomUUID()));
        offline.observe(est.id(), supervisor, incident, new Event("OFF-SURE", null, counter, clock.instant(),
                CONFLICT_CLEARED, OFFLINE_FACT_VERIFIED, "OFF-MAYBE"), UUID.randomUUID());
        offline.release(est.id(), supervisor, incident, true, UUID.randomUUID());
        assertThat(count("SELECT COUNT(*) FROM bypass_event")).isZero();
        assertThat(count("SELECT COUNT(*) FROM dispatch_record")).isOne();
        assertThat(jdbc.queryForList("SELECT missed_progress,late_progress,gate_open FROM recovery_state ORDER BY service_id"))
                .isEqualTo(before);
    }

    @Test
    void resilience26ReconciliationHttpRequiresCurrentSupervisorAndCsrf() throws Exception {
        var supervisor = principal("SUPERVISOR");
        var operator = principal("COUNTER_OPERATOR", counter("C1"));
        jdbc.update("UPDATE staff_account SET password_hash=? WHERE id IN (?,?)", passwords.encode("test-password"),
                bytes(supervisor.id()), bytes(operator.id()));
        var supSession = signIn(supervisor.getUsername(), "test-password");
        var opSession = signIn(operator.getUsername(), "test-password");
        String route = "/t/citycare-diagnostics/api/v1/staff/incidents";
        String body = """
                {"reason":"MANUAL_ACTIVITY_REPORTED"}
                """;
        mvc.perform(post(route).session(supSession).header("Idempotency-Key", UUID.randomUUID())
                .contentType(org.springframework.http.MediaType.APPLICATION_JSON).content(body)).andExpect(status().isForbidden());
        mvc.perform(post(route).session(opSession).with(csrf()).header("Idempotency-Key", UUID.randomUUID())
                .contentType(org.springframework.http.MediaType.APPLICATION_JSON).content(body)).andExpect(status().isForbidden());
        mvc.perform(post(route).session(supSession).with(csrf()).header("Idempotency-Key", UUID.randomUUID())
                .contentType(org.springframework.http.MediaType.APPLICATION_JSON).content(body)).andExpect(status().isCreated())
                .andExpect(header().string("Cache-Control", org.hamcrest.Matchers.containsString("no-store")));
        mvc.perform(get(route + "/current").session(supSession)).andExpect(status().isOk())
                .andExpect(jsonPath("$.reason").value("MANUAL_ACTIVITY_REPORTED"));
    }

    @Test
    void resilience26RetentionDryRunAndAuditFailureProtectActiveAndReferencedWork() {
        var selected = option("REGISTRATION", 0);
        var window = inventory.window(est, selected.sessionId(), selected.inventoryId(), selected.service());
        clock.set(window.start());
        var admin = principal("ADMINISTRATOR");
        var supervisor = principal("SUPERVISOR");
        var receptionist = principal("RECEPTIONIST");
        UUID counter = counter("C1");
        var operator = principal("COUNTER_OPERATOR", counter);
        UUID completed = walkTicket(receptionist, selected);
        finishCall(operator, queue.callNext(est.id(), operator, counter, UUID.randomUUID()).assignment());
        UUID waiting = walkTicket(receptionist, selected);
        UUID referenced = walkTicket(receptionist, selected);
        UUID hold = offline.declare(est.id(), supervisor, MANUAL_ACTIVITY_REPORTED, UUID.randomUUID()).incidentId();
        offline.observe(est.id(), supervisor, hold, new Event("OFF-KEEP", referenced, null, clock.instant(),
                COMPLETED, OFFLINE_FACT_VERIFIED, null), UUID.randomUUID());
        clock.set(clock.instant().plus(Duration.ofDays(181)));
        assertThat(retention.preview(est.id(), admin).protectedByHold()).isTrue();
        assertProblem(409, () -> retention.clean(est.id(), admin, UUID.randomUUID()));
        assertProblem(403, () -> retention.preview(est.id(), supervisor));
        offline.release(est.id(), supervisor, hold, true, UUID.randomUUID());
        var preview = retention.preview(est.id(), admin);
        assertThat(preview.deliveries()).isEqualTo(3);
        UUID key = UUID.randomUUID();
        auditFailure("RETENTION_CLEAN", () -> retention.clean(est.id(), admin, key));
        assertThat(retention.preview(est.id(), admin)).isEqualTo(preview);
        assertThat(retention.clean(est.id(), admin, key)).isEqualTo(preview);
        assertThat(retention.clean(est.id(), admin, key)).isEqualTo(preview);
        retention.clean(est.id(), admin, UUID.randomUUID());
        assertThat(retention.preview(est.id(), admin).standaloneTickets()).isOne();
        retention.clean(est.id(), admin, UUID.randomUUID());
        retention.clean(est.id(), admin, UUID.randomUUID());
        assertThat(count("SELECT COUNT(*) FROM ticket WHERE id=?", bytes(completed))).isZero();
        assertThat(count("SELECT COUNT(*) FROM ticket WHERE id IN (?,?)", bytes(waiting), bytes(referenced))).isEqualTo(2);
        assertThat(count("SELECT COUNT(*) FROM eligibility_episode WHERE active_ticket_id=?", bytes(waiting))).isOne();
        assertThat(count("SELECT COUNT(*) FROM offline_observation WHERE ticket_id=?", bytes(referenced))).isOne();
        assertThat(count("SELECT COUNT(*) FROM business_audit WHERE target_kind='OFFLINE_OBSERVATION'")).isOne();
        assertThat(count("SELECT COUNT(*) FROM business_audit WHERE target_id=? AND action='WALK'", bytes(completed))).isZero();
    }

    @Test
    void resilience26RestoresLogicalBackupIntoSeparateDatabaseAndReplaysOriginalIntents() throws Exception {
        var selected = option("REGISTRATION", 0);
        var window = inventory.window(est, selected.sessionId(), selected.inventoryId(), selected.service());
        var supervisor = principal("SUPERVISOR");
        var reception = principal("RECEPTIONIST");
        UUID counter = counter("C1");
        var operator = principal("COUNTER_OPERATOR", counter);
        String owner = customer();
        UUID bookKey = UUID.randomUUID();
        var booked = booking.book(est, owner, selected, bookKey);
        var lateBooking = booking.book(est, customer(), selected, UUID.randomUUID()).booking();
        clock.set(window.deadline().minusSeconds(1));
        UUID ticket = queue.claim(est.id(), reception, booked.booking().id(), admission(selected), UUID.randomUUID()).ticket().ticketId();
        var assignment = queue.callNext(est.id(), operator, counter, UUID.randomUUID()).assignment();
        assertThat(assignment.ticketId()).isEqualTo(ticket);
        clock.set(window.deadline());
        queue.admitLate(est.id(), reception, lateBooking.id(), admission(selected), UUID.randomUUID());
        assertThat(count("SELECT COUNT(*) FROM missed_visit_recovery WHERE active_recovery_ticket_id IS NOT NULL")).isOne();
        UUID holdKey = UUID.randomUUID();
        var hold = offline.declare(est.id(), supervisor, MANUAL_ACTIVITY_REPORTED, holdKey);
        UUID observeKey = UUID.randomUUID();
        var event = new Event("OFF-RESTORE", ticket, counter, clock.instant(), STARTED, OFFLINE_FACT_VERIFIED, null);
        var fact = offline.observe(est.id(), supervisor, hold.incidentId(), event, observeKey);
        clock.set(assignment.startBefore());

        var mysql = Database.CONTAINER;
        var restoredUrl = mysql.getJdbcUrl().replace("/" + mysql.getDatabaseName() + "?", "/qn26_restore?");
        var exported = mysql.execInContainer("sh", "-ec", """
                if [ -f "$MYSQL_ROOT_PASSWORD" ]; then
                    MYSQL_PWD="$(cat "$MYSQL_ROOT_PASSWORD")"
                else
                    MYSQL_PWD="$MYSQL_ROOT_PASSWORD"
                fi
                export MYSQL_PWD
                mysql --protocol=SOCKET -uroot -e "CREATE DATABASE qn26_restore; GRANT ALL ON qn26_restore.* TO '$MYSQL_USER'@'%'"
                umask 077
                trap 'rm -f /tmp/qn26-restore.sql' EXIT
                mysqldump --protocol=SOCKET -uroot --single-transaction --no-tablespaces --set-gtid-purged=OFF "$MYSQL_DATABASE" > /tmp/qn26-restore.sql
                sha256sum /tmp/qn26-restore.sql
                mysql --protocol=SOCKET -uroot qn26_restore < /tmp/qn26-restore.sql
                """);
        assertThat(exported.getExitCode()).withFailMessage(exported.getStderr()).isZero();
        try {
            assertThat(exported.getStdout()).matches("(?s)[0-9a-f]{64}  /tmp/qn26-restore.sql.*");
            var restoredJdbc = new JdbcTemplate(new org.springframework.jdbc.datasource.DriverManagerDataSource(
                    restoredUrl, mysql.getUsername(), mysql.getPassword()));
            for (String query : List.of(
                    "SELECT * FROM booking_inventory ORDER BY id",
                    "SELECT * FROM reservation ORDER BY id",
                    "SELECT * FROM quota_movement ORDER BY reservation_id,kind",
                    "SELECT * FROM ticket ORDER BY id",
                    "SELECT * FROM assignment ORDER BY id",
                    "SELECT * FROM replacement_chain ORDER BY id",
                    "SELECT * FROM missed_visit_recovery ORDER BY missed_reservation_id",
                    "SELECT * FROM eligibility_episode ORDER BY id",
                    "SELECT * FROM recovery_state ORDER BY service_id",
                    "SELECT * FROM reconciliation_incident ORDER BY id",
                    "SELECT * FROM offline_observation ORDER BY id",
                    "SELECT * FROM business_audit ORDER BY id",
                    "SELECT * FROM operation_outcome ORDER BY id",
                    "SELECT * FROM flyway_schema_history ORDER BY installed_rank")) {
                assertThat(CommandRecords.digest(json.writeValueAsBytes(restoredJdbc.queryForList(query))))
                        .as(query).isEqualTo(CommandRecords.digest(json.writeValueAsBytes(jdbc.queryForList(query))));
            }
            byte[] freshKey = new byte[32];
            new java.security.SecureRandom().nextBytes(freshKey);
            try (var restored = launch(mysql, "--spring.datasource.url=" + restoredUrl,
                    "--QUEUENEXUS_DELIVERY_ACTIVE_KEY=restore",
                    "--QUEUENEXUS_DELIVERY_KEYS=" + KEY + ",restore:" + Base64.getEncoder().encodeToString(freshKey))) {
                restored.getBean(TestClock.class).set(clock.instant());
                var reloaded = restored.getBean(OfflineReconciliation.class);
                var reloadedQueue = restored.getBean(QueueService.class);
                var reloadedBooking = restored.getBean(BookingService.class);
                assertThat(restored.getBean(Flyway.class).info().pending()).isEmpty();
                assertThat(reloaded.status(est.id(), supervisor).unresolvedReferences()).containsExactly("OFF-RESTORE");
                assertThat(reloaded.declare(est.id(), supervisor, MANUAL_ACTIVITY_REPORTED, holdKey)).isEqualTo(hold);
                assertThat(reloaded.observe(est.id(), supervisor, hold.incidentId(), event, observeKey)).isEqualTo(fact);
                assertThat(reloadedBooking.book(est, owner, selected, bookKey).booking()).isEqualTo(booked.booking());
                reloadedQueue.reconcileDue(est.id());
                assertThat(restoredJdbc.queryForObject("""
                        SELECT COUNT(*) FROM assignment WHERE id=? AND status='CALLED' AND start_cutoff_at=?
                        """, Integer.class, bytes(assignment.assignmentId()), java.sql.Timestamp.from(assignment.startBefore()))).isOne();
                assertThat(restoredJdbc.queryForObject("SELECT COUNT(*) FROM quota_movement", Integer.class)).isEqualTo(3);
                assertThat(restoredJdbc.queryForObject("SELECT COUNT(*) FROM offline_observation", Integer.class)).isOne();
                assertProblem(409, () -> reloadedQueue.callNext(est.id(), operator, counter, UUID.randomUUID()));
            }
        } finally {
            assertThat(mysql.execInContainer("sh", "-ec", """
                    if [ -f "$MYSQL_ROOT_PASSWORD" ]; then
                        MYSQL_PWD="$(cat "$MYSQL_ROOT_PASSWORD")"
                    else
                        MYSQL_PWD="$MYSQL_ROOT_PASSWORD"
                    fi
                    export MYSQL_PWD
                    mysql --protocol=SOCKET -uroot -e 'DROP DATABASE IF EXISTS qn26_restore'
                    """).getExitCode()).isZero();
        }
    }

    @Test
    void resilience26UncertainRestartWaitsForAnExplicitDeclaration() {
        try (var restarted = launch(Database.CONTAINER, "--QUEUENEXUS_RECOVERY_REQUIRE_DECLARATION=true")) {
            var supervisor = principal("SUPERVISOR");
            var restartedOffline = restarted.getBean(OfflineReconciliation.class);
            var restartedBooking = restarted.getBean(BookingService.class);
            var selected = option("REGISTRATION", 0);
            String customer = customer();
            assertThat(restartedOffline.status(est.id(), supervisor).awaitingDeclaration()).isTrue();
            assertProblem(409, () -> restartedBooking.book(est, customer, selected, UUID.randomUUID()));
            var hold = restartedOffline.declare(est.id(), supervisor, MANUAL_ACTIVITY_SUSPECTED, UUID.randomUUID());
            restartedOffline.release(est.id(), supervisor, hold.incidentId(), true, UUID.randomUUID());
            assertThat(restartedOffline.status(est.id(), supervisor).awaitingDeclaration()).isFalse();
            assertThat(restartedBooking.book(est, customer, selected, UUID.randomUUID()).booking().status()).isEqualTo("CONFIRMED");
        }
    }

    private org.springframework.mock.web.MockHttpSession signIn(String username, String password) throws Exception {
        var response = mvc.perform(post("/t/citycare-diagnostics/staff/login").with(csrf()).param("username", username).param("password", password))
                .andExpect(redirectedUrl("/t/citycare-diagnostics/staff")).andReturn();
        return (org.springframework.mock.web.MockHttpSession) response.getRequest().getSession(false);
    }

    private int count(String sql, Object... params) {
        return jdbc.queryForObject(sql, Integer.class, params);
    }

    private void auditFailure(String action, Runnable command) {
        jdbc.execute("ALTER TABLE business_audit ADD CONSTRAINT test_reject_queue_audit CHECK (action <> '" + action + "')");
        try {
            assertThatThrownBy(command::run).isInstanceOf(org.springframework.dao.DataAccessException.class);
        } finally {
            jdbc.execute("ALTER TABLE business_audit DROP CHECK test_reject_queue_audit");
        }
    }

    private UUID walkTicket(StaffPrincipal reception, Selection selection) {
        return queue.walk(est.id(), reception, admission(selection), UUID.randomUUID()).ticket().ticketId();
    }

    private void grantPriority(StaffPrincipal supervisor, UUID ticket) {
        queue.priority(est.id(), supervisor, ticket, PriorityAction.GRANT,
                PriorityReason.VERIFIED_ADMINISTRATIVE_PRIORITY, UUID.randomUUID());
    }

    private int tally(UUID ticket) {
        return jdbc.queryForObject("SELECT ordinary_tally FROM eligibility_episode WHERE active_ticket_id=?",
                Integer.class, bytes(ticket));
    }

    private void finishCall(StaffPrincipal operator, AssignmentStatus assignment) {
        queue.start(est.id(), operator, assignment.assignmentId(), ExpectedState.CALLED, UUID.randomUUID());
        queue.complete(est.id(), operator, assignment.assignmentId(), ExpectedState.IN_SERVICE, UUID.randomUUID());
    }

    private void fifo() {
        jdbc.update("UPDATE establishment SET policy='FIFO' WHERE id=?", bytes(est.id()));
    }

    private UUID counter(String code) {
        return jdbc.queryForObject("SELECT id FROM counter WHERE est_id=? AND code=?",
                (rs,row) -> io.queuenexus.shared.BinaryUuid.fromBytes(rs.getBytes(1)), bytes(est.id()), code);
    }

    private StaffPrincipal principal(String role, UUID... counters) {
        StaffPrincipal account = staff.login(est.id(), seedStaff(role));
        for (UUID counter : counters) {
            jdbc.update("INSERT INTO staff_counter (est_id,staff_id,counter_id) VALUES (?,?,?)",
                    bytes(est.id()), bytes(account.id()), bytes(counter));
        }
        return account;
    }

    private static Admission admission(Selection selected) {
        return new Admission(selected.sessionId(), selected.service(), selected.date(), true);
    }

    private String seedStaff(String role) {
        UUID id = UUID.randomUUID();
        String user = "synthetic-" + id;
        jdbc.update("INSERT INTO staff_account (id,est_id,username,password_hash) VALUES (?,?,?,?)",
                bytes(id), bytes(est.id()), user, passwords.encode(UUID.randomUUID().toString()));
        jdbc.update("INSERT INTO staff_role (est_id,staff_id,role) VALUES (?,?,?)", bytes(est.id()), bytes(id), role);
        if (role.equals("ADMINISTRATOR")) {
            UUID platform = UUID.fromString("b38f1b47-88a4-4f8f-9fe5-d766e81b3a16");
            jdbc.update("""
                    INSERT INTO platform_admin_account(id,username,password_hash,enabled,created_at)
                    VALUES (?,'test-only-platform-admin','disabled-test-fixture',FALSE,CURRENT_TIMESTAMP(6))
                    ON DUPLICATE KEY UPDATE id=id
                    """, bytes(platform));
            for (String permission : List.of("STAFF_ACCOUNTS_MANAGE", "STAFF_ROLE_ASSIGN",
                    "SCHEDULING_POLICY_MANAGE", "COUNTERS_MANAGE", "TENANT_AUDIT_VIEW")) {
                jdbc.update("""
                        INSERT INTO tenant_permission_ceiling(est_id,permission_code,changed_by,changed_at)
                        VALUES (?,?,?,CURRENT_TIMESTAMP(6)) ON DUPLICATE KEY UPDATE est_id=est_id
                        """, bytes(est.id()),permission,bytes(platform));
                jdbc.update("""
                        INSERT INTO tenant_permission_grant(est_id,staff_id,permission_code,granted_by_staff_id,granted_at)
                        VALUES (?,?,?,?,CURRENT_TIMESTAMP(6))
                        """, bytes(est.id()),bytes(id),permission,bytes(id));
            }
        }
        return user;
    }

    private String customer() {
        return authority.establish(est.id(), null, clock.instant()).cookie();
    }

    private String customerWith(Receipt receipt, Scope scope) {
        String context = customer();
        String secret = receipt.delivery().grants().stream().filter(grant -> grant.scope().equals(scope.name()))
                .findFirst().orElseThrow().secret();
        booking.exchange(est, context, secret, scope);
        return context;
    }

    private Selection option(String service, int index) {
        return option(service, DAY, index);
    }

    private Selection option(String service, LocalDate date, int index) {
        var session = inventory.sessions(est, service, date, BASE).getFirst();
        // Read the exact fixture slot even when its quota is exhausted.
        UUID option = jdbc.query("""
                SELECT i.id FROM booking_inventory i JOIN session_service ss ON i.session_service_id=ss.id
                JOIN service s ON s.id=ss.service_id WHERE ss.session_id=? AND s.code=? ORDER BY i.slot_start
                """, (rs,row) -> io.queuenexus.shared.BinaryUuid.fromBytes(rs.getBytes(1)), bytes(session.id()), service).get(index);
        return new Selection(session.id(), option, service, date);
    }

    private int used(Selection selection) {
        return jdbc.queryForObject("SELECT used_units FROM booking_inventory WHERE id=?", Integer.class,
                bytes(selection.inventoryId()));
    }

    private int audits(Receipt receipt, String action) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM business_audit WHERE target_id=? AND action=?", Integer.class,
                bytes(receipt.booking().id()), action);
    }

    private static void assertProblem(int status, org.assertj.core.api.ThrowableAssert.ThrowingCallable runnable) {
        assertThatThrownBy(runnable).isInstanceOfSatisfying(BusinessProblem.class,
                failure -> assertThat(failure.status()).isEqualTo(status));
    }

    private static void assertProblemCode(int status, String code,
            org.assertj.core.api.ThrowableAssert.ThrowingCallable runnable) {
        assertThatThrownBy(runnable).isInstanceOfSatisfying(BusinessProblem.class, failure -> {
            assertThat(failure.status()).isEqualTo(status);
            assertThat(failure.code()).isEqualTo(code);
        });
    }

    private static List<Object> race(Callable<?> first, Callable<?> second) throws Exception {
        var barrier = new CyclicBarrier(2);
        try (var executor = Executors.newFixedThreadPool(2)) {
            var a = executor.submit(() -> compete(first, barrier));
            var b = executor.submit(() -> compete(second, barrier));
            return List.of(a.get(15, TimeUnit.SECONDS), b.get(15, TimeUnit.SECONDS));
        }
    }

    private static void await(CountDownLatch latch) {
        try {
            assertThat(latch.await(10, TimeUnit.SECONDS)).isTrue();
        } catch (InterruptedException failure) {
            Thread.currentThread().interrupt();
            throw new AssertionError("Interrupted while waiting for test coordination", failure);
        }
    }

    private static Object compete(Callable<?> command, CyclicBarrier barrier) throws Exception {
        barrier.await(5, TimeUnit.SECONDS);
        try {
            return command.call();
        } catch (BusinessProblem failure) {
            return failure.code();
        }
    }
}
