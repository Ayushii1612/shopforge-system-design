package com.shop.inventory.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;

import com.shop.inventory.application.InventoryPort;
import com.shop.inventory.domain.Reservation;
import com.shop.inventory.domain.ReservationStatus;
import com.shop.inventory.domain.StockEntry;
import com.shop.shared.domain.ReservationId;
import com.shop.shared.domain.Sku;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:cleanupdb;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
        "app.jwt.secret=test-secret-key-that-is-at-least-32-characters-long",
        "app.payment.webhook.secret=test-webhook-secret"
})
class ReservationCleanupTest {

    @Autowired
    private InventoryPort inventoryPort;

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private ReservationCleanupJob cleanupJob;

    @Test
    void expiresReservationAndRestoresStockExactlyOnce() {
        Sku sku = Sku.of("TTL-MOUSE-01");
        inventoryPort.saveStock(new StockEntry(sku, 3, 0));
        assertThat(inventoryPort.reserve(sku, 2)).isTrue();

        Reservation reservation = new Reservation(
                ReservationId.random(),
                sku,
                2,
                Instant.now().minusSeconds(30)
        );
        inventoryPort.saveReservation(reservation);

        int first = cleanupJob.releaseExpired(Instant.now());
        int duplicate = cleanupJob.releaseExpired(Instant.now());

        assertThat(first).isEqualTo(1);
        assertThat(duplicate).isZero();
        assertThat(inventoryPort.findStock(sku))
                .hasValueSatisfying(stock -> {
                    assertThat(stock.getAvailable()).isEqualTo(3);
                    assertThat(stock.getReserved()).isZero();
                });
        assertThat(reservationRepository.findById(reservation.getId().value()))
                .hasValueSatisfying(entity -> assertThat(entity.getStatus()).isEqualTo(ReservationStatus.EXPIRED.name()));
    }
}
