package com.shop.inventory.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;

import com.shop.inventory.application.InventoryPort;
import com.shop.shared.domain.Sku;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:inventorydb;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect"
})
class InventoryJpaAdapterTest {

    @Autowired
    private InventoryPort inventoryPort;

    @Test
    void reservesStockThroughJpaAdapter() {
        Sku sku = Sku.of("JPA-MOUSE-01");

        inventoryPort.saveStock(new com.shop.inventory.domain.StockEntry(sku, 5, 0));

        assertThat(inventoryPort.reserve(sku, 3)).isTrue();
        assertThat(inventoryPort.findStock(sku)).hasValueSatisfying(stock -> {
            assertThat(stock.getAvailable()).isEqualTo(2);
            assertThat(stock.getReserved()).isEqualTo(3);
        });
    }
}
