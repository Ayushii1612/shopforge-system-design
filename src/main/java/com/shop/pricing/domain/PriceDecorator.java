package com.shop.pricing.domain;

import com.shop.shared.domain.Money;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public abstract class PriceDecorator implements PriceComponent {
    protected final PriceComponent delegate;

    protected PriceDecorator(PriceComponent delegate) {
        this.delegate = Objects.requireNonNull(delegate, "delegate must not be null");
    }

    @Override
    public Money getPrice() {
        return delegate.getPrice();
    }

    @Override
    public List<PriceBreakdownLine> getBreakdown() {
        List<PriceBreakdownLine> lines = new ArrayList<>(delegate.getBreakdown());
        lines.addAll(getDecoratorBreakdown());
        return lines;
    }

    protected abstract List<PriceBreakdownLine> getDecoratorBreakdown();
}
