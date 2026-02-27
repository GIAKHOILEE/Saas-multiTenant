package com.platform.shared.tenant;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * BeanPostProcessor that audits all JPA repositories at startup
 * to detect methods that might bypass tenant filtering.
 *
 * A repository method is considered potentially unsafe if:
 * 1. It uses @Query with native SQL (nativeQuery=true) — Hibernate filters
 * don't apply
 * 2. It accesses tenant-scoped entities without tenantId in the method name or
 * query
 * 3. It is not annotated with @TenantSafe or @TenantBypassJustification
 *
 * This processor logs WARNINGS for suspicious methods.
 * In strict mode, it can be configured to throw an exception on startup.
 */
@Slf4j
@Component
public class RepositoryTenantAuditor implements BeanPostProcessor {

    private static final boolean STRICT_MODE = false; // Set to true to fail on violations

    @Override
    @SuppressWarnings("all") // STRICT_MODE is an intentional compile-time config toggle
    public Object postProcessAfterInitialization(Object bean, String beanName) {
        if (!(bean instanceof JpaRepository)) {
            return bean;
        }

        List<String> violations = new ArrayList<>();

        for (Class<?> iface : bean.getClass().getInterfaces()) {
            if (!JpaRepository.class.isAssignableFrom(iface))
                continue;

            for (Method method : iface.getDeclaredMethods()) {
                // Skip if explicitly audited
                if (method.isAnnotationPresent(TenantSafe.class) ||
                        method.isAnnotationPresent(TenantBypassJustification.class)) {
                    continue;
                }

                // Check for @Query with nativeQuery=true — most dangerous
                Query queryAnnotation = method.getAnnotation(Query.class);
                if (queryAnnotation != null && queryAnnotation.nativeQuery()) {
                    String violation = String.format(
                            "CRITICAL: Native query in %s.%s() — Hibernate tenant filter is BYPASSED. " +
                                    "Add WHERE tenant_id = :tenantId manually, or annotate with @TenantSafe/@TenantBypassJustification.",
                            iface.getSimpleName(), method.getName());
                    violations.add(violation);
                    log.error(violation);
                    continue;
                }

                // Check JPQL @Query methods for tenantId inclusion
                if (queryAnnotation != null) {
                    String query = queryAnnotation.value().toLowerCase();
                    if (!query.contains("tenantid") && !query.contains("tenant_id")) {
                        String violation = String.format(
                                "WARNING: JPQL query in %s.%s() does not reference tenantId. " +
                                        "Verify Hibernate @Filter applies. Annotate with @TenantSafe if reviewed.",
                                iface.getSimpleName(), method.getName());
                        violations.add(violation);
                        log.warn(violation);
                    }
                }
            }
        }

        if (STRICT_MODE && !violations.isEmpty()) {
            throw new IllegalStateException(
                    "Repository tenant audit failed with " + violations.size() + " violation(s). " +
                            "Fix all violations or annotate with @TenantSafe/@TenantBypassJustification. " +
                            "Violations:\n" + String.join("\n", violations));
        }

        return bean;
    }
}
