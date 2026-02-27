package com.platform.modules.website.domain.service;

import com.platform.modules.website.domain.model.WebsiteConfig;
import com.platform.modules.website.domain.repository.WebsiteConfigDomainRepository;
import com.platform.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WebsiteDomainService {

    private final WebsiteConfigDomainRepository repository;

    public WebsiteConfig getByTenantId(UUID tenantId) {
        return repository.findByTenantId(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("WebsiteConfig", "tenantId: " + tenantId));
    }

    public WebsiteConfig save(WebsiteConfig config) {
        return repository.save(config);
    }

    public WebsiteConfig toggleMaintenance(UUID tenantId, boolean enable) {
        WebsiteConfig config = getByTenantId(tenantId);
        return repository.save(enable ? config.enableMaintenance() : config.disableMaintenance());
    }
}
