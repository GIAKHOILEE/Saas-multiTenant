package com.platform.modules.billing.infrastructure.entity;

import com.platform.modules.billing.domain.model.BillingCycle;
import com.platform.modules.billing.domain.model.SubscriptionStatus;
import com.platform.shared.base.BaseTenantEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "subscriptions", indexes = {
        @Index(name = "idx_subscriptions_tenant", columnList = "tenant_id", unique = true),
        @Index(name = "idx_subscriptions_status", columnList = "tenant_id, status")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubscriptionEntity extends BaseTenantEntity {

    @Column(name = "plan_id", nullable = false)
    private UUID planId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private SubscriptionStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "billing_cycle", nullable = false, length = 10)
    private BillingCycle billingCycle;

    @Column(name = "current_period_start")
    private Instant currentPeriodStart;

    @Column(name = "current_period_end")
    private Instant currentPeriodEnd;

    @Column(name = "cancelled_at")
    private Instant cancelledAt;

    @Column(name = "trial_ends_at")
    private Instant trialEndsAt;
}
