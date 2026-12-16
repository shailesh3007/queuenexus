package io.queuenexus.tenant;

import java.util.Set;
import java.util.regex.Pattern;

public final class TenantSlug {
    private static final Pattern FORMAT = Pattern.compile("[a-z0-9]+(?:-[a-z0-9]+)*");
    private static final Set<String> RESERVED = Set.of(
            "api", "platform", "assets", "static", "staff", "admin", "actuator", "swagger-ui",
            "v3", "error", "login", "logout", "t", "book", "booking", "visits", "my-visits",
            "access", "contact", "features", "industries", "clients", "demo", "demo-portal", "health");

    private TenantSlug() { }

    public static boolean valid(String slug) {
        return slug != null && slug.length() >= 3 && slug.length() <= 63
                && FORMAT.matcher(slug).matches() && !RESERVED.contains(slug);
    }
}
