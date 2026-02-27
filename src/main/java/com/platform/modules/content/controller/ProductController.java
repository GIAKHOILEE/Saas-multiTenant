package com.platform.modules.content.controller;

import com.platform.modules.content.application.ContentApplicationService;
import com.platform.modules.content.domain.model.ProductStatus;
import com.platform.modules.content.dto.CreateProductRequest;
import com.platform.modules.content.dto.ProductResponse;
import com.platform.shared.base.ApiResponse;
import com.platform.shared.quota.QuotaGuard;
import com.platform.shared.quota.QuotaResource;
import com.platform.shared.security.Roles;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
@Tag(name = "Products", description = "Product catalog management")
public class ProductController {

    private final ContentApplicationService contentService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize(Roles.HAS_TENANT_STAFF)
    @QuotaGuard(resource = QuotaResource.PRODUCTS)
    @Operation(summary = "Create a new product")
    public ApiResponse<ProductResponse> createProduct(@Valid @RequestBody CreateProductRequest request) {
        return ApiResponse.ok(contentService.createProduct(request), "Product created");
    }

    @GetMapping
    @Operation(summary = "List products with optional status filter")
    public ApiResponse<Page<ProductResponse>> listProducts(
            @RequestParam(required = false) ProductStatus status,
            Pageable pageable) {
        return ApiResponse.ok(contentService.listProducts(status, pageable));
    }

    @GetMapping("/by-slug/{slug}")
    @Operation(summary = "Get product by slug")
    public ApiResponse<ProductResponse> getBySlug(@PathVariable String slug) {
        return ApiResponse.ok(contentService.getProductBySlug(slug));
    }
}
