package com.platform.modules.billing.controller;

import com.platform.shared.base.ApiResponse;
import com.platform.shared.security.Roles;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/billing")
@RequiredArgsConstructor
@Tag(name = "Billing", description = "Subscription and payment management")
public class BillingController {

    @GetMapping("/plans")
    @Operation(summary = "List available subscription plans")
    public ApiResponse<Map<String, String>> getPlans() {
        // TODO: implement via BillingApplicationService
        return ApiResponse.ok(Map.of("status", "skeleton_ready"), "Billing module is ready for implementation");
    }

    @GetMapping("/subscription")
    @PreAuthorize(Roles.HAS_TENANT_OWNER)
    @Operation(summary = "Get current subscription")
    public ApiResponse<Map<String, String>> getSubscription() {
        // TODO: implement via BillingApplicationService
        return ApiResponse.ok(Map.of("status", "skeleton_ready"), "Subscription endpoint ready");
    }
}
