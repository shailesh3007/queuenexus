package io.queuenexus.tenant;

import io.queuenexus.booking.WindowInventory.Establishment;
import java.time.ZoneId;
import java.util.Objects;
import java.util.UUID;

public record TenantContext(UUID id, String slug, ZoneId zone, State state, boolean entitled) {
    public static final String ATTRIBUTE = "queueNexusTenant";

    public enum State { DRAFT, ACTIVE, SUSPENDED }

    public TenantContext {
        Objects.requireNonNull(id);
        Objects.requireNonNull(zone);
        Objects.requireNonNull(state);
        if (!TenantSlug.valid(slug)) {
            throw new IllegalArgumentException("Invalid tenant slug");
        }
    }

    public boolean operational() { return state == State.ACTIVE && entitled; }

    public boolean handlesObligations() { return operational() || state == State.SUSPENDED; }

    public Establishment establishment() { return new Establishment(id, zone); }
}
