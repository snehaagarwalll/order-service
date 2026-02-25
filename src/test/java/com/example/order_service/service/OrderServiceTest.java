package com.example.order_service.service;

import com.example.order_service.dto.*;
import com.example.order_service.exception.*;
import com.example.order_service.model.*;
import com.example.order_service.model.Order;
import com.example.order_service.repository.OrderRepository;
import org.junit.jupiter.api.*;
import org.mockito.*;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private OrderService orderService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // CREATE ORDER TESTS
    @Test
    void shouldCreateOrderSuccessfully() {

        OrderItemRequest item = new OrderItemRequest();
        item.setProductId(1L);
        item.setQuantity(2);
        item.setPrice(100.0);

        CreateOrderRequest request = new CreateOrderRequest();
        request.setItems(List.of(item));

        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Order order = orderService.createOrder("test@email.com", request);

        assertEquals(200.0, order.getTotalAmount());
        assertEquals(OrderStatus.CREATED, order.getStatus());
        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    void shouldThrowExceptionWhenCreatingOrderWithEmptyItems() {

        CreateOrderRequest request = new CreateOrderRequest();
        request.setItems(List.of());

        assertThrows(InvalidOrderOperationException.class,
                () -> orderService.createOrder("test@email.com", request));

        verify(orderRepository, never()).save(any());
    }

    // GET ORDERS TESTS
    @Test
    void shouldReturnOrdersForCustomer() {

        Order order = Order.builder()
                .customerId(1L)
                .status(OrderStatus.CREATED)
                .build();

        when(orderRepository.findByCustomerId(1L))
                .thenReturn(List.of(order));

        List<Order> orders = orderService.getOrdersByCustomer(1L);

        assertEquals(1, orders.size());
        verify(orderRepository, times(1)).findByCustomerId(1L);
    }

    @Test
    void shouldReturnEmptyListWhenNoOrdersFound() {

        when(orderRepository.findByCustomerId(1L))
                .thenReturn(List.of());

        List<Order> orders = orderService.getOrdersByCustomer(1L);

        assertTrue(orders.isEmpty());
    }

    // UPDATE STATUS TESTS
    @Test
    void shouldUpdateOrderStatusSuccessfully() {

        Order order = Order.builder()
                .id(1L)
                .status(OrderStatus.CREATED)
                .build();

        when(orderRepository.findById(1L))
                .thenReturn(Optional.of(order));

        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Order updatedOrder = orderService.updateStatus(1L, OrderStatus.SHIPPED);

        assertEquals(OrderStatus.SHIPPED, updatedOrder.getStatus());
        verify(orderRepository).save(order);
    }

    @Test
    void shouldThrowExceptionWhenUpdatingNonExistingOrder() {

        when(orderRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(OrderNotFoundException.class,
                () -> orderService.updateStatus(1L, OrderStatus.SHIPPED));

        verify(orderRepository, never()).save(any());
    }

    // CANCEL ORDER TESTS
    @Test
    void shouldCancelOrderSuccessfully() {

        Order order = Order.builder()
                .id(1L)
                .status(OrderStatus.CREATED)
                .build();

        when(orderRepository.findById(1L))
                .thenReturn(Optional.of(order));

        orderService.cancelOrder(1L);

        assertEquals(OrderStatus.CANCELLED, order.getStatus());
        verify(orderRepository).save(order);
    }

    @Test
    void shouldThrowExceptionWhenCancellingShippedOrder() {

        Order order = Order.builder()
                .id(1L)
                .status(OrderStatus.SHIPPED)
                .build();

        when(orderRepository.findById(1L))
                .thenReturn(Optional.of(order));

        assertThrows(InvalidOrderOperationException.class,
                () -> orderService.cancelOrder(1L));

        verify(orderRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenOrderNotFoundForCancellation() {

        when(orderRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(OrderNotFoundException.class,
                () -> orderService.cancelOrder(1L));
    }
}