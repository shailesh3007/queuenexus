package io.queuenexus.web.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URI;
import java.util.Locale;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.servlet.HandlerMapping;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.stereotype.Component;

@Component
public class ApiProblems {
    private static final Logger LOG = LoggerFactory.getLogger(ApiProblems.class);
    private final ObjectMapper json;

    ApiProblems(ObjectMapper json) {
        this.json = json;
    }

    public boolean isApi(HttpServletRequest request) {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        return path.startsWith("/api/") || path.startsWith("/platform/api/");
    }

    public void write(HttpServletRequest request, HttpServletResponse response, HttpStatus status,
            String code, String detail) throws IOException {
        write(request, response, status, code, detail, null);
    }

    public void write(HttpServletRequest request, HttpServletResponse response, HttpStatus status,
            String code, String detail, Integer retryAfterSeconds) throws IOException {
        String correlationId = UUID.randomUUID().toString();
        String method = safeToken(request.getMethod(), 12);
        String endpoint = endpoint(request);
        if (status.is5xxServerError()) {
            LOG.warn("API problem correlation={} status={} code={} method={} endpoint={}",
                    correlationId, status.value(), code, method, endpoint);
        } else {
            LOG.info("API problem correlation={} status={} code={} method={} endpoint={}",
                    correlationId, status.value(), code, method, endpoint);
        }
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setType(URI.create("urn:queuenexus:problem:" + code.toLowerCase(Locale.ROOT).replace('_', '-')));
        problem.setProperty("code", code);
        problem.setProperty("correlationId", correlationId);
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        response.setHeader("Cache-Control", "no-store");
        if ((status == HttpStatus.TOO_MANY_REQUESTS || status == HttpStatus.SERVICE_UNAVAILABLE)
                && retryAfterSeconds != null && retryAfterSeconds > 0) {
            response.setHeader("Retry-After", Integer.toString(retryAfterSeconds));
        }
        json.writeValue(response.getOutputStream(), problem);
    }

    private static String endpoint(HttpServletRequest request) {
        Object pattern = request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE);
        if (pattern instanceof String value) {
            return value.matches("[/A-Za-z0-9_{}.-]{1,160}") ? value : "matched-route";
        }
        return "unmatched-route";
    }

    private static String safeToken(String value, int maxLength) {
        if (value == null || !value.matches("[A-Za-z]{1," + maxLength + "}")) {
            return "UNKNOWN";
        }
        return value;
    }
}
