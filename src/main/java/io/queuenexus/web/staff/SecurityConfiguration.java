package io.queuenexus.web.staff;

import io.queuenexus.identity.StaffDirectory;
import io.queuenexus.tenant.TenantContext;
import io.queuenexus.web.api.ApiProblems;
import jakarta.servlet.DispatcherType;
import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.logout.LogoutFilter;

@Configuration(proxyBeanMethods = false)
public class SecurityConfiguration {
    @Bean
    PasswordEncoder staffPasswordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    TenantStaffAuthentication staffAuthentication(StaffDirectory directory, PasswordEncoder passwords) {
        return new TenantStaffAuthentication(directory, passwords);
    }

    @Bean
    @Order(2)
    SecurityFilterChain securityFilterChain(HttpSecurity http, StaffDirectory directory, Clock clock,
                                            ApiProblems problems, Environment environment, TenantStaffAuthentication authenticationProvider) throws Exception {
        if (environment.acceptsProfiles(Profiles.of("prod"))
                && (!environment.getProperty("server.servlet.session.cookie.secure", Boolean.class, true)
                    || environment.acceptsProfiles(Profiles.of("local | demo")))) {
            throw new IllegalStateException("The production profile requires secure session cookies and cannot use local/demo profiles");
        }
        http.authenticationProvider(authenticationProvider)
            .authorizeHttpRequests(auth -> auth
                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                .requestMatchers("/", "/demo", "/favicon.ico", "/api/v1/public/enquiries", "/book", "/access", "/my-visits", "/booking/*", "/ticket/*", "/assets/**", "/staff/login", "/webjars/bootstrap/**",
                        "/actuator/health", "/actuator/health/liveness", "/actuator/health/readiness").permitAll()
                .requestMatchers("/api/v1/customer/context", "/api/v1/customer/visits", "/api/v1/customer/credentials/exchange",
                        "/api/v1/customer/credentials/*/replace", "/api/v1/catalog/**",
                        "/api/v1/bookings", "/api/v1/bookings/*", "/api/v1/bookings/*/cancel",
                        "/api/v1/bookings/*/replacement-options", "/api/v1/bookings/*/replace",
                        "/api/v1/bookings/*/decline", "/api/v1/tickets/*").permitAll()
                .requestMatchers("/staff/admin").hasRole("ADMINISTRATOR")
                .requestMatchers("/staff/reception").hasRole("RECEPTIONIST")
                .requestMatchers("/staff/operations").hasRole("SUPERVISOR")
                .requestMatchers("/staff/counters", "/staff/counters/*")
                    .hasAnyRole("RECEPTIONIST", "COUNTER_OPERATOR", "SUPERVISOR")
                .requestMatchers("/staff", "/staff/logout", "/staff/password", "/api/**").authenticated()
                .anyRequest().denyAll())
            .requestCache(cache -> cache.disable())
            .headers(headers -> headers
                .frameOptions(frame -> frame.deny())
                .contentSecurityPolicy(csp -> csp.policyDirectives(
                    "default-src 'none'; style-src 'self'; img-src 'self' data:; script-src 'self'; connect-src 'self'; form-action 'self'; base-uri 'none'; frame-ancestors 'none'")))
            .sessionManagement(sessions -> sessions.sessionFixation(fixation -> fixation.changeSessionId()))
            .formLogin(form -> form
                .loginPage("/staff/login").loginProcessingUrl("/staff/login")
                .authenticationDetailsSource(request -> request.getAttribute(TenantContext.ATTRIBUTE))
                .successHandler((request, response, authentication) -> {
                    // Keep fixation protection explicit across the Security 7 form-login path.
                    var session = request.getSession(false);
                    if (session == null) {
                        session = request.getSession();
                    } else {
                        request.changeSessionId();
                    }
                    session.setAttribute(StaffSessionFilter.AUTHENTICATED_AT, clock.instant());
                    var principal=(io.queuenexus.identity.StaffPrincipal)authentication.getPrincipal();
                    response.sendRedirect(request.getContextPath() + (principal.mustChangePassword()?"/staff/password":"/staff"));
                })
                .failureHandler((request, response, failure) -> {
                    if (failure instanceof InternalAuthenticationServiceException) {
                        response.sendError(503);
                    } else {
                        response.sendRedirect(request.getContextPath() + "/staff/login?error");
                    }
                }))
            .logout(logout -> logout.logoutUrl("/staff/logout")
                .logoutSuccessHandler((request, response, authentication) ->
                        response.sendRedirect(request.getContextPath() + "/staff/login?logout")))
            .exceptionHandling(errors -> errors
                .authenticationEntryPoint((request, response, failure) -> {
                    if (problems.isApi(request)) {
                        problems.write(request, response, HttpStatus.UNAUTHORIZED, "AUTHENTICATION_REQUIRED", "Sign-in required.");
                    } else if (request.getRequestURI().substring(request.getContextPath().length()).startsWith("/staff")) {
                        response.sendRedirect(request.getContextPath() + "/staff/login");
                    } else {
                        response.sendError(403);
                    }
                })
                .accessDeniedHandler((request, response, failure) -> {
                    if (problems.isApi(request)) {
                        problems.write(request, response, HttpStatus.FORBIDDEN, "ACCESS_DENIED", "Access denied.");
                    } else {
                        response.sendError(403);
                    }
                }))
            .addFilterBefore(new LoginThrottle(clock, problems), UsernamePasswordAuthenticationFilter.class)
            .addFilterBefore(new StaffSessionFilter(directory, clock, problems), LogoutFilter.class);
        return http.build();
    }
}
