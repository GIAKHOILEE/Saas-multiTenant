package com.platform.modules.analytics.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStats {
    private long totalProducts;
    private long totalOrders;
    private long pendingOrders;
    private long totalCustomers;
    private BigDecimal totalRevenue;
    private BigDecimal averageOrderValue;
}
