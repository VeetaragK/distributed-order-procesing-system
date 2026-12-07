package com.orderprocessing.orderservice.service;

import com.orderprocessing.orderservice.dto.CreateOrderRequest;
import com.orderprocessing.orderservice.dto.OrderResponse;
import com.orderprocessing.orderservice.dto.UpdateOrderStatusRequest;
import com.orderprocessing.orderservice.entity.Order;
import com.orderprocessing.orderservice.entity.OrderItem;
import com.orderprocessing.orderservice.entity.OrderStatus;
import com.orderprocessing.orderservice.exception.InvalidOrderStatusException;
import com.orderprocessing.orderservice.exception.OrderNotFoundException;
import com.orderprocessing.orderservice.kafka.OrderEventProducer; // Add this import
import com.orderprocessing.orderservice.kafka.dto.OrderCreatedEvent; // Add this import
import com.orderprocessing.orderservice.kafka.dto.OrderItemEvent;   // Add this import
import com.orderprocessing.orderservice.mapper.OrderMapper;
import com.orderprocessing.orderservice.repository.OrderRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final OrderEventProducer orderEventProducer; // 1. Inject your Kafka Producer

    public OrderService(
            OrderRepository orderRepository,
            OrderMapper orderMapper,
            OrderEventProducer orderEventProducer) { // 2. Add to Constructor
        this.orderRepository = orderRepository;
        this.orderMapper = orderMapper;
        this.orderEventProducer = orderEventProducer;
    }

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {

        Order order = new Order();
        order.setCustomerId(request.getCustomerId());
        order.setStatus(OrderStatus.PENDING);

        for (CreateOrderRequest.OrderItemRequest itemRequest : request.getItems()) {
            OrderItem item = new OrderItem();
            item.setSku(itemRequest.getSku());
            item.setQuantity(itemRequest.getQuantity());
            order.addItem(item);
        }

        Order savedOrder = orderRepository.save(order);

        // 3. Map Saved DB Items to Kafka DTO Records
        List<OrderItemEvent> kafkaItems = savedOrder.getItems().stream()
            .map(item -> new OrderItemEvent(item.getSku(), item.getQuantity()))
            .toList();

        // 4. Construct the Kafka Payload Contract matching Inventory side
        OrderCreatedEvent kafkaEvent = new OrderCreatedEvent(
            UUID.randomUUID().toString(), // eventId
            savedOrder.getId(),           // orderId
            kafkaItems                    // items list
        );

        // 5. Fire event to Kafka Topic
        orderEventProducer.publishOrderCreated(kafkaEvent);

        return orderMapper.toResponse(savedOrder);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long id) {
        Order order = orderRepository.findById(id)
            .orElseThrow(() -> new OrderNotFoundException("Order not found with ID: " + id));
        return orderMapper.toResponse(order);
    }

    @Transactional(readOnly = true)
    public Page<OrderResponse> getAllOrders(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        return orderRepository.findAll(pageable).map(orderMapper::toResponse);
    }

    @Transactional
    public OrderResponse updateOrderStatus(Long id, UpdateOrderStatusRequest request) {

        Order order = orderRepository.findById(id).orElseThrow(() ->new OrderNotFoundException("Order not found with ID: " + id));

        OrderStatus currentStatus = order.getStatus();
        OrderStatus newStatus = request.getStatus();

        if (currentStatus == newStatus) {
            return orderMapper.toResponse(order);
        }

        if (currentStatus != OrderStatus.PENDING) {
            throw new InvalidOrderStatusException(
                    "Cannot change order status from " + currentStatus + " to " + newStatus
            );
        }

        order.setStatus(newStatus);
        Order updatedOrder = orderRepository.save(order);

        return orderMapper.toResponse(updatedOrder);
    }
}
