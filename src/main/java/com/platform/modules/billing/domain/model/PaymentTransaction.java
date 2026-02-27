package com.platform.modules.billing.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PaymentTransaction(
        UUID id,
        UUID tenantId,
        UUID subscriptionId,
        BigDecimal amount,
        String currency,
        PaymentStatus status,
        String paymentMethod,
        String externalTransactionId,
        String failureReason,
        Instant processedAt) {
    public boolean isSuccessful() {
        return status == PaymentStatus.COMPLETED;
    }
}
