package com.platform.shared.tenant;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marker annotation to document that a repository method has been audited
 * for tenant safety. Methods marked with @TenantSafe have been verified to:
 *
 * 1. Include tenant_id in their WHERE clause (via method name convention or
 * explicit JPQL), OR
 * 2. Operate on platform-level (non-tenant-scoped) entities, OR
 * 3. Be explicitly designed to operate across tenants (e.g.,
 * TenantJpaRepository)
 *
 * Repositories/methods WITHOUT @TenantSafe or with @TenantBypassJustification
 * should be reviewed for potential data leakage.
 *
 * Usage:
 * 
 * <pre>
 * &#64;TenantSafe // audited: always filters by tenantId via method name
 * Page<ProductEntity> findByTenantIdAndStatusAndDeletedAtIsNull(UUID tenantId, ProductStatus status,
 *         Pageable pageable);
 *
 * @TenantSafe // audited: JPQL includes tenantId parameter + soft delete
 * &#64;Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM OrderEntity o WHERE o.tenantId = :tenantId AND ...")
 * BigDecimal sumTotalAmountByTenantIdAndStatus(UUID tenantId, OrderStatus status);
 * </pre>
 */
@Target({ ElementType.METHOD, ElementType.TYPE })
@Retention(RetentionPolicy.RUNTIME)
public @interface TenantSafe {

    /**
     * Optional audit note explaining why this method is tenant-safe.
     */
    String value() default "";
}
