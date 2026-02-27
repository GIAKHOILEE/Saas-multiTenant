package com.platform.modules.website.domain.repository;

import com.platform.modules.website.domain.model.WebsiteConfig;

import java.util.Optional;
import java.util.UUID;

public interface WebsiteConfigDomainRepository {

    WebsiteConfig save(WebsiteConfig config);

    Optional<WebsiteConfig> findByTenantId(UUID tenantId);

    Optional<WebsiteConfig> findByCustomDomain(String domain);
}
