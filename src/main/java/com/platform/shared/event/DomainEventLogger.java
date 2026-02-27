package com.platform.shared.event;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Global event logger. Logs every domain event for observability.
 * Runs at lowest priority so business handlers execute first.
 */
@Slf4j
@Component
public class DomainEventLogger {

    @EventListener
    @Order(Integer.MAX_VALUE)
    public void onDomainEvent(DomainEvent event) {
        log.info("Domain event occurred: type={}, eventId={}, tenantId={}, occurredAt={}",
                event.getEventType(),
                event.getEventId(),
                event.getTenantId(),
                event.getOccurredAt());
    }
}
