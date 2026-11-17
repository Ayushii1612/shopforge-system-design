package com.shop.pricing.domain;

import com.shop.shared.domain.Money;
import java.util.List;

public interface PriceComponent {
    Money getPrice();

    List<PriceBreakdownLine> getBreakdown();
}
