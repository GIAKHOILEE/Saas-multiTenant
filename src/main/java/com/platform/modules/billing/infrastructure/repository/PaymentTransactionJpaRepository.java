package com.platform.modules.billing.infrastructure.repository;

import com.platform.modules.billing.infrastructure.entity.PaymentTransactionEntity;
import com.platform.shared.tenant.TenantSafe;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface PaymentTransactionJpaRepository extends JpaRepository<PaymentTransactionEntity, UUID> {

    @TenantSafe("Filters by tenantId via method name convention")
    Page<PaymentTransactionEntity> findByTenantIdOrderByCreatedAtDesc(UUID tenantId, Pageable pageable);
}
