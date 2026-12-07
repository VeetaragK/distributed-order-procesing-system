package com.orderprocessing.inventory_service.kafka;

import com.orderprocessing.inventory_service.dto.ReservationRequest;
import com.orderprocessing.inventory_service.dto.ReservationResponse;
import com.orderprocessing.inventory_service.kafka.dto.*;
import com.orderprocessing.inventory_service.service.InventoryService;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.UUID;

import java.util.ArrayList;
import java.util.List;

@Component
public class InventoryEventService {

    private final InventoryService inventoryService;
    private final InventoryEventProducer eventProducer;
    private static final Logger log = LoggerFactory.getLogger(InventoryEventService.class);

    public InventoryEventService(InventoryService inventoryService, InventoryEventProducer eventProducer) {
        this.inventoryService = inventoryService;
        this.eventProducer = eventProducer;
    }

    
    public void handleOrderCreated(OrderCreatedEvent event) {

        log.info("Received order event. Event ID: {}, Order ID: {}",
            event.eventId(), event.orderId());

        List<String> reservedSkus = new ArrayList<>();

        try {
            for (OrderItemEvent item : event.items()) {

                ReservationRequest request = new ReservationRequest(
                    event.orderId(),
                    item.sku(),
                    item.quantity()
                );

                ReservationResponse response =
                    inventoryService.reserveStock(request);

                // Track every successfully reserved item,
                // including reservations that already existed.
                if (response.newlyReserved()) {
                    reservedSkus.add(item.sku());
                }

                log.info("Reservation processed. Order ID: {}, SKU: {}, Message: {}",
                    event.orderId(), item.sku(), response.message());
            }

            publishResult(
                event.orderId(),
                "RESERVED",
                "All inventory items successfully reserved"
            );

        } catch (Exception ex) {

            log.error("Inventory reservation failed for Order ID: {}",event.orderId(), ex);

            boolean compensationSucceeded = true;

            // Release previously reserved items.
            for (int i = reservedSkus.size() - 1; i >= 0; i--) {

                String sku = reservedSkus.get(i);

                try {
                    inventoryService.releaseStock(event.orderId(), sku);

                    log.info("Compensation successful. Order ID: {}, SKU: {}",event.orderId(), sku);
                } catch (Exception releaseEx) {
                    compensationSucceeded = false;

                    log.error("Compensation failed. Order ID: {}, SKU: {}",event.orderId(), sku, releaseEx);
                }
            }

            String message = compensationSucceeded
                ? "Inventory reservation failed. Previous reservations released: "+ ex.getMessage()
                : "Inventory reservation failed and compensation was incomplete. "+ ex.getMessage();

            publishResult(
                event.orderId(),
                "REJECTED",
                message
            );
        }
    }


    private void publishResult(
        Long orderId,
        String status,
        String message
    ) {

        InventoryResultEvent result =
            new InventoryResultEvent(
                UUID.randomUUID().toString(),
                orderId,
                status,
                message
            );

        eventProducer.publishReservationResult(result);
    }
}