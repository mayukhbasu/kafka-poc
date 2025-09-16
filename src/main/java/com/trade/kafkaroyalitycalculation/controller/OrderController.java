package com.trade.kafkaroyalitycalculation.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.trade.kafkaroyalitycalculation.entity.OrderEntity;
import com.trade.kafkaroyalitycalculation.service.OrderService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {
    
    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderEntity> createOrder(@RequestBody OrderEntity order) {
        return ResponseEntity.ok(orderService.createOrder(order));
    }
    @GetMapping("/external/{orderId}")
    public ResponseEntity<OrderEntity> getOrderByOrderId(@PathVariable String orderId) {
        return ResponseEntity.ok(orderService.getByExternalOrderId(orderId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderEntity> getOrderById(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrderById(id));
    }
    @GetMapping("/author/{authorId}")
    public ResponseEntity<List<OrderEntity>> getOrderByAuthorId(@PathVariable String authorId) {
        return ResponseEntity.ok(orderService.getOrderByAuthorId(authorId));
    }
    @PatchMapping("/{orderId}/status")
    public ResponseEntity<OrderEntity> updateOrderStatus(@PathVariable String orderId, @RequestParam String status) {
        OrderEntity updatedOrder = orderService.updateStatus(orderId, status);
        return ResponseEntity.ok(updatedOrder);
    }
}
