package com.shop.pricing.domain;

import com.shop.shared.domain.Money;
import java.time.Instant;
import java.util.Objects;

public class CouponValidator {
    public boolean isValid(Coupon coupon, Money orderTotal, Instant now) {
        Objects.requireNonNull(coupon, "coupon must not be null");
        Objects.requireNonNull(orderTotal, "orderTotal must not be null");
        Objects.requireNonNull(now, "now must not be null");

        if (coupon.isExpiredAt(now)) {
            return false;
        }
        return orderTotal.compareTo(coupon.getMinimumOrderValue()) >= 0;
    }
}
