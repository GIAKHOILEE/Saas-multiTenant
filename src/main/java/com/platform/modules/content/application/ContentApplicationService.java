package com.platform.modules.content.application;

import com.platform.modules.content.domain.model.ProductEvents;
import com.platform.modules.content.domain.model.ProductStatus;
import com.platform.modules.content.dto.CreateProductRequest;
import com.platform.modules.content.dto.ProductResponse;
import com.platform.modules.content.infrastructure.entity.ProductEntity;
import com.platform.modules.content.infrastructure.repository.ProductJpaRepository;
import com.platform.shared.event.DomainEventPublisher;
import com.platform.shared.exception.BusinessException;
import com.platform.shared.exception.ResourceNotFoundException;
import com.platform.shared.tenant.TenantContext;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ContentApplicationService {

    private final ProductJpaRepository productRepository;
    private final ObjectMapper objectMapper;
    private final DomainEventPublisher eventPublisher;

    @Transactional
    public ProductResponse createProduct(CreateProductRequest request) {
        UUID tenantId = TenantContext.requireTenantId();
        String slug = generateSlug(request.getName());

        if (productRepository.existsByTenantIdAndSlug(tenantId, slug)) {
            throw new BusinessException("SLUG_EXISTS", "A product with this name already exists");
        }

        ProductEntity entity = ProductEntity.builder()
                .name(request.getName())
                .slug(slug)
                .description(request.getDescription())
                .price(request.getPrice())
                .compareAtPrice(request.getCompareAtPrice())
                .sku(request.getSku())
                .stockQuantity(request.getStockQuantity())
                .trackInventory(request.isTrackInventory())
                .status(ProductStatus.DRAFT)
                .category(request.getCategory())
                .tags(toJson(request.getTags()))
                .imageUrls(toJson(request.getImageUrls()))
                .build();
        entity.setTenantId(tenantId);

        ProductEntity saved = productRepository.save(entity);
        log.info("Product created: {} (tenant: {})", saved.getName(), tenantId);

        // Publish domain event
        eventPublisher.publish(new ProductEvents.ProductCreated(
                tenantId, saved.getId(), saved.getName(), saved.getSlug(), saved.getPrice()));

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> listProducts(ProductStatus status, Pageable pageable) {
        UUID tenantId = TenantContext.requireTenantId();
        Page<ProductEntity> page;
        if (status != null) {
            page = productRepository.findByTenantIdAndStatusAndDeletedAtIsNull(tenantId, status, pageable);
        } else {
            page = productRepository.findByTenantIdAndDeletedAtIsNull(tenantId, pageable);
        }
        return page.map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public ProductResponse getProductBySlug(String slug) {
        UUID tenantId = TenantContext.requireTenantId();
        ProductEntity entity = productRepository.findByTenantIdAndSlugAndDeletedAtIsNull(tenantId, slug)
                .orElseThrow(() -> new ResourceNotFoundException("Product", slug));
        return toResponse(entity);
    }

    private ProductResponse toResponse(ProductEntity entity) {
        return ProductResponse.builder()
                .id(entity.getId())
                .name(entity.getName())
                .slug(entity.getSlug())
                .description(entity.getDescription())
                .price(entity.getPrice())
                .compareAtPrice(entity.getCompareAtPrice())
                .sku(entity.getSku())
                .stockQuantity(entity.getStockQuantity())
                .trackInventory(entity.isTrackInventory())
                .status(entity.getStatus())
                .category(entity.getCategory())
                .tags(fromJson(entity.getTags()))
                .imageUrls(fromJson(entity.getImageUrls()))
                .createdAt(entity.getCreatedAt())
                .build();
    }

    private String generateSlug(String name) {
        return name.toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-")
                .replaceAll("^-|-$", "");
    }

    private String toJson(List<String> list) {
        if (list == null)
            return null;
        try {
            return objectMapper.writeValueAsString(list);
        } catch (JsonProcessingException e) {
            return "[]";
        }
    }

    @SuppressWarnings("unchecked")
    private List<String> fromJson(String json) {
        if (json == null)
            return Collections.emptyList();
        try {
            return objectMapper.readValue(json, List.class);
        } catch (JsonProcessingException e) {
            return Collections.emptyList();
        }
    }
}
