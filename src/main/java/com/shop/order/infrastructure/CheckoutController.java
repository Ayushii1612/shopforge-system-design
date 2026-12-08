package com.shop.order.infrastructure;

import com.shop.order.application.CheckoutRequest;
import com.shop.order.application.CheckoutResult;
import com.shop.order.application.CheckoutService;
import com.shop.shared.domain.UserId;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class CheckoutController {
    private final CheckoutService checkoutService;

    public CheckoutController(CheckoutService checkoutService) {
        this.checkoutService = checkoutService;
    }

    @PostMapping("/checkout")
    public ResponseEntity<CheckoutResponseDto> checkout(
            @RequestHeader("X-User-Id") UUID userId,
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody CheckoutRequestDto request
    ) {
        CheckoutResult result = checkoutService.checkout(
                new UserId(userId),
                new CheckoutRequest(request.address(), request.shippingMethod(), request.couponCode()),
                idempotencyKey
        );

        return ResponseEntity.ok(new CheckoutResponseDto(
                result.order().getId().value(),
                result.order().getStatus().name(),
                result.payment().getStatus().name(),
                result.shippingQuote().method().name(),
                result.shippingQuote().etaDays()
        ));
    }
}
