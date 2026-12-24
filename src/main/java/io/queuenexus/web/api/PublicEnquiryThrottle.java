package io.queuenexus.web.api;

import io.queuenexus.shared.BusinessProblem;
import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Instant;
import java.util.Base64;
import java.util.HashMap;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

/** Restart-safe enquiry budget; the protected journal stores no enquiry content or raw IP. */
@Component
final class PublicEnquiryThrottle {
    private static final long HOUR = 3_600_000L, DAY = 86_400_000L;
    private static final String HEADER = "QN-ENQUIRY-1";
    private static final int MAX_BYTES = 10_000_000;
    private record Window(Instant until, int count) { }
    private record Begin(long at, String source) { }
    record Permit(String id, boolean durable) { }
    private record Journal(byte[] salt, Map<String, Begin> begins, Set<String> failed) { }
    private interface Operation<T> { T run(FileChannel file, Journal journal) throws IOException; }

    private final Clock clock;
    private final int legacyLimit;
    private final String path, trustedProxy;
    private final boolean testOnlyMemory;
    private final Map<String, Window> testWindows = new HashMap<>();

    @Autowired
    PublicEnquiryThrottle(Clock clock, Environment env) {
        this(clock, Integer.parseInt(env.getProperty("queuenexus.enquiry.rate-limit", "1000000")),
                env.getProperty("queuenexus.enquiry.throttle-path", ""),
                env.getProperty("queuenexus.enquiry.trusted-proxy-address", ""), false);
    }

    // Existing fake-transport unit tests use isolated memory; Spring always selects the durable constructor.
    PublicEnquiryThrottle(Clock clock, int legacyLimit) {
        this(clock, legacyLimit, "", "", true);
    }

    PublicEnquiryThrottle(Clock clock, int legacyLimit, String path, String trustedProxy) {
        this(clock, legacyLimit, path, trustedProxy, false);
    }

    private PublicEnquiryThrottle(Clock clock, int legacyLimit, String path, String trustedProxy, boolean testOnlyMemory) {
        if (legacyLimit < 1 || legacyLimit > 1_000_000) throw new IllegalArgumentException("Enquiry rate limit is invalid");
        this.clock = clock;
        this.legacyLimit = legacyLimit;
        this.path = path == null ? "" : path.strip();
        this.trustedProxy = trustedProxy == null ? "" : trustedProxy.strip();
        this.testOnlyMemory = testOnlyMemory;
    }

    boolean ready() { return testOnlyMemory || !path.isBlank(); }

    Permit reserve(HttpServletRequest request) {
        String source = source(request);
        if (testOnlyMemory) {
            check(source);
            return new Permit("", false);
        }
        if (path.isBlank()) throw unavailable();
        try {
            return use((file, journal) -> {
                String sourceDigest = digest(journal.salt(), source);
                long now = clock.millis();
                int acceptedSourceHour = 0, attemptsSourceHour = 0;
                int acceptedHour = 0, attemptsHour = 0, acceptedDay = 0, attemptsDay = 0;
                for (var entry : journal.begins().entrySet()) {
                    Begin begin = entry.getValue();
                    if (begin.at() <= now - DAY) continue;
                    attemptsDay++;
                    boolean counted = !journal.failed().contains(entry.getKey());
                    if (counted) acceptedDay++;
                    if (begin.at() <= now - HOUR) continue;
                    attemptsHour++;
                    if (counted) acceptedHour++;
                    if (begin.source().equals(sourceDigest)) {
                        attemptsSourceHour++;
                        if (counted) acceptedSourceHour++;
                    }
                }
                // Approved accepted limits; stricter attempt caps bound failed/ambiguous retries.
                if (acceptedSourceHour >= 3 || acceptedHour >= 20 || acceptedDay >= 100
                        || attemptsSourceHour >= 6 || attemptsHour >= Math.min(40, legacyLimit)
                        || attemptsDay >= 200) throw limited();
                String id = UUID.randomUUID().toString();
                append(file, "B\t" + now + "\t" + id + "\t" + sourceDigest + "\n");
                return new Permit(id, true);
            });
        } catch (IOException | RuntimeException failure) {
            if (failure instanceof BusinessProblem problem) throw problem;
            throw unavailable();
        }
    }

    void failed(Permit permit) {
        if (!permit.durable()) return;
        try {
            use((file, journal) -> {
                if (!journal.begins().containsKey(permit.id()) || journal.failed().contains(permit.id())) throw unavailable();
                append(file, "F\t" + clock.millis() + "\t" + permit.id() + "\n");
                return null;
            });
        } catch (IOException | RuntimeException failure) {
            // An incomplete outcome conservatively consumes an accepted slot.
            throw unavailable();
        }
    }

    private String source(HttpServletRequest request) {
        String peer = request.getRemoteAddr();
        if (peer == null || peer.isBlank()) return "unknown-peer";
        if (peer.equals(trustedProxy) && ipLiteral(request.getHeader("X-Real-IP")))
            return request.getHeader("X-Real-IP");
        return peer; // Ignore forwarding headers from every other socket peer.
    }

    private static boolean ipLiteral(String value) {
        if (value == null || value.isBlank() || value.length() > 45) return false;
        if (value.contains(":")) {
            if (!value.matches("[0-9a-fA-F:.]+")) return false;
            try { return InetAddress.getByName(value) instanceof Inet6Address; }
            catch (Exception invalid) { return false; }
        }
        String[] parts = value.split("\\.", -1);
        if (parts.length != 4) return false;
        for (String part : parts) {
            if (part.isBlank() || part.length() > 3 || !part.matches("[0-9]+")) return false;
            if (Integer.parseInt(part) > 255) return false;
        }
        return true;
    }

    private <T> T use(Operation<T> operation) throws IOException {
        Path location = Path.of(path);
        if (!location.isAbsolute() || location.getParent() == null || !Files.isDirectory(location.getParent()))
            throw new IOException("Enquiry journal directory unavailable");
        try (FileChannel file = FileChannel.open(location, StandardOpenOption.CREATE,
                StandardOpenOption.READ, StandardOpenOption.WRITE);
                var lock = file.lock()) {
            if (file.size() == 0) {
                byte[] salt = new byte[32];
                new SecureRandom().nextBytes(salt);
                append(file, HEADER + "\t" + Base64.getEncoder().encodeToString(salt) + "\n");
            }
            return operation.run(file, read(file));
        }
    }

    private static Journal read(FileChannel file) throws IOException {
        long length = file.size();
        if (length < 50 || length > MAX_BYTES) throw new IOException("Enquiry journal size invalid");
        ByteBuffer data = ByteBuffer.allocate((int) length);
        file.position(0);
        while (data.hasRemaining() && file.read(data) >= 0) { }
        String text = new String(data.array(), StandardCharsets.UTF_8);
        if (!text.endsWith("\n")) throw new IOException("Incomplete enquiry journal");
        String[] lines = text.split("\n");
        String[] header = lines[0].split("\t", -1);
        if (header.length != 2 || !HEADER.equals(header[0])) throw new IOException("Invalid enquiry journal header");
        byte[] salt;
        try { salt = Base64.getDecoder().decode(header[1]); }
        catch (IllegalArgumentException bad) { throw new IOException("Invalid enquiry journal salt", bad); }
        if (salt.length != 32) throw new IOException("Invalid enquiry journal salt length");
        Map<String, Begin> begins = new HashMap<>();
        Set<String> failed = new HashSet<>();
        for (int i = 1; i < lines.length; i++) {
            String[] fields = lines[i].split("\t", -1);
            try {
                if (fields.length < 3) throw new IOException("Invalid enquiry journal row");
                Long.parseLong(fields[1]);
                UUID.fromString(fields[2]);
                if ("B".equals(fields[0]) && fields.length == 4 && fields[3].matches("[0-9a-f]{64}")) {
                    if (begins.putIfAbsent(fields[2], new Begin(Long.parseLong(fields[1]), fields[3])) != null)
                        throw new IOException("Duplicate enquiry reservation");
                } else if ("F".equals(fields[0]) && fields.length == 3) {
                    if (!begins.containsKey(fields[2]) || !failed.add(fields[2]))
                        throw new IOException("Invalid enquiry failure");
                } else throw new IOException("Invalid enquiry journal event");
            } catch (IllegalArgumentException bad) { throw new IOException("Invalid enquiry journal value", bad); }
        }
        return new Journal(salt, begins, failed);
    }

    private static void append(FileChannel file, String line) throws IOException {
        ByteBuffer bytes = StandardCharsets.UTF_8.encode(line);
        file.position(file.size());
        while (bytes.hasRemaining()) file.write(bytes);
        file.force(true);
    }

    private static String digest(byte[] salt, String source) {
        try {
            MessageDigest sha = MessageDigest.getInstance("SHA-256");
            sha.update(salt);
            return HexFormat.of().formatHex(sha.digest(source.getBytes(StandardCharsets.UTF_8)));
        } catch (java.security.NoSuchAlgorithmException impossible) { throw new IllegalStateException(impossible); }
    }

    synchronized void check(String address) {
        Instant now = clock.instant();
        String key = address == null || address.isBlank() ? "unknown-peer" : address;
        Window current = testWindows.get(key);
        if (current != null && !now.isBefore(current.until())) { testWindows.remove(key); current = null; }
        if (current == null && testWindows.size() >= 8192)
            testWindows.values().removeIf(window -> !now.isBefore(window.until()));
        if ((current == null && testWindows.size() >= 8192) || (current != null && current.count() >= legacyLimit))
            throw limited();
        testWindows.put(key, current == null ? new Window(now.plusSeconds(3600), 1)
                : new Window(current.until(), current.count() + 1));
    }

    private static BusinessProblem limited() {
        return new BusinessProblem(429, "RATE_LIMIT_EXCEEDED", "Too many enquiries. Please try again later.");
    }
    private static BusinessProblem unavailable() {
        return new BusinessProblem(503, "ENQUIRY_DELIVERY_UNAVAILABLE",
                "The enquiry could not be submitted. Please contact queuenexus30@gmail.com directly.");
    }
}
