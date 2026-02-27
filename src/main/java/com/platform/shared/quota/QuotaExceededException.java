package com.platform.shared.quota;

import com.platform.shared.exception.PlatformException;
import org.springframework.http.HttpStatus;

/**
 * Thrown when a tenant attempts an operation that exceeds their plan quota.
 */
public class QuotaExceededException extends PlatformException {

    private final QuotaResource resource;
    private final long currentUsage;
    private final long limit;

    public QuotaExceededException(QuotaResource resource, long currentUsage, long limit) {
        super("QUOTA_EXCEEDED",
                String.format("Quota exceeded for %s: current usage %d, limit %d. Upgrade your plan to continue.",
                        resource.name(), currentUsage, limit),
                HttpStatus.PAYMENT_REQUIRED);
        this.resource = resource;
        this.currentUsage = currentUsage;
        this.limit = limit;
    }

    public QuotaExceededException(QuotaResource resource) {
        super("FEATURE_NOT_AVAILABLE",
                String.format("Feature %s is not available on your current plan. Upgrade to access it.",
                        resource.name()),
                HttpStatus.PAYMENT_REQUIRED);
        this.resource = resource;
        this.currentUsage = 0;
        this.limit = 0;
    }

    public QuotaResource getResource() {
        return resource;
    }

    public long getCurrentUsage() {
        return currentUsage;
    }

    public long getLimit() {
        return limit;
    }
}
