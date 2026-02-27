package com.platform.modules.content.infrastructure.entity;

import com.platform.modules.content.domain.model.ProductStatus;
import com.platform.shared.base.BaseTenantEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "products", indexes = {
        @Index(name = "idx_products_tenant_slug", columnList = "tenant_id, slug", unique = true),
        @Index(name = "idx_products_tenant_status", columnList = "tenant_id, status"),
        @Index(name = "idx_products_tenant_category", columnList = "tenant_id, category"),
        @Index(name = "idx_products_tenant_sku", columnList = "tenant_id, sku")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductEntity extends BaseTenantEntity {

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "slug", nullable = false, length = 150)
    private String slug;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "price", nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "compare_at_price", precision = 10, scale = 2)
    private BigDecimal compareAtPrice;

    @Column(name = "sku", length = 50)
    private String sku;

    @Column(name = "stock_quantity")
    @Builder.Default
    private int stockQuantity = 0;

    @Column(name = "track_inventory")
    @Builder.Default
    private boolean trackInventory = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private ProductStatus status = ProductStatus.DRAFT;

    @Column(name = "category", length = 100)
    private String category;

    @Column(name = "tags", columnDefinition = "jsonb")
    private String tags;

    @Column(name = "image_urls", columnDefinition = "jsonb")
    private String imageUrls;
}
