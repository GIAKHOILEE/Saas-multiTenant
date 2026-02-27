package com.platform.shared.quota;

import com.platform.shared.tenant.TenantContext;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * AOP aspect that intercepts methods annotated with @QuotaGuard
 * and enforces the tenant's plan limits BEFORE execution.
 *
 * This acts as a billing enforcement gateway:
 * - If the tenant has quota remaining, the method proceeds normally
 * - If the tenant has exceeded their quota, a QuotaExceededException is thrown
 * (HTTP 402)
 * - If the feature is not on their plan, a QuotaExceededException is thrown
 * (HTTP 402)
 *
 * Each module provides its own QuotaChecker bean. This aspect discovers
 * all checkers via Spring DI and dispatches to the correct one.
 */
@Slf4j
@Aspect
@Component
public class QuotaGuardAspect {

    private final Map<QuotaResource, QuotaChecker> checkerMap;

    public QuotaGuardAspect(List<QuotaChecker> checkers) {
        this.checkerMap = checkers.stream()
                .collect(Collectors.toMap(QuotaChecker::getResource, Function.identity()));
        log.info("QuotaGuard initialized with {} resource checkers: {}",
                checkerMap.size(), checkerMap.keySet());
    }

    @Before("@annotation(quotaGuard)")
    public void checkQuota(JoinPoint joinPoint, QuotaGuard quotaGuard) {
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            // No tenant context (e.g., platform admin) — skip quota check
            return;
        }

        QuotaResource resource = quotaGuard.resource();
        int cost = quotaGuard.cost();

        QuotaChecker checker = checkerMap.get(resource);
        if (checker == null) {
            log.warn("No QuotaChecker registered for resource: {}. Skipping quota check.", resource);
            return;
        }

        // Handle feature toggle resources (boolean on/off)
        if (checker.isFeatureToggle()) {
            if (!checker.isFeatureEnabled(tenantId)) {
                log.warn("Feature {} not available for tenant {} on current plan", resource, tenantId);
                throw new QuotaExceededException(resource);
            }
            return;
        }

        // Handle numeric quota resources
        long currentUsage = checker.getCurrentUsage(tenantId);
        long limit = checker.getLimit(tenantId);

        if (limit >= 0 && (currentUsage + cost) > limit) {
            log.warn("Quota exceeded for tenant {} on resource {}: usage={}, limit={}, cost={}",
                    tenantId, resource, currentUsage, limit, cost);
            throw new QuotaExceededException(resource, currentUsage, limit);
        }

        log.debug("Quota check passed for tenant {} on {}: {}/{} (cost: {})",
                tenantId, resource, currentUsage, limit, cost);
    }
}
