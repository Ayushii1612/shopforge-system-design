package com.shop.payment.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.shop.shared.domain.Money;
import com.shop.shared.domain.OrderId;
import com.shop.shared.domain.PaymentId;
import com.shop.shared.domain.UserId;
import java.util.Currency;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class PaymentTest {

    @Test
    void authorizesSuccessfulPayments() {
        PaymentRequest request = new PaymentRequest(
                OrderId.random(),
                new UserId(UUID.randomUUID()),
                Money.of("149.99", Currency.getInstance("USD")),
                "idempotent-key-1"
        );

        Payment payment = new Payment(PaymentId.random(), request);
        PaymentResult result = new MockPaymentGateway().pay(request);

        payment.recordResult(result);

        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.AUTHORIZED);
        assertThat(payment.getGatewayRef()).isNotBlank();
    }

    @Test
    void rejectsPaymentRequestsWithNonPositiveAmount() {
        assertThatThrownBy(() -> new PaymentRequest(
            OrderId.random(),
            new UserId(UUID.randomUUID()),
            Money.zero(Currency.getInstance("USD")),
            "idempotent-key-2"
        ))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
