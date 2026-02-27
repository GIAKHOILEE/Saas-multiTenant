package com.platform.modules.tenant.infrastructure.repository;

import com.platform.modules.tenant.infrastructure.entity.TenantEntity;
import com.platform.shared.tenant.TenantBypassJustification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
@TenantBypassJustification("Operates on the tenants table itself. Used by platform admin and TenantInterceptor for subdomain/domain resolution.")
public interface TenantJpaRepository extends JpaRepository<TenantEntity, UUID> {

    Optional<TenantEntity> findBySubdomain(String subdomain);

    Optional<TenantEntity> findByCustomDomain(String customDomain);

    boolean existsBySubdomain(String subdomain);

    Optional<TenantEntity> findBySubdomainAndDeletedAtIsNull(String subdomain);
}
