package io.queuenexus.application.query;

import static io.queuenexus.shared.BinaryUuid.bytes;
import static io.queuenexus.shared.BinaryUuid.fromBytes;

import io.queuenexus.booking.BookingService;
import io.queuenexus.booking.WindowInventory;
import io.queuenexus.identity.StaffDirectory;
import io.queuenexus.identity.StaffPrincipal;
import io.queuenexus.identity.customer.CustomerAuthority;
import io.queuenexus.identity.customer.CustomerAuthority.Scope;
import io.queuenexus.policy.Recovery;
import io.queuenexus.queue.QueueService;
import io.queuenexus.shared.BusinessProblem;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class WorkspaceQueries {
    public record TicketView(long displayNumber, String status, String service, LocalDate date, String counter,
                             boolean capacityReduced) { }
    public record BookingView(BookingService.Status reservation, String service, LocalDate date, Instant start, Instant end,
                              Instant early, boolean manage, UUID ticketId, TicketView ticket, boolean lateArrivalWindowOpen,
                              boolean mayReplace, boolean capacityReduced, String mode) { }
    public record CustomerVisit(UUID bookingId, String service, LocalDate date, Instant start, Instant end, Instant early,
                                Instant claimDeadline, String reservationStatus, Long displayNumber, String ticketStatus,
                                String counter, boolean manage, boolean mayReplace, boolean capacityReduced, String mode,
                                UUID viewCredentialId, UUID manageCredentialId) { }
    public record CustomerVisits(BookingService.BookingAllowance allowance, List<CustomerVisit> visits) { }
    public record ReceptionBooking(UUID id, UUID sessionId, String serviceCode, String service, LocalDate businessDate,
                                   String status, Instant early, Instant deadline, boolean veryEarly, boolean earlyVerified, boolean mayConvert,
                                   boolean mayAdmitLate) { }
    public record ReceptionTicket(UUID id, long displayNumber, String status) { }
    public record Counter(UUID id, String code, String operational, String occupancy, String services) { }
    public record Assignment(UUID id, long displayNumber, String service, String status, Instant calledAt,
                             Instant startBefore, Instant startedAt) { }
    public record LastServed(long displayNumber, String service, Instant completedAt) { }
    public record Dashboard(String policy, List<Counter> counters, Assignment assignment, String lastOutcome,
                            String lastDispatchReason, boolean mayCall, boolean mayServe, boolean mayManageCounter,
                            boolean mayResolve, LastServed lastServed) { }
    private record DispatchStatus(String outcome, String reason) { }

    private final JdbcTemplate jdbc;
    private final WindowInventory inventory;
    private final BookingService bookings;
    private final QueueService queue;
    private final StaffDirectory staff;
    private final CustomerAuthority authority;
    private final Clock clock;

    WorkspaceQueries(JdbcTemplate jdbc, WindowInventory inventory, BookingService bookings, QueueService queue,
                     StaffDirectory staff, CustomerAuthority authority, Clock clock) {
        this.jdbc = jdbc;
        this.inventory = inventory;
        this.bookings = bookings;
        this.queue = queue;
        this.staff = staff;
        this.authority = authority;
        this.clock = clock;
    }

    public BookingView booking(WindowInventory.Establishment tenant, UUID id, String cookie) {
        var est = tenant;
        Instant now = clock.instant();
        var booking = bookings.status(est, cookie, id, now);
        UUID context = authority.require(est.id(), cookie, now).id();
        boolean manage = hasManage(est.id(), context, id, now);
        UUID ticket = queue.ticketForAuthorizedReservation(est.id(), id);
        TicketView ticketDetails = ticket == null ? null : ticketView(est.id(), ticket);
        boolean mayReplace = manage && booking.status().equals("EXPIRED") && bookings.mayReplace(est, id, now);
        return jdbc.query("""
                SELECT s.label,o.business_date,i.slot_start,i.slot_end,r.early_at,
                       COALESCE(o.late_recovery_cutoff_at,o.scheduled_end_at),o.open_at,o.zone,o.id,s.id,ss.mode
                FROM reservation r JOIN booking_inventory i ON i.id=r.inventory_id
                JOIN session_service ss ON ss.id=i.session_service_id JOIN service s ON s.id=ss.service_id
                JOIN operating_session o ON o.id=ss.session_id WHERE r.est_id=? AND r.id=?
                """, (rs,n) -> new BookingView(booking, rs.getString(1), rs.getObject(2, LocalDate.class),
                time(rs,3), time(rs,4), time(rs,5), manage, ticket, ticketDetails,
                ticket == null && booking.status().equals("EXPIRED") && !now.isBefore(time(rs, 7))
                    && now.isBefore(time(rs, 6)) && now.isBefore(booking.claimDeadline().plus(Recovery.LATE_ADMISSION_LIMIT))
                    && rs.getObject(2, LocalDate.class).equals(now.atZone(java.time.ZoneId.of(rs.getString(8))).toLocalDate()), mayReplace,
                inventory.capacityReduced(est.id(), fromBytes(rs.getBytes(9)), fromBytes(rs.getBytes(10))), rs.getString(11)),
                bytes(est.id()), bytes(id)).stream().findFirst().orElseThrow(BusinessProblem::missing);
    }

    public CustomerVisits customerVisits(WindowInventory.Establishment tenant, String cookie) {
        var est = tenant;
        var context = authority.require(est.id(), cookie, clock.instant());
        var allowance = bookings.allowance(est, cookie, clock.instant());
        List<UUID> ids = authority.visibleReservations(est.id(), context.id(), clock.instant());
        List<CustomerVisit> visits = ids.stream().map(id -> customerVisit(tenant, id, cookie, context.id())).toList();
        return new CustomerVisits(allowance, visits);
    }

    private CustomerVisit customerVisit(WindowInventory.Establishment tenant, UUID id, String cookie, UUID context) {
        BookingView view = booking(tenant, id, cookie); // Recheck scoped VIEW authority for each returned resource.
        UUID viewCredential = null;
        UUID manageCredential = null;
        if (view.manage()) {
            List<CustomerAuthority.BoundCredential> credentials = authority.boundCredentials(tenant.id(), context,id,clock.instant());
            viewCredential = credentials.stream().filter(value -> value.scope() == Scope.VIEW)
                    .map(CustomerAuthority.BoundCredential::id).findFirst().orElse(null);
            manageCredential = credentials.stream().filter(value -> value.scope() == Scope.MANAGE)
                    .map(CustomerAuthority.BoundCredential::id).findFirst().orElse(null);
        }
        return new CustomerVisit(id, view.service(), view.date(), view.start(), view.end(), view.early(),
                view.reservation().claimDeadline(), view.reservation().status(), view.reservation().displayNumber(),
                view.ticket() == null ? null : view.ticket().status(), view.ticket() == null ? null : view.ticket().counter(),
                view.manage(), view.mayReplace(), view.capacityReduced(), view.mode(), viewCredential, manageCredential);
    }


    private boolean hasManage(UUID establishment, UUID context, UUID id, Instant now) {
        try {
            authority.authorize(establishment, context, id, Scope.MANAGE, now);
            return true;
        } catch (BusinessProblem denied) {
            if (denied.status() == 404) return false;
            throw denied;
        }
    }

    public TicketView ticket(WindowInventory.Establishment tenant, UUID id, String cookie) {
        UUID est = tenant.id();
        queue.status(est, cookie, id);
        return ticketView(est, id);
    }

    private TicketView ticketView(UUID est, UUID id) {
        return jdbc.query("""
                SELECT d.number,IF(t.status='WAITING' AND t.presence='ABSENT','ABSENT',t.status),s.label,o.business_date,c.code,
                       o.id,s.id
                FROM ticket t JOIN display_issue d ON d.id=t.display_issue_id
                JOIN session_service ss ON ss.id=t.session_service_id JOIN service s ON s.id=ss.service_id
                JOIN operating_session o ON o.id=ss.session_id
                LEFT JOIN assignment a ON a.active_ticket_id=t.id LEFT JOIN counter c ON c.id=a.counter_id
                WHERE t.est_id=? AND t.id=?
                """, (rs,n) -> new TicketView(rs.getLong(1), rs.getString(2), rs.getString(3),
                rs.getObject(4,LocalDate.class), rs.getString(5),
                inventory.capacityReduced(est, fromBytes(rs.getBytes(6)), fromBytes(rs.getBytes(7)))), bytes(est), bytes(id))
                .stream().findFirst().orElseThrow(BusinessProblem::missing);
    }

    public WindowInventory.Establishment reception(WindowInventory.Establishment tenant, StaffPrincipal staffMember) {
        var est = current(tenant, staffMember);
        if (!hasRole(staffMember,"RECEPTIONIST")) throw BusinessProblem.forbidden();
        return est;
    }

    public ReceptionBooking lookup(WindowInventory.Establishment tenant, StaffPrincipal staffMember, UUID reference) {
        var est = reception(tenant, staffMember);
        Instant now = clock.instant();
        return jdbc.query("""
                SELECT r.id,ss.session_id,s.code,s.label,o.business_date,r.status,r.early_at,r.claim_deadline,
                       ss.mode,o.open_at,o.scheduled_end_at,o.zone,r.verified_early_at,
                       COALESCE(o.late_recovery_cutoff_at,o.scheduled_end_at),
                       m.recovery_ticket_id IS NOT NULL OR m.active_replacement_id IS NOT NULL
                FROM reservation r JOIN booking_inventory i ON i.id=r.inventory_id
                JOIN session_service ss ON ss.id=i.session_service_id JOIN service s ON s.id=ss.service_id
                JOIN operating_session o ON o.id=ss.session_id
                LEFT JOIN missed_visit_recovery m ON m.missed_reservation_id=r.id
                WHERE r.est_id=? AND r.booking_reference=?
                """, (rs,n) -> {
                    Instant deadline = time(rs,8);
                    String status = rs.getString(6);
                    if (status.equals("CONFIRMED") && !now.isBefore(deadline)) status = "EXPIRED";
                    var date = rs.getObject(5, LocalDate.class);
                    var early = time(rs, 7);
                    boolean veryEarly = status.equals("CONFIRMED") && rs.getString(9).equals("TIME_WINDOW_BASED")
                            && date.equals(now.atZone(java.time.ZoneId.of(rs.getString(12))).toLocalDate())
                            && !now.isBefore(time(rs, 10)) && now.isBefore(time(rs, 11)) && now.isBefore(early);
                    return new ReceptionBooking(fromBytes(rs.getBytes(1)), fromBytes(rs.getBytes(2)),
                            rs.getString(3), rs.getString(4), date, status, early, deadline, veryEarly, time(rs, 13) != null,
                            status.equals("CONFIRMED") && now.isBefore(early),
                            status.equals("EXPIRED") && !rs.getBoolean(15) && !now.isBefore(time(rs, 10))
                                && now.isBefore(time(rs, 11)) && now.isBefore(time(rs, 14))
                                && now.isBefore(deadline.plus(Recovery.LATE_ADMISSION_LIMIT))
                                && date.equals(now.atZone(java.time.ZoneId.of(rs.getString(12))).toLocalDate()));
                }, bytes(est.id()), bytes(reference)).stream().findFirst().orElseThrow(BusinessProblem::missing);
    }

    public ReceptionTicket lookupTicket(WindowInventory.Establishment tenant, StaffPrincipal staffMember, LocalDate date, long displayNumber) {
        var est = reception(tenant, staffMember);
        return jdbc.query("""
                SELECT t.id,d.number,IF(t.status='WAITING' AND t.presence='ABSENT','ABSENT',t.status)
                FROM display_issue d JOIN ticket t ON t.display_issue_id=d.id AND t.est_id=d.est_id
                WHERE d.est_id=? AND d.business_date=? AND d.number=? AND NOT t.claim_invalidated
                """, (rs, row) -> new ReceptionTicket(fromBytes(rs.getBytes(1)), rs.getLong(2), rs.getString(3)),
                bytes(est.id()), date, displayNumber).stream().findFirst().orElseThrow(BusinessProblem::missing);
    }

    public Dashboard dashboard(WindowInventory.Establishment tenant, StaffPrincipal staffMember, UUID counterId) {
        var est = current(tenant, staffMember);
        boolean supervisor = hasRole(staffMember,"SUPERVISOR");
        boolean operator = hasRole(staffMember,"COUNTER_OPERATOR");
        boolean reception = hasRole(staffMember,"RECEPTIONIST");
        if (!supervisor && !operator && !reception) throw BusinessProblem.forbidden();

        List<Counter> counters = jdbc.query("""
                SELECT c.id,c.code,c.operational_state,COALESCE(a.status,'IDLE'),
                  (SELECT GROUP_CONCAT(s.label ORDER BY s.label SEPARATOR ', ') FROM counter_service cs
                    JOIN service s ON s.id=cs.service_id WHERE cs.est_id=c.est_id AND cs.counter_id=c.id)
                FROM counter c LEFT JOIN assignment a ON a.active_counter_id=c.id
                WHERE c.est_id=? AND (? OR EXISTS(SELECT 1 FROM staff_counter g
                   WHERE g.staff_id=? AND g.est_id=c.est_id AND g.counter_id=c.id))
                ORDER BY c.code
                """, (rs,n) -> new Counter(fromBytes(rs.getBytes(1)),rs.getString(2),rs.getString(3),rs.getString(4),
                rs.getString(5)), bytes(est.id()), supervisor, bytes(staffMember.id()));
        String policy = jdbc.queryForObject("SELECT policy FROM establishment WHERE id=?", String.class, bytes(est.id()));
        if (counterId == null) return new Dashboard(policy,counters,null,null,null,false,false,false,supervisor,null);
        Counter counter = counters.stream().filter(value -> value.id().equals(counterId))
                .findFirst().orElseThrow(BusinessProblem::forbidden);
        boolean granted = (operator || reception) && staff.mayOperateCounter(staffMember,counterId);
        Assignment assignment = jdbc.query("""
                SELECT a.id,d.number,s.label,a.status,a.called_at,a.start_cutoff_at,a.started_at
                FROM assignment a JOIN ticket t ON t.id=a.ticket_id JOIN display_issue d ON d.id=t.display_issue_id
                JOIN session_service ss ON ss.id=t.session_service_id JOIN service s ON s.id=ss.service_id
                WHERE a.est_id=? AND a.active_counter_id=?
                """, (rs,n) -> new Assignment(granted || supervisor ? fromBytes(rs.getBytes(1)) : null,rs.getLong(2),
                rs.getString(3),rs.getString(4),time(rs,5),time(rs,6),time(rs,7)),bytes(est.id()),bytes(counterId))
                .stream().findFirst().orElse(null);
        DispatchStatus latest = jdbc.query("""
                SELECT COALESCE(a.status,d.reason),d.reason
                FROM dispatch_record d LEFT JOIN assignment a ON a.dispatch_id=d.id
                WHERE d.est_id=? AND d.counter_id=?
                ORDER BY (a.active_counter_id IS NOT NULL) DESC,d.decided_at DESC,d.id DESC LIMIT 1
                """, (rs,n) -> new DispatchStatus(rs.getString(1), rs.getString(2)), bytes(est.id()),bytes(counterId))
                .stream().findFirst().orElse(new DispatchStatus(null, null));
        LastServed lastServed = jdbc.query("""
                SELECT d.number,s.label,a.ended_at FROM assignment a
                JOIN ticket t ON t.est_id=a.est_id AND t.id=a.ticket_id
                JOIN display_issue d ON d.est_id=t.est_id AND d.id=t.display_issue_id
                JOIN session_service ss ON ss.est_id=t.est_id AND ss.id=t.session_service_id
                JOIN service s ON s.est_id=ss.est_id AND s.id=ss.service_id
                WHERE a.est_id=? AND a.counter_id=? AND a.status='COMPLETED'
                ORDER BY a.ended_at DESC,a.id DESC LIMIT 1
                """, (rs,n) -> new LastServed(rs.getLong(1),rs.getString(2),time(rs,3)),
                bytes(est.id()),bytes(counterId)).stream().findFirst().orElse(null);
        return new Dashboard(policy,List.of(counter),assignment,latest.outcome(),latest.reason(),granted,granted && operator,
                supervisor || (granted && operator && !counter.operational().equals("CLOSED")),supervisor,lastServed);
    }

    private WindowInventory.Establishment current(WindowInventory.Establishment tenant, StaffPrincipal principal) {
        var est = tenant;
        if (principal == null || !est.id().equals(principal.establishmentId())
                || staff.current(tenant.id(), principal.id()).filter(principal::hasSameAuthority).isEmpty()) {
            throw BusinessProblem.forbidden();
        }
        return est;
    }

    public static boolean hasRole(StaffPrincipal principal, String role) {
        return principal.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_" + role));
    }

    private static Instant time(ResultSet rs, int column) throws SQLException {
        var value = rs.getTimestamp(column);
        return value == null ? null : value.toInstant();
    }
}
