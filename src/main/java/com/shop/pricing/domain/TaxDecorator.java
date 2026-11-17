package com.shop.pricing.domain;

import com.shop.shared.domain.Money;
import java.math.BigDecimal;
import java.util.List;

public class TaxDecorator extends PriceDecorator {
    private final BigDecimal taxRate;
    private final String label;

    public TaxDecorator(PriceComponent delegate, BigDecimal taxRate, String label) {
        super(delegate);
        this.taxRate = taxRate;
        this.label = label;
    }

    @Override
    public Money getPrice() {
        Money price = delegate.getPrice();
        BigDecimal tax = price.amount().multiply(taxRate);
        return price.add(Money.of(tax, price.currency()));
    }

    @Override
    protected List<PriceBreakdownLine> getDecoratorBreakdown() {
        Money price = delegate.getPrice();
        Money tax = Money.of(price.amount().multiply(taxRate), price.currency());
        return List.of(new PriceBreakdownLine(label, tax));
    }
}
