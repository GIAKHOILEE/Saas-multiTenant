package com.platform.shared.event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/**
 * In-process implementation of DomainEventPublisher using
 * Spring's ApplicationEventPublisher.
 *
 * Events are dispatched to all @EventListener / @TransactionalEventListener
 * methods in the same JVM. This is the default for the modular monolith.
 *
 * When migrating to microservices, replace this with a Kafka/RabbitMQ
 * implementation of DomainEventPublisher — zero changes in business code.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SpringDomainEventPublisher implements DomainEventPublisher {

    private final ApplicationEventPublisher applicationEventPublisher;

    @Override
    public void publish(DomainEvent event) {
        log.debug("Publishing domain event: {} (tenant: {})", event.getEventType(), event.getTenantId());
        applicationEventPublisher.publishEvent(event);
    }

    @Override
    public void publishAndFlush(DomainEvent event) {
        log.debug("Publishing domain event (sync): {} (tenant: {})", event.getEventType(), event.getTenantId());
        applicationEventPublisher.publishEvent(event);
        // In Spring's synchronous dispatch, handlers execute inline.
        // For truly async handlers, this method's semantics change —
        // document accordingly when switching to async.
    }
}
