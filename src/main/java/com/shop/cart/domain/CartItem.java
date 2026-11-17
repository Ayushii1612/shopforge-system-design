package com.shop.cart.domain;

import com.shop.shared.domain.Money;
import com.shop.shared.domain.Sku;
import java.util.Objects;

public class CartItem {
    private final Sku sku;
    private final int quantity;
    private final Money unitPrice;

    public CartItem(Sku sku, int quantity, Money unitPrice) {
        this.sku = Objects.requireNonNull(sku, "sku must not be null");
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be > 0");
        }
        this.quantity = quantity;
        this.unitPrice = Objects.requireNonNull(unitPrice, "unitPrice must not be null");
    }

    public Sku getSku() {
        return sku;
    }

    public int getQuantity() {
        return quantity;
    }

    public Money getUnitPrice() {
        return unitPrice;
    }

    public Money getLineTotal() {
        return unitPrice.multiply(java.math.BigDecimal.valueOf(quantity));
    }
}
