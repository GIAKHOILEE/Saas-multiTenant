package com.platform.modules.analytics.application;

import com.platform.modules.analytics.dto.DashboardStats;
import com.platform.modules.content.infrastructure.repository.ProductJpaRepository;
import com.platform.modules.order.domain.model.OrderStatus;
import com.platform.modules.order.infrastructure.repository.OrderJpaRepository;
import com.platform.modules.user.infrastructure.repository.UserJpaRepository;
import com.platform.shared.security.Roles;
import com.platform.shared.tenant.TenantContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AnalyticsApplicationService {

    private final ProductJpaRepository productRepository;
    private final OrderJpaRepository orderRepository;
    private final UserJpaRepository userRepository;

    @Transactional(readOnly = true)
    public DashboardStats getDashboardStats() {
        UUID tenantId = TenantContext.requireTenantId();

        long totalProducts = productRepository.countByTenantIdAndDeletedAtIsNull(tenantId);
        long totalOrders = orderRepository.countByTenantIdAndStatusAndDeletedAtIsNull(tenantId, OrderStatus.DELIVERED);
        long pendingOrders = orderRepository.countByTenantIdAndStatusAndDeletedAtIsNull(tenantId, OrderStatus.PENDING);
        long totalCustomers = userRepository.findByTenantIdAndRoleAndDeletedAtIsNull(
                tenantId, Roles.CUSTOMER, Pageable.unpaged()).getTotalElements();

        BigDecimal totalRevenue = orderRepository.sumTotalAmountByTenantIdAndStatus(tenantId, OrderStatus.DELIVERED);
        BigDecimal avgOrderValue = totalOrders > 0
                ? totalRevenue.divide(BigDecimal.valueOf(totalOrders), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        return DashboardStats.builder()
                .totalProducts(totalProducts)
                .totalOrders(totalOrders)
                .pendingOrders(pendingOrders)
                .totalCustomers(totalCustomers)
                .totalRevenue(totalRevenue)
                .averageOrderValue(avgOrderValue)
                .build();
    }
}
