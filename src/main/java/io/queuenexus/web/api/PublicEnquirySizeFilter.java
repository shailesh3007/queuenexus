package io.queuenexus.web.api;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/** Enforces an aggregate body bound before JSON binding, including chunked requests. */
@Component
@Order(-120)
final class PublicEnquirySizeFilter extends OncePerRequestFilter {
    private static final int MAX_BYTES = 16 * 1024;
    private final ApiProblems problems;

    PublicEnquirySizeFilter(ApiProblems problems) { this.problems = problems; }

    @Override protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
            FilterChain chain) throws ServletException, IOException {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        if (!"POST".equals(request.getMethod()) || !"/api/v1/public/enquiries".equals(path)) {
            chain.doFilter(request, response);
            return;
        }
        if (request.getContentLengthLong() > MAX_BYTES) {
            problems.write(request, response, HttpStatus.PAYLOAD_TOO_LARGE, "REQUEST_TOO_LARGE", "The enquiry request is too large.");
            return;
        }
        BoundedRequest bounded = new BoundedRequest(request);
        chain.doFilter(bounded, response);
        if (bounded.exceeded() && !response.isCommitted()) {
            response.resetBuffer();
            problems.write(request, response, HttpStatus.PAYLOAD_TOO_LARGE, "REQUEST_TOO_LARGE", "The enquiry request is too large.");
        }
    }

    private static final class BoundedRequest extends HttpServletRequestWrapper {
        private final CountingInput input;
        BoundedRequest(HttpServletRequest request) throws IOException {
            super(request);
            input = new CountingInput(request.getInputStream());
        }
        boolean exceeded() { return input.exceeded; }
        @Override public ServletInputStream getInputStream() {
            return new ServletInputStream() {
                @Override public int read() throws IOException { return input.read(); }
                @Override public int read(byte[] bytes, int offset, int length) throws IOException { return input.read(bytes, offset, length); }
                @Override public boolean isFinished() { return input.finished; }
                @Override public boolean isReady() { return true; }
                @Override public void setReadListener(ReadListener listener) { throw new IllegalStateException("Asynchronous enquiry reads are unsupported"); }
            };
        }
        @Override public BufferedReader getReader() throws IOException {
            String encoding = getCharacterEncoding();
            return new BufferedReader(new InputStreamReader(getInputStream(),
                    Charset.forName(encoding == null ? "UTF-8" : encoding)));
        }
    }

    private static final class CountingInput {
        private final ServletInputStream delegate;
        private int count;
        private boolean exceeded;
        private boolean finished;
        CountingInput(ServletInputStream delegate) { this.delegate = delegate; }
        int read() throws IOException {
            if (count == MAX_BYTES) {
                int extra = delegate.read();
                exceeded = extra >= 0;
                finished = true;
                return -1;
            }
            int value = delegate.read();
            if (value < 0) finished = true; else count++;
            return value;
        }
        int read(byte[] bytes, int offset, int length) throws IOException {
            if (length == 0) return 0;
            if (count == MAX_BYTES) { read(); return -1; }
            int read = delegate.read(bytes, offset, Math.min(length, MAX_BYTES - count));
            if (read < 0) finished = true; else count += read;
            return read;
        }
    }
}
