package com.shop.catalog.domain;

import com.shop.shared.domain.Money;
import com.shop.shared.domain.Sku;
import java.util.Objects;

public class ProductVariant {
    private final Sku sku;
    private final String name;
    private final Money price;
    private final int stockCount;

    public ProductVariant(Sku sku, String name, Money price, int stockCount) {
        this.sku = Objects.requireNonNull(sku, "sku must not be null");
        this.name = normalizeName(name);
        this.price = Objects.requireNonNull(price, "price must not be null");
        if (stockCount < 0) {
            throw new IllegalArgumentException("stockCount must be >= 0");
        }
        this.stockCount = stockCount;
    }

    public Sku getSku() {
        return sku;
    }

    public String getName() {
        return name;
    }

    public Money getPrice() {
        return price;
    }

    public int getStockCount() {
        return stockCount;
    }

    public boolean isAvailable(int requestedQuantity) {
        return requestedQuantity > 0 && stockCount >= requestedQuantity;
    }

    private String normalizeName(String value) {
        Objects.requireNonNull(value, "name must not be null");
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Variant name must not be blank");
        }
        return trimmed;
    }
}
