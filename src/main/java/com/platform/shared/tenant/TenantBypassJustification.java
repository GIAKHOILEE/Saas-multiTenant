package com.platform.shared.tenant;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation for repository methods that intentionally bypass tenant filtering.
 * Every such method MUST include a justification explaining why cross-tenant
 * access is required.
 *
 * Examples of valid justifications:
 * - Platform admin lookup (TenantJpaRepository)
 * - Cross-tenant analytics aggregation
 * - Tenant resolution by subdomain/domain (operates on tenants table itself)
 *
 * Methods annotated with this will be flagged during code review
 * and should be reviewed for security implications.
 */
@Target({ ElementType.METHOD, ElementType.TYPE })
@Retention(RetentionPolicy.RUNTIME)
public @interface TenantBypassJustification {

    /**
     * Required justification for why tenant filtering is bypassed.
     */
    String value();
}
