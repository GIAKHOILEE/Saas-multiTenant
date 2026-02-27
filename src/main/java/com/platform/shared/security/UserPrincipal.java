package com.platform.shared.security;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Represents the authenticated user's security context.
 * Extracted from JWT token on every request.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserPrincipal {

    private UUID userId;
    private UUID tenantId;
    private String email;
    private String role;

    public boolean isPlatformAdmin() {
        return Roles.PLATFORM_ADMIN.equals(role);
    }

    public boolean isTenantOwner() {
        return Roles.TENANT_OWNER.equals(role);
    }

    public boolean isTenantStaff() {
        return Roles.TENANT_STAFF.equals(role);
    }

    public boolean isCustomer() {
        return Roles.CUSTOMER.equals(role);
    }

    public boolean belongsToTenant(UUID targetTenantId) {
        return tenantId != null && tenantId.equals(targetTenantId);
    }
}
