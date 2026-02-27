package com.platform.shared.datasource;

import java.util.UUID;

/**
 * Resolves a tenant ID to a shard key.
 * The shard key determines which database/DataSource handles the tenant's data.
 *
 * Strategies:
 * - SINGLE: all tenants → same shard key (current default)
 * - HASH: tenantId hash → shard bucket (e.g., shard-0, shard-1, ...)
 * - MAP: explicit tenant → shard mapping (for VIP/enterprise tenants)
 */
public interface ShardResolver {

    /**
     * Resolve a tenant to its shard key.
     *
     * @param tenantId the tenant UUID
     * @return the shard key string
     */
    String resolveShardKey(UUID tenantId);

    /**
     * Returns the default shard key when no tenant context is available.
     */
    String getDefaultShardKey();
}
