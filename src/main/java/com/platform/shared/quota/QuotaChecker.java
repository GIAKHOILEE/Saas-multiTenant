package com.platform.shared.quota;

import java.util.UUID;

/**
 * Abstraction for checking tenant quota/usage against plan limits.
 * Each quota-limited resource provides a QuotaChecker implementation.
 *
 * This abstraction allows each module to register its own usage
 * counting logic without the quota infrastructure knowing module internals.
 */
public interface QuotaChecker {

    /**
     * The resource this checker handles.
     */
    QuotaResource getResource();

    /**
     * Returns the current usage count for the given tenant.
     */
    long getCurrentUsage(UUID tenantId);

    /**
     * Returns the maximum allowed for the given tenant's plan.
     * Returns -1 for unlimited resources.
     */
    long getLimit(UUID tenantId);

    /**
     * Returns true if the feature is a boolean toggle (e.g., custom domain)
     * rather than a numeric quota.
     */
    default boolean isFeatureToggle() {
        return false;
    }

    /**
     * For feature toggle resources, returns whether the feature
     * is enabled on the tenant's current plan.
     */
    default boolean isFeatureEnabled(UUID tenantId) {
        return true;
    }
}
