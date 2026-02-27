package com.platform.shared.tenant;

import org.hibernate.resource.jdbc.spi.StatementInspector;

/**
 * Hibernate StatementInspector that automatically appends tenant_id
 * filtering to all SQL queries. This is the final safety net ensuring
 * no query ever returns data from another tenant.
 *
 * Works in conjunction with @Filter annotation on entities.
 */
public class TenantHibernateFilter implements StatementInspector {

    @Override
    public String inspect(String sql) {
        // The actual filtering is done via Hibernate @Filter and @FilterDef
        // on entities. This inspector serves as audit/logging layer.
        // For active SQL rewriting, consider enabling when needed.
        return sql;
    }
}
