package io.queuenexus.web.ui;

import io.queuenexus.tenant.TenantContext;
import org.springframework.web.bind.annotation.RequestAttribute;
import io.queuenexus.application.query.WorkspaceQueries;
import io.queuenexus.identity.StaffPrincipal;
import io.queuenexus.shared.BusinessProblem;
import io.queuenexus.web.api.BookingThrottle;
import jakarta.servlet.http.HttpServletResponse;
import java.util.UUID;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.CannotCreateTransactionException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ModelAttribute;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import io.queuenexus.shared.BinaryUuid;

@Controller
class JourneyPages {
    private final WorkspaceQueries views;
    private final BookingThrottle throttle;
    private final JdbcTemplate jdbc;

    JourneyPages(WorkspaceQueries views, BookingThrottle throttle, JdbcTemplate jdbc) {
        this.views = views;
        this.throttle = throttle;
        this.jdbc = jdbc;
    }

    @ModelAttribute("tenant")
    TenantContext tenantModel(HttpServletRequest request, Model model) {
        TenantContext tenant = (TenantContext) request.getAttribute(TenantContext.ATTRIBUTE);
        if (tenant != null) model.addAttribute("tenantDisplayName", jdbc.queryForObject(
                "SELECT name FROM establishment WHERE id=?", String.class, BinaryUuid.bytes(tenant.id())));
        return tenant;
    }

    @GetMapping("/book")
    String book(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant, HttpServletResponse response) {
        privatePage(response);
        return "book";
    }

    @GetMapping("/access")
    String access(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant, HttpServletResponse response) {
        privatePage(response);
        return "access";
    }

    @GetMapping("/my-visits")
    String myVisits(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant, HttpServletResponse response) {
        privatePage(response);
        return "my-visits";
    }

    @GetMapping("/booking/{id}")
    String booking(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant, @PathVariable UUID id, @CookieValue(name="QN_CUSTOMER", required=false) String cookie,
                   Model model, HttpServletResponse response) {
        privatePage(response);
        throttle.checkCustomerStatus(tenant.id(), cookie);
        views.booking(tenant.establishment(), id,cookie);
        model.addAttribute("resource", id);
        model.addAttribute("kind", "bookings");
        return "tracking";
    }

    @GetMapping("/ticket/{id}")
    String ticket(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant, @PathVariable UUID id, @CookieValue(name="QN_CUSTOMER", required=false) String cookie,
                  Model model, HttpServletResponse response) {
        privatePage(response);
        throttle.checkCustomerStatus(tenant.id(), cookie);
        views.ticket(tenant.establishment(), id,cookie);
        model.addAttribute("resource", id);
        model.addAttribute("kind", "tickets");
        return "tracking";
    }

    @GetMapping("/staff/reception")
    String reception(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant, @AuthenticationPrincipal StaffPrincipal member, Model model, HttpServletResponse response) {
        privatePage(response);
        views.reception(tenant.establishment(), member);
        model.addAttribute("dashboard", views.dashboard(tenant.establishment(), member,null));
        return "reception";
    }

    @GetMapping("/staff/counters")
    String counters(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant, @AuthenticationPrincipal StaffPrincipal member, Model model, HttpServletResponse response) {
        privatePage(response);
        model.addAttribute("dashboard", views.dashboard(tenant.establishment(), member,null));
        return "counters";
    }

    @GetMapping("/staff/operations")
    String operations(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant, @AuthenticationPrincipal StaffPrincipal member, Model model, HttpServletResponse response) {
        model.addAttribute("coordinated", true);
        return counters(tenant, member, model, response);
    }

    @GetMapping("/staff/counters/{id}")
    String counter(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant, @AuthenticationPrincipal StaffPrincipal member, @PathVariable UUID id,
                   Model model, HttpServletResponse response) {
        privatePage(response);
        model.addAttribute("counter", views.dashboard(tenant.establishment(), member,id).counters().getFirst());
        return "counter";
    }

    @ExceptionHandler(BusinessProblem.class)
    String problem(BusinessProblem failure, Model model, HttpServletResponse response) {
        privatePage(response);
        response.setStatus(failure.status());
        model.addAttribute("message", switch (failure.status()) {
            case 401, 404 -> "This private information is unavailable. Use your private access credential.";
            case 403 -> "Your current staff permissions do not allow this view.";
            case 429 -> "Too many requests. Wait before refreshing this page.";
            default -> "The requested view is temporarily unavailable.";
        });
        return "journey-error";
    }

    @ExceptionHandler({DataAccessResourceFailureException.class, CannotCreateTransactionException.class})
    String unavailable(Model model, HttpServletResponse response) {
        return problem(BusinessProblem.unavailable(),model,response);
    }

    private static void privatePage(HttpServletResponse response) {
        response.setHeader("Cache-Control","no-store, private");
        response.setHeader("Referrer-Policy","no-referrer");
    }
}
