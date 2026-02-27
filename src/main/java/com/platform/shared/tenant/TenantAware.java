package com.platform.shared.tenant;

import java.util.UUID;

/**
 * Interface that all tenant-scoped entities must implement.
 * Used by TenantEntityListener to auto-inject and validate tenant_id.
 */
public interface TenantAware {

    UUID getTenantId();

    void setTenantId(UUID tenantId);
}
