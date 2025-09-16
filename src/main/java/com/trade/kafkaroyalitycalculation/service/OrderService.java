package com.trade.kafkaroyalitycalculation.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.trade.kafkaroyalitycalculation.entity.OrderEntity;
import com.trade.kafkaroyalitycalculation.entity.OutboxEventEntity;
import com.trade.kafkaroyalitycalculation.kafka.events.BookSoldEvent;
import com.trade.kafkaroyalitycalculation.repository.OrderRepository;
import com.trade.kafkaroyalitycalculation.repository.OutboxEventRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final OutboxEventRepository outboxEventRepository;

    @Transactional
    public OrderEntity createOrder(OrderEntity order) {
        String generatedId = "ORD-" + System.currentTimeMillis();
        order.setOrderId(generatedId);
        OrderEntity saved = orderRepository.save(order);
        BookSoldEvent bookSoldEvent = BookSoldEvent.builder()
                .orderId(saved.getOrderId())
                .bookId(saved.getBookId())
                .authorId(saved.getAuthorId())
                .region(saved.getRegion())
                .quantity(saved.getQuantity())
                .unitPrice(saved.getUnitPrice())
                .totalPrice(saved.getTotalPrice())
                .orderTime(saved.getOrderTime())
                .correlationId(java.util.UUID.randomUUID().toString())
                .source("OrderService")
                .build();
        OutboxEventEntity outboxEvent = OutboxEventEntity.builder()
                .aggregateId(saved.getOrderId())
                .aggregateType("ORDER")
                .eventType("BookSoldEvent")
                .payload(toJson(bookSoldEvent))
                .status("NEW")
                .createdAt(LocalDateTime.now())
                .build();
        outboxEventRepository.save(outboxEvent);
        return saved;
    }

    @Transactional(readOnly = true)
    public OrderEntity getOrderById(Long id) {
        return orderRepository.findById(id).orElseThrow(() -> new RuntimeException("Order not found"));
    }

    @Transactional(readOnly = true)
    public OrderEntity getByExternalOrderId(String orderId) {
        return orderRepository.findByOrderId(orderId).orElseThrow(() -> new RuntimeException("Order not found"));
    }

    @Transactional(readOnly = true)
    public List<OrderEntity> getOrderByAuthorId(String authorId) {
        return orderRepository.findByAuthorId(authorId);
    }

    @Transactional
    public OrderEntity updateStatus(String orderId, String status) {
        OrderEntity order = orderRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        order.setOrderStatus(status);
        OrderEntity updated = orderRepository.save(order);
        return updated;
    }

    private String toJson(Object obj) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.registerModule(new JavaTimeModule()); // 🔑 supports LocalDateTime
            mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
            return mapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize", e);
        }
    }
}
