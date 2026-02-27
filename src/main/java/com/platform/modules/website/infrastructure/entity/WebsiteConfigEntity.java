package com.platform.modules.website.infrastructure.entity;

import com.platform.shared.base.BaseTenantEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "website_configs", indexes = {
        @Index(name = "idx_website_tenant", columnList = "tenant_id", unique = true),
        @Index(name = "idx_website_custom_domain", columnList = "custom_domain")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WebsiteConfigEntity extends BaseTenantEntity {

    @Column(name = "store_name", nullable = false, length = 100)
    private String storeName;

    @Column(name = "store_description", length = 500)
    private String storeDescription;

    @Column(name = "logo_url")
    private String logoUrl;

    @Column(name = "favicon_url")
    private String faviconUrl;

    @Column(name = "primary_color", length = 7)
    private String primaryColor;

    @Column(name = "secondary_color", length = 7)
    private String secondaryColor;

    @Column(name = "custom_domain")
    private String customDomain;

    @Column(name = "theme", length = 50)
    @Builder.Default
    private String theme = "default";

    @Column(name = "currency", length = 3)
    @Builder.Default
    private String currency = "USD";

    @Column(name = "timezone", length = 50)
    @Builder.Default
    private String timezone = "UTC";

    @Column(name = "locale", length = 10)
    @Builder.Default
    private String locale = "en-US";

    @Column(name = "maintenance_mode")
    @Builder.Default
    private boolean maintenanceMode = false;

    @Column(name = "meta_data", columnDefinition = "jsonb")
    private String metaData;
}
