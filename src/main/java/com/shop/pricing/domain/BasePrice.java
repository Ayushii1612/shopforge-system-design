package com.shop.pricing.domain;

import com.shop.shared.domain.Money;
import java.util.List;
import java.util.Objects;

public class BasePrice implements PriceComponent {
    private final Money amount;

    public BasePrice(Money amount) {
        this.amount = Objects.requireNonNull(amount, "amount must not be null");
    }

    @Override
    public Money getPrice() {
        return amount;
    }

    @Override
    public List<PriceBreakdownLine> getBreakdown() {
        return List.of(new PriceBreakdownLine("Base price", amount));
    }
}
