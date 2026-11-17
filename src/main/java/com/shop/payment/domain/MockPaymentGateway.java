package com.shop.payment.domain;

import java.util.UUID;

public class MockPaymentGateway implements PaymentStrategy {
    @Override
    public PaymentResult pay(PaymentRequest request) {
        return new PaymentResult(true, "gw-" + UUID.randomUUID(), request.amount(), null);
    }
}
