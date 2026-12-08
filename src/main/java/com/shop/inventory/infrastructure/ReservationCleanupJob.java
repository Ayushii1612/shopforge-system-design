package com.shop.inventory.infrastructure;

import com.shop.inventory.application.InventoryPort;
import com.shop.shared.domain.Sku;
import java.time.Instant;
import java.util.List;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class ReservationCleanupJob {
    private final ReservationRepository reservationRepository;
    private final InventoryPort inventoryPort;

    public ReservationCleanupJob(ReservationRepository reservationRepository, InventoryPort inventoryPort) {
        this.reservationRepository = reservationRepository;
        this.inventoryPort = inventoryPort;
    }

    @Scheduled(fixedDelayString = "${app.inventory.cleanup-delay-ms:60000}")
    public void scheduledCleanup() {
        releaseExpired(Instant.now());
    }

    @Transactional
    public int releaseExpired(Instant now) {
        List<ReservationEntity> expired = reservationRepository
                .findByStatusAndExpiresAtLessThanEqual("ACTIVE", now);

        int released = 0;
        for (ReservationEntity reservation : expired) {
            if (!"ACTIVE".equals(reservation.getStatus())) {
                continue;
            }
            inventoryPort.release(Sku.of(reservation.getSku()), reservation.getQuantity());
            reservation.setStatus("EXPIRED");
            reservationRepository.save(reservation);
            released++;
        }
        return released;
    }
}
