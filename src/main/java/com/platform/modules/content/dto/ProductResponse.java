package com.platform.modules.content.dto;

import com.platform.modules.content.domain.model.ProductStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductResponse {
    private UUID id;
    private String name;
    private String slug;
    private String description;
    private BigDecimal price;
    private BigDecimal compareAtPrice;
    private String sku;
    private int stockQuantity;
    private boolean trackInventory;
    private ProductStatus status;
    private String category;
    private List<String> tags;
    private List<String> imageUrls;
    private Instant createdAt;
}
