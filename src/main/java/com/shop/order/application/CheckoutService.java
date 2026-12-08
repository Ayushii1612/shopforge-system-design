package com.shop.order.application;

import com.shop.cart.application.CartPort;
import com.shop.cart.domain.Cart;
import com.shop.inventory.application.InventoryPort;
import com.shop.inventory.domain.Reservation;
import com.shop.order.domain.Order;
import com.shop.order.domain.OrderItem;
import com.shop.payment.application.PaymentPort;
import com.shop.payment.domain.Payment;
import com.shop.payment.domain.PaymentRequest;
import com.shop.shipping.application.ShippingPort;
import com.shop.shipping.domain.ShippingQuote;
import com.shop.shared.domain.OrderId;
import com.shop.shared.domain.ReservationId;
import com.shop.shared.domain.Sku;
import com.shop.shared.domain.UserId;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;

@Service
public class CheckoutService {
    private final CartPort cartPort;
    private final InventoryPort inventoryPort;
    private final ShippingPort shippingPort;
    private final OrderPort orderPort;
    private final PaymentPort paymentPort;

    public CheckoutService(
            CartPort cartPort,
            InventoryPort inventoryPort,
            ShippingPort shippingPort,
            OrderPort orderPort,
            PaymentPort paymentPort
    ) {
        this.cartPort = Objects.requireNonNull(cartPort, "cartPort must not be null");
        this.inventoryPort = Objects.requireNonNull(inventoryPort, "inventoryPort must not be null");
        this.shippingPort = Objects.requireNonNull(shippingPort, "shippingPort must not be null");
        this.orderPort = Objects.requireNonNull(orderPort, "orderPort must not be null");
        this.paymentPort = Objects.requireNonNull(paymentPort, "paymentPort must not be null");
    }

    public CheckoutResult checkout(UserId userId, CheckoutRequest request, String idempotencyKey) {
        Objects.requireNonNull(userId, "userId must not be null");
        Objects.requireNonNull(request, "request must not be null");
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new IllegalArgumentException("idempotencyKey must not be blank");
        }

        java.util.Optional<Payment> existing = paymentPort.findByIdempotencyKey(idempotencyKey);
        if (existing.isPresent()) {
            throw new IllegalStateException("Idempotent checkout replay must return the original result");
        }

        Cart cart = cartPort.loadActiveCart(userId);
        if (cart.isEmpty()) {
            throw new IllegalStateException("Cart is empty");
        }

        List<OrderItem> orderItems = cart.getItems().stream()
                .map(item -> new OrderItem(item.getSku(), item.getQuantity(), item.getUnitPrice()))
                .toList();

        List<Sku> sortedSkus = cart.getItems().stream()
                .map(item -> item.getSku())
                .distinct()
                .sorted(Comparator.comparing(Sku::value))
                .toList();

        List<Reservation> reservations = new ArrayList<>();
        try {
            for (Sku sku : sortedSkus) {
                int quantity = cart.findItemBySku(sku)
                        .orElseThrow()
                        .getQuantity();
                if (!inventoryPort.reserve(sku, quantity)) {
                    throw new IllegalStateException("Insufficient stock for sku " + sku.value());
                }
                Reservation reservation = new Reservation(
                        ReservationId.random(),
                        sku,
                        quantity,
                        Instant.now().plus(15, ChronoUnit.MINUTES)
                );
                inventoryPort.saveReservation(reservation);
                reservations.add(reservation);
            }

            ShippingQuote shipping = shippingPort.quote(request.address(), request.shippingMethod());
            Order order = orderPort.save(new Order(OrderId.random(), userId, orderItems));

            var paymentRequest = new PaymentRequest(
                    order.getId(),
                    userId,
                    order.getTotal().add(shipping.cost()),
                    idempotencyKey
            );
            Payment payment = paymentPort.authorize(paymentRequest);
            return new CheckoutResult(order, payment, shipping);
        } catch (RuntimeException failure) {
            for (Reservation reservation : reservations) {
                inventoryPort.release(reservation.getSku(), reservation.getQuantity());
                reservation.release();
            }
            throw failure;
        }
    }
}
