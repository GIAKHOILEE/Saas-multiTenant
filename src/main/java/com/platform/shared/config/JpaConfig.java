package com.platform.shared.config;

import com.platform.shared.tenant.TenantAwareRepository;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * JPA configuration that sets TenantAwareRepository as the default
 * base class for all repositories. This ensures automatic tenant
 * filtering without any extra code in each repository.
 */
@Configuration
@EnableJpaRepositories(basePackages = "com.platform.modules", repositoryBaseClass = TenantAwareRepository.class)
public class JpaConfig {
}
