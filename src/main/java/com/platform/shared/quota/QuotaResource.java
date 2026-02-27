package com.platform.shared.quota;

/**
 * Enumeration of resources that are quota-limited per tenant plan.
 * Each resource maps to a limit in the SubscriptionPlan entity.
 */
public enum QuotaResource {

    /**
     * Number of products a tenant can create.
     * Checked against SubscriptionPlan.maxProducts.
     */
    PRODUCTS,

    /**
     * Number of staff members a tenant can have.
     * Checked against SubscriptionPlan.maxStaffMembers.
     */
    STAFF_MEMBERS,

    /**
     * Total storage usage in bytes.
     * Checked against SubscriptionPlan.maxStorageBytes.
     */
    STORAGE,

    /**
     * Custom domain feature availability.
     * Checked against SubscriptionPlan.customDomainAllowed.
     */
    CUSTOM_DOMAIN,

    /**
     * Analytics feature availability.
     * Checked against SubscriptionPlan.analyticsEnabled.
     */
    ANALYTICS
}
