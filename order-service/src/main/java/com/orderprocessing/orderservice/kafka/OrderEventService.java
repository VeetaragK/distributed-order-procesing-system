package com.orderprocessing.orderservice.kafka;

import com.orderprocessing.orderservice.dto.UpdateOrderStatusRequest;
import com.orderprocessing.orderservice.entity.OrderStatus;
import com.orderprocessing.orderservice.kafka.dto.InventoryResultEvent;
import com.orderprocessing.orderservice.service.OrderService;
import org.springframework.stereotype.Component;

@Component
public class OrderEventService {

    private final OrderService orderService;

    public OrderEventService(OrderService orderService) {
        this.orderService = orderService;
    }

    public void handleInventoryResult(InventoryResultEvent event) {
        System.out.println("Processing event outcome for Order ID: " + event.orderId());

        try {
            UpdateOrderStatusRequest statusRequest = new UpdateOrderStatusRequest();
            
            if ("RESERVED".equalsIgnoreCase(event.status())) {
                // Map to your success enum value (e.g., CONFIRMED, APPROVED, DELIVERED)
                statusRequest.setStatus(OrderStatus.CONFIRMED); 
                orderService.updateOrderStatus(event.orderId(), statusRequest);
                System.out.println("Order " + event.orderId() + " successfully moved to CONFIRMED.");
            } else {
                // Map to your failure enum value (e.g., REJECTED, CANCELLED, FAILED)
                statusRequest.setStatus(OrderStatus.REJECTED); 
                orderService.updateOrderStatus(event.orderId(), statusRequest);
                System.err.println("Order " + event.orderId() + " moved to REJECTED. Reason: " + event.message());
            }
        } catch (Exception ex) {
            System.err.println("Failed to update status for Order " + event.orderId() + ": " + ex.getMessage());
        }
    }
}
