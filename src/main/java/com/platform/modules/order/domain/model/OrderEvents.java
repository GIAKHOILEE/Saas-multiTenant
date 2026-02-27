package com.platform.modules.order.domain.model;

import com.platform.shared.event.DomainEvent;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Concrete domain events for the Order module.
 */
public final class OrderEvents {

    private OrderEvents() {
    }

    @Getter
    public static class OrderPlaced extends DomainEvent {
        private final UUID orderId;
        private final String orderNumber;
        private final UUID customerId;
        private final BigDecimal totalAmount;

        public OrderPlaced(UUID tenantId, UUID orderId, String orderNumber, UUID customerId, BigDecimal totalAmount) {
            super(tenantId);
            this.orderId = orderId;
            this.orderNumber = orderNumber;
            this.customerId = customerId;
            this.totalAmount = totalAmount;
        }
    }

    @Getter
    public static class OrderStatusChanged extends DomainEvent {
        private final UUID orderId;
        private final String orderNumber;
        private final OrderStatus oldStatus;
        private final OrderStatus newStatus;

        public OrderStatusChanged(UUID tenantId, UUID orderId, String orderNumber,
                OrderStatus oldStatus, OrderStatus newStatus) {
            super(tenantId);
            this.orderId = orderId;
            this.orderNumber = orderNumber;
            this.oldStatus = oldStatus;
            this.newStatus = newStatus;
        }
    }

    @Getter
    public static class OrderCancelled extends DomainEvent {
        private final UUID orderId;
        private final String orderNumber;
        private final String reason;

        public OrderCancelled(UUID tenantId, UUID orderId, String orderNumber, String reason) {
            super(tenantId);
            this.orderId = orderId;
            this.orderNumber = orderNumber;
            this.reason = reason;
        }
    }
}
