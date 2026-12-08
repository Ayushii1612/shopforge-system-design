package com.shop.inventory.infrastructure;

import com.shop.inventory.application.InventoryPort;
import com.shop.inventory.domain.Reservation;
import com.shop.inventory.domain.StockEntry;
import com.shop.shared.domain.Sku;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Transactional
public class JpaInventoryAdapter implements InventoryPort {
    private final StockEntryRepository stockRepository;
    private final ReservationRepository reservationRepository;

    public JpaInventoryAdapter(StockEntryRepository stockRepository, ReservationRepository reservationRepository) {
        this.stockRepository = stockRepository;
        this.reservationRepository = reservationRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<StockEntry> findStock(Sku sku) {
        return stockRepository.findBySku(sku.value())
                .map(entity -> new StockEntry(Sku.of(entity.getSku()), entity.getAvailable(), entity.getReserved()));
    }

    @Override
    public void saveStock(StockEntry stock) {
        StockEntryEntity entity = stockRepository.findBySku(stock.getSku().value())
                .orElseGet(() -> new StockEntryEntity(
                        UUID.randomUUID(),
                        stock.getSku().value(),
                        stock.getAvailable(),
                        stock.getReserved()
                ));
        entity.setAvailable(stock.getAvailable());
        entity.setReserved(stock.getReserved());
        stockRepository.save(entity);
    }

    @Override
    public boolean reserve(Sku sku, int quantity) {
        Optional<StockEntryEntity> result = stockRepository.findBySku(sku.value());
        if (result.isEmpty()) {
            return false;
        }
        StockEntryEntity entity = result.get();
        StockEntry stock = new StockEntry(sku, entity.getAvailable(), entity.getReserved());
        if (!stock.reserve(quantity)) {
            return false;
        }
        entity.setAvailable(stock.getAvailable());
        entity.setReserved(stock.getReserved());
        stockRepository.save(entity);
        return true;
    }

    @Override
    public void release(Sku sku, int quantity) {
        StockEntryEntity entity = stockRepository.findBySku(sku.value())
                .orElseThrow(() -> new IllegalStateException("Stock not found for sku " + sku.value()));
        StockEntry stock = new StockEntry(sku, entity.getAvailable(), entity.getReserved());
        stock.release(quantity);
        entity.setAvailable(stock.getAvailable());
        entity.setReserved(stock.getReserved());
        stockRepository.save(entity);
    }

    @Override
    public void commit(Sku sku, int quantity) {
        StockEntryEntity entity = stockRepository.findBySku(sku.value())
                .orElseThrow(() -> new IllegalStateException("Stock not found for sku " + sku.value()));
        StockEntry stock = new StockEntry(sku, entity.getAvailable(), entity.getReserved());
        stock.commit(quantity);
        entity.setAvailable(stock.getAvailable());
        entity.setReserved(stock.getReserved());
        stockRepository.save(entity);
    }

    @Override
    public void saveReservation(Reservation reservation) {
        ReservationEntity entity = new ReservationEntity(
                reservation.getId().value(),
                reservation.getSku().value(),
                reservation.getQuantity(),
                reservation.getExpiresAt(),
                reservation.getStatus().name()
        );
        reservationRepository.save(entity);
    }
}
