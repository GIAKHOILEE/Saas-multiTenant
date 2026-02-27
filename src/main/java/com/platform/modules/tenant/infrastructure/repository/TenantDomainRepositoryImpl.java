package com.platform.modules.tenant.infrastructure.repository;

import com.platform.modules.tenant.domain.model.Tenant;
import com.platform.modules.tenant.domain.repository.TenantDomainRepository;
import com.platform.modules.tenant.infrastructure.entity.TenantEntity;
import com.platform.modules.tenant.infrastructure.mapper.TenantEntityMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Infrastructure implementation of TenantDomainRepository.
 * Bridges between domain model and JPA entity using MapStruct mapper.
 */
@Repository
@RequiredArgsConstructor
public class TenantDomainRepositoryImpl implements TenantDomainRepository {

    private final TenantJpaRepository jpaRepository;
    private final TenantEntityMapper mapper;

    @Override
    public Tenant save(Tenant tenant) {
        TenantEntity entity = mapper.toEntity(tenant);
        TenantEntity saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Tenant> findById(UUID id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<Tenant> findBySubdomain(String subdomain) {
        return jpaRepository.findBySubdomainAndDeletedAtIsNull(subdomain).map(mapper::toDomain);
    }

    @Override
    public Optional<Tenant> findByCustomDomain(String domain) {
        return jpaRepository.findByCustomDomain(domain).map(mapper::toDomain);
    }

    @Override
    public boolean existsBySubdomain(String subdomain) {
        return jpaRepository.existsBySubdomain(subdomain);
    }

    @Override
    public void deleteById(UUID id) {
        jpaRepository.findById(id).ifPresent(entity -> {
            entity.softDelete();
            jpaRepository.save(entity);
        });
    }
}
