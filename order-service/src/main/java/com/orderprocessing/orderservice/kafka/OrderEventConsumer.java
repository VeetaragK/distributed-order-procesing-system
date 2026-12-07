package com.orderprocessing.orderservice.kafka;

import com.orderprocessing.orderservice.kafka.dto.InventoryResultEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class OrderEventConsumer {

    private final OrderEventService eventService;

    public OrderEventConsumer(OrderEventService eventService) {
        this.eventService = eventService;
    }

    @KafkaListener(
            topics = "${app.kafka.topics.reservation-result:inventory.reservation-result.v1}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void consumeInventoryResultEvent(InventoryResultEvent event) {
        eventService.handleInventoryResult(event);
    }
}
