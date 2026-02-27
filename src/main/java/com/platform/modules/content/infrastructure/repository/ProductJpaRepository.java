package com.platform.modules.content.infrastructure.repository;

import com.platform.modules.content.domain.model.ProductStatus;
import com.platform.modules.content.infrastructure.entity.ProductEntity;
import com.platform.shared.tenant.TenantSafe;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProductJpaRepository extends JpaRepository<ProductEntity, UUID> {

    @TenantSafe("Filters by tenantId + soft delete via method name")
    Page<ProductEntity> findByTenantIdAndDeletedAtIsNull(UUID tenantId, Pageable pageable);

    @TenantSafe("Filters by tenantId + status + soft delete via method name")
    Page<ProductEntity> findByTenantIdAndStatusAndDeletedAtIsNull(UUID tenantId, ProductStatus status,
            Pageable pageable);

    @TenantSafe("Filters by tenantId + slug + soft delete via method name")
    Optional<ProductEntity> findByTenantIdAndSlugAndDeletedAtIsNull(UUID tenantId, String slug);

    @TenantSafe("Filters by tenantId + slug via method name")
    boolean existsByTenantIdAndSlug(UUID tenantId, String slug);

    @TenantSafe("Filters by tenantId + soft delete via method name")
    long countByTenantIdAndDeletedAtIsNull(UUID tenantId);
}
