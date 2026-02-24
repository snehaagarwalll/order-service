package com.example.order_service.controller;

import com.example.order_service.dto.*;
import com.example.order_service.model.*;
import com.example.order_service.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<ApiResponse<Order>> createOrder(
            @Valid @RequestBody CreateOrderRequest request) {

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal()
                .toString();

        Order order = orderService.createOrder(email, request);

        System.out.println("REQUEST OBJECT: " + request);
        System.out.println("ITEMS LIST: " + request.getItems());

        return ResponseEntity.ok(
                ApiResponse.<Order>builder()
                        .success(true)
                        .message("Order created successfully")
                        .data(order)
                        .build()
        );
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<Order>>> getMyOrders() {

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal()
                .toString();

        Long customerId = email.hashCode() * 1L;

        return ResponseEntity.ok(
                ApiResponse.<List<Order>>builder()
                        .success(true)
                        .message("Orders fetched")
                        .data(orderService.getOrdersByCustomer(customerId))
                        .build()
        );
    }

    @PutMapping("/{orderId}/status")
    public ResponseEntity<ApiResponse<Order>> updateStatus(
            @PathVariable Long orderId,
            @RequestParam OrderStatus status) {

        return ResponseEntity.ok(
                ApiResponse.<Order>builder()
                        .success(true)
                        .message("Order status updated")
                        .data(orderService.updateStatus(orderId, status))
                        .build()
        );
    }

    @PutMapping("/{orderId}/cancel")
    public ResponseEntity<ApiResponse<Void>> cancelOrder(
            @PathVariable Long orderId) {

        orderService.cancelOrder(orderId);

        return ResponseEntity.ok(
                ApiResponse.<Void>builder()
                        .success(true)
                        .message("Order cancelled")
                        .data(null)
                        .build()
        );
    }
}
