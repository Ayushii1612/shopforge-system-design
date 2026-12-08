package com.shop.catalog.infrastructure;

import java.util.List;
import java.util.UUID;

public record CatalogProductDto(UUID id, String name, UUID categoryId, List<CatalogVariantDto> variants) {
}
