package io.queuenexus.web.api;

import com.fasterxml.jackson.annotation.JsonAnySetter;
import io.queuenexus.shared.BusinessProblem;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.Map;
import java.util.concurrent.Semaphore;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

/** Public, non-persistent business enquiry delivery. */
@RestController
@RequestMapping("/api/v1/public/enquiries")
final class PublicEnquiryApi {
    private static final String RECIPIENT = "queuenexus30@gmail.com";
    private static final Semaphore DELIVERY_SLOTS = new Semaphore(4);
    private final ObjectProvider<JavaMailSender> senders;
    private final PublicEnquiryThrottle throttle;
    private final boolean enabled;
    private final String senderAddress;
    private final boolean smtpPasswordConfigured;
    private final boolean secureTransportConfigured;

    PublicEnquiryApi(ObjectProvider<JavaMailSender> senders, PublicEnquiryThrottle throttle,
            @Value("${queuenexus.enquiry.enabled:false}") boolean enabled,
            @Value("${spring.mail.username:}") String senderAddress,
            @Value("${spring.mail.password:}") String smtpPassword,
            @Value("${spring.mail.host:smtp.gmail.com}") String smtpHost,
            @Value("${spring.mail.port:587}") int smtpPort,
            @Value("${spring.mail.properties.mail.smtp.auth:true}") boolean smtpAuth,
            @Value("${spring.mail.properties.mail.smtp.starttls.enable:true}") boolean startTls,
            @Value("${spring.mail.properties.mail.smtp.starttls.required:true}") boolean startTlsRequired,
            @Value("${spring.mail.properties.mail.smtp.ssl.checkserveridentity:true}") boolean verifyIdentity,
            @Value("${spring.mail.properties.mail.smtp.ssl.trust:}") String tlsTrustOverride,
            @Value("${spring.mail.properties.mail.smtp.connectiontimeout:5000}") int connectTimeout,
            @Value("${spring.mail.properties.mail.smtp.timeout:7000}") int readTimeout,
            @Value("${spring.mail.properties.mail.smtp.writetimeout:7000}") int writeTimeout) {
        this.senders = senders;
        this.throttle = throttle;
        this.enabled = enabled;
        this.senderAddress = senderAddress;
        this.smtpPasswordConfigured = smtpPassword != null && !smtpPassword.isBlank();
        this.secureTransportConfigured = "smtp.gmail.com".equalsIgnoreCase(smtpHost) && smtpPort == 587
                && smtpAuth && startTls && startTlsRequired && verifyIdentity
                && (tlsTrustOverride == null || tlsTrustOverride.isBlank())
                && boundedTimeout(connectTimeout) && boundedTimeout(readTimeout) && boundedTimeout(writeTimeout);
    }

    @PostMapping
    ResponseEntity<Map<String, String>> submit(@Valid @RequestBody Enquiry enquiry, HttpServletRequest request) {
        if (enquiry.honeypot != null && !enquiry.honeypot.isBlank()) {
            throw new BusinessProblem(400, "VALIDATION_FAILED", "The enquiry could not be accepted.");
        }
        if (!enabled || !validAddress(senderAddress) || !smtpPasswordConfigured || !secureTransportConfigured
                || !throttle.ready()) {
            throw unavailable();
        }
        PublicEnquiryThrottle.Permit permit = throttle.reserve(request);
        JavaMailSender sender = senders.getIfAvailable();
        if (sender == null || !DELIVERY_SLOTS.tryAcquire()) {
            throttle.failed(permit);
            throw unavailable();
        }
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(senderAddress);
            message.setTo(RECIPIENT);
            message.setReplyTo(enquiry.email.trim());
            message.setSubject("QueueNexus — New Business Enquiry");
            message.setText(body(enquiry));
            sender.send(message);
            return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                    .body(Map.of("outcome", "SUBMITTED"));
        } catch (MailException failure) {
            // The server may have accepted the message before the error. Keep the reservation consumed;
            // do not log visitor content, transport details, or configuration secrets.
            throw unavailable();
        } finally {
            DELIVERY_SLOTS.release();
        }
    }

    private static String body(Enquiry e) {
        return "A prospective business has submitted a QueueNexus enquiry.\n\n"
                + "Full name: " + clean(e.fullName) + "\n"
                + "Business: " + clean(e.businessName) + "\n"
                + "Business email: " + clean(e.email) + "\n"
                + "Industry: " + clean(e.industry) + "\n"
                + "Queue requirements: " + clean(e.description) + "\n"
                + "Contact number: " + optional(e.contactNumber) + "\n"
                + "City and country: " + optional(e.location) + "\n"
                + "Approximate daily visitors: " + optional(e.dailyVisitors) + "\n"
                + "Booking preference: " + optional(e.bookingPreference) + "\n"
                + "Contact consent: yes\n";
    }

    private static String clean(String value) {
        if (value == null) return "";
        StringBuilder safe = new StringBuilder(Math.min(value.length(), 4000));
        value.codePoints().filter(point -> point == '\n' || point == '\t' || !Character.isISOControl(point))
                .forEach(safe::appendCodePoint);
        return safe.toString().strip();
    }
    private static String optional(String value) { return value == null || value.isBlank() ? "Not provided" : clean(value); }
    private static boolean validAddress(String value) {
        return value != null && value.length() <= 254 && value.matches("[A-Za-z0-9.!#$%&'*+/=?^_`{|}~-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,63}");
    }
    private static boolean boundedTimeout(int value) { return value > 0 && value <= 10000; }
    private static BusinessProblem unavailable() {
        return new BusinessProblem(503, "ENQUIRY_DELIVERY_UNAVAILABLE",
                "The enquiry could not be submitted. Please contact queuenexus30@gmail.com directly.");
    }

    static final class Enquiry {
        @NotBlank @Size(max = 120) @Pattern(regexp = "[^\\r\\n\\p{Cc}]+") public String fullName;
        @NotBlank @Size(max = 160) @Pattern(regexp = "[^\\r\\n\\p{Cc}]+") public String businessName;
        @NotBlank @Email @Size(max = 254)
        @Pattern(regexp = "(?i)[A-Z0-9.!#$%&'*+/=?^_`{|}~-]+@[A-Z0-9](?:[A-Z0-9.-]{0,251}[A-Z0-9])?\\.[A-Z]{2,63}") public String email;
        @NotBlank @Pattern(regexp = "(?i)healthcare|diagnostics|banking|government|retail|education|hospitality|other") public String industry;
        @NotBlank @Size(max = 4000) public String description;
        @AssertTrue public boolean consent;
        @Size(max = 40) @Pattern(regexp = "|[+0-9() .-]{3,40}") public String contactNumber;
        @Size(max = 120) @Pattern(regexp = "|[^\\p{Cc}]{1,120}") public String location;
        @Pattern(regexp = "|under-100|100-500|501-2000|over-2000|unsure") public String dailyVisitors;
        @Pattern(regexp = "|TIME_WINDOW|SEQUENCE_BASED|BOTH|GUIDANCE") public String bookingPreference;
        @Size(max = 200) public String honeypot;

        @JsonAnySetter public void rejectUnknown(String name, Object value) {
            throw new IllegalArgumentException("Unexpected enquiry field");
        }
        @Override public String toString() { return "Enquiry[private fields omitted]"; }
    }
}
