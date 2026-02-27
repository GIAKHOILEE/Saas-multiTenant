package com.platform.modules.website.domain.model;

import java.util.Map;
import java.util.UUID;

/**
 * Website domain model representing a tenant's storefront configuration.
 * Each tenant has exactly one website/storefront.
 */
public record WebsiteConfig(
        UUID id,
        UUID tenantId,
        String storeName,
        String storeDescription,
        String logoUrl,
        String faviconUrl,
        String primaryColor,
        String secondaryColor,
        String customDomain,
        String theme,
        String currency,
        String timezone,
        String locale,
        boolean maintenanceMode,
        Map<String, Object> metaData) {
    public boolean isLive() {
        return !maintenanceMode;
    }

    public WebsiteConfig enableMaintenance() {
        return new WebsiteConfig(id, tenantId, storeName, storeDescription, logoUrl, faviconUrl,
                primaryColor, secondaryColor, customDomain, theme, currency, timezone, locale,
                true, metaData);
    }

    public WebsiteConfig disableMaintenance() {
        return new WebsiteConfig(id, tenantId, storeName, storeDescription, logoUrl, faviconUrl,
                primaryColor, secondaryColor, customDomain, theme, currency, timezone, locale,
                false, metaData);
    }
}
