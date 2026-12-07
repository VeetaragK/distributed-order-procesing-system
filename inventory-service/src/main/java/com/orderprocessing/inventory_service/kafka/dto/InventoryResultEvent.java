package com.orderprocessing.inventory_service.kafka.dto;

public record InventoryResultEvent(
        String eventId,
        Long orderId,
        String status,
        String message
) {}
