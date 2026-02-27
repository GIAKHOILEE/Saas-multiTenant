package com.platform.modules.tenant.controller;

import com.platform.modules.tenant.application.TenantApplicationService;
import com.platform.modules.tenant.domain.model.TenantPlan;
import com.platform.modules.tenant.dto.CreateTenantRequest;
import com.platform.modules.tenant.dto.TenantResponse;
import com.platform.shared.base.ApiResponse;
import com.platform.shared.security.Roles;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/platform/tenants")
@RequiredArgsConstructor
@Tag(name = "Platform - Tenants", description = "Tenant management (Platform Admin only)")
public class TenantController {

    private final TenantApplicationService tenantService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize(Roles.HAS_PLATFORM_ADMIN)
    @Operation(summary = "Create a new tenant")
    public ApiResponse<TenantResponse> createTenant(@Valid @RequestBody CreateTenantRequest request) {
        return ApiResponse.ok(tenantService.createTenant(request), "Tenant created successfully");
    }

    @GetMapping("/{id}")
    @PreAuthorize(Roles.HAS_PLATFORM_ADMIN)
    @Operation(summary = "Get tenant by ID")
    public ApiResponse<TenantResponse> getTenant(@PathVariable UUID id) {
        return ApiResponse.ok(tenantService.getTenant(id));
    }

    @PostMapping("/{id}/suspend")
    @PreAuthorize(Roles.HAS_PLATFORM_ADMIN)
    @Operation(summary = "Suspend a tenant")
    public ApiResponse<TenantResponse> suspendTenant(@PathVariable UUID id) {
        return ApiResponse.ok(tenantService.suspendTenant(id), "Tenant suspended");
    }

    @PostMapping("/{id}/activate")
    @PreAuthorize(Roles.HAS_PLATFORM_ADMIN)
    @Operation(summary = "Activate a tenant")
    public ApiResponse<TenantResponse> activateTenant(@PathVariable UUID id) {
        return ApiResponse.ok(tenantService.activateTenant(id), "Tenant activated");
    }

    @PatchMapping("/{id}/plan")
    @PreAuthorize(Roles.HAS_PLATFORM_ADMIN)
    @Operation(summary = "Change tenant plan")
    public ApiResponse<TenantResponse> changePlan(@PathVariable UUID id, @RequestParam TenantPlan plan) {
        return ApiResponse.ok(tenantService.changePlan(id, plan), "Plan updated");
    }
}
