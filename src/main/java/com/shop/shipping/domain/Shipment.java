package com.shop.shipping.domain;

import com.shop.shared.domain.Money;
import com.shop.shared.domain.ShipmentId;
import java.util.Objects;

public class Shipment {
    private final ShipmentId id;
    private final String address;
    private final ShippingMethod method;
    private final Money cost;
    private ShippingStatus status;

    public Shipment(ShipmentId id, String address, ShippingMethod method, Money cost) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.address = normalizeAddress(address);
        this.method = Objects.requireNonNull(method, "method must not be null");
        this.cost = Objects.requireNonNull(cost, "cost must not be null");
        this.status = ShippingStatus.QUOTED;
    }

    public ShipmentId getId() {
        return id;
    }

    public String getAddress() {
        return address;
    }

    public ShippingMethod getMethod() {
        return method;
    }

    public Money getCost() {
        return cost;
    }

    public ShippingStatus getStatus() {
        return status;
    }

    public void transitionTo(ShippingStatus newStatus) {
        Objects.requireNonNull(newStatus, "newStatus must not be null");
        if (!isAllowedTransition(this.status, newStatus)) {
            throw new IllegalStateException("Cannot transition shipment from " + this.status + " to " + newStatus);
        }
        this.status = newStatus;
    }

    private boolean isAllowedTransition(ShippingStatus current, ShippingStatus next) {
        return switch (current) {
            case QUOTED -> next == ShippingStatus.PICKED_UP || next == ShippingStatus.CANCELLED;
            case PICKED_UP -> next == ShippingStatus.IN_TRANSIT || next == ShippingStatus.CANCELLED;
            case IN_TRANSIT -> next == ShippingStatus.DELIVERED || next == ShippingStatus.CANCELLED;
            case DELIVERED, CANCELLED -> false;
        };
    }

    private String normalizeAddress(String value) {
        Objects.requireNonNull(value, "address must not be null");
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("address must not be blank");
        }
        return trimmed;
    }
}
