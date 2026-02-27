package com.platform.modules.content.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateProductRequest {

    @NotBlank(message = "Product name is required")
    @Size(max = 200)
    private String name;

    @Size(max = 5000)
    private String description;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.0", inclusive = true)
    private BigDecimal price;

    private BigDecimal compareAtPrice;

    @Size(max = 50)
    private String sku;

    @Min(0)
    private int stockQuantity;

    private boolean trackInventory;

    @Size(max = 100)
    private String category;

    private List<String> tags;
    private List<String> imageUrls;
}
