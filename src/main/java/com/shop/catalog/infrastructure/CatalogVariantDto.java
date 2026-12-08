package com.shop.catalog.infrastructure;

import java.math.BigDecimal;

public record CatalogVariantDto(String sku, String name, BigDecimal price, String currency, int stockCount) {
}
