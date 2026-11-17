package com.shop.order.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.shop.shared.domain.Money;
import com.shop.shared.domain.OrderId;
import com.shop.shared.domain.Sku;
import com.shop.shared.domain.UserId;
import java.math.BigDecimal;
import java.util.Currency;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class OrderTest {

    @Test
    void createsOrderWithItemSnapshotAndTotal() {
        Order order = new Order(
                OrderId.random(),
                new UserId(UUID.randomUUID()),
                List.of(new OrderItem(Sku.of("MOUSE-01"), 2, Money.of("49.99", Currency.getInstance("USD"))))
        );

        assertThat(order.getStatus()).isEqualTo(OrderStatus.PAYMENT_PENDING);
        assertThat(order.getTotal()).isEqualTo(Money.of("99.98", Currency.getInstance("USD")));
        assertThat(order.getItems()).hasSize(1);
    }

    @Test
    void transitionsOnlyThroughAllowedStatuses() {
        Order order = new Order(
                OrderId.random(),
                new UserId(UUID.randomUUID()),
                List.of(new OrderItem(Sku.of("MOUSE-01"), 1, Money.of("10.00", Currency.getInstance("USD"))))
        );

        order.transitionTo(OrderStatus.PAID);
        assertThat(order.getStatus()).isEqualTo(OrderStatus.PAID);

        assertThatThrownBy(() -> order.transitionTo(OrderStatus.PAYMENT_PENDING))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void rejectsNegativeOrZeroQuantityItems() {
        assertThatThrownBy(() -> new OrderItem(Sku.of("MOUSE-01"), 0, Money.of("10.00", Currency.getInstance("USD"))))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
