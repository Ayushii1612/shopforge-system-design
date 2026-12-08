package com.shop.order.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.shop.cart.application.CartPort;
import com.shop.cart.domain.Cart;
import com.shop.cart.domain.CartItem;
import com.shop.inventory.application.InventoryPort;
import com.shop.inventory.domain.Reservation;
import com.shop.inventory.domain.StockEntry;
import com.shop.order.domain.Order;
import com.shop.order.domain.OrderStatus;
import com.shop.payment.application.PaymentPort;
import com.shop.payment.domain.PaymentRequest;
import com.shop.payment.domain.PaymentResult;
import com.shop.payment.domain.PaymentStatus;
import com.shop.shipping.application.ShippingPort;
import com.shop.shipping.domain.ShippingMethod;
import com.shop.shipping.domain.ShippingQuote;
import com.shop.shared.domain.Money;
import com.shop.shared.domain.Sku;
import com.shop.shared.domain.UserId;
import java.util.Currency;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class CheckoutServiceTest {

    @Test
    void completesCheckoutWithPendingOrderAndAuthorizedPayment() {
        UserId userId = UserId.random();
        Sku sku = Sku.of("MOUSE-01");
        Cart cart = new Cart(userId, List.of(new CartItem(
                sku,
                2,
                Money.of("49.99", Currency.getInstance("USD"))
        )));

        InMemoryCartPort cartPort = new InMemoryCartPort(cart);
        InMemoryInventoryPort inventoryPort = new InMemoryInventoryPort(Map.of(sku, new StockEntry(sku, 5, 0)));
        InMemoryPaymentPort paymentPort = new InMemoryPaymentPort();

        CheckoutService service = new CheckoutService(
                cartPort,
                inventoryPort,
                new InMemoryShippingPort(),
                new InMemoryOrderPort(),
                paymentPort
        );

        CheckoutResult result = service.checkout(
                userId,
                new CheckoutRequest("123 Main St", ShippingMethod.STANDARD, null),
                "checkout-key-1"
        );

        assertThat(result.order().getStatus()).isEqualTo(OrderStatus.PAYMENT_PENDING);
        assertThat(result.order().getItems()).hasSize(1);
        assertThat(result.payment().getStatus()).isEqualTo(PaymentStatus.AUTHORIZED);
        assertThat(inventoryPort.reservations).hasSize(1);
        assertThat(paymentPort.requests).hasSize(1);
    }

    @Test
    void rejectsCheckoutWhenStockIsUnavailable() {
        UserId userId = UserId.random();
        Sku sku = Sku.of("MOUSE-01");
        Cart cart = new Cart(userId, List.of(new CartItem(
                sku,
                3,
                Money.of("49.99", Currency.getInstance("USD"))
        )));

        CheckoutService service = new CheckoutService(
                new InMemoryCartPort(cart),
                new InMemoryInventoryPort(Map.of(sku, new StockEntry(sku, 2, 0))),
                new InMemoryShippingPort(),
                new InMemoryOrderPort(),
                new InMemoryPaymentPort()
        );

        assertThatThrownBy(() -> service.checkout(
                userId,
                new CheckoutRequest("123 Main St", ShippingMethod.STANDARD, null),
                "checkout-key-2"
        )).isInstanceOf(IllegalStateException.class);
    }

    private static class InMemoryCartPort implements CartPort {
        private final Cart cart;

        private InMemoryCartPort(Cart cart) {
            this.cart = cart;
        }

        @Override
        public Cart loadActiveCart(UserId userId) {
            return cart;
        }

        @Override
        public void save(Cart cart) {
        }
    }

    private static class InMemoryInventoryPort implements InventoryPort {
        private final Map<Sku, StockEntry> stocks;
        private final java.util.List<Reservation> reservations = new java.util.ArrayList<>();

        private InMemoryInventoryPort(Map<Sku, StockEntry> stocks) {
            this.stocks = new HashMap<>(stocks);
        }

        @Override
        public Optional<StockEntry> findStock(Sku sku) {
            return Optional.ofNullable(stocks.get(sku));
        }

        @Override
        public void saveStock(StockEntry stock) {
            stocks.put(stock.getSku(), stock);
        }

        @Override
        public boolean reserve(Sku sku, int quantity) {
            StockEntry stock = stocks.get(sku);
            return stock != null && stock.reserve(quantity);
        }

        @Override
        public void release(Sku sku, int quantity) {
            StockEntry stock = stocks.get(sku);
            if (stock != null) {
                stock.release(quantity);
            }
        }

        @Override
        public void commit(Sku sku, int quantity) {
            StockEntry stock = stocks.get(sku);
            if (stock != null) {
                stock.commit(quantity);
            }
        }

        @Override
        public void saveReservation(Reservation reservation) {
            reservations.add(reservation);
        }
    }

    private static class InMemoryShippingPort implements ShippingPort {
        @Override
        public ShippingQuote quote(String address, ShippingMethod method) {
            return new ShippingQuote(method, Money.of("7.99", Currency.getInstance("USD")), 3);
        }
    }

    private static class InMemoryOrderPort implements OrderPort {
        private final java.util.Map<com.shop.shared.domain.OrderId, Order> orders = new java.util.HashMap<>();

        @Override
        public Order save(Order order) {
            orders.put(order.getId(), order);
            return order;
        }

        @Override
        public java.util.Optional<Order> findById(com.shop.shared.domain.OrderId id) {
            return java.util.Optional.ofNullable(orders.get(id));
        }
    }

    private static class InMemoryPaymentPort implements PaymentPort {
        private final java.util.List<PaymentRequest> requests = new java.util.ArrayList<>();

        @Override
        public com.shop.payment.domain.Payment authorize(PaymentRequest request) {
            requests.add(request);
            com.shop.payment.domain.Payment payment = new com.shop.payment.domain.Payment(
                    com.shop.shared.domain.PaymentId.random(), request
            );
            payment.recordResult(new PaymentResult(
                    true,
                    "mock-gateway-ref",
                    request.amount(),
                    null
            ));
            return payment;
        }

        @Override
        public Optional<com.shop.payment.domain.Payment> findByIdempotencyKey(String idempotencyKey) {
            return Optional.empty();
        }
    }
}
