package com.trade.kafkaroyalitycalculation.kafka.consumer;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import com.trade.kafkaroyalitycalculation.entity.RoyaltyTransactionEntity;
import com.trade.kafkaroyalitycalculation.kafka.events.BookSoldEvent;
import com.trade.kafkaroyalitycalculation.service.RoyaltyService;

import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class BookSoldRoyaltyConsumer {
    
    private final RoyaltyService royaltyService;

    @KafkaListener(topics = "book-sold-events", groupId = "royalty-service-group")
    @Bulkhead(name = "royaltyBulkhead", type = Bulkhead.Type.THREADPOOL)
    @Retry(name = "royaltyRetry")
    @CircuitBreaker(name = "royaltyCB", fallbackMethod = "royaltyFallback")
    public void consume(BookSoldEvent event) {
        log.info("💰 [RoyaltyService] Consumed BookSoldEvent: {}", event);
        try {
            RoyaltyTransactionEntity tx = RoyaltyTransactionEntity.builder()
                    .orderId(event.getOrderId())
                    .bookId(event.getBookId())
                    .authorId(event.getAuthorId())
                    .region(event.getRegion())
                    .totalSaleAmount(event.getTotalPrice())
                    .royaltyAmount(event.getTotalPrice().multiply(java.math.BigDecimal.valueOf(0.10)))
                    .orderTime(event.getOrderTime())
                    .calculatedAt(java.time.LocalDateTime.now())
                    .status("PENDING")
                    .build();

            royaltyService.recordRoyalty(tx);
            log.info("✅ Royalty recorded for authorId={} orderId={}", event.getAuthorId(), event.getOrderId());
        } catch (Exception e) {
            log.error("❌ Royalty recording failed for orderId={}", event.getOrderId(), e);
            // send to royalty DLQ if needed
        }
    }

    public void royaltyFallback(BookSoldEvent event, Throwable ex) {
        log.error("⚠️ Fallback for Royalty Event {} - Reason: {}", event, ex.getMessage());

        // Dead Letter Queue or retry storage
        // kafkaTemplate.send("royalty-events-dlq", event);
    }

}
