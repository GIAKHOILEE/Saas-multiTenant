package com.platform.modules.order.infrastructure.repository;

import com.platform.modules.order.domain.model.OrderStatus;
import com.platform.modules.order.infrastructure.entity.OrderEntity;
import com.platform.shared.tenant.TenantSafe;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface OrderJpaRepository extends JpaRepository<OrderEntity, UUID> {

    @TenantSafe("Filters by tenantId via method name convention")
    Page<OrderEntity> findByTenantIdAndDeletedAtIsNullOrderByCreatedAtDesc(UUID tenantId, Pageable pageable);

    @TenantSafe("Filters by tenantId via method name convention")
    Page<OrderEntity> findByTenantIdAndStatusAndDeletedAtIsNull(UUID tenantId, OrderStatus status, Pageable pageable);

    @TenantSafe("Filters by tenantId via method name convention")
    Page<OrderEntity> findByTenantIdAndCustomerIdAndDeletedAtIsNull(UUID tenantId, UUID customerId, Pageable pageable);

    @TenantSafe("Filters by tenantId via method name convention")
    Optional<OrderEntity> findByTenantIdAndOrderNumber(UUID tenantId, String orderNumber);

    @TenantSafe("Filters by tenantId via method name convention")
    long countByTenantIdAndStatusAndDeletedAtIsNull(UUID tenantId, OrderStatus status);

    @TenantSafe("JPQL query explicitly includes tenantId parameter + soft delete check")
    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM OrderEntity o WHERE o.tenantId = :tenantId AND o.status = :status AND o.deletedAt IS NULL")
    BigDecimal sumTotalAmountByTenantIdAndStatus(UUID tenantId, OrderStatus status);
}
