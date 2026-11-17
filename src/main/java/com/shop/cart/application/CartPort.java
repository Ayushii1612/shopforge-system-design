package com.shop.cart.application;

import com.shop.cart.domain.Cart;
import com.shop.shared.domain.UserId;

public interface CartPort {
    Cart loadActiveCart(UserId userId);

    void save(Cart cart);
}
