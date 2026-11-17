package com.shop.order.domain;

import com.shop.shared.domain.Money;
import com.shop.shared.domain.OrderId;
import com.shop.shared.domain.UserId;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Order {
    private final OrderId id;
    private final UserId userId;
    private final List<OrderItem> items;
    private OrderStatus status;
    private long version;

    public Order(OrderId id, UserId userId, List<OrderItem> items) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.userId = Objects.requireNonNull(userId, "userId must not be null");
        this.items = Collections.unmodifiableList(new ArrayList<>(
                Objects.requireNonNull(items, "items must not be null")
        ));
        if (this.items.isEmpty()) {
            throw new IllegalArgumentException("items must not be empty");
        }
        this.status = OrderStatus.PAYMENT_PENDING;
    }

    public OrderId getId() {
        return id;
    }

    public UserId getUserId() {
        return userId;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public long getVersion() {
        return version;
    }

    public Money getTotal() {
        return items.stream()
                .map(OrderItem::getLineTotal)
                .reduce(Money.zero(items.get(0).getUnitPrice().currency()), Money::add);
    }

    public void transitionTo(OrderStatus newStatus) {
        Objects.requireNonNull(newStatus, "newStatus must not be null");
        if (!isAllowedTransition(this.status, newStatus)) {
            throw new IllegalStateException("Cannot transition order from " + this.status + " to " + newStatus);
        }
        this.status = newStatus;
        this.version++;
    }

    private boolean isAllowedTransition(OrderStatus current, OrderStatus next) {
        return switch (current) {
            case PAYMENT_PENDING -> next == OrderStatus.PAID || next == OrderStatus.CANCELLED;
            case PAID -> next == OrderStatus.SHIPPED || next == OrderStatus.CANCELLED;
            case SHIPPED -> next == OrderStatus.DELIVERED;
            case DELIVERED, CANCELLED -> false;
        };
    }
}
