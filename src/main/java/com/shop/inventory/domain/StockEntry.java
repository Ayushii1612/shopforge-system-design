package com.shop.inventory.domain;

import com.shop.shared.domain.Sku;
import java.util.Objects;

public class StockEntry {
    private final Sku sku;
    private int available;
    private int reserved;
    private long version;

    public StockEntry(Sku sku, int available, int reserved) {
        this.sku = Objects.requireNonNull(sku, "sku must not be null");
        if (available < 0) {
            throw new IllegalArgumentException("available must be >= 0");
        }
        if (reserved < 0) {
            throw new IllegalArgumentException("reserved must be >= 0");
        }
        this.available = available;
        this.reserved = reserved;
    }

    public Sku getSku() {
        return sku;
    }

    public int getAvailable() {
        return available;
    }

    public int getReserved() {
        return reserved;
    }

    public long getVersion() {
        return version;
    }

    public synchronized boolean reserve(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be > 0");
        }
        if (available < quantity) {
            return false;
        }
        available -= quantity;
        reserved += quantity;
        version++;
        return true;
    }

    public synchronized void release(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be > 0");
        }
        if (reserved < quantity) {
            throw new IllegalArgumentException("cannot release more than reserved");
        }
        reserved -= quantity;
        available += quantity;
        version++;
    }

    public synchronized void commit(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be > 0");
        }
        if (reserved < quantity) {
            throw new IllegalArgumentException("cannot commit more than reserved");
        }
        reserved -= quantity;
        version++;
    }
}
