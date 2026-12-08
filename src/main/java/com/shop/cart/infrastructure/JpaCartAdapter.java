package com.shop.cart.infrastructure;

import com.shop.cart.application.CartPort;
import com.shop.cart.domain.Cart;
import com.shop.cart.domain.CartItem;
import com.shop.shared.domain.Money;
import com.shop.shared.domain.Sku;
import com.shop.shared.domain.UserId;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Transactional
public class JpaCartAdapter implements CartPort {
    private final CartRepository repository;

    public JpaCartAdapter(CartRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public Cart loadActiveCart(UserId userId) {
        CartEntity entity = repository.findByUserId(userId.value())
                .orElse(null);
        if (entity == null) {
            return new Cart(userId, List.of());
        }
        List<CartItem> items = new ArrayList<>();
        for (CartItemEntity item : entity.getItems()) {
            items.add(new CartItem(
                    Sku.of(item.getSku()),
                    item.getQuantity(),
                    Money.of(item.getUnitPrice(), Currency.getInstance(item.getCurrency()))
            ));
        }
        return new Cart(userId, items);
    }

    @Override
    public void save(Cart cart) {
        CartEntity entity = repository.findByUserId(cart.getUserId().value())
                .orElseGet(() -> new CartEntity(UUID.randomUUID(), cart.getUserId().value()));
        List<CartItemEntity> items = cart.getItems().stream()
                .map(item -> new CartItemEntity(
                        UUID.randomUUID(),
                        item.getSku().value(),
                        item.getQuantity(),
                        item.getUnitPrice().amount(),
                        item.getUnitPrice().currency().getCurrencyCode()
                ))
                .toList();
        entity.replaceItems(items);
        repository.save(entity);
    }
}
