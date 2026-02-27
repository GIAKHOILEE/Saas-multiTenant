package com.platform.shared.event;

import java.time.Instant;
import java.util.UUID;

/**
 * Base class for all domain events in the platform.
 * Events are immutable value objects that describe something
 * that happened in the domain.
 *
 * All events carry:
 * - eventId: unique identifier for idempotency
 * - occurredAt: when the event happened
 * - tenantId: which tenant the event belongs to (null for platform events)
 */
public abstract class DomainEvent {

    private final UUID eventId;
    private final Instant occurredAt;
    private final UUID tenantId;

    protected DomainEvent(UUID tenantId) {
        this.eventId = UUID.randomUUID();
        this.occurredAt = Instant.now();
        this.tenantId = tenantId;
    }

    protected DomainEvent() {
        this(null);
    }

    public UUID getEventId() {
        return eventId;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }

    public UUID getTenantId() {
        return tenantId;
    }

    /**
     * Returns the event type name for logging and routing.
     * Override for custom names; defaults to simple class name.
     */
    public String getEventType() {
        return this.getClass().getSimpleName();
    }

    @Override
    public String toString() {
        return String.format("%s{eventId=%s, tenantId=%s, occurredAt=%s}",
                getEventType(), eventId, tenantId, occurredAt);
    }
}
