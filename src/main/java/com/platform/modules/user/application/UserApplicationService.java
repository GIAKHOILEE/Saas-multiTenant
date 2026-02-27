package com.platform.modules.user.application;

import com.platform.modules.user.dto.UserResponse;
import com.platform.modules.user.infrastructure.entity.UserEntity;
import com.platform.modules.user.infrastructure.repository.UserJpaRepository;
import com.platform.shared.exception.ResourceNotFoundException;
import com.platform.shared.security.Roles;
import com.platform.shared.tenant.TenantContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserApplicationService {

    private final UserJpaRepository userRepository;

    @Transactional(readOnly = true)
    public Page<UserResponse> getStaffMembers(Pageable pageable) {
        UUID tenantId = TenantContext.requireTenantId();
        return userRepository
                .findByTenantIdAndRoleAndDeletedAtIsNull(tenantId, Roles.TENANT_STAFF, pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<UserResponse> getCustomers(Pageable pageable) {
        UUID tenantId = TenantContext.requireTenantId();
        return userRepository
                .findByTenantIdAndRoleAndDeletedAtIsNull(tenantId, Roles.CUSTOMER, pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public UserResponse getUser(UUID userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId.toString()));
        return toResponse(user);
    }

    @Transactional
    public void deactivateUser(UUID userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId.toString()));
        user.softDelete();
        userRepository.save(user);
        log.info("User deactivated: {}", userId);
    }

    private UserResponse toResponse(UserEntity user) {
        return UserResponse.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(user.getRole())
                .phone(user.getPhone())
                .avatarUrl(user.getAvatarUrl())
                .active(user.isActive())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
