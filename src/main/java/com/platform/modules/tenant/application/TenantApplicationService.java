package com.platform.modules.tenant.application;

import com.platform.modules.tenant.domain.model.Tenant;
import com.platform.modules.tenant.domain.model.TenantEvents;
import com.platform.modules.tenant.domain.model.TenantPlan;
import com.platform.modules.tenant.domain.service.TenantDomainService;
import com.platform.modules.tenant.dto.CreateTenantRequest;
import com.platform.modules.tenant.dto.TenantResponse;
import com.platform.shared.event.DomainEventPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Application service (use-case orchestration) for tenant operations.
 * Coordinates between domain services, caching, and event publishing.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TenantApplicationService {

    private final TenantDomainService tenantDomainService;
    private final StringRedisTemplate redisTemplate;
    private final DomainEventPublisher eventPublisher;

    @Transactional
    public TenantResponse createTenant(CreateTenantRequest request) {
        log.info("Creating tenant: {} ({})", request.getName(), request.getSubdomain());

        Tenant tenant = tenantDomainService.createTenant(
                request.getName(),
                request.getSubdomain(),
                request.getOwnerEmail());

        // Cache subdomain → tenantId mapping for fast resolution
        redisTemplate.opsForValue().set(
                "tenant:subdomain:" + tenant.subdomain(),
                tenant.id().toString());

        log.info("Tenant created successfully: {} (id: {})", tenant.name(), tenant.id());

        // Publish domain event
        eventPublisher.publish(new TenantEvents.TenantCreated(
                tenant.id(), tenant.name(), tenant.subdomain(), tenant.ownerEmail()));

        return toResponse(tenant);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "tenantConfig", key = "#id")
    public TenantResponse getTenant(UUID id) {
        return toResponse(tenantDomainService.getTenant(id));
    }

    @Transactional
    @CacheEvict(value = "tenantConfig", key = "#id")
    public TenantResponse suspendTenant(UUID id) {
        log.info("Suspending tenant: {}", id);
        Tenant tenant = tenantDomainService.suspendTenant(id);

        eventPublisher.publish(new TenantEvents.TenantSuspended(id, "Admin action"));

        return toResponse(tenant);
    }

    @Transactional
    @CacheEvict(value = "tenantConfig", key = "#id")
    public TenantResponse activateTenant(UUID id) {
        log.info("Activating tenant: {}", id);
        Tenant tenant = tenantDomainService.activateTenant(id);

        eventPublisher.publish(new TenantEvents.TenantActivated(id));

        return toResponse(tenant);
    }

    @Transactional
    @CacheEvict(value = "tenantConfig", key = "#id")
    public TenantResponse changePlan(UUID id, TenantPlan plan) {
        log.info("Changing plan for tenant {} to {}", id, plan);
        Tenant before = tenantDomainService.getTenant(id);
        Tenant after = tenantDomainService.changePlan(id, plan);

        eventPublisher.publish(new TenantEvents.TenantPlanChanged(id, before.plan(), after.plan()));

        return toResponse(after);
    }

    private TenantResponse toResponse(Tenant tenant) {
        return TenantResponse.builder()
                .id(tenant.id())
                .name(tenant.name())
                .subdomain(tenant.subdomain())
                .customDomain(tenant.customDomain())
                .ownerEmail(tenant.ownerEmail())
                .status(tenant.status())
                .plan(tenant.plan())
                .build();
    }
}
