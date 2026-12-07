package io.queuenexus.booking;

import static io.queuenexus.shared.BinaryUuid.bytes;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.queuenexus.QueueNexusApplication;
import io.queuenexus.application.query.WorkspaceQueries;
import io.queuenexus.identity.StaffPrincipal;
import io.queuenexus.queue.QueueService;
import io.queuenexus.queue.QueueService.Admission;
import io.queuenexus.queue.QueueService.AssignmentStatus;
import io.queuenexus.queue.QueueService.CallResult;
import io.queuenexus.queue.QueueService.CoordinatedCall;
import io.queuenexus.queue.QueueService.ExpectedState;
import io.queuenexus.queue.QueueService.PriorityAction;
import io.queuenexus.queue.QueueService.PriorityReason;
import io.queuenexus.queue.QueueService.TicketReceipt;
import io.queuenexus.booking.BookingService.*;
import io.queuenexus.identity.customer.CredentialDelivery;
import io.queuenexus.reliability.CommandRecords;
import io.queuenexus.reliability.CommandTransaction;
import io.queuenexus.identity.StaffDirectory;
import io.queuenexus.identity.customer.CustomerAuthority;
import io.queuenexus.identity.customer.CustomerAuthority.Scope;
import io.queuenexus.shared.BusinessProblem;
import jakarta.servlet.http.Cookie;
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
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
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
import org.testcontainers.containers.MySQLContainer;

@SpringBootTest
@AutoConfigureMockMvc
@ExtendWith(OutputCaptureExtension.class)
@ActiveProfiles("local")
class BookingIT {
    private static final LocalDate DAY = LocalDate.of(2050, 1, 2);
    private static final Instant BASE = Instant.parse("2050-01-02T02:00:00Z");
    private static final ZoneId DEMO_ZONE = ZoneId.of("Asia/Kolkata");
    private static final String KEY = "test:" + Base64.getEncoder().encodeToString(new byte[32]);

    @Autowired JdbcTemplate jdbc;
    @Autowired ObjectMapper json;
    @Autowired TestClock clock;
    @Autowired WindowInventory inventory;
    @Autowired BookingService booking;
    @Autowired QueueService queue;
    @Autowired WorkspaceQueries workspace;
    @Autowired CustomerAuthority authority;
    @Autowired StaffDirectory staff;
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
        static final MySQLContainer<?> CONTAINER = start();

        static MySQLContainer<?> start() {
            var mysql = new MySQLContainer<>("mysql:8.4.13").withUrlParam("connectionTimeZone", "UTC");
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

        private static void verifyV3Upgrade(MySQLContainer<?> mysql) {
            try (var before = launch(mysql, "--spring.flyway.target=3")) {
                var commands = before.getBean(BookingService.class);
                var inventory = before.getBean(WindowInventory.class);
                var credentials = before.getBean(CustomerAuthority.class);
                var jdbc = before.getBean(JdbcTemplate.class);
                var est = inventory.establishment();
                var session = inventory.sessions(est, "REGISTRATION", DAY, BASE).getFirst();
                var slots = inventory.availability(est, session.id(), "REGISTRATION", DAY, BASE);
                UUID intent = UUID.randomUUID();
                String first = credentials.establish(est.id(), null, BASE).cookie();
                var selection = new Selection(session.id(), slots.getFirst().inventoryId(), "REGISTRATION", DAY);
                Receipt confirmed = commands.book(est, first, selection, intent);
                String another = credentials.establish(est.id(), null, BASE).cookie();
                Receipt second = commands.book(est, another,
                        new Selection(session.id(), slots.get(1).inventoryId(), "REGISTRATION", DAY), UUID.randomUUID());
                commands.cancel(est, another, null, second.booking().id(), CancellationReason.CUSTOMER_REQUEST, UUID.randomUUID());
                var snapshot = upgradeSnapshot(jdbc);
                assertThat(snapshot).hasSize(2).allSatisfy(row -> assertThat(row).doesNotContainValue(null));

                var upgraded = Flyway.configure().dataSource(mysql.getJdbcUrl(), mysql.getUsername(), mysql.getPassword())
                        .target("4").load().migrate();
                assertThat(upgraded.migrationsExecuted).isOne();
                assertThat(upgradeSnapshot(jdbc)).isEqualTo(snapshot);
                assertThat(commands.book(est, first, selection, intent)).isEqualTo(confirmed);
                assertThat(commands.status(est, another, second.booking().id(), BASE).status()).isEqualTo("CANCELLED");

                UUID staffId = UUID.randomUUID();
                jdbc.update("INSERT INTO staff_account (id,est_id,username,password_hash) VALUES (?,?,?,?)",
                        bytes(staffId), bytes(est.id()), "v4-upgrade-reception", "synthetic-fixture");
                jdbc.update("INSERT INTO staff_role (staff_id,role) VALUES (?,'RECEPTIONIST')", bytes(staffId));
                var reception = before.getBean(StaffDirectory.class).loadUserByUsername("v4-upgrade-reception");
                before.getBean(TestClock.class).set(inventory.window(est, session.id(), selection.inventoryId(), "REGISTRATION").start());
                UUID ticket = before.getBean(QueueService.class)
                        .claim(est.id(), reception, confirmed.booking().id(), admission(selection), UUID.randomUUID())
                        .ticket().ticketId();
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
                        mysql.getPassword()).load().migrate();
                assertThat(fairnessUpgrade.migrationsExecuted).isOne();
                assertThat(jdbc.queryForObject("""
                        SELECT COUNT(*) FROM dispatch_record WHERE id=? AND operation_id=? AND step_no=1
                          AND policy='FIFO' AND reason='NO_ELIGIBLE_CUSTOMER'
                        """, Integer.class, bytes(dispatch), bytes(operation))).isOne();
                assertThat(jdbc.queryForObject("""
                        SELECT COUNT(*) FROM eligibility_episode WHERE active_ticket_id=?
                            AND ordinary_tally=0 AND protected_at IS NULL AND ordinary_archived_at IS NULL
                        """, Integer.class, bytes(ticket))).isOne();
            }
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

    private static org.springframework.context.ConfigurableApplicationContext launch(MySQLContainer<?> mysql, String... extras) {
        var arguments = new java.util.ArrayList<>(List.of(
                "--server.port=0", "--spring.main.banner-mode=off", "--queuenexus.bootstrap.enabled=true",
                "--queuenexus.booking.seed=true", "--queuenexus.booking.maintenance-enabled=false",
                "--queuenexus.queue.maintenance-enabled=false", "--spring.datasource.url=" + mysql.getJdbcUrl(),
                "--spring.datasource.username=" + mysql.getUsername(), "--spring.datasource.password=" + mysql.getPassword(),
                "--QUEUENEXUS_DELIVERY_ACTIVE_KEY=test", "--QUEUENEXUS_DELIVERY_KEYS=" + KEY));
        arguments.addAll(List.of(extras));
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
    }

    @BeforeEach
    void reset() {
        clock.set(BASE);
        est = inventory.establishment();
        jdbc.update("DELETE FROM business_audit WHERE target_kind IN ('RESERVATION','TICKET','ASSIGNMENT','DISPATCH')");
        jdbc.update("DELETE FROM credential_delivery");
        jdbc.update("DELETE FROM operation_outcome");
        jdbc.update("DELETE FROM quota_movement");
        jdbc.update("DELETE FROM context_grant");
        jdbc.update("DELETE FROM customer_credential");
        jdbc.update("DELETE FROM assignment");
        jdbc.update("DELETE FROM bypass_event");
        jdbc.update("DELETE FROM dispatch_record");
        jdbc.update("DELETE FROM claim_attempt");
        jdbc.update("DELETE FROM eligibility_episode");
        jdbc.update("DELETE FROM ticket");
        jdbc.update("DELETE FROM display_issue");
        jdbc.update("UPDATE establishment SET policy='ARRIVAL_AWARE_FAIR'");
        jdbc.update("DELETE FROM reservation");
        jdbc.update("DELETE FROM replacement_chain");
        jdbc.update("DELETE FROM anonymous_context");
        jdbc.update("UPDATE booking_inventory SET used_units=0, suspended=false");
        jdbc.update("UPDATE counter SET operational_state='OPEN'");
    }

    @Test
    void populatedUpgradeRetainsFoundationAndAlignedWindowsHaveGraceSupport() {
        assertThat(jdbc.queryForObject("SELECT VERSION()", String.class)).startsWith("8.4.13");
        assertThat(jdbc.queryForObject("SELECT @@transaction_isolation", String.class)).isEqualTo("READ-COMMITTED");
        assertThat(jdbc.queryForList("SELECT version FROM flyway_schema_history WHERE success ORDER BY installed_rank", String.class))
                .containsExactly("1", "2", "3", "4", "5", "6");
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
        var receptionist = staff.loadUserByUsername(reception);
        var supervisorOnly = staff.loadUserByUsername(supervisor);
        assertProblem(403, () -> booking.assist(est, supervisorOnly, request, UUID.randomUUID()));
        assertProblem(403, () -> booking.assist(est, staff.loadUserByUsername(administrator), request, UUID.randomUUID()));
        assertProblem(403, () -> booking.assist(est, staff.loadUserByUsername(operator), request, UUID.randomUUID()));
        var outsideEstablishment = new WindowInventory.Establishment(UUID.randomUUID(), est.zone());
        assertProblem(403, () -> booking.assist(outsideEstablishment, receptionist, request, UUID.randomUUID()));
        jdbc.update("INSERT INTO staff_role (staff_id,role) VALUES (?,'RECEPTIONIST')", bytes(supervisorOnly.id()));

        UUID key = UUID.randomUUID();
        Receipt assisted = booking.assist(est, receptionist, request, key);
        assertThat(assisted.delivery().grants()).hasSize(2);
        assertThat(booking.assist(est, receptionist, request, key)).isEqualTo(assisted);
        assertProblem(409, () -> booking.assist(est, receptionist,
                new AssistedSelection(option, UUID.randomUUID(), true), key));
        assertThat(booking.status(est, customerWith(assisted, Scope.VIEW), assisted.booking().id(), BASE).status())
                .isEqualTo("CONFIRMED");
        var multiRole = staff.loadUserByUsername(supervisor);
        var secondRequest = new AssistedSelection(option("COLLECTION", 1), UUID.randomUUID(), true);
        UUID secondKey = UUID.randomUUID();
        Receipt second = booking.assist(est, multiRole, secondRequest, secondKey);
        assertThat(second.delivery()).isNotNull();
        assertThat(booking.assist(est, multiRole, secondRequest, secondKey)).isEqualTo(second);
        jdbc.update("DELETE FROM staff_role WHERE staff_id=? AND role='RECEPTIONIST'", bytes(multiRole.id()));
        jdbc.update("UPDATE staff_account SET auth_version=auth_version+1 WHERE id=?", bytes(multiRole.id()));
        assertProblem(403, () -> booking.assist(est, multiRole, secondRequest, secondKey));
        assertProblem(403, () -> booking.assist(est, staff.loadUserByUsername(supervisor), secondRequest, secondKey));
        assertProblem(403, () -> booking.assist(est, staff.loadUserByUsername(operator), request, key));
        assertThat(audits(second, "BOOK")).isOne();
        jdbc.update("UPDATE staff_account SET enabled=FALSE,auth_version=auth_version+1 WHERE id=?", bytes(receptionist.id()));
        assertProblem(403, () -> booking.assist(est, receptionist, request, key));
        assertThat(used(option)).isOne();
    }

    @Test
    void mvcContextCsrfNoStoreStrictInputAndThrottle() throws Exception {
        mvc.perform(post("/api/v1/customer/context")).andExpect(status().isForbidden());
        MvcResult established = mvc.perform(post("/api/v1/customer/context").with(csrf())).andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "no-store")).andReturn();
        Cookie cookie = established.getResponse().getCookie("QN_CUSTOMER");
        assertThat(cookie).isNotNull();
        assertThat(cookie.isHttpOnly()).isTrue();
        Selection option = option("REGISTRATION", 0);
        String body = json.writeValueAsString(java.util.Map.of("sessionId", option.sessionId(), "inventoryId", option.inventoryId(),
                "serviceCode", option.service(), "businessDate", option.date()));
        mvc.perform(post("/api/v1/bookings").cookie(cookie).with(csrf()).contentType("application/json")
                .header("Idempotency-Key", UUID.randomUUID()).content(body.replaceFirst("\\{", "{\"unexpected\":0,")))
                .andExpect(status().isBadRequest());
        var key = UUID.randomUUID();
        for (int i = 0; i < 5; i++) {
            mvc.perform(post("/api/v1/bookings").cookie(cookie).with(csrf()).contentType("application/json")
                    .header("Idempotency-Key", key).content(body))
                    .andExpect(status().isCreated()).andExpect(jsonPath("$.delivery.grants.length()").value(2))
                    .andExpect(header().string("Cache-Control", org.hamcrest.Matchers.containsString("no-store")));
        }
        mvc.perform(post("/api/v1/bookings").cookie(cookie).with(csrf()).contentType("application/json")
                .header("Idempotency-Key", key).content(body))
                .andExpect(status().isTooManyRequests()).andExpect(jsonPath("$.code").value("RATE_LIMIT_EXCEEDED"));
        assertThat(used(option)).isOne();
    }

    @Test
    void contextCapsAreDurableAndScopedByServiceAndDate() {
        String owner = customer();
        booking.book(est, owner, option("REGISTRATION", 0), UUID.randomUUID());
        assertProblem(409, () -> booking.book(est, owner, option("REGISTRATION", 1), UUID.randomUUID()));
        booking.book(est, owner, option("COLLECTION", 0), UUID.randomUUID());
        var dayTwo = inventory.sessions(est, "REGISTRATION", DAY.plusDays(1), BASE).getFirst();
        var choice = inventory.availability(est, dayTwo.id(), "REGISTRATION", DAY.plusDays(1), BASE).getFirst();
        booking.book(est, owner, new Selection(dayTwo.id(), choice.inventoryId(), "REGISTRATION", DAY.plusDays(1)),
                UUID.randomUUID());
        var dayThree = inventory.sessions(est, "REGISTRATION", DAY.plusDays(2), BASE).getFirst();
        var next = inventory.availability(est, dayThree.id(), "REGISTRATION", DAY.plusDays(2), BASE).getFirst();
        assertProblem(409, () -> booking.book(est, owner,
                new Selection(dayThree.id(), next.inventoryId(), "REGISTRATION", DAY.plusDays(2)), UUID.randomUUID()));
    }

    @Test
    void missingOrWrongKeyCannotCommitOrDiscloseCredential(CapturedOutput output) {
        Selection option = option("REGISTRATION", 0);
        String context = customer();
        UUID key = UUID.randomUUID();
        var absentDelivery = new CredentialDelivery(jdbc, records, transactionManager, "", "");
        var unavailable = new BookingService(jdbc, inventory, authority, absentDelivery, staff, records, commands, clock, sequences, 3);
        assertProblem(503, () -> unavailable.book(est, context, option, key));
        assertThat(used(option)).isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM customer_credential", Integer.class)).isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM operation_outcome", Integer.class)).isZero();

        Receipt committed = booking.book(est, context, option, key);
        byte[] other = new byte[32];
        other[0] = 1;
        var wrongDelivery = new CredentialDelivery(jdbc, records, transactionManager, "test",
                "test:" + Base64.getEncoder().encodeToString(other));
        var wrongKey = new BookingService(jdbc, inventory, authority, wrongDelivery, staff, records, commands, clock, sequences, 3);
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
        jdbc.update("INSERT INTO establishment (id,code,name,zone,policy) VALUES (?,?,?,?,?)",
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
        String route = "/api/v1/staff/tickets/{id}/priority";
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
        assertThat(workspace.dashboard(operator, flexible).lastDispatchReason()).isEqualTo("FAIRNESS_PROTECTION");
        assertProblem(403, () -> workspace.dashboard(reception, flexible));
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
        String route = "/api/v1/staff/dispatch/coordinated";
        String content = json.writeValueAsString(java.util.Map.of("counterIds", List.of(narrow, flexible)));
        UUID key = UUID.randomUUID();
        mvc.perform(get("/staff/operations").session(supervisorSession))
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
        mvc.perform(post("/api/v1/staff/walk-ins").header("Idempotency-Key", UUID.randomUUID())
                .contentType("application/json").content(admission).with(csrf())).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/v1/staff/walk-ins").session(session).header("Idempotency-Key", UUID.randomUUID())
                .contentType("application/json").content(admission)).andExpect(status().isForbidden());
        var response = mvc.perform(post("/api/v1/staff/walk-ins").session(session).with(csrf())
                .header("Idempotency-Key", UUID.randomUUID()).contentType("application/json").content(admission))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.status").value("WAITING"))
                .andExpect(header().string("Cache-Control", org.hamcrest.Matchers.containsString("no-store")))
                .andReturn().getResponse();
        String ticket = json.readTree(response.getContentAsString()).get("ticketId").asText();
        mvc.perform(get("/api/v1/tickets/" + ticket).cookie(new Cookie("QN_CUSTOMER", customer())))
                .andExpect(status().isNotFound());
        mvc.perform(post("/api/v1/staff/counters/{id}/call-next", counter).session(session).with(csrf())
                .header("Idempotency-Key", UUID.randomUUID()).contentType("application/json")
                .content("{\"ticketId\":\"" + ticket + "\"}")).andExpect(status().isBadRequest());
        var called = mvc.perform(post("/api/v1/staff/counters/{id}/call-next", counter).session(session).with(csrf())
                .header("Idempotency-Key", UUID.randomUUID()).contentType("application/json").content("{}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.outcome").value("FIFO_ORDER"))
                .andReturn().getResponse();
        String assignment = json.readTree(called.getContentAsString()).get("assignment").get("assignmentId").asText();
        mvc.perform(post("/api/v1/staff/assignments/{id}/start", assignment).session(session).with(csrf())
                .header("Idempotency-Key", UUID.randomUUID()).contentType("application/json")
                .content("{\"expectedState\":\"CALLED\"}")).andExpect(status().isForbidden());
    }

    @Test
    void customerPagesRenderAndPrivateProjectionKeepsAuthoritySeparate() throws Exception {
        mvc.perform(get("/book")).andExpect(status().isOk()).andExpect(view().name("book"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("/assets/journey.js")))
                .andExpect(header().string("Content-Security-Policy",
                        org.hamcrest.Matchers.containsString("connect-src 'self'")));
        mvc.perform(get("/access")).andExpect(status().isOk()).andExpect(view().name("access"));
        mvc.perform(get("/assets/journey.js")).andExpect(status().isOk());
        mvc.perform(get("/api/v1/catalog/calendar")).andExpect(status().isOk())
                .andExpect(jsonPath("$.firstDate").value(DAY.toString()));
        var htmlServices = mvc.perform(get("/api/v1/catalog/services")).andExpect(status().isOk()).andReturn();
        assertThat(htmlServices.getResponse().getContentAsString()).contains("General Registration");

        var selected = option("REGISTRATION", 0);
        String owner = customer();
        var booked = booking.book(est, owner, selected, UUID.randomUUID());
        UUID id = booked.booking().id();
        String secret = booked.delivery().grants().getFirst().secret();
        mvc.perform(get("/booking/{id}", id)).andExpect(status().isUnauthorized());
        mvc.perform(get("/booking/{id}", id).cookie(new Cookie("QN_CUSTOMER", customer())))
                .andExpect(status().isNotFound());
        Cookie viewer = new Cookie("QN_CUSTOMER", customer());
        String exchange = json.writeValueAsString(java.util.Map.of("secret", secret, "scope", "VIEW"));
        mvc.perform(post("/api/v1/customer/credentials/exchange").cookie(viewer).with(csrf())
                .contentType("application/json").content(exchange)).andExpect(status().isOk())
                .andExpect(jsonPath("$.bookingId").value(id.toString()));
        var page = mvc.perform(get("/booking/{id}", id).cookie(viewer)).andExpect(status().isOk())
                .andExpect(view().name("tracking"))
                .andExpect(header().string("Cache-Control", org.hamcrest.Matchers.containsString("no-store")))
                .andReturn().getResponse().getContentAsString();
        assertThat(page).doesNotContain(secret);
        long outcomes = count("SELECT COUNT(*) FROM operation_outcome");
        mvc.perform(get("/api/v1/bookings/{id}", id).cookie(viewer)).andExpect(status().isOk())
                .andExpect(jsonPath("$.manage").value(false)).andExpect(jsonPath("$.status").value("CONFIRMED"))
                .andExpect(jsonPath("$.service").value("General Registration"));
        mvc.perform(post("/api/v1/bookings/{id}/cancel", id).cookie(viewer).with(csrf())
                .header("Idempotency-Key", UUID.randomUUID())).andExpect(status().isNotFound());
        assertThat(count("SELECT COUNT(*) FROM operation_outcome")).isEqualTo(outcomes);
        mvc.perform(get("/api/v1/bookings/{id}", id).cookie(new Cookie("QN_CUSTOMER", owner)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.manage").value(true));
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
            mvc.perform(get("/booking/{id}", bookingId).cookie(customer)).andExpect(status().isOk());
            mvc.perform(get("/api/v1/bookings/{id}", bookingId).cookie(customer)).andExpect(status().isOk());
        }
        mvc.perform(get("/ticket/{id}", ticketId).cookie(customer)).andExpect(status().isOk());
        mvc.perform(get("/api/v1/tickets/{id}", ticketId).cookie(customer)).andExpect(status().isOk());
        mvc.perform(get("/booking/{id}", bookingId).cookie(customer)).andExpect(status().isTooManyRequests())
                .andExpect(header().string("Cache-Control", org.hamcrest.Matchers.containsString("no-store")));
        mvc.perform(get("/ticket/{id}", ticketId).cookie(customer)).andExpect(status().isTooManyRequests());
        mvc.perform(get("/api/v1/bookings/{id}", bookingId).cookie(customer)).andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.code").value("RATE_LIMIT_EXCEEDED"));
        mvc.perform(get("/api/v1/tickets/{id}", ticketId).cookie(customer)).andExpect(status().isTooManyRequests());

        clock.set(clock.instant().plusSeconds(60));
        mvc.perform(get("/ticket/{id}", ticketId).cookie(customer)).andExpect(status().isOk());
    }

    @Test
    void scopedStaffPagesLookupAndPollingDoNotMutateQueue() throws Exception {
        mvc.perform(get("/staff/reception")).andExpect(redirectedUrl("/staff/login"));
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
        mvc.perform(get("/staff/reception").session(receptionSession)).andExpect(status().isOk())
                .andExpect(view().name("reception"));
        mvc.perform(get("/staff/reception").session(supervisorSession)).andExpect(status().isForbidden());
        mvc.perform(get("/staff/counters/{id}", other).session(receptionSession)).andExpect(status().isForbidden());
        mvc.perform(get("/staff/operations").session(supervisorSession)).andExpect(status().isOk());
        mvc.perform(get("/staff/operations").session(adminSession)).andExpect(status().isForbidden());
        mvc.perform(get("/staff/admin").session(adminSession)).andExpect(status().isOk());
        var selected = option("REGISTRATION", 0);
        Receipt booked = booking.book(est, customer(), selected, UUID.randomUUID());
        mvc.perform(get("/api/v1/staff/bookings/lookup").session(receptionSession)
                .param("reference", booked.booking().bookingReference())).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED")).andExpect(jsonPath("$.delivery").doesNotExist());
        mvc.perform(get("/api/v1/staff/dashboard").session(receptionSession).param("counter", counter.toString()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.counters[0].occupancy").value("IDLE"))
                .andExpect(jsonPath("$.mayServe").value(false));
        mvc.perform(get("/api/v1/staff/dashboard").session(supervisorSession).param("counter", other.toString()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.mayCall").value(false));
        assertThat(count("SELECT COUNT(*) FROM ticket")).isZero();
        assertThat(count("SELECT COUNT(*) FROM dispatch_record")).isZero();
        jdbc.update("DELETE FROM staff_counter WHERE staff_id=?", bytes(reception.id()));
        mvc.perform(get("/api/v1/staff/dashboard").session(receptionSession).param("counter", counter.toString()))
                .andExpect(status().isForbidden());
    }

    private org.springframework.mock.web.MockHttpSession signIn(String username, String password) throws Exception {
        var response = mvc.perform(post("/staff/login").with(csrf()).param("username", username).param("password", password))
                .andExpect(redirectedUrl("/staff")).andReturn();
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
        StaffPrincipal account = staff.loadUserByUsername(seedStaff(role));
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
        jdbc.update("INSERT INTO staff_role (staff_id,role) VALUES (?,?)", bytes(id), role);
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
        var session = inventory.sessions(est, service, DAY, BASE).getFirst();
        // Read the exact fixture slot even when its quota is exhausted.
        UUID option = jdbc.query("""
                SELECT i.id FROM booking_inventory i JOIN session_service ss ON i.session_service_id=ss.id
                JOIN service s ON s.id=ss.service_id WHERE ss.session_id=? AND s.code=? ORDER BY i.slot_start
                """, (rs,row) -> io.queuenexus.shared.BinaryUuid.fromBytes(rs.getBytes(1)), bytes(session.id()), service).get(index);
        return new Selection(session.id(), option, service, DAY);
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
