package io.queuenexus.web.staff;

import io.queuenexus.config.ConfigurationQueries;
import io.queuenexus.identity.StaffPrincipal;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class Pages {
    private final ConfigurationQueries configuration;

    Pages(ConfigurationQueries configuration) {
        this.configuration = configuration;
    }

    @GetMapping("/")
    String home() { return "home"; }

    @GetMapping("/staff/login")
    String login() { return "login"; }

    @GetMapping("/staff")
    String staff(@AuthenticationPrincipal StaffPrincipal staff, Model model) {
        model.addAttribute("staffName", staff.getUsername());
        model.addAttribute("reception", hasRole(staff, "RECEPTIONIST"));
        model.addAttribute("operator", hasRole(staff, "COUNTER_OPERATOR"));
        model.addAttribute("supervisor", hasRole(staff, "SUPERVISOR"));
        model.addAttribute("administrator", staff.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMINISTRATOR")));
        return "staff";
    }

    private static boolean hasRole(StaffPrincipal staff, String role) {
        return io.queuenexus.application.query.WorkspaceQueries.hasRole(staff, role);
    }

    @GetMapping("/staff/admin")
    String admin(@AuthenticationPrincipal StaffPrincipal staff, Model model) {
        model.addAttribute("capabilities", configuration.capabilities(staff.establishmentId()));
        return "admin";
    }
}
