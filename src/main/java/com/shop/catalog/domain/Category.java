package com.shop.catalog.domain;

import com.shop.shared.domain.CategoryId;
import java.util.Objects;

public class Category {
    private final CategoryId id;
    private final String name;

    public Category(CategoryId id, String name) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.name = normalizeName(name);
    }

    public CategoryId getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    private String normalizeName(String value) {
        Objects.requireNonNull(value, "name must not be null");
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Category name must not be blank");
        }
        return trimmed;
    }
}
