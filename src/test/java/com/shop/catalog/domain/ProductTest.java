package com.shop.catalog.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.shop.shared.domain.CategoryId;
import com.shop.shared.domain.Money;
import com.shop.shared.domain.ProductId;
import com.shop.shared.domain.Sku;
import java.util.List;
import java.util.Currency;
import org.junit.jupiter.api.Test;

class ProductTest {

    @Test
    void findsVariantBySku() {
        Product product = new Product(
                ProductId.random(),
                "Wireless Mouse",
                CategoryId.random(),
                List.of(new ProductVariant(Sku.of("MOUSE-01"), "Black", Money.of("49.99", Currency.getInstance("USD")), 10))
        );

        assertThat(product.findVariantBySku(Sku.of("MOUSE-01"))).isPresent();
    }

    @Test
    void rejectsBlankProductName() {
        assertThatThrownBy(() -> new Product(
                ProductId.random(),
                "  ",
                CategoryId.random(),
                List.of()))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
