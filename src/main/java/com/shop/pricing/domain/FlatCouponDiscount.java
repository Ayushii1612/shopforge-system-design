package com.shop.pricing.domain;

import com.shop.shared.domain.Money;
import java.util.List;

public class FlatCouponDiscount extends PriceDecorator {
    private final Money amount;
    private final String label;

    public FlatCouponDiscount(PriceComponent delegate, Money amount, String label) {
        super(delegate);
        this.amount = amount;
        this.label = label;
    }

    @Override
    public Money getPrice() {
        return delegate.getPrice().subtract(amount);
    }

    @Override
    protected List<PriceBreakdownLine> getDecoratorBreakdown() {
        return List.of(new PriceBreakdownLine(label, amount.negate()));
    }
}
