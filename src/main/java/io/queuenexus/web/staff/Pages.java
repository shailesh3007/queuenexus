package io.queuenexus.web.staff;

import io.queuenexus.config.ConfigurationQueries;
import io.queuenexus.identity.StaffPrincipal;
import io.queuenexus.shared.BinaryUuid;
import io.queuenexus.tenant.TenantContext;
import java.net.URI;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;

@Controller
public class Pages {
    private final ConfigurationQueries configuration;
    private final JdbcTemplate jdbc;

    Pages(ConfigurationQueries configuration, JdbcTemplate jdbc) {
        this.configuration = configuration;
        this.jdbc = jdbc;
    }

    @GetMapping("/")
    String home(@RequestAttribute(name = TenantContext.ATTRIBUTE, required = false) TenantContext tenant, Model model) {
        model.addAttribute("platformHome", tenant == null);
        if (tenant == null) model.addAttribute("featuredBusinesses", featuredBusinesses());
        return tenant == null ? "home" : "demo";
    }

    @GetMapping("/demo")
    String customerDemo(@RequestAttribute(name = TenantContext.ATTRIBUTE, required = false) TenantContext tenant, Model model) {
        if (tenant == null) {
            model.addAttribute("platformHome", true);
            return "synthetic-demo";
        }
        return "demo";
    }

    @GetMapping("/staff/login")
    String login() { return "login"; }

    @GetMapping("/staff/password")
    String staffPassword() { return "staff-password"; }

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

    private List<FeaturedBusiness> featuredBusinesses() {
        return jdbc.query("""
                SELECT e.name, f.industry, f.public_description, f.public_website
                FROM featured_client_profile f JOIN establishment e ON e.id=f.est_id
                WHERE f.publication_state='PUBLISHED' AND f.publication_consent_at IS NOT NULL
                  AND f.consent_reference IS NOT NULL AND TRIM(f.consent_reference)<>''
                  AND e.lifecycle_state='ACTIVE' AND e.manual_entitlement_state='ACTIVE'
                ORDER BY f.display_order, e.name LIMIT 8
                """, (rs, row) -> new FeaturedBusiness(rs.getString("name"), rs.getString("industry"),
                        rs.getString("public_description"), safeWebsite(rs.getString("public_website"))));
    }

    private static String safeWebsite(String value) {
        if (value == null || value.length() > 2048 || value.chars().anyMatch(Character::isISOControl)) return null;
        try {
            URI uri = URI.create(value);
            return "https".equalsIgnoreCase(uri.getScheme()) && uri.getHost() != null
                    && uri.getUserInfo() == null ? uri.toASCIIString() : null;
        } catch (IllegalArgumentException invalid) { return null; }
    }

    record FeaturedBusiness(String name, String industry, String description, String website) { }

    @GetMapping("/staff/admin")
    String admin(@AuthenticationPrincipal StaffPrincipal staff, Model model) {
        model.addAttribute("capabilities", configuration.capabilities(staff.establishmentId()));
        model.addAttribute("staffName", staff.getUsername());
        model.addAttribute("businessName", jdbc.queryForObject(
                "SELECT name FROM establishment WHERE id=?", String.class, BinaryUuid.bytes(staff.establishmentId())));
        model.addAttribute("staffRole", staff.getAuthorities().stream().map(a -> a.getAuthority())
                .filter(a -> a.startsWith("ROLE_")).map(a -> a.substring(5).replace('_', ' '))
                .sorted().collect(java.util.stream.Collectors.joining(", ")));
        return "admin";
    }
}
