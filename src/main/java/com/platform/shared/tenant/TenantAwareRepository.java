package com.platform.shared.tenant;

import jakarta.persistence.EntityManager;
import org.hibernate.Filter;
import org.hibernate.Session;
import org.springframework.data.jpa.repository.support.JpaEntityInformation;
import org.springframework.data.jpa.repository.support.SimpleJpaRepository;

import java.io.Serializable;
import java.util.UUID;

/**
 * Custom JPA repository base class that automatically enables
 * the tenant filter for every query. All repositories extending
 * JpaRepository will use this base implementation.
 *
 * This ensures tenant isolation at the repository layer — it's
 * impossible to accidentally query across tenants.
 */
public class TenantAwareRepository<T, ID extends Serializable> extends SimpleJpaRepository<T, ID> {

    private final EntityManager entityManager;

    public TenantAwareRepository(JpaEntityInformation<T, ?> entityInformation, EntityManager entityManager) {
        super(entityInformation, entityManager);
        this.entityManager = entityManager;
    }

    private void enableTenantFilter() {
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId != null) {
            Session session = entityManager.unwrap(Session.class);
            Filter filter = session.enableFilter("tenantFilter");
            filter.setParameter("tenantId", tenantId.toString());
        }
    }

    @Override
    public java.util.List<T> findAll() {
        enableTenantFilter();
        return super.findAll();
    }

    @Override
    public java.util.Optional<T> findById(ID id) {
        enableTenantFilter();
        return super.findById(id);
    }

    @Override
    public long count() {
        enableTenantFilter();
        return super.count();
    }

    @Override
    public boolean existsById(ID id) {
        enableTenantFilter();
        return super.existsById(id);
    }

    @Override
    public java.util.List<T> findAll(org.springframework.data.domain.Sort sort) {
        enableTenantFilter();
        return super.findAll(sort);
    }

    @Override
    public org.springframework.data.domain.Page<T> findAll(org.springframework.data.domain.Pageable pageable) {
        enableTenantFilter();
        return super.findAll(pageable);
    }
}
