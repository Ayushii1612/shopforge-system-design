package com.shop.order.infrastructure;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.shop.order.application.CheckoutResult;
import com.shop.order.application.CheckoutService;
import com.shop.order.domain.Order;
import com.shop.order.domain.OrderItem;
import com.shop.payment.domain.Payment;
import com.shop.payment.domain.PaymentRequest;
import com.shop.payment.domain.PaymentResult;
import com.shop.shipping.domain.ShippingMethod;
import com.shop.shipping.domain.ShippingQuote;
import com.shop.shared.domain.Money;
import com.shop.shared.domain.OrderId;
import com.shop.shared.domain.PaymentId;
import com.shop.shared.domain.Sku;
import com.shop.shared.domain.UserId;
import java.util.Currency;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.mockito.Mockito;

class CheckoutControllerTest {

    @Test
    void checkoutEndpointReturnsOrderAndPayment() throws Exception {
        CheckoutService checkoutService = Mockito.mock(CheckoutService.class);

        UserId userId = new UserId(UUID.fromString("11111111-1111-1111-1111-111111111111"));
        Order order = new Order(
                OrderId.random(),
                userId,
                List.of(new OrderItem(Sku.of("MOUSE-01"), 1, Money.of("49.99", Currency.getInstance("USD"))))
        );
        PaymentRequest paymentRequest = new PaymentRequest(
                order.getId(),
                userId,
                order.getTotal(),
                "checkout-key"
        );
        Payment payment = new Payment(PaymentId.random(), paymentRequest);
        payment.recordResult(new PaymentResult(true, "gateway-ref", paymentRequest.amount(), null));
        ShippingQuote shipping = new ShippingQuote(
                ShippingMethod.STANDARD,
                Money.of("7.99", Currency.getInstance("USD")),
                3
        );

        when(checkoutService.checkout(any(), any(), anyString()))
                .thenReturn(new CheckoutResult(order, payment, shipping));

        MockMvc mockMvc = MockMvcBuilders
                .standaloneSetup(new CheckoutController(checkoutService))
                .build();

        mockMvc.perform(post("/api/v1/checkout")
                        .header("X-User-Id", userId.value().toString())
                        .header("Idempotency-Key", "checkout-key")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"address\":\"123 Main St\",\"shippingMethod\":\"STANDARD\",\"couponCode\":null}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderStatus").value("PAYMENT_PENDING"))
                .andExpect(jsonPath("$.paymentStatus").value("AUTHORIZED"))
                .andExpect(jsonPath("$.shippingMethod").value("STANDARD"));
    }
}
