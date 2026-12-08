package com.shop.order.application;

import com.shop.order.domain.Order;
import com.shop.payment.domain.Payment;
import com.shop.shipping.domain.ShippingQuote;
import java.util.Objects;

public record CheckoutResult(Order order, Payment payment, ShippingQuote shippingQuote) {
    public CheckoutResult {
        Objects.requireNonNull(order, "order must not be null");
        Objects.requireNonNull(payment, "payment must not be null");
        Objects.requireNonNull(shippingQuote, "shippingQuote must not be null");
    }
}
