package com.shop.pricing.domain;

import com.shop.shared.domain.Money;
import java.util.Objects;

public record PriceBreakdownLine(String label, Money amount) {
    public PriceBreakdownLine {
        Objects.requireNonNull(label, "label must not be null");
        Objects.requireNonNull(amount, "amount must not be null");
    }
}
