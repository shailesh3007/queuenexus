package io.queuenexus.web.ui;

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

@Controller
class JourneyPages {
    private final WorkspaceQueries views;
    private final BookingThrottle throttle;

    JourneyPages(WorkspaceQueries views, BookingThrottle throttle) {
        this.views = views;
        this.throttle = throttle;
    }

    @GetMapping("/book")
    String book(HttpServletResponse response) {
        privatePage(response);
        return "book";
    }

    @GetMapping("/access")
    String access(HttpServletResponse response) {
        privatePage(response);
        return "access";
    }

    @GetMapping("/booking/{id}")
    String booking(@PathVariable UUID id, @CookieValue(name="QN_CUSTOMER", required=false) String cookie,
                   Model model, HttpServletResponse response) {
        privatePage(response);
        throttle.checkCustomerStatus(cookie);
        views.booking(id,cookie);
        model.addAttribute("resource", id);
        model.addAttribute("kind", "bookings");
        return "tracking";
    }

    @GetMapping("/ticket/{id}")
    String ticket(@PathVariable UUID id, @CookieValue(name="QN_CUSTOMER", required=false) String cookie,
                  Model model, HttpServletResponse response) {
        privatePage(response);
        throttle.checkCustomerStatus(cookie);
        views.ticket(id,cookie);
        model.addAttribute("resource", id);
        model.addAttribute("kind", "tickets");
        return "tracking";
    }

    @GetMapping("/staff/reception")
    String reception(@AuthenticationPrincipal StaffPrincipal member, Model model, HttpServletResponse response) {
        privatePage(response);
        views.reception(member);
        model.addAttribute("dashboard", views.dashboard(member,null));
        return "reception";
    }

    @GetMapping("/staff/counters")
    String counters(@AuthenticationPrincipal StaffPrincipal member, Model model, HttpServletResponse response) {
        privatePage(response);
        model.addAttribute("dashboard", views.dashboard(member,null));
        return "counters";
    }

    @GetMapping("/staff/operations")
    String operations(@AuthenticationPrincipal StaffPrincipal member, Model model, HttpServletResponse response) {
        model.addAttribute("coordinated", true);
        return counters(member, model, response);
    }

    @GetMapping("/staff/counters/{id}")
    String counter(@AuthenticationPrincipal StaffPrincipal member, @PathVariable UUID id,
                   Model model, HttpServletResponse response) {
        privatePage(response);
        model.addAttribute("counter", views.dashboard(member,id).counters().getFirst());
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
