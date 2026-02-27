package com.platform.modules.content.domain.model;

import com.platform.shared.event.DomainEvent;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Concrete domain events for the Content (product) module.
 */
public final class ProductEvents {

    private ProductEvents() {
    }

    @Getter
    public static class ProductCreated extends DomainEvent {
        private final UUID productId;
        private final String productName;
        private final String slug;
        private final BigDecimal price;

        public ProductCreated(UUID tenantId, UUID productId, String productName, String slug, BigDecimal price) {
            super(tenantId);
            this.productId = productId;
            this.productName = productName;
            this.slug = slug;
            this.price = price;
        }
    }

    @Getter
    public static class ProductPublished extends DomainEvent {
        private final UUID productId;
        private final String productName;

        public ProductPublished(UUID tenantId, UUID productId, String productName) {
            super(tenantId);
            this.productId = productId;
            this.productName = productName;
        }
    }

    @Getter
    public static class ProductArchived extends DomainEvent {
        private final UUID productId;

        public ProductArchived(UUID tenantId, UUID productId) {
            super(tenantId);
            this.productId = productId;
        }
    }
}
