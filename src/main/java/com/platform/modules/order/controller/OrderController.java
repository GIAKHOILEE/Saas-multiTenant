package com.platform.modules.order.controller;

import com.platform.shared.base.ApiResponse;
import com.platform.shared.security.Roles;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@Tag(name = "Orders", description = "Order management")
public class OrderController {

    @GetMapping
    @PreAuthorize(Roles.HAS_TENANT_STAFF)
    @Operation(summary = "List all orders for the tenant")
    public ApiResponse<Map<String, String>> listOrders() {
        // TODO: implement via OrderApplicationService
        return ApiResponse.ok(Map.of("status", "skeleton_ready"), "Order listing endpoint ready");
    }

    @GetMapping("/{orderNumber}")
    @PreAuthorize(Roles.HAS_ANY_TENANT_ROLE)
    @Operation(summary = "Get order by order number")
    public ApiResponse<Map<String, String>> getOrder(@PathVariable String orderNumber) {
        // TODO: implement via OrderApplicationService
        return ApiResponse.ok(Map.of("orderNumber", orderNumber, "status", "skeleton_ready"));
    }

    @PostMapping("/{orderNumber}/status")
    @PreAuthorize(Roles.HAS_TENANT_STAFF)
    @Operation(summary = "Update order status")
    public ApiResponse<Map<String, String>> updateStatus(
            @PathVariable String orderNumber,
            @RequestParam String status) {
        // TODO: implement via OrderApplicationService
        return ApiResponse.ok(Map.of("orderNumber", orderNumber, "newStatus", status));
    }
}
