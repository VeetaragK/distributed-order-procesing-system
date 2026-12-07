package com.orderprocessing.inventory_service.kafka;

import com.orderprocessing.inventory_service.kafka.dto.OrderCreatedEvent;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class InventoryEventConsumer {

    private final InventoryEventService eventHandler;

    public InventoryEventConsumer(
            InventoryEventService eventHandler
    ) {
        this.eventHandler = eventHandler;
    }

    @KafkaListener(
            topics = "${app.kafka.topics.order-created:order.created.v1}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void consumeOrderCreatedEvent(
            OrderCreatedEvent event
    ) {
        eventHandler.handleOrderCreated(event);
    }
}
