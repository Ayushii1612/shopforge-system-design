package com.shop.order.infrastructure;

import com.shop.order.application.OrderPort;
import com.shop.order.domain.Order;
import com.shop.order.domain.OrderItem;
import com.shop.shared.domain.Money;
import com.shop.shared.domain.OrderId;
import com.shop.shared.domain.Sku;
import com.shop.shared.domain.UserId;
import java.util.Currency;
import java.util.List;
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
