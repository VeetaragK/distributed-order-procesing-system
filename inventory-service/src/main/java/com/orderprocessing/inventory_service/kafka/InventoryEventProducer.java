package com.orderprocessing.inventory_service.kafka;

import com.orderprocessing.inventory_service.kafka.dto
        .InventoryResultEvent;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class InventoryEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${app.kafka.topics.reservation-result:inventory.reservation-result.v1}")
    private String resultTopic;

    public InventoryEventProducer(
            KafkaTemplate<String, Object> kafkaTemplate
    ) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishReservationResult(
            InventoryResultEvent event
    ) {
        kafkaTemplate.send(
                resultTopic,
                String.valueOf(event.orderId()),
                event
        );
    }
}
