package io.queuenexus.web.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import io.queuenexus.shared.BusinessProblem;
import jakarta.validation.Validation;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mock.web.MockHttpServletRequest;

class PublicEnquiryApiTest {
    @Test void sendsOnlyToFixedInboxWithValidatedReplyToAndPlainText() {
        JavaMailSender mail = mock(JavaMailSender.class);
        ObjectProvider<JavaMailSender> provider = mock(ObjectProvider.class);
        when(provider.getIfAvailable()).thenReturn(mail);
        var api = createApi(provider, throttle(10), true, "smtp-account@example.com", "synthetic-secret");

        var response = api.submit(valid(), request("192.0.2.10"));
        ArgumentCaptor<SimpleMailMessage> message = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mail).send(message.capture());
        assertThat(response.getBody()).containsEntry("outcome", "SUBMITTED");
        assertThat(response.getHeaders().getCacheControl()).contains("no-store");
        assertThat(message.getValue().getFrom()).isEqualTo("smtp-account@example.com");
        assertThat(message.getValue().getTo()).containsExactly("queuenexus30@gmail.com");
        assertThat(message.getValue().getReplyTo()).isEqualTo("owner@business.example");
        assertThat(message.getValue().getSubject()).isEqualTo("QueueNexus — New Business Enquiry");
        assertThat(message.getValue().getText()).contains("Civic Service Centre", "requirements", "Contact consent: yes")
                .doesNotContain("website", "SMTP password");
    }

    @Test void disabledAndFailedDeliveryNeverReportSuccess() {
        JavaMailSender mail = mock(JavaMailSender.class);
        ObjectProvider<JavaMailSender> provider = mock(ObjectProvider.class);
        when(provider.getIfAvailable()).thenReturn(mail);
        var disabled = createApi(provider, throttle(10), false, "smtp-account@example.com", "synthetic-secret");
        assertThatThrownBy(() -> disabled.submit(valid(), request("192.0.2.11")))
                .isInstanceOf(BusinessProblem.class).satisfies(problem -> {
                    assertThat(((BusinessProblem) problem).status()).isEqualTo(503);
                    assertThat(((BusinessProblem) problem).code()).isEqualTo("ENQUIRY_DELIVERY_UNAVAILABLE");
                });
        verifyNoInteractions(mail);

        var missingConfiguration = createApi(provider, throttle(10), true, "smtp-account@example.com", "");
        assertThatThrownBy(() -> missingConfiguration.submit(valid(), request("192.0.2.13")))
                .isInstanceOf(BusinessProblem.class).satisfies(problem ->
                        assertThat(((BusinessProblem) problem).code()).isEqualTo("ENQUIRY_DELIVERY_UNAVAILABLE"));
        verifyNoInteractions(mail);

        when(provider.getIfAvailable()).thenReturn(mail);
        org.mockito.Mockito.doThrow(new MailSendException("private transport detail"))
                .when(mail).send(any(SimpleMailMessage.class));
        var enabled = createApi(provider, throttle(10), true, "smtp-account@example.com", "synthetic-secret");
        assertThatThrownBy(() -> enabled.submit(valid(), request("192.0.2.12")))
                .isInstanceOf(BusinessProblem.class).satisfies(problem -> {
                    assertThat(((BusinessProblem) problem).status()).isEqualTo(503);
                    assertThat(problem.getMessage()).doesNotContain("private transport detail");
                });
    }

    @Test void rejectsUnknownFieldsHeaderInjectionAndMissingConsent() {
        var enquiry = valid();
        enquiry.email = "visitor@example.com\r\nBcc:attacker@example.com";
        enquiry.consent = false;
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var violations = factory.getValidator().validate(enquiry);
            assertThat(violations).extracting(v -> v.getPropertyPath().toString()).contains("email", "consent");
            var oversized = valid();
            oversized.description = "x".repeat(4001);
            assertThat(factory.getValidator().validate(oversized)).extracting(v -> v.getPropertyPath().toString())
                    .contains("description");
        }
        assertThatThrownBy(() -> valid().rejectUnknown("recipient", "attacker@example.com"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(valid().toString()).doesNotContain("owner@business.example", "Civic Service Centre");
    }

    @Test void filledHoneypotIsRejectedWithoutTransport() {
        JavaMailSender mail = mock(JavaMailSender.class);
        ObjectProvider<JavaMailSender> provider = mock(ObjectProvider.class);
        when(provider.getIfAvailable()).thenReturn(mail);
        var enquiry = valid();
        enquiry.honeypot = "bot-filled";
        var api = createApi(provider, throttle(10), true, "smtp-account@example.com", "synthetic-secret");
        assertThatThrownBy(() -> api.submit(enquiry, request("192.0.2.14")))
                .isInstanceOf(BusinessProblem.class).satisfies(problem ->
                        assertThat(((BusinessProblem) problem).status()).isEqualTo(400));
        verifyNoInteractions(mail);
    }

    @Test void rateLimitUsesSocketPeerAndIsBoundedByConfiguredQuota() {
        var throttle = throttle(2);
        throttle.check("192.0.2.20");
        throttle.check("192.0.2.20");
        assertThatThrownBy(() -> throttle.check("192.0.2.20"))
                .isInstanceOf(BusinessProblem.class)
                .satisfies(problem -> assertThat(((BusinessProblem) problem).status()).isEqualTo(429));
        throttle.check("192.0.2.21");
    }

    @Test void insecureTransportOverrideFailsClosed() {
        JavaMailSender mail = mock(JavaMailSender.class);
        ObjectProvider<JavaMailSender> provider = mock(ObjectProvider.class);
        when(provider.getIfAvailable()).thenReturn(mail);
        var api = new PublicEnquiryApi(provider, throttle(10), true, "smtp-account@example.com", "synthetic-secret",
                "smtp.gmail.com", 587, true, false, true, true, "", 5000, 7000, 7000);
        assertThatThrownBy(() -> api.submit(valid(), request("192.0.2.15")))
                .isInstanceOf(BusinessProblem.class).satisfies(problem ->
                        assertThat(((BusinessProblem) problem).code()).isEqualTo("ENQUIRY_DELIVERY_UNAVAILABLE"));
        verifyNoInteractions(mail);
    }

    private static PublicEnquiryThrottle throttle(int limit) {
        return new PublicEnquiryThrottle(Clock.fixed(Instant.parse("2026-12-16T00:00:00Z"), ZoneOffset.UTC), limit);
    }
    private static PublicEnquiryApi createApi(ObjectProvider<JavaMailSender> provider,
            PublicEnquiryThrottle throttle, boolean enabled, String sender, String password) {
        return new PublicEnquiryApi(provider, throttle, enabled, sender, password,
                "smtp.gmail.com", 587, true, true, true, true, "", 5000, 7000, 7000);
    }
    private static MockHttpServletRequest request(String peer) {
        var request = new MockHttpServletRequest("POST", "/api/v1/public/enquiries");
        request.setRemoteAddr(peer);
        request.addHeader("X-Forwarded-For", "198.51.100.90");
        return request;
    }
    private static PublicEnquiryApi.Enquiry valid() {
        var e = new PublicEnquiryApi.Enquiry();
        e.fullName = "Queue Owner"; e.businessName = "Civic Service Centre";
        e.email = "owner@business.example"; e.industry = "government";
        e.description = "We coordinate service appointments and walk-ins.";
        e.consent = true; e.contactNumber = ""; e.location = "";
        e.dailyVisitors = ""; e.bookingPreference = "GUIDANCE"; e.honeypot = "";
        return e;
    }
}
