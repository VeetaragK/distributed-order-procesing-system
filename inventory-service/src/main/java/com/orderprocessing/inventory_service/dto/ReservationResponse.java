package com.orderprocessing.inventory_service.dto;

import com.orderprocessing.inventory_service.enums.ReservationStatus;

public record ReservationResponse(
        Long orderId,
        String sku,
        Integer quantity,
        ReservationStatus status,
        String message,
        boolean newlyReserved
) {}
