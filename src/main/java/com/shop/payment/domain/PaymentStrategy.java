package com.shop.payment.domain;

public interface PaymentStrategy {
    PaymentResult pay(PaymentRequest request);
}
