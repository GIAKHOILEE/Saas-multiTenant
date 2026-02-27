package com.platform.modules.tenant.domain.model;

import java.util.UUID;

/**
 * Tenant domain model - pure business logic, no JPA dependencies.
 */
public record Tenant(
        UUID id,
        String name,
        String subdomain,
        String customDomain,
        String ownerEmail,
        TenantStatus status,
        TenantPlan plan) {
    public boolean isActive() {
        return status == TenantStatus.ACTIVE;
    }

    public boolean isSuspended() {
        return status == TenantStatus.SUSPENDED;
    }

    public Tenant activate() {
        return new Tenant(id, name, subdomain, customDomain, ownerEmail, TenantStatus.ACTIVE, plan);
    }

    public Tenant suspend() {
        return new Tenant(id, name, subdomain, customDomain, ownerEmail, TenantStatus.SUSPENDED, plan);
    }

    public Tenant changePlan(TenantPlan newPlan) {
        return new Tenant(id, name, subdomain, customDomain, ownerEmail, status, newPlan);
    }
}
