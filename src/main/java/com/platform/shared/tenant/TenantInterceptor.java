package com.platform.shared.tenant;

import com.platform.shared.exception.TenantResolutionException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Set;
import java.util.UUID;

/**
 * Resolves the current tenant from the incoming HTTP request.
 * Resolution strategy:
 * 1. Subdomain-based: tenant1.platform.com → tenant1
 * 2. Custom domain mapping: mycustomdomain.com → tenant lookup via Redis/DB
 * 3. X-Tenant-ID header (for internal/testing use)
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TenantInterceptor implements HandlerInterceptor {

    private static final Set<String> PUBLIC_PATHS = Set.of(
            "/api/v1/auth/login",
            "/api/v1/auth/register",
            "/api/v1/platform",
            "/actuator",
            "/api-docs",
            "/swagger-ui",
            "/health");

    private final StringRedisTemplate redisTemplate;

    @Value("${app.platform.domain:platform.local}")
    private String platformDomain;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String path = request.getRequestURI();

        // Skip tenant resolution for public paths
        if (isPublicPath(path)) {
            return true;
        }

        // Strategy 1: X-Tenant-ID header (internal/testing)
        String headerTenantId = request.getHeader("X-Tenant-ID");
        if (headerTenantId != null && !headerTenantId.isBlank()) {
            try {
                TenantContext.setTenantId(UUID.fromString(headerTenantId));
                return true;
            } catch (IllegalArgumentException e) {
                throw new TenantResolutionException("Invalid X-Tenant-ID header: " + headerTenantId);
            }
        }

        // Strategy 2: Subdomain resolution
        String host = request.getServerName();
        if (host != null && host.endsWith("." + platformDomain)) {
            String subdomain = host.replace("." + platformDomain, "");
            UUID tenantId = resolveBySubdomain(subdomain);
            if (tenantId != null) {
                TenantContext.setTenantId(tenantId);
                return true;
            }
        }

        // Strategy 3: Custom domain resolution
        if (host != null && !host.contains(platformDomain)) {
            UUID tenantId = resolveByCustomDomain(host);
            if (tenantId != null) {
                TenantContext.setTenantId(tenantId);
                return true;
            }
        }

        // If no tenant resolved and path requires it, fail
        if (requiresTenant(path)) {
            throw new TenantResolutionException("Unable to resolve tenant from request: " + host);
        }

        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
            Object handler, Exception ex) {
        TenantContext.clear();
    }

    private UUID resolveBySubdomain(String subdomain) {
        String cached = redisTemplate.opsForValue().get("tenant:subdomain:" + subdomain);
        if (cached != null) {
            return UUID.fromString(cached);
        }
        // Fallback: DB lookup will be handled by TenantResolutionService
        // For now, return null and let the service populate cache
        return null;
    }

    private UUID resolveByCustomDomain(String domain) {
        String cached = redisTemplate.opsForValue().get("tenant:domain:" + domain);
        if (cached != null) {
            return UUID.fromString(cached);
        }
        return null;
    }

    private boolean isPublicPath(String path) {
        return PUBLIC_PATHS.stream().anyMatch(path::startsWith);
    }

    private boolean requiresTenant(String path) {
        return path.startsWith("/api/") && !path.startsWith("/api/v1/platform");
    }
}
