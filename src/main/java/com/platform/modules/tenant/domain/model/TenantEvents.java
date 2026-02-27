package com.platform.modules.tenant.domain.model;

import com.platform.shared.event.DomainEvent;
import lombok.Getter;

import java.util.UUID;

/**
 * Concrete domain events for the Tenant module.
 * Each event is an immutable record of something that happened.
 */
public final class TenantEvents {

    private TenantEvents() {
    }

    @Getter
    public static class TenantCreated extends DomainEvent {
        private final String tenantName;
        private final String subdomain;
        private final String ownerEmail;

        public TenantCreated(UUID tenantId, String tenantName, String subdomain, String ownerEmail) {
            super(tenantId);
            this.tenantName = tenantName;
            this.subdomain = subdomain;
            this.ownerEmail = ownerEmail;
        }
    }

    @Getter
    public static class TenantSuspended extends DomainEvent {
        private final String reason;

        public TenantSuspended(UUID tenantId, String reason) {
            super(tenantId);
            this.reason = reason;
        }
    }

    @Getter
    public static class TenantActivated extends DomainEvent {
        public TenantActivated(UUID tenantId) {
            super(tenantId);
        }
    }

    @Getter
    public static class TenantPlanChanged extends DomainEvent {
        private final TenantPlan oldPlan;
        private final TenantPlan newPlan;

        public TenantPlanChanged(UUID tenantId, TenantPlan oldPlan, TenantPlan newPlan) {
            super(tenantId);
            this.oldPlan = oldPlan;
            this.newPlan = newPlan;
        }
    }
}
