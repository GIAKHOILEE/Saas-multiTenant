package com.platform.modules.billing.infrastructure.entity;

import com.platform.shared.base.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "subscription_plans")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubscriptionPlanEntity extends BaseEntity {

    @Column(name = "name", nullable = false, length = 50)
    private String name;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "monthly_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal monthlyPrice;

    @Column(name = "yearly_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal yearlyPrice;

    @Column(name = "max_products", nullable = false)
    private int maxProducts;

    @Column(name = "max_staff_members", nullable = false)
    private int maxStaffMembers;

    @Column(name = "max_storage_bytes", nullable = false)
    private long maxStorageBytes;

    @Column(name = "custom_domain_allowed", nullable = false)
    private boolean customDomainAllowed;

    @Column(name = "analytics_enabled", nullable = false)
    private boolean analyticsEnabled;

    @Column(name = "priority_support", nullable = false)
    private boolean prioritySupport;

    @Column(name = "active", nullable = false)
    @Builder.Default
    private boolean active = true;
}
