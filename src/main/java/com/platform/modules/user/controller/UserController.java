package com.platform.modules.user.controller;

import com.platform.modules.user.application.UserApplicationService;
import com.platform.modules.user.dto.UserResponse;
import com.platform.shared.base.ApiResponse;
import com.platform.shared.security.Roles;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "User management within a tenant")
public class UserController {

    private final UserApplicationService userService;

    @GetMapping("/staff")
    @PreAuthorize(Roles.HAS_TENANT_OWNER)
    @Operation(summary = "List staff members")
    public ApiResponse<Page<UserResponse>> getStaff(Pageable pageable) {
        Page<UserResponse> page = userService.getStaffMembers(pageable);
        return ApiResponse.ok(page);
    }

    @GetMapping("/customers")
    @PreAuthorize(Roles.HAS_TENANT_STAFF)
    @Operation(summary = "List customers")
    public ApiResponse<Page<UserResponse>> getCustomers(Pageable pageable) {
        Page<UserResponse> page = userService.getCustomers(pageable);
        return ApiResponse.ok(page);
    }

    @GetMapping("/{id}")
    @PreAuthorize(Roles.HAS_TENANT_STAFF)
    @Operation(summary = "Get user by ID")
    public ApiResponse<UserResponse> getUser(@PathVariable UUID id) {
        return ApiResponse.ok(userService.getUser(id));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize(Roles.HAS_TENANT_OWNER)
    @Operation(summary = "Deactivate a user (soft delete)")
    public ApiResponse<Void> deactivateUser(@PathVariable UUID id) {
        userService.deactivateUser(id);
        return ApiResponse.ok(null, "User deactivated");
    }
}
