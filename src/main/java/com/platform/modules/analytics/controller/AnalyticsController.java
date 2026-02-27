package com.platform.modules.analytics.controller;

import com.platform.modules.analytics.application.AnalyticsApplicationService;
import com.platform.modules.analytics.dto.DashboardStats;
import com.platform.shared.base.ApiResponse;
import com.platform.shared.quota.QuotaGuard;
import com.platform.shared.quota.QuotaResource;
import com.platform.shared.security.Roles;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/analytics")
@RequiredArgsConstructor
@Tag(name = "Analytics", description = "Business analytics and dashboard")
public class AnalyticsController {

    private final AnalyticsApplicationService analyticsService;

    @GetMapping("/dashboard")
    @PreAuthorize(Roles.HAS_TENANT_STAFF)
    @QuotaGuard(resource = QuotaResource.ANALYTICS)
    @Operation(summary = "Get dashboard statistics")
    public ApiResponse<DashboardStats> getDashboard() {
        return ApiResponse.ok(analyticsService.getDashboardStats());
    }
}
