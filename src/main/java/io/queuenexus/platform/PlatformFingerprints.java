package io.queuenexus.platform;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Versioned password-bearing request fingerprints; never retain canonical bytes. */
@Component
public class PlatformFingerprints {
    private final String active;
    private final Map<String, byte[]> keys;

    PlatformFingerprints(@Value("${queuenexus.platform.fingerprint.active-key:${QUEUENEXUS_PLATFORM_FINGERPRINT_ACTIVE_KEY:}}") String active,
            @Value("${queuenexus.platform.fingerprint.keys:${QUEUENEXUS_PLATFORM_FINGERPRINT_KEYS:}}") String configured,
            @Value("${QUEUENEXUS_DELIVERY_KEYS:}") String deliveryKeys,
            @Value("${queuenexus.platform.bootstrap.enabled:false}") boolean platformBootstrapEnabled) {
        this.active=active;
        keys=parse(configured);
        if ((!active.isBlank() || !keys.isEmpty()) && (!active.matches("[A-Za-z0-9_-]{1,48}") || !keys.containsKey(active))) throw invalid();
        if (platformBootstrapEnabled && (active.isBlank() || keys.isEmpty())) throw invalid();
        var delivery=parse(deliveryKeys);
        for (byte[] key:keys.values()) for (byte[] other:delivery.values()) if (MessageDigest.isEqual(key,other)) throw invalid();
    }
    private static Map<String,byte[]> parse(String input) {
        Map<String,byte[]> found=new HashMap<>();
        if (!input.isBlank()) for (String item:input.split(",",-1)) {
            String[] pair=item.split(":",2);
            if(pair.length!=2 || !pair[0].matches("[A-Za-z0-9_-]{1,48}")) throw invalid();
            byte[] material;
            try {material=Base64.getDecoder().decode(pair[1]);} catch(IllegalArgumentException failure){throw invalid();}
            if(material.length!=32 || found.putIfAbsent(pair[0],material)!=null) throw invalid();
        }
        var values=found.values().toArray(byte[][]::new);
        for(int i=0;i<values.length;i++)for(int j=i+1;j<values.length;j++)if(MessageDigest.isEqual(values[i],values[j]))throw invalid();
        return Map.copyOf(found);
    }
    public String activeKey() { if(active.isBlank())throw io.queuenexus.shared.BusinessProblem.unavailable();return active; }
    byte[] hmac(String id, UUID actor, String operation, UUID clientKey, UUID target, String username, List<String> permissions, String password) {
        return canonicalHmac("queuenexus.platform.idempotency", id, actor, operation, clientKey, target, username, permissions, password);
    }
    public byte[] tenantProvisioning(String id, UUID actor, UUID clientKey, UUID tenant, String username, String role, String password) {
        return canonicalHmac("queuenexus.tenant.staff-provisioning", id, actor, "ADMIN_PROVISION", clientKey, tenant, username, List.of(role), password);
    }
    public byte[] staffPasswordReset(String id, UUID actor, UUID clientKey, UUID tenant, UUID target,
            String password,String confirmation) {
        return canonicalHmac("queuenexus.tenant.staff-password-reset", id, actor,
                "STAFF_PASSWORD_RESET", clientKey, tenant, target.toString(), List.of(confirmation), password);
    }
    public byte[] customerIntake(String id, UUID actor, UUID clientKey, UUID tenant,
            String operation, String canonicalRequest) {
        return canonicalHmac("queuenexus.tenant.customer-intake", id, actor, operation,
                clientKey, tenant, "customer-intake-v1", List.of(), canonicalRequest);
    }
    private byte[] canonicalHmac(String domain, String id, UUID actor, String operation, UUID clientKey, UUID target, String username, List<String> permissions, String password) {
        byte[] secret=keys.get(id); if(secret==null)throw io.queuenexus.shared.BusinessProblem.unavailable();
        byte[] passwordBytes=password.getBytes(StandardCharsets.UTF_8); byte[] encoded=null;
        try {
            var buffer=new ByteArrayOutputStream();var out=new DataOutputStream(buffer);
            for(String value:List.of(domain,"1",id,actor.toString(),operation,clientKey.toString(),target.toString(),username))write(out,value.getBytes(StandardCharsets.UTF_8));
            out.writeInt(permissions.size()); for(String permission:permissions)write(out,permission.getBytes(StandardCharsets.UTF_8));
            write(out,passwordBytes);out.flush();encoded=buffer.toByteArray();
            Mac mac=Mac.getInstance("HmacSHA256");mac.init(new SecretKeySpec(secret,"HmacSHA256"));return mac.doFinal(encoded);
        } catch(IOException | GeneralSecurityException failure){throw new IllegalStateException("Platform fingerprint unavailable");}
        finally {Arrays.fill(passwordBytes,(byte)0);if(encoded!=null)Arrays.fill(encoded,(byte)0);}
    }
    private static void write(DataOutputStream out,byte[] value)throws IOException {out.writeInt(value.length);out.write(value);}
    private static IllegalArgumentException invalid(){return new IllegalArgumentException("Invalid platform fingerprint key configuration");}
}
