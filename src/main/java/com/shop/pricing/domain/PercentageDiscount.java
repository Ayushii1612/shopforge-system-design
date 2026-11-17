package com.shop.pricing.domain;

import com.shop.shared.domain.Money;
import java.math.BigDecimal;
import java.util.List;

public class PercentageDiscount extends PriceDecorator {
    private final BigDecimal percent;
    private final String label;

    public PercentageDiscount(PriceComponent delegate, BigDecimal percent, String label) {
        super(delegate);
        this.percent = percent;
        this.label = label;
    }

    @Override
    public Money getPrice() {
        Money original = delegate.getPrice();
        BigDecimal factor = BigDecimal.ONE.subtract(percent.divide(BigDecimal.valueOf(100), 4, java.math.RoundingMode.HALF_EVEN));
        return original.multiply(factor);
    }

    @Override
    protected List<PriceBreakdownLine> getDecoratorBreakdown() {
        return List.of(new PriceBreakdownLine(label, getPrice().negate()));
    }
}
