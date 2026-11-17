package com.shop.pricing.domain;

import com.shop.shared.domain.Money;
import java.util.List;

public class DeliveryFeeDecorator extends PriceDecorator {
    private final Money fee;
    private final String label;

    public DeliveryFeeDecorator(PriceComponent delegate, Money fee, String label) {
        super(delegate);
        this.fee = fee;
        this.label = label;
    }

    @Override
    public Money getPrice() {
        return delegate.getPrice().add(fee);
    }

    @Override
    protected List<PriceBreakdownLine> getDecoratorBreakdown() {
        return List.of(new PriceBreakdownLine(label, fee));
    }
}
