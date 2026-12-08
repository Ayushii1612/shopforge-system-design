package com.shop.cart.infrastructure;

import com.shop.cart.application.CartPort;
import com.shop.cart.domain.Cart;
import com.shop.cart.domain.CartItem;
import com.shop.shared.domain.Money;
import com.shop.shared.domain.Sku;
import com.shop.shared.domain.UserId;
import jakarta.validation.Valid;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/cart")
public class CartController {
    private final CartPort cartPort;

    public CartController(CartPort cartPort) {
        this.cartPort = cartPort;
    }

    @GetMapping
    public CartResponseDto getCart(@RequestHeader("X-User-Id") UUID userId) {
        return toDto(cartPort.loadActiveCart(new UserId(userId)));
    }

    @PostMapping("/items")
    public CartResponseDto addItem(
            @RequestHeader("X-User-Id") UUID userId,
            @Valid @RequestBody CartItemRequest request
    ) {
        UserId id = new UserId(userId);
        Cart cart = cartPort.loadActiveCart(id);
        Sku sku = Sku.of(request.sku());
        List<CartItem> items = new ArrayList<>();

        boolean replaced = false;
        for (CartItem item : cart.getItems()) {
            if (item.getSku().equals(sku)) {
                items.add(new CartItem(sku, item.getQuantity() + request.quantity(), money(request)));
                replaced = true;
            } else {
                items.add(item);
            }
        }
        if (!replaced) {
            items.add(new CartItem(sku, request.quantity(), money(request)));
        }

        Cart updated = new Cart(id, items);
        cartPort.save(updated);
        return toDto(updated);
    }

    @PutMapping("/items/{sku}")
    public CartResponseDto updateItem(
            @RequestHeader("X-User-Id") UUID userId,
            @PathVariable String sku,
            @Valid @RequestBody CartItemRequest request
    ) {
        UserId id = new UserId(userId);
        Cart cart = cartPort.loadActiveCart(id);
        Sku target = Sku.of(sku);
        List<CartItem> items = cart.getItems().stream()
                .filter(item -> !item.getSku().equals(target))
                .collect(java.util.stream.Collectors.toCollection(ArrayList::new));
        items.add(new CartItem(target, request.quantity(), money(request)));
        Cart updated = new Cart(id, items);
        cartPort.save(updated);
        return toDto(updated);
    }

    @DeleteMapping("/items/{sku}")
    public CartResponseDto removeItem(
            @RequestHeader("X-User-Id") UUID userId,
            @PathVariable String sku
    ) {
        UserId id = new UserId(userId);
        Cart cart = cartPort.loadActiveCart(id);
        Sku target = Sku.of(sku);
        List<CartItem> items = cart.getItems().stream()
                .filter(item -> !item.getSku().equals(target))
                .toList();
        Cart updated = new Cart(id, items);
        cartPort.save(updated);
        return toDto(updated);
    }

    private Money money(CartItemRequest request) {
        return Money.of(request.unitPrice(), Currency.getInstance(request.currency()));
    }

    private CartResponseDto toDto(Cart cart) {
        List<CartItemResponseDto> items = cart.getItems().stream()
                .map(item -> new CartItemResponseDto(
                        item.getSku().value(),
                        item.getQuantity(),
                        item.getUnitPrice().amount(),
                        item.getUnitPrice().currency().getCurrencyCode(),
                        item.getLineTotal().amount()
                ))
                .toList();
        return new CartResponseDto(items);
    }
}
