package com.platform.shared.quota;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation to enforce tenant plan quota limits on controller methods.
 *
 * When a method is annotated with @QuotaGuard, the QuotaGuardInterceptor
 * will check the tenant's current usage against their plan limits
 * BEFORE the method executes.
 *
 * Usage:
 * 
 * <pre>
 *   &#64;QuotaGuard(resource = QuotaResource.PRODUCTS)
 *   @PostMapping
 *   public ApiResponse<ProductResponse> createProduct(...) { ... }
 * </pre>
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface QuotaGuard {

    /**
     * The resource type to check quota for.
     */
    QuotaResource resource();

    /**
     * How many units this operation consumes. Default is 1.
     * For bulk operations, set to the expected count.
     */
    int cost() default 1;
}
