package io.queuenexus.platform;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import java.util.Base64;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class PlatformFingerprintsTest {
    private static String key(int value) { byte[] bytes=new byte[32];java.util.Arrays.fill(bytes,(byte)value);return Base64.getEncoder().encodeToString(bytes); }
    @Test void canonicalFingerprintSeparatesInputsAndKeepsHistoricalKeys() {
        var original=new PlatformFingerprints("old","old:"+key(1),"",false);
        var rotated=new PlatformFingerprints("new","old:"+key(1)+",new:"+key(2),"",false);
        UUID actor=UUID.randomUUID(), key=UUID.randomUUID(), target=UUID.randomUUID();
        byte[] first=original.hmac("old",actor,"CLIENT_ADMIN_CREATE",key,target,"admin",List.of("COUNTERS_MANAGE"),"valid-password-123");
        assertThat(rotated.hmac("old",actor,"CLIENT_ADMIN_CREATE",key,target,"admin",List.of("COUNTERS_MANAGE"),"valid-password-123")).containsExactly(first);
        assertThat(rotated.hmac("old",actor,"CLIENT_ADMIN_CREATE",key,target,"admin",List.of("COUNTERS_MANAGE"),"valid-password-124")).isNotEqualTo(first);
        assertThat(rotated.hmac("new",actor,"CLIENT_ADMIN_CREATE",key,target,"admin",List.of("COUNTERS_MANAGE"),"valid-password-123")).isNotEqualTo(first);
        assertThat(rotated.hmac("old",actor,"CLIENT_ADMIN_CREATE",key,UUID.randomUUID(),"admin",List.of("COUNTERS_MANAGE"),"valid-password-123")).isNotEqualTo(first);
        assertThatThrownBy(()->new PlatformFingerprints("new","new:"+key(2),"",false).hmac("old",actor,"CLIENT_ADMIN_CREATE",key,target,"admin",List.of(),"valid-password-123")).isInstanceOf(io.queuenexus.shared.BusinessProblem.class);
    }
    @Test void rejectsMalformedDuplicateAndEncryptionKeys() {
        assertThatThrownBy(()->new PlatformFingerprints("x","x:invalid","",false)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(()->new PlatformFingerprints("x","x:"+key(1)+",x:"+key(2),"",false)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(()->new PlatformFingerprints("x","x:"+key(1)+",y:"+key(1),"",false)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(()->new PlatformFingerprints("x","x:"+key(1),"enc:"+key(1),false)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(()->new PlatformFingerprints("","","",true)).isInstanceOf(IllegalArgumentException.class);
    }
    @Test void tenantProvisioningFingerprintsBindScopeAndSurviveRotation() {
        var oldKeys = new PlatformFingerprints("old", "old:" + key(1), "", false);
        var rotated = new PlatformFingerprints("new", "old:" + key(1) + ",new:" + key(2), "", false);
        var removed = new PlatformFingerprints("new", "new:" + key(2), "", false);
        UUID actor = UUID.randomUUID(), operationKey = UUID.randomUUID(), tenant = UUID.randomUUID();
        byte[] original = oldKeys.tenantProvisioning("old", actor, operationKey, tenant, "staff", "RECEPTIONIST", "synthetic-password");
        assertThat(rotated.tenantProvisioning("old", actor, operationKey, tenant, "staff", "RECEPTIONIST", "synthetic-password")).containsExactly(original);
        assertThat(rotated.tenantProvisioning("new", actor, operationKey, tenant, "staff", "RECEPTIONIST", "synthetic-password")).isNotEqualTo(original);
        assertThat(rotated.tenantProvisioning("old", actor, operationKey, UUID.randomUUID(), "staff", "RECEPTIONIST", "synthetic-password")).isNotEqualTo(original);
        assertThat(rotated.tenantProvisioning("old", UUID.randomUUID(), operationKey, tenant, "staff", "RECEPTIONIST", "synthetic-password")).isNotEqualTo(original);
        assertThat(rotated.tenantProvisioning("old", actor, UUID.randomUUID(), tenant, "staff", "RECEPTIONIST", "synthetic-password")).isNotEqualTo(original);
        assertThat(rotated.tenantProvisioning("old", actor, operationKey, tenant, "staff", "RECEPTIONIST", "changed-password")).isNotEqualTo(original);
        assertThatThrownBy(() -> removed.tenantProvisioning("old", actor, operationKey, tenant, "staff", "RECEPTIONIST", "synthetic-password")).isInstanceOf(io.queuenexus.shared.BusinessProblem.class);
    }
}
