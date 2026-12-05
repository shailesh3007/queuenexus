package io.queuenexus.booking;

import static io.queuenexus.shared.BinaryUuid.bytes;
import static io.queuenexus.shared.BinaryUuid.fromBytes;

import io.queuenexus.booking.WindowInventory.Establishment;
import io.queuenexus.booking.WindowInventory.Window;
import io.queuenexus.identity.StaffDirectory;
import io.queuenexus.identity.StaffPrincipal;
import io.queuenexus.identity.customer.CredentialDelivery;
import io.queuenexus.identity.customer.CredentialDelivery.Allocation;
import io.queuenexus.identity.customer.CredentialDelivery.Credentials;
import io.queuenexus.identity.customer.CustomerAuthority;
import io.queuenexus.identity.customer.CustomerAuthority.Scope;
import io.queuenexus.reliability.CommandRecords;
import io.queuenexus.reliability.CommandRecords.Actor;
import io.queuenexus.reliability.CommandRecords.Outcome;
import io.queuenexus.reliability.CommandTransaction;
import io.queuenexus.reliability.SequenceAllocator;
import io.queuenexus.shared.BusinessProblem;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class BookingService {
    public record Selection(UUID sessionId, UUID inventoryId, String service, LocalDate date) { }
    public record AssistedSelection(Selection selection, UUID recipientReference, boolean verifiedPresent) { }
    public enum CancellationReason { CUSTOMER_REQUEST, BOOKED_IN_ERROR }
    public enum ReplacementReason { LOST, COMPROMISED }
    public record Status(UUID id, String bookingReference, String status, Instant claimDeadline, String nextAction) { }
    public record Receipt(Status booking, UUID credentialId, Credentials delivery, int httpStatus) { }
    private record SafeReceipt(Status booking, UUID credentialId) { }
    private record Reservation(UUID id, UUID inventory, UUID reference, String status, Instant deadline) {
        Status projection(Instant now) {
            String current = status.equals("CONFIRMED") && !now.isBefore(deadline) ? "EXPIRED" : status;
            return new Status(id, "B-" + reference, current, deadline,
                    current.equals("CONFIRMED") ? "ARRIVE_FOR_BOOKING" : "NONE");
        }
    }

    private final JdbcTemplate jdbc;
    private final WindowInventory inventory;
    private final CustomerAuthority authority;
    private final CredentialDelivery delivery;
    private final StaffDirectory staff;
    private final CommandRecords records;
    private final CommandTransaction commands;
    private final int activeLimit;
    private final Clock clock;
    private final SequenceAllocator sequences;

    public BookingService(JdbcTemplate jdbc, WindowInventory inventory, CustomerAuthority authority,
            CredentialDelivery delivery, StaffDirectory staff, CommandRecords records, CommandTransaction commands, Clock clock, SequenceAllocator sequences,
            @Value("${queuenexus.booking.active-context-limit:3}") int activeLimit) {
        if (activeLimit < 1) {
            throw new IllegalArgumentException("Active booking limit must be positive");
        }
        this.jdbc = jdbc;
        this.inventory = inventory;
        this.authority = authority;
        this.delivery = delivery;
        this.staff = staff;
        this.records = records;
        this.commands = commands;
        this.activeLimit = activeLimit;
        this.clock = clock;
        this.sequences = sequences;
    }

    public Receipt book(Establishment est, String cookie, Selection selection, UUID key) {
        return commands.execute(est.id(),
                () -> prepare(customer(est, cookie, clock.instant()), "BOOK", key), (now, nonce) -> {
            Actor actor = customer(est, cookie, now);
            return book(est, actor, actor.id(), selection, selection, key, now, nonce);
        });
    }

    public Receipt assist(Establishment est, StaffPrincipal principal, AssistedSelection request, UUID key) {
        return commands.execute(est.id(),
                () -> prepare(receptionist(est, principal), "BOOK", key), (now, nonce) -> {
            Actor actor = receptionist(est, principal);
            if (!request.verifiedPresent() || request.recipientReference() == null) {
                throw new BusinessProblem(400, "VALIDATION_FAILED", "Verified physical presence is required.");
            }
            return book(est, actor, null, request.selection(), request, key, now, nonce);
        });
    }

    private Receipt book(Establishment est, Actor actor, UUID context, Selection selection,
            Object request, UUID key, Instant now, Allocation nonce) {
        byte[] fingerprint = records.fingerprint(request);
        var existing = records.find(actor, "BOOK", key);
        if (existing.isPresent()) {
            Outcome outcome = existing.get();
            if (context != null) {
                authority.authorize(context, outcome.target(), Scope.MANAGE, now);
            }
            return replay(actor, outcome, fingerprint, now);
        }
        Window window = inventory.window(est, selection.sessionId(), selection.inventoryId(), selection.service());
        if (!window.date().equals(selection.date())) {
            throw BusinessProblem.missing();
        }
        inventory.requireBookable(est, window, now);
        if (context != null) {
            requireCustomerLimit(est.id(), context, window, now);
        }
        UUID id = UUID.randomUUID();
        UUID chain = UUID.randomUUID();
        UUID operation = UUID.randomUUID();
        jdbc.update("INSERT INTO replacement_chain (id,est_id) VALUES (?,?)", bytes(chain), bytes(est.id()));
        long sequence = sequences.next(est.id(), SequenceAllocator.Kind.BOOKING, null);
        UUID reference = UUID.randomUUID();
        jdbc.update("""
                INSERT INTO reservation (id,est_id,inventory_id,chain_id,context_id,booking_sequence,booking_reference,
                    status,booked_at,early_at,preference_at,claim_deadline)
                VALUES (?,?,?,?,?,?,?,'CONFIRMED',?,?,?,?)
                """, bytes(id), bytes(est.id()), bytes(window.id()), bytes(chain), context == null ? null : bytes(context),
                sequence, bytes(reference), Timestamp.from(now), Timestamp.from(window.start().minus(10, ChronoUnit.MINUTES)),
                Timestamp.from(window.start()), Timestamp.from(window.deadline()));
        moveQuota(window.id(), id, operation, true, now);
        Credentials credentials = authority.issue(id, context, now);
        Status status = new Reservation(id, window.id(), reference, "CONFIRMED", window.deadline()).projection(now);
        return complete(actor, "BOOK", key, operation, id, fingerprint, new SafeReceipt(status, null), 201,
                context == null ? "VERIFIED_PRIVATE_HANDOFF" : "SELF_SERVICE", credentials, nonce, now);
    }

    public Status status(Establishment est, String cookie, UUID id, Instant now) {
        Actor actor = customer(est, cookie, now);
        authority.authorize(actor.id(), id, Scope.VIEW, now);
        return reservation(est.id(), id, false).projection(now);
    }

    public CustomerAuthority.Access exchange(Establishment est, String cookie, String secret, Scope scope) {
        return commands.execute(est.id(), now -> {
            Actor actor = customer(est, cookie, now);
            return authority.exchange(est.id(), actor.id(), secret, scope, now);
        });
    }

    public Receipt cancel(Establishment est, String cookie, StaffPrincipal principal, UUID id,
            CancellationReason reason, UUID key) {
        return commands.execute(est.id(), now -> {
            Actor actor = principal == null ? customer(est, cookie, now) : receptionist(est, principal);
            if (principal == null) {
                authority.authorize(actor.id(), id, Scope.MANAGE, now);
            }
            return terminate(actor, id, "CANCEL", "CANCELLED", reason.name(), key, now);
        });
    }

    public Receipt replace(Establishment est, String cookie, UUID credential, UUID expected, Scope scope,
            ReplacementReason reason, UUID key) {
        return commands.execute(est.id(),
                () -> prepare(customer(est, cookie, clock.instant()), "CREDENTIAL_REPLACE", key), (now, nonce) -> {
            Actor actor = customer(est, cookie, now);
            UUID target = authority.target(est.id(), credential);
            authority.authorize(actor.id(), target, Scope.MANAGE, now);
            byte[] fingerprint = records.fingerprint(List.of(credential, expected, scope, reason));
            var existing = records.find(actor, "CREDENTIAL_REPLACE", key);
            if (existing.isPresent()) {
                authority.authorize(actor.id(), existing.get().target(), Scope.MANAGE, now);
                return replay(actor, existing.get(), fingerprint, now);
            }
            if (!credential.equals(expected)) {
                throw BusinessProblem.conflict("CREDENTIAL_VERSION_CONFLICT", "The credential has changed.");
            }
            Reservation current = reservation(est.id(), target, true);
            authority.revoke(target, expected, scope, now);
            Credentials issued = new Credentials(List.of(authority.issue(target, actor.id(), scope, now)));
            return complete(actor, "CREDENTIAL_REPLACE", key, UUID.randomUUID(), target, fingerprint,
                    new SafeReceipt(current.projection(now), issued.grants().getFirst().credentialId()), 200,
                    reason.name(), issued, nonce, now);
        });
    }

    public void reconcile(Establishment est, UUID id) {
        commands.execute(est.id(), now -> {
            Reservation candidate = reservation(est.id(), id, false);
            if (candidate.status().equals("CONFIRMED") && !now.isBefore(candidate.deadline())) {
                UUID key = UUID.nameUUIDFromBytes((id + "/" + candidate.deadline()).getBytes(StandardCharsets.UTF_8));
                terminate(new Actor(est.id(), est.id(), "SYSTEM", "SYSTEM"), id,
                        "EXPIRE", "EXPIRED", "CLAIM_DEADLINE_REACHED", key, now);
            }
            return null;
        });
    }

    private Receipt terminate(Actor actor, UUID id, String operation, String state, String reason, UUID key, Instant now) {
        byte[] fingerprint = records.fingerprint(List.of(id, reason));
        var existing = records.find(actor, operation, key);
        if (existing.isPresent()) {
            if (actor.kind().equals("CUSTOMER")) {
                authority.authorize(actor.id(), existing.get().target(), Scope.MANAGE, now);
            }
            return replay(actor, existing.get(), fingerprint, now);
        }
        Reservation snapshot = reservation(actor.establishment(), id, false);
        jdbc.queryForObject("SELECT id FROM booking_inventory WHERE id=? FOR UPDATE", byte[].class, bytes(snapshot.inventory()));
        Reservation current = reservation(actor.establishment(), id, true);
        if (!current.status().equals("CONFIRMED")) {
            throw BusinessProblem.conflict("INVALID_STATE_TRANSITION", "This reservation is no longer unclaimed and confirmed.");
        }
        if (operation.equals("CANCEL") && !now.isBefore(current.deadline())) {
            throw BusinessProblem.conflict("RESERVATION_EXPIRED", "The reservation has expired.");
        }
        UUID operationId = UUID.randomUUID();
        Instant terminalAt = operation.equals("EXPIRE") ? current.deadline() : now;
        jdbc.update("UPDATE reservation SET status=?,terminal_at=? WHERE id=?", state, Timestamp.from(terminalAt), bytes(id));
        moveQuota(current.inventory(), id, operationId, false, now);
        Status status = new Reservation(id, current.inventory(), current.reference(), state, current.deadline()).projection(now);
        return complete(actor, operation, key, operationId, id, fingerprint,
                new SafeReceipt(status, null), 200, reason, null, null, now);
    }

    private Allocation prepare(Actor actor, String operation, UUID key) {
        // This unlocked check avoids burning nonces on ordinary replay. The command rechecks under the barrier.
        return records.retained(actor, operation, key) ? null : delivery.reserve();
    }

    private Receipt complete(Actor actor, String operation, UUID key, UUID id, UUID target, byte[] fingerprint,
            SafeReceipt safe, int status, String reason, Credentials credentials, Allocation nonce, Instant now) {
        Outcome outcome = new Outcome(id, target, fingerprint, records.serialize(safe), status);
        records.audit(actor, operation, id, target, reason, safe.booking().status(), now);
        records.write(actor, operation, key, outcome, now);
        if (credentials != null) {
            delivery.store(actor.establishment(), outcome, nonce, credentials, now);
        }
        return new Receipt(safe.booking(), safe.credentialId(), credentials, status);
    }

    private Receipt replay(Actor actor, Outcome outcome, byte[] fingerprint, Instant now) {
        CommandRecords.requireSame(outcome, fingerprint);
        SafeReceipt safe = records.deserialize(outcome.safeResult(), SafeReceipt.class);
        Credentials credentials = delivery.recover(actor.establishment(), outcome, now)
                .filter(original -> original.grants().stream().allMatch(grant -> authority.active(outcome.target(), grant, now)))
                .orElse(null);
        return new Receipt(safe.booking(), safe.credentialId(), credentials, outcome.status());
    }

    private Reservation reservation(UUID est, UUID id, boolean lock) {
        return jdbc.query("""
                SELECT id,inventory_id,booking_reference,status,claim_deadline FROM reservation WHERE est_id=? AND id=?
                """ + (lock ? " FOR UPDATE" : ""), (rs,row) -> new Reservation(fromBytes(rs.getBytes(1)),
                fromBytes(rs.getBytes(2)), fromBytes(rs.getBytes(3)), rs.getString(4), rs.getTimestamp(5).toInstant()),
                bytes(est), bytes(id)).stream().findFirst().orElseThrow(BusinessProblem::missing);
    }

    private Actor customer(Establishment est, String cookie, Instant now) {
        return new Actor(est.id(), authority.require(est.id(), cookie, now).id(), "CUSTOMER", "ANONYMOUS_CUSTOMER");
    }

    private Actor receptionist(Establishment est, StaffPrincipal principal) {
        if (principal == null || !est.id().equals(principal.establishmentId())) {
            throw BusinessProblem.forbidden();
        }
        return staff.current(principal.id()).filter(principal::hasSameAuthority)
                .filter(current -> current.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_RECEPTIONIST")))
                .map(current -> new Actor(est.id(), current.id(), "STAFF", "RECEPTIONIST"))
                .orElseThrow(BusinessProblem::forbidden);
    }

    private void requireCustomerLimit(UUID est, UUID context, Window window, Instant now) {
        Integer count = jdbc.queryForObject("""
                SELECT COUNT(*) FROM reservation
                WHERE est_id=? AND context_id=? AND status='CONFIRMED' AND claim_deadline>?
                """, Integer.class, bytes(est), bytes(context), Timestamp.from(now));
        boolean duplicate = Boolean.TRUE.equals(jdbc.queryForObject("""
                SELECT EXISTS(SELECT 1 FROM reservation r JOIN booking_inventory i ON i.id=r.inventory_id
                JOIN session_service ss ON ss.id=i.session_service_id JOIN operating_session os ON os.id=ss.session_id
                WHERE r.est_id=? AND r.context_id=? AND r.status='CONFIRMED' AND r.claim_deadline>?
                  AND ss.service_id=? AND os.business_date=?)
                """, Boolean.class, bytes(est), bytes(context), Timestamp.from(now), bytes(window.service()), window.date()));
        if (count >= activeLimit || duplicate) {
            throw BusinessProblem.conflict("INVALID_STATE_TRANSITION", "The active reservation limit has been reached.");
        }
    }

    private void moveQuota(UUID inventoryId, UUID reservationId, UUID operationId, boolean consume, Instant now) {
        int writes = consume ? jdbc.update("""
                UPDATE booking_inventory SET used_units=used_units+1 WHERE id=? AND used_units<unit_cap
                """, bytes(inventoryId)) : jdbc.update("""
                UPDATE booking_inventory SET used_units=used_units-1 WHERE id=? AND used_units>0
                """, bytes(inventoryId));
        if (writes != 1) {
            if (consume) {
                throw BusinessProblem.conflict("BOOKING_QUOTA_EXHAUSTED", "This booking window has no remaining quota.");
            }
            throw new IllegalStateException("Missing reserved quota");
        }
        jdbc.update("""
                INSERT INTO quota_movement (reservation_id,inventory_id,kind,at,operation_id) VALUES (?,?,?,?,?)
                """, bytes(reservationId), bytes(inventoryId), consume ? "CONSUME" : "RELEASE",
                Timestamp.from(now), bytes(operationId));
    }
}
