package com.shop.inventory.application;

import com.shop.inventory.domain.Reservation;
import com.shop.inventory.domain.StockEntry;
import com.shop.shared.domain.Sku;
import java.util.Optional;

public interface InventoryPort {
    Optional<StockEntry> findStock(Sku sku);

    void saveStock(StockEntry stock);

    boolean reserve(Sku sku, int quantity);

    void release(Sku sku, int quantity);

    void commit(Sku sku, int quantity);

    void saveReservation(Reservation reservation);
}
