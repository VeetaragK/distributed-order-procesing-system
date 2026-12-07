
package com.orderprocessing.orderservice.mapper;

import com.orderprocessing.orderservice.dto.OrderResponse;
import com.orderprocessing.orderservice.entity.Order;
import com.orderprocessing.orderservice.entity.OrderItem;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class OrderMapper {

    public OrderResponse toResponse(Order order) {

        OrderResponse response = new OrderResponse();

        response.setOrderId(order.getId());
        response.setCustomerId(order.getCustomerId());
        response.setStatus(order.getStatus());
        response.setCreatedAt(order.getCreatedAt());

        response.setItems(
            order.getItems().stream()
            .map(this::toItemResponse)
            .collect(Collectors.toList())
        );

        return response;
    }

    private OrderResponse.OrderItemResponse toItemResponse(OrderItem item) {

        OrderResponse.OrderItemResponse response = new OrderResponse.OrderItemResponse();

        response.setSku(item.getSku());
        response.setQuantity(item.getQuantity());

        return response;
    }
}
