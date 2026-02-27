package com.platform.shared.datasource;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;

/**
 * Default DataSource resolver for the single-database architecture.
 * Returns the same DataSource for all tenants.
 *
 * Replace with ShardedDataSourceResolver when migrating to
 * per-tenant or partitioned databases.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SingleDataSourceResolver implements DataSourceResolver {

    private final DataSource dataSource;

    @Override
    public DataSource resolve(String shardKey) {
        // In single-DB mode, all shard keys resolve to the same DataSource
        log.trace("Resolving DataSource for shard: {} → default (single-db mode)", shardKey);
        return dataSource;
    }

    @Override
    public DataSource getDefault() {
        return dataSource;
    }

    @Override
    public boolean isShardAvailable(String shardKey) {
        return true; // single DB is always available if the DataSource is configured
    }
}
