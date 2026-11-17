package com.shop.payment.domain;

import com.shop.shared.domain.Money;
import com.shop.shared.domain.OrderId;
import com.shop.shared.domain.UserId;
import java.util.Objects;

public record PaymentRequest(OrderId orderId, UserId userId, Money amount, String idempotencyKey) {
    public PaymentRequest {
        Objects.requireNonNull(orderId, "orderId must not be null");
        Objects.requireNonNull(userId, "userId must not be null");
        Objects.requireNonNull(amount, "amount must not be null");
        Objects.requireNonNull(idempotencyKey, "idempotencyKey must not be null");
        if (idempotencyKey.isBlank()) {
            throw new IllegalArgumentException("idempotencyKey must not be blank");
        }
        if (amount.compareTo(Money.zero(amount.currency())) <= 0) {
            throw new IllegalArgumentException("amount must be > 0");
        }
    }
}
