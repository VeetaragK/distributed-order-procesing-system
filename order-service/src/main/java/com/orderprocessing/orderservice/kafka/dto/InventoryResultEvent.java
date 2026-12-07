package com.orderprocessing.orderservice.kafka.dto;

public record InventoryResultEvent(
        String eventId,
        Long orderId,
        String status,
        String message
) {}
