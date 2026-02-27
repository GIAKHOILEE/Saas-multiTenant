package com.platform.shared.tenant;

import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import lombok.extern.slf4j.Slf4j;

import java.util.UUID;

/**
 * JPA entity listener that automatically injects tenant_id
 * on persist and validates tenant_id on update.
 *
 * This ensures that entities ALWAYS have the correct tenant_id
 * and prevents cross-tenant data corruption.
 */
@Slf4j
public class TenantEntityListener {

    @PrePersist
    public void prePersist(Object entity) {
        if (entity instanceof TenantAware tenantAware) {
            UUID currentTenant = TenantContext.getTenantId();
            if (currentTenant == null) {
                throw new IllegalStateException(
                        "Cannot persist tenant-scoped entity without tenant context: "
                                + entity.getClass().getSimpleName());
            }
            if (tenantAware.getTenantId() == null) {
                tenantAware.setTenantId(currentTenant);
                log.debug("Auto-injected tenant_id {} into {}", currentTenant, entity.getClass().getSimpleName());
            }
        }
    }

    @PreUpdate
    public void preUpdate(Object entity) {
        if (entity instanceof TenantAware tenantAware) {
            UUID currentTenant = TenantContext.getTenantId();
            if (currentTenant != null && tenantAware.getTenantId() != null
                    && !currentTenant.equals(tenantAware.getTenantId())) {
                throw new SecurityException(
                        "Attempted cross-tenant modification! Entity tenant: " + tenantAware.getTenantId()
                                + ", Current tenant: " + currentTenant);
            }
        }
    }
}
