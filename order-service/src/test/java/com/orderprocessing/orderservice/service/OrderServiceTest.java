
package com.orderprocessing.orderservice.service;

import com.orderprocessing.orderservice.dto.CreateOrderRequest;
import com.orderprocessing.orderservice.dto.OrderResponse;
import com.orderprocessing.orderservice.dto.UpdateOrderStatusRequest;
import com.orderprocessing.orderservice.entity.Order;
import com.orderprocessing.orderservice.entity.OrderItem;
import com.orderprocessing.orderservice.entity.OrderStatus;
import com.orderprocessing.orderservice.exception.InvalidOrderStatusException;
import com.orderprocessing.orderservice.exception.OrderNotFoundException;
import com.orderprocessing.orderservice.mapper.OrderMapper;
import com.orderprocessing.orderservice.repository.OrderRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderMapper orderMapper;

    @InjectMocks
    private OrderService orderService;

    private Order order;
    private OrderResponse orderResponse;

    @BeforeEach
    void setUp() {

        order = new Order();
        order.setCustomerId("CUST001");
        order.setStatus(OrderStatus.PENDING);

        OrderItem item = new OrderItem();
        item.setSku("LAPTOP001");
        item.setQuantity(2);

        order.addItem(item);

        orderResponse = new OrderResponse();
        orderResponse.setOrderId(1L);
        orderResponse.setCustomerId("CUST001");
        orderResponse.setStatus(OrderStatus.PENDING);
    }

    @Test
    void getOrderById_shouldReturnOrder() {

        when(orderRepository.findById(1L))
                .thenReturn(Optional.of(order));

        when(orderMapper.toResponse(order))
                .thenReturn(orderResponse);

        OrderResponse result = orderService.getOrderById(1L);

        assertNotNull(result);
        assertEquals("CUST001", result.getCustomerId());
        assertEquals(OrderStatus.PENDING, result.getStatus());

        verify(orderRepository).findById(1L);
    }

    @Test
    void getOrderById_shouldThrowExceptionWhenNotFound() {

        when(orderRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                OrderNotFoundException.class,
                () -> orderService.getOrderById(999L)
        );
    }

    @Test
    void updateOrderStatus_shouldConfirmPendingOrder() {

        UpdateOrderStatusRequest request =
                new UpdateOrderStatusRequest();

        request.setStatus(OrderStatus.CONFIRMED);

        when(orderRepository.findById(1L))
                .thenReturn(Optional.of(order));

        when(orderRepository.save(any(Order.class)))
                .thenReturn(order);

        orderResponse.setStatus(OrderStatus.CONFIRMED);

        when(orderMapper.toResponse(order))
                .thenReturn(orderResponse);

        OrderResponse result =
                orderService.updateOrderStatus(1L, request);

        assertEquals(OrderStatus.CONFIRMED, result.getStatus());

        verify(orderRepository).save(order);
    }

    @Test
    void updateOrderStatus_shouldRejectInvalidTransition() {

        order.setStatus(OrderStatus.CONFIRMED);

        UpdateOrderStatusRequest request =
                new UpdateOrderStatusRequest();

        request.setStatus(OrderStatus.CANCELLED);

        when(orderRepository.findById(1L))
                .thenReturn(Optional.of(order));

        assertThrows(
                InvalidOrderStatusException.class,
                () -> orderService.updateOrderStatus(1L, request)
        );

        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void updateOrderStatus_shouldAllowSameStatus() {

        UpdateOrderStatusRequest request =
                new UpdateOrderStatusRequest();

        request.setStatus(OrderStatus.PENDING);

        when(orderRepository.findById(1L))
                .thenReturn(Optional.of(order));

        when(orderMapper.toResponse(order))
                .thenReturn(orderResponse);

        OrderResponse result =
                orderService.updateOrderStatus(1L, request);

        assertEquals(OrderStatus.PENDING, result.getStatus());

        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
void createOrder_shouldSaveOrderSuccessfully() {

CreateOrderRequest request = new CreateOrderRequest();
request.setCustomerId("CUST001");

CreateOrderRequest.OrderItemRequest item =
        new CreateOrderRequest.OrderItemRequest();

item.setSku("LAPTOP001");
item.setQuantity(2);

request.setItems(List.of(item));

when(orderRepository.save(any(Order.class)))
        .thenAnswer(invocation -> {
                Order savedOrder = invocation.getArgument(0);
                return savedOrder;
        });

when(orderMapper.toResponse(any(Order.class)))
        .thenReturn(orderResponse);

OrderResponse result = orderService.createOrder(request);

assertNotNull(result);
assertEquals("CUST001", result.getCustomerId());

verify(orderRepository).save(any(Order.class));
}

@Test
void createOrder_shouldHandleMultipleItems() {

    CreateOrderRequest request = new CreateOrderRequest();
    request.setCustomerId("CUST002");

    CreateOrderRequest.OrderItemRequest firstItem =
            new CreateOrderRequest.OrderItemRequest();

    firstItem.setSku("LAPTOP001");
    firstItem.setQuantity(2);

    CreateOrderRequest.OrderItemRequest secondItem =
            new CreateOrderRequest.OrderItemRequest();

    secondItem.setSku("MOUSE001");
    secondItem.setQuantity(3);

    request.setItems(List.of(firstItem, secondItem));

    when(orderRepository.save(any(Order.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

    when(orderMapper.toResponse(any(Order.class)))
            .thenReturn(orderResponse);

    OrderResponse result = orderService.createOrder(request);

    assertNotNull(result);

    verify(orderRepository).save(
            argThat(savedOrder ->
                    savedOrder.getItems().size() == 2
            )
    );
}
}
