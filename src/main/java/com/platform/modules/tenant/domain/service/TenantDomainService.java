package com.platform.modules.tenant.domain.service;

import com.platform.modules.tenant.domain.model.Tenant;
import com.platform.modules.tenant.domain.model.TenantPlan;
import com.platform.modules.tenant.domain.model.TenantStatus;
import com.platform.modules.tenant.domain.repository.TenantDomainRepository;
import com.platform.shared.exception.BusinessException;
import com.platform.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Domain service containing core tenant business logic.
 * No framework dependencies except for Spring DI.
 */
@Service
@RequiredArgsConstructor
public class TenantDomainService {

    private final TenantDomainRepository tenantRepository;

    public Tenant createTenant(String name, String subdomain, String ownerEmail) {
        // Business rule: subdomain must be unique
        if (tenantRepository.existsBySubdomain(subdomain)) {
            throw new BusinessException("SUBDOMAIN_TAKEN", "Subdomain '" + subdomain + "' is already in use");
        }

        // Business rule: subdomain format validation
        if (!isValidSubdomain(subdomain)) {
            throw new BusinessException("INVALID_SUBDOMAIN",
                    "Subdomain must be 3-63 characters, lowercase, alphanumeric and hyphens only");
        }

        Tenant tenant = new Tenant(
                null,
                name,
                subdomain.toLowerCase(),
                null,
                ownerEmail,
                TenantStatus.ACTIVE,
                TenantPlan.FREE);

        return tenantRepository.save(tenant);
    }

    public Tenant getTenant(UUID id) {
        return tenantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant", id.toString()));
    }

    public Tenant suspendTenant(UUID id) {
        Tenant tenant = getTenant(id);
        if (tenant.isSuspended()) {
            throw new BusinessException("ALREADY_SUSPENDED", "Tenant is already suspended");
        }
        return tenantRepository.save(tenant.suspend());
    }

    public Tenant activateTenant(UUID id) {
        Tenant tenant = getTenant(id);
        if (tenant.isActive()) {
            throw new BusinessException("ALREADY_ACTIVE", "Tenant is already active");
        }
        return tenantRepository.save(tenant.activate());
    }

    public Tenant changePlan(UUID id, TenantPlan newPlan) {
        Tenant tenant = getTenant(id);
        if (!tenant.isActive()) {
            throw new BusinessException("TENANT_NOT_ACTIVE", "Cannot change plan for inactive tenant");
        }
        return tenantRepository.save(tenant.changePlan(newPlan));
    }

    public Tenant resolveBySubdomain(String subdomain) {
        return tenantRepository.findBySubdomain(subdomain)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant", "subdomain: " + subdomain));
    }

    private boolean isValidSubdomain(String subdomain) {
        return subdomain != null
                && subdomain.length() >= 3
                && subdomain.length() <= 63
                && subdomain.matches("^[a-z0-9]([a-z0-9-]*[a-z0-9])?$");
    }
}
