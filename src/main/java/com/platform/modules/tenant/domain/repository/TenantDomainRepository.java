package com.platform.modules.tenant.domain.repository;

import com.platform.modules.tenant.domain.model.Tenant;

import java.util.Optional;
import java.util.UUID;

/**
 * Domain repository interface for Tenant.
 * Infrastructure layer provides the JPA implementation.
 * Domain layer NEVER depends on JPA.
 */
public interface TenantDomainRepository {

    Tenant save(Tenant tenant);

    Optional<Tenant> findById(UUID id);

    Optional<Tenant> findBySubdomain(String subdomain);

    Optional<Tenant> findByCustomDomain(String domain);

    boolean existsBySubdomain(String subdomain);

    void deleteById(UUID id);
}
