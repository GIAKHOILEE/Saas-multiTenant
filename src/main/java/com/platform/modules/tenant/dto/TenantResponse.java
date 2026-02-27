package com.platform.modules.tenant.dto;

import com.platform.modules.tenant.domain.model.TenantPlan;
import com.platform.modules.tenant.domain.model.TenantStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TenantResponse {
    private UUID id;
    private String name;
    private String subdomain;
    private String customDomain;
    private String ownerEmail;
    private TenantStatus status;
    private TenantPlan plan;
}
