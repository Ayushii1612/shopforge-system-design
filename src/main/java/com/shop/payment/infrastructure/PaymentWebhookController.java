package com.shop.payment.infrastructure;

import com.shop.payment.application.PaymentWebhookService;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentWebhookController {
    private final PaymentWebhookService webhookService;

    public PaymentWebhookController(PaymentWebhookService webhookService) {
        this.webhookService = webhookService;
    }

    @PostMapping("/webhook")
    public Map<String, Object> webhook(
            @RequestHeader("X-Payment-Signature") String signature,
            @Valid @RequestBody PaymentWebhookRequest request
    ) {
        boolean processed = webhookService.process(
                request.eventId(),
                request.orderId(),
                request.status(),
                signature
        );
        return Map.of("processed", processed);
    }
}
