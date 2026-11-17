package com.shop.inventory.domain;

import com.shop.shared.domain.ReservationId;
import com.shop.shared.domain.Sku;
import java.time.Instant;
import java.util.Objects;

public class Reservation {
    private final ReservationId id;
    private final Sku sku;
    private final int quantity;
    private final Instant expiresAt;
    private ReservationStatus status;

    public Reservation(ReservationId id, Sku sku, int quantity, Instant expiresAt) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.sku = Objects.requireNonNull(sku, "sku must not be null");
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be > 0");
        }
        this.quantity = quantity;
        this.expiresAt = Objects.requireNonNull(expiresAt, "expiresAt must not be null");
        this.status = ReservationStatus.ACTIVE;
    }

    public ReservationId getId() {
        return id;
    }

    public Sku getSku() {
        return sku;
    }

    public int getQuantity() {
        return quantity;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public boolean isExpiredAt(Instant now) {
        return !now.isBefore(expiresAt);
    }

    public void expire() {
        if (status == ReservationStatus.RELEASED || status == ReservationStatus.COMMITTED) {
            return;
        }
        status = ReservationStatus.EXPIRED;
    }

    public void release() {
        if (status == ReservationStatus.RELEASED || status == ReservationStatus.COMMITTED) {
            return;
        }
        status = ReservationStatus.RELEASED;
    }

    public void commit() {
        if (status == ReservationStatus.RELEASED || status == ReservationStatus.COMMITTED) {
            return;
        }
        status = ReservationStatus.COMMITTED;
    }
}
