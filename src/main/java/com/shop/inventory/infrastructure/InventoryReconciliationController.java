package com.shop.inventory.infrastructure;

import java.time.Instant;
import java.util.Map;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/inventory")
public class InventoryReconciliationController {
    private final ReservationCleanupJob cleanupJob;

    public InventoryReconciliationController(ReservationCleanupJob cleanupJob) {
        this.cleanupJob = cleanupJob;
    }

    @PostMapping("/reconcile")
    public Map<String, Object> reconcile() {
        int released = cleanupJob.releaseExpired(Instant.now());
        return Map.of("expiredReservationsReleased", released);
    }
}
