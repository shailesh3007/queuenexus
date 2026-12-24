package io.queuenexus.identity;

import io.queuenexus.shared.BusinessProblem;
import java.nio.charset.StandardCharsets;
import org.springframework.security.crypto.password.PasswordEncoder;

/** Policy for newly chosen passwords; existing stored credentials remain valid. */
public final class PasswordPolicy {
    private PasswordPolicy() { }

    public static void requireNew(String currentHash, String chosen, String confirmation,
                                  PasswordEncoder encoder) {
        if (chosen == null || confirmation == null || !chosen.equals(confirmation)
                || chosen.length() < 12 || chosen.getBytes(StandardCharsets.UTF_8).length > 72
                || !StandardCharsets.UTF_8.newEncoder().canEncode(chosen)
                || chosen.codePoints().anyMatch(Character::isISOControl)
                || (currentHash != null && encoder.matches(chosen, currentHash))) {
            throw new BusinessProblem(400,"VALIDATION_FAILED","Choose a different valid password and matching confirmation.");
        }
    }
}
