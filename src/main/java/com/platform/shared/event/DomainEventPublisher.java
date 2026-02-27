package com.platform.shared.event;

/**
 * Abstraction over event publishing. This interface decouples
 * domain/application services from the actual event transport.
 *
 * Current implementation: Spring's ApplicationEventPublisher (in-process).
 * Future: can be swapped to Kafka, RabbitMQ, or SNS without
 * changing any business code.
 *
 * Usage:
 * 
 * <pre>
 * eventPublisher.publish(new TenantCreatedEvent(tenantId, tenantName));
 * eventPublisher.publishAndFlush(new OrderPlacedEvent(orderId)); // waits for handlers
 * </pre>
 */
public interface DomainEventPublisher {

    /**
     * Publish an event asynchronously (fire-and-forget within the process).
     * Handlers run in the same transaction if @TransactionalEventListener
     * is NOT used, or after commit if it IS used.
     */
    void publish(DomainEvent event);

    /**
     * Publish an event and ensure all synchronous handlers complete
     * before returning. Use for events that must be processed
     * before the current operation continues.
     */
    void publishAndFlush(DomainEvent event);
}
