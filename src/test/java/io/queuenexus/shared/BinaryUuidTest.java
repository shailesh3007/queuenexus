package io.queuenexus.shared;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HexFormat;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class BinaryUuidTest {
    @Test
    void usesCanonicalNetworkByteOrder() {
        UUID id = UUID.fromString("00112233-4455-6677-8899-aabbccddeeff");
        assertThat(HexFormat.of().formatHex(BinaryUuid.bytes(id))).isEqualTo("00112233445566778899aabbccddeeff");
    }
}
