package com.orderprocessing.inventory_service.repository;

import com.orderprocessing.inventory_service.entity.InventoryReservation;
import com.orderprocessing.inventory_service.enums.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InventoryReservationRepository
        extends JpaRepository<InventoryReservation, Long> {

    Optional<InventoryReservation> findByOrderIdAndSku(
            Long orderId,
            String sku
    );

    List<InventoryReservation> findByOrderId(Long orderId);

    List<InventoryReservation> findByOrderIdAndStatus(
            Long orderId,
            ReservationStatus status
    );
}

