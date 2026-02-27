package com.platform.shared.datasource;

import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Default shard resolver for the single-database architecture.
 * All tenants resolve to the same "default" shard.
 *
 * Replace with:
 * - HashBasedShardResolver for consistent hashing across N shards
 * - MapBasedShardResolver for explicit tenant → shard assignments
 */
@Component
public class SingleShardResolver implements ShardResolver {

    private static final String DEFAULT_SHARD = "default";

    @Override
    public String resolveShardKey(UUID tenantId) {
        return DEFAULT_SHARD;
    }

    @Override
    public String getDefaultShardKey() {
        return DEFAULT_SHARD;
    }
}
