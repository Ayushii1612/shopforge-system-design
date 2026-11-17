package com.shop.cart.domain;

import com.shop.shared.domain.UserId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class Cart {
    private final UserId userId;
    private final List<CartItem> items;

    public Cart(UserId userId, List<CartItem> items) {
        this.userId = Objects.requireNonNull(userId, "userId must not be null");
        this.items = Collections.unmodifiableList(new ArrayList<>(
                Objects.requireNonNull(items, "items must not be null")
        ));
    }

    public UserId getUserId() {
        return userId;
    }

    public List<CartItem> getItems() {
        return items;
    }

    public Optional<CartItem> findItemBySku(com.shop.shared.domain.Sku sku) {
        Objects.requireNonNull(sku, "sku must not be null");
        return items.stream()
                .filter(item -> item.getSku().equals(sku))
                .findFirst();
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }
}
