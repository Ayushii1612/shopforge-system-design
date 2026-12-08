package com.shop.order.application;

import com.shop.shipping.domain.ShippingMethod;
import java.util.Objects;

public record CheckoutRequest(String address, ShippingMethod shippingMethod, String couponCode) {
    public CheckoutRequest {
        Objects.requireNonNull(address, "address must not be null");
        if (address.isBlank()) {
            throw new IllegalArgumentException("address must not be blank");
        }
        Objects.requireNonNull(shippingMethod, "shippingMethod must not be null");
    }
}
