package com.platform.modules.website.application;

import com.platform.modules.website.domain.model.WebsiteConfig;
import com.platform.modules.website.domain.service.WebsiteDomainService;
import com.platform.modules.website.dto.WebsiteConfigResponse;
import com.platform.shared.tenant.TenantContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class WebsiteApplicationService {

    private final WebsiteDomainService websiteDomainService;

    @Transactional(readOnly = true)
    @Cacheable(value = "websiteConfig", key = "#root.target.currentTenantId()")
    public WebsiteConfigResponse getWebsiteConfig() {
        UUID tenantId = TenantContext.requireTenantId();
        return toResponse(websiteDomainService.getByTenantId(tenantId));
    }

    @Transactional
    @CacheEvict(value = "websiteConfig", key = "#root.target.currentTenantId()")
    public WebsiteConfigResponse toggleMaintenance(boolean enable) {
        UUID tenantId = TenantContext.requireTenantId();
        log.info("Toggling maintenance mode for tenant {}: {}", tenantId, enable);
        return toResponse(websiteDomainService.toggleMaintenance(tenantId, enable));
    }

    public UUID currentTenantId() {
        return TenantContext.requireTenantId();
    }

    private WebsiteConfigResponse toResponse(WebsiteConfig config) {
        return WebsiteConfigResponse.builder()
                .id(config.id())
                .storeName(config.storeName())
                .storeDescription(config.storeDescription())
                .logoUrl(config.logoUrl())
                .faviconUrl(config.faviconUrl())
                .primaryColor(config.primaryColor())
                .secondaryColor(config.secondaryColor())
                .customDomain(config.customDomain())
                .theme(config.theme())
                .currency(config.currency())
                .timezone(config.timezone())
                .locale(config.locale())
                .maintenanceMode(config.maintenanceMode())
                .build();
    }
}
