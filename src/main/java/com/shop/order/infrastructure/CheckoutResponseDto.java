package com.shop.order.infrastructure;

import java.util.UUID;

public record CheckoutResponseDto(
        UUID orderId,
        String orderStatus,
        String paymentStatus,
        String shippingMethod,
        int shippingEtaDays
) {
}
