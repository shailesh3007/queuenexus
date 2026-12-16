package io.queuenexus.identity.customer;

import static io.queuenexus.shared.BinaryUuid.bytes;

import io.queuenexus.reliability.CommandRecords;
import io.queuenexus.shared.BusinessProblem;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

@Component
public class CredentialDelivery {
    public record Allocation(String keyId, byte[] nonce) { }
    public record Grant(UUID credentialId, String scope, String secret) {
        @Override public String toString() { return "Grant[scope=" + scope + "]"; }
    }
    public record Credentials(java.util.List<Grant> grants) {
        public Credentials { grants = java.util.List.copyOf(grants); }
        @Override public String toString() { return "Credentials[private]"; }
    }
    private record Envelope(String keyId, byte[] nonce, String scope, byte[] ciphertext, Instant expiresAt) { }

    private final JdbcTemplate jdbc;
    private final CommandRecords records;
    private final String activeKey;
    private final Map<String, SecretKey> keyring;
    private final TransactionTemplate allocator;
    private final Duration deliveryRetention;

    public CredentialDelivery(JdbcTemplate jdbc, CommandRecords records, PlatformTransactionManager manager,
            @Value("${QUEUENEXUS_DELIVERY_ACTIVE_KEY:}") String activeKey,
            @Value("${QUEUENEXUS_DELIVERY_KEYS:}") String configuredKeys,
            @Value("${queuenexus.retention.delivery:15m}") Duration deliveryRetention,
            Environment environment) {
        if (deliveryRetention.isZero() || deliveryRetention.isNegative()) {
            throw new IllegalArgumentException("Delivery retention must be positive");
        }
        this.deliveryRetention = deliveryRetention;
        this.jdbc = jdbc;
        this.records = records;
        this.activeKey = activeKey;
        keyring = parseKeys(configuredKeys);
        if (activeKey.isBlank() && environment.acceptsProfiles(Profiles.of("prod"))) {
            throw new IllegalArgumentException("Production requires an active delivery key");
        }
        if (!activeKey.isBlank() && !keyring.containsKey(activeKey)) {
            throw new IllegalArgumentException("Active delivery key is missing from the keyring");
        }
        allocator = new TransactionTemplate(manager);
        allocator.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    private static Map<String, SecretKey> parseKeys(String configured) {
        Map<String, SecretKey> keys = new HashMap<>();
        if (!configured.isBlank()) {
            for (String entry : configured.split(",", -1)) {
                String[] pair = entry.split(":", 2);
                if (pair.length != 2 || !pair[0].matches("[A-Za-z0-9_-]{1,48}")) {
                    throw new IllegalArgumentException("Invalid delivery key configuration");
                }
                byte[] value;
                try {
                    value = Base64.getDecoder().decode(pair[1]);
                } catch (IllegalArgumentException failure) {
                    throw new IllegalArgumentException("Invalid delivery key encoding");
                }
                if (value.length != 32 || keys.putIfAbsent(pair[0], new SecretKeySpec(value, "AES")) != null) {
                    throw new IllegalArgumentException("Invalid delivery key length or duplicate key identifier");
                }
            }
        }
        if (new HashSet<>(keys.values()).size() != keys.size()) {
            throw new IllegalArgumentException("Delivery key material must be distinct across identifiers");
        }
        return Map.copyOf(keys);
    }

    public Allocation reserve() {
        SecretKey key = keyring.get(activeKey);
        if (key == null) {
            return null;
        }
        return allocator.execute(status -> {
            byte[] digest = CommandRecords.digest(key.getEncoded());
            jdbc.update("""
                    INSERT INTO credential_nonce_cursor (key_id,key_digest) VALUES (?,?)
                    ON DUPLICATE KEY UPDATE reserved_count=reserved_count
                    """, activeKey, digest);
            record Cursor(byte[] keyDigest, long count) { }
            Cursor cursor = jdbc.query("""
                    SELECT key_digest,reserved_count FROM credential_nonce_cursor WHERE key_id=? FOR UPDATE
                    """, (rs,row) -> new Cursor(rs.getBytes(1), rs.getLong(2)), activeKey)
                    .stream().findFirst().orElse(null);
            if (cursor == null || !MessageDigest.isEqual(cursor.keyDigest(), digest) || cursor.count() >= (1L << 24)) {
                return null;
            }
            jdbc.update("UPDATE credential_nonce_cursor SET reserved_count=reserved_count+1 WHERE key_id=?", activeKey);
            return new Allocation(activeKey, ByteBuffer.allocate(12).putInt(0).putLong(cursor.count()).array());
        });
    }

    public void store(UUID establishment, CommandRecords.Outcome outcome, Allocation allocation,
            Credentials credentials, Instant now) {
        if (allocation == null) {
            throw BusinessProblem.unavailable();
        }
        Instant expiry = now.plus(deliveryRetention);
        try {
            String scope = String.join("+", credentials.grants().stream().map(Grant::scope).toList());
            byte[] plain = records.serialize(credentials).getBytes(StandardCharsets.UTF_8);
            byte[] encrypted = crypt(Cipher.ENCRYPT_MODE, allocation.keyId(), allocation.nonce(),
                    aad(establishment, outcome, allocation.keyId(), scope, expiry), plain);
            jdbc.update("INSERT INTO credential_delivery (est_id,outcome_id,key_id,nonce,delivery_scope,ciphertext,expires_at) VALUES (?,?,?,?,?,?,?)", bytes(establishment), bytes(outcome.id()),
                    allocation.keyId(), allocation.nonce(), scope, encrypted, Timestamp.from(expiry));
            for (Grant grant : credentials.grants()) {
                jdbc.update("INSERT INTO credential_delivery_grant (est_id,outcome_id,credential_id) VALUES (?,?,?)",
                        bytes(establishment), bytes(outcome.id()), bytes(grant.credentialId()));
            }
        } catch (GeneralSecurityException failure) {
            throw BusinessProblem.unavailable();
        }
    }

    public Optional<Credentials> recover(UUID establishment, CommandRecords.Outcome outcome, Instant now) {
        Optional<Envelope> envelope = jdbc.query("""
                SELECT key_id,nonce,delivery_scope,ciphertext,expires_at FROM credential_delivery
                WHERE est_id=? AND outcome_id=? AND expires_at>?
                """, (rs,row) -> new Envelope(rs.getString(1), rs.getBytes(2), rs.getString(3), rs.getBytes(4),
                rs.getTimestamp(5).toInstant()), bytes(establishment), bytes(outcome.id()), Timestamp.from(now)).stream().findFirst();
        if (envelope.isEmpty() || !keyring.containsKey(envelope.get().keyId())) {
            return Optional.empty();
        }
        Envelope value = envelope.get();
        try {
            byte[] plain = crypt(Cipher.DECRYPT_MODE, value.keyId(), value.nonce(),
                    aad(establishment, outcome, value.keyId(), value.scope(), value.expiresAt()), value.ciphertext());
            return Optional.of(records.deserialize(new String(plain, StandardCharsets.UTF_8), Credentials.class));
        } catch (GeneralSecurityException | IllegalStateException failure) {
            return Optional.empty();
        }
    }

    private byte[] crypt(int mode, String keyId, byte[] nonce, byte[] aad, byte[] input)
            throws GeneralSecurityException {
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(mode, keyring.get(keyId), new GCMParameterSpec(128, nonce));
        cipher.updateAAD(aad);
        return cipher.doFinal(input);
    }

    private byte[] aad(UUID establishment, CommandRecords.Outcome outcome, String keyId, String scope, Instant cutoff) {
        return records.serialize(java.util.List.of("queue-nexus-delivery-v1", establishment.toString(),
                outcome.id().toString(), outcome.target().toString(), scope, keyId,
                cutoff.toString())).getBytes(StandardCharsets.UTF_8);
    }
}
