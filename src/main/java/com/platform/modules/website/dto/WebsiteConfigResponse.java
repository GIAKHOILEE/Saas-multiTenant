package com.platform.modules.website.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WebsiteConfigResponse {
    private UUID id;
    private String storeName;
    private String storeDescription;
    private String logoUrl;
    private String faviconUrl;
    private String primaryColor;
    private String secondaryColor;
    private String customDomain;
    private String theme;
    private String currency;
    private String timezone;
    private String locale;
    private boolean maintenanceMode;
}
