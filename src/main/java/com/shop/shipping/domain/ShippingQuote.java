package com.shop.shipping.domain;

import com.shop.shared.domain.Money;
import java.util.Objects;

public record ShippingQuote(ShippingMethod method, Money cost, int etaDays) {
    public ShippingQuote {
        Objects.requireNonNull(method, "method must not be null");
        Objects.requireNonNull(cost, "cost must not be null");
        if (cost.compareTo(Money.zero(cost.currency())) < 0) {
            throw new IllegalArgumentException("cost must not be negative");
        }
        if (etaDays <= 0) {
            throw new IllegalArgumentException("etaDays must be > 0");
        }
    }
}
