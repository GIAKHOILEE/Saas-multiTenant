package com.platform.shared.base;

import com.platform.shared.tenant.TenantAware;
import com.platform.shared.tenant.TenantEntityListener;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Filter;
import org.hibernate.annotations.FilterDef;
import org.hibernate.annotations.ParamDef;

import java.util.UUID;

/**
 * Base entity for all tenant-scoped entities.
 * Extends BaseEntity with tenant_id and Hibernate filter support.
 *
 * All tenant-scoped entities MUST extend this class.
 * The tenant_id is automatically injected via TenantEntityListener
 * and all queries are automatically filtered via Hibernate @Filter.
 */
@Getter
@Setter
@MappedSuperclass
@EntityListeners(TenantEntityListener.class)
@FilterDef(name = "tenantFilter", parameters = @ParamDef(name = "tenantId", type = String.class))
@Filter(name = "tenantFilter", condition = "tenant_id = CAST(:tenantId AS UUID)")
public abstract class BaseTenantEntity extends BaseEntity implements TenantAware {

    @Column(name = "tenant_id", nullable = false, updatable = false)
    private UUID tenantId;
}
