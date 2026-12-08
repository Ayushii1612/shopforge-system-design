package com.shop.order.infrastructure;

import com.shop.shipping.domain.ShippingMethod;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CheckoutRequestDto(
        @NotBlank String address,
        @NotNull ShippingMethod shippingMethod,
        String couponCode
) {
}
