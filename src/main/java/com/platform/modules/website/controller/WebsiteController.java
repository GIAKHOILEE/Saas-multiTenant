package com.platform.modules.website.controller;

import com.platform.modules.website.application.WebsiteApplicationService;
import com.platform.modules.website.dto.WebsiteConfigResponse;
import com.platform.shared.base.ApiResponse;
import com.platform.shared.security.Roles;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/website")
@RequiredArgsConstructor
@Tag(name = "Website", description = "Storefront configuration")
public class WebsiteController {

    private final WebsiteApplicationService websiteService;

    @GetMapping("/config")
    @Operation(summary = "Get current tenant's website configuration")
    public ApiResponse<WebsiteConfigResponse> getConfig() {
        return ApiResponse.ok(websiteService.getWebsiteConfig());
    }

    @PostMapping("/maintenance")
    @PreAuthorize(Roles.HAS_TENANT_OWNER)
    @Operation(summary = "Toggle maintenance mode")
    public ApiResponse<WebsiteConfigResponse> toggleMaintenance(@RequestParam boolean enable) {
        return ApiResponse.ok(websiteService.toggleMaintenance(enable));
    }
}
