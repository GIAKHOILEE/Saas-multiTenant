package com.platform.modules.tenant.infrastructure.entity;

import com.platform.modules.tenant.domain.model.TenantPlan;
import com.platform.modules.tenant.domain.model.TenantStatus;
import com.platform.shared.base.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

/**
 * JPA entity for tenants. This is a PLATFORM-LEVEL entity (not tenant-scoped),
 * because tenants themselves are the top-level organizational unit.
 */
@Entity
@Table(name = "tenants", indexes = {
        @Index(name = "idx_tenants_subdomain", columnList = "subdomain", unique = true),
        @Index(name = "idx_tenants_custom_domain", columnList = "custom_domain"),
        @Index(name = "idx_tenants_owner_email", columnList = "owner_email"),
        @Index(name = "idx_tenants_status", columnList = "status")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TenantEntity extends BaseEntity {

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "subdomain", nullable = false, unique = true, length = 63)
    private String subdomain;

    @Column(name = "custom_domain", length = 255)
    private String customDomain;

    @Column(name = "owner_email", nullable = false)
    private String ownerEmail;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private TenantStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "plan", nullable = false, length = 20)
    private TenantPlan plan;
}
