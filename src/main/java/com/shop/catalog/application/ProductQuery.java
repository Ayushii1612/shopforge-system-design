package com.shop.catalog.application;

import java.util.Objects;

public record ProductQuery(String keyword, String category, Integer minPrice, Integer maxPrice, String sort, int page, int size) {
    public ProductQuery {
        keyword = keyword == null ? "" : keyword.trim();
        category = category == null ? "" : category.trim();
        if (page < 0) {
            throw new IllegalArgumentException("page must be >= 0");
        }
        if (size <= 0) {
            throw new IllegalArgumentException("size must be > 0");
        }
        if (minPrice != null && minPrice < 0) {
            throw new IllegalArgumentException("minPrice must be >= 0");
        }
        if (maxPrice != null && maxPrice < 0) {
            throw new IllegalArgumentException("maxPrice must be >= 0");
        }
        if (minPrice != null && maxPrice != null && minPrice > maxPrice) {
            throw new IllegalArgumentException("minPrice cannot be greater than maxPrice");
        }
        Objects.requireNonNull(sort, "sort must not be null");
    }
}
