package com.orderprocessing.inventory_service.kafka.dto;

public record OrderItemEvent(
        String sku,
        Integer quantity
) {}
