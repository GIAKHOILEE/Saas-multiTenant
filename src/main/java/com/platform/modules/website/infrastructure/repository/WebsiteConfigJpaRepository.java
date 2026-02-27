package com.platform.modules.website.infrastructure.repository;

import com.platform.modules.website.infrastructure.entity.WebsiteConfigEntity;
import com.platform.shared.tenant.TenantBypassJustification;
import com.platform.shared.tenant.TenantSafe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface WebsiteConfigJpaRepository extends JpaRepository<WebsiteConfigEntity, UUID> {

    @TenantSafe("Filters by tenantId via method name convention")
    Optional<WebsiteConfigEntity> findByTenantId(UUID tenantId);

    @TenantBypassJustification("Used by TenantInterceptor for custom domain resolution before tenant context is established.")
    Optional<WebsiteConfigEntity> findByCustomDomain(String customDomain);
}
