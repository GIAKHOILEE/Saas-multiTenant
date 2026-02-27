package com.platform.shared.security;

import com.platform.shared.tenant.TenantContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.PermissionEvaluator;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.util.UUID;

/**
 * Custom permission evaluator for tenant-level authorization.
 * Used with @PreAuthorize("hasPermission(...)") annotations.
 *
 * Ensures that a user can only access resources within their own tenant,
 * unless they are a PLATFORM_ADMIN.
 */
@Slf4j
@Component
public class TenantPermissionEvaluator implements PermissionEvaluator {

    @Override
    public boolean hasPermission(Authentication authentication, Object targetDomainObject, Object permission) {
        if (authentication == null || !(authentication.getPrincipal() instanceof UserPrincipal principal)) {
            return false;
        }

        // Platform admins have access to everything
        if (principal.isPlatformAdmin()) {
            return true;
        }

        // Validate tenant context
        UUID currentTenant = TenantContext.getTenantId();
        if (currentTenant == null || !currentTenant.equals(principal.getTenantId())) {
            log.warn("Tenant mismatch: context={}, principal={}", currentTenant, principal.getTenantId());
            return false;
        }

        String perm = permission.toString();

        return switch (perm) {
            case "MANAGE_TENANT" -> principal.isTenantOwner();
            case "MANAGE_STAFF" -> principal.isTenantOwner();
            case "VIEW_ANALYTICS" -> principal.isTenantOwner() || principal.isTenantStaff();
            case "MANAGE_PRODUCTS" -> principal.isTenantOwner() || principal.isTenantStaff();
            case "MANAGE_ORDERS" -> principal.isTenantOwner() || principal.isTenantStaff();
            case "VIEW_ORDERS" -> true; // any authenticated tenant user
            case "PLACE_ORDER" -> principal.isCustomer();
            default -> false;
        };
    }

    @Override
    public boolean hasPermission(Authentication authentication, Serializable targetId,
            String targetType, Object permission) {
        return hasPermission(authentication, targetType, permission);
    }
}
