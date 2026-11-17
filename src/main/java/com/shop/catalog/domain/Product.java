package com.shop.catalog.domain;

import com.shop.shared.domain.CategoryId;
import com.shop.shared.domain.ProductId;
import com.shop.shared.domain.Sku;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class Product {
    private final ProductId id;
    private final String name;
    private final CategoryId categoryId;
    private final List<ProductVariant> variants;

    public Product(ProductId id, String name, CategoryId categoryId, List<ProductVariant> variants) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.name = normalizeName(name);
        this.categoryId = Objects.requireNonNull(categoryId, "categoryId must not be null");
        this.variants = Collections.unmodifiableList(new ArrayList<>(
                Objects.requireNonNull(variants, "variants must not be null")
        ));
    }

    public ProductId getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public CategoryId getCategoryId() {
        return categoryId;
    }

    public List<ProductVariant> getVariants() {
        return variants;
    }

    public Optional<ProductVariant> findVariantBySku(Sku sku) {
        Objects.requireNonNull(sku, "sku must not be null");
        return variants.stream()
                .filter(variant -> variant.getSku().equals(sku))
                .findFirst();
    }

    private String normalizeName(String value) {
        Objects.requireNonNull(value, "name must not be null");
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Product name must not be blank");
        }
        return trimmed;
    }
}
