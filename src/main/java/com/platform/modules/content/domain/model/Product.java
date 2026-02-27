package com.platform.modules.content.domain.model;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Product domain model for the tenant's catalog.
 */
public record Product(
        UUID id,
        UUID tenantId,
        String name,
        String slug,
        String description,
        BigDecimal price,
        BigDecimal compareAtPrice,
        String sku,
        int stockQuantity,
        boolean trackInventory,
        ProductStatus status,
        String category,
        List<String> tags,
        List<String> imageUrls) {
    public boolean isAvailable() {
        return status == ProductStatus.ACTIVE && (!trackInventory || stockQuantity > 0);
    }

    public boolean isOnSale() {
        return compareAtPrice != null && compareAtPrice.compareTo(price) > 0;
    }

    public BigDecimal getSavingsAmount() {
        if (!isOnSale())
            return BigDecimal.ZERO;
        return compareAtPrice.subtract(price);
    }
}
