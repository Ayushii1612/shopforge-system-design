package com.shop.catalog.infrastructure;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class CatalogDataInitializer implements ApplicationRunner {
    private final ProductRepository repository;

    public CatalogDataInitializer(ProductRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (repository.count() > 0) {
            return;
        }

        seed("Wireless mouse", "MOUSE-01", "Graphite", "49.99", 18);
        seed("Mechanical keyboard", "KEYBOARD-01", "Aluminum", "129.00", 12);
        seed("Desktop monitor", "MONITOR-27", "27 inch", "349.00", 8);
        seed("USB-C charger", "CHARGER-65", "65 watt", "59.00", 24);
        seed("Studio headphones", "AUDIO-01", "Sand", "189.00", 10);
        seed("Portable speaker", "SPEAKER-01", "Black", "79.00", 16);
        seed("Laptop stand", "STAND-01", "Brushed silver", "89.00", 20);
        seed("Desk lamp", "LAMP-01", "Warm light", "69.00", 14);
    }

    private void seed(String name, String sku, String variantName, String price, int stock) {
        UUID productId = UUID.nameUUIDFromBytes(("product:" + sku).getBytes(java.nio.charset.StandardCharsets.UTF_8));
        UUID categoryId = UUID.nameUUIDFromBytes("category:tech".getBytes(java.nio.charset.StandardCharsets.UTF_8));
        ProductEntity product = new ProductEntity(productId, name, categoryId);
        product.replaceVariants(List.of(new ProductVariantEntity(
                UUID.nameUUIDFromBytes(("variant:" + sku).getBytes(java.nio.charset.StandardCharsets.UTF_8)),
                sku,
                variantName,
                new BigDecimal(price),
                "USD",
                stock
        )));
        repository.save(product);
    }
}
