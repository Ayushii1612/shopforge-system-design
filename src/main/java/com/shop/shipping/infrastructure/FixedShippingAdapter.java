package com.shop.shipping.infrastructure;

import com.shop.shipping.application.ShippingPort;
import com.shop.shipping.domain.ShippingMethod;
import com.shop.shipping.domain.ShippingQuote;
import com.shop.shared.domain.Money;
import java.util.Currency;
import org.springframework.stereotype.Component;

@Component
public class FixedShippingAdapter implements ShippingPort {
    @Override
    public ShippingQuote quote(String address, ShippingMethod method) {
        Money cost = switch (method) {
            case STANDARD -> Money.of("7.99", Currency.getInstance("USD"));
            case EXPRESS -> Money.of("14.99", Currency.getInstance("USD"));
            case SAME_DAY -> Money.of("24.99", Currency.getInstance("USD"));
        };
        int etaDays = switch (method) {
            case STANDARD -> 3;
            case EXPRESS -> 1;
            case SAME_DAY -> 1;
        };
        return new ShippingQuote(method, cost, etaDays);
    }
}
