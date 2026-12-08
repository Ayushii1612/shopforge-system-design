package com.shop.payment.application;

import com.shop.order.application.OrderPort;
import com.shop.order.domain.Order;
import com.shop.order.domain.OrderStatus;
import com.shop.payment.infrastructure.ProcessedPaymentEventEntity;
import com.shop.payment.infrastructure.ProcessedPaymentEventRepository;
import com.shop.shared.domain.OrderId;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;
import java.util.UUID;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentWebhookService {
    private final ProcessedPaymentEventRepository processedEvents;
    private final OrderPort orderPort;
    private final String webhookSecret;

    public PaymentWebhookService(
            ProcessedPaymentEventRepository processedEvents,
            OrderPort orderPort,
            @Value("${app.payment.webhook.secret}") String webhookSecret
    ) {
        this.processedEvents = processedEvents;
        this.orderPort = orderPort;
        this.webhookSecret = webhookSecret;
    }

    @Transactional
    public boolean process(String eventId, String orderId, String status, String signature) {
        if (eventId == null || eventId.isBlank()) {
            throw new IllegalArgumentException("eventId must not be blank");
        }
        if (!isValidSignature(signature, eventId, orderId, status)) {
            throw new IllegalArgumentException("Invalid payment webhook signature");
        }
        if (processedEvents.existsById(eventId)) {
            return false;
        }

        if ("AUTHORIZED".equals(status) || "CAPTURED".equals(status)) {
            markOrderPaid(orderId);
        }

        processedEvents.save(new ProcessedPaymentEventEntity(eventId, Instant.now()));
        return true;
    }

    private boolean isValidSignature(String signature, String eventId, String orderId, String status) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(webhookSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            String payload = eventId + "|" + orderId + "|" + status;
            String expected = "sha256=" + HexFormat.of().formatHex(mac.doFinal(payload.getBytes(StandardCharsets.UTF_8)));
            return java.security.MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8), signature.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException | InvalidKeyException exception) {
            throw new IllegalStateException("Unable to verify payment webhook", exception);
        }
    }

    private void markOrderPaid(String orderId) {
        OrderId id = new OrderId(UUID.fromString(orderId));
        Order order = orderPort.findById(id)
                .orElseThrow(() -> new IllegalStateException("Order not found: " + orderId));
        if (order.getStatus() == OrderStatus.PAYMENT_PENDING) {
            order.transitionTo(OrderStatus.PAID);
            orderPort.save(order);
        }
    }
}
