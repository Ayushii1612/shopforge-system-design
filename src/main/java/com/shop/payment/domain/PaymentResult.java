package com.shop.payment.domain;

import com.shop.shared.domain.Money;
import java.util.Objects;

public record PaymentResult(boolean approved, String gatewayRef, Money amount, String failureReason) {
    public PaymentResult {
        Objects.requireNonNull(amount, "amount must not be null");
        if (approved && (gatewayRef == null || gatewayRef.isBlank())) {
            throw new IllegalArgumentException("gatewayRef must be present when approved");
        }
        if (!approved && failureReason == null) {
            throw new IllegalArgumentException("failureReason must be present when not approved");
        }
    }
}
