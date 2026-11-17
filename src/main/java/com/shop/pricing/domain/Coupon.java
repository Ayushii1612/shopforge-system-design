package com.shop.pricing.domain;

import com.shop.shared.domain.CouponId;
import com.shop.shared.domain.Money;
import java.time.Instant;
import java.util.Objects;

public class Coupon {
    private final CouponId id;
    private final String code;
    private final Money minimumOrderValue;
    private final Instant expiresAt;
    private final boolean stackable;

    public Coupon(CouponId id, String code, Money minimumOrderValue, Instant expiresAt, boolean stackable) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.code = normalizeCode(code);
        this.minimumOrderValue = Objects.requireNonNull(minimumOrderValue, "minimumOrderValue must not be null");
        this.expiresAt = Objects.requireNonNull(expiresAt, "expiresAt must not be null");
        this.stackable = stackable;
    }

    public CouponId getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public Money getMinimumOrderValue() {
        return minimumOrderValue;
    }

    public boolean isExpiredAt(Instant instant) {
        return instant.isAfter(expiresAt) || instant.equals(expiresAt);
    }

    public boolean isStackable() {
        return stackable;
    }

    private String normalizeCode(String value) {
        Objects.requireNonNull(value, "code must not be null");
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Coupon code must not be blank");
        }
        return trimmed.toUpperCase();
    }
}
