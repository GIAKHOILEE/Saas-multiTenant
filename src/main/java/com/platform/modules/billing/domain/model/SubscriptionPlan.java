package com.platform.modules.billing.domain.model;

import java.math.BigDecimal;
import java.util.UUID;

public record SubscriptionPlan(
        UUID id,
        String name,
        String description,
        BigDecimal monthlyPrice,
        BigDecimal yearlyPrice,
        int maxProducts,
        int maxStaffMembers,
        long maxStorageBytes,
        boolean customDomainAllowed,
        boolean analyticsEnabled,
        boolean prioritySupport,
        boolean active) {
    public boolean isFreePlan() {
        return monthlyPrice.compareTo(BigDecimal.ZERO) == 0;
    }

    public BigDecimal getYearlySavings() {
        BigDecimal yearlyIfMonthly = monthlyPrice.multiply(BigDecimal.valueOf(12));
        return yearlyIfMonthly.subtract(yearlyPrice);
    }
}
