package com.orderprocessing.orderservice.kafka.dto;

public record OrderItemEvent(
        String sku,
        Integer quantity
) {}
