package com.shop.payment.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;

import com.shop.payment.application.PaymentPort;
import com.shop.payment.domain.Payment;
import com.shop.payment.domain.PaymentRequest;
import com.shop.payment.domain.PaymentResult;
import com.shop.payment.domain.PaymentStatus;
import com.shop.shared.domain.Money;
import com.shop.shared.domain.OrderId;
import com.shop.shared.domain.UserId;
import java.util.Currency;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:paymentdb;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect"
})
class PaymentJpaAdapterTest {

    @Autowired
    private PaymentPort paymentPort;

    @Test
    void persistsAndFindsAuthorizedPaymentByIdempotencyKey() {
        String idempotencyKey = "payment-key-" + java.util.UUID.randomUUID();
        PaymentRequest request = new PaymentRequest(
                OrderId.random(),
                UserId.random(),
                Money.of("149.99", Currency.getInstance("USD")),
                idempotencyKey
        );

        Payment payment = paymentPort.authorize(request);

        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.AUTHORIZED);
        assertThat(paymentPort.findByIdempotencyKey(idempotencyKey))
                .hasValueSatisfying(found -> {
                    assertThat(found.getStatus()).isEqualTo(PaymentStatus.AUTHORIZED);
                    assertThat(found.getRequest().idempotencyKey()).isEqualTo(idempotencyKey);
                });
    }
}
