package io.queuenexus.web.api;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.json.ProblemDetailJacksonMixin;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.servlet.HandlerMapping;

@ExtendWith(OutputCaptureExtension.class)
class ApiProblemsTest {
    @Test
    void responseCorrelationMatchesSanitizedDiagnosticEvent(CapturedOutput output) throws Exception {
        var request = new MockHttpServletRequest("POST", "/api/v1/bookings");
        request.setAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE, "/api/v1/bookings");
        request.addHeader("Authorization", "sensitive-authorization-sentinel");
        request.setQueryString("credential=sensitive-query-sentinel");
        var response = new MockHttpServletResponse();

        ObjectMapper mapper = mapper();
        new ApiProblems(mapper).write(request, response, HttpStatus.CONFLICT,
                "ACTIVE_BOOKING_LIMIT_REACHED", "safe customer message");

        var body = mapper.readTree(response.getContentAsByteArray());
        String correlation = body.path("correlationId").asText();
        UUID.fromString(correlation);
        assertThat(response.getStatus()).isEqualTo(409);
        assertThat(response.getHeader("Cache-Control")).isEqualTo("no-store");
        assertThat(output.getOut() + output.getErr())
                .contains("correlation=" + correlation, "status=409", "code=ACTIVE_BOOKING_LIMIT_REACHED",
                        "method=POST", "endpoint=/api/v1/bookings")
                .doesNotContain("sensitive-authorization-sentinel", "sensitive-query-sentinel", "safe customer message");
    }

    @Test
    void unsafeRoutePatternIsNotWrittenToDiagnosticEvent(CapturedOutput output) throws Exception {
        var request = new MockHttpServletRequest("GET", "/api/v1/bookings/private-value");
        request.setAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE,
                "/api/v1/bookings/private-value?secret=should-not-appear");
        var response = new MockHttpServletResponse();

        new ApiProblems(mapper()).write(request, response, HttpStatus.NOT_FOUND,
                "RESOURCE_NOT_FOUND", "The requested resource is unavailable.");

        assertThat(output.getOut() + output.getErr()).contains("endpoint=matched-route")
                .doesNotContain("private-value", "should-not-appear");
    }

    private static ObjectMapper mapper() {
        return new ObjectMapper().addMixIn(ProblemDetail.class, ProblemDetailJacksonMixin.class);
    }
}
