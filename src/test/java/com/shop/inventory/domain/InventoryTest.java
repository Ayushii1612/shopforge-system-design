package com.shop.inventory.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.shop.shared.domain.ReservationId;
import com.shop.shared.domain.Sku;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class InventoryTest {

    @Test
    void reserveOnlyWhenAvailable() {
        StockEntry stock = new StockEntry(Sku.of("MOUSE-01"), 10, 0);

        assertThat(stock.reserve(7)).isTrue();
        assertThat(stock.getAvailable()).isEqualTo(3);
        assertThat(stock.getReserved()).isEqualTo(7);
    }

    @Test
    void rejectReservationWhenStockIsInsufficient() {
        StockEntry stock = new StockEntry(Sku.of("MOUSE-01"), 3, 0);

        assertThat(stock.reserve(4)).isFalse();
        assertThat(stock.getAvailable()).isEqualTo(3);
    }

    @Test
    void reservationExpiresWhenTimePasses() {
        Reservation reservation = new Reservation(ReservationId.random(), Sku.of("MOUSE-01"), 2, Instant.now().minusSeconds(1));

        assertThat(reservation.isExpiredAt(Instant.now())).isTrue();
        reservation.expire();
        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.EXPIRED);
    }

    @Test
    void releaseAndCommitHaveBoundaryChecks() {
        StockEntry stock = new StockEntry(Sku.of("MOUSE-01"), 0, 4);

        stock.commit(2);
        assertThat(stock.getReserved()).isEqualTo(2);

        assertThatThrownBy(() -> stock.release(10))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
