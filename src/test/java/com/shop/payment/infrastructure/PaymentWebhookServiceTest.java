package com.shop.payment.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;

import com.shop.order.application.OrderPort;
import com.shop.order.domain.Order;
import com.shop.order.domain.OrderItem;
import com.shop.order.domain.OrderStatus;
import com.shop.payment.application.PaymentWebhookService;
import com.shop.shared.domain.Money;
import com.shop.shared.domain.OrderId;
import com.shop.shared.domain.Sku;
import com.shop.shared.domain.UserId;
import java.nio.charset.StandardCharsets;
import java.util.Currency;
import java.util.HexFormat;
import java.util.List;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:webhookdb;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
        "app.jwt.secret=test-secret-key-that-is-at-least-32-characters-long",
        "app.payment.webhook.secret=test-webhook-secret"
})
class PaymentWebhookServiceTest {

    @Autowired
    private PaymentWebhookService webhookService;

    @Autowired
    private OrderPort orderPort;

    @Test
    void processesAuthorizedEventOnceAndMarksOrderPaid() throws Exception {
        Order order = new Order(
                OrderId.random(),
                UserId.random(),
                List.of(new OrderItem(Sku.of("MOUSE-01"), 1, Money.of("49.99", Currency.getInstance("USD"))))
        );
        orderPort.save(order);

        String signature = signature("evt-unique", order.getId().value().toString(), "AUTHORIZED");
        boolean first = webhookService.process("evt-unique", order.getId().value().toString(), "AUTHORIZED", signature);
        boolean duplicate = webhookService.process("evt-unique", order.getId().value().toString(), "AUTHORIZED", signature);

        assertThat(first).isTrue();
        assertThat(duplicate).isFalse();
        assertThat(orderPort.findById(order.getId()))
                .hasValueSatisfying(saved -> assertThat(saved.getStatus()).isEqualTo(OrderStatus.PAID));
    }

    private String signature(String eventId, String orderId, String status) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec("test-webhook-secret".getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        String payload = eventId + "|" + orderId + "|" + status;
        return "sha256=" + HexFormat.of().formatHex(mac.doFinal(payload.getBytes(StandardCharsets.UTF_8)));
    }
}
