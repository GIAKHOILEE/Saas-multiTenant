package com.platform.modules.analytics.application;

import com.platform.modules.billing.infrastructure.entity.SubscriptionEntity;
import com.platform.modules.billing.infrastructure.entity.SubscriptionPlanEntity;
import com.platform.modules.billing.infrastructure.repository.SubscriptionJpaRepository;
import com.platform.modules.billing.infrastructure.repository.SubscriptionPlanJpaRepository;
import com.platform.shared.quota.QuotaChecker;
import com.platform.shared.quota.QuotaResource;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * QuotaChecker for ANALYTICS feature toggle.
 * Analytics is a boolean feature — either enabled or disabled on the plan.
 */
@Component
@RequiredArgsConstructor
public class AnalyticsQuotaChecker implements QuotaChecker {

    private final SubscriptionJpaRepository subscriptionRepository;
    private final SubscriptionPlanJpaRepository planRepository;

    @Override
    public QuotaResource getResource() {
        return QuotaResource.ANALYTICS;
    }

    @Override
    public boolean isFeatureToggle() {
        return true;
    }

    @Override
    public boolean isFeatureEnabled(UUID tenantId) {
        return subscriptionRepository.findByTenantId(tenantId)
                .map(SubscriptionEntity::getPlanId)
                .flatMap(planRepository::findById)
                .map(SubscriptionPlanEntity::isAnalyticsEnabled)
                .orElse(false);
    }

    @Override
    public long getCurrentUsage(UUID tenantId) {
        return 0; // not applicable for feature toggles
    }

    @Override
    public long getLimit(UUID tenantId) {
        return -1; // not applicable for feature toggles
    }
}
