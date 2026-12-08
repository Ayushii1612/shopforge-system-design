package com.shop.order.infrastructure;

import com.shop.order.application.OrderPort;
import com.shop.order.domain.Order;
import com.shop.order.domain.OrderItem;
import com.shop.shared.domain.Money;
import com.shop.shared.domain.OrderId;
import com.shop.shared.domain.Sku;
import com.shop.shared.domain.UserId;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Transactional
public class JpaOrderAdapter implements OrderPort {
    private final OrderRepository repository;

    public JpaOrderAdapter(OrderRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Order> findById(OrderId id) {
        return repository.findById(id.value()).map(entity -> {
            List<OrderItem> items = new ArrayList<>();
            for (OrderItemEntity item : entity.getItems()) {
                items.add(new OrderItem(
                        Sku.of(item.getSku()),
                        item.getQuantity(),
                        Money.of(item.getUnitPriceSnapshot(), Currency.getInstance(item.getCurrency()))
                ));
            }
            Order order = new Order(new OrderId(entity.getId()), new UserId(entity.getUserId()), items);
            switch (entity.getStatus()) {
                case PAID -> order.transitionTo(com.shop.order.domain.OrderStatus.PAID);
                case SHIPPED -> {
                    order.transitionTo(com.shop.order.domain.OrderStatus.PAID);
                    order.transitionTo(com.shop.order.domain.OrderStatus.SHIPPED);
                }
                case DELIVERED -> {
                    order.transitionTo(com.shop.order.domain.OrderStatus.PAID);
                    order.transitionTo(com.shop.order.domain.OrderStatus.SHIPPED);
                    order.transitionTo(com.shop.order.domain.OrderStatus.DELIVERED);
                }
                case CANCELLED -> order.transitionTo(com.shop.order.domain.OrderStatus.CANCELLED);
                case PAYMENT_PENDING -> {
                }
            }
            return order;
        });
    }

    @Override
    public Order save(Order order) {
        OrderEntity entity = repository.findById(order.getId().value())
                .orElseGet(() -> new OrderEntity(
                        order.getId().value(),
                        order.getUserId().value(),
                        order.getStatus()
                ));
        entity.setStatus(order.getStatus());

        List<OrderItemEntity> items = order.getItems().stream()
                .map(item -> new OrderItemEntity(
                        UUID.randomUUID(),
                        item.getSku().value(),
                        item.getQuantity(),
                        item.getUnitPrice().amount(),
                        item.getUnitPrice().currency().getCurrencyCode()
                ))
                .toList();
        entity.replaceItems(items);
        repository.save(entity);
        return order;
    }
}
