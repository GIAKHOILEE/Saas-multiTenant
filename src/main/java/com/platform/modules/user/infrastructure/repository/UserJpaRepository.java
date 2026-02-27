package com.platform.modules.user.infrastructure.repository;

import com.platform.modules.user.infrastructure.entity.UserEntity;
import com.platform.shared.tenant.TenantBypassJustification;
import com.platform.shared.tenant.TenantSafe;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserJpaRepository extends JpaRepository<UserEntity, UUID> {

    @TenantSafe("Filters by both email and tenantId")
    Optional<UserEntity> findByEmailAndTenantId(String email, UUID tenantId);

    @TenantBypassJustification("Used for platform admin login where tenantId is NULL. Filters by role to restrict scope.")
    Optional<UserEntity> findByEmailAndRole(String email, String role);

    @TenantSafe("Filters by both email and tenantId")
    boolean existsByEmailAndTenantId(String email, UUID tenantId);

    @TenantSafe("Filters by tenantId via method name convention")
    Page<UserEntity> findByTenantIdAndDeletedAtIsNull(UUID tenantId, Pageable pageable);

    @TenantSafe("Filters by tenantId + role via method name convention")
    Page<UserEntity> findByTenantIdAndRoleAndDeletedAtIsNull(UUID tenantId, String role, Pageable pageable);
}
