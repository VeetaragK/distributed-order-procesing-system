package com.orderprocessing.inventory_service.kafka.dto;

import java.util.List;

public record OrderCreatedEvent(
        String eventId,
        Long orderId,
        List<OrderItemEvent> items
) {}
