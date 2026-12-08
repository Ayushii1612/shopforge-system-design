package com.shop.order.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;

import com.shop.cart.application.CartPort;
import com.shop.cart.domain.Cart;
import com.shop.cart.domain.CartItem;
import com.shop.order.application.OrderPort;
import com.shop.order.domain.Order;
import com.shop.order.domain.OrderItem;
import com.shop.order.domain.OrderStatus;
import com.shop.shared.domain.Money;
import com.shop.shared.domain.OrderId;
import com.shop.shared.domain.Sku;
import com.shop.shared.domain.UserId;
import java.util.Currency;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:aggregate-db;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect"
})
class OrderCartJpaAdapterTest {

    @Autowired
    private OrderPort orderPort;

    @Autowired
    private CartPort cartPort;

    @Test
    void persistsCartAndPurchaseTimeOrderSnapshot() {
        UserId userId = UserId.random();
        Sku sku = Sku.of("AGG-001");
        Money price = Money.of("25.00", Currency.getInstance("USD"));

        cartPort.save(new Cart(userId, List.of(new CartItem(sku, 2, price))));
        Cart reloadedCart = cartPort.loadActiveCart(userId);

        assertThat(reloadedCart.getItems()).hasSize(1);
        assertThat(reloadedCart.getItems().get(0).getQuantity()).isEqualTo(2);

        Order order = new Order(
                OrderId.random(),
                userId,
                List.of(new OrderItem(sku, 2, price))
        );
        Order saved = orderPort.save(order);

        assertThat(saved.getId()).isEqualTo(order.getId());
        assertThat(saved.getStatus()).isEqualTo(OrderStatus.PAYMENT_PENDING);
        assertThat(saved.getTotal()).isEqualTo(Money.of("50.00", Currency.getInstance("USD")));
    }
}
