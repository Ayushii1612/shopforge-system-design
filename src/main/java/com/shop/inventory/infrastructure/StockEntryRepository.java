package com.shop.inventory.infrastructure;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockEntryRepository extends JpaRepository<StockEntryEntity, UUID> {
    Optional<StockEntryEntity> findBySku(String sku);
}
