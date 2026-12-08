package com.shop.catalog.infrastructure;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.shop.catalog.application.CatalogQueryPort;
import com.shop.catalog.domain.Product;
import com.shop.catalog.domain.ProductVariant;
import com.shop.shared.domain.CategoryId;
import com.shop.shared.domain.Money;
import com.shop.shared.domain.ProductId;
import com.shop.shared.domain.Sku;
import java.util.Currency;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class CatalogControllerTest {

    @Test
    void searchesCatalogProducts() throws Exception {
        CatalogQueryPort catalog = Mockito.mock(CatalogQueryPort.class);
        Product product = new Product(
                ProductId.random(),
                "Wireless Mouse",
                new CategoryId(UUID.randomUUID()),
                List.of(new ProductVariant(
                        Sku.of("MOUSE-01"),
                        "Black",
                        Money.of("49.99", Currency.getInstance("USD")),
                        12
                ))
        );
        when(catalog.search(any())).thenReturn(List.of(product));

        MockMvc mockMvc = MockMvcBuilders
                .standaloneSetup(new CatalogController(catalog))
                .build();

        mockMvc.perform(get("/api/v1/catalog/products")
                        .param("keyword", "mouse")
                        .param("page", "0")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Wireless Mouse"))
                .andExpect(jsonPath("$[0].variants[0].sku").value("MOUSE-01"));
    }
}
