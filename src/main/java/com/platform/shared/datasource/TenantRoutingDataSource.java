package com.platform.shared.datasource;

import com.platform.shared.tenant.TenantContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource;
import org.springframework.lang.Nullable;

import java.util.UUID;

/**
 * Spring's AbstractRoutingDataSource implementation that routes
 * connections based on the current tenant context.
 *
 * In single-database mode, this always resolves to the default DataSource.
 * When sharding is enabled, it uses ShardResolver to determine the target.
 *
 * To activate sharding:
 * 1. Configure multiple DataSources in DataSourceConfig
 * 2. Replace SingleShardResolver with HashBasedShardResolver or
 * MapBasedShardResolver
 * 3. Set the target DataSources map on this routing DataSource
 *
 * This class is NOT used by default — it's provided as the migration path.
 * To activate it, register it as the primary DataSource bean.
 */
@Slf4j
@RequiredArgsConstructor
public class TenantRoutingDataSource extends AbstractRoutingDataSource {

    private final ShardResolver shardResolver;

    @Override
    @Nullable
    protected Object determineCurrentLookupKey() {
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            return shardResolver.getDefaultShardKey();
        }
        String shardKey = shardResolver.resolveShardKey(tenantId);
        log.trace("Routing tenant {} to shard: {}", tenantId, shardKey);
        return shardKey;
    }
}
