package io.queuenexus.platform;

import static io.queuenexus.shared.BinaryUuid.fromBytes;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataAccessException;
import org.springframework.http.ResponseCookie;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.web.filter.OncePerRequestFilter;
import io.queuenexus.web.api.ApiProblems;
import org.springframework.http.HttpStatus;

/** Platform sessions are completely separate from servlet/tenant sessions. */
@Configuration(proxyBeanMethods = false)
public class PlatformSecurity {
    record Principal(UUID id, long version) { }
    @Bean @Order(1)
    SecurityFilterChain platformChain(HttpSecurity http, JdbcTemplate jdbc, PasswordEncoder passwords, Clock clock, ApiProblems problems,
            @Value("${server.servlet.session.cookie.secure:true}") boolean secure) throws Exception {
        http.securityMatcher("/platform", "/platform/**")
                .securityContext(context -> context.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .requestCache(cache -> cache.disable())
                // A separate synchronizer token is enforced by PlatformFilter on every platform POST.
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
                .headers(headers -> headers.frameOptions(frame -> frame.deny()).contentSecurityPolicy(csp -> csp
                        .policyDirectives("default-src 'none'; style-src 'self'; img-src 'self' data:; script-src 'self'; connect-src 'self'; form-action 'self'; base-uri 'none'; frame-ancestors 'none'")))
                .addFilterBefore(new PlatformFilter(jdbc, passwords, clock, secure, problems), AuthorizationFilter.class);
        return http.build();
    }

    static final class PlatformFilter extends OncePerRequestFilter {
        static final String CSRF = PlatformFilter.class.getName() + ".csrf";
        static final String ACTOR = PlatformFilter.class.getName() + ".actor";
        static final String INVALIDATE = PlatformFilter.class.getName() + ".invalidate";
        private record Session(String csrf, Instant expires, UUID actor, long version) { }
        private record Attempt(Instant expires, int count) { }
        private record Account(UUID id, String hash, boolean enabled, long version, boolean mustChange) { }
        private final JdbcTemplate jdbc;
        private final PasswordEncoder passwords;
        private final Clock clock;
        private final boolean secure;
        private final ApiProblems problems;
        private final SecureRandom random = new SecureRandom();
        private final String unavailableHash;
        private final Map<String, Session> sessions = new HashMap<>();
        private final Map<String, Attempt> attempts = new HashMap<>();

        PlatformFilter(JdbcTemplate jdbc, PasswordEncoder passwords, Clock clock, boolean secure, ApiProblems problems) {
            this.jdbc = jdbc; this.passwords = passwords; this.clock = clock; this.secure = secure;
            this.problems = problems;
            this.unavailableHash = passwords.encode(UUID.randomUUID().toString());
        }
        private String token() { byte[] bytes = new byte[32]; random.nextBytes(bytes); return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes); }
        private synchronized Session find(String id) {
            Instant now = clock.instant(); sessions.values().removeIf(s -> !now.isBefore(s.expires()));
            return id == null ? null : sessions.get(id);
        }
        private synchronized String issue(UUID actor, long version, HttpServletResponse response) {
            Instant now = clock.instant(); sessions.values().removeIf(s -> !now.isBefore(s.expires()));
            if (sessions.size() >= 1024) return null;
            String id = token(); sessions.put(id, new Session(token(), now.plus(actor == null ? Duration.ofMinutes(10) : Duration.ofHours(12)), actor, version));
            response.addHeader("Set-Cookie", ResponseCookie.from("QN_PLATFORM", id).path("/platform").httpOnly(true)
                    .secure(secure).sameSite("Strict").maxAge(actor == null ? Duration.ofMinutes(10) : Duration.ofHours(12)).build().toString());
            return id;
        }
        private synchronized void remove(String id) { if (id != null) sessions.remove(id); }
        private synchronized boolean allow(String ip, String username) {
            Instant now=clock.instant(); attempts.values().removeIf(a -> !now.isBefore(a.expires()));
            if (attempts.size() >= 4094) return false;
            String[] keys={"ip:"+ip,"account:"+username}; int[] limits={30,10};
            for (int i=0;i<keys.length;i++) { Attempt a=attempts.get(keys[i]); if (a!=null && a.count()>=limits[i]) return false; }
            for (String key:keys) attempts.compute(key,(k,a)->a==null?new Attempt(now.plusSeconds(60),1):new Attempt(a.expires(),a.count()+1));
            return true;
        }
        private String cookie(HttpServletRequest request) {
            if (request.getCookies()==null) return null;
            String id=null;
            for (Cookie c:request.getCookies()) if ("QN_PLATFORM".equals(c.getName())) { if (id!=null) return null; id=c.getValue(); }
            return id;
        }
        private boolean same(String a,String b) {
            return a != null && b != null && MessageDigest.isEqual(a.getBytes(StandardCharsets.UTF_8), b.getBytes(StandardCharsets.UTF_8));
        }
        private void reject(HttpServletRequest request, HttpServletResponse response, int status) throws IOException {
            if (problems.isApi(request)) {
                String code = status==401 ? "AUTHENTICATION_REQUIRED" : status==403 ? "ACCESS_DENIED" : "SERVICE_UNAVAILABLE";
                problems.write(request,response,HttpStatus.valueOf(status),code,"The requested operation is unavailable.");
            } else response.sendError(status);
        }
        @Override protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
                throws ServletException, IOException {
            response.setHeader("Cache-Control", "no-store, private");
            String path=request.getRequestURI().substring(request.getContextPath().length());
            String id=cookie(request); Session session=find(id);
            if ("/platform/login".equals(path) && "GET".equals(request.getMethod()) && session==null) {
                id=issue(null,0,response); if (id==null) { response.sendError(503); return; } session=find(id);
            }
            if (session==null) { if (path.startsWith("/platform/api/")) reject(request,response,401); else response.sendRedirect(request.getContextPath()+"/platform/login"); return; }
            request.setAttribute(CSRF,session.csrf());
            if (!"GET".equals(request.getMethod()) && !"HEAD".equals(request.getMethod())) {
                String supplied=request.getHeader("X-CSRF-TOKEN"); if (supplied==null) supplied=request.getParameter("_csrf");
                if (!same(session.csrf(),supplied)) { reject(request,response,403); return; }
            }
            if ("/platform/login".equals(path) && "POST".equals(request.getMethod())) {
                String name=request.getParameter("username"), pass=request.getParameter("password");
                if (name==null || name.length()>100 || pass==null || pass.getBytes(StandardCharsets.UTF_8).length>72) { response.sendRedirect(request.getContextPath()+"/platform/login?error"); return; }
                name=name.strip().toLowerCase(java.util.Locale.ROOT);
                if (!allow(request.getRemoteAddr(),name)) { response.sendError(429); return; }
                Account account;
                try { account=jdbc.query("SELECT id,password_hash,enabled,auth_version,must_change_password FROM platform_admin_account WHERE username=?",
                        (rs,n)->new Account(fromBytes(rs.getBytes(1)),rs.getString(2),rs.getBoolean(3),rs.getLong(4),rs.getBoolean(5)),name).stream().findFirst().orElse(null); }
                catch (DataAccessException failure) { response.sendError(503); return; }
                boolean matches=passwords.matches(pass,account==null?unavailableHash:account.hash());
                if (!matches || account==null || !account.enabled()) { response.sendRedirect(request.getContextPath()+"/platform/login?error"); return; }
                remove(id); if (issue(account.id(),account.version(),response)==null) { response.sendError(503); return; }
                response.sendRedirect(request.getContextPath()+(account.mustChange()?"/platform/password":"/platform")); return;
            }
            if (session.actor()!=null) {
                try {
                    var state=jdbc.query("SELECT must_change_password FROM platform_admin_account WHERE id=? AND enabled AND auth_version=?",
                            (rs,n)->rs.getBoolean(1),io.queuenexus.shared.BinaryUuid.bytes(session.actor()),session.version());
                    if (state.isEmpty()) { remove(id); reject(request,response,401); return; }
                    if (state.getFirst() && !path.equals("/platform/password")
                            && !path.equals("/platform/api/v1/account/password") && !path.equals("/platform/logout")) {
                        if(path.startsWith("/platform/api/")) problems.write(request,response,HttpStatus.FORBIDDEN,
                                "PASSWORD_CHANGE_REQUIRED","Change your temporary password before continuing.");
                        else response.sendRedirect(request.getContextPath()+"/platform/password");
                        return;
                    }
                } catch (DataAccessException failure) { reject(request,response,503); return; }
                request.setAttribute(ACTOR, new Principal(session.actor(), session.version()));
                String currentId=id;
                request.setAttribute(INVALIDATE,(Runnable)()->{
                    remove(currentId);
                    response.addHeader("Set-Cookie",ResponseCookie.from("QN_PLATFORM","").path("/platform")
                            .httpOnly(true).secure(secure).sameSite("Strict").maxAge(Duration.ZERO).build().toString());
                });
            } else if (!"/platform/login".equals(path)) { if (path.startsWith("/platform/api/")) reject(request,response,401); else response.sendRedirect(request.getContextPath()+"/platform/login"); return; }
            if ("/platform/logout".equals(path) && "POST".equals(request.getMethod())) {
                remove(id); response.addHeader("Set-Cookie",ResponseCookie.from("QN_PLATFORM","").path("/platform").httpOnly(true).secure(secure).sameSite("Strict").maxAge(Duration.ZERO).build().toString());
                response.sendRedirect(request.getContextPath()+"/platform/login"); return;
            }
            if (session.actor()!=null) {
                var previous=org.springframework.security.core.context.SecurityContextHolder.getContext();
                var isolated=org.springframework.security.core.context.SecurityContextHolder.createEmptyContext();
                isolated.setAuthentication(org.springframework.security.authentication.UsernamePasswordAuthenticationToken.authenticated(
                        new Principal(session.actor(),session.version()),null,
                        java.util.List.of(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_PLATFORM_ADMIN"))));
                org.springframework.security.core.context.SecurityContextHolder.setContext(isolated);
                try { chain.doFilter(request,response); }
                finally { org.springframework.security.core.context.SecurityContextHolder.setContext(previous); }
            } else chain.doFilter(request,response);
        }
    }
}
