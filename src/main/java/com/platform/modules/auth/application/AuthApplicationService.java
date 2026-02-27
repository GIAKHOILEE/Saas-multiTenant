package com.platform.modules.auth.application;

import com.platform.modules.auth.dto.AuthResponse;
import com.platform.modules.auth.dto.LoginRequest;
import com.platform.modules.auth.dto.RegisterRequest;
import com.platform.modules.user.infrastructure.entity.UserEntity;
import com.platform.modules.user.infrastructure.repository.UserJpaRepository;
import com.platform.shared.exception.BusinessException;
import com.platform.shared.exception.UnauthorizedException;
import com.platform.shared.security.JwtTokenProvider;
import com.platform.shared.security.Roles;
import com.platform.shared.security.UserPrincipal;
import com.platform.shared.tenant.TenantContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Authentication application service.
 * Handles login, registration, and token refresh.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthApplicationService {

    private final UserJpaRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    @Value("${app.jwt.expiration}")
    private long accessTokenExpiration;

    @Transactional
    public AuthResponse login(LoginRequest request) {
        UUID tenantId = TenantContext.getTenantId();

        UserEntity user;
        if (tenantId != null) {
            user = userRepository.findByEmailAndTenantId(request.getEmail(), tenantId)
                    .orElseThrow(() -> new UnauthorizedException("Invalid credentials"));
        } else {
            // Platform admin login (no tenant context)
            user = userRepository.findByEmailAndRole(request.getEmail(), Roles.PLATFORM_ADMIN)
                    .orElseThrow(() -> new UnauthorizedException("Invalid credentials"));
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new UnauthorizedException("Invalid credentials");
        }

        if (user.getDeletedAt() != null) {
            throw new UnauthorizedException("Account has been deactivated");
        }

        return generateAuthResponse(user);
    }

    @Transactional
    public AuthResponse registerCustomer(RegisterRequest request) {
        UUID tenantId = TenantContext.requireTenantId();

        if (userRepository.existsByEmailAndTenantId(request.getEmail(), tenantId)) {
            throw new BusinessException("EMAIL_EXISTS", "Email is already registered");
        }

        UserEntity user = UserEntity.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role(Roles.CUSTOMER)
                .tenantId(tenantId)
                .active(true)
                .build();

        UserEntity saved = userRepository.save(user);
        log.info("Customer registered: {} (tenant: {})", saved.getEmail(), tenantId);

        return generateAuthResponse(saved);
    }

    private AuthResponse generateAuthResponse(UserEntity user) {
        UserPrincipal principal = UserPrincipal.builder()
                .userId(user.getId())
                .tenantId(user.getTenantId())
                .email(user.getEmail())
                .role(user.getRole())
                .build();

        String accessToken = jwtTokenProvider.generateAccessToken(principal);
        String refreshToken = jwtTokenProvider.generateRefreshToken(principal);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(accessTokenExpiration / 1000)
                .user(AuthResponse.UserInfo.builder()
                        .id(user.getId().toString())
                        .email(user.getEmail())
                        .fullName(user.getFullName())
                        .role(user.getRole())
                        .tenantId(user.getTenantId() != null ? user.getTenantId().toString() : null)
                        .build())
                .build();
    }
}
