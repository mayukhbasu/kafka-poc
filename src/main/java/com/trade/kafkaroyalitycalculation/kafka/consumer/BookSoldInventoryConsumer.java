package com.trade.kafkaroyalitycalculation.kafka.consumer;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import com.trade.kafkaroyalitycalculation.kafka.events.BookSoldEvent;
import com.trade.kafkaroyalitycalculation.service.InventoryService;

import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class BookSoldInventoryConsumer {

    private final InventoryService inventoryService;

    @KafkaListener(topics = "book-sold-events", groupId = "inventory-service-group")
    @Bulkhead(name = "inventoryBulkhead", type = Bulkhead.Type.THREADPOOL)
    @Retry(name = "inventoryRetry")
    @CircuitBreaker(name = "inventoryCB")
    public void consume(BookSoldEvent event) {
        log.info("📦 [InventoryService] Consumed BookSoldEvent: {}", event);
        inventoryService.adjustStock(event.getBookId(), event.getRegion(), event.getQuantity());
        log.info("✅ Inventory updated for bookId={} region={}", event.getBookId(), event.getRegion());
    }
}
