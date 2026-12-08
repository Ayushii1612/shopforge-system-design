package com.shop.inventory.infrastructure;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservationRepository extends JpaRepository<ReservationEntity, UUID> {
    List<ReservationEntity> findByStatusAndExpiresAtBefore(String status, Instant expiresBefore);

    List<ReservationEntity> findByStatusAndExpiresAtLessThanEqual(String status, Instant expiresBefore);
}
