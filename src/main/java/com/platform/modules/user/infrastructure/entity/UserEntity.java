package com.platform.modules.user.infrastructure.entity;

import com.platform.shared.base.BaseTenantEntity;
import jakarta.persistence.*;
import lombok.*;

/**
 * User JPA entity - tenant-scoped.
 * Represents all user types: TENANT_OWNER, TENANT_STAFF, CUSTOMER.
 * Platform admins also use this entity but with tenantId = null.
 */
@Entity
@Table(name = "users", indexes = {
        @Index(name = "idx_users_tenant_email", columnList = "tenant_id, email", unique = true),
        @Index(name = "idx_users_tenant_role", columnList = "tenant_id, role"),
        @Index(name = "idx_users_email", columnList = "email")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserEntity extends BaseTenantEntity {

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @Column(name = "email", nullable = false)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(name = "role", nullable = false, length = 20)
    private String role;

    @Column(name = "phone", length = 20)
    private String phone;

    @Column(name = "avatar_url")
    private String avatarUrl;

    @Column(name = "active", nullable = false)
    @Builder.Default
    private boolean active = true;
}
