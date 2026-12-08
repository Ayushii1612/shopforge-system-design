package com.shop.payment.application;

import com.shop.payment.domain.Payment;
import com.shop.payment.domain.PaymentRequest;
import java.util.Optional;

public interface PaymentPort {
    Payment authorize(PaymentRequest request);

    Optional<Payment> findByIdempotencyKey(String idempotencyKey);
}
