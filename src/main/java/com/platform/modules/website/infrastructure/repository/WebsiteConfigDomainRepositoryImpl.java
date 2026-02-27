package com.platform.modules.website.infrastructure.repository;

import com.platform.modules.website.domain.model.WebsiteConfig;
import com.platform.modules.website.domain.repository.WebsiteConfigDomainRepository;
import com.platform.modules.website.infrastructure.entity.WebsiteConfigEntity;
import com.platform.modules.website.infrastructure.mapper.WebsiteConfigEntityMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class WebsiteConfigDomainRepositoryImpl implements WebsiteConfigDomainRepository {

    private final WebsiteConfigJpaRepository jpaRepository;
    private final WebsiteConfigEntityMapper mapper;

    @Override
    public WebsiteConfig save(WebsiteConfig config) {
        WebsiteConfigEntity entity = mapper.toEntity(config);
        return mapper.toDomain(jpaRepository.save(entity));
    }

    @Override
    public Optional<WebsiteConfig> findByTenantId(UUID tenantId) {
        return jpaRepository.findByTenantId(tenantId).map(mapper::toDomain);
    }

    @Override
    public Optional<WebsiteConfig> findByCustomDomain(String domain) {
        return jpaRepository.findByCustomDomain(domain).map(mapper::toDomain);
    }
}
