package com.platform.modules.user.application;

import com.platform.modules.billing.infrastructure.entity.SubscriptionEntity;
import com.platform.modules.billing.infrastructure.entity.SubscriptionPlanEntity;
import com.platform.modules.billing.infrastructure.repository.SubscriptionJpaRepository;
import com.platform.modules.billing.infrastructure.repository.SubscriptionPlanJpaRepository;
import com.platform.modules.user.infrastructure.repository.UserJpaRepository;
import com.platform.shared.quota.QuotaChecker;
import com.platform.shared.quota.QuotaResource;
import com.platform.shared.security.Roles;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * QuotaChecker implementation for STAFF_MEMBERS resource.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class StaffQuotaChecker implements QuotaChecker {

    private final UserJpaRepository userRepository;
    private final SubscriptionJpaRepository subscriptionRepository;
    private final SubscriptionPlanJpaRepository planRepository;

    @Override
    public QuotaResource getResource() {
        return QuotaResource.STAFF_MEMBERS;
    }

    @Override
    public long getCurrentUsage(UUID tenantId) {
        return userRepository.findByTenantIdAndRoleAndDeletedAtIsNull(
                tenantId, Roles.TENANT_STAFF, Pageable.unpaged()).getTotalElements();
    }

    @Override
    public long getLimit(UUID tenantId) {
        return subscriptionRepository.findByTenantId(tenantId)
                .map(SubscriptionEntity::getPlanId)
                .flatMap(planRepository::findById)
                .map(SubscriptionPlanEntity::getMaxStaffMembers)
                .map(Integer::longValue)
                .orElse(-1L);
    }
}
