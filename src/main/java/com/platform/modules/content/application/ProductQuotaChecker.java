package com.platform.modules.content.application;

import com.platform.modules.billing.infrastructure.entity.SubscriptionEntity;
import com.platform.modules.billing.infrastructure.entity.SubscriptionPlanEntity;
import com.platform.modules.billing.infrastructure.repository.SubscriptionJpaRepository;
import com.platform.modules.billing.infrastructure.repository.SubscriptionPlanJpaRepository;
import com.platform.modules.content.infrastructure.repository.ProductJpaRepository;
import com.platform.shared.quota.QuotaChecker;
import com.platform.shared.quota.QuotaResource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * QuotaChecker implementation for the PRODUCTS resource.
 * Counts current products vs. plan limit.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ProductQuotaChecker implements QuotaChecker {

    private final ProductJpaRepository productRepository;
    private final SubscriptionJpaRepository subscriptionRepository;
    private final SubscriptionPlanJpaRepository planRepository;

    @Override
    public QuotaResource getResource() {
        return QuotaResource.PRODUCTS;
    }

    @Override
    public long getCurrentUsage(UUID tenantId) {
        return productRepository.countByTenantIdAndDeletedAtIsNull(tenantId);
    }

    @Override
    public long getLimit(UUID tenantId) {
        return subscriptionRepository.findByTenantId(tenantId)
                .map(SubscriptionEntity::getPlanId)
                .flatMap(planRepository::findById)
                .map(SubscriptionPlanEntity::getMaxProducts)
                .map(Integer::longValue)
                .orElse(-1L); // no subscription = no limit (or handle differently)
    }
}
