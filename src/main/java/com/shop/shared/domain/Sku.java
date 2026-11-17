package com.shop.shared.domain;

import java.util.Locale;
import java.util.Objects;

public record Sku(String value) {
    public Sku {
        Objects.requireNonNull(value, "value must not be null");
        String normalized = value.trim();
        if (normalized.isBlank()) {
            throw new IllegalArgumentException("SKU must not be blank");
        }
        value = normalized.toUpperCase(Locale.ROOT);
    }

    public static Sku of(String value) {
        return new Sku(value);
    }
}
