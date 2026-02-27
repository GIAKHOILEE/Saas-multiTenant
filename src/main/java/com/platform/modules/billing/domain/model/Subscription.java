package com.platform.modules.billing.domain.model;

import java.time.Instant;
import java.util.UUID;

public record Subscription(
        UUID id,
        UUID tenantId,
        UUID planId,
        SubscriptionStatus status,
        BillingCycle billingCycle,
        Instant currentPeriodStart,
        Instant currentPeriodEnd,
        Instant cancelledAt,
        Instant trialEndsAt) {
    public boolean isActive() {
        return status == SubscriptionStatus.ACTIVE;
    }

    public boolean isTrialing() {
        return status == SubscriptionStatus.TRIALING
                && trialEndsAt != null
                && Instant.now().isBefore(trialEndsAt);
    }

    public boolean isExpired() {
        return currentPeriodEnd != null && Instant.now().isAfter(currentPeriodEnd);
    }
}
