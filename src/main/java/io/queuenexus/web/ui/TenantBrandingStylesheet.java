package io.queuenexus.web.ui;

import io.queuenexus.tenant.TenantContext;
import io.queuenexus.shared.BinaryUuid;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;

@RestController
class TenantBrandingStylesheet {
    private final JdbcTemplate jdbc;
    TenantBrandingStylesheet(JdbcTemplate jdbc) { this.jdbc=jdbc; }

    @GetMapping(value="/assets/tenant-branding.css", produces="text/css")
    ResponseEntity<String> stylesheet(@RequestAttribute(TenantContext.ATTRIBUTE) TenantContext tenant) {
        var colors=jdbc.query("SELECT brand_primary_color,brand_accent_color FROM establishment WHERE id=?",
                (rs,n)->new String[]{safe(rs.getString(1)),safe(rs.getString(2))}, BinaryUuid.bytes(tenant.id()))
                .stream().findFirst().orElse(new String[]{null,null});
        var css=":root{"+(colors[0]==null?"":"--qn-brand-primary:"+colors[0]+";")+(colors[1]==null?"":"--qn-brand-accent:"+colors[1]+";")+"}";
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).header("X-Content-Type-Options","nosniff")
                .header("Content-Security-Policy","default-src 'none'; style-src 'self'").body(css);
    }
    private static String safe(String value) { return value!=null&&value.matches("#[0-9A-F]{6}")?value:null; }
}
