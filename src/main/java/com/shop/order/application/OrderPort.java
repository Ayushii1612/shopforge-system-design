package com.shop.order.application;

import com.shop.order.domain.Order;

public interface OrderPort {
    Order save(Order order);
}
