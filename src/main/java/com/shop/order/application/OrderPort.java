package com.shop.order.application;

import com.shop.order.domain.Order;
import com.shop.shared.domain.OrderId;
import java.util.Optional;

public interface OrderPort {
    Order save(Order order);

    Optional<Order> findById(OrderId id);
}
