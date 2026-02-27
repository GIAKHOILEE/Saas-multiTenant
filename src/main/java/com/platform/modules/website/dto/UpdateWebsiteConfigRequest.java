package com.platform.modules.website.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateWebsiteConfigRequest {

    @NotBlank(message = "Store name is required")
    @Size(max = 100)
    private String storeName;

    @Size(max = 500)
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
}
