package com.shop.payment.infrastructure;

import jakarta.validation.constraints.NotBlank;

public record PaymentWebhookRequest(
        @NotBlank String eventId,
        @NotBlank String orderId,
        @NotBlank String status
) {
}
