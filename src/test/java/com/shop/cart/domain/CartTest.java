package com.shop.cart.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.shop.shared.domain.Money;
import com.shop.shared.domain.Sku;
import com.shop.shared.domain.UserId;
import java.util.Currency;
import java.util.List;
import org.junit.jupiter.api.Test;

class CartTest {

    @Test
    void findsExistingItem() {
        Cart cart = new Cart(UserId.random(), List.of(
                new CartItem(Sku.of("MOUSE-01"), 2, Money.of("49.99", Currency.getInstance("USD")))
        ));

        assertThat(cart.findItemBySku(Sku.of("MOUSE-01"))).isPresent();
    }

    @Test
    void rejectsInvalidQuantity() {
        assertThatThrownBy(() -> new CartItem(Sku.of("MOUSE-01"), 0, Money.of("49.99", Currency.getInstance("USD"))))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
