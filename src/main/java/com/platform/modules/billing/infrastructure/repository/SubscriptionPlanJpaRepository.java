package com.platform.modules.billing.infrastructure.repository;

import com.platform.modules.billing.infrastructure.entity.SubscriptionPlanEntity;
import com.platform.shared.tenant.TenantBypassJustification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
@TenantBypassJustification("Platform-level entity (subscription_plans). Not tenant-scoped. Visible to all tenants for plan selection.")
public interface SubscriptionPlanJpaRepository extends JpaRepository<SubscriptionPlanEntity, UUID> {

    List<SubscriptionPlanEntity> findByActiveTrueAndDeletedAtIsNull();
}
