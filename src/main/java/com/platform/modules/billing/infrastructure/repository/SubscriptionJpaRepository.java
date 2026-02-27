package com.platform.modules.billing.infrastructure.repository;

import com.platform.modules.billing.infrastructure.entity.SubscriptionEntity;
import com.platform.shared.tenant.TenantSafe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface SubscriptionJpaRepository extends JpaRepository<SubscriptionEntity, UUID> {

    @TenantSafe("Filters by tenantId via method name convention")
    Optional<SubscriptionEntity> findByTenantId(UUID tenantId);
}
