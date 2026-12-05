package io.queuenexus.shared;

import java.nio.ByteBuffer;
import java.util.UUID;

public final class BinaryUuid {
    private BinaryUuid() {
    }

    public static UUID fromBytes(byte[] value) {
        ByteBuffer buffer = ByteBuffer.wrap(value);
        return new UUID(buffer.getLong(), buffer.getLong());
    }

    public static byte[] bytes(UUID uuid) {
        return ByteBuffer.allocate(16)
                .putLong(uuid.getMostSignificantBits())
                .putLong(uuid.getLeastSignificantBits())
                .array();
    }
}
