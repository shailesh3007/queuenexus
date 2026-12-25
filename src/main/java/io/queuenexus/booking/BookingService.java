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
import io.queuenexus.identity.customer.CustomerCapturePolicy;
import io.queuenexus.platform.PlatformFingerprints;
import io.queuenexus.reliability.CommandRecords;
import io.queuenexus.reliability.ReconciliationGate;
import io.queuenexus.reliability.CommandRecords.Actor;
import io.queuenexus.reliability.CommandRecords.Outcome;
import io.queuenexus.reliability.CommandTransaction;
import io.queuenexus.policy.DispatchPolicy.BookingMode;
import io.queuenexus.reliability.DisplayIssues;
import io.queuenexus.reliability.SequenceAllocator;
import io.queuenexus.shared.BusinessProblem;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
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
    public record Status(UUID id, String bookingReference, String status, Instant claimDeadline, String nextAction, Long displayNumber) { }
    public record ReplacementOptions(String serviceCode, List<RecoverySession> sessions) { }
    public record RecoverySession(WindowInventory.Session session, List<WindowInventory.Option> options) { }
    public record Receipt(Status booking, UUID credentialId, Credentials delivery, int httpStatus) { }
    public record AssistedCredentialReceipt(UUID visitId, String targetKind, UUID credentialId, Scope scope,
                                            Credentials delivery, int httpStatus) {
        @Override public String toString() { return "AssistedCredentialReceipt[private]"; }
    }
    public record BookingAllowance(int active, int maximum) { }
    private record SafeReceipt(Status booking, UUID credentialId, String fingerprintKeyId) {
        SafeReceipt(Status booking, UUID credentialId) { this(booking,credentialId,null); }
    }
    private record SafeAssistedCredentialReceipt(UUID visitId, String targetKind, UUID credentialId, Scope scope,
                                                  ReplacementReason reason) { }
    private record Reservation(UUID id, UUID inventory, UUID reference, String status, Instant deadline,
                               Long displayNumber, boolean recoveryDeclined) {
        Reservation(UUID id, UUID inventory, UUID reference, String status, Instant deadline, Long displayNumber) {
            this(id, inventory, reference, status, deadline, displayNumber, false);
        }

        boolean expired(Instant now) {
            return status.equals("EXPIRED") || (status.equals("CONFIRMED") && !now.isBefore(deadline));
        }

        Status projection(Instant now) {
            String current = expired(now) ? "EXPIRED" : status;
            return new Status(id, "B-" + reference, current, deadline,
                    current.equals("CONFIRMED") ? "ARRIVE_FOR_BOOKING" : recoveryDeclined ? "RECOVERY_DECLINED" : "NONE",
                    displayNumber);
        }
    }

    private final JdbcTemplate jdbc;
    private final WindowInventory inventory;
    private final CustomerAuthority authority;
    private final CredentialDelivery delivery;
    private final StaffDirectory staff;
    private final CommandRecords records;
    private final CommandTransaction commands;
    private final ReconciliationGate gate;
    private final int activeLimit;
    private final Clock clock;
    private final SequenceAllocator sequences;
    private final DisplayIssues displays;
    private final QuotaLedger quota;
    private final VisitChains chains;
    private final CustomerCapturePolicy capture;
    private final PlatformFingerprints protectedFingerprints;

    @org.springframework.beans.factory.annotation.Autowired
    public BookingService(JdbcTemplate jdbc, WindowInventory inventory, CustomerAuthority authority,
            CredentialDelivery delivery, StaffDirectory staff, CommandRecords records, CommandTransaction commands, Clock clock,
            SequenceAllocator sequences, DisplayIssues displays, QuotaLedger quota, VisitChains chains, ReconciliationGate gate,
            @Value("${queuenexus.booking.active-context-limit:3}") int activeLimit,
            CustomerCapturePolicy capture, PlatformFingerprints protectedFingerprints) {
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
        this.gate = gate;
        this.activeLimit = activeLimit;
        this.clock = clock;
        this.sequences = sequences;
        this.displays = displays;
        this.quota = quota;
        this.chains = chains;
        this.capture=capture;
        this.protectedFingerprints=protectedFingerprints;
    }

    public Receipt book(Establishment est, String cookie, Selection selection, UUID key) {
        return book(est,cookie,selection,null,null,key);
    }

    public Receipt book(Establishment est,String cookie,Selection selection,Long policyVersion,
            CustomerCapturePolicy.Data customerData,UUID key) {
        return commands.execute(est.id(),
                () -> {
                    io.queuenexus.tenant.Tenants.requireIntake(jdbc, est.id());
                    return prepare(customer(est, cookie, clock.instant()), "BOOK", key);
                }, (now, nonce) -> {
            io.queuenexus.tenant.Tenants.requireIntake(jdbc, est.id());
            Actor actor = customer(est, cookie, now);
            return book(est, actor, actor.id(), selection, selection, key, now, nonce,
                    policyVersion,customerData,false);
        });
    }

    public Receipt assist(Establishment est, StaffPrincipal principal, AssistedSelection request, UUID key) {
        return assist(est,principal,request,null,null,false,key);
    }

    public Receipt assist(Establishment est,StaffPrincipal principal,AssistedSelection request,Long policyVersion,
            CustomerCapturePolicy.Data customerData,boolean anonymous,UUID key) {
        return commands.execute(est.id(),
                () -> {
                    io.queuenexus.tenant.Tenants.requireIntake(jdbc, est.id());
                    return prepare(receptionist(est, principal), "BOOK", key);
                }, (now, nonce) -> {
            io.queuenexus.tenant.Tenants.requireIntake(jdbc, est.id());
            Actor actor = receptionist(est, principal);
            if (!request.verifiedPresent() || request.recipientReference() == null) {
                throw new BusinessProblem(400, "VALIDATION_FAILED", "Verified physical presence is required.");
            }
            return book(est, actor, null, request.selection(), request, key, now, nonce,
                    policyVersion,customerData,anonymous);
        });
    }

    private Receipt book(Establishment est, Actor actor, UUID context, Selection selection,
            Object request, UUID key, Instant now, Allocation nonce,Long policyVersion,
            CustomerCapturePolicy.Data customerData,boolean anonymous) {
        boolean protectedRequest=(policyVersion!=null && policyVersion!=0) || customerData!=null || anonymous;
        String canonical=records.serialize(java.util.Arrays.asList(request,policyVersion,customerData,anonymous));
        var existing = records.find(actor, "BOOK", key);
        String fingerprintKeyId=existing.isPresent()
                ? records.deserialize(existing.get().safeResult(),SafeReceipt.class).fingerprintKeyId()
                : protectedRequest ? protectedFingerprints.activeKey() : null;
        if(existing.isPresent() && fingerprintKeyId==null && protectedRequest)
            throw BusinessProblem.conflict("IDEMPOTENCY_KEY_CONFLICT","The operation key was used for a different request.");
        byte[] fingerprint=fingerprintKeyId==null ? records.fingerprint(request)
                : protectedFingerprints.customerIntake(fingerprintKeyId,actor.id(),key,est.id(),"BOOK",canonical);
        if (existing.isPresent()) {
            Outcome outcome = existing.get();
            if (context != null) {
                authority.authorize(est.id(), context, outcome.target(), Scope.MANAGE, now);
            }
            return replay(actor, outcome, fingerprint, now);
        }
        gate.requireAvailable(est.id());
        Window window = inventory.window(est, selection.sessionId(), selection.inventoryId(), selection.service());
        if (!window.date().equals(selection.date())) {
            throw BusinessProblem.missing();
        }
        inventory.requireBookable(est, window, now);
        if (context != null) {
            requireCustomerLimit(est.id(), context, window, now, false);
        }
        CustomerCapturePolicy.Captured captured=capture.capture(est.id(),policyVersion,customerData,anonymous,now);
        UUID chain = UUID.randomUUID();
        jdbc.update("INSERT INTO replacement_chain (id,est_id) VALUES (?,?)", bytes(chain), bytes(est.id()));
        return confirm(actor, context, window, chain, 0, null, key, fingerprint, now, nonce,
                captured,fingerprintKeyId);
    }

    private Receipt confirm(Actor actor, UUID context, Window window, UUID chain, int ordinal,
                            VisitChains.Member predecessor, UUID key, byte[] fingerprint, Instant now, Allocation nonce) {
        return confirm(actor,context,window,chain,ordinal,predecessor,key,fingerprint,now,nonce,null,null);
    }

    private Receipt confirm(Actor actor, UUID context, Window window, UUID chain, int ordinal,
                            VisitChains.Member predecessor, UUID key, byte[] fingerprint, Instant now, Allocation nonce,
                            CustomerCapturePolicy.Captured captured,String fingerprintKeyId) {
        UUID establishment = actor.establishment();
        UUID id = UUID.randomUUID();
        UUID operation = UUID.randomUUID();
        long sequence = sequences.next(establishment, SequenceAllocator.Kind.BOOKING, null);
        UUID reference = UUID.randomUUID();
        var display = window.mode() == BookingMode.SEQUENCE_BASED ? displays.issue(establishment, window.date(), now) : null;
        Instant early = display == null ? window.start().minus(10, ChronoUnit.MINUTES) : window.start();
        jdbc.update("""
                INSERT INTO reservation (id,est_id,inventory_id,chain_id,chain_ordinal,predecessor_id,context_id,booking_sequence,
                    booking_reference,status,booked_at,early_at,preference_at,claim_deadline,display_issue_id)
                VALUES (?,?,?,?,?,?,?,?,?,'CONFIRMED',?,?,?,?,?)
                """, bytes(id), bytes(establishment), bytes(window.id()), bytes(chain), ordinal,
                predecessor == null ? null : bytes(predecessor.id()), context == null ? null : bytes(context),
                sequence, bytes(reference), Timestamp.from(now), Timestamp.from(early),
                Timestamp.from(window.start()), Timestamp.from(window.deadline()), display == null ? null : bytes(display.id()));
        if(captured!=null && (captured.customerId()!=null || captured.comments()!=null)) {
            jdbc.update("UPDATE reservation SET tenant_customer_id=?,visit_comments=?,privacy_notice_version=? WHERE est_id=? AND id=?",
                    captured.customerId()==null?null:bytes(captured.customerId()),captured.comments(),captured.noticeVersion(),
                    bytes(establishment),bytes(id));
        } else if(predecessor!=null) {
            jdbc.update("""
                    UPDATE reservation target JOIN reservation source ON source.est_id=target.est_id AND source.id=target.predecessor_id
                    SET target.tenant_customer_id=source.tenant_customer_id,target.visit_comments=source.visit_comments,
                        target.privacy_notice_version=source.privacy_notice_version
                    WHERE target.est_id=? AND target.id=?
                    """,bytes(establishment),bytes(id));
        }
        if (predecessor != null) {
            chains.linkReplacement(establishment, predecessor, id);
        }
        quota.consume(establishment, window.id(), id, operation, now);
        Credentials credentials = authority.issue(establishment, id, context, now);
        Status status = new Reservation(id, window.id(), reference, "CONFIRMED", window.deadline(),
                display == null ? null : display.number()).projection(now);
        String reason = predecessor == null && context == null ? "VERIFIED_PRIVATE_HANDOFF" : "SELF_SERVICE";
        if (predecessor == null) {
            return complete(actor, "BOOK", key, operation, id, fingerprint, new SafeReceipt(status, null,fingerprintKeyId), 201,
                    reason, credentials, nonce, now);
        }
        return complete(actor, "REPLACE", key, operation, id, fingerprint, new SafeReceipt(status, null), 201,
                "CUSTOMER_REQUEST", Map.of("predecessorId", predecessor.id(), "chainOrdinal", ordinal,
                        "bookingStatus", status.status()), credentials, nonce, now);
    }

    public boolean mayReplace(Establishment est, UUID id, Instant now) {
        return reservation(est.id(), id, false).expired(now)
                && chains.mayReplace(est.id(), chains.member(est.id(), id).chain(), now);
    }

    public BookingAllowance allowance(Establishment est, String cookie, Instant now) {
        UUID context = authority.require(est.id(), cookie, now).id();
        return new BookingAllowance(activeBookingCount(est.id(), context, now), activeLimit);
    }

    public ReplacementOptions replacementOptions(Establishment est, String cookie, UUID id, LocalDate date) {
        Instant now = clock.instant();
        Actor actor = customer(est, cookie, now);
        authority.authorize(est.id(), actor.id(), id, Scope.MANAGE, now);
        var source = chains.member(est.id(), id);
        if (!reservation(est.id(), id, false).expired(now) || !chains.mayReplace(est.id(), source.chain(), now)) {
            throw VisitChains.unavailable();
        }
        return new ReplacementOptions(source.serviceCode(), inventory.sessions(est, source.serviceCode(), date, now).stream()
                .map(session -> new RecoverySession(session,
                        inventory.recoveryAvailability(est, session.id(), source.serviceCode(), date, now)))
                .filter(session -> !session.options().isEmpty()).toList());
    }

    public Receipt replaceBooking(Establishment est, String cookie, UUID id, Selection selection, UUID key) {
        return commands.execute(est.id(),
                () -> prepare(customer(est, cookie, clock.instant()), "REPLACE", key), (now, nonce) -> {
            Actor actor = customer(est, cookie, now);
            authority.authorize(est.id(), actor.id(), id, Scope.MANAGE, now);
            var fingerprint = records.fingerprint(List.of(id, selection));
            var existing = records.find(actor, "REPLACE", key);
            if (existing.isPresent()) {
                authority.authorize(est.id(), actor.id(), existing.get().target(), Scope.MANAGE, now);
                return replay(actor, existing.get(), fingerprint, now);
            }
            gate.requireAvailable(est.id());
            var source = chains.member(est.id(), id);
            if (!reservation(est.id(), id, false).expired(now)) {
                throw VisitChains.unavailable();
            }
            var destination = inventory.preview(est, selection.sessionId(), selection.inventoryId(), selection.service());
            if (!source.service().equals(destination.service()) || !selection.date().equals(destination.date())) {
                throw BusinessProblem.missing();
            }
            reconcileChainExpiry(est.id(), source.chain(), destination.id(), now);
            var window = inventory.window(est, selection.sessionId(), selection.inventoryId(), selection.service());
            inventory.requireBookable(est, window, now);
            requireCustomerLimit(est.id(), actor.id(), window, now, true);
            if (!chains.mayReplace(est.id(), source.chain(), now)) {
                throw VisitChains.unavailable();
            }
            int ordinal = chains.allocateReplacement(est.id(), source.chain());
            return confirm(actor, actor.id(), window, source.chain(), ordinal, source, key, fingerprint, now, nonce);
        });
    }

    public Status declineRecovery(Establishment est, String cookie, UUID id, UUID key) {
        return commands.execute(est.id(), now -> {
            Actor actor = customer(est, cookie, now);
            authority.authorize(est.id(), actor.id(), id, Scope.MANAGE, now);
            byte[] fingerprint = records.fingerprint(id);
            var replay = records.find(actor, "DECLINE", key);
            if (replay.isPresent()) {
                return replay(actor, replay.get(), fingerprint, now).booking();
            }
            gate.requireAvailable(est.id());
            if (!reservation(est.id(), id, false).expired(now)) {
                throw VisitChains.unavailable();
            }
            expireDue(est.id(), id, now);
            jdbc.update("""
                    UPDATE reservation SET recovery_declined_at=COALESCE(recovery_declined_at,?)
                    WHERE est_id=? AND id=? AND status='EXPIRED'
                    """, Timestamp.from(now), bytes(est.id()), bytes(id));
            var status = reservation(est.id(), id, false).projection(now);
            return complete(actor, "DECLINE", key, UUID.randomUUID(), id, fingerprint, new SafeReceipt(status, null), 200,
                    "CUSTOMER_REQUEST", null, null, now).booking();
        });
    }

    @org.springframework.transaction.annotation.Transactional(
            propagation = org.springframework.transaction.annotation.Propagation.MANDATORY)
    public void reconcileChainExpiry(UUID establishment, UUID chain, UUID additionalInventory, Instant now) {
        var due = chains.expiredUnreconciled(establishment, chain, now);
        var inventories = due.stream().map(VisitChains.Due::inventory);
        if (additionalInventory != null) {
            inventories = Stream.concat(inventories, Stream.of(additionalInventory));
        }
        inventories.distinct().sorted(java.util.Comparator.comparing(UUID::toString)).forEach(inventoryId -> quota.lock(establishment, inventoryId));
        for (var member : due) {
            expireDue(establishment, member.reservation(), now);
        }
    }

    public Status status(Establishment est, String cookie, UUID id, Instant now) {
        Actor actor = customer(est, cookie, now);
        authority.authorize(est.id(), actor.id(), id, Scope.VIEW, now);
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
                authority.authorize(est.id(), actor.id(), id, Scope.MANAGE, now);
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
            authority.authorize(est.id(), actor.id(), target, Scope.MANAGE, now);
            byte[] fingerprint = records.fingerprint(List.of(credential, expected, scope, reason));
            var existing = records.find(actor, "CREDENTIAL_REPLACE", key);
            if (existing.isPresent()) {
                authority.authorize(est.id(), actor.id(), existing.get().target(), Scope.MANAGE, now);
                return replay(actor, existing.get(), fingerprint, now);
            }
            gate.requireAvailable(est.id());
            if (!credential.equals(expected)) {
                throw BusinessProblem.conflict("CREDENTIAL_VERSION_CONFLICT", "The credential has changed.");
            }
            Reservation current = reservation(est.id(), target, true);
            authority.revoke(est.id(), target, expected, scope, now);
            Credentials issued = new Credentials(List.of(authority.issue(est.id(), target, actor.id(), scope, now)));
            return complete(actor, "CREDENTIAL_REPLACE", key, UUID.randomUUID(), target, fingerprint,
                    new SafeReceipt(current.projection(now), issued.grants().getFirst().credentialId()), 200,
                    reason.name(), issued, nonce, now);
        });
    }

    public AssistedCredentialReceipt recoverCredential(Establishment est, StaffPrincipal principal, String targetKind,
            UUID visitId, UUID proofCredentialId, String proofSecret, Scope requestedScope,
            ReplacementReason reason, boolean customerRequested, boolean confirmed, UUID key) {
        final String operation = "STAFF_CREDENTIAL_RECOVERY";
        return commands.execute(est.id(),
                () -> prepare(supervisor(est, principal), operation, key), (now, nonce) -> {
            Actor actor = supervisor(est, principal);
            if (!customerRequested || !confirmed) {
                throw new BusinessProblem(400, "VALIDATION_FAILED", "Customer request and recovery confirmation are required.");
            }
            byte[] proofDigest = authority.recoveryProofDigest(proofSecret);
            byte[] fingerprint = records.fingerprint(List.of(targetKind, visitId, proofCredentialId,
                    proofDigest == null ? "INVALID_PROOF" : java.util.Base64.getEncoder().encodeToString(proofDigest),
                    requestedScope, reason, customerRequested, confirmed));
            var existing = records.find(actor, operation, key);
            if (existing.isPresent()) {
                Outcome outcome = existing.get();
                CommandRecords.requireSame(outcome, fingerprint);
                Scope verified = authority.verifyRecoveryProof(est.id(), targetKind, visitId,
                        proofCredentialId, proofSecret, now, true);
                if (verified != requestedScope || !visitId.equals(outcome.target())) {
                    throw BusinessProblem.missing();
                }
                SafeAssistedCredentialReceipt safe = records.deserialize(outcome.safeResult(), SafeAssistedCredentialReceipt.class);
                Credentials recovered = delivery.recover(est.id(), outcome, now).orElse(null);
                return new AssistedCredentialReceipt(safe.visitId(), safe.targetKind(), safe.credentialId(),
                        safe.scope(), recovered, outcome.status());
            }

            requireCredentialRecoveryLifecycle(est.id());
            gate.requireAvailable(est.id());
            Scope verified = authority.verifyRecoveryProof(est.id(), targetKind, visitId,
                    proofCredentialId, proofSecret, now, false);
            if (verified != requestedScope || ("TICKET".equals(targetKind) && verified != Scope.VIEW)) {
                throw BusinessProblem.forbidden();
            }
            authority.revokeRecoveryCredential(est.id(), targetKind, visitId, proofCredentialId, verified, now);
            Credentials replacement = "RESERVATION".equals(targetKind)
                    ? new Credentials(List.of(authority.issue(est.id(), visitId, null, verified, now)))
                    : authority.issueTicketView(est.id(), visitId, now);
            UUID newCredential = replacement.grants().getFirst().credentialId();
            UUID outcomeId = UUID.randomUUID();
            SafeAssistedCredentialReceipt safe = new SafeAssistedCredentialReceipt(
                    visitId, targetKind, newCredential, verified, reason);
            Outcome outcome = new Outcome(outcomeId, visitId, fingerprint, records.serialize(safe), 200);
            records.audit(actor, operation, outcomeId, targetKind, visitId, reason.name(),
                    Map.of("proofType", "VISIT_BOUND_PRIVATE_CREDENTIAL", "verifiedScope", verified.name(),
                            "replacementScope", verified.name(), "customerRequested", true,
                            "outcome", "SUCCESS"), now);
            records.write(actor, operation, key, outcome, now);
            delivery.store(est.id(), outcome, nonce, replacement, now);
            return new AssistedCredentialReceipt(visitId, targetKind, newCredential, verified, replacement, 200);
        });
    }

    private Actor supervisor(Establishment est, StaffPrincipal principal) {
        if (principal == null || !est.id().equals(principal.establishmentId())) throw BusinessProblem.forbidden();
        return staff.current(est.id(), principal.id()).filter(principal::hasSameAuthority)
                .filter(current -> current.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_SUPERVISOR")))
                .map(current -> new Actor(est.id(), current.id(), "STAFF", "SUPERVISOR"))
                .orElseThrow(BusinessProblem::forbidden);
    }

    private void requireCredentialRecoveryLifecycle(UUID establishment) {
        if (!Boolean.TRUE.equals(jdbc.queryForObject("""
                SELECT EXISTS(SELECT 1 FROM establishment WHERE id=? AND
                    ((lifecycle_state='ACTIVE' AND manual_entitlement_state='ACTIVE') OR lifecycle_state='SUSPENDED'))
                """, Boolean.class, bytes(establishment)))) {
            throw BusinessProblem.forbidden();
        }
    }

    public void reconcile(Establishment est, UUID id) {
        commands.execute(est.id(), now -> {
            if (!gate.blocked(est.id())) expireDue(est.id(), id, now);
            return null;
        });
    }

    @org.springframework.transaction.annotation.Transactional(
            propagation = org.springframework.transaction.annotation.Propagation.MANDATORY)
    public void expireDue(UUID establishment, UUID id, Instant now) {
        Reservation candidate = reservation(establishment, id, false);
        if (candidate.status().equals("CONFIRMED") && !now.isBefore(candidate.deadline())) {
            UUID key = UUID.nameUUIDFromBytes((id + "/" + candidate.deadline()).getBytes(StandardCharsets.UTF_8));
            terminate(new Actor(establishment, establishment, "SYSTEM", "SYSTEM"), id,
                    "EXPIRE", "EXPIRED", "CLAIM_DEADLINE_REACHED", key, now);
        }
    }

    private Receipt terminate(Actor actor, UUID id, String operation, String state, String reason, UUID key, Instant now) {
        byte[] fingerprint = records.fingerprint(List.of(id, reason));
        var existing = records.find(actor, operation, key);
        if (existing.isPresent()) {
            if (actor.kind().equals("CUSTOMER")) {
                authority.authorize(actor.establishment(), actor.id(), existing.get().target(), Scope.MANAGE, now);
            }
            return replay(actor, existing.get(), fingerprint, now);
        }
        if (operation.equals("CANCEL")) gate.requireAvailable(actor.establishment());
        Reservation snapshot = reservation(actor.establishment(), id, false);
        quota.lock(actor.establishment(), snapshot.inventory());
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
        chains.releaseReplacement(actor.establishment(), id);
        displays.retireReservationIssue(actor.establishment(), id, now);
        quota.release(actor.establishment(), current.inventory(), id, operationId, now);
        Status status = new Reservation(id, current.inventory(), current.reference(), state, current.deadline(),
                current.displayNumber()).projection(now);
        return complete(actor, operation, key, operationId, id, fingerprint,
                new SafeReceipt(status, null), 200, reason, null, null, now);
    }

    private Allocation prepare(Actor actor, String operation, UUID key) {
        // This unlocked check avoids burning nonces on ordinary replay. The command rechecks under the barrier.
        return records.retained(actor, operation, key) ? null : delivery.reserve();
    }

    private Receipt complete(Actor actor, String operation, UUID key, UUID id, UUID target, byte[] fingerprint,
            SafeReceipt safe, int status, String reason, Credentials credentials, Allocation nonce, Instant now) {
        return complete(actor, operation, key, id, target, fingerprint, safe, status, reason,
                Map.of("bookingStatus", safe.booking().status()), credentials, nonce, now);
    }

    private Receipt complete(Actor actor, String operation, UUID key, UUID id, UUID target, byte[] fingerprint,
            SafeReceipt safe, int status, String reason, Map<String, ?> facts, Credentials credentials, Allocation nonce, Instant now) {
        Outcome outcome = new Outcome(id, target, fingerprint, records.serialize(safe), status);
        records.audit(actor, operation, id, "RESERVATION", target, reason, facts, now);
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
                .filter(original -> original.grants().stream().allMatch(grant -> authority.active(actor.establishment(), outcome.target(), grant, now)))
                .orElse(null);
        return new Receipt(safe.booking(), safe.credentialId(), credentials, outcome.status());
    }

    private Reservation reservation(UUID est, UUID id, boolean lock) {
        return jdbc.query("""
                SELECT r.id,r.inventory_id,r.booking_reference,r.status,r.claim_deadline,d.number,r.recovery_declined_at IS NOT NULL
                FROM reservation r LEFT JOIN display_issue d ON d.id=r.display_issue_id
                WHERE r.est_id=? AND r.id=?
                """ + (lock ? " FOR UPDATE" : ""), (rs,row) -> new Reservation(fromBytes(rs.getBytes(1)),
                fromBytes(rs.getBytes(2)), fromBytes(rs.getBytes(3)), rs.getString(4), rs.getTimestamp(5).toInstant(), rs.getObject(6, Long.class), rs.getBoolean(7)),
                bytes(est), bytes(id)).stream().findFirst().orElseThrow(BusinessProblem::missing);
    }

    private Actor customer(Establishment est, String cookie, Instant now) {
        return new Actor(est.id(), authority.require(est.id(), cookie, now).id(), "CUSTOMER", "ANONYMOUS_CUSTOMER");
    }

    private Actor receptionist(Establishment est, StaffPrincipal principal) {
        if (principal == null || !est.id().equals(principal.establishmentId())) {
            throw BusinessProblem.forbidden();
        }
        return staff.current(est.id(), principal.id()).filter(principal::hasSameAuthority)
                .filter(current -> current.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_RECEPTIONIST")))
                .map(current -> new Actor(est.id(), current.id(), "STAFF", "RECEPTIONIST"))
                .orElseThrow(BusinessProblem::forbidden);
    }

    private void requireCustomerLimit(UUID est, UUID context, Window window, Instant now, boolean replacement) {
        int count = activeBookingCount(est, context, now);
        boolean duplicate = Boolean.TRUE.equals(jdbc.queryForObject("""
                SELECT EXISTS(SELECT 1 FROM reservation r JOIN booking_inventory i ON i.id=r.inventory_id
                JOIN session_service ss ON ss.id=i.session_service_id JOIN operating_session os ON os.id=ss.session_id
                WHERE r.est_id=? AND r.context_id=? AND r.status='CONFIRMED' AND r.claim_deadline>?
                  AND ss.service_id=? AND os.business_date=?)
                """, Boolean.class, bytes(est), bytes(context), Timestamp.from(now), bytes(window.service()), window.date()));
        if (count >= activeLimit) {
            throw BusinessProblem.conflict("ACTIVE_BOOKING_LIMIT_REACHED", "The active booking limit has been reached.");
        }
        if (duplicate) {
            if (replacement) {
                throw BusinessProblem.conflict("INVALID_STATE_TRANSITION", "The visit cannot be replaced with another booking for this service and date.");
            }
            throw BusinessProblem.conflict("DUPLICATE_SERVICE_DATE", "A booking already exists for this service and date.");
        }
    }

    private int activeBookingCount(UUID est, UUID context, Instant now) {
        return jdbc.queryForObject("""
                SELECT COUNT(*) FROM reservation
                WHERE est_id=? AND context_id=? AND status='CONFIRMED' AND claim_deadline>?
                """, Integer.class, bytes(est), bytes(context), Timestamp.from(now));
    }

}
