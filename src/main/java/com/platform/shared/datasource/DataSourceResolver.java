package com.platform.shared.datasource;

import javax.sql.DataSource;

/**
 * Abstraction for shard-aware DataSource resolution.
 * In the current modular monolith, all tenants share a single database.
 * When scaling to dedicated databases per tenant or sharding by tenant group,
 * implement this interface to route connections dynamically.
 *
 * Resolution flow:
 * 
 * <pre>
 *   Request → TenantContext.getTenantId()
 *           → ShardResolver.resolveShardKey(tenantId)
 *           → DataSourceResolver.resolve(shardKey)
 *           → javax.sql.DataSource
 * </pre>
 *
 * Migration path:
 * 1. Phase 1 (current): SingleDataSourceResolver returns the same DataSource
 * for all tenants
 * 2. Phase 2: ShardedDataSourceResolver routes VIP tenants to dedicated
 * databases
 * 3. Phase 3: Full sharding with consistent hashing on tenantId
 */
public interface DataSourceResolver {

    /**
     * Resolve the DataSource for the given shard key.
     *
     * @param shardKey the shard identifier (could be tenantId, shard name, etc.)
     * @return the DataSource to use for this shard
     */
    DataSource resolve(String shardKey);

    /**
     * Returns the default DataSource (used when no shard context is available).
     */
    DataSource getDefault();

    /**
     * Check if a specific shard exists and is available.
     */
    boolean isShardAvailable(String shardKey);
}
